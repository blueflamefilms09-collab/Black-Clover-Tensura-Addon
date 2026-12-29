# CC Goku: the boss that grows with you

For the Claude that builds Multiverse of Anime. Everything about today's boss was read from the 6.68.0 jar. If your version is newer, check the names first.

## Prompt to start with

> Read `CC_GOKU_BOSS.md`. Build it on top of the Goku boss that is already in the mod (`arc/goku`). Delete nothing, keep all ids, put it behind the setting `ccGoku`. Add no new dependency. Work in the order of "Steps". Show the owner a picture of each new form and wait for his yes. Run the tests, then try it in the game with a weak and a strong player.

## What the owner asked for

- CC Goku, with all his forms and all his abilities.
- 100 million EP by default. He grows with the player. His EP goes up with every form.

"CC" is short for Capsule Corp. It is the fans' name for the main Goku of *Super Dragon Ball Heroes*, not Xeno Goku.

- **Double the player's EP** (`ccPlayerMultiplier` = 2.0). The owner decided this.
- The strongest boss of the whole mod. All others below him, unless their lore says otherwise.
- **100 times stronger than the strongest bosses of base Tensura, TR Nightmare and Tensura More Skills**, with all his abilities scaled to it. See "100 times stronger".

## What is wrong today

| | Today | With this file |
|---|---|---|
| EP in Base | 1 billion | 100 million, or twice the strongest player if that is more |
| Last form | 10 billion | 10 times his Base EP |
| Health and damage from EP | stop growing at about 630,000 EP (`epCap` 8) | never stop |
| Forms | 11 | 14 |
| Attacks | 8 | 24 |

Health and damage are the big one: for a player with 1 million EP and one with 1 billion EP, his health and damage are the same today.

## The EP rule

`Base EP = the larger of 100 million and 2 x the strongest player's EP`

- The strongest player within 64 blocks counts, as `GokuBoss.scan` reads it today (`TensuraBridge.maxEp`). More players do not add EP; they add health as today (`perPlayerBonus`, 35 % each).
- He reads it at the start and every 100 ticks. During a fight it only goes up (`held`). When the fight is over he forgets it.
- Nobody near: 100 million.
- Every form multiplies the Base EP, see the next table.
- Write the EP with `EnergyHelper.setBaseMaxEP`, as `applyEp` does. It splits the number into half magicule and half aura.

| Strongest player | Goku, Base | Goku, last form |
|---|---|---|
| 1 million | 100 million | 1 billion |
| 50 million | 100 million | 1 billion |
| 100 million | 200 million | 2 billion |
| 1 billion | 2 billion | 20 billion |
| 10 billion | 20 billion | 200 billion |

## Forms

EP in millions. "Damage" is times his Base damage. All new numbers are at least as high as today's.

| No. | Form | EP x | Default EP | Player with 1 billion | Damage x | From health | 
|---|---|---|---|---|---|---|
| 0 | Base | 1.0 | 100 | 2,000 | 1.00 | full |
| 1 | **NEW** Kaio-ken | 1.2 | 120 | 2,400 | 1.40 | 92 % |
| 2 | Super Saiyan | 1.5 | 150 | 3,000 | 1.75 | 85 % |
| 3 | Super Saiyan 2 | 1.8 | 180 | 3,600 | 2.10 | 78 % |
| 4 | Super Saiyan 3 | 2.2 | 220 | 4,400 | 2.60 | 70 % |
| 5 | Super Saiyan God | 2.7 | 270 | 5,400 | 2.90 | 62 % |
| 6 | Super Saiyan Blue | 3.3 | 330 | 6,600 | 3.30 | 54 % |
| 7 | Blue Kaio-ken x10 | 4.0 | 400 | 8,000 | 4.00 | 46 % |
| 8 | **NEW** Blue Kaio-ken x20 | 4.8 | 480 | 9,600 | 4.30 | 38 % |
| 9 | **NEW** Blue, Universe Tree Power | 5.8 | 580 | 11,600 | 4.60 | 30 % |
| 10 | Ultra Instinct Sign | 6.8 | 680 | 13,600 | 4.90 | 22 % |
| 11 | Perfected Ultra Instinct | 8.0 | 800 | 16,000 | 5.20 | 14 % |
| 12 | True Ultra Instinct | 9.0 | 900 | 18,000 | 5.60 | 7 % |
| 13 | Mastered Ultra Instinct | 10.0 | 1,000 | 20,000 | 6.00 | 2 % |

