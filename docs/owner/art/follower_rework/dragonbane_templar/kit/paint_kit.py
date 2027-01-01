"""Paints the two pictures of the Dragonbane Templar's magic: magic_kit_templar.png (256x256, the sheet of his solid things and of his dragonfire) and magic_sign_templar.png (his sigil, white on transparent).
The upper quarter holds the pictures with a fixed place (AT); below it every face of every model gets its own painted patch (skin(), called by make_kit.py), as on the dragon of tools/veldanava_ui/hall/dragon.py.
  python3 -B paint_kit.py <folder>   paints the sigil and a sheet with the fixed pictures only"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
# x, y, wide, high. licks: four tongues of dragonfire and a drop; river: flowing fire that repeats, 64 round and 32 along
AT = {"river": (0, 0, 64, 64), "lick0": (64, 0, 32, 48), "lick1": (96, 0, 32, 48), "lick2": (128, 0, 32, 48), "web": (160, 0, 64, 48), "puff": (224, 0, 32, 32), "ember": (224, 32, 16, 16), "drop": (240, 32, 16, 16),
      "oil": (64, 48, 32, 16), "leaf": (96, 48, 16, 16), "plain": (112, 48, 8, 8), "gold": (120, 48, 8, 8), "black": (112, 56, 8, 8), "pale": (120, 56, 8, 8), "shade": (128, 48, 32, 16), "curl": (160, 48, 32, 16), "bead": (192, 48, 16, 16), "spatter": (208, 48, 48, 16)}
TOP = 64
hx = lambda s: np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in s.split()], float)
RAMP = {"scale": hx("06201a 0b3a2a 13553a 1d7049 2f8e58 58b472"), "dark": hx("03110f 06201a 0a3024 0f4230 17563c 24704a"), "belly": hx("5a4632 80684a a48a64 c4ab80 dcc79c f0e2bf"), "bone": hx("54442f 7d6a4c a69272 c9b792 e4d6b4 f8f0d8"), "horn": hx("2e251c 4a3c2c 6e5c42 94805c b8a47c dccba4"),
        "gold": hx("4a2a08 7e4f10 b27a1c dba838 f6d468 fff2b0"), "oak": hx("2c1a10 4a2d1a 6a4326 8a5b34 a87446 c89560"), "iron": hx("0c0e12 191c22 292e36 3d444e 5a636e 86909a"), "bronze": hx("35200c 5c3a14 875a20 b07e32 d2a250 f0cc84"), "rope": hx("4a3820 6c5430 8e7244 ac9058 c8ae76 e0cc9a"),
        "gum": hx("2a0c12 4a141c 6e2028 93323a b44c50 d47070"), "mouth": hx("0c0406 1a080c 2a0c12 3a1218 4c1a20 60242a"), "plate": hx("5c5868 8a8694 b4b0ba d8d4da f0ecee ffffff"), "cloth": hx("6e6a66 948e86 b8b2a6 d8d2c4 eee9dc fffcf2"), "green": hx("04241a 083a28 0e5238 166c48 24885a 40a874"),
        "earth": hx("1e140c 322214 48321e 60452a 785a38 927248"), "leather": hx("22140c 3a2214 54341e 70482a 8c5e38 a87a4c"), "glass": hx("033a24 07603a 109056 2cc078 78e6a4 dcffe0"), "wax": hx("3c0c0c 641616 8c2222 b03030 cc4c48 e87c70")}
def sm(x, a, b): x = np.clip((x - a) / (b - a), 0, 1); return x * x * (3 - 2 * x)
def noise(w, h, step, seed, wrap=False):
    r = np.random.default_rng(seed); gx, gy = max(2, round(w / step)), max(2, round(h / step)); g = r.random((gy + 1, gx + 1))
    if wrap: g[-1] = g[0]; g[:, -1] = g[:, 0]
    y, x = np.mgrid[0:h, 0:w]; u, v = (x + .5) / w * gx, (y + .5) / h * gy; i, j = np.minimum(u.astype(int), gx - 1), np.minimum(v.astype(int), gy - 1); f, e = u - i, v - j; f, e = f * f * (3 - 2 * f), e * e * (3 - 2 * e)
    return (g[j, i] * (1 - f) + g[j, i + 1] * f) * (1 - e) + (g[j + 1, i] * (1 - f) + g[j + 1, i + 1] * f) * e
def ramp(a, r): i = np.clip(a, 0, len(r) - 1); lo = np.floor(i).astype(int); f = (i - lo)[..., None]; return r[lo] * (1 - f) + r[np.minimum(lo + 1, len(r) - 1)] * f
# ------------------------------------------------------------------ the painted pixels of one face: calm base, light upper edge, dark lower edge, few marks that belong to the stuff
def skin(mat, w, h, plain, seed):
    """w x h x 4; the alpha (200 to 255) says in which order the pixels go when the thing burns away"""
    rng = np.random.default_rng(abs(hash((mat, w, h, seed))) % 2 ** 32 if False else seed * 7919 + w * 131 + h * 17 + sum(map(ord, mat)) * 977); al = 206 + 49 * rng.random((h, w))
    if mat in PICTURE: a = PICTURE[mat](w, h, rng); return a if a.shape[2] == 4 else np.dstack([a, al])
    r = RAMP[mat]; a = np.full((h, w), 3.) + (noise(w, h, 5, seed + w) - .5) * .9; Y, X = np.mgrid[0:h, 0:w]; long_x = w >= h
    if mat in ("scale", "dark"):
        if w >= 6 and h >= 5 and not plain:                    # overlapping scales, row over row
            for y in range(h):
                for x in range(w):
                    row = y // 4; o = (x + (3 if row % 2 else 0)) % 6; d = y % 4; edge = d == 3 and o in (1, 2, 3, 4) or d == 2 and o in (0, 5); a[y, x] += -1.35 if edge else .75 if d == 0 and o in (2, 3) else .3 if d == 1 and 1 < o < 4 else 0
    elif mat == "belly": a += np.where(Y % 5 == 4, -1.7, np.where(Y % 5 == 0, .9, 0))
    elif mat in ("bone", "horn"):
        L = X if long_x else Y; a += np.where((L + (noise(w, h, 4, seed + 3) * 3).astype(int)) % 7 == 6, -.8, 0); a += (noise(w, h, 3, seed + 5) > .8) * -.8
    elif mat == "oak":
        L, S = (Y, X) if long_x else (X, Y); a += np.where((L * 1 + (noise(w, h, 9, seed + 1) * 2.2).astype(int)) % 4 == 3, -1.15, 0) + (noise(w, h, 2.5, seed + 2) - .5) * .8; a += (rng.random((h, w)) < .03) * -1.4
    elif mat in ("iron", "bronze"): a += (noise(w, h, 3, seed + 1) - .5) * 1.6; a += (noise(w, h, 6, seed + 4) > .78) * .8
    elif mat == "gold": a += np.where((X if long_x else Y) % 6 == 5, -.8, 0) if max(w, h) > 8 else 0
    elif mat == "rope": a += np.where((X + Y) % 4 == 0, -1.7, np.where((X + Y) % 4 == 2, .8, 0))
    elif mat in ("cloth", "green"): a += np.where((X + (noise(w, h, 8, seed) * 3).astype(int)) % 7 == 6, -.8, 0)
    elif mat == "earth": a += (noise(w, h, 2, seed + 2) - .5) * 3
    elif mat == "gum": a += np.where((X if long_x else Y) % 4 == 3, -.9, 0)
    elif mat == "glass": a += np.where((X - Y) % 9 < 2, 1.6, 0) - 1.2 * (Y / max(1, h - 1))
    if not plain:
        if h > 2: a[0] += 1.0; a[-1] -= 1.1
        if w > 3: a[:, 0] -= .3; a[:, -1] -= .6
    c = ramp(a, r)
    if mat == "iron": rust = np.clip((noise(w, h, 4, seed + 8) - .62) * 3, 0, .7)[..., None]; c = c * (1 - rust) + ramp(a - .3, hx("2a1208 48200e 6c3416 8e4a20 a8642e c08044")) * rust
    if mat == "bronze": green = np.clip((noise(w, h, 4, seed + 8) - .66) * 3, 0, .6)[..., None]; c = c * (1 - green) + np.array((70, 130, 104.)) * green
    return np.dstack([c, al])
def eye(w, h, rng):
    a = np.zeros((h, w, 3)); Y, X = np.mgrid[0:h, 0:w]; a[:] = (246, 176, 40); a[Y > h * .6] = (255, 226, 110); a[Y < h * .25] = (190, 96, 16); a[np.abs(X - (w - 1) / 2) <= max(.5, w * .09)] = (16, 10, 6); return a
def grille(w, h, rng):                                         # the front of a closed helm: a slit for the eyes with green light in it, breathing holes
    a = skin("plate", w, h, False, 5)[..., :3]; y = int(h * .34); a[y - 1] = (246, 212, 104); a[y:y + max(2, h // 9)] = (6, 20, 14); a[y + max(1, h // 18), 1:-1] = (120, 240, 150); m = w // 2; a[y + 2:, m] *= .62
    for i in range(y + 5, h - 2, 3):
        for x in (2, 4): a[i, m - x - 1:m - x] = (20, 26, 30); a[i, m + x:m + x + 1] = (20, 26, 30)
    return a
def crossed(w, h, rng, base="cloth", sign="green", gold=False):
    a = skin(base, w, h, False, 3)[..., :3]; g = skin(sign, w, h, True, 4)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; x, y = np.abs(X - (w - 1) / 2) / w, (Y + .5) / h; k = (x < .11 + .05 * np.abs(y - .42)) & (y > .1) & (y < .93) | (np.abs(y - .38) < .075 + .09 * x) & (x < .36); a[k] = g[k]; return a
def shield(w, h, rng):                                         # white, a green cross with a dragon's eye in its middle, a gold rim, dents
    a = crossed(w, h, rng, "plate"); Y, X = np.mgrid[0:h, 0:w]; x, y = (X - (w - 1) / 2) / w, (Y + .5) / h; d = (x * 6) ** 2 + ((y - .38) * 9) ** 2; a[d < 1.] = (246, 190, 60); a[(d < .75) & (np.abs(x) < .02)] = (20, 12, 6); a[(d > 1) & (d < 1.7)] = (126, 79, 16)
    for q, e, l in ((.2, .7, 5), (.66, .16, 4), (.7, .62, 6)):
        for i in range(l): j, k = int(e * h + i * .8), int(q * w + i); a[min(h - 1, j), min(w - 1, k)] *= .55
    return a
def keyhole(w, h, rng):                                        # the lock of the chest: a dragon's face in bronze, the hole is its mouth
    a = skin("bronze", w, h, False, 6)[..., :3]; Y, X = np.mgrid[0:h, 0:w]; x, y = np.abs(X - (w - 1) / 2) / w, (Y + .5) / h; a[(np.abs(x - .2) < .07) & (np.abs(y - .34) < .07)] = (150, 255, 150); a[(np.abs(x - .2) < .13) & (y > .14) & (y < .24)] = (53, 32, 12); a[(x < .09) & (y > .52) & (y < .68) | (x < .05) & (y > .5) & (y < .9)] = (6, 14, 10); return a
def brand(w, h, rng):                                          # oak with the burnt-in dragon mark
    a = skin("oak", w, h, False, 7)[..., :3]; b = Image.new("L", (w * 4, h * 4)); d = ImageDraw.Draw(b); s = min(w, h) * 4; cx, cy = w * 2, h * 2; P = lambda *q: [(cx + x * s, cy + y * s) for x, y in q]
    d.polygon(P((0, -.34), (.10, -.12), (.40, -.30), (.30, .02), (.40, .12), (.16, .12), (.10, .30), (0, .42), (-.10, .30), (-.16, .12), (-.40, .12), (-.30, .02), (-.40, -.30), (-.10, -.12)), 255); k = np.asarray(b.resize((w, h), Image.BOX), float)[..., None] / 255; return a * (1 - k) + np.array((24, 14, 10.)) * k
def bigscale(w, h, rng):                                       # one scale of the cloak: dark green, ribbed, a gold rim at its lower edge
    Y, X = np.mgrid[0:h, 0:w]; x, y = (X + .5) / w * 2 - 1, (Y + .5) / h; r = np.sqrt(x * x + ((y - .0) * 1.0) ** 2); a = 3.2 - 1.8 * y + np.where((np.abs(x) * w / 2 % 3) < 1, -.6, .3) + .9 * (y < .15); return ramp(a, RAMP["scale"])
def scar(w, h, rng): a = skin("scale", w, h, False, 9)[..., :3]; m = w // 2; a[:, m - 1:m + 1] = (214, 160, 140); a[:, m + 1:m + 2] *= .6; return a
def scalepart(i, j):
    """a quarter of the cloak's scale (left or right half, upper or lower): pointed below, ribs that run to the root, a golden rim; round it nothing"""
    def f(w, h, rng):
        W, H = w * 2, h * 2; Y, X = np.mgrid[0:H, 0:W]; x, y = np.abs((X + .5) / W * 2 - 1), (Y + .5) / H; half = np.where(y < .16, .62 + .36 * np.sqrt(np.clip(y / .16, 0, 1)), np.where(y < .5, .98, .98 * np.sqrt(np.clip(1 - ((y - .5) / .5) ** 1.7, 0, 1)))); d = half - x
        a = 3.7 - 2.2 * y + np.where((X * 1.0 + 4 * y * np.sign(X - W / 2)).astype(int) % 5 == 0, -1.1, .2) + (noise(W, H, 4, 77) - .5) * 1.2; c = ramp(a, RAMP["scale"]); g = ramp(2.2 + 2.4 * (1 - y) + (noise(W, H, 3, 78) - .5), RAMP["gold"]); c = np.where((d < .17)[..., None], g, c); c = np.where(((d < .05) & (d > 0))[..., None], c * .62, c); q = np.dstack([c, np.where(d > 0, 206 + 49 * np.random.default_rng(6).random((H, W)), 0)]); return q[j * h:j * h + h, i * w:i * w + w]
    return f
