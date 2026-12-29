"""The Hand Says No: they look into the open great hand, lift it slowly, palm forward, the shield drawn aside; one short push from the shoulder, one step; then the hand sinks and shakes off the dust. The magic is TitanMoves.hand."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 46
STOP = dict(arm_r=(96, 6, 0), arm_l=(16, 26, 0), head=(4, 0, 0), body=(-4, -8, 0), leg_r=(-16, 4, 0), leg_l=(18, 4, 0), robe=(6, 0, 0))
pose, turns = move(46, (4, smooth, dict(arm_r=(70, 16, 40), head=(-14, -14, 0))), (9, smooth, dict(arm_r=(112, 22, 0), arm_l=(12, 20, 0), head=(6, 0, 0), body=(8, -4, 0), leg_r=(8, 4, 0), leg_l=(-6, 4, 0))), (13.5, snap, STOP), (24, smooth, STOP), (32, smooth, dict(arm_r=(60, 30, 0), head=(-8, -8, 0))), (36, smooth, dict(arm_r=(50, 44, 20), head=(-10, -16, 0))))
