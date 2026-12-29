# Verdant Oracle: design (preview only, nothing is in the mod)

UR, healer. All pictures are offline renders, not pictures from the game.

## What comes from the card
Brown skin, long elf ears with gold leaf earrings, small deer antlers with a green leaf at the tip, a wreath with big white flowers with gold hearts, leaf-green hair to the ground with lighter willow twigs hanging in it. A dark green gown with a high gold-edged collar and gold vine lines, off-shoulder rings of gold twigs and leaves, wide white sleeves with a gold hem and embroidered twigs, leaf bracelets, a belt of gold twigs with a hanging leaf jewel. In both hands the seed of light with two big leaves and one small one, and light running down between the hands.

**Changed on purpose:** on the card the head is thrown back and the eyes are closed. Here the eyes are half open under gilded lids, so that the face can be read. The shoulders are free as on the card; chest, belly and legs are covered.

**Not like the others:** the World-Tree Guardian is a tree with a branch crown and a shield; this is a person under a wide cloak of leaf hair, with small bare antlers. The Grace of the First Dawn also holds something in both hands, but is pink and white with wings and a flat lotus; this is a tall sprout, green and white, without wings.

## Colours
Leaf greens in seven flat steps for hair and twigs, a cooler dark green for the gown, warm white, gold, brown skin; the seed (pale yellow-green) is the only thing that shines strongly. The skin has 30 colours.

## Counts
| Part | Count | Limit |
|---|---|---|
| Cubes on the skin | 85 (62 hair, wreath, flowers, antlers, ears; 23 gown and sleeves) | 85 |
| Firstleaf, the seed | 779 quads (518 body, 261 glow), 0.95 blocks from the drops to the leaf tips | 1500 |
| Moving groups | 13 (`source/groups.txt`) | |
| skin_check.py with --geo | skin and both cube pieces ok, 0 FAIL | |

A trial run of the mod's baker into a temporary folder read `after.json` and `groups.txt` without special code: 85 cubes, 916 solid and 261 glow quads, 20 groups. Nothing was written into the mod.

## What was made with which tool
- **Firstleaf:** geometry made in Blender's Python module by a script (`weapon/make_seed.py`, `.blend` kept). Not shaped by hand in the window; colours painted by script.
- **Skin:** script with the repo's skin kit, on the fixed head "charlotte"; the face pixels and the fringe are painted over it.
- **Hair, flowers, antlers, gown:** cubes written by a script (`source/build_look.py`). **Not made in Blockbench or Blender:** the fallback that rule 15 asks to report.

Build again: `python3 -B source/build_look.py`, `weapon/make_seed.py` with the Blender Python, `python3 -B source/sheets.py`.

## Honest weak points
- From straight ahead the white flowers and sleeves look light grey: the game's light on a figure takes about a quarter off faces that look forward.
- The eyes are two pixels wide each. The face reads as calm and a little serious, not as smiling.
- Seen from the front the sprout's leaves cover the collar; the leaves were made smaller and lower so that the chin stays free.
- The four willow twigs beside the face are sheets without thickness: from exactly the side they are a thin line. The two flowering ones behind are one pixel thick.
- Behind, two dark lengths hang under two lighter ones that stand off, and the flowering twigs hang free of them; at the cube limit there is no room for more strands.
- The seed hangs on the right arm. Both arms must keep the hold (no walk swing), as with the Grace; a move that lifts only one arm takes the seed with it.
- At a 45 degree leg swing the gown opens between the legs, because each half goes with its own leg.
- The hair is wide (about 1.8 blocks) and will go through walls in narrow rooms.
- The hair from the shoulders down hangs on the body, the rest on the head: when the head turns far, a small step can show at the shoulders.
- The motion itself was only checked for being readable by the baker, not looked at in movement.
