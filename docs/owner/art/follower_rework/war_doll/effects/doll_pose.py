"""How the War-Doll Seraph moves in her attacks (like celestial_lancer/effects/lancer_pose.py, with her own resting arm and halberd). move(ticks, keys...) gives pose and turns for bake_fx.py; a key = (tick, ease, dict of limbs [forward, outward, twist],
`aim` = the way the halberd's point looks in the world (x = her left, y up, z the foe), `face` = the way its flat side looks). The halberd turns round the middle of the fist, whatever the arm does, so it never leaves the hand. She is a machine: `click` moves fast and stops dead."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_tool"))
import preview as P
V = lambda *a: np.array(a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); S = np.diag((1., -1., -1.)); clamp = lambda x: max(0., min(1., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x)); snap = lambda x: 1 - (1 - clamp(x)) ** 3; pull = lambda x: clamp(x) ** 2.2; line = clamp; click = lambda x: 1 - (1 - clamp(x * 1.8)) ** 3
REST = {"arm_r": (52, 0, -52), "arm_l": (-4, 5, 0), "leg_r": (4, 1.5, 0), "leg_l": (-4, 1.5, 0), "head": (0, 0, 0), "body": (0, 0, 0)}
GRIP = V(0, .51875, -.02)      # in the space of the arm (y down, front -z), blocks: the middle of the fist
arm = lambda a: S @ P.turn(a) @ S      # the arm's turn in the model's space
def frame(d, up): x = unit(V(*d)); y = V(*up); y = y - x * (x @ y); y = unit(y if np.linalg.norm(y) > .05 else V(0, 1, 0) - x * x[1]); return np.stack([x, y, np.cross(x, y)], 1)
SEAT = frame((-.0694, .9910, .1145), (0, 0, 1))      # the halberd at rest: upright, its flat side to the foe
LOCAL = arm(REST["arm_r"]).T @ S @ SEAT      # how it lies in the fist at rest
def slide(A, B, k):
    r = A.T @ B; a = math.acos(max(-1, min(1, (np.trace(r) - 1) / 2)))
    if a < 1e-6 or k <= 0: return A
    w = V(r[2, 1] - r[1, 2], r[0, 2] - r[2, 0], r[1, 0] - r[0, 1]) / max(1e-9, 2 * math.sin(a)); K = np.array([[0, -w[2], w[1]], [w[2], 0, -w[0]], [-w[1], w[0], 0]]); a *= k; return A @ (np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K)
def euler(r): return [math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), math.asin(max(-1., min(1., -r[2, 0]))), math.atan2(r[1, 0], r[0, 0]))]
def hand(p, W=None):
    """fist, point and direction of the halberd in the world for a pose"""
    q = arm(p["arm_r"]); f = q @ GRIP; f = V(-.3125 + f[0], 1.344 - f[1], -f[2]); d = W[:, 0] if W is not None else SEAT[:, 0]; return f, f + d * .95, d
def left(p): a = p["arm_l"]; f = arm((a[0], -a[1], -a[2])) @ GRIP; return V(.3125 + f[0], 1.344 - f[1], -f[2])
def move(ticks, *keys, lift=None, extra=None):
    """lift(t) = blocks off the ground, extra(t) = turns of the named groups (wings, halo, tail, tabard)"""
    K = [(0, line, {}), *keys]; K = K if K[-1][0] >= ticks else [*K, (ticks, smooth, {})]; rows = []; full = []
    for t, e, d in K: full.append((t, e, {l: V(*d.get(l, REST[l])) for l in REST}, frame(d["aim"], d.get("face", (0, 0, 1))) if "aim" in d else SEAT))
    for t in range(ticks + 1):
        i = max(j for j in range(len(full)) if full[j][0] <= t); a = full[i]; b = full[min(i + 1, len(full) - 1)]; k = b[1]((t - a[0]) / max(1, b[0] - a[0])) if b is not a else 0
        p = {l: a[2][l] + (b[2][l] - a[2][l]) * k for l in REST}; W = slide(a[3], b[3], k); G = arm(p["arm_r"]).T @ S @ W @ LOCAL.T; w = {"weapon": euler(G)}; w.update(extra(t) if extra else {}); rows.append((p, w, W))
    at = lambda t: rows[max(0, min(ticks, int(t)))]
    def pose(t): p = {l: tuple(map(float, v)) for l, v in at(t)[0].items()}; return {**p, "root": (float(lift(t)),)} if lift else p
    pose.say = lambda *ts: [print(t, *(x.round(2).tolist() for x in hand(at(t)[0], at(t)[2])), 'left', left(at(t)[0]).round(2).tolist()) for t in ts]
    return pose, lambda t: {k: tuple(map(float, v)) for k, v in at(t)[1].items()}
def span(t, a, b, c, d): return smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))
