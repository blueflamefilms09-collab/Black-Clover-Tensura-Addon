"""What the Granite Warden's pose files share: the resting stance, and moments that slide into each other. Hammer and shield are told how they hang in the world; how far they turn in the fist is worked out from the arm."""
import math
import numpy as np
REST = dict(arm_r=(62, 8, 0), head_up=90, side=0, plumb=0, arm_l=(30, 14, 0), lean=0, yaw=0, roll=0, leg_r=(-4, 3, 0), leg_l=(5, 3, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,))
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.2                    # a blow: slow to start, fast where it lands
def at(t, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance). head_up: degrees over level the hammer's head points forward (90 = straight up = at rest, 150 = over the shoulder, below 0 = to the ground); plumb: 0..1 takes away the 32 degrees the hammer leans outwards at rest, so that a blow falls straight; lean: the shield's top goes forward"""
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
def want(side, s):
    """how the thing is turned in the world against the way it rests: the hammer pitches in its own upright plane, and that plane goes round with the arm (`side`: a little more)"""
    return Y(s["arm_r"][2] + s["side"]) @ X(s["head_up"] - REST["head_up"]) @ Z(32 * s["plumb"]) @ Y(-REST["arm_r"][2]) if side == "arm_r" else Y(s["yaw"]) @ X(-s["lean"]) @ Z(s["roll"])
def turns(s): return {"weapon": in_fist("arm_r", s["arm_r"], want("arm_r", s)), "weapon_l": in_fist("arm_l", s["arm_l"], want("arm_l", s))}
