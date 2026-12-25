"""Hoarfrost Leap: three claws drag through the air behind him, a giant paw of ice stamps the landing"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wf import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 38, (6, 14, 22, 31), 15, (0, 1.9, 5.2), -48
L, R = 8., 4.                                   # length of the leap and radius of the frozen ring (kit: 8 and 4)
FOES = ((-3.1, 9.6), (-2.4, 5.6))
fly = lambda t: clamp((t - 8) / 10)
def at(t): f = fly(t); return (0, 3.4 * 4 * f * (1 - f) * (.75 + .25 * f), L * f)
def pose(t):
    c, f, l = ease(t / 7) * (t < 8), fly(t), clamp((t - 18) / 4)
    if t < 8: return {"arm_r": [-50 * c, 20, 0], "arm_l": [-50 * c, 20, 0], "leg_r": [28 * c, 4, 0], "leg_l": [-28 * c, 4, 0]}
    if f < 1: return {"arm_r": [150 - 90 * f, 18, 0], "arm_l": [150 - 90 * f, 18, 0], "leg_r": [-55 + 60 * f, 6, 0], "leg_l": [-25 + 60 * f, 6, 0]}
    return {"arm_r": [60 - 36 * l, 24, 0], "arm_l": [60 - 46 * l, 24, 0], "leg_r": [-22, 6, 0], "leg_l": [30, 6, 0]}

def pad(m, c, w, d, h, col, a=0., s=1.):
    """a pad of the paw: a low stepped block, bright cap on a darker foot"""
    if s <= .04: return
    x, z = V(cos(a), 0, -sin(a)), V(sin(a), 0, cos(a)); c = V(c); m.box(c + (0, h * .3 * s, 0), x * w * s, V(0, h * .3 * s, 0), z * d * s, col); m.box(c + (0, h * .8 * s, 0), x * w * .74 * s, V(0, h * .2 * s, 0), z * d * .74 * s, WHITE if col != WHITE else PALE)

def effect(m, t):
    f, land, brk = fly(t), t - 18, ease((t - 27) / 11)
    # 1 gather: the real landing ring already lies on the far ground (12 teeth), frost climbs round his feet
    for k in range(14):
        a = tau * k / 14; g = .32 * ease((t - k % 3) / 6) if land < 0 else .32 + .68 * back((land - 1 - .5 * (k % 3)) / 5); g *= 1 - ease((t - 28 - k % 4) / 8); d = V(cos(a), 0, sin(a))
        fang(m, V(0, 0, L) + d * (R - .1 * (k % 2)), d * .45 + V(0, 1, 0), d * .3, (1.35 + .45 * (k % 2)) * g, .26 * g ** .5, FANG, 2)
    for k in range(6):
        a = tau * k / 6 + .3; g = ease((t - k * .5) / 5) * (1 - ease((t - 9) / 6)); d = V(cos(a), 0, sin(a)); shard(m, d * (.95 - .25 * g) + V(0, .3 * g, 0), d * .5 + V(0, 1, 0), .8 * g, (ICE, PALE)[k % 2], a) if g > .05 else None
    # 2 the leap: three claw marks hang in the air along his path, thick in the middle, and break off from the back
    if 8 < t < 30:
        P = lambda q, s: V(at(8 + 10 * q)) + V(s * .5, 1.05 + .16 * (1 - abs(s)), -.35)
        for s in (-1, 0, 1):
            n = 7
            for i in range(n):
                q0, q1 = i / n, (i + 1) / n; gone = ease((t - 15 - i * 1.1 - abs(s)) / 5)
                if q0 < f - .02 and gone < .95: w = .15 * sin(pi * (q0 + q1) / 2) ** .7 * (1 - gone); m.bar(P(q0 + .02, s), P(min(q1, f) - .02, s), w, (ICE, WHITE, ICE)[s + 1] if i % 2 else (BLUE, PALE, BLUE)[s + 1], lit=s != 0)
    # 3 the paw: one pad, four toes, four claws. It drops with him and stamps; the pads split one by one
    if t > 12:
        drop = rush((t - 12) / 6); h = 3.2 * (1 - drop); s = ease((t - 12) / 4); sq = 1 - .25 * sin(pi * clamp(land / 4)) if land > 0 else 1; o = V(0, h + .02, L)
        for k, (x, z, w, d, c) in enumerate(((0, -.75, 1.25, .95, ICE), (-1.85, .55, .52, .66, BLUE), (-.68, 1.45, .55, .74, ICE), (.68, 1.45, .55, .74, ICE), (1.85, .55, .52, .66, BLUE))):
            b = ease((t - 27 - k) / 8); a = .3 * x / 1.85; out = V(x, 0, z) * .5 * b; pad(m, o + V(x, .5 * sin(pi * b), z) + out, w, d, .5 * sq, c, a + b * .8 * (-1) ** k, s * (1 - b))
            if k: dd = unit((x * .45, 0, 1)); fang(m, o + V(x, .2, z) + dd * d + out, dd + V(0, .35, 0), V(0, -.55, 0), 1.0 * s * (1 - b), .2 * s * (1 - b), FANG, 2)
    # 4 blocks: snow thrown out by the stamp
    for k in range(12):
        a = k * 2.4; q = land - .3 * (k % 3); y = .34 * q * (1 + .3 * sin(k * 3)) - .024 * q * q
        if q > 0 and y > 0: r = 1.6 + .2 * q * (1 + .3 * sin(k * 7)); m.cube(V(cos(a) * r, y, L + sin(a) * r), .09 + .05 * (k % 3), (WHITE, PALE, ICE)[k % 3])
    if 8 < t < 18: m.glow(V(at(t)) + (0, 1, -.3), .8, 0xFF6EE0FF, .7)
    elif 18 <= t < 26: m.glow((0, .6, L), 1.6 - .12 * land, 0xFF6EE0FF, 1 - land / 8)
