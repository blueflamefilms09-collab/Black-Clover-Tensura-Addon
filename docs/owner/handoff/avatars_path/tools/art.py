"""The painting engine shared with the Silver Tongue pack (our own tool): masks, lit shapes, glow. Used by paint_icons.py and make_screen.py."""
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
