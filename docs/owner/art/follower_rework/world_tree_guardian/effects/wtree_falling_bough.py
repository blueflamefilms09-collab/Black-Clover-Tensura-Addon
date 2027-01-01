"""Falling Bough (burst, 46 ticks, lands at 18): he looks up, reaches into the crown that is not there, closes the root hand and tears down. The magic is TreeBMoves.bough"""
from treeb_lib import *
DURATION = 46
pose, turns = move(46, arm_r=((7, (150, 8, -20)), (11, (156, 4, -10)), (18, (34, 4, -26)), (30, (38, 12, -28))), arm_l=((8, (22, 24, 28)), (18, (30, 14, 30))), head=((6, (-20, 4, 0)), (11, (-22, 4, 0)), (18, (14, 0, 0)), (30, (4, 0, 0))), body=((9, (-7, 0, 0)), (18, (12, 0, 0)), (30, (4, 0, 0))), leg_r=((10, (-12, 5, 0)), (18, (14, 5, 0)), (32, (4, 4, 0))), leg_l=((18, (-8, 5, 0)), (32, (0, 4, 0))), turn={"leaves": ((8, (0, 0, 6)), (18, (0, 0, -7))), "tree": ((19, (0, 0, -6)),), "beard": ((10, (-7, 0, 0)), (18, (8, 0, 0)))})
def effect(m, t): pass
