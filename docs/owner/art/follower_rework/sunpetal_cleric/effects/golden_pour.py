"""Golden Pour (heal, 48 ticks, lands at 15): the jug is lifted away from the body, its first drop hangs, then it pours; the head bows to it. The magic is SunpetalMoves.pour"""
from sun import *
DURATION = 48
ALLIES = [(2.9, 3.4), (-2.6, 3.0), (3.4, -2.6)]
pose, turns = move(arm_l=((0, REST["arm_l"]), (7, (116, 16, -24)), (33, (112, 16, -24)), (46, REST["arm_l"])), jug=((0, (0., 0., 0.)), (7, (8., 0., 14.)), (11, (24., 0., 14.)), (32, (24., 0., 14.)), (38, (0., 0., 14.)), (46, (0., 0., 0.))),
    arm_r=((0, REST["arm_r"]), (10, (64, 10, -50)), (34, (64, 10, -50)), (46, REST["arm_r"])), head=((0, (0, 0, 0)), (8, (14, 20, 0)), (15, (20, 16, 4)), (32, (12, 8, 4)), (46, (0, 0, 0))), body=((0, (0, 0, 0)), (9, (5, 8, 0)), (32, (5, 8, 0)), (46, (0, 0, 0))), leg_l=((0, (0, 0, 0)), (9, (9, 0, 0)), (34, (9, 0, 0)), (46, (0, 0, 0))))
def effect(m, t): pass
