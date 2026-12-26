"""Shapes all of the Void Fletcher's effects share: her dark stars, her arrows, her constellation lines. Everything is a solid made of m.face / m.bar / m.cube / m.gem / m.ring (names of OrderMesh)."""
from math import sin, cos, pi, tau, sqrt
VOID, DEEP, VIO, LIT, HOT, GOLD = 0xFF150B28, 0xFF3E2080, 0xFF7A34D8, 0xFFB673FF, 0xFFF6EAFF, 0xFFD8A850
RAY = (0xFFE6C6FF, 0xFFB673FF, 0xFF7A34D8, 0xFF4E279E)                             # four steps for the four faces of a spike, unlit: its facets show by day and by night
NIGHT = (0xFF8A56D8, 0xFF5A2FAE, 0xFF33206A, 0xFF1E1238); FIRE = (0xD0C890FF, 0xD0934CEB, 0xD05F2BB8, 0xD03A1C7C); TIP = (0xFFFFF8FF, 0xFFE6C6FF, 0xFFB673FF, 0xFF8A48E0)
clamp = lambda x: min(1., max(0., x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; rush = lambda x: clamp(x) ** 2
add = lambda a, b, k=1.: tuple(p + q * k for p, q in zip(a, b)); mix = lambda a, b, k: tuple(p + (q - p) * k for p, q in zip(a, b)); sub = lambda a, b: tuple(p - q for p, q in zip(a, b))
def norm(v): l = sqrt(sum(x * x for x in v)) or 1; return tuple(x / l for x in v)
def fade(c, k): return int((c >> 24 & 255) * clamp(k)) << 24 | c & 0xFFFFFF
def hash1(i, s=0): return (sin(i * 127.1 + s * 311.7) * 43758.5453) % 1

def spike(m, c, d, half, length, col, turn=0., lit=True):
    """a pyramid of 4 faces on an open base: the ray of a star, a thorn, a flame. col: one colour, or four (one per face, then drawn unlit)"""
    d = norm(d); x, y = m.across(d); tip = add(c, d, length); q = [add(c, x * cos(turn + k * pi / 2) + y * sin(turn + k * pi / 2), half) for k in range(4)]
    for k in range(4): a = turn + k * pi / 2 + pi / 4; n = (x * cos(a) + y * sin(a)) * length + m.across(d)[0] * 0; n = add(n, d, half * .7); m.face([q[k], q[(k + 1) % 4], tip, tip], col if isinstance(col, int) else col[k], n, lit and isinstance(col, int))

def star(m, c, size, turn=0., axis=(0, 0, 1), core=VOID, ray=RAY, rays=4, lit=False):
    """the dark star: a black heart cube with four long rays in the plane across `axis`"""
    if size < .03: return
    x, y = m.across(axis)
    for k in range(rays): a = turn + k * tau / rays; spike(m, c, x * cos(a) + y * sin(a), size * .2, size * (1 if k % 2 else .72), ray, pi / 4, lit)
    d = x * cos(turn) + y * sin(turn); e = y * cos(turn) - x * sin(turn); z = norm(axis); h = size * .2; m.box(c, d * h, e * h, tuple(v * h * 1.15 for v in z), core)

def arrow(m, tip, d, length=1.3, k=1., glow=RAY):
    """her dark-star arrow, the same drawing as the ones that float behind her: black shaft, gold collar, star head, violet vanes. k = how far it is built (0..1)"""
    if k <= .02: return
    d = norm(d); x, y = m.across(d); L = length * k; b = add(tip, d, -L); neck = add(tip, d, -.34 * length * k); w = length * .024
    m.bar(b, neck, w, VOID); m.box(neck, x * w * 2.6, y * w * 2.6, tuple(v * w * 1.6 for v in d), GOLD)
    spike(m, neck, d, length * .085, length * .36 * k, glow, pi / 4, False)
    for s in (1, -1): spike(m, neck, add(x * s, d, -.25), length * .06, length * .2 * k, glow, pi / 4, False)
    for a in (0, tau / 3, 2 * tau / 3): r = x * cos(a) + y * sin(a); t = y * cos(a) - x * sin(a); m.box(add(add(b, d, length * .11), r, length * .06), r * length * .055, t * length * .009, tuple(v * length * .1 for v in d), VIO)

def line(m, a, b, half, col=LIT, k=1.):
    """a line of a constellation: a thin square bar that grows from a to b"""
    if k > .02: m.bar(a, mix(a, b, k), half, col, lit=False)

def shards(m, c, r, n, size, seed, cols=(VOID, VIO, LIT), up=.35, squash=1.):
    """splinters flying out of a point: r = how far they are"""
    if size < .02: return
    for i in range(n):
        a = i * 2.39996 + seed; h = (hash1(i, seed) - .3) * 1.5 + up; d = (cos(a) * cos(h), sin(h) * squash, sin(a) * cos(h)); q = r * (.55 + .6 * hash1(i, seed + 3))
        m.gem(add(c, d, q), add(d, (0, 1, 0), .4 * hash1(i, 5)), size * .24, size * (.7 + .6 * hash1(i, 9)), cols[i % len(cols)], a + r * 3, lit=cols[i % len(cols)] == VOID)

def tumble(m, c, r, n, size, seed, cols, fall=0., stone=False):
    """break-up of flat or blocky pieces: thin panes of torn night (stone=False) or lumps of rock (stone=True), 3 visible faces each"""
    if size < .02: return
    for i in range(n):
        a = i * 2.39996 + seed; q = r * (.6 + .6 * hash1(i, seed)); p = (c[0] + cos(a) * q, max(size * .3, c[1] + (hash1(i, seed + 1) - .2) * r - fall), c[2] + sin(a) * q); w = a + r * 2.2
        x = norm((cos(w), .5 * sin(w * 1.3), sin(w))); y, z = m.across(x); k = size * (.7 + .6 * hash1(i, 4)); m.box(p, tuple(v * k * .5 for v in x), tuple(v * k * (.42 if stone else .75) for v in y), tuple(v * k * (.4 if stone else .06) for v in z), cols[i % len(cols)])
