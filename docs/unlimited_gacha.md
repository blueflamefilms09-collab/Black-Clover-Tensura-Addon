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

## Not in this release (asked, planned next)
Octuple relics per rarity, 30 followers with custom unique skills (witch with big magic, tasks), unique weapons and armour, better armour models, Tensura subordinate bridge (needs the Tensura jar API), monster-level system like Elite Tensura, full per-dimension mana density system, Card Seal, Moirai/Norn/Ananke tiers, Fate Spark.
