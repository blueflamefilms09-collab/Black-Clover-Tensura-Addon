"""All 43 ability icons and the contract book, painted: every shape gets light, shine, edge and shadow. Own drawings. 64 x 64, 12 moving frames.
python tools/paint_icons.py [names]     needs pillow, numpy, scipy"""
import os, sys
os.environ.setdefault("OPENBLAS_NUM_THREADS", "1")
import json, math, random
import numpy as np
from scipy.ndimage import gaussian_filter as blur, maximum_filter, shift as nshift
from PIL import Image, ImageDraw
N, Q = 12, 5; Z = 64 * Q; TAU = 2 * math.pi
sin, cos, pi = math.sin, math.cos, math.pi
GOLD, BONE, STEEL, PAPER = (240, 182, 62), (236, 226, 200), (176, 190, 212), (244, 224, 176)
RED, DRED, ICE, WOOD, SKIN, SKIN2, GHOST, VIOLET = (226, 40, 46), (120, 14, 26), (150, 222, 255), (150, 92, 48), (250, 196, 150), (178, 112, 78), (176, 226, 246), (150, 70, 220)

# ---- masks in a 64 x 64 field
def mask(f): im = Image.new("L", (Z, Z)); f(ImageDraw.Draw(im)); return np.asarray(im, np.float32) / 255
def poly(*v): return mask(lambda d: d.polygon([x * Q for x in v], fill=255))
def line(w, *v):
    def f(d):
        p = [x * Q for x in v]; d.line(p, fill=255, width=max(1, round(w * Q)), joint="curve"); r = w * Q / 2
        for i in range(0, len(p), 2): d.ellipse([p[i] - r, p[i + 1] - r, p[i] + r, p[i + 1] + r], fill=255)
    return mask(f)
def ell(x, y, rx, ry=None): ry = ry or rx; return mask(lambda d: d.ellipse([(x - rx) * Q, (y - ry) * Q, (x + rx) * Q, (y + ry) * Q], fill=255))
def ring(x, y, r, w, ry=None): ry = ry or r; return np.clip(ell(x, y, r, ry) - ell(x, y, r - w, ry - w), 0, 1)
def arc(x, y, r, a, b, w): n = 24; return line(w, *[q for i in range(n + 1) for q in (x + r * cos(a + (b - a) * i / n), y + r * sin(a + (b - a) * i / n))])
def rbox(x, y, x2, y2, r=2): return mask(lambda d: d.rounded_rectangle([x * Q, y * Q, x2 * Q, y2 * Q], r * Q, fill=255))
def turn(pts, a, cx=0, cy=0):
    o = []
    for i in range(0, len(pts), 2): x, y = pts[i] - cx, pts[i + 1] - cy; o += [cx + x * cos(a) - y * sin(a), cy + x * sin(a) + y * cos(a)]
    return o
def curve(*p, n=14):
    """closed smooth outline through points"""
    P = np.array(p, float).reshape(-1, 2); k = len(P); o = []
    for i in range(k):
        a, b, c, d = P[i - 1], P[i], P[(i + 1) % k], P[(i + 2) % k]
        for t in np.arange(n) / n: o += list(.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t ** 3))
    return poly(*o)

class Art:
    def __init__(s, h=Z, w=Z): s.rgb = np.zeros((h, w, 3), np.float32); s.a = np.zeros((h, w), np.float32)
    def over(s, m, col):
        m = np.clip(m, 0, 1); col = np.asarray(col, np.float32); a = m + s.a * (1 - m); s.rgb = (col * m[..., None] + s.rgb * (s.a * (1 - m))[..., None]) / np.maximum(a, 1e-4)[..., None]; s.a = a
    def put(s, m, col, shine=.45, depth=1.0, edge=1.0, shadow=.5, dark=.32):
        """one lit object: light comes from the upper left"""
        if shadow: s.over(nshift(blur(m, 1.0 * Q), (1.4 * Q, 1.1 * Q), order=1) * shadow * (s.a > .02), (6, 0, 4))
        if edge: s.over(maximum_filter(m, size=2 * int(edge * Q * .8) + 1), [c * .16 + 4 for c in col])
        h = blur(m, .7 * Q) * .9 + blur(m, 1.7 * Q) * 1.5 + blur(m, 3.4 * Q) * 1.6; gy, gx = np.gradient(h * depth * Q * 1.5); n = np.sqrt(gx * gx + gy * gy + 1)
        lit = (gx * .55 + gy * .72 + .55) / n; yy = np.linspace(1.1, .86, len(m))[:, None]
        k = np.clip(dark + lit * 1.05, dark * .8, 1.5) * yy; sp = np.clip((gx * .46 + gy * .6 + .75) / n, 0, 1) ** 14 * shine
        c = np.asarray(col, np.float32)[None, None] * k[..., None]; c = c + (255 - c) * sp[..., None]; s.over(m, np.clip(c, 0, 255))
    def flat(s, m, col, a=1.0): s.over(m * a, col)
    def glow(s, m, col, r=2.5, a=.8): s.over(np.clip(blur(m, r * Q) * 1.6, 0, 1) * a, col)
    def out(s, size=64): return Image.fromarray(np.dstack([np.clip(s.rgb, 0, 255), s.a * 255]).astype(np.uint8), "RGBA").resize((size, size) if size else s.a.shape[::-1], Image.LANCZOS)

def seal(name, ult, w):
    c = Art(); ph = random.Random(name).uniform(0, TAU); g = .5 + .5 * sin(w); p = []
    for i in range(72): a = i / 72 * TAU; r = 28.4 + 1.5 * sin(a * 5 + ph) + .8 * sin(a * 3 - ph); p += [32 + r * cos(a), 33 + r * sin(a)]
    if ult:
        c.glow(poly(*p), (255, 30, 30), 2.2, .35 + .3 * g)
        for k in (-1, 1): c.put(curve(*[v for x, y in ((11, 16), (16, 6), (27, 0), (25.5, 9), (20, 17)) for v in (32 + k * x, y + 1)]), BONE, .5)
        c.put(poly(*p), (196 + 40 * g, 20, 34), .7, 1.2); c.put(ell(32, 33, 23.2), (40, 14, 24), .18, .5, .8, 0, .5)
    else: c.put(poly(*p), (204, 34, 38), .75, 1.2); c.put(ell(32, 33, 23.2), (150, 18, 26), .25, .5, .6, 0, .5)
    return c

# ---- small things used often
def coin(c, x, y, r, turned=1.0, col=GOLD):
    k = max(.18, abs(turned)); c.put(ell(x, y, r * k, r), col, .8)
    if k > .5: c.put(ring(x, y, r * .72 * k, r * .13, r * .72), tuple(v * .8 for v in col), .6, 1, 0, 0)
def star(c, x, y, r, col=(255, 250, 220), a=1.0): m = poly(*[v for i in range(8) for v in (x + (r if i % 2 == 0 else r * .2) * cos(i * pi / 4), y + (r if i % 2 == 0 else r * .2) * sin(i * pi / 4))]); c.glow(m, col, 1.4, .7 * a); c.flat(m, (255, 255, 250), a)
def flame(c, x, y, k, w, cols):
    for j, col in enumerate(cols): q = k * (1 - .27 * j); s = 2.2 * sin(w + j); c.put(curve(x, y + 10 * q, x - 9 * q, y + 4 * q, x - 8 * q, y - 4 * q, x - 3 * q + s, y - 9 * q, x + s, y - 19 * q, x + 4 * q, y - 8 * q, x + 9 * q, y - 2 * q, x + 8 * q, y + 5 * q), col, .2, .5, .5 if j == 0 else 0, 0, .7)
