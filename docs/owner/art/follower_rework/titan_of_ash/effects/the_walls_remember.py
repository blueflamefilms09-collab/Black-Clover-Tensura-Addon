"""The Walls Remember: they look at their hand, go down on one knee and lay it flat on the ground; they stay like that, head bowed, while the city draws itself; the walls stand, the head comes up; at the last shield they rise, hand lifted to all friends, and stand still until the ash falls. The magic is TitanMoves.walls."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 114
ALLIES = [(3.4, 1.6), (-3.0, 3.2), (-2.4, -3.0)]
KNEEL = dict(arm_r=(38, 14, 0), arm_l=(34, 24, 0), leg_l=(78, 6, 0), leg_r=(-40, 5, 0), root=(-.40,), body=(-20, 0, 0), head=(-12, 0, 0), robe=(14, 0, 0), sash=(-10, 0, 0), keep=(-4, 0))
pose, turns = move(114, (4, smooth, dict(arm_r=(84, 26, 0), head=(-10, -10, 0))), (11, smooth, KNEEL), (30, smooth, {**KNEEL, "head": (-16, 0, 0)}), (40, smooth, {**KNEEL, "head": (6, 0, 0), "body": (-14, 0, 0)}), (47, smooth, {**KNEEL, "head": (8, 24, 0), "body": (-14, 0, 0)}),
    (56, smooth, dict(arm_r=(128, 34, 0), arm_l=(40, 30, 0), head=(10, 0, 0), body=(4, 0, 0), leg_r=(-8, 8, 0), leg_l=(10, 8, 0), robe=(-6, 0, 0), sash=(8, 0, 4))), (62, smooth, dict(arm_r=(132, 36, 0), arm_l=(40, 30, 0), head=(12, 0, 0), body=(5, 0, 0), leg_r=(-8, 8, 0), leg_l=(10, 8, 0))), (90, smooth, dict(arm_r=(112, 40, 0), arm_l=(34, 22, 0), head=(4, -20, 0), body=(2, 0, 0), leg_r=(-8, 8, 0), leg_l=(10, 8, 0))), (102, smooth, dict(arm_r=(74, 42, 0), head=(-4, 0, 0))))
