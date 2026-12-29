# Realm Gates (5.33.0): the Witches' Forest and the Hidden Sea Temple

**Why.** The quest book's Arc 6 (The Witches' Forest) and Arc 7 (The Underwater Temple) only had placeholder quests; there was no place to go. This adds the two places as permanent dimensions and two ways in.

| Part | Status |
|---|---|
| Dimensions `anime_multiverse:witches_forest`, `anime_multiverse:sea_temple` | NEW |
| Tears in forest and ocean biomes (little rifts, short-lived) | NEW |
| Gate Sigils (player-made portals) | NEW |
| Witch Queen (boss file on the Guardian's fight) | NEW |
| Spawn of Charybdis in the temple | KEPT boss, NEW home |
| Rift pockets, Mega-Dungeon, quest book | KEPT |

## How a player uses it
- **Find a tear:** walk through forests and oceans. About every three minutes the world rolls once; a tear shimmers 10 to 22 blocks away for five minutes. Step into it.
- **Make a gate:** craft a Witch Gate Sigil or a Tide Gate Sigil, ring eight dark oak logs (Witches) or prismarine bricks (Sea) round a block and touch the middle block with the sigil. A gate opens for ten minutes.
- **Come home:** a glowing pad in every realm carries you back to where you left.
- **Bosses:** the Witch Queen sits in her hall, north of the village plaza; the Spawn of Charybdis lairs on the temple's northern dais. Each stands again an hour after it fell. Their deaths grant the arcs' boss advancements.

## Numbers (all in `RealmRules`, tested)
Tear life 6,000 ticks, gate life 12,000, at most 24 tears, one roll per player per 3,600 ticks (chance 0.35), tears at least 48 blocks apart, enter radius 1.6, build at most 60,000 blocks. Settings in `anime_multiverse/realms-server.toml`.

## Worst-case cost (rule 11)
Per second: at most 24 tears, one particle burst each, one distance check per tear and player. Per player per 3 minutes: one roll. Per realm per 5 seconds, only with a player inside: one boss check. Once per world per realm: one build (about 20 chunks, flag-2 block writes, saved before it starts). No new packet, no per-tick work, state keyed by UUID and dropped on logout, per-player maps capped at 512.

## What this does not do
- No new 3D body models (Blender and Blockbench are not installed in the build session; the Witch Queen wears the `lich` look).
- The dimensions use vanilla terrain with one fixed biome, so vanilla structures may appear in them.
- Not seen in a game; the geometry is checked by `RealmRulesTest` and the smoke keys `realm.*`.
- Rouge the cat, the village's talking NPCs and the Underwater Temple's other characters (`SeabedTempleCast`) are not placed yet.

## Files
`realm/RealmRules` (pure), `RealmPlan` (pure geometry), `RealmData` (saved), `RealmBuilder`, `RealmService`, `GateSigilItem`, `RealmItems`, `RealmCommand`, `RealmConfig`, `RealmSelfTests`; data from `tools/realm/gen_realm_assets.py`; lang `tools/lang/realms.json`.