def skull(c, x, y, k, col=BONE, eyes=(255, 60, 40), g=1.0):
    T = lambda *v: [(x if i % 2 == 0 else y) + q * k for i, q in enumerate(v)]
    c.put(np.maximum(curve(*T(0, -14, -11, -10, -13, -1, -9, 6, 0, 8, 9, 6, 13, -1, 11, -10)), rbox(*T(-6.5, 4, 6.5, 13), 2 * k)), col, .6)
    for s in (-1, 1): c.flat(curve(*T(s * 2, 0, s * 3.4, -4.4, s * 8.6, -4, s * 9, 1.4, s * 5, 3.4)), (34, 8, 14)); c.glow(ell(x + s * 5.6 * k, y - .5 * k, 1.6 * k), eyes, 1.1, g); c.flat(ell(x + s * 5.6 * k, y - .5 * k, 1.3 * k), (255, 226, 170), g)
    c.flat(poly(*T(0, 2.6, -1.9, 6, 1.9, 6)), (34, 8, 14))
    for t in (-3.4, 0, 3.4): c.flat(line(.8 * k, *T(t, 8.4, t, 12.4)), (70, 44, 40))
def sword(c, x, y, a, L, blade=STEEL, hilt=GOLD):
    T = lambda *v: turn([x + q if i % 2 == 0 else y + q for i, q in enumerate(v)], a, x, y)
    c.put(poly(*T(-2.6, 0, 2.6, 0, 2.2, L - 6, 0, L, -2.2, L - 6)), blade, .9); c.flat(line(.7, *T(0, 1, 0, L - 5)), (110, 120, 144)); c.put(line(3, *T(0, -2, 0, -8)), DRED); c.put(line(3.2, *T(-7, -.5, 7, -.5)), hilt, .8); c.put(ell(*T(0, -10.5), 2.4), hilt, .9)
def note(c, x, y, k, col=GOLD): c.put(np.maximum.reduce([ell(x, y, 3.6 * k, 2.8 * k), line(1.8 * k, x + 2.9 * k, y, x + 2.9 * k, y - 12 * k), line(2.4 * k, x + 2.9 * k, y - 12 * k, x + 7.5 * k, y - 8 * k)]), col, .7)
def ghost(c, x, y, k, w, col=GHOST):
    s = sin(w) * 1.2; c.glow(ell(x, y, 8 * k, 10 * k), col, 2.4, .35); c.put(curve(x, y - 13 * k, x - 8 * k, y - 8 * k, x - 9 * k, y + 4 * k, x - 10 * k + s, y + 13 * k, x - 5 * k, y + 10 * k, x + s, y + 14 * k, x + 5 * k, y + 10 * k, x + 10 * k + s, y + 13 * k, x + 9 * k, y + 4 * k, x + 8 * k, y - 8 * k), col, .4, .8)
    for q in (-1, 1): c.flat(ell(x + q * 3.2 * k, y - 4 * k, 1.5 * k, 2.1 * k), (24, 30, 60))
def page(c, x, y, x2, y2, col=PAPER): c.put(np.maximum.reduce([rbox(x, y, x2, y2, 1), line(4, x - 1, y, x2 + 1, y), line(4, x - 1, y2, x2 + 1, y2)]), col, .35, .7)
def words(c, x, y, x2, rows, gap, w=.9, seed=1, col=(84, 50, 40)):
    R = random.Random(seed)
    for r in range(rows):
        q = x; end = x2 - (R.uniform(2, 7) if r == rows - 1 else 0)
        while q < end - .6: e = min(end, q + R.uniform(1.2, 4.2)); c.flat(line(w, q, y + r * gap, e, y + r * gap), col); q = e + w + .9
def heart(x, y, k): return curve(x, y + 9 * k, x - 9 * k, y, x - 9.4 * k, y - 6 * k, x - 4.6 * k, y - 8.6 * k, x, y - 4.6 * k, x + 4.6 * k, y - 8.6 * k, x + 9.4 * k, y - 6 * k, x + 9 * k, y)

P = {}
def icon(f): P[f.__name__] = f; return f
# ================= the deals themselves =================
def closed_book(c, w, b, ult, x=32, y=33, k=1.0, signed=True):
    """the contract: a thick book with a strap and a wax seal"""
    T = lambda *v: [(x if i % 2 == 0 else y) + q * k for i, q in enumerate(v)]; cov, met = ((58, 20, 34), (196, 60, 70)) if ult else ((132, 74, 38), GOLD)
    c.put(poly(*T(-15, -20, 14, -20, 17, -17, 17, 21, -13, 21, -16, 18)), [v * .7 for v in cov], .4); c.put(poly(*T(-12, 15, 15, 15, 15, 19.6, -12, 19.6)), PAPER, .2, .6, .4, 0)
    for i in range(3): c.flat(line(.5 * k, *T(-11, 16.2 + i * 1.3, 14.6, 16.2 + i * 1.3)), (170, 130, 84))
    c.put(rbox(*T(-16, -21, 14.6, 15.6), 2 * k), cov, .6, 1.1); c.put(rbox(*T(-16, -21, -10.4, 15.6), 1.6 * k), [v * .8 for v in cov], .6)
    c.put(np.clip(rbox(*T(-8, -18, 12, 12.6), 1.6 * k) - rbox(*T(-6.4, -16.4, 10.4, 11), 1 * k), 0, 1), met, .9, 1, .4, 0)
    for X, Y in ((-7.4, -17.4), (11.4, -17.4), (-7.4, 12), (11.4, 12)): c.put(ell(*T(X, Y), 2 * k), met, 1, 1, .4, 0)
    if ult:
        for s in (-1, 1): c.put(curve(*T(2 + s * 3, -10, 2 + s * 9, -13, 2 + s * 7, -18, 2 + s * 4.4, -13.4)), BONE, .7)
    if signed: c.glow(ell(*T(2, -3), 7 * k), (255, 60, 40) if ult else (255, 200, 90), 2, .25 + .35 * b); c.put(poly(*[v for i in range(40) for v in T(2 + (7.4 + .7 * sin(i * TAU / 8)) * cos(i * TAU / 40), -3 + (7.4 + .7 * sin(i * TAU / 8)) * sin(i * TAU / 40))]), (214, 26, 36), .9, 1.2); c.put(curve(*T(-2, -5.6, 2, -6.6, 6, -5.6, 6, 0, 2, 3.4, -2, 0)), STEEL, 1.2, 1.1, .5, .2); c.flat(line(.8 * k, *T(2, -4.6, 2, .8)), (96, 108, 132))
def quill(c, x, y, a, k=1.0, col=(250, 250, 255)):
    T = lambda *v: turn([(x if i % 2 == 0 else y) + q * k for i, q in enumerate(v)], a, x, y); c.put(curve(*T(0, -9, -4.6, -16, -5, -26, 1, -36, 5.4, -26, 4, -16)), col, .5); c.flat(line(.9 * k, *T(0, -6, .6, -33)), (150, 150, 176)); c.put(poly(*T(-1.3, -10, 1.3, -10, .5, 0, -.5, 0)), (60, 40, 44), .5)
@icon
def deal_creation(c, w, b):
    page(c, 14, 20, 42, 54); words(c, 18, 26, 39, 4, 4, 1.2, 8); q = (w / TAU) % 1; c.flat(line(1.8, 18, 46, *[v for i in range(9) for v in (18 + 18 * q * i / 8, 46 + 1.8 * sin(i * 1.6))]), (190, 24, 34)); quill(c, 18 + 18 * q, 46 + sin(q * 14), .62, 1.0); c.put(ell(37, 51, 4), RED, 1, 1.1)
@icon
def contract_book(c, w, b): closed_book(c, w, b, False, 32, 33 + .8 * sin(w), .92)
@icon
def end_deal(c, w, b):
    d = 1.4 + 1.8 * b; tear = [(32, 12), (28, 19), (35, 25), (29, 32), (36, 38), (30, 45), (33, 54)]
    for k in (-1, 1):
        a = .07 * k * (1 + b); side = (14, 54, 14, 12) if k < 0 else (50, 54, 50, 12); m = poly(*turn([v + (k * d if i % 2 == 0 else 0) for i, v in enumerate([q for p in tear for q in p] + list(side))], a, 32, 56)); c.put(m, PAPER, .35, .8); L = Art(); words(L, 18, 20, 47, 6, 4.6, 1.2, 4); c.over(nshift(L.a, (0, k * d * Q), order=1) * m, (96, 56, 44)); h = Art(); h.put(ell(32, 45, 7.6), RED, 1, 1.2); z = np.zeros_like(m); z[:, :32 * Q] = 1; z = z if k < 0 else 1 - z; mv = lambda g: nshift(g * z, (0, k * d * Q), order=1); c.over(mv(h.a), np.dstack([nshift(h.rgb[..., i], (0, k * d * Q), order=1) for i in range(3)]))
