"""GALE SPIRAL: Zephyr's Sigh as a drill head, two wind blades wound round it as one double helix, boring down the lane (thrust, bore, unwind)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wind import *
DURATION, MOMENTS = 36, (7, 15, 30)
SIZE, CENTER, YAW, PITCH = [5.0, 8.4, 8.2], [(0, 1.1, 1.3), (0, 1.5, 3.9), (0, 1.8, 11.6)], [58, 52, 52], [10, 14, 12]
GO, END, R, AX = 9, 25, 1.6, V(0, 1.5, 0)                                  # R = half width of the lane in the kit row, 14 blocks long; AX = the axis of the lane. It starts on his own spear: NOSE = its point in the thrust

NOSE = V(-.35, .85, 3.0)
def pose(t):
    k, th, back = ease(t / 5), ease((t - 4) / 4), ease((t - 27) / 7); f = ease((t - GO) / 6)          # draw back, thrust, follow through
    arm = (22 - 60 * k * (1 - th) + 56 * th - 26 * f) * (1 - back) + 22 * back; lean = (16 * th + 8 * f) * (1 - back); lv = (1 - back) * k
    return {"arm_r": [arm, 4, 0], "arm_l": [-42 * th * (1 - back), 16, 0], "leg_l": [40 * th * (1 - back), 0, 0], "leg_r": [-34 * th * (1 - back), 0, 0], "wrist": 100 * (1 - lv) + (90 + arm - lean) * lv, "root": (-.12 * th * (1 - back), .25 * th * (1 - back), lean, 14 * f * (1 - back))}

def effect(m, t):
    k, fly, out = ease(t / 8), span(t, GO, END), ease((t - END) / 11); live = 1 - out; z = 3.0 + 11 * fly; go = ease((t - GO) / 4); tip = NOSE * (1 - go) + AX * go; tip[2] = z; q0 = t * .5
    # 1 the drill head: until the start it is the blade of the spear in his hand; then the wind carries a copy of that blade, larger and turning
    hs = 1 - rush((t - END) / 5)
    if t >= GO and hs > .06: b = q0 * .6; sigh(m, tip, (0, 0, 1), (cos(b), sin(b), 0), (.025 + .027 * go) * hs, 1.7, shaft=False)
    # 2 the double helix: two equal blades half a turn apart round ONE axis, narrow at the head and as wide as the lane at the back. In the break the turns open and they become two long shavings
    turns, L = (1.5 + .35 * go) * tau * (1 - .8 * out), (1.3 + 2.6 * go) * (1 + .3 * out); wide = .3 + .7 * go
    for i in range(2):
        q = q0 + pi * i; sg = (1, -1)[i]
        def P(s):
            a = q + s * turns; r = (.42 + (R - .5) * s) * k * wide; p = tip + V(cos(a) * r, sin(a) * r, -(.35 + .75 * go) - L * s)
            if out > 0: a2 = .9 + 12 * s; c = .62 - .34 * s; o = V(sg * (.7 + .8 * s + .5 * out + c * cos(a2)), .1 + c * sin(a2) + .8 * out * s, -.4 - L * .95 * s); p = p * (1 - out) + (tip + o) * out
            return p
        rad = lambda s: V(cos(q + s * turns), sin(q + s * turns), .25) * (1 - out) + V(sg * cos(.9 + 12 * s), sin(.9 + 12 * s), 0) * out
        thin = max(.05, 1 - 1.02 * rush((t - END) / 12)); n = 22; S = [j / n for j in range(n + 1)]; w = [min(1, 3.5 * s + .15) * min(1, 3 * (1 - s) + .02) for s in S]
        sweep(m, [P(s) for s in S], [rad(s) for s in S], [.27 * k * wide * x * thin for x in w], [.08 * k * wide * x * thin for x in w], (JADE, PALE)[i])
        if live > .1: sweep(m, [P(s) + rad(s) * .09 for s in S[2:20]], [rad(s) for s in S[2:20]], [.045 * k * wide] * 18, [.02] * 18, (MINT, HOT)[i], lit=False)
    # 3 a slow collar of gold runs the other way at the neck, so the turn can be read
    if live > .1:
        for i in range(3): a = -t * .3 + tau * i / 3; stream(m, lambda s: tip + V(cos(a + s) * .6 * k * wide, sin(a + s) * .6 * k * wide, -.5 - 1.3 * go), 0, 1.4, 3, .08 * live, .05 * live, GOLD, lambda s: V(cos(a + s), sin(a + s), 0))
    # 4 the lane: a low ridge of wind along both edges, out to where the drill is; leaves are torn off it and fall outwards
    far = (3.5 * k if t < GO else z); near = .8 + 9 * out
    for sg in (1, -1):
        if far - near > .4: stream(m, lambda s: V(sg * R, .05, s), near, far, 5, .07, .11, (JADE, MINT)[sg > 0], lambda s: V(1, 0, 0))
    for i in range(10):
        zz = 1.8 + i * 1.25; u = (z - 1.6 - zz) / 5
        if t > GO and 0 < u < 1: sg = (-1, 1)[i & 1]; sp = t * .3 + i; frond(m, V(sg * (R + .1 + .8 * u), .15 + 1.0 * sin(pi * u), zz + .5 * u), V(sg * cos(sp), .7, sin(sp)), .62 * (1 - u ** 3), V(-sin(sp), .3, sg * cos(sp)), (LEAF, LEAF2)[i % 3 == 0], HOT)
    if live > .05: m.glow(tip - V(0, 0, 1.2), .5 * k, 0xFF7CF0AA, live)
