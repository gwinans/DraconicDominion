"""Prepare the local library layout expected by build.py on Linux x64."""
import hashlib
import json
import os
import sys
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from urllib.request import urlopen

LOCK = Path(__file__).with_name("libraries.lock")
MC = "26.4.1"
NEO = "26.4.1.7-beta"
CLIENT = f"versions/{MC}/{MC}.jar"
UNIVERSAL = f"libraries/net/neoforged/neoforge/{NEO}/neoforge-{NEO}-universal.jar"
MAVEN = "https://maven.neoforged.net/releases/"
MIRROR = "https://neoforged.forgecdn.net/releases/"
VERSIONS = (f"neoforge-{NEO}", MC)


def manifest(version):
    return Path("versions", version, version + ".json")


def make_lock(root):
    """Use the installed manifests, fetching missing Linux libraries on other hosts."""
    def entry(group, path, url, sha1=None):
        local = root / path
        if local.is_file():
            data = local.read_bytes()
        elif sha1 and url.startswith("https://libraries.minecraft.net/"):
            with urlopen(url, timeout=60) as response:
                data = response.read()
        else:
            raise FileNotFoundError(local)
        if sha1 and hashlib.sha1(data).hexdigest() != sha1:
            raise ValueError(f"Launcher checksum mismatch for {path}")
        return f"{hashlib.sha256(data).hexdigest()} {group} {path} {url}"

    lines = [entry("mod", UNIVERSAL, MAVEN + UNIVERSAL.removeprefix("libraries/"))]
    for version in VERSIONS:
        meta = json.loads((root / manifest(version)).read_bytes())
        if version == MC:
            client = meta["downloads"]["client"]
            lines.append(entry("game", CLIENT, client["url"], client["sha1"]))
        for library in meta["libraries"]:
            artifact = library["downloads"]["artifact"]
            path = "libraries/" + artifact["path"]
            rules = library.get("rules") or []
            allowed = not rules
            for rule in rules:
                if rule.get("os", {}).get("name", "linux") == "linux":
                    allowed = rule["action"] == "allow"
            if not allowed or path.endswith("-linux-aarch_64.jar"):
                continue
            lines.append(entry(version, path, artifact["url"], artifact["sha1"]))
    LOCK.write_text("\n".join(lines) + "\n", encoding="utf8")


def fetch(task):
    dest, digest, url = task
    if dest.exists() and hashlib.sha256(dest.read_bytes()).hexdigest() == digest:
        return
    alternate = url.replace(MIRROR, MAVEN) if url.startswith(MIRROR) else url.replace(MAVEN, MIRROR)
    for attempt, source in enumerate([url, alternate] * 2):
        try:
            with urlopen(source, timeout=60) as response:
                data = response.read()
            if hashlib.sha256(data).hexdigest() != digest:
                raise ValueError(f"Checksum mismatch for {dest}")
            dest.write_bytes(data)
            return
        except (OSError, ValueError):
            if attempt == 3:
                raise
            time.sleep(2 ** attempt)


def prepare(root):
    rows = [line.split() for line in LOCK.read_text(encoding="utf8").splitlines()]
    unique = {row[2]: row for row in rows}
    # Resolve paths before workers can create shared directories during setup.
    root.mkdir(parents=True, exist_ok=True)
    root = root.resolve(strict=True)
    tasks = []
    for digest, _, path, url in unique.values():
        dest = (root / path).resolve()
        if not dest.is_relative_to(root) or dest.suffix != ".jar":
            raise ValueError(f"Invalid dependency path: {path!r} resolved to {dest} under {root}")
        tasks.append((dest, digest, url))
    for dest, _, _ in tasks:
        dest.parent.mkdir(parents=True, exist_ok=True)
    with ThreadPoolExecutor(max_workers=6) as pool:
        list(pool.map(fetch, tasks))
    for version in VERSIONS:
        libraries = [{"downloads": {"artifact": {"path": path.removeprefix("libraries/")}}}
                     for _, group, path, _ in rows if group == version]
        target = root / manifest(version)
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(json.dumps({"libraries": libraries}), encoding="utf8")
    print(f"Verified {len(unique)} dependencies")


if __name__ == "__main__":
    if sys.argv[1:] == ["--lock"]:
        make_lock(Path(os.environ["MC_INSTALL"]))
    elif not sys.argv[1:]:
        destination = Path(os.environ["MC_INSTALL"]).resolve()
        if destination != (Path(__file__).resolve().parents[1] / ".build/minecraft").resolve():
            raise SystemExit("Use .build/minecraft for CI to protect existing installations")
        prepare(destination)
    else:
        raise SystemExit("Usage: python ci/dependencies.py [--lock]")
