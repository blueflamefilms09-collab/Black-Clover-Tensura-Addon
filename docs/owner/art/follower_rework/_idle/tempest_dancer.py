"""Tempest Dancer: one fan low, one fan high, the hips swaying as if the drums had not stopped. The low fan comes up before the mouth like a veil, only the eyes look over it for a breath; then it drops and the head tips to the side;
later the fans change places in one long turn, right one high, left one low, a knee lifts, and they flow back into the first picture."""
import math
import numpy as np
TICKS = 440
RIGHT, LEFT = (-44., 72., 0.), (-120., -80., 0.)      # both arms at rest, from the look
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)      # 0 before a, 1 after b, soft at both ends
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts): return tuple(sum(k * v[i] for k, v in parts) for i in range(3))      # (how much, (x, y, z)), ... added up
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
VEIL = (-42., -59.5, 40.)      # the right arm before the chest
FAN = angles(turn(*(r + a for r, a in zip(RIGHT, VEIL))).T @ turn(-15, -30, 105) @ turn(*RIGHT))      # and the fan in it upright, its face to the front
LOW, HIGH = (angles(turn(*a).T @ turn(0, 0, z) @ turn(*a)) for a, z in ((RIGHT, -5), ((-92, 76, 0), -34)))      # low: its blades off the hip; high: off the hair
def idle(t):
    b = wave(t, 5); sway = wave(t, 5, 22); veil = hold(t, 34, 84, 118, 164); coy = hold(t, 120, 146, 172, 206); swap = hold(t, 226, 290, 326, 398)
    return {"arm_r": mix((1 - veil, (-9, 0, 11)), (b * (1 - veil), (1.5, 0, 1.5)), (veil, VEIL), (swap, (-48, 4, 0))), "arm_l": mix((1, (3, 0, 0)), (veil, (8, 0, 0)), (sway, (2, 0, 1.5)), (coy, (-4, 0, 3)), (swap, (53, 6, 0))), "head": mix((sway, (0, 0, 1.5)), (veil, (4, 6, 0)), (coy, (-2, 6, -10)), (swap, (-6, 16, -4))),
            "body": mix((sway, (0, 0, 1.4)), (swap, (0, 0, 1.5))), "leg_r": mix((1, (-3, 0, 1)), (swap, (-13, 6, 2))), "leg_l": (2, 0, -2), "lift": -.002,
            "turns": {"weapon": mix((veil, FAN), (1 - veil, LOW), (swap, HIGH), (wave(t, 5, 6) * (1 - veil), (5, 0, 0))), "weapon_l": (4 * wave(t, 5, 12), 0, 0), "root": (0, 10 * swap, 0), "sash": (0, 5 * hold(t, 240, 306, 340, 420), 2 * sway), "tail": mix((sway, (0, 0, 2)), (hold(t, 244, 300, 340, 424), (0, 0, 5)))}}
