"""Paints the two pictures of the Verdant Oracle's attacks: the sheet of their solid things (magic_kit_oracle.png, 256 x 256, pixel art, two sheet pixels to one painted) and their light drawing (magic_sign_oracle.png, white on clear: the sigil of flowers, antlers
and a small door inside the circle; in the four corners outside of it their own brushes: spore puff, snow star, leaf shadow, sap glint).   python3 -B paint_kit.py <folder of the two pictures>"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
K = 2
SIZE = {"wing": (22, 48), "willow": (12, 48), "oak": (22, 44), "face": (26, 26), "cap": (28, 24), "seedleaf": (18, 32), "inside": (24, 24), "stem": (12, 24), "stalk": (14, 24), "bark": (16, 24), "greybark": (16, 24), "leaf": (10, 22), "petal": (12, 16), "hedge": (24, 16), "winter": (24, 20), "outside": (20, 16),
        "apple": (18, 16), "moss": (16, 16), "wood": (14, 16), "sap": (8, 16), "feather": (12, 16), "blossom": (14, 14), "redleaf": (18, 18), "tuft": (16, 12), "gill": (12, 12), "skirt": (12, 8), "pod": (12, 12), "eye": (14, 14), "stone": (12, 12), "water": (10, 10), "glass": (8, 10), "nut": (12, 10), "tooth": (6, 12), "heart": (8, 8), "bean": (10, 8), "horn": (6, 6), "iron": (6, 6), "snow": (8, 8), "foliage": (30, 30), "bloom": (30, 30), "plume": (12, 32), "down": (12, 16)}
def pack():
    """tallest first, in shelves; short pieces fill what is left under them"""
    at, free, x, y, h = {}, [], 0, 0, 0
    for n, (a, b) in sorted(SIZE.items(), key=lambda e: (-e[1][1], -e[1][0])):
        a, b = a * K, b * K
        for f in free:
            sx, sy, sw, sh = f
            if a <= sw and b <= sh: at[n] = (sx, sy, a, b); free.remove(f); free += [(sx + a, sy, sw - a, b), (sx, sy + b, sw, sh - b)]; break
        else:
            if x + a > 256: free.append((x, y, 256 - x, h)); x, y, h = 0, y + h, 0
            if h == 0: h = b
            elif b < h: free.append((x, y + b, a, h - b))
            at[n] = (x, y, a, b); x += a
    assert max(v[1] + v[3] for v in at.values()) <= 256, max(v[1] + v[3] for v in at.values()); return at
AT = pack()
rgb = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
GREEN = (0x12301C, 0x1E4A22, 0x2E6B28, 0x4A8F2E, 0x73B23A, 0xA6D052, 0xDCF08E); GOLD = (0x7A4A10, 0xB87E1E, 0xE8B234, 0xFFDC6A, 0xFFF4BE); CREAM = (0xA0906C, 0xCDBE96, 0xEBE0C0, 0xFFFAEA); RED = (0x54101A, 0x8C1C20, 0xC02C28, 0xE2503A, 0xF58A5C)
PINK = (0x6E1430, 0xA8264A, 0xD84464, 0xF27A8C, 0xFFB8BC); BROWN = (0x342216, 0x54391F, 0x78552F, 0xA07A46, 0xC8A468); GREY = (0x46422E, 0x686040, 0x8E8456, 0xB6AA70, 0xDCD094); STONE = (0x5C6660, 0x808C80, 0xA4AE9C, 0xC8D0BC, 0xE6ECD8)
R = np.random.RandomState(11)
def cloud(w, h, soft=2, seed=0):
    a = np.random.RandomState(seed).rand(h, w)
    for _ in range(soft): a = (2 * a + np.roll(a, 1, 0) + np.roll(a, -1, 0) + np.roll(a, 1, 1) + np.roll(a, -1, 1)) / 6
    return (a - a.min()) / (a.max() - a.min())
def ramp(i, cols, lo=226, seed=0):
    i = np.clip(np.round(i).astype(int), 0, len(cols) - 1); a = lo + (255 - lo) * cloud(i.shape[1], i.shape[0], 2, seed + 5); return np.dstack([np.array([rgb(c) for c in cols])[i], a]).astype(np.uint8)
def bleed(o):
    """clear pixels take the colour beside them, so that no dark seam shines through"""
    for row in o:
        on = np.where(row[:, 3] > 0)[0]
        if len(on):
            for x in range(len(row)):
                if row[x, 3] == 0: row[x, :3] = row[on[np.argmin(abs(on - x))], :3]
    return o
def cut(o, mask): o = o.copy(); o[~mask, 3] = 0; return bleed(o)
def grid(n): w, h = SIZE[n]; y, x = np.mgrid[0:h, 0:w]; return w, h, x + .5, y + .5
def half_leaf(n, veins, cols, shape, base=2.9, light=1.6, step=6., lean=.75, seed=0, rim=1.2):
    """one half of a leaf: the middle vein at the left edge, the foot below; veins run up and out"""
    w, h, x, y = grid(n); v = 1 - y / h; edge = np.vectorize(shape)(v) * w; i = base + 1.1 * (cloud(w, h, 2, seed) - .5) + .5 * v; f = (y + lean * x) % step
    if veins: i = np.where(f < 1.1, i + light, np.where(f < 2.2, i - .7, i)); i = np.where(x < 1.2, i + light + .5, i)
    i = np.where(x > edge - rim, i - 1.3, i); return cut(ramp(i, cols, 220, seed), x < edge)
def paint(out):
    P = np.zeros((256, 256, 4), np.uint8)
    def put(n, a): w, h = SIZE[n]; assert a.shape[:2] == (h, w), (n, a.shape); x, y, W, H = AT[n]; P[y:y + H, x:x + W] = np.repeat(np.repeat(a, K, 0), K, 1)
    full = lambda v: 1.02
    put("seedleaf", half_leaf("seedleaf", True, GREEN, full, 3.3, 1.7, 7, .62, 3, 1.3)); put("leaf", half_leaf("leaf", True, GREEN, lambda v: math.sin(min(1, v / .42) * 1.571) * (1 if v < .42 else math.sqrt(max(0, 1 - ((v - .42) / .6) ** 2))) * 1.0 + .06, 2.9, 1.5, 5, .7, 8, 1.1))
    def oak(v): return max(.06 if v < .1 else 0, (.30 + .72 * math.sin(min(1, max(0, v - .08) / .5) * 1.571) * (1 if v < .62 else math.sqrt(max(0, 1 - ((v - .62) / .40) ** 2)))) * (.74 + .26 * math.cos((v - .17) * 2 * math.pi * 4.4))) if v > .08 else .06
    w, h, x, y = grid("oak"); v = 1 - y / h; edge = np.vectorize(oak)(v) * w; i = 1.4 + 1.9 * v + 1.0 * (cloud(w, h, 3, 4) - .5) - .035 * x; f = (y + .8 * x + 3) % 10; i = np.where(f < 1.1, i + 1.5, np.where(f < 2.2, i - .6, i)); i = np.where(x < 1.4, 4.2, i); i = np.where(x > edge - 1.4, i - 1.2, i)
    put("oak", cut(ramp(i, (0x6A2010, 0xA03A14, 0xD0621A, 0xEE9226, 0xFFC24A, 0xFFE28A), 222, 6), x < edge))
    # a maple key's wing: the strong rib runs along the left edge, fine veins leave it and bend to the round right edge; the foot (nut) is below
    w, h, x, y = grid("wing"); v = 1 - y / h; edge = w * np.clip(.30 + .75 * np.sin(np.clip(v / .74, 0, 1) * 1.571) ** 1.4, 0, 1) * np.where(v > .74, np.sqrt(np.clip(1 - ((v - .74) / .27) ** 2, 0, 1)), 1); f = (y + 1.5 * x - .022 * x * x) % 5.2; i = 3.0 + 1.5 * x / w + .8 * (cloud(w, h, 2, 9) - .5); i = np.where(f < 1.05, i - 1.8, i); i = np.where(x < 3, 2.0 + (x < 1.2) * -.9, i); i = np.where(x > edge - 1.2, 1.8, i)
    put("wing", cut(ramp(i, (0x5A5A18, 0x86862A, 0xAEA838, 0xC9C84C, 0xDCE070, 0xF0EE9C, 0xFCF8C8), 215, 9), x < edge))
    # a hanging willow twig: a thin line with narrow leaves that point down on both sides
    w, h, x, y = grid("willow"); o = np.zeros((h, w, 4), np.uint8)
    for r in range(-6, h + 6, 5):
        for s in (-1, 1):
            tone = R.randint(4, 7); y0 = r + (2 if s > 0 else 0)
            for k in range(8):
                X, Y = int(5.5 + s * (.6 + .72 * k) + (.5 if s > 0 else 0)), y0 + int(k * 1.25)
                for d in range(2 if 1 < k < 6 else 1):
                    if 0 <= X < w and 0 <= (Y + d) % h < h: o[(Y + d) % h, X] = (*rgb(GREEN[min(6, tone + (d == 0) - (k > 6))]), 250 - 4 * k)
    o[:, 5:7] = [*rgb(GREEN[3]), 255]; put("willow", bleed(o))
    # the owl's face: a heart of short pale rays, darker towards the rim, a line of moss down the middle
    w, h, x, y = grid("face"); X, Y = (x / w - .5) * 2, (y / h - .5) * 2; X0 = np.abs(X) - .44; r = np.hypot(X0, Y * .8 + .12); a = np.arctan2(Y + .1, X0); i = 3.4 - 1.5 * r ** 1.6 + .55 * np.sign(np.sin(a * 15)) * (r > .33) - .6 * (r < .30); i = np.where(np.abs(X) < .09, 1.0 + 1.2 * (Y > .1), i); put("face", ramp(i, (0x6A5A34, 0xA8925A, 0xD9C690, 0xF3E8C4, 0xFFFBEA), 232, 3))
    w, h, x, y = grid("eye"); r = np.hypot(x - w / 2, y - h / 2) / (w / 2); i = np.where(r > .86, 0, np.where(r > .62, 1.8, 3.1)); i = np.where(r < .36, -1, i); o = ramp(i, GOLD, 255); o[r < .36] = (24, 16, 10, 255); o[int(h * .30):int(h * .30) + 2, int(w * .56):int(w * .56) + 2] = (255, 255, 240, 255); put("eye", o)
    w, h, x, y = grid("feather"); v = 1 - y / h; edge = 6.2 * np.sqrt(np.clip(1 - np.clip(v - .35, 0, 1) ** 2 / .44, 0, 1)) * (.62 + .38 * np.clip(v / .3, 0, 1)); d = np.abs(x - 6); i = 1.5 + 2.6 * v + .9 * (cloud(w, h, 1, 2) - .5); i = np.where((y + d) % 4 < 1, i - .9, i); i = np.where(d < .8, i + 1.2, i); i = np.where(d > edge - 1.1, i - 1.0, i); put("feather", cut(ramp(i, GREEN[:6], 224, 2), d < edge)); put("down", cut(ramp(i, (0x5E6A2C, 0x8C8E44, 0xB6B266, 0xD6CE8C, 0xEAE4B4, 0xF8F4D6), 240, 2), d < edge))
    # toadstools
    w, h, x, y = grid("cap"); i = 1.5 + 1.7 * (1 - y / h) + .8 * (cloud(w, h, 3, 7) - .5); o = ramp(i, RED, 224, 7)
    for cx, cy, r in ((4, 5, 2.6), (13, 3.5, 1.9), (22, 6, 2.8), (9, 11, 2.2), (17.5, 12.5, 2.9), (25.5, 14, 2.0), (3, 16, 2.4), (12, 18.5, 2.1), (21, 20, 2.0), (6.5, 21.5, 1.3)):
        q = np.hypot(x - cx, (y - cy) * 1.05); q = np.minimum(q, np.hypot(x - cx - w, y - cy)); o[q < r] = (*rgb(CREAM[2]), 250); o[(q < r - .8) & (y < cy + .6)] = (*rgb(CREAM[3]), 255); o[(q < r + .7) & (q >= r)] = (*rgb(RED[1]), 246)
    put("cap", o)
    w, h, x, y = grid("gill"); put("gill", ramp(np.where(x.astype(int) % 3 == 0, .6, 2.2) + .6 * y / h, CREAM, 236)); w, h, x, y = grid("stem"); put("stem", ramp(1.5 + 1.2 * cloud(w, h, 1, 1) + .7 * (x.astype(int) % 5 > 1) - .8 * (y / h > .82) * R.rand(h, w), CREAM, 230, 1)); w, h, x, y = grid("skirt"); put("skirt", cut(ramp(2.6 - (x.astype(int) % 3 == 0) * 1.0, CREAM, 236), y < h - (x.astype(int) % 3 == 0) * 2))
    # stalks and bark
    w, h, x, y = grid("stalk"); i = 3.2 + 1.3 * np.sin(x / w * 2 * math.pi * 3) + .7 * (cloud(w, h, 1, 6) - .5); put("stalk", ramp(i, GREEN, 228, 6))
    for n, c, s in (("bark", BROWN, 12), ("greybark", GREY, 15)): w, h, x, y = grid(n); q = cloud(w, h, 1, s); q = (q + np.roll(q, 1, 0) + np.roll(q, 2, 0) + np.roll(q, 3, 0)) / 4; q = (q - q.min()) / (q.max() - q.min()); i = .3 + 3.9 * q; i[(x.astype(int) * 5 + y.astype(int) // 6 * 3) % 8 == 0] -= 1.1; put(n, ramp(i, c, 226, s))
    w, h, x, y = grid("moss"); i = 2.1 + 3.0 * (cloud(w, h, 1, 21) - .35); put("moss", ramp(i, GREEN[:6], 216, 21)); w, h, x, y = grid("hedge"); q = np.random.RandomState(33).rand(h // 2, w // 2); i = 1.0 + 2.9 * np.repeat(np.repeat(q, 2, 0), 2, 1) + .9 * R.rand(h, w) - 1.0 * (y / h > .75); put("hedge", ramp(i, GREEN[:6], 214, 33))
    # the hedge outside: bare twigs with snow lying on them
    w, h, x, y = grid("winter"); o = np.zeros((h, w, 4), np.uint8); q = cloud(w, h, 2, 8); o[...] = ramp(1.2 + 1.8 * q, (0x7C8CA8, 0x96A8C4, 0xB4C6DE, 0xCEDDF0), 240); im = Image.fromarray(o); d = ImageDraw.Draw(im)
    for k in range(15): a = R.rand() * 1.2 - .6; X, Y = k * w // 15, h; l = 7 + R.randint(0, 9); d.line((X, Y, X + a * l * .6, Y - l), fill=(*[int(z) for z in rgb((0x54465A, 0x6E6078)[k % 2])], 240)); k % 2 and d.line((X + a * l * .3, Y - l * .5, X + a * l * .3 + 3, Y - l * .5 - 3), fill=(*[int(z) for z in rgb(0x6E6078)], 240))
    o = np.array(im); top = 7 + 1.8 * np.sin(x[0] * 2 * math.pi / w * 3) + 1.2 * np.sin(x[0] * 2 * math.pi / w * 5 + 1); snow = y < top; o[snow] = (246, 250, 255, 255); o[(y >= top - 1.2) & snow] = (206, 222, 244, 250); o[(cloud(w, h, 1, 9) > .80) & (y > top)] = (236, 244, 255, 250); put("winter", o)
    w, h, x, y = grid("snow"); put("snow", ramp(1.4 + 1.8 * cloud(w, h, 1, 3), (0xA8C4E8, 0xCFE2F6, 0xF0F8FF, 0xFFFFFF), 240))
    # the hungry one: outside green with a blush at the rim (above), inside wet and pink with dark dots, dark in the depth (below)
    w, h, x, y = grid("outside"); i = 3.3 + 1.5 * (cloud(w, h, 2, 14) - .5) + .6 * (x.astype(int) % 5 == 0); o = ramp(i, GREEN, 226, 14); o[:2] = (*rgb(PINK[2]), 245); o[2] = (*rgb(GOLD[2]), 240); put("outside", o)
    w, h, x, y = grid("inside"); i = .6 + 3.0 * (1 - y / h) + 1.0 * (cloud(w, h, 3, 17) - .5); i = np.where((x + 2 * np.sin(y * .5)).astype(int) % 6 == 0, i - .7, i); o = ramp(i, PINK, 226, 17)
    for k in range(13): X, Y = R.randint(1, w - 2), R.randint(3, h - 2); o[Y:Y + 2, X:X + 2] = (*rgb(PINK[0]), 236); o[Y, X] = (255, 232, 232, 255)
    put("inside", o); w, h, x, y = grid("tooth"); put("tooth", ramp(2.0 - 1.4 * y / h + 1.6 * (np.abs(x - 2.5) < 1), (0x5E8A2C, 0xA6C04C, 0xE6E49A, 0xFFF9DC, 0xFFFFFF), 240))
    # fruit, flower, seed
    w, h, x, y = grid("apple"); q = np.sin(x / w * 2 * math.pi + .6); i = 2.5 + .9 * (1 - y / h) + .4 * (x.astype(int) % 4 == 0) + .6 * (cloud(w, h, 2, 24) - .5); o = ramp(i, GOLD, 236, 24); red = ramp(1.9 + 1.4 * (1 - y / h) + .6 * (x.astype(int) % 3 == 0), RED, 236, 25); m = q + .5 * (cloud(w, h, 1, 26) - .5) > .42; o[m] = red[m]; put("apple", o)
    w, h, x, y = grid("blossom"); a, r = np.arctan2(y - h / 2, x - w / 2), np.hypot(x - w / 2, y - h / 2); e = 4.6 + 2.2 * np.cos(5 * a + 1.571); o = ramp(3.2 - 1.6 * (r / 7) ** 2, (0xE89AA8, 0xF8C4C8, 0xFFE6E0, 0xFFFAF2), 244); o[r < 1.9] = (*rgb(GOLD[2]), 255); put("blossom", cut(o, r < e))
    w, h, x, y = grid("petal"); v = 1 - y / h; o = ramp(3.3 - 2.0 * np.clip(.34 - v, 0, 1) * 3 - .9 * (np.abs(x - w / 2) > w * .36) - .7 * ((x.astype(int) % 4 == 0) & (v < .7)), (0xD0A040, 0xE8D8A8, 0xF4EEDC, 0xFFFDF4), 244); put("petal", o); w, h, x, y = grid("heart"); put("heart", ramp(1.2 + 2.4 * R.rand(h, w), GOLD, 244))
    w, h, x, y = grid("redleaf"); im = Image.new("L", (w * 8, h * 8), 0); half = [(0, 1.0), (.10, .74), (.30, .80), (.27, .70), (.62, .60), (.54, .52), (.92, .34), (.66, .32), (.70, .16), (.36, .36), (.42, .08), (.28, .14), (0, -.02)]      # a maple leaf, right half
    ImageDraw.Draw(im).polygon([(w * 4 + a * w * 4.1, (.02 + b * .94) * h * 8) for a, b in half] + [(w * 4 - a * w * 4.1, (.02 + b * .94) * h * 8) for a, b in half[::-1]], fill=255); m = np.array(im.resize((w, h), Image.BOX)) > 96; m[int(h * .72):, w // 2 - 1:w // 2 + 1] = True
    d = np.abs(x - w / 2); q = np.minimum(d, np.minimum(np.abs((y - h * .72) + d * .95), np.abs((y - h * .72) + d * .20))); put("redleaf", cut(ramp(2.1 + 1.0 * (1 - y / h) + 1.5 * (q < .75) + .5 * (cloud(w, h, 1, 60) - .5), RED, 236), m))
    # crowns: many small leaves over a dark ground, with a ragged edge and a few holes; the second one in blossom
    for n, s in (("foliage", 61), ("bloom", 62)):
        w, h = SIZE[n]; g = np.random.RandomState(s); o = np.zeros((h, w, 4), np.uint8); o[...] = (*rgb(GREEN[2 if n == "bloom" else 1]), 236)
        for k in range(150):
            X, Y, t = g.randint(0, w), g.randint(0, h), g.randint(2, 6)
            for dx, dy, j in ((0, 0, 0), (1, 0, 1), (0, 1, -1), (1, 1, 0), (-1, 1, -1)): o[(Y + dy) % h, (X + dx) % w] = (*rgb(GREEN[max(1, min(6, t + j - (k < 50)))]), 240)
        for k in range(135 if n == "bloom" else 0):
            X, Y = g.randint(0, w), g.randint(0, h); c = (0xFFF6F2, 0xFFDCE2, 0xF7B4C4)[g.randint(0, 3)]
            for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1), (-1, 0), (0, -1), (2, 1), (1, 2)): o[(Y + dy) % h, (X + dx) % w] = (*rgb(c), 250)
            o[Y, X] = (*rgb(GOLD[2] if k % 3 == 0 else 0xE88CA4), 250)
        q = cloud(w, h, 1, s + 3); o[q > .86, 3] = 0; put(n, bleed(o))
    w, h, x, y = grid("plume"); v = 1 - y / h; edge = 6.2 * np.sqrt(np.clip(1 - np.clip(v - .60, 0, 1) ** 2 / .175, 0, 1)) * (.55 + .45 * np.clip(v / .25, 0, 1)); d = np.abs(x - 6); i = 1.3 + 2.0 * v + .8 * (cloud(w, h, 1, 63) - .5); i = np.where((y.astype(int) // 5) % 2 == 0, i - 1.0, i); i = np.where(d < .8, i + 1.5, i); i = np.where(d > edge - 1.1, i - .8, i); put("plume", cut(ramp(i, GREEN[:6], 224, 2), d < edge))
    w, h, x, y = grid("tuft"); o = np.zeros((h, w, 4), np.uint8)
    for k in range(9):
        X, a, l = 1 + k * 1.75, (k - 4) * .13 + .1 * R.rand(), 6 + R.randint(0, 6)
        for j in range(l): X_ = int(X + a * j * j * .12); X_ < w and X_ >= 0 and o.__setitem__((h - 1 - j, X_), (*rgb(GREEN[min(6, 2 + j // 3 + k % 2)]), 250))
    put("tuft", bleed(o)); w, h, x, y = grid("pod"); put("pod", ramp(4.0 + .9 * np.sin(y / h * 2 * math.pi * 2) - .8 * (x.astype(int) % 6 == 0), GREEN, 236)); w, h, x, y = grid("nut"); put("nut", ramp(1.0 + 2.6 * cloud(w, h, 1, 30) + .6 * (1 - y / h), (0x4A2A14, 0x6E4420, 0x956430, 0xBE8C48, 0xE0B86C), 236, 30))
    w, h, x, y = grid("bean"); o = ramp(2.2 + 1.2 * (1 - y / h), CREAM, 244); q = cloud(w, h, 0, 31); o[q > .66] = (*rgb(0x7A2036), 250); o[q > .9] = (*rgb(0x4A1424), 250); put("bean", o)
    # garden things
    w, h, x, y = grid("stone"); i = 2.3 + 1.6 * (cloud(w, h, 1, 40) - .5); o = ramp(i, STONE, 232, 40); q = cloud(w, h, 2, 41) > .74; o[q] = (*rgb(GREEN[3]), 240); put("stone", o); w, h, x, y = grid("water"); put("water", ramp(1.2 + 2.2 * cloud(w, h, 2, 42) + (np.abs(y - 3) < .6), (0x2E7C9A, 0x4FA8BE, 0x86D0D8, 0xD8F6F4), 248))
    w, h, x, y = grid("glass"); put("glass", ramp(4.2 - np.hypot(x - w / 2, (y - h * .6) * .8) * .6, GOLD, 255)); w, h, x, y = grid("iron"); put("iron", ramp(.6 + 2 * R.rand(h, w), (0x26302C, 0x38463E, 0x506056, 0x74867A), 250)); w, h, x, y = grid("wood"); put("wood", ramp(2.6 - 1.9 * (x.astype(int) % 5 == 0) + .9 * (cloud(w, h, 1, 44) - .5) - 1.2 * (y > h - 2), (0x4A6A4A, 0x9AB08C, 0xD8E0C4, 0xF8F8E8), 240, 44)); w, h, x, y = grid("horn"); put("horn", ramp(1.4 + 1.6 * (1 - y / h), (0x3A3018, 0x6E5A28, 0xA88C48, 0xD8C080), 250))
    # sap: a thick clear thread, dark at both sides, gold, one white line of light left of the middle
    w, h, x, y = grid("sap"); o = np.zeros((h, w, 4), np.uint8); c = [rgb(z) for z in (0x4A7A14, 0x9AB81E, 0xE0D438, 0xFFF9CE, 0xFFEE7A, 0xF0C832, 0xA8A81C, 0x4E7A16)]
    for k in range(w): o[:, k, :3] = c[k]; o[:, k, 3] = 255
    o[y[:, 0].astype(int) % 8 < 2, 3] = (*rgb(0xFFEE7A), 255); put("sap", o); Image.fromarray(P).save(out + "/magic_kit_oracle.png")
def sigil(out):
    """drawn at four times the size: an outer wreath of flowers and leaves, a band of antlers and buds, and in the middle a small door under a tree crown"""
    S = 1024; C = S / 2; im = Image.new("L", (S, S), 0); d = ImageDraw.Draw(im); P = lambda r, a: (C + r * C * math.sin(a), C - r * C * math.cos(a)); T = 2 * math.pi
    def line(p, w): d.line(p, fill=255, width=w, joint="curve"); [d.ellipse((x - w / 2, y - w / 2, x + w / 2, y + w / 2), fill=255) for x, y in (p[0], p[-1])]
    def circle(r, w): d.ellipse((C - r * C, C - r * C, C + r * C, C + r * C), outline=255, width=w)
    def leaf(r, a, dr, da, w): tip = P(r + dr, a + da); foot = P(r, a); vx, vy = tip[0] - foot[0], tip[1] - foot[1]; L = math.hypot(vx, vy); nx, ny = -vy / L * w, vx / L * w; q = lambda f, s: (foot[0] + vx * f + nx * s * math.sin(f * math.pi) ** .8, foot[1] + vy * f + ny * s * math.sin(f * math.pi) ** .8); d.polygon([q(f / 10, 1) for f in range(11)] + [q(1 - f / 10, -1) for f in range(11)], fill=255); d.line((*q(.1, 0), *q(.8, 0)), fill=0, width=4)
    def flower(r, a, s, n=6):
        x, y = P(r, a)
        for k in range(n): g = a + T * k / n; px, py = x + s * .62 * math.sin(g), y - s * .62 * math.cos(g); d.ellipse((px - s * .42, py - s * .42, px + s * .42, py + s * .42), fill=255, outline=0, width=5)
        d.ellipse((x - s * .30, y - s * .30, x + s * .30, y + s * .30), fill=255, outline=0, width=6)
    circle(.985, 7); circle(.80, 6); circle(.775, 3); line([P(.892 + .028 * math.sin(k / 180 * T * 9), T * k / 180) for k in range(181)], 6)
    for k in range(36): leaf(.892 + .028 * math.sin(k / 36 * T * 9), T * k / 36, .062 * (1 if k % 2 else -1), .055, 11)
    for k in range(9): flower(.892, T * (k + .25) / 9, 46)
    # antlers: nine pairs, buds between them
    for k in range(9):
        a = T * k / 9
        for s in (-1, 1):
            line([P(.625 + .125 * f, a + s * (.03 + .13 * f ** .7)) for f in np.linspace(0, 1, 9)], 9); line([P(.662, a + s * .098), P(.725, a + s * .062)], 7); line([P(.70, a + s * .128), P(.745, a + s * .098)], 6)
        x, y = P(.70, a + T / 18); d.ellipse((x - 11, y - 11, x + 11, y + 11), fill=255); leaf(.64, a + T / 18, .05, 0, 9)
    circle(.60, 6); circle(.575, 3)
    # the door: a round arch, planks, a ring to pull, two steps, a path; over it twigs that reach out, with leaves
    x0, x1, top, low = C - 78, C + 78, C - 60, C + 120; d.arc((x0, top - 78, x1, top + 78), 180, 360, fill=255, width=11); d.line((x0, top, x0, low), fill=255, width=11); d.line((x1, top, x1, low), fill=255, width=11); d.line((x0 - 26, low, x1 + 26, low), fill=255, width=10); d.line((x0 - 44, low + 24, x1 + 44, low + 24), fill=255, width=8)
    for x in (-38, 0, 38): d.line((C + x, top - math.sqrt(66 ** 2 - x * x), C + x, low), fill=255, width=5)
    d.ellipse((C + 14, C + 20, C + 40, C + 46), outline=255, width=6)
    for s in (-1, 1):
        for a0, l in ((.55, .46), (1.05, .50), (1.62, .47), (2.2, .50)):
            p = [(C + s * (92 * math.sin(a0) * (1 - f) + (l + .06) * C * f * math.sin(a0 + .12 * math.sin(f * 4))), C + 20 - (110 * math.cos(a0) * (1 - f) + l * C * f * math.cos(a0 + .12 * math.sin(f * 4)))) for f in np.linspace(.12, 1, 8)]; line(p, 7)
            for j in (3, 5, 7): x, y = p[j]; r, a = math.hypot(x - C, y - C) / C, math.atan2(x - C, C - y); leaf(r, a, .05, .10 * (1 if j % 4 == 3 else -1), 12)
    flower(.44, 0, 40); flower(.47, math.pi, 34)
    im = im.resize((256, 256), Image.LANCZOS); y, x = np.mgrid[0:256, 0:256]; out_ = np.hypot(x - 127.5, y - 127.5) > 128.3; a = np.maximum(np.array(im), (np.array(im.filter(ImageFilter.GaussianBlur(3))) * .55)); a = np.where(out_, 0, a)
    n = 37; y, x = np.mgrid[0:n, 0:n]; X, Y = (x - 18) / 18, (y - 18) / 18; r = np.hypot(X, Y); g = np.arctan2(Y, X); c = cloud(n, n, 2, 50); puff = np.clip(1.12 - r - .30 * (cloud(n, n, 4, 51) - .3), 0, 1) ** .8 * (.62 + .38 * c); puff[(cloud(n, n, 0, 52) > .93) & (r < .75)] = 1
    s6 = np.abs(((g + math.pi / 6) % (math.pi / 3)) - math.pi / 6) * r; star = np.clip(1.4 - s6 * 9, 0, 1) * (r < .92) + (np.abs(((g + math.pi / 6) % (math.pi / 3)) - math.pi / 6 - 0) * r < .30 - .42 * np.abs(r - .62)) * (np.abs(r - .62 + s6 * .9) < .09); star = np.clip(star + .5 * np.clip(.35 - r, 0, 1) * 3, 0, 1) * (r < .97)
    sh = Image.new("L", (n * 4, n * 4), 0); e = ImageDraw.Draw(sh)
    for k in range(15):
        q, z, w = k * 2.4, 16.2 * math.sqrt(k), k * 1.9; u, v = (math.cos(w), math.sin(w)), (-math.sin(w), math.cos(w)); X_, Y_ = 74 + z * math.cos(q), 74 + z * math.sin(q)
        e.polygon([(X_ + u[0] * l + v[0] * h, Y_ + u[1] * l + v[1] * h) for l, h in ((-13, 0), (-7, 5), (1, 6), (8, 3.5), (15, 0), (8, -3.5), (1, -6), (-7, -5))], fill=255)
    leafy = np.array(sh.filter(ImageFilter.GaussianBlur(.8)).resize((n, n), Image.LANCZOS)) / 255.; glint = np.clip(1 - r, 0, 1) ** 1.7 + .7 * np.clip(1 - 9 * np.abs(X * Y) - r * 1.06, 0, 1)
    for (oy, ox), pic in (((0, 0), puff), ((0, 256 - n), star), ((256 - n, 0), leafy), ((256 - n, 256 - n), glint)):
        yy, xx = np.mgrid[oy:oy + n, ox:ox + n]; ok = np.hypot(xx - 127.5, yy - 127.5) > 128.5; edge = np.minimum(np.minimum(x, n - 1 - x), np.minimum(y, n - 1 - y)) > 0; a[oy:oy + n, ox:ox + n] = np.where(ok, np.clip(pic, 0, 1) * 255 * edge, a[oy:oy + n, ox:ox + n])
    o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = np.clip(a, 0, 255); Image.fromarray(o).save(out + "/magic_sign_oracle.png")
if __name__ == "__main__": paint(sys.argv[1]); sigil(sys.argv[1])
