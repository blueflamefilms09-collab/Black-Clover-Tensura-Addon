# Water Magic: wiring (rows.txt says which effect becomes which drawing)

Files: `WaterSpells.java`, `rows.txt`, `assets/anime_multiverse/paint_figures/water_*.txt`, `tex/magic_kit_draft.png` (kit sheet), `tex/magic_own_draft.png` (water height map, see-through). Sources of the art: `models.py`, `own.py`.
Figures: water_head, water_serpent, water_seg, water_fluke, water_lance, water_scale.

## Needs code
- Waterball: the Tensura `WaterBallProjectile` draws itself; hide its renderer for this page (or two balls are seen). Its hit: draw `waterball` burst where the projectile lands (the drawing exists, no row can reach it).
- Roar, Wrath: the `WaterProps.dragon` entity is still spawned; Javelin, Tide Lance: `WaterProps.javelin`. Do not spawn them while the new drawing is on.
- Waterball's cast from the row flies 16 blocks and stops at a wall, not at a foe.
- Undertow: the drawing stays where the foe stood (the effect has no follow id).

## Sources
ja.wikipedia (names of the Sea Dragon spells, Holy Water), English Black Clover wiki through search summaries (Aqua Curtain, Cascade Destroyer, Holy Water); Point-Blank Roar, Valkyrie Lance, Riptide pages, Geyser: the mod's own / no look found.

## Seen in server code, not changed
- `Batch2.pull` sends the vortex with `radius/3` without the mastery size its hit radius uses (bug: the picture does not grow with mastery).
- Aqua Curtain's old picture has power 1.1*s while it wards 3.5 blocks.

## Not happy with
- Hits seen from 10 blocks behind (Waterball, Torrent, Cascade, Tide Lance) are still the quietest.
- Aqua Javelin from straight behind reads as rings more than as a lance.
- Aqua Curtain in first person will cover much of the view for its 4 seconds (eight separate falls with gaps between).
