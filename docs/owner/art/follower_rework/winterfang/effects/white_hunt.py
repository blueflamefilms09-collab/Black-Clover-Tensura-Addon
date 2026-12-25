"""White Hunt (domain of Pack Alpha): the jaws of winter close round the field and three ice wolves run the ring"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wf import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 80, (9, 26, 48, 70), 26.5, (0, 2.4, 0), -28
CLOSE = (29, (5.7, 1.3, 8.35))                   # one more picture: the nearest wolf, close
R = 12.                                         # the real radius (kit: 12)
FOES = ((4.4, 4.2), (-5.2, 5.4), (2.2, -6.0))
def pose(t): h = ease(t / 6) * (1 - ease((t - 16) / 6)); return {"arm_r": [24 - 60 * h, 10 + 40 * h, 0], "arm_l": [14 - 50 * h, 10 + 40 * h, 0], "head": [22 * h, 0, 0], "leg_r": [-10, 5, 0], "leg_l": [12, 5, 0]}

def wolf(m, at, yaw, run, s, b):
    """a running wolf: deep chest, narrow hips, low head with a tapering snout, bent hind legs. k = +1 stretched out, -1 gathered under him"""
    k = sin(run); r = Rig(m, at + V(0, .1 * s * (1 + k), 0), yaw, -5 * cos(run), s, b); no = (False, False); BACK = 0xFF5FAEF0
    r.hull((0, 1.22, -.86 - .1 * k), (.17, .2), (0, 1.14, .35), (.27, .4), BACK, (True, False)); r.hull((0, 1.14, .33), (.27, .4), (0, 1.42, .95), (.2, .23), FURL, no)      # hips to chest, chest to neck
    z = .92 + .08 * k; r.hull((0, 1.5, z), (.25, .25), (0, 1.44, z + .4), (.2, .17), FURL); r.hull((0, 1.37, z + .38), (.12, .11), (0, 1.3, z + .82), (.08, .07), (PALE, NAVY), (False, True))      # skull, snout with a dark nose
    r.fang((0, 1.52, z - .05), (0, .5, -1), (0, -.35, 0), .95, .3, (BLUE, BLUE), 1)                       # the mane along the neck
    for q in (-1, 1):
        r.fang((q * .15, 1.68, z + .08), (q * .2, 1, -.25), (0, 0, 0), .37, .14, (DEEP, DEEP), 1); g = .17 * q                                                             # ears
        r.hull((q * .19, .95, .42), (.1, .16), (q * .17, .1 + .2 * (1 + k), .5 + .72 * k + g), (.06, .08), ICE, no)                                                        # front leg
        knee = (q * .18, .68, -.42 - .32 * k + g); r.hull((q * .15, 1.2, -.74), (.12, .22), knee, (.08, .12), BACK, no); r.hull(knee, (.07, .11), (q * .16, .1 + .12 * (1 + k), -.85 - .72 * k + g), (.05, .07), ICE, no)      # hind leg, bent at the hock
    r.fang((0, 1.28, -.9 - .1 * k), (0, -.1 + .15 * k, -1), (0, .3, 0), .95, .2, (WHITE, ICE, BACK), 2)

def effect(m, t):
    cool(m)
    grow, brk = ease((t - 2) / 12), ease((t - 64) / 16); spin = t * .035
    # 1 the jaws: 16 fangs on the real edge, big and small in turn, curved over the field. They come up one after the other
    for k in range(16):
        a = tau * k / 16; g = back((t - 3 - .45 * k) / 7) * (1 - ease((t - 64 - (k * 5) % 7) / 7)); d = V(cos(a), 0, sin(a)); fang(m, d * R, d * .3 + V(0, 1, 0), -d * .8, (4.6 if k % 2 else 2.7) * g, (.62 if k % 2 else .45) * clamp(g), FANG, 3 if k % 2 else 2)
    # 2 the pack: three wolves of ice run round inside the fangs, and burst into blocks at the end
    for k in range(3):
        a = -spin * 1.6 + tau * k / 3 + .5; g = ease((t - 12 - 3 * k) / 7)
        if g > .05 and brk < .97: wolf(m, V(cos(a) * 10.1, .0, sin(a) * 10.1), math.degrees(math.atan2(sin(a), -cos(a))), t * .62 + k * 2, 1.5 * g, brk)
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
        a = k * 2.4 + t * (.05, .072, .04)[k % 3]; r = 3.2 + 7 * ((k * 7) % 9) / 9; y = .6 + (k % 5) * .85 + .4 * sin(t * .12 + k); s = (.05, .09, .15, .07)[k % 4] * ease((t - 4 - k * .4) / 6) * (1 - brk)
        if s > .02: d = unit((sin(k * 3 + t * .11), cos(k + t * .07), sin(k * 5))); x, z = across(d); m.box(V(cos(a) * r, y, sin(a) * r), d * s * 1.3, x * s, z * s * .8, (WHITE, PALE)[k & 1])
    if 0 < brk < .97:                                 # the big fangs do not just fade: their tips fly inwards
        for k in range(1, 16, 4): a = tau * k / 16; d = V(cos(a), 0, sin(a)); shard(m, d * (R - 1.5 - 4 * brk) + V(0, 4.2 + 1.6 * sin(brk * pi) - 4 * brk ** 2, 0), d + V(0, sin(t + k), 0), 1.5 * (1 - brk) + .01, WHITE if k % 8 == 1 else ICE, t * .2)
    # 5 the mark: two small fangs shut over the head of every foe inside
    g = ease((t - 16) / 5) * (1 - brk)
    if g > .05:
        for x, z in FOES:
            for q in (-1, 1): fang(m, V(x + q * .5, 3.2 + .06 * sin(t * .3), z), V(q * .15, -1, 0), V(-q * .45, 0, 0), 1.05 * g, .2, (WHITE, ICE, DEEP), 2)
