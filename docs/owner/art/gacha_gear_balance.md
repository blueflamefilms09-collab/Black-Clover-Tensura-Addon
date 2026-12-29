# Balance review: the follower weapons, armour, recipes and drops (ART-2)

Method: compared with what the mod already has (`GradeDamage`, `BossDropCatalog`, `BossCoreItems`, vanilla), by reading the numbers; nothing was played in a game, so every figure is a paper estimate. Changed values are marked CHANGED, the rest stand.

## Weapons (all registered as grade 3 = "unique", damage range 90 to 115 by weapon type, `WeaponGrades`)
| Weapon | Class | Tooltip damage | Attack speed | Verdict |
| --- | --- | --- | --- | --- |
| Emberwake Staff | staff (0.45) | 101 | -2.7 | OK: same row as the other unique staffs and as the Black Clover grade 3 katanas |
| Rimefang Dagger | dagger (0.00) | 90 | -1.6 (fast) | OK: lowest of the range, made up by speed and its two-hands use by the Winterfang |
| Starless Orrery | staff | 101 | -2.7 | OK |
| Sanguine Regalia | longsword (0.50) | 102.5 | -2.4 | OK |
| Brokenbond | whip (0.20) | 95 | -2.6 | OK |
| Veilbow | bow (0.50), 900 durability | ranged | vanilla draw | OK (vanilla bow 384; relic bows vary) |
| Bastion Aegis | shield (0.20), durability 1200 -> 800 CHANGED | n/a | n/a | 1200 was above every shield here (vanilla 336); 800 keeps it the sturdiest without being unbreakable |
Cards: the UR followers (Ember Archmage, Winterfang) and the SUR followers (the other five) all give a grade 3 weapon. That keeps every one of them craftable at the same price; if the owner wants the SUR weapons stronger they should become grade 4 (legend, 130 to 175) in `WeaponGrades` AND get a harder recipe (a second nether star or a sworn follower gift). Left at 3 on purpose.

## Armour (defence points helmet / chest / leggings / boots, toughness)
Reference: iron 15, Trophy Plate 16 (3/6/5/2, trophies only), diamond 20, netherite 20 (toughness 3), Lucifero 21 (4/8/6/3, 3.5, drop only), Boss Core Aegis 24 (4/9/7/4, 4, kb 0.1, the heaviest).
| Set | Was | Now | Why |
| --- | --- | --- | --- |
| Cinder Regalia, Starweaver Vestments, Imperial Veil (robes) | 15 (2/6/5/2), t1.5 | 17 (3/7/5/2), t2.0 CHANGED | 15 was iron level for a netherite-priced recipe, worse than the trophy-only Trophy Plate; still the lightest tier, their value is the engravings |
| Fenrir Bindings (cuffs and braces) | 13 (2/5/4/2), t1.0 | 16 (3/6/5/2), t1.5 CHANGED | now equals the Trophy Plate; it keeps the lowest toughness |
| Frost Hunter Gear | 19 (3/7/6/3), t2.0 | 20 (3/8/6/3), t2.5 CHANGED | diamond-level medium tier, a little below netherite toughness |
| Crimson King Regalia | 20 (3/8/6/3), t3 | unchanged | equals netherite, matches its price |
| Bastion Plate | 24 (4/9/7/4), t4, kb 0.1 | 22 (4/8/7/3), t3.5, kb 0.1 CHANGED | it equalled the Boss Core Aegis, the top set, while being craftable; now above Lucifero and below the Aegis |
Durability factor 38 (netherite 37, Lucifero 40) and the enchantability values stand.

## Recipes (shapeless)
Armour piece: helmet 3 trophies + 1 netherite, chest 6 + 2, leggings 5 + 2, boots 3 + 1, plus one theme item; a set is 17 trophies + 6 netherite + 4 theme items. A trophy drops 1 to 2 per boss kill, so a set is about 11 kills of the right bosses' trophies (any trophy counts) and 6 netherite ingots (about 24 ancient debris): the netherite is the real gate, as for netherite gear. Weapon: 4 trophies + 2 netherite + a nether star (a Wither kill): the star gates the weapons above the armour. Verdict: OK for the light and medium sets, cheap for Bastion Plate (the heaviest) but its points were lowered; no change to the recipes.

## Drops (7 bosses; each pays its weapon at 6% and each piece of its set at 4%)
Expected kills for one specific piece: 25 (4%) and 17 for the weapon (6%); the whole set (four pieces) about 52 kills; weapon and set about 70. Crafting is far cheaper in kills than waiting for drops, so the drops are a lucky bonus, not the route. A kill drops at least one of the five gear rows about 1 time in 5 (1 - 0.96^4 * 0.94 = 0.20). The framework caps (6 stacks a kill, first-kill ledger, `chanceScale`) stay. Verdict: OK; if the owner wants the drops to matter, raise the pieces to 8% (about 13 kills each) in `tools/gen_gacha_gear_recipes_drops.py`.

## Still unknown (needs a game)
Real attack feel of the staffs and whip with Better Combat, whether Brokenbond's reach as a whip fits, how the follower weapons trade with their followers' own damage (`FollowerStatRules`), and the value of the engravings per set.
