"""Hourglass of Ash: they let ash run out of the great hand, turn the hand over in one slow half circle as the glass turns, and hold it there, quite still, counting; at the end they close the fingers. The magic is TitanMoves.hourglass."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 66
OUT = dict(arm_r=(92, 16, 80), arm_l=(20, 10, 0), head=(2, 0, 0), body=(-4, 0, 0), leg_r=(-10, 5, 0), leg_l=(12, 5, 0))
pose, turns = move(66, (6, smooth, {**OUT, "arm_r": (74, 20, 60), "head": (-6, 0, 0)}), (11, smooth, OUT), (18.5, smooth, {**OUT, "arm_r": (120, 12, -80), "head": (10, 0, 0), "body": (4, 0, 0)}), (20, snap, {**OUT, "arm_r": (78, 12, -80), "head": (0, 0, 0), "body": (-12, 0, 0), "root": (-.08,)}), (26, smooth, {**OUT, "arm_r": (84, 14, -80)}), (48, smooth, {**OUT, "arm_r": (82, 14, -76), "head": (4, 10, 0)}), (53, smooth, {**OUT, "arm_r": (56, 20, -30), "head": (-6, 0, 0)}))
