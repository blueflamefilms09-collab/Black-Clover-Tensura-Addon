# Air Magic (AirSpells)

Figures (Blender, models.py): air_clod (grass / dirt / stone blocks), air_feather, air_arrow. Picture: tex/magic_kit_draft.png. Rows: rows.txt (not tested by a tool here).

## Needs code
- AirBook.castCircle is itself an AIR_FX2 (following, 22 t): filter it before rows.txt is applied, or `AIR_FX2=zone!` draws the circle instead of the field.
- ArmourCast shimmer (AIR_FX2, 14 t, following) is sent after page casts; rows hide it (`AIR_FX2=hide`, or `!` on the three pages that draw from AIR_FX2).
- attribute_cut, attribute_domain, pressure_burst: the AIR_1 prop models (AirPropPainter) still draw on top of the new blade, crescents and orb; hide them or accept both.
- Prop end and prop hit send AIR_FX3 from AirProps, not from the page: they must take the page's row (cut and pressure_burst need the burst).
- vacuum_seal: the effect stays where the target was before the pull; it should follow the target.
- featherfall_gift: feathers only fall round the caster; a send per ally would put them on each friend.
- air_step: sent from the old position while the caster is already at the far end, so the caster sees it from the landing side.
- attribute_* page ids are shared with other books (Vine, Soul Corpse): key the drawing by book, not by id alone.

## Sources
No Air Magic page in .github/wiki; fandom fetch refused (HTTP 402), so search summaries only: blackclover.fandom.com/wiki/Randall_Luftair, /Crushing_Air_Blast, /Air_Blockade, /Explosive_Air_Wave_Palm. None of the 15 pages is a canon spell; they are drawn from canon behaviour and the mod's own descriptions and code.

## Not happy with
- From behind, shots that fly far (Air Bullet, Air Blade, needles) still get small fast; what stays large is the recoil ring / swing arc at the hand.
- Hits and the Pressure Burst orb 8 to 10 blocks away look modest from behind.
- Needles, gust jab, lance and bullet all read as ring shapes in their first ticks.
- Updraft crosses much of the view for its 30 ticks (see-through, but busy).
