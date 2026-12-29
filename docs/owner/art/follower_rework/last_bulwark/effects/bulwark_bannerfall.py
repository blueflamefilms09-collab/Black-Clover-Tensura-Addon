"""Bannerfall (buff, 58 ticks, lands at 16): he calls the standard down with the free hand; it drives in beside him, he takes hold of the pole and stands firm. The magic is BulwarkAMoves.banner"""
from bulwarka_pose import *
DURATION = 58
ALLIES = [(3, 2), (-3, 2.5)]
pose, turns = move(58, arm_l=((5, (164, 14, 0)), (12, (168, 10, 0)), (17, (52, 62, 0)), (48, (52, 62, 0))), arm_r=((6, (34, 6, 0)), (17, (46, -10, 0)), (48, (44, -10, 0))), head=((6, (-22, 0, 0)), (13, (-18, 0, 0)), (17, (8, 0, 0)), (24, (0, 0, 0))), body=((6, (-5, 0, 0)), (17, (6, 0, 0)), (24, (0, 0, 0))),
    leg_r=((8, (-6, 6, 0)), (17, (-12, 9, 0)), (48, (-8, 8, 0))), leg_l=((8, (6, 6, 0)), (17, (12, 9, 0)), (48, (8, 8, 0))), root=((17, (-.07,)), (24, (-.03,)), (48, (-.03,))), cape=((17, (10, 0, 0)), (26, (2, 0, 0))), crest=((17, (9, 0, 0)), (24, (-3, 0, 0))))
def effect(m, t): pass
