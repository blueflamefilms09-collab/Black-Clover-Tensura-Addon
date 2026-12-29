"""Flood of Ages (ultimate line, 78 ticks, lands at 26): the shield is lifted aside like a sluice, the river stands up before him, and he sends it off with the whole arm. The magic is TreeBMoves.flood"""
from treeb_lib import *
DURATION = 78
pose, turns = move(78, arm_l=((6, (50, 20, 30)), (12, (70, 40, 26)), (18, (64, -4, 34)), (40, (56, 4, 32))), arm_r=((6, (24, 26, -30)), (12, (110, 24, -20)), (18, (84, 0, -30)), (40, (76, 4, -30))), head=((10, (-6, 0, 0)), (18, (8, 0, 0)), (40, (2, 0, 0))), body=((11, (-7, 0, 0)), (18, (11, 0, 0)), (40, (6, 0, 0))), leg_r=((11, (-14, 5, 0)), (18, (-20, 5, 0)), (44, (-14, 5, 0))), leg_l=((11, (6, 5, 0)), (18, (22, 5, 0)), (44, (16, 5, 0))), turn={"beard": ((11, (-5, 0, 0)), (18, (8, 0, 0)), (40, (3, 0, 0))), "skirt": ((12, (-4, 0, 0)), (18, (8, 0, 0)), (40, (3, 0, 0))), "leaves": ((12, (0, 0, 5)), (19, (0, 0, -7)), (32, (0, 0, 0)))})
def effect(m, t): pass
