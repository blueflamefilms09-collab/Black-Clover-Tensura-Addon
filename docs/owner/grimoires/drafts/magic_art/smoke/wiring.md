# Smoke Magic (book_smoke): wiring notes. Class SmokeSpells, rows in rows.txt. spirit_channeling, spirit_dive and ultimate_* are left to their own systems.

## Figures and pictures
- Blender (models.py, sheet tex/magic_kit_draft.png): smoke_puff (no longer drawn: the clouds are soft lobes with curls now), smoke_head (jaw), smoke_seg, smoke_man (6 joints), smoke_bomb, smoke_skull (jaw), smoke_crown, smoke_lotus (8 petals), smoke_plate.
- Copy assets/anime_multiverse/paint_figures/smoke_*.txt and the draft sheet (the KIT slot) with the class.
- zone() also draws the book's own castCircle (it is SMOKE_FX2) as smoke round the ankles, told apart by ticks 22 and radius under 1.3.

## Needs code
- attribute_cut, attribute_domain, coiling_serpent: the SMOKE_1 prop is still painted by client/prop/SmokePropPainter and will overlap the new serpent / clones; let the painter use smoke_head, smoke_seg, smoke_man (or skip while the art runs).
- attribute_domain: the clones stand 10 s or more; the art covers only the first 34 ticks, after that the prop painter is what is seen. Their end burst is sent from the prop tick (old look).
- coiling_serpent: the effect does not follow a target that is moved; it would need to be sent following the target.
- attribute_guard: the dodge puff and a lasting armour look for the 9 seconds are not covered.

## Sources
- Repo: SmokeBook.java, pages15/Batch3.java, prop/SmokeProps.java, docs/attributes/smoke_rebuild.md, docs/magic/pages15_batch3.md, SmokeFlow.java (approved colours).
- Web (search summaries only, the pages themselves were blocked): Black Clover Wiki "Lotus Whomalt", "Degenerate King's Smoke Prison", "Smoke Garden of Usurpation".
- Original (mod's own design, nothing in canon to follow): the five shared pages, smoke_step, coiling_serpent, smoke_wave, smoke_bomb, smoke_double, smoke_choking_fumes, billowing_wall. hermits_thick_smoke: canon name only, look designed.

## Not happy with
- From 8 blocks or more the hits and the serpent are small in the picture, though 3 blocks or wider.
- hermits_thick_smoke and billowing_wall are large round the caster: the centre stays clear, the sides and top are busy.
- smoke_wave residue is faint from behind.
- Nothing was seen in a game; motion and overlap with the prop models are not checked.
