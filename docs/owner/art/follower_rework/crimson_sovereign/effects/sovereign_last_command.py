"""Last Command: the decree staff lies in his left fist; he breaks it over the raised knee and lets it fall; the arm goes up while his guards rise; one word, the arm forward: they shout. Then the hand sinks, and they with it. The magic is CrimsonBMoves.lastCommand."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cb import *
DURATION = 90
SHOW = dict(arm_l=(96, -8, 0), head=(-4, 0, 0), arm_r=(10, 10, 0), tip=(-.20, -.40, .88))
LIFT = dict(arm_l=(128, -6, 0), head=(-6, 0, 0), arm_r=(6, 16, 0), body=(4, 0, 0), tip=(-.30, -.42, .85))
SNAP = dict(arm_l=(58, -10, 0), leg_l=(84, 0, 0), head=(-20, 0, 0), body=(-9, 0, 0), arm_r=(-6, 20, 0), tip=(-.36, -.40, .80))
RAISE = dict(arm_r=(168, 8, 0), arm_l=(6, 16, 0), head=(8, 0, 0), body=(4, 0, 0), tip=(-.05, .97, .22), edge=(0, -.2, 1))
SAY = dict(arm_r=(92, 4, 0), arm_l=(-14, 20, 0), head=(4, 0, 0), body=(-9, 0, 0), leg_l=(24, 4, 0), leg_r=(-20, 4, 0), root=-.05, tip=(-.02, .06, 1), edge=(0, -1, .06))
pose, turns = act(90, (4, smooth, SHOW), (7, smooth, LIFT), (9.3, pull, SNAP), (12, smooth, SNAP), (17, smooth, dict(arm_l=(20, 26, 0), head=(4, 0, 0))), (24, smooth, RAISE), (27, smooth, {**RAISE, "body": (8, 0, 0)}), (30, pull, SAY), (54, smooth, SAY), (64, smooth, dict(head=(-6, 0, 0))), (78, smooth, dict(head=(-10, 0, 0))), more=lambda t: cloth(t, 29, 56, 30, 7, .8, 3))
