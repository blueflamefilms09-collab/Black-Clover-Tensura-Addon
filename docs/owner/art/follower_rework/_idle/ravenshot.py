"""Ravenshot: still as a hunter on a roof, weight on one leg, the bow upright at their side. The raven on the shoulder looks first, and only when it has seen something do they look the same way; then it turns, and they turn after it.
When nothing comes the bird grows bored and tugs twice at the lock beside their cheek. The head goes aside, the free hand comes up, palm out: quiet now. The raven draws itself up, shakes its feathers and folds them, and both watch again."""
import math
import numpy as np
TICKS = 460
REST = (-54., 24., 0.)      # the bow arm as it rests in the look
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def mix(*parts): return tuple(sum(k * v[i] for k, v in parts) for i in range(3))      # (how much, (x, y, z)), ... added up
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def upright(arm): return angles(turn(*(r + a for r, a in zip(REST, arm))).T @ turn(*REST))       # the turn of the bow in the fist that keeps it upright, whatever the arm does
def idle(t):
    b, late = (math.sin(math.tau * 5 * (t - l) / TICKS) for l in (0, 11))
    bird1, look1 = hold(t, 22, 40, 98, 114), hold(t, 50, 84, 112, 150); bird2, look2 = hold(t, 114, 126, 194, 210), hold(t, 134, 170, 192, 230)
    lean = hold(t, 236, 262, 312, 334); tug = hold(t, 264, 270, 271, 280) + hold(t, 284, 290, 291, 300); aside, hush = hold(t, 268, 296, 330, 372), hold(t, 292, 324, 366, 410); proud = hold(t, 322, 342, 384, 410); shake = sum(s * hold(t, a, a + 6, a + 6, a + 12) for a, s in ((348, 1), (356, -1), (364, 1), (372, -1)))
    arm = (.8 * late - 4 * look1, 0, .8 * b)
    return {"arm_r": arm, "arm_l": mix((1, (1, 0, -2)), (late, (1, 0, -1)), (hush, (-27, 0, -22))), "leg_r": (-5, 5, 5), "leg_l": (3, -3, -2), "lift": -.004,
            "head": mix((1, (1, 0, 0)), (b, (.8, 0, 0)), (look1, (-2, 20, 2)), (look2, (-3, -22, -2)), (aside, (2, 5, 8)), (hush, (0, -12, 0))), "body": mix((b, (.6, 0, 0)), (1, (-.5, 0, 0))),
            "turns": {"weapon": upright(arm), "raven": mix((bird1, (0, 26, 0)), (lean, (0, 42, 0)), (proud, (0, -6, 0)), (shake, (0, 5, 0))), "raven_skull": mix((bird1, (0, 48, 0)), (bird2, (0, -22, 0)), (lean, (0, 42, 0)), (tug, (0, -9, 0))),
                      "raven_wing": mix((proud, (-11, 0, -15))), "raven_tail": mix((proud, (6, 0, 8)), (shake, (0, 8, 0))), "locks": mix((tug, (0, 0, -7))), "cloak": (2 * b + 2 + 2 * hush, 0, 0), "ruff": (-2 * shake, 0, 0)}}
