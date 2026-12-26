# Notes: Clockwork Golem icons

- **The art is scripted**: painted by local Python code (`make_icons.py` on the shared `_kit`). No image model was authorised, so none was used. Not hand painted, not made in Blender or Blockbench.
- Preview only. Nothing in the mod was changed and nothing was seen in the game.
- His kit has four skills with an icon (`KitRowsSssr.clockwork`): two Extra (still), one Unique and one Ultimate (16 frames, frametime 3). The passives and attacks inside them have no icon file of their own.
- Own parts on top of the kit: cog, lamp, head, fists, clock shield, tower, the small pushed or flying foe, the hopping stones. Only the big foe, flames, hit flash and frames come from the kit.
- Checked at a true 16 x 16 (area shrink): dome, clock and red foe read on the Bulwark, but the clock hands only as a dark mark and his eyes are lost. On the Fortress the cog is a round wheel with an uneven rim, single teeth are not countable. On the Sovereign the roof, white clock and both arms read.
- Rebuild: `python make_icons.py`. Give a folder and a picture path to also get every frame enlarged.
- After a yes: the moving strips go where `_kit/NOTES.md` says. Good still frames: Fortress 5, Sovereign 7 (counted from 0).
