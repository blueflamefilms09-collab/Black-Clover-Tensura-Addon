"""The solids all Veil-Dancer Empress effects are built from: sheer silk bands with a bright hem, petals, petal arrows, pearls, roses. m = the preview tool's Fx (names of OrderMesh; face, gem and lit=False are still to be appended there)."""
from math import sin, cos, pi, tau, sqrt
WHITE, PEARL, SILVER, SHADE = 0xFFFFF8FC, 0xFFF0EAF6, 0xFFC4CAE0, 0xFF8E96B8
BLUSH, PINK, ROSE, WINE, GOLD, OLD = 0xFFFFD2DE, 0xFFF49AB6, 0xFFE8708E, 0xFFA83A62, 0xFFF0D088, 0xFFC09048
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3                       # quick start, soft end
fall = lambda x: clamp(x) ** 2.2                               # slow start, hard end
mix = lambda a, b, k: tuple(p + (q - p) * k for p, q in zip(a, b))
add = lambda a, b, k=1.: tuple(p + q * k for p, q in zip(a, b))
sub = lambda a, b: tuple(p - q for p, q in zip(a, b))
mul = lambda a, k: tuple(p * k for p in a)
rnd = lambda i, s=0: (sin(i * 127.1 + s * 311.7) * 43758.5453) % 1
polar = lambda c, a, r, y=0.: (c[0] + cos(a) * r, c[1] + y, c[2] + sin(a) * r)
def cross(a, b): return a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]
def norm(a): n = sqrt(sum(p * p for p in a)) or 1; return tuple(p / n for p in a)
sheer = lambda c, k: c & 0xFFFFFF | int(255 * clamp(k)) << 24

def silk(m, pts, wide, cols, half=.018, hem=WHITE):
    """a band of cloth along pts (n+1 points). wide = half-width vector per point, cols = colour per length. Two broad sides and two bright edges per length, real thickness, no gaps: 1 broad side and at most 2 thin edges are drawn."""
    N = []
    for i in range(len(pts)): N.append(norm(cross(sub(pts[min(i + 1, len(pts) - 1)], pts[max(i - 1, 0)]), wide[i])))
    for i in range(len(pts) - 1):
        a, b, u, v, p, q = pts[i], pts[i + 1], wide[i], wide[i + 1], mul(N[i], half), mul(N[i + 1], half); c = cols[i % len(cols)]
        if max(map(abs, u + v)) < .01: continue
        for s in (1, -1): m.face([add(add(a, u, -1), p, s), add(add(b, v, -1), q, s), add(add(b, v), q, s), add(add(a, u), p, s)], c, mul(add(N[i], N[i + 1]), s))
        if hem is not None:
            for s in (1, -1): m.face([add(add(a, u, s), p, 1.4), add(add(b, v, s), q, 1.4), add(add(b, v, s), q, -1.4), add(add(a, u, s), p, -1.4)], hem, mul(add(u, v), s), False)

def petal(m, c, size, spin, lean, col, lit=True):
    """one falling petal: a thin little plate, longer than wide."""
    if size < .02: return
    a, b, k, d = cos(spin), sin(spin), cos(lean), sin(lean); m.box(c, mul((a, 0, b), size * .5), mul((-b * d, k, a * d), size * .32), mul((-b * k, -d, a * k), size * .07), col, lit)

dot = lambda a, b: sum(p * q for p, q in zip(a, b))
def leaf(m, b, e, w, n, cols, lift, at=.45, lit=True):
    """a closed petal from base b to tip e: two thick halves that meet in a raised middle rib. w = half-width vector, n = the side the rib stands up on. 4 faces, 2 of them seen."""
    mid = mix(b, e, at)
    for h, up in ((lift, 1), (-.45 * lift, -1)):
        rib = add(mid, n, h)
        for s, c in ((1, cols[0]), (-1, cols[1])):
            S = add(mid, w, s); nn = norm(cross(sub(e, S), sub(rib, S))); m.face([S, e, rib, b], c, mul(nn, up if dot(nn, n) > 0 else -up), lit)

def bloom(m, c, r, open_, spin=0., cols=(ROSE, PINK), n=5, heart=True):
    """a cupped flower: n closed petals round a pearl heart. open_ 0 = bud, 1 = wide open cup. 2 quads a petal, 3 for the heart."""
    if r < .04: return
    for k in range(n):
        a = spin + tau * k / n; h = .22 + .95 * open_; o = (cos(a), 0, sin(a)); b = add(c, o, r * .1); e = add(c, (o[0] * sin(h), cos(h) + .12, o[2] * sin(h)), r); nn = norm((o[0] * cos(h), -sin(h), o[2] * cos(h)))
        leaf(m, b, e, mul((-sin(a), 0, cos(a)), r * (.40 + .16 * open_)), nn, (cols[0], cols[-1]), r * .24, .58)     # the rib bulges outwards, so the inside is a cup
    if heart: m.cube(add(c, (0, 1, 0), r * (.3 + .1 * open_)), r * .12, WHITE, False)

def arrow(m, tip, d, n, k=1., cols=(ROSE, PINK)):
    """a petal arrow, about 12 quads: a gold head, a light shaft, three thick petals as its feathers. n = length."""
    if k < .05: return
    d = norm(d); x = norm(cross(d, (.3, .2, 1))); y = cross(d, x); back = add(tip, d, -n); m.bar(add(tip, d, -.8 * k), add(back, d, .3), .05 * k, WHITE, False); m.gem(add(tip, d, -.45 * k), d, .2 * k, 1.0 * k, GOLD, .4)
    for i in range(3): a = tau * i / 3; o = add(mul(x, cos(a)), y, sin(a)); leaf(m, add(back, d, 1.15 * k), add(add(back, o, .62 * k), d, -.35 * k), mul(cross(d, o), .3 * k), o, cols, .16 * k, .6)

def panel(m, A, B, cols, half=.01):
    """cloth between two edges A and B (lists of points): one quad per length and side, no drawn rim."""
    for i in range(len(A) - 1):
        n = norm(add(cross(sub(A[i + 1], A[i]), sub(B[i], A[i])), cross(sub(B[i + 1], B[i]), sub(B[i + 1], A[i + 1]))))
        for s in (1, -1): m.face([add(p, n, half * s) for p in (A[i], A[i + 1], B[i + 1], B[i])], cols[min(i, len(cols) - 1)], mul(n, s))
def rim(m, A, col, half=.018, first=0):
    """a thin lace-coloured thread along an edge."""
    for i in range(first, len(A) - 1): d = sub(A[i + 1], A[i]); u = norm(cross(d, (.2, .1, 1))); m.face([add(A[i], u, half), add(A[i + 1], u, half), add(A[i + 1], u, -half), add(A[i], u, -half)], col, None, False)
