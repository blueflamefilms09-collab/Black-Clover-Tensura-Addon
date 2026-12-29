"""Whalefall: he sings into the ground, the free hand down; then the whole man lifts with the whale, holds it up there, and lets it fall. The magic is HarpoonerMoves.whale."""
from harpoon_pose import *
DURATION = 88
pose, turns = move(DURATION, (9, smooth, dict(arm_r=(30, 26, 0), arm_l=(52, 10, 0), leg_r=(16, 6, 0), leg_l=(-20, 6, 0), body=(16, 0, 0), head=(20, 0, 0), aim=(-.25, .80, .55))), (12, line, dict(arm_r=(30, 26, 0), arm_l=(48, 12, 0), leg_r=(16, 6, 0), leg_l=(-20, 6, 0), body=(18, 0, 0), head=(22, 0, 0), aim=(-.25, .80, .55))),
                   (24, smooth, dict(arm_r=(150, 24, 0), arm_l=(160, 22, 0), leg_r=(-8, 6, 0), leg_l=(8, 6, 0), body=(-12, 0, 0), head=(-26, 0, 0), aim=(-.20, .95, .20))), (30, line, dict(arm_r=(156, 20, 0), arm_l=(166, 18, 0), leg_r=(-8, 6, 0), leg_l=(8, 6, 0), body=(-15, 0, 0), head=(-28, 0, 0), aim=(-.12, 1, .10))),
                   (36, pull, dict(arm_r=(52, 14, 0), arm_l=(40, 20, 0), leg_r=(-24, 6, 0), leg_l=(22, 6, 0), body=(16, 0, 0), head=(2, 0, 0), aim=(0, -.05, 1))), (52, line, dict(arm_r=(48, 14, 0), arm_l=(34, 20, 0), leg_r=(-22, 6, 0), leg_l=(20, 6, 0), body=(12, 0, 0), head=(-2, 0, 0), aim=(0, .02, 1))))
def effect(m, t): pass
