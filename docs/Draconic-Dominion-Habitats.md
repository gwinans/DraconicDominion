# Draconic Dominion habitat guide

Minecraft Java 26.4.1 · NeoForge 26.4.1.7-beta · Draconic Dominion 1.0.0

## Active natural habitats

Each region has a seeded candidate chunk. The side length is a frequency limit, not a guaranteed distance between dragons. Doomscale spawns in the Nether, Nullwyrm in the End and the other twelve dragons in the Overworld. Each dimension tracks its regions separately. Commands and spawn eggs remain available for testing.

| Dragon | Region side | Primary biomes | Secondary biomes | Required conditions |
|---|---:|---|---|---|
| Stormveil | 384 blocks | Plains, Sunflower Plains, Windswept Hills | Meadow, Savanna, Windswept Forest | Open sky |
| Briarwood | 256 blocks | Forest, Birch Forest, Dark Forest | Flower Forest, Cherry Grove, Old Growth Birch Forest | Nearby trees or abundant vegetation |
| Cindermaw | 256 blocks | Desert, Badlands, Eroded Badlands | Wooded Badlands, Savanna Plateau | No precipitation and base temperature of at least 1.0 |
| Stonehorn | 256 blocks | Stony Peaks, Windswept Gravelly Hills, Jagged Peaks | Stony Shore, Windswept Hills, Dripstone Caves | At least seven exposed rock or gravel columns in a 5 × 5 patch. Cave spawns also require a dry floor and enough headroom |
| Galewing | 384 blocks | Windswept Hills, Windswept Savanna, Meadow | Windswept Forest, Stony Peaks, Jagged Peaks, Frozen Peaks | Open sky or at least 24 blocks above sea level |
| Rimefang | 384 blocks | Snowy Plains, Ice Spikes, Frozen Peaks | Snowy Taiga, Snowy Slopes, Grove, Frozen Ocean, Deep Frozen Ocean | Cold enough for snow at the spawn position. Solid ice is valid ground |
| Tidebreaker | 256 blocks | Ocean, Deep Ocean, Warm Ocean | River, Lukewarm Ocean, Deep Lukewarm Ocean, Cold Ocean, Deep Cold Ocean | Clear source water across the entire footprint. Large needs four blocks of depth and Ancient needs seven |
| Venomquill | 128 blocks | Jungle, Bamboo Jungle | Sparse Jungle | Trees, canopy, vines, cocoa or bamboo. Baby 30%, Small 70% |
| Bogmaw | 256 blocks | Mangrove Swamp | Swamp | Mud or muddy mangrove roots, vegetation and water 1 to 3 blocks deep within 10 blocks |
| Dreadwing | 384 blocks | Pale Garden | Dark Forest | Night, local light 7 or lower, canopy or nearby trees |
| Doomscale | 384 blocks | Nether Wastes, Basalt Deltas, Soul Sand Valley, Crimson Forest, Warped Forest | None | Natural Nether terrain, dry cavern below the roof with enough room to fly |
| Nullwyrm | 384 blocks | End Highlands, End Midlands | End Barrens, Small End Islands | At least 1,024 blocks from the center, clear sky and a stable End stone platform |
| Glimmerstone | 1,024 blocks | Meadow, Cherry Grove, Flower Forest, Stony Peaks, Windswept Hills, Windswept Gravelly Hills, Plains, Sunflower Plains, Forest, Birch Forest, Grove | None | Natural ground with open sky |
| [Gravecrest](Gravecrest.md) | 1,024 blocks | Desert, Badlands, Eroded Badlands | Wooded Badlands | Night, open sky, natural solid ground and room for an Ancient. Nearby bone blocks waive the rarity roll. |

## How to read a sighting

- The scanner checks loaded, active chunks near living nonspectator players every three seconds when mob spawning is enabled. It checks the surface, eligible forest floors, and selected underground columns. The actual three-dimensional biome decides eligibility. A cave can host Stonehorn under a surface biome where Stonehorn cannot spawn.
- The 256 and 384 grids open a draw only if a candidate in that frequency class is eligible. Within the draw, if both habitat groups qualify, primary species share 75% equally and secondary species share 25% equally. A sole qualifying group gets the full draw. These are odds per contested draw, not global population percentages.
- Each successful non-jungle spawn uses its 256 × 256 region. Rare species also use their 384 × 384 region. Venomquill has a separate 128 × 128 allowance. Saved regions stay used after a dragon migrates or dies. Existing chunk markers are respected when encountered.
- Within 128 horizontal blocks a new spawn may bring the total to four, at most two of them non-jungle dragons. Loaded living dragons count, including manually created ones. Ordinary separation is 40 horizontal blocks, or 20 if either is Venomquill. A player has a separate 32-block buffer.
- An Ancient needs 128 horizontal blocks of separation from any other dragon, plus at least six of eight biome samples 40 blocks away in its habitat. The same separation protects an existing Ancient. Smaller tiers cannot fill its buffer through natural spawning.
- These limits apply when spawning. Free flight, hunting and combat can bring dragons together later. About one in three idle route decisions samples nearby loaded terrain for a better biome, without storing a home location. Mushroom Fields exclude natural spawns and dragons cannot move into the sanctuary from outside. Existing dragons are never culled.
- For diagnostics, look for “Wild site chunk” in latest.log. Successful entries give the actual species, tier, position, biome and frequency grid.

