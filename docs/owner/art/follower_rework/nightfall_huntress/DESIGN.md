# Nightfall Huntress (UR, archer): design
PREVIEW. Nothing of this is in the mod. All pictures are offline renders, not pictures from the game.

**From the card:** wolf ears with pale fur on a violet, gold-edged hood; long wild black hair; one golden eye and a patch over the other; violet cowl, silver mail, two belts with a gold moon; torn dark leather over one shoulder only; gold-banded bracers and fingerless gloves; the eclipse as a thin ring behind them, a little broader on its lit side; the gold crescent bow with star lattice and a small moon on a chain.
**Changed:** the card's bare thighs and shoulder are covered (dark trousers, a sleeve on their left arm; only their right upper arm is bare). The feather mantle is torn leather, because real feathers belong to Ravenshot.

**Colours:** black-violet (about 60 %), violet cloth and silver mail (30 %), pale gold (10 %). The skin is on the slim arm model.

**The bow, Umbral Crescent:** one crescent moon from tip to tip, 2.3 blocks long (their own height and a bit more). Violet wrapped grip between two gold bands in the fist, a gold string between the horns of the moon, a ring in front of the knuckles that the arrow passes through. Stages: at rest, _nock, _pull1 to _pull3, _full.

| Part | Count | Made with |
|---|---|---|
| Skin 64 x 64 | - | script-made (skin_kit.py) |
| Hood, ears, hair, eclipse ring | 51 cubes | script-made geo (fallback, not Blockbench) |
| Cowl, belts, mantle, cape, skirt, bracers, closed fist, boots | 29 cubes | script-made geo (fallback, not Blockbench) |
| Bow | 756 quads at rest, 874 with the arrow (limit 1500) | modelled by script in Blender (bpy), colours painted by script |

80 cubes of 85 allowed. skin_check.py with --geo: 0 FAIL for both pieces. Glow on 1.2 % of the pieces' pixels.
**Moving:** hair, locks, ears, cape, mantle, sleeve, skirt, belt charm; the eclipse ring turns slowly. Line in source/groups.txt; a try-out with the mod's own baker, written to a temporary folder, went through (24 groups).

**Third pass (what changed after the first look):** ears from tall horns to short wolf ears; white block on the ring removed; bow from 1.85 to 2.3 blocks, sparks, beads and half the thorns removed, string and edge from white to gold, grip from black to violet; fingers that close round the grip; the patch no longer looks like a second eye; gold moon on the back of the hood and a real crescent as buckle.

**Weak points**
- It is still a dark figure. In the last pass the hair became cool violet-black and the leather warm brown-black, so they part in daylight; in a dark place they still run together, and the gold carries the outline.
- Seen from the side, the ears are thin (2 pixels).
- The bow is long, so the bow arm has to stay raised. If an animation lowers it, the lower horn goes into the ground.
- When they aim, the bow covers part of the face from the front left.
- The eye patch is only 3 x 3 pixels; from far away it reads as a violet spot.
- How the look moves has not been seen in a game.

Rebuild: `<python with bpy> -B weapon/make_bow.py`, then `python3 -B source/build_look.py`, then `python3 -B source/sheets.py`.
