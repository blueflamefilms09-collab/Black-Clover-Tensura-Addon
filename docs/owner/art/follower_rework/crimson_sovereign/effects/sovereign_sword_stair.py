"""Sword Stair (line, 50 ticks, lands from 14 to 24): he knocks on the ground with the point of the sword, lifts the stair up with the left hand, step by step, and lets the great blade at its top fall with a stroke. The magic is CrimsonAMoves.stair."""
from ca import *
DURATION = 50
DOWN = dict(tip=(.0, -1, .06), edge=(0, 0, 1), both=1.)
pose, turns = act(DURATION, (1.6, smooth, dict(DOWN, arm_r=(96, -22, 0), body=(-6, 0, 0), head=(-4, 0, 0))), (2.8, pull, dict(DOWN, arm_r=(58, -22, 0), body=(14, 0, 0), head=(8, 0, 0), leg_l=(12, 3, 0), leg_r=(-10, 3, 0), root=-.05)), (4.5, line, dict(DOWN, arm_r=(59, -22, 0), body=(13, 0, 0), head=(2, 0, 0), leg_l=(12, 3, 0), leg_r=(-10, 3, 0), root=-.05)),
                  (9, smooth, dict(arm_r=(14, 14, 0), tip=(-.30, -.50, .80), edge=(0, -1, -.4), reach=1., at=(.56, 1.30, .52), body=(0, 6, 0), head=(-6, 0, 0))), (18, line, dict(arm_r=(10, 18, 0), tip=(-.34, -.46, .80), edge=(0, -1, -.4), reach=1., at=(.62, 1.92, .22), body=(-8, 8, 0), head=(-16, 0, 0))), (21.5, smooth, dict(arm_r=(168, 8, 0), tip=(-.05, .70, -.70), edge=(0, .7, .7), reach=1., at=(.62, 1.90, .10), body=(-12, 0, 0), head=(-18, 0, 0), leg_r=(18, 2, 0), leg_l=(-14, 2, 0))),
                  (24, pull, dict(arm_r=(58, -8, 0), tip=(.0, -.30, .95), edge=(0, -.95, -.3), arm_l=(-30, 24, 0), body=(20, 0, 0), head=(-6, 0, 0), leg_r=(-32, 3, 0), leg_l=(28, 3, 0), root=-.10)), (31, line, dict(arm_r=(56, -8, 0), tip=(.0, -.32, .95), edge=(0, -.95, -.3), arm_l=(-28, 24, 0), body=(18, 0, 0), head=(-10, 0, 0), leg_r=(-30, 3, 0), leg_l=(26, 3, 0), root=-.09)), (42, smooth, {}), more=lambda t: cloth(t, 21, 31, -26, 5, .8, 3))
def effect(m, t): pass
if __name__ == "__main__": pose.say(1.6, 2.8, 9, 18, 21.5, 24)
