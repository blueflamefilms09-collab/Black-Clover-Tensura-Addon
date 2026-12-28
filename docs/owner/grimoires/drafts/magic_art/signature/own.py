#!/usr/bin/env python3
"""The 17 surface dressings of the signature spells as 32 x 32 pixel pictures: python own.py [tex/magic_own_draft.png]
Sheet 256 x 256, eight cells a row, cell k = MixParts.Surface ordinal k (column k % 8, row k // 8).
The shader reads the ALPHA of this sheet as height: 0 clear, .3 deep colour, .55 the magic's colour, .8 light, 1 nearly white. RGB is the same value, for eyes only."""
import math, sys, numpy as np
from PIL import Image

N = 32
NAMES = ['PLAIN', 'THORNS', 'FROST', 'CRACKS', 'VEINS', 'INK', 'SCALES', 'SPARKS', 'RUST', 'GLINT', 'SMOKE', 'DRIPS', 'RUNES', 'PETALS', 'BRISTLE', 'STITCH', 'MOSS']
Y, X = np.mgrid[0:N, 0:N].astype(float) + .5
rnd = np.random.default_rng(7)


def blank(): return np.zeros((N, N))
def put(a, mask, v): a[mask] = v
def disc(a, x, y, r, v): a[(X - x) ** 2 + (Y - y) ** 2 <= r * r] = v
def dist(p, q):
    """distance of every pixel to the segment p..q and how far along it (0..1)"""
    p, q = np.array(p, float), np.array(q, float); e = q - p; t = np.clip(((X - p[0]) * e[0] + (Y - p[1]) * e[1]) / max(1e-9, e @ e), 0, 1)
    return np.hypot(X - p[0] - t * e[0], Y - p[1] - t * e[1]), t
def line(a, p, q, w0, w1, v0, v1=None):
    d, t = dist(p, q); w = w0 + (w1 - w0) * t; m = d <= w / 2
    a[m] = np.maximum(a[m], (v0 + ((v0 if v1 is None else v1) - v0) * t)[m])
def path(a, pts, w0, w1, v0, v1=None):
    n = len(pts) - 1
    for i in range(n):
        line(a, pts[i], pts[i + 1], w0 + (w1 - w0) * i / n, w0 + (w1 - w0) * (i + 1) / n, v0 if v1 is None else v0 + (v1 - v0) * i / n, None if v1 is None else v0 + (v1 - v0) * (i + 1) / n)
def rim(a, v):
    """a dark seam round whatever is painted"""
    on = a > 0; near = np.zeros_like(on)
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): near |= np.roll(np.roll(on, dy, 0), dx, 1)
    a[near & ~on] = v


def plain():
    r = np.hypot(X - 16, Y - 16) / 15.5
    return np.select([r < .22, r < .42, r < .62, r < .80, r < 1.0], [1.0, .72, .45, .22, .09], 0)

def thorns():
    a = blank(); stem = [(1, 27), (6, 21), (12, 20), (17, 15), (22, 12), (26, 6), (31, 3)]
    path(a, stem, 4.6, 3.2, .55); path(a, stem, 1.6, 1.2, .82)
    for (x, y, ex, ey) in ((6, 21, 2, 13), (12, 20, 16, 29), (17, 15, 10, 7), (22, 12, 29, 18), (26, 6, 20, 1), (4, 24, 9, 30)):
        line(a, (x, y), (ex, ey), 4.2, .6, .55, 1.0)
    rim(a, .30); return a

def frost():
    a = blank()
    for i in range(6):
        an = i * math.pi / 3 + .2; d = np.array((math.cos(an), math.sin(an))); c = np.array((16.0, 16.0)); long = 15.0 if i % 2 == 0 else 12.5
        line(a, c, c + d * long, 2.6, 1.0, 1.0, .62)
        for f, l in ((.42, 5.5), (.68, 4.0)):
            for s in (-1, 1):
                b = c + d * long * f; e = np.array((math.cos(an + s * .95), math.sin(an + s * .95))); line(a, b, b + e * l, 1.4, .9, .82, .55)
    disc(a, 16, 16, 3.4, .75); disc(a, 16, 16, 1.6, 1.0)
    for x, y in ((3, 5), (28, 24), (6, 27), (27, 4)): a[y - 1:y + 2, x] = .6; a[y, x - 1:x + 2] = .6; a[y, x] = 1.0
    return a

