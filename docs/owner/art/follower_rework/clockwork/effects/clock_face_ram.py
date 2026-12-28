"""Clock-Face Ram: it leans in behind the ram, both fists on the bar, and pushes it down the lane with short heavy steps. Its shield is away while it is the ram. Only the body is baked here."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from clock_poses import *
from math import sin
DURATION, HIDE = 38, (1, 37, ("weapon",))
def PUSH(t, w): s = sin(t * 1.15) * w; return dict(arm_r=(70, 4, 0), arm_l=(70, 4, 0), body=(19, 0, 0), head=(-12, 0, 0), leg_r=(-6 + 38 * s, 4, 0), leg_l=(-6 - 38 * s, 4, 0), root=(-.08,))
pose = lambda t: at(t, (4, smooth, PUSH(t, .3)), (8, smooth, PUSH(t, 1)), (9.5, snap, dict(PUSH(t, .6), body=(8, 0, 0), head=(-4, 0, 0))), (12, smooth, PUSH(t, 1)), (20, smooth, PUSH(t, .8)), (27, smooth, dict(PUSH(t, 0), body=(-4, 0, 0), leg_r=(-24, 5, 0), leg_l=(16, 5, 0))), (37, smooth, {}))
def effect(m, t): pass
