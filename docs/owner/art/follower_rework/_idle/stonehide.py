"""Stonehide Brute: the shield hangs at his side, a hand over the ground, the club hangs heavy. He weighs the club in the fist, twice, then cracks his neck to one side and the other and shakes out the shoulder."""
import math
TICKS = 340
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def idle(t):
    b = wave(t, 5); heft = hold(t, 40, 66, 122, 150); toss = hold(t, 72, 80, 80, 92) + hold(t, 96, 104, 104, 116); see = hold(t, 34, 58, 118, 146); left = hold(t, 186, 206, 214, 226); right = hold(t, 218, 238, 248, 268); roll = hold(t, 196, 226, 236, 280)
    return {"arm_r": mix((1, (12, 0, 2)), (b, (1, 0, 1.5)), (heft, (-24, 0, 4)), (toss, (-15, 0, 0)), (roll, (12, 0, 20))), "arm_l": mix((1, (0, 0, -6)), (wave(t, 5, 3), (0, 0, -.6)), (toss, (2, 0, -3)), (roll, (5, 0, -5))), "leg_r": (3, 5, 6), "leg_l": (-4, -5, -6),
            "head": mix((1, (3, 0, 0)), (see, (3, 11, 0)), (toss, (-3, 0, 0)), (left, (2, -4, 13)), (right, (2, 4, -13)), (wave(t, 5, 7), (1, 0, 0))), "body": mix((b, (.9, 0, 0)), (left, (0, 0, .8)), (right, (0, 0, -.8)), (heft, (-.8, 0, 0)))}