- With `formBars` on, each form has its own bar, as today. Then "from health" does not matter. 14 bars instead of 11 make the fight longer: set `formBarShare` to 11/14 of its value in this mode.
- The wait before a new form (`MIN_DWELL`) and the 40 ticks of powering up stay.
- **Looks of the new forms**, no new model needed:
  - Kaio-ken: the Base skin, red flame aura, light red over the body.
  - Blue Kaio-ken x20: the Blue skin, a red flame outside a blue one, stronger shaking than x10.
  - Universe Tree Power: the Blue skin, golden lightning and bits of golden light rising.
- `SaiyanForms` already has `kaioken`. The other two new ids are only for the boss: put them into `GokuLadder.EXTRAS`, like `mastered_ultra_instinct`. Do not give them to players.
- Old worlds save his form as a number. Change it once with `CcGokuRules.fromOldIndex`, and save a mark that it was done.

**Icons:** this boss needs none now. If you make one (drop, skill, boss bar), it is animated. **Every icon is animated**, even if it only moves a little. The owner wants this for all icons, also later ones.

**Left out on purpose:** Super Saiyan 4 and its Limit Breaker belong to Xeno Goku in Heroes. The Berserk forms are Goku under evil control; pictures of Blue Berserk are in `images/`, if the owner wants them.

## Health and damage

Use `CcGokuRules.curve(baseEp)` in the place of `GokuBossMath.epCurve(ep, epCap)`, with the weights of today (0.6 for health, half of it for damage). Give it the **Base** EP. The form is already in "Damage x"; counting it twice makes him far too strong.

| Strongest player | Health today | Health new | Damage today | Damage new |
|---|---|---|---|---|
| 1 to 50 million | 5.2 | 8.3 | 3.10 | 4.66 |
| 100 million | 5.2 | 8.7 | 3.10 | 4.84 |
| 1 billion | 5.2 | 9.9 | 3.10 | 5.44 |
| 10 billion | 5.2 | 11.1 | 3.10 | 6.04 |

These are factors before the preset, Omega and the other settings. Up to 25 million EP the curve is the same one players have. After that a player's own bonus stands still at 12 and Goku's goes on slowly: +2 for every ten times more EP.

**Still fair:** one hit never takes more than `maxHitPercent` (30 %) or, with Omega, 50 % of a player's health. Keep both limits, and call them last.

These factors no longer decide his strength alone: the next part sets how much he must be worth at least.

## 100 times stronger

The strongest numbers of the bosses in the three mods, read from their jars (Tensura 2.0.1.4 and 2.0.1.5, TR Nightmare 1.0.6.1 and 1.0.6.6, Tensura More Skills 0.0.5 and 0.0.5.2):

| | Strongest boss | Its value | Goku in Base | Last form |
|---|---|---|---|---|
| Health | Avalon Novari (More Skills); Veldanava (TR Nightmare) has 99,999 | 100,000 | 10 million | the same |
| Spiritual health | Beretta (More Skills) | 260,000 | 26 million | the same |
| Attack | Zeldris (TR Nightmare) | 600 | 60,000 | 360,000 |
| EP | Veldanava (TR Nightmare) | 100 million | 100 million | 1 billion |

Base Tensura is far below: at most 3,000 health, 100 attack, 1.6 million EP. Armour: give Goku at least 255 and toughness 520, the highest of those bosses, so that the health can be compared.

**EP stays at 100 million** by default, because the owner asked for that number. The 100 times is in health, spiritual health and damage. If he wants it in the EP too, set `ccBaseEp` to 10 billion; nothing else has to change.

All of it still grows with the player:

| Strongest player | Health | Spiritual health | Attack, Base | Attack, last form |
|---|---|---|---|---|
| 1 million | 10.0 million | 26.0 million | 60,000 | 360,000 |
| 100 million | 10.4 million | 27.1 million | 62,326 | 373,953 |
| 1 billion | 11.9 million | 30.9 million | 70,051 | 420,305 |
| 10 billion | 13.3 million | 34.6 million | 77,776 | 466,657 |

