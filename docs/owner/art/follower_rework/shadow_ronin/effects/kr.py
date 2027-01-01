"""What the Shadow Ronin's pose files share: the resting stance, moments that slide into each other, an arm that reaches for a place, and a sword that is told where it points in the world (how far it turns in the fist follows from the arm).
World: blocks, feet at 0 0 0, foes along +z, the right hand at -x."""
import math
import numpy as np
V = lambda *a: np.array(a, float); unit = lambda v: np.array(v, float) / max(1e-9, np.linalg.norm(v))
TIP, EDGE = unit((-.600, .515, .612)), (-.52, -.83, .17)                                # at rest: where the blade points, where its edge looks
REST = dict(arm_r=(28, 14, -46), arm_l=(8, 5, 0), leg_r=(-6, 5, 0), leg_l=(8, 4, 0), head=(0, 0, 0), body=(0, 0, 0), root=0., yaw=0., tip=TIP, edge=EDGE)
clamp = lambda x: max(0., min(1., x)); smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x)); snap = lambda x: clamp(x) ** 2.4; ease = lambda x: 1 - (1 - clamp(x)) ** 3
def at(t, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance)"""
    rows = [(0, smooth, {}), *rows]; a = rows[0]
    for b in rows[1:]:
        if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b
    else: b, k = a, 1.
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; mix = lambda u, v: tuple(x + (y - x) * k for x, y in zip(u, v)) if isinstance(u, (tuple, list, np.ndarray)) else u + (v - u) * k
    s = {n: mix(p[n], q[n]) for n in REST}; u, v = unit(p["tip"]), unit(q["tip"]); c = float(u @ v)
    if c < .9995: g = math.acos(max(-1, min(1, c))); s["tip"] = (math.sin((1 - k) * g) * u + math.sin(k * g) * v) / max(1e-6, math.sin(g))       # the blade swings round, at one speed
    return s
def reach(x, y, z, left=False, twist=0):
    """the angles of an arm that points at a place (as if the body stood upright)"""
    d = unit((x - (.3125 if left else -.3125), y - 1.375, z)); return (math.degrees(math.atan2(d[2], -d[1])), math.degrees(math.asin(d[0] if left else -d[0])), twist)
def X(a): a = math.radians(a); return np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]])
def Y(a): a = math.radians(a); return np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
def Z(a): a = math.radians(a); return np.array([[math.cos(a), math.sin(a), 0], [-math.sin(a), math.cos(a), 0], [0, 0, 1]])
arm = lambda r: Y(r[2]) @ X(r[0]) @ Z(r[1])
def frame(t, e): t = unit(t); e = unit(np.array(e, float) - t * (np.array(e, float) @ t)); return np.stack([t, e, np.cross(t, e)], 1)
SHOULDER = V(-.3125, 1.375, 0); FIST = arm(REST["arm_r"]).T @ (V(-.610, .920, .090) - SHOULDER)
def want(s): return frame(s["tip"], s["edge"]) @ frame(TIP, EDGE).T
def pose(s): return {**{n: list(s[n]) for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body")}, "root": [s["root"]]}
def turns(s):
    S = np.diag((1., -1., -1.)); R = S @ arm(s["arm_r"]).T @ want(s) @ arm(REST["arm_r"]) @ S; w = tuple(math.degrees(v) for v in (math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0])))
    return {"weapon": w, **({"root": (0, s["yaw"], 0)} if s["yaw"] else {})}
def where(s, along=1.55):
    """the fist and a place on the blade (1.55 = the tip), in the world"""
    f = SHOULDER + arm(s["arm_r"]) @ FIST; b = f + unit(s["tip"]) * along; c, n = math.cos(math.radians(s["yaw"])), math.sin(math.radians(s["yaw"])); return [tuple(round(float(v), 2) for v in (p[0] * c + p[2] * n, p[1] + s["root"], -p[0] * n + p[2] * c)) for p in (f, b)]
def table(state, ticks, along=1.55): return ", ".join(f"{v}f" for t in ticks for p in where(state(t), along) for v in p)
# the sword goes home: the fist before the hip, the blade points back past the left hip; then the hand rests on the hilt that sticks out of the sheath
HOME = dict(arm_r=reach(.30, .92, .62), tip=(.80, -.42, -.45), edge=(-.3, -.9, .2), body=(4, -10, 0))
GRIP = dict(HOME, arm_r=reach(.34, .86, .60), arm_l=(20, 2, 0))
def grip(s):
    """what a sword in the hand looks like at this moment: the fist, where the blade points, where its edge looks (all in the world)"""
    f = SHOULDER + arm(s["arm_r"]) @ FIST; M = Y(s["yaw"]); return [*(M @ f + V(0, s["root"], 0)), *(M @ unit(s["tip"])), *(M @ frame(s["tip"], s["edge"])[:, 1])]
def sheath(s):
    """the mouth of the sheath, where the hilt stands out of it, and which way its edge looks (up)"""
    M = Y(s["yaw"]); B = arm(s["body"]); n = V(0, 1.40, 0); p = n + B @ (V(.40, .775, .40) - n); d = B @ unit((-.30, .26, .92)); return [*(M @ p + V(0, s["root"], 0)), *(M @ d), *(M @ B @ V(0, 1, -.28))]
