# Barrier Magic: wiring notes (rows.txt is the table)

Class `BarrierSpells` (15 pages). Models (Blender, `models.py` -> `assets/anime_multiverse/paint_figures/`, sheet `tex/magic_kit_draft.png`):
barrier_sword, barrier_axe, barrier_arrow, barrier_trident, barrier_lock, barrier_mask, barrier_pin, barrier_tower, barrier_crown. No own picture.
`ultimate_barrier` is not drawn (another system).

## Read before wiring
* barrier_lattice: `MAGIC_CIRCLE=zone` must take only the field ring the page sends at the aim point (100 ticks), not `castCircle` (same shape, 24 ticks, follows the caster).
* voodoo_regalia: `+burst*1:140` is the "weapon kept in hand" (dur > 60 is what picks that picture in `burst`).
* One page sends the same shape for several things; `burst` picks by power: Shangrila p > 1.1 = the dome is raised, else a shot breaks on it; Kingdom p > 1.5 = founded, else a weapon or shot hits.
* spatial_lock is `front` so the padlock hangs ahead of the caster; the stakes stand round him either way.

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
* barrier_strike after half its flight: from dead behind, the thrown hexagon itself is behind the body; only the wake hexagons show it.
* Small hits (Kingdom weapon, a shot breaking on Shangrila) look modest at 10 blocks.
* barrier_armour is the quietest of the book.
* Inside the two realms the honeycomb is all round the view by nature; panes are thin, but check in game that foes stay readable.
