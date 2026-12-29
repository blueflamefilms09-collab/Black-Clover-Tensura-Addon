# Wavecaller Staff, rune option (PREVIEW, nothing is wired into the mod)

An option next to the approved staff in `../wavecaller_staff`, which stays as it is. Pictures: `compare.png`, `moving.gif`, `in_hand.png`.
All are offline Blender renders; nobody has seen this in the game.

## The one change
Nine water runes from `../_runes` climb the pole in one steep spiral, from the foot to the collar, growing toward the orb.
- Below the hand: drop, rain, spring, whirlpool. Above it: fish, shell, pearl, wave, trident. The grip stays free.
- Above the hand they circle just outside the staff's own stream (radius 9.5 to 10; stream, drops and ribbons stay within 8.7), 8 units apart, so
  no rune ever cuts through the water or the ribbons. `add_runes.py` checks this for the whole turn and stops if it is not true.
- They turn at 2 degrees per tick with half the winding of the staff's own current, so they rise exactly as fast as the water.
- No ring round the orb, so it does not repeat the fire staff.

Orb, trident, streams, droplets, ribbons, colours, grip and hold: the approved mesh lines are copied unchanged and the runes are added after them.

## Cost
18 quads in the mesh (36 drawn: body and glow). Mesh 1870 -> 1888 quads (cap 3000), drawn per staff 2324 -> 2360. One more turning part.
No particles, packets, entities or new Java. Worst case, one player's four followers: 144 more drawn quads.

## Left out
Nothing of the shipped or the approved staff. (An earlier draft of this option had a tenth rune, tide; it crowded the upper pole and says the same as wave.)

## Port steps (only if the owner picks this)
Follow the steps in `../wavecaller_staff/DESIGN.md`, but take `staff_mesh.txt`, `staff_skin.png` and `staff_skin_glow.png` from this folder, and keep the
original item's display values unchanged. Do not use the display table in that file.

This option is built on version 1 of the staff (1888 quads with runes). Version 2 (`../wavecaller_staff_v2`, 1556 quads, fork turned a quarter) does not
have the runes. If the owner wants both, run `add_runes.py` on version 2's mesh and skins and look at the pictures again.

## How it was made
`add_runes.py` reads the approved mesh, skins and `staff.blend`, pastes the runes in an empty corner of the skin and adds one orbit layer (9),
also as an object in the `staff.blend` here. Scripted through Blender's Python module, not modelled by hand. `render.py` makes the pictures.

## Known limits
- Runes are flat cards that face outward, so at any moment one or two are seen edge-on.
- Under the collar it is a little busier than the approved look: as they turn, runes pass in front of the ribbons, their gold tips and the stream for a moment.
- Only today's hold is used (staff pointing forward). In it the runes are small, and from straight ahead the orb hides them.
- In that hold the hand covers one or two of the four lower runes while they turn.
