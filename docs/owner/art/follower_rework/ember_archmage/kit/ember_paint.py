"""Paints the two pictures of ten attacks of the Ember Archmage: the sheet of their solid things (magic_kit_ember.png, 256 x 256, pixel art) and her own brushes of feathered fire (magic_sign_ember.png, white on clear, a height map).
  python3 ember_paint.py <folder of the two pictures>"""
import math, sys
import numpy as np
from PIL import Image, ImageFilter
AT = {"nova": (0, 0, 52, 160), "wing": (52, 0, 28, 112), "covert": (52, 112, 28, 48), "flame": (80, 0, 32, 96), "hot": (112, 0, 24, 96), "scale": (136, 0, 48, 48), "marble": (136, 48, 48, 64), "gold": (184, 0, 32, 32), "iron": (216, 0, 32, 32), "rock": (184, 32, 64, 48), "seam": (184, 80, 64, 48),
      "shell": (80, 96, 48, 48), "inside": (128, 112, 32, 48), "down": (160, 128, 24, 32), "liquid": (184, 128, 32, 32), "eye": (216, 128, 16, 16), "beak": (232, 128, 16, 16), "ash": (216, 144, 32, 32), "coal": (184, 160, 32, 32), "lid": (216, 176, 16, 16), "red": (232, 176, 16, 16), "tail": (0, 160, 28, 96), "crest": (28, 160, 20, 64), "vein": (184, 192, 48, 48), "ember": (48, 160, 32, 32)}
H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
FIRE = [H(c) for c in (0x3A0A12, 0x5C1018, 0x86161A, 0xB02418, 0xD63C18, 0xF05A1A, 0xFF7E24, 0xFFA238, 0xFFC458, 0xFFE088, 0xFFF4C0)]

def feather(w, h, seed, stops, tipw=.4, eye=False, notch=5):
    """one feather, root at the bottom: a pale shaft, barbs that run up and out, a burning rim; stops = (height, colour number) from root to tip"""
    g = np.random.RandomState(seed); o = np.zeros((h, w, 4), np.uint8); c = (w - 1) / 2; cut = [(g.uniform(.25, .9), g.randint(0, 2), g.uniform(1, 2.6)) for _ in range(notch)]; jit = g.uniform(-1, 1, (3 * h, 2)); idx = np.full((h, w), -1.)
    for r in range(h):
        v = (r + .5) / h
        for x in range(w):
            d = abs(x - c); s = int(x > c); b = r - 1.2 * d; half = (.34 + .66 * math.sin(min(1, v / .42) * math.pi / 2)) * (1 if v < 1 - tipw else math.sqrt(max(0, 1 - ((v - 1 + tipw) / tipw) ** 2))) * (c + .5)
            half -= max([k * max(0, 1 - abs(b - h * y + 4) / 2.2) for y, z, k in cut if z == s] + [0])
            if (d > half - .1 or v < .04) and d > .6: continue
            k = v - .05 * d / max(1, c) + .02 * jit[int(b) + h, s]; i = np.interp(k, [a for a, _ in stops], [b_ for _, b_ in stops]); i += .9 if int(b) % 4 == 0 else -.35 if int(b) % 4 == 2 else 0
            if d < .8 and v < .9: i = min(10, i + 2.6)
            if eye:
                q = math.hypot(d / (c * .62), (v - .80) / .085)
                if q < 1.25: i = 9.6 if q < .38 else 2 if q < .62 else 7.5 if q < 1 else 3
            idx[r, x] = i
    for r in range(h):
        for x in range(w):
            if idx[r, x] < 0: continue
            rim = any(not (0 <= r + b < h and 0 <= x + a < w and idx[r + b, x + a] >= 0) for a, b in ((1, 0), (-1, 0), (0, 1))); i = idx[r, x] + (1.7 if rim and (r + .5) / h > .3 else 0); o[h - 1 - r, x] = (*FIRE[int(round(max(0, min(10, i))))], 255)
    for r in range(h):
        on = np.where(o[r, :, 3] > 0)[0]
        for x in range(w):
            if len(on) and o[r, x, 3] == 0: o[r, x, :3] = o[r, on[np.argmin(abs(on - x))], :3]
    return o

