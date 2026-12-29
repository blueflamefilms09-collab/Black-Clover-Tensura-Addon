"""The Dawnbreaker's own solids on top of the preview tool's Fx (= OrderMesh plus gem / face): his feather, his sun halo, a flat sunray, his half-sun stone, a tapering beam. In the port they become methods of his layer."""
from math import sin, cos, pi, tau
import numpy as np
WHITE, CREAM, SHADE = 0xFFFFFCEE, 0xFFFFEFC8, 0xFFE9D3B4
SUN, GOLD, DEEP, ORANGE, RED = 0xFFFFE07A, 0xFFF0B63A, 0xFFB9741F, 0xFFF0702C, 0xFFB8391C
V = lambda *a: np.array(a, float)
unit = lambda v: v / (np.linalg.norm(v) or 1)
clamp = lambda x: min(1., max(0., x))
out = lambda x: 1 - (1 - clamp(x)) ** 3
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
rnd = lambda k, j=0: (sin(k * 12.9898 + j * 78.233) * 43758.5453) % 1

def feather(m, root, d, side, length, width, thick=.07, curve=.12, tip=ORANGE, body=WHITE, base=.34):
    """one feather plate, root to tip along d, flat across d and side, bent a little: white vanes with a notch, a gold band, a clear orange point cut to one side, a raised gold quill down the middle of both faces. About 10 quads seen."""
    if length < .05: return
    d = unit(d); s = unit(side - d * (side @ d)); n = np.cross(d, s); w, t = width / 2, thick / 2
    P = lambda z, x, y: root + d * length * z + s * w * x + n * (y + curve * length * (z * z - z))                      # z along, x across, y up; the bend is a flat parabola
    out_ = ((0, base, 0), (.40, 1., 0), (.40, .78, 0), (.66, .98, 0), (.74, .96, 0)); seg = ((0, 1, body), (2, 3, body), (3, 4, GOLD))
    for sg in (1, -1):
        for i, j, col in seg: (z0, a, _), (z1, b, _) = out_[i], out_[j]; m.face([P(z0, -a, t * sg), P(z0, a, t * sg), P(z1, b, t * sg), P(z1, -b, t * sg)], col, n * sg, lit=col == GOLD or sg < 0)
        m.face([P(.74, -.96, t * sg), P(.74, .96, t * sg), P(1, .80, t * sg), P(.86, -.60, t * sg)], tip, n * sg, lit=False)
        m.face([P(0, -.12, (t + .012) * sg), P(0, .12, (t + .012) * sg), P(.7, .07, (t + .012) * sg), P(.7, -.07, (t + .012) * sg)], GOLD, n * sg)
        for i, j, col in seg[:2]: (z0, a, _), (z1, b, _) = out_[i], out_[j]; m.face([P(z0, a * sg, -t), P(z1, b * sg, -t), P(z1, b * sg, t), P(z0, a * sg, t)], SHADE, s * sg)
        e = (1, .80) if sg > 0 else (.86, -.60); m.face([P(.66, .98 * sg, -t), P(*e, -t), P(*e, t), P(.66, .98 * sg, t)], DEEP, s * sg)

def sunray(m, p, d, up, half, length, h, col, lit=True, back=True):
    """a flat-faced sunray: a wide three-cornered base at p, one clear point at p + d * length, a ridge on the `up` side. 2 to 3 quads seen. lit=False: full bright, the two sides in two steps of the colour, so that no side turns brown in the shade."""
    d = unit(d); u = unit(up - d * (up @ d)); s = np.cross(d, u); L, R, T, E = p - s * half, p + s * half, p + u * h, p + d * length; mid = p + d * length / 3 + u * h / 4
    for i, q in enumerate(([L, T, E, E], [T, R, E, E], [R, L, E, E]) + (([L, R, T, T],) if back else ())): n = np.cross(q[1] - q[0], q[2] - q[0]); n = n if n @ (sum(q[:3]) / 3 - mid) > 0 else -n; m.face(q, col if lit or i != 1 else mix(col, DEEP, .3), n, lit)

def taper(m, a, b, r0, r1, col, lit=False):
    """a straight beam that gets thinner from a to b, four sides"""
    x, y = m.across(b - a)
    for k in range(4): c, e = [x * cos(pi / 2 * q) + y * sin(pi / 2 * q) for q in (k, k + 1)]; m.face([a + c * r0, a + e * r0, b + e * r1, b + c * r1], col, c + e, lit)

def mix(a, b, x): return 0xFF000000 | sum(int((a >> k & 255) + ((b >> k & 255) - (a >> k & 255)) * x) << k for k in (0, 8, 16))

def halo(m, c, axis, r, thick, turn, col=GOLD, rays=8, ray=.5, brk=0., hot=SUN, segs=16):
    """his halo: a gold ring with flat sunrays whose wide bases sit in it, long and short by turns. brk: the rays fly out, the ring thins."""
    c, n = V(*c), unit(V(*axis)); x, y = m.across(n); o = lambda a: x * cos(a) + y * sin(a)
    if brk < .75: m.ring(c, n, r * (1 + .5 * brk), thick * (1 - brk), col, segs)
    for k in range(rays):
        a = turn + tau * k / rays; L = ray * (1 if k % 2 == 0 else .6) * (1 - brk ** 2)
        if L > .03: sunray(m, c + o(a) * r * (1 + 1.2 * brk), o(a), n, L * .30, L, thick * 1.1, hot, back=brk > 0)

def halfsun(m, root, face, size, thick, ray, col=GOLD, hot=SUN, sink=0.):
    """his emblem as a stone: half a sun standing on the ground, seen flat from `face`, with five rays. The disc is `size` in radius. About 12 quads seen."""
    f = unit(face); s = unit(np.cross(V(0, 1, 0), f)); u = np.cross(f, s); R = lambda a, q, y=0.: root + (s * cos(a) + u * sin(a)) * q + f * y - V(0, sink, 0); A = [pi * k / 4 for k in range(5)]; t = thick / 2
    for sg in (1, -1): m.face([R(A[0], size, t * sg), R(A[1], size, t * sg), R(A[3], size, t * sg), R(A[4], size, t * sg)], hot, f * sg, lit=False); m.face([R(A[1], size, t * sg), R(A[2], size, t * sg), R(A[3], size, t * sg), R(A[3], size, t * sg)], hot, f * sg, lit=False)
    for k in range(4): a = (A[k] + A[k + 1]) / 2; m.face([R(A[k], size, -t), R(A[k + 1], size, -t), R(A[k + 1], size, t), R(A[k], size, t)], DEEP, s * cos(a) + u * sin(a))
    for k in range(5): a = pi * (k + .5) / 5; sunray(m, R(a, size * .9), s * cos(a) + u * sin(a), f, size * .30, ray * (1. if k % 2 == 0 else .72) + size * .1, t, (col, ORANGE)[k & 1], lit=False, back=False)

def puff(m, k, c, t, spread, life, size, col):
    """one small spark cube that drifts up and out from c and shrinks"""
    x = clamp(t / life)
    if 0 < x < 1: a = k * 2.4; m.cube(c + V(cos(a) * spread * x, spread * (.9 * x - .35 * x * x) * (.6 + .8 * rnd(k)), sin(a) * spread * x), size * (1 - x), col, lit=False)
