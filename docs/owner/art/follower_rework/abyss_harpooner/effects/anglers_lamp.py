"""Angler's Lamp: he bends forward so that the lamp hangs out over the dark, blows it off, stands quite still with one hand held out over the dark, and shuts it. The magic is HarpoonerMoves.angler."""
from harpoon_pose import *
DURATION = 62
STILL = dict(arm_r=(18, 14, -10), arm_l=(74, 26, 0), leg_r=(12, 5, 0), leg_l=(-14, 5, 0), body=(8, 0, 0), head=(6, 0, 0), aim=(-.35, .75, .55))
pose, turns = move(DURATION, (4, smooth, dict(arm_r=(24, 14, -16), arm_l=(84, 14, 0), leg_r=(10, 5, 0), leg_l=(-12, 5, 0), body=(16, 0, 0), head=(16, 0, 0), aim=(-.3, .6, .7))), (10, smooth, STILL), (16, line, dict(STILL, body=(10, 0, 0))),
                   (18, pull, dict(STILL, arm_l=(92, 34, 0), body=(2, 0, 0))), (20, snap, dict(STILL, arm_l=(62, 4, 0), body=(16, 0, 0), leg_l=(-22, 5, 0))), (32, line, dict(STILL, arm_l=(58, 4, 0), body=(14, 0, 0), leg_l=(-20, 5, 0))), (44, smooth, dict(arm_r=(30, 12, -20), arm_l=(24, 14, 0), leg_r=(4, 3, 0), leg_l=(-6, 3, 0), body=(3, 0, 0), aim=(-.38, .6, .7))))
HIDE = (1, 57, ("lure",))
def effect(m, t): pass
