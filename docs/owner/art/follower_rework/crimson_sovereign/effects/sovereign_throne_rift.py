"""Throne Rift (burst, 58 ticks, lands at 22): the left hand has the end of the gold thread and pulls, stitch by stitch; then both arms tear the curtain open and bring down what stands behind it; at the end he draws it shut. The magic is CrimsonAMoves.rift."""
from ca import *
DURATION = 58
SW = dict(tip=(-.62, -.30, .72), edge=(0, -1, -.3))
def tug(t, y, x=.44): return [(t - .8, smooth, dict(SW, arm_r=(12, 16, 0), reach=1., at=(x, y + .34, .50), body=(4, 6, 0), head=(-12, -4, 0))), (t, snap, dict(SW, arm_r=(8, 18, 0), reach=1., at=(x + .1, y, .16), body=(-6, 14, 0), head=(-14, -6, 0)))]
WIDE = dict(arm_r=(96, 72, 0), tip=(-.80, .55, .25), edge=(0, -.5, .85), arm_l=(96, 72, 0), body=(-12, 0, 0), head=(-16, 0, 0), leg_r=(-12, 5, 0), leg_l=(12, 5, 0))
pose, turns = act(DURATION, (3, smooth, dict(SW, arm_r=(14, 14, 0), reach=1., at=(.40, 1.80, .46), head=(-14, 0, 0))), *tug(5, 1.30), *tug(7.5, 1.22), *tug(10, 1.14), *tug(12.5, 1.02), (14.5, smooth, dict(arm_r=(92, -16, 0), tip=(-.30, .75, .60), edge=(0, -.6, .8), arm_l=(92, -16, 0), body=(6, 0, 0), head=(-12, 0, 0))), (17, snap, WIDE), (19.4, line, WIDE), (22, pull, dict(arm_r=(40, 12, 0), tip=(-.30, -.46, .84), edge=(0, -.9, -.45), arm_l=(38, 14, 0), body=(24, 0, 0), head=(-4, 0, 0), leg_r=(-26, 4, 0), leg_l=(24, 4, 0), root=-.08)),
                  (28, line, dict(arm_r=(38, 12, 0), tip=(-.30, -.46, .84), edge=(0, -.9, -.45), arm_l=(36, 14, 0), body=(22, 0, 0), head=(-10, 0, 0), leg_r=(-26, 4, 0), leg_l=(24, 4, 0), root=-.08)), (31, smooth, dict(SW, arm_r=(14, 16, 0), reach=1., at=(.40, 1.66, .50), body=(0, 4, 0), head=(-12, 0, 0))), (35, smooth, dict(SW, arm_r=(12, 16, 0), reach=1., at=(.56, 1.12, .16), body=(-4, 12, 0), head=(-12, 0, 0))), (40, line, dict(SW, arm_r=(12, 14, 0), reach=1., at=(.56, 1.10, .16), body=(-3, 10, 0), head=(-8, 0, 0))), (52, smooth, {}), more=lambda t: cloth(t, 16, 28, -18, 5, .7, 3))
def effect(m, t): pass
if __name__ == "__main__":
    pose.say(3, 5, 12.5, 17, 22, 35)
