"""particle/mix_stuff.png (256 x 160): the materials of the named mixed spells (vfx.client.layer.BornMagicSpells): fire, wisps, cloud, foam, clock, water, ice. Pixel art, drawn here from noise.
Rows of 32 px: 0 fire in 8 frames, 1 the same in grey (tinted: souls, dark, mist), 2 cloud x 4, splash x 2, sparkle, clock face; rows 3 and 4 hold tiles of 32 x 64 that repeat every 32 rows, so the game can let them flow:
water, ice, energy, cloth, after-image. The fire follows the method of the approved Half-Cold Half-Hot fire. python3 tools/gen_mix_stuff_texture.py"""
import math, os, random
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/resources/assets/anime_multiverse/textures/particle/mix_stuff.png"); S = 32
im = Image.new("RGBA", (256, 160))
def hsh(x, y, s): return random.Random(x * 73856093 ^ y * 19349663 ^ s * 83492791).random()
def noise(x, y, s, wrap=0):
    xi, yi = math.floor(x), math.floor(y); fx, fy = x - xi, y - yi; fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy); w = (lambda a: a % wrap) if wrap else (lambda a: a)
    a = hsh(w(xi), w(yi), s) * (1 - fx) + hsh(w(xi + 1), w(yi), s) * fx; b = hsh(w(xi), w(yi + 1), s) * (1 - fx) + hsh(w(xi + 1), w(yi + 1), s) * fx; return a * (1 - fy) + b * fy
def fbm(x, y, s): return noise(x, y, s) * .55 + noise(x * 2.1, y * 2.1, s + 1) * .3 + noise(x * 4.3, y * 4.3, s + 2) * .15
FIRE = [(.10, (104, 22, 12)), (.18, (150, 32, 10)), (.30, (214, 58, 8)), (.44, (248, 110, 12)), (.60, (255, 170, 34)), (.76, (255, 224, 98)), (.92, (255, 251, 220))]
GREY = [(.10, (70,) * 3), (.18, (104,) * 3), (.30, (150,) * 3), (.44, (190,) * 3), (.60, (220,) * 3), (.76, (242,) * 3), (.92, (255,) * 3)]
def ramp(R, v):
    c = R[0][1]
    for at, col in R: c = col if v >= at else c
    return c
for f in range(8):
    age = f / 7
    for x in range(S):
        for y in range(S):
            u, v = (x + .5) / S * 2 - 1, (y + .5) / S * 2 - 1; wu = u + (fbm(u * 2.2 + 3, v * 2.2 + age * 2.6, 45) - .5) * .8; wv = v + (fbm(u * 2.2, v * 2.2 + age * 2.6 + 9, 46) - .5) * .8
            body = 1 - math.hypot(wu, wv * (.78 if wv < 0 else 1.2)) / .92; turb = fbm(u * 3.4, v * 3.4 + age * 3.4, 51); heat = body * 1.2 + (turb - .5) * 1.1 - age * .40
            if body <= 0 or heat < .07 or age > .5 and turb < (age - .5) * .95: continue
            for r, R in enumerate((FIRE, GREY)): im.putpixel((f * S + x, r * S + y), ramp(R, heat) + (255 if heat > .3 else 220,))
for f in range(4):                                       # a heap of balls lit from above, with a hard rim
    r = random.Random(70 + f); B = [(0, .10, .56)] + [(r.uniform(-.55, .55), r.uniform(-.34, .42), r.uniform(.26, .42)) for _ in range(8)]
    for x in range(S):
        for y in range(S):
            u, v = (x + .5) / S * 2 - 1, (y + .5) / S * 2 - 1; best = None
            for bx, by, br in B:
                d = math.hypot(u - bx, v - by) + (noise(u * 5, v * 5, 80 + f) - .5) * .12
                if d < br: z = math.sqrt(br * br - d * d); lit = ((by - v) * .75 + z * .62 + (bx - u) * .25) / br; best = max(best or (-9, 0), (z + by * .1, lit))
            if best: k = max(0, min(5, int((best[1] * .5 + .5) * 6))); im.putpixel((f * S + x, 2 * S + y), ((92, 122, 154, 190, 226, 255)[k],) * 3 + (255,))
for f in range(2):                                       # a splash: a crown of drops thrown up, then falling apart
    r = random.Random(5 + f)
    for i in range(34 if f == 0 else 26):
        a = r.uniform(-1.25, 1.25); d = r.uniform(.2, 1) ** .7 * (15 if f == 0 else 16); cx, cy = 16 + math.sin(a) * d, 30 - math.cos(a) * d * (1 if f == 0 else .8); w = r.choice((1, 1, 2, 3 if f == 0 else 2))
        for dx in range(w):
            for dy in range(w + (r.random() < .5)):
                X, Y = int(cx + dx), int(cy + dy)
                if 0 <= X < S and 0 <= Y < S: im.putpixel(((4 + f) * S + X, 2 * S + Y), (255, 255, 255, 255) if dy == 0 or r.random() < .4 else (200, 226, 250, 235))
    for x in range(6, 26):
        for y in range(27, 31):
            if noise(x / 2.5, y, 9 + f) > .35: im.putpixel(((4 + f) * S + x, 2 * S + y), (240, 250, 255, 240))
