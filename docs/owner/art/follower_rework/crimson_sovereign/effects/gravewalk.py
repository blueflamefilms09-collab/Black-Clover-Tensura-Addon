"""Gravewalk: he climbs a stair of swords through the air and drops on the foe"""
from regalia import *
DURATION, MOMENTS, SIZE, CENTER, YAW, LIMIT = 46, (8, 19, 31), 16, (0, 2.0, 6.8), 62, 240          # the picture shows 11 of the 16 blocks; the steps are placed along the real path
N, END = 7, 11.
step = lambda k: V(0, .55 + .58 * k, 1.1 + 1.12 * k)
def body(t):
    """where he is: 0 to 8 he waits, 8 to 22 two ticks a step, 22 to 28 the drop."""
    if t < 8: return V(0, 0, 0)
    if t < 22: k = (t - 8) / 2; i = int(k); a = V(0, 0, 0) if i == 0 else step(i - 1) + (0, .08, 0); b = step(min(N - 1, i)) + (0, .08, 0); f = k - i; return a + (b - a) * f + (0, .25 * sin(pi * f), 0)
    if t < 28: f = (t - 22) / 6; a = step(N - 1); return V(0, a[1] * (1 - f * f) + 1.3 * sin(pi * f), a[2] + (END - a[2]) * f)
    return V(0, 0, END)
def pose(t):
    if 8 <= t < 22: w = sin((t - 8) * pi / 2) * 38; return {"leg_r": [w, 0, 0], "leg_l": [-w, 0, 0], "arm_r": [24 - w * .4, 6, 0], "arm_l": [w * .6, 8, 0]}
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
        d = V(s * cos(roll), -s * .0 + sin(roll) * .8, .10 * s); L = 2.7 * min(1, up)
        if drop < .45: sword(m, c - d * L * .46, d, V(0, 0, 1), L)
        else: [shard(m, c + d * (j - 1) * .8 + V(0, -.5 * abs(j - 1), 0), d + V(0, j - 1, .4), .8 * (1.3 - drop), (STEEL, VEIN, PALE)[j], k) for j in range(3)]
        if used < 0 and up > .5: m.cube(c - V(0, .32 + .05 * sin(t + k), 0), .07, VEIN, lit=False)             # the drop it grew from still hangs under it
    # his trail: two bands of his cape's red hang along the way he came, the lower one later and darker
    if 9 < t < 36:
        for low in (0, 1):
            for j in range(6):
                P = [body(t - 1.4 * low - 1.1 * (j + e) - .6) + V((-.22, .22)[low], 1.25 - .55 * low + .10 * sin(t * .8 + j + e), -.35) for e in (0, 1)]; w = .24 * (1 - (j + .5) / 6.5); d = P[0] - P[1]
                if np.linalg.norm(d) > .12: up = unit(np.cross(d, (1, 0, 0))); m.box((P[0] + P[1]) / 2, d * .52, V(.04, 0, 0), up * w, (BLOOD, DARK)[low])
    # the landing: a crown of thorns bursts out of the ground as wide as the hit (3 blocks), a blood hoop runs through it, clods fly
    h = t - 27.5
    if h > 0:
        e, gone = out3(h / 5), clamp((h - 9) / 9)
        for k in range(10):
            a = tau * k / 10 + .3; r = 2.35 * e + .4 * gone; L = (1.7 + .5 * (k % 2)) * e * (1 - gone)
            if L > .1: d = V(cos(a) * .75, 1, sin(a) * .75); c = V(cos(a) * r, -L * .1, END + sin(a) * r); prism(m, c, c + unit(d) * L, .17, 0, V(-sin(a), 0, cos(a)), .1, STEEL, PALE); k % 2 == 0 and prism(m, c + unit(d) * .05, c + unit(d) * L * .7, .09, 0, V(-sin(a), 0, cos(a)), .16, VEIN, None, False)
        if gone < 1: m.ring((0, .14, END), (0, 1, 0), .5 + 2.5 * e, .12 * (1 - gone), VEIN, 18, lit=False)
        drops(m, 8, lambda k: V(cos(k * 2.4) * (1 + 2.2 * clamp(h / 16)), 3.4 * clamp(h / 16) * (1 - clamp(h / 16)) * (1 + k % 3 * .4) + .05, END + sin(k * 2.4) * (1 + 2.2 * clamp(h / 16))) if h < 16 else None, .08)
        if h < 9: m.glow((0, .7, END + .8), .9 * (1 - h / 9), 0xFFE8303C, .8)