@icon
def storage(c, w, b):
    o = 2 + 2.4 * b; c.put(rbox(12, 32, 52, 54, 2), WOOD, .5, 1.1); c.put(poly(12, 32, 52, 32, 49, 27, 15, 27), (40, 20, 16), .2); c.glow(ell(32, 29, 15, 4), (255, 210, 90), 3, .5 + .4 * b)
    for x, y, r in ((22, 29, 4.4), (41, 29.4, 4.4), (31, 26.6, 5)): coin(c, x, y, r)
    c.put(poly(43, 28, 45, 22, 49, 21, 51, 25, 48, 30), (110, 200, 255), 1.2); c.put(rbox(12, 31, 52, 54, 2), WOOD, .5, 1.1)
    c.put(curve(11, 24 - o, 13, 14 - o, 32, 10 - o, 51, 14 - o, 53, 24 - o, 32, 21 - o), (170, 106, 56), .6, 1.1)
    for x in (17, 47): c.put(rbox(x - 2.4, 31, x + 2.4, 54, .6), GOLD, .9); c.put(poly(x - 2.4, 23 - o, x - 2, 13 - o, x + 2, 13 - o, x + 2.4, 23 - o), GOLD, .9)
    c.put(rbox(11, 36, 53, 39.4, .8), GOLD, .9); c.put(rbox(27, 34, 37, 45, 1.6), (255, 208, 92), 1); c.flat(ell(32, 38, 1.7), (60, 26, 10)); c.flat(line(1.4, 32, 38, 32, 42), (60, 26, 10))
@icon
def client_under_contract(c, w, b): # the skill of the one who signed: a hand with a seal burnt into it, on a golden chain
    c.put(curve(22, 34, 23, 28, 41, 28, 43, 36, 41, 46, 37, 56, 26, 56, 23, 46), SKIN, .35, 1.1)
    for x, y, y2 in ((24.6, 32, 17), (30, 30, 11.6), (35.4, 30, 12.6), (40.6, 32, 18)): c.put(line(5, x, y, x + (x - 32) * .14, y2), SKIN, .4, 1, .7, .3)
    c.put(line(5.2, 24, 44, 17.6, 38, 14.6, 31), SKIN, .4, 1, .7, .3); c.glow(ell(32.6, 39, 6), (255, 60, 30), 2, .5 + .5 * b); c.put(ell(32.6, 39, 6), RED, 1, 1.2); c.put(curve(29.6, 37, 32.6, 36, 35.6, 37, 35.4, 41, 32.6, 43.4, 29.8, 41), STEEL, 1.2, 1.1, .5, 0)
    for i in range(6): x = 19 + i * 5.2; y = 52 + 1.8 * cos((i - 2.5) * .9) + .6 * sin(w); c.put(ring(x, y, 3.8, 1.5, 2.5) if i % 2 == 0 else line(2, x - 2.2, y, x + 2.2, y), GOLD, .9)

# ================= Silver Tongue =================
@icon
def handshake(c, w, b):
    d = 1.2 * sin(w); D = lambda *v: [q + (d if i % 2 else 0) for i, q in enumerate(v)]
    c.put(line(11, *D(10, 25, 25, 32)), SKIN, .3); c.put(line(11, *D(54, 25, 40, 32)), SKIN2, .3)
    c.put(curve(*D(22, 26, 32, 25, 42, 31, 44, 38, 36, 43, 26, 39, 20, 33)), SKIN2, .3)
    for x, y in ((24, 35), (27.6, 38.6), (31.8, 41.4), (36, 43)): c.put(line(5.2, *D(x + 8, y - 7, x, y)), SKIN, .35, 1, .7, .35)
    c.put(line(5.6, *D(22, 28, 31, 25.5, 37, 29)), SKIN, .35, 1, .8)
    c.put(line(6, *D(13, 18.5, 8, 29)), (44, 74, 150)); c.put(line(6, *D(51, 18.5, 56, 29)), (50, 46, 58)); c.put(line(2.4, *D(17.4, 20.6, 12.4, 31)), (245, 245, 245)); c.put(line(2.4, *D(46.6, 20.6, 51.6, 31)), (245, 245, 245)); star(c, 33, 14, 3 + 3 * b, (255, 220, 120), .5 + .5 * b)
@icon
def gag_clause(c, w, b):
    up = curve(11, 33, 18, 26, 26, 21.5, 32, 25, 38, 21.5, 46, 26, 53, 33, 42, 34, 32, 34, 22, 34); lo = curve(11, 33, 20, 41, 32, 46, 44, 41, 53, 33, 42, 35, 32, 35.5, 22, 35)
    c.put(lo, (236, 70, 84), .8); c.put(up, (214, 46, 64), .6); c.put(line(4.6, 12, 33.4, 52, 33.4), (52, 40, 48), .2)
    for i in range(11): c.put(rbox(12 + i * 3.7, 30.6 if i % 2 else 33.2, 14.6 + i * 3.7, 33.4 if i % 2 else 36, .5), GOLD, .8, 1, .4, 0)
    x = 41 + 3 * sin(w); c.put(rbox(x - 3, 29.4, x + 3, 37.4, 1.4), (255, 208, 92), .9); c.put(ring(x, 43 + .5 * sin(w), 4, 1.8, 5.4), (255, 208, 92), .9)
@icon
def small_print(c, w, b):
    page(c, 16, 13, 43, 53); c.flat(line(2, 21, 18.6, 37, 18.6), (150, 30, 36)); words(c, 19, 23, 41, 13, 2.2, .75, 3)
    x, y = 39 + 2.4 * sin(w), 37 + 2.4 * cos(w); c.put(line(5, x + 7, y + 7, x + 14.5, y + 14.5), WOOD, .6); c.flat(ell(x, y, 10.5), (252, 240, 206)); L = Art(); words(L, x - 8, y - 5, x + 8, 3, 5, 1.9, 5, (120, 20, 30)); c.over(L.a * ell(x, y, 10), L.rgb); c.flat(ell(x, y, 10.5), (170, 220, 255), .14); c.put(ring(x, y, 12, 2.4), GOLD, .9); c.flat(arc(x, y, 7.6, 3.5, 4.5, 1.5), (255, 255, 255), .8)
@icon
def collection(c, w, b):
    s = 1.2 * sin(w)
    for i in range(5):
        x, y = 15 + i * 6.4 + s, 17 + i * 5.2 + s; E = lambda rx, ry: poly(*turn([v for k in range(28) for v in (x + rx * cos(k * TAU / 28), y + ry * sin(k * TAU / 28))], .68, x, y))
        c.put(np.clip(E(5.6, 3.7) - E(3, 1.3 if i % 2 == 0 else .2), 0, 1), GOLD if i % 2 == 0 else (214, 150, 40), .9)
    x, y = 45 + s, 41 + s; c.put(line(4, x - 1, y - 2, x + 3, y + 4, x + 1, y + 10, x - 6, y + 12, x - 12, y + 8), STEEL, .9); c.put(poly(x - 15.5, y + 11, x - 12.8, y + 2, x - 7.5, y + 8.5), STEEL, .9)
@icon
def instalments(c, w, b):
    o = .7 + .9 * b; D = ell(32, 33, 18); R = ring(32, 33, 14, 1.8); X = [13, 24, 32, 40, 51]
    sign = np.maximum(line(2.6, 32, 23, 32, 43), line(2.4, 37.6, 27, 34, 25.4, 29, 25.6, 26.4, 28.6, 28.6, 31.8, 35.4, 34, 37.6, 37.4, 35, 40.6, 30, 40.8, 26.2, 39))
    for i in range(4): # one coin, cut into four parts
        dx, dy = (i - 1.5) * o * 1.5, (-1 if i % 2 else 1) * o; cut = mask(lambda d: d.rectangle([X[i] * Q, 0, X[i + 1] * Q, Z], fill=255)); mv = lambda m: nshift(m * cut, (dy * Q, dx * Q), order=1)
        c.put(mv(D), GOLD, .8, 1.1, .8, .5); c.put(mv(R), (206, 142, 38), .5, 1, 0, 0); c.flat(mv(sign), (134, 70, 18))
