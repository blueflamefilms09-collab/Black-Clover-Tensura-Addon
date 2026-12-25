"""Gravewalk: he climbs a stair of swords through the air and drops on the foe"""
from regalia import *
DURATION, MOMENTS, SIZE, CENTER, YAW, LIMIT, PITCH = 46, (8, 20, 32), 16, (0, 2.2, 6.4), 116, 240, 22          # the picture shows 11 of the 16 blocks; the steps are placed along the real path
CLOSE = (20, 7, (0, 4.4, 6.6))
N, END = 7, 11.
SOLE = .10                                                      # half the thickness of a step: his sole is on the steel, not above it
step = lambda k: V(0, .55 + .70 * k, 1.1 + 1.14 * k)
def body(t):
    """where he is: 0 to 8 he waits, 8 to 22 two ticks a step, 22 to 28 the drop."""
    if t < 8: return V(0, 0, 0)
    if t < 22: k = (t - 8) / 2; i = int(k); a = V(0, 0, 0) if i == 0 else step(i - 1) + (0, SOLE, 0); b = step(min(N - 1, i)) + (0, SOLE, 0); f = k - i; return a + (b - a) * f + (0, .12 * sin(pi * f), 0)
    if t < 28: f = (t - 22) / 6; a = step(N - 1); return V(0, a[1] * (1 - f * f) + 1.3 * sin(pi * f), a[2] + (END - a[2]) * f)
    return V(0, 0, END)
def pose(t):
    if 8 <= t < 22:                                             # one leg stands straight on the blade, the other swings through to the next
        k = (t - 8) / 2; f = k - int(k); legs = [[-14 * f, 0, 0], [-24 + 62 * f, 0, 0]][::(-1) ** int(k)]; return {"leg_r": legs[0], "leg_l": legs[1], "arm_r": [24 - 10 * f, 6, 0], "arm_l": [12 * f, 8, 0]}
    if 22 <= t < 27: return {"arm_r": [165, 0, 0], "arm_l": [150, -8, 0], "leg_r": [30, 0, 0], "leg_l": [-25, 0, 0]}
    if t >= 27: k = out3((t - 34) / 8); return {"arm_r": [52 - 34 * k, 0, 0], "arm_l": [48 - 54 * k, 0, 0], "leg_r": [34 * (1 - k), 0, 0], "leg_l": [-28 * (1 - k), 0, 0]}
    return {}

def effect(m, t):
    # the stair: seven swords lying flat across the path. Each rises out of a drop of blood, holds while he stands on it, then tips over and falls apart
    for k in range(N):
        up = back((t - k) / 5); used = t - (10 + 2 * k); drop = in2((used - 2) / 12) if used > 2 else 0
        if up <= .02 or drop >= 1: continue
        c = step(k) * (1, 1, 1) - V(0, (1 - up) * step(k)[1] + drop * 3.2 + (.10 if 0 <= used < 2 else 0), 0); s = 1 if k % 2 else -1; roll = drop * 1.5
        if c[1] < .1: continue
        d = V(s * cos(roll), -s * .0 + sin(roll) * .8, .10 * s); L = 2.9 * min(1, up)
        if drop < .45: sword(m, c - d * L * .42, d, V(0, 0, 1), L, wide=.105, flat=SOLE / .305)
        else:                                                   # it snaps into its own parts: point, blade, hilt
            q = (drop - .45) / .55; b = V(0, .9 * q, 0); w = .28 * (1 - .5 * q); e = unit(d + (0, .5 * q, 0)); prism(m, c - d * 1.4 - b, c - d * .5 - b * .3, 0, w, V(0, 0, 1), .1, PALE, cap=STEEL); prism(m, c - e * .2 + b * .2, c + e * .7 + b * .2, w, w, V(0, 0, 1), .1, STEEL, PALE, cap=PALE); hilt(m, c + d * (1.1 + .5 * q) - b, unit(d - (0, q, 0)), V(0, 0, 1), 2.2 * (1 - .5 * q))
        if used < 0 and up > .5: m.cube(c - V(0, .32 + .05 * sin(t + k), 0), .07, VEIN, lit=False)             # the drop it grew from still hangs under it
    # his trail: two short bands of his cape's red, wide at his back and running out to nothing. In the drop they tear into rags, and none is left when he lands
    if 9 < t < 28:
        tear = clamp((t - 22) / 6)
        for low in (0, 1):
            for j in range(4):
                P = [body(t - .5 * low - (.75 - .3 * tear) * (j + e) - .3) + V((-.22, .22)[low], 1.15 - .45 * low + .07 * sin(t * .8 + j + e), -.42) for e in (0, 1)]; w = .30 * (1 - (j + .3) / 4.6) * (1 - .8 * tear); d = P[0] - P[1]
                if np.linalg.norm(d) > .12: up = unit(np.cross(d, (1, 0, 0))); m.box((P[0] + P[1]) / 2 + V((-.4, .4)[low] * tear * j * .5, 0, 0), d * (.52 - .34 * tear), V(.04, 0, 0), up * w, (BLOOD, DARK)[low])
    h = t - 27.5
    if h > 0:                                                   # the landing: a crown of thorns as wide as the hit. A gold band, ten prongs with steel points, every second one tall like his own
        e, gone = out3(h / 5), clamp((h - 9) / 9); r = 2.5 * e + .3 * gone; sink = V(0, 1.4 * in2(gone), 0)
        if gone < 1: band(m, V(0, .22, END) - sink, r, .24, .10, GOLD, 10)
        for k in range(10):
            a = tau * k / 10; o = V(cos(a), 0, sin(a)); L = (1.9 if k % 2 == 0 else 1.2) * e; c = o * r + V(0, .4, END) - sink; d = unit(o * (.35 + .9 * gone) + (0, 1, 0)); s = V(-sin(a), 0, cos(a))
            if gone < 1 and L > .1: prism(m, c, c + d * L * .5, .26, .17, s, .14, GOLD); prism(m, c + d * L * .5, c + d * L, .17, 0, s, .12, STEEL, PALE)
        drops(m, 6, lambda k: V(cos(k * 2.4) * (1 + 2.2 * clamp(h / 16)), 3.4 * clamp(h / 16) * (1 - clamp(h / 16)) * (1 + k % 3 * .4) + .05, END + sin(k * 2.4) * (1 + 2.2 * clamp(h / 16))) if h < 16 else None, .08)
        if gone < 1: m.gem(V(0, .3, END + r + .1) - sink, (0, 1, 0), .16, .55, VEIN, lit=False)
        if h < 7: m.glow(V(0, .3, END + r + .1), .8 * (1 - h / 7), 0xFFE8303C, .6)
