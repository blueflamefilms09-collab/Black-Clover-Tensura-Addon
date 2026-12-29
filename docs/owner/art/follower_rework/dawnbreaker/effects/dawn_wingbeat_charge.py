"""Wingbeat Charge (dash, 36 ticks, lands at 8): the wings go up and back, he crouches; one beat, and he leans behind the shoulder on his shield side, where the sun lion rams for him. The magic is DawnKnightMoves.charge."""
from dk import *
DURATION = 36
RAM = dict(arm_l=(88, -14, 0), arm_r=(-24, 26, 0), aim=(-.34, -.10, -.94), body=(24, -12, 0), head=(-16, 8, 0))
pose, turns = move(DURATION, (5, smooth, dict(arm_l=(30, 24, 0), arm_r=(10, 28, 0), aim=(-.25, .05, .97), body=(16, 0, 0), head=(-8, 0, 0), leg_r=(-30, 4, 0), leg_l=(26, 4, 0))), (8, pull, dict(RAM, leg_r=(44, 0, 0), leg_l=(-34, 0, 0))), (13, line, dict(RAM, leg_r=(-36, 0, 0), leg_l=(40, 0, 0))), (18, line, dict(RAM, leg_r=(34, 0, 0), leg_l=(-30, 0, 0))),
                   (23, smooth, dict(arm_l=(60, 0, 0), arm_r=(20, 24, 0), aim=(-.2, .1, .97), body=(6, 0, 0), leg_r=(-14, 0, 0), leg_l=(18, 0, 0))), (33, smooth, {}), lift=lambda t: .35 * smooth((t - 6) / 3) * (1 - smooth((t - 17) / 5)) - .16 * smooth(t / 5) * (1 - smooth((t - 5) / 2)),
                   extra=lambda t: {"wing": (wings(t, (0, 0), (5, -34), (6, -36), (8, 34), (12, -8), (16, 20), (22, -4), (32, 0)), 0, 0), "cape": sway(t, 7, 18, 36, 6, 1.1, 3), "sash": sway(t, 7, 18, 24, 5, 1., 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(5, 10)
