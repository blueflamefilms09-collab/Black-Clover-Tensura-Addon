"""The Dawnbreaker's own solids on top of the preview tool's Fx (= OrderMesh plus gem / face): his feather, his sun halo, a curved ray. In the port they become methods of his layer."""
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

def feather(m, root, d, side, length, width, thick=.07, body=WHITE, tip=ORANGE, quill=True):
    """one feather plate, root to tip along d, flat side across d and side: a white vane that widens and gives light itself, a gold band, a sunrise point curved to one side, a raised gold quill at the root. 5 to 9 quads seen."""
    if length < .05: return
    d = unit(d); s = unit(side - d * (side @ d)); n = np.cross(d, s); w, t = width / 2, thick / 2; a, b, c = .58 * length, .66 * length, length
    P = lambda along, across, up: root + d * along + s * across + n * up
    for i, (p, q, col) in enumerate(((0, a, body), (a, b, GOLD))):
        k0 = .38 if i == 0 else 1.
        for sg in (1, -1): m.face([P(p, -w * k0, t * sg), P(p, w * k0, t * sg), P(q, w * (1 if i == 0 else .94), t * sg), P(q, -w * (1 if i == 0 else .94), t * sg)], col if i or sg > 0 else CREAM, n * sg, lit=i > 0)
    for sg in (1, -1): m.face([P(b, -w * .94, t * sg), P(b, w * .94, t * sg), P(c, w * .62, t * sg), P(.86 * length, -w * .45, t * sg)], tip, n * sg); m.face([P(0, w * .38 * sg, -t), P(a, w * sg, -t), P(a, w * sg, t), P(0, w * .38 * sg, t)], SHADE, s * sg); m.face([P(a, w * sg, -t), P(*((c, w * .62) if sg > 0 else (.86 * length, -w * .45)), -t), P(*((c, w * .62) if sg > 0 else (.86 * length, -w * .45)), t), P(a, w * sg, t)], GOLD, s * sg)
    if quill: m.bar(P(.02 * length, 0, 0), P(.5 * length, 0, 0), t * 1.15 + .008, GOLD)

def halo(m, c, axis, r, thick, turn, col=GOLD, rays=8, ray=.5, brk=0., hot=SUN, segs=16):
    """his halo: a gold ring with rays, long and short by turns. brk: the rays fly out, the ring thins."""
    c, n = V(*c), unit(V(*axis)); x, y = m.across(n)
    if brk < .75: m.ring(c, n, r * (1 + .5 * brk), thick * (1 - brk), col, segs)
    for k in range(rays):
        a = turn + tau * k / rays; o = x * cos(a) + y * sin(a); L = ray * (1 if k % 2 == 0 else .6) * (1 - brk ** 2)
        if L > .03: m.gem(c + o * (r * (1 + 1.2 * brk) + L * .42 + thick), o, L * .22, L, hot, pi / 4, lit=False)

def puff(m, k, c, t, spread, life, size, col):
    """one small spark cube that drifts up and out from c and shrinks"""
    x = clamp(t / life)
    if 0 < x < 1: a = k * 2.4; m.cube(c + V(cos(a) * spread * x, spread * (.9 * x - .35 * x * x) * (.6 + .8 * rnd(k)), sin(a) * spread * x), size * (1 - x), col, lit=False)