def brushes():
    """her fire: every flame is a feather. A bright shaft that bends, and barbs of flame that peel off it to both sides, each a small curved lick with a point. Heights, so that it burns back along the barbs."""
    S = 2; A = np.zeros((256 * S, 256 * S)); yy, xx = np.mgrid[0:256 * S, 0:256 * S] / S
    def lick(cell, P, W, hi, soft=1.):
        """a lick of flame through the points P (cell units, y up), W half widths, hi heights"""
        x0, y0, w, h = cell; n = 24 + int(max(abs(p[1] - P[0][1]) for p in P)); f = np.linspace(0, 1, n); q = np.linspace(0, 1, len(P)); px = np.interp(f, q, [p[0] for p in P]); py = np.interp(f, q, [p[1] for p in P]); k = np.ones(7) / 7
        if len(P) > 2: ex = lambda a: np.convolve(np.concatenate([[a[0]] * 3, a, [a[-1]] * 3]), k, "valid"); px, py = ex(px), ex(py)
        ww = np.interp(f, np.linspace(0, 1, len(W)), W); hh = np.interp(f, np.linspace(0, 1, len(hi)), hi); r = max(W) + 3; X0, X1 = max(x0 + 1.5, px.min() - r), min(x0 + w - 1.5, px.max() + r); Y = y0 + h - py; Y0, Y1 = max(y0 + 1.5, Y.min() - r), min(y0 + h - 1.5, Y.max() + r); sl = (slice(int(Y0 * S), int(Y1 * S)), slice(int(X0 * S), int(X1 * S))); a, b = xx[sl], yy[sl]; best = np.zeros_like(a)
        for i in range(n): d = np.hypot(a - px[i], b - Y[i]) / max(.4, ww[i]); best = np.maximum(best, hh[i] * np.clip(1 - d ** 1.7, 0, 1) ** (.75 * soft))
        A[sl] = np.maximum(A[sl], best)
    def flame(cell, seed, bend, barbs, side=1., low=.95, spread=1.):
        g = np.random.RandomState(seed); x0, y0, w, h = cell; c = x0 + w / 2; sx = lambda v: c + bend * math.sin(v * math.pi * 1.35) * w * .16 + bend * .10 * w * v * v
        W = lambda v: w * .37 * math.sin(math.pi * min(1, v * .86 + .08)) ** .8
        for n in range(barbs):                                                                 # from the tip down, so that the lower ones lie over it
            u = n / (barbs - 1); v = .84 * (1 - u) ** .9 + .02 + g.uniform(-.02, .02); s = 1 if n % 2 else -1; e = min(.985, v + (.30 - .10 * v) * g.uniform(.75, 1.25) * spread); r = W((v + e) / 2) * g.uniform(.65, 1.08) * (side if s > 0 else 1); a, b = sx(v), sx(e); hh = .50 + .22 * (1 - v) + g.uniform(-.09, .09); L = e - v; k = g.uniform(.55, 1.15)
            lick(cell, [(a, v * h), (a + s * r * .50, (v + L * .18) * h), (a + s * r * .95, (v + L * .45) * h), (b + s * r * .98, (v + L * .72) * h), (b + s * r * k, e * h)], [5, 8.5 * (1 - .4 * v), 7.5 * (1 - .4 * v), 4 * (1 - .4 * v), .3], [hh + .1, hh + .08, hh, hh - .10, hh * .45], .8)
        lick(cell, [(sx(v), v * h) for v in np.linspace(.03, .985, 9)], [9, 12, 12, 10, 8, 6, 4.4, 2.4, .3], [low * .8, low * .95, .90, .84, .78, .70, .62, .52, .3], .8)
        lick(cell, [(sx(v), v * h) for v in np.linspace(.02, .72, 8)], [3.2, 4.4, 4.2, 3.6, 2.8, 2, 1.2, .2], [1, 1, .98, .95, .90, .82, .72, .5], .6)
    flame((0, 0, 64, 256), 3, .5, 17); flame((64, 0, 64, 256), 8, -1.1, 15, .7, spread=1.2); 
    cell = (128, 0, 64, 256)                                                                   # a standing fire: three tongues that rise from one root, small licks that tear off above
    for dx, top, bend, seed in ((-13, .66, -.8, 1), (13, .56, .8, 2), (0, .90, .4, 3)):
        g = np.random.RandomState(seed); q = [(160 + dx * (1 - .5 * v) + bend * 9 * math.sin(v * 5), v * top * 256) for v in np.linspace(.015, 1, 8)]; lick(cell, q, [9, 11, 10, 8, 6, 4, 2, .3], [.62, .80, .82, .76, .68, .58, .48, .3]); lick(cell, q[:6], [3.5, 4, 3.4, 2.6, 1.6, .3], [.95, .98, .95, .9, .8, .6], .6)
        for n in range(6): v = .25 + .1 * n; s = 1 if n % 2 else -1; x, y = q[int(v * 7)]; lick(cell, [(x, y), (x + s * 11, y + 12), (x + s * 13, y + 32 + 8 * g.rand())], [4.5, 4, .3], [.62, .58, .3])
    for x, y, l in ((150, .74, 20), (174, .70, 17), (166, .94, 14), (148, .90, 12), (178, .84, 11)): lick(cell, [(x, y * 256 - l), (x + 3, y * 256 - l * .4), (x - 1, y * 256)], [1.2, 3.4, .3], [.45, .62, .3])
    # a wisp of smoke that curls, a splash of one tongue, a small curl of flame
    cell = (192, 0, 64, 128); g = np.random.RandomState(5)
    for n in range(26): v = n / 26; x = 224 + 13 * math.sin(v * 5.2) * (.3 + v); y = 18 + v * 92; r = 6 + 13 * math.sin(math.pi * min(1, v * .8 + .1)); lick(cell, [(x - 2, y - 2), (x + 3, y + 3)], [r, r * .8], [.50 * (1 - .45 * v) + .1 * g.rand()] * 2, 1.5)
    for k, (x0, y0) in enumerate(((192, 128), (192, 192))):
        cell = (x0, y0, 64, 64); g = np.random.RandomState(9 + k)
        for n in range(7): a = -1.1 + .37 * n if k == 0 else 1.9 - .55 * n; l = (24 + 6 * g.rand()) * (1 - .28 * abs(n - 3) / 3 if k == 0 else .55 + .08 * n); b = .35 * (1 if n > 3 else -1); lick(cell, [(x0 + 32, 8), (x0 + 32 + math.sin(a) * l * .9, 8 + math.cos(a) * l), (x0 + 32 + math.sin(a + b * .5) * l * 1.5, 8 + math.cos(a + b * .5) * l * 1.9)], [4, 5.4, .3], [.95, .78, .4])
    A = np.array(Image.fromarray(np.uint8(np.clip(A, 0, 1) * 255)).filter(ImageFilter.GaussianBlur(.8)).resize((256, 256), Image.LANCZOS)); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = A; return o