@icon
def loan(c, w, b):
    c.put(curve(30, 23, 20, 29, 13, 40, 14, 51, 24, 54, 36, 54, 45, 51, 46, 40, 39, 29), (176, 120, 66), .35, 1.1); c.put(curve(30, 22, 22, 12, 28, 14, 31, 11, 34, 14, 39, 12, 33, 22), (196, 140, 80), .35); c.put(line(3.2, 23.6, 23, 36.4, 23), RED, .7)
    coin(c, 30, 40, 7.4); c.flat(line(1.9, 30, 35.6, 30, 44.4), (140, 78, 20)); c.flat(line(1.7, 33, 37.4, 28, 37.4, 28, 40, 32, 40, 32, 42.8, 27, 42.8), (140, 78, 20))
    for x, y in ((47, 51), (47.6, 47.6), (46.6, 44.2)): c.put(ell(x, y, 6.6, 2.8), GOLD, .9)
    coin(c, 47, 30 - 7 * abs(sin(w / 2)), 4.6, cos(w))
@icon
def honeyed_words(c, w, b):
    c.put(np.maximum(rbox(10, 15, 54, 45, 9), poly(17, 41, 31, 43, 15, 56)), (252, 244, 222), .5); s = 2 * sin(w); H = (250, 170, 20)
    c.put(np.maximum.reduce([rbox(10, 15, 54, 24, 8), rbox(10, 20, 54, 25, 1)] + [line(q, x, 23, x, 23 + l) for x, l, q in ((16.5, 9 + s, 5), (26, 5 - s, 4.4), (36, 13 + s, 5.6), (47, 7 - s, 5))]), H, 1.0, 1.1)
    c.put(ell(36, 44 + 1.5 * s, 2.4, 3), H, 1)
    for x in (22, 29, 43): c.flat(ell(x, 37.6, 2.1), (90, 40, 20))
def eye(c, x, w, lid=(96, 24, 28), iris=GOLD, slit=False):
    c.put(curve(8, 33, 19, 22, 32, 18, 45, 22, 56, 33, 45, 43, 32, 47, 19, 43), (250, 244, 232), .3, .7); c.put(ell(x, 32.6, 10.5), iris, .5)
    for i in range(16): a = i * TAU / 16; c.flat(line(.8, x + 5 * cos(a), 32.6 + 5 * sin(a), x + 9.4 * cos(a), 32.6 + 9.4 * sin(a)), [v * .6 for v in iris])
    c.flat(ell(x, 32.6, 2.4, 9) if slit else ell(x, 32.6, 5), (24, 10, 14)); c.flat(ell(x - 3, 29, 2.3), (255, 255, 255)); c.put(line(3, 8, 33, 19, 22, 32, 18, 45, 22, 56, 33), lid, .5)
@icon
def read_the_room(c, w, b):
    eye(c, 32 + 4.5 * sin(w), w)
    for k in (-1, -.35, .35, 1): c.put(line(2, 32 + 12 * k, 20 + 1.6 * abs(k), 32 + 16 * k, 12 + 3.4 * abs(k)), (96, 24, 28), .3)
@icon
def witness(c, w, b):
    y = 1.4 * sin(w); ghost(c, 30, 35 + y, 1.45, w); c.put(line(1.6, 41, 33 + y, 50, 17 + y), BONE, .5); c.put(curve(44, 28 + y, 43, 20 + y, 50, 10 + y, 55, 9 + y, 53, 18 + y), (250, 250, 255), .4); c.put(rbox(33, 39 + y, 49, 52 + y, 1.5), WOOD, .4); c.put(rbox(35, 40.6 + y, 47, 50.4 + y, .6), PAPER, .2); words(c, 37, 43 + y, 46, 3, 2.6, .8, 2)
@icon
def poker_face(c, w, b):
    for a, f in ((-.34, RED), (.34, (20, 16, 24))):
        c.put(poly(*turn((20, 12, 44, 12, 44, 48, 20, 48), a, 32, 48)), (250, 246, 236), .3, .6); X, Y = turn((23.6 if a < 0 else 40.4, 17.5), a, 32, 48); c.flat(poly(X, Y - 3, X + 2.5, Y, X, Y + 3, X - 2.5, Y), f)
    c.put(curve(32, 17, 21, 20, 18, 32, 22, 44, 32, 53, 42, 44, 46, 32, 43, 20), (244, 240, 240), .7, 1.1)
    for s in (-1, 1): c.flat(curve(32 + s * 3, 33, 32 + s * 7, 28.6, 32 + s * 11, 32, 32 + s * 7, 35), (26, 12, 22)); c.flat(ell(32 + s * 7 + 1.6 * sin(w), 32, 1.5), (255, 206, 90)); c.put(line(1.6, 32 + s * 3.4, 27 - s * 1.2, 32 + s * 10.5, 25.6 - s), (60, 30, 44), .2, 1, 0, 0)
    c.flat(line(1.9, 26.5, 44, 37.5, 44), (190, 24, 44)); c.put(poly(39, 35.6, 41.2, 39, 39, 42.4, 36.8, 39), RED, .8, 1, .4, 0)
# ================= Mephisto: War =================
@icon
def default(c, w, b):
    y = 2.4 * sin(w); page(c, 17, 37, 47, 53); words(c, 20, 41, 44, 4, 3, 1, 4); c.glow(line(2, 32, 46, 24, 51, 20, 49), RED, 2, b)
    for v in ((25, 49, 22, 47), (40, 50, 43, 47), (33, 53), (27, 41), (38, 41)): c.flat(line(1.2, 32, 45, *v), (150, 10, 24))
    sword(c, 32, 20 + y, 0, 25)
@icon
def debt_collector(c, w, b):
    s = 1.2 * sin(w); c.put(line(2.8, 48, 12 + s, 43, 56 + s), WOOD, .6); c.put(curve(50, 13 + s, 38, 5 + s, 22, 8 + s, 11, 19 + s, 24, 14 + s, 37, 14 + s, 48, 20 + s), STEEL, 1.0)
    c.put(curve(28, 17, 18, 24, 15, 38, 10, 55, 28, 57, 45, 55, 40, 38, 38, 24), (116, 16, 34), .35, 1.1); c.flat(curve(28, 22, 21, 28, 20, 38, 28, 45, 36, 38, 35, 28), (14, 4, 10))
    for k in (-1, 1): c.put(curve(28 + k * 8, 24, 28 + k * 13, 18, 28 + k * 12, 10, 28 + k * 17.5, 16, 28 + k * 16, 25, 28 + k * 11, 28), BONE, .6); m = poly(28 + k * 1.8, 34.5, 28 + k * 6.6, 31, 28 + k * 5.6, 35.6); c.glow(m, (255, 60, 20), 1.6, .7 + .3 * b); c.flat(m, (255, 214, 110))
    c.put(line(4.4, 40, 40 + s, 48, 37 + s), BONE, .5); coin(c, 28, 49, 3.6)
@icon
def liquidate(c, w, b):
    s = 2 * sin(w); c.glow(ell(32, 34, 16), (255, 120, 20), 3, .5 + .2 * b)
    c.put(np.maximum.reduce([ell(32, 28, 16)] + [line(q, x, 32, x, y) for x, y, q in ((20, 45 + s, 5.6), (27.5, 52 - s, 6), (36, 47 + s, 5), (43.4, 42 - s, 5.6))]), GOLD, 1, 1.1); c.put(ring(32, 27, 11.5, 2), (214, 140, 30), .7, 1, 0, 0); skull(c, 32, 26.5, .52, (255, 214, 110), (190, 60, 10), .8)
    c.put(ell(27.5, 56 - .4 * s, 8, 2), GOLD, .9); c.put(ell(36, 53 + s, 1.9, 2.5), GOLD, 1)
