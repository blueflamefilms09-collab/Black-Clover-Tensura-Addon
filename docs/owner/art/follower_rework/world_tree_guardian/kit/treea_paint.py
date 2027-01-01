"""Paints the sheet of the solid things in the World-Tree Guardian's first ten attacks (magic_kit_treea.png, 256 x 256, pixel art): bark, moss, leaves, gold year rings, river blue.
  python3 treea_paint.py <folder of the picture>"""
import math, os, sys
import numpy as np
from PIL import Image
AT = {"ring": (0, 0, 96, 96), "bark": (96, 0, 64, 64), "moss": (160, 0, 48, 48), "leafs": (208, 0, 48, 48), "wood": (96, 64, 64, 32), "barkm": (160, 48, 48, 48), "sod": (208, 48, 48, 48),
      "dirt": (0, 96, 48, 32), "stone": (48, 96, 48, 32), "shag": (96, 96, 48, 48), "fern": (144, 96, 32, 48), "sprig": (176, 96, 48, 48), "reed": (224, 96, 32, 64),
      "cap": (0, 128, 24, 24), "gill": (24, 128, 24, 24), "gold": (48, 128, 48, 16), "apple": (0, 152, 24, 24), "bloss": (24, 152, 24, 24), "leaf": (48, 144, 24, 32), "splint": (72, 144, 24, 32),
      "fish": (96, 144, 64, 32), "fin": (160, 144, 32, 32), "end": (192, 160, 32, 32), "nest": (224, 160, 32, 24), "rope": (0, 176, 16, 32), "river": (16, 176, 64, 16), "rim": (80, 176, 112, 24), "dew": (16, 192, 16, 16), "blade": (32, 192, 16, 32)}
