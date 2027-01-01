"""Paints magic_kit_treeb.png (256x256), the sheet of the solid things of the World-Tree Guardian's second eleven attacks: pixel pictures in a few flat tones each. The alpha of a firm pixel (0.7 to 1) says when it goes as the thing crumbles.
  python3 treeb_paint.py <out.png>"""
import math, sys
import numpy as np
from PIL import Image
# name: x, y, w, h (v 0 = top)
AT = {"bark": (0, 0, 64, 64), "birch": (64, 0, 32, 64), "wood": (96, 0, 32, 64), "bowl": (128, 0, 64, 64), "leaves": (192, 0, 64, 64),
      "willow": (0, 64, 32, 64), "thorn": (32, 64, 16, 64), "pale": (48, 64, 16, 64), "frost": (64, 64, 64, 32), "ice": (64, 96, 32, 32), "rings": (96, 96, 32, 32), "dense": (128, 64, 32, 32), "moss": (160, 64, 32, 32), "stone": (128, 96, 32, 32), "marble": (160, 96, 32, 32), "idol": (192, 64, 32, 32), "seed": (224, 64, 32, 32), "sod": (192, 96, 32, 32), "dirt": (224, 96, 32, 32),
      "fern": (0, 128, 32, 32), "creep": (32, 128, 32, 32), "flower": (64, 128, 32, 32), "daisy": (96, 128, 32, 32), "grass": (128, 128, 32, 32), "reed": (160, 128, 32, 32), "rust": (192, 128, 32, 32), "plank": (224, 128, 32, 32),
      "shield": (0, 160, 32, 32), "cap": (32, 160, 16, 16), "stalk": (48, 160, 16, 16), "gold": (32, 176, 16, 16), "eye": (48, 176, 16, 16), "nest": (64, 160, 32, 32), "hide": (96, 160, 64, 32), "dark": (160, 160, 16, 16), "egg": (176, 160, 16, 16), "sap": (160, 176, 16, 16), "velvet": (176, 176, 16, 16), "crystal": (192, 160, 16, 32), "sail": (208, 160, 48, 32),
      "tap": (0, 192, 64, 64), "light": (64, 192, 32, 64), "face": (96, 192, 32, 32), "bluebell": (96, 224, 32, 32), "yew": (128, 192, 64, 32), "needle": (128, 224, 32, 32), "ivy": (160, 224, 32, 32)}
C = lambda h: np.array([h >> 16 & 255, h >> 8 & 255, h & 255], float)
def ramp(k, *cols):
    k = np.clip(k, 0, .9999) * len(cols); return np.stack([C(c) for c in cols])[k.astype(int)]
