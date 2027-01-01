"""Sunpetal Cleric: weight on the left leg, chest open, the staff upright in the fist like a flower they carry. They look down and water the ground with small circles of the jug;
then they bring the staff close and hum to its flower, head and flower swaying to the same three beats, and throw the head back in an easy laugh."""
import math
import numpy as np
TICKS = 460
RIGHT, LEFT = (-66.9, 41.4, -9.3), (-43.9, -31.3, 3.5)      # both arms at rest, from the look
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)      # 0 before a, 1 after b, soft at both ends
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts): return tuple(sum(k * v[i] for k, v in parts) for i in range(3))      # (how much, (x, y, z)), ... added up
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def held(rest, arm, lean): return angles(turn(*(r + a for r, a in zip(rest, arm))).T @ turn(*lean) @ turn(*rest))      # what the fist holds keeps standing as in the look whatever the arm does, and only leans (the belly of the jug 48 degrees outward, clear of hip and skirt)
def idle(t):
    b = wave(t, 5); late = wave(t, 5, 10); pour = hold(t, 34, 74, 156, 200); a = 2 * math.pi * 3 * ease(t, 62, 170); ring = hold(t, 60, 82, 146, 172)
    near = hold(t, 214, 254, 340, 396); hum = hold(t, 246, 262, 318, 336) * math.sin(2 * math.pi * (t - 250) / 44); laugh = hold(t, 330, 352, 380, 420); ha = hold(t, 346, 356, 376, 394) * math.sin((t - 346) * .55)
    right = mix((1, (-14, 6, 0)), (b, (-1.2, 0, 1)), (pour, (-3, 5, 0)), (near, (-8, -5, 0)), (laugh, (2, 4, 0))); left = mix((1, (-30, 0, 0)), (late, (1.4, 0, -.8)), (pour, (-2, 1, 0)), (ring * math.sin(a), (7, 0, 0)), (ring * math.cos(a), (0, 9, 0)), (near, (-3, 0, 0)), (laugh, (-5, -3, 0)), (ha, (1, 0, 0)))
    return {"arm_r": right, "arm_l": left, "head": mix((1, (-3, 0, 0)), (wave(t, 5, 14), (.8, 0, 0)), (pour, (15, -7, 5)), (near, (0, 8, -3)), (hum, (0, 0, 7)), (laugh, (-14, -6, 3)), (ha, (1.6, 0, 0))), "body": mix((1, (-.8, 0, 0)), (b, (.5, 0, 0)), (pour, (1.6, 0, 0)), (hum, (0, 0, .8)), (laugh, (-1.2, 0, 0))),
            "leg_r": (-6, 4, 3), "leg_l": (2, -2, -1), "lift": -.001, "turns": {"weapon": held(RIGHT, right, (9 + .8 * b, 0, -7 + 6 * hum)), "weapon_l": held(LEFT, left, (6 * pour, 48, 0)), "tassel": (-1.5 * pour, 0, 2 * hum)}}
