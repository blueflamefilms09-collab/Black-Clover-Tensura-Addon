"""Halo Ring Throw: four gold rings sit on the raised left arm like bangles; four sharp casts in time with the hits, then the arm is held out and the rings come home onto it one by one. The magic is DollMoves.rings."""
from doll_pose import *
DURATION = 50
FOES = [(-2.4, 8.4), (.4, 10.4), (2.6, 8.0), (-.6, 6.4)]
def extra(t): w = 14 * span(t, 4, 9, 22, 30); return {"wings": (w, 0, 0), "halo": (12 * span(t, 2, 8, 24, 34), 0, 0), "tail": (-6 * span(t, 6, 10, 20, 30), 0, 0)}
HIGH = dict(arm_l=(150, 26, 0), body=(-6, 0, -16), head=(-6, 0, 8), leg_r=(12, 3, 0), leg_l=(-10, 3, 0)); FAR = dict(arm_l=(82, -6, 0), body=(8, 0, 16), head=(2, 0, -6), leg_r=(-10, 3, 0), leg_l=(14, 3, 0)); HALF = dict(FAR, arm_l=(128, 14, 0), body=(0, 0, 2)); HOME = dict(arm_l=(96, 10, 0), body=(0, 0, 4), head=(0, 0, 0))
pose, turns = move(DURATION, (3, click, dict(arm_l=(90, 20, 0))), (7, smooth, HIGH), (9, snap, FAR), (11, smooth, HALF), (12, snap, FAR), (14, smooth, HALF), (15, snap, FAR), (17, smooth, HALF), (19, snap, FAR), (25, line, FAR), (33, smooth, HOME), (44, line, HOME))
def effect(m, t): pass