def cut(f, W, H, x, y):
    """a piece of a larger picture"""
    return lambda w, h, rng: f(W, H, rng)[y:y + h, x:x + w]
PICTURE = {**{f"scale{i}{j}": scalepart(i, j) for i in (0, 1) for j in (0, 1)}, "shieldl": cut(lambda w, h, r: shield(w, h, r), 24, 36, 0, 0), "shieldr": cut(lambda w, h, r: shield(w, h, r), 24, 36, 12, 0), "shielda": cut(lambda w, h, r: shield(w, h, r), 24, 36, 0, 16), "shieldb": cut(lambda w, h, r: shield(w, h, r), 24, 36, 12, 16), "brandt": cut(lambda w, h, r: brand(w, h, r), 16, 20, 0, 0), "brandb": cut(lambda w, h, r: brand(w, h, r), 16, 20, 0, 10), "eye": eye, "grille": grille, "cross": crossed, "shield": shield, "lock": keyhole, "brand": brand, "bigscale": bigscale, "scar": scar}
# ------------------------------------------------------------------ dragonfire: thick strokes laid into each other; how deep a pixel lies inside gives its colour: black-green edge, emerald, a pale yellow heart
FIRE = hx("041a14 07382a 0c6a46 14a862 3fd47a a8f08e f4f7ae fffbd8")
def strokes(w, h, S, ss=4):
    Y, X = np.mgrid[0:h * ss, 0:w * ss]; X, Y = (X + .5) / ss / w, (Y + .5) / ss / h; d = np.full(X.shape, -1.); asp = h / w
    for pts in S:
        p = np.array(pts, float); q = []
        for i in range(len(p) - 1):                            # Catmull-Rom through (x, y, radius)
            a, b, c, e = p[max(0, i - 1)], p[i], p[i + 1], p[min(len(p) - 1, i + 2)]
            for t in np.linspace(0, 1, 10, endpoint=False): q.append(.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - e) * t * t + (3 * b - a - 3 * c + e) * t ** 3))
        q.append(p[-1]); one = np.full(X.shape, -1.)
        for x, y, r in q: r = max(r, .004); one = np.maximum(one, 1 - np.sqrt((X - x) ** 2 + ((Y - y) * asp) ** 2) / r)
        d = np.maximum(d, one)
    return d, X, Y
