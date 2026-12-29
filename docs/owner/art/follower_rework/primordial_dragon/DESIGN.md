# Primordial Dragon: look, sword, signature effect (preview, nothing is in the mod)

All pictures are offline renders, not pictures from the game. They/them. "Before kings, before gods, I was."

## Two versions, the owner chooses
- **A, on two legs** (most of the work): player skin plus cubes, so it fits the follower system that exists. The player's own head box is painted and plated as the neck; the dragon's skull sits 4 pixels higher and further forward on it, so the jaw hangs clear of the chest. Carries the greatsword Firstfang.
- **B, on four legs**: a cube-built dragon as large as a horse. Same head, wings and paint. No sword: claws and fire. It needs its own model, renderer and animations in the mod, so it is clearly more work to add.

## From the card
| Card | Here |
| --- | --- |
| Black scales with molten gold edges | Near-black violet scales in rows, gold only along plate edges and bands |
| Mother-of-pearl shimmer | A few violet, pink and cyan texels on scales, wing skin and wide horns |
| Gold horn crown, swept back | Two great horns with prongs, three smaller ones between; the left great horn is broken and glows at the break |
| Gold belly plates, huge gold claws | Banded belly, thick claws on black knuckles |
| Torn black wings with pearl light | Two-part wings with bones, torn lower edge, pearl towards the rim |
| Throat with the first fire | Open jaw with a three-tongued flame on the tongue that glows, gold plates up the throat |
| Broken gold moon | Not worn all the time (it would float); it appears in the signature move and as the sword's pommel |

## Colours
Black `#17122A`, scale light `#332A4C`, gold `#FCC244`, dark gold `#9A5C18`, pearl pink `#E08FD2`, pearl cyan `#7FE0EA`, fire `#F06A12`, heart `#FFFBE2`.

## Counts
| Part | Size |
| --- | --- |
| Version A | 77 cubes on top of the skin (59 body, 18 armour; limit 80) |
| Version B | 104 cubes in all, no skin under it. This is above the 80 set for cubes on a skin |
| Firstfang | 515 quads with glow (limit 2000), 2.15 blocks long, held at the grip |
| Breath Before Dawn (move of The First Fire) | at most 298 quads (limit 300), counted on every tick from 12 directions |

## Moving groups
Suggested movement; it was tried in the effect's poses, there are no animation files yet.

| Bones | Movement |
| --- | --- |
| `jaw` | 4 degrees while breathing (40 ticks), 26 more when they roar |
| `wing_r`, `wing_l` | 7 degrees, 80 ticks; fold before the breath, open with it |
| `hand_r`, `hand_l` (outer wing, child of the wing) | the same, 10 ticks later |
| `tail_1` to `tail_6` (chain) | 3 to 8 degrees, each part 8 ticks after the one before |
| B only: `neck_1` to `neck_3`, `x_head`, `leg_*` with `leg_*_low` | neck 2 degrees in turn, legs bend in two parts |

## Signature move: Breath Before Dawn (84 ticks)
1. Ticks 0 to 26: sixteen blocks fly together into a cracked gold moon behind them. Four drops of its light fall into the open mouth.
2. Ticks 26 to 58: the breath runs 14 blocks. White twisting heart, see-through cups of fire that run forward, loose flames spiralling round it. Black scales with a gold edge stand up along both sides and show how wide it hits. Six fangs at its head bite shut at tick 44.
3. Ticks 58 to 78: the breath leaves the mouth and runs out, the moon falls to pieces, the fangs fly apart, the scales sink.

It lasts under 4.5 seconds and has at most three halos.

## Made with what
- **Blender** (run by a script, without its window): Firstfang, model and texture bake (`weapon/make_sword.py`, `weapon/firstfang.blend`).
- **Script-made, not made in Blockbench or Blender**: skin, all cubes of A and B, their textures and glow masks (`source/`), and the effect (`effects/the_first_fire.py`).
- Pictures: the shared preview tool, unchanged. Again: `source/make_sheets.py`, `effects/render.py sheet`, `effects/render.py gif`.

## Weak points
- Version A is still busy: gold claws, horns and sword compete from far away. Knee and elbow blades were taken off in the review to calm it.
- The two horns, prongs and wing hooks end in square tips, not points: that is what whole cubes allow.
- One of the six fixed heads is on the skin (it shows when the game leaves the cubes away at a distance), but up close the skull and throat plates cover it: the face you see is the dragon's own.
- With the skull on top they are about 3 blocks tall to the horn tips; under a low roof the horns go into the ceiling.
- The skin has 25 colours, the lowest number the guide allows.
- Measured with straight arms: at a 45 degree swing the blade clears the head by 1.7 pixels; from about 70 degrees up it touches the snout. Attack animations must turn the arm outwards a little.
- Version B is over 80 cubes and has no walk. Its back is at the height of a horse's, but neck and horns reach about 3.7 blocks.
- The effect is at 298 of 300 quads, so nothing can be added. The moon is large and stands above and behind them; under a low roof it would go into the ceiling.
- Looked at from the side, from above, from behind and from the foe's place. From straight ahead the breath is short and its open end shows the inside of the cups; the fangs cover most of it.
- Nothing was seen in the game.
