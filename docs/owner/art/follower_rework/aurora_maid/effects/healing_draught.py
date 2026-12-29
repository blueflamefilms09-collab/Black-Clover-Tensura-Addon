"""Healing Draught: a small nudge from under the tray, and the bottle hops off it; she holds her ear a little away as the cork pops, then the open hand waves the drops on their way. The magic is MaidMoves.bottle."""
from maid_pose import *
DURATION = 48
ALLIES = [(3.0, 2.4), (-3.4, 1.2), (.8, 4.4)]
NUDGE = dict(arm_l=(112, 40, 0), body=(-4, 0, 0), head=(-10, 0, 0)); DUCK = dict(arm_l=(84, 50, 0), head=(6, 0, 14), body=(6, 0, 6), arm_r=(52, 34, 0)); WAVE = dict(arm_r=(66, 64, 0), arm_l=(92, 62, 0), head=(-8, 0, 0), body=(-4, 0, -6))
pose = move(DURATION, (2, smooth, dict(arm_l=(72, 50, 0), body=(5, 0, 0))), (5, snap, NUDGE), (9, smooth, DUCK), (11, snap, WAVE), (30, line, dict(WAVE, arm_r=(60, 58, 0))), (39, smooth, dict(arm_l=(98, 46, 0), head=(-6, 0, 0))), (43, smooth, dict(head=(12, 0, 0), body=(8, 0, 0))))
def effect(m, t): pass
