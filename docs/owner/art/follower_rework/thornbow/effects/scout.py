"""How the Thornbow Scout moves while the magic flows: every shot comes from _archers/archer.py, so the bow, both hands and the line of the arrow meet. act(name, keys, shots, ticks) gives pose and turns for bake_fx.py"""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
import archer as A
from archer import V, frame, np
FREE = A.FREE
class Scout(A.Archer):
    def palm_(self, left=(74, 12, 0), head=8):
        """the bow stands at the side as when they rest, the other hand is held out"""
        return dict(bow=self.rest["arm_r"] + V(2, 0, -4), W=self.idle, turn=0., left=V(*left), legs=V((0, 4, 0), (0, 6, 0)), head=V(head, 0, 0))
    def slip_(self):
        """sideways through a gap: bow upright, held out ahead of the leading side and clear of the face, the other arm behind, a long low step"""
        return dict(bow=V(76, 34, 0), W=frame((-.34, .06, .94), (.10, 1., -.02)), turn=26., left=V(-42, 26, 0), legs=V((38, 0, 0), (-36, 0, 0)), head=V(6, 0, -20))
    def part_(self, k=1.):
        """both arms push the leaves aside"""
        return dict(bow=V(82, 30 * k, 0), W=frame((-.55, .10, .83), (.25, .95, .10)), turn=0., left=V(84, 34 * k, 0), legs=V((24, 0, 0), (-22, 0, 0)), head=V(8, 0, 0))
Q = Scout("thornbow")
def act(name, keys, shots, ticks):
    A.MOVES[name] = (keys, shots, None); rows = A.played(Q.move(name), ticks); at = lambda t: rows[max(0, min(ticks, int(t)))]; return (lambda t: at(t)[0]), (lambda t: at(t)[1])
