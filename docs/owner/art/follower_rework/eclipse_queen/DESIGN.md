# Eclipse Queen: design (PREVIEW, waits for the owner's yes)

All pictures are offline renders, none is from the game. Nothing under `src/` was changed.

## From the card
- Large black sun with a burning rim behind the head; a thin gold crown with eight thin rays, a gold crescent on each side, dark crystals between the rays and a clear crystal on top; long white hair parted over the brow; deep brown skin, bare at the neck and shoulders; white shining eyes with a dark lash and a gold lower edge, a gold crescent on the brow; black off-the-shoulder gown with one gold line per edge, a black-sun brooch at the neck and at the waist, three moon phases down the front; clear crystals at ears and hips; a small full moon over the left palm.
- Round 2 had one centred crescent, from a wrong note of the main chat; the card has one on each side. Round 3 builds the card (round 2 is kept in `round2/`).
- The sceptre "Last Light of Totality" is new: the card shows no weapon.
- Against the two neighbours: a crown and no wide hat, no violet, no veils.

## Colours
Black, ebony brown, old gold, fire orange (burning rim, sceptre flames, the effect), moon white, a little cyan and rose in the crystals.

## Counts
| Part | Count | Limit |
|---|---|---|
| Pieces on top of the skin | 92 cubes (67 head, hair and black sun, 25 gown) | 80, raised to 95 for this one |
| Sceptre | 430 quads, 128 x 128 texture and glow | 2000 |
| Path of Totality | 290 quads at its peak, seen from 24 sides at every half tick | 300 |

Why 92: the two bent crescents take 12 cubes, the dark crystals 4, the clear crystal 2; a second hair strand on each side (6 cubes) closes the gap between the back hair and the side sweeps.

## Moving groups (`model/moving_groups.json`)
Ear crystals, front locks, hair at the back, the burning rim (turns slowly), hip crystals, train (swings further back when running), hand moon (turns and bobs), and the small moon on the sceptre. `motion.png` shows them.

## Made with
- Sceptre: modelled, unwrapped and rendered in Blender 5.3 (as a Python module, no window), by `source/build_sceptre.py`; the `.blend` is in `weapon/`.
- Skin, geo pieces and gown: script-made with `npc_skin_guide/tools/skin_kit.py`. NOT made in Blockbench or Blender.
- Effect: script-made solids in the OrderMesh shapes, `effects/path_of_totality.py`.

## Checks
`skin_check.py` on the skin and both geo pieces: 0 FAIL, all three "ok" (run again after the review).

## Changed in round 2 (the look before it is in `round1/`)
- Crown: replaced again in round 3, see "From the card".
- Face: four variants compared side by side (`FACES4` in `source/build_look.py`), C picked. The flat hat-layer fringe over the face is gone, the parted fringe is real strands; the skin is a step lighter so it reads as brown and not as shadow.
- Front hair ends above the shoulders: skin stays free and a lifted arm no longer goes through it.
- Gown: the gold and crystal checker is gone. Large black areas, gold only on edges, belt and brooches.
- Hand moon: 3 units wide instead of 5 (the head is 8), over the open palm.
- The sceptre is held 6 degrees further out, so it covers less of the face. The sceptre itself is unchanged.
- Path of Totality is unchanged; its pictures were drawn again with the new look.

## Weak points
- From exactly the side a crescent is a thin upright bar.
- The moon phases are only 3 units wide: a thin bright sliver, a full square, a sliver. They read as phases together, not one by one.
- The hair in front looks grey rather than white, because faces that look at the viewer get less light in the renderer (and in the game).
- The hand moon still looks blocky and a little like a flower from close by; at 3 units it cannot be rounder.
- `KIT.md` speaks of an "Eleven-Ray Crown"; the crown has eight gold rays now. Names in the kit were left alone.
- The hip crystals sit partly inside the skirt; at a 45 degree step the leg slides along them.
- Glow covers about 11.5 % of the head piece and about 10 % of the gown piece: over the standard's 5 %.
- The black sun hangs on the body and the crown on the head: when they look steeply up, the crown rays can poke through the sun. From behind, the sun hides the head and the upper hair.
- The sceptre is placed by hand for these pictures; from their right it can still cover part of the face. In the game the grip table decides.
- They are about 2.9 blocks tall with the sun: under a two-block ceiling it pokes through.
- Path of Totality is long (66 ticks, 3.3 seconds) and its black sun stands about six blocks high.
- Swaying hair, the turning rim and the hand moon need the moving groups to be wired in; in-game movement and lighting are untested.
