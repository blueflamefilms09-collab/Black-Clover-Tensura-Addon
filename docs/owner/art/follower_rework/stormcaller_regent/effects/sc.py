"""What the Stormcaller Regent's pose files share: the resting stance, moments that slide into each other, and the rod in the fist. The rod is told where it points in the world, the cloud always stays upright over the open palm; how far both turn in the hand is worked out from the arm."""
import math
import numpy as np
REST = dict(arm_r=(50, 0, -44), rod=(0, 0), arm_l=(46, 0, -40), leg_r=(-3, 0, 2), leg_l=(4, 0, -2), head=(-4, 0, 0), body=(0, 0, 0), root=(0,), hair=(0, 0, 0), mantle=(0, 0, 0), train=(0, 0, 0))
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.2                    # a blow: slow to start, fast where it lands
fast = lambda x: 1 - (1 - max(0., min(1., x))) ** 2.5          # a throw: at once
def at(t, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance). rod: (degrees it leans, which way: 0 = forward, 90 = to the left, -90 = to the right, 180 = back over the shoulder)"""
    rows = [(0, smooth, {}), *rows]; a = rows[0]
    for b in rows[1:]:
        if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b
    else: b, k = a, 1.
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; way = lambda r: np.array((math.sin(math.radians(r[1])), math.cos(math.radians(r[1])))) * r[0]
    s = {n: tuple(x + (y - x) * k for x, y in zip(p[n], q[n])) for n in REST}; s["rod"] = way(p["rod"]) * (1 - k) + way(q["rod"]) * k; return s
def pose(s): return {n: list(s[n]) for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")}
def X(a): a = math.radians(a); return np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]])
def Y(a): a = math.radians(a); return np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
def Z(a): a = math.radians(a); return np.array([[math.cos(a), math.sin(a), 0], [-math.sin(a), math.cos(a), 0], [0, 0, 1]])
def arm(r, left): f, o, w = r; return Y(-w) @ X(f) @ Z(-o) if left else Y(w) @ X(f) @ Z(o)
def in_fist(side, r, want):
    """the turn in the fist (degrees, as a ModelPart takes it) that brings a thing from the way it rests to `want` of it"""
    S = np.diag((1., -1., -1.)); R = S @ arm(r, side == "arm_l").T @ want @ arm(REST[side], side == "arm_l") @ S
    return tuple(math.degrees(v) for v in (math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0])))
def lean(rod):
    """leans the rod about the level line across its way, so that its face does not turn"""
    x, z = rod; a = math.radians(math.hypot(x, z)); l = max(1e-6, math.hypot(x, z)); k = np.array((z / l, 0, -x / l)); K = np.array([[0, -k[2], k[1]], [k[2], 0, -k[0]], [-k[1], k[0], 0]]); return np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K
def turns(s): return {"weapon": in_fist("arm_r", s["arm_r"], lean(s["rod"])), "weapon_l": in_fist("arm_l", s["arm_l"], np.eye(3)), **{n: s[n] for n in ("hair", "mantle", "train")}}
def tip(s): """where the storm glass in the fork of the rod is"""; return palm(s, False) + lean(s["rod"]) @ np.array((0, 1.28, 0))
def palm(s, left=True): k = 1 if left else -1; return np.array((k * 5, 22, 0)) / 16 + arm(s["arm_l" if left else "arm_r"], left) @ (np.array((k, -9.1, .2)) / 16) + np.array((0, s["root"][0], 0))
def make(g, *rows):
    """gives a pose file its pose and turns; run by itself it says where rod and palm are at the ticks asked for"""
    state = lambda t: at(t, *rows); g.update(state=state, pose=lambda t: pose(g["state"](t)), turns=lambda t: turns(g["state"](t)), effect=lambda m, t: None)
    if g["__name__"] == "__main__":
        import sys; [print(a, "rod", tip(g["state"](float(a))).round(2), "fist", palm(g["state"](float(a)), False).round(2), "palm", palm(g["state"](float(a))).round(2)) for a in sys.argv[1:]]
