"""White Hunt (domain of Pack Alpha): the jaws of winter close round the field and three ice wolves run the ring"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wf import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 80, (9, 26, 48, 70), 26.5, (0, 2.4, 0), -28
R = 12.                                         # the real radius (kit: 12)
FOES = ((4.4, 4.2), (-5.2, 5.4), (2.2, -6.0))
def pose(t): h = ease(t / 6) * (1 - ease((t - 16) / 6)); return {"arm_r": [24 - 60 * h, 10 + 40 * h, 0], "arm_l": [14 - 50 * h, 10 + 40 * h, 0], "head": [22 * h, 0, 0], "leg_r": [-10, 5, 0], "leg_l": [12, 5, 0]}

def wolf(m, at, yaw, run, s, b):
    """a running wolf: 11 solids. run = phase of the gallop"""
    r = Rig(m, at + V(0, .28 * s * abs(sin(run)), 0), yaw, 7 * sin(run * 2), s, b); k = sin(run * 2)
    r.box((0, 1.12, .32), (.36, .4, .52), FURL); r.box((0, 1.08, -.55), (.28, .31, .5), FURM)                 # chest, back
    r.box((0, 1.62, 1.12), (.27, .25, .28), FURL); r.box((0, 1.52, 1.56), (.14, .13, .24), PALE); r.fang((0, 1.3, .55), (0, .8, -.5), (0, 0, -.4), .8, .3, (ICE, BLUE, BLUE), 1)       # head, muzzle, mane
    for q in (-1, 1): r.fang((q * .16, 1.82, 1.05), (q * .1, 1, -.15), (0, 0, 0), .36, .12, (BLUE, BLUE, BLUE), 1); r.box((q * .19, .5, .55 + .3 * k), (.1, .42, .11), ICE, 38 * k); r.box((q * .17, .5, -.8 - .3 * k), (.1, .42, .11), ICE, -38 * k)
    r.fang((0, 1.25, -1.0), (0, .25 + .2 * k, -1), (0, .3, 0), 1.25, .22, (WHITE, PALE, ICE), 2)

def effect(m, t):
    grow, brk = ease((t - 2) / 12), ease((t - 64) / 16); spin = t * .035
    # 1 the jaws: 16 fangs on the real edge, big and small in turn, curved over the field. They come up one after the other
    for k in range(16):
        a = tau * k / 16; g = back((t - 3 - .45 * k) / 7) * (1 - ease((t - 64 - (k * 5) % 7) / 7)); d = V(cos(a), 0, sin(a)); fang(m, d * R, d * .3 + V(0, 1, 0), -d * .8, (4.6 if k % 2 else 2.7) * g, (.62 if k % 2 else .45) * clamp(g), FANG, 3 if k % 2 else 2)
    # 2 the pack: three wolves of ice run round inside the fangs, and burst into blocks at the end
    for k in range(3):
        a = -spin * 1.6 + tau * k / 3 + .5; g = ease((t - 12 - 3 * k) / 7)
        if g > .05 and brk < .97: wolf(m, V(cos(a) * 9.2, .0, sin(a) * 9.2), math.degrees(math.atan2(sin(a), -cos(a))), t * .42 + k, 1.85 * g, brk)
    # 3 the heart: a six-armed crystal over him, turning against the pack; its arms open, and fly off at the end
    c = V(0, 5.6 + .15 * sin(t * .1), 0)
    if t > 1 and brk < .97:
        m.gem(c, (0, 1, 0), .5 * grow * (1 - brk), 1.8 * grow * (1 - brk), WHITE, spin, lit=False)
        for k in range(6):
            a = tau * k / 6 + spin * 2; d = V(cos(a), sin(a) * .9, sin(a) * .44); o = c + d * 1.6 * brk; s = grow * (1 - brk); m.bar(o + d * .55 * s, o + d * 2.1 * s, .12 * s, ICE)
            if s > .05: e = V(-sin(a), cos(a) * .9, cos(a) * .44); m.bar(o + (d * 1.35 - e * .45) * s, o + (d * 1.35 + e * .45) * s, .1 * s, PALE)
        if 6 < t < 74: m.glow(c, 1.7 * grow * (1 - brk), 0xFF6EE0FF, .55)
    # 4 the storm: blocks of snow on three heights, each with its own speed, along the wind
    for k in range(9):
        a = k * 2.4 + t * (.05, .072, .04)[k % 3]; r = 3.2 + 7 * ((k * 7) % 9) / 9; y = .6 + (k % 5) * .85 + .4 * sin(t * .12 + k); s = (.13 + .05 * (k % 3)) * ease((t - 4 - k * .4) / 6) * (1 - brk)
        if s > .02: d = V(-sin(a), .12, cos(a)); x, z = across(d); m.box(V(cos(a) * r, y, sin(a) * r), d * s * 2.6, x * s, z * s, (WHITE, PALE)[k & 1])
    if 0 < brk < .97:                                 # the big fangs do not just fade: their tips fly inwards
        for k in range(1, 16, 4): a = tau * k / 16; d = V(cos(a), 0, sin(a)); shard(m, d * (R - 1.5 - 4 * brk) + V(0, 4.2 + 1.6 * sin(brk * pi) - 4 * brk ** 2, 0), d + V(0, sin(t + k), 0), 1.5 * (1 - brk) + .01, WHITE if k % 8 == 1 else ICE, t * .2)
    # 5 the mark: two small fangs shut over the head of every foe inside
    g = ease((t - 16) / 5) * (1 - brk)
    if g > .05:
        for x, z in FOES:
            for q in (-1, 1): fang(m, V(x + q * .5, 3.2 + .06 * sin(t * .3), z), V(q * .15, -1, 0), V(-q * .45, 0, 0), 1.05 * g, .2, (WHITE, ICE, DEEP), 2)
