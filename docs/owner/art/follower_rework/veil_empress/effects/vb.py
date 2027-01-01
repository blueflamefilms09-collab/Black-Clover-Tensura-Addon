"""How the Veil-Dancer Empress moves in her nine attacks of section veilb. Every shot comes from _archers/archer.py, so the bow, both hands and the line of the arrow meet; here the bow stands upright (LEAN degrees over, just enough to pass her crown).
act(name, keys, shots, ticks, more) gives pose and turns for bake_fx.py; more(t) = turns of veil, hair, sleeves ... on top. python3 -B vb.py <move> prints where her string hand is, tick by tick."""
import math, os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
import archer as A
from archer import V, frame, np, rot
LEAN = 8; FREE = A.FREE; R = ("rest",); PIECES = ("veil", "hair", "locks", "pearls", "sleeve", "skirt", "train", "jewel", "belt")
smooth = A.smooth; span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))
class Empress(A.Archer):
    def __init__(self): super().__init__("veil_empress"); self.cant = LEAN
    def hand_(self, left=(62, 20, 0), head=(0, 0, 0), legs=None, turn=0., bow=None, out=0.):
        """the bow rests at her side (or her arm goes to `bow`, the bow upright in the fist), the other hand does something"""
        r = self.rest["arm_r"] if bow is None else V(*bow); return dict(bow=r, W=self.idle if bow is None else frame((0, .05, 1), (-.10 - out, 1, -.05)), turn=turn, left=V(*left), legs=np.stack([self.rest["leg_r"], self.rest["leg_l"]]) if legs is None else V(*legs), head=V(*head))
Q = Empress()
def act(name, keys, shots, ticks, more=lambda t: {}):
    A.MOVES[name] = (keys, shots, None); rows = A.played(Q.move(name), ticks); at = lambda t: rows[max(0, min(ticks, int(t)))]
    return (lambda t: at(t)[0]), (lambda t: {**at(t)[1], **{p: (0., 0., 0.) for p in PIECES}, **more(t)})
def palm(limbs, turns, side=1):
    """where a hand is, in blocks"""
    r = limbs["arm_l" if side > 0 else "arm_r"]; o = Q.L if side > 0 else Q.R; return rot(1, turns["root"][1]) @ (o + A.P.turn([r[0], -side * r[1], -side * r[2]] if side > 0 else r) @ V(0, -Q.arm - .8, 0)) / 16
if __name__ == "__main__":
    if len(sys.argv) < 2:
        for up in (0, 20, 40, 60, 80):
            for f in (0, .5, 1): a = Q.aim(f, up); print(up, f, "fist", np.round(a["fist"] / 16, 3), "nock", np.round(a["nock"] / 16, 3), "turn", round(a["turn"], 1), "R", np.round(a["arm_r"][:2]), "L", np.round(a["arm_l"][:2]), "reach", round(a["reach"], 2))
    else:
        e = __import__(sys.argv[1])
        for t in range(0, e.DURATION + 1): print(t, "left", *(f"{x:.2f}f," for x in palm(e.pose(t), e.turns(t))), " right", *(f"{x:.2f}f," for x in palm(e.pose(t), e.turns(t), -1)))
