"""Lotus of First Light: a lotus opens on the ground round the caster, the little sun climbs out of its heart and sends a drop of dawn to every ally"""
from math import sin, cos, pi, tau, radians as rad
import numpy as np
DURATION, MOMENTS, SIZE, CENTER, YAW, PITCH = 66, (10, 38, 56), 11.5, (0, 2.1, 0), -24, 17
ALLIES = ((-3.9, 0, 1.5), (3.5, 0, 2.3), (1.6, 0, -3.9))        # in the game: the allies the move really heals, three at most are shown with a drop
IVORY, BLUSH, ROSE, UNDER, WARM = 0xFFFFF7EE, 0xFFFFE6DC, 0xFFF7AFB0, 0xFFF3CDCB, 0xFFFFE09A
GOLD, DEEP, SUN, EMBER, HOT, ICE, LILAC = 0xFFF2C25A, 0xFFB9812E, 0xFFFFC04A, 0xFFF58332, 0xFFFFF7D8, 0xFFA8E4F6, 0xFFF0CCF0
V = lambda *a: np.array(a, float)
unit = lambda v: v / (np.linalg.norm(v) or 1)
clamp = lambda x: min(1., max(0., x))
out = lambda x: 1 - (1 - clamp(x)) ** 3
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
def back(x): x = clamp(x) - 1; return 1 + 2.4 * x ** 3 + 1.4 * x * x      # a little too far, then it settles
mix = lambda a, b, x: 0xFF000000 | sum(int((a >> k & 255) + ((b >> k & 255) - (a >> k & 255)) * x) << k for k in (0, 8, 16))

SHADE, SKY = 0xFFD98F9A, unit(V(.35, .85, .40))
def glowing(m, pts, c, n): m.face(pts, mix(c, SHADE, .62 * (1 - max(0, unit(n) @ SKY)) ** 1.3), n, lit=False)      # the petals give light themselves: their shaded side turns rose, never grey
def spike(m, p, d, half, L, c):
    """a small standing petal with three sides. 1 to 2 quads seen"""
    d = unit(d); x, y = m.across(d); b = [p + (x * cos(tau * k / 3) + y * sin(tau * k / 3)) * half for k in range(3)]
    for k in range(3): m.face([b[k], b[(k + 1) % 3], p + d * L, p + d * L], (c, mix(c, ROSE, .35), c)[k], (b[k] + b[(k + 1) % 3]) / 2 - p, lit=False)
def petal(m, p, ang, tilt, curl, L, W, cols, thick=.10, keel=True):
    """one lotus petal, a bent plate with a keel that runs out flat before the point (so no gap opens there), thick sides and a clear point: root at p, `ang` round the flower, `tilt` its rise at the root, `curl` how much it bends up per third. cols = (root, middle, point, under side). 6 to 10 quads seen."""
    o, s = V(cos(rad(ang)), 0, sin(rad(ang))), V(-sin(rad(ang)), 0, cos(rad(ang))); th, R = tilt, []
    for w in (.40, 1., .78, 0.):
        d = o * cos(rad(th)) + V(0, sin(rad(th)), 0); n = V(0, cos(rad(th)), 0) - o * sin(rad(th)); h = W * w / 2; lift = n * W * .16 * w * (len(R) < 2); R.append((p + s * h + lift, p, p - s * h + lift, n * thick)); p = p + d * L / 3; th += curl
    for i, (a, b) in enumerate(zip(R, R[1:])):
        c = cols[i]; up = unit(a[3])
        for q, r in ((0, 1), (1, 2)) if keel and i < 2 else ((0, 2),): n = np.cross(a[r] - a[q], (b[q] + b[r]) / 2 - a[q]); n = n if n @ up > 0 else -n; glowing(m, [a[q], a[r], b[r], b[q]], c, n); glowing(m, [x - y for x, y in ((a[q], a[3]), (a[r], a[3]), (b[r], b[3]), (b[q], b[3]))], mix(cols[3], WARM, .55 - .3 * i), -n)
        for q, sg in ((0, 1), (2, -1)): glowing(m, [a[q], b[q], b[q] - b[3], a[q] - a[3]], mix(c, ROSE, .4), s * sg)

def crown(m, c, r, turn, grow, brk):
    """the caster's own halo round the sun: a thin gold ring and seven cut crystals, long and short; it turns the other way than the sun's rays. It opens into its parts at the end."""
    n = unit(V(.18, 1, .28)); x, y = m.across(n); o = lambda a: x * cos(a) + y * sin(a)
    if brk < .3: m.ring(c, n, r * grow * (1 + .5 * brk), .055 * (1 - brk), GOLD, 12, lit=False)
    for k in range(7): a = turn + tau * k / 7; L = (.95 if k % 2 == 0 else .62) * grow * (1 - brk); L > .06 and m.gem(c + o(a) * (r * grow + L * .4 + 2.2 * brk) - V(0, 2.2 * brk * brk, 0), o(a) + n * brk * 2, .17 * grow * (1 - brk), L, (ICE, LILAC, HOT)[k % 3], k, lit=k % 3 < 2)

def pose(t):
    """gathers low with bowed head, lifts the lotus to the sky while the sun leaves it and floats up a little, holds it there breathing, then lowers it again"""
    dip = smooth(t / 7) * (1 - smooth((t - 11) / 6)); up = smooth((t - 11) / 13) * (1 - smooth((t - 51) / 13)); give = smooth((t - 24) / 5) * (1 - smooth((t - 32) / 8)); a = 50 - 16 * dip + 26 * up - 9 * give + 2 * up * sin(t * .22)
    return {"arm_r": [a, 0, 0], "arm_l": [a, 0, 0], "head": [-14 * dip + 22 * up - 9 * give, 0, 0], "root": [.42 * up + .05 * up * sin(t * .16), 0, 0]}

