"""Rampart (buff, 62 ticks, lands at 18): he draws the scales up on both sides until his hands meet over his head, the crown falls, he lets the shield down and keeps watch. The magic is BulwarkAMoves.rampart"""
from bulwarka_pose import *
DURATION = 62
ALLIES = [(2.4, 1.6), (-2.4, 2.0)]
pose, turns = move(62, arm_l=((4, (12, 50, 0)), (15, (160, 22, 0)), (17.6, (168, 6, 0)), (20, (150, 10, 0)), (30, (20, 10, 0))), arm_r=((4, (20, 46, 0)), (15, (150, 24, 0)), (17.6, (160, 8, 0)), (20, (146, 10, 0)), (30, (52, -14, 0)), (50, (50, -14, 0))), body=((4, (8, 0, 0)), (16, (-7, 0, 0)), (19, (4, 0, 0)), (28, (0, 0, 0))), head=((4, (10, 0, 0)), (16, (-24, 0, 0)), (20, (-10, 0, 0)), (30, (0, 0, 0))),
    leg_r=((5, (-6, 8, 0)), (50, (-8, 7, 0))), leg_l=((5, (6, 8, 0)), (50, (8, 7, 0))), root=((5, (-.08,)), (16, (0,)), (19, (-.05,)), (50, (-.03,))), cape=((5, (8, 0, 0)), (19, (8, 0, 0)), (30, (2, 0, 0))), crest=((19, (8, 0, 0)), (28, (0, 0, 0))))
def effect(m, t): pass
