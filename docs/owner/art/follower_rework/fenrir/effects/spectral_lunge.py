"""Spectral Fenrir Lunge (Gleipnir Breaks): the storm wolf strains at its chains, they snap, it runs the lane and bites shut"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fn import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 48, (12, 21, 29, 38), 31, (0, 3.2, 9.5), -62
L, W = 24., 4.                                  # length and half width of the lane (kit: 24 and 4)
FOES = ((-1.2, 13), (1.4, 21))
def pose(t): k, g = ease(t / 8) - ease((t - 14) / 4), ease((t - 14) / 3) * (1 - ease((t - 34) / 8)); return {"arm_r": [24 - 50 * k + 70 * g, 8 + 30 * k, 0], "arm_l": [14 - 50 * k + 76 * g, 8 + 30 * k, 0], "leg_r": [-10 - 12 * g, 4, 0], "leg_l": [14 + 10 * g, 4, 0], "head": [-10 * k, 0, 0]}

def effect(m, t):
    up, run, bite, brk = back(t / 11), clamp((t - 15) / 11), rush((t - 26) / 3), ease((t - 31) / 16); run = run * run * (3 - 2 * run)
    # 1 the warning: both edges of the real lane, short gold bars that light up one after the other and sink again
    for k in range(6):
        g = ease((t - k) / 5) * (1 - ease((t - 18 - 2 * k) / 6))
        if g > .05:
            for s in (-1, 1): m.box((s * W, .1 * g, 2 + 4 * k), (.12, 0, 0), (0, .12 * g, 0), (0, 0, 1.3 * g), (GOLD, GOLDL)[k % 2]); 
    # 2 the wolf. Held: it leans into the collar and shakes. Free: it gallops, leaves the ground, bites at the far end
    z = -4.4 + 1.0 * ease(t / 12) + 21 * run; shake = .07 * sin(t * 2.4) * (6 < t < 15); hop = 1.5 * sin(pi * run); jaw = (18 + 26 * clamp(run * 3)) * (1 - bite) - 4
    at = V(shake, -4.2 * (1 - clamp(up)) + .12 * (up > 1) + hop, z); gait = sin(run * 9.4) if 0 < run < 1 else .25 * (run >= 1)
    r = wolf(m, at, 0, 13 * sin(pi * run * 2) - 7 * bite * (1 - brk), 1.95, gait, jaw, crouch=.5 * (ease(t / 8) - ease((t - 14) / 3)) + .35 * bite * (1 - brk), burst=brk) if brk < .96 and t > 1 else None
    neck = at + V(0, 4.0, 3.0)
    # 3 Gleipnir: two chains, from stakes in the ground to the collar. They tighten, snap at 15, and trail behind the wolf; at the end the links drop
    for s in (-1, 1):
        stake = V(s * 4.6, .15, -7.6); g = ease((t - 2) / 7); gone = 1 - ease((t - 17) / 8)
        if gone > .05: m.box(stake, (.42 * gone * g, 0, 0), (0, .5 * gone * g, 0), (0, 0, .42 * gone * g), GOLDD)
        for k in range(4):
            q = (k + .6) / 4
            if t < 15: p, d, l = stake + (neck + V(s * .9, 0, 0) - stake) * q * g + V(0, -.5 * sin(pi * q) * (1 - g), 0), neck - stake, 1.5 * g          # tight
            else:
                u = t - 15; tail = neck + V(s * (1.1 + .5 * k + .3 * sin(t * .5 + k)), .15 * k + .5 * sin(t * .6 - k * .9 + s), -1.15 * (3 - k) - 1.0); fly = clamp(u / 5); old = stake + (V(s * .9, 4, -.4) - stake) * q
                p = old + (tail - old) * fly; d = V(s * .5, .3 * cos(t * .6 - k), -1); l = 1.4
                if t > 30: v = t - 30 - .6 * k; fall = max(0, v); p = V(p[0] + s * .16 * fall, max(.2, p[1] + .1 * fall - .028 * fall * fall), p[2]); d = d + V(0, 0, fall * .2); l *= 1 - ease((v - 8) / 8)
            if l > .06: link(m, p, d, 90 * (k % 2) + 20, l, snapped=t >= 15 and k == 0)
    # 4 the storm: bolts jump from the collar while it is held, then from the paws; the bite is a crown of fangs
    if 5 < t < 16: [bolt(m, neck + V(s * .6, .3, 0), V(s * (2.6 + (t // 3) % 2), .1, -1.5 + s), .09, t // 3 + s, 3, .5) for s in (-1, 1)]
    if 16 < t < 27: bolt(m, at + V(0, 1.5, -2), V(sin(t // 3) * 2.4, .1, z - 5.5), .1, t // 3, 3, .6)
    for k in range(8):
        a = tau * k / 8 + .2; g = back((t - 26 - .3 * (k % 3)) / 4) * (1 - ease((t - 33 - k % 3) / 8)); d = V(cos(a), 0, sin(a))
        if t > 26: fang(m, V(0, 0, 22.2) + d * 2.9, d * .5 + V(0, 1, 0), -d * .4, 1.9 * g, .32 * clamp(g), (WHITE, CYAN, DEEP), 1)
    if t < 15: m.glow(neck + V(0, -.4, .7), 1.2 * clamp(up), 0xFF58E0FF, .6)
    elif 26 <= t < 34: m.glow((0, 3.2, 22), 2.6, 0xFF58E0FF, 1 - (t - 26) / 8)
