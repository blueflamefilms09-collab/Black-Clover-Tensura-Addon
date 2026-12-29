"""How the Aurora Maid moves in her attacks: neat, light, from the wrist, every gesture ends in a small bow. move(ticks, keys...) gives pose for bake_fx.py; a key = (tick, ease, dict of limbs [forward, outward, twist]). Her look keeps lantern and tray level by itself. hand(p, left) says where a hand is in the world."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_tool"))
import preview as P
V = lambda *a: np.array(a, float); S = np.diag((1., -1., -1.)); clamp = lambda x: max(0., min(1., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x)); snap = lambda x: 1 - (1 - clamp(x)) ** 3; pull = lambda x: clamp(x) ** 2.2; line = clamp
REST = {"arm_r": (34, 38, 0), "arm_l": (88, 52, 0), "leg_r": (2, 1, 0), "leg_l": (-3, 1, 0), "head": (0, 0, 0), "body": (0, 0, 0)}
def span(t, a, b, c, d): return smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))
def hand(p, left=False):
    a = p["arm_l" if left else "arm_r"]; s = 1 if left else -1; a = (a[0], -a[1], -a[2]) if left else a; f = S @ P.turn(a) @ S @ V(0, .56, -.02); return V(s * .3125 + f[0], 1.344 - f[1], -f[2])
def move(ticks, *keys, lift=None):
    K = [(0, line, {}), *keys]; K = K if K[-1][0] >= ticks else [*K, (ticks, smooth, {})]; rows = []; full = [(t, e, {l: V(*d.get(l, REST[l])) for l in REST}) for t, e, d in K]
    for t in range(ticks + 1):
        i = max(j for j in range(len(full)) if full[j][0] <= t); a = full[i]; b = full[min(i + 1, len(full) - 1)]; k = b[1]((t - a[0]) / max(1, b[0] - a[0])) if b is not a else 0; rows.append({l: a[2][l] + (b[2][l] - a[2][l]) * k for l in REST})
    at = lambda t: rows[max(0, min(ticks, int(t)))]
    def pose(t): p = {l: tuple(map(float, v)) for l, v in at(t).items()}; return {**p, "root": (float(lift(t)),)} if lift else p
    pose.say = lambda *ts: [print(t, "right", hand(at(t)).round(2).tolist(), "left", hand(at(t), True).round(2).tolist()) for t in ts]
    return pose
