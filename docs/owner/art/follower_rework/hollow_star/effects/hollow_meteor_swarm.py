"""Meteor Swarm: she calls the dead worlds with staff and hand, lets them hang, and lowers the hand slowly while they come down. The magic is HollowAMoves.swarm"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowa_poses import *
DURATION = 66
pose, turns = move(66, (9, smooth, dict(arm_l=(166, 16, 0), arm_r=(108, 14, 0), head=(-24, 0, 0), body=(-7, 0, 0))), (15, smooth, dict(arm_l=(168, 16, 0), arm_r=(112, 14, 0), head=(-24, 0, 0), body=(-8, 0, 0))), (22, snap, dict(arm_l=(96, 14, 0), arm_r=(88, 14, 0), head=(-4, 0, 0), body=(4, 0, 0))), (46, smooth, dict(arm_l=(66, 18, 0), arm_r=(78, 14, 0), head=(4, 0, 0), body=(4, 0, 0))))
def effect(m, t): pass