if __name__ == "__main__":
    P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp, mask=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = 255 if mask is None else np.where(mask, 255, 0)
    def blobs(w, h, size, seed):
        """soft noise 0..1 that repeats"""
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    def plates(w, h, pw, ph, seed):
        """long plates of bark with dark crooked cracks between them, lit on their left: 0..1 how deep, and a tone of its own for each"""
        g = np.random.RandomState(seed); C, R_ = max(1, round(w / pw)), max(1, round(h / ph)); pts = [((c + .2 + .6 * g.rand()) * w / C, (r + (c % 2) * .5 + .3 * g.rand()) * h / R_ % h, g.rand()) for c in range(C) for r in range(R_)]; yy, xx = np.mgrid[0:h, 0:w]; wob = xx + 1.6 * np.sin(yy * .35 + 3 * blobs(w, h, 16, seed + 1)); D = []
        for px, py, _ in pts:
            dx = (wob - px + w / 2) % w - w / 2; dy = (yy - py + h / 2) % h - h / 2; D.append(np.hypot(dx / pw, dy / ph))
        D = np.array(D); o = np.argsort(D, 0); a, b = np.take_along_axis(D, o, 0)[:2]; k = o[0]; side = ((wob - np.array([p[0] for p in pts])[k] + w / 2) % w - w / 2) / pw
        return b - a, np.array([p[2] for p in pts])[k], side
    BARK = (0x23150C, 0x38230F + 0x000400, 0x4E3219, 0x674524, 0x815A30, 0x9C7342, 0xB98F58)
    e, tone, side = plates(64, 64, 7, 32, 3); n = 2.6 + tone * 1.6 - side * 1.8 + (blobs(64, 64, 8, 5) - .5) * 2; n = np.where(e < .16, .2, np.where(e < .3, n - 1.2, n)); put("bark", n, BARK)
    e, tone, side = plates(48, 48, 8, 24, 8); n = 2.4 + tone * 1.5 - side * 1.8 + (blobs(48, 48, 8, 9) - .5) * 2; n = np.where(e < .16, .2, n); put("barkm", n, BARK)
    MOSS = (0x1E3310, 0x2F4C16, 0x46681E, 0x618726, 0x83A834, 0xAACB4E); LEAF = (0x12300F, 0x1D4A16, 0x2F6B1E, 0x4A8F28, 0x70B438, 0xA6DA58)
    x, y, w, h = AT["barkm"]; b = blobs(48, 48, 24, 12); r = np.array([H(c) for c in MOSS]); mm = b > .5; q = np.clip(np.round(1 + (b - .5) * 7 + (blobs(48, 48, 4, 13) - .5) * 3).astype(int), 0, 5); P[y:y + h, x:x + w, :3][mm] = r[q][mm]
    g = np.random.RandomState(4); n = np.zeros((48, 48)) + 1.2
    for _ in range(330):                                     # tufts that hang down: light at the top, dark under the tip
        a, b_, l = g.randint(48), g.randint(48), g.randint(4, 9); t = g.rand() * 1.4
        for i in range(l): n[(a + i) % 48, b_] = 4.4 - 3.4 * i / l + t - .7
    put("moss", n, MOSS)
    def leaves(w, h, many, seed, size, base):
        """leaf over leaf, each with a light half, a dark half and a shadow"""
        g = np.random.RandomState(seed); n = np.zeros((h, w)) + base; yy, xx = np.mgrid[0:h, 0:w]
        for i in range(many):
            cx, cy, a = g.rand() * w, g.rand() * h, .5 + g.rand() * 2.1; s = size * (.75 + .5 * g.rand()); dx = (xx - cx + w / 2) % w - w / 2; dy = (yy - cy + h / 2) % h - h / 2; u = dx * math.cos(a) + dy * math.sin(a); v = -dx * math.sin(a) + dy * math.cos(a); k = i / many
            m = (np.abs(v) < s * .55 * np.clip(1 - (u / s) ** 2, 0, 1)) & (np.abs(u) < s); sh = np.roll(np.roll(m, 1, 0), 1, 1) & ~m; n[sh] = np.minimum(n[sh], .4); n[m] = np.where(v[m] < -.5, 3.6, np.where(v[m] < .5, 4.4, 2.4)) + (g.rand() - .5) * 1.4 - (1 - k) * 1.4
        return n
    put("leafs", leaves(48, 48, 120, 6, 5.0, .6), LEAF)
    n = 2.5 + (blobs(64, 32, 16, 31) - .5) * 1.4; g = np.random.RandomState(2)
    for c in range(64): n[:, c] += (g.rand() - .5) * 1.3
    n[:, ::16] = 0; put("wood", n, (0x5C3D1C, 0x86602F, 0xAA8244, 0xC9A05C, 0xE0BF7E, 0xF2DDA6))
    # the slice: heartwood, year rings of unequal width with gold in every third, drying cracks, bark round it
    yy, xx = np.mgrid[0:96, 0:96]; dx, dy = xx - 47.5, yy - 47.5; a = np.arctan2(dy, dx); d = np.hypot(dx, dy) * (1 + .018 * np.sin(3 * a + 1) + .012 * np.sin(7 * a)); edges = [0, 3, 6, 10, 13, 17, 20, 25, 28, 32, 35, 39, 42, 46, 60]; k = np.digitize(d, edges) - 1
    RING = (0x4A2C12, 0x6E4520, 0x92622E, 0xB5823F, 0xD6A656, 0xFFD35E, 0xFFF0A8); tone = np.array([5.6, 2.6, 5, 3.2, 2.4, 5, 3.4, 2.4, 5, 3.0, 2.2, 5, 2.6, .8, 0.])[k]; n = tone + (blobs(96, 96, 8, 41) - .5) * 1.1; inner = d - np.array(edges)[k]; n[(inner < 1) & (tone < 4)] = .7
    for c, r0, r1 in ((.7, 14, 46), (2.6, 24, 46), (4.4, 8, 40)): n[(np.abs(((a - c + math.pi) % math.tau) - math.pi) * d < .4 + d * .016) & (d > r0) & (d < r1)] = 0
    put("ring", n, RING); yy, xx = np.mgrid[0:32, 0:32]; d = np.hypot(xx - 15.5, yy - 15.5); put("end", np.where(d > 13.4, 0, np.where(d.astype(int) % 4 == 0, 5, np.where(d.astype(int) % 4 == 2, 2, 3.2))) + (blobs(32, 32, 4, 42) - .5) * .8, RING)
    n = leaves(48, 48, 0, 1, 3, 2.) + (blobs(48, 48, 8, 14) - .5) * 2.4; g = np.random.RandomState(15)
    for _ in range(170): a_, b_ = g.randint(48), g.randint(48); n[a_, b_] += 1.8; n[(a_ + 1) % 48, b_] += .9; n[(a_ + 2) % 48, b_] -= 1
    put("sod", n, (0x24440F, 0x356018, 0x4B8022, 0x66A02E, 0x8AC244, 0xB4E068)); n = 2.2 + (blobs(48, 32, 8, 16) - .5) * 3.6; put("dirt", n, (0x2C1B10, 0x432B19, 0x5C3E24, 0x785333, 0x946B45, 0xB08A60)); g = np.random.RandomState(17); x, y, *_ = AT["dirt"]
    for _ in range(16): a_, b_ = g.randint(2, 30), g.randint(2, 45); P[y + a_:y + a_ + 2, x + b_:x + b_ + 2, :3] = H(0xA89A84); P[y + a_ + 1, x + b_:x + b_ + 2, :3] = H(0x6E6252)
    put("stone", 2.5 + (blobs(48, 32, 16, 18) - .5) * 3.4, (0x39424A, 0x525E66, 0x6E7C82, 0x8E9CA0, 0xAFBCBC, 0xD2DCD8))
    # cut-outs
    g = np.random.RandomState(20); n = np.zeros((48, 48)); m = np.zeros((48, 48), bool)
    for c in range(48):
        l = int(26 + 20 * (.5 + .5 * math.sin(c * .9) * math.cos(c * .37)) * (.55 + .45 * g.rand())); t = g.rand() * 1.8; m[:l, c] = True; n[:l, c] = 3.4 + t - 3.2 * np.linspace(0, 1, l) ** 1.5; n[max(0, l - 3):l, c] += 1.6
    for _ in range(90): a_, b_ = g.randint(0, 34), g.randint(48); n[a_:a_ + 4, b_] += 1.3
    put("shag", n, MOSS, m)
    n = np.zeros((48, 32)); m = np.zeros((48, 32), bool)          # a fern frond, its foot below
    for i in range(48):
        v = (47 - i) / 47; hw = 14.5 * math.sin(math.pi * min(1, v * .92 + .1)) ** .8 * (1 - .35 * v)
        for j in range(32):
            dx = j - 15.5; s = abs(dx)
            if s < 1: m[i, j] = True; n[i, j] = 1
            elif s < hw and (i + int(s * .55)) % 4 < 3 - (s > hw * .6): m[i, j] = True; n[i, j] = 2.4 + (1 if dx < 0 else 0) + ((i + int(s * .55)) % 4 == 0) * 1.2 + s / hw
    put("fern", n, LEAF, m)
    n = np.zeros((48, 48)); m = np.zeros((48, 48), bool); yy, xx = np.mgrid[0:48, 0:48]; g = np.random.RandomState(23)          # a leafy twig, its foot below
    def put_leaf(n, m, cx, cy, a, s, t, fat=.5): u = (xx - cx) * math.cos(a) + (yy - cy) * math.sin(a); v = -(xx - cx) * math.sin(a) + (yy - cy) * math.cos(a); u = u / s; q = (u > 0) & (u < 1) & (np.abs(v) < s * fat * np.sin(np.clip(u, 0, 1) ** .8 * math.pi)); m |= q; n[q] = np.where(np.abs(v[q]) < .6, 4.6, np.where(v[q] < 0, 3.6, 2.4)) + t; n[q & (np.abs(v) > s * fat * np.sin(np.clip(u, 0, 1) ** .8 * math.pi) - 1.)] -= 1.2
    m[14:48, 23:25] = True; n[14:48, 23:25] = 0
    for i in range(15): v = i / 14; put_leaf(n, m, 24, 44 - 34 * v, -math.pi / 2 + (1 if i % 2 else -1) * (1.25 - .9 * v), 17 - 4 * v, (g.rand() - .5) * 1.2)
    put("sprig", n, LEAF, m); n = np.zeros((32, 24)); m = np.zeros((32, 24), bool); yy, xx = np.mgrid[0:32, 0:24]; put_leaf(n, m, 12, 31, -math.pi / 2, 31, .3, .36); put("leaf", n, LEAF, m)
    n = np.zeros((64, 32)); m = np.zeros((64, 32), bool); g = np.random.RandomState(25)      # reeds and grass that bend, foot below
    for i in range(11):
        x0, l, bend = 6 + 20 * g.rand(), 34 + 28 * g.rand(), (g.rand() - .5) * 22; t = g.rand() * 1.6
        for j in range(int(l)): v = j / l; x1 = x0 + bend * v * v; hw = 1.7 * (1 - v) + .5; a_, b_ = int(round(x1 - hw)), int(round(x1 + hw)); a_, b_ = max(0, a_), min(32, b_); m[63 - j, a_:b_] = True; n[63 - j, a_:b_] = 1.2 + 2.6 * v + t; n[63 - j, a_:a_ + 1] += .9
    put("reed", n, LEAF, m)
    n = 2.4 + (blobs(24, 24, 8, 26) - .5) * 1.4; put("cap", n, (0x6E1410, 0x9A2014, 0xC43420, 0xDE5030, 0xF27A4A)); x, y, *_ = AT["cap"]
    for a_, b_, s in ((3, 4, 3), (4, 15, 4), (12, 9, 3), (13, 19, 3), (19, 3, 3), (19, 13, 2)): P[y + a_:y + a_ + s, x + b_:x + b_ + s, :3] = H(0xFFF0D8); P[y + a_ + s - 1, x + b_:x + b_ + s, :3] = H(0xD8B898)
    n = 2.6 + (np.mgrid[0:24, 0:24][1] % 3 == 0) * -1.4; put("gill", n, (0x9A7C5C, 0xC0A07A, 0xE0C8A0, 0xF6E6C8))
    AU = (0x7A4C10, 0xA8721C, 0xD49E30, 0xF6C848, 0xFFE684, 0xFFF9D0); n = 2.8 + (blobs(48, 16, 8, 27) - .5) * 2.2; n[0] = n[1] = 5; n[14] = 1; n[15] = 0; put("gold", n, AU)
    yy, xx = np.mgrid[0:24, 0:24]; put("apple", 4.9 - np.hypot(xx - 8, yy - 7) / 4.4 + (blobs(24, 24, 4, 28) - .5), AU)
    a = np.arctan2(yy - 11.5, xx - 11.5); d = np.hypot(yy - 11.5, xx - 11.5); lim = 6.5 + 5 * np.abs(np.cos(a * 2.5)); put("bloss", np.where(d < 2.6, 0, np.where(d < 5, 2, 3.2 + (d > lim - 1.8) * 1.2)), (0xF2B62C, 0xE07090, 0xF29CB4, 0xFFD2DE, 0xFFF4F6), d < lim)
    n = 3 + (blobs(24, 32, 4, 29) - .5) * 1.6; g = np.random.RandomState(30)
    for c in range(24): n[:, c] += (g.rand() - .5) * 2.6
    put("splint", n, (0x8A5422, 0xB87A34, 0xDCA452, 0xF4CC7C, 0xFFE8AE))
    yy, xx = np.mgrid[0:32, 0:64]; n = 4.4 - yy / 32 * 0 + np.where(yy < 11, -2.8 + yy / 8, 0) - (((xx + (yy // 3 % 2) * 2) % 4 == 0) | (yy % 3 == 0)) * .9 + (blobs(64, 32, 8, 33) - .5); n[:, 52:] = np.where(yy[:, 52:] < 11, 2, 3.6); n[:, 51] = 1; put("fish", n, (0x1E3A50, 0x355C78, 0x5E8AA4, 0x92B8CA, 0xC6E0E8, 0xF4FEFF)); x, y, *_ = AT["fish"]
    P[y + 11:y + 16, x + 55:x + 60, :3] = H(0xFFE070); P[y + 12:y + 15, x + 56:x + 59, :3] = H(0x101820); P[y + 12, x + 56, :3] = 255
    yy, xx = np.mgrid[0:32, 0:32]; lim = 15.5 * (1 - yy / 31 * .82) - 3 * np.abs(np.sin(xx * .7)) * (yy < 10); put("fin", 3.4 - (np.abs(xx - 15.5) / (17 - yy * .4) * 5).astype(int) % 2 * 1.6, (0x2C5874, 0x4C84A2, 0x86B8CC, 0xC2E4EC, 0xF4FEFF), np.abs(xx - 15.5) < lim)
    g = np.random.RandomState(35); n = np.zeros((24, 32))
    for _ in range(80): a_, b_, l, s = g.randint(24), g.randint(32), g.randint(6, 14), g.randint(-1, 2); t = 1.5 + 3 * g.rand(); [n.__setitem__(((a_ + int(i * s * .4)) % 24, (b_ + i) % 32), t) for i in range(l)]
    put("nest", n, (0x2A1C10, 0x4C341C, 0x74542C, 0x9C7844, 0xC4A066)); yy, xx = np.mgrid[0:32, 0:16]; put("rope", np.array([1, 3, 4, 3, 2, 0])[(xx + yy) % 6], (0x5A4020, 0x7E5E30, 0xA48248, 0xC8A868, 0xE6CC92))
    yy, xx = np.mgrid[0:16, 0:64]; n = 3 + 1.6 * np.sin(yy * 1.1 + 1.6 * np.sin(xx * math.tau / 32)) + (blobs(64, 16, 8, 36) - .5) * 1.6; n[0] = n[15] = 1; put("river", n, (0x0F4C8C, 0x1A74BE, 0x2EA2E0, 0x5ECDF4, 0xA6EEFF, 0xF2FFFF))
    e, tone, side = plates(112, 24, 8, 20, 37); n = 2.6 + tone * 1.8 - side * 1.6; n = np.where(e < .18, .2, n); n[:2] += 1.4; n[22:] -= 1; put("rim", n, BARK)
    yy, xx = np.mgrid[0:16, 0:16]; put("dew", 4.6 - np.hypot(xx - 5, yy - 5) / 3, (0x1E78B4, 0x3CA8DC, 0x7CD8F4, 0xC8F6FF, 0xFFFFFF)); yy, xx = np.mgrid[0:32, 0:16]; put("blade", 4.2 - yy / 10 + (xx < 7) * .8, LEAF, np.abs(xx - 7.5) < 1 + yy / 32 * 5.5)
    Image.fromarray(P).save(os.path.join(sys.argv[1], "magic_kit_treea.png"))
