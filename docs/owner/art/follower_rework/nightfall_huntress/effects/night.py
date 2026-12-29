"""How the Nightfall Huntress moves while the magic flows: every shot comes from _archers/archer.py, so the bow, both hands and the line of the arrow meet. act(name, keys, shots, ticks, more) gives pose and turns for bake_fx.py; more(t) = turns of cape, ears, eclipse ... on top.
Her bow is drawn very far. Solved for each draw by itself the arms jump to another way of standing half way (bow arm folded behind her); here each draw starts from the one a little shorter, so the bow arm stays in front and the fist centred on the grip."""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
import math
import archer as A
from archer import V, frame, np, mix, rot, near, lead, slide, clamp
FREE = A.FREE; R = ("rest",); PIECES = ("cape", "hair", "locks", "ear", "mantle", "sleeve", "skirt", "charm", "eclipse")
smooth = A.smooth; span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))
MOST = .62                                                     # how far of the full draw her arms can reach with the bow arm out
class Huntress(A.Archer):
    def aim(self, f, up=0., cant=None, turn=None):
        key = (round(f, 4), round(up, 3))
        if key in self.cache: return self.cache[key]
        e = math.radians(up); d, over = V(0, math.sin(e), math.cos(e)), V(0, math.cos(e), -math.sin(e)); mid = V(0, self.R[1], 0); want = 52 + 40 * f; f_ = f * MOST
        def see(q): a = V(q[0], q[1], 0); B = rot(1, q[2]); g = B @ self.fist(a); nock = g - d * mix(A.STRING, A.FULL, f_) * self.k; h = B.T @ nock - self.L; return a, B, g, nock, h
        def miss(q): a, B, g, nock, h = see(q); return V((np.linalg.norm(h) - self.arm - .5) / .06, (q[2] - want) / 9, (g[0] - 6.6) / 2.2, ((g - mid) @ over - self.above) / .35)
        if f > 0: n = self.aim(max(0., round(f - .05, 3)), up); q = V(n["arm_r"][0], n["arm_r"][1], n["turn"])
        elif up: n = self.aim(0., up - 5 if up > 5 else 0. if up > 0 else min(0., up + 5)); q = V(n["arm_r"][0] + (5 if up > 0 else -5), n["arm_r"][1], n["turn"])
        else: q = V(100, -5, want)
        for _ in range(60): m = miss(q); J = np.stack([(miss(q + h) - m) / .01 for h in np.eye(3) * .01], 1); q = q - np.clip(np.linalg.solve(J.T @ J + 1e-3 * np.eye(3), J.T @ m), -6, 6)
        a, B, g, nock, h = see(q); W = frame(d, over); r = self.cache[key] = dict(arm_r=a, arm_l=lead(h, 1), turn=q[2], fist=g, nock=nock, reach=np.linalg.norm(h), W=B.T @ W, up=up); return r
    def show(self, q, f=0., arrow=0., kick=0., hum=0.): return super().show(q, f * MOST, arrow, kick, hum)
    def palm_(self, left=(74, 12, 0), head=(0, 0, 0), legs=None, turn=0.):
        """the bow stands at the side as when they rest, the other hand does something"""
        return dict(bow=self.rest["arm_r"] + V(2, 0, -2), W=self.idle, turn=turn, left=V(*left), legs=np.stack([self.rest["leg_r"], self.rest["leg_l"]]) if legs is None else V(*legs), head=V(*head))
    def both_(self, right=(120, 20, 0), left=(120, 20, 0), head=(0, 0, 0), legs=((0, 4, 0), (0, 4, 0)), turn=0.):
        """both arms do something, the bow stays upright in the fist"""
        return dict(bow=V(*right), W=self.idle, turn=turn, left=V(*left), legs=V(*legs), head=V(*head))
Q = Huntress("nightfall_huntress")
def act(name, keys, shots, ticks, more=lambda t: {}):
    A.MOVES[name] = (keys, shots, None); rows = A.played(Q.move(name), ticks); at = lambda t: rows[max(0, min(ticks, int(t)))]
    return (lambda t: at(t)[0]), (lambda t: {**at(t)[1], **{p: (0., 0., 0.) for p in PIECES}, **more(t)})
if __name__ == "__main__":
    for up in (0, 20, 40, 60, 72, -10):
        for f in (0, .25, .5, .75, 1): a = Q.aim(f, up); print(up, f, "fist", np.round(a["fist"] / 16, 3), "nock", np.round(a["nock"] / 16, 3), "turn", round(a["turn"], 1), "L", np.round(a["arm_l"][:2]), "R", np.round(a["arm_r"][:2]), "reach", round(a["reach"], 2))
