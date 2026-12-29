"""Sanguine Stride (dash, 34 ticks, lands at 8): one step, then he glides upright over the carpet, both hands behind his back, and lets the others fall aside. The magic is CrimsonAMoves.stride (it goes along with him)."""
from ca import *
DURATION = 34
BACK = dict(arm_r=(-34, -22, 0), tip=(.55, -.42, -.72), edge=(0, -.8, .6), reach=1., at=(.02, .86, -.36), body=(-4, 0, 0), head=(-6, 0, 0))
pose, turns = act(DURATION, (2.5, smooth, dict(leg_r=(-30, 2, 0), leg_l=(22, 2, 0), arm_r=(-10, 0, 0), tip=(.40, -.20, -.40), edge=(0, -.8, .6), body=(6, 0, 0), reach=.6, at=(.02, .86, -.36))), (5, smooth, dict(BACK, root=.36, leg_l=(6, 0, 0), leg_r=(-4, 0, 0))), (12, line, dict(BACK, root=.42, body=(-7, 0, 0), leg_l=(5, 0, 0), leg_r=(-3, 0, 0))), (19, line, dict(BACK, root=.36, body=(-2, 0, 0), leg_l=(4, 0, 0), leg_r=(-2, 0, 0))), (24, line, dict(BACK, root=.30, body=(-2, 0, 0))), (28, pull, dict(BACK, body=(4, 0, 0), leg_l=(4, 2, 0), leg_r=(-4, 2, 0))), (33, smooth, {}),
                  more=lambda t: {**cloth(t, 1, 20, -34, 7, .9, 3), "cape": (-46 * span(t, 1, 4, 13, 24) + 6 * math.sin(t * .9) * span(t, 1, 4, 18, 27), 0, 0)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(2.5, 8, 24)