## Bogmaw field notes

Bogmaw has 120 health. Baby deals 3 direct damage and Small deals 6. Larger tiers load as Small. Use /summon draconic_dominion:bogmaw ~ ~ ~ in Creative to inspect one safely.

- Visible Survival and Adventure players within 12 blocks can provoke a territorial attack. Retaliation range is 64 blocks.
- Acid breath reaches 22 blocks. Corrosion cuts armor by 30% for eight seconds. Step outside the green puddles to avoid one heart per second for six seconds.
- The death roll deals four hits at 30% of attack damage each. The tail sweeps enemies at the sides and rear.
- Physical attacks deal 25% less damage. Freezing and lightning deal 50% more. Acid, poison and drowning have no effect.
- Below 50% satiation, Bogmaw waits in shallow water for prey within eight blocks. It hunts frogs, fish, chickens, pigs, sheep, cows, villagers and illagers. Rain and darkness increase its activity.
- When undisturbed it spends roughly 70% of its time on land or in water. Short flights need a clear route and landing site.

## Dreadwing field notes

A Large Dreadwing has 100 HP and 10 base attack damage. All five tiers are available. Use /summon draconic_dominion:dreadwing ~ ~ ~ to inspect one.

- Nightmare breath hits a 22-block cone and inflicts Darkness and Weakness for five seconds.
- A fear shriek pushes visible enemies within eight blocks, slows them for two seconds and weakens them for three. Nearby mobs can flee. The cooldown is 12 seconds.
- Bites restore 35% of health damage dealt. Hunting restores 35% of the smaller of remaining prey health and bite damage.
- Magic damage is halved. Fire damage rises by 50%. Direct sunlight multiplies incoming damage by 1.25 after elemental modifiers.
- Dreadwing starts roaming flights at night and uses long glides. It can defend itself during the day.
- Natural spawns require the rare grid at night between ticks 13000 and 22999. Dark Forest sites can also draw Briarwood.

## Doomscale field notes

A Large Doomscale has 140 HP and 12 base attack damage. All five tiers are available. Use /summon draconic_dominion:doomscale ~ ~ ~ in Creative for inspection.

- Ranged attacks alternate between a 22-block soul-fire cone that ignites targets for six seconds and an explosive fireball with a four-block blast radius. The explosion respects cover and leaves blocks intact.
- The grounded tail slam hits nearby enemies for 80% of attack damage and knocks them back. It has a seven-second cooldown.
- Fire and lava cause no damage. Physical attacks deal 25% less. Freezing, ice and water damage deal 50% more, including Tidebreaker pressure attacks.
- Heavy wingbeats and low glides suit cavern flight. Doomscale can hunt hoglins and striders in addition to the standard prey.
- Natural spawns use one candidate chunk per 384 × 384 Nether region. The search excludes the roof, lava and cramped spaces. Normal player buffers, population limits and Ancient separation apply.

## Nullwyrm field notes

A Large Nullwyrm has 120 HP and 12 base damage. All five tiers are available. Use /summon draconic_dominion:nullwyrm ~ ~ ~ in Creative for inspection.

- Void breath is a 22-block magic cone. Gravity pulls visible targets within 12 blocks for 0.8 seconds and has a 10-second cooldown.
- On the ground, Nullwyrm can dodge a projectile by blinking roughly 4 to 8 blocks to clear, supported terrain. The dodge has a five-second cooldown.
- Magic and projectile hits deal 50% less damage. Water and lightning attacks deal 50% more.
- Nullwyrm favors long glides. If it falls into the End void, it tries to return to its last safe landing, then searches nearby loaded terrain. It can hunt endermites.
- The halo rotates and 34 separate crystal blades move in sequence. An idle Nullwyrm visually floats above its grounded collision box.
- Natural spawning uses a 384 × 384 region in the End and excludes the central island. Existing spacing, player buffers and Ancient limits apply.

## Glimmerstone field notes

Glimmerstone has 80 HP and no attacks. All five tiers are available. Use /summon draconic_dominion:glimmerstone ~ ~ ~ to inspect one.

- Glimmerstone flees when hurt and never hunts. It follows amethyst shards on the ground.
- Feeding one shard restores up to four HP and 25 satiation points. Below 50% satiation it can regain 50 points by spending eight seconds on the ground under open daylight.
- A dedicated 1,024 × 1,024 Overworld grid selects one candidate chunk per region. It cannot join the more frequent draws. The usual 256-block region, player buffer and local population limits still apply. The candidate may be in unsuitable terrain, so sightings are not guaranteed.