if __name__ == "__main__":
    OUT = sys.argv[1].rstrip("/"); R = np.random.RandomState(4); P = np.zeros((256, 256, 4), np.uint8)
    def put(n, a, k=2): a = np.repeat(np.repeat(a, k, 0), k, 1); x, y, w, h = AT[n]; assert a.shape[0] >= h and a.shape[1] >= w, (n, a.shape); P[y:y + h, x:x + w] = a[:h, :w]
    def ramp(idx, cols): r = np.array([[*(H(c) if isinstance(c, int) else c), 255] for c in cols], np.uint8); return r[np.clip(np.round(idx).astype(int), 0, len(cols) - 1)]
    def soft(h, w, n, seed, amp=1.):
        """blotches that wrap round, 0..1"""
        g = np.random.RandomState(seed); yy, xx = np.mgrid[0:h, 0:w]; o = np.zeros((h, w))
        for _ in range(n): a, b = g.randint(1, 4), g.randint(-3, 4); o += np.sin(2 * math.pi * (a * yy / h + b * xx / w) + g.uniform(0, 7))
        o = (o - o.min()) / (o.max() - o.min()); return np.clip(o + amp * g.uniform(-.12, .12, (h, w)), 0, 1)
    put("nova", feather(26, 80, 5, ((0, 10), (.18, 9), (.38, 7.6), (.58, 5.6), (.78, 3.6), (1, 2)), .42, True, 7)); put("wing", feather(14, 56, 9, ((0, 9), (.22, 7.6), (.45, 5.6), (.7, 3.8), (1, 1.4)), .34, False, 5)); put("covert", feather(14, 24, 2, ((0, 7), (.4, 7.6), (.75, 9), (1, 7)), .55, False, 2)); put("tail", feather(14, 48, 12, ((0, 8), (.3, 6), (.6, 4), (.72, 6), (1, 4)), .30, True, 4)); put("crest", feather(10, 32, 21, ((0, 9), (.4, 7), (.8, 4), (1, 3)), .6, False, 2))
    v = np.linspace(0, 1, 48)[:, None]; x = np.linspace(-1, 1, 16)[None, :]; put("flame", ramp(np.interp(1 - v + .10 * np.sin(x * 5 + v * 9) - .10 * abs(x), (0, .15, .4, .62, .82, 1), (10, 9.4, 7.6, 5.4, 3.4, 2)) + .5 * (soft(48, 16, 5, 3) - .5), FIRE))
    x = np.linspace(-1, 1, 12)[None, :]; put("hot", ramp(4.4 - 2.4 * abs(x) + 1.0 * (soft(48, 12, 5, 6) - .5) + 0 * v, (0xFF8A2C, 0xFFB648, 0xFFD878, 0xFFF0B8, 0xFFFFF0)))
    # small overlapping body feathers: soft steps of orange, only the rounded rim is darker (strong contrast here reads as a chequerboard from afar)
    yy, xx = np.mgrid[0:24, 0:24]; f = np.full((24, 24), 4.3)
    for r in range(-1, 5):
        for c in range(-1, 4):
            x = xx - (c * 8 + (r % 2) * 4 + 3.5); y = (yy - r * 6) / 8.6; w = 4.2 * np.sqrt(np.clip(1 - np.clip(y, 0, 1) ** 2.6, 0, 1)); m = (y >= 0) & (y < 1) & (abs(x) <= w); f = np.where(m, 4.5 + 1.5 * y - .9 * ((w - abs(x)) < 1) + .7 * (abs(x) < .6) * (y < .7), f)
    put("scale", ramp(f + .5 * (soft(24, 24, 3, 2) - .5), FIRE))
    n = 2.6 + 1.2 * (soft(32, 24, 5, 11) - .5); yy, xx = np.mgrid[0:32, 0:24]; n -= 1.6 * (xx % 6 == 5) + .5 * (xx % 6 == 4); n += .7 * (xx % 6 == 1); n -= 2.6 * (abs(((xx * 3 + yy * 5) % 47) - 9) < .8); n -= np.clip((yy - 23) / 5, 0, 1.6); put("marble", ramp(n, (0x35262A, 0x6A4E48, 0xA08472, 0xD2B898, 0xF0DDBC)))
    n = R.randint(1, 3, (16, 16)) + 1; n[0] = 4; n[-1] = 0; n[:, -1] = 1; n[7, 3:12] = 4; n[8, 3:12] = 0; put("gold", ramp(n, (0x6A3412, 0x9E5A1C, 0xD48A2C, 0xF4B848, 0xFFE8A0)))
    n = R.randint(1, 3, (16, 16)); n[0] = 4; n[:, 0] = 3; n[-1] = 0; n[5, 2:9] = 3; n[11, 7:14] = 0; put("iron", ramp(n, (0x140F16, 0x2A2028, 0x3E303A, 0x5C4854, 0x8A7078)))
    n = 4.2 * soft(24, 32, 7, 21); yy, xx = np.mgrid[0:24, 0:32]; n = np.where((n * 2).astype(int) % 2 == 0, n, n - .7); put("rock", ramp(n, (0x1C1214, 0x2E1F20, 0x44302E, 0x5E443C, 0x7C5C4C)))
    def cracks(h, w, n, seed, wide=.75):
        """glowing cracks: heights only, they are drawn as light"""
        g = np.random.RandomState(seed); p = g.uniform(0, 1, (n, 2)) * (h, w); yy, xx = np.mgrid[0:h, 0:w]; d = np.sort(np.stack([np.minimum(abs(yy - a), h - abs(yy - a)) ** 2 + np.minimum(abs(xx - b), w - abs(xx - b)) ** 2 for a, b in p]) ** .5, 0); z = d[1] - d[0]; a = np.clip(1.25 - z / wide, 0, 1); o = np.full((h, w, 4), 255, np.uint8); o[..., 3] = (a * 158).astype(np.uint8); return o
    put("seam", cracks(24, 32, 13, 3, 1.5)); put("vein", cracks(24, 24, 9, 8, 1.2))
    n = 1.4 + 1.8 * (soft(24, 24, 5, 31) - .3); put("shell", ramp(n, (0x100B10, 0x1E161C, 0x30242C, 0x46363E, 0x6A545C))); n = np.interp(np.linspace(0, 1, 24)[:, None] + .3 * (soft(24, 16, 4, 6) - .5), (0, 1), (1, 4.2)); put("inside", ramp(n, (0xD86A1C, 0xF89430, 0xFFBE50, 0xFFE08A, 0xFFF6D0)))
    yy, xx = np.mgrid[0:16, 0:12]; put("down", ramp(6.7 + 2.0 * (((xx + (yy // 2 % 2) * 2) % 4 == 0) & (yy % 2 == 0)) + 1.6 * (soft(16, 12, 4, 5) - .5), FIRE))
    yy, xx = np.mgrid[0:16, 0:16]; put("liquid", ramp(np.clip(4.2 - np.hypot(xx - 5, yy - 5) / 2.9 + .8 * (np.hypot(xx - 10, yy - 12) < 2.2), 0, 4), (0xE88A1C, 0xFFA62C, 0xFFC448, 0xFFE07A, 0xFFFBE0)))
    e = np.full((8, 8), 0); e[1:7, 1:7] = 1; e[2:6, 2:6] = 2; e[2:6, 3:5] = 0; e[2, 2] = e[2, 3] = 3; put("eye", ramp(e, (0x1A0A0C, 0xE0781C, 0xFFD24A, 0xFFFFF0))); n = R.randint(1, 3, (8, 8)); n[0] = 3; n[-1] = 0; put("beak", ramp(n, (0x4A2A14, 0xB87420, 0xE8A83C, 0xFFDC84)))
    put("ash", ramp(3.2 * soft(16, 16, 6, 17, 1.6), (0x3C3234, 0x564A4A, 0x746664, 0x988A84, 0xBCB0A6))); n = 3 * soft(16, 16, 6, 19, 1.5); put("coal", ramp(n, (0x0E0A0C, 0x1C1416, 0x2E2022, 0x46302E))); n = R.randint(3, 5, (8, 8)); n[-1] = 8; n[-2] = 6; put("lid", ramp(n, FIRE)); put("red", ramp(R.randint(2, 4, (8, 8)), FIRE)); put("ember", ramp(3 + 5 * soft(16, 16, 6, 23, 1.5) ** 1.5, FIRE))
    Image.fromarray(P).save(OUT + "/magic_kit_ember.png"); Image.fromarray(brushes()).save(OUT + "/magic_sign_ember.png")
