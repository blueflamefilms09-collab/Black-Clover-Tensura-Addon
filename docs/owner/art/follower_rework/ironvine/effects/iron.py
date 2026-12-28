"""The body of the Ironvine Duelist in a move, written as key poses in the world and turned into limb angles: the point of the sword goes exactly where the key says.
A key: (tick, {yaw: the body's turn (its right shoulder forward), lift, ar / al / lr / ll: a limb (forward, outward) in the world, blade: where the sword points (x, y, z), head: (down, turn), spin: the whole of it turned on the spot}). What a key leaves out is at rest."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "_tool"))
import preview as P
S = np.diag((1., -1., -1.)); GRIP = np.array((-.030, -.5187, .0125)); D0 = np.array((0., math.cos(math.radians(98)), math.sin(math.radians(98)))); REST = {"arm_r": (34, -14, -10), "arm_l": (-8, 12, 20)}
Y = lambda deg: (lambda a: np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]]))(math.radians(deg))
unit = lambda v: np.asarray(v, float) / np.linalg.norm(v)
D_REST = P.turn(REST["arm_r"]) @ D0
def between(a, b):
    """the shortest turn from one direction to another"""
    a, b = unit(a), unit(b); v = np.cross(a, b); c = a @ b
    if c < -.9999: v = unit(np.cross(a, (1, 0, 0))); return 2 * np.outer(v, v) - np.eye(3)
    K = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + K + K @ K / (1 + c)
def angles(M):
    """a turn as [forward, outward, twist] of preview.turn"""
    a = math.asin(max(-1, min(1, M[1, 2]))); return [math.degrees(x) for x in (a, math.atan2(-M[1, 0], M[1, 1]), math.atan2(M[0, 2], M[2, 2]))]
ZERO = {"yaw": 0., "lift": 0., "spin": 0., "ar": REST["arm_r"], "al": REST["arm_l"], "lr": (0, 0, 0), "ll": (0, 0, 0), "blade": tuple(D_REST), "head": (0, 0)}
def slide(keys, t, name):
    v = [(k, np.array((tuple(p.get(name, ZERO[name])) + (0, 0, 0))[:3], float) if name not in ("yaw", "lift", "spin") else float(p.get(name, 0))) for k, p in keys]
    if t <= v[0][0]: return v[0][1]
    for (a, p), (b, q) in zip(v, v[1:]):
        if t <= b: x = (t - a) / (b - a); x = x * x * (3 - 2 * x); return p + (q - p) * x
    return v[-1][1]
def limbs(keys, t):
    g = {n: slide(keys, t, n) for n in ZERO}; y = g["yaw"]; back = Y(-y); out = {}
    for n, k, side in (("arm_r", "ar", 1), ("arm_l", "al", -1), ("leg_r", "lr", 1), ("leg_l", "ll", -1)):
        f, o, c = g[k]; share = back if n.startswith("arm") else Y(-y)
        M = share @ P.turn((f, side * o, side * c)); a = angles(M); out[n] = [a[0], side * a[1], side * a[2]]
        if n == "arm_r": T = M
    d = unit(back @ g["blade"]); W = between(D0, T.T @ d); E = S @ W @ S
    w = (math.atan2(E[2, 1], E[2, 2]), math.asin(max(-1, min(1, -E[2, 0]))), math.atan2(E[1, 0], E[0, 0]))
    out["head"] = angles(Y(g["head"][1] - y) @ P.turn((-g["head"][0], 0, 0))) ; out["root"] = (g["lift"], 0, 0)
    fist = Y(y) @ (np.array((-5 / 16, 1.344, 0)) + T @ GRIP) + (0, g["lift"], 0); return out, {"weapon": tuple(math.degrees(x) for x in w), "root": (0, y + g["spin"], 0)}, Y(g["spin"]) @ fist, Y(g["spin"]) @ (fist + Y(y) @ d * 1.80)
def use(ns, keys):
    ns["pose"] = lambda t: limbs(keys, t)[0]; ns["turns"] = lambda t: limbs(keys, t)[1]; ns.setdefault("effect", lambda m, t: None)
    if ns["__name__"] == "__main__":
        for t in range(int(keys[0][0]), int(keys[-1][0]) + 1): _, _, f, p = limbs(keys, t); print(t, "fist", f.round(2), "point", p.round(2))
