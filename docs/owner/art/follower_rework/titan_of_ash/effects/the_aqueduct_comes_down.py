"""The Aqueduct Comes Down: the great hand rises palm up and the arches rise with it; they look along it for a breath; then the hand turns over and one knock of the shield on the ground is enough. They stand in the dust and watch the last arch until it falls, too. The magic is TitanMoves.aqueduct."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 88
UP = dict(arm_r=(112, 30, 40), arm_l=(30, 14, 0), head=(12, 0, 0), body=(5, 0, 0), leg_r=(-10, 6, 0), leg_l=(10, 6, 0), robe=(-5, 0, 0))
KNOCK = dict(arm_r=(44, 20, -30), arm_l=(34, 14, 0), head=(-8, 0, 0), body=(-14, 0, 0), leg_r=(-22, 6, 0), leg_l=(26, 6, 0), root=(-.10,), robe=(10, 0, 0), sash=(-8, 0, 0))
pose, turns = move(88, (5, smooth, dict(arm_r=(36, 24, 30), body=(-10, 0, 0), head=(-8, 0, 0), leg_r=(-10, 6, 0), leg_l=(10, 6, 0))), (26, smooth, UP), (28, smooth, {**UP, "arm_r": (120, 32, 44)}), (31, snap, KNOCK), (38, smooth, KNOCK), (46, smooth, dict(arm_r=(80, 18, -20), arm_l=(30, 12, 0), head=(4, 0, 0), leg_r=(-10, 6, 0), leg_l=(10, 6, 0))), (60, smooth, dict(arm_r=(70, 24, 0), head=(6, 14, 0))), (66, smooth, dict(arm_r=(64, 34, 0), head=(4, -12, 0))), (72, smooth, dict(arm_r=(60, 40, 0), head=(-10, 0, 0))))
