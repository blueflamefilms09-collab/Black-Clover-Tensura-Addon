"""Judgement Beam (ultimate, Dawnlight Judgement): his sword, made of pure sun and as long as the lane, grows from the raised blade and falls"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dawn_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 56, (12, 24, 40), 26., (0, 3.6, 10.5), -40
LEN, HALF = 24., 3.5                                   # the real lane of the row
Z = (0, .20, .41, .62, .82, 1.); W = (1., 1., .96, .92, .80, .0)          # the outline of the Sunbrand's blade: nearly parallel, a point in the last fifth

def fall(t): return smooth(((t - 13) / 7)) ** 1.5
def pose(t): u, d = out(t / 8), fall(t); return {"arm_r": [30 + 70 * u - 88 * d, 6 - 4 * d, 0], "arm_l": [20 + 78 * u - 86 * d, -10, 0], "leg_r": [-14 * d, 0, 0], "leg_l": [24 * d, 0, 0], "body": [0, 0, 0]}
def spun(v, axis, a): return v * cos(a) + np.cross(axis, v) * sin(a) + axis * (axis @ v) * (1 - cos(a))

def effect(m, t):
    up, d = out(t / 11), fall(t); el = pi / 2 * (1 - d); D, U, X = V(0, sin(el), cos(el)), V(0, cos(el), -sin(el)), V(1, 0, 0)
    B = V(0, 1.9 * (1 - d) + .30, .9 + .7 * d); L = (8.5 * up + (LEN - 1.6 - 8.5) * d); w = (.80 + (HALF - .80) * d) * up; th = (.42 + .55 * d) * up
    core = lambda c: .17 * c + .02
    if t < 30:
        # 1 the blade: two sloping faces up to a ridge, a core of white light along the ridge, sharp orange edges that are the edges of the hit area when it lies
        for i in range(5):
            a, c = w * W[i], w * W[i + 1]; ta, tc = th * (.35 + .65 * W[i]) * (W[i] > 0), th * (.35 + .65 * W[i + 1]) * (W[i + 1] > 0); P = lambda z, x, y: B + D * L * z + X * x + U * y; z0, z1 = Z[i], Z[i + 1]
            for sg in (1, -1):
                if sg > 0 or d < 1: m.face([P(z0, -core(a), ta * sg), P(z0, core(a), ta * sg), P(z1, core(c), tc * sg), P(z1, -core(c), tc * sg)], WHITE, U * sg, lit=False)
                for s in (1, -1):
                    if sg > 0 or d < 1: m.face([P(z0, s * core(a), ta * sg), P(z0, s * a * .86, ta * .14 * sg), P(z1, s * c * .86, tc * .14 * sg), P(z1, s * core(c), tc * sg)], CREAM if s > 0 else SUN, U * sg * w + X * s * th); m.face([P(z0, s * a * .86, ta * .14 * sg), P(z0, s * a, 0), P(z1, s * c, 0), P(z1, s * c * .86, tc * .14 * sg)], ORANGE, U * sg + X * s * .5, lit=False)
        x = (t - 20) / 9                                # a crest of light runs along the ridge to the point: the way the blow goes
        if 0 < x < 1: sunray(m, B + D * L * (.08 + .72 * x) + U * th * .9, D, U, 1.5 * (1 - .5 * x), 3.2, .8 * (1 - .5 * x), SUN, lit=False)
    else:
        # 2 it cracks along the ridge and across, from the point back: ten thick pieces, white hot where they broke, smaller towards the point
        for i in range(5):
            b = clamp((t - 30 - (4 - i) * 1.5) / 19)
            for s in (1, -1):
                if b >= 1: continue
                a, c = w * W[i], w * W[i + 1]; ta, tc = [1.35 * th * (.35 + .65 * W[q]) if W[q] else .0 for q in (i, i + 1)]; k = (1 - .8 * b * b) * (1 - .05 * i * min(1, 4 * b)); h = i * 2 + (s > 0); zc = (Z[i] + Z[i + 1]) / 2; g = max(.35 * a, .3)
                C = B + D * L * zc + X * s * g + V(X[0] * s * 3.4 * out(b) * (.5 + rnd(h)), (2.0 + 2.6 * rnd(h, 4)) * sin(pi * min(1, b * .8 + .02)), (rnd(h, 2) - .5) * 2 * b); A1, a1 = unit(V(.3 * s, 0, 1)), s * (.35 + .9 * rnd(h, 1)) * 2 * b
                Q = lambda z, x, y: C + spun(spun(D * L * (z - zc) * (.97 - .45 * out(b * 2)) + X * s * (x - g) + U * y, A1, a1), X, (rnd(h, 6) - .5) * 1.8 * b) * k; z0, z1 = Z[i], Z[i + 1]; F = [Q(z0, 0, ta), Q(z0, a, 0), Q(z0, 0, -ta), Q(z1, 0, tc), Q(z1, c, 0), Q(z1, 0, -tc)]; mid = sum(F) / 6
                for q, col, lit in (((0, 1, 4, 3), CREAM if s > 0 else SUN, True), ((1, 2, 5, 4), mix(GOLD, ORANGE, .4), False), ((2, 0, 3, 5), WHITE, False), ((0, 2, 1, 1), ORANGE, False), ((3, 4, 5, 5), ORANGE, False)):
                    q = [F[e] for e in q]; n = np.cross(q[2] - q[0], q[1] - q[0]); n = n if np.linalg.norm(n) > 1e-6 else np.cross(q[3] - q[0], q[1] - q[0]); n = n if n @ (sum(q) / 4 - mid) > 0 else -n; m.face(q, col, n, lit)
    # 3 the Sunbrand's guard at the hilt end: sun disc with a ring of lit rays, two horns that sweep towards the blade, lit tips, two claws
    g = up * (1 - out((t - 40) / 12)); G = (1. + 1.0 * d) * g; O = B - D * .2 * G + U * .25 * d
    if g > .03:
        m.ring(O, U, .85 * G, .26 * G, GOLD, 12); m.gem(O, U, .62 * G, 1.3 * G, SUN, t * .1, lit=False)
        for k in range(8):
            a = tau * (k + .5) / 8 + t * .06; o = X * cos(a) + D * sin(a); sunray(m, O + o * 1.0 * G, o, U, .20 * G, .75 * G, .2 * G, SUN, back=False)
        for s in (1, -1):
            H = [O + X * s * x * G + D * y * G for x, y in ((1.0, -.05), (1.85, -.32), (2.6, -.15), (3.1, .55))]
            for a, b, r0, r1 in zip(H, H[1:], (.32, .28, .21), (.28, .21, .12)): taper(m, a, b, r0 * G, r1 * G, GOLD, True)
            m.gem(H[3] + D * .3 * G, D + X * s * .3, .24 * G, .9 * G, WHITE, 0, lit=False); sunray(m, O + X * s * .75 * G + D * .7 * G, D + X * s * .12, U, .3 * G, 1.5 * G, .3 * G, GOLD, back=False)
    # 4 where it lands: flat sunrays jump up along both edges, one after the other and taller each time, gold at his feet and orange at the far end
    for i in range(8):
        x = (t - 19 - i * .5) / 12
        if 0 < x < 1:
            h = (1.0 + .26 * i) * (sin(pi * min(.5, x * 1.6)) if x < .6 else (1 - x) / .4)
            for s in (1, -1): sunray(m, V(s * (HALF + .25), 0, 2.4 + i * 2.95), V(s * .45, 1, .15), V(-s, 0, 0), .42, h * 1.35 + .05, .22, mix(SUN, ORANGE, i / 7), lit=False, back=False)
    # 5 light drawn into the raised blade; sparks of sun when it breaks
    for k in range(8):
        x = clamp((t - k * .7) / 9)
        if 0 < x < 1: a = k * 2.4 + 2.5 * x; m.cube(B + V(cos(a) * 3.2 * (1 - x), 1 + 7 * rnd(k) * x, sin(a) * 3.2 * (1 - x)), .13 * sin(pi * x), SUN, lit=False)
    for k in range(8):
        x = clamp((t - 31 - (7 - k) * .9) / 15)
        if 0 < x < 1: m.gem(V((rnd(k) - .5) * 5, .5 + 4.2 * x - 1.6 * x * x, 2.5 + k * 2.8), V(sin(k + t * .2), 1, cos(k * 2 + t * .15)), .16 * (1 - x) + .04, .8 * (1 - x) + .1, (SUN, ORANGE)[k & 1], 0, lit=False)
    if t < 20: m.glow(B + D * L * .5, 2.2 * up, 0xFFFFC860, .7 * up)
    m.glow(O, 1.6 * g, 0xFFFFD070, .8 * g)
