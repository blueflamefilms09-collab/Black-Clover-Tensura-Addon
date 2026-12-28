"""Paints the sheet of the solid things of the Grace's magic, second half: magic_kit_graceb.png (256x256).
  python3 -B graceb_paint.py <folder of the pictures>
The alpha is a height map: what is low burns away first when a thing turns to light (shaders/core/follower_magic.fsh). Clear pixels keep the colour of their neighbour, so no dark rim shows."""
import math, os, sys
import numpy as np
from PIL import Image
# where a thing lies: x, y, wide, high. What grows has its foot at the bottom
AT = {"petal": (0, 0, 32, 48), "petalb": (32, 0, 32, 48), "great": (64, 0, 48, 64), "quill": (112, 0, 16, 64), "covert": (128, 0, 16, 32), "down": (128, 32, 16, 32), "glass": (144, 0, 32, 64), "trim": (176, 0, 80, 16), "gold": (176, 16, 32, 16), "pod": (208, 16, 16, 16), "stamen": (224, 16, 32, 16),
      "roof": (176, 32, 32, 32), "pane": (208, 32, 16, 32), "blossom": (224, 32, 32, 32), "sun": (0, 48, 64, 16), "face": (0, 64, 96, 48), "raya": (96, 64, 16, 48), "rayb": (112, 64, 16, 48), "door": (128, 64, 48, 96), "skin": (176, 64, 32, 32), "silk": (208, 64, 48, 64),
      "greatb": (176, 96, 32, 48), "nightout": (0, 112, 64, 64), "nightin": (64, 112, 64, 64), "bark": (128, 160, 64, 32), "pad": (208, 128, 48, 48), "green": (176, 144, 32, 16), "cloak": (0, 176, 64, 48), "leaf": (64, 176, 32, 32), "white": (96, 176, 16, 16), "edge": (112, 176, 16, 16)}
