# Extra drops: recipes and Tensura coins (5.13.0)

Owner request: there are a lot of extra drop items; either give them crafting recipes or drop the drops and use regular Tensura drops such as coins.

## What was audited
Data drops (`boss_drops/*.json`: 23 bosses, `loot/roster.json`, `loot_table/**`, `loot_modifiers/*`) and the Java drops (anime loot modifier, Luck loot, Beast Will / Mana / Socket cores, relic loot, boss signature drops). Nothing was seen in a running game.

## Verdict per family
| Drop | Before | Now |
| --- | --- | --- |
| 24 monster parts (goblin ear ... venom sac) | drop, used by recipes (2 by the anvil) | KEPT as drops |
| 19 meals / tonics / elixirs | drop only, no recipe | NEW recipes (`loot_<id>.json`); drops paid as coins (setting) |
| 8 weapons, 8 armour pieces, 8 trinkets | drop, had recipes | drops paid as coins (setting); recipes KEPT |
| boss trophies (23) | drop, Trophy Plate recipes | KEPT |
| Lucifero armour | boss one-of-one drop | KEPT |
| Tensura coins | drop | KEPT (this is the replacement) |
| relics, Beast Will / Mana / Socket cores, Luck armour roll, chest tables | drop | KEPT (not extras: separate systems; the owner may ask to change them) |

## The setting
`anime_multiverse/labyrinth-loot-server.toml`, `[loot] extrasAsCoins = true`. False restores the old drops. Value of one replaced roll in bronze coins (100 bronze = 1 silver): food `12 + 8 * band`, gear `(60 + 20 * band) * rarity sell factor`, band 0..20, see `ExtraDropRules`. If Tensura's coin items are missing the item drops as before.

## Cost (rule 11)
Server only, on a kill by a player that already rolled the table: no new entities beyond the existing stacks, at most 4 coin stacks per kill, no tick work, no packet.
