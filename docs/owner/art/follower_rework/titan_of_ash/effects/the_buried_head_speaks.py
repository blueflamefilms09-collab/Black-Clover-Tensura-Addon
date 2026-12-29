"""The Buried Head Speaks: they feel it in their feet, turn an ear to the hill behind, open both arms while it lifts itself out; they breathe in with it, and at the word lean into the wind with the shield before them. At the end they bow to it a little. The magic is TitanMoves.head."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 84
OPEN = dict(arm_r=(66, 74, 20), arm_l=(40, 40, 0), head=(12, 0, 0), body=(5, 0, 0), leg_r=(-8, 10, 0), leg_l=(8, 10, 0), robe=(-6, 0, 0))
WORD = dict(arm_r=(96, 10, 0), arm_l=(58, 6, 0), head=(-16, 0, 0), body=(-16, 0, 0), leg_r=(-26, 8, 0), leg_l=(30, 8, 0), root=(-.14,), robe=(26, 0, 0), sash=(-30, 0, 0), tongue=(-24, 0, 0), hair=(-10, 0, 0))
pose, turns = move(84, (5, smooth, dict(head=(-6, 40, 0), root=(-.06,), leg_r=(-6, 8, 0), leg_l=(8, 8, 0))), (20, smooth, OPEN), (33, smooth, {**OPEN, "arm_r": (76, 84, 24), "body": (9, 0, 0), "head": (18, 0, 0)}), (37.5, snap, WORD), (50, smooth, WORD), (60, smooth, dict(head=(-20, 0, 0), body=(-12, 0, 0), arm_r=(40, 30, 0))), (68, smooth, dict(head=(-20, 0, 0), body=(-12, 0, 0), arm_r=(40, 30, 0))))