S = np.zeros((256, 256, 4)); hx = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), float); mix = lambda a, b, k: a + (b - a) * k; cl = lambda x: max(0., min(1., x))
def ramp(cols, k): return hx(cols[max(0, min(len(cols) - 1, int(cl(k) * len(cols))))])
def noise(w, h, sx, sy, seed): g = np.random.RandomState(seed).rand(-(-h // sy), -(-w // sx)); return np.kron(g, np.ones((sy, sx)))[:h, :w]
def paint(name, f):
    x0, y0, w, h = AT[name]; N = noise(w, h, 2, 2, len(name) * 7 + x0)
    for y in range(h):
        for x in range(w):
            q = f((x + .5) / w, (y + .5) / h, x, y, N[y, x])
            if q is not None: S[y0 + y, x0 + x] = (*q[0], 255 * cl(q[1]))
ROSE = (0xB8466F, 0xD9688C, 0xEE8FA8, 0xF9B4BF, 0xFFD3D2, 0xFFE9DE, 0xFFF7EC); GOLD = (0x7E4A16, 0xA9691E, 0xCF9230, 0xEBB74A, 0xFAD673, 0xFFEFAE); GLASS = (0x5B7FC4, 0x7FB4E6, 0xA8DCF6, 0xD8F3FC, 0xFFFFFF, 0xF3D7F4, 0xD9ABE8); DOWN = (0xC9B3BC, 0xE2D0D2, 0xF3E6E2, 0xFDF6EF, 0xFFFFFF)

def petal(cols, base, tip, gold=False, wide0=.34):
    """a lotus petal: narrow foot, broad belly, clear point; long veins; the tip deeper rose"""
    def f(u, v, x, y, n):
        p = 1 - v; q = u * 2 - 1; w = min(1, wide0 + 1.25 * p) if p < .5 else (1 - ((p - .5) / .5) ** 1.7) ** .95
        if abs(q) > w * .98: return None
        e = w - abs(q); k = mix(base, tip, p ** 1.3); vein = abs((q / max(.2, w)) * 3.5 % 1 - .5) < .10 and p < .86; k += (-.13 if vein else 0) + .10 * (n - .5) + (.12 if abs(q) < .07 else 0); c = ramp(cols, k)
        if e < .10 and p > .2: c = ramp(cols, k - .16)
        if gold and (e < .12 or p > .93): c = ramp(GOLD, .62 + .5 * p)
        return c, .74 + .26 * (1 - p) * (.8 + .2 * n)
    return f
paint("petal", petal(ROSE, .98, .30)); paint("petalb", petal(ROSE, .80, .12)); paint("great", petal(ROSE, 1.0, .34, True)); paint("greatb", petal(ROSE, .72, .08, False))

def feather(cols, pointy, rose):
    def f(u, v, x, y, n):
        p = 1 - v; q = u * 2 - 1
        if p < .10: return (ramp(GOLD, .75), 1) if abs(q) < .22 else None
        w = min(1, .35 + 3.2 * (p - .10)) * ((1 - max(0, (p - .74) / .26) ** pointy) ** .6); q2 = q + .12
        if abs(q) > w: return None
        if (y + int(abs(q) * 7)) % 13 == 0 and abs(q) > .55 * w: return None            # a split in the vane
        barb = ((y + int(abs(q2) * 7)) % 4) < 1; k = .80 - (.20 if barb else 0) + .12 * (n - .5) - .30 * (1 - p) * (p < .4); c = ramp(cols, k)
        if abs(q2) < .13: c = ramp((0xD8B07A, 0xF0D29A), p)
        if p > .80: c = mix(c, hx(rose), .55 * (p - .80) / .20 + .1)
        return c, .82 + .18 * n
    return f
paint("quill", feather(DOWN, 2.2, 0xF6B0A8)); paint("covert", feather(DOWN, 2.6, 0xFFD9A8)); paint("down", lambda u, v, x, y, n: (ramp(DOWN, .62 + .22 * n + (-.24 if (y * 2 + (x // 4) % 2 * 4) % 8 == 0 else 0)), .9 + .1 * n))
def glass(u, v, x, y, n):
    """one facet: long slanting panes in dawn colours, a white edge"""
    p = 1 - v; a = (u * 1.1 + p * 1.7) % 1; k = .12 + .20 * (int(a * 5) / 5) + .5 * p
    if a > .82: k = .62
    if x % 16 in (0, 15): return hx(0xFFFFFF), 1
    c = ramp(GLASS, k); return mix(c, hx(0xFFD9A0), .35 * cl(1 - 3 * p)), .86 + .14 * n
paint("glass", glass)
def trim(u, v, x, y, n):
    """a gold band: two beads and a row of lotus buds between them; it repeats every 16 pixels"""
    X = x % 16 - 7.5
    if y in (0, 15): return ramp(GOLD, .12), 1
    if y in (1, 14): return ramp(GOLD, .95), 1
    if y in (2, 13): return ramp(GOLD, .72 if x % 4 < 3 else .3), 1
    h = (12.5 - y) / 9; w = 4.6 * math.sin(math.pi * cl(h * .8 + .12)) if 0 <= h <= 1 else -1; w2 = 2 * (1 - h)
    if 0 <= h <= 1 and abs(X) < w2: return ramp(GOLD, 1), 1
    if 0 <= h <= 1 and abs(X) < w: return ramp(GOLD, .55 + .3 * h), 1
    return ramp(GOLD, .20 + .1 * n), .92
paint("trim", trim); paint("gold", lambda u, v, x, y, n: (ramp(GOLD, .95 - .55 * v + .18 * (n - .5) - (.25 if x % 16 == 0 else 0)), 1))
def pod(u, v, x, y, n):
    r = math.hypot(u - .5, v - .5) * 2; g = min(math.hypot(u - .5 - .3 * math.cos(a), v - .5 - .3 * math.sin(a)) for a in np.arange(6) * math.tau / 6); g = min(g, math.hypot(u - .5, v - .5)); return (hx(0x9A6A1E) if g < .07 else ramp((0xB9A646, 0xD9C75E, 0xF3E48A), .4 + .4 * n - .3 * (r > .85))), 1
paint("pod", pod); paint("stamen", lambda u, v, x, y, n: None if x % 4 == 3 and v < .7 else (ramp(GOLD, 1 - .3 * v if v > .3 else .62), 1))
paint("roof", lambda u, v, x, y, n: (ramp(GOLD, (.18 if y % 8 == 7 or (x + (y // 8) * 4) % 8 == 0 else .55 + .3 * (1 - (y % 8) / 8)) + .1 * (n - .5)), .95))
def pane(u, v, x, y, n):
    if x in (0, 15) or y in (0, 31) or (x in (7, 8) and 6 < y < 25) or y in (6, 25): return ramp(GOLD, .5 + .3 * (y < 8)), 1
    k = 1 - abs(v - .55) * 1.4; return ramp((0xE98A3C, 0xF8AE4C, 0xFFD27A, 0xFFEDB6), k + .25 * (n - .5)), .95
paint("pane", pane)
def blossom(u, v, x, y, n):
    X, Y = u * 2 - 1, v * 2 - 1; r = math.hypot(X, Y); a = math.atan2(Y, X); q = abs(((a / math.tau * 5) % 1) - .5) * 2; edge = .98 - .42 * q ** 2.6
    if r > edge: return None
    if r < .16: return ramp(GOLD, .9 - r), 1
    if r < .30 and int(a / math.tau * 20) % 2: return ramp(GOLD, .7), 1
    return ramp(ROSE, .30 + .75 * r - .25 * (q > .8) + .1 * (n - .5)), .85 + .15 * n
paint("blossom", blossom)
paint("sun", lambda u, v, x, y, n: (ramp((0xE8731E, 0xF5932A, 0xFDB63C, 0xFFD45C, 0xFFEFA0), .55 + .5 * (n - .35) + .15 * math.sin(u * 18.85 + v * 6)), .92 + .08 * n))
def face(u, v, x, y, n):
    """the upper half of a sleeping sun: a dome of rays round a calm face with closed eyes, gold leaf"""
    X, Y = u * 2 - 1, 1 - v; r = math.hypot(X, Y)
    if r > 1: return ramp(GOLD, .4), 1
    k = .62 + .20 * Y - .18 * abs(X) + .08 * (n - .5); c = ramp(GOLD, k)
    if r > .90: return ramp(GOLD, .30 if int(math.atan2(Y, X) / math.pi * 40) % 2 else .92), 1
    if .84 < r <= .90: return ramp(GOLD, .16), 1
    if r > .70: a = math.atan2(Y, X) / math.pi * 13 % 1; return (ramp(GOLD, .95 if abs(a - .5) < .5 * (.86 - r) / .16 else .38)), 1
    for s in (-1, 1):
        ex = (X * s - .30) / .19; ey = Y - .30
        if abs(ex) < 1:
            lid = -.085 * math.sqrt(1 - ex * ex)
            if abs(ey - lid) < .026: return hx(0x6A3510), 1                              # the closed lid
            if lid - .075 < ey < lid and int((ex + 1) * 4.5) % 2: return hx(0x7A4014), 1     # lashes
            if lid < ey < .10: return ramp(GOLD, .92), 1
        bx = (X * s - .31) / .25
        if abs(bx) < 1 and abs(Y - (.50 + .07 * math.sqrt(1 - bx * bx) - .03 * bx)) < .024: return hx(0x8C5018), 1
        if math.hypot(X * s - .44, Y - .10) < .11: c = mix(c, hx(0xF08A5C), .55)             # warm cheeks
    if abs(X) < .055 and Y < .42: c = ramp(GOLD, .97 if X < .01 else .45)
    if math.hypot(X, (Y - .62) * .7) < .06: return hx(0xF27A8C), 1                          # a rose stone on the brow
    return c, 1
paint("face", face)
paint("raya", lambda u, v, x, y, n: (ramp(GOLD, (.95 if u < .5 else .42) - .28 * v + .08 * (n - .5)), 1)); paint("rayb", lambda u, v, x, y, n: (ramp((0x8C3A2C, 0xB8543A, 0xD97A48, 0xF0A45E, 0xFBC988), (.9 if u < .5 else .45) - .25 * v + .08 * (n - .5)), 1))
def door(u, v, x, y, n):
    """one wing of the gate; the sun rises at its right edge, where the wings meet: relief in gold, rose and blue enamel"""
    if x in (0, 1, 46, 47) or y in (0, 1, 94, 95): return ramp(GOLD, .9 if x in (0, 46) or y in (0, 94) else .35), 1
    if x in (2, 3, 44, 45) or y in (2, 3, 92, 93): return ramp(GOLD, .62 if (x + y) % 6 else 1), 1
    X, Y = (46 - x) / 42, (92 - y) / 88; hor = .36; dx, dy = X, (Y - hor) * 2.1; r = math.hypot(dx, dy)
    if Y > hor:
        if r < .34: return ramp(GOLD, 1.02 - .7 * r + (.0 if r < .29 else -.5)), 1
        a = math.atan2(dy, max(1e-3, dx)); k = (a / (math.pi / 2) * 6.5) % 1; ray = abs(k - .5) < .27
        if r < 1.32 and ray: return ramp(GOLD, .93 - .28 * r + (.1 if k < .5 else -.12)), 1
        sky = ramp((0xF6A880, 0xEE8C8C, 0xC97AA4, 0x8E74B8, 0x5F70B8, 0x44589E), (r - .3) / 1.6 + .1 * (n - .5)); cx, cy = (X - .62) / .30, (Y - .80) / .045
        for ox, oy, s in ((.62, .84, 1), (.80, .70, .8), (.30, .93, .7)):
            if ((X - ox) / (.24 * s)) ** 2 + ((Y - oy) / (.045 * s)) ** 2 + .3 * math.sin(X * 40) < 1: return hx(0xFFE7D6 if Y > oy else 0xF0B8B0), 1
        return sky, .84
    w = math.sin(X * 9 + Y * 30) * .5 + .5; d = (hor - Y) / hor                             # the water under it, with the path of light and two lotus flowers
    for ox, oy, s in ((.66, .18, 1.), (.30, .09, .75)):
        a, b = (X - ox) / (.20 * s), (Y - oy) / (.13 * s)
        if 0 <= b < 1 and abs(a) < 1 and (abs(a * 3 % 1 - .5) < .5 - .5 * b or abs(a) < .3 * (1 - b)): return ramp(ROSE, .35 + .6 * b), 1
        if -.25 < b < 0 and abs(a) < 1.1: return hx(0x4E8A5C), 1
    if X < .10 + .10 * w: return ramp(GOLD, .9 - .3 * d), 1
    return ramp((0x3C5CA0, 0x5078B8, 0x74A0CC, 0xA8C8DC), .25 + .5 * w * (1 - d) + .2 * n), .84
paint("door", door)
paint("skin", lambda u, v, x, y, n: (ramp((0xE7A684, 0xF3BE9A, 0xFBD2B2, 0xFFE3C8), .62 + .3 * (n - .5) - .15 * v), .95))
def silk(u, v, x, y, n):
    """white silk that runs down in folds to a broad gold hem with lotus flowers; the hem is at the bottom"""
    f = .5 + .5 * math.sin(u * math.tau * 4); p = 1 - v
    if y > 61: return ramp(GOLD, .92), 1
    if y > 59: return ramp(GOLD, .35), 1
    if y > 44:
        X = (x % 16) - 7.5; h = (58 - y) / 13; w = 6.2 * math.sin(math.pi * cl(.15 + .75 * h))
        if 0 <= h <= 1 and (abs(X) < w * .35 or abs(abs(X) - w) < 1.1 or abs(abs(X) - w * .62) < .8): return ramp(GOLD, .85 - .3 * (abs(X) > w * .4)), 1
        return ramp((0xE8909C, 0xF3A8AC, 0xFBC0BC), .5 * f + .5 * n), .95
    if y > 42: return ramp(GOLD, .75), 1
    return ramp((0xD8C0D0, 0xEBD8DC, 0xF9ECE6, 0xFFFAF2), .35 + .6 * f + .15 * (n - .5)), .9
paint("silk", silk)
def vault(stars):
    R = np.random.RandomState(4); pts = [(R.randint(3, 61), R.randint(3, 61), R.rand()) for _ in range(46 if stars else 30)]; lines = [(pts[i], pts[i + 1]) for i in range(0, 14, 1) if math.hypot(pts[i][0] - pts[i + 1][0], pts[i][1] - pts[i + 1][1]) < 34][:7 if stars else 5]
    def f(u, v, x, y, n):
        for a, b, s in pts:
            d = abs(x - a) + abs(y - b)
            if d == 0 or d == 1 and s > .55: return hx(0xFFFFFF if d == 0 else 0xFFE6A8), 1
        for (a, b, _), (c, d, _) in lines:
            L = math.hypot(c - a, d - b); q = ((x - a) * (c - a) + (y - b) * (d - b)) / (L * L)
            if 0 < q < 1 and abs((x - a) * (d - b) - (y - b) * (c - a)) / L < .55 and (x + y) % 3: return hx(0x8FA6E6), 1
        k = .5 + .3 * math.sin(u * 5 + 3 * v) * math.cos(v * 7 - u * 2) + .25 * (n - .5) + (0 if stars else .34 * math.exp(-((u - v) * 3.4 + .5 * math.sin(v * 9)) ** 2) - .14); cols = (0x141A48, 0x1C2560, 0x2A347C, 0x443C96, 0x6A4AAC) if stars else (0x141A50, 0x1D2768, 0x2B3684, 0x43409C, 0x6A50B4, 0x9A6CC4)
        return ramp(cols, k), .9 + .1 * n
    return f
paint("nightout", vault(False)); paint("nightin", vault(True))
B1, B2 = noise(64, 32, 12, 1, 3), noise(64, 32, 4, 1, 4)
def bark(u, v, x, y, n):
    k = .18 + .52 * B1[y, x] + .22 * B2[y, x] - (.22 if (y * 5 + (x // 9) * 3) % 11 < 2 else 0); c = ramp((0x3A2430, 0x54343A, 0x704A46, 0x8E6456, 0xAE8268), k); return (mix(c, hx(0x7FA05A), .75) if B1[(y + 9) % 32, (x + 20) % 64] > .82 and y < 14 else c), .9 + .1 * n
paint("bark", bark)
def pad(u, v, x, y, n):
    """a lotus leaf from above: round, a notch, fine ribs from the middle, a pale rim"""
    X, Y = u * 2 - 1, v * 2 - 1; r = math.hypot(X, Y); a = math.atan2(Y, X)
    rib = abs((a / math.tau * 14) % 1 - .5) < .07 / max(.15, r) * .5; k = .45 + .22 * (n - .5) + .15 * r
    if r < .10: return hx(0xD9E8A4), 1
    if r > .90: k = .9
    return ramp((0x2F6B52, 0x3E8460, 0x559E6C, 0x78B87C, 0xA9D494, 0xDCEFB4), k + (.25 if rib else 0)), .9 + .1 * n
paint("pad", pad); paint("green", lambda u, v, x, y, n: (ramp((0x3E8460, 0x559E6C, 0x78B87C, 0xA9D494), .5 + .5 * (n - .5) + (.25 if y % 5 == 0 else 0)), 1))
def cloak(u, v, x, y, n):
    f = .5 + .5 * math.sin(u * math.tau * 6)
    if y > 45: return ramp(GOLD, .95), 1
    if y > 38: return ramp(GOLD, .9 if (x % 8 in (3, 4) and y < 44) or abs((x % 8) - 3.5) + abs(y - 41.5) < 3.2 else .42), 1
    if y < 3: return ramp(GOLD, .85), 1
    return ramp((0xF2A65C, 0xF9BE74, 0xFFD592, 0xFFE8B8, 0xFFF6DA), .30 + .5 * f + .2 * (1 - v) + .1 * (n - .5)), .88 + .12 * f
paint("cloak", cloak)
def leaf(u, v, x, y, n):
    p = 1 - v; q = abs(u * 2 - 1); w = math.sin(math.pi * cl(p * .94 + .03)) ** .7
    if q > w: return None
    return ramp((0x4C7A44, 0x6A9A50, 0x90B962, 0xBAD684), .5 + .3 * (n - .5) + (.3 if q < .1 or abs((p - q * .5) * 6 % 1 - .5) < .1 else 0)), .9
paint("leaf", leaf); paint("white", lambda *a: (hx(0xFFFFFF), 1)); paint("edge", lambda u, v, x, y, n: (ramp((0xE98A2C, 0xFFC04A, 0xFFE28C, 0xFFF8DC), 1.05 - 1.6 * abs(v - .5) + .2 * (n - .5)), 1))

for _ in range(3):                                             # colour runs a little way out under the clear pixels
    a = S[..., 3] > 0; f = a | (S[..., :3].sum(-1) > 0); C = np.zeros_like(S[..., :3]); N = np.zeros((256, 256))
    for dy, dx in ((0, 1), (1, 0), (0, -1), (-1, 0)): g = np.roll(f, (dy, dx), (0, 1)); C += np.roll(S[..., :3], (dy, dx), (0, 1)) * g[..., None]; N += g
    k = ~f & (N > 0); S[k, :3] = C[k] / N[k][:, None]
if __name__ == "__main__": Image.fromarray(S.round().astype(np.uint8), "RGBA").save(os.path.join(sys.argv[1], "magic_kit_graceb.png"))
