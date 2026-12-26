# The Veldanava hall (picture for the skill choice screen)

Everything is modelled from cubes in Blender (`bpy` 5.x) by `hall.py`: the dragon, the broken throne, the hall, the three stands. The textures are pixel tiles painted by `paint.py`.

1. `python3 paint.py <folder>` writes the tiles.
2. `python3 hall.py <folder> <chosen 0-2, -1 = none> 1920 90 <icon> <icon> <icon> --depth` renders the picture and its distance map (`geo.py` next to the tiles or here).
3. `python3 comp.py <folder> <chosen> <out.png>` adds sky, moon and mist.
4. `python3 ui.py <in.png> <out.jpg> <difficulty 0-4> <chosen> <button> <name> <name> <name> <text>` adds the words (a stand-in pixel font; the game uses Minecraft's own).

The skill icons are Tensura's and are not kept here; the game draws them from Tensura.
