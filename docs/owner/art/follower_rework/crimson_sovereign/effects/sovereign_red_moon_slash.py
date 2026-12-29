"""Red Moon Slash: the sword lies level before his face, both hands on it, and he looks at the moon in the steel; the moon leaves it, he follows it up with the blade over his head, and cuts straight down. The magic is CrimsonBMoves.redMoonSlash."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cb import *
DURATION = 58
LEVEL = dict(arm_r=reach(-.42, 1.26, .55), arm_l=(92, -20, 0), head=(-6, 0, 0), tip=(.99, .03, .12), edge=(0, -1, 0))
HIGH = dict(arm_r=(172, -6, 0), both=1., head=(16, 0, 0), body=(9, 0, 0), leg_l=(16, 3, 0), leg_r=(-14, 4, 0), tip=(.10, .62, -.78), edge=(0, .78, .62))
CUT = dict(arm_r=(52, -10, 0), both=1., head=(-6, 0, 0), body=(-17, 0, 0), leg_l=(32, 3, 0), leg_r=(-28, 5, 0), root=-.10, tip=(.05, -.42, .90), edge=(0, -.90, -.42))
pose, turns = act(58, (4, smooth, LEVEL), (9, smooth, LEVEL), (15.5, smooth, HIGH), (17.6, smooth, {**HIGH, "body": (12, 0, 0)}), (20.2, pull, CUT), (30, smooth, CUT), (42, smooth, dict(arm_r=(30, 14, 0), tip=(-.3, -.45, .84))), more=lambda t: cloth(t, 19, 32, 34, 8, .9, 3))
