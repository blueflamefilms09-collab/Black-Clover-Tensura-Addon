"""Glass Mountain Fist: the great fist is pressed towards the ground while the mould melts, then it is lifted slowly, heavier and heavier, over the head; it comes down on one knee, stays in the ground until the mountain rings, and the fist is clenched when it breaks. The magic is JuggernautMoves.mountain."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from jg import *
DURATION = 94
WIDE = dict(leg_r=(-16, 12, 0), leg_l=(18, 12, 0), root=(-.04,)); DOWN = dict(arm_r=(46, 12, 0), arm_l=(-6, 40, 0), leg_l=(74, 8, 0), leg_r=(-48, 6, 0), root=(-.34,), body=(-12, 0, 0), head=(4, 0, 0))
pose, turns = move(94, (7, smooth, dict(arm_r=(42, 24, 0), arm_l=(34, 26, 0), head=(-14, 0, 0), body=(-7, 0, 0), **WIDE)), (13, smooth, dict(arm_r=(46, 24, 0), arm_l=(36, 28, 0), head=(-12, 0, 0), body=(-7, 0, 0), **WIDE)),
    (26, smooth, dict(arm_r=(150, 20, 0), arm_l=(-10, 46, 0), head=(16, 0, 0), body=(5, 0, 0), spines=(-6, 0, 0), **WIDE)), (35.5, smooth, dict(arm_r=(172, 16, 0), arm_l=(-22, 52, 0), head=(20, 0, 0), body=(9, 0, 0), spines=(-9, 0, 0), leg_r=(-20, 12, 0), leg_l=(12, 12, 0), root=(.02,))),
    (40, snap, {**DOWN, "spines": (8, 0, 0)}), (43, ease, {**DOWN, "root": (-.30,)}), (58, smooth, DOWN), (68, smooth, dict(arm_r=(30, 24, 0), arm_l=(24, 24, 0), head=(8, 0, 0), **WIDE)), (75, smooth, dict(arm_r=(74, 18, 0), arm_l=(20, 26, 0), head=(4, 0, 0), **WIDE)), (77.5, snap, dict(arm_r=(56, 26, 0), arm_l=(16, 30, 0), head=(0, 0, 0), body=(-5, 0, 0), **WIDE)), (84, smooth, dict(arm_r=(40, 24, 0))))
