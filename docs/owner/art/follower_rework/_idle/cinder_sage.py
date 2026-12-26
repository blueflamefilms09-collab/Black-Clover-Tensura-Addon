"""Cinder Sage: an old man who leans on his planted crook. He raises his free hand and turns a leaf of the burning book without touching it, reads, then lifts the crook and knocks it once on the ground."""
import numpy as np
from math import sin, tau
TICKS = 400
REST, PIVOT, FIST, FOOT = (-43.11, 29.62, 6.39), np.array([-.3125, .125, 0]), np.array([0, .55, -.02]), np.array([.025, 1.061, .764])      # of the baked look: right arm as it rests, its shoulder; fist and foot of the crook in the arm's space
GROUND = np.array([-.52, 1.49, -.30])                                                                                                      # where the crook stands
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def turn(a):
    (cx, cy, cz), (sx, sy, sz) = np.cos(np.radians(a)), np.sin(np.radians(a))
    return np.array([[cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx], [sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx], [-sy, cy * sx, cy * cx]])
def angles(m): return np.degrees([np.arctan2(m[2, 1], m[2, 2]), np.arcsin(-m[2, 0]), np.arctan2(m[1, 0], m[0, 0])])
def swing(a, b):
    a, b = a / np.linalg.norm(a), b / np.linalg.norm(b); v = np.cross(a, b); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + k + k @ k / (1 + a @ b)
def crook(y, z, foot):
    """the arm turned by y and z, raised just so far that the crook reaches the foot point; and how the crook turns in the fist"""
    at = lambda x: turn((REST[0] + x, REST[1] + y, REST[2] + z)); lo, hi = -35., 35.; long = np.linalg.norm(FOOT - FIST); rest = turn(REST)
    for _ in range(40):
        x = (lo + hi) / 2; lo, hi = (x, hi) if np.linalg.norm(PIVOT + at(x) @ FIST - foot) > long else (lo, x)
    arm = at(x); return (x, y, z), tuple(angles(arm.T @ swing(rest @ (FOOT - FIST), foot - PIVOT - arm @ FIST) @ rest))
def idle(t):
    breath = sin(tau * t * 5 / TICKS); late = sin(tau * (t - 9) * 5 / TICKS)
    call, read, page = hold(t, 40, 78, 176, 222), hold(t, 32, 66, 190, 232), ease(t, 96, 128)
    back = ease(t, 128, 176); up = hold(t, 262, 290, 296, 308); knock = hold(t, 303, 309, 310, 330); look = hold(t, 256, 288, 322, 366); sweep = page - back
    arm, staff = crook(-4 - 1.0 * late + 5 * read, 1 + .6 * late, GROUND + (0, -.13 * up, 0))
    return {"arm_r": arm, "arm_l": (-7 + 1.4 * late - 48 * call - 3 * sweep, -36 * call + 26 * hold(t, 80, 96, 98, 130) - 8 * sweep, -4 - 1.2 * breath - 12 * call - 8 * sweep),
            "head": (6 + 1.0 * breath - 9 * read + 5 * hold(t, 128, 146, 166, 190) + 6 * look + 2.5 * knock, 4 - 17 * read - 3 * sweep + 6 * look, -3 * read),
            "body": (1 + .5 * breath, 0, 0), "leg_r": (4, 0, 2.5), "leg_l": (-5, 0, -2.5), "lift": -.003,
            "turns": {"weapon": staff, "grimoire": (4 * read, 9 * read - 22 * hold(t, 98, 122, 126, 170), 0)}}
