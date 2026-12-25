# Eclipse Queen: design (PREVIEW, waits for the owner's yes)

All pictures are offline renders, none is from the game. Nothing under `src/` was changed.

## From the card
- Large black sun with a burning rim behind the head, crown of gold rays and dark crystals with two pale gold crescents and a clear crystal, long white hair, dark skin, white shining eyes, black and gold off-shoulder gown, gold moon-phase panel down the front, clear crystals at ears and hips, small full moon in the left hand.
- The sceptre "Last Light of Totality" is new: the card shows no weapon.
- Against the two neighbours: a crown and no wide hat, no violet, no veils.

## Colours
Black, ebony brown, old gold, fire orange (burning rim, sceptre flames, the effect), moon white, a little cyan and rose in the crystals.

## Counts
| Part | Count | Limit |
|---|---|---|
| Pieces on top of the skin | 80 cubes (52 head and hair, 28 gown) | 80 |
| Sceptre | 430 quads, 128 x 128 texture and glow | 2000 |
| Path of Totality | 290 quads at its peak, seen from 24 sides at every half tick | 300 |

## Moving groups (`model/moving_groups.json`)
Ear crystals, front locks, hair at the back, the burning rim (turns slowly), hip crystals, train (swings further back when running), hand moon (turns and bobs), and the small moon on the sceptre. `motion.png` shows them.

## Made with
- Sceptre: modelled, unwrapped and rendered in Blender 5.3 (as a Python module, no window), by `source/build_sceptre.py`; the `.blend` is in `weapon/`.
- Skin, geo pieces and gown: script-made with `npc_skin_guide/tools/skin_kit.py`. NOT made in Blockbench or Blender.
- Effect: script-made solids in the OrderMesh shapes, `effects/path_of_totality.py`.

## Checks
`skin_check.py` on the skin and both geo pieces: 0 FAIL, all three "ok" (run again after the review).

## Changed in the art review
- The black sun is a quarter bigger, closer to the back, and its flames now light up; the crown rays are more golden, fewer in front, with dark crystals between them; the crescents read as moons; the band has no black squares any more (they looked like a second pair of eyes).
- Brighter hair, fringe under the band and off the eyes, side strands that get thinner to the tip.
- The sleeves fall back at the elbow (before, they looked like a second, black arm) and no longer swallow the sceptre's shaft; the pose keeps the sceptre beside the face.
- Rounder hand moon with craters; crystals with cyan and rose facets.
- Effect: the rim has a dark and a bright side, the ground crystals stand on the ground, the light leaves the sceptre itself.

## Weak points
- The cube budget is full; any extra piece must replace one.
- Glow covers about 15 % of the head piece (burning rim, crescents) and about 14 % of the gown piece (hand moon): over the standard's 5 %.
- The black sun hangs on the body and the crown on the head: when they look steeply up, the crown rays can poke through the sun. From behind, the sun hides the head and the upper hair.
- The sceptre is placed by hand for these pictures; from their right it can still cover part of the face. In the game the grip table decides.
- They are about 2.9 blocks tall with the sun: under a two-block ceiling it pokes through.
- Path of Totality is long (66 ticks, 3.3 seconds) and its black sun stands about six blocks high.
- Swaying hair, the turning rim and the hand moon need the moving groups to be wired in; in-game movement and lighting are untested.
