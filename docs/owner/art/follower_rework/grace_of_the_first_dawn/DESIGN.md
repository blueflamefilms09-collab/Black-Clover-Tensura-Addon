# Grace of the First Dawn: design (preview only, nothing is in the mod)

SUR, healer. All pictures are offline renders, not pictures from the game.

## What comes from the card
Long wavy rose-pink hair, warm light-tan skin, golden-green eyes, a crown of clear crystal petals on a thin gold ring behind the head, a small gem on the brow, large white feathered wings, a flowing white dress with gold filigree and a crystal star at the neck, off-the-shoulder sleeves, long ribbons, and a white lotus with a small rising sun in both hands.

**Not like the War-Doll Seraph or the Dawnbreaker Knight:** no armour, no blades. The wings rise above the head in three rows of near-white feathers, the crown is a ring of petals, and the signature is a flower instead of a sun behind the back.

## Colours
Warm rose hair with paler tips, light warm skin, golden-green eyes, warm white cloth, gold, ice blue and lilac crystal, sun orange. The 64x64 skin has 18 colours. Every material is a few flat colours: no shading noise anywhere, so the large areas stay calm.

## Counts
| Part | Count | Limit |
|---|---|---|
| Cubes on the skin | 95 (37 hair, 15 crown and jewels, 24 wings, 19 dress) | 95, raised from 80 for this look |
| Dawn Lotus | 1408 quads, 256 texture, about 0.35 blocks high | 2000 |
| Lotus of First Light | peak 290 quads at tick 39, checked every half tick from 24 places | 300 |
| Skin check | skin and both cube pieces: ok, no FAIL | |

With three allies helped, as in the pictures. The game version must cap the drawn allies at three, or thin out the petals for more.

**Why 95 cubes:** the card is known by three big shapes at once: waves that bend several times, feathers in rows, and a crown of petals. With 80 the hair was a box with bars and each wing one row of planks. The 15 more went into bends in the hair, the rounded top and the feather rows.

## What moves
Exact cube numbers: `model/moving_groups.json`. Preview: `motion.png`.

| Group | Swing in degrees (x, y, z) | Period in ticks |
|---|---|---|
| wing_r, wing_l | 2, 7, 3 (mirrored) | 80 |
| hair_fall | 4, 0, 1.5 | 70 |
| locks_side | 3, 0, 2 | 64 |
| ribbon_r / ribbon_l | 9, 5, 9 (mirrored) | 56 / 62 |
| crown | 0, 0, 2.5 | 120 |
| the small sun in the lotus | turns slowly all the way round | |

The skirt, the front panel and the train are in halves that follow the legs; the sleeves and the fingers follow the arms.

## What was made with which tool
- **Skin:** script, with the repo's skin kit. It starts from the kit's fixed head "folgen", but the face and the hair pixels on it are painted over by hand rules.
- **Hair, crown, wings, dress:** cubes written by a script (`source/build_look.py`) as Bedrock geo files. **Not made in Blockbench or Blender:** this is the fallback the project rules ask to report.
- **Dawn Lotus:** geometry made in Blender's Python module by a script (`source/make_lotus.py`, `.blend` kept). Nothing was shaped by hand; the texture is painted by script, not baked.
- **Effect:** script-made solid shapes (`effects/lotus_of_first_light.py`). It uses no picture textures except two soft glow spots round the sun.

Build again, from this folder: `python3 -B source/build_look.py`, then `source/make_lotus.py` with the Blender Python, then `python3 -B source/render.py`.

## Honest weak points
- The whites still look light grey from the front, and the wings clearly grey from behind: the game's own light on a figure takes about a quarter off every face that looks forward. The paint is already near white.
- The eyes are only two pixels wide each, and the smile is a small two-pixel mouth: it reads as calm more than as smiling.
- The two front locks touch the raised upper arms, and at a 45 degree swing backwards the hands go through the side waves. Seen from most sides it looks like hair lying on the arm.
- From straight ahead the arms are short, because they reach towards the viewer. The sleeves and the gold bands are seen best from the side.
- The ribbons are sheets without thickness: from exactly the side they are a thin line.
- From the side the hair over the ear is one plain plate.
- The wings are wide and will poke through walls and doors in narrow rooms.
- The petals hide the Grace from the chest down during the bud (about half a second).
- 95 cubes are 15 over the proposed budget for one follower; the levels of detail in STANDARD.md matter more here.
- The preview tool sorts whole faces of the effect and has no true depth there, so crossing shapes have to be looked at in the game.
- The giant lotus is about ten blocks wide: on slopes and in caves the petals will go into the ground.

## Round 2 (the pictures and files before it are in `round1/`)
- **Hair:** rounded top in steps, a side parting with three loose strands, waves of three to five lengths that change direction, over both shoulders in front, wide at the sides, to the hips behind; warm rose with pale tips.
- **Face:** four variants compared twice (one set is `round1/face_variants_tried.png`); the calmest one won. Lighter skin, golden-green eyes with a dark lash and white, soft brows, nothing in front of the eyes.
- **Arms:** two separate arms, bare shoulder, gold band, white sleeve, gold band; the fingers bend up under the petals, with a gap between the hands and to the body. The lotus itself is unchanged, it is only held a little higher and further forward.
- **Wings:** near white with a faint rose shade, three rows with lighter ends, swept up over the head.
- **Ribbons:** two thin curved silk sheets a side instead of stiff boards.
- **Dress:** long white folds, one gold line with one crystal, the crystal star at the neck. No panel is cut by a step any more, because the front and the train are split between the legs.
- The arms in the signature move start from the new hold; the effect itself is unchanged (peak 290 quads).

## Changed in the art check before that (round 1)
- The lotus and the hands sit lower: from the front the mouth and the crystal star at the neck are now free.
- The face is one calm skin tone, with clearer eyes.
- Wider waves at the sides and the back; no dark single pixels in the hair; warmer white feathers without holes.
- Cleaner crystal petals, broader ribbons that fall with the dress, a plain gold sun in the lotus.
- The big petals of the signature move no longer have gaps at the points; the moving picture keeps one set of colours.
- Four skill names were changed because they, or nearly the same words, already exist in the mod or in another follower's plan.

## What the game needs before this can be built in
- A two-handed hold: today a follower holds a weapon in one hand.
- The follower part loader does not yet turn single cubes or move the groups above; without that the wings, waves and crown would be drawn wrong.
- A check that sheets without thickness (the ribbons) are drawn from both sides.
- Glow masks for the cube pieces and the lotus, and the slowly turning sun.
- The effect ported to the mod's own solid effect drawer.
