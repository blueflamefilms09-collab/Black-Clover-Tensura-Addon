"""Shadow Breaker: he lifts the shield like a stone out of deep water, holds it over his head, and turns its light on the shadow. The magic is BulwarkBMoves.beacon"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwarkb_poses import *
DURATION = 70
pose = move(70, (6, smooth, dict(arm_r=(30, -10, 20), arm_l=(34, -10, 0), body=(14, 0, 0), head=(8, 0, 0), leg_l=(16, 4, 6), leg_r=(-12, 4, 6))), (20, smooth, dict(arm_r=(120, 0, 20), arm_l=(122, 0, 0), body=(-4, 0, 0), head=(-10, 0, 0))), (28, snap, dict(arm_r=(156, 8, 10), arm_l=(150, 22, 0), body=(-9, 0, 0), head=(-14, 0, 0), leg_l=(10, 4, 10), leg_r=(-8, 4, 10))), (52, smooth, dict(arm_r=(150, 8, 10), arm_l=(142, 24, 0), body=(-7, 0, 0), head=(-12, 0, 0), leg_l=(10, 4, 10), leg_r=(-8, 4, 10))))