def fire(w, h, S, seed, heart=1., ss=4):
    d, X, Y = strokes(w, h, S, ss); n = noise(w * ss, h * ss, 5 * ss, seed); v = np.clip(d, 0, 1) ** .72 * (5.2 + 2.6 * heart * sm(Y, .15, .95)) + (n - .5) * 1.1; v = np.where(d < .10, np.minimum(v, .8), v); c = ramp(v, FIRE); a = np.where(d > 0, .42 + .58 * np.clip(d * 1.5, 0, 1), 0)
    P = np.dstack([c * a[..., None], a * 255]).reshape(h, ss, w, ss, 4).mean((1, 3)); al = np.maximum(P[..., 3:] / 255, 1e-4); c = np.where(P[..., 3:] > 0, P[..., :3] / al, 0); k = .35 + .65 * al; return np.dstack([np.clip(c / k * .93, 0, 255), P[..., 3]])
LICKS = [[[(.5, 1.05, .34), (.46, .84, .36), (.38, .62, .30), (.44, .42, .21), (.62, .26, .14), (.74, .16, .09), (.66, .09, .05), (.55, .13, .02)], [(.7, .95, .2), (.82, .74, .13), (.80, .60, .08), (.90, .53, .04), (.93, .60, .01)], [(.25, .9, .18), (.13, .7, .10), (.14, .58, .05), (.06, .54, .01)]],
         [[(.5, 1.05, .36), (.55, .84, .36), (.62, .64, .28), (.52, .46, .19), (.34, .34, .12), (.27, .22, .08), (.37, .15, .05), (.46, .20, .01)], [(.35, .9, .22), (.2, .7, .15), (.22, .52, .09), (.11, .43, .05), (.05, .49, .01)], [(.75, .6, .12), (.84, .42, .08), (.76, .32, .04), (.70, .36, .01)]],
         [[(.45, 1.05, .33), (.50, .86, .34), (.46, .68, .28), (.55, .50, .21), (.50, .34, .15), (.42, .2, .09), (.50, .08, .045), (.60, .1, .01)], [(.68, .88, .22), (.80, .68, .14), (.74, .52, .08), (.84, .42, .045), (.92, .47, .01)], [(.26, .8, .16), (.12, .62, .09), (.2, .5, .05), (.13, .42, .01)]]]
