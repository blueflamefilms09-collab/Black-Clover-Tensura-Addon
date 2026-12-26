"""Lunar Eclipse (strongest active of Phase Dancer): the moon swallows a sun over the spot, then bursts"""
from moon_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 52, (13, 25, 37), 13.5, (0, 2.9, 5.2), 206
SPOT, R, H = (0, 0, 7), 5., 4.7                     # R = the real hit radius of the row

def pose(t):
    k, d = ease(t / 9), ease((t - 24) / 4); return {"arm_r": [150 * k - 85 * d, 12, 0], "arm_l": [130 * k - 60 * d, 14, 0], "leg_r": [0, 3, 0], "leg_l": [0, 3, 0], "head": [-18 * k + 14 * d, 0, 0]}

def effect(m, t):
    up, slide, total, brk = ease(t / 9), smooth((t - 6) / 16), clamp((t - 21) / 3), ease((t - 29) / 20); end = smooth((t - 40) / 12); C = V(SPOT[0], H, SPOT[2])
    # 1 the sun: a hot heart that the moon hides and that is left alone, smaller, when the moon breaks
    if t < 23 or brk > .05: m.ball(C, (1.25 * up if t < 23 else .8 * (1 - end)) * (1 + .04 * sin(t * .8)), WHITE if t >= 23 else 0xFFFFE08A, 1, 1, 2, 12)
    # 2 the moon comes in from his left on an arc and closes over the sun; its lit side always looks at the sun
    if t < 29: off = V(4.2 * (1 - slide), 1.1 * sin(pi * slide), -1.2 * (1 - slide)); moon(m, C + off, 1.5 * ease(t / 7), -off if slide < .97 else (0, 1, 0), dark=NIGHT, lit=SILVER if slide < .97 else NIGHT, rings=5, segs=10, turn=t * .05)
    elif brk < .97: shell(m, C, 1.5, brk)
    # 3 corona: a ring and twelve flares, only at totality; they jump out and are the first thing to go
    if total and brk < .7:
        q = t * .06; g = total * (1 - brk / .7); e = unit(m.eye - C); m.ring(C, e + V(.05 * sin(q), .05 * cos(q), 0), 1.62 + 1.9 * brk, .08 * g, GOLD, 16, lit=False)      # its axis is the line of sight, so the gold rim hugs the black disc from everywhere
        for k in range(12):
            a, h = tau * k / 12 - t * .035, (-.55, .1, .62)[k % 3]; d = V(cos(a) * cos(h), sin(h), sin(a) * cos(h)); L = (2.0 if k % 2 else 1.2) * g * (1 + .12 * sin(t * 1.1 + k * 2)); m.gem(C + d * (1.5 + L * .42 + brk * 1.6), d, .17 * g, L, WHITE if k % 2 else GOLD, a, lit=False)
    # 4 eight small moons stand on the edge of the hit area. Each is lit on the side of the sun, so all go dark together at totality: the warning
    for k in range(8):
        rise = ease((t - k * .9) / 8) * (1 - end); a = tau * k / 8 + pi / 8 + t * .012
        if rise > .03: phase(m, (SPOT[0] + cos(a) * R, .15 + .75 * rise + .1 * sin(t * .17 + k), SPOT[2] + sin(a) * R), .44 * rise, (-cos(a), .5, -sin(a)), lit=NIGHT if 21 <= t < 29 else 0xFFFFE9A8 if t >= 29 else SILVER)
    # 5 the light that was held back falls as shards inside the circle, each throws up chips where it lands
    for k in range(7):
        s = (t - 28 - k * .75) / 6; a, d = k * 2.4 + .4, R * .92 * ((k + .5) / 7) ** .5; g = V(SPOT[0] + cos(a) * d, 0, SPOT[2] + sin(a) * d)
        if 0 < s < 1: p = C + (g - C) * s ** 1.5; m.gem(p + unit(C - g) * .5, C - g, .17, 2.1, WHITE if k % 3 == 0 else GOLD, a, lit=False)
        elif 1 <= s < 2.9:      # where it lands: a crescent of light runs out over the ground, an ember jumps up. All seven landings lie inside the 5-block circle
            z = (s - 1) / 1.9; crescent(m, g + V(0, .12, 0), (1, 0, 0), (0, 0, 1), .45 + .75 * ease(z), .55 * (1 - z), .16 * (1 - z), a - 1.9, a + 1.9, AMBER, 0xFFFFF0B8, 3); m.cube(g + V(cos(a) * z * .7, .15 + 2.6 * z - 2.4 * z * z, sin(a) * z * .7), .11 * (1 - z * .7), WHITE, lit=False)
    if t < 22: m.glow(C, 1.7 * up, 0xFFFFC24A, up * (1 - .6 * slide))
    elif t < 29:
        for s in (-1, 1): m.glow(C + V(s * 1.9, .5 * s, 0), 1.1, 0xFFFFD98A, .7 * total)      # the "diamond ring": light at the rim, so the moon itself stays black
    else: m.glow(C, 1.6 - .6 * brk, 0xFFFFD98A, 1 - end)
