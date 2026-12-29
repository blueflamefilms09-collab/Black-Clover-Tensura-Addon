"""How Ravenshot moves while the magic flows: every shot comes from _archers/archer.py, so the bow, both hands and the line of the arrow meet. act(name, keys, shots, ticks, more) gives pose and turns for bake_fx.py;
more(t) = turns of the cloak and of the bird on the shoulder on top of it. BIRD = the pieces of that bird, CLOAK = the feathers they wear."""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
import archer as A
from archer import V, frame, np
FREE = A.FREE; BIRD = ("raven", "raven_skull", "raven_wing", "raven_tail"); CLOAK = ("cloak", "pinions", "ruff"); R = ("rest",); PIECES = (*BIRD, *CLOAK, "skirt")
span = lambda t, a, b, c, d: A.smooth((t - a) / (b - a)) * (1 - A.smooth((t - c) / (d - c)))
class Hunter(A.Archer):
    def palm_(self, left=(74, 12, 0), head=(0, 0, 0)):
        """the bow stands at the side as when they rest, the other hand does something"""
        return dict(bow=self.rest["arm_r"] + V(2, 0, -2), W=self.idle, turn=0., left=V(*left), legs=np.stack([self.rest["leg_r"], self.rest["leg_l"]]), head=V(*head))
    def fold_(self, k=1.):
        """as if they flew: legs drawn up behind, the cloak pulled round them, the bow close along the body"""
        return dict(bow=V(24, 10, 0), W=frame((-.30, -.62, .72), (.05, .74, .66)), turn=0., left=V(62, -30, 0), legs=V((-80, 0, 0), (-70, 0, 0)), head=V(-6, 0, 0))
Q = Hunter("ravenshot")
def act(name, keys, shots, ticks, more=lambda t: {}):
    A.MOVES[name] = (keys, shots, None); rows = A.played(Q.move(name), ticks); at = lambda t: rows[max(0, min(ticks, int(t)))]
    return (lambda t: at(t)[0]), (lambda t: {**at(t)[1], **{p: (0., 0., 0.) for p in PIECES}, **more(t)})