def river():
    """64 round, 32 along (painted twice, so a window can slide): fat streaks of oil fire"""
    w, h, ss = 64, 32, 1; a = noise(64, 32, 11, 21, True) * .55 + noise(64, 32, 5, 22, True) * .45; b = noise(64, 32, 16, 23, True); Y, X = np.mgrid[0:32, 0:64]; roll = lambda q, s: np.stack([np.roll(q[:, x], int(s * math.sin(math.tau * x / 32) * 3)) for x in range(64)], 1); a = roll(a, 1); s = np.abs(np.sin(math.tau * (X / 16 + .35 * a + .18 * np.sin(math.tau * Y / 32))))
    v = .9 + 5.0 * s ** 1.7 * (.45 + .85 * b) + (a - .5) * 2.4; al = np.clip(.62 + .42 * a + .1 * b, .5, 1); c = ramp(v, FIRE) / (.35 + .65 * al[..., None]) * .95; o = np.dstack([np.clip(c, 0, 255), al * 255]); return np.concatenate([o, o])
def web():
    """the skin of a wing between two fingers: the wrist above, the torn hem below"""
    w, h, ss = 64, 48, 4; Y, X = np.mgrid[0:h * ss, 0:w * ss]; x, y = (X + .5) / ss / w, (Y + .5) / ss / h; n = noise(w * ss, h * ss, 9 * ss, 31); m = noise(w * ss, h * ss, 4 * ss, 32); hem = 1 - .20 * np.sin(math.pi * x) ** .8 - .05 * np.abs(np.sin(x * 13)) * np.sin(math.pi * x); d = hem - y
    for hx_, hy, r, l in ((.30, .66, .045, .16), (.63, .50, .035, .12), (.74, .80, .05, .16), (.47, .86, .06, .14)): d = np.minimum(d, (np.sqrt((x - hx_) ** 2 * 1.6 + ((y - hy) * r / l) ** 2) - r * (.7 + .7 * m)) * 1.5)
    for q, l in ((.2, .30), (.55, .34), (.85, .26)): d = np.minimum(d, (np.abs(x - q - .05 * np.sin(y * 9)) - .022 * sm(y, .97 - l, 1.) * 2.4) + 4 * np.maximum(0, .97 - l - y))
    vein = np.minimum(np.abs(np.sin(x * math.pi * 3 + .8 * (y - .5) + .4 * n)), 1); a = 2.5 + 1.7 * (n - .5) - 1.0 * y + np.where(vein < .10, -1.1, 0) + .9 * sm(m, .55, .9) + np.where(d < .035, -1.4, 0); c = ramp(a, hx("0a1c14 12331f 1f5232 347446 5c9a5e 9cc48c")); warm = sm(y, .3, 1.)[..., None] * .35; c = c * (1 - warm) + np.array((128, 118, 70.)) * warm; al = np.where(d > 0, .80 + .2 * n, 0)
    P = np.dstack([c * al[..., None], al * 255]).reshape(h, ss, w, ss, 4).mean((1, 3)); return np.dstack([P[..., :3] / np.maximum(P[..., 3:] / 255, 1e-3) * (P[..., 3:] > 0), P[..., 3]])
