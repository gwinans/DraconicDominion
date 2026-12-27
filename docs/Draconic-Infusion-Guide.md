# Dragon blood & the Draconic Infusion Altar

Draconic Dominion 1.0.0 • Minecraft 26.4.1 • NeoForge 26.4.1.7-beta

## Getting blood

Wild dragons drop filled vials on death. Babies, tamed dragons and Glimmerstones drop none. [Gravecrest](Gravecrest.md) always drops five vials of Necrotic Marrow, regardless of Looting. For other eligible dragons, each Looting level on the killer’s main-hand weapon adds a 15% chance for one extra vial. Blood stacks to 16 by species.

| Small | Medium | Large | Huge | Ancient |
|---|---|---|---|---|
| 1 | 1–2 | 2–3 | 3–4 | 5–6 |

For Prismatic Blood, hold an amethyst shard or amethyst cluster in one hand and a glass bottle in the other. Interact with a Glimmerstone. Each dragon can donate one vial every five in-game days. A successful donation also feeds it.

## Crafting the altar

| | | |
|---|---|---|
| | Amethyst shard | |
| Copper ingot | Diamond | Copper ingot |
| Obsidian | Obsidian | Obsidian |

Right-click the altar. Insert one armor piece on the left and at least five matching vials on the right. Select **Infuse** and take the armor back from the left slot. Each infusion uses five vials and five experience levels in Survival. A full matching set costs 20 vials and 20 levels. Closing the menu returns its contents.

Use leather, copper, chainmail, gold, iron, diamond, Netherite or a turtle shell. Infusion preserves the armor’s durability, enchantments, name, dye and trim. A new infusion replaces the old one. To keep the old blood, use **Extract** first with five Prismatic vials. This removes a non-Prismatic infusion, returns five original vials to your inventory and costs no levels. You can also select **Infuse** to apply Glimmerstone instead.

## Armor powers

Mix pieces for their individual bonuses. Wear four pieces of one blood type to activate its full power. Armor materials can differ.

| Blood | Each piece | Full set |
|---|---|---|
| Stormveil | +5% attack speed | Chain Lightning gives melee hits a 25% chance to arc to up to three nearby hostile mobs for 5 damage each. Cooldown 1.5 seconds. |
| Briarwood | +5% healing received | Regrowth restores half a heart every 4 seconds while standing on dirt, grass blocks, podzol, mycelium, moss, sand or natural Overworld stone. |
| Cindermaw | 15% fire resistance | Infernal Skin prevents fire and lava damage. |
| Stonehorn | 5% physical resistance | Unbreakable grants Resistance II for 5 seconds when injured at 30% health or less. Cooldown 30 seconds. |
| Galewing | +5% movement speed | Windstep halves fall damage. Release jump and press it again in midair to double jump. |
| Rimefang | 15% freeze resistance | Frost Armor applies Slowness II to melee attackers for 3 seconds. |
| Tidebreaker | +10% swim speed | Oceanborn grants underwater breathing and night vision while submerged. |
| Venomquill | 15% poison resistance | Venomous Strikes gives melee hits a 25% chance to poison for 4 seconds. |
| Bogmaw | 10% smaller Slowness penalty | Ambush charges after 1 second of sneaking. Your next melee hit deals 75% more damage. Use within 2 seconds of leaving sneak. |
| Dreadwing | +5% damage at night in the Overworld | Vampirism heals 15% of melee health damage, up to 2 hearts per hit. |
| Doomscale | 10% explosion resistance | Hellfire gives melee hits a 25% chance to inflict 4 seconds of soul fire. |
| Nullwyrm | 10% magic resistance | Void Shift moves you up to 8 blocks along your line of sight. Sneak and press jump. Cooldown 8 seconds. Aim at safe ground. |
| Glimmerstone | +5% maximum health | Prismatic Harmony prevents roughly three quarters of wild dragons from choosing you as a new target. The result is stable per player and dragon. |
| Gravecrest | 5% less damage from undead | Death’s Defiance leaves you at two hearts after a lethal hit. Cooldown 10 minutes. |

## Creative testing

Find the vials in Ingredients and the altar in Functional Blocks. You can also use these commands.

```mcfunction
/give @s draconic_dominion:draconic_infusion_altar
/give @s draconic_dominion:stormveil_blood 5
/give @s draconic_dominion:glimmerstone_blood 5
```
