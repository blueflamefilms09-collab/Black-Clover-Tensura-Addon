"""How the Dawnbreaker moves in his attacks. move(ticks, keys...) gives pose and turns for bake_fx.py; a key = (tick, ease, dict of limbs [forward, outward, twist], `aim` = the way the Sunbrand points in the world (x = his left, y up, z the foe),
`both` = the left hand holds the end of the grip too). In his look the sword sits firm in the fist, at 100 degrees to the arm, so `aim` turns the whole arm: arm_r then only says where the arm should be as near as it can.
The first and last tick rest as in the look. say(ticks) prints fists and point: DawnKnightMoves.java starts its magic there."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_tool"))
import preview as P
V = lambda *a: np.array(a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); clamp = lambda x: max(0., min(1., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x)); snap = lambda x: 1 - (1 - clamp(x)) ** 3; pull = lambda x: clamp(x) ** 2.4; line = clamp
REST = {"arm_r": (62, 24, 0), "arm_l": (34, 16, 0), "leg_r": (0, 0, 0), "leg_l": (0, 0, 0), "head": (0, 0, 0), "body": (0, 0, 0)}
DOWN, EDGE, BLADE = V(0, -1, 0), V(0, math.sin(math.radians(10)), math.cos(math.radians(10))), 1.6      # of a hanging arm: its own way and the blade's; the point is 1.6 blocks in front of the fist
def basis(a, b): b = unit(b); x = unit(a - b * (a @ b)); return np.stack([b, x, np.cross(b, x)], 1)
def seat(aim, hint):
    """the turn of the arm that points the blade at `aim` and leaves the arm as near as it can to the hint"""
    d, h = unit(V(*aim)), P.turn(hint) @ DOWN; h = h if np.linalg.norm(h - d * (h @ d)) > .05 else h + V(-.3, -.2, .3); return basis(h, d) @ basis(DOWN, EDGE).T
def angles(r): return [math.degrees(v) for v in (math.asin(max(-1., min(1., r[1, 2]))), math.atan2(-r[1, 0], r[1, 1]), math.atan2(r[0, 2], r[2, 2]))]
def slide(A, B, k):
    r = A.T @ B; a = math.acos(max(-1, min(1, (np.trace(r) - 1) / 2)))
    if a < 1e-6 or k <= 0: return A
    w = V(r[2, 1] - r[1, 2], r[0, 2] - r[2, 0], r[1, 0] - r[0, 1]) / max(1e-9, 2 * math.sin(a)); K = np.array([[0, -w[2], w[1]], [w[2], 0, -w[0]], [-w[1], w[0], 0]]); a *= k; return A @ (np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K)
def fist(R, side): f = R @ V(0, -.55, .02); return V(side * .3125 + f[0], 1.375 + f[1], f[2])
left = lambda a: P.turn((a[0], -a[1], -a[2]))
def meet(point, guess):
    """the turn of the left arm whose fist comes nearest to a point (it cannot grow longer)"""
    best = V(*guess); err = lambda a: np.linalg.norm(fist(left(a), 1) - point) + .0004 * abs(a[1]) + .0002 * np.abs(a - V(*guess)).sum()
    for step in (40, 20, 10, 5, 2, 1, .5):
        for _ in range(12):
            c = [best + V(i, j, 0) * step for i in (-1, 0, 1) for j in (-1, 0, 1)]; n = min(c, key=err)
            if err(n) >= err(best) - 1e-6: break
            best = n
    return best
def move(ticks, *keys, lift=None, extra=None):
    """lift(t) = blocks off the ground, extra(t) = turns of named groups (degrees): wing, cape, sash, halo"""
    K = [(0, line, {}), *keys]; K = K if K[-1][0] >= ticks else [*K, (ticks, smooth, {})]; full, rows = [], []
    for t, e, d in K:
        lim = {l: V(*d.get(l, REST[l])) for l in REST}; full.append((t, e, lim, seat(d["aim"], lim["arm_r"]) if "aim" in d else P.turn(lim["arm_r"]), 1. if d.get("both") else 0.))
    for t in range(ticks + 1):
        i = max(j for j in range(len(full)) if full[j][0] <= t); a = full[i]; b = full[min(i + 1, len(full) - 1)]; k = b[1]((t - a[0]) / max(1, b[0] - a[0])) if b is not a else 0
        p = {l: a[2][l] + (b[2][l] - a[2][l]) * k for l in REST}; R = slide(a[3], b[3], k); d = R @ EDGE; two = a[4] + (b[4] - a[4]) * smooth(k); p["arm_r"] = angles(R)
        if two > 0: p["arm_l"] = p["arm_l"] + (meet(fist(R, -1) - d * .22, p["arm_l"]) - p["arm_l"]) * two
        rows.append((p, dict(extra(t)) if extra else {}, R))
    at = lambda t: rows[max(0, min(ticks, int(t)))]
    def pose(t): p = {l: tuple(map(float, v)) for l, v in at(t)[0].items()}; return {**p, "root": (float(lift(t)),)} if lift else p
    def say(*ts):
        for t in ts: p, _, R = at(t); f = fist(R, -1); h = V(0, lift(t) if lift else 0, 0); print(t, "fist", (f + h).round(2).tolist(), "point", (f + R @ EDGE * BLADE + h).round(2).tolist(), "left", (fist(left(p["arm_l"]), 1) + h).round(2).tolist())
    pose.say = say
    return pose, lambda t: {k: tuple(map(float, v)) for k, v in at(t)[1].items()}
def sway(t, a, b, x, wave=0., speed=.5, soft=5):
    """the cloth answers: up and back between a and b by x degrees, with a flutter"""
    k = smooth((t - a) / soft) * (1 - smooth((t - b) / soft)); return (x * k + wave * k * math.sin(t * speed), 0, wave * .5 * k * math.sin(t * speed * .7))
def wings(t, *k):
    """the wings from key to key (tick, degrees)"""
    for a, b in zip(k, k[1:]):
        if t <= b[0]: return a[1] + (b[1] - a[1]) * smooth((t - a[0]) / max(1e-6, b[0] - a[0]))
    return k[-1][1]