def puff():
    w, ss = 32, 4; Y, X = np.mgrid[0:w * ss, 0:w * ss]; x, y = (X + .5) / ss / w * 2 - 1, (Y + .5) / ss / w * 2 - 1; d = np.full(x.shape, -1.); lit = np.zeros(x.shape); G = np.random.default_rng(5)
    for cx, cy, r in ((0, .12, .62), (-.42, .22, .42), (.44, .18, .44), (-.2, -.30, .46), (.28, -.28, .42), (0, .48, .42)):
        q = 1 - np.sqrt((x - cx) ** 2 + (y - cy) ** 2) / r; z = np.sqrt(np.clip(1 - ((x - cx) ** 2 + (y - cy) ** 2) / r / r, 0, 1)); l = .70 + .30 * np.clip((-(y - cy) / r * .75 - (x - cx) / r * .3 + z * .55), -.6, 1); k = q > d; lit = np.where(k, l, lit); d = np.maximum(d, q)
    al = np.where(d > 0, .5 + .5 * np.clip(d * 1.6 + (noise(w * ss, w * ss, 4 * ss, 6) - .5) * .5, 0, 1), 0); c = np.clip(lit, 0, 1) * 255; P = np.dstack([c * al] * 3 + [al * 255]).reshape(w, ss, w, ss, 4).mean((1, 3)); A = np.maximum(P[..., 3:] / 255, 1e-3); return np.dstack([np.clip(P[..., :3] / A / (.35 + .65 * A) * .95, 0, 255) * (P[..., 3:] > 0), P[..., 3]])
