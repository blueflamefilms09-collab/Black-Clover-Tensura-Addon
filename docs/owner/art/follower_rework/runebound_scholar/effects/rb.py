"""How the Runebound Scholar stands, and moments that slide into each other. The book rests on the left arm and keeps lying in the world as it does at rest whatever the arm does; the quill is told where its nib points,
and how it turns in the fist is worked out from the arm. Blocks, the caster at 0 0 0 looking along +z, their right hand at -x."""
import math
import numpy as np
SHOULDER, FIST0, NIB0, FEATHER0 = map(np.array, ((-.3125, 1.375, 0.), (-.644, 1.192, .412), (-.794, .732, .491), (-.518, 2.336, .450)))      # at rest, measured on the baked look
REST = dict(arm_r=(66, 30, 0), nib=tuple(NIB0 - FIST0), arm_l=(42, 20, 0), lean=0, yaw=0, roll=0, leg_r=(-3, 2, 0), leg_l=(4, 2, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,), cape=0.)
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.2                    # a stroke: slow to start, fast where it lands
unit = lambda v: np.array(v, float) / max(1e-9, np.linalg.norm(v))
def at(t, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance)"""
    rows = [(0, smooth, {}), *rows]; a = rows[0]
    for b in rows[1:]:
        if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b
    else: b, k = a, 1.
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; mix = lambda u, v: tuple(x + (y - x) * k for x, y in zip(u, v)) if isinstance(u, (tuple, list)) else u + (v - u) * k
    return {n: mix(p[n], q[n]) for n in REST}
def pose(s): return {n: list(s[n]) for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")}
def X(a): a = math.radians(a); return np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]])
def Y(a): a = math.radians(a); return np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
def Z(a): a = math.radians(a); return np.array([[math.cos(a), math.sin(a), 0], [-math.sin(a), math.cos(a), 0], [0, 0, 1]])
def arm(r, left): f, o, w = r; return Y(-w) @ X(f) @ Z(-o) if left else Y(w) @ X(f) @ Z(o)
def in_fist(side, r, want):
    """the turn in the fist (degrees, as a ModelPart takes it) that brings a thing from the way it rests to `want` of it"""
    S = np.diag((1., -1., -1.)); R = S @ arm(r, side == "arm_l").T @ want @ arm(REST[side], side == "arm_l") @ S
    return tuple(math.degrees(v) for v in (math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0])))
def between(a, b):
    a, b = unit(a), unit(b); v, c = np.cross(a, b), float(a @ b); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + k + k @ k / max(.05, 1 + c)
def fist(r): return SHOULDER + arm(r, False) @ arm(REST["arm_r"], False).T @ (FIST0 - SHOULDER)
def reach(x, y, z):
    """the right arm that points its fist at a place"""
    w = unit(np.array((x, y, z)) - SHOULDER); f, o = 66., 30.
    for _ in range(40):
        g = lambda f, o: unit(fist((f, o, 0)) - SHOULDER) - w; J = np.stack([(g(f + .1, o) - g(f - .1, o)) / .2, (g(f, o + .1) - g(f, o - .1)) / .2], 1); d = np.linalg.lstsq(J, -g(f, o), rcond=None)[0]; f, o = f + float(np.clip(d[0], -20, 20)), o + float(np.clip(d[1], -20, 20))
    return (f, o, 0.)
def turns(s):
    c = s["cape"]; return {"weapon": in_fist("arm_r", s["arm_r"], between(NIB0 - FIST0, s["nib"])), "weapon_l": in_fist("arm_l", s["arm_l"], Y(s["yaw"]) @ X(-s["lean"]) @ Z(s["roll"])), "cape": (c, 0, 0), "tails": (c * .9, 0, 0), "hair": (c * .35, 0, 0)}
