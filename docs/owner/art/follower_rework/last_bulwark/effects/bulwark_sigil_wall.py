"""Sigil Wall (guard, 54 ticks, lands at 12): he pulls the panels out of the ground with the free hand and sets the shield behind them. The magic is BulwarkAMoves.wall"""
from bulwarka_pose import *
DURATION = 54
pose, turns = move(54, arm_l=((3, (18, 20, 0)), (10, (118, 16, 0)), (12, (84, 0, 0)), (24, (74, 4, 0)), (42, (50, 6, 0))), arm_r=((4, (30, 8, 0)), (12, (72, -26, 0)), (42, (68, -26, 0))), body=((4, (9, 0, 0)), (10, (-4, 0, 0)), (12, (8, 0, 0)), (42, (6, 0, 0))), head=((4, (8, 0, 0)), (12, (0, 0, 0))),
    leg_r=((4, (-10, 5, 0)), (12, (-20, 6, 0)), (42, (-18, 6, 0))), leg_l=((4, (12, 5, 0)), (12, (24, 6, 0)), (42, (22, 6, 0))), root=((4, (-.05,)), (12, (-.06,)), (42, (-.05,))), cape=((12, (9, 0, 0)), (20, (2, 0, 0))), crest=((12, (-7, 0, 0)), (20, (0, 0, 0))))
def effect(m, t): pass
