"""Every Scale They Ever Took: the knight bows his head, the hem of the cloak lifts and rattles; he takes the sword up before his face with both hands while the scales climb, and at every one of the three beats he drives it down a hand deeper; at the end he looks over his shoulder for the last scale.
The magic is TemplarMoves.scales."""
from tp import *
DURATION = 80
HOLD = dict(arm_r=(74, -26, 0), arm_l=(70, -30, 0), aim=(0, 1, .06), up=(1, 0, 0), both=True)
low = lambda k: dict(HOLD, arm_r=(74 - 20 * k, -26, 0), body=(6 + 6 * k, 0, 0), head=(8 + 4 * k, 0, 0), leg_r=(-16 - 8 * k, 6, 0), leg_l=(18 + 8 * k, 6, 0))
high = dict(HOLD, arm_r=(104, -20, 0), body=(-5, 0, 0), head=(-10, 0, 0), leg_r=(-10, 6, 0), leg_l=(10, 6, 0))
pose, turns = move(DURATION, (7, smooth, dict(HOLD, head=(18, 0, 0))), (16, smooth, dict(HOLD, head=(8, 0, 0))), (23, smooth, high), (26, pull, low(0)), (34, smooth, dict(high, arm_r=(98, -20, 0))), (38, pull, low(.5)), (46, smooth, high), (50, pull, low(1)), (58, line, low(1)), (66, smooth, dict(head=(0, 0, 0))), (72, smooth, dict(head=(4, -46, 0), body=(0, -8, 0))), (76, line, dict(head=(6, -46, 0), body=(0, -8, 0))),
                   lift=lambda t: -.10 * sum(smooth((t - b + 2) / 2) * (1 - smooth((t - b - 3) / 5)) for b in (26, 38, 50)),
                   extra=lambda t: {"cloak": tuple(np.add(sway(t, 1, 58, -30, 9, 1.5, 9), sway(t, 60, 74, -8, 7, 1.3, 4))), "hair": sway(t, 14, 54, -16, 8, .8, 6), "tabard": sway(t, 14, 54, -12, 8, .9, 6)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 7, 23, 26, 50)
