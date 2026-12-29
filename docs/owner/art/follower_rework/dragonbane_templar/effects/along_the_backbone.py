"""Along the Backbone: a look at the ground, a jump onto the first rib, then the run along the vertebrae, low, the sword trailing behind at the right side; down with bent knees.
The magic is TemplarMoves.backbone."""
from tp import *
DURATION = 40
RUN = lambda k: dict(arm_r=(-38, 26, 0), aim=(-.16, .14, -1), up=(0, 1, 0), arm_l=(50 * k + 14, 14, 0), leg_r=(46 * k, 4, 0), leg_l=(-46 * k, 4, 0), body=(24, 0, 0), head=(-16, 0, 0))
pose, turns = move(DURATION, (4, smooth, dict(arm_r=(10, 20, 0), aim=(-.4, -.45, .8), body=(14, 0, 0), head=(12, 0, 0), leg_r=(-26, 4, 0), leg_l=(24, 4, 0))), (7, snap, RUN(1)), (9, smooth, RUN(-1)), (11, smooth, RUN(1)), (13, smooth, RUN(-1)), (15, smooth, RUN(1)), (17, smooth, RUN(-1)), (19, smooth, dict(RUN(.4), body=(6, 0, 0))), (22, pull, dict(arm_r=(-20, 30, 0), aim=(-.5, -.2, -.8), arm_l=(20, 40, 0), body=(26, 0, 0), head=(-10, 0, 0), leg_r=(-40, 6, 0), leg_l=(34, 6, 0))), (30, smooth, dict(arm_r=(10, 20, 0), aim=(-.5, -.5, .6), up=(0, .6, .7), head=(0, 42, 0), body=(2, 10, 0))),
                   lift=lambda t: 1.72 * smooth((t - 3.5) / 3.5) * (1 - smooth((t - 18.5) / 3.5)) + .5 * max(0, math.sin(math.pi * clamp((t - 18) / 4))) - .14 * smooth((t - 21) / 1.5) * (1 - smooth((t - 24) / 5)) + (.07 * abs(math.sin(t * 1.57)) if 7 < t < 18 else 0),
                   extra=lambda t: {"cloak": sway(t, 5, 19, -48, 10, 1.1, 3), "hair": sway(t, 5, 19, -30, 8, 1.1, 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 7, 11, 13, 17, 22)
