"""Brick by Brick: a hard knock on the ground at once, the hammer stays in the crack; then they wrench it up like a lever and the bricks come up with it. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 34
LOW = dict(leg_r=(-24, 5, 0), leg_l=(26, 5, 0), root=(-.06,), arm_l=(84, 8, -34)); UP = dict(leg_r=(-12, 4, 0), leg_l=(12, 4, 0), arm_l=(84, 6, -34))
def state(t): return hg.at(t, (2.4, hg.smooth, dict(arm_r=(150, 14, -6), head_up=128, head=(10, 0, 0), root=(.02,), **UP)), (4, hg.snap, dict(arm_r=(50, 12, -4), head_up=-29, head=(-16, 0, 0), **LOW)), (7.6, hg.smooth, dict(arm_r=(46, 12, -4), head_up=-26, head=(-18, 0, 0), **LOW)),
    (9.6, hg.snap, dict(arm_r=(88, 14, -8), head_up=52, head=(4, 0, 0), **UP)), (13, hg.smooth, dict(arm_r=(104, 14, -8), head_up=76, head=(8, 0, 0), **UP)), (20, hg.smooth, dict(arm_r=(100, 14, -8), head_up=74, head=(4, 0, 0), **UP)), (24, hg.smooth, dict(arm_r=(66, 14, -10), head_up=56, **UP)), (32, hg.smooth, {}))
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
