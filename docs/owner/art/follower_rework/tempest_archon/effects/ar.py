"""What the Tempest Archon's pose files share: the resting stance, moments that slide into each other, and the staff in the fist. The staff is told where it points in the world; how far it turns in the hand is worked out from the arm, so it never leans by accident."""
import math
import numpy as np
REST = dict(arm_r=(66, 0, -70), rod=(0, 0), arm_l=(38, 34, 0), leg_r=(0, 0, 0), leg_l=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,), hair=(0, 0, 0), mantle=(0, 0, 0), train=(0, 0, 0), crown=(0, 0, 0), drums=(0, 0, 0), front=(0, 0, 0))
CLOTH = ("hair", "mantle", "train", "crown", "drums", "front")
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
blow = lambda x: max(0., min(1., x)) ** 2.4                    # slow to start, fast where it lands
fast = lambda x: 1 - (1 - max(0., min(1., x))) ** 2.6          # at once, then it settles
way = lambda r: np.array((math.sin(math.radians(r[1])), math.cos(math.radians(r[1])))) * r[0]
def at(t, rows):
    """rows of (tick, how it gets there, what differs from the resting stance). rod: (degrees the staff leans, which way: 0 = forward, 90 = to the left, -90 = to the right, 180 = back)"""
    rows = [(0, smooth, {}), *rows]; a = rows[0]
    for b in rows[1:]:
        if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b
    else: b, k = a, 1.
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; s = {n: tuple(x + (y - x) * k for x, y in zip(p[n], q[n])) for n in REST}; s["rod"] = way(p["rod"]) * (1 - k) + way(q["rod"]) * k; return s
def X(a): a = math.radians(a); return np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]])
def Y(a): a = math.radians(a); return np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
def Z(a): a = math.radians(a); return np.array([[math.cos(a), math.sin(a), 0], [-math.sin(a), math.cos(a), 0], [0, 0, 1]])
def arm(r, left): f, o, w = r; return Y(-w) @ X(f) @ Z(-o) if left else Y(w) @ X(f) @ Z(o)
def lean(rod):
    x, z = rod; l = math.hypot(x, z); a = math.radians(l); l = max(1e-6, l); k = np.array((z / l, 0, -x / l)); K = np.array([[0, -k[2], k[1]], [k[2], 0, -k[0]], [-k[1], k[0], 0]]); return np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K
def in_fist(r, want):
    """the turn in the fist (degrees, as a ModelPart takes it) that brings the staff from the way it rests to `want` of it"""
    S = np.diag((1., -1., -1.)); R = S @ arm(r, False).T @ want @ arm(REST["arm_r"], False) @ S
    return tuple(math.degrees(v) for v in (math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0])))
def hand(s, left=True): k = 1 if left else -1; return np.array((k * 5, 22, 0)) / 16 + arm(s["arm_l" if left else "arm_r"], left) @ (np.array((k, -9.1, .3)) / 16) + np.array((0, s["root"][0], 0))
def eye(s): """where the eye of the staff is"""; return hand(s, False) + lean(s["rod"]) @ np.array((0, 1.36, 0))
def foot(s): return hand(s, False) - lean(s["rod"]) @ np.array((0, 1.06, 0))
def make(g, *rows, more=None):
    """gives a pose file its pose, turns and effect; more(t, s) may add to the state. Run by itself it says where hand and staff are at the ticks asked for"""
    def state(t): s = at(t, rows); s = more(t, s) if more else s; return s
    g.update(state=state, pose=lambda t: {n: list(state(t)[n]) for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")}, turns=lambda t: (lambda s: {"weapon": in_fist(s["arm_r"], lean(s["rod"])), **{n: s[n] for n in CLOTH}})(state(t)), effect=lambda m, t: None)
    if g["__name__"] == "__main__":
        import sys; [print(a, "eye", eye(state(float(a))).round(2), "foot", foot(state(float(a))).round(2), "right", hand(state(float(a)), False).round(2), "left", hand(state(float(a))).round(2)) for a in sys.argv[1:]]
