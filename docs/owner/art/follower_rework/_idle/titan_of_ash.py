"""Titan of Ash: planted like a column, slow of breath, the open hand lifted. They push the hand forward, halt, and move it slowly from one side to the other as if a tide of enemies had to go back, the stone head following it.
Then the keep is raised a little and comes down so hard that they shake; after that nothing moves but the ash-grey cloth."""
import math
import numpy as np
TICKS = 540
REST = (-21.806, -2.988, -7.424)      # the shield arm as it stands (from the look)
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)      # 0 before a, 1 after b, soft at both ends
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts): return tuple(sum(k * v[i] for k, v in parts) for i in range(3))      # (how much, (x, y, z)), ... added up
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def keep(arm, tip, roll): return angles(turn(*(r + a for r, a in zip(REST, arm))).T @ turn(tip, 0, roll) @ turn(*REST))      # the keep stays upright whatever the arm does, but for a tip to the front and a lean to the side
def idle(t):
    b = wave(t, 5); halt = hold(t, 56, 116, 262, 330); sweep = hold(t, 188, 250, 266, 326) - .4 * hold(t, 120, 166, 180, 240); up = hold(t, 366, 404, 409, 421); thud = hold(t, 409, 421, 440, 500); jolt = hold(t, 420, 423, 424, 440)
    left = mix((b, (.3, 0, -.4)), (up, (-13, 0, -2)), (thud, (8, 0, -6)))
    return {"arm_r": mix((b, (.6, 0, .6)), (halt, (-27, -18, -14)), (sweep, (0, 40, 0)), (jolt, (5, 0, 0)), (thud, (3, 0, 0))), "arm_l": left, "leg_r": (0, 2, 4), "leg_l": (3, -2, -2), "lift": -.004 - .008 * jolt,
            "head": mix((halt, (-2, 0, 0)), (sweep, (0, -17, 0)), (up, (2, -8, 0)), (thud, (5, -8, 0)), (jolt, (4, 0, 0))), "body": mix((b, (.5, 0, 0)), (halt, (1, 0, 0)), (up, (-1, 0, 0)), (jolt, (1.6, 0, 0))), "turns": {"weapon": keep(left, -3 * up + 2 * thud, -7 * thud)}}
