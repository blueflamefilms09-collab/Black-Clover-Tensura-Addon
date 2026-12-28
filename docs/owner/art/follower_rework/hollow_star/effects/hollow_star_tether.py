"""Star Tether: the anchor hangs from her free hand, one swing back, the throw; the chain goes taut and she hauls it in past her hip. The magic is HollowAMoves.tether, which holds the same angles of the hand"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowa_poses import *
DURATION = 46
pose, turns = move(46, (4, smooth, dict(arm_l=(-52, 16, 0), body=(-4, 0, 0))), (8, snap, dict(arm_l=(112, 8, 0), body=(12, 0, 0), leg_l=(18, 2, 0), leg_r=(-14, 2, 0))), (16, smooth, dict(arm_l=(92, 6, 0), body=(6, 0, 0), leg_l=(16, 2, 0), leg_r=(-14, 2, 0))), (20, smooth, dict(arm_l=(86, 6, 0), body=(-8, 0, 0), leg_l=(20, 2, 0), leg_r=(-18, 2, 0))), (30, smooth, dict(arm_l=(-34, 18, 0), body=(-10, 0, 0), leg_l=(18, 2, 0), leg_r=(-16, 2, 0))), (36, smooth, dict(arm_l=(-10, 18, 0))))
def effect(m, t): pass
