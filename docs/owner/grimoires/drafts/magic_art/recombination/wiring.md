# Recombination Magic: what is used (the rows are in rows.txt)

## Figures and pictures
- Java: RecombinationSpells.java (19 pages). Sheet: recombination.sheet.
- Models (Blender, models.py through spell_lib, `bash build.sh`): recombination_planks, cobble, brickblock, shingle, log, pane, board, door, frame, roof, house, chimney, wall, fist, bull, scaffold, stair, leaf, panel, horn, heart.
- Pictures: tex/magic_kit_draft.png (baked by the same run). No magic_own_draft.
- ultimate_recombination: not drawn (another system).

## Needs code
- ElementBook.vfx spawns a prop for every Recombination effect sent through it: mana_rocket_punch drops a room prop on the caster's eye and mini_bull one at its feet (RECOMBINE_CONSTRUCT sends). Hiding the shape does not remove the prop; send those two past the prop (VfxSpawn), as Batch8 does.
- mana_corkscrew: the drill prop RECOMBINATION_4 (14 ticks) flies over the drawn drill; stop spawning it or keep it on purpose.
- house_armour: nothing stays on the body after 36 ticks although the armour lasts 400; a worn look would need its own layer.
- plank_snare: the crate stays at the cast point; it should end early if the foe dies or is moved.
- room_rebuild: the ally effect is not following, so a running ally leaves it behind (sendFollowing).
- ultra_giant_bull: the curse book has another page with the same id (CurseArts::bull, a charge sending CURSE_FX3 and CURSE_FX1). It is not this spell; if rows are matched by page id alone, make sure only the Recombination page gets this drawing.
- mana_rocket_punch and mini_bull: the helper in CharacterArtsBulls sends colour 0 (the drawing does not use the colour).

## Sources
- WebSearch summaries only, English (Henry Legolant rearranges the rooms of the hideout; in the anime the house becomes a bull) and Japanese (his magic is listed as recombination). The fandom page itself answered 402 and was not read.
- Repo: .github/wiki/spell_ultra_giant_bull.txt, docs/magic/recomb_anime.md, docs/magic/pages15_batch8.md (all nine house_* pages are marked original).

## Not happy with
- mana_corkscrew from straight behind is an orange spiral disc with blocks round it; only from the side is it clearly a drill.
- mana_rocket_punch from behind is mostly jet flame round the wrist; the knuckles and thumb show from the side only.
- house_plank_volley is small at range (one of three boards, and it flies along the look line).
- plank_snare and room_swap read small from 7 to 8 blocks; they are sized to the one foe they act on.
- bulwark stands at 3.4 blocks, so a third-person camera sits close behind the wall for the first seconds; the real plank blocks at radius 2 are inside it.
- Nothing was seen in the game, only in the film tool; motion feel, first person and overlap with the old props are unchecked.
