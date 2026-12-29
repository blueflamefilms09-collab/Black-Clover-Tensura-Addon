"""What the pose files of the Cinder Sage's four newer attacks share: his resting stance (bake_fx.HOLD), moments that slide into each other, and the staff pointed where a key says (it goes on through the middle of the fist).
Poses are (limb: forward, outward, twist) keys; `staff` = the way its head looks, in the caster's frame (his right is -x)."""
import math
import numpy as np
import preview as P
REST = dict(arm_r=(46, 8, -24), arm_l=(0, 7, 0), leg_r=(0, 0, 0), leg_l=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,)); TILT = 60
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.4                    # slow to start, fast where it lands
ease = lambda x: 1 - (1 - max(0., min(1., x))) ** 3
OWN = np.array((0, math.cos(math.radians(TILT)), math.sin(math.radians(TILT))))      # the way the point looks in the hanging arm's own frame
def rest_dir(arm): return P.turn(arm) @ OWN
def model(R):
    """a turn in the caster's frame as xRot, yRot, zRot of a ModelPart, degrees"""
    S = np.diag((1., -1., -1.)); R = S @ R @ S; return tuple(math.degrees(x) for x in (math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0])))
def between(u, v):
    """the shortest turn from one way to another"""
    c = np.cross(u, v); K = np.array(((0, -c[2], c[1]), (c[2], 0, -c[0]), (-c[1], c[0], 0))); return np.eye(3) + K + K @ K / max(1e-6, 1 + u @ v)
def move(ticks, *rows, spin=None):
    """rows of (tick, how it gets there, what differs from the resting stance) -> pose, turns; the last row leads back to rest"""
    R = [(0, smooth, {}), *rows, (ticks, smooth, {})]
    def at(t):
        a = R[0]
        for b in R[1:]:
            if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
            a = b
        else: b, k = a, 1.
        p, q = {**REST, **a[2]}, {**REST, **b[2]}; r = {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
        d = [np.array(z["staff"], float) if "staff" in z else rest_dir(z["arm_r"]) for z in (p, q)]; d = [x / np.linalg.norm(x) for x in d]; d = d[0] * (1 - k) + d[1] * k; return r, d / np.linalg.norm(d)
    def turns(t):
        r, d = at(t); s = spin(t) if spin else None; return {"weapon": s if s else model(between(OWN, P.turn(r["arm_r"]).T @ d))}
    return (lambda t: at(t)[0]), turns
def hand(r, left=True, out=0.):
    """where a fist is (blocks, the caster's frame), `out` blocks further along the arm; for the numbers in CinderMoves"""
    a, b, c = r["arm_l" if left else "arm_r"]; d = P.turn((a, b, c)) @ np.array((-1 / 16, -(9.5 / 16 + out), 0)); k = -1 if left else 1; return (.9375 * (k * (-5 / 16) + k * d[0]), .9375 * (22 / 16 + d[1]), .9375 * d[2])
