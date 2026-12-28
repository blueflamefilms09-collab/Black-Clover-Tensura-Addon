"""How the Dusk Acolyte holds the crook in a move: the limbs as [forward, outward, twist], and the turn of the crook in the fist that lets its shaft point where the move wants it. The sums of _idle/dusk_acolyte.py.
Places are blocks in the caster's frame (x left hand side, y up, z ahead)."""
import math
import numpy as np
REST = {"arm_r": (48, 0, -42), "arm_l": (58, 6, 0), "leg_r": (0, 0, 0), "leg_l": (0, 0, 0), "head": (0, 0, 0), "body": (0, 0, 0)}
S = np.diag((1., -1., -1.)); SHOULDER = np.array((-.3125, 1.375, 0)); FIST = np.array((-.0625, .56875, 0)); FOOT, LANTERN = -.988, np.array((-.40, .84, 0))      # in the arm's space / along the shaft from the fist
def smooth(x): x = max(0., min(1., x)); return x * x * (3 - 2 * x)
def keys(t, *k):
    """slides softly between (tick, value or tuple) pairs"""
    if t <= k[0][0]: return k[0][1]
    for (a, p), (b, q) in zip(k, k[1:]):
        if t <= b: w = smooth((t - a) / (b - a)); return tuple(x + (y - x) * w for x, y in zip(p, q)) if isinstance(p, tuple) else p + (q - p) * w
    return k[-1][1]
def turn(deg):
    a, b, c = np.radians(deg); X = np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]]); Z = np.array([[math.cos(b), math.sin(b), 0], [-math.sin(b), math.cos(b), 0], [0, 0, 1]])
    return np.array([[math.cos(c), 0, math.sin(c)], [0, 1, 0], [-math.sin(c), 0, math.cos(c)]]) @ X @ Z
def between(a, b):
    b = np.array(b, float) / np.linalg.norm(b); v, c = np.cross(a, b), float(np.dot(a, b)); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + k + k @ k / (1 + c)
def lean(up=(0, 1, 0), spin=0.):
    """the crook's shaft points along up, after it has been rolled round itself by spin degrees (0 = its lantern hangs to the right, as at rest)"""
    a = math.radians(spin); return between((0, 1, 0), up) @ np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
def crook(arm, D):
    """the turn of the group "weapon", in degrees"""
    r = (S @ turn(arm) @ S).T @ (S @ D @ S) @ (S @ turn(REST["arm_r"]) @ S); return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def fist(arm): return SHOULDER + turn(arm) @ (S @ FIST)
def lantern(arm, D): return fist(arm) + D @ LANTERN
def planted(o, tw, foot=None, D=None):
    """how far forward the arm must go so that the crook, its shaft along D, stands on the ground"""
    D = lean() if D is None else D; lo, hi = 0., 150.
    for _ in range(40):
        f = (lo + hi) / 2; y = (fist((f, o, tw)) + D @ np.array((0, FOOT, 0)))[1]; lo, hi = (f, hi) if y < 0 else (lo, f)
    return f, o, tw
if __name__ == "__main__": print("fist", fist(REST["arm_r"]), "foot", fist(REST["arm_r"]) + (0, FOOT, 0), "lantern", lantern(REST["arm_r"], lean()))
