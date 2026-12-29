"""Ice Prison: one blade is lifted under the water that is not there yet and pulls it up; she holds it, turns the other dagger and knocks once with its handle: that is enough. The magic is WinterMoves.prison."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 62
DIP = dict(arm_r=(38, 6, 0), arm_l=(34, 10, 0), body=(-22, 0, 0), head=(4, 0, 0), leg_r=(-26, 7, 0), leg_l=(28, 7, 0), root=(-.20,), tail=(10, 0, 0))
LIFT = dict(arm_r=(148, 14, 0), arm_l=(60, 44, 0), body=(10, 0, 0), head=(14, 0, 0), leg_r=(-14, 6, 0), leg_l=(16, 6, 0), root=(.03,), tail=(18, 0, 0), mane=(-10, 0, 0))
HOLD = {**LIFT, "arm_r": (128, 14, 0), "body": (2, 0, 0), "head": (6, 0, 0), "root": (0,)}
BACK = dict(arm_r=(96, 28, 60), arm_l=(20, 16, 0), body=(6, 0, 0), head=(4, 0, 0), leg_r=(-12, 6, 0), leg_l=(14, 6, 0))
pose, turns = move(62, (8, smooth, DIP), (11, smooth, {**DIP, "root": (-.24,)}), (17, snap, LIFT), (24, ease, HOLD), (32, smooth, {**HOLD, "tail": (12, 10, 0)}), (38, smooth, BACK), (40.5, snap, {**BACK, "arm_r": (74, -6, 60), "body": (-14, 0, 0), "leg_r": (-28, 6, 0), "leg_l": (24, 6, 0), "root": (-.08,), "tail": (22, 0, 0)}), (45, ease, {**BACK, "arm_r": (70, 0, 40), "body": (-8, 0, 0)}), (53, smooth, dict(head=(4, 0, 0), tail=(6, 0, 0))))
