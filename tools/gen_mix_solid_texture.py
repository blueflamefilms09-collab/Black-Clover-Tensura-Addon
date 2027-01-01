"""particle/mix_solid.png: the pixel surfaces of the mixed 3D spells (vfx.client.layer.BornMagicSolid), 8 x 8 tiles of 16 px in grey; the game tints them with the colours of the two magics.
Tile order = MixParts.Surface, then: 17 eye white, 18 iris, 19 glow, 20 edge (a flat light side). python3 tools/gen_mix_solid_texture.py"""
import os, random
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/resources/assets/anime_multiverse/textures/particle/mix_solid.png")
im = Image.new("L", (128, 128), 255)
def tile(i, base, f=None, noise=9, seed=0):
    r = random.Random(100 + i + seed); g = [[base + r.choice((-1, 0, 0, 1)) * noise + (10 if y < 4 else -8 if y > 12 else 0) for x in range(16)] for y in range(16)]
    for x in range(16): g[0][x] += 26; g[15][x] -= 34
    for y in range(16): g[y][0] += 16; g[y][15] -= 22
    if f: f(g, r)
    for y in range(16):
        for x in range(16): im.putpixel((i % 8 * 16 + x, i // 8 * 16 + y), max(0, min(255, int(g[y][x]))))
def dots(g, pts, v):
    for x, y in pts: g[y % 16][x % 16] = v
def thorns(g, r):
    for cx, cy in ((3, 4), (10, 2), (6, 10), (13, 9), (2, 13)):
        dots(g, [(cx, cy), (cx, cy + 1), (cx + 1, cy + 1)], 250); dots(g, [(cx - 1, cy + 2), (cx, cy + 2), (cx + 1, cy + 2), (cx + 2, cy + 2)], 96)
def frost(g, r):
    for cx, cy in ((4, 4), (11, 10)):
        for d in range(-3, 4): dots(g, [(cx + d, cy), (cx, cy + d)], 255); dots(g, [(cx + d * 2 // 3, cy + d * 2 // 3), (cx + d * 2 // 3, cy - d * 2 // 3)], 238)
def line(g, r, v, n=3, side=None):
    for k in range(n):
        x, y = r.randrange(16), 0
        while y < 16:
            g[y][x % 16] = v
            if side: g[y][(x + 1) % 16] = side
            y += r.choice((0, 1, 1)); x += r.choice((-1, 0, 1))
def scales(g, r):
    for y in range(16):
        for x in range(16):
            a = (x + (y // 4 % 2) * 3) % 6; b = y % 4; g[y][x] = 236 - b * 18 if b < 3 else 104
            if a == 0: g[y][x] = 110
def rust(g, r):
    for k in range(9):
        x, y = r.randrange(15), r.randrange(15); v = r.choice((92, 112, 128)); dots(g, [(x, y), (x + 1, y), (x, y + 1)] + ([(x + 1, y + 1)] if k % 2 else []), v)
def glint(g, r):
    for y in range(16):
        for x in range(16):
            d = (x + y) % 16
            if d in (4, 5): g[y][x] = 255
            if d == 8: g[y][x] = 246
def smoke(g, r):
    for y in range(16):
        for x in range(16): g[y][x] = 150 + 70 * ((x // 4 + y // 4 + (x // 2 * y // 3) % 2) % 2) * .6 + r.randrange(14)
def drips(g, r):
    for x in range(16):
        h = (5, 8, 4, 3, 11, 9, 5, 4, 7, 13, 8, 4, 3, 6, 10, 6)[x]
        for y in range(h): g[y][x] = 244 - y * 4
        g[min(15, h)][x] = 84
def runes(g, r):
    for bx, by, p in ((1, 1, "1111 1..1 1.11 1... 1..1".split()), (9, 2, "1..1 11.1 1.11 1..1 1..1".split()), (4, 9, "1111 ..1. .1.. 1111 1..1".split()), (11, 9, ".11. 1..1 .11. .1.. .111".split())):
        for y, row in enumerate(p):
            for x, c in enumerate(row):
                if c == "1": dots(g, [(bx + x, by + y)], 255)
def petals(g, r):
    for cx, cy in ((4, 4), (12, 11), (12, 3), (4, 12)):
        dots(g, [(cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)], 250); dots(g, [(cx, cy)], 120); dots(g, [(cx - 1, cy + 1), (cx + 1, cy + 1)], 128)
def bristle(g, r):
    for x in range(16):
        for y in range(16): g[y][x] = 236 if (x * 2 + y) % 5 == 0 else 124 if (x * 2 + y) % 5 == 1 else 184 + r.randrange(-8, 8)
def stitch(g, r):
    for y in range(16): g[y][7] = 92; g[y][8] = 112
    for y in range(1, 16, 4): dots(g, [(x, y + (x > 7)) for x in range(4, 12)], 252)
def moss(g, r):
    for k in range(26): x, y = r.randrange(16), r.randrange(16); dots(g, [(x, y)], 246); dots(g, [(x, y + 1), (x + 1, y + 1)], 116)
def ink(g, r):
    for y in range(16):
        for x in range(16): g[y][x] = 112 + (x * 3 + y) % 7 * 3
    dots(g, [(3, 2), (4, 2), (5, 2), (3, 3), (11, 8), (12, 8), (11, 9), (6, 12), (7, 12)], 250)
F = [(214, None), (190, thorns), (200, frost), (176, lambda g, r: line(g, r, 255, 3, 86)), (184, lambda g, r: line(g, r, 246, 4)), (120, ink), (200, scales), (206, lambda g, r: dots(g, [(r.randrange(16), r.randrange(16)) for _ in range(12)], 255)),
     (188, rust), (196, glint), (180, smoke), (150, drips), (140, runes), (190, petals), (184, bristle), (186, stitch), (180, moss)]
for i, (b, f) in enumerate(F): tile(i, b, f)
tile(17, 246, lambda g, r: line(g, r, 214, 2), 3)
def iris(g, r):
    for y in range(16):
        for x in range(16): d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** .5; g[y][x] = 250 if d < 3 else 170 + (x * 5 + y * 3) % 5 * 14 if d < 6.5 else 96
tile(18, 200, iris); tile(19, 250, None, 3); tile(20, 236, None, 5)
def fur(g, r):                                           # tufts that hang down, lit at the root and dark at the tip
    for x in range(16):
        y = -r.randrange(6)
        while y < 16:
            n = r.randrange(4, 8)
            for k in range(n):
                if 0 <= y + k < 16: g[y + k][x] = 232 - k * 88 // n + r.randrange(-6, 6)
            y += n
tile(21, 200, fur, 21)
im.save(OUT, optimize=True); print(OUT, os.path.getsize(OUT))
