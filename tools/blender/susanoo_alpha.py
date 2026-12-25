"""Makes the Susano'o skins see-through (5.80.0): the baked skins are opaque, so every texel gets an alpha from its own brightness (dark gaps and bone about 25-35%, lit edges and armour about 60%, the
membrane of the wings about 22%); the glow skins are untouched (they are drawn additive). Run after tools/blender/susanoo.py for every stage:  python3 -B tools/blender/susanoo_alpha.py"""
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
            lum = (r * 0.3 + g * 0.5 + b * 0.2)
            wing = b > 200 and g > 120 and r < 110 and lum > 100 and (b - r) > 120   # the cyan membrane colour
            al = int(max(30, min(175, 30 + lum * 0.55)))
            if wing:
                al = 60
            px[x, y] = (r, g, b, al)
    im.save(f, optimize=True)
    print("see-through:", os.path.basename(f))
