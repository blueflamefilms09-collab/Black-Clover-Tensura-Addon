"""Cleansing Tea: she throws the cloth out overhead with one wide swing, points the service to its places, and curtsies when the cups have landed. The magic is MaidMoves.tea."""
from maid_pose import *
DURATION = 66
ALLIES = [(3.2, 2.0), (-3.2, 2.4), (.4, -3.4)]
GATHER = dict(arm_r=(56, -12, 0), arm_l=(70, 20, 0), body=(6, 0, 16), head=(6, 0, 8)); THROW = dict(arm_r=(158, 40, 0), arm_l=(96, 62, 0), body=(-8, 0, -12), head=(-20, 0, 0)); POINT = dict(arm_r=(120, 44, 0), arm_l=(94, 58, 0), head=(-14, 0, -8), body=(-3, 0, -4)); CURTSY = dict(arm_r=(30, 66, 0), arm_l=(80, 66, 0), head=(18, 0, 0), body=(12, 0, 0), leg_r=(-14, 3, 0), leg_l=(16, 3, 0))
pose = move(DURATION, (3, smooth, GATHER), (6, snap, THROW), (10, smooth, POINT), (15, line, dict(POINT, arm_r=(112, 58, 0), head=(-14, 0, 10))), (19, smooth, CURTSY), (28, line, CURTSY), (36, smooth, dict(head=(-6, 0, 0))), (50, line, dict(head=(-6, 0, 0))), (55, smooth, dict(arm_r=(130, 30, 0), head=(-14, 0, 0))), (60, smooth, dict(arm_r=(50, 10, 0))))
def effect(m, t): pass
