# Unlimited Gacha (6.11.0, phase 1)

Unique skill `unlimited_gacha`: modes Roll (tap one, sneak ten), Summon (the card picked in the Collection, or recall it), Collection (screen), Recall all.
Design source: `docs/research/gacha/05_tensura_skill_design.md` (numbers are the dossier's SUGGESTION values; tune in `GachaRules`).

## What is in
- Rarity ladder E, N, R, SR, SSR, SSSR, UR, SUR, EX; rates at density 6 are the dossier's (sum 10000); mana density 1..6 caps the top rarity (surface R, caves SR, deepslate SSR, deep dark/Nether SSSR, End UR, Linked Worlds / Mega-Dungeon EX). Over the cap = Error.
- Pity: UR hard at 60 (density 5+), SUR soft from 150 and hard at 200 (density 6), ten-roll guarantees SR where the place allows it.
- Cost 2% max magicule per single roll (ten = 9), 10 s / 60 s cooldown, 100 rolls a day (real UTC day), all decided on the server.
- Items: pulled from the whole item registry of this mod, Tensura and vanilla, grouped by the items' own rarity (N common, R uncommon, SR rare, SSR and up epic; E junk). Any new relic joins automatically.
- Followers: 16 original characters, single-S (SR) up, levels 70..9999, EP clamp 50% of the owner's EP, caps 1 UR+ / 3 lower / 4 total per player, 60 per server. Orders Follow / Guard / Assist / Stay. A fallen follower recovers (2 to 30 min). Followers are stored on logout and come back on login, and follow across dimensions.
- Duplicates: UR and SUR give stars (+10% HP and damage, max 5), others Fate Shards.

## Worst-case cost
Per roll: one registry lookup (pool built once), at most 10 results per packet, 1 view packet. Follower upkeep: one pass per second per holder over at most 4 entries, at most 2 respawns per pass. Follower AI: one goal, a target check every 10 ticks, no world scan, no projectile entities. Client: player model + at most 1 quad per follower. Server max 60 followers.

## The new menu (7.46.0)
`client/gacha/menu`: `GachaMenuScreen` (game half: input, packets, sounds) draws `GachaPages` (pages and the show) with `GachaInk` (brushes) on a `GachaCanvas`; `GachaWish` is the pure timeline (tested by `GachaWishTest`). The picture sheet, the letters (Cinzel, SIL OFL) and `GachaMenuAtlas` come from `tools/gacha_ui/bake.py`, the sounds from `tools/gacha_ui/sounds.py`.
Look at it without the game: `tools/gacha_ui/GachaPreview.java` (the commands are at its top). In the game: commit token `[clientshot] [shot-gacha]`, or `/multiverse gacha show <player> <0-8>`. Self-test `gacha.menu` sends every prize through the packet.
Worst case: about 3,500 quads per frame, at most one card picture read per frame, only for the player with the menu open; asks to the server at most two per second; a roll packet carries at most ten item stacks.

## Not in this release (asked, planned next)
Octuple relics per rarity, 30 followers with custom unique skills (witch with big magic, tasks), unique weapons and armour, better armour models, Tensura subordinate bridge (needs the Tensura jar API), monster-level system like Elite Tensura, full per-dimension mana density system, Card Seal, Moirai/Norn/Ananke tiers, Fate Spark.


## Two stages: the weak Unique and the unbound Ultimate (lane KIT-A, on the owner's word)
Pure table: `gacha/GachaStageRules` (tested by `GachaStageRulesTest`, self-test `gacha.stage`). The server decides the stage from the skills the player holds (`GachaService.stage`).
| | Unique (weak, "garbage") | Ultimate (unbound, `unlimited_gacha_ultimate`) | Old single stage (setting `gachaStages=false`) |
|---|---|---|---|
| Best draw | SR (setting `gachaUniqueCeiling`, default 3); higher rolls become Error | whole ladder, up to the mana density cap | whole ladder |
| Roll price | x2 (setting `gachaUniqueCostMult`); ten-roll = 10 rolls | x1; ten-roll = 3 rolls | x1; ten-roll = 9 rolls (as before) |
| Rolls a day | 30 | 200 | 100 |
| Followers out | 2 (1 high rank) | 6 (2 high, 4 low) | 4 (1 high, 3 low) |
| Follower power | owner EP share x0.6 | x1.5 | x1.0 |
Evolution: `SkillEvolution` appends `unlimited_gacha -> unlimited_gacha_ultimate` (mastered Unique plus the server's minimum EP, the existing rule). Rolling gives mastery (`gachaMasteryPerRoll`, default 5 per roll) so the Unique can actually be mastered; `/skilltest mastery <player> unlimited_gacha max` skips it for testing. Existing saves keep working: the Unique stays registered under its id and plays at the weak numbers (soften with `gachaUniqueCeiling`, or switch the stages off); collections, trust, stars and followers are keyed by player, not by skill, so nothing is lost on evolution (a UR owned from before can still be commanded, one at a time, at the weak stage).
UI: the collection screen is unchanged; the stage is named in the action bar when the Collection opens (a stage label in the screen itself would be a UI change for main). Icon: `textures/skill/unlimited_gacha_ultimate.png` is the staged 32 px picture (`textures/gui/skills/unlimited_gacha_ultimate_32.png`); no animated strip (the shared icon index is a 121-icon manifest test). Cost (rule 11): one extra skill-list lookup per roll or summon, no new packets, no per-tick work.
