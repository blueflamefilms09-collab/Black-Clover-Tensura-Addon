"""Club Quake: he swings the club back over his shoulder and holds it there while the pebbles gather on it, heavier and heavier; then it comes down in front of him with the whole body, stays, and is pulled out with a jerk. The magic is StoneMoves.quake."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from st import *
DURATION = 44
UP = dict(arm_r=(158, 16, 0), arm_l=(40, 26, 0), body=(9, 8, 0), head=(6, -6, 0), leg_r=(-16, 4, 0), leg_l=(14, 4, 0), stones=(0, 0, -8))
HIT = dict(arm_r=(-6, 2, 0), arm_l=(-18, 34, 0), body=(-22, -8, 0), head=(-4, 4, 0), leg_r=(-26, 6, 0), leg_l=(34, 6, 0), root=(-.16,), stones=(10, 0, 0))
pose, turns = move(44, (5.5, smooth, UP), (10.5, smooth, {**UP, "arm_r": (171, 18, 0), "body": (13, 10, 0), "root": (-.05,)}), (14, snap, HIT), (22, smooth, {**HIT, "body": (-19, -8, 0)}), (27, ease, dict(arm_r=(52, 10, 0), body=(-4, 0, 0), leg_r=(-14, 4, 0), leg_l=(18, 4, 0))), (34, smooth, dict(arm_r=(30, 14, 0), head=(-6, 10, 0))))
