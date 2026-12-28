"""One Foot of the Colossus: they look up, lift the hand and one knee as if the leg up there were theirs, wait, and tread down hard; then turn on the heel a little, as it does. The magic is TitanMoves.foot."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 52
UP = dict(arm_r=(138, 20, 0), arm_l=(30, 26, 0), head=(16, 0, 0), body=(8, 0, 0), leg_r=(62, 6, 0), leg_l=(-4, 4, 0), robe=(10, 0, 0))
DOWN = dict(arm_r=(38, 14, 0), arm_l=(30, 20, 0), head=(-6, 0, 0), body=(-14, 0, 0), leg_r=(20, 8, 0), leg_l=(-16, 8, 0), root=(-.10,), robe=(-8, 0, 0))
pose, turns = move(52, (5, smooth, dict(arm_r=(100, 26, 0), head=(20, 0, 0))), (12, smooth, UP), (16.5, smooth, {**UP, "arm_r": (146, 20, 0)}), (20, snap, DOWN), (25, smooth, DOWN), (31, smooth, {**DOWN, "yaw": (22,), "head": (-4, -10, 0)}), (36, smooth, {**DOWN, "yaw": (-10,), "arm_r": (50, 30, 0)}), (43, smooth, {}))
