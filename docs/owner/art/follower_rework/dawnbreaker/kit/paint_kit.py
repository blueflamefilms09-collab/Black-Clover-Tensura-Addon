"""Paints the two pictures of the Dawnbreaker's magic: magic_kit_dawnknight.png (256x256, the sheet of his solid things, his sunlight and the night it peels off) and magic_sign_dawnknight.png (512x512, white on transparent: the sigil of Sunrise Reckoning and all his light, LIGHT).
The upper part holds the pictures with a fixed place (AT); below it every face of every model gets its own painted patch (skin(), called by make_kit.py).
  python3 -B paint_kit.py <folder>   paints the sigil and a sheet with the fixed pictures only"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
# x, y, wide, high. sun, night: bands that repeat every 32 rows; tongue: three tongues of sunlight; banner; mark: the burning sign of the verdict; dust; shine; splinter; dark: the shut halo; ruby: enamel glint
AT = {"sun": (0, 0, 32, 64), "night": (32, 0, 32, 64), "tongue0": (64, 0, 32, 64), "tongue1": (96, 0, 32, 64), "rim": (0, 64, 64, 48), "ray": (64, 64, 16, 48), "cinder": (80, 64, 32, 32), "petal": (112, 64, 32, 48), "core": (144, 64, 32, 32), "banner": (128, 0, 48, 64), "mark": (176, 0, 32, 32), "dust": (176, 32, 32, 32), "dark": (208, 0, 32, 32), "track": (208, 32, 32, 32), "splinter": (240, 0, 16, 32), "shine": (240, 32, 16, 16), "gold": (240, 48, 8, 8), "pale": (248, 48, 8, 8), "blue": (240, 56, 8, 8), "ember": (248, 56, 8, 8)}
TOP = 112
hx = lambda s: np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in s.split()], float)
RAMP = {"gold": hx("4a2206 86460c c67c18 efae30 ffd766 fff3bc"), "deep": hx("341606 5e2c08 94500e c07a1c e2a236 f6ca6c"), "white": hx("5c6088 9094b4 c4c8da e6e8ee f8f6ee ffffff"), "red": hx("44080c 74120f aa2018 d2381e ee6230 ffa066"), "orange": hx("7a2406 b2400a e2640e f88e20 ffb846 ffe096"),
        "night": hx("050820 0b1240 14246c 20389a 3a5cc6 7ea0ee"), "fire": hx("a82406 da4c0a fb7c14 ffac2a ffd658 fff4be"), "wood": hx("30180c 52301a 784a28 9c683a bc8850 dcae78"), "ivory": hx("7c5e44 aa8c68 d2ba92 ece0bc fbf5de ffffff"), "earth": hx("22160c 3a2614 543a20 70502e 8c6a40 a8865a"),
        "grass": hx("1c2c10 2c4818 40641f 54822a 6c9e3a 8cba54"), "black": hx("060408 0e0a14 181222 241c32 342a46 4a3e62"), "horse": hx("7c7e9e a8abc4 d0d3e0 eceef2 fbfaf4 ffffff"), "leather": hx("300c0a 541612 7c241a a03624 be5034 dc7a50")}
def noise(w, h, step, seed, wrap=False):
    r = np.random.default_rng(seed); gx, gy = max(2, round(w / step)), max(2, round(h / step)); g = r.random((gy + 1, gx + 1))
    if wrap: g[-1] = g[0]
    y, x = np.mgrid[0:h, 0:w]; u, v = (x + .5) / w * gx, (y + .5) / h * gy; i, j = np.minimum(u.astype(int), gx - 1), np.minimum(v.astype(int), gy - 1); f, e = u - i, v - j; f, e = f * f * (3 - 2 * f), e * e * (3 - 2 * e)
    return (g[j, i] * (1 - f) + g[j, i + 1] * f) * (1 - e) + (g[j + 1, i] * (1 - f) + g[j + 1, i + 1] * f) * e
def ramp(a, r): i = np.clip(a, 0, len(r) - 1); lo = np.floor(i).astype(int); f = (i - lo)[..., None]; return r[lo] * (1 - f) + r[np.minimum(lo + 1, len(r) - 1)] * f
# ------------------------------------------------------------------ the painted pixels of one face
def skin(mat, w, h, plain, seed):
    """w x h x 4; the alpha (200 to 255) says in which order the pixels go when the thing turns to light"""
    rng = np.random.default_rng(seed * 7919 + w * 131 + h * 17 + sum(map(ord, mat)) * 977); al = 206 + 49 * rng.random((h, w))
    if mat in PICTURE: a = PICTURE[mat](w, h, rng); return a if a.shape[2] == 4 else np.dstack([a, al])
    r = RAMP[mat]; a = np.full((h, w), 3.) + (noise(w, h, 5, seed + w) - .5) * .8; Y, X = np.mgrid[0:h, 0:w]; long_x = w >= h; L, S = (X, Y) if long_x else (Y, X)
    if mat in ("gold", "deep"):                                # beaten gold: round hammer marks and one engraved line along the longer side
        a += (noise(w, h, 3, seed + 1) - .5) * 1.1; a += (noise(w, h, 4, seed + 4) > .74) * .7
        if min(w, h) >= 7 and not plain: q = h if long_x else w; a[(S == 2) | (S == q - 3)] -= 1.3; a[(S == 3) | (S == q - 2)] += .5
    elif mat in ("white", "horse"): a += np.where((L + (noise(w, h, 6, seed + 3) * 3).astype(int)) % 9 == 8, -.45, 0) + (noise(w, h, 6, seed + 9) - .5) * .7
    elif mat == "red": a += (noise(w, h, 4, seed + 2) - .5) * 1.; a += np.where((L + (noise(w, h, 7, seed + 5) * 4).astype(int)) % 10 == 9, -.7, 0)
    elif mat == "leather": a += (noise(w, h, 3, seed + 2) - .5) * 1.2
    elif mat in ("fire", "orange"): v = (Y + .5) / h; a = 4.6 - 3.6 * (1 - v) ** 1.0 + (noise(w, h, 4, seed + 2) - .5) * 1.4 - 1.0 * (np.abs((X + .5) / w - .5) * 2) ** 2 if mat == "fire" else a + (noise(w, h, 4, seed + 2) - .5) * 1.2
    elif mat == "night": a = 1.7 + (noise(w, h, 7, seed + 2) - .5) * 2.2; st = rng.random((h, w)) < .035; a[st] = 5
    elif mat == "wood": q = (S + (noise(w, h, 9, seed + 1) * 2.2).astype(int)) % 4 == 3; a += np.where(q, -1.1, 0) + (noise(w, h, 2.5, seed + 2) - .5) * .8
    elif mat == "ivory": a += (noise(w, h, 5, seed + 2) - .5) * .9
    elif mat in ("earth", "grass"): a += (noise(w, h, 2, seed + 2) - .5) * 3
    if not plain:
        if h > 2: a[0] += .9; a[-1] -= 1.1
        if w > 3: a[:, 0] -= .3; a[:, -1] -= .6
    return np.dstack([ramp(a, r), al])
def disk(w, h): Y, X = np.mgrid[0:h, 0:w]; x, y = (X + .5) / w * 2 - 1, 1 - (Y + .5) / h * 2; return x, y, np.hypot(x, y), np.arctan2(x, y)
def sun_mask(w, h): x, y, r, t = disk(w, h); f = np.abs((t / math.tau * 16) % 1 - .5) * 2; long = np.where((t / math.tau * 8 + .25) % 1 < .5, .98, .74); return r < .46 + (long - .46) * f, r
def sun_face(w, h, rng, field="red"):                          # a gold sun with sixteen rays on enamel
    a = skin(field, w, h, True, 2)[..., :3]; g = skin("gold", w, h, True, 3)[..., :3]; x, y, r, t = disk(w, h); f = np.abs((t / math.tau * 16) % 1 - .5) * 2; long = np.where((t / math.tau * 8 + .25) % 1 < .5, .86, .70); k = (r < .40) | (r < .44 + (long - .44) * f) & (r > .40); a[k] = g[k]; a[(r > .40) & (r < .47)] = (120, 56, 10); a[r < .24] = (255, 240, 176); return a
def bars(w, h, rng):                                           # the front of a closed helm: white steel, one dark sight, a gold rib down the middle, breathing holes
    a = skin("white", w, h, True, 31)[..., :3]; g = skin("gold", w, h, True, 32)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; u, v = np.abs((X + .5) / w * 2 - 1), (Y + .5) / h; rib = u < .16; brow = (v > .26) & (v < .38); a[brow] = g[brow]; a[(v >= .38) & (v < .52) & (u < .86)] = (26, 18, 34)
    a[(v > .64) & (v < .92) & (u > .3) & (u < .75) & (Y % 2 == 0)] = (92, 92, 120); a[rib] = g[rib]; return a
def cross(w, h, rng):                                          # a white coat with the orange half sun of his house
    a = skin("white", w, h, False, 8)[..., :3]; o = skin("orange", w, h, True, 4)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; x, y = (X + .5) / w * 2 - 1, (Y + .5) / h; k = (np.hypot(x, (y - .62) * 2.) < .42) & (y < .62) | (y > .64) & (y < .70) & (np.abs(x) < .7); a[k] = o[k]; a[-2:] = (222, 156, 40); return a
def eye(w, h, rng): a = np.full((h, w, 3), (255., 246, 206)); Y, X = np.mgrid[0:h, 0:w]; a[Y < h * .28] = (120, 52, 8); a[(np.abs(X - w * .5) < max(1, w * .16)) & (Y > h * .2)] = (196, 44, 8); return a
def horse_eye(w, h, rng): a = skin("horse", w, h, True, 3)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; k = (np.abs(X - w * .5) < w * .2) & (np.abs(Y - h * .42) < h * .2); a[k] = (40, 22, 30); a[int(h * .3), int(w * .55)] = (255, 220, 140); return a
def rays(w, h, rng):                                           # beaten gold with rays that run from the inner edge (below) to the outer one
    a = skin("gold", w, h, False, 11)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; v = 1 - (Y + .5) / h; u = (X + .5) / w * 4 % 1; k = np.abs(u - .5) < .5 * (1 - v) + .06; d = skin("deep", w, h, True, 12)[..., :3]; a[~k] = d[~k]; e = (np.abs(np.abs(u - .5) - .5 * (1 - v) - .06) < .07); a[e] = (255, 238, 170); return a
def wreath(w, h, rng):                                         # red enamel between two gold lines, gold lozenges on it
    a = skin("red", w, h, True, 9)[..., :3]; g = skin("gold", w, h, True, 10)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; k = (Y < max(2, h * .2)) | (Y >= h - max(2, h * .2)) | (np.abs((X % 12) - 5.5) / 5.5 + np.abs(Y - (h - 1) / 2) / (h * .3) < .72); a[k] = g[k]; return a
def crescent(w, h, rng):                                       # across: the inner edge (left) dark orange, a pale heart, the outer edge gold and white-hot; along: slow streaks of beaten light
    Y, X = np.mgrid[0:h, 0:w]; u = (X + .5) / w; s = noise(w, h, 9, 21) * .20 + noise(w, h, 3.2, 22) * .10 - .15; q = np.clip(u + s * .8, 0, 1); a = np.interp(q, (0, .10, .28, .52, .74, .90, 1), (.3, 1.4, 2.8, 3.7, 4.7, 5., 3.6)); return ramp(a, RAMP["fire"])
def flute(w, h, rng):                                          # the shaft of the column: a groove of warm shade between two bright edges
    a = skin("gold", w, h, True, 14)[..., :3]; X = np.mgrid[0:h, 0:w][1]; u = np.abs((X + .5) / w * 2 - 1); return a * np.interp(u, (0, .5, .8, 1), (.52, .72, 1.12, .95))[..., None] + np.array((40, 8, 0.)) * (u < .4)[..., None]
def stripes(w, h, rng):                                        # a jousting lance: white and gold wound round it
    a = skin("white", w, h, True, 15)[..., :3]; g = skin("orange", w, h, True, 16)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; q = (Y / h * 2.0 + X / w * .5) % 1; a[q < .42] = g[q < .42]; a[(q > .40) & (q < .46)] = (140, 62, 10); return a
def feathers(w, h, rng, base="gold"):                          # rows of round feathers, each with a dark root and a bright rim
    a = skin(base, w, h, True, 17)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; row = Y // 5; x = (X + row % 2 * 3) % 6 - 2.5; y = Y % 5; e = np.abs(y - 4 + (x / 2.2) ** 2 * .8) < .7; a[e] = (134, 62, 12); a[(y == 1) & (np.abs(x) < 1.2)] = (255, 240, 180); return a
def hot(w, h, rng):                                            # iron-dark gold with glowing seams
    a = skin("deep", w, h, True, 18)[..., :3]; a = a * .72; n = np.abs(noise(w, h, 9, 31) - .5); a[n < .075] = (240, 104, 18); a[n < .03] = (255, 226, 130); return a
def medal(w, h, rng):                                          # the hub of the disc: the sun of the house in beaten gold, cut out round
    x, y, r, t = disk(w, h); a = skin("deep", w, h, True, 21)[..., :3]; g = skin("gold", w, h, True, 22)[..., :3]; k = sun_mask(w, h)[0] | (r > .9); a[k] = g[k]; a[(r > .40) & (r < .46)] = (94, 40, 8); a[r < .32] = (255, 236, 160); return np.dstack([a, np.where(r < 1, 236., 0)])
PICTURE = {"medal": medal, "sunface": sun_face, "bars": bars, "coat": cross, "eye": eye, "horseeye": horse_eye, "rays": rays, "wreath": wreath, "crescent": crescent, "flute": flute, "stripes": stripes, "feathers": feathers, "redfeathers": lambda w, h, r: feathers(w, h, r, "red"), "hot": hot}
# ------------------------------------------------------------------ the pictures with a fixed place; their alpha is a height map: the low parts go first
def band(w, h, r, seed, edge, streaks):
    """a band that runs along y and repeats every h / 2 rows"""
    p = h // 2; Y, X = np.mgrid[0:p, 0:w]; u = np.abs((X + .5) / w * 2 - 1); n = noise(w, p, 7, seed, True) * .5 + noise(w, p, 3.4, seed + 1, True) * .24 - .37; long = np.repeat(noise(w, 2, 2.6, seed + 2)[:1], p, 0); wob = np.sin((Y + .5) / p * math.tau + X * .35) * .06
    d = 1 - u + n * .55 + wob; a = np.interp(d, edge[0], edge[1]) + (long - .5) * streaks + n * 1.1; al = np.clip(np.interp(d, (-.02, .10, .5, 1.), (0, 150, 215, 255)), 0, 255); al[d < .02] = 0; o = np.dstack([ramp(a, r), al]); return np.concatenate([o, o])
def flames(w, h, seed, L, wrap=False):
    """tongues of sunlight: L = (middle, half width at the foot, height, lean); a soft pale-gold body, thin orange edge, fine lines that flow up into the tip"""
    Y, X = np.mgrid[0:h, 0:w]; v = 1 - (Y + .5) / h; u = (X + .5) / w; D = np.full((h, w), -1.); A = np.zeros((h, w)); n = noise(w, h, 7, seed) - .5
    for i, (c, half, top, lean) in enumerate(L):
        q = v / top; mid = c + lean * (1.1 * q ** 2 - .35 * np.sin(q * 4.2)) * half; wide = half * np.clip(1 - q ** 1.5, 0, 1) ** .9 * (1 - .20 * np.sin(q * 5.2 + i * 2)); x = u - mid; x = (x + .5) % 1 - .5 if wrap else x; e = x / np.maximum(wide, 1e-3); d = (1 - np.abs(e)) * np.minimum(1, wide / half * 1.6 + .12) + n * .10 * q; d[q >= 1] = -1
        line = np.sin(e * 4.6 + np.sin(q * 6 + i) * 1.3 + i); a = np.interp(d, (0, .10, .24, .48, .85), (.9, 1.9, 2.9, 3.8, 5.)) + np.where(line > .86, .5, np.where(line < -.88, -.55, 0)) * (d > .16) - .5 * q; k = d > D; A[k] = a[k]; D[k] = d[k]
    al = np.interp(D, (0, .05, .5, 1), (0, 150, 215, 255)) - 70 * v ** 1.6; al[D <= 0] = 0; return np.dstack([ramp(A, RAMP["fire"]), np.clip(al, 0, 255)])
def fixed(P):
    late(P)
    def put(n, a): x, y, w, h = AT[n]; P[y:y + h, x:x + w] = a
    put("sun", band(32, 64, RAMP["fire"], 41, ((0, .14, .34, .62, 1.), (.0, 1.0, 2.3, 3.5, 5.)), 1.1)); nb = band(32, 64, RAMP["night"], 51, ((0, .12, .3, .7, 1.), (3.6, 2.6, 1.4, 1.0, .6)), 1.0); r = np.random.default_rng(3); s = r.random((32, 32)) < .022; s = np.concatenate([s, s]) & (nb[..., 3] > 170); nb[s, :3] = (232, 240, 255); put("night", nb)
    put("tongue0", flames(32, 64, 3, [(.44, .42, .99, .8), (.80, .19, .52, .9), (.16, .16, .40, -1.)])); put("tongue1", flames(32, 64, 8, [(.56, .42, .97, -.8), (.20, .20, .56, -.8), (.84, .15, .36, 1.)])); put("rim", flames(64, 48, 5, [(.22, .25, .99, 1.), (.72, .24, .82, .9), (.47, .17, .50, 1.), (.97, .17, .56, .9)], True))
    w, h = 48, 64; b = skin("red", w, h, True, 71)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; g = skin("gold", w, h, True, 72)[..., :3]; k, rr = sun_mask(40, 40); G_ = skin("gold", 40, 40, True, 73)[..., :3]; t = b[8:48, 4:44]; t[k] = G_[k]; t[(rr > .40) & (rr < .47)] = (120, 52, 10); t[rr < .30] = (255, 240, 176); e = (X < 3) | (X >= w - 3) | (Y < 3) | (Y >= h - 8); b[e] = g[e]; b[(X == 3) | (X == w - 4)] = (92, 12, 10); b[h - 9] = (92, 12, 10); al = np.full((h, w), 235.); al[h - 6:, :][(X[h - 6:, :] % 4) > 1] = 0; put("banner", np.dstack([b, al]))
    x, y, r, t = disk(32, 32); f = np.abs((t / math.tau * 12) % 1 - .5) * 2; long = np.where((t / math.tau * 6 + .25) % 1 < .5, .98, .74); d = np.maximum(.44 - r, np.where(r > .5, (long - r) * .5 * (1 - f * 0) - np.abs(((t / math.tau * 12 + .5) % 1 - .5)) * r * .9 + .1, -1)); m = d > 0; a = np.interp(np.clip(d, 0, .4), (0, .05, .12, .3), (0, 1.6, 3.2, 5)); hammer = (np.minimum(np.abs(x), np.abs(y)) < .055 + .16 * np.maximum(np.abs(x), np.abs(y))) & (r < .34); c = ramp(a, RAMP["fire"]); c[hammer & (r < .44)] = (168, 40, 10); put("mark", np.dstack([c, np.where(m, 200 + 55 * np.clip(d * 3, 0, 1), 0)]))
    n = noise(32, 32, 7, 81) * .55 + noise(32, 32, 3.5, 82) * .25; d = 1.02 - r + (n - .4) * .9; put("dust", np.dstack([ramp(np.interp(d, (0, .3, .9), (1.4, 3., 4.4)) + y * .6 + n - .4, RAMP["ivory"] * .5 + RAMP["gold"] * .5), np.where(d > .1, np.clip(130 + d * 130, 0, 255), 0)]))
    a = skin("black", 32, 32, True, 91)[..., :3]; k = (r > .78) & (r < .9); a[k] = (244, 176, 50); a[(r > .9)] = (120, 60, 12); a[(r > .74) & (r <= .78)] = (255, 244, 200); put("dark", np.dstack([a, np.where(r < 1, 240., 0)]))
    Y, X = np.mgrid[0:32, 0:32]; u = np.abs((X + .5) / 16 - 1); n = noise(32, 32, 6, 95) - .5; a = ramp(3.6 - 1.2 * u + n * 1.6, RAMP["fire"]); rut = (u > .50) & (u < .68); a[rut] = ramp(1.5 + n * 1.2, RAMP["fire"])[rut]; a[(u >= .68) & (u < .76)] = (255, 236, 160)      # the road of sunlight: two ruts, hoof prints between them
    for hx_, hy_ in ((11, 6), (20, 14), (11, 22), (20, 30)): q = np.hypot((X + .5 - hx_) / 2.6, (Y + .5 - hy_) / 3.); a[(q < 1) & ((q > .45) | (Y + .5 > hy_))] = (176, 84, 14)
    put("track", np.dstack([a, np.where(u + n * .5 < .93, 246., 0)]))
    Y, X = np.mgrid[0:32, 0:16]; v = (Y + .5) / 32; hw = np.where(v < .7, v / .7, (1 - v) / .3) * .46; d = hw - np.abs((X + .5) / 16 - .5); a = np.where(X < 8, 4.8, 3.0) - (d < .09) * 2.2; put("splinter", np.dstack([ramp(a, RAMP["fire"]), np.where(d > 0, 240., 0)]))
    x, y, r, _ = disk(16, 16); d = .95 - (np.abs(x) ** .55 + np.abs(y) ** .55); put("shine", np.dstack([ramp(np.interp(d, (0, .2, .6), (2., 4, 5)), RAMP["fire"]), np.where(d > 0, 245., 0)]))
    for n, m in (("gold", "gold"), ("pale", "ivory"), ("blue", "night"), ("ember", "fire")): put(n, skin(m, 8, 8, True, 5))
def late(P):
    def put(k, a): x, y, w, h = AT[k]; P[y:y + h, x:x + w] = a
    Y, X = np.mgrid[0:48, 0:16]; v = 1 - (Y + .5) / 48; hw = .47 * (1 - v ** 1.25) * np.minimum(1, .55 + v * 4); d = hw - np.abs((X + .5) / 16 - .5)                    # a straight ray of the sun, foot below
    a = np.where(X < 8, 4.7, 3.5) - 1.3 * v - np.where(d < .075, 1.1, 0); put("ray", np.dstack([ramp(a, RAMP["fire"]), np.where(d > 0, 246. - 60 * v, 0)]))
    n = noise(32, 32, 5, 97) * .5 + noise(32, 32, 2.5, 98) * .3 + np.random.default_rng(9).random((32, 32)) * .2; n = (n - n.min()) / np.ptp(n); put("cinder", np.dstack([ramp(3.2 + 1.8 * n, RAMP["fire"]), 120 + 132 * n]))      # what turns to light: goes pixel by pixel
    Y, X = np.mgrid[0:48, 0:32]; v = 1 - (Y + .5) / 48; hw = .47 * np.sin(np.pi * np.clip(v * .80 + .16, 0, 1)) ** .75 * np.where(v > .8, np.sqrt(np.clip((1 - v) / .2, 0, 1)), 1); x = np.abs((X + .5) / 32 - .5); d = hw - x      # a broad petal of light with a rib
    a = 2.6 + 2.3 * np.clip(d * 3.2, 0, 1) - np.where(d < .05, 1.4, 0) - 1.1 * v + np.where(x < .035, .7, 0) + (noise(32, 48, 6, 99) - .5) * .8; put("petal", np.dstack([ramp(a, RAMP["fire"]), np.where(d > 0, 248. - 70 * v, 0)]))

    x, y, r, th = disk(32, 32); g = noise(32, 32, 6, 101) - .5; put("core", np.dstack([ramp(4.9 - 2.4 * r ** 2.2 + g * 1.1 + .25 * np.sin(th * 9 + r * 7), RAMP["fire"]), np.where(r < .98, 250., 0)]))      # the living face of the sun behind the iris

def sigil():
    """a rising sun over a fan of sword blades, old knightly letters in the second ring, shields and lilies in the outer one"""
    N = 1024; b = Image.new("L", (N, N)); d = ImageDraw.Draw(b); c = N / 2; T = math.tau; pol = lambda r, a: (c + r * c * math.sin(a), c - r * c * math.cos(a)); P = lambda x, y: (c + x * c, c - y * c)
    def circle(r, w, f=255): d.ellipse([c - r * c, c - r * c, c + r * c, c + r * c], outline=f, width=w)
    circle(.985, 11); circle(.94, 4, 210); circle(.815, 7)
    for i in range(24):                                        # shields and small rays by turns
        a = T * i / 24
        if i % 2: d.polygon([pol(.925, a - .035), pol(.925, a + .035), pol(.89, a + .036), pol(.835, a), pol(.89, a - .036)], outline=255, width=6)
        else: d.polygon([pol(.93, a - .022), pol(.93, a + .022), pol(.83, a)], 235)
    circle(.79, 4, 200); circle(.605, 8); G = np.random.default_rng(5); n = 26
    for i in range(n):                                         # letters like cut in stone: a stem with a foot, and a bow, a bar or a branch
        a = T * (i + .5) / n; Q = lambda u, v: pol(.638 + .125 * v, a + u * .066); k = (i * 7 + 3) % 6; d.line([Q(-.3, 0), Q(-.3, 1)], 240, 11); d.line([Q(-.5, 0), Q(-.1, 0)], 240, 8); d.line([Q(-.5, 1), Q(-.1, 1)], 240, 8)
        if k in (0, 3): d.line([Q(-.3, 1), Q(.42, .8), Q(.42, .6), Q(-.3, .5)], 240, 9)
        if k in (1, 4): d.line([Q(.42, 0), Q(.42, 1)], 240, 9); d.line([Q(-.3, .5), Q(.42, .5)], 240, 8)
        if k in (2, 3): d.line([Q(-.3, .5), Q(.46, 0)], 240, 9)
        if k == 5: d.line([Q(-.3, 1), Q(.1, .4), Q(.46, 1)], 240, 9)
        if k == 2: d.line([Q(-.3, .5), Q(.46, 1)], 240, 9)
    y0 = -.08; d.pieslice([*P(-.25, y0 + .25), *P(.25, y0 - .25)], 180, 360, fill=255)          # the sun on its horizon
    for i in range(9):                                         # blades between the rays
        a = -math.pi / 2 + math.pi * (i + .5) / 9 if False else math.radians(-80 + 20 * i); s, k = math.sin(a), math.cos(a); O = lambda r, q: P(s * r + k * q, y0 + k * r - s * q)
        if i % 2 == 0: d.polygon([O(.30, -.022), O(.47, -.026), O(.56 - .0, 0), O(.47, .026), O(.30, .022)], 255); d.line([O(.335, -.06), O(.335, .06)], 255, 9)
        else: d.polygon([O(.29, -.035), O(.45, 0), O(.29, .035)], 200)
    for r, w in ((.52, 9), (.44, 6), (.34, 5)): y = y0 - .03 - (.52 - r) * .9; x = math.sqrt(max(0, .57 ** 2 - y * y)) * r / .52 * .97; d.line([P(-x, y), P(x, y)], 230, w)
    d.polygon([P(-.05, y0 - .20), P(.05, y0 - .20), P(.05, y0 - .30), P(0, y0 - .42), P(-.05, y0 - .30)], outline=255, width=7); d.line([P(0, y0 - .2), P(0, y0 - .40)], 220, 5)
    a = np.asarray(b, float); a = np.maximum(a, np.asarray(b.filter(ImageFilter.GaussianBlur(7)), float) * .6); a = np.asarray(Image.fromarray(a.clip(0, 255).astype("uint8")).resize((256, 256), Image.LANCZOS)); return Image.fromarray(np.dstack([np.full((256, 256, 3), 255, "uint8"), a]).astype("uint8"), "RGBA")
# ------------------------------------------------------------------ the light: soft pictures with see-through edges, beside the sigil on one sheet of 512; white, only their height (alpha) counts: low = deep orange and thin, high = pale gold
LIGHT = {"silk": (256, 0, 64, 256), "wisp0": (320, 0, 64, 128), "wisp1": (320, 128, 64, 128), "night": (384, 0, 128, 256), "lick": (0, 256, 256, 128), "veil": (0, 384, 256, 128), "shaft": (256, 256, 128, 128), "wave": (256, 384, 128, 128), "seal": (384, 256, 128, 128), "cracks": (384, 384, 64, 128), "brand": (448, 384, 64, 64), "mote": (448, 448, 48, 48), "plain": (498, 498, 12, 12)}
def soft(x): x = np.clip(x, 0, 1); return x * x * (3 - 2 * x)
def field(w, h, gx, gy, seed):
    """smooth noise 0..1 with gx x gy knots that repeats at every edge"""
    g = np.random.default_rng(seed).random((gy, gx)); Y, X = np.mgrid[0:h, 0:w]; u, v = (X + .5) / w * gx, (Y + .5) / h * gy; i, j = u.astype(int), v.astype(int); f, e = soft(u - i), soft(v - j); i2, j2 = (i + 1) % gx, (j + 1) % gy
    return (g[j, i] * (1 - f) + g[j, i2] * f) * (1 - e) + (g[j2, i] * (1 - f) + g[j2, i2] * f) * e
def at_(a, x): h, w = a.shape; Y = np.mgrid[0:h, 0:w][0]; x = x % w; i = x.astype(int) % w; f = x - x.astype(int); return a[Y, i] * (1 - f) + a[Y, (i + 1) % w] * f
def light():
    L = np.zeros((512, 512))
    def put(k, a): x, y, w, h = LIGHT[k]; assert a.shape == (h, w), k; L[y:y + h, x:x + w] = np.clip(a, 0, 1)
    def uv(w, h): Y, X = np.mgrid[0:h, 0:w]; return (X + .5) / w, 1 - (Y + .5) / h, X
    # silk: long strands that run along the band
    u, v, X = uv(64, 128); wob = (field(64, 128, 2, 2, 1) - .5) * 13; st = at_(field(64, 128, 9, 2, 2), X + wob) * .6 + at_(field(64, 128, 20, 3, 3), X + wob) * .4; e = np.abs(u * 2 - 1 + (field(64, 128, 2, 4, 4) - .5) * .22); a = soft((1 - e) / .95) * (.10 + 1.05 * soft((st - .16) / .72)); put("silk", np.concatenate([a, a]))
    # the cloth of night: soft folds, soft hems, stars
    u, v, X = uv(128, 128); wob = (field(128, 128, 2, 3, 11) - .5) * 14; a = .50 + (at_(field(128, 128, 7, 1, 12), X + wob) - .5) * .26; e = np.minimum(u, 1 - u); a *= soft(e / .13); r = np.random.default_rng(13); Y, X = np.mgrid[0:128, 0:128]
    for _ in range(46): x, y, s = 14 + 100 * r.random(), 5 + 118 * r.random(), .7 + .9 * r.random() ** 3; a = np.maximum(a, 1.05 * np.exp(-((X - x) ** 2 + (Y - y) ** 2) / s ** 2))
    put("night", np.concatenate([a, a]))
    # licking flame: a frieze that repeats, and two single wisps
    def flame(u, v, top, n1, n2, X, w): return soft((top - v) / .62) * (.26 + .72 * soft((n1 - .12) / .76)) - soft((v - .12) / .6) * .42 * n2
    u, v, X = uv(256, 128); bend = 26 * v ** 1.5 + 9 * np.sin(v * 7) * v; hi = np.repeat((field(256, 1, 9, 1, 21) * .5 + field(256, 1, 23, 1, 22) * .5), 128, 0); hi = (hi - hi.min()) / np.ptp(hi); a = flame(u, v, .22 + .80 * at_(hi, X + bend) ** 1.3, at_(field(256, 128, 30, 2, 23), X + bend), at_(field(256, 128, 22, 7, 24), X + bend), X, 256); put("lick", a * soft(v / .10) * soft((1 - v) / .08))
    for k in (0, 1):
        u, v, X = uv(64, 128); s = 1 - 2 * k; x = u - .5 - s * (.20 * v ** 1.6 - .07 * np.sin(v * 6.5)); wide = .34 * soft(v / .16 + .35) * (1 - v) ** .72 + .005; e = np.abs(x) / wide; a = soft((1 - e) / .95) * (.28 + .74 * at_(field(64, 128, 9, 2, 31 + k), X - s * 20 * v ** 1.6)) - soft((v - .22) / .6) * .42 * at_(field(64, 128, 7, 8, 33 + k), X - s * 20 * v); put(f"wisp{k}", a * soft(v / .10) * soft((1 - v) / .05))
    # a curtain of light: hangs from its upper edge, the lower hem is ragged and gone
    u, v, X = uv(256, 128); st = field(256, 128, 52, 1, 41) * .5 + field(256, 128, 15, 1, 42) * .5; hem = .05 + .42 * np.repeat(field(256, 1, 17, 1, 43), 128, 0); put("veil", (.12 + .80 * soft((st - .18) / .64)) * soft((v - hem) / .75) * soft((1 - v) / .14))
    # a shaft: strong at its foot, wider and thinner further out
    u, v, X = uv(128, 128); x = (u * 2 - 1) / (.42 + .55 * v); a = np.exp(-(x * 1.9) ** 2) * (.30 + .74 * at_(field(128, 128, 15, 1, 51), (u * 2 - 1) / (.42 + .55 * v) * 52 + 64)) * (1 - v) ** .8 * soft(v / .05); put("shaft", a * soft((1 - np.abs(u * 2 - 1)) / .12))
    # a breaker: strands that rise slantwise from the foot and gather in a bright crest, spray at its lip
    u, v, X = uv(128, 128); st = at_(field(128, 128, 13, 1, 61), X + 34 * v) * .55 + at_(field(128, 128, 29, 1, 62), X + 40 * v ** 1.4) * .45; lip = .80 + .20 * np.repeat(field(128, 1, 9, 1, 63), 128, 0); put("wave", soft(v / .45) * soft((lip - v) / .30) * (.34 + .62 * soft((st - .2) / .6)) * (.72 + .28 * np.exp(-((v - .62) / .16) ** 2)))
    # the stamp of the sun: drawn large, then made soft
    def pen(n, f): N = n * 8; b = Image.new("L", (N, N)); f(ImageDraw.Draw(b), N); lo = np.asarray(b.resize((n, n), Image.LANCZOS), float) / 255; hi = np.asarray(b.filter(ImageFilter.GaussianBlur(N / n * 2.6)).resize((n, n), Image.LANCZOS), float) / 255; return np.minimum(.86, lo * .62 + hi * .55)
    def seal(d, N):
        c = N / 2; p = lambda r, a: (c + r * c * math.sin(a), c - r * c * math.cos(a)); T = math.tau
        for r, w in ((.90, .045), (.80, .018), (.40, .04)): d.ellipse([c - r * c, c - r * c, c + r * c, c + r * c], outline=255, width=int(w * c))
        for i in range(16): a = T * i / 16; r = .76 if i % 2 == 0 else .62; d.polygon([p(.45, a - .13), p(r, a), p(.45, a + .13)], 255 if i % 2 == 0 else 190)
        d.ellipse([c - .20 * c, c - .20 * c, c + .20 * c, c + .20 * c], 230)
    put("seal", pen(128, seal))
    def brand(d, N):                                           # the brand of the verdict: the scales under a sword
        q = lambda x, y: (N * (.5 + x * .46), N * (.5 - y * .46)); w = int(N * .05); d.line([q(0, -.9), q(0, .9)], 255, w + 6); d.line([q(-.72, .42), q(.72, .42)], 255, w); d.polygon([q(-.13, .62), q(0, .98), q(.13, .62)], 255)
        for s in (-1, 1): d.line([q(.72 * s, .42), q(.46 * s, -.12)], 230, w // 2); d.line([q(.72 * s, .42), q(.98 * s, -.12)], 230, w // 2); d.pieslice([*q(.72 * s - .30, .18), *q(.72 * s + .30, -.42)], 0, 180, 255)
    put("brand", pen(64, brand))
    # a crack in the ground with fire in it, root below
    u, v, X = uv(64, 128); mid = .5 + (.13 * np.sin(v * 9 + .6) + .06 * np.sin(v * 21)) * soft(v * 5); a = np.exp(-(np.abs(u - mid) / (.050 * (1 - v) + .012)) ** 1.5) * .9 + np.exp(-((u - mid) / (.16 * (1 - v) + .03)) ** 2) * .34
    for v0, s in ((.28, 1), (.52, -1)): m2 = .5 + .13 * math.sin(v0 * 9 + .6) + s * (v - v0) * .85; k = (v > v0) & (v < v0 + .30); a = np.maximum(a, np.where(k, np.exp(-(np.abs(u - m2) / (.030 * np.clip(1 - (v - v0) / .30, 0, 1) + .006)) ** 1.5) * .75, 0))
    put("cracks", a * soft((1 - v) / .1) * soft(np.minimum(u, 1 - u) / .06))
    u, v, X = uv(48, 48); r = np.hypot(u - .5, v - .5) * 2; put("mote", .92 * np.clip(1 - r, 0, 1) ** 1.15); put("plain", np.full((12, 12), .62)); return L
def sign():
    L = light() * 255; L[:256, :256] = np.asarray(sigil())[..., 3]; return Image.fromarray(np.dstack([np.full((512, 512, 3), 255.), L]).clip(0, 255).astype("uint8"), "RGBA")
if __name__ == "__main__":
    P = np.zeros((256, 256, 4)); fixed(P); Image.fromarray(P.clip(0, 255).astype("uint8"), "RGBA").save(sys.argv[1] + "/magic_kit_dawnknight.png"); sign().save(sys.argv[1] + "/magic_sign_dawnknight.png")
