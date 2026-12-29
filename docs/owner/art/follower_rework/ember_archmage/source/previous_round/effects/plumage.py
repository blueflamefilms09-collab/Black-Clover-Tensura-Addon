"""Shared shapes of the three Ember Archmage effects: one flame feather, a few helpers. Colours are taken from her armour and her phoenix."""
from math import sin, cos, pi, tau
import numpy as np
WHITE, GOLD, AMBER, FIRE, RED, WINE = 0xFFFFF3C8, 0xFFFFD163, 0xFFFFA032, 0xFFF2601E, 0xFFC4281E, 0xFF7E1020; TRIM, GEM = 0xFFE8B84C, 0xFFF4363D; ROCK, ROCK2, COAL = 0xFF4A3038, 0xFF35222B, 0xFF24161D
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); clamp = lambda x: min(1., max(0., x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; back = lambda x: 1 + 2.2 * (clamp(x) - 1) ** 3 + 1.2 * (clamp(x) - 1) ** 2
unit = lambda v: V(v) / (np.linalg.norm(v) or 1); smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
def mix(a, b, t): t = clamp(t); return 0xFF000000 | sum(int((a >> s & 255) * (1 - t) + (b >> s & 255) * t) << s for s in (0, 8, 16))

def feather(m, root, d, n, length, width, col, heart=None, thick=.05, wide=.55):
    """a solid kite, flat face along n: 2 faces and 4 edges, of which at most 3 are seen; heart = a smaller unlit kite lying on both faces (1 seen)."""
    root, d = V(root), unit(d); s = unit(np.cross(d, n)); n = np.cross(s, d); w = width / 2; P = [root, root + d * length * wide + s * w, root + d * length, root + d * length * wide - s * w]; c = sum(P) / 4
    for q in (1, -1): m.face([p + n * thick * q for p in P], col, n * q)
    for i in range(4): a, b = P[i], P[(i + 1) % 4]; e = np.cross(b - a, n); e = e if e @ ((a + b) / 2 - c) > 0 else -e; m.face([a - n * thick, b - n * thick, b + n * thick, a + n * thick], col, e)
    if heart:
        H = [root + d * length * .2, root + d * length * wide * .95 + s * w * .5, root + d * length * .86, root + d * length * wide * .95 - s * w * .5]
        for q in (1, -1): m.face([p + n * thick * 1.5 * q for p in H], heart, n * q, lit=False)

def rock(m, c, x, up, out, col, taper=.6, skew=0.):
    """a rough block: like box, but the top is smaller and pushed aside; at most 3 of its 6 faces are seen."""
    c, x, up, out = V(c), V(x), V(up), V(out); B = [c - up + x * i + out * j for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))]; T = [c + up + x * (taper * i + skew) + out * taper * j for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))]; m.face(T, col, up); m.face(B, col, -up)
    for i in range(4): j = (i + 1) % 4; q = [B[i], B[j], T[j], T[i]]; n = np.cross(B[j] - B[i], T[i] - B[i]); n = n if n @ (sum(q) / 4 - c) > 0 else -n; m.face(q, col, n)
