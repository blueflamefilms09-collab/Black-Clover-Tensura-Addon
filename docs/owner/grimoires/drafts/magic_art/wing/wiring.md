# Wing Magic (WingSpells)

Figures (Blender, models.py): wing_feather, wing_blade, wing_one, wing_mailwing, wing_lite, wing_tiny, wing_hawk, wing_talon, wing_down, wing_mail, wing_mantle.
Pictures: assets/anime_multiverse/paint_figures/wing_*.txt and tex/magic_kit_draft.png (build.sh makes both).

## needs code
- Do not also draw the castCircle WING_FX2 (worn, eye/feet following) on these pages, or cast and zone drawings get a second effect on the caster.
- attribute_guard and feather_mantle: the frontburst has to keep turning with the wearer's body and stop when the buff is removed.
- attribute_bolt: `!` keeps the first of the three casts, which is the left shot (0.12 rad off the aim); hand the drawing the middle one (k=1) instead.
- WingProps sends WING_FX3 on spawn, hit and end of the hawk and blades: map hit -> hawk_strike burst / feather_flick burst, or keep the old look.
- hawk and blade props still use their own geo models; they could use wing_hawk and wing_blade.
- glide_grace: a small wing_tiny pair on each ally who got the buff would need a follow effect per ally.

## sources
- blackclover.fandom.com/wiki/Wing_Magic: blocked (HTTP 402). English and Japanese searches found no canon Wing Magic.
- .github/wiki: no wing page. docs/attributes/wing_rebuild.md (spells are the mod's own), WingBook.java, pages15/Batch3.java, WingProps.java, WingLayer.java.

## not happy with
- feather_flick: a 38-block shot, small from behind after the first third even with the curved path.
- Impacts seen from straight behind at 10+ blocks are partly hidden by the target and read mostly from the side.
- glide_grace and skyward_gale are busy from third person; wings are flat, so downbeat reads thin from the side.
