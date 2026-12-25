# Wavecaller Staff, version 2 (PREVIEW, nothing is wired into the mod)

Pictures: `placement.png`, `before_after.png`, `other_contexts.png`. All are offline Blender renders, not the game. Nobody has seen this staff in the game yet.
The look is the approved version 1 (`../wavecaller_staff/DESIGN.md`). Version 2 changes where it is held, how the fork is turned, and its cost.

## How it is held

- **Option B (the upright hold) is dropped.** It made the staff float in front of the hand.
- **The original staff's own display values are used in all seven places**: first and third person, right and left hand, ground, slot (gui) and item frame.
  They are read from `models/item/wavecaller_staff.json`; none were changed.
- The middle of the new red wrap lies exactly on the middle of the original's red wrap in all seven, on the same line. `render_staff.py` checks this on every run.
- **As on the original, the middle of the wrap is at the front face of the fist.** A little under half of the red wrap is inside the hand and
  a little over half shows in front of it. That is where the original was held, so it was kept.
- In first person the wrap sits at the bottom edge of the screen, as the original's does.

## Changes you can see against version 1

1. **The fork is turned a quarter, back to the original fork's direction.** In the hand the open fork is now seen from the side of the holder, and from
   straight ahead it is edge-on, like the original. In the item frame, the slot and on the ground it now shows its open face (version 1 was edge-on there).
2. **Fewer loose drops: 8 instead of 15** (3 of 6 along the shaft, 5 of 9 round the head). Visible if you count them.
3. **The aura has two steps instead of three or four**, each a bit stronger. At normal size it looks the same. Close up, the steps are a little
   easier to see and the faint outermost rim is slightly narrower.

Everything else is the same: every body, orb, light-line and water-stream piece matches version 1, and so do the skins. Both water streams lead with their bright head.

## Cost (quads)

| | version 1 | version 2 |
|---|---|---|
| body | 448 | 448 |
| glow and aura shells | 968 | 696 |
| orb, light lines, two water streams | 276 | 276 |
| shaft current and its drops | 124 | 106 |
| head drops | 54 | 30 |
| **in the mesh file** | **1870** | **1556** |
| **drawn per staff per frame** (moving parts are drawn twice) | **2324** | **1968** |

No particles, packets or entities. Worst case for one player's four follower copies: 7,872 quads per frame (was 9,296).

## Left out

- Against the shipped staff: no part, idea or colour. The three-pronged gold fork, teal gem (now the orb and the collar gems), navy shaft, red wrap between gold
  bands, and gold foot with a teal tip are all there.
- Against version 1: 7 loose drops and the extra aura steps, as listed above. To bring them back, copy the `drop` and aura lines from version 1's `build_staff.py`.

## If it goes into the mod

Follow version 1's port steps with this folder's mesh and skins, but keep the original's display block unchanged, with `"nusmp_display_preset": "manual"`.
Do not use version 1's display table. Then look at it in a game: both hands, Better Combat swings, item frame, shader pack.

Made with `build_staff.py`: scripted shapes run through Blender's Python module (`staff.blend`), not sculpted by hand. Blockbench was not used.