for i in range(-15, 16):                                 # a sparkle: four long rays, four short ones
    for w in range(-2, 3):
        k = 1 - abs(i) / 15
        if abs(w) <= k * 2.2:
            for X, Y in ((16 + i, 16 + w), (16 + w, 16 + i)):
                if 0 <= X < S and 0 <= Y < S: im.putpixel((6 * S + X, 2 * S + Y), (255, 255, 255, int(70 + 185 * k)))
for i in range(-5, 6):
    for g in (1, -1): im.putpixel((6 * S + 16 + i, 2 * S + 16 + g * i), (255, 255, 255, 220))
FONT = {"I": ("1", "1", "1", "1"), "V": ("101", "101", "101", "010"), "X": ("101", "010", "010", "101")}
def glyphs(t, cx, cy):
    w = sum(len(FONT[c][0]) + 1 for c in t) - 1; x = round(cx - w / 2)
    for c in t:
        for j, row in enumerate(FONT[c]):
            for i, p in enumerate(row):
                if p == "1": im.putpixel((7 * S + x + i, 2 * S + round(cy) - 2 + j), (52, 34, 30, 255))
        x += len(FONT[c][0]) + 1
for x in range(S):                                       # a clock face: cream, twelve marks, XII III VI IX
    for y in range(S):
        u, v = x - 15.5, y - 15.5; d = math.hypot(u, v)
        if d < 15.8: im.putpixel((7 * S + x, 2 * S + y), (150, 108, 44, 255) if d > 14.6 else (110, 74, 36, 255) if d > 13.8 else tuple(int(c * (1 - .10 * (d / 14) ** 2) - 5 * (hsh(x, y, 3) < .2)) for c in (250, 238, 204)) + (255,))
for h in range(12):
    if h % 3:
        a = h * math.pi / 6
        for q in (11, 12, 13): im.putpixel((7 * S + round(15.5 + math.sin(a) * q), 2 * S + round(15.5 - math.cos(a) * q)), (70, 46, 34, 255))
glyphs("XII", 16, 5); glyphs("VI", 16, 26); glyphs("III", 26, 16); glyphs("IX", 6, 16)
for x in range(S):
    for y in range(64):
        Y = y % 32; a = 2 * math.pi / 32; wx = x + 3 * math.sin(Y * a * 2) + 2 * math.sin(x * a * 2 + Y * a)      # everything repeats every 32 rows and columns
        n = noise(wx / 8, Y / 4 % 8, 60, 8) if False else .5 + .5 * math.sin((wx * 3 + 2.4 * math.sin(Y * a * 3)) * a) * math.sin((Y * 2 + 3 * math.sin(x * a * 2)) * a + 1.3); m = noise(x / 4, Y / 4, 61, 8)
        v = n * .68 + m * .32; c = (222, 244, 255, 235) if v > .80 else (132, 200, 255, 205) if v > .66 else (74, 154, 240, 185) if v > .40 else (40, 108, 212, 190)
        im.putpixel((x, 96 + y), c)
        e = min(x, 31 - x); q = noise(x / 5, Y / 5.34, 62, 6); d = (x * 2 + Y * 3 + int(noise(x / 8, Y / 8, 66, 4) * 10)) % 32
        c = (250, 254, 255, 250) if e < 1 or d == 0 and q > .3 else (214, 240, 255, 215) if e < 2 or d in (1, 31) and q > .35 else (170, 220, 252, 165) if q > .58 else (120, 190, 246, 128) if q > .3 else (92, 164, 236, 120)
        im.putpixel((32 + x, 96 + y), c)
        k = abs(x - 15.5 - 3 * math.sin(Y * a * 2) - 2 * math.sin(Y * a * 5)); g = 1 - k / 13; im.putpixel((64 + x, 96 + y), (255, 255, 255, int(255 * max(0, min(1, g * 1.5 - .1 + (m - .5) * .6)))) if g > 0 else (0, 0, 0, 0))
        im.putpixel((96 + x, 96 + y), tuple([int(150 + 50 * noise(x / 1.6, Y / 8, 63, 0) + 30 * m)] * 3) + (255 if noise(x / 3, 0, 64) * 12 + y < 56 else 0,))
for x in range(S):                                       # after-images: every second pixel is a hole, so a ghost has clean edges and no see-through muddle
    for y in range(S):
        if (x + y) % 2 == 0: k = 215 + 40 * (hsh(x, y, 65) > .5); im.putpixel((128 + x, 96 + y), (k, k, k, 255))
for x in range(S):                                       # for magics in their own colour: a grey liquid, a grey crystal, and lava (dark crust, glowing cracks); 64 rows, repeating every 32
    for y in range(64):
        a = im.getpixel((x, 96 + y)); k = {222: 255, 132: 205, 74: 150, 40: 112}[a[0]]; im.putpixel((160 + x, 96 + y), (k, k, k, 240))
        im.putpixel((224 + x, 96 + y), {222: (74, 26, 20, 255), 132: (150, 44, 14, 255), 74: (255, 132, 24, 255), 40: (255, 214, 92, 255)}[a[0]])
        if y < 32: b = im.getpixel((32 + x, 96 + y)); k = min(255, b[1] + 12); im.putpixel((192 + x, 96 + y), (k, k, k, min(255, b[3] + 45)))
im.save(OUT, optimize=True); print(os.path.getsize(OUT), "bytes")
p = im.load(); full = lambda f: sum(1 for x in range(S) for y in range(S) if p[f * S + x, y][3])
assert full(0) > 300 and full(7) < full(0) * .7 and all(p[x, 96] == p[x, 128] for x in range(64)), "fire breaks up, water and ice repeat"