def shadow():
    b = Image.new("L", (32 * 8, 16 * 8)); d = ImageDraw.Draw(b); P = lambda *q: [(x * 256, y * 128) for x, y in q]
    d.polygon(P((.5, .02), (.53, .2), (.56, .34), (.70, .12), (.98, .22), (.93, .42), (.84, .44), (.80, .60), (.70, .56), (.64, .70), (.56, .62), (.53, .82), (.5, .99), (.47, .82), (.44, .62), (.36, .70), (.30, .56), (.20, .60), (.16, .44), (.07, .42), (.02, .22), (.30, .12), (.44, .34), (.47, .2)), 255)
    a = np.minimum(255, 1.6 * np.asarray(b.resize((32, 16), Image.BOX), float)); return np.dstack([np.full((16, 32, 3), 255.), a])
def leaves():
    ss = 8; b = Image.new("RGBA", (16 * ss, 16 * ss)); d = ImageDraw.Draw(b); P = lambda *q: [(x * 16 * ss, y * 16 * ss) for x, y in q]
    d.polygon(P((.06, .06), (.30, .08), (.42, .16), (.56, .14), (.62, .28), (.78, .32), (.76, .46), (.88, .58), (.80, .80), (.58, .88), (.46, .76), (.32, .78), (.28, .62), (.14, .56), (.16, .42), (.08, .30)), (255, 255, 255, 255)); d.line(P((.08, .08), (.97, .97)), (165, 165, 165, 255), 9)
    for y in (.3, .5, .68): d.line(P((y, y), (y + .20, y - .06)), (195, 195, 195, 255), 6); d.line(P((y, y), (y - .06, y + .20)), (195, 195, 195, 255), 6)
    return np.asarray(b.resize((16, 16), Image.BOX), float)
