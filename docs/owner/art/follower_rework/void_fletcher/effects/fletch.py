"""How the Void Fletcher moves while her magic flows: every shot comes from _archers/archer.py, so the bow, both hands and the line of the arrow meet; here the bow stands upright (it leans over only LEAN degrees, just enough for the upper limb to pass her hood).
act(keys, shots, ticks, more) gives pose and turns for bake_fx.py; more(t) = turns of cloak, hair, quiver ... on top. The arrows themselves are drawn by FletcherMoves: python3 -B fletch.py prints where the nock is."""
import math, os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
import archer as A
from archer import V, frame, np, rot
LEAN = 8; FREE = A.FREE; R = ("rest",); PIECES = ("cloak", "hair", "locks", "peak", "drape", "skirt", "chain", "quiver")
smooth = A.smooth; span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))
class Fletcher(A.Archer):
    def __init__(self): super().__init__("void_fletcher"); self.cant = LEAN
    def hand_(self, left=(62, 20, 0), head=(0, 0, 0), legs=None, turn=0., lift=0.):
        """the bow rests at her side (or is lifted a little), the other hand does something"""
        return dict(bow=self.rest["arm_r"] + V(lift, 0, 0), W=self.idle if not lift else A.slide(self.idle, frame((0, .1, 1), (0, 1, -.1)), min(1, lift / 40)), turn=turn, left=V(*left), legs=np.stack([self.rest["leg_r"], self.rest["leg_l"]]) if legs is None else V(*legs), head=V(*head))
Q = Fletcher()
def act(name, keys, shots, ticks, more=lambda t: {}):
    A.MOVES[name] = (keys, shots, None); rows = A.played(Q.move(name), ticks); at = lambda t: rows[max(0, min(ticks, int(t)))]
    return (lambda t: at(t)[0]), (lambda t: {**at(t)[1], **{p: (0., 0., 0.) for p in PIECES}, **more(t)})
if __name__ == "__main__":
    for up in (0, 14, 22, 30, 50):
        for f in (0, .5, 1): a = Q.aim(f, up); print(up, f, "fist", np.round(a["fist"] / 16, 3), "nock", np.round(a["nock"] / 16, 3), "turn", round(a["turn"], 1), "R", np.round(a["arm_r"][:2]), "L", np.round(a["arm_l"][:2]), "reach", round(a["reach"], 2))
    name = sys.argv[1] if len(sys.argv) > 1 else None               # python3 -B fletch.py <move>: where the string hand is, tick by tick (blocks)
    if name:
        e = __import__(name); P = A.P
        for t in range(e.DURATION + 1): r = e.pose(t)["arm_l"]; h = rot(1, e.turns(t)["root"][1]) @ (Q.L + P.turn([r[0], -r[1], -r[2]]) @ V(0, -Q.arm - .8, 0)) / 16; print(t, *(f"{x:.2f}f," for x in h))
