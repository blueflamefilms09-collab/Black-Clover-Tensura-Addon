# The Veldanava hall

Everything is modelled from cubes in Blender (`bpy` 5.x) by a script. The hall is one picture; the dragon's head and neck and the stands are real 3D parts that the game moves (`client/nameless/hall/`), with the light of the hall baked into them.

1. `python3 paint.py <folder>` writes the pixel tiles.
2. `python3 hall.py <folder> back 2048 40` renders the hall and its distance map; `python3 comp.py <folder> <folder>/hall.png` adds sky, moon and mist.
3. `python3 hall.py <folder> parts 24` models the dragon (`dragon.py`) and the stands and bakes them: `parts.png`, `parts.bin`.
4. `python3 atlas.py <folder>` packs everything into the mod.

`look.py` draws the dragon alone. `HallPreview.java` (one folder up) runs the mod's own page code without the game: a still or a film. `ui.py` made the first mock-up.

`python3 ../sounds.py` makes the music and every sound.

The skill icons are Tensura's and are not kept here; the game draws them from Tensura.

Guests: `EMPTY=1 python3 hall.py <folder> front 2048 40`, `comp.py <folder>` (needs the back layer, sky.png and moon.png there too), then `guest.py <folder>` writes `guests.png`, `desk.png` and `guests.bin`. `java -Dhall=<host>,<kind> ... HallPreview` shows them (host 1 Miren, 2 Asta, 3 Noelle; kind 0 skills, 1 grimoires, 2 relics; the lines come from `ICONS/<kind>.txt`).
