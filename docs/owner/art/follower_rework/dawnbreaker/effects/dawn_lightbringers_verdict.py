"""Lightbringer's Verdict (one foe, 48 ticks, lands at 17): the sword lies level on the open hand like the beam of the scales, then it falls with the gavel. The magic is DawnKnightMoves.verdict."""
from dk import *
DURATION = 48
LEVEL = dict(arm_r=(78, -4, 0), aim=(.72, .06, .69), arm_l=(74, -6, 0), head=(-10, 0, 0))
pose, turns = move(DURATION, (5, smooth, LEVEL), (10, line, dict(LEVEL, aim=(.72, .20, .66), arm_l=(80, -8, 0), head=(-12, 0, 0))), (13, smooth, dict(arm_r=(166, 2, 0), aim=(-.04, .96, -.28), arm_l=(40, 16, 0), head=(-6, 0, 0), body=(-10, 0, 0), leg_r=(10, 2, 0), leg_l=(-10, 2, 0))), (17, pull, dict(arm_r=(4, 16, 0), aim=(.02, -.42, .91), arm_l=(-22, 24, 0), head=(4, 0, 0), body=(20, 0, 0), leg_r=(-30, 0, 0), leg_l=(28, 0, 0))),
                   (26, line, dict(arm_r=(4, 16, 0), aim=(.02, -.36, .93), arm_l=(-16, 24, 0), head=(-4, 0, 0), body=(16, 0, 0), leg_r=(-27, 0, 0), leg_l=(26, 0, 0))), (41, smooth, {}),
                   extra=lambda t: {"wing": (wings(t, (0, 0), (12, 16), (17, -14), (26, -4), (41, 0)), 0, 0), "cape": sway(t, 16, 24, 18, 4, .9, 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(5, 17)
