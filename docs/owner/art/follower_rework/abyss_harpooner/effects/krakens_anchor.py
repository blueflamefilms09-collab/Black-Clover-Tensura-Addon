"""Kraken's Anchor: the harpoon goes up while the sigil draws itself, points where the anchor falls, and then both arms haul in what holds on to it. The magic is HarpoonerMoves.kraken."""
from harpoon_pose import *
DURATION = 92
UP = dict(arm_r=(158, 14, 0), arm_l=(38, 34, 0), leg_r=(-14, 6, 0), leg_l=(12, 6, 0), body=(-4, 0, 0), head=(12, 0, 0), aim=(.10, .97, .22))
pose, turns = move(DURATION, (12, smooth, UP), (17, smooth, UP), (23, snap, dict(arm_r=(74, 8, 0), arm_l=(20, 40, 0), leg_r=(-22, 6, 0), leg_l=(20, 6, 0), body=(8, 0, 0), head=(-4, 0, 0), aim=(0, -.10, 1))),
                   (32, smooth, dict(arm_r=(84, 6, 0), arm_l=(80, 14, 0), leg_r=(-22, 6, 0), leg_l=(20, 6, 0), body=(8, 0, 0), head=(6, 0, 0), aim=(0, .06, 1))), (36, snap, dict(arm_r=(34, 12, 0), arm_l=(44, 6, 0), leg_r=(18, 6, 0), leg_l=(-16, 6, 0), body=(-7, 0, 0), head=(4, 0, 0), aim=(.04, .22, 1))),
                   (54, smooth, dict(arm_r=(22, 14, 0), arm_l=(34, 8, 0), leg_r=(22, 6, 0), leg_l=(-18, 6, 0), body=(-10, 0, 0), head=(6, 0, 0), aim=(.05, .30, 1))), (72, smooth, dict(arm_r=(40, 10, -10), arm_l=(20, 10, 0), leg_r=(4, 4, 0), leg_l=(-4, 4, 0), head=(-6, 0, 0), aim=(-.15, .30, .95))))
def effect(m, t): pass
