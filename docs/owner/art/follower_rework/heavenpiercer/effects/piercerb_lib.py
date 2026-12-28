"""How the Heavenpiercer moves in his second eleven attacks: every shot comes from _archers/archer.py, so the bow, both hands and the line of the arrow meet. act(name, keys, shots, ticks) gives pose and turns for bake_fx.py. The magic itself is PiercerBMoves.java."""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
import archer as A
from archer import V, frame, np
FREE = A.FREE; R = ("rest",)
class Hunter(A.Archer):
    def arms_(self, bow, left, away=(-.45, .10, .88), up=(.22, 1, .10), legs=(-6, 7), wide=7, head=0, turn=0.):
        """both arms where they are wanted, the bow upright in the fist and clear of the head; legs = right and left one forward"""
        return dict(bow=V(*bow), W=frame(away, up), turn=turn, left=V(*left), legs=V((legs[0], wide, 0), (legs[1], wide, 0)), head=V(head, 0, 0))
Q = Hunter("heavenpiercer")
def act(name, keys, shots, ticks):
    A.MOVES[name] = (keys, shots, None); rows = A.played(Q.move(name), ticks); at = lambda t: rows[max(0, min(ticks, int(t)))]; return (lambda t: at(t)[0]), (lambda t: at(t)[1])
