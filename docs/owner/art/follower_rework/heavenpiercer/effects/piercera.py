"""How Heavenpiercer moves in the first ten attacks that got new effects (PiercerAMoves). Every shot comes from _archers/archer.py, so the bow, both hands and the line of the arrow meet; in the others the bow stays in the right fist and the free hand does the work.
act(keys, shots, ticks, lift, more) gives pose and turns for bake_fx.py; lift(t) = how high the whole body is, more(t) = turns of named pieces on top."""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
import archer as A
from archer import V, frame, np
R, FREE = ("rest",), A.FREE
span = lambda t, a, b, c, d: A.smooth((t - a) / (b - a)) * (1 - A.smooth((t - c) / (d - c)))
class Lord(A.Archer):
    def hand_(self, left=(74, 12, 0), head=(0, 0, 0), legs=((0, 4, 0), (0, 4, 0)), bow=None):
        """the bow stays at the side as when they rest, the other hand does the work"""
        return dict(bow=self.rest["arm_r"] + V(*(bow or (2, 0, 0))), W=self.idle, turn=0., left=V(*left), legs=V(*legs), head=V(*head))
    def leap_(self): return dict(bow=V(-18, 46, 0), W=frame((-.45, -.62, .64), (.05, .72, .70)), turn=0., left=V(-22, 62, 0), legs=V((-34, 6, 0), (28, 4, 0)), head=V(-12, 0, 0))
Q = Lord("heavenpiercer"); PIECES = ("sway_wing_r", "sway_wing_l", "sway_mantle_low", "sway_mantle_top", "sway_coat", "sway_coat_end")
def act(name, keys, shots, ticks, lift=None, more=lambda t: {}):
    A.MOVES[name] = (keys, shots, None); rows = A.played(Q.move(name), ticks); at = lambda t: rows[max(0, min(ticks, int(t)))]
    return (lambda t: {**at(t)[0], **({"root": (lift(t),)} if lift else {})}), (lambda t: {k: v for k, v in {**at(t)[1], **more(t)}.items() if k not in PIECES})      # the look has no such groups
