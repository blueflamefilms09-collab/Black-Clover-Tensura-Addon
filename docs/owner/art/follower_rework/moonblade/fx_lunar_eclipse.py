"""Lunar Eclipse (strongest active of Phase Dancer): the moon swallows a sun over the spot, then bursts"""
from moon_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 52, (13, 25, 37), 13.5, (0, 2.9, 5.2), 206
SPOT, R, H = (0, 0, 7), 5., 4.7                     # R = the real hit radius of the row

def pose(t):
    k, d = ease(t / 9), ease((t - 24) / 4); return {"arm_r": [150 * k - 85 * d, 12, 0], "arm_l": [130 * k - 60 * d, 14, 0], "leg_r": [0, 3, 0], "leg_l": [0, 3, 0], "head": [-18 * k + 14 * d, 0, 0]}

def effect(m, t):
    up, slide, total, brk = ease(t / 9), smooth((t - 6) / 16), clamp((t - 21) / 3), ease((t - 29) / 20); end = smooth((t - 40) / 12); C = V(SPOT[0], H, SPOT[2])
    # 1 the sun: a hot heart that the moon hides and that is left alone, smaller, when the moon breaks
    if t < 23 or brk > .05: m.ball(C, (1.25 * up if t < 23 else .8 * (1 - end)) * (1 + .04 * sin(t * .8)), WHITE if t >= 23 else 0xFFFFE08A, 1, 1, 3, 12)
    # 2 the moon comes in from his left on an arc and closes over the sun; its lit side always looks at the sun
    if t < 29: off = V(4.2 * (1 - slide), 1.1 * sin(pi * slide), -1.2 * (1 - slide)); moon(m, C + off, 1.5 * ease(t / 7), -off if slide < .97 else (0, 1, 0), dark=NIGHT, lit=SILVER if slide < .97 else NIGHT, rings=5, segs=10, turn=t * .05)
    elif brk < .97: moon(m, C, 1.5, (0, 1, 0), dark=VIOLET, rings=3, segs=8, turn=1.45, brk=max(.02, brk))
    # 3 corona: a ring and twelve flares, only at totality; they jump out and are the first thing to go
    if total and brk < .7:
        q = t * .06; g = total * (1 - brk / .7); m.ring(C, (.55 * sin(q), .35, 1), 1.95 + 1.9 * brk, .09 * g, GOLD, 16, lit=False)
        for k in range(12):
            a, h = tau * k / 12 - t * .035, (-.55, .1, .62)[k % 3]; d = V(cos(a) * cos(h), sin(h), sin(a) * cos(h)); L = (2.0 if k % 2 else 1.2) * g * (1 + .12 * sin(t * 1.1 + k * 2)); m.gem(C + d * (1.5 + L * .42 + brk * 1.6), d, .17 * g, L, WHITE if k % 2 else GOLD, a, lit=False)
    # 4 eight small moons stand on the edge of the hit area. Each is lit on the side of the sun, so all go dark together at totality: the warning
    for k in range(8):
        rise = ease((t - k * .9) / 8) * (1 - end); a = tau * k / 8 + pi / 8 + t * .012
        if rise > .03: moon(m, (SPOT[0] + cos(a) * R, .15 + .75 * rise + .1 * sin(t * .17 + k), SPOT[2] + sin(a) * R), .4 * rise, (-cos(a), .5, -sin(a)), lit=NIGHT if 21 <= t < 29 else 0xFFFFE9A8 if t >= 29 else SILVER, rings=3, segs=6, turn=t * .1 + k)
    # 5 the light that was held back falls as shards inside the circle, each throws up chips where it lands
    for k in range(7):
        s = (t - 28 - k * .75) / 6; a, d = k * 2.4 + .4, R * .92 * ((k + .5) / 7) ** .5; g = V(SPOT[0] + cos(a) * d, 0, SPOT[2] + sin(a) * d)
        if 0 < s < 1: p = C + (g - C) * s ** 1.5; m.gem(p + unit(C - g) * .5, C - g, .17, 2.1, WHITE if k % 3 == 0 else GOLD, a, lit=False)
        elif 1 <= s < 2.6:
            for j in range(2): b = a + j * 2.6 + k; z = s - 1; m.cube(g + V(cos(b) * z * .6, .1 + 1.5 * z - 1.0 * z * z, sin(b) * z * .6), .1 * (1 - z / 1.8), GOLD if j else WHITE, lit=False)
    if t < 22: m.glow(C, 1.7 * up, 0xFFFFC24A, up * (1 - .6 * slide))
    elif t < 29:
        for s in (-1, 1): m.glow(C + V(s * 1.9, .5 * s, 0), 1.1, 0xFFFFD98A, .7 * total)      # the "diamond ring": light at the rim, so the moon itself stays black
    else: m.glow(C, 1.6 - .6 * brk, 0xFFFFD98A, 1 - end)
