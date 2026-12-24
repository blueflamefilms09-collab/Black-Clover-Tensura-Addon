"""Court of Blades: the domain. A forest of swords rises in two rings of 12 blocks reach, the throne stands behind him, every pulse runs through the veins"""
from regalia import *
DURATION, MOMENTS, SIZE, CENTER, YAW, LIMIT = 84, (10, 46, 71), 25, (0, 1.6, 0), -38, 300        # in the game tick 44 (the hold) repeats every 20 ticks until the 15 seconds are over
R = 12.

def pose(t): k = out3(t / 12) * (1 - out3((t - 64) / 10)); return {"arm_r": [18 + 40 * k, 4, 0], "arm_l": [-6 + 62 * k, 6 + 26 * k, 0]}

def effect(m, t):
    end = clamp((t - 64) / 18); beat = ((t - 24) % 20) / 20 if 24 <= t < 64 else 1.
    # the blood line that marks the reach: lies on the ground, flares when a pulse arrives, sinks at the end
    g = out3(t / 14)
    if end < .9: m.ring((0, .06 - .3 * end, 0), (0, 1, 0), R * g, .17 * (1 - end), BLOOD, 20)
    # two rings of swords grow out of the ground pommel first: grave marks at 7 ticks, then the whole forest shoots up. They stand as on his card, point down, hilt up
    for k in range(12):
        inner = k >= 8; a = tau * k / 8 + .2 if not inner else tau * (k - 8) / 4 + .55; r = 6.0 if inner else 10.4
        tall = (5.4 if inner else 4.6) + .9 * sin(k * 2.3); wait = 13 + (k % 8) * .9 + (4 if not inner else 0)
        show = .24 * out3((t - k * .4) / 7) + .76 * back((t - wait) / 7) if t > k * .4 else 0
        lean = V(cos(a) * .16 + .08 * sin(k * 3.1), 1, sin(a) * .16 + .08 * cos(k * 1.7)); base = V(cos(a) * r, 0, sin(a) * r); side = V(-sin(a + k), 0, cos(a + k)); fall = clamp((end * 1.5 - (k % 5) * .1))
        if show <= .02: continue
        if fall <= 0: sword(m, base - unit(lean) * (tall * (1.12 - show) - .02), lean, side, tall * 1.1, pommel=show < .5, wide=.074, colour=(STEEL, 0xFF8B8FA4)[k & 1])
        elif fall < 1:                                          # it breaks: three pieces of steel tumble out and down
            for j in range(3): c = base + unit(lean) * tall * (.2 + .3 * j) + V(cos(a + j * 2) * fall, -tall * (.2 + .3 * j) * in2(fall), sin(a + j * 2) * fall); shard(m, c, V(cos(j * 2 + k + fall * 4), 1.2 - fall, sin(j + k)), tall * .5 * (1 - .6 * fall), (STEEL, VEIN, GOLD)[j], k)
    # the throne: five swords, hilts up, in a fan behind him; they come down out of the air
    for j in range(5):
        x = (j - 2) * .82; h = 4.4 - .55 * abs(j - 2); lean = V(x * .17, 1, -.06); s = back((t - 16 - 2 * abs(j - 2)) / 8); sink = in2(end * 1.3 - .1 * j)
        if s > .02 and sink < 1: sword(m, V(x, .02 - h * .9 * sink + (1 - s) * 3, -1.5), lean, V(1, 0, 0), h * min(1, s + .2))
    if t > 20 and end < .5: m.box((0, .5, -1.3), (1.5, 0, 0), (0, .14, 0), (0, 0, .36), LEATHER)
    # the pulse: a hoop runs out through the forest, drops of blood hang on it and turn the other way
    if beat < 1:
        r = 1.6 + (R - 1.8) * out3(beat); m.ring((0, .5, 0), (0, 1, 0), r, .15 * (1 - beat) + .02, VEIN, 16, lit=False)
    drops(m, 5, lambda k: V(cos(-t * .05 + k * 2.4) * (3 + k % 4 * 1.7), (.4 + (t * .05 + k * .37) % 2.6) * (1 - end), sin(-t * .05 + k * 2.4) * (3 + k % 4 * 1.7)) if 10 < t < 78 else None, .09)
    if t > 20 and end < .4: m.glow((0, 3.2, -1.5), 1.1, 0xFFE8303C, .7)
