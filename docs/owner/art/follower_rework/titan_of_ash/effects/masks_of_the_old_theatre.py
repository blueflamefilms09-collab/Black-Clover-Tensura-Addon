"""Masks of the Old Theatre: they bow, as one does before a play; look up at the four over their shoulders, and give every one its cue with the open great hand, one, two, three, four; a small bow at the end. The magic is TitanMoves.masks."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 52
FOES = [(-2.6, 7.2), (2.4, 6.4), (-0.6, 9.8), (3.6, 9.6)]
BOW = dict(arm_r=(48, 78, 0), arm_l=(28, 24, 0), head=(-16, 0, 0), body=(-34, 0, 0), leg_r=(-12, 4, 0), leg_l=(18, 4, 0), root=(-.06,), robe=(8, 0, 0), sash=(-12, 0, 0))
C = lambda o, y, up=96: dict(arm_r=(up, o, 0), arm_l=(24, 14, 0), head=(4, y, 0), body=(-4, 0, 0), leg_r=(-10, 6, 0), leg_l=(12, 6, 0)); W = lambda o, y: C(o, y, 128)
pose, turns = move(52, (5, smooth, BOW), (7, smooth, BOW), (11, smooth, dict(arm_r=(146, 40, 0), arm_l=(24, 18, 0), head=(16, -20, 0), body=(6, 0, 0))), (13, snap, C(34, -20)), (14.6, smooth, W(26, -8)), (16, snap, C(18, -6)), (17.6, smooth, W(10, 6)), (19, snap, C(2, 8)), (20.6, smooth, W(-4, 14)), (22, snap, C(-14, 18)), (29, smooth, C(6, 0, 84)), (36, smooth, dict(arm_r=(60, 40, 0), head=(-4, 0, 0))), (41, smooth, {**BOW, "body": (-18, 0, 0), "root": (0,)}))
