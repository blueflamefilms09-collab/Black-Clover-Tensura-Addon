"""What the pose files of the Titan of Ash's ten attacks share: the way they stand (source/after.json) and moments that slide into each other. An arm or leg is (forward, outward, twist); head and body: + looks up / leans back.
Everything is heavy and slow: the legs start, the stone head follows late. The Ashen Keep hangs upright in the left fist whatever the arm does; keep = (how far its top tips to the front, how far it leans outward). yaw = the whole body turns (+ = to its left)."""
import math
import numpy as np
REST = dict(arm_r=(58, 44, 0), arm_l=(22, 8, 0), leg_r=(-3, 3, 0), leg_l=(4, 3, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,), keep=(0, 0), yaw=(0,), hair=(0, 0, 0), sash=(0, 0, 0), tongue=(0, 0, 0), robe=(0, 0, 0))
LIMBS = ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.4                    # a blow: slow to start, fast where it lands
ease = lambda x: 1 - (1 - max(0., min(1., x))) ** 3
def X(a): a = math.radians(a); return np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]])
def Y(a): a = math.radians(a); return np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
def Z(a): a = math.radians(a); return np.array([[math.cos(a), math.sin(a), 0], [-math.sin(a), math.cos(a), 0], [0, 0, 1]])
def left(r): f, o, w = r; return Y(-w) @ X(f) @ Z(-o)
def in_fist(r, want):
    """the turn in the left fist (degrees, as a ModelPart takes it) that brings the keep from the way it rests to `want` of it"""
    S = np.diag((1., -1., -1.)); R = S @ left(r).T @ want @ left(REST["arm_l"]) @ S; return tuple(math.degrees(v) for v in (math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0])))
def move(ticks, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance) -> pose(t), turns(t); the last one leads back to rest by itself"""
    L = [(0, smooth, {}), *rows, (ticks, smooth, {})]
    def state(t):
        a = L[0]
        for b in L[1:]:
            if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
            a = b
        else: b, k = a, 1.
        p, q = {**REST, **a[2]}, {**REST, **b[2]}; return {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
    def turns(t):
        s = state(t); o = {n: tuple(s[n]) for n in ("hair", "sash", "tongue", "robe")}; o["weapon"] = in_fist(s["arm_l"], X(-s["keep"][0]) @ Z(-s["keep"][1])); o["root"] = (0, s["yaw"][0], 0); return o
    return (lambda t: {n: state(t)[n] for n in LIMBS}), turns
def effect(m, t): pass
