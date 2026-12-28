"""How the Dragonbane Templar moves in his attacks. move(ticks, keys...) gives pose and turns for bake_fx.py; a key = (tick, ease, dict of limbs [forward, outward, twist], `aim` = the way Wyrmspine points in the world (x = his left, y up, z the foe),
`up` = where the edge looks, `both` = the left hand holds the end of the grip too). The sword turns round the middle of the fist whatever the arm does, so it never leaves the hand; the first and last tick rest as in the look. say(ticks) prints fists and point: TemplarMoves.java starts its magic there."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_tool"))
import preview as P
V = lambda *a: np.array(a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); S = np.diag((1., -1., -1.)); clamp = lambda x: max(0., min(1., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x)); snap = lambda x: 1 - (1 - clamp(x)) ** 3; pull = lambda x: clamp(x) ** 2.4; line = clamp
REST = {"arm_r": (38, 14, -45), "arm_l": (-4, 10, 0), "leg_r": (0, 0, 0), "leg_l": (0, 0, 0), "head": (0, 0, 0), "body": (0, 0, 0)}
AXIS, GRIP = V(0, 0, -1), V(0, .55, -.02)                      # in the space of the arm (y down, front -z), blocks: the blade and the middle of the fist (measured in the baked look; the point is 2.26 in front of the fist, the pommel .34 behind it)
arm = lambda a: S @ P.turn(a) @ S
def frame(d, up): x = unit(V(*d)); y = V(*up); y = y - x * (x @ y); y = unit(y if np.linalg.norm(y) > .05 else V(0, 0, 1) - x * x[2]); return np.stack([x, y, np.cross(x, y)], 1)
SEAT = frame(S @ arm(REST["arm_r"]) @ AXIS, (0, 1, 0)); LOCAL = arm(REST["arm_r"]).T @ S @ SEAT
def slide(A, B, k):
    r = A.T @ B; a = math.acos(max(-1, min(1, (np.trace(r) - 1) / 2)))
    if a < 1e-6 or k <= 0: return A
    w = V(r[2, 1] - r[1, 2], r[0, 2] - r[2, 0], r[1, 0] - r[0, 1]) / max(1e-9, 2 * math.sin(a)); K = np.array([[0, -w[2], w[1]], [w[2], 0, -w[0]], [-w[1], w[0], 0]]); a *= k; return A @ (np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K)
def euler(r): return [math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), math.asin(max(-1., min(1., -r[2, 0]))), math.atan2(r[1, 0], r[0, 0]))]
def fist(a, side): f = arm(a if side < 0 else (a[0], -a[1], -a[2])) @ GRIP; return V(side * .3125 + f[0], 1.375 - f[1], -f[2])
def meet(point, side, guess):
    """the turn of an arm whose fist comes nearest to a point (it cannot grow longer)"""
    best = V(*guess); err = lambda a: np.linalg.norm(fist(a, side) - point) + .0004 * abs(a[1]) + .0002 * np.abs(a - V(*guess)).sum()
    for step in (40, 20, 10, 5, 2, 1, .5):
        for _ in range(12):
            c = [best + V(i, j, 0) * step for i in (-1, 0, 1) for j in (-1, 0, 1)]; n = min(c, key=err)
            if err(n) >= err(best) - 1e-6: break
            best = n
    return best
def move(ticks, *keys, lift=None, extra=None):
    """lift(t) = blocks off the ground, extra(t) = more turns of named groups (degrees)"""
    K = [(0, line, {}), *keys]; K = K if K[-1][0] >= ticks else [*K, (ticks, smooth, {})]; full, rows = [], []
    for t, e, d in K:
        lim = {l: V(*d.get(l, REST[l])) for l in REST}; W = frame(d["aim"], d.get("up", (0, 1, 0))) if "aim" in d else SEAT
        full.append((t, e, lim, W, 1. if d.get("both") else 0.))
    for t in range(ticks + 1):
        i = max(j for j in range(len(full)) if full[j][0] <= t); a = full[i]; b = full[min(i + 1, len(full) - 1)]; k = b[1]((t - a[0]) / max(1, b[0] - a[0])) if b is not a else 0
        p = {l: a[2][l] + (b[2][l] - a[2][l]) * k for l in REST}; W = slide(a[3], b[3], k); two = a[4] + (b[4] - a[4]) * smooth(k)
        if two > 0: p["arm_l"] = p["arm_l"] + (meet(fist(p["arm_r"], -1) - W[:, 0] * .20, 1, p["arm_l"]) - p["arm_l"]) * two
        G = arm(p["arm_r"]).T @ S @ W @ LOCAL.T; w = {"weapon": euler(G)}; w.update(extra(t) if extra else {}); rows.append((p, w, W))
    at = lambda t: rows[max(0, min(ticks, int(t)))]
    def pose(t): p = {l: tuple(map(float, v)) for l, v in at(t)[0].items()}; return {**p, "root": (float(lift(t)),)} if lift else p
    def say(*ts):
        for t in ts: p, _, W = at(t); f = fist(p["arm_r"], -1); h = lift(t) if lift else 0; print(t, "fist", (f + V(0, h, 0)).round(2).tolist(), "point", (f + W[:, 0] * 2.26 + V(0, h, 0)).round(2).tolist(), "left", (fist(p["arm_l"], 1) + V(0, h, 0)).round(2).tolist())
    pose.say = say
    return pose, lambda t: {k: tuple(map(float, v)) for k, v in at(t)[1].items()}
def sway(t, a, b, x, wave=0., speed=.5, soft=5):
    """the cloth answers: up and back between a and b by x degrees, with a flutter"""
    k = smooth((t - a) / soft) * (1 - smooth((t - b) / soft)); return (x * k + wave * k * math.sin(t * speed), 0, wave * .5 * k * math.sin(t * speed * .7))
