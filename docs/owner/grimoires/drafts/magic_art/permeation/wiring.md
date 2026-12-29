# Permeation: wiring notes (rows.txt is the table)

## Figures and pictures
- `permeation_hand` (block fist and arm, 103 faces): permeating_strike, seeping_touch.
- `permeation_knight` (block soldier with long sword, 127 faces): unseen_creation.
- Both built by `models.py` (Blender); texture `tex/magic_kit_draft.png` (KIT = NAMES.length - 1). Files in `assets/anime_multiverse/paint_figures/`.
- No picture of our own (`magic_own_draft` not used). Everything else is flat faces and block edges.

## Needs code
- This book's castCircle is itself a WIKI_MAGIC_CAST (feet -> eye, 22 t): drop it before the rows apply, or bolt and cut get a second drawing pointing up.
- attribute_bolt: the trail send carries no hit distance, so the drawn cube flies its full 43 blocks past a target it already hit; end the cast when the burst is sent.
- attribute_guard: WIKI_MAGIC_FIELD is sent at feet + 1, hence hide and a zone at the feet; a follow with a -1 offset would do the same.
- seepage_trap: pit and slabs are drawn in the cast frame, at the far end; on a steep aim they tilt. A send at the bound target's feet would fix it. It also stays put if the target is moved.
- attribute_field and attribute_domain: the replacing zone has a fixed size (4.5 and 7), so grimoire size growth is not shown.
- unseen_creation: three bolts at one target draw the same soldier on the same spot; a per-bolt lane needs a seed or index in the send.
- phase_step: the first burst and the blocked blow share PERMEATION_FX3; they are told apart by power (1.0 / 0.5). Keep that.

## Sources
- Black Clover wiki, search summaries only (page fetch returned HTTP 402): Permeation_Magic, Gueldre_Poizot, Invisible_Scout, Invisible_Soldiers.
- Japanese: bclover.jp and the game's official account, search summaries.
- The 15 spells are the mod's own adaptations: designed from name, description and code.

## Not happy with
- attribute_bolt from behind: the wake shows round the caster, but the head itself is hidden; from the side at 43 blocks it is thin.
- unseen_creation: the soldier is meant to be nearly unseen and at 16 blocks from behind it is faint.
- Hits seen from 10+ blocks straight behind are partly covered by the caster (bolt, strike, soldier's cuts).
- phase_through: the arrival ghost starts around your own head; it is thinned near the eye, not checked in first person.
- Nothing has been seen in the game: see-through sorting, first person and timing are from the film tool only.
