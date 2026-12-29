# Wing Magic drawings, wiring

Class: `HqWing.java` (package vfx.client.flow, all 16 pages of book_wing, the Ultimate included). Rows: `rows.txt`.
It replaces the earlier `WingSpells.java` hand-over.

Figures and picture: `models.py` (Blender). Figures are the earlier ones; the texture is turned from sky blue to the
card's white-lilac and has colour swatches in its bottom rows.

Needs code (nothing done, looks only):
- Do not also draw the cast-circle WING_FX2 on top of the pages above (it is drawn as a ring of feathers, told apart by 22 ticks or less).
- Wing Guard and Feather Mantle: keep turning with the wearer and stop when the buff is removed.
- Feather Shot: `!` keeps the left one of the three casts (0.12 rad off the aim); hand the drawing the middle one instead.
- Hawk and blade props keep their geo models; their WING_FX3 the old look unless mapped to the hawk_strike / feather_flick burst.
- Glide Grace: a small pair of wings on each buffed ally would need a follow effect per ally.

Sources: fandom Wing Magic page (not fetchable), English and Japanese searches: no canon Wing Magic. All pages are the mod's own.

Not happy with: Feather Flick is very small at range; from the
caster's eyes the Mantle and Guard show little. Stills only: movement, sound, feel and multiplayer were not checked.