def fixed(P):
    def put(n, a): x, y, w, h = AT[n]; assert a.shape[:2] == (h, w), (n, a.shape); P[y:y + h, x:x + w] = a
    flat = lambda n, c, al=255: put(n, np.dstack([np.full((AT[n][3], AT[n][2], 3), c, float), np.full((AT[n][3], AT[n][2]), float(al))]))
    put("river", river()); [put(f"lick{i}", fire(32, 48, LICKS[i], 41 + i)) for i in range(3)]; put("web", web()); put("puff", puff()); put("shade", shadow()); put("leaf", leaves())
    put("drop", fire(16, 16, [[(.5, .72, .24), (.5, .6, .24), (.56, .36, .13), (.66, .16, .02)]], 50, 1.4)); put("curl", fire(32, 16, [[(.10, .62, .12), (.28, .52, .22), (.52, .46, .24), (.76, .38, .17), (.90, .55, .10), (.84, .76, .05), (.76, .70, .01)]], 51, .8))
    put("spatter", fire(48, 16, [[(-.03, .5, .14), (.2, .5, .13), (.45, .44, .10), (.7, .5, .06), (.97, .42, .01)], [(.3, .5, .07), (.5, .75, .04), (.64, .86, .01)], [(.42, .4, .06), (.6, .16, .03), (.76, .12, .01)]], 52, 1.))
    n = noise(16, 16, 3, 61); put("ember", np.dstack([ramp(3.6 + 3.2 * n, FIRE), 90 + 165 * noise(16, 16, 2, 62)])); n = noise(32, 16, 6, 63); Y, X = np.mgrid[0:16, 0:32]; put("oil", np.dstack([ramp(1.0 + 2.2 * n + 2.6 * (np.abs(np.sin(X * .39 + n * 5)) > .93), hx("03140e 06281c 0a4630 128054 7ce0a0 eafff0")), 200 + 55 * noise(32, 16, 3, 64)]))
    flat("plain", 255); flat("gold", (246, 206, 96)); flat("black", (8, 16, 14)); flat("pale", (246, 250, 190)); Y, X = np.mgrid[0:16, 0:16]; x, y = (X + .5) / 8 - 1, (Y + .5) / 8 - 1; r = np.sqrt(x * x + y * y); g = ramp(4.2 - 3.2 * r + 2.5 * np.exp(-((x + .35) ** 2 + (y + .4) ** 2) * 14) + 1.2 * (y > .3) * (r < .8), RAMP["glass"]); put("bead", np.dstack([g, np.where(r < .97, 255, 0)]))
