"""Dusk Acolyte: weight on the left foot, the crook planted beside the other one, a moth of light over the open palm. The hand drifts out to the side as if the moth drew it along, and the head follows; then they bring it home before the heart, lean on the crook and bow over the small light in prayer."""
import math
import numpy as np
TICKS = 420
PALM = (-57.86, -5.09, -3.19)      # the moth hand at rest
REST, FIST, SHAFT, LENGTH = (-48., 42., 0.), np.array((-.0625, .569, 0)), np.array((0., -1., 0.)), .988      # blocks, from the look: the arm at rest, the grip in the arm's space, the way the tip points at rest, foot to grip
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
def planted(foot, y, z):
    """the arm (its y and z given, its x found) and the turn of the crook in the fist, so that the crook's foot stays at foot. Blocks, y down, front -z, seen from the shoulder"""
    foot = np.array(foot); fist = lambda x: turn(x, y, z) @ FIST; lo, hi = -100., -5.       # further up = further from the foot
    for _ in range(40): x = (lo + hi) / 2; lo, hi = (lo, x) if np.linalg.norm(fist(x) - foot) < LENGTH else (x, hi)
    up = fist(x) - foot; up /= np.linalg.norm(up); return tuple(a - b for a, b in zip((x, y, z), REST)), angles(turn(x, y, z).T @ between(SHAFT, up) @ turn(*REST))
def idle(t):
    b = wave(t, 5); late = wave(t, 5, 10); out = hold(t, 40, 104, 150, 214); eye = hold(t, 52, 116, 160, 222); pray = hold(t, 238, 292, 340, 402); bow = hold(t, 250, 306, 344, 408)
    arm, crook = planted((-.34, 1.37, -.27), 42 + .6 * late + 3 * out + 4 * pray, .5 * b)
    palm = mix((late, (1.4, 0, -.6)), (out, (5, -34, -3)), (pray, (-7, 20, 0))); moth = angles(turn(*(r + a for r, a in zip(PALM, palm))).T @ turn(0, 9 * wave(t, 6) - 34 * eye + 18 * pray, 0) @ turn(*PALM))      # it stays level over the palm
    return {"arm_r": arm, "arm_l": palm, "head": mix((b, (.8, 0, 0)), (eye, (5, -19, -4)), (bow, (17, -2, 0))), "body": mix((1, (0, 0, -1)), (b, (.5, 0, 0)), (bow, (1.5, 0, 0))),
            "leg_r": (-7, 3, 3), "leg_l": (2, -1, 0), "lift": .015, "turns": {"weapon": crook, "moth": moth, "pendant": (-9 * bow, 0, 0)}}
