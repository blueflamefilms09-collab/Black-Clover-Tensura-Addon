# Notes: Veil-Dancer Empress icons

- **The art is scripted**: painted by local Python code (`make_icons.py` on the shared `../_kit`). No image model was authorised, so none was used. Not hand painted, not made in Blender or Blockbench.
- Preview only. Nothing in the mod was changed and nothing was seen in the game or under the cooldown shade.
- Her kit (`KitRowsSur.veilEmpress`) has eight skills with an icon: four Extra (still), two Unique and two Ultimate (16 frames, frametime 3). The passives and moves inside them have no icon file of their own.
- The bow follows the proposed Veilbow, not approved yet. If it is turned down, change `veilbow()` and run again.
- The My Hero Academia sets were studied for method only; no drawing or character is copied.
- At 16 pixels (checked by shrinking the files, not in the game): the rose, mirror, crown, bow, moonlit palace and the moon with arrows are recognisable. Small parts melt there: the five arrow shafts of Petal Shot become a fan of short lines, the palace columns become one gold-brown band, and her bow in the first and last frames of Ten Thousand Petal Arrows is only a rough shape; the moon frames (8 to 11) carry that icon.
- Rebuild: `python make_icons.py`; add a path to also get a big picture of every frame. After a yes, the moving strips go where `../_kit/NOTES.md` says. Best still frames: Court 9, Petals 8, Arrows 10, Moonlit 5.
- `sheet.gif` and the single gifs use their own palette (`gif()` in `make_icons.py`), so the green leaf and healing sparkle keep their colour. In `sheet.gif` some other colours shift a little (her violet gown looks bluer); the PNG files are exact.