DARK, BARK, WOOD, PALE = 0x3B2519, 0x5C3D26, 0x7E5833, 0xA67A45
def main(out):
    img = np.zeros((256, 256, 4)); rng = np.random.default_rng(11)
    def cell(n): x, y, w, h = AT[n]; v, u = np.mgrid[0:h, 0:w]; return (u + .5) / w, (v + .5) / h, u, v
    def put(n, rgb, keep=None):
        x, y, w, h = AT[n]; g = np.kron(rng.random((h // 2, w // 2)), np.ones((2, 2))) * .6 + rng.random((h, w)) * .4; a = 1 - .30 * g; rgb = np.clip(rgb / (.35 + .65 * a)[..., None], 0, 255); s = (slice(y, y + h), slice(x, x + w))
        img[s][..., :3] = rgb; img[s][..., 3] = 255 * (a if keep is None else np.where(keep, a, 0))
    speck = lambda shape, k: rng.random(shape) * k - k / 2
    def bark(n, cols, cracks, moss=0., seed=1, twist=0., scale=1.):
        """long ridges with dark cracks between them that wander and join"""
        u, v, U, V = cell(n); w, h = AT[n][2:]; r = np.random.default_rng(seed); c = np.zeros(u.shape); line = np.zeros(u.shape, bool)
        for k in range(cracks):
            x0 = (k + .5) * w / cracks; way = x0 + 1.6 * np.sin(V * .13 + k * 2.1) + 1.1 * np.sin(V * .31 + k) + twist * V; d = np.abs((U - way + w / 2) % w - w / 2); gap = np.sin(V * .19 + k * 1.7) > -.72; line |= (d < .8) & gap; c += np.where(d < 2.2, -.13, 0)
        for y in r.integers(0, h, cracks * 2): x = r.integers(0, w); line[y % h, [(x + i) % w for i in range(r.integers(2, 5))]] = True
        c += .56 + .16 * np.sin(U * .9 + 2 * np.sin(V * .12)) + speck(u.shape, .30); col = ramp(c, *cols); up = np.roll(line, 1, 1) & ~line; col[up] = ramp(np.full(up.sum(), .97), *cols); col[line] = C(cols[0]) * .55
        if moss:
            q = np.sin(U * .22 + seed) + np.sin(V * .17 + 1.3 * seed) + .8 * np.sin(U * .41 - V * .23) + speck(u.shape, 1.5); m = q > 2.2 - 2.4 * moss; col[m] = ramp(.5 + .3 * np.sin(U * 1.3 + V)[m] + speck(m.sum(), .5), 0x3F5A1E, 0x587A26, 0x7A9C34, 0x9DBB48)
        put(n, col)
    bark("bark", (DARK, BARK, WOOD, 0x8F6840), 9, .32, 2); bark("tap", (0x3E2618, 0x65432A, 0x8B6138, 0xB4854B), 7, .10, 5, .5); bark("yew", (0x3A2018, 0x6A3A28, 0x8D5236, 0xB07148), 9, .12, 3); bark("hide", (0x4A3020, 0x74502E, 0x98703F, 0xC0955A), 9, .16, 7)
    # birch: white with black eyes and lips
    u, v, U, V = cell("birch"); c = ramp(.62 + .22 * np.sin(u * 6.28) + speck(u.shape, .3), 0xB4B0A2, 0xD2CFC0, 0xE9E6DA, 0xF7F5EC)
    for y in range(3, 64, 5): x = int(rng.integers(0, 28)); l = int(rng.integers(3, 11)); c[y, x:x + l] = C(0x3A332E); c[min(63, y + 1), x + 1:x + max(2, l - 2)] = C(0x6D655A)
    for x, y in ((8, 14), (22, 34), (10, 53)): e = ((U - x) / 4.) ** 2 + ((V - y) / 2.6) ** 2; c[e < 1.5] = C(0x6D655A); c[e < .9] = C(0x2B2522); c[e < .15] = C(0x8C8474)
    put("birch", c)
    # inner wood: long bright grain
    u, v, U, V = cell("wood"); c = ramp(.52 + .30 * np.sin(U * 1.15 + 1.4 * np.sin(V * .09)) + speck(u.shape, .22), 0x9C6B35, 0xBE8A48, 0xDBAC62, 0xF0CC86); c[(np.abs(((U + 2 * np.sin(V * .1)) % 11) - 5) < .6)] = C(0x8A5A2C); put("wood", c)
    # the great leaf, stem at the bottom, veins raised and light
    u, v, U, V = cell("bowl"); x = np.abs(u - .5) * 2; y = 1 - v; vein = np.abs(((y - x * .42) * 9) % 1 - .5) > .41; c = ramp(.45 + .32 * (1 - x) + .12 * np.sin(y * 20) + speck(u.shape, .22), 0x1F6A3A, 0x2F8A42, 0x4BA84C, 0x7CC65A); c[vein & (x > .05)] = C(0xB6E37C); c[x < .055] = C(0xDDF2A0); c[x > .95] = C(0x9BD763); put("bowl", c)
    # cut-out leaves
    def leaves(n, count, cols, L, W, edge=True, fall=False, seed=0):
        u, v, U, V = cell(n); w, h = AT[n][2:]; r = np.random.default_rng(seed + 3); col = np.zeros((h, w, 3)); on = np.zeros((h, w), bool)
        for k in range(count):
            f = k / count; rad = (1 - f) ** .6 * .5; a = r.random() * math.tau; cx, cy = (.5 + rad * math.cos(a) * .82) * w, (.5 + rad * math.sin(a) * .82) * h; g = a + r.normal() * .5 if not fall else math.pi / 2 + r.normal() * .3
            dx, dy = U + .5 - cx, V + .5 - cy; p, q = dx * math.cos(g) + dy * math.sin(g), -dx * math.sin(g) + dy * math.cos(g); inside = np.abs(p) / L + (np.abs(q) / W) ** 1.4 < 1; tone = r.integers(0, len(cols) - 1); col[inside] = C(cols[tone]); col[inside & (q < -.2)] = C(cols[tone + 1]); rim = inside & (np.abs(p) / L + (np.abs(q) / W) ** 1.4 > .72) & (q > 0); col[rim] = C(cols[max(0, tone - 1)]) * .8; on |= inside
        put(n, col, on)
    leaves("leaves", 95, (0x2C5A22, 0x3F7A2A, 0x5B9A34, 0x86B944, 0xBAD55E), 7.5, 3.6, seed=1); leaves("ivy", 34, (0x27561F, 0x3C7A2C, 0x64A03A, 0x9CC850), 6.2, 3.8, seed=5)
    u, v, U, V = cell("dense"); c = np.zeros((32, 32, 3)) + C(0x234C1B); r = np.random.default_rng(8)
    for k in range(80):
        cx, cy, g, tone = r.random() * 32, r.random() * 32, r.random() * 6.28, r.integers(0, 4); dx, dy = (U + .5 - cx + 16) % 32 - 16, (V + .5 - cy + 16) % 32 - 16; p, q = dx * math.cos(g) + dy * math.sin(g), -dx * math.sin(g) + dy * math.cos(g); f = np.abs(p) / 4.6 + (np.abs(q) / 2.4) ** 1.4 < 1; cols = (0x326422, 0x47802B, 0x669F38, 0x8FBE49, 0xB7D65F); c[f] = C(cols[tone]); c[f & (q < 0)] = C(cols[tone + 1])
    put("dense", c)
    u, v, U, V = cell("light"); c = np.zeros((64, 32, 3)) + C(0x5D8A2A)
    for k in range(130):
        cx, cy, tone = r.random() * 32, r.random() * 64, r.integers(0, 3); d = ((U + .5 - cx + 16) % 32 - 16) ** 2 / 5 + ((V + .5 - cy + 32) % 64 - 32) ** 2 / 9; cols = (0x7FAE3A, 0xA6C94A, 0xCBE06A, 0xE9EE93); c[d < 1] = C(cols[tone]); c[(d < .5)] = C(cols[tone + 1])
    put("light", c)
    # willow: hanging strands of narrow leaves, ends ragged
    u, v, U, V = cell("willow"); on = np.zeros(u.shape, bool); c = np.zeros((64, 32, 3))
    for k in range(9):
        x0 = 1.5 + k * 3.6; end = 38 + r.random() * 26; way = x0 + 1. * np.sin(V * .12 + k); core = (np.abs(U - way) < .7) & (V < end); leaf = (np.abs(U - way) < 1.0 + 1.5 * (((V + k * 3) % 5) < 3)) & (V < end) & ((U > way) ^ ((V // 5) % 2 == 0) | (np.abs(U - way) < 1)); on |= core | leaf; tone = ramp(np.full(u.shape, .2) + .7 * v + speck(u.shape, .4), 0x3B6A28, 0x5E8C34, 0x8BB148, 0xB9D068); c[leaf] = tone[leaf]; c[core] = C(0x7A8C3C)
    on |= V < 4; c[(V < 4) & (c.sum(2) == 0)] = C(0x4A7A2E); put("willow", c, on)
    # thorn: v 0 = point, red-brown to dark
    u, v, U, V = cell("thorn"); c = ramp(.92 - .85 * v + .18 * np.sin(u * 6.28) + speck(u.shape, .16), 0x4A1C16, 0x7A2A1E, 0xA8402A, 0xD0663A, 0xF0A868); put("thorn", c)
    u, v, U, V = cell("pale"); c = ramp(.62 + .2 * np.sin(u * 6.28) + speck(u.shape, .4), 0x9FB3C6, 0xC3D4E2, 0xE2EDF5, 0xFFFFFF); c[(V % 9 == 4) & (U % 7 < 4)] = C(0x7D93AA); put("pale", c)
    # frosted year-ring wood seen from above, u runs round, v = inner to outer edge; ice in the grain
    u, v, U, V = cell("frost"); g = V + .9 * np.sin(U * .20); c = ramp(.45 + .35 * np.sin(g * 1.25) + speck(u.shape, .25), 0x6E5238, 0x9A7B58, 0xC3A67E, 0xE4D2B4); f = (g % 8 < 2.2); c[f] = C(0x9FE6FA); c[(g % 8 < 1.1)] = C(0xE6FBFF); s = speck(u.shape, 1) > .30; c[s] = C(0xF4FAFF); c[(V < 2) | (V > 29)] = C(0xF4FAFF); put("frost", c)
    u, v, U, V = cell("ice"); k = np.sin(U * .35 + V * .22) + np.sin(U * .12 - V * .41); c = ramp(.5 + .24 * k + speck(u.shape, .1), 0x5DB4DC, 0x86D0EC, 0xB2E7F8, 0xE4FAFF); c[np.abs(k) < .06] = C(0xFFFFFF); put("ice", c)
    # year rings: gold and brown, a crack
    u, v, U, V = cell("rings"); x, y = u * 2 - 1, v * 2 - 1; d = np.hypot(x * 1.0, y) + .05 * np.sin(np.arctan2(y, x) * 3); c = ramp(.5 + .5 * np.sin(d * 24) + speck(u.shape, .2), 0x9A6A30, 0xC08B40, 0xE0AF56, 0xF6D582); c[d > .90] = C(BARK); c[(np.abs(y - .3 * x) < .05) & (x > 0)] = C(0x5A3A1C); put("rings", c)
    u, v, U, V = cell("moss"); n = np.sin(U * .5) * np.sin(V * .45) + .6 * np.sin(U * .9 + V * .7); c = ramp(.5 + .28 * n + speck(u.shape, .4), 0x3C5C1E, 0x557A26, 0x769C32, 0x9CBD46); d = speck(u.shape, 1) > .47; c[d] = C(0xD6E57A); put("moss", c)
    def rock(n, *cols):
        u, v, U, V = cell(n); k = sum(np.sin((u * a + v * b + p) * 6.28) for a, b, p in ((1, 2, .1), (3, 1, .4), (2, -3, .7), (4, 3, .2))) / 4; c = ramp(.5 + .5 * k + speck(u.shape, .22), *cols); e = np.abs(np.sin((u * 2 + .3 * np.sin(v * 6.28)) * 6.28) * 1 + v * 2 - 1) < .07; c[e] = C(cols[0]) * .7; return c
    put("stone", rock("stone", 0x5C6266, 0x767D80, 0x949A98, 0xB2B7AF)); u, v, U, V = cell("marble"); c = ramp(.66 + .3 * np.sin(u * 6.28 * 4) + speck(u.shape, .2), 0x9A917E, 0xBDB49E, 0xD9D1BB, 0xEFE9D8); c[np.abs(np.sin(u * 9 + v * 13)) < .06] = C(0x857B68); put("marble", c)
    # the stone idol: brow, round eyes, long nose, grin
    u, v, U, V = cell("idol"); c = rock("idol", 0x4E5A5E, 0x66747A, 0x82918F, 0xA0AEA6); X = np.abs(U - 15.5); ink = lambda m, h=0x1E2A30: c.__setitem__(m, C(h))
    ink((V > 6) & (V < 9) & (X < 13)); e = np.hypot(X - 7.5, V - 13); ink(e < 4.6, 0xB4C2B4); ink(e < 3.6); ink(e < 2.0, 0x7FE9E4); ink((X < 2.6) & (V > 8) & (V < 21), 0xAEBCB2); ink((X > 1.8) & (X < 2.8) & (V > 10) & (V < 21)); ink((V > 22) & (V < 29) & (X < 11)); ink((V > 23) & (V < 28) & (X < 10) & (U % 4 != 0), 0xD5DCC8); ink(((V == 2) | (V == 4)) & (U % 6 < 3)); put("idol", c)
    u, v, U, V = cell("seed"); w = np.sin(U * .75 + 1.8 * np.sin(V * .28)) + .4 * np.sin(V * .5 + U * .2); c = ramp(.42 + .30 * w + speck(u.shape, .25), 0x2A1A1C, 0x47302A, 0x6A4A38, 0x93704E); put("seed", c)
    u, v, U, V = cell("sod"); c = ramp(.5 + speck(u.shape, .9), 0x5B3D24, 0x74502F, 0x8C643C, 0xA47C4E); top = V < 9 + 2.6 * np.sin(U * .8) + 2 * np.sin(U * 1.9); c[top] = ramp(.5 + speck(int(top.sum()), .9), 0x3F7A2A, 0x57963A, 0x76B54A, 0x97CE5E); put("sod", c); s2 = c.copy()
    u, v, U, V = cell("dirt"); put("dirt", ramp(.5 + .2 * np.sin(U * .5) * np.sin(V * .6) + speck(u.shape, .8), 0x4A3220, 0x65452B, 0x805A38, 0x9C7449))
    # plants, foot at the bottom
    def plant(n, f): u, v, U, V = cell(n); c = np.zeros((32, 32, 3)); on = np.zeros((32, 32), bool); f(c, on, U + .5, 32 - V - .5); put(n, c, on)
    def dab(c, on, m, h): c[m] = C(h); on |= m
    def fern(c, on, X, Y):
        for s in range(7): y0 = 2 + s * 4; l = 14 * (1 - s / 7.5); d = np.abs(X - 16); m = (np.abs(Y - y0 - d * .55) < 1.9 * (1 - d / (l + 2))) & (d < l); dab(c, on, m, (0x3C7A2E, 0x57983A)[s % 2]); dab(c, on, m & (Y - y0 - d * .55 > .4), 0x8FC552)
        dab(c, on, (np.abs(X - 16) < .9) & (Y < 30), 0xB5D968)
    plant("fern", fern)
    def creep(c, on, X, Y):      # a stem with hooked leaves like claws
        dab(c, on, np.abs(X - 16 - 1.5 * np.sin(Y * .4)) < 1.8, 0x55603C); dab(c, on, np.abs(X - 15.4 - 1.5 * np.sin(Y * .4)) < .8, 0x8D9A62)
        for k in range(4):
            y0 = 4 + k * 8; s = 1 if k % 2 else -1; d = (X - 16) * s; m = (d > 0) & (d < 13) & (np.abs(Y - y0 - 5 * np.sin(d * .23)) < 3.4 * (1 - d / 13.5) + .2); dab(c, on, m, 0x5F7048); dab(c, on, m & (Y - y0 - 5 * np.sin(d * .23) > .5), 0x94A66E); dab(c, on, m & (d > 10), 0xC8B35A)
    plant("creep", creep)
    def bloom(petal, lit, heart, n, r0, tall):
        def f(c, on, X, Y):
            for x0, h, k in ((16, tall, 1.), (7, tall * .66, .72), (25, tall * .74, .78)):
                dab(c, on, (np.abs(X - x0 - (16 - x0) * .25 * (1 - Y / h)) < .9) & (Y < h), 0x4E8E36); dab(c, on, (np.abs(Y - h * .4 - np.abs(X - x0) * .6) < 1.2) & (np.abs(X - x0) < 4), 0x6FB044)
                dx, dy = X - x0, Y - h; a = np.arctan2(dy, dx); d = np.hypot(dx, dy); e = r0 * k * (.72 + .28 * np.cos(a * n)); dab(c, on, d < e, petal); dab(c, on, (d < e) & (dy > d * .1), lit); dab(c, on, d < 1.7 * k + .4, heart)
        return f
    plant("flower", bloom(0xD9486A, 0xF58AA0, 0xFFE27A, 5, 7., 22)); plant("daisy", bloom(0xE8E4F0, 0xFFFFFF, 0xF4B83A, 8, 6.6, 23)); plant("bluebell", bloom(0x3E6FD0, 0x7FB0F4, 0xF9F2C0, 6, 6.6, 21))
    def grass(c, on, X, Y):
        for k in range(11): x0 = 2 + k * 2.8; h = 14 + 15 * ((k * 7) % 5) / 5; lean = ((k * 5) % 7 - 3) * .07; w = 1.7 * (1 - Y / h); m = (np.abs(X - x0 - lean * Y * Y / 14) < w) & (Y < h); dab(c, on, m, (0x3F8A36, 0x5FA942, 0x86C654)[k % 3])
    plant("grass", grass)
    def reed(c, on, X, Y):
        for k, (x0, h) in enumerate(((5, 23), (12, 31), (19, 27), (26, 30))): dab(c, on, (np.abs(X - x0) < 1.1) & (Y < h), (0x6E9440, 0x8DB04C)[k % 2]); k % 2 and dab(c, on, (np.abs(X - x0) < 2.3) & (Y > h - 10) & (Y < h - 2), 0x7A4A26)
        for k in range(6): x0 = 2 + k * 5.5; m = (np.abs(X - x0 - Y * Y * .012 * (1 if k % 2 else -1)) < 1.3 * (1 - Y / 22)) & (Y < 22); dab(c, on, m, 0x4F8238)
    plant("reed", reed)
    def needle(c, on, X, Y):
        for k in range(9): y0 = 1 + k * 3.4; d = np.abs(X - 16); l = 15 - k * 1.2; dab(c, on, (np.abs(Y - y0 + d * .35) < 1.3) & (d < l), (0x2B5B30, 0x3F7A3C)[k % 2]); dab(c, on, (np.abs(Y - y0 + d * .35 - .8) < .6) & (d < l), 0x6CA552)
        dab(c, on, np.abs(X - 16) < 1, 0x6A3A28)
    plant("needle", needle)
    u, v, U, V = cell("rust"); c = ramp(.45 + .3 * np.sin(U * .4 + V * .3) + speck(u.shape, .8), 0x5A2C1C, 0x8A4524, 0xB4642E, 0xD08A48, 0x8C8A88); c[V < 3] = C(0xC8C4BC); put("rust", c)
    u, v, U, V = cell("plank"); c = ramp(.5 + .2 * np.sin(U * .5 + V // 8) + speck(u.shape, .35), 0x6A4526, 0x875A32, 0xA57442, 0xC29156); c[V % 8 == 7] = C(0x3A2415); c[(V % 8 == 3) & (U % 16 == (V // 8 % 2) * 8 + 2)] = C(0xD8D2BE); put("plank", c)
    u, v, U, V = cell("shield"); x, y = u * 2 - 1, v * 2 - 1; d, a = np.hypot(x, y), np.arctan2(y, x); q = ((a / math.tau * 8 + d * 1.2).astype(int) if False else np.floor(a / math.tau * 8 + 8 + d * .8)) % 2 == 0; c = np.where(q[..., None], C(0xB23A2C), C(0xE6D6AE)) * (1 + speck(u.shape, .2))[..., None]; c[d > .84] = C(0x8A8E90); c[d < .26] = C(0xB4B8B4); c[d < .12] = C(0xE2E4DC); put("shield", c, d < .99)
    u, v, U, V = cell("sail"); c = np.where(((U // 8) % 2 == 0)[..., None], C(0xB8402E), C(0xE8DCBC)) * (1 - .18 * v + speck(u.shape, .12))[..., None]; put("sail", c, (V < 26 + 4 * np.sin(U * .9) + 2 * np.sin(U * 2.3)))
    u, v, U, V = cell("cap"); c = ramp(.75 - .4 * v + speck(u.shape, .25), 0xA02A22, 0xC83A2C, 0xE65A40); [c.__setitem__((U - x) ** 2 + (V - y) ** 2 < 3.2, C(0xFFF4DE)) for x, y in ((3, 4), (10, 3), (7, 10), (14, 9))]; put("cap", c)
    u, v, U, V = cell("stalk"); put("stalk", ramp(.5 + .3 * np.sin(u * 6.28) + speck(u.shape, .3), 0xC9B894, 0xE4D7B6, 0xF8F0DA)); u, v, U, V = cell("gold"); put("gold", ramp(.6 - .4 * v + speck(u.shape, .3), 0xA86A1E, 0xDB9E34, 0xF6CB62, 0xFFF0B0))
    u, v, U, V = cell("eye"); d = np.hypot(u - .5, v - .5); put("eye", ramp(1 - d * 1.7, 0x1C6A2A, 0x3FBF46, 0x9CF56C, 0xF2FFD0))
    u, v, U, V = cell("nest"); c = ramp(.4 + .4 * np.sin(U * 1.1 + V * .8) * np.sin(U * .7 - V * 1.2) + speck(u.shape, .5), 0x4A301C, 0x745028, 0xA27A40, 0xCDA662); put("nest", c)
    u, v, U, V = cell("dark"); put("dark", ramp(.4 + speck(u.shape, .6), 0x130C0A, 0x1E1410, 0x2B1D16)); u, v, U, V = cell("egg"); c = ramp(.75 - .45 * v + speck(u.shape, .2), 0x7DBFC8, 0xA3DCE0, 0xCDF1EE); c[speck(u.shape, 1) > .42] = C(0x4C7A84); put("egg", c)
    u, v, U, V = cell("sap"); put("sap", ramp(.5 + .3 * np.sin(U + V) + speck(u.shape, .3), 0x6A8A1E, 0xA4C22E, 0xD8EC58)); u, v, U, V = cell("velvet"); put("velvet", ramp(.7 - .4 * v + speck(u.shape, .4), 0x8A6238, 0xB48A50, 0xD8B478, 0xF2DCA8))
    u, v, U, V = cell("crystal"); c = ramp(.85 - .6 * v + .15 * ((U // 5) % 2) + speck(u.shape, .1), 0x2FA4B4, 0x5FD4DA, 0xA2F2EE, 0xF0FFFF); put("crystal", c)
    # the face of the hollow tree: a sad brow, two knot-hole eyes with a small light, a long crack for a nose, an open mouth
    u, v, U, V = cell("face"); c = ramp(.55 + .2 * np.sin(U * .9 + np.sin(V * .2)) + speck(u.shape, .4), DARK, BARK, WOOD, 0x96704A); X = np.abs(U - 15.5); ink((V == 0) & (V > 1)); 
    m = np.abs(V - 5 - X * .28) < 1.8; c[m & (X < 14) & (X > 2)] = C(0xB58E5C); e = np.hypot((X - 8) / 1.15, V - 12); c[e < 5] = C(0xA67A4A); c[e < 4] = C(0x1A100C); c[e < 1.4] = C(0xE8C64A); m = (X < 3) & (V > 8) & (V < 20); c[m] = C(0xA67A4A); c[(X < 3.6) & (X > 2.5) & (V > 9) & (V < 20)] = C(0x2A1A12); e = (X / 9.5) ** 2 + ((V - 25.5) / 4.6) ** 2; c[e < 1.35] = C(0xA67A4A); c[e < 1] = C(0x150D0A); put("face", c)
    for _ in range(3):      # what lies behind a cut-out takes the colour of its neighbours, so soft sampling shows no black rim
        for y_ in (0,): full = img[..., 3] > 0; near = [np.roll(img, d, x) for x in (0, 1) for d in (1, -1)]; w_ = sum((n[..., 3] > 0) * 1. for n in near); mean = sum(n[..., :3] * (n[..., 3:] > 0) for n in near) / np.maximum(w_, 1)[..., None]; new = ~full & (img[..., :3].sum(2) == 0) & (w_ > 0); img[new, :3] = mean[new]; img[new, 3] = .01
    Image.fromarray(img.round().clip(0, 255).astype(np.uint8), "RGBA").save(out)
if __name__ == "__main__": main(sys.argv[1])
