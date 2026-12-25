"""Ragnarok Hunt (domain of Chain-Breaker's Rage): a ring of broken Gleipnir, a storm above it, and two eyes in the storm"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fn import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 80, (9, 27, 48, 70), 27, (0, 3.6, 0), -24
R, SKY_Y = 12., 7.6                             # the real radius (kit: 12), the height of the storm
FOES = ((4.4, 4.2), (-5.2, 5.4), (2.2, -6.0))
def pose(t): h = ease(t / 6) * (1 - ease((t - 16) / 6)); return {"arm_r": [24 - 40 * h, 10 + 40 * h, 0], "arm_l": [14 - 30 * h, 10 + 40 * h, 0], "head": [24 * h, 0, 0], "leg_r": [-10, 5, 0], "leg_l": [12, 5, 0]}

def effect(m, t):
    grow, brk = ease((t - 4) / 12), ease((t - 64) / 16)
    # 1 Gleipnir on the real edge: links half sunk in the snow, one after the other. The ring creeps round; one gap, where it broke
    n = 11
    for k in range(n):
        a = tau * (k + .5) / (n + 1) + t * .006; g = back((t - .8 * k) / 6) * (1 - ease((t - 66 - (k * 4) % 7) / 8)); b = ease((t - 64 - (k * 4) % 7) / 9); d = V(cos(a), 0, sin(a)); u = V(-d[2], 0, d[0]); lift = 1.3 if k % 2 else .35
        if t > .8 * k: link(m, d * (R + 2.2 * b) + V(0, lift * g + 1.6 * sin(pi * b) - (1 - clamp(g)) * 1.2, 0), u + V(0, .12 * (-1) ** k + b * 2, 0), 90 * (k % 2) + 200 * b, 3.5 * clamp(g), (GOLDL, GOLD) if k % 2 else (GOLD, GOLDD), snapped=k == n - 1)
    # 2 the storm: slabs of cloud in two belts that turn against each other, dark below, pale above
    for k in range(13):
        o = k < 8; a = (tau * k / 8 - t * .016) if o else (tau * k / 5 + t * .027); g = ease((t - 3 - .5 * k) / 9) * (1 - ease((t - 66 - k * .5) / 9)); r = (7.6 if o else 3.9) + 3 * brk; d = V(cos(a), 0, sin(a)); u = V(-d[2], 0, d[0])
        if g > .05: m.box(d * r + V(0, SKY_Y + (.2 * (k % 2) if o else 1.3) + .18 * sin(t * .08 + k), 0), u * (2.2 + .5 * (k % 3)) * g, V(0, (.7 + .22 * (k % 3) + .35 * (not o)) * g, 0), d * 1.35 * g, (FURD, 0xFF43508C, FURM)[k % 3] if o else (FURM, FURL)[k % 2])
    # 3 the heart: his face pushes out of the storm on the side he looks to: burning eyes under heavy brows, muzzle, ears; the eyes follow the prey
    g = ease((t - 12) / 6) * (1 - ease((t - 62) / 6)); look = .35 * sin(t * .06)
    if g > .05:
        o = V(look, SKY_Y - .2 - 1.2 * (1 - g) + .15 * sin(t * .08), 9.3); m.box(o + V(0, -.75, .9), (1.0, 0, 0), (0, .5 * g, .12), (0, -.12, 1.25 * g), FURL); m.box(o + V(0, -.6, 2.2), (.42, 0, 0), (0, .26 * g, 0), (0, 0, .2), NAVY)       # muzzle, nose
        for s in (-1, 1):
            c = o + V(s * 1.95, .25, .3); x = unit((1, s * .38, 0)); y = V(-x[1], x[0], 0)
            m.box(c, x * 1.05, y * .4 * g, (0, 0, .25), CYAN, lit=False); m.box(c + V(-s * .15 + look, -.02, .2), x * .3, y * .34 * g, (0, 0, .12), WHITE, lit=False); m.box(c + y * .72 + V(0, 0, .1), x * 1.35, y * .3, (0, 0, .5), NAVY); m.glow(c + V(0, 0, .4), .8, 0xFF58E0FF, .55 * g)
            fang(m, o + V(s * 2.7, 1.0, -1.2), (s * .28, 1, -.25), (0, 0, -.2), 3.0 * g, .85 * g, FUR, 2); fang(m, o + V(s * .72, -1.15, 1.5), (0, -1, 0), (0, 0, -.2), 1.2 * g, .22 * g, FANG, 1)       # ears, fangs
    # 4 the hunt: a bolt falls on each foe in turn, for 6 ticks, and leaves three shards of ice at its feet
    for k, (x, z) in enumerate(FOES):
        h = (t - 20 - 7 * k) % 21 if 20 + 7 * k <= t < 62 else 99
        if h < 6: bolt(m, V(x * .8, SKY_Y - .5, z * .8), V(x, .1, z), .16 * (1 - h / 9), k + int(h) // 3 + t // 21, 5, .7)
        g = ease((t - 21 - 7 * k) / 3) * (1 - ease((t - 64 - k) / 7))
        if g > .05:
            for q in range(3): a = tau * q / 3 + k; d = V(cos(a), 0, sin(a)); fang(m, V(x, 0, z) + d * .75, d * .5 + V(0, 1, 0), -d * .3, (.8 + .3 * (q % 2)) * g, .17, (WHITE, CYAN, DEEP), 1)
    # 5 snow: solid flakes, blown round at three heights and three speeds
    for k in range(9):
        a = k * 2.4 + t * (.045, .07, .03)[k % 3]; r = 3 + 7 * ((k * 7) % 9) / 9; s = (.12 + .05 * (k % 3)) * grow * (1 - brk); y = .6 + ((k * 1.7 - t * .05) % 5)
        if s > .02: d = unit((-sin(a), -.25, cos(a))); x, z = across(d); m.box(V(cos(a) * r, y, sin(a) * r), d * s * 2.4, x * s, z * s, (WHITE, FURL)[k & 1])
