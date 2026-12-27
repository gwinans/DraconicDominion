"""Build Draconic Dominion from a local NeoForge installation."""
import json, os, subprocess, sys, zipfile
from pathlib import Path

os.chdir(Path(__file__).resolve().parent)
root = Path(os.environ.get("MC_INSTALL", Path.home() / "curseforge/minecraft/Install")).resolve()
lib = root / "libraries"
src = Path("work/dominion")
out = Path("outputs")
temp = Path(".build")
for d in (out, temp):
    d.mkdir(exist_ok=True)
vanilla = root / "versions/26.4.1/26.4.1.jar"
neo = lib / "net/neoforged/neoforge/26.4.1.7-beta/neoforge-26.4.1.7-beta-universal.jar"
jars = [neo, vanilla]
for version in ("neoforge-26.4.1.7-beta", "26.4.1"):
    manifest = root / "versions" / version / (version + ".json")
    for entry in json.loads(manifest.read_text(encoding="utf8"))["libraries"]:
        artifact = entry.get("downloads", {}).get("artifact")
        if artifact and (lib / artifact["path"]).is_file():
            jars.append(lib / artifact["path"])
jars = list(dict.fromkeys(jars))
for jar in jars:
    if not jar.is_file():
        raise FileNotFoundError(jar)

def run(tool, args):
    # Java argument files avoid Windows command line length limits.
    argfile = temp / (tool + ".args")
    argfile.write_text("\n".join('"' + str(arg).replace("\\", "/") + '"' for arg in args), encoding="utf8")
    subprocess.run([os.environ.get(tool.upper(), tool), "@" + str(argfile)], check=True)

tests = [src / name for name in ("Test.java", "BiomeTest.java", "Routes.java")]
production = sorted(set(src.glob("*.java")) - set(tests))
for d in (src / "classes", src / "verify"):
    d.mkdir(exist_ok=True)
    for compiled in d.rglob("*.class"):
        compiled.unlink()
compile_cp = os.environ.get("DD_COMPILE_CP", os.pathsep.join(map(str, jars)))
flags = ["-proc:none", "-encoding", "UTF-8", "-cp"]
run("javac", [*flags, compile_cp, "-d", src / "classes", *production])
subprocess.run([sys.executable, src / "build.py"], check=True)
version = Path("VERSION").read_text(encoding="ascii").strip()
mod = out / f"Draconic-Dominion-26.4.1-NeoForge-{version}.jar"
with zipfile.ZipFile(mod) as package:
    metadata = package.read("META-INF/neoforge.mods.toml").decode("utf8")
    if f'version="{version}"' not in metadata.splitlines():
        raise ValueError("Mod metadata does not match VERSION")
    for field in ("iconFile", "bannerFile"):
        if f'{field}="logo.png"' not in metadata.splitlines():
            raise ValueError(f"Missing NeoForge {field}")
    if package.read("logo.png") != Path("logo.png").read_bytes():
        raise ValueError("Packaged logo differs from the README logo")
    if package.testzip() or len(package.namelist()) != len(set(package.namelist())):
        raise ValueError("Damaged archive or duplicate entries")
    for name in package.namelist():
        if name.endswith(".json"):
            json.loads(package.read(name))
run("javac", [*flags, compile_cp + os.pathsep + str(src / "classes"), "-d", src / "verify", *tests])
run("java", ["-Xverify:all", "-cp", os.pathsep.join(map(str, [src / "verify", mod, *jars])), "draconic_dominion.Test"])
print("Verified", mod)

