"""Boulder Toss: club and shield are put down, both arms go into the ground to the elbows and pull; what comes up is lifted over the head, held there on bent knees, and thrown with the whole body; he looks after it, then takes his things again. The magic is StoneMoves.boulder."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from st import *
DURATION = 46
HIDE = (2, 39, ("weapon",))                                    # both hands are busy: the magic shows club and shield standing beside him
DIG = dict(arm_r=(44, -4, 0), arm_l=(44, -4, 0), body=(-34, 0, 0), head=(-16, 0, 0), leg_r=(-34, 8, 0), leg_l=(40, 8, 0), root=(-.30,), stones=(8, 0, 0))
OVER = dict(arm_r=(170, 14, 0), arm_l=(170, 14, 0), body=(6, 0, 0), head=(14, 0, 0), leg_r=(-14, 9, 0), leg_l=(14, 9, 0), root=(-.05,))
pose, turns = move(46, (2.6, smooth, DIG), (4.4, smooth, {**DIG, "body": (-30, 0, 0), "root": (-.34,)}), (8.5, ease, OVER), (11.2, smooth, {**OVER, "arm_r": (184, 16, 0), "arm_l": (184, 16, 0), "body": (15, 0, 0), "root": (-.12,)}),
    (13, snap, dict(arm_r=(74, 6, 0), arm_l=(74, 6, 0), body=(-24, 0, 0), head=(6, 0, 0), leg_r=(-30, 6, 0), leg_l=(36, 6, 0), root=(-.12,))), (18, smooth, dict(arm_r=(48, 12, 0), arm_l=(40, 14, 0), body=(-14, 0, 0), leg_r=(-22, 5, 0), leg_l=(26, 5, 0), root=(-.06,))), (28, smooth, dict(arm_r=(14, 22, 0), arm_l=(12, 24, 0), body=(4, 0, 0), head=(6, 0, 0))), (36, smooth, dict(arm_r=(30, 22, 0), arm_l=(30, 22, 0), body=(-14, 0, 0), head=(-12, 0, 0), root=(-.04,))), (39, smooth, dict(arm_r=(18, 14, 0), arm_l=(20, 14, 0))))
