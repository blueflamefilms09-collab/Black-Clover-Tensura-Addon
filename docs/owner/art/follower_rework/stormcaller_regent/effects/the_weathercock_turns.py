"""The Weathercock Turns: the sceptre is lifted straight up like the rod of a vane and turned with the wrist; the open hand shows the wind where to come from, three times, each time from another side."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc
DURATION = 60
from sc import smooth
UP = dict(arm_r=(128, 6, -10), rod=(4, 0), arm_l=(56, 4, -36), head=(10, 0, 0), body=(-3, 0, 0), hair=(-4, 0, 0), leg_l=(6, 0, -3), leg_r=(-6, 0, 3))
w = lambda f, o, yaw, m: {**UP, "arm_l": (f, o, -10), "body": (2, yaw, 0), "head": (6, -yaw * .4, 0), "hair": (0, 0, m), "mantle": (12, 0, m * 1.4), "leg_l": (14, 0, -4), "leg_r": (-12, 0, 4)}
sc.make(globals(), (7, smooth, UP), (12, smooth, w(84, 52, -16, 0)), (17, smooth, w(88, -26, 18, 8)), (25, smooth, w(88, -26, 18, 6)), (32, smooth, w(92, 56, -20, -9)), (38, smooth, w(92, 56, -20, -6)), (45, smooth, w(110, 0, 0, 0)), (49, smooth, UP), (60, smooth, {}))
