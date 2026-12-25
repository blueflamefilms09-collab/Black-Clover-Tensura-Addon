"""The Dancer's three own shapes, on top of the preview tool's Fx (= OrderMesh plus gem / face). In the port they become three methods of his layer.
m = Fx. Every solid has thickness; faces that look away are dropped by m.face."""
from math import sin, cos, pi, tau
import numpy as np
WHITE, SILVER, VIOLET, INDIGO, NIGHT = 0xFFFFFDF2, 0xFFD8D2F4, 0xFF9A78E6, 0xFF4A3AA0, 0xFF231A4C
GOLD, AMBER = 0xFFFFCB55, 0xFFE0861E
V = lambda *a: np.array(a, float)
unit = lambda v: v / (np.linalg.norm(v) or 1)
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
fade = lambda col, a: (col & 0xFFFFFF) | int(255 * clamp(a)) << 24
rnd = lambda k: (sin(k * 12.9898) * 43758.5453) % 1

def crescent(m, c, x, y, r, w, thick, a0, a1, col, hot, segs=7, brk=0., alpha=1.):
    """a curved blade in the plane x, y round c: sharp unlit outer edge, thick back, both ends run out to a point. brk 0..1: the pieces part and shrink."""
    c, x, y = V(*c), unit(V(*x)), unit(V(*y)); n = np.cross(x, y); col, hot = fade(col, alpha), fade(hot, alpha)
    def cut(s, at, k):
        a = a0 + (a1 - a0) * s; o = x * cos(a) + y * sin(a); p = max(.02, sin(pi * s)) ** .7 * k; e = at + o * r
        return e, e - o * w * p * .3, e - o * w * p, n * thick * p, o
    for i in range(segs):
        s0, s1 = i / segs, (i + 1) / segs; am = a0 + (a1 - a0) * (s0 + s1) / 2; o = x * cos(am) + y * sin(am); at, k = c, 1.
        if brk: at, k = c + (o * (.4 + .8 * rnd(i + 3)) + n * (rnd(i + 9) - .5) * 1.1 - V(0, .5, 0) * brk) * brk, 1 - brk * .75
        e0, h0, b0, t0, _ = cut(s0 + .12 / segs * (brk > 0), at, k); e1, h1, b1, t1, _ = cut(s1 - .12 / segs * (brk > 0), at, k)
        for sg in (1, -1):
            nn = n * sg * w + o * thick
            m.face([e0, e1, h1 + t1 * .45 * sg, h0 + t0 * .45 * sg], hot, nn, lit=False); m.face([h0 + t0 * .45 * sg, h1 + t1 * .45 * sg, b1 + t1 * sg, b0 + t0 * sg], col, nn)
        m.face([b0 + t0, b1 + t1, b1 - t1, b0 - t0], col, -o)

def moon(m, c, r, sun, lit=SILVER, dark=NIGHT, rings=4, segs=8, turn=0., brk=0., glow=False):
    """a low-poly moon. The half that faces `sun` (a direction) is lit, the other is night, so its phase changes with where you stand. brk: its plates (with thickness) fly off."""
    c, sun = V(*c), unit(V(*sun)); P = lambda i, j: V(sin(pi * i / rings) * cos(tau * j / segs + turn), cos(pi * i / rings), sin(pi * i / rings) * sin(tau * j / segs + turn))
    for i in range(rings):
        for j in range(segs):
            q = [P(i, j), P(i, j + 1), P(i + 1, j + 1), P(i + 1, j)]; n = unit(sum(q)); on = n @ sun > 0 and lit != dark; crater = rnd(i * 7 + j * 3 + 1) > .72
            col = (0xFFB9AEE6 if crater else lit) if on else (0xFF171035 if crater else dark)
            if not brk: m.face([c + p * r for p in q], col, n, lit=not (glow and on)); continue
            g = sum(q) / 4; k = (1 - .5 * brk) * r; at = c + n * (r + brk * (1.3 + 1.7 * rnd(i * 5 + j))) - V(0, 1.6, 0) * brk ** 2; u, v = (q[1] - q[0] + q[2] - q[3]) / 4 * k, (q[3] - q[0] + q[2] - q[1]) / 4 * k
            m.box(at, u, v, n * .07 * r, SILVER if rnd(i + j * 11) > .55 else dark)

def petal(m, base, a, tilt, curl, length, width, thick, col, tip, under, segs=3, brk=0., k0=0):
    """a curved petal that leaves `base` in the direction a, tilt = how steep it starts, curl = how much steeper it ends (radians). brk: it comes apart into its pieces."""
    o, u, s = V(cos(a), 0, sin(a)), V(0, 1, 0), V(-sin(a), 0, cos(a)); p = V(*base); W = (.45, 1., .8, .06) if segs == 3 else (.5, 1, .05); th = tilt
    for i in range(segs):
        d = o * cos(th) + u * sin(th); n = np.cross(s, d); n = n if n[1] >= 0 or abs(n[1]) < .02 and n @ o < 0 else -n; q = p + d * length / segs; at = V(0, 0, 0); k = 1 - .6 * brk
        if brk: at = o * brk * (.5 + .8 * i) + u * brk * (.3 + 1.1 * rnd(k0 * 3 + i)) + s * (rnd(k0 + i * 5) - .5) * 1.4 * brk
        mid = (p + q) / 2; f = lambda z: mid + (z - mid) * k + at; w0, w1 = W[i] * width / 2, W[i + 1] * width / 2; t = n * thick / 2; A, B, C, D = p - s * w0, p + s * w0, q + s * w1, q - s * w1; c = tip if i == segs - 1 else col
        m.face([f(z + t) for z in (A, B, C, D)], c, n); m.face([f(z - t) for z in (A, B, C, D)], under, -n)
        m.face([f(B - t), f(C - t), f(C + t), f(B + t)], WHITE, s, lit=False); m.face([f(A - t), f(D - t), f(D + t), f(A + t)], WHITE, -s, lit=False)
        p = q; th += curl / segs
