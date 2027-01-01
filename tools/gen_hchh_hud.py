#!/usr/bin/env python3
"""The Half-Cold Half-Hot heat bar, drawn to sit under Tensura's status frame. Run from the repo root."""
import math, random
from PIL import Image, ImageDraw

OUT = "src/main/resources/assets/anime_multiverse/textures/gui/hchh/"
import os; os.makedirs(OUT, exist_ok=True)
K, ICE_EDGE, FIRE_EDGE = (8, 8, 12, 255), (150, 214, 255, 255), (255, 150, 40, 255)

def mix(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(len(a)))

# frame 150x22: emblem square 0..21, trough 24..144 x 6..15, split down the middle at x=84
f = Image.new("RGBA", (150, 22)); d = ImageDraw.Draw(f)
d.polygon([(20, 3), (149, 3), (143, 18), (20, 18)], fill=K)
for x in range(21, 147):
    edge = mix(ICE_EDGE, FIRE_EDGE, min(1, max(0, (x - 70) / 28)))
    for y in (4, 17):
        if x < 144 - (y - 4) * 5 // 13 + 3: f.putpixel((x, y), edge if y == 4 else mix(edge, K, .45))
d.rectangle([23, 5, 144, 16], fill=(58, 58, 66, 255)); d.rectangle([24, 6, 143, 15], fill=(20, 20, 28, 255))
for x in (44, 64, 104, 124): d.line([(x, 6), (x, 7)], fill=(96, 96, 110, 255)); d.line([(x, 14), (x, 15)], fill=(96, 96, 110, 255))
d.rectangle([0, 0, 21, 21], fill=K); d.rectangle([1, 1, 20, 20], outline=(150, 150, 160, 255)); d.rectangle([2, 2, 19, 19], outline=(78, 78, 88, 255))
for y in range(3, 19):                                   # emblem: ice on the left, fire on the right
    for x in range(3, 19):
        left = x < 11 - (y - 11) * .35
        f.putpixel((x, y), mix((40, 110, 190, 255), (14, 40, 84, 255), y / 20) if left else mix((200, 60, 20, 255), (90, 18, 8, 255), y / 20))
for a, b in [((7, 5), (7, 17)), ((4, 8), (10, 14)), ((4, 14), (10, 8))]: d.line([a, b], fill=(225, 245, 255, 255))
d.polygon([(15, 4), (17, 8), (18, 11), (18, 14), (16, 17), (13, 17), (12, 14), (13, 10), (15, 12)], fill=(255, 150, 30, 255))
d.polygon([(15, 11), (17, 14), (15, 16), (14, 14)], fill=(255, 236, 140, 255))
d.line([(14, 2), (8, 20)], fill=(255, 255, 255, 255))
f.save(OUT + "frame.png")

def noise(x, y, s): return random.Random(x * 73856093 ^ y * 19349663 ^ s).random()

# fills: 60x10, eight frames stacked
for name, lo, mid, hi in [("ice", (30, 96, 190), (96, 184, 255), (232, 250, 255)), ("fire", (196, 42, 10), (255, 132, 20), (255, 240, 150))]:
    s = Image.new("RGBA", (60, 80))
    for n in range(8):
        for y in range(10):
            for x in range(60):
                u = (x + (n * 60 // 8 if name == "ice" else -n * 60 // 8)) % 60
                w = math.sin(u * math.tau / 20 + y * .7) * .5 + math.sin(u * math.tau / 12 - y * 1.3) * .5
                c = mix(mid, lo, y / 9) if w < .35 else mix(hi, mid, y / 12)
                if noise(u, y, 5 if name == "ice" else 9) > .95: c = hi
                if y == 0: c = hi
                s.putpixel((x, n * 10 + y), c + (255,))
    s.save(OUT + name + ".png")

# ice crystals that grow over the frame when deep in the cold: 40x22
c = Image.new("RGBA", (40, 22)); d = ImageDraw.Draw(c); r = random.Random(3)
for x, h, up in [(3, 9, True), (8, 6, True), (14, 8, True), (22, 5, True), (30, 4, True), (5, 6, False), (12, 4, False), (19, 5, False)]:
    base = 7 if up else 15; tip = (x + r.randint(-2, 1), base - h if up else base + h)
    d.polygon([(x - 2, base), tip, (x + 3, base)], fill=(150, 214, 255, 235), outline=(40, 100, 180, 255)); d.line([(x, base), tip], fill=(240, 252, 255, 255))
c.save(OUT + "crystals.png")
assert f.getpixel((60, 10))[3] == 255 and c.getbbox()
