# Tempest Dancer (`tempest_dancer`, SSR, warrior): look and weapon

**Preview only. Nothing here is in the mod.** Every picture is an offline render of the shared tool, never a picture from the game.

| Picture | Shows |
|---|---|
| `look_before_after.png` | today's shared warrior skin above, the proposal below, same camera and scale |
| `look_details.png` | face, clasp, dress, back, both fists on the handles, arms and legs at 45 degrees, trousers |
| `weapon.png` | the war fan from the front, three-quarter, edge, back, close, in the hand |

**From the card:** brown skin, turquoise eyes, dark violet hair in a high ponytail over their right shoulder, gold crown clasp with a turquoise tassel, earrings, plum and gold bodice with a stone at the collar, gold upper arm rings, long gloves, the big gold hip plate with hanging drops, violet silk with gold hem and peacock marks, sashes in the wind, two fans with curved steel claws, one low and one raised.

**Theirs alone:** the ponytail is two ropes of hair twisted round one another, with two closed glowing wind rings, one over the bend and one round the hanging part; wide trousers; two fans.

**Changed from the card:** chest, belly and legs are covered (closed bodice, wide turquoise trousers, slippers). The shoulders, the elbows and the hands are bare. The wind rings are not on the card, they come from the roster.

**Colours:** violet and plum, turquoise second, gold on hems and jewellery. Only wind light glows: the rings on the body, claw edges and rivet stone on the fans.

| Part | Count | Made with |
|---|---|---|
| Skin 64 x 64, slim arms | `hinata` head, eyes and hair repainted | script-made (`skin_kit.py`) |
| Hair, clasp, rings, earrings | 34 cubes | script-made (geo json written by `source/build_look.py`, not Blender, not Blockbench) |
| Clothes and jewellery | 31 cubes, 65 together (limit 65) | script-made, the same |
| War fan, one mesh for both hands | 692 quads, 1384 in the hands (limit 1500), 1.42 blocks from tassel to claw | **modelled in Blender** 5.3 (Python module, no window) by `weapon/make_fan.py`; colours painted by the script |

`skin_check.py --geo`: 0 FAIL for both pieces. Glow: 2.6 % of the painted pixels of the pieces (limit 5 %). A trial run of the mod's baker into a temporary folder read `after.json` and `source/groups.txt` without special code: 1741 quads for everything worn and held, 23 groups.

**Changed in the review:** the three open turquoise bars looked like loose metal brackets. They are two rings now, closed all round with cut corners, that sit round the hair and glide a little along it instead of turning.

**Honest weak points**
- The fans are wide (about 1.5 blocks). Swung hard they can pass through the ponytail or the skirt; no attack was tried.
- The raised left arm is part of the outline. The idle and the walk must keep it up, or the look loses much of the card.
- The tassels on the handles are stiff.
- The mouth is only a hint of the card's grin.
- From the side the sashes and the tail are flat boxes, seen on their edge.
- Not seen in the game: motion, light, how it looks from far away.
