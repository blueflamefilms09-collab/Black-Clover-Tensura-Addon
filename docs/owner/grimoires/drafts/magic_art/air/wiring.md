# Air Magic: wiring (nothing here is done; no damage, timing or text was changed)

Class `HqAir.java` (15 pages). Figures: air_clod, air_feather, air_arrow (Blender, `models.py`).

| page | rows.txt | what the server could do better |
| --- | --- | --- |
| attribute_bolt | AIR_FX1=cast AIR_FX3=burst AIR_FX2=hide | - |
| attribute_cut | +cast@18:20 AIR_FX3=burst AIR_FX2=hide | - |
| attribute_field | AIR_FX2=zone*1.5! | - |
| attribute_domain | AIR_FX3=hide AIR_FX2=hide +zone:300 | - |
| attribute_guard | AIR_FX3=burst AIR_FX2=hide +zone:180 | - |
| air_step | AIR_FX1=cast AIR_FX2=hide | send from the start point before the move |
| pressure_burst | +zone@18:30 AIR_FX3=burst AIR_FX2=hide | - |
| vacuum_seal | AIR_FX2=zone! | follow the target after the pull |
| air_gust_jab | AIR_FX1=cast AIR_FX2=hide | - |
| air_needles | AIR_FX1=cast! AIR_FX3=burst AIR_FX2=hide | - |
| featherfall_gift | AIR_FX2=zone*8:60! | send one per ally |
| air_updraft | AIR_FX3=zone*3:30 AIR_FX2=hide | - |
| compression_lance | AIR_FX1=cast AIR_FX2=hide | - |
| air_pressure_wall | AIR_FX3=front*2.3:30 AIR_FX2=hide | - |
| pressure_rampart | MAGIC_CIRCLE=hide AIR_FX2=hide +zone*4:80 | - |

No page is left out. Burst scales were taken out of rows.txt: the bursts are sized in the class.

## Cost at most
2010 faces for one drawing (limit 2300); nothing is allocated per frame; no entities or packets added.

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
- The air is nearly white: against a bright sky or snow the thin ring ends get faint.
- air_updraft in first person still has two thin streamers crossing the sky for its 30 ticks.
- air_step and compression_lance are low in first person and small from 10 blocks.
- air_pressure_wall fills the view for its caster (it is a wall, clear in the middle between thin bars).

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front). Repo tests not run.