def effect(m, t):
    brk = smooth((t - 48) / 17); rise = smooth((t - 8) / 15); S = V(0, 1.5 + 3.0 * rise + .08 * sin(t * .16), .55 * (1 - rise)); beat = max([1 - abs(t - w) / 4 for w in (30, 41)] + [0])
    # 1 the flower: three rings of petals come out of the ground as a bud and open one ring after the other, then lie still and breathe
    for ring, (n, r0, L, W, lo, curl, t0, turn) in enumerate(((8, 1.5, 3.6, 2.15, 3, 8, 8, 10), (8, 1.05, 2.5, 1.55, 17, 13, 11, 32.5), (5, .85, 1.25, 1.1, 44, 13, 14, 15))):
        for i in range(n):
            up = out((t - ring * 2 - (i % 2)) / 8); op = back((t - t0 - (i % 2) * 1.5) / 11); f = clamp((t - 48 - (2 - ring) * 2 - (i * 3 % n) * .7) / 11); g = up * (1 - smooth(f))
            if g < .04: continue
            a = 360 / n * i + turn + 26 * f * (1 if i % 2 else -1); c = V(cos(rad(a)), 0, sin(rad(a))); p = c * r0 * (.55 + .45 * op) * (1 + 1.1 * f) + V(0, .10 + .12 * ring - .9 * (1 - up) + 2.4 * f * (1 - .3 * f), 0)
            tip = mix(ROSE, WARM, .7 * beat); petal(m, p, a, lo + (62 - lo) * (1 - op) + 2 * sin(t * .12 + i) + 70 * f, curl * (.4 + .6 * op), L * g * (.72 + .28 * op), W * g, (mix(WARM, IVORY, .3), (BLUSH, IVORY, IVORY)[ring], tip, mix((UNDER, BLUSH, IVORY)[ring], ROSE, .55 * (i % 2))), .13 * g, keel=ring == 0)
    # 2 the sun: ember while it leaves the hands, gold when it stands; its lower edge is white hot, like on the water line
    grow = .24 + .76 * rise; q = clamp((t - 50) / 10); r = .92 * grow * (1 - q) * (1 + .06 * beat)
    if t > 5 and r > .05: m.ball(S, r, mix(EMBER, SUN, rise), 1, 1, 3, 9); crown(m, S, 1.42, -t * .05, out((t - 13) / 9), brk); m.glow(S, 2.3 * grow * (1 - q), 0xFFFFB860, .8)
    for k in range(3):                                          # short solid rays, close to the ball
        a = t * .07 + tau * k / 3; o = V(cos(a), sin(a * 2) * .25, sin(a)); L = (.34 + .3 * beat) * out((t - 18) / 6) * (1 - clamp((t - 47) / 6)); L > .05 and m.bar(S + o * (r + .1), S + o * (r + .1 + L), .055, HOT, lit=False)
    # 3 the drops of dawn: one arc to every ally, where a small lotus opens at their feet and a gold band climbs round them
    for k, A in enumerate(ALLIES):
        A = V(*A); x = clamp((t - 24 - 2 * k) / 9); h = t - 33 - 2 * k
        if 0 < x < 1:
            at = lambda z: S * (1 - z) + (A + V(0, 1.1, 0)) * z + V(0, 2.0 * z * (1 - z), 0); d = at(min(1, x + .05)) - at(x - .05); m.gem(at(x), -d, .17, .75, HOT, t * .3, lit=False)
            for j in (1, 2): x - .09 * j > 0 and m.cube(at(x - .09 * j), .085 - .02 * j, (SUN, EMBER)[j - 1], lit=False)
        if 0 < h < 19:
            g = back(h / 6) * (1 - smooth((h - 12) / 7)); u = smooth(h / 13)
            for j in range(5): a = tau * j / 5 + k; o = V(cos(a), 0, sin(a)); spike(m, A + o * .42 * g + V(0, .06, 0), o + V(0, .7, 0), .24 * g, .8 * g, (IVORY, BLUSH)[j & 1])
            if u < 1: m.ring(A + V(0, .25 + 1.75 * u, 0), (0, 1, 0), .62 - .12 * u, .05 * (1 - u * .6), WARM, 5, lit=False)
    # 4 seeds of light: they run in to the flower while it gathers, and drift up out of it when it comes apart
    for k in range(9):
        a = k * 2.4 + t * .04; z = clamp((t - k * .5) / 9)
        if 0 < z < 1: m.cube(V(cos(a), .12, sin(a)) * V(1, 1, 1) * (5.2 * (1 - z) + .5) + V(0, 1.2 * z * z, 0), .075 * sin(pi * min(1, z * 1.6 + .1)) if z < .56 else .07, (SUN, HOT)[k & 1], lit=False)
        z = clamp((t - 50 - k * .4) / 12)
        if 0 < z < 1: m.gem(S + V(cos(a), 0, sin(a)) * (.4 + 1.9 * z) + V(0, .5 * z - 2.8 * z * z, 0), V(cos(a), sin(t * .2 + k), sin(a)), .14 * (1 - z), .5 * (1 - z), (SUN, IVORY, ROSE)[k % 3], a)
