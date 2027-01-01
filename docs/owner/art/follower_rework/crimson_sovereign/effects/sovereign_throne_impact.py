"""Throne Impact: the empty hand goes up and calls something heavy; he holds it there, then pulls it out of the clouds with the fist and stamps; he looks into the dead king's eyes, and turns the hand: enough. The magic is CrimsonBMoves.throneImpact."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cb import *
DURATION = 88
CALL = dict(arm_l=(158, 10, 0), head=(24, 0, 0), body=(5, 0, 0), arm_r=(14, 14, 0), tip=(-.30, -.50, .80))
HOLD = dict(arm_l=(166, 16, 0), head=(28, 0, 0), body=(8, 0, 0), arm_r=(10, 18, 0), leg_l=(10, 4, 0), leg_r=(-8, 4, 0), tip=(-.34, -.56, .76))
PULL = dict(arm_l=(44, 4, 0), head=(-6, 0, 0), body=(-15, 0, 0), arm_r=(-22, 22, 0), leg_l=(26, 4, 0), leg_r=(-22, 5, 0), root=-.06, tip=(-.35, -.45, -.10), edge=(0, -.4, 1))
pose, turns = act(88, (7, smooth, CALL), (14, smooth, CALL), (25, smooth, HOLD), (33.5, pull, PULL), (39, smooth, PULL), (47, smooth, dict(arm_l=(20, 10, 0), head=(12, 0, 0))), (56, smooth, dict(arm_l=(92, 14, 0), head=(12, 0, 0))), (62, smooth, dict(arm_l=(84, 34, 60), head=(8, 0, 0))), (72, smooth, dict(arm_l=(10, 10, 0), head=(4, 0, 0))), more=lambda t: cloth(t, 33, 44, 34, 8, .9, 2))
