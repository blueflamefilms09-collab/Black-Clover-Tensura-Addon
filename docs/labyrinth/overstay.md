# The Overstay Boss: the Juggernaut (7.36.0)

From the owner's dungeon pack (`docs/owner/dungeon_pack/04_BOSSES_part1.md`, section 4), look and numbers approved by the owner ("Build it like this"). A party that stays too long on one Mega-Dungeon floor (1 to 100, both directions) is warned twice and then hunted.

| Minute | Floors 1-50 | Floors 51-100 |
|---|---|---|
| 10 | "The walls are listening." | the same |
| 13 | "Something is coming": heartbeat, ash, a bar that counts down | the same |
| 15 / 14 | the Juggernaut hatches about 40 blocks away | one minute earlier |

- **The timer** belongs to the floor's party. It stands still while everybody is in a safe room, for 2 minutes; one second outside gives one second of that rest back (so stepping out for a moment is no trick). It starts over when the last player leaves by the stairs or a party comes back by them. Logging out does not reset it. Creative and spectator players do not count.
- **The hunt** lasts 6 minutes at most: take the stairs, last, or kill it. It hunts whoever has been on the floor longest (within 30 seconds: the one with the lowest health), never enters safe rooms, the Guardian's hall or the vault, crawls through the walls to a prey that got more than 36 blocks away or that it cannot reach, and never heals. Everybody gone for 30 seconds: it waits in the wall and comes back with the health it had. After six minutes it leaves and the time starts over.
- **Killed:** one Juggernaut Heart (the material that nothing dropped before), and no timer on that floor any more.
- **Strength:** health 3 x the floor's Guardian, hit 1.3 x its hit, its armour (floor 10: about 5,000 and 38). From its spawn egg or the arc command it has the numbers of floor 10. Health above what the attribute allows is taken from every hit instead, as with the Guardian. The dungeon's hit ceiling holds.
- **At half health** it curls up (1 second to curl, 2 seconds in the shell taking a tenth of the damage) and comes back 20% faster. Before that it already runs a little faster than a sprinting player.

| Move | Warning | What it does (share of its hit) | Answer |
|---|---|---|---|
| Rend | 8 ticks | three claw hits in front, 0.6 each | block, step back |
| Antibody Mark | 12 | marks for 10 seconds, +30% damage from it, you glow | break its line of sight before the warning ends |
| Charge | 14, the lane is drawn | 16 blocks straight ahead, 1.2 | step to the side |
| Ash Stomp | 12, a ring of 5 blocks | 0.8 and slow, only who stands on the ground | jump |
| Wall Crawl | 10 | appears behind you, strikes half a second later, 0.6 | turn round, move |
| Spine Shot | 16, a line | five spikes at the farthest player, 0.35 each | cover, or run sideways |
| Rebirth Shell | at half health | see above | get your breath back |
| Immune Frenzy | 30, below 20% health | Rend, Charge and Stomp in a row, then it rests 3 seconds | survive, then hit it |

Spec notes: the pack gives no damage for the spikes (0.35 is ours). The frenzy's warning is 30 ticks instead of 16, because every "ultimate" of this mod's bosses has at least 30.

**Settings:** game rule `animeMultiverseOverstayMinutes` (15, 0 = never; the warnings come at two thirds and thirteen fifteenths of it). Server file `anime_multiverse/labyrinth-mega-depth-server.toml`, section `[noSkipping]`: `overstayBoss` (off switch), `overstayMaxAlive` (6 on the whole server; a party whose time is up waits for a free one, longest wait first). Off in Peaceful.

**Admin** (permission 2): `/multiverse mega overstay status | set <minutes> | summon | clear`.

**Code:** `labyrinth/mega/overstay/` (`OverstayRules` and `OverstayText` pure, `OverstayDirector`, `OverstayData`, `JuggernautBoss`, `JuggernautMoves`, `OverstayCommand`), `mega/enc/HuntSpots` (places to stand), `ZogratisBoss.roams()` (a hunter without an arena). Model: `tools/npc_redo/make_juggernaut.py` and `juggernaut_anim.py`, made by script, not in Blockbench.

**Worst-case cost:** once a second per floor with players on it, a few room lookups; one entity per floor and six on the server; a relocation tries at most 48 places and only every 5 seconds; no chunk is loaded, no block changed. During the last two minutes one sound and one particle packet per player every 2 seconds. A move sends at most 8 foe queries and a few particle packets to nearby players. Drawing: one entity model of 8,352 vertices with its glow, like the other arc bosses.

**Self-tests:** `mega.overstay_boss`, `mega.overstay_timer`. **Test:** `OverstayTimerTest`.

**Not in yet:** hunters for floors above 100. When escape rooms and hidden rooms exist, their time must not count.
