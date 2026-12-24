"""Spectral Fenrir Lunge (Gleipnir Breaks): the storm wolf strains at its chains, they snap, it runs the lane and bites shut"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fn import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 48, (12, 21, 29, 38), 31, (0, 3.2, 9.5), -62
near = lambda t: (17, (-1.5, 2.6, -2.5)) if t < 15 else (32, (0, 3.2, 10.8))          # preview only
L, W = 24., 4.                                  # length and half width of the lane (kit: 24 and 4)
FOES = ((0, 23.2),)
POST = [V(s * 2.6 - 4.3, 0, -9.4) for s in (-1, 1)]          # the two stakes, behind the wolf
def pose(t): k, g = ease(t / 8) - ease((t - 14) / 4), ease((t - 14) / 3) * (1 - ease((t - 34) / 8)); return {"arm_r": [24 - 50 * k + 70 * g, 8 + 30 * k, 0], "arm_l": [14 - 50 * k + 76 * g, 8 + 30 * k, 0], "leg_r": [-10 - 12 * g, 4, 0], "leg_l": [14 + 10 * g, 4, 0], "head": [-10 * k, 0, 0]}

def effect(m, t):
    up, run, bite, brk = back(t / 11), clamp((t - 15) / 11), rush((t - 26) / 3), ease((t - 31) / 16); run = run * run * (3 - 2 * run)
    # 1 the warning: both edges of the real lane, short gold bars that light up one after the other and sink again
    for k in range(6):
        g = ease((t - k) / 5) * (1 - ease((t - 18 - 2 * k) / 6))
        if g > .05:
            for s in (-1, 1): m.box((s * W, .1 * g, 2 + 4 * k), (.12, 0, 0), (0, .12 * g, 0), (0, 0, 1.3 * g), (GOLD, GOLDL)[k % 2]); 
    # 2 the wolf. Held: it stands at his right side, leans into the collar and shakes. Free: it takes the middle of the lane, leaves the ground, bites at the far end with its head down
    z = -3.6 + .8 * ease(t / 12) + 20.6 * run; shake = .07 * sin(t * 2.4) * (6 < t < 15); hop = 1.5 * sin(pi * run); jaw = (18 + 26 * clamp(run * 3)) * (1 - bite) - 4; side = -4.3 * (1 - ease((t - 15) / 7))
    at = V(side + shake, -4.2 * (1 - clamp(up)) + .12 * (up > 1) + hop, z); gait = sin(run * 9.4) if 0 < run < 1 else .25 * (run >= 1); pitch = 13 * sin(pi * run * 2) - 21 * bite * (1 - brk); S = 1.95
    r = wolf(m, at, 0, pitch, S, gait, jaw, crouch=.5 * (ease(t / 8) - ease((t - 14) / 3)) + .2 * bite * (1 - brk), burst=brk) if brk < .96 and t > 1 else None
    a = math.radians(pitch); neck = at + V(0, 2.25 * S * cos(a) + .9 * S * sin(a), .9 * S * cos(a) - 2.25 * S * sin(a))
    # 3 Gleipnir: two chains of real links from stakes in the ground to the collar. They pull tight, snap at 15 at the stakes, and trail behind the wolf; at the end they drop
    for s, post in zip((-1, 1), POST):
        g = ease((t - 1) / 5); gone = 1 - ease((t - 18) / 8); ring = post + V(0, 1.35, -.3)
        if gone > .05: fang(m, post, (s * .1, 1, -.28), (0, 0, 0), 2.4 * g * gone, .5 * g * gone, (GOLD, GOLDD), 2); m.box(post + V(0, .12, 0), (.55 * g * gone, 0, 0), (0, .12, 0), (0, 0, .55 * g * gone), 0xFF6B4A34)      # stake in torn earth
        n = 4; hook = neck + V(s * 1.05, 0, 0)
        if t < 15: sag = .9 * (1 - clamp((t - 4) / 6)); nodes = [hook + (ring - hook) * k / n * clamp(g * 1.2) - V(0, sag * sin(pi * k / n), 0) + V(0, .05 * sin(t * 2.4 + k), 0) for k in range(n + 1)]
        else:
            u = t - 15; fly = ease(u / 5); v = max(0, t - 31); step = 1.55
            nodes = [hook + (V(0, max(.2, 4 - .05 * v * v) - hook[1], 0) * clamp(v / 9))]; nodes[0][1] = max(.25, nodes[0][1])
            for k in range(n): old = (POST[(s + 1) // 2] + V(0, .95, 0) - hook) * (1 / n); new = V(.3 * s + .55 * sin(t * .5 - k + s), .5 * sin(t * .6 - .9 * k + s) - .12 * k, -1.); d = unit(new) * step; old = unit(old) * step; q = nodes[-1] + old * (1 - fly) + d * fly; q[1] = max(.25, q[1] - .05 * v * v * .3); nodes.append(q)
        shut = 1 - ease((t - 39) / 8)
        if g > .2 and shut > .08: chain(m, nodes, 20, (GOLDL, GOLD), snapped=t >= 15, size=shut * min(1, g + .1))
    # 4 the storm: bolts jump from the collar while it is held, then from the paws; the bite is a crown of fangs round the prey
    if 5 < t < 15: bolt(m, neck + V(-.6, .3, 0), at + V(-2.4 - (t // 3) % 2, .1 - at[1], 1.6), .09, t // 3, 3, .5)
    if 16 < t < 27: bolt(m, at + V(0, 1.5, -2), V(sin(t // 3) * 2.4, .1, z - 5.5), .1, t // 3, 3, .6)
    for k in range(7):
        a = tau * k / 7 + .2; g = back((t - 25 - .3 * (k % 3)) / 4) * (1 - ease((t - 33 - k % 3) / 8)); d = V(cos(a), 0, sin(a))
        if t > 25: fang(m, V(FOES[0][0], 0, FOES[0][1]) + d * 1.75, d * .45 + V(0, 1, 0), -d * .5, 1.7 * g, .28 * clamp(g), (WHITE, CYAN, DEEP), 1)
    if t < 15: m.glow(neck + V(0, -.4, .7), 1.2 * clamp(up), 0xFF58E0FF, .6)
    elif 26 <= t < 34: m.glow((0, 1.8, 23.2), 2.4, 0xFF58E0FF, 1 - (t - 26) / 8)
