"""Gate Slam (cone, 40 ticks, lands at 12): he raises the shield, winds up with his whole body and throws the gate shut before him. The magic is BulwarkAMoves.gate"""
from bulwarka_pose import *
DURATION = 40
pose, turns = move(40, arm_r=((5, (56, 14, 0)), (9, (8, 26, 0)), (12, (92, -14, 0)), (22, (84, -12, 0)), (32, (40, 0, 0))), arm_l=((5, (40, 26, 0)), (9, (-24, 34, 0)), (12, (78, -4, 0)), (22, (70, 0, 0))), body=((9, (-10, 0, 0)), (12, (14, 0, 0)), (22, (11, 0, 0))), head=((9, (-6, 0, 0)), (12, (8, 0, 0))),
    leg_r=((9, (-14, 4, 0)), (12, (-30, 4, 0)), (24, (-24, 4, 0))), leg_l=((9, (10, 4, 0)), (12, (30, 4, 0)), (24, (24, 4, 0))), root=((12, (-.08,)), (24, (-.06,))), cape=((9, (4, 0, 0)), (13, (16, 0, 0)), (24, (4, 0, 0))), crest=((13, (-10, 0, 0)), (20, (3, 0, 0))))
def effect(m, t): pass
