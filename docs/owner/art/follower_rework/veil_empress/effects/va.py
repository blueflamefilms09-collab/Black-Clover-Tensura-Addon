"""How the Veil-Dancer Empress moves in her first nine newer attacks (section veila): the shots come from _archers/archer.py, so the bow, both hands and the line of the arrow meet; here the bow stands upright (it leans over only LEAN degrees).
act(name, keys, shots, ticks, more) gives pose and turns for bake_fx.py; more(t) = turns of her hair, veils, sleeves on top.
  python3 -B va.py <move> [first tick] [last tick]     prints where nock, fist and free hand are (blocks), as the tables in VeilAMoves"""
import math, os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
import archer as A
from archer import V, frame, np, rot
LEAN = 8; FREE = A.FREE; R = ("rest",); PIECES = ("hair", "locks", "veil", "sleeve", "skirt", "train", "bow", "pearls", "belt", "jewel")
smooth = A.smooth; span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))
class Empress(A.Archer):
    def __init__(self): super().__init__("veil_empress"); self.cant = LEAN
    def hand_(self, left=(62, 20, 0), head=(0, 0, 0), legs=None, turn=0., right=None):
        """the bow rests at her side, the other hand does something; right = the bow arm goes along (the bow stays in the fist as it rests)"""
        arm = self.rest["arm_r"] if right is None else V(*right)
        return dict(bow=arm, W=self.idle if right is None else A.slide(self.idle, frame((0, .12, 1), (.05, 1, -.12)), min(1, abs(right[0]) / 40)), turn=turn, left=V(*left), legs=np.stack([self.rest["leg_r"], self.rest["leg_l"]]) if legs is None else V(*legs), head=V(*head))
    def twirl_(self, turn=0., legs=((8, 3, 0), (-10, 3, 0)), head=(-6, 0, 0), out=78):
        """both arms wide while she turns; the bow lies along the forearm, out of the way of the silk"""
        return dict(bow=V(10, out, 0), W=frame((-.55, .25, .80), (.35, .92, .10)), turn=turn, left=V(12, out, 0), legs=V(*legs), head=V(*head))
Q = Empress()
def act(name, keys, shots, ticks, more=lambda t: {}, lift=None):
    A.MOVES[name] = (keys, shots, None); rows = A.played(Q.move(name), ticks); at = lambda t: rows[max(0, min(ticks, int(t)))]
    return (lambda t: {**at(t)[0], **({"root": (lift(t),)} if lift else {})}), (lambda t: {**at(t)[1], **{p: (0., 0., 0.) for p in PIECES}, **more(t)})
def places(name, t):
    keys = A.MOVES[name][0]
    for a, b in zip(keys, keys[1:]):
        if t <= b[0]: break
    k = max(0, min(1, (t - a[0]) / (b[0] - a[0]))); u = smooth(k); l, turns = A.MOVES[name] and Q.move(name)(t); yaw = rot(1, turns["root"][1]); r, f = l["arm_l"], l["arm_r"]
    left = yaw @ (Q.L + A.P.turn([r[0], -r[1], -r[2]]) @ V(0, -Q.arm - .8, 0)) / 16; fist = yaw @ Q.fist(V(*f)) / 16; up = math.radians(A.mix(a[1][2], b[1][2], u)) if a[1][0] == b[1][0] == "aim" else 0; f = turns["draw"][0]
    return fist - V(0, math.sin(up), math.cos(up)) * A.mix(A.STRING, A.FULL, f) * Q.k / 16, fist, left
if __name__ == "__main__":
    e = __import__(sys.argv[1]); sys.modules["__main__"].Q = sys.modules["va"].Q if "va" in sys.modules else Q; M = sys.modules.get("va", sys.modules["__main__"])
    lo, hi = [int(x) for x in (*sys.argv[2:4], 0, e.DURATION)[:2]] if len(sys.argv) > 3 else (0, e.DURATION); rows = [M.places(sys.argv[1], float(t)) for t in range(lo, hi + 1)]
    for n, i in (("nock", 0), ("fist", 1), ("left", 2)): print(n, "{" + ", ".join(", ".join(f"{x:.3f}f" for x in r[i]) for r in rows) + "}")
