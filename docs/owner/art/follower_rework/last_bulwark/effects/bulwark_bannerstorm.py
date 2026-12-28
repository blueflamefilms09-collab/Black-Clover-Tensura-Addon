"""Bannerstorm (control, 62 ticks, lands at 20): both arms lift the lances out of the ground, the free hand swings the storm round once, then he drives it down and stands firm behind the shield. The magic is BulwarkAMoves.storm"""
from bulwarka_pose import *
DURATION = 62
pose, turns = move(62, arm_l=((6, (128, 40, 0)), (11, (172, 24, 0)), (16, (166, -10, 0)), (20, (40, 34, 0)), (48, (24, 22, 0))), arm_r=((6, (96, 34, 0)), (16, (104, 28, 0)), (20, (66, -22, 0)), (48, (58, -20, 0))), body=((6, (-7, 0, 0)), (16, (-9, 0, 0)), (20, (11, 0, 0)), (28, (4, 0, 0))), head=((7, (-16, 0, 0)), (16, (-14, 0, 0)), (20, (9, 0, 0)), (28, (0, 0, 0))),
    leg_r=((8, (-8, 7, 0)), (20, (-18, 9, 0)), (48, (-14, 8, 0))), leg_l=((8, (8, 7, 0)), (20, (20, 9, 0)), (48, (16, 8, 0))), root=((8, (-.03,)), (20, (-.09,)), (48, (-.05,))), cape=((9, (14, 0, 8)), (15, (24, 0, -9)), (21, (18, 0, 8)), (30, (10, 0, -6)), (42, (8, 0, 5))), crest=((12, (0, 0, 10)), (20, (10, 0, -8)), (32, (0, 0, 7))))
def effect(m, t): pass
