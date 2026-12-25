"""What all three War-Doll effects are made of: porcelain feathers, halo blades, gold, the blue core. Script-written OrderMesh shapes (Java shapes in the port), no Blender."""
import numpy as np
from math import sin, cos, pi, tau
HOT, IVORY, PORC, SHADE, GOLD, BRASS, NAVY, CORE, SKY = 0xFFFFFBEA, 0xFFFFF3D2, 0xFFF6F7FF, 0xFFC3CAE6, 0xFFFFCB4F, 0xFFC98A2C, 0xFF35479E, 0xFF62BEFF, 0xFF9ED8FF
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3                     # quick start, soft stop
heavy = lambda x: clamp(x) ** 2.2                           # slow start: a falling thing
V = lambda *a: np.array(a, float)
unit = lambda v: v / (np.linalg.norm(v) or 1)
mix = lambda a, b, k: a * (1 - k) + b * k

def feather(m, root, d, face, L, w=.2, gold=1., col=PORC):
    """a mechanical feather: a porcelain slab cut to a slanted point, with a gold leading edge. d = where it points, face = its flat side. 5 to 6 faces seen"""
    if L < .06: return
    d = unit(d); s = unit(np.cross(face, d)); n = np.cross(d, s); h = n * w * .13
    P = [root - s * w * .32, root + s * w * .5, root + d * L + s * w * .5, root + d * L * .74 - s * w * .5]                 # the long side is the gold one
    m.face([p + h for p in P], col, n); m.face([p - h for p in P], col, -n)
    for a in range(4):
        p, q = P[a], P[(a + 1) % 4]; o = np.cross(q - p, n); o = o if o @ ((p + q) / 2 - sum(P) / 4) > 0 else -o; m.face([p + h, q + h, q - h, p - h], col if a != 2 else HOT, o, lit=a != 2)
    m.box(root + s * w * .5 + d * L * .4, d * L * .4 * gold, s * w * .1, n * w * .22, GOLD)

def blade(m, c, axis, a, r, L, colour=GOLD, tip=HOT):
    """one halo blade on a ring round `axis`: a gold arc piece whose hot point leads the turn. up to 7 faces"""
    ax = unit(V(*axis)); x, y = m.across(ax); o = x * cos(a) + y * sin(a); t = np.cross(ax, o); c = V(*c) + o * r
    m.box(c, unit(t - o * .15) * L * .5, o * L * .12, ax * L * .1, colour); m.gem(c + t * L * .62 + o * L * .1, unit(t + o * .55), L * .17, L * .95, tip, pi / 4, lit=False)