def cracks():
    a = blank()
    arms = [[(15, 17), (11, 13), (12, 8), (7, 5), (6, 0)], [(15, 17), (21, 14), (23, 9), (29, 7), (31, 3)], [(15, 17), (19, 22), (26, 23), (31, 28)], [(15, 17), (10, 21), (9, 26), (4, 31)], [(15, 17), (6, 17), (0, 14)]]
    forks = [[(12, 8), (16, 4), (16, 1)], [(23, 9), (21, 3)], [(26, 23), (25, 29)], [(9, 26), (2, 24)], [(19, 22), (16, 27), (17, 31)]]
    for p in arms: path(a, p, 3.2, 1.0, 1.0, .55)
    for p in forks: path(a, p, 1.4, .9, .66, .45)
    disc(a, 15, 17, 2.4, 1.0); rim(a, .24); return a

def wave(p, q, amp, turns, steps=12):
    p, q = np.array(p, float), np.array(q, float); e = q - p; n = np.array((-e[1], e[0])) / np.linalg.norm(e)
    return [p + e * f + n * amp * math.sin(f * turns * math.pi) for f in np.linspace(0, 1, steps)]

def veins():
    a = blank()
    main = wave((2, 30), (29, 3), 2.6, 3)
    path(a, main, 4.8, 1.4, .58, .50)
    for k, end, amp in ((2, (3, 12), 1.6), (3, (19, 29), -1.6), (5, (6, 3), -1.5), (6, (30, 22), 1.4), (8, (15, 2), 1.0), (9, (31, 13), -1.0)):
        path(a, wave(main[k], end, amp, 2), 2.4, .9, .55, .42)
    for p, q in (((6, 17), (1, 19)), ((20, 25), (27, 29)), ((9, 8), (13, 3)), ((24, 19), (24, 27))): path(a, wave(p, q, .8, 1, 5), 1.3, .8, .42)
    path(a, main, 1.6, .8, 1.0, .72)                                          # the light running in the vein
    for k in (3, 7): disc(a, main[k][0], main[k][1], 2.3, .80); disc(a, main[k][0] - .5, main[k][1] - .5, 1.0, 1.0)
    rim(a, .24); return a

def ink():
    a = blank(); c = (15, 16)
    for i in range(11):
        an = i * 2 * math.pi / 11 + rnd.uniform(-.2, .2); l = rnd.uniform(8, 14.5)
        e = (c[0] + math.cos(an) * l, c[1] + math.sin(an) * l); line(a, c, e, 4.4, 1.2, .50)
        if i % 3 == 0: disc(a, e[0], e[1], 1.9, .50)
    disc(a, *c, 8.2, .50); disc(a, 16.5, 17.5, 5.2, .34)                       # the deep middle of the blot
    for x, y, r in ((28, 27, 2.0), (3, 6, 1.6), (27, 3, 1.2), (5, 28, 1.1)): disc(a, x, y, r, .50)
    line(a, (10.5, 12), (13, 9.8), 2.0, 1.2, .9); disc(a, 9.8, 14.6, 1.0, 1.0); return a       # its wet shine

def scales():
    a = blank()
    for row in range(5, -2, -1):                    # the lower rows first: each scale lies over the one below it
        for col in range(-1, 5):
            cx = col * 8 + (4 if row % 2 else 0) + 4; cy = row * 6 + 2
            d = np.hypot((X - cx) / .86, Y - cy); m = (d <= 5.4) & (Y >= cy - 6)
            v = np.where(d > 4.0, .86, np.where(d > 2.2, .62, .46)); v = np.where(d > 4.8, .20, v); a[m] = v[m]
    a[np.hypot(X - 16, Y - 16) > 15.8] = 0; return a

def sparks():
    a = blank()
    for x, y, l in ((10, 9, 7), (23, 21, 6), (25, 6, 4), (6, 24, 4), (16, 29, 2.5)):
        line(a, (x - l, y), (x, y), .9, 1.9, .5, 1.0); line(a, (x, y), (x + l, y), 1.9, .9, 1.0, .5); line(a, (x, y - l), (x, y), .9, 1.9, .5, 1.0); line(a, (x, y), (x, y + l), 1.9, .9, 1.0, .5); disc(a, x, y, l * .22 + .6, 1.0)
    for p, q in (((14, 16), (20, 12)), ((4, 14), (7, 16)), ((28, 29), (31, 27)), ((17, 3), (19, 7))): line(a, p, q, .9, 1.7, .4, .9)
    return a

