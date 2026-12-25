# Notes: Crimson Sovereign icons

- **The art is scripted**: painted by local Python code (`make_icons.py` on the shared `../_kit`). No image model was authorised, so none was used. Not hand painted, not made in Blender or Blockbench.
- Preview only. Nothing in the mod was changed and nothing was seen in the game.
- The My Hero Academia sets were studied for method only; no drawing or character of theirs is used.
- Format: 32x32. Extra = one still PNG. Unique and Ultimate = 16-frame strip, frametime 3, with `.png.mcmeta` and a `.gif`.
- Weak spots at 16 px: in Sanguine Stride the farther afterimage is only half in the picture and the two read as a red trail; in Ten Thousand Swords Crown the second row of swords is lost, the crown, his face and the front swords stay clear; Throne reads as a gold arch with a fan of blades and a small pale face, the single swords only at 32 px.
- The mod also has 64x64 versions in `textures/skill/hd/`. They were not remade; after a yes they must be replaced too, or the old pictures would still show wherever the mod uses them.
- If his look changes, change `KING`, `king`, `crown`, `MINI` and `MINI8` near the top of the script and run it again.
- Rebuild: `python make_icons.py`. Good still pictures, counted from 0: frame 5 (Throne), 9 (Oath), 6 (Ten Thousand Swords), 8 (Final Decree).
