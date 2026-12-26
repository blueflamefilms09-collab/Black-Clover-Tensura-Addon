# Notes: Wavecaller Adept icons

- **The art is scripted**: painted by local Python code (`make_icons.py` on the shared `_kit`). No image model was authorised, so none was used. Not hand painted, not made in Blender or Blockbench.
- Preview only. Nothing in the mod was changed and nothing was seen in the game.
- The kinds come from the skill classes: Wave Lash and Pearl Ward are Extra (still), Tidecaller's Dominion is Unique (moves, frametime 3). He has no ultimate. The five passives and six actives inside Dominion have no icon file of their own.
- The My Hero Academia sets were studied for method only; no drawing or character of theirs is used.
- His body: the icons follow the look in the mod now. `weapons/wavecaller_adept/` holds a proposed new body (model, armour, parts, `look_before_after_*.png`) with a curled wave hat. If the owner approves that body, change the hat rows at the top of `SMALL` and `BUST` in `make_icons.py` and run it again.
- Checked by eye at 32 and 16 px on dark and light backgrounds next to the three reference sets. At 16 px the hat's prongs, the coral star and the gaps between the tines blur, and the trident is only a gold head on a pole; the great wave, the pearl with the figure in it and the whip still read.
- Rebuild: `python make_icons.py`.
- After a yes: the moving strip goes where `_kit/NOTES.md` says, with frame 7 as the still picture.
