"""Ram for the Gate: they wave it up from behind like an old waggoner, point the great hand at the gate, and when it swings they push along with their whole shoulder; then they stand and watch it go. The magic is TitanMoves.ram."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 54
GO = dict(arm_r=(94, 14, 0), arm_l=(34, 12, 0), head=(2, 0, 0), body=(-18, 10, 0), leg_r=(-30, 5, 0), leg_l=(32, 5, 0), root=(-.14,), robe=(12, 0, 0), sash=(-10, 0, 0))
pose, turns = move(54, (6, smooth, dict(arm_r=(150, 20, 0), head=(4, 34, 0), body=(6, 10, 0))), (13, smooth, dict(arm_r=(136, 30, 0), arm_l=(26, 14, 0), head=(6, 0, 0), body=(12, 0, 0), leg_r=(10, 5, 0), leg_l=(-8, 5, 0))), (19.5, snap, GO), (25, smooth, GO), (34, smooth, dict(arm_r=(70, 30, 0), head=(6, 0, 0))), (42, smooth, dict(arm_r=(60, 40, 0), head=(-4, 12, 0))))
