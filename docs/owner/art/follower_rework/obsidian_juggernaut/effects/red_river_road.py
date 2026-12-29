"""Red River Road: he sinks forward over the knee, then goes, shoulder first behind the great fist, in five heavy steps; at the end he brakes with both feet, straightens and shakes the fist. The magic is JuggernautMoves.river."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from jg import *
DURATION = 38
RUN = dict(arm_r=(84, -18, 0), arm_l=(-38, 26, 0), body=(-15, 0, 0), head=(18, 0, 0), spines=(9, 0, 0), yaw=(0, 24, 0)); A, B = dict(leg_r=(52, 5, 0), leg_l=(-46, 5, 0), root=(-.14,)), dict(leg_r=(-46, 5, 0), leg_l=(52, 5, 0), root=(-.14,))
pose, turns = move(38, (5, smooth, dict(arm_r=(60, -10, 0), arm_l=(-30, 28, 0), body=(-13, 0, 0), head=(12, 0, 0), leg_l=(56, 7, 0), leg_r=(-40, 7, 0), root=(-.24,), yaw=(0, 10, 0))), (7.5, snap, {**RUN, **A}), (10, smooth, {**RUN, **B}), (12.5, smooth, {**RUN, **A}), (15, smooth, {**RUN, **B}),
    (18, ease, dict(arm_r=(40, 34, 0), arm_l=(34, 40, 0), body=(9, 0, 0), head=(-4, 0, 0), leg_r=(34, 10, 0), leg_l=(-10, 10, 0), root=(-.14,), spines=(-8, 0, 0))), (25, smooth, dict(arm_r=(24, 26, 0), arm_l=(20, 26, 0), head=(6, 0, 0))))
