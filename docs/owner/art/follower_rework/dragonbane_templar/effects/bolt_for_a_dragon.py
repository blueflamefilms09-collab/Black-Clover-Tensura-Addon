"""Bolt for a Dragon: a look back over the shoulder as the wheels roll up, the sword goes down to the side, the left hand goes up and stays up while the winch clicks; the hand falls, and the wind of the bolt goes through cloak and hair.
The magic is TemplarMoves.bolt."""
from tp import *
DURATION = 84
DOWN = dict(arm_r=(14, 16, 0), aim=(-.42, -.62, .66), up=(0, .6, .7))
pose, turns = move(DURATION, (6, smooth, dict(DOWN, head=(-4, 48, 0), body=(0, 10, 0), arm_l=(10, 14, 0))), (13, line, dict(DOWN, head=(-6, 40, 0), body=(0, 10, 0), arm_l=(20, 16, 0))), (19, smooth, dict(DOWN, arm_l=(172, 8, 0), head=(-6, 0, 0), body=(-4, 0, 0), leg_r=(-14, 4, 0), leg_l=(14, 4, 0))), (35, line, dict(DOWN, arm_l=(176, 6, 0), head=(-3, 0, 0), body=(-4, 0, 0), leg_r=(-14, 4, 0), leg_l=(14, 4, 0))),
                   (37, line, dict(DOWN, arm_l=(186, 6, 0), head=(-6, 0, 0), body=(-7, 0, 0), leg_r=(-14, 4, 0), leg_l=(14, 4, 0))), (39, pull, dict(DOWN, arm_l=(82, 2, 0), head=(6, 0, 0), body=(9, 0, 0), leg_r=(-22, 4, 0), leg_l=(24, 4, 0))), (54, line, dict(DOWN, arm_l=(78, 2, 0), head=(2, 0, 0), body=(7, 0, 0), leg_r=(-22, 4, 0), leg_l=(24, 4, 0))), (68, smooth, dict(DOWN, arm_l=(10, 10, 0), head=(4, 20, 0))),
                   extra=lambda t: {"cloak": sway(t, 38, 48, 62, 10, 1.1, 2), "hair": sway(t, 38, 47, 34, 8, 1.1, 2)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 6, 19, 39, 54)