def rust():
    a = blank(); noise = np.zeros((N, N))
    for cell, amp in ((8, .55), (4, .3), (2, .15)):
        g = rnd.random((N // cell + 2, N // cell + 2)); yy, xx = (Y / cell), (X / cell); ix, iy = xx.astype(int), yy.astype(int); fx, fy = xx - ix, yy - iy
        noise += amp * (g[iy, ix] * (1 - fx) * (1 - fy) + g[iy, ix + 1] * fx * (1 - fy) + g[iy + 1, ix] * (1 - fx) * fy + g[iy + 1, ix + 1] * fx * fy)
    k = noise - np.hypot(X - 16, Y - 16) / 46
    put(a, k > .28, .30); put(a, k > .35, .50); put(a, k > .46, .70)
    pits = rnd.random((N, N)); put(a, (pits > .90) & (a > .4), .18); put(a, (pits < .045) & (a > .4), 1.0); put(a, (pits > .985) & (a == 0), .5); return a

def glint():
    a = blank(); dx, dy = np.abs(X - 16), np.abs(Y - 16)
    k = np.sqrt(dx) + np.sqrt(dy)                                             # a four-pointed star
    put(a, k < 4.6, .35); put(a, k < 3.9, .7); put(a, k < 3.0, 1.0); disc(a, 16, 16, 3.0, 1.0)
    for s, t in ((1, 1), (1, -1), (-1, 1), (-1, -1)): line(a, (16 + 3 * s, 16 + 3 * t), (16 + 7 * s, 16 + 7 * t), 1.6, .8, .7, .3)
    return a

def smoke():
    a = blank()
    for x0, y0, top, amp, w, v in ((11, 31, 5, 4.0, 6.4, .40), (20, 30, 2, -4.6, 7.2, .48), (25, 31, 15, 2.4, 3.8, .36)):
        pts = [(x0 + amp * math.sin(f * 2.4 * math.pi) * (.35 + .65 * f), y0 + (top - y0) * f) for f in np.linspace(0, 1, 14)]
        path(a, pts, w * .35, w, v)
        path(a, [(x - w * .16, y) for x, y in pts], .9, 1.6, v + .24)                        # its lit side
        x, y = pts[-1]; side = 1 if amp > 0 else -1                                          # the head curls over
        curl = [(x + side * (w * .55 - w * .55 * math.cos(t)) * (1 - t / 9), y - w * .55 * math.sin(t) * (1 - t / 9) + 1) for t in np.linspace(0, 4.6, 10)]
        path(a, curl, w * .72, 1.2, v); path(a, curl, 1.4, .8, v + .26)
    rim(a, .20); return a

def drips():
    a = blank(); put(a, (Y >= 2) & (Y < 7 + 1.6 * np.sin(X * .55)) & (X > 1) & (X < 31), .55)
    for x, l, w in ((6, 15, 3.6), (14, 25, 4.2), (21, 11, 3.0), (27, 19, 3.4)):
        line(a, (x, 5), (x, l), w, w * .7, .55); disc(a, x, l, w * .72, .55); line(a, (x - w * .18, 6), (x - w * .18, l - 1), 1.1, .9, .82); disc(a, x - w * .25, l - .4, 1.0, 1.0)
    disc(a, 22, 26, 2.2, .55); line(a, (22, 22), (22, 26), .8, 2.4, .55); disc(a, 21.4, 25.6, .9, 1.0)
    rim(a, .26); put(a, (Y >= 2) & (Y < 3.6) & (a > .4), .85); return a

def runes():
    a = blank()
    glyphs = (((8, 3), (8, 14)), ((8, 3), (13, 7), (8, 9)), ((8, 9), (13, 14))), (((24, 2), (19, 8), (24, 14), (29, 8), (24, 2)), ((24, 5), (24, 11))), \
        (((4, 19), (13, 29)), ((13, 19), (4, 29)), ((4, 19), (13, 19))), (((19, 29), (19, 18), (24, 23), (29, 18), (29, 29)), ((22, 27), (26, 27)))
    for g in glyphs:
        for p in g: path(a, p, 2.0, 2.0, .88)
        for p in g:
            for q in (p[0], p[-1]): disc(a, q[0], q[1], 1.2, 1.0)
    rim(a, .28); return a

def petals():
    a = blank()
    for x, y, an, l in ((8, 9, .7, 11), (23, 7, 2.5, 9), (20, 21, -.55, 12), (7, 24, -2.2, 8)):
        c, s = math.cos(an), math.sin(an); u = (X - x) * c + (Y - y) * s; v = -(X - x) * s + (Y - y) * c; t = u / l + .5
        half = l * .36 * np.sqrt(np.clip(np.sin(np.clip(t, 0, 1) * math.pi * .82), 0, 1)); m = (t >= 0) & (t <= 1) & (np.abs(v) <= half) & ~((t > .80) & (np.abs(v) < (t - .80) * l * .7))
        val = np.where(t < .25, .40, np.where(np.abs(v) > half - 1.2, .90, .60)); val = np.where((np.abs(v) < .6) & (t < .7), .80, val); a[m] = val[m]
    rim(a, .24); return a

def bristle():
    a = blank()
    for i in range(13):
        x0 = 5 + i * 1.85; lean = (i - 6) * 2.0 + rnd.uniform(-1.5, 1.5); h = 27 - abs(i - 6) * 1.5 + rnd.uniform(-4, 2)
        path(a, [(x0, 30), (x0 + lean * .35, 30 - h * .55), (x0 + lean, 30 - h)], 2.6, .7, .30 if i % 2 else .50, .72 if i % 2 else 1.0)
    put(a, (Y > 28) & (Y <= 31) & (X > 4) & (X < 29), .45); return a

def stitch():
    a = blank(); seam = [(2, 24), (8, 19), (15, 17), (22, 13), (30, 6)]
    path(a, seam, 3.4, 3.4, .30)
    for i in range(len(seam) - 1):
        p, q = np.array(seam[i], float), np.array(seam[i + 1], float); e = (q - p) / np.linalg.norm(q - p); n = np.array((-e[1], e[0]))
        for f in (.25, .75):
            c = p + (q - p) * f
            line(a, c + n * 4.6 - e * 1.6, c - n * 4.6 + e * 1.6, 1.8, 1.8, .80)
            for k in (c + n * 4.6 - e * 1.6, c - n * 4.6 + e * 1.6): disc(a, k[0], k[1], 1.3, 1.0)
    path(a, [(30, 6), (26, 2), (20, 3), (19, 8)], 1.2, .9, .55); return a

def moss():
    a = blank()
    for x, y, r in ((6, 13, 4.5), (12, 10, 5.5), (19, 12, 5.0), (26, 10, 4.2), (15, 16, 5.0), (23, 17, 3.6), (8, 18, 3.2)):
        disc(a, x, y, r, .46)
    dots = rnd.random((N, N))
    put(a, (a > 0) & (dots > .70), .62); put(a, (a > 0) & (dots < .16), .32); put(a, (a > 0) & (np.roll(a, 2, 0) == 0) & (dots > .35), .82); put(a, (a > 0) & (dots > .965), 1.0)
    for x, y0, l in ((7, 19, 8), (13, 20, 11), (20, 19, 7), (25, 18, 10)):
        for k in range(l):
            xx = x + (1 if (k // 3) % 2 else 0); a[y0 + k, xx] = .46 if k < l - 2 else .70
            if k % 3 == 2: a[y0 + k, xx - 1] = .62
    rim(a, .22); return a


sheet = np.zeros((256, 256))
for k, name in enumerate(NAMES):
    cell = np.clip(globals()[name.lower()](), 0, 1); cell[0, :] = cell[-1, :] = 0; cell[:, 0] = cell[:, -1] = 0          # a clear edge, so that no cell bleeds into the next
    assert .05 < (cell > 0).mean() < .9, (name, (cell > 0).mean())
    sheet[k // 8 * N:(k // 8 + 1) * N, k % 8 * N:(k % 8 + 1) * N] = cell
g = (np.where(sheet > 0, .55 + .45 * sheet, 1.0) * 255).astype(np.uint8)
Image.fromarray(np.dstack([g, g, g, (sheet * 255).astype(np.uint8)]), 'RGBA').save(sys.argv[1] if len(sys.argv) > 1 else 'tex/magic_own_draft.png')
print('17 dressings painted')
