"""Trap for Something Bigger: the knight throws the chain out along the ground with the left hand, steps on the peg, draws it tight in the fist, and at the snap jerks the arm back; then he stands and lets it shake.
The magic is TemplarMoves.trap."""
from tp import *
DURATION = 58
LOW = dict(aim=(-.52, -.58, .62), up=(0, .6, .7), arm_r=(6, 20, 0))
pose, turns = move(DURATION, (3, smooth, dict(LOW, arm_l=(-46, 20, 0), body=(6, 16, 0), head=(4, 0, 0))), (6, snap, dict(LOW, arm_l=(78, 0, 0), body=(16, -12, 0), head=(-6, 0, 0), leg_r=(-22, 4, 0), leg_l=(22, 4, 0))), (12, smooth, dict(LOW, arm_l=(66, 4, 0), body=(8, 0, 0), head=(-2, 0, 0), leg_r=(-14, 4, 0), leg_l=(16, 4, 0))), (15, smooth, dict(LOW, arm_l=(76, 0, 0), body=(14, -6, 0), leg_r=(-16, 4, 0), leg_l=(18, 4, 0))),
                   (18, pull, dict(LOW, arm_l=(24, 24, 0), body=(-10, 16, 0), head=(4, -10, 0), leg_r=(-26, 5, 0), leg_l=(26, 5, 0))), (27, line, dict(LOW, arm_l=(28, 22, 0), body=(-6, 12, 0), head=(2, -8, 0), leg_r=(-22, 5, 0), leg_l=(22, 5, 0))), (30, snap, dict(LOW, arm_l=(38, 16, 0), body=(2, 6, 0), leg_r=(-22, 5, 0), leg_l=(22, 5, 0))), (44, line, dict(LOW, arm_l=(30, 20, 0), body=(-4, 8, 0), leg_r=(-20, 5, 0), leg_l=(20, 5, 0))), (50, smooth, dict(LOW, arm_l=(4, 12, 0))),
                   extra=lambda t: {"cloak": sway(t, 17, 24, -24, 6, 1.0, 3)})
def effect(m, t): pass
