"""Gale Lancer: the spear stands beside him, its foot on the ground, the other arm hangs easy. A gust comes from his left: he lifts his face into it and the free hand to feel it, hair and scarf fly up, he leans on the shaft. Then he rolls the spear once in the fist and stands easy again."""
import math
import numpy as np
TICKS = 320
REST, FIST, SHAFT, LENGTH = (-45.055, 14.3, 4.3), np.array((-.03125, .50625, 0)), np.array((-.1587, -.5909, -.7910)), 1.05      # blocks, from the look: the arm at rest, the grip in the arm's space, the way the tip points at rest, foot to grip
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def between(a, b):      # the shortest turn from a to b
    v, c = np.cross(a, b), float(a @ b); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + k + k @ k / (1 + c)
def about(n, deg): k = np.array([[0, -n[2], n[1]], [n[2], 0, -n[0]], [-n[1], n[0], 0]]); a = math.radians(deg); return np.eye(3) + math.sin(a) * k + (1 - math.cos(a)) * k @ k
def planted(foot, y, z, spin=0.):
    """the arm (its y and z given, its x found) and the turn of the weapon in the fist, so that the shaft's foot stays at foot. Blocks, y down, front -z, seen from the shoulder"""
    foot = np.array(foot); fist = lambda x: turn(x, y, z) @ FIST; lo, hi = -100., -5.       # further up = further from the foot
    for _ in range(40): x = (lo + hi) / 2; lo, hi = (lo, x) if np.linalg.norm(fist(x) - foot) < LENGTH else (x, hi)
    up = fist(x) - foot; up /= np.linalg.norm(up); return tuple(a - b for a, b in zip((x, y, z), REST)), angles(turn(x, y, z).T @ about(up, spin) @ between(SHAFT, up) @ turn(*REST))
def idle(t):
    b = wave(t, 4); gust = hold(t, 50, 85, 125, 170); look = hold(t, 42, 72, 132, 172); roll = hold(t, 205, 230, 248, 280); eye = hold(t, 198, 222, 256, 290); flap = gust * math.sin(t * .55)
    arm, spear = planted((-.21, 1.335, -.50), 14 + 1.2 * wave(t, 1, 40) - 5 * gust, 10 + .5 * b + 3 * gust, 48 * roll)
    return {"arm_r": arm, "arm_l": mix((1, (-5, 0, -4)), (b, (.6, 0, -1.2)), (gust, (-46, -14, -4)), (flap, (1.5, 0, 0)), (roll, (-3, 0, 2))), "leg_r": (6, 2, 2.5), "leg_l": (-7, -6, -4),
            "head": mix((1, (0, -4, 0)), (look, (-8, -13, -3)), (eye, (-9, 13, 3)), (wave(t, 4, 9), (.8, 0, 0))), "body": mix((b, (.5, 0, 0)), (gust, (-1.2, 0, 1.4))),
            "turns": {"weapon": spear, "hair": mix((gust, (22, 0, -9)), (flap, (5, 0, 4))), "scarf": mix((gust, (24, 0, -6)), (flap, (6, 0, 4)))}}
