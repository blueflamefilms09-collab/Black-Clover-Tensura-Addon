"""Heavenpiercer: feet wide, chest out, the free fist held off the hip. He raises the bow and looks along it at the horizon, follows something far away with it and lowers it, then tosses the long ponytail back and rolls the shoulder."""
from math import sin, tau
TICKS = 400
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def idle(t):
    breath = sin(tau * t * 5 / TICKS); late = sin(tau * (t - 9) * 5 / TICKS)
    aim, eye, follow = hold(t, 36, 82, 176, 222), hold(t, 26, 66, 180, 226), hold(t, 104, 150, 160, 206)
    dip, toss, roll = hold(t, 262, 284, 286, 300), hold(t, 288, 306, 320, 362), hold(t, 296, 320, 326, 366)
    return {"arm_r": (2 + 1.3 * late - 40 * aim + 10 * roll, 20 * aim - 17 * follow, 2 + 1.2 * breath + 5 * aim + 6 * roll), "arm_l": (9 + 1.3 * late + 6 * aim - 16 * roll, 0, -17 - 1.4 * breath - 5 * aim - 7 * roll),
            "head": (-2 + .8 * breath - 3 * eye + 9 * dip - 11 * toss, 3 + 14 * eye - 19 * follow - 5 * toss, 4 * eye - 6 * toss), "body": (-.8 + .6 * breath, 0, 0), "leg_r": (3, 0, 7), "leg_l": (-5, 0, -7), "lift": -.009,
            "turns": {"weapon": (0, 0, -14 * aim), "hair": (-7 * hold(t, 270, 290, 292, 306) + 9 * hold(t, 296, 314, 318, 352), 0, 0)}}
