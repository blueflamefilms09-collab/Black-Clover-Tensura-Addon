"""Petal Parasol (speed, 48 ticks, lands at 13): the staff goes up over the head, is pulled down a little as the flower closes, and pushed up when it opens; then a light step from foot to foot. The magic is SunpetalMoves.parasol"""
from sun import *
DURATION = 48
pose, turns = move(arm_r=((0, REST["arm_r"]), (6, (146, 28, -14)), (10.5, (134, 28, -20)), (13, (156, 32, -8)), (38, (154, 32, -8)), (47, REST["arm_r"])), up=((0, UP), (6, (0, 1, .10)), (13, (.05, 1, .08)), (38, (.05, 1, .08)), (47, UP)), look=((0, LOOK), (8, (0, .2, 1)), (40, (0, .2, 1)), (47, LOOK)), arm_l=((0, REST["arm_l"]), (13, (40, -18, -30)), (38, (40, -18, -30)), (47, REST["arm_l"])), jug=((0, (0., 0., 0.)), (13, (0., 0., 20.)), (38, (0., 0., 20.)), (47, (0., 0., 0.))),
    head=((0, (0, 0, 0)), (7, (-24, 0, 0)), (13, (-10, 0, 4)), (22, (-6, 0, -5)), (30, (-6, 0, 5)), (47, (0, 0, 0))), leg_r=((0, (0, 0, 0)), (13, (6, 0, 4)), (21, (-10, 0, 0)), (29, (10, 0, 0)), (38, (0, 0, 0))), leg_l=((0, (0, 0, 0)), (13, (-6, 0, -4)), (21, (10, 0, 0)), (29, (-10, 0, 0)), (38, (0, 0, 0))))
def effect(m, t): pass
