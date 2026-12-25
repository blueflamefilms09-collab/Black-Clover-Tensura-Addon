# Grace of the First Dawn: design (preview only, nothing is in the mod)

SUR, healer. All pictures are offline renders, not pictures from the game.

## What comes from the card
Long wavy rose-pink hair, warm light-tan skin, golden-green eyes, a crown of clear crystal petals on a thin gold ring behind the head, a small gem on the brow, large white feathered wings, a flowing white dress with gold filigree and a crystal star at the neck, off-the-shoulder sleeves, long ribbons, and a white lotus with a small rising sun in both hands.

**Not like the War-Doll Seraph or the Dawnbreaker Knight:** no armour, no blades. The wings hang in a drooping arch with blush tips, the crown is a ring of petals, and the signature is a flower instead of a sun behind the back.

## Colours
Rose hair, tan skin, warm white cloth with lilac folds, gold, ice blue and lilac crystal, sun orange. The 64x64 skin has 27 colours.

## Counts
| Part | Count | Limit |
|---|---|---|
| Cubes on the skin | 80 (56 hair, crown, wings; 24 dress) | 80 |
| Dawn Lotus | 1408 quads, 256 texture, about 0.35 blocks high | 2000 |
| Lotus of First Light | peak 290 quads at tick 39, checked every half tick from 24 places | 300 |
| Skin check | skin and both cube pieces: ok, no FAIL | |

With three allies helped, as in the pictures. The game version must cap the drawn allies at three, or thin out the petals for more.

## What moves
Exact cube numbers: `model/moving_groups.json`. Preview: `motion.png`.

| Group | Swing in degrees (x, y, z) | Period in ticks |
|---|---|---|
| wing_r, wing_l | 2, 7, 3 (mirrored) | 80 |
| hair_fall | 4, 0, 1.5 | 70 |
| locks_side | 3, 0, 2 | 64 |
| train | 4, 0, 1 | 74 |
| ribbon_r / ribbon_l | 9, 5, 9 (mirrored) | 56 / 62 |
| crown | 0, 0, 2.5 | 120 |
| the small sun in the lotus | turns slowly all the way round | |

The skirt panels follow the legs, the sleeves follow the arms.

## What was made with which tool
- **Skin:** script, with the repo's skin kit and one of its six fixed heads.
- **Hair, crown, wings, dress:** cubes written by a script (`source/build_look.py`) as Bedrock geo files. **Not made in Blockbench or Blender:** this is the fallback the project rules ask to report.
- **Dawn Lotus:** geometry made in Blender's Python module by a script (`source/make_lotus.py`, `.blend` kept). Nothing was shaped by hand; the texture is painted by script, not baked.
- **Effect:** script-made solid shapes (`effects/lotus_of_first_light.py`). It uses no picture textures except two soft glow spots round the sun.

Build again, from this folder: `python3 -B source/build_look.py`, then `source/make_lotus.py` with the Blender Python, then `python3 -B source/render.py`.

## Honest weak points
- With the legs at 45 degrees the train and the skirt panels cut into each other.
- The wings are wide and will poke through walls and doors in narrow rooms.
- The whites look grey from the front in these renders, the wings most of all, because the feathers face half away from the light.
- The petals hide the Grace from the chest down during the bud (about half a second).
- The back petals of the held lotus touch the front of the dress. It is hidden from most sides, but it is there.
- The ribbons are stiff pieces with visible joints. Without their sway they look more like sashes than like the airy ribbons of the card.
- The top of the head is flat, as on every Minecraft head; the card's hair has more volume. All 80 cubes are used.
- The preview tool sorts whole faces and has no true depth, so crossing shapes have to be looked at in the game.
- The giant lotus is about ten blocks wide: on slopes and in caves the petals will go into the ground.

## Changed in the art check
- The lotus and the hands sit lower: from the front the mouth and the crystal star at the neck are now free.
- The face is one calm skin tone, with clearer eyes.
- Wider waves at the sides and the back; no dark single pixels in the hair; warmer white feathers without holes.
- Cleaner crystal petals, broader ribbons that fall with the dress, a plain gold sun in the lotus.
- The big petals of the signature move no longer have gaps at the points; the moving picture keeps one set of colours.
- Four skill names were changed because they, or nearly the same words, already exist in the mod or in another follower's plan.

## What the game needs before this can be built in
- A two-handed hold: today a follower holds a weapon in one hand.
- The follower part loader does not yet turn single cubes or move the groups above; without that the wings, waves and crown would be drawn wrong.
- Glow masks for the cube pieces and the lotus, and the slowly turning sun.
- The effect ported to the mod's own solid effect drawer.
