"""Blood Tithe: he holds the empty goblet out in his left hand, lets go of it over the chest, and lifts the hand: the blood follows it; at the end he takes the goblet back and drinks to them. The magic is CrimsonBMoves.bloodTithe."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cb import *
DURATION = 56
HOLD = dict(arm_l=(92, 2, 0), head=(-4, -6, 0), body=(-2, 0, 0), tip=(-.30, -.34, .89))
GIVE = dict(arm_l=(104, -6, 0), head=(2, -4, 0), arm_r=(6, 14, 0), tip=(-.40, -.44, .80))
LIFT = dict(arm_l=(150, 16, 0), head=(16, 0, 0), body=(6, 0, 0), arm_r=(-10, 22, 0), tip=(-.46, -.52, .70), root=0.)
KEEP = dict(arm_l=(136, 30, 0), head=(12, 0, 0), body=(4, 0, 0), arm_r=(-6, 20, 0), tip=(-.44, -.50, .74))
pose, turns = act(56, (4, smooth, HOLD), (8, smooth, HOLD), (12, smooth, GIVE), (18.5, pull, LIFT), (36, smooth, KEEP), (45, smooth, dict(arm_l=(84, 0, 0), head=(-2, -4, 0))), (50, smooth, dict(arm_l=(100, -8, 0), head=(0, 0, 0))), more=lambda t: cloth(t, 17, 34, 22, 5, .7))
