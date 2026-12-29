# Wiring (nothing here is done; no damage, range, cost, timing or text was changed)
Class HqGlass, pictures magic_kit_draft.png (edges, thick sides, splinters) and magic_own_draft.png (what is mirrored in the glass, a tile). No figures, no Blender models: every piece of glass is built and broken in code. `models.py` paints the two pictures.

**No picture seen** (the anime could not be reached from this chat; drawn from the wiki text and the research card): verre_epee, verre_detection, verre_fleur, le_chateau_de_verre. All other pages are the mod's own.

| page | what the server sends | what draws it |
|---|---|---|
| glass_strike | GLASS_FX1, end MAGIC_CIRCLE_EXPLOSION | cast; head at .6 + 1.6 x t like the bolt. The hit: a disc that cracks (to 1.8) and flies back |
| shard_volley | 5 x GLASS_FX1, GLASS_FX3 per hit | one knife per cast, head at .5 + 1.7 x t; four pieces stay stuck 14 ticks |
| glass_lance | GLASS_FX1, end GLASS_FX3 | cast, head at 1.2 + 2.2 x t; panes on the way break as it passes |
| verre_epee | GLASS_FX3 once, GLASS_FX2 for 600 ticks | the sword grows out of the hand (28 ticks), then three small swords go round low. Bound to the body, not to the hand: in the game the hand should hold the grip |
| pane_step | GLASS_FX1 from -> to, GLASS_FX3 | row of panes, 20 ticks; the caster stands at the end at tick 0 and sees the last pane burst away from them |
| verre_detection | GLASS_FX2, six GLASS_FX1, GLASS_FX3 on the found | nine panes at .84 r, one ray thrown from pane to pane; the six lines are hidden |
| prism_barrier | GLASS_FX2 for 160 ticks, GLASS_FX3 | six panes go round; for the caster they hang lower. FX3 at .5 (a shot turned back) = small cracked disc, at 1.0 (start) = splinters |
| glass_shatter | GLASS_FX2, GLASS_FX3 | breaks at 3; the damage is at 0. Struck bodies: splinters out of them at 4 |
| shard_rain | GLASS_FX2 100 ticks, falling GLASS_FX1, GLASS_FX3 | one drawing; its own blades fall every 5 ticks at places of its own, so FX1 and FX3 are hidden. The ceiling hangs 7.6 over the ground, its rim at 6.1 |
| verre_fleur | GLASS_FX2, GLASS_FX3 | waves at 0, 8, 16 like the damage; stands to 26, breaks from the outside in |
| le_chateau_de_verre | GLASS_FX2 200 ticks | front: open towards the look. The real panes of the server stand inside the drawn walls |
| crystal_carapace | GLASS_FX2 200 ticks, GLASS_FX3 | shell closed at 2, bursts at 3.4 (damage at 0); then six pieces go round low |
| lens_flare | GLASS_FX3 | glare at 7 (damage at 0); smaller in the caster's own view |
| glass_wall | EARTH_SPIKES 16 ticks | 160 ticks like the real blocks: a pane before and one behind them, buttresses, crest; cracks from 130, falls at 149 |
| stained_glass_field | GLASS_FX2, MAGIC_CIRCLE | front, so that no pane stands between caster and foes. Pieces of plain colour, no figures and no signs |
| ultimate_glass | GLASS_FX2, GLASS_FX3 | one zone from the start of the wind-up, 232 ticks: cracks 55 to 135, a ring of the sky falls at 140, 150, 160, all gone at 226. If the wind-up breaks off: jump to 226 |

- Darkening: shatter, fleur, flare for 8 ticks, the ultimate at 140. None other.
- Under 1700 faces for every page at every size. No memory per frame.
