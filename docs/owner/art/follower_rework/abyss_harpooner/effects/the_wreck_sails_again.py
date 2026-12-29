"""The Wreck Sails Again: he hails the fog, harpoon held high like a signal, and waves her down the line with the whole arm. The magic is HarpoonerMoves.wreck."""
from harpoon_pose import *
DURATION = 80
pose, turns = move(DURATION, (8, smooth, dict(arm_r=(168, 12, 0), arm_l=(112, 20, 30), leg_r=(6, 6, 0), leg_l=(-6, 6, 0), body=(-6, 0, 0), head=(-10, 0, 0), aim=(-.10, 1, .05))), (17, line, dict(arm_r=(172, 10, 0), arm_l=(116, 18, 30), leg_r=(6, 6, 0), leg_l=(-6, 6, 0), body=(-9, 0, 0), head=(-12, 0, 0), aim=(-.06, 1, -.10))),
                   (22, snap, dict(arm_r=(86, 6, 0), arm_l=(20, 34, 0), leg_r=(-28, 6, 0), leg_l=(24, 6, 0), body=(12, 0, 0), head=(-6, 0, 0), aim=(0, .06, 1))), (50, line, dict(arm_r=(90, 6, 0), arm_l=(16, 30, 0), leg_r=(-26, 6, 0), leg_l=(22, 6, 0), body=(8, 0, 0), head=(-6, 0, 0), aim=(0, .12, 1))), (62, smooth, dict(arm_r=(50, 14, -10), arm_l=(14, 16, 0), leg_r=(-8, 4, 0), leg_l=(8, 4, 0), body=(4, 0, 0), head=(4, 0, 0), aim=(-.2, .1, 1))))
def effect(m, t): pass
