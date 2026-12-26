"""Shared water solids for the Adept's three effects. Everything is built from Fx.face / box / cube / gem / ring / ball, so it ports line by line to OrderMesh."""
from math import sin, cos, pi, tau, radians
import numpy as np
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float)
unit = lambda v: V(v) / (np.linalg.norm(v) or 1)
clamp = lambda x: min(1., max(0., x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
DEEP, BODY, LIGHT, PALE, FOAM = 0xE8176C9C, 0xDC2A9CCC, 0xDC4FC3E8, 0xECA8F0FA, 0xFFF2FBFF          # 4FC3E8 is the colour the shipped effects use
PEARL, ROSE, CORAL, GOLD = 0xFFFFF4EE, 0xFFF3CFD2, 0xFFF0673F, 0xFFF4CE72
FOAMS = FOAM, 0xFFCFEAF6, 0xFFA9D8EC                                                                          # foam is never one flat white: light, half light, shade
def mix(a, b, k): k = clamp(k); return sum(int((a >> s & 255) * (1 - k) + (b >> s & 255) * k) << s for s in (0, 8, 16, 24))
def noise(i, k): return ((i * 7919 + k * 104729 + 13) * 2654435761 % 2 ** 32) / 2 ** 31 - 1                 # repeatable, -1 to 1

def orb(pose):
    """where the staff's orb is for an arm pose [forward, outward, twist 0]: the shipped hold, measured once in source/render.py."""
    a, b = radians(pose[0]), radians(pose[1]); x, y, z = V(-.375, .643, 1.157) - (-.3125, 1.375, 0); x, y = x * cos(b) + y * sin(b), -x * sin(b) + y * cos(b)
    return V(x - .3125, y * cos(a) + z * sin(a) + 1.375, z * cos(a) - y * sin(a))
def tube(m, pts, r, cols, sides=4, roll=0.):
    """a stream: a round-ish bar along a curve. r and cols per point / per length."""
    pts = [V(p) for p in pts]; ring = []
    for i, p in enumerate(pts):
        d = unit(pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]); x = unit(np.cross((0, 1, 0) if abs(d[1]) < .9 else (1, 0, 0), d)); y = np.cross(d, x); ring.append([p + (x * cos(roll + tau * k / sides) + y * sin(roll + tau * k / sides)) * r[i] for k in range(sides)])
    for i in range(len(pts) - 1):
        c = (pts[i] + pts[i + 1]) / 2
        for k in range(sides): q = [ring[i][k], ring[i][(k + 1) % sides], ring[i + 1][(k + 1) % sides], ring[i + 1][k]]; m.face(q, cols[i], V(q).mean(0) - c)
def crest(m, base, fwd, h, width, curl, cols, thick=.3, teeth=4, streaks=1, taper=.45, lip=.16):
    """a breaking wave: rises from base, leans along fwd and rolls over in a curl that tightens towards the tip. curl = how far the tip has turned (radians). One length per colour.
    The cross-section is a flat diamond, thick in the middle and sharp at both edges; the lip is foam in three tones, blunt blocky lumps of uneven length that curl on inwards (points would read as fangs). Returns tip, direction, side."""
    base, f = V(base), unit(fwd); up = V(0, 1, 0); s = np.cross(up, f); n = len(cols); p, st = base, []; le = [1.25 - .9 * (i + .5) / n for i in range(n)]; le = [h * x / sum(le) for x in le]
    for i in range(n + 1):
        u = i / n; a = curl * u ** 1.7; d = up * cos(a) + f * sin(a); nor = f * cos(a) - up * sin(a); w = width * (1 - taper * u) / 2; t = thick * (.12 + .88 * (1 - u) ** .8) / 2
        st.append((p - s * w, p + nor * t * .7, p + s * w, p - nor * t, nor, d, w))
        if i < n: a2 = curl * ((i + .5) / n) ** 1.7; p = p + (up * cos(a2) + f * sin(a2)) * le[i]
    for i, c in enumerate(cols):
        a, b = st[i], st[i + 1]; nor = (a[4] + b[4]) / 2
        for j, o, k in ((0, nor, .0), (1, nor, .1), (2, -nor, .16), (3, -nor, .04)):
            q = [a[j], a[(j + 1) % 4], b[(j + 1) % 4], b[j]]; g = np.cross(q[1] - q[0], q[2] - q[1]); g = g if g @ o > 0 else -g; m.face(q, mix(mix(c, DEEP, .3) if j < 2 else c, FOAM, k), g)
        if i and i <= streaks * (n - 1) and i < n - 1:                                                               # a step of foam on the back, left and right in turn
            j = 2 + (i & 1); L, C = (a[j], b[j]), (a[(j + 1) % 4], b[(j + 1) % 4]); x, y = .3 + .1 * noise(i, 3), .62 + .1 * noise(i, 5); z = (x + y) / 2; q = [L[0] + (C[0] - L[0]) * (z - .05), L[0] + (C[0] - L[0]) * (z + .05), L[1] + (C[1] - L[1]) * (z + .16), L[1] + (C[1] - L[1]) * (z + .06)]; m.face([v - nor * .012 for v in q], mix(PALE, FOAM, i / n), -nor, lit=False)
    (l0, _, r0, _, _, _, _), (l, _, r, _, nor, d, w) = st[-2], st[-1]; a = curl + .9; e = up * cos(a) + f * sin(a); x0 = 0.
    for k in range(teeth):
        x1 = (k + 1 + (.22 * noise(k, 2) if k < teeth - 1 else 0)) / teeth; b0, b1 = l + (r - l) * x0, l + (r - l) * x1; z = h * lip * (.35, .8, .5, 1., .4)[k % 5]; t0 = (b0 + b1) / 2 + e * z; g = (b1 - b0) * .44
        m.face([b0, b1, t0 + g, t0 - g], FOAMS[(0, 1, 0, 2, 1)[k % 5]], lit=False); back = .3 + .3 * abs(noise(k, 11)); m.face([v - nor * .014 for v in (b0, b1, b1 + (r0 - r) * back * x1 + (l0 - l) * back * (1 - x1), b0 + (l0 - l) * back * (1 - x0) + (r0 - r) * back * x0)], FOAMS[(1, 0, 2, 0, 1)[k % 5]], -nor, lit=False); x0 = x1
    return l + (r - l) / 2, e, s
def drop(m, c, vel, r):
    """a flying drop: a kite stretched along its path, one light and one darker half, always seen from its flat side."""
    d = unit(vel); w = unit(np.cross(d, m.eye - V(c))) * r; a, b, n = V(c) - d * r * 2.4, V(c) + d * r * 1.1, V(c) + d * r * .35
    m.face([a, n - w, b, b], FOAM, lit=False); m.face([a, n + w, b, b], LIGHT, lit=False)
def drops(m, at, n, t, speed, up, size, seed=0, g=.05, spread=1.):
    """thrown water on real arcs. t in ticks since the throw. 2 quads a drop."""
    for i in range(n):
        a = tau * i / n + noise(i, seed) * .5; v = speed * (.6 + .4 * abs(noise(i, seed + 1))) * spread; vy = up * (.6 + .4 * abs(noise(i, seed + 2))); q = V(at) + (cos(a) * v * t, vy * t - g * t * t / 2, sin(a) * v * t); k = 1 - .5 * clamp(t / 16)
        if q[1] > .05 and k > 0: drop(m, q, (cos(a) * v, vy - g * t, sin(a) * v), size * k)
def pearl(m, c, r, bands=3, alpha=1.):
    """a pearl as pixel art draws one: a round outline in flat bands, lit from the upper left, cream over pink over pale blue, and one small highlight. bands + 1 quads."""
    c = V(c); n = unit(m.eye - c); h = unit(np.cross((0, 1, 0), n)); w = np.cross(n, h); x, y = h * .8 + w * .6, w * .8 - h * .6; T = (0xFFFFF6E4, 0xFFF8E8D6, 0xFFF0D3D3, 0xFFDCC5DA, 0xFFB8CBE6); fade = lambda q: int((q >> 24) * alpha) << 24 | q & 0xFFFFFF
    f = [pi * (i + .5) / (bands + 1) for i in range(bands + 1)]; P = lambda u, v: c + (x * u + y * v) * r
    for i in range(bands): p, q = f[i], f[i + 1]; m.face([P(-sin(p), cos(p)), P(sin(p), cos(p)), P(sin(q), cos(q)), P(-sin(q), cos(q))], fade(T[round(i * 4 / (bands - 1))]), lit=False)
    m.face([P(-.18, .72) + n * .01, P(.16, .72) + n * .01, P(.16, .42) + n * .01, P(-.18, .42) + n * .01], fade(0xFFFFFFFF), lit=False)
def foamline(m, y, r, h, cols, segs, turn=0., broken=0.):
    """a low wall of water on the ground: outer or inner side and the crest that runs along it. 2 quads a length; broken lifts and drops the crest."""
    P = lambda a, q, z: V(cos(a) * q, z, sin(a) * q); top = [y + h * (1 + broken * noise(i % segs, 6)) for i in range(segs + 1)]
    for i in range(segs):
        a, b = turn + tau * i / segs, turn + tau * (i + 1) / segs; o = P((a + b) / 2, 1, 0); w = h * .9
        m.face([P(a, r + w, y), P(b, r + w, y), P(b, r, top[i + 1]), P(a, r, top[i])], cols[0], o + (0, .6, 0)); m.face([P(a, r - w, y), P(b, r - w, y), P(b, r, top[i + 1]), P(a, r, top[i])], cols[(i & 1) + 1 if len(cols) > 2 else 1], (0, .6, 0) - o)