**Do not write 10 million into `MAX_HEALTH`.** Tensura cuts it at 10,000 (`tensura/entity/attribute_config.toml`, `maxHP`), and TR Nightmare 1.0.6.6 lifts that to 100,000. So the 30,000 health he has today can already be cut off. Do not change the limit, it is for every player and creature. Instead:

1. His real health stays as it is now.
2. `toughness(targetHealth(...), getMaxHealth(), bars)` says by how much every hit on him is divided. `bars` is the number of form bars he really goes through, or 1 without `formBars`: the 10 million are for all bars together.
3. Divide in one place only, before `BossBudget`, for normal, true and spiritual damage. No kind of damage may go around it. For spiritual damage use `RIVAL_SPIRIT` and his real spiritual health.
4. Preset, `healthMultiplier`, `damageMultiplier` and `playerFactor` go on top of the target. Do not also multiply by `healthFactor` and `damageFactor`, or it counts twice. Leave out the limits 400, 120, 96 and 48 here.
5. Damage: `targetAttack` in the code of the hit, not in the attribute `ATTACK_DAMAGE` (limit 10,000). Each move takes it times its "Hit" from the table below.

**He must stay beatable:**

- `maxHitPercent` and the column "At most of a player's health" stay, and come last. With 60,000 attack nearly every hit reaches its limit, so for players **that column is now his real damage**. Without it every touch would kill.
- Followers, tamed and summoned creatures of players get the same limit. Otherwise he wipes out a whole army with one wave.
- "Hit him for 5 %" (Spirit Bomb) and "4 %" (last Spirit Bomb) count the damage **before** it is divided, against his real health. Otherwise nobody can ever break them.
- `BossBudget` (6 % of his health each second) stays.
- He heals as a share of his real health, as today. If he heals faster than a strong group hurts him, the fight never ends: try that in the game.

**How long the fight is**, without pauses, misses or healing:

| Damage per second, all players together | Time for 10 million |
|---|---|
| 1,000 | 2 hours 47 minutes |
| 5,000 | 33 minutes |
| 20,000 | 8 minutes |

That is what 100 times means. If it is too long, the owner can lower `ccStrength`; 20 makes it five times shorter. Do not lower it without asking him.

## Attacks

Full list for the code: `data/moves.json`, with the folder of the pictures for each move. "Hit" is times one punch of his current form. The last column is how a player beats it. Every attack must have its warning on the ground or in the air (`Tells`).

