"""The solids all Hollow Star effects are built from: the dead stars, gold links and night plates she wears on her hat. m = the preview tool's Fx (names of OrderMesh)."""
from math import sin, cos, pi, tau, sqrt, atan2
VOID, NIGHT, INDIGO, VIOLET, LILAC, PALE = 0xFF0A0614, 0xFF1A1442, 0xFF3A2F86, 0xFF8A5AF0, 0xFFC8B4FF, 0xFFFFF8E8
GOLD, DEEP, DEAD, ASH = 0xFFE8C460, 0xFFA87830, 0xFFA5A0B8, 0xFF68627E
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3                       # quick start, soft end
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))          # soft at both ends
fall = lambda x: clamp(x) ** 2.4                               # slow start, hard end
mix = lambda a, b, k: tuple(p + (q - p) * k for p, q in zip(a, b))
add = lambda a, b, k=1.: tuple(p + q * k for p, q in zip(a, b))
mul = lambda v, k: tuple(i * k for i in v)
rnd = lambda i, s=0: (sin(i * 127.1 + s * 311.7) * 43758.5453) % 1
polar = lambda c, a, r, y=0.: (c[0] + cos(a) * r, c[1] + y, c[2] + sin(a) * r)
cross = lambda a, b: (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
norm = lambda v: mul(v, 1 / (sqrt(sum(i * i for i in v)) or 1))

def axes(spin, tilt):
    """three square directions, turned about the up axis by spin and leaned by tilt."""
    a, b, c, d = cos(spin), sin(spin), cos(tilt), sin(tilt); x, y, z = (a, 0, b), (-b * d, c, a * d), (-b * c, -d, a * c); return x, y, z
def turned(m, c, half, spin, tilt, col, lit=True):
    m.box(c, *(mul(d, h) for d, h in zip(axes(spin, tilt), half if isinstance(half, tuple) else (half,) * 3)), col, lit)
def dead_star(m, c, r, spin, full=True, tilt=.35):
    """a burnt-out star as on her hat: a grey crust that has broken open on one side, violet light and a white heart in the hole.
    full = a thick slab, two uneven crust pieces on it, core, heart and a dark pit (about 17 quads); else slab, one piece and core (9)."""
    if r < .03: return
    A = axes(spin, tilt)
    def b(at, half, col, lit=True): m.box(tuple(c[i] + r * sum(A[k][i] * at[k] for k in range(3)) for i in range(3)), *(mul(A[k], r * half[k]) for k in range(3)), col, lit)
    b((0, -.52, 0), (.98, .46, .92), DEAD)
    if full: b((-.50, .46, -.06), (.44, .50, .98), DEAD); b((.44, .36, -.56), (.46, .40, .42), ASH); b((.40, .24, .36), (.38, .38, .42), VIOLET, False); b((.46, .36, .50), (.24, .26, .34), PALE, False); b((-.30, -.50, .90), (.26, .22, .06), NIGHT); b((-.50, .97, -.35), (.22, .05, .28), NIGHT)
    else: b((-.42, .42, -.10), (.50, .48, .84), ASH); b((.40, .26, .10), (.36, .40, .60), VIOLET, False)
def gold_star(m, c, r, spin, col=GOLD):
    """the four-pointed star of her staff and hat: one long gem up, one across."""
    if r < .03: return
    m.gem(c, (0, 1, 0), r * .34, r * 2, col, spin, lit=False); m.gem(c, (cos(spin), 0, sin(spin)), r * .34, r * 1.7, col, 0, lit=False)
def spark(m, c, r, spin, col=GOLD): turned(m, c, r, spin, .7, col, False)         # a small star: one cube on its corner
def link(m, a, b, k, half, col, lit=True):
    """a square rod that grows from a to b (k 0..1). Its ends sit inside the stars, so they are not drawn: 2 quads instead of 3."""
    if k <= .03: return
    b = mix(a, b, k); d = norm(add(b, a, -1)); x = norm(cross((1, 0, 0) if abs(d[1]) > .95 else (0, 1, 0), d)); y = cross(d, x); c = lambda p, i, j: add(add(p, x, i * half), y, j * half)
    for n, (i, j), (u, v) in ((x, (1, -1), (1, 1)), (mul(x, -1), (-1, 1), (-1, -1)), (y, (1, 1), (-1, 1)), (mul(y, -1), (-1, -1), (1, -1))): m.face([c(a, i, j), c(b, i, j), c(b, u, v), c(a, u, v)], col, n, lit)
def broken_ring(m, c, r, n, gap, turn, half, high, col, grow=1., lit=True, alt=None):
    """a raised ring on the ground made of n uneven blocks, with one opening of `gap` places. high = height of the tallest block."""
    for k in range(n):
        if k / n > grow: break
        a = turn + tau * (k + .5) / (n + gap); l = r * tau / (n + gap) * (.40 + .09 * rnd(k, 3)); h = high * (.55 + .45 * rnd(k, 8))
        m.box(polar(c, a, r + half * .6 * (rnd(k, 5) - .5), h), mul((cos(a), 0, sin(a)), half), (0, h, 0), mul((-sin(a), 0, cos(a)), l), alt if alt and k % 3 == 1 else col, lit)
def slab(m, corners, out, thick, col, rim, inner=None, halves=False):
    """a solid plate from its corners (in order): dark faces, and every edge has thickness and is lit in the colour of the rim. halves = big faces in two pieces, so things standing on them sort in front."""
    f = [add(v, out, thick / 2) for v in corners]; b = [add(v, out, -thick / 2) for v in corners]; n = len(corners); mid = tuple(sum(v[i] for v in corners) / n for i in range(3)); q = lambda p: p if n == 4 else p + [p[2]]
    for p in ([[v[0], mix(v[0], v[1], .5), mix(v[3], v[2], .5), v[3]] for v in (f, b)] + [[mix(v[0], v[1], .5), v[1], v[2], mix(v[3], v[2], .5)] for v in (f, b)]) if halves else (q(f), q(b)): front = sum((p[0][i] - corners[0][i]) * out[i] for i in range(3)) > 0; m.face(p, col if front else inner or col, out if front else mul(out, -1))
    for i in range(n): j = (i + 1) % n; e = mix(corners[i], corners[j], .5); m.face([f[i], f[j], b[j], b[i]], rim, add(e, mid, -1), False)
