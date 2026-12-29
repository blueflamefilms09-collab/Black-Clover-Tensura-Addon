# Barrier Magic: wiring (nothing here is done; no damage, timing or text was changed)

Class `HqBarrier`, one `MagicArt`; blocky figures: sword, axe, arrow, trident, lock, mask, pin, tower, crown.

| page | rows.txt | what the server could do better |
|---|---|---|
| barrier_strike | `BARRIER_FX1=cast MAGIC_CIRCLE_EXPLOSION=burst` | the hit burst sent following the foe |
| hex_shards | `BARRIER_FX1=cast!:18 MAGIC_CIRCLE_EXPLOSION=burst` | nothing |
| barrier_step | `BARRIER_FX3=cast:24 +burst*1:20` | the road laid along the real dash |
| voodoo_regalia | `BARRIER_FX1=cast!:24 BARRIER_FX3=burst:18 +burst*1:140` | the kept weapon drawn at the hand |
| barrier_cannon | `BARRIER_FX1=cast:28 BARRIER_FX3=burst` | nothing |
| hexagon_wall | `BARRIER_FX2=front:240 BARRIER_FX3=hide` | a ripple where the wall is struck |
| deflecting_pane | `BARRIER_FX2=zone BARRIER_FX3=burst:14` | the flash placed where the shot met |
| barrier_armour | `BARRIER_FX3=burst:40` | a small coat on each ally |
| spatial_lock | `BARRIER_FX2=front BARRIER_FX3=hide` | a small lock over each held foe |
| voodoo_shangrila | `BARRIER_FX2=zone BARRIER_FX3=burst` | cells that crack where a shot breaks |
| voodoo_kingdom | `BARRIER_FX2=zone BARRIER_FX1=cast:14 BARRIER_FX3=burst` | nothing |
| barrier_reclaim | `BARRIER_FX3=burst:48` | the burst sent following him |
| barrier_shove | `BARRIER_FX3=cast:18` | nothing |
| barrier_stairs | `BARRIER_FX2=front:30` | the steps placed as the real blocks are |
| barrier_lattice | `MAGIC_CIRCLE=zone*1.6 BARRIER_FX2=hide` | nothing |

No page is left out. Burst scales were taken out of rows.txt: the bursts are sized in the class.

## Read before wiring
* barrier_lattice: `MAGIC_CIRCLE=zone` must take only the field ring the page sends at the aim point (100 ticks), not `castCircle`.
* voodoo_regalia: `+burst*1:140` is the "weapon kept in hand" (dur > 60 picks that picture).
* `burst` picks by power: Shangrila p > 1.1 = the dome is raised, else a shot breaks on it; Kingdom p > 1.5 = founded, else a weapon or shot hits.

## Cost at most
1,700 faces in the film tool's heaviest still (limit 2,300). One mesh per cast; nothing is allocated per frame; no entities, no packets beyond the page's own shape.

## Needs code (nothing is sent today)
* spatial_lock: a small lock or cell over each foe that is held.
* voodoo_regalia: the kept weapon at the hand itself (the 140 tick picture only circles the waist).
* barrier_armour: a coat on each ally that gets Absorption (only the ring on the ground shows it).
* barrier_reclaim: nothing needed; the drawing follows where it was cast, not a moving caster, unless the burst is sent following.

## Sources
Repo copies of the English wiki: `.github/wiki/barrier_magic_attribute.txt` (Voodoo Regalia, Voodoo Shangrila, Voodoo Kingdom listed; bandaging, drawing power back, spatial interference, cannons),
`spell_voodoo_regalia.txt`, `spell_voodoo_shangrila.txt`. Voodoo Kingdom has no description there (online search found none; fandom answered HTTP 402), so it is designed from the page's own text.
barrier_strike, hex_shards, barrier_step, barrier_cannon, hexagon_wall, deflecting_pane, barrier_armour, spatial_lock, barrier_reclaim, barrier_shove, barrier_stairs, barrier_lattice: the mod's own pages (original), from their descriptions.

## Not happy with
* The two domes are open frames; from 18 blocks they read thin and Shangrila and Kingdom look alike in the first second.
* Hexagon Wall and both domes fill the view from inside by nature; check in game that foes stay readable.
* From his own eyes Barrier Armour and the kept weapon hardly show (they sit on the body, below the view).
* Regalia weapons seen from dead behind are small: they fly point first.
* The voodoo pins' shafts read as plain pale sticks up close.
* The trident drop of the Kingdom was checked in an extra still only, not on the sheet.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, behind, front). No movement, sound or multiplayer. Repo tests not run.
