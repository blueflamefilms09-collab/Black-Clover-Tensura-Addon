"""Paints magic_kit_bulwarka.png, the sheet of the solid things of the Last Bulwark's first nine newer attacks (256 x 256, pixel art): grey fortress stone with moss, black iron with rivets, dark oak, red war banners, seven field signs;
and magic_sign_bulwarka.png, the six engraved signs of the Sigil Wall (white on clear).   python3 bulwarka_paint.py <folder>"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw
AT = {"gate": (0, 0, 64, 96), "panel": (64, 0, 48, 96), "brick": (112, 0, 64, 64), "earth": (112, 64, 64, 32), "blk1": (176, 0, 48, 32), "blk2": (176, 32, 48, 32), "mblk": (176, 64, 48, 32), "iron": (224, 0, 32, 64), "gold": (224, 64, 32, 32),
      "oak": (0, 96, 48, 64), "plate": (48, 96, 48, 64), "log": (96, 96, 32, 64), "steel": (128, 96, 32, 32), "sod": (128, 128, 32, 32), "glow": (160, 96, 32, 32), "lamp": (160, 128, 16, 16), "rings": (176, 128, 16, 16), "rope": (160, 144, 32, 16),
      "f6": (192, 96, 40, 64), "red": (232, 96, 24, 64), **{f"f{i}": (40 * i, 160, 40, 64) for i in range(6)}, "black": (240, 160, 16, 64), "strap": (0, 224, 96, 16), "gstrap": (0, 240, 96, 16), "rubble": (96, 224, 64, 32), "planks": (160, 224, 48, 32), "ironp": (208, 224, 48, 32)}
SIGN = {i: (i % 3 * 85, i // 3 * 85, 85, 85) for i in range(6)}
H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
STONE = (0x23262E, 0x3A3F49, 0x535965, 0x6B727E, 0x838A95, 0x9CA3AC, 0xBCC2C8); MOSS = (0x26331A, 0x3A5122, 0x54702A, 0x71903A, 0x95AF50); IRON = (0x0B0C11, 0x15171E, 0x22252F, 0x323743, 0x474E5C, 0x687183, 0x97A2B2)
GOLD = (0x3A2008, 0x64400F, 0x966316, 0xC48A24, 0xE4AF3E, 0xF8D266, 0xFFF0B4); OAK = (0x1C100A, 0x312014, 0x4A321E, 0x65472A, 0x80603A, 0x9E7C4E); RED = (0x2E060C, 0x540A14, 0x7E101C, 0xA81824, 0xCB2A2E, 0xE4503E); STEEL = (0x2C313B, 0x4E5766, 0x748091, 0x9DA9B7, 0xC8D1DA, 0xF2F6F9); EARTH = (0x1E120B, 0x35210F, 0x4E3219, 0x694726, 0x856038)
def blobs(w, h, size, seed):
    g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
    while s >= 2:
        a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
        o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
    o -= o.min(); return o / o.max()
def star(D, cx, cy, r, k, n=4, inner=.35, fill=255): D.polygon([((cx + math.sin(math.pi * i / n) * r * (1 if i % 2 == 0 else inner)) * k, (cy - math.cos(math.pi * i / n) * r * (1 if i % 2 == 0 else inner)) * k) for i in range(2 * n)], fill=fill)
def tower(D, cx, y0, y1, w, k, fill=255, door=0):
    """a tower with a flared foot, a corbelled head and three merlons"""
    P = lambda *a: D.polygon([((cx + x) * k, y * k) for x, y in a], fill=fill); h = y1 - y0
    P((-w, y1), (w, y1), (w * .78, y0 + h * .34), (-w * .78, y0 + h * .34)); P((-w * 1.1, y0 + h * .17), (w * 1.1, y0 + h * .17), (w * 1.1, y0 + h * .30), (w * .78, y0 + h * .38), (-w * .78, y0 + h * .38), (-w * 1.1, y0 + h * .30))
    for s in (-1.1, -.28, .54): P((w * s, y0), (w * (s + .56), y0), (w * (s + .56), y0 + h * .19), (w * s, y0 + h * .19))
    D.rectangle([(cx - w * .34) * k, (y1 - h * .24) * k, (cx + w * .34) * k, y1 * k], fill=door); D.ellipse([(cx - w * .34) * k, (y1 - h * .34) * k, (cx + w * .34) * k, (y1 - h * .14) * k], fill=door); D.rectangle([(cx - w * .10) * k, (y0 + h * .42) * k, (cx + w * .10) * k, (y0 + h * .57) * k], fill=door)
def sign_art(i):
    """six signs of a fortress, each in its own ring: tower, key, portcullis, crossed halberds, shield, sun over a wall"""
    k = 6; n = 85; im = Image.new("L", (n * k, n * k)); D = ImageDraw.Draw(im); c = n / 2; E = lambda r, f, w=None: D.ellipse([(c - r) * k, (c - r) * k, (c + r) * k, (c + r) * k], fill=f if w is None else None, outline=f if w is not None else None, width=int((w or 0) * k)); L = lambda p, w, f=255: D.line([(x * k, y * k) for x, y in p], fill=f, width=int(w * k), joint="curve")
    E(41, 255, 2.6); E(36.4, 190, 1.1)
    for j in range(24): a = math.tau * (j + .5) / 24; L([(c + math.cos(a) * 36, c + math.sin(a) * 36), (c + math.cos(a) * 40, c + math.sin(a) * 40)], 1.1, 200)
    for j in range(4): a = math.tau * (j + .5) / 4; star(D, c + math.cos(a) * 34, c + math.sin(a) * 34, 3.4, k)
    if i == 0: tower(D, c, 15, 66, 13, k)
    if i == 1:
        D.ellipse([(c - 10) * k, 12 * k, (c + 10) * k, 32 * k], outline=255, width=5 * k); star(D, c, 22, 5, k); L([(c, 31), (c, 70)], 5.6); L([(c, 62), (c + 13, 62)], 5); L([(c, 52), (c + 9, 52)], 4.4); L([(c + 11.5, 62), (c + 11.5, 68)], 3.6); L([(c - 6, 36), (c + 6, 36)], 3)
    if i == 2:
        for x in (-16, -5.5, 5.5, 16): L([(c + x, 22 + abs(x) * .28), (c + x, 60)], 4); D.polygon([((c + x - 3.4) * k, 58 * k), ((c + x + 3.4) * k, 58 * k), ((c + x) * k, 69 * k)], fill=255)
        for y in (30, 42, 54): L([(c - 21, y), (c + 21, y)], 3.4)
        D.arc([(c - 22) * k, 13 * k, (c + 22) * k, 53 * k], 180, 360, fill=255, width=4 * k)
    if i == 3:
        for s in (-1, 1):
            L([(c - s * 19, 68), (c + s * 17, 18)], 3.6); a = V2(s * 36, -50); D.polygon([((c + s * 15) * k, 21 * k), ((c + s * 25) * k, 12 * k), ((c + s * 21) * k, 25 * k)], fill=255); D.polygon([((c + s * 8) * k, 25 * k), ((c + s * 5) * k, 13 * k), ((c + s * 0.8) * k, 24 * k), ((c + s * 3) * k, 34 * k)], fill=255)
        star(D, c, 60, 6, k)
    if i == 4:
        D.polygon([(x * k, y * k) for x, y in ((c - 19, 18), (c, 13), (c + 19, 18), (c + 19, 42), (c + 12, 58), (c, 71), (c - 12, 58), (c - 19, 42))], fill=255); D.polygon([(x * k, y * k) for x, y in ((c - 15, 21.5), (c, 17.5), (c + 15, 21.5), (c + 15, 41), (c + 9, 55), (c, 65), (c - 9, 55), (c - 15, 41))], fill=0)
        for y in (38, 48): L([(c - 11, y + 4), (c, y - 7), (c + 11, y + 4)], 4.4)
        star(D, c, 26, 5.5, k)
    if i == 5:
        D.pieslice([(c - 13) * k, 25 * k, (c + 13) * k, 51 * k], 180, 360, fill=255)
        for j in range(7): a = math.pi * (j + .5) / 7; D.polygon([((c - math.cos(a + o) * r) * k, (38 - math.sin(a + o) * r) * k) for o, r in ((-.10, 15.5), (0, 27 if j % 2 else 23), (.10, 15.5))], fill=255)
        D.rectangle([(c - 23) * k, 49 * k, (c + 23) * k, 62 * k], fill=255)
        for x in (-23, -12.5, -2.5, 7.5, 17): D.rectangle([(c + x) * k, 42 * k, (c + x + 5.5) * k, 50 * k], fill=255)
        L([(c - 23, 55.5), (c + 23, 55.5)], 1.2, 0); [L([(c + x, 49), (c + x, 55)], 1.2, 0) for x in (-14, 0, 14)]; [L([(c + x, 56), (c + x, 62)], 1.2, 0) for x in (-7, 7)]
    return np.asarray(im.resize((n, n), Image.BOX))
V2 = lambda x, y: (x, y)
if __name__ == "__main__":
    P = np.zeros((256, 256, 4), np.uint8); P[..., 3] = 255
    def grid(n): x, y, w, h = AT[n]; yy, xx = np.mgrid[0:h, 0:w]; return w, h, xx, yy, np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    def put(n, v, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(np.broadcast_to(v, (h, w))).astype(int), 0, len(ramp) - 1)]; on = np.ones((h, w), bool) if on is None else np.broadcast_to(on, (h, w)); P[y:y + h, x:x + w][on, :3] = v[on]
    def draw(n, fn, k=8): x, y, w, h = AT[n]; im = Image.new("L", (w * k, h * k)); fn(ImageDraw.Draw(im), k); return np.asarray(im.resize((w, h), Image.BOX)) / 255.
    noise = lambda w, h, s, mid, a=2.0, b=1.4: mid + (blobs(w, h, 12, s) - .5) * a + (blobs(w, h, 4, s + 1) - .5) * b
    # one cut stone each: light upper left edge, dark lower right edge, chips; the third with moss creeping over it
    for n, s, mid in (("blk1", 3, 3.5), ("blk2", 13, 3.0), ("mblk", 23, 3.1)):
        w, h, xx, yy, e = grid(n); put(n, noise(w, h, s, mid), STONE); put(n, noise(w, h, s, mid + 1.5, 1, 1), STONE, ((yy == 1) | (xx == 1)) & (e > 0)); put(n, noise(w, h, s, 1.6, 1, 1), STONE, (yy >= h - 3) | (xx >= w - 3)); put(n, .5, STONE, (e == 0))
        g = np.random.RandomState(s)
        for i in range(5): cx, cy, r = g.uniform(4, w - 4), g.uniform(4, h - 4), g.uniform(1, 2.6); d = np.hypot((xx - cx) * .8, yy - cy); put(n, 1.5, STONE, d < r); put(n, 5.4, STONE, (d >= r) & (d < r + 1) & (yy > cy) & (xx > cx))
        px, py = 0., g.uniform(8, 22)
        for i in range(26 if n != "blk1" else 15): put(n, .8, STONE, (np.abs(xx - px) < .6) & (np.abs(yy - py) < .6)); px += 1; py += g.uniform(-1, 1)
    w, h, xx, yy, e = grid("mblk"); mo = blobs(w, h, 14, 27) + (1 - yy / h) * .62; put("mblk", 1 + (blobs(w, h, 5, 29)) * 3.6, MOSS, mo > .86); put("mblk", .2, MOSS, (mo > .82) & (mo <= .86))
    # a wall of small courses, moss in the joints
    w, h, xx, yy, e = grid("brick"); row = yy // 10; off = (row % 2) * 8; col = (xx + off) // 16; tone = np.random.RandomState(5).uniform(-.9, .9, (8, 6))[np.minimum(row, 7), np.minimum(col, 5)]; put("brick", noise(w, h, 31, 3.3) + tone, STONE); jy, jx = yy % 10, (xx + off) % 16; put("brick", 5 + tone, STONE, (jy == 1) & (jx > 1)); put("brick", .8, STONE, (jy == 0) | (jx == 0)); m = blobs(w, h, 14, 37); put("brick", 1 + blobs(w, h, 5, 38) * 3, MOSS, (m > .74) | (m > .55) & ((jy == 0) | (jx == 0)))
    w, h, xx, yy, e = grid("rubble"); v = noise(w, h, 41, 2.8, 3.2, 2.2); put("rubble", v, STONE); s = np.abs(blobs(w, h, 14, 43) - .5) < .03; put("rubble", .8, STONE, s); put("rubble", 5.3, STONE, np.roll(s, (1, 1), (0, 1)) & ~s)
    w, h, xx, yy, e = grid("earth"); put("earth", noise(w, h, 45, 1.9, 2.6, 2.2), EARTH); put("earth", 4, STONE, blobs(w, h, 5, 47) > .90)
    w, h, xx, yy, e = grid("sod"); put("sod", noise(w, h, 51, 2.4, 2.4, 2.4), (0x26411A, 0x365A22, 0x48742A, 0x5E9034, 0x7CAC46))
    # black iron: beaten, a cold sheen on the upper edge; the plain one for bars
    for n, s in (("iron", 61), ("ironp", 65)):
        w, h, xx, yy, e = grid(n); put(n, noise(w, h, s, 2.5, 1.8, 1.4) + (blobs(w, h, 3, s + 2) > .88) * 1.4, IRON); put(n, 4.6, IRON, (yy == 0) | (xx == 0)); put(n, .6, IRON, (yy == h - 1) | (xx == w - 1))
    w, h, xx, yy, e = grid("black"); put("black", noise(w, h, 71, 1.1, 1.2, .8), IRON)
    w, h, xx, yy, e = grid("steel"); put("steel", noise(w, h, 75, 3.0, 1.4, 1.) + (np.abs(xx - w / 2) < 1.2) * -1.8, STEEL); put("steel", 5, STEEL, (xx < 3) | (xx > w - 4))
    w, h, xx, yy, e = grid("gold"); put("gold", noise(w, h, 81, 3.4, 2.0, 1.4) + (blobs(w, h, 4, 84) > .85), GOLD); put("gold", 5.4, GOLD, (yy == 0) | (xx == 0)); put("gold", 1, GOLD, (yy == h - 1) | (xx == w - 1))
    def rivets(n, pts, ramp=IRON, hi=6, lo=0):
        w, h, xx, yy, e = grid(n)
        for cx, cy in pts: d = np.hypot(xx - cx, yy - cy); put(n, lo, ramp, d < 3.1); put(n, 4.2, ramp, d < 2.2); put(n, hi, ramp, np.hypot(xx - cx + .8, yy - cy + .8) < 1.1)
    # the wall panel: a frame of iron with rivets, a sunken field, a round engraved bed for its sign, scratches of old blows, a gold rail
    w, h, xx, yy, e = grid("panel"); put("panel", noise(w, h, 91, 2.9, 1.6, 1.3), IRON); put("panel", noise(w, h, 93, 2.0, 1.4, 1.), IRON, e > 7); put("panel", .2, IRON, (e == 7) & ((yy < h / 2) | (xx < w / 2))); put("panel", 5, IRON, (e == 7) & (yy > h / 2) & (xx > w / 2) | (e == 1)); put("panel", 3.6, GOLD, e == 6); put("panel", 1.6, GOLD, (e == 6) & ((xx + yy) % 7 == 0)); put("panel", 0, IRON, e == 0)
    d = np.hypot(xx - 23.5, yy - 44); put("panel", 1.0, IRON, d < 17); put("panel", 3.8, GOLD, (d >= 16) & (d < 17.6)); put("panel", .4, IRON, (d >= 17.6) & (d < 18.6))
    for y in (68, 74, 80): put("panel", .4, IRON, (yy == y) & (np.abs(xx - 23.5) < 12)); put("panel", 4.6, IRON, (yy == y + 1) & (np.abs(xx - 23.5) < 12))
    for a, b, l in ((12, 14, 9), (30, 64, 8), (31, 12, 7), (10, 58, 6)): [put("panel", 5.6, IRON, (xx == a + i) & (yy == b + i // 2)) for i in range(l)]
    rivets("panel", [(x, y) for x in (3.5, 43.5) for y in (4, 20, 36, 52, 68, 91)] + [(x, y) for x in (16.5, 30.5) for y in (4, 91)])
    # a scale of the dome: overlapping bands with a raised rim and rivets that take the light
    w, h, xx, yy, e = grid("plate"); put("plate", noise(w, h, 101, 3.0, 1.6, 1.2), IRON)
    for y in (0, 16, 32, 48): put("plate", 5.2, IRON, yy == y + 1); put("plate", 0, IRON, yy == y); put("plate", 1.6, IRON, (yy > y + 11) & (yy < y + 16)); put("plate", 3.4, GOLD, yy == y + 13)
    put("plate", 4.8, IRON, (xx == 1)); put("plate", .3, IRON, (xx == 0) | (xx == w - 1)); rivets("plate", [(x, y + 6.5) for x in (5.5, 23.5, 41.5) for y in (0, 16, 32, 48)])
    # wood: planks that stand, planks that lie, round timber, the ends of logs
    w, h, xx, yy, e = grid("oak"); j = xx % 12; t = np.random.RandomState(7).uniform(-.8, .8, 4)[xx // 12]; put("oak", 2.6 + t + np.sin(j * 1.5 + 5 * blobs(w, h, 24, 111)) * .8 + (blobs(w, h, 6, 112) - .5) * 1.4, OAK); put("oak", 0, OAK, j == 0); put("oak", 4.4 + t, OAK, j == 1); [put("oak", 0, OAK, np.hypot((xx - a) / 1.6, (yy - b) / 3) < 1) for a, b in ((6, 15), (31, 44), (43, 22))]
    w, h, xx, yy, e = grid("planks"); j = yy % 11; put("planks", 2.7 + np.sin(j * 1.5 + 5 * blobs(w, h, 24, 115)) * .8 + (blobs(w, h, 6, 116) - .5) * 1.4, OAK); put("planks", 0, OAK, j == 0); put("planks", 4.4, OAK, j == 1)
    w, h, xx, yy, e = grid("log"); put("log", 2.8 + np.sin(xx * 1.1 + 6 * blobs(w, h, 20, 121)) * .9 + (blobs(w, h, 7, 122) - .5) * 1.6, OAK); put("log", .4, OAK, (blobs(w, h, 9, 123) > .82))
    w, h, xx, yy, e = grid("rings"); d = np.hypot(xx - 7.5, yy - 7.5); put("rings", 3.4 + np.sin(d * 2.4) * 1.1, OAK); put("rings", .6, OAK, d > 7.4)
    w, h, xx, yy, e = grid("rope"); put("rope", 1.2 + ((xx + yy) % 6) * .7, (0x3A2A18, 0x5C4528, 0x80653C, 0xA48855, 0xC6AC78))
    # iron straps with rivets, gold rail with rivets
    for n, ramp, s in (("strap", IRON, 131), ("gstrap", GOLD, 135)):
        w, h, xx, yy, e = grid(n); put(n, noise(w, h, s, 2.8, 1.4, 1.2), ramp); put(n, 5, ramp, yy == 1); put(n, .3, ramp, (yy == 0) | (yy == h - 1)); put(n, 1.4, ramp, yy == h - 2); rivets(n, [(x, 7.5) for x in range(8, 96, 16)], ramp)
    w, h, xx, yy, e = grid("glow"); put("glow", 5.6 - np.hypot(xx - 15.5, yy - 15.5) * .13 + (blobs(w, h, 8, 141) - .5) * 1.2, (0x9A4A08, 0xD07A12, 0xF0A528, 0xFFC94E, 0xFFE48A, 0xFFF6CC))
    w, h, xx, yy, e = grid("lamp"); put("lamp", 5.4 - np.hypot(xx - 7.5, (yy - 8.5) * .8) * .5, (0xB4500E, 0xE07E18, 0xF8A830, 0xFFCC58, 0xFFE898, 0xFFFBE0))
    # cloth: folds, a hem, moth holes and ragged ends (clear pixels)
    def cloth(n, ramp, s, hem=1, rag=0.):
        w, h, xx, yy, e = grid(n); put(n, 3.0 + np.sin(xx / w * 9 + 2.5 * blobs(w, h, 24, s)) * .8 + ((xx + yy) % 2) * .25 + (blobs(w, h, 8, s + 1) - .5) * 1.3, ramp); hem and put(n, 1, ramp, (e > 1) & (e < 3)); return w, h, xx, yy, e
    w, h, xx, yy, e = cloth("red", RED, 151, 0)
    w, h, xx, yy, e = cloth("gate", RED, 155); put("gate", 3.6 + (blobs(w, h, 6, 157) - .5) * 2, GOLD, ((xx > 2) & (xx < 5) | (xx < w - 3) & (xx > w - 6)) & (yy > 3) | (yy > 4) & (yy < 7))
    def f(D, k):
        X = 32 * k; tower(D, 13.5, 27, 74, 6.2, k); tower(D, 50.5, 27, 74, 6.2, k); D.rectangle([18 * k, 40 * k, 46 * k, 74 * k], fill=255)
        for i in range(4): D.rectangle([(19 + i * 7) * k, 35 * k, (23 + i * 7) * k, 41 * k], fill=255)
        D.pieslice([22 * k, 46 * k, 42 * k, 70 * k], 180, 360, fill=0); D.rectangle([22 * k, 58 * k, 42 * k, 74 * k], fill=0)
        for x in (25, 30, 34, 39): D.line([(x * k, 47 * k), (x * k, 74 * k)], fill=255, width=int(1.7 * k))
        for y in (55, 63, 70): D.line([(22 * k, y * k), (42 * k, y * k)], fill=255, width=int(1.7 * k))
        star(D, 32, 19, 8.5, k, 4, .3)
        for y in (80,): D.polygon([(12 * k, y * k), (52 * k, y * k), (32 * k, (y + 12) * k)], fill=255)
    q = draw("gate", f); put("gate", .6, RED, np.roll(q, (1, 1), (0, 1)) > .45); put("gate", 4.2 + (blobs(w, h, 6, 159) - .5) * 2.2, GOLD, q > .45)
    INK = {0: ((0x14101A, 0x211A2A, 0x32283C, 0x463850, 0x5E4C68), GOLD, 4.4), 1: ((0x0C1838, 0x142A5C, 0x1E3E84, 0x2C56AA, 0x4A78CA), STEEL, 4.6), 2: (GOLD[:6], (0x1A0C10, 0x2E0E14, 0x4A1018), 1.2), 3: (RED, STEEL, 4.8), 4: ((0x0C2414, 0x143A20, 0x1E562E, 0x2E743E, 0x4A9654), GOLD, 4.6), 5: ((0x565A60, 0x82868A, 0xAEB0AE, 0xD0CEC6, 0xECE8DC), RED, 2.6), 6: ((0x2A0F36, 0x431A56, 0x602678, 0x803A9A, 0xA45CBC), GOLD, 4.8)}
    def field(i):
        def g(D, k):
            c = 20; L = lambda p, w: D.line([(x * k, y * k) for x, y in p], fill=255, width=int(w * k), joint="curve")
            if i == 0: tower(D, c, 12, 46, 9.5, k)
            if i == 1: [(L([(c - s * 11, 46), (c + s * 9, 18)], 3.2), D.polygon([((c + s * x) * k, y * k) for x, y in ((3, 17), (9, 10), (16, 16), (10, 23))], fill=255)) for s in (-1, 1)]
            if i == 2: [D.polygon([(x * k, (y + o) * k) for x, y in ((4, 26), (20, 13), (36, 26), (36, 33), (20, 20), (4, 33))], fill=255) for o in (0, 13, 26)]
            if i == 3: [D.polygon([((c + s) * k, 46 * k), ((c + s - 2.6) * k, 38 * k), ((c + s - 2) * k, 16 * k), ((c + s) * k, 10 * k), ((c + s + 2) * k, 16 * k), ((c + s + 2.6) * k, 38 * k)], fill=255) or L([(c + s - 4.6, 37), (c + s + 4.6, 37)], 2.6) for s in (-11, 0, 11)]
            if i == 4: D.ellipse([(c - 8) * k, 9 * k, (c + 8) * k, 25 * k], outline=255, width=int(4 * k)); L([(c, 24), (c, 50)], 4); L([(c, 47), (c + 9, 47)], 4); L([(c, 39), (c + 7, 39)], 3.4)
            if i == 5: D.polygon([(x * k, y * k) for x, y in ((6, 16), (13, 27), (20, 11), (27, 27), (34, 16), (31, 38), (9, 38))], fill=255); D.rectangle([9 * k, 40 * k, 31 * k, 45 * k], fill=255); [D.ellipse([(x - 2.4) * k, (y - 2.4) * k, (x + 2.4) * k, (y + 2.4) * k], fill=255) for x, y in ((6, 14), (20, 9), (34, 14))]; star(D, c, 31, 4.5, k, 4, .4, 0)
            if i == 6: [D.polygon([(c + math.cos(math.tau * j / 12 + o) * r) * k if q == 0 else (28 + math.sin(math.tau * j / 12 + o) * r) * k for o, r in ((-.16, 9), (0, 17 if j % 2 == 0 else 14), (.16, 9)) for q in (0, 1)], fill=255) for j in range(12)]; D.ellipse([(c - 9) * k, 19 * k, (c + 9) * k, 37 * k], fill=255); D.ellipse([(c - 5.5) * k, 22.5 * k, (c + 5.5) * k, 33.5 * k], fill=0); D.ellipse([(c - 3) * k, 25 * k, (c + 3) * k, 31 * k], fill=255)
        return g
    for i in range(7):
        n = f"f{i}"; ramp, ink, mid = INK[i]; w, h, xx, yy, e = cloth(n, ramp, 171 + 3 * i); q = draw(n, field(i)); put(n, 0, ramp, np.roll(q, (1, 1), (0, 1)) > .5); put(n, mid + (blobs(w, h, 6, 191 + i) - .5) * 1.6, ink, q > .45)
        g = np.random.RandomState(40 + i); x0, y0, *_ = AT[n]; A = P[y0:y0 + h, x0:x0 + w]                  # u runs down the lance, v out along the cloth; the far end is in rags
        rag = h - 2 - 13 * np.abs(np.interp(np.arange(w), np.linspace(0, w - 1, 9), g.uniform(0, 1, 9))) - g.uniform(0, 2, w); A[..., 3] = np.where(yy > rag[None, :], 0, 255)
        for _ in range(3): cx, cy, r = g.uniform(6, w - 6), g.uniform(h * .55, h - 14), g.uniform(1.2, 2.4); A[..., 3][np.hypot(xx - cx, (yy - cy) * .6) < r] = 0
        edge = (A[..., 3] > 0) & (np.pad(A[..., 3], ((0, 1), (0, 0)))[1:] == 0); A[edge, :3] = H(ramp[0])
    Image.fromarray(P).save(sys.argv[1] + "/magic_kit_bulwarka.png")
    S = np.zeros((256, 256, 4), np.uint8); S[..., :3] = 255
    for i, (x, y, w, h) in SIGN.items(): S[y:y + h, x:x + w, 3] = sign_art(i)
    Image.fromarray(S).save(sys.argv[1] + "/magic_sign_bulwarka.png")