@icon
def asset_freeze(c, w, b):
    c.glow(ell(32, 33, 17), (70, 170, 255), 4, .55 + .2 * b); r = w / 6; H = lambda k: poly(*[v for i in range(6) for v in (32 + k * cos(i * TAU / 6 + r), 33 + k * sin(i * TAU / 6 + r))])
    for i in range(6):
        a = i * TAU / 6 + r - pi / 2; L = lambda p, a2, l, wd: line(wd, 32 + p * cos(a), 33 + p * sin(a), 32 + p * cos(a) + l * cos(a + a2), 33 + p * sin(a) + l * sin(a + a2)); m = [L(0, 0, 20, 2.8)]
        for p, l in ((7.5, 5), (12, 6.6), (16.4, 4)): m += [L(p, k * pi / 3.2, l, 1.9) for k in (-1, 1)]
        c.put(np.maximum.reduce(m), ICE, 1, 1.2, .7, .4, .5)
    c.put(H(6), (210, 244, 255), 1, 1.2, .7); c.put(H(3), (90, 170, 240), .9, 1, 0, 0); star(c, 45, 19, 2 + 3 * b, (200, 240, 255), b); star(c, 18, 45, 5 - 3 * b, (200, 240, 255), 1 - b)
@icon
def hostile_takeover(c, w, b):
    g = 1.5 * sin(w); c.glow(ell(32, 40, 18, 12), (255, 60, 30), 3, .35 + .25 * b); c.put(poly(15, 50, 11, 25, 22, 35, 32, 19, 42, 35, 53, 25, 49, 50), GOLD, .9, 1.1); c.put(rbox(14, 44, 50, 52, 1.6), (250, 200, 80), .9)
    for x, y in ((11, 24), (32, 18), (53, 24)): c.put(ell(x, y, 3), RED, 1.2)
    for x, col in ((24, RED), (32, (60, 130, 240)), (40, RED)): c.put(ell(x, 48, 2.6), col, 1.2, 1, .5, 0)
    for k in (-1, 1): # a clawed hand takes it from each side
        for i in range(3): X = lambda v: 32 + k * (v + g * .6); y = 34.5 + i * 7; c.put(line(5.4, X(27), y + 1.5, X(20), y - 1, X(14.6), y + 1), (74, 26, 48), .7, 1.2); c.put(poly(X(16), y - 1.8, X(15.4), y + 3.6, X(6.6), y + 4.6), BONE, .9)
@icon
def blackmail(c, w, b):
    c.put(rbox(10, 23, 50, 50, 2), PAPER, .35, .8); c.flat(line(1.3, 11, 49, 25, 36.5), (170, 128, 80)); c.flat(line(1.3, 49, 49, 35, 36.5), (170, 128, 80)); c.put(poly(10, 23, 50, 23, 30, 41), (232, 206, 150), .4, 1, .8, .5)
    c.put(poly(*[v for i in range(20) for v in (30 + (7 + .7 * (i % 2)) * cos(i * TAU / 20), 40 + (7 + .7 * (i % 2)) * sin(i * TAU / 20))]), RED, .9); skull(c, 30, 39, .34, (255, 200, 180), (90, 0, 10), 0)
    s = .6 * sin(w); sword(c, 48 + s, 18 - s, .72, 21, (210, 216, 232), (90, 70, 90)); c.put(curve(35.5, 34, 33, 37.5, 35.6, 40 + b * 2, 37.6, 37), (190, 10, 24), 1)
@icon
def marionette(c, w, b):
    s = sin(w); k = 2.4 * s; c.put(line(4.4, 13, 12 - k * .6, 51, 12 + k * .6), WOOD, .6); c.put(line(4.4, 32, 6, 32, 18), (176, 110, 58), .6); hands = ((17, 38 - 3 * s), (47, 38 + 3 * s)); kn = ((25 - k * .4, 49), (39 - k * .4, 49))
    for (x, y), (X, Y) in (((15, 12), hands[0]), ((49, 12), hands[1]), ((28, 14), (30, 22)), ((36, 14), (34, 22)), ((23, 12), kn[0]), ((41, 12), kn[1])): c.flat(line(.75, x, y, X, Y), (255, 226, 190), .9)
    c.put(curve(32, 32, 25, 34, 26, 44, 32, 46, 38, 44, 39, 34), (190, 30, 44), .6)
    for (x, y), q in zip(hands, (-1, 1)): c.put(line(3.4, 32 + q * 6, 35, 32 + q * 11, 40 - q * s * .5, x, y), (232, 190, 140), .5); c.put(ell(x, y, 2.6), BONE, .6)
    for (x, y), q in zip(kn, (-1, 1)): c.put(line(3.6, 32 + q * 3, 44, x, y, x - k * .5, 57), (232, 190, 140), .5); c.put(ell(x - k * .5 + q * 1.4, 57.4, 3.4, 2), (60, 30, 40), .5)
    c.put(ell(32, 27, 7), (244, 208, 160), .6); c.flat(line(1, 29, 30, 32, 31.4, 35, 30), (150, 20, 30)); c.put(curve(25, 24, 27, 18, 32, 17, 37, 18, 39, 24, 32, 21.6), (70, 26, 34), .4)
    for q in (-1, 1): c.flat(ell(32 + q * 2.7, 26.4, 1.3), (20, 10, 20))
@icon
def exchange(c, w, b):
    c.put(heart(21, 31, 1 + .08 * sin(w)), RED, 1, 1.2); c.put(heart(44, 37, 1 - .08 * sin(w)), (92, 72, 110), .8, 1.2); c.flat(line(1.2, 44, 30, 42, 35, 46, 38, 43, 43), (24, 14, 34))
    for k, x, y in ((1, 34, 17), (-1, 31, 52)): c.put(line(3.2, x - k * 13, y + k * 1.5, x - k * 4, y - k * 1.6, x + k * 8, y), GOLD, .9); c.put(poly(x + k * 7, y - 5.4, x + k * 15.5 + sin(w), y + k * 1.4, x + k * 7, y + 5.4), GOLD, .9)
@icon
def forged_signature(c, w, b):
    page(c, 12, 38, 52, 54); pts = [(16 + i * 1.2, 46 - 4 * abs(sin(i * .8)) * (1 + .4 * sin(i * 1.7))) for i in range(int(6 + 18 * w / TAU))]; c.flat(line(1.6, *[v for q in pts for v in q]), (160, 14, 28)); x, y = pts[-1]
    T = lambda *v: [(x if i % 2 == 0 else y) + q for i, q in enumerate(v)]; c.put(line(1.8, *T(0, 0, 6, -12)), (250, 220, 150), .6); c.put(curve(*T(4, -9, 4, -20, 10, -31, 20, -38, 21, -27, 16, -16, 9, -9)), (186, 30, 50), .7, 1.1); c.flat(line(1, *T(5, -10, 12, -23, 19, -35)), (255, 206, 180))
    for i in range(4): c.flat(line(.8, *T(8 + i * 2.6, -15 - i * 5, 14 + i * 2, -17 - i * 5)), (96, 8, 24))
@icon
def clerks(c, w, b):
    ghost(c, 17, 30 + sin(w), .82, w, (140, 190, 224)); ghost(c, 47, 30 - sin(w), .82, w + 2, (140, 190, 224)); y = .8 * sin(w); ghost(c, 32, 33 + y, 1.22, w); c.flat(line(1, 31, 28.2 + y, 33, 28.2 + y), GOLD)
    for q in (-1, 1): c.put(ring(32 + q * 4.4, 28.2 + y, 4.1, 1.2), GOLD, .9, 1, .4, 0); X = lambda v: 32 + q * v; c.put(poly(X(20), 45, X(1), 48, X(1), 58, X(20), 55), (150, 26, 40), .4); c.put(poly(X(18), 43.4, X(.4), 46.6, X(.4), 55.6, X(18), 52.6), PAPER, .2); [c.flat(line(.9, X(15), 46.2 + i * 2.6, X(3.4), 48.4 + i * 2.6), (96, 60, 50)) for i in range(3)]
