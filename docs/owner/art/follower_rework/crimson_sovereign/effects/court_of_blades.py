"""Court of Blades: the domain. A forest of swords rises to 12 blocks reach and his throne of swords stands up behind him"""
from regalia import *
DURATION, MOMENTS, SIZE, CENTER, YAW, LIMIT = 84, (10, 46, 71), 25, (0, 1.6, 0), -38, 300        # in the game tick 44 (the hold) repeats every 20 ticks until the 15 seconds are over
CLOSE = (46, 11, (0, 3.3, -1.5)); HIDE = (14, 80, ("throne_sword_1", "throne_sword_2", "throne_sword_3"))                    # the swords on his back become the big throne and come back at the end
R = 12.

def pose(t): k = out3(t / 12) * (1 - out3((t - 64) / 10)); return {"arm_r": [18 + 40 * k, 4, 0], "arm_l": [-6 + 62 * k, 6 + 26 * k, 0]}

def effect(m, t):
    end = clamp((t - 64) / 19.9); beat = ((t - 24) % 20) / 20 if 24 <= t < 64 else 1.
    # the reach: a blood channel in twelve cuts, and at each joint a gold point, so the edge of the field is a crown laid on the ground
    for k in range(12):
        a, b = tau * k / 12, tau * (k + 1) / 12; g = out3((t - .5 * k) / 7) * (1 - in2(end * 1.3))
        if g <= .02: continue
        p, q = (V(cos(x) * R, .05, sin(x) * R) for x in (a + .045, a + .045 + (b - a - .09) * g)); end < .5 and m.bar(p, q, .10 * (1 - end), BLOOD); h = (1.5, .9)[k % 2] * g; p = V(cos(a) * R, 0, sin(a) * R); prism(m, p, p + (0, h, 0), .3, 0, V(-sin(a), 0, cos(a)), .16, GOLD)
    # the forest: grave marks at 7 ticks, then the swords shoot up, hilt first. They stand point down, as on his card
    for k in range(12):
        inner = k >= 8; a = tau * k / 8 + .2 if not inner else tau * (k - 8) / 4 + .12; r = 6.3 if inner else 10.
        tall = (5.4 if inner else 4.6) + .9 * sin(k * 2.3); wait = 13 + (k % 8) * .9 + (4 if not inner else 0)
        show = .24 * out3((t - k * .4) / 7) + .76 * back((t - wait) / 7) if t > k * .4 else 0
        lean = V(cos(a) * .16 + .08 * sin(k * 3.1), 1, sin(a) * .16 + .08 * cos(k * 1.7)); foot = V(cos(a) * r, 0, sin(a) * r); side = V(-sin(a + k), 0, cos(a + k)); fall = clamp(end * 1.62 - (k * 5 % 12) * .05); steel = (STEEL, 0xFF8B8FA4)[k & 1]
        if show <= .02 or fall >= 1: continue
        side = unit(side - unit(lean) * (side @ unit(lean)))
        if fall <= 0: sword(m, foot - unit(lean) * (tall * (1.12 - show) - .02), lean, side, tall * 1.1, steel, pommel=show < .5, wide=.07)
        else: broken(m, foot, lean, side, tall * 1.1, fall, V(-sin(a), 0, cos(a)) * (-1) ** k, steel, .07)
    # the throne, three times his size: seat, front edge, two arms with gold knobs, and a back of five swords, hilts up
    s = back((t - 15) / 9); y = -8 * (1 - s) - 8 * in2((end - .25) / .72)
    if s > .02 and end < .97:
        m.box((0, y + .75, -2.5), (1.55, 0, 0), (0, .75, 0), (0, 0, .85), LEATHER); m.box((0, y + 1.56, -2.45), (1.7, 0, 0), (0, .09, 0), (0, 0, .95), GOLD)
        for x in (-1.75, 1.75): m.box((x, y + 1.25, -2.4), (.2, 0, 0), (0, 1.25, 0), (0, 0, .8), LEATHER); m.box((x, y + 2.6, -2.3), (.3, 0, 0), (0, .14, 0), (0, 0, 1.0), GOLD)
        for j in (0, 4, 1, 3, 2): x = (j - 2) * .72; h = 7.4 - 1.0 * abs(j - 2); sword(m, V(x, y + .3 + .2 * abs(j - 2), -3.5), V((j - 2) * .11, 1, -.05), V(1, 0, 0), h, wide=.058, pommel=j == 2)
        if s > .9 and end < .3: m.glow((0, y + 5.75, -3.2), .8, 0xFFE8303C, .6)
    # the pulse: a ring of eight blood thorns runs out through the forest and bows in the direction it runs
    if beat < 1:
        for k in range(8): a = tau * k / 8 + .4; r = 2.4 + (R - 3) * out3(beat); o = V(cos(a), 0, sin(a)); prism(m, o * r, o * (r + .6) + (0, 1.3 * (1 - beat), 0), .26, 0, V(-sin(a), 0, cos(a)), .16, VEIN, BLOOD)
    drops(m, 4 if end <= 0 else 2, lambda k: V(cos(-t * .05 + k * 2.4) * (3 + k % 4 * 1.7), (.4 + (t * .05 + k * .37) % 2.6) * (1 - end), sin(-t * .05 + k * 2.4) * (3 + k % 4 * 1.7)) if 20 < t < 78 else None, .09)
