# Notes: Crimson Sovereign icons

- **The art is scripted**: painted by local Python code (`make_icons.py` on the shared `../_kit`). No image model was authorised, so none was used. Not hand painted, not made in Blender or Blockbench.
- Preview only. Nothing in the mod was changed and nothing was seen in the game.
- The My Hero Academia sets were studied for method only; no drawing or character of theirs is used.
- Format: 32x32. Extra = one still PNG. Unique and Ultimate = 16-frame strip, frametime 3, with `.png.mcmeta` and a `.gif`.
- Weak spots at 16 px: Sanguine Stride and Ten Thousand Swords Crown are busy there; both are clear at 32 px.
- The mod also has 64x64 versions in `textures/skill/hd/`. They were not remade; after a yes they must be replaced too, or the old pictures would still show wherever the mod uses them.
- If he gets a new look later, change `KING`, `blade` and `crown` at the top of the script and run it again.
- Rebuild: `python make_icons.py`. Good still pictures, counted from 0: frame 7 (Throne), 9 (Oath), 5 (Ten Thousand Swords), 8 (Final Decree).
