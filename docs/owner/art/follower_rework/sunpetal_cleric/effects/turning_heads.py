"""Turning Heads (blind, 58 ticks, lands at 17): the staff knocks on the ground, both arms wave the flower up out of it, then point the way it shall look; at the end they bow with it. The magic is SunpetalMoves.great"""
from sun import *
DURATION = 58
pose, turns = move(arm_r=((0, REST["arm_r"]), (2, (70, -14, -50)), (4.5, (48, -14, -54)), (12, (112, 4, -30)), (18, (88, 2, -34)), (42, (88, 2, -34)), (50, (66, -8, -50)), (57, REST["arm_r"])), up=((0, UP), (12, (-.10, 1, -.05)), (18, (-.05, .95, .30)), (42, (-.05, .95, .30)), (57, UP)), arm_l=((0, REST["arm_l"]), (5, REST["arm_l"]), (13, (80, 34, -10)), (18, (60, 24, -20)), (42, (58, 24, -20)), (57, REST["arm_l"])), jug=((0, (0., 0., 0.)), (13, (0., 0., 24.)), (42, (0., 0., 24.)), (57, (0., 0., 0.))),
    head=((0, (0, 0, 0)), (4, (18, 0, 0)), (13, (-30, 0, 0)), (18, (-12, 0, 0)), (40, (-14, 0, 0)), (49, (22, 0, 0)), (57, (0, 0, 0))), body=((0, (0, 0, 0)), (4, (7, 0, 0)), (13, (-4, 0, 0)), (18, (3, 0, 0)), (40, (2, 0, 0)), (49, (9, 0, 0)), (57, (0, 0, 0))))
def effect(m, t): pass