# ------------------------------------------------------------------ the sigil: a coiled dragon with the sword through it, scales, the oath in old letters
def sigil():
    N = 1024; b = Image.new("L", (N, N)); d = ImageDraw.Draw(b); c = N / 2; R = lambda r: r * c; pol = lambda r, a: (c + R(r) * math.sin(a), c - R(r) * math.cos(a)); T = math.tau
    def circle(r, w, f=255): d.ellipse([c - R(r), c - R(r), c + R(r), c + R(r)], outline=f, width=w)
    circle(.985, 9); circle(.955, 4); circle(.825, 6)
    for i in range(48):                                        # the outer ring: a row of scales, each with its rib
        a = T * i / 48; q = [pol(.945 - .105 * (1 - abs(k) ** 2.2), a + k * T / 96) for k in np.linspace(-1, 1, 9)]; d.line(q, 210, 6); d.line([pol(.94, a), pol(.875, a)], 150, 4)
        if i % 12 == 0: d.polygon([pol(1.0, a - .02), pol(1.0, a + .02), pol(.845, a)], 255)
    circle(.79, 4, 200); circle(.605, 7)
    G = np.random.default_rng(12); n = 30                      # the oath: upright strokes with hooks and bars, no real alphabet
    for i in range(n):
        a = T * (i + .5) / n; P = lambda u, v: pol(.645 + .115 * v, a + u * .062); k = i % 10
        d.line([P(-.35, 0), P(-.35, 1)], 235, 8)
        if k in (0, 3, 6, 8): d.line([P(-.35, 1), P(.4, .72), P(-.35, .45)], 235, 7)
        if k in (1, 3, 5): d.line([P(.4, 0), P(.4, .8), P(-.35, 1)], 235, 7)
        if k in (2, 4, 7): d.line([P(-.35, .5), P(.45, 1)], 235, 7); d.line([P(-.35, .5), P(.45, 0)], 235, 7)
        if k in (5, 9, 0): d.line([P(-.6, .3), P(.5, .3)], 235, 6)
        if k in (6, 9): d.line([P(-.35, 0), P(.35, .1), P(.4, .45)], 235, 7)
    pts = []                                                   # the dragon: a body that winds once and a half round the blade
    for t in np.linspace(0, 1, 90): a = -2.5 + t * 1.55 * T; r = .16 + .335 * t ** .75; w = .012 + .052 * math.sin(math.pi * min(1, .1 + t * .95)) ** .8; pts.append((r, a, w))
    O = [pol(r + w, a) for r, a, w in pts]; I = [pol(r - w, a) for r, a, w in pts]; body = Image.new("L", (N, N)); e = ImageDraw.Draw(body); e.polygon(O + I[::-1], 255)
    for r, a, w in pts[4:-2:2]: e.line([pol(r + w * .95, a + .02), pol(r, a - .03), pol(r - w * .9, a + .02)], 70, 6)
    for r, a, w in pts[6::5]: d.polygon([pol(r + w, a - .05), pol(r + w, a + .05), pol(r + w + .035, a - .08)], 225)
    r, a, w = pts[-1]; H = lambda u, v: pol(r + v, a + u / r); e.polygon([H(-.06, .06), H(.02, .085), H(.12, .06), H(.26, .03), H(.27, -.005), H(.14, .0), H(.24, -.045), H(.20, -.07), H(.06, -.06), H(-.06, -.05)], 255); e.polygon([H(.0, .08), H(-.16, .13), H(-.24, .115), H(-.06, .055)], 255); e.ellipse([*np.subtract(H(.075, .035), 9), *np.add(H(.075, .035), 9)], 0)
    sw = Image.new("L", (N, N)); f = ImageDraw.Draw(sw); P = lambda x, y: (c + R(x), c - R(y)); f.polygon([P(0, -.58), P(.042, -.47), P(.036, .27), P(-.036, .27), P(-.042, -.47)], 255); f.polygon([P(-.19, .36), P(-.15, .29), P(0, .27), P(.15, .29), P(.19, .36), P(.10, .335), P(-.10, .335)], 255); f.rectangle([*P(-.018, .50), *P(.018, .32)], fill=255); f.ellipse([*P(-.038, .575), *P(.038, .50)], fill=255); f.line([P(0, -.5), P(0, .22)], 90, 5)
    a, bo, s = (np.asarray(x, float) for x in (b, body, sw)); gap = np.asarray(sw.filter(ImageFilter.MaxFilter(19)), float) > 0; bo = np.where(gap, 0, bo * .86); a = np.where(np.asarray(body.filter(ImageFilter.MaxFilter(13)), float) > 0, 0, a); a = np.maximum(np.where(gap, 0, a), np.maximum(bo, s)); o = Image.fromarray(a.clip(0, 255).astype("uint8")); a = np.maximum(np.asarray(o.filter(ImageFilter.GaussianBlur(1.5)), float), np.asarray(o.filter(ImageFilter.GaussianBlur(9)), float) * .42)
    a = np.asarray(Image.fromarray(a.clip(0, 255).astype("uint8")).resize((256, 256), Image.LANCZOS)); return Image.fromarray(np.dstack([np.full((256, 256, 3), 255, "uint8"), a]).astype("uint8"), "RGBA")
if __name__ == "__main__":
    P = np.zeros((256, 256, 4)); fixed(P); Image.fromarray(P.clip(0, 255).astype("uint8"), "RGBA").save(sys.argv[1] + "/magic_kit_templar.png"); sigil().save(sys.argv[1] + "/magic_sign_templar.png")