| Move | From form | Hit | At most of a player's health | Wait | What | How to beat it |
|---|---|---|---|---|---|---|
| Combo | base | 1.0x | 10 % | 3 s | Five quick punches and a kick. | Step back; block the last kick. |
| **NEW** Ki Blast Barrage | base | 0.5x | 4 % | 8 s | Twelve small balls of light from both hands. | Run sideways. |
| Solar Flare | base to super_saiyan_3 | 0x | 0 % | 25 s | White flash, 3 s blind for all who look at him. | Look away. |
| Destructo Disc | base to super_saiyan_3 | 1.8x | 18 % | 14 s | A thin disc that flies out and comes back. | Jump or crouch, twice. |
| Kamehameha | base | 2.5x | 25 % | 14 s | Long blue beam. He says the words while charging. | Leave the line, or hide behind a thick wall. |
| Afterimage Cage | kaioken | 1.4x | 14 % | 22 s | Copies of him stand around you, then he slams down. | Run out between two copies. |
| Kaio-ken Attack | kaioken to super_saiyan_3 | 1.8x | 18 % | 16 s | Red rush. Costs him 2 % of his health. | Dodge at the last moment; he stands still for 1 s. |
| Instant Transmission | super_saiyan | 1.2x | 12 % | 10 s | Two fingers on his head, then he is behind you. | Turn around when he vanishes. |
| **NEW** Explosive Wave | super_saiyan | 1.2x | 12 % | 18 s | A dome that pushes all away and deletes arrows. | Get 10 blocks away. |
| **NEW** Super Kamehameha | super_saiyan_2 | 3.2x | 30 % | 24 s | Twice as wide; he turns slowly while firing. | Run around him, faster than he turns. |
| **NEW** Dragon Fist | super_saiyan_3 | 3.5x | 32 % | 35 s | One punch; a golden dragon winds around the target and lifts it. | He pulls back his fist for 1.5 s: dodge sideways. |
| Spirit Bomb | super_saiyan_3 | 4.5x | 45 % | 60 s | 8 s charge over his head, then a slow giant ball. | Hit him for 5 % of his health and it breaks. |
| **NEW** God Bind | super_saiyan_god | 0x | 0 % | 30 s | Holds one player in the air for 2 s. No damage. | Any friend who hits him frees you. Alone: 1 s only. |
| **NEW** Energy Landmine | super_saiyan_god | 1.5x | 15 % | 28 s | Six small lights on the ground, for 15 s. | Watch the ground, or shoot them. |
| **NEW** God Kamehameha | super_saiyan_blue | 3.8x | 34 % | 28 s | Cyan beam; ignores 30 % of armour. | Leave the line. |
| **NEW** Instant Kamehameha | super_saiyan_blue | 3.2x | 30 % | 32 s | Charges, vanishes, fires right next to you. | Move the moment he vanishes. |
| **NEW** Kaio-ken Kamehameha x10 | super_saiyan_blue_kaioken to super_saiyan_blue_kaioken_20 | 4.2x | 38 % | 34 s | Blue beam in a red flame. Costs him 3 % of his health. | After it he cannot move for 3 s: your best chance. |
| **NEW** Kaio-ken x20 Rush | super_saiyan_blue_kaioken_20 to super_saiyan_blue_kaioken_20 | 4.0x | 36 % | 30 s | Nine hits from all sides in 2 s. Costs him 5 % of his health. | Block, keep your back to a wall. |
| **NEW** Extreme Kamehameha | super_saiyan_blue_universe_tree to super_saiyan_blue_universe_tree | 4.6x | 42 % | 40 s | A storm of punches, then a giant beam full of golden lightning. | Dodge the first punch and no beam follows. |
| **NEW** Universe Tree Ball, Big Bang | super_saiyan_blue_universe_tree to super_saiyan_blue_universe_tree | 4.8x | 45 % | 70 s | A small ball in one hand grows huge and explodes. | 5 s to leave the bright ring (24 blocks). |
| **NEW** Hakai | super_saiyan_blue | 0x | 0 % | 45 s | Wipes out one summoned creature. Never a player, pet or boss. It goes home and can be called again after 60 s. | Hit him while the purple ball forms (2 s). |
| **NEW** Ultra Instinct Counter | ultra_instinct_sign | 1.6x | 16 % | 4 s | Dodges and hits back. | Area attacks always hit him, and he dodges only a few times in a row. |
| **NEW** Sliding Kamehameha | perfected_ultra_instinct | 4.8x | 45 % | 36 s | He slides through your beam towards you with his own in his hands, then fires. | Stop firing and dodge. |
| **NEW** Universe 7's Spirit Bomb | mastered_ultra_instinct | 5.0x | 50 % | 90 s | Once a fight, below 10 % health. 12 s charge, fills the arena. | Break the charge with 4 % damage, all together. |

- He uses at most one attack with a wait of 30 s or more every 12 s.
- Moves that cost him health (Kaio-ken) are his weak spot. Keep them.
- The Spirit Bombs can always be broken. Nobody near to help: 3 % damage is enough instead of 5 % or 4 %.
- God Bind and Hakai never work on the same target twice within 60 s.
- What he has anyway: flight, ki sense, learning your kind of damage (adaptation). These exist today.
- The setting `noPoolTheft` stays: he takes no magicules, aura or skills.

## Strongest boss of the mod

The owner decided: **Goku is the strongest boss in the entire mod. Every other boss scales below him, unless its own lore says otherwise.**

**EP.** Every other boss gets at most 90 % of Goku's Base EP: `CcGokuRules.otherBossEp`. Goku's Base EP is worked out with `baseEp` for the strongest player there, also when no Goku is in the world.

