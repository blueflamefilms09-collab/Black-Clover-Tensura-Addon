# Smoke Magic drawings, wiring

Class: `HqSmoke.java` (package vfx.client.flow, all 16 pages of book_smoke, the Ultimate included). Rows: `rows.txt`.
It replaces the earlier 15-page `SmokeSpells.java` hand-over.

Figures (made in Blender from `models.py`): `assets/anime_multiverse/paint_figures/`. Picture: `tex/magic_kit_draft.png`
(figure atlas plus four cloud swatches and an ember).

Needs code (nothing done, looks only):
- SmokeBook.castCircle is a SMOKE_FX2: the class draws it as smoke round the ankles (told apart by ticks <= 22 and
  size under 1.3), so no filter is needed.
- The SMOKE_1 prop sends SMOKE_FX3 when it appears and when it goes. The class tells them apart by the ticks, so keep
  the `:+14` (clones) and `:+40` (coil) words and give no ticks to attribute_cut.
- attribute_cut, attribute_domain, coiling_serpent: client/prop/SmokePropPainter still paints the prop and will
  overlap the new serpent and doubles; let it use smoke_head / smoke_seg / smoke_man, or skip while the art runs.
- The clones stand 10 s or more; the drawing covers the first 2 s.
- coiling_serpent: the drawing does not follow a target that is moved.
- attribute_guard: nothing lasting is drawn for the 9 seconds after the first puff.

Sources: book/SmokeBook.java, pages15/Batch3.java, prop/SmokeProps.java, docs/attributes/smoke_rebuild.md; the card:
Black Clover Wiki pages on Lotus Whomalt and Smoke Garden of Usurpation. The five shared pages, smoke_step,
coiling_serpent, smoke_wave, smoke_bomb, smoke_double, smoke_choking_fumes, billowing_wall and the Ultimate are the
mod's own designs.

Not happy with: the low clouds (screen, wall, wave) cover the lower half of the caster's view while they stand near;
the Great Burning Veil hides the horizon for its first-person caster. Stills only: movement, sound, feel and
multiplayer were not checked.
