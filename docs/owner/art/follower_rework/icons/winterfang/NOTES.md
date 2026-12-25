# Notes: Winterfang icons

- **The art is scripted**: painted by local Python code (`make_icons.py` on the shared `_kit`). No image model was authorised, so none was used. Not hand painted, not made in Blender or Blockbench.
- Preview only. Nothing in the mod was changed and nothing was seen in the game.
- Kinds come from `KitRowsUr.java`: three Extras, one Unique, one Ultimate. The other seven icons belong to moves inside Pack Alpha, so they are still. The three moves inside Fimbulwinter Maw and all her passives have no icon file, so none was drawn.
- The owner has not chosen between her two proposed faces (A human, B wolf) yet. For B, or if the look changes, change `SIDE`, `FRONT`, `FACE` and `pose()` and run the script again.
- The mod also holds 64 px copies in `textures/skill/hd/`. They were not remade here.
- The My Hero Academia sets were studied for method only; no drawing or character of theirs is used.
- Rebuild: `python make_icons.py`. After a yes: the moving strips go where `_kit/NOTES.md` says, with frame 7 (Pack Alpha) and frame 6 (Maw) as the still pictures (counted from 0).
