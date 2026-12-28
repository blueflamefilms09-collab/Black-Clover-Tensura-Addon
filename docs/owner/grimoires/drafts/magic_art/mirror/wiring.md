# Mirror Magic (class MirrorSpells, sheet mirror.sheet)

`rows.txt` replaces the old table (19 pages). `glass_garb` has no row (worn form, `client.aura.MirrorAura`). The Eye book's own `reflect_iris` (`EyeArts`) is a different spell and is not covered.
`MAGIC_CIRCLE` is left as it is.

**Files.** `MirrorSpells.java`, `assets/anime_multiverse/paint_figures/mirror_*.txt`, `tex/magic_kit_draft.png` (give it its own name, e.g. `magic_kit_mirror`, add it to `MagicMesh.NAMES`, point `KIT` at it).

**Figures and pictures used.** `mirror_dragon_head`, `mirror_dragon_neck`, `mirror_double`, `mirror_blade` (made in Blender through `tools/blender/spell_lib.py`, `models.py`; dragon pieces from
`tools/veldanava_ui/hall/dragon.py`), the kit sheet above. Colours are fixed in the class.

**Cost.** Client only. At most about 1970 faces per drawing (large_reflect_refrain). Worst repeat: iris gaze up to 6 x 1180 for 1.5 s. Each `+` row adds one small effect per cast.

## Needs code
1. Old mirror prop entities (MIRROR_1 / MIRROR_2) still draw on top of the new art: give props spawned during a page cast with a row one more param bit and skip those in `MirrorPropPainter` when
   `visual.flowingMagic` is on.
2. bug: `loseMirror` runs outside `SpellArts.during`, so after the first lost mirror the array switches back to the old look. Keep the `SpellArts.Cast` in the `Array` record and resend inside `during`,
   replacing the first drawing.
3. `shard_shot`: the flight should end when the bolt hits, or the splinter flies on.

## Sources
Wiki search summaries for Reflect Refrain, Real Double, Reflect Ray, Large Reflect Ray, Full Reflection, Mirrors Slash, Mirrors Meteorite, Reflect Iris (union attack), Double Reflect Refrain,
Mirrors Brigade, Large Reflect Refrain. The other pages are original to the mod.

## Not happy with
The departure door of Mirror Step is hard to see from behind (short, edge-on). Reflect Ray and the dragon get small from behind as they fly away. `+zone` places use a look clip, so under a Mana Zone aim
override the hall and meteorite drawings can stand away from the damage; `hall_of_mirrors` is drawn at radius 5 whatever the size. Seen only in the offline film.
