# Draconic Dominion 1.27.0 | Rare dragons and environmental effects

New dragons, including hatchlings, have a 3.5% combined chance of one cosmetic variation. Each of the seven traits has a 0.5% chance. The same appearance stays through growth, taming and save reloads. Existing dragons without variant data keep their normal look. There is no breeding or trait inheritance in this release.

| DragonVariant | Appearance |
|---|---|
| Normal | Standard species colors and model |
| Albino | Ivory scales, pink highlights |
| Melanistic | Charcoal and midnight violet |
| Metallic | Bronze and gold with bright highlights |
| Iridescent | Animated shifting violet and turquoise |
| OversizedHorns | Horn geometry enlarged by 48% |
| Starwing | Symmetrical midnight blue wings with gold and turquoise markings |
| Heterochromia | One blue eye and one amber eye |

When commands are available, try a specific appearance with `/summon draconic_dominion:storm_dragon ~ ~ ~ {DragonVariant:"Starwing"}`. Replace Starwing with any value above. Empty-hand interactions show a rare dragon's trait. On a tamed dragon the interaction also toggles follow and stay.

## Settings

After launching the profile once, close the game and edit `config/draconic_dominion-common.toml` in your instance. On a dedicated server edit the server's copy. Set `rareVariantsPer10000` to 350 for the default rate or 0 to stop new rare rolls. Use true or false for each effect.

| Setting | Effect |
|---|---|
| freezeWater | Rimefang freezes up to three exposed source water blocks per pulse into vanilla frosted ice. Thawing follows Minecraft light and block tick rules. |
| growPlants | Briarwood advances a nearby crop or sweet berry bush, or grows grass and ferns taller. |
| meltSnow | Cindermaw melts one layer of snow from a nearby patch. Solid snow blocks stay intact. |
| growAmethyst | Glimmerstone encourages amethyst buds to form or grow on budding amethyst. |
| attractLightning | Stormveil draws nearby thunderstorm bolts within 48 blocks. Player-caused bolts and strikes on lightning rods are excluded. |

All five default to enabled and respect mob griefing. Both wild and tamed dragons can affect their surroundings. Redirected lightning can start fires or hurt nearby mobs and players. Disable attractLightning if you keep Stormveil near a build you want to protect.
