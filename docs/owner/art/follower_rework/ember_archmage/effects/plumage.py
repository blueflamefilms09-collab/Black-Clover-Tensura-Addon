"""Shared shapes of the three Ember Archmage effects: her quill (gold shaft, notched barbs, a bend), a small flame feather, a rough rock. Colours are taken from her armour and her phoenix."""
from math import sin, cos, pi, tau
import numpy as np
WHITE, GOLD, AMBER, FIRE, RED, WINE = 0xFFFFF3C8, 0xFFFFD163, 0xFFFFA032, 0xFFF2601E, 0xFFC4281E, 0xFF7E1020; TRIM, GEM = 0xFFE8B84C, 0xFFF4363D; ROCK, ROCK2, COAL = 0xFF4A3038, 0xFF35222B, 0xFF24161D
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); clamp = lambda x: min(1., max(0., x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; back = lambda x: 1 + 2.2 * (clamp(x) - 1) ** 3 + 1.2 * (clamp(x) - 1) ** 2
unit = lambda v: V(v) / (np.linalg.norm(v) or 1); smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
def mix(a, b, t): t = clamp(t); return 0xFF000000 | sum(int((a >> s & 255) * (1 - t) + (b >> s & 255) * t) << s for s in (0, 8, 16))

def two(m, pts, n, col, lit=True):
    """a thin plate seen from both sides (one of the two faces is always dropped)."""
    m.face(pts, col, n, lit); m.face(pts[::-1], col, -V(n), lit)

def quill(m, root, d, n, L, W, col, tip, bend=.35, shaft=TRIM, eye=None, fold=.22):
    """her feather: a gold shaft that bends towards n, and four vanes folded back from it like a roof. The upper vanes start wider than the lower ones end: that step is the notch in the edge.
    tip = colour of the upper vanes, unlit. eye = colour of a small lit gem near the end. Seen: 4 vanes, 2 to 3 shaft faces, 4 for an eye."""
    root, d = V(root), unit(d); s = unit(np.cross(d, n)); n = np.cross(s, d); at = lambda t: root + d * L * (t - .12 * bend * t * t) + n * L * bend * t * t; w = W / 2
    for q in (1, -1):
        e = lambda t, x: at(t) + s * q * w * x - n * w * x * fold; nn = unit(n + s * q * fold)
        two(m, [at(.1), e(.26, .6), e(.58, .72), at(.5)], nn, col); two(m, [at(.42), e(.5, 1.), e(.74, .66), at(1.)], nn, tip, False)
    a, b = at(0), at(.72); g = (b - a) / 2; u = unit(np.cross(s, g)); th = W * .055; m.box((a + b) / 2 + u * th * .4 - n * L * bend * .02, g, s * th, u * th, shaft)
    if eye: m.gem(at(.72) + u * W * .05, at(.8) - at(.7), W * .15, L * .2, eye, lit=False)

def feather(m, root, d, n, length, width, col, heart=None, thick=.05, wide=.55):
    """the small one, for far pieces: a solid kite, 2 faces and 4 edges, of which at most 3 are seen; heart = a smaller unlit kite on both faces (1 seen)."""
    root, d = V(root), unit(d); s = unit(np.cross(d, n)); n = np.cross(s, d); w = width / 2; P = [root, root + d * length * wide + s * w, root + d * length, root + d * length * wide - s * w]; c = sum(P) / 4
    for q in (1, -1): m.face([p + n * thick * q for p in P], col, n * q)
    for i in range(4): a, b = P[i], P[(i + 1) % 4]; e = np.cross(b - a, n); e = e if e @ ((a + b) / 2 - c) > 0 else -e; m.face([a - n * thick, b - n * thick, b + n * thick, a + n * thick], col, e)
    if heart:
        H = [root + d * length * .2, root + d * length * wide * .95 + s * w * .5, root + d * length * .86, root + d * length * wide * .95 - s * w * .5]
        for q in (1, -1): m.face([p + n * thick * 1.5 * q for p in H], heart, n * q, lit=False)

def rock(m, c, x, up, out, col, taper=.6, skew=0., cap=True):
    """a rough block: like box, but the top is smaller and pushed aside; at most 3 of its 6 faces are seen."""
    c, x, up, out = V(c), V(x), V(up), V(out); B = [c - up + x * i + out * j for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))]; T = [c + up + x * (taper * i + skew) + out * taper * j for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))]
    if cap: m.face(T, col, up); m.face(B, col, -up)
    for i in range(4): j = (i + 1) % 4; q = [B[i], B[j], T[j], T[i]]; k = np.cross(B[j] - B[i], T[i] - B[i]); k = k if k @ (sum(q) / 4 - c) > 0 else -k; m.face(q, col, k)
