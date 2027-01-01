"""Wind's Blessing (buff, 58 ticks, lands 16): one long whistle on two fingers, then he throws the arm up with the wind and looks at the carp. Mast and carp are GaleMoves.blessing"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gale_pose import *
DURATION = 58
ALLIES = [(-2.6, 2.0), (2.7, 1.2), (.9, 3.8)]
pose, turns = move(58, (4, smooth, dict(arm_l=(128, -34, 0), head=(-4, 0, 0), spear=(-.1, 1, .25), arm_r=(50, 10, 0))), (12, smooth, dict(arm_l=(130, -35, 0), head=(-16, 0, 0), body=(-6, 0, 0), spear=(-.1, 1, .25), arm_r=(50, 12, 0))), (16, snap, dict(arm_l=(158, 22, 0), arm_r=(84, 16, 0), head=(-10, 0, 0), body=(4, 0, 0), spear=(-.1, .75, .65), leg_l=(14, 2, 0), leg_r=(-10, 2, 0))),
                   (40, smooth, dict(arm_l=(146, 28, 0), arm_r=(74, 14, 0), head=(-14, 12, 0), spear=(-.1, .9, .45), leg_l=(8, 2, 0), leg_r=(-6, 2, 0))))
def effect(m, t): pass
