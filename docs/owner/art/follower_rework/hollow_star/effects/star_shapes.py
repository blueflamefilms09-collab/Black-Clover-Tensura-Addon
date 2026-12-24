"""The solids all Hollow Star effects are built from: the dead stars, gold links and night plates she wears on her hat. m = the preview tool's Fx (names of OrderMesh)."""
from math import sin, cos, pi, tau, sqrt, atan2
VOID, NIGHT, INDIGO, VIOLET, LILAC, PALE = 0xFF0A0614, 0xFF1A1442, 0xFF3A2F86, 0xFF8A5AF0, 0xFFC8B4FF, 0xFFFFF8E8
GOLD, DEEP, DEAD, ASH = 0xFFE8C460, 0xFFA87830, 0xFFA5A0B8, 0xFF68627E
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3                       # quick start, soft end
fall = lambda x: clamp(x) ** 2.4                               # slow start, hard end
mix = lambda a, b, k: tuple(p + (q - p) * k for p, q in zip(a, b))
add = lambda a, b, k=1.: tuple(p + q * k for p, q in zip(a, b))
rnd = lambda i, s=0: (sin(i * 127.1 + s * 311.7) * 43758.5453) % 1
polar = lambda c, a, r, y=0.: (c[0] + cos(a) * r, c[1] + y, c[2] + sin(a) * r)

def axes(spin, tilt):
    """three square directions, turned about the up axis by spin and leaned by tilt."""
    a, b, c, d = cos(spin), sin(spin), cos(tilt), sin(tilt); x, y, z = (a, 0, b), (-b * d, c, a * d), (-b * c, -d, a * c); return x, y, z
def turned(m, c, half, spin, tilt, col, lit=True):
    m.box(c, *(tuple(v * h for v in d) for d, h in zip(axes(spin, tilt), half if isinstance(half, tuple) else (half,) * 3)), col, lit)
def dead_star(m, c, r, spin, open_=1.):
    """a grey burnt-out star: a turned cube with a dark crust plate, and the violet light that is left inside, showing as a seam round its middle."""
    if r < .02: return
    turned(m, c, r, spin, .5, DEAD)
    if open_ > 0: turned(m, c, (r * 1.1, r * .16, r * 1.1), spin, .5, VIOLET, False)
    if r > .45: turned(m, c, (r * .5, r * 1.14, r * .5), spin, .5, ASH)
def gold_star(m, c, r, spin, col=GOLD):
    """the four-pointed star of her staff and hat: one long gem up, one across."""
    if r < .02: return
    m.gem(c, (0, 1, 0), r * .3, r * 2, col, spin, lit=False); m.gem(c, (cos(spin), 0, sin(spin)), r * .3, r * 1.7, col, 0, lit=False)
def link(m, a, b, k, half, col, lit=True):
    """a line that grows from a to b (k 0..1)."""
    if k > .03: m.bar(a, mix(a, b, k), half, col, lit)
def arc(m, c, ax, ay, r, a0, a1, n, half, col, lit=True):
    """a ring with a gap, as she wears it: n straight bars from angle a0 to a1 in the plane ax, ay."""
    P = lambda t: tuple(c[i] + (ax[i] * cos(t) + ay[i] * sin(t)) * r for i in range(3))
    for k in range(n): m.bar(P(a0 + (a1 - a0) * k / n), P(a0 + (a1 - a0) * (k + 1) / n), half, col, lit)
