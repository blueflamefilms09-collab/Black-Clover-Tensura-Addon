"""Shapes shared by the Cinder Sage's effects. All of them are OrderMesh faces and boxes; faces that nobody can see are left out, that is what pays for the detail."""
from math import sin, cos, pi, tau
HOT, GOLD, FIRE, RUST, DEEP = 0xFFFFF1C0, 0xFFFFB23E, 0xFFFF7A2A, 0xFFC2431A, 0xFF7A2412; CHAR, BRASS, PAPER, EDGE = 0xFF2E2530, 0xFFB8894A, 0xFFEBD9B0, 0xFFC4A878
clamp = lambda x: min(1., max(0., x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; back = lambda x: 1 + 2.2 * (clamp(x) - 1) ** 3 + 1.2 * (clamp(x) - 1) ** 2; fall = lambda x: clamp(x) ** 2.2
add = lambda *v: tuple(map(sum, zip(*v))); mul = lambda v, k: tuple(q * k for q in v)

def slab(m, c, ax, ay, az, colour, skip="", lit=True, top=None):
    """OrderMesh.box without the faces named in skip (x X y Y z Z: minus and plus side). top = another colour for the +y face."""
    A = (ax, ay, az)
    for i in range(3):
        n, u, v = A[i], A[(i + 1) % 3], A[(i + 2) % 3]
        for s, k in ((-1, "xyz"[i]), (1, "XYZ"[i])):
            if k not in skip: p = add(c, mul(n, s)); hot = top and k == "Y"; m.face([add(p, mul(u, a), mul(v, b)) for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))], top if hot else colour, mul(n, s), lit and not hot)

def flame(m, c, w, h, turn, colours, t=0., lean=(0, 0), lit=False):
    """a stepped tongue: square storeys that narrow upward, each one set off from the one below so that the outline has steps; the last ends in a point. Two quads a storey are seen. c = its foot."""
    n = len(colours); y, ox, oz = 0., 0., 0.
    for s in range(n):
        hh = h * {2: (.5, .5), 3: (.36, .3, .34), 4: (.28, .24, .22, .26)}[n][s]; a = turn + s * .35 + .1 * sin(t * .5 + s); lo = w * (1 - .8 * s / n); hi = 0 if s == n - 1 else lo * .62; sway = .22 * w * (s + 1); nx, nz = ox + lean[0] * hh + sway * sin(t * .45 + s * 1.7 + turn), oz + lean[1] * hh + sway * cos(t * .4 + s * 1.3 + turn * 2)
        P = lambda k, r, px, pz, q: add(c, (px + cos(a + k * pi / 2) * r * 1.3, q, pz + sin(a + k * pi / 2) * r * 1.3))
        for k in range(4): b = a + (k + .5) * pi / 2; m.face([P(k, lo, ox, oz, y), P(k + 1, lo, ox, oz, y), P(k + 1, hi, nx, nz, y + hh), P(k, hi, nx, nz, y + hh)], colours[s], (cos(b), .15, sin(b)), lit)
        ox, oz, y = nx, nz, y + hh * .93
