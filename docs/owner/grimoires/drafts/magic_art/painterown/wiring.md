# Painting Magic, Rill's own pages: wiring

Class `PainterOwnSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Files to take: `PainterOwnSpells.java`, `assets/anime_multiverse/paint_figures/painter_*.txt`, `tex/magic_kit_draft.png` (kit sheet, a new entry in `MagicMesh.NAMES`; the class reads it as `NAMES.length - 1`, so set `KIT` to the real index when merging). Art source: `models.py` (Blender through `spell_lib`). It uses the package's `PaintFigure`, `PaintGrand`, `FlowSoft`, `FlowWet`.

## What the server must add for every row
- A per-spell tag (`SpellLooks`): append eleven looks at the end. `Pages15Kit.looked(look, part, cast)` only reaches shapes whose name starts with `PAINT`; rows marked "send" need their own tagged `vfx` call.
- A client setting that keeps the old look (`DreamPaintLayer`, `PaintStudioLayer`, `PaintingFlow`); with the new one on they skip tagged effects.
- `MAGIC_CIRCLE` (castCircle, 24 ticks) stays as it is on every spell. No damage, range or timing changes.

## Frames the drawing expects
- cast: drawn from `from` along `to`; len = distance. `power` as noted.
- zone: origin on the ground, r = `power` in blocks. Front (where there is one) is +x.
- burst: origin is the middle of a body, ground one block lower.
- "rotate" rows: the client turns the drawing round y so that its +x is the stated direction (zones and bursts are world aligned today).

| id | effects the server sends today (shape, from -> to, ticks, power, colour, delay) | takes its place | hide | server must also send / change | source |
|---|---|---|---|---|---|
| color_splash | `PAINT_SPLAT` aim -> aim+1, 24, 3.5*s/3, book colour (hit at once) | zone | DreamPaint splat | power = radius 3.5*s | original |
| ink_darts | 3 x `PAINT_STROKE` eye -> eye+dir*20, 14, 0.6; on each bolt's end `MAGIC_CIRCLE_EXPLOSION` at, 20, 0.35 | cast (power 0.6), burst (power 1.2) | DreamPaint stroke, the circle explosion | send: tagged burst at the bolt end instead of `impact` | original |
| canvas_screen | `PAINT_CAMO` feet -> feet+1, 40, 1.0 | burst, power 1 | DreamPaint camo | origin = feet+1; rotate to the painter's body yaw, follow him (as God's Game does) | original |
| gloss_slide | `PAINT_TRAIL` start+1 -> end+1, 12, 1.0 | cast | PaintStudio trail | tag only | original |
| wet_paint | 3 x `PAINT_SPLAT` aim -> aim+1, 26, 4*s/3 (every 20 ticks over 60) | zone | DreamPaint splat | send once: 60 ticks, power = radius 4*s (skip the later two) | original |
| vague_azur | `PAINT_TRAIL` eye -> eye+dir*14*s, 18, 1.2 | cast | PaintStudio trail | tag only | original |
| etincelle_rouge | `PAINTING_FX1` eye -> eye+dir*38.4, 24, 0.9*s; `PAINTING_FX3` at -> at, 20, 1*s | cast, burst (power 1*s, spreads 3 blocks) | PaintingFlow / PaintingLayer | tag only. The trail runs its full length even if the bolt hit sooner, as today | original |
| verdure_embrace | `ELF_CIRCLE` feet -> feet+1, 30, 7/3 | zone | the elf circle | send: tagged zone instead, power = radius 7 (`healAllies` is not a `PAINT` shape) | original |
| pigment_storm | `PAINTING_FX2` aim -> aim+1, 80, about 6*s (once) | zone, r = 6*s (check that `SolidSpells.wide` gives the radius) | PaintingFlow / PaintingLayer | tag only | original |
| gallery_of_giants | `PAINT_BEAST` aim -> aim+1, 24, 7*s/3 (hit at once) | zone | DreamPaint beast | power = radius 7*s; to = aim + painter's flat look; rotate (+x = that look). Drawing stamps at tick 7; the harm is at tick 0 as before | original |
| painted_menagerie | `MAGIC_CIRCLE` 1.3; 3 x `PAINT_EMERGE` (PaintStudio.illustrate) at pos+2 blocks, 30, 1.4, paint colour; entities after 20 ticks | zone, r = 2, dur 30, tint = paint colour | the three `PAINT_EMERGE` of this spell only (others use the shape too) | send: one tagged zone at the feet, 30 ticks, power 2, colour = paint; rotate by `+yRot` radians so the beasts land where the entities appear | original |
