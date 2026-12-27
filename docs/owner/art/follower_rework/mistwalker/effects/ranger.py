"""How the Mistwalker stands in the seven moves: the crossbow at the shoulder with both hands on it (the solver of _archers/throwers.py), or in the right hand alone while the left one does something. Bakes nothing by itself."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
import archer as A, throwers as T
from throwers import V, P, R, L, ARM, UP, unit, clamp, smooth, mix, rot, lead, level
FORE = (-8., 27., 0.)                                                        # where the left hand holds the stock (mesh units)
KNEEL = V((-66, 6, 0), (58, 8, 0)); STAND = V((-9, 7, -14), (11, 7, 14))
class Ranger(T.Crossbow):
    def aim(self, pitch=0., d=(.27, .16, 1.), nod=3., lift=0., legs=STAND, kick=0.):
        d = unit(V(*d) + UP * .10 * kick); W = level(pitch + 7 * kick); at = V(*FORE)
        def see(turn):
            B = rot(1, turn); f = B @ R + d * math.hypot(*self.hold); r = lead(B.T @ d, -1)
            for _ in range(8): r = r + lead(B.T @ (f - B @ R), -1) - lead(P.turn(r) @ self.hold, -1)
            return r, B.T @ (f + W @ (at - self.mid) * self.k) - L
        reach = math.hypot(ARM, 1); turns = np.linspace(-85, 40, 126); far = [np.linalg.norm(see(x)[1]) - reach for x in turns]; hits = [i for i in range(125) if far[i] * far[i + 1] <= 0]; turn = turns[int(np.argmin(np.abs(far)))]
        if hits:
            i = min(hits, key=lambda i: abs(turns[i] + 45)); lo, hi = turns[i], turns[i + 1]
            for _ in range(20): m = (lo + hi) / 2; lo, hi = (m, hi) if (np.linalg.norm(see(m)[1]) - reach) * far[i] > 0 else (lo, m)
            turn = lo
        r, h = see(turn); l = lead(h, 1)
        for _ in range(8): l = l + lead(h, 1) - lead(P.turn((l[0], -l[1], 0)) @ V(1, -ARM, 0), 1)
        return dict(right=r, W=rot(1, turn).T @ W, turn=turn, left=l, legs=np.array(legs, float), head=V(nod - 2 * kick, 0, -turn), lift=lift)
    def hand(self, right=(66, 20, 71), left=(54, 0, 10), legs=((0, 4, 0), (0, 4, 0)), head=(6, 0, 0), turn=0., lift=0.):
        """the crossbow lies in the right hand as at rest and goes where the arm goes"""
        return dict(right=V(*right), W=P.turn(right) @ self.seat, turn=turn, left=V(*left), legs=np.array(legs, float), head=V(*head), lift=lift)
def play(keys, n, shot=None):
    """keys: (tick, way to stand); None = at rest. shot = the tick the bolt leaves. Gives pose(t) and turns(t)"""
    q = Ranger("mistwalker"); K = [(t, q.rest_() if s is None else s(q)) for t, s in keys]
    def at(t):
        a, b = next(((a, b) for a, b in zip(K, K[1:]) if t <= b[0]), (K[-1], K[-1])); s = q.blend(a[1], b[1], smooth((t - a[0]) / max(1e-6, b[0] - a[0]))); k = A.kicked(t - shot) if shot is not None and t >= shot else 0.
        if k: s = {**s, "right": s["right"] + V(5 * k, 0, 0), "left": s["left"] + V(5 * k, 0, 0), "head": s["head"] - V(2 * k, 0, 0)}
        return s
    rows = A.played(lambda t: q.show(at(t)), n)
    if __name__ != "__main__" and os.environ.get("MUZZLE"):
        for t in map(float, os.environ["MUZZLE"].split(",")): s = at(t); B = rot(1, s["turn"]); print("tick", t, "muzzle", np.round(q.point(s, q.RAIL, 57, 0), 3), "nut", np.round(q.point(s, q.RAIL, q.NUT, 0), 3), "tips", *(np.round(q.point(s, 6, 35.5, 36 * k), 3) for k in (1, -1)), "left hand", np.round((B @ (L + P.turn((s["left"][0], -s["left"][1], -s["left"][2])) @ V(1, -ARM, 0))) / 16 + UP * s["lift"], 3))
    return (lambda t: rows[int(t)][0]), (lambda t: rows[int(t)][1])
