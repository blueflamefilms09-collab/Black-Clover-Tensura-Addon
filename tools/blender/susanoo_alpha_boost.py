"""5.82.0: the Susano'o skins were too see-through ("too see-through"): lifts every texel's alpha once (old 30..175 -> 85..225, the wing membrane 60 -> ~125). Run ONCE on the skins of 5.80.1:  python3 -B tools/blender/susanoo_alpha_boost.py"""
import glob
import os
from PIL import Image

D = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "src", "main", "resources", "assets", "anime_multiverse", "textures", "entity", "boss_mesh")
for f in sorted(glob.glob(os.path.join(D, "susano_s?.png"))):
    im = Image.open(f).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            px[x, y] = (r, g, b, min(225, int(a * 1.35 + 45)))
    im.save(f, optimize=True)
    print("boosted:", os.path.basename(f))
