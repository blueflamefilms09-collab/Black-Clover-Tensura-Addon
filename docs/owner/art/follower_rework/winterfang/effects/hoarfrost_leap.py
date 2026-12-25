"""Hoarfrost Leap: three claws drag through the air behind him, a giant paw of ice stamps the landing"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wf import *
ABOVE = 20                                      # one more picture from above: the shape of the paw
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

def pad(r, x, z, w, d, h, col, turn=0.):
    """one pad of the paw: two thick stones laid across each other, so the outline is stepped and round. Each widens from a blue sole to its middle and narrows again to a pale crown"""
    side = r.dir((cos(turn), 0, -sin(turn))); s = r.k; q = lambda y: r.p((x, y, z))
    for a, b in ((w * s, d * .62 * s), (w * .64 * s, d * s)): hull(r.m, q(0), (a * .78, b * .78), q(h * .45), (a, b), (col, DEEP), (True, False), side); hull(r.m, q(h * .45), (a, b), q(h), (a * .74, b * .74), (ICE, WHITE), (False, True), side)

def effect(m, t):
    cool(m)
    f, land, brk = fly(t), t - 18, ease((t - 27) / 11)
    # 1 gather: the real landing ring already lies on the far ground (12 teeth), frost climbs round his feet
    for k in range(14):
        a = tau * k / 14; g = .32 * ease((t - k % 3) / 6) if land < 0 else .32 + .68 * back((land - 1 - .5 * (k % 3)) / 5); g *= 1 - ease((t - 28 - k % 4) / 8); d = V(cos(a), 0, sin(a))
        fang(m, V(0, 0, L) + d * (R - .1 * (k % 2)), d * .45 + V(0, 1, 0), d * .3, (1.0 + .35 * (k % 2)) * g, .24 * g ** .5, FANG, 2)
    for k in range(6):
        a = tau * k / 6 + .3; g = ease((t - k * .5) / 5) * (1 - ease((t - 9) / 6)); d = V(cos(a), 0, sin(a)); shard(m, d * (.95 - .25 * g) + V(0, .3 * g, 0), d * .5 + V(0, 1, 0), .8 * g, (ICE, PALE)[k % 2], a) if g > .05 else None
    # 2 the leap: three claw marks hang in the air along his path, thick in the middle, and break off from the back
    if 8 < t < 30:
        # each blade starts at his daggers, grows towards him and runs out to a point behind; the outer two overlap the middle one
        P = lambda q, s: V(at(8 + 10 * q)) + V(s * (.18 + .42 * q), 1.05 - .22 * abs(s), .55 * q)
        for s in (-1, 1, 0):
            n = 6; lo = ease((t - 16 - abs(s)) / 9) * f; pts = [lo + (f - lo) * i / n for i in range(n + 1)]; thick = lambda i: (i / n) ** .8 * (1 if i < n else .35)
            if f - lo > .06:
                for i in range(n): hull(m, P(pts[i], s), (.03 + .07 * thick(i), .02 + .3 * thick(i)), P(pts[i + 1], s), (.03 + .07 * thick(i + 1), .02 + .3 * thick(i + 1)), (WHITE if i > 3 else PALE) if s == 0 else (ICE if i > 2 else BLUE), (False, i == n - 1), (1, 0, 0), lit=s != 0)
    # 3 the paw: one big heel pad, four toes in front of it, four long claws. It falls with its sole turned to the foes, then stamps flat; he lands between heel and toes
    if t > 12:
        drop = rush((t - 12) / 6); s = 1.12 * ease((t - 12) / 4); sq = 1 - .25 * sin(pi * clamp(land / 4)) if land > 0 else 1
        for k, (x, z, w, d, turn) in enumerate(((0, -1.15, 1.35, .95, 0), (-1.75, .85, .52, .72, -.35), (-.62, 1.62, .54, .8, -.1), (.62, 1.62, .54, .8, .1), (1.75, .85, .52, .72, .35))):
            b = ease((t - 27 - k) / 8); g = s * (1 - b); r = Rig(m, V(0, .02 + 3.4 * (1 - drop) + .9 * sin(pi * b), L) + V(x, 0, z) * .55 * b, 14 * b * (-1) ** k, 58 * (1 - drop), max(g, .001))
            if g < .05: continue
            pad(r, x, z, w, d, .95 * sq if k == 0 else .8 * sq, (BLUE, ICE)[k > 0], turn)
            if k: r.fang((x + sin(turn) * d * .7, .42, z + d * .75), (sin(turn), .3, 1), (0, -.5, 0), 1.25, .22, (WHITE, PALE), 2)
    # 4 blocks: snow thrown out by the stamp
    for k in range(9):
        a = k * 2.4; q = land - .3 * (k % 3); y = .34 * q * (1 + .3 * sin(k * 3)) - .024 * q * q
        if q > 0 and y > 0: r = 2.9 + .2 * q * (1 + .3 * sin(k * 7)); m.cube(V(cos(a) * r, y, L + sin(a) * r), .06 + .05 * (k % 3), (WHITE, PALE, ICE)[k % 3])
    if 8 < t < 18: m.glow(V(at(t)) + (0, 1, -.3), .8, 0xFF6EE0FF, .7)
    elif 18 <= t < 26: m.glow((0, .6, L), 1.6 - .12 * land, 0xFF6EE0FF, 1 - land / 8)