# ================= Mephisto: Law =================
@icon
def court(c, w, b):
    c.put(rbox(11, 50, 53, 55, 1), BONE, .4); c.put(rbox(14, 46, 50, 51, 1), BONE, .4); c.flat(rbox(17, 29, 47, 46, .5), (40, 6, 14)); c.glow(rbox(28, 33, 36, 46, 2), (255, 50, 30), 3, .6 + .4 * b); c.flat(rbox(28.6, 34, 35.4, 46, 2), (255, 180, 90))
    for x in (17.4, 25, 39, 46.6): c.put(rbox(x - 2.6, 29, x + 2.6, 46.5, .8), (246, 236, 212), .5, 1.2)
    c.put(rbox(13, 25.6, 51, 30, 1), BONE, .4); c.put(poly(10, 26, 32, 11, 54, 26), (246, 236, 212), .5); skull(c, 32, 20.2, .36, (214, 190, 160), (255, 60, 30), 1)
@icon
def ironclad(c, w, b):
    S = curve(32, 14, 22, 18, 17.4, 18, 17.6, 30, 22.4, 41, 32, 49.6, 41.6, 41, 46.4, 30, 46.6, 18, 42, 18)
    c.put(curve(32, 9, 20, 14, 13, 14, 13, 30, 19, 44, 32, 55, 45, 44, 51, 30, 51, 14, 44, 14), GOLD, .9); c.put(S, (126, 140, 164), 1, 1.1); c.put(line(4, 32, 15, 32, 48), (160, 172, 194), .9); c.put(line(4, 18, 28, 46, 28), (160, 172, 194), .9)
    for x, y in ((21, 21), (43, 21), (25.5, 39), (38.5, 39)): c.put(ell(x, y, 1.6), (220, 226, 240), 1, 1, .4)
    c.put(ell(32, 28, 6.6), RED, 1); c.put(line(2, 29, 28, 31.4, 30.6, 35.4, 25.4), (255, 226, 170), .5, 1, 0, 0); x = 16 + 38 * (w / TAU); c.flat(poly(x, 12, x + 4, 12, x - 4, 50, x - 8, 50) * S, (255, 255, 255), .35)
@icon
def null_and_void(c, w, b):
    page(c, 16, 14, 48, 52); words(c, 20, 19, 45, 11, 3, 1, 8); H = poly(*[v for i in range(22) for v in (32 + (11 + 1.6 * sin(i * 2.4)) * cos(i * TAU / 22), 33 + (11 + 1.6 * cos(i * 3.1)) * sin(i * TAU / 22))]); c.glow(H, (255, 120, 30), 1.6, .8); c.flat(H, (18, 4, 26))
    for j in range(3): c.over(line(1.6, *[v for i in range(16) for v in (32 + (10 - i * .6) * cos(w + j * TAU / 3 + i * .24), 33 + (10 - i * .6) * sin(w + j * TAU / 3 + i * .24))]) * H * .9, (170, 80, 255))
    for v in ((14, 15, 25, 26), (39, 40, 50, 51), (50, 15, 39, 26), (25, 40, 14, 51)): c.put(line(4.6, *v), RED, .9)
    c.glow(ell(32, 33, 3), (190, 90, 255), 2, .5 + .4 * b); c.flat(ell(32, 33, 2.2), (240, 220, 255))
@icon
def counteroffer(c, w, b):
    s = 1.2 * sin(w); sword(c, 45 + s, 45 + s, pi - .74, 38, (226, 196, 196), (150, 30, 44)); sword(c, 19 - s, 45 + s, pi + .74, 38); c.glow(ell(32, 31, 5), (255, 170, 50), 3, .5 + .5 * b); star(c, 32, 31, 6 + 6 * b, (255, 190, 80))
    for a in (-.5, -1.57, -2.64, 1.57): c.flat(line(1.1, 32 + 9 * cos(a), 31 + 9 * sin(a), 32 + (11 + 4 * b) * cos(a), 31 + (11 + 4 * b) * sin(a)), (255, 226, 130))
@icon
def insurance(c, w, b):
    s = .5 * sin(w); c.put(line(2.6, 32, 12, 32, 50, 34, 54, 38.6, 54, 40, 50), WOOD, .7); X = [10, 19, 27.5, 36.5, 45, 54]
    dome = lambda a: [v for k in range(11) for v in (32 + (a - 32) * sin(k / 10 * pi / 2), 31 + s - 20 * cos(k / 10 * pi / 2))]
    for i in (0, 4, 1, 3, 2):
        x, x2 = X[i], X[i + 1]; l, r = dome(x), dome(x2); rr = [v for k in range(10, -1, -1) for v in r[2 * k:2 * k + 2]]; c.put(poly(*l, (x + x2) / 2, 27.6 + s, *rr), RED if i % 2 == 0 else (250, 236, 214), .6, 1, .7, .2)
    c.put(line(2.2, 32, 8 + s, 32, 12 + s), GOLD, .8); c.put(heart(23, 43, .62 + .05 * sin(w)), (255, 70, 90), 1)
    for i, x in enumerate((8, 56, 14, 51)): c.put(ell(x, 8 + 16 * ((w / TAU + i * .3) % 1), 1.1, 2), (120, 190, 255), 1, 1, .3, 0)
@icon
def rewrite(c, w, b):
    c.put(ell(33, 35, 16), GOLD, .9); c.put(ell(33, 35, 13), (250, 240, 214), .3, .6)
    for i in range(12): a = i * TAU / 12; c.flat(line(1.2 if i % 3 else 1.9, 33 + 10 * cos(a), 35 + 10 * sin(a), 33 + 11.6 * cos(a), 35 + 11.6 * sin(a)), (70, 34, 30))
    for a, l, q in ((-w - pi / 2, 9.6, 2), (-pi / 3 - w / 12 - pi / 2, 6, 2.6)): c.put(line(q, 33, 35, 33 + l * cos(a), 35 + l * sin(a)), (40, 18, 26), .3, 1, 0)
    c.put(ell(33, 35, 2), RED, .9, 1, .3, 0); c.put(arc(33, 35, 21, -2.5, -.2, 3.6), RED, .9); x, y = 33 + 21 * cos(-2.5), 35 + 21 * sin(-2.5); c.put(poly(x - 5.4, y - 3.8, x + 6, y - 1, x - 3.4, y + 8), RED, .9)
@icon
def surrender(c, w, b):
    c.put(line(3.4, 16, 57, 20, 8), WOOD, .7); c.put(ell(20.2, 7.4, 3), GOLD, .9); n = 12; f = lambda i, y: (20.5 + i * 2.9, y + 2.4 * sin(i * .62 - w) * (i / n) + .25 * i)
    F = poly(*[v for i in range(n + 1) for v in f(i, 11)], *[v for i in range(n, -1, -1) for v in (f(i, 35)[0] - 1.8, f(i, 35)[1])]); c.put(F, (250, 248, 244), .4, .7); c.over(F * np.clip(np.sin(np.linspace(0, 64, Z)[None, :] * .215 - w - 1.4), 0, 1) * .3, (96, 96, 130)); skull(c, 37, 24.6 + 1.2 * sin(3.4 - w), .5, (226, 216, 214), (190, 20, 34), .4 + .5 * b)
@icon
def last_bargain(c, w, b): c.glow(ell(32, 32, 14), (255, 30, 30), 4, .35 + .25 * b); skull(c, 32, 28, 1.42, BONE, (255, 50, 30), .6 + .4 * b); c.flat(line(1, 37, 10, 35, 15, 38, 18, 36, 22), (120, 90, 80)); coin(c, 32, 47.6, 6.4); c.flat(line(1.6, 32, 44.4, 32, 50.8), (140, 78, 20))


# ================= Mephisto: Stage =================
@icon
def conduct(c, w, b):
    a = .34 * sin(w); tip = turn((48, 13), a, 24, 46)
    for i in range(5): c.glow(ell(*turn((48, 13), a - .16 * (i + 1) * (1 if cos(w) > 0 else -1), 24, 46), 2.4 - i * .35), (255, 150, 60), 1.2, .5 - i * .09)
    c.put(poly(*turn((24.8, 43, 27.4, 45, 49, 13.4, 47.6, 12.2), a, 24, 46)), BONE, .9); star(c, *tip, 4 + 2 * b, (255, 220, 130)); c.put(line(9, 9, 59, 17, 50.6), (34, 26, 38), .4); c.put(line(9.4, 15.6, 52, 18, 49.6), (250, 250, 250), .4)
    c.put(curve(17, 40, 25, 38, 32, 41, 31, 49, 24, 54, 16, 51), (252, 250, 248), .5, 1.1)
    for i in range(3): c.put(line(4, 24 + i * 1.2, 41 + i * 3.4, 30.4 + i * .4, 43 + i * 3.2), (252, 250, 248), .5, 1, .5, .3)
    c.put(line(4.2, 20, 41, 26, 37.6), (252, 250, 248), .5, 1, .6); note(c, 15, 27 + 2 * sin(w), .9); note(c, 45, 41 - 2 * sin(w), 1)
