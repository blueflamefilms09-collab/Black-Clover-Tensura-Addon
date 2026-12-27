# Shadow Ronin (SSSR warrior): look and katana, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders made with `_tool/preview.py`, not pictures from the game.
Pictures: `look_before_after.png`, `look_details.png`, `weapon.png`. Idle groups: `source/groups.txt`.

## What comes from the card
- Black hair in a rough topknot: one tail of four curved locks out of a red tie, swept back and to their right, with two short ends sticking up; a parted fringe above the brows and long side locks; the red cord round the head with a knot and tassel behind the right ear.
- The broken pale demon mask, pushed round to the left side of the head: horn stump, brow, dark eye, fangs, red crack, one side broken off. No pixel of the face is behind it from the front.
- Clear tanned face (forehead, brows, eyes and mouth all free), hair framing the cheeks, dark straight brows, pale gold eyes, a half smile.
- Black kimono with dark red lining, the pale inner collar, the red cord across the chest with its looped flower knot, gold bead and tassel.
- One samurai shoulder guard, on the left arm only: four red-black lacquer plates with thin gold rims, red lacing, a gold flower.
- Grey-brown linen sash with a knot, a red tie, wide pleated trousers, wound dark forearm wraps, dull gold grass on sleeves and hems.
- One katana, drawn; the dark lacquer sheath runs through the sash at the left hip in one gentle curve (five short pieces, 4.5 degrees each), with a gold mouth, a slot and a gold tip; the left fist closes round it.
- The torn black-red cloth that drifts round them on the card is a long scarf that falls from the sash behind the right hip.

**My own additions:** the glowing red moon (from the card's sky) as a round clasp on the sash and as a crest on the back, the red light in the mask's eye, the straw sandals. The card shows a deep neckline; here the kimono closes under the throat.

## Colours
Warm black 18131a to 66545a, dark red 61101d to b23030, bone f4ead2, grey-brown linen 8b7c72, old gold and bronze 7a4c22 to e2b85e. Only the moon clasp and the mask's eye glow.

## Numbers and tools

| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64, the guide's fixed head "folgen", face and hair repainted | base skin | script (`skin_kit.py`) |
| Hair, cord, tassel, mask | 33 cubes | script |
| Kimono, cords, sash, coat, scarf, sheath, shoulder guard, sleeves, trousers | 38 cubes; **71 together** (75 allowed) | script |
| Glow | 13 pixels, 0.3 % | script |
| Katana "Moonset" | 596 quads (limit 1500), 1.95 blocks long | **geometry made by script in Blender 5.3 (its Python module), `.blend` kept**, colours painted by script |

"Script" is the rule 15 fallback. Nothing was made in Blockbench, and nobody modelled by hand in the Blender window. The katana uses the builder of the remade relic katanas (`weapons/katanas/tools`), with its own proportions, steel, temper line, guard and fittings.
`skin_check.py --geo`: 0 FAIL, 0 warnings. A dry run of the mod's own baker (`bake_looks.py`, written to a temporary folder) reads `after.json` and `groups.txt` without special code.

## The katana
Gentle curve with the edge on the outer side, ridge line, swept point, uneven temper line, gold collar, round iron guard with a gold rim and grass blades cut through, black wrap in diamonds over white ray skin, gold leaf ornament. Warm shine on the steel near the guard, as on the card; no flames, no sparks. The fist closes right behind the guard and the end of the hilt shows on the other side of the hand.

## Art director's pass
Face: lighter skin, the jaw two pixels narrower between the hair, the scar taken out (it is not on the card and read as a stain), hair down to the ears at the temples. The mask is turned a little more to the front. The scarf is thinner and ends in one torn strip. The moon crest on the back is a clean moon that sets behind the sash, with one gold grass stalk.

## Weak points, honestly
- Only seen in offline renders. Glow, light and motion in the game can differ; the groups were not seen moving.
- The sheath belongs to the hip and not to the arm. If a move lifts the left arm, the hand leaves the sheath, and the sheath stays empty until the katana is put away; there is no drawing animation here.
- With the arm swung 45 degrees back and not turned outward, the blade passes the right leg. The proposed swing is only 30 % for that reason.
- At a full 45 degree step the trousers cut slightly into the coat and sash ends.
- From far away the red cord, knot and tassel on the chest run together into one red shape.
- In the exact three-quarter view the blade is foreshortened, because it points forward and outward.
- The mask sits at the side so that the face stays free: from the front it shows half turned, from their left in full, from the right only its horn and edge.
- From straight behind their right side the scarf and the sheath are two long lines close together.
