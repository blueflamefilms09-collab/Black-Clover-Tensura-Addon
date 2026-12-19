#!/usr/bin/env python3
"""Textures of Shishou's worn Armour form (a full set: helm, plate, arms, greaves). Painted by a script (not an art app): silver-steel plate from the sword's blade colours, gold crescent trim,
cyan crack lines (a second glow-only copy draws them additive). Layout = the vanilla humanoid armour sheets (64 x 32): layer_1 for helm / body / arms / boots, layer_2 for leggings.
Run: python3 -I tools/shishou/gen_shishou_armour.py"""
import os, random
from PIL import Image, ImageDraw

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "src", "main", "resources", "assets", "anime_multiverse", "textures", "entity", "shishou_armour")
os.makedirs(OUT, exist_ok=True)
STEEL, DARK, GOLD, CYAN = (192, 209, 219), (128, 146, 160), (232, 205, 110), (90, 206, 234)
random.seed(11)

def sheet(parts):
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0)); g = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    d, gd = ImageDraw.Draw(im), ImageDraw.Draw(g)
    for (x0, y0, x1, y1) in parts:
        for y in range(y0, y1):
            for x in range(x0, x1):
                v = random.randint(-10, 10); c = tuple(max(0, min(255, k + v)) for k in STEEL)
                d.point((x, y), fill=c + (255,))
        d.rectangle([x0, y0, x1 - 1, y1 - 1], outline=DARK + (255,))                                   # panel seams on the net's edge
        for yy in range(y0 + 1, y1 - 1, 5): d.line([(x0 + 1, yy), (x1 - 2, yy)], fill=DARK + (255,))   # plate lines
        d.line([(x0 + 1, y0 + 1), (x1 - 2, y0 + 1)], fill=GOLD + (255,))                                 # gold trim along the top of every piece
        x = random.randint(x0 + 2, x1 - 3); y = y0 + 2                                                    # a blue crack
        for _ in range(random.randint(4, 7)):
            d.point((x, y), fill=CYAN + (255,)); gd.point((x, y), fill=CYAN + (255,))
            x = max(x0 + 1, min(x1 - 2, x + random.choice((-1, 0, 1)))); y = min(y1 - 2, y + 1)
    return im, g

l1, g1 = sheet([(0, 0, 32, 16), (16, 16, 40, 32), (40, 16, 56, 32), (0, 16, 16, 32)])
l2, g2 = sheet([(16, 16, 40, 32), (0, 16, 16, 32)])
d1 = ImageDraw.Draw(l1)
for x in range(40, 56, 4): d1.rectangle([x, 20, x + 3, 22], fill=GOLD + (255,))                         # gold crescent on the shoulders
l1.save(os.path.join(OUT, "layer_1.png")); g1.save(os.path.join(OUT, "layer_1_glow.png"))
l2.save(os.path.join(OUT, "layer_2.png")); g2.save(os.path.join(OUT, "layer_2_glow.png"))
print("ok")
