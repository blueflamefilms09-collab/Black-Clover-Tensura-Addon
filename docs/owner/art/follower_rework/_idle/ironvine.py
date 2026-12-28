"""Ironvine Duelist: a fencer's guard, side-on, the sword arm in front and the weight on the back leg. The point of the blade stands at the height of a foe's chest and draws two small slow circles, as if it were asking a question; then a short feint: the arm goes long, the vine-wound arm rises behind to balance it, a look along the blade, and back to guard."""
import math
import numpy as np
TICKS = 360
REST = (-35.22, 2.02, -11.58)      # the sword arm at rest, from the look
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def idle(t):
    b = wave(t, 5); ask = hold(t, 34, 60, 150, 176); go = 720 * ease(t, 40, 170); feint = hold(t, 222, 240, 262, 300); wind = hold(t, 200, 218, 222, 236); rise = hold(t, 214, 244, 270, 318)
    arm = mix((1, (0, 28, 0)), (b, (.8, 0, .4)), (wind, (9, 0, 0)), (feint, (-34, 0, 6))); now = turn(*(r + a for r, a in zip(REST, arm)))
    point = turn(-21 - .8 * b + 4 * wind + 57 * feint + 5 * ask * math.sin(math.radians(go)), 5 * ask * (math.cos(math.radians(go)) - 1), 0)      # how the blade leans, seen from the body
    return {"arm_r": arm, "arm_l": mix((1, (20, 0, -10)), (wave(t, 5, 8), (1, 0, -1.2)), (wind, (-6, 0, 4)), (rise, (30, 0, -32))), "leg_r": mix((1, (-15, 6, 9)), (feint, (-6, 0, 4))), "leg_l": mix((1, (13, -8, -6)), (feint, (3, 0, -3))), "lift": .025 + .004 * feint,
            "head": mix((1, (1, 28, 0)), (b, (.7, 0, 0)), (ask, (3, 0, 4)), (feint, (4, 0, -5)), (wind, (-2, 0, 0))), "body": mix((b, (.5, 0, 0)), (feint, (2, 0, 1.5))),
            "turns": {"root": (0, 30, 0), "weapon": angles(now.T @ point @ now), "braid": mix((wind, (3, 0, 0)), (feint, (9, 0, -5)))}}
