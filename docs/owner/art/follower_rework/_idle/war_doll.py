"""War-Doll Seraph: parade rest, the halberd's foot on the ground, the free arm held a little off the hip like a doll's. She runs down: head and arm sink in small clicks. She starts again: the head snaps up, wings and halo open, she checks right, left, and is still."""
import math
import numpy as np
TICKS = 320
REST, FIST, SHAFT, LENGTH = (-52., 52., 0.), np.array((0, .51875, -.02)), np.array((-.0694, -.9910, -.1145)), .8958      # blocks, from the look: the arm at rest, the grip in the arm's space, the way the tip points at rest, foot to grip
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
def clicks(t, a, b, n):  # from 0 to 1 in n short moves with a stop after each
    x = max(0., min(1., (t - a) / (b - a))) * n; return min(n, int(x) + ease(x % 1, 0, .4)) / n
def idle(t):
    b = wave(t, 4); down = clicks(t, 60, 132, 4) - ease(t, 152, 164); wake = hold(t, 154, 172, 230, 285); look = hold(t, 186, 194, 212, 220) - hold(t, 214, 223, 240, 250)
    arm, halberd = planted((-.12, 1.335, -.03), 58 + .5 * b + 3 * down, 14 + 4 * wake - 1.5 * down, 52)
    return {"arm_r": arm, "arm_l": mix((1, (-4, 0, -5)), (b, (0, 0, -.8)), (down, (15, 0, 6)), (wake, (-7, 0, -5))), "leg_r": (4, 1, -1.5), "leg_l": (-4, -1, 1.5),
            "head": mix((down, (15, -3, 7)), (wake, (-4, 0, 0)), (look, (0, 13, 0))), "body": mix((b, (.4, 0, 0)), (down, (1.2, 0, 0)), (wake, (-.8, 0, 0))),
            "turns": {"weapon": halberd, "wings": mix((down, (-1.5, 0, 0)), (wake, (13, 0, 0))), "halo": mix((down, (6, 0, 0)), (wake, (6, 0, 0)))}}
