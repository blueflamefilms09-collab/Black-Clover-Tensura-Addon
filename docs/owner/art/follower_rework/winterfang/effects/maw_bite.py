"""Maw Bite (Fimbulwinter Maw): the great wolf of ice rises from the snow behind the foe and bites down"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wf import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 46, (6, 16, 24, 35), 20, (0, 3.0, 9), 122
C, R = V(0, 0, 10), 8.                          # the target and the real radius (kit: 8)
FOES = ((0, 10), (1.6, 9.2))
def pose(t): k = ease(t / 8) - .7 * rush((t - 18) / 5); return {"arm_r": [30 + 130 * k, 14, 0], "arm_l": [30 + 130 * k, 14, 0], "leg_r": [-14, 4, 0], "leg_l": [18, 4, 0]}

def effect(m, t):
    cool(m); rise, bite, brk = back((t - 5) / 11), rush((t - 18) / 5), ease((t - 29) / 14); lift = ease((t - 25) / 4); shake = .06 * sin(t * 2.6) * (23 <= t < 27)
    # 1 the warning: the gums of a jaw on the real edge, from tick 0. Eight curved ridges, each with two or three teeth of its own height
    for k in range(8):
        a = tau * k / 8 + .2; g = ease((t - k % 4) / 7) * (1 - brk); at = lambda q, y=0.: C + V(cos(a + q) * R, y, sin(a + q) * R)
        if g < .05: continue
        for q in (-1, 1): hull(m, at(-.02 * q), (.42 * g, .3 * g), at(.3 * q), (.16 * g, .1 * g), (ICE, PALE)[k % 2], (False, True), V(cos(a), 0, sin(a)))
        for q, l in ((-.17, .8), (.03, 1.45), (.2, .65))[:3 - (k % 2)]: d = V(cos(a + q), 0, sin(a + q)); fang(m, at(q, .15 * g), -d * .25 + V(0, 1, 0), -d * .4, l * g, .22 * g, (WHITE, ICE), 1)
    # 2 the head, out of the snow behind the foe; it looks at Winterfang. It rears up with open jaws, then falls on the foe
    y = -4.6 + 8.4 * rise - 1.55 * bite + 1.3 * lift - .35 * brk; z = 4.7 - 2.2 * bite; jaw = 38 * ease((t - 8) / 6) * (1 - bite) + 6
    if t > 4:
        root, nape = C + V(0, -.4, 7.4), C + V(shake, y - .3, z + 1.0); g = clamp((t - 4) / 5) * (1 - brk)                                               # the neck, out of the snow, with a mane down its back
        if g > .05 and np.linalg.norm(nape - root) > .5:
            for k in range(2): a, b = root + (nape - root) * (.5 * k), root + (nape - root) * (.5 * k + .52); d = unit(b - a); u = unit(np.cross(d, (1, 0, 0))); u = u if u[2] > 0 else -u; m.box((a + b) / 2 + u * .9 * brk, d * np.linalg.norm(b - a) / 2 * (1 - brk), V(1.35 - .2 * k, 0, 0) * g, u * (1.1 - .15 * k) * g, (FURM, FURL)[k]); fang(m, b + u * .8 * g, u + d * .3, -d * .2, 1.9 * g, .55 * g, (WHITE, FURM), 1)
        for k in range(6): a = tau * k / 6; d = V(cos(a), 0, sin(a)); fang(m, root + d * 1.7, d * .6 + V(0, 1, 0), d * .3, (1.5 + .5 * (k % 2)) * g, .45 * g, FANG, 2)                      # broken ice round the hole
        r = Rig(m, C + V(shake, y, z), 180 + 24 * rise, 24 * rise * (1 - bite) - 8 * bite + 8 * lift, 1.22, brk); H = (0, -.55, .55)
        r.box((0, 0, 0), (1.3, 1.05, 1.2), FURM); r.box((0, 1.02, .55), (1.05, .22, .8), FURL, 14)                          # skull, brow
        r.hull((0, -.08, 1.1), (.86, .56), (0, -.16, 3.2), (.5, .38), FURL, (False, True)); r.hull((0, .5, 1.0), (.42, .16), (0, .24, 3.1), (.26, .1), FURM, (False, False)); r.box((0, .1, 3.22), (.32, .2, .16), NAVY)     # muzzle, bridge, nose
        for s in (-1, 1):
            r.box((s * 1.0, .36, 1.12), (.36, .17, .28), ICE if t < 7 else 0xFF35C8FF, lit=False); r.box((s * .98, .62, 1.2), (.46, .1, .34), NAVY, 10)          # eyes under heavy brows
            r.fang((s * .95, 1.0, -.1), (s * .16, 1, -.12), (s * .1, 0, -.12), 1.5, .52, (FURL, FURM), 2)                                        # ears
            for k, (yy, ll) in enumerate(((.55, 1.9), (-.2, 2.2), (-.9, 1.6))): r.fang((s * 1.25, yy, -.3 - .1 * k), (s * .75, -.15 - .2 * k, -.8), (0, -.18, -.2), ll, .55, (FURL, FURM), 2)      # cheek mane
            r.fang((s * .52, -.55, 2.75), (0, -1, .05), (0, 0, -.2), 1.05, .22, (WHITE, WHITE), 1); r.fang((s * .72, -.5, 1.9), (0, -1, 0), (0, 0, -.1), .62, .18, (WHITE, WHITE), 1)                     # upper teeth
            r.fang((s * .42, -.78, 2.55), (0, 1, .05), (0, 0, -.2), .7, .17, (WHITE, WHITE), 1, jaw, H); r.fang((s * .46, -.78, 1.75), (0, 1, 0), (0, 0, -.1), .4, .14, (WHITE, WHITE), 1, jaw, H)
        r.hull((0, -.98, .7), (.66, .24), (0, -.98, 2.85), (.4, .16), 0xFF58B4F4, (False, True), jaw, H); r.box((0, -.72, 1.6), (.34, .07, .85), 0xFF8C9CF0, jaw, hinge=H)                   # lower jaw, tongue
        r.fang((0, 1.0, -.5), (0, .7, -1), (0, -.3, -.2), 2.3, .6, (FURL, FURM), 2)
    # 3 the bite: a crown of fangs shuts round the foe, then breaks
    for k in range(8):
        a = tau * k / 8 + .2; g = back((t - 20 - k % 3) / 5) * (1 - ease((t - 30 - k % 3) / 9))
        if t > 20: d = V(cos(a), 0, sin(a)); fang(m, C + d * (3.7 + .5 * (k % 2)), V(d) * .35 + (0, 1, 0), -d * .5, (1.25 + .5 * (k % 3) / 2) * g, .34 * clamp(g), FANG, 2)
    # 4 blocks of snow: pushed up by the rise, thrown by the bite
    for k in range(10):
        a = k * 2.4; q = t - 6 - k % 5 if t < 23 else t - 23; h = max(0, (.32 if t < 23 else .42) * q * (1 + .3 * sin(k)) - .021 * q * q); d = (2.6 + .1 * q if t < 23 else 3 + .17 * q) * (1 + .25 * sin(k * 5))
        if h > .05: m.cube(C + V(cos(a) * d, h, 2.5 * (t < 23) + sin(a) * d), .08 + .06 * (k % 3), (PALE, WHITE, ICE)[k % 3])
    # breath: the only halos, at the open mouth and at the bite
    if 8 < t < 40: m.glow(C + V(0, y - .5, z - 2.6), 1.3 * (1 - brk), 0xFF6EE0FF, .6 * (1 - bite) + .5 * (23 <= t < 28))
