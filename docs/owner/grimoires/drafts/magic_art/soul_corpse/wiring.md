# Soul Corpse Magic: wiring (rows.txt says which effect becomes which drawing; sheet soul_corpse.sheet)

Class `SoulCorpseSpells` (art name `soul_corpse`, book `book_soul_corpse`), 21 pages drawn. Uses `SoulCorpseFlow` for `attribute_bolt` and `attribute_field`.

## Figures and pictures
`assets/anime_multiverse/paint_figures/soul_corpse_*.txt` (11: coffin, arm, skull, bone, grave, rood, crypt, spike, book, revenant, soul), painted on the kit sheet `tex/magic_kit_draft.png`.
Sources: `models.py` (tools/blender/spell_lib, run in Blender's `bpy`).

## Needs code
Nothing is needed for the pages to draw. Would be better:
- `attribute_bolt`: do not render the nail prop with the new drawing on (two nails show, slightly out of step).
- `corpse_marionette`: send FX3 at the puppet's spot (2 blocks from the caster).
- `corpse_swap`: a second send from the old body to the new one (20 ticks) would show the pale after-images (the `cast` drawing has them).
- `soul_abductor`: one effect per healed player, so a soul dives into each real ally.
- Bone Rattle's drawn bone does not stop at a hit (the old trail did not either).

## Sources
en-wiki Soul Corpse Magic, No.0 to No.4, Soul Abductor, from search summaries only (the pages themselves answered HTTP 402); the Japanese wiki gave only names. The rest is the mod's own.

## Server values worth knowing
`castCircle` of this book is `SOUL_CORPSE_FX1` following the caster (12 ticks, 0.6 x power), the same shape as the beams; the beam drawings show nothing under 3 blocks, so the circle vanishes where a page's row is `cast`.
Faces: legion 2151 (cooldown 90 s), domain 1687, david 1654, grasp 1582, the rest under 1600; bone rattle 439 x 3, reanimation raise 398 per body (server caps the bodies).

## Not happy with
- Bone Rattle is small at the far end of its 20 blocks.
- The strings (Puppet Strings, Marionette Thread) look like flat pale cords from the side.
- The named undead's drawings (No.0 to No.4) are small when the body rises more than a few blocks away; the number over them carries it.
