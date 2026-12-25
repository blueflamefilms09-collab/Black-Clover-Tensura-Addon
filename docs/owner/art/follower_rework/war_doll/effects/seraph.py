"""What all three War-Doll effects are made of: porcelain feathers, halo blades, gold, the blue core. Script-written OrderMesh shapes (Java shapes in the port), no Blender."""
import numpy as np
from math import sin, cos, pi, tau
HOT, IVORY, PORC, SHADE, GOLD, BRASS, NAVY, CORE, SKY, BAND = 0xFFFFFBEA, 0xFFFFF3D2, 0xFFFBF7F0, 0xFFC3CAE6, 0xFFFFCB4F, 0xFFE3AE45, 0xFF35479E, 0xFF62BEFF, 0xFF9ED8FF, 0xFFA9C4F2
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3                     # quick start, soft stop
heavy = lambda x: clamp(x) ** 2.2                           # slow start: a falling thing
V = lambda *a: np.array(a, float)
unit = lambda v: v / (np.linalg.norm(v) or 1)
mix = lambda a, b, k: a * (1 - k) + b * k

def feather(m, root, d, face, L, w=.2, gold=1., col=PORC):
    """a blade feather like the worn ones: a porcelain slab cut to a long slanted point, one thin gold edge, a pale blue band before the tip. d = where it points, face = its flat side. 5 to 8 faces seen"""
    if L < .06: return
    d = unit(d); s = unit(np.cross(face, d)); n = np.cross(d, s); h = n * w * .13; band = gold and L > .5
    A = [root - s * w * .32, root + s * w * .5, root + d * L + s * w * .5, root + d * L * .66 - s * w * .5]                  # the long side is the gold one
    q = lambda u, side: root + d * L * u + s * w * side
    for k in (1, -1):
        if band:                                               # three tiles that touch and never overlap, so the painter's order cannot fail
            m.face([A[0] + h * k, A[1] + h * k, q(.52, .5) + h * k, q(.52, -.46) + h * k], col, n * k); m.face([q(.52, -.46) + h * k, q(.52, .5) + h * k, q(.66, .5) + h * k, A[3] + h * k], BAND, n * k); m.face([A[3] + h * k, q(.66, .5) + h * k, A[2] + h * k, A[2] + h * k], col, n * k)
        else: m.face([p + h * k for p in A], col, n * k)
    for a in range(4):
        p, r = A[a], A[(a + 1) % 4]; o = np.cross(r - p, n); o = o if o @ ((p + r) / 2 - sum(A) / 4) > 0 else -o; m.face([p + h, r + h, r - h, p - h], (SHADE, GOLD if gold else col, HOT, SHADE)[a], o, lit=a != 2)

def blade(m, c, axis, a, r, L, colour=PORC, tip=GOLD):
    """one halo blade on a ring round `axis`, as worn: a white blade that sweeps outwards to a point, with a thin gold inner edge. up to 5 faces"""
    ax = unit(V(*axis)); x, y = m.across(ax); o = x * cos(a) + y * sin(a); t = np.cross(ax, o); c = V(*c) + o * r; d = unit(t + o * .7); w = unit(np.cross(d, ax)); w = w if w @ o > 0 else -w; h = ax * L * .07
    A, G, B, T = c - d * L * .5, c - d * L * .5 + w * L * .1, c - d * L * .4 + w * L * .36, c + d * L * .75 + w * L * .3
    for k in (1, -1): m.face([A + h * k, G + h * k, T + h * k, T + h * k], tip, ax * k, lit=False); m.face([G + h * k, B + h * k, T + h * k, T + h * k], colour, ax * k)
    for p, q, n, col in ((A, T, -w, tip), (B, T, w, colour), (A, B, -d, colour)): m.face([p + h, q + h, q - h, p - h], col, n)
