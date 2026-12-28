"""Honeycomb Shelter (guard, 54 ticks, lands at 14): the flower draws the first cell in front of the chest, then the staff is held upright before the body and they duck a little behind the wall. The magic is SunpetalMoves.comb"""
from sun import *
DURATION = 54
pose, turns = move(arm_r=((0, REST["arm_r"]), (3, (78, 14, -40)), (7, (62, 6, -46)), (14, (54, 10, -50)), (42, (54, 10, -50)), (53, REST["arm_r"])), up=((0, UP), (3, (.02, .97, .24)), (14, (.02, 1, -.02)), (42, (.02, 1, -.02)), (53, UP)), arm_l=((0, REST["arm_l"]), (14, (50, 4, -30)), (42, (50, 4, -30)), (53, REST["arm_l"])),
    head=((0, (0, 0, 0)), (14, (10, 0, 0)), (40, (8, 0, 0)), (53, (0, 0, 0))), body=((0, (0, 0, 0)), (14, (7, 0, 0)), (42, (6, 0, 0)), (53, (0, 0, 0))), leg_r=((0, (0, 0, 0)), (14, (12, 0, 4)), (42, (12, 0, 4)), (53, (0, 0, 0))), leg_l=((0, (0, 0, 0)), (14, (-12, 0, -4)), (42, (-12, 0, -4)), (53, (0, 0, 0))))
def effect(m, t): pass
