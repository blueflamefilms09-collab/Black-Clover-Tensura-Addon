"""Tempest Archon: the staff stands on the ground and never moves, the open left palm weighs the wind with every slow breath. Then they raise the palm and the storm comes up with it: crown turns faster, drums rock, mane and mantle fly.
The palm turns down and presses the wind to the ground, all falls still, and they look out over the calm."""
import math
import numpy as np
TICKS = 450
REST, STAFF = (-66., 70., 0.), (9., 2., 0.)      # the staff arm as it stands (from the look) and how it is lowered so that the staff's foot meets the ground
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)      # 0 before a, 1 after b, soft at both ends
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts): return tuple(sum(k * v[i] for k, v in parts) for i in range(3))      # (how much, (x, y, z)), ... added up
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
STILL = angles(turn(*(r + a for r, a in zip(REST, STAFF))).T @ turn(0, 0, -4) @ turn(*REST))      # the staff stays as it stands although the arm is lower, four degrees outward, so that its ring is clear of the crown
def idle(t):
    b = wave(t, 5); call = hold(t, 96, 168, 214, 262); press = hold(t, 222, 266, 286, 344); storm = hold(t, 116, 186, 226, 268); calm = hold(t, 306, 340, 372, 414); side = hold(t, 322, 346, 352, 382) - hold(t, 356, 386, 392, 420); flap = storm * math.sin(t * .42)
    return {"arm_r": STAFF, "arm_l": mix((1, (0, -4, 0)), (.5 - .5 * math.cos(2 * math.pi * 5 * t / TICKS), (-6, 0, 0)), (call, (-54, -12, -8)), (press, (6, 6, 6))), "leg_r": (-3, 2, 3), "leg_l": (4, -3, -3),
            "head": mix((1, (-3, 0, 0)), (wave(t, 5, 9), (.7, 0, 0)), (call, (-9, -10, 0)), (press, (6, -5, 0)), (side, (0, 13, 0)), (calm, (-1, 0, 0))), "body": mix((b, (.5, 0, 0)), (call, (-1.2, 0, 0)), (press, (1.2, 0, 0))),
            "turns": {"weapon": STILL, "crown": (0, 50 * ease(t, 120, 186) - 50 * ease(t, 200, 450), 0), "drums": (0, 0, 1.2 * b * (1 - storm) + 6 * storm * math.sin(t * .16)), "hair": mix((storm, (7, 0, 3)), (flap, (2, 0, 2)), (press, (-1, 0, 0))), "mantle": mix((storm, (9, 0, 3)), (flap, (2, 0, 1.5))), "train": (6 * storm + 1.5 * flap, 0, 0)}}
