# Draconic Dominion

**1.33.0** · Minecraft Java **26.4.1** · NeoForge **26.4.1.7-beta**

Fourteen dragon species hunt, defend territory and compete across three dimensions. Track a wild dragon through its habitat, hatch an egg to raise a flying companion, or infuse your equipment with the abilities of different species.

> [!WARNING]
> **Start a new world for 1.33.0.** The registry namespace changed to `draconic_dominion`. This version does not migrate dragons, items or blocks from older saves.

## Installation

1. Launch the matching NeoForge profile once, then close Minecraft.
2. Download the NeoForge `.jar` from the [latest release](https://github.com/gwinans/DraconicDominion/releases/latest) or [build from source](#build-from-source).
3. Put the JAR in the profile’s `mods/` folder. Disable any older Draconic Dominion or Stormveil JARs.
4. Launch the profile and check the **Mods** screen for Draconic Dominion.

## Where to find dragons

Explore new regions to find dragons. See the [habitat guide](docs/Draconic-Dominion-Habitats.md) and [Gravecrest guide](docs/Gravecrest.md) for exact spawn conditions.

| Dragon | Where to look | What to expect |
| --- | --- | --- |
| Stormveil | Open plains and windswept hills | A cone of lightning |
| Briarwood | Forests and wooded groves | A wave of thorny vines that slows trapped targets |
| Cindermaw | Hot, dry deserts and badlands | Fire breath that can ignite the ground |
| Stonehorn | Rocky peaks and gravelly hills | Erupting stone spikes |
| Galewing | Windswept ridges and meadows | Tornadoes and strong knockback |
| Rimefang | Snowy plains, ice spikes and frozen peaks | Freezing breath |
| Tidebreaker | Deep ocean water and rivers | Whirlpools and water-only landings |
| Venomquill | Jungles and bamboo jungles | A small, poisonous dragon |
| Bogmaw | Swamps and mangroves | Ambushes near shallow water and corrosive attacks |
| Dreadwing | Pale gardens and dark forests at night | Fear shrieks and life-draining bites |
| Glimmerstone | Open meadows, groves and peaks | A rare, peaceful dragon that calms nearby rivals |
| Gravecrest | Deserts and badlands at night | An Ancient skeletal dragon that can reassemble |
| Doomscale | Spacious caverns across the Nether | Soul fire, explosive fireballs and tail slams |
| Nullwyrm | Outer End islands | Gravity pulls, void breath and short teleports |

Explore [elemental factions](docs/Draconic-Dominion-Factions.md), [preferred foods](docs/Draconic-Dominion-Feeding.md) and [rare variants](docs/Draconic-Dominion-Variants.md).

## Hatch and ride a dragon

Wild dragons sized Large or above have a **5% egg drop chance** on death. Bogmaw and Venomquill qualify at Small. Glimmerstone, Gravecrest and tamed dragons never drop eggs.

1. Place the egg with two clear blocks above it. Right-click empty-handed to check the timer.
2. After **15 in-game days**, the hatchling bonds with whoever placed the egg. It grows one size every 15 days, from Baby to Small to Medium. Bogmaw and Venomquill stay Small and cannot be ridden.
3. Remove the lead and right-click your Medium dragon empty-handed to mount. Sneak-right-click empty-handed to toggle follow and stay.

Use **WASD** to steer, **Space** to climb and **Shift** to dismount. Look down while moving forward to land.

## Infuse armor and weapons

Craft the **Draconic Infusion Altar** with an amethyst shard at the top center, a diamond between two copper ingots in the middle, and three obsidian along the bottom.

Put one item on the left and five matching vials on the right. **Infuse** consumes the vials and five experience levels in Survival. Use **Extract** with five Prismatic Blood vials to recover the previous blood before replacing it.

- [Armor](docs/Draconic-Infusion-Guide.md) grants a passive bonus per piece. Four matching pieces unlock the full-set ability.
- [Weapons](docs/Weapon-Infusions.md) work independently and never count toward armor sets. Infuse swords, axes, spears, maces, bows, crossbows and tridents.
- **Glimmerstone** donates Prismatic Blood when you interact with an amethyst shard or cluster in one hand and a glass bottle in the other. Each dragon can donate once every five in-game days.
- **Gravecrest** always drops five vials of Necrotic Marrow.

## Try it in Creative

Enable cheats. Summon a Stormveil and try a lightning infusion.

```mcfunction
/summon draconic_dominion:storm_dragon ~ ~5 ~15
/give @s draconic_dominion:draconic_infusion_altar
/give @s draconic_dominion:stormveil_blood 5
```

## Automated builds

Every pull request merged into `main` triggers [Build Draconic Dominion](https://github.com/gwinans/DraconicDominion/actions/workflows/build.yml). After the tests pass, the workflow publishes the tested JAR under [Releases](https://github.com/gwinans/DraconicDominion/releases) and verifies its checksum. Tags include the mod version and workflow run number, for example `v1.33.0-build.3`. Reruns reuse the same tag. Direct pushes and unmerged PRs do not publish releases.

The Actions run also retains a zipped copy of the JAR for 30 days.

CI runs on Ubuntu 24.04, checks downloads against [the dependency lockfile](ci/libraries.lock) and runs the same `python build.py` verification as a local build. To refresh the lockfile after a game or loader upgrade, update the version constants, point `MC_INSTALL` at a working installation and run `python ci/dependencies.py --lock`.

## Build from source

Install **Python 3.10+** and **JDK 25** with `java` and `javac` on your PATH. Launch the NeoForge profile once to install the game libraries. If your installation differs from `~/curseforge/minecraft/Install`, set `MC_INSTALL` to the folder containing `versions/` and `libraries/`.

Run these commands from the repository root.

```sh
python -m pip install -r requirements.txt
python build.py
```

The build compiles Java, generates assets, validates the archive and runs headless tests. Find the mod JAR and source ZIP in `outputs/`. The [source directory](work/dominion) contains the Java code, Blockbench models and Python asset generators.

Optional overrides include `JAVA` and `JAVAC` for executable paths and `DD_COMPILE_CP` for a prepared compiler classpath.

[Changelog](CHANGELOG.md) · All rights reserved.
