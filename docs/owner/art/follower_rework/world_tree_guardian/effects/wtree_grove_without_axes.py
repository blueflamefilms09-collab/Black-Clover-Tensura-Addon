"""Grove Without Axes (control, 90 ticks, lands at 28): he plants both root feet, lifts his arms with the growing trunks and closes them slowly when the crowns meet. The magic is TreeBMoves.grove"""
from treeb_lib import *
DURATION = 90
pose, turns = move(90, arm_r=((8, (30, 30, -20)), (24, (128, 34, -20)), (30, (76, 6, -24)), (62, (70, 8, -26))), arm_l=((8, (10, 28, 26)), (24, (78, 40, 24)), (30, (52, 12, 30)), (62, (48, 14, 30))), head=((9, (8, 0, 0)), (22, (-14, 0, 0)), (30, (8, 0, 0)), (62, (4, 0, 0))), body=((24, (-5, 0, 0)), (30, (6, 0, 0)), (62, (3, 0, 0))), leg_r=((10, (-10, 8, 0)), (70, (-10, 8, 0))), leg_l=((10, (12, 8, 0)), (70, (12, 8, 0))),
    turn={"leaves": ((24, (0, 0, 7)), (30, (0, 0, -8)), (40, (0, 0, 3))), "tree": ((25, (0, 0, 6)), (31, (0, 0, -7)), (42, (0, 0, 2))), "beard": ((24, (-6, 0, 0)), (30, (7, 0, 0))), "skirt": ((30, (6, 0, 0)), (44, (0, 0, 0)))})
def effect(m, t): pass