- Put it at the end of `BossEpScale.applyAtSpawn`. Today's shares stay: Sinbad 0.6 of the player's EP, others 0.4, Kakashi 0.3, Goku 2.0. Only a boss that would get too close is held back, for example with `epStrictness` 5.
- Today only `ArcSpawner` calls `applyAtSpawn`. Call it for bosses that spawn in another way too (altars, eggs, commands, labyrinth, events).

**Health and damage.** Goku is lifted, no boss is made weaker: `CcGokuRules.aboveOthers`, at least 1.25 times the strongest other boss.

- **There is a hole today.** `GokuOmega.rivals()` only reads `ArcRoster.bosses()`. These are not on that list: Lucius (4,800 health), Dante, Vanica, Zenon, Devil Avatar, Goliath, Charybdis Spawn, God of Order, Floor Warden and the labyrinth guardians (Vecna, Tiamat, Asmodeus, Bahamut and so on). With 30,000 health and 40 attack before scaling he is probably above them already (Lucius has 4,800 and 22), but nothing checks it.
- Read all boss entity types of the mod, not only the roster. Count what makes them stronger: the x3 for Black Clover bosses, party size, and the floor of the labyrinth.
- Compare his Base form with their strongest phase.

**Lore list.** Setting `strongerThanGoku`, a list of boss ids, **empty** at the start. Of the bosses in the mod now, none clearly stands above this Goku in its own story. Never add one without asking the owner.

**Test:** go through all bosses, with a player of 0, 1 million, 1 billion and 100 billion EP. It fails if a boss that is not on the list has more EP, health or damage than Goku. A new boss is then checked by itself.

## Settings

Use new names. A server that has run the mod keeps its old `epStart` of 1 billion in its file, so a new default there would change nothing.

| Setting | Default | What |
|---|---|---|
| `ccGoku` | true | false = exactly the Goku of before, with `epStart`, `epEnd` and 11 forms |
| `ccBaseEp` | 100000000 | lowest EP in Base |
| `ccPlayerMultiplier` | 2.0 | times the strongest player's EP, 0.1 to 10 |
| `ccStrength` | 100 | how many times stronger than the strongest bosses of the three mods, 1 to 1000 |
| `strongerThanGoku` | empty | ids of bosses that may be stronger than him, because of their lore |
| `ccNewMoves` | true | the 16 new attacks |

`epRewardCap` (500,000) stays. Without it his higher EP would give the winner far too much.

## Steps

1. Put `CcGokuRules.java` into `arc/goku` and the test into the self-tests.
2. Settings. Then `applyEp`, `spawnBase` and `smartTarget`: with `ccGoku` use `baseEp`, `held`, `formEp`.
3. `applyScaling`: `curve` in the place of `epCurve`. Then the 100 times: `targetHealth`, `toughness`, `targetAttack`.
4. The ladder with 14 forms, the change for old worlds, sounds and looks of the three new forms.
5. The 16 new attacks, a few at a time. Each one with warning, limit and test.
6. All other bosses below him: the limit for their EP, the full list for health and damage, the test.
7. In the game: a player with 1 million EP, one with 1 billion EP, and two players together. Write down how long each fight takes and tell the owner.

## What was checked

- `CcGokuRules` compiled against the 6.68.0 jar, 5,842 checks passed: never under 100 million, always at least double, every form has more EP and damage than the one before, never weaker than today, at least 100 times the health, spiritual health and attack of the strongest bosses of the three mods whatever the game's health limit is, every other boss has less EP, old form numbers are right, silly numbers do no harm.
- **Not checked:** nothing was run in Minecraft. The attacks are designed, not coded. The numbers of the attacks are first values and need a fight.
- His Heroes forms: God, Blue, Blue Kaio-ken x20 and Ultra Instinct are in Wikipedia's episode list; Universe Tree Power and its two attacks are in the Dragon Ball wiki. True Ultra Instinct is from the manga; it stays because your boss has it. The form multipliers are mine, not from the series.
- The pictures in `images/` are only to look at. Never put them into the jar. More of them: `goku_part1of2.zip` and `goku_part2of2.zip`, sent earlier.
