# Emberwake Staff, version 2 (PREVIEW, nothing is wired into the mod)

Pictures: `before_after.png`, `in_hand.png`, `moving.gif`. All are offline Blender renders, not the game. Nobody has seen this staff in the game yet.

**The fire in the pictures is a stand-in drawn by us.** There is no Minecraft client on this machine to take the real picture from. In the game it
would be Minecraft's own moving fire, so the flames will look a little different there.

## What it is

- **The blazing orb stays**, with the first draft's look, a fifth smaller. It is still bigger than the shipped staff's orb.
- **The circle is now a small ring of fire runes.** The shipped staff's gold ring with its four studs became the rail, and ten runes stand on it:
  ember, hearth, flame tongue, sun, ash, torch, spark, kindling, smoke, wildfire. Pale gold with a dark edge, so they read in front of the orb.
  The smoke rune is this staff's own drawing (three plumes over a bed of coals); the shared one looked like a letter S.
  One slow turn takes 12 seconds. No glass bubble.
- **Minecraft's fire, shrunk**, burns on top of the orb: two crossed pictures, 4 quads.
- **The flame wings stay**, a fifth smaller, with five long and three short feathers on each side (the short ones on the front only).
- **The pole** is the shipped staff's warm brown wood (its own three browns), burnt black in patches, more of them toward the head, with a few ember veins.
- **Six sparks** hang still above the head, clear of the runes and the wings. They are part of the model, not particles.
- **The halo** is a weak, soft light close round the orb.

## How it is held

Exactly where the shipped staff is held. The pole below the head was rebuilt to the shipped staff's measurements: same length from butt to orb, same hold
point, and the wrap, bands and tassel at the same heights. The item model's display values are unchanged. The dark pole runs through the fist and the
gold butt comes out behind it, as on the original. The first draft was held in its middle and was much longer; that is gone.

In first person most of the head is beyond the top right of the screen. The shipped staff does the same, and it was not changed.

## Cost (quads)

| | shipped | first draft | version 2 |
|---|---|---|---|
| in the file | 654 | 1568 | 686 + 4 fire |
| **drawn per staff per frame** (turning parts that glow are drawn twice) | **826** | **1746** | **734** |

42% of the first draft, and less than the shipped staff. The magic parts are 54 quads: runes 20, sparks 24, halo 6, fire 4 (limit about 60).
No particles, packets or entities. Four copies on one screen: 2,936 quads.

## Left out

Against the **shipped** staff:
- 8 of its 14 sparks (6 stay), and the sparks no longer circle; they hang still. One number in the model file makes them drift again.
- The gold ring's steep tilt and its wobbling turn. It now lies flatter and turns in its own plane, so the runes can stand on it.

Everything else is there: brown wood, orb, four gold prongs, gold ring and studs, gold socket, wrap between three gold bands, tassel, upper band, gold bell and point.

Against the **first draft**:
- The large rune circle behind the head (replaced by the rune ring), and the four gems on its gold ring.
- The tall painted flame (replaced by Minecraft's fire), the light round the pole, and most of the big halo.
- 4 of its 10 sparks; on each wing one long feather and seven of the ten short ones (three stay, on the front only).
- The gold vine on the pole, the four leaves under the cup, the ember bead in the butt, and one of the two ribbon tails (now the shipped tassel).

## If it goes into the mod

- `model/emberwake_staff.txt` and its two skins use the mesh format the mod already reads; the runes turn with the existing `orbit` lines.
- **The fire needs a small piece of new code** in `client/WeaponRenderer.java`: draw the four quads of `model/fire_quads.txt` at full brightness with the
  block-atlas pictures `minecraft:block/fire_0` and `fire_1`. The game animates them by itself. Nothing of Minecraft's is copied into the mod.
  `model/standin_fire_*.png` are for the preview only and must not be shipped.
- The fire follows the staff, so it points forward when the staff is held level. It does not turn to burn upward.
- Then look at it in a game: both hands, first person, item frame, shader pack.

Made with `source/build_emberwake.py`: scripted shapes run through Blender's Python module (`model/emberwake_staff.blend`), not sculpted by hand.
Blockbench was not used. `first_try/` holds the pictures of the earlier stopped run.
