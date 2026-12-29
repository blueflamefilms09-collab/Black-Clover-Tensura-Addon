# Sealing Magic: wiring (nothing is wired in; nothing was seen in the game)
Take HqSealing.java, assets/anime_multiverse/paint_figures/sealing_tome.txt, tex/magic_own_draft.png, tex/magic_kit_draft.png (only the grimoire needs it). Everything else in the folder belongs to dropped designs.
- Colour: everything takes its colour from the sent tint (SealTint): gold, and white-blue for the three blues. No second sheet is needed any more. The mod's default is gold, the films show white-blue.
- `front` / `frontburst`: the first person and the crack sigils on a body need the caster's look.
- CRACK SIGILS ON A BODY: drawn here on boxes the size of a standing player that looks along the line of sight. On a turned, walking or differently built target they would stand beside it. In the game they belong on the model as a layer, the way the curse marks are done; the picture (0,0,512,512 of the sheet, middle = heart, 200 pixels to a block) is made for that.
- inverse_release: SEAL_ORBIT is sent at the feet: lift by one block. Only the first three friends get it (cap in the code). The caster's own copy hides itself in first person; hide it for the others too, or the caster stands in a cube.
- seal_gate_closing: the hit is at tick 0, the cube shuts at tick 10.4 at the end of the line. It always runs the whole line, through walls too.
- seal_stamp: end the flight at the hit. 40 ticks = the two seconds of the seal; for a boss one second.
- ultimate_sealing: one zone of 210 ticks at radius 14, stop it when the wind-up breaks off; release once, 60 ticks, power 14; the blows at 0, 10, 20 are inside.
- Flat ground is assumed by rings and cracks on the ground.
