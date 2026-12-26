# Threat Match (7.27.0)

**What it is:** step 2 of `docs/owner/handoff/dungeon_difficulty_research.md`. Before it, nothing in the dungeon compared a player's power with the floor. It only goes up, and a player at or below 20,000 EP is never matched on any floor (`ThreatMatchTest` pins that for floors 1 to 1000 on both roads).

**The rule** (`labyrinth/mega/enc/ThreatMatch`, pure):
- power of a player = `min(12, 1 + 2.5 x (log10 EP - 3))` x the late-game factor of their magicule: the parts their spell damage already uses. Magicule never counts for more than the EP.
- power of a party = half the strongest + half the average (the same party as the shared loot, within its `shareRadius`, at most 8).
- a floor expects the power of `max(1,000 x floor, 20,000)` EP. `r` = power / that.
- when `r > 1`: monsters last `min(8, 1 + 0.7 x (r - 1))` times longer (party `r`), hit `min(2, 1 + 0.15 x (r - 1))` times harder (`r` of the player who is hit), give `0.5 x (toughness - 1)` more loot rolls, and get the mind of the floor where the party would be a fair fight, at most 2 levels above their own.

| Player | Floor 1-10 | Floor 50 | Floor 100 | Floor 500 |
|---|---|---|---|---|
| 20k EP | x1 / x1 | x1 / x1 | x1 / x1 | x1 / x1 |
| 100k EP | x1.91 / x1.20 | x1.26 / x1.06 | x1 / x1 | x1 / x1 |
| 1M EP | x3.86 / x1.61 | x2.42 / x1.30 | x1.84 / x1.18 | x1.16 / x1.03 |
| 10M EP | x6.55 / x2.00 | x4.02 / x1.65 | x3.01 / x1.43 | x1.81 / x1.17 |

(monster toughness / monster damage, magicule equal to EP)

**Where it runs** (`ThreatMatchEvents`): on the incoming-damage event, last, right before the single-hit limit (`DungeonHitCap`). A player's hit on a monster is divided by the match; a monster's hit on a player is multiplied. The plan raised the monster's health instead; that was not done because several rules of the mod read 300 or more health as "this is a boss", and because a raised bar would slow a weaker stranger hitting the same monster.

**Not matched:** bosses, wandering bosses, servants and followers, anything outside the Mega-Dungeon, damage that ignores invulnerability.

**Settings:** `anime_multiverse/labyrinth-mega-depth-server.toml`, section `[threatMatch]`. Game rule `animeMultiverseThreatMatch`.

**Admin** (permission 2): `/multiverse mega balance threat [player] [floor]`; `/multiverse mega balance expect <ep> <floor>` includes the match.

**Cost:** no tick handler, no packet, no entity. Per hit in the dungeon a few logarithms and at most one map read; a party's power at most once a second per attacking player.

**Limits:** gear is not counted. A Vital Strike or another hit worth a share of the monster's health is divided too. The better mind is not saved: a monster whose chunk reloads gets it again at the next hit. Hits by a summon count for its owner only when the summon names its owner (tamed animals, the Summoner's creatures, relic summons).
