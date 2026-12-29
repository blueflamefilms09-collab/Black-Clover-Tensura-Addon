"""Crown Storm: he looks up, the open left hand lifts the crown; both arms open wide while it hangs over him and turns; he pulls it down round himself and stands quite still in the middle of the mowing blades; at the end the head bows and the crown sits down again. The magic is CrimsonBMoves.crownStorm."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cb import *
DURATION = 90
UP = dict(arm_l=(150, 14, 0), arm_r=(40, 20, 0), head=(26, 0, 0), body=(5, 0, 0), tip=(-.25, -.30, .92))
OPEN = dict(arm_l=(96, 62, 0), arm_r=(84, 60, 0), head=(14, 0, 0), body=(4, 0, 0), tip=(-.92, .22, .30), edge=(0, -1, .1))
DOWN = dict(arm_l=(34, 52, 0), arm_r=(30, 50, 0), head=(-6, 0, 0), body=(-4, 0, 0), leg_r=(-10, 6, 0), leg_l=(12, 6, 0), tip=(-.80, -.42, .42), edge=(0, -1, -.4))
STILL = dict(arm_l=(20, 34, 0), arm_r=(24, 36, 0), head=(2, 0, 0), leg_r=(-6, 6, 0), leg_l=(8, 6, 0), tip=(-.62, -.50, .60))
pose, turns = act(90, (7, smooth, UP), (13, smooth, UP), (21, smooth, OPEN), (26, smooth, {**OPEN, "head": (18, 0, 0)}), (32, pull, DOWN), (40, smooth, STILL), (62, smooth, STILL), (70, smooth, {**UP, "arm_l": (142, 8, 0), "arm_r": (24, 14, 0)}), (78, smooth, dict(head=(-16, 0, 0), arm_l=(150, -18, 0))), (83, smooth, dict(head=(3, 6, 5), arm_l=(148, -20, 0))), more=lambda t: cloth(t, 24, 58, 26, 7, .8))