@icon
def encore(c, w, b):
    for k, col in ((0, GOLD), (pi, RED)): a = k + .25 * sin(w); c.put(arc(32, 33, 18, a + .5, a + 2.75, 4.2), col, .9); e = a + 2.85; x, y = 32 + 18 * cos(e), 33 + 18 * sin(e); c.put(poly(*turn((x - 6.4, y - 3, x + 6.4, y - 3, x, y + 7), e, x, y)), col, .9)
    note(c, 29, 40, 1.35, (255, 236, 200))
@icon
def grand_finale(c, w, b):
    c.glow(rbox(14, 14, 50, 46, 3), (255, 70, 30), 4, .35 + .3 * b)
    for i, h in enumerate((26, 19, 12.5, 8, 12.5, 19, 26)): x = 14 + i * 6; y = h + .8 * sin(w + i); c.put(poly(x - 2.4, y, x + 2.4, y, x + 2.4, 42, x, 46, x - 2.4, 42), GOLD if i % 2 else (255, 214, 120), 1, 1.2); c.flat(poly(x - 1.5, 38, x + 1.5, 38, x, 35), (70, 24, 14)); c.put(ell(x, y, 2.4, 1), (90, 40, 20), .2, 1, .4, 0); c.glow(ell(x, y - 4 - 2 * b, 1.4), (255, 190, 90), 1.2, max(0, sin(w + i * 1.3)))
    c.put(rbox(9, 45, 55, 56, 1.6), (112, 26, 34), .5); c.put(rbox(12, 47.6, 52, 52.6, .6), (250, 246, 236), .3)
    for i in range(1, 10): c.flat(line(.5, 12 + i * 4, 48, 12 + i * 4, 52.4), (90, 70, 70)); i not in (3, 7) and c.flat(rbox(11 + i * 4, 47.6, 13 + i * 4, 50.6, .3), (24, 12, 20))
@icon
def house_wins(c, w, b):
    c.put(ell(32, 33, 22), WOOD, .6); c.put(ring(32, 33, 22, 2.4), GOLD, .9); r = w / 8
    for i in range(16): a = i * TAU / 16 + r; c.flat(poly(32, 33, *[v for k in range(5) for v in (32 + 18 * cos(a + k * TAU / 64), 33 + 18 * sin(a + k * TAU / 64))]), (206, 26, 38) if i % 2 else (26, 18, 26))
    for i in range(16): a = i * TAU / 16 + r; c.flat(line(.6, 32, 33, 32 + 18 * cos(a), 33 + 18 * sin(a)), (250, 206, 110))
    c.put(ring(32, 33, 18.6, 1.4), GOLD, .9, 1, .3, 0); c.put(ell(32, 33, 10.5), (120, 66, 32), .6); c.put(ell(32, 33, 6), GOLD, 1)
    for i in range(4): a = i * pi / 2 + r * 4; c.put(line(2, 32, 33, 32 + 8.6 * cos(a), 33 + 8.6 * sin(a)), GOLD, .9, 1, .5, .2); c.put(ell(32 + 8.8 * cos(a), 33 + 8.8 * sin(a), 1.8), (255, 220, 120), 1, 1, .4, 0)
    c.put(ell(32 + 15 * cos(-w), 33 + 15 * sin(-w), 2.8), (255, 255, 255), 1.2)
@icon
def true_form(c, w, b):
    for k in (-1, 1):
        c.put(curve(*[v for x, y in ((6, 25), (13, 22), (18, 13), (14, 3), (24, 11), (24, 24), (15, 32), (8, 32)) for v in (32 + k * x, y)]), (72, 50, 58), .9, 1.2)
        for x, y, x2, y2 in ((14, 22, 19, 28), (17.6, 16, 23.6, 21), (18, 9, 22.6, 14)): c.flat(line(.9, 32 + k * x, y, 32 + k * x2, y2), (30, 14, 24), .8)
    c.put(curve(32, 20, 20, 23, 17, 34, 21, 45, 27, 52, 32, 59, 37, 52, 43, 45, 47, 34, 44, 23), (178, 22, 38), .6, 1.2)
    for k in (-1, 1): m = poly(32 + k * 3, 37, 32 + k * 12, 31, 32 + k * 11, 37.4, 32 + k * 6, 39); c.flat(maximum_filter(m, size=5), (40, 0, 10)); c.glow(m, (255, 200, 40), 1.8, .6 + .4 * b); c.flat(m, (255, 236, 130)); c.flat(line(1.2, 32 + k * 8, 33.4, 32 + k * 7.6, 38), (60, 0, 0)); c.put(line(2.4, 32 + k * 2.6, 33.6, 32 + k * 13, 27.6), (96, 6, 22), .4, 1, 0)
    c.flat(curve(22, 44, 32, 46, 42, 44, 37, 51, 32, 53, 27, 51), (30, 0, 8)); c.put(poly(30.4, 56, 33.6, 56, 32, 63), (40, 14, 20), .4)
    for x in (24.6, 28, 32, 36, 39.4): c.flat(poly(x - 1.5, 44.8, x + 1.5, 44.8, x, 48.6), (250, 240, 214))
@icon
def wings(c, w, b):
    f = 3 * sin(w); c.glow(ell(32, 33, 16, 10), (150, 60, 255), 4, .4)
    for k in (-1, 1): # two wide wings of ink, they drip
        T = lambda *p: [32 + k * v if i % 2 == 0 else 34 + v + f * min(1.4, p[i - 1] / 18) for i, v in enumerate(p)]
        c.put(poly(*T(2, -2, 9, -17, 12, -21, 27, -17, 24, -8, 25.5, 5, 19, 1, 17, 14, 11.5, 7, 7, 17, 3, 8)), (86, 34, 138), .7, 1.1)
        for p in ((12, -19, 26, -16), (12, -19, 24.6, 4), (12, -19, 16.6, 12.6), (12, -19, 7, 15)): c.put(line(1.3, *T(*p)), (176, 110, 232), .8, 1, .3, 0)
        c.put(line(3, *T(2, 0, 12, -19)), (150, 84, 210), .9); c.put(poly(*T(10.4, -19, 11, -27, 14, -20)), BONE, .8)
    c.put(curve(32, 24, 28, 33, 29, 46, 32, 53, 35, 46, 36, 33), (48, 18, 70), .9)
    for x, y, o in ((15, 50, 0), (49, 50, .5), (25, 53, .3)): c.put(ell(x, y + 6 * ((w / TAU + o) % 1), 1.5, 2.2), (140, 70, 200), 1, 1, .3, 0)
@icon
def vault(c, w, b):
    R = lambda r, a: (32 + r * cos(a), 33 + r * sin(a)); c.put(ell(32, 33, 22.5), (96, 106, 126), .8); c.put(ring(32, 33, 22.5, 4.4), (146, 156, 178), 1, 1.2)
    for i in range(8): c.put(ell(*R(20.2, i * TAU / 8 + .39), 1.8), GOLD, 1, 1, .4, 0)
    c.glow(ring(32, 33, 16.4, 1.6), (255, 190, 60), 1.4, .5 + .5 * b); c.put(ell(32, 33, 15), (120, 130, 152), .7, .8); c.put(ring(32, 33, 11.5, 2.6), GOLD, 1); r = .7 * sin(w)
    for i in range(5): a = i * TAU / 5 + r; c.put(line(2.8, 32, 33, *R(13.6, a)), GOLD, 1, 1, .6, .4); c.put(ell(*R(14.4, a), 2.5), (255, 222, 130), 1, 1, .5, 0)
    c.put(ell(32, 33, 4.4), (200, 40, 50), 1.1)
