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
    if brk:      # few, large pieces, each a small crescent of its own: curved, pointed at both ends
        parts = max(2, segs // 3)
        for i in range(parts):
            am = a0 + (a1 - a0) * (i + .5) / parts; h = (a1 - a0) / parts * (.5 - .22 * brk); o = x * cos(am) + y * sin(am); at = (o * (.4 + .8 * rnd(i + 3)) + n * (rnd(i + 9) - .5) * 1.1 - V(0, .5, 0) * brk) * brk
            crescent(m, c + at, x, y, r, w * (1 - .55 * brk), thick * (1 - .5 * brk), am - h, am + h, col, hot, 3)
        return
    for i in range(segs):
        s0, s1 = i / segs, (i + 1) / segs; am = a0 + (a1 - a0) * (s0 + s1) / 2; o = x * cos(am) + y * sin(am); e0, h0, b0, t0, _ = cut(s0, c, 1.); e1, h1, b1, t1, _ = cut(s1, c, 1.)
        for sg in (1, -1):
            nn = n * sg * w + o * thick
            m.face([e0, e1, h1 + t1 * .45 * sg, h0 + t0 * .45 * sg], hot, nn, lit=False); m.face([h0 + t0 * .45 * sg, h1 + t1 * .45 * sg, b1 + t1 * sg, b0 + t0 * sg], col, nn)
        m.face([b0 + t0, b1 + t1, b1 - t1, b0 - t0], col, -o)

def moon(m, c, r, sun, lit=SILVER, dark=NIGHT, rings=4, segs=8, turn=0., glow=False):
    """a low-poly moon. The half that faces `sun` (a direction) is lit, the other is night, so its phase changes with where you stand."""
    c, sun = V(*c), unit(V(*sun)); P = lambda i, j: V(sin(pi * i / rings) * cos(tau * j / segs + turn), cos(pi * i / rings), sin(pi * i / rings) * sin(tau * j / segs + turn))
    for i in range(rings):
        for j in range(segs):
            q = [P(i, j), P(i, j + 1), P(i + 1, j + 1), P(i + 1, j)]; n = unit(sum(q)); on = n @ sun > 0 and lit != dark; crater = rnd(i * 7 + j * 3 + 1) > .72
            m.face([c + p * r for p in q], (0xFFB9AEE6 if crater else lit) if on else (0xFF171035 if crater else dark), n, lit=not (glow and on))

def phase(m, c, r, sun, lit, dark=NIGHT, rows=4):
    """a small moon with a round outline from every side, like OrderMesh.ball: only the half towards the eye, cut along the true line between day and night. 2 x rows quads. The lit part never gets thinner than a crescent."""
    c, sun = V(*c), unit(V(*sun)); f = unit(m.eye - c); x = sun - f * (sun @ f); x = unit(x) if x @ x > 1e-4 else unit(np.cross(f, (0, 1, 0))); y = np.cross(f, x); cut = min(.75, max(-.75, -np.arctan2(sun @ f, sun @ x)))
    N = lambda lon, lat: x * sin(lon) * cos(lat) + y * sin(lat) + f * cos(lon) * cos(lat)
    for i in range(rows):
        l0, l1 = pi * (i / rows - .5), pi * ((i + 1) / rows - .5)
        for b0, b1, col, hot in ((-pi / 2, cut, dark, 0), (cut, pi / 2, lit, lit != dark)): m.face([c + N(b0, l0) * r, c + N(b1, l0) * r, c + N(b1, l1) * r, c + N(b0, l1) * r], col, N((b0 + b1) / 2, (l0 + l1) / 2), lit=not hot)

def shell(m, c, r, brk, count=9):
    """the moon's crust: curved slivers of the ball it was, pale outer edge and violet hollow, flying straight out from the centre while each turns a little."""
    c = V(*c)
    for i in range(count):
        h, b = np.arccos(1 - 2 * (i + .5) / count), i * 2.4; n = V(sin(h) * cos(b), cos(h), sin(h) * sin(b)); u = unit(np.cross(n, (sin(i * 1.7), .4, cos(i * 1.7)))); g = (rnd(i) - .5) * 2.4 * brk; k = 1 - .5 * brk
        x = n * cos(g) + u * sin(g); at = c + n * r * (1 - k) + n * brk * (1.6 + 1.3 * rnd(i + 5)) - V(0, 1.7, 0) * brk ** 2; crescent(m, at, x, u * cos(g) - n * sin(g), r * k, .5, .26 * k, -.72, .72, VIOLET if i % 3 else INDIGO, SILVER, 3)

def petal(m, base, a, tilt, curl, length, width, thick, col, tip, under, segs=3, brk=0., k0=0, notch=True):
    """a petal with a raised centre rib and two sloping halves, closed below, so it has a body. Its end is a crescent: two horns with a bay between. Only the end has a bright edge, and it runs out to nothing.
    a = its direction, tilt = how steep it starts, curl = how much steeper it ends (radians). brk: it comes apart into short solid wedges."""
    o, u, s = V(cos(a), 0, sin(a)), V(0, 1, 0), V(-sin(a), 0, cos(a)); p = V(*base); W = (.4, .95, 1., .8) if segs == 3 else (.45, 1., .8); th = tilt; thick *= 1 + 2.4 * brk; bay = max(0., 1 - brk * 3) if notch else 0.
    for i in range(segs):
        d = o * cos(th) + u * sin(th); n = np.cross(s, d); n = n if n[1] >= 0 or abs(n[1]) < .02 and n @ o < 0 else -n; q = p + d * length / segs; last = i == segs - 1; c = tip if last else col; H0, H1 = thick * (1.6 if i else .8), thick * (.5 if last else 1.6)
        k, at, sp = 1., V(0, 0, 0), 0.
        if brk: k, at, sp = 1 - .55 * brk, o * brk * (.5 + .8 * i) + u * brk * (.5 + 1.2 * rnd(k0 * 3 + i)) + s * (rnd(k0 + i * 5) - .5) * 1.4 * brk, (rnd(k0 + i) - .5) * 5 * brk
        mid = (p + q) / 2; f = lambda z: mid + at + ((z - mid) * cos(sp) + np.cross(d, z - mid) * sin(sp) + d * (d @ (z - mid)) * (1 - cos(sp))) * k; g = lambda z: z * cos(sp) + np.cross(d, z) * sin(sp) + d * (d @ z) * (1 - cos(sp))
        taper = 1 - .85 * brk; w0, w1 = W[i] * width / 2, W[i + 1] * width / 2 * taper; r0, r1 = p + n * H0, q + n * H1 * taper - (d * length / segs * .8 * bay if last else 0); keel = n * thick * .9
        for sg in (1, -1):
            e0, e1 = p + s * sg * w0, q + s * sg * w1 + (d * length / segs * .3 * bay if last else 0); nn = unit(n * w1 + s * sg * thick * 1.6)
            m.face([f(r0), f(r1), f(e1), f(e0)], c, g(nn)); m.face([f(p - keel * (i > 0)), f(q - keel * (not last)) if not last else f(r1 - n * thick * (.5 + brk)), f(e1), f(e0)], under, g(-n + s * sg * .5))
            if last and brk < .5: b = nn * .012; m.face([f(e0 + (e1 - e0) * .25 + b), f(e1 + b), f(r1 + b), f(e1 + (r1 - e1) * .3 - (e1 - e0) * .16 + b)], WHITE, g(nn), lit=False)
        if brk: m.face([f(e_) for e_ in (p + s * w0, r0, p - s * w0, p - keel)], under, -d)
        p = q; th += curl / segs
