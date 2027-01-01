"""Paints magic_kit_eclipsea.png, the sheet of the solid things of the Eclipse Queen's first ten newer attacks (256 x 256, pixel art): old gold, ebony, moon white with grey seas, fire.   python3 eclipsea_paint.py <folder>"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw
AT = {"dial": (0, 0, 96, 96), "moon": (96, 0, 64, 64), "gold": (160, 0, 48, 48), "engr": (208, 0, 48, 48), "ebony": (160, 48, 48, 48), "silver": (208, 48, 48, 48),
      "petal": (0, 96, 48, 64), "sliver": (96, 64, 64, 96), "crystal": (48, 96, 48, 32), "molten": (48, 128, 48, 32), "mask": (160, 96, 48, 48), "rock": (208, 96, 48, 48),
      "sea": (0, 160, 64, 64), "ray": (64, 160, 32, 64), "band": (96, 160, 96, 16), "hour": (96, 176, 96, 16), "dusk": (192, 144, 32, 48), "wood": (224, 144, 32, 48),
      "shell": (192, 192, 32, 32), "night": (224, 192, 32, 32), "lock": (144, 192, 48, 48), "goldrim": (96, 192, 48, 16), "bone": (96, 208, 48, 32), "black": (0, 224, 64, 32)}
H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
GOLD = (0x2E1A08, 0x553310, 0x81551C, 0xAC7A28, 0xD09E3C, 0xEBC162, 0xFFE8A6); EBONY = (0x07060A, 0x100D12, 0x1B161B, 0x292025, 0x3B2E30, 0x57443E); SILVER = (0x2C3244, 0x4A5268, 0x707B92, 0x98A4B8, 0xBEC8D6, 0xDFE6EE, 0xFFFFFF)
MOON = (0x5C6270, 0x7D838F, 0xA0A4AC, 0xC2C3C6, 0xDEDCD8, 0xF1EEE6, 0xFFFDF4); FIRE = (0x2A0A06, 0x6A1A08, 0xB23A0A, 0xE8650F, 0xFF9A22, 0xFFCB4E, 0xFFF0B0); ROCK = (0x2B2C36, 0x41434F, 0x5B5E6A, 0x787B86, 0x989BA3, 0xB9BBC0)
def blobs(w, h, size, seed):
    g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
    while s >= 2:
        a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
        o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
    o -= o.min(); return o / o.max()
if __name__ == "__main__":
    P = np.zeros((256, 256, 4), np.uint8); P[..., 3] = 255
    def grid(n): x, y, w, h = AT[n]; yy, xx = np.mgrid[0:h, 0:w]; return w, h, xx, yy, np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    def put(n, v, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(np.broadcast_to(v, (h, w))).astype(int), 0, len(ramp) - 1)]; on = np.ones((h, w), bool) if on is None else np.broadcast_to(on, (h, w)); P[y:y + h, x:x + w][on, :3] = v[on]
    def draw(n, fn, k=8):
        """a drawing k times as large, brought down to a mask 0..1"""
        x, y, w, h = AT[n]; im = Image.new("L", (w * k, h * k)); fn(ImageDraw.Draw(im), k); return np.asarray(im.resize((w, h), Image.BOX)) / 255.
    beaten = lambda w, h, s, mid: mid + (blobs(w, h, 12, s) - .5) * 2.2 + (blobs(w, h, 5, s + 1) - .5) * 1.5
    w, h, xx, yy, e = grid("gold"); put("gold", beaten(w, h, 3, 3.5) + (blobs(w, h, 4, 9) > .86), GOLD)
    w, h, xx, yy, e = grid("silver"); put("silver", beaten(w, h, 13, 3.7) + (blobs(w, h, 4, 19) > .86), SILVER)
    w, h, xx, yy, e = grid("ebony"); put("ebony", 1.8 + (blobs(w, h, 12, 5) - .5) * 1.6 + np.sin(xx * .9 + 5 * blobs(w, h, 16, 6)) * .7 + (blobs(w, h, 4, 7) > .88) * 1.4, EBONY)
    w, h, xx, yy, e = grid("black"); put("black", .6 + (blobs(w, h, 12, 25) - .5) * 1.6, EBONY)
    # engraved gold: orbits, a sun, a crescent, stars
    w, h, xx, yy, e = grid("engr"); put("engr", beaten(w, h, 23, 3.7), GOLD)
    def f(D, k):
        c = 24 * k
        for r in (22, 16, 10): D.ellipse([c - r * k, c - r * k, c + r * k, c + r * k], outline=255, width=k)
        for i in range(12): a = math.tau * i / 12; D.line([c + math.cos(a) * 4.5 * k, c + math.sin(a) * 4.5 * k, c + math.cos(a) * 8 * k, c + math.sin(a) * 8 * k], fill=255, width=k)
        D.ellipse([c - 3 * k, c - 3 * k, c + 3 * k, c + 3 * k], fill=255)
        for r, a in ((16, .6), (22, 2.2), (10, 3.9), (22, 4.7), (16, 5.4), (22, .1)): X, Y = c + math.cos(a) * r * k, c + math.sin(a) * r * k; D.ellipse([X - 2 * k, Y - 2 * k, X + 2 * k, Y + 2 * k], fill=255)
    q = draw("engr", f); put("engr", 1.2, GOLD, q > .45); put("engr", 5.6, GOLD, (np.roll(q, (1, 1), (0, 1)) > .45) & (q <= .45))
    # the moon: seas, craters with a bright lip, a ray or two
    w, h, xx, yy, e = grid("moon"); v = 4.9 + (blobs(w, h, 16, 31) - .5) * 1.8; s = blobs(w, h, 20, 34); v = np.where(s > .56, 1.7 + (blobs(w, h, 8, 33) - .5) * 1.5, np.where(s > .52, 3.1, v)); put("moon", v, MOON); g = np.random.RandomState(8)
    for i in range(15):
        cx, cy, r = g.uniform(6, 58), g.uniform(6, 58), (5.4, 4.2, 3.4, 3.0, 2.4, 2., 1.7)[min(i, 6)]; d = np.hypot(xx - cx, yy - cy); put("moon", 1.6, MOON, d < r); put("moon", 2.6, MOON, (d < r) & (xx - cx + yy - cy > r * .3)); put("moon", 6, MOON, (d >= r) & (d < r + 1.1) & (xx - cx + yy - cy > -r)); put("moon", 1.2, MOON, (d >= r) & (d < r + .9) & (xx - cx + yy - cy < -r))
    w, h, xx, yy, e = grid("rock"); v = 2.4 + (blobs(w, h, 14, 41) - .5) * 3.4 + (blobs(w, h, 5, 42) - .5) * 1.6; put("rock", v, ROCK); s = np.abs(blobs(w, h, 16, 43) - .5) < .025; put("rock", 5, (*ROCK[:5], 0xF2C868), s)
    # the dial: hour lines from the foot of the blade, Roman hours round the rim, a sun and a moon
    w, h, xx, yy, e = grid("dial"); put("dial", beaten(w, h, 51, 3.7), GOLD); d = np.hypot(xx - 47.5, yy - 47.5); put("dial", 1.6 + (blobs(w, h, 10, 52) - .5) * 1.2, EBONY, (d > 31.5) & (d < 42.5))
    for a, b, c in ((46.6, 48, 1), (45.4, 46.6, 6), (42.5, 43.6, 6), (30.4, 31.5, 6), (29.4, 30.4, 1), (12, 13, 1), (13, 14, 6)): put("dial", c, GOLD, (d > a) & (d <= b))
    NUM = ["XII", "I", "II", "III", "IIII", "V", "VI", "VII", "VIII", "IX", "X", "XI"]; wide = {"I": 2.5, "V": 5.6, "X": 5.6}
    def f(D, k):
        c = 48 * k
        for i, n in enumerate(NUM):
            a = math.tau * i / 12; u = -sum(wide[x] for x in n) / 2; z = 1 if len(n) < 4 else .8; at = lambda x, y: (c + ((37 + y) * math.sin(a) + x * math.cos(a)) * k, c - ((37 + y) * math.cos(a) - x * math.sin(a)) * k)
            for x in n:
                m = u + wide[x] / 2; u += wide[x]
                for x0, y0, x1, y1 in {"I": ((0, -4, 0, 4),), "V": ((-1.9, 4, 0, -4), (1.9, 4, 0, -4)), "X": ((-1.9, 4, 1.9, -4), (1.9, 4, -1.9, -4))}[x]: D.line([at((m + x0) * z, y0), at((m + x1) * z, y1)], fill=255, width=int(1.5 * k))
    q = draw("dial", f); put("dial", 5.7, GOLD, q > .42)
    def f(D, k):
        c = 48 * k
        for i in range(24): a = math.tau * i / 24; r = 15 if i % 2 == 0 else 23; D.line([c + math.sin(a) * r * k, c - math.cos(a) * r * k, c + math.sin(a) * 29 * k, c - math.cos(a) * 29 * k], fill=255, width=int((1.5 if i % 2 == 0 else 1) * k))
        for i in range(8): a = math.tau * (i + .5) / 8; D.polygon([(c + math.sin(a + o) * r * k, c - math.cos(a + o) * r * k) for o, r in ((-.22, 6), (0, 11.5), (.22, 6))], fill=255)
        D.ellipse([c - 5 * k, c - 5 * k, c + 5 * k, c + 5 * k], fill=255)
    q = draw("dial", f); put("dial", 1, GOLD, q > .4); put("dial", 5.8, GOLD, (np.roll(q, (1, 1), (0, 1)) > .4) & (q <= .4) & (d < 29))
    # beaten gold with the engraved profile of the moon: x -1.6..0.8, y 1.65..-1.65
    w, h, xx, yy, e = grid("sliver"); X, Y = -1.6 + 2.4 * (xx + .5) / w, 1.65 - 3.3 * (yy + .5) / h; r = np.hypot(X, Y); put("sliver", beaten(w, h, 61, 4.0) + (blobs(w, h, 7, 63) > .72) * .9, GOLD); at = lambda x, y, k: ((x + 1.6) / 2.4 * 64 * k, (1.65 - y) / 3.3 * 96 * k)
    def f(D, k):
        L = lambda pts, wd=1.7: D.line([at(x, y, k) for x, y in pts], fill=255, width=int(wd * k), joint="curve"); arc = lambda R, a, b, wd=1.5: L([(math.cos(math.radians(a + (b - a) * i / 30)) * R, math.sin(math.radians(a + (b - a) * i / 30)) * R) for i in range(31)], wd)
        arc(1.36, 80, 280); arc(1.26, 95, 265, 1.1)
        for i in range(17): a = math.radians(96 + 168 * i / 16); L([(math.cos(a) * 1.10, math.sin(a) * 1.10), (math.cos(a) * 1.22, math.sin(a) * 1.22)], 1.5 if i % 2 else 2.2)
        L([(-.72, .30), (-.62, .20), (-.50, .17), (-.40, .20), (-.32, .27)], 2.6)                                        # a closed eye with lashes, and the brow over it
        for x, y in ((-.62, .19), (-.52, .16), (-.42, .18)): L([(x, y), (x - .05, y - .10)], 1.5)
        L([(-.80, .46), (-.64, .56), (-.48, .56), (-.30, .46)], 2.2); L([(-.18, -.07), (-.27, -.02), (-.28, .05)], 1.6); L([(-.24, -.33), (-.38, -.30), (-.50, -.24), (-.55, -.18)], 2.2); L([(-.75, -.62), (-.56, -.80), (-.34, -.86)], 1.4)
        c = at(-.68, -.18, k); D.ellipse([c[0] - 5 * k, c[1] - 5 * k, c[0] + 5 * k, c[1] + 5 * k], outline=255, width=int(1.3 * k)); D.ellipse([c[0] - 1.6 * k, c[1] - 1.6 * k, c[0] + 1.6 * k, c[1] + 1.6 * k], fill=255)
    q = draw("sliver", f); put("sliver", .9, GOLD, q > .36); put("sliver", 5.8, GOLD, (np.roll(q, (1, 1), (0, 1)) > .36) & (q <= .36))
    # petal: charred black, molten veins that run to a burning edge (v 0 = its tip)
    w, h, xx, yy, e = grid("petal"); u = np.abs(xx - 23.5) / 24; f1 = yy / h; v = .7 + (blobs(w, h, 10, 71) - .5) * 1.4; put("petal", v, (0x0B0709, 0x150D0F, 0x221416, 0x35201E, 0x4C2E26))
    edge = np.maximum(u, 1 - f1 * 1.15 - .02) + (blobs(w, h, 6, 72) - .5) * .22; vein = np.minimum(np.abs(np.sin((u * 3.2 + f1 * 5.5) * math.pi * .9 + blobs(w, h, 12, 73) * 2)), np.where(u < .06, 0, 1)); put("petal", 2.3 + 2.4 * (1 - vein / .22), FIRE, (vein < .22) & (blobs(w, h, 8, 74) > .28)); put("petal", (edge - .70) / .30 * 5 + .6, FIRE, edge > .70)
    w, h, xx, yy, e = grid("molten"); v = 3.6 + (blobs(w, h, 10, 81) - .5) * 5; put("molten", v, FIRE); s = np.abs(blobs(w, h, 14, 82) - .5) < .06; put("molten", .8, FIRE, s)
    w, h, xx, yy, e = grid("ray"); u = np.abs(xx - 15.5) / 16; f1 = 1 - yy / h; put("ray", 6.4 - 3.7 * f1 - 1.3 * u + (blobs(w, h, 8, 91) - .5) * 2, FIRE)
    # crystal: near black with a blue breath, bright hairlines where facets meet
    w, h, xx, yy, e = grid("crystal"); D_ = (0x0C0A16, 0x1A1730, 0x2C2A50, 0x474A7C, 0x7380B0, 0xB6C6E6, 0xFFE9A8); v = 1.7 + 1.9 * np.sin((xx * .8 + yy * 1.7) / 12 * math.pi) + (blobs(w, h, 8, 101) - .5) * 1.5; put("crystal", v, D_); put("crystal", 5, D_, ((xx * 2 + yy) % 31 == 0) | ((xx - yy * 2) % 37 == 0)); put("crystal", 6, D_, blobs(w, h, 3, 102) > .95)
    # the mask of the pale moon: closed lids, a small mouth, tear marks of gold
    w, h, xx, yy, e = grid("mask"); d = np.hypot(xx - 23.5, yy - 23.5); put("mask", 5.0 + (blobs(w, h, 12, 111) - .5) * 1.6 - np.maximum(0, d - 15) * .22, MOON); s = blobs(w, h, 12, 113); put("mask", 3.0, MOON, (s > .66) & (yy < 16)); put("mask", 3.1, MOON, (s > .66) & (yy > 34))
    def f(D, k):
        for s in (-1, 1):
            X = lambda x: (24 + s * x) * k
            D.line([(X(4.5), 21 * k), (X(7), 23.5 * k), (X(10.5), 24 * k), (X(14), 22 * k)], fill=255, width=int(2 * k), joint="curve")
            for x, y in ((7, 24), (10, 25), (13, 24)): D.line([(X(x), y * k), (X(x + .8), (y + 2.6) * k)], fill=255, width=int(1.1 * k))
            D.line([(X(4), 16 * k), (X(8), 13.5 * k), (X(14), 15.5 * k)], fill=255, width=int(1.5 * k), joint="curve")
        D.polygon([(19 * k, 35 * k), (22 * k, 33.6 * k), (24 * k, 34.4 * k), (26 * k, 33.6 * k), (29 * k, 35 * k), (24 * k, 38 * k)], fill=255); D.line([(22 * k, 30 * k), (24 * k, 31 * k), (26 * k, 30 * k)], fill=255, width=int(1.2 * k))
    q = draw("mask", f); put("mask", 1, (0x1C1A28, 0x2A2736, 0x4A4658), q > .4)
    def f(D, k): D.polygon([(24 * k, 5 * k), (27 * k, 10 * k), (24 * k, 14 * k), (21 * k, 10 * k)], fill=255); [D.line([((24 + s * 10) * k, 28 * k), ((24 + s * 9) * k, 38 * k)], fill=255, width=int(1.6 * k)) for s in (-1, 1)]
    q = draw("mask", f); put("mask", 4, GOLD, q > .4)
    # night sea: silver folds that run along v, twice the same 32 rows
    w, h, xx, yy, e = grid("sea"); y32 = yy % 32; n = np.vstack([blobs(64, 32, 16, 121)] * 2); ph = (y32 + 3.0 * np.sin(xx / 64 * math.tau) + 1.6 * np.sin(xx / 64 * math.tau * 2 + 1)) % 16; v = 1.2 + n * 1.5 + np.where(ph < 1.2, 4.6, np.where(ph < 2.4, 3.2, np.where(ph < 5, 1.7, 0))) + (ph > 13) * -.8; put("sea", v, (0x0A1024, 0x111C3A, 0x1D2F58, 0x35507E, 0x6585AC, 0xA9C2DA, 0xF0F8FF))
    # bands: the phases of the moon in ebony and silver between gold rails; hour ticks
    w, h, xx, yy, e = grid("band"); put("band", 1.5 + (blobs(w, h, 6, 131) - .5), EBONY); put("band", np.where((yy < 1) | (yy > 14), 2, np.where((yy == 1) | (yy == 14), 5.4, 3.8)), GOLD, (yy < 3) | (yy > 12))
    for i in range(8):
        cx, c = 6 + 12 * i, math.cos(math.tau * i / 8); d = np.hypot(xx - cx, yy - 7.5); X = (xx - cx) / 4.; wd = np.sqrt(np.maximum(0, 1 - ((yy - 7.5) / 4.) ** 2)); lit = X > c * wd if i <= 4 else -X > c * wd; put("band", 1, (0x3A3440, 0x4C4650), d < 4.1); put("band", 5, MOON, (d < 4.1) & lit); put("band", 4.5, GOLD, np.hypot(xx - cx - 6, yy - 7.5) < 1.1)
    w, h, xx, yy, e = grid("hour"); put("hour", beaten(w, h, 141, 3.5), GOLD); put("hour", 1, GOLD, (xx % 8 == 0) & (yy > 3) & (yy < 12) | (xx % 4 == 0) & (yy > 6) & (yy < 9)); put("hour", 5.8, GOLD, yy == 1); put("hour", 1, GOLD, (yy == 0) | (yy == 15) | (yy == 13)); put("hour", 5.4, GOLD, yy == 14)
    w, h, xx, yy, e = grid("goldrim"); put("goldrim", 4.4 - np.abs(yy - 7.5) * .32 + (blobs(w, h, 8, 145) - .5) * 1.4, GOLD); put("goldrim", 1.5, GOLD, (yy == 3) | (yy == 12)); put("goldrim", 6, GOLD, (yy > 5) & (yy < 9) & (xx % 6 < 3))
    w, h, xx, yy, e = grid("dusk"); v = yy / h * 6.3 + (blobs(w, h, 8, 151) - .5) * 1.1; put("dusk", v, (0x2A1650, 0x5E2470, 0xA83268, 0xE8543C, 0xFF8C2A, 0xFFC24E, 0xFFEDA6)); put("dusk", 1, (0xFFD9A0, 0xFFF0CC), (xx + yy) % 23 == 0)
    w, h, xx, yy, e = grid("wood"); put("wood", 2.4 + np.sin(xx * 1.3 + 4 * blobs(w, h, 16, 161)) * 1.1 + (blobs(w, h, 8, 162) - .5) * 1.8, (0x241C1C, 0x3E3130, 0x5E4C46, 0x82705F, 0xA8967E, 0xC9BBA2)); put("wood", 0, (0x1C1516, 0), np.hypot((xx - 19) / 2, (yy - 15) / 4) < 1)
    w, h, xx, yy, e = grid("shell"); a = np.arctan2(xx - 15.5, 33 - yy) * 9; r = np.hypot(xx - 15.5, 33 - yy); put("shell", 3 + np.cos(a * 2.2) * 1.5 + np.sin(r * .8) * .9, (0x6A3E40, 0x9A5E54, 0xC98C74, 0xE8BC9C, 0xF8E0C8, 0xFFF8EC))
    w, h, xx, yy, e = grid("bone"); put("bone", 4.6 + (blobs(w, h, 10, 171) - .5) * 2.2, MOON)
    w, h, xx, yy, e = grid("night"); put("night", 1.2 + blobs(w, h, 12, 181) * 2.2, (0x080A1E, 0x0E1230, 0x181E4A, 0x2A2C66)); g = np.random.RandomState(5); P[192:224, 224:256][g.rand(32, 32) > .972, :3] = H(0xFFF4D0)
    # the lock: a square plate, a star of rays, the keyhole
    w, h, xx, yy, e = grid("lock"); d = np.hypot(xx - 23.5, yy - 23.5); an = np.arctan2(yy - 23.5, xx - 23.5); put("lock", beaten(w, h, 191, 3.6), GOLD); put("lock", 1, GOLD, (e == 2) | (e == 0)); put("lock", 5.8, GOLD, (e == 1) | (e == 3)); put("lock", 1.2, EBONY, d < 17); put("lock", 5, GOLD, (d < 17) & (d > 15)); put("lock", 4.6, GOLD, (d < 15) & (d < 7 + 7 * np.abs(np.cos(an * 4)) ** 3)); put("lock", 0, EBONY, (np.hypot(xx - 23.5, yy - 20) < 4) | (np.abs(xx - 23.5) < 1.6 + (yy - 20) * .18) & (yy > 20) & (yy < 32))
    Image.fromarray(P).save(sys.argv[1] + "/magic_kit_eclipsea.png")