@icon
def merger(c, w, b):
    d = 7.6 + 1.6 * sin(w); c.glow(ell(32, 33, 7, 13), (255, 200, 120), 3, .6 + .3 * b); A = ring(32 - d, 33, 13.6, 4.4); c.put(A, RED, 1, 1.2); c.put(ring(32 + d, 33, 13.6, 4.4), (70, 140, 250), 1, 1.2); t = Art(); t.put(A, RED, 1, 1.2); c.over(t.a * mask(lambda q: q.rectangle([30 * Q, 0, Z, 33 * Q], fill=255)), t.rgb); c.put(poly(32, 25, 36, 33, 32, 41, 28, 33), (255, 226, 150), 1.1); star(c, 32, 33, 3 + 4 * b, (255, 240, 200), b)
@icon
def enter_the_mind(c, w, b):
    c.put(curve(30, 10, 19, 14, 14, 25, 17, 36, 21, 42, 20, 54, 38, 55, 38, 48, 45, 47, 46, 41, 45, 38, 49, 36.4, 45, 29, 45, 20, 39, 12), (214, 180, 190), .5, 1.1); H = ell(30, 26, 9.4); c.put(ell(30, 26, 11.6), GOLD, .9); c.flat(H, (24, 6, 34))
    for j, col in enumerate(((110, 190, 255), (200, 120, 255))): c.over(line(1.7, *[v for i in range(22) for v in (30 + i * .44 * cos(i * .42 + w + j * pi), 26 + i * .44 * sin(i * .42 + w + j * pi))]) * H, col)
    c.glow(ell(30, 26, 2.6), (255, 240, 200), 1.4, .7 + .3 * b); c.flat(ell(30, 26, 1.8), (255, 255, 255)); c.flat(line(1.4, 42.4, 30.6, 44.4, 30.2), (70, 20, 36)); c.flat(line(1.2, 42, 42.6, 45, 42.2), (110, 30, 46))
PIPS = {1: ((.5, .5),), 2: ((.28, .28), (.72, .72)), 3: ((.25, .25), (.5, .5), (.75, .75)), 5: ((.25, .25), (.75, .75), (.25, .75), (.75, .25), (.5, .5)), 6: ((.25, .22), (.25, .5), (.25, .78), (.75, .22), (.75, .5), (.75, .78))}
def die(c, x, y, k, a, col, pip, n):
    p = [(x + k * cos(a + i * pi / 3), y + k * sin(a + i * pi / 3)) for i in range(6)]; o = (x, y)
    for j, sh in enumerate((1.12, .84, .6)):
        A, B, C = p[(j * 2 + 5) % 6], p[(j * 2) % 6], p[(j * 2 + 1) % 6]; c.put(poly(*A, *B, *C, *o), tuple(min(255, v * sh) for v in col), .5, .6, .8 if j == 0 else .5, 0, .55); u, v = np.array(A) - o, np.array(C) - o
        for s, t in PIPS[n[j]]: q = o + u * s + v * t; c.flat(poly(*np.array([q + u * .1 * cos(z) + v * .1 * sin(z) for z in np.arange(12) / 12 * TAU]).ravel()), pip)
@icon
def wager(c, w, b): die(c, 22, 38 - 2.6 * abs(sin(w)), 13.4, -pi / 2 + .16 * sin(w), (226, 34, 44), (255, 236, 214), (5, 3, 1)); die(c, 43, 27 - 2.6 * abs(cos(w)), 12.4, -pi / 2 - .16 * sin(w), (248, 238, 214), (150, 12, 28), (6, 2, 3)); coin(c, 47, 48, 5.4); coin(c, 40, 51, 5)

DEALS = ["deal_creation", "contract_book", "end_deal", "storage", "client_under_contract"]
UNI = ["handshake", "gag_clause", "small_print", "collection", "instalments", "loan", "honeyed_words", "read_the_room", "witness", "poker_face"]
def frame(n, t, ult=None): w = TAU * t / N; c = seal(n, n not in UNI + DEALS if ult is None else ult, w); closed_book(c, w, .5 + .5 * sin(w), True, 32, 33 + .8 * sin(w), .92) if n == "contract_book" and ult else P[n](c, w, .5 + .5 * sin(w)); return c.out()
def book_item(ult, signed, t): # 16 x 16, hard pixels, so that it sits well beside the books of the game
    im = Image.new("RGBA", (16, 16)); d = ImageDraw.Draw(im); px = lambda c, *q: d.point([tuple(v) for v in q], c)
    dark, cov, hi, lo, met = ((20, 8, 14), (58, 26, 40), (92, 44, 58), (38, 16, 28), (178, 40, 54)) if ult else ((44, 22, 10), (134, 78, 40), (172, 108, 60), (98, 54, 26), (232, 184, 70))
    d.polygon([(1, 9), (8, 2), (14, 5), (14, 8), (7, 15), (1, 12)], dark)             # outline with the thickness of the book
    d.polygon([(2, 10), (7, 13), (13, 7), (13, 8), (7, 14), (2, 11)], (236, 222, 186)); d.line([(7, 14), (13, 8)], (196, 176, 136)) # pages
    d.polygon([(2, 9), (8, 3), (13, 5), (7, 12)], cov); d.line([(2, 9), (8, 3)], hi); d.line([(8, 3), (13, 5)], hi); d.line([(3, 9), (7, 11)], lo); px(met, (8, 3), (13, 5), (2, 9), (7, 12))
    if ult: px(BONE, (7, 1), (6, 0), (12, 3), (13, 2))
    if signed:
        px((120, 12, 22), (6, 7), (7, 9), (8, 9), (9, 8), (9, 7)); px((214, 30, 42), (7, 6), (8, 6), (7, 7), (8, 7), (7, 8), (8, 8), (9, 6)); g = (t - 2) % N
        if g < 4: px((255, 190, 180) if g in (0, 3) else (255, 240, 230), ((7, 6), (7, 7), (8, 7), (8, 8))[g])
    else: # a quill lies on it and writes
        y = 1 if t % 6 > 2 else 0; px((250, 250, 255), (13, y), (12, 1 + y), (13, 1 + y), (11, 2 + y), (12, 2 + y), (10, 3 + y), (11, 3 + y), (10, 4 + y)); px((170, 176, 200), (12, 3 + y), (11, 4 + y), (9, 5 + y)); px((40, 26, 30), (8, 6 + y), (7, 7 + y))
    return im
def books(folder): # the contract in the hand: open = written by the maker, waiting for a name. signed = done
    os.makedirs(folder, exist_ok=True)
    for ult, u in ((False, ""), (True, "_mephisto")):
        for signed, v in ((False, "open"), (True, "signed")):
            st = Image.new("RGBA", (16, 16 * N)); [st.paste(book_item(ult, signed, t), (0, 16 * t)) for t in range(N)]; f = f"{folder}/pact_contract_{v}{u}.png"; st.save(f, optimize=True)
            with open(f + ".mcmeta", "w") as q: json.dump({"animation": {"frametime": 3}}, q)
def build(names, folder):
    os.makedirs(folder, exist_ok=True)
    for n in names:
        if n in DEALS[:4]: # both stages have these four, so they also come with horns
            st = Image.new("RGBA", (64, 64 * N)); [st.paste(frame(n, t, True), (0, 64 * t)) for t in range(N)]; st.save(f"{folder}/{n}_mephisto.png", optimize=True)
            with open(f"{folder}/{n}_mephisto.png.mcmeta", "w") as f: json.dump({"animation": {"frametime": 3}}, f)
        st = Image.new("RGBA", (64, 64 * N)); [st.paste(frame(n, t), (0, 64 * t)) for t in range(N)]; st.save(f"{folder}/{n}.png", optimize=True)
        with open(f"{folder}/{n}.png.mcmeta", "w") as f: json.dump({"animation": {"frametime": 3}}, f)
if __name__ == "__main__": (not sys.argv[1:] or "books" in sys.argv) and books("assets/anime_multiverse/textures/item"); build([n for n in sys.argv[1:] if n != "books"] if "books" in sys.argv else sys.argv[1:] or list(P), "assets/anime_multiverse/textures/skill/silver_tongue")
