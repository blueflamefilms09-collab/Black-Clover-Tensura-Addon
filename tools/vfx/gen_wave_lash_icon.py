"""Wave Lash skill icon 32x32 (own pixel art): a curling water whip over a deep-sea tile. python tools/vfx/gen_wave_lash_icon.py"""
import math, os
from PIL import Image
OUT = os.path.join(os.path.dirname(__file__), '..', '..', 'src/main/resources/assets/anime_multiverse/textures/skill/wave_lash.png')
NAVY=(14,24,60); NAVY2=(22,40,86); TEAL=(30,120,150); TEAL2=(60,176,200); FOAM=(226,248,255); GOLD=(244,200,90)
im = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
for y in range(32):
    for x in range(32):
        if (x in (0, 31) and y in (0, 31)) : continue
        t = y / 31
        c = tuple(int(NAVY[i] * (1 - t) + NAVY2[i] * t) for i in range(3))
        edge = x in (0, 31) or y in (0, 31)
        im.putpixel((x, y), (*(GOLD if edge else c), 255))
# the whip: a thick S curve from bottom-left to top-right, fading to a foam tip
pts = []
for i in range(60):
    t = i / 59
    x = 4 + t * 24
    y = 25 - t * 17 + math.sin(t * math.pi * 2.2) * 5
    pts.append((x, y, t))
for x, y, t in pts:
    r = 3.2 * (1 - t * 0.7)
    for dy in range(-4, 5):
        for dx in range(-4, 5):
            d = math.hypot(dx, dy)
            X, Y = int(x) + dx, int(y) + dy
            if d <= r and 1 <= X <= 30 and 1 <= Y <= 30:
                col = TEAL if d > r * 0.55 else TEAL2
                if d > r - 0.9 and dy < 0: col = FOAM
                im.putpixel((X, Y), (*col, 255))
x, y, _ = pts[-1]
for dx, dy in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1), (3, -2), (-3, 2)):    # foam splash at the tip
    X, Y = int(x) + dx, int(y) + dy
    if 1 <= X <= 30 and 1 <= Y <= 30: im.putpixel((X, Y), (*FOAM, 255))
im.save(OUT); print(OUT)
