"""Shatter Ground: he heaves the shield up over his shoulder and drives its lower edge into the ground before him. The magic is BulwarkBMoves.shatter"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwarkb_poses import *
DURATION = 46
pose = move(46, (3.2, smooth, dict(arm_r=(136, 6, 10), arm_l=(30, 0, 24), body=(-8, 0, 0), leg_l=(16, 4, 6), leg_r=(-12, 4, 6), head=(-6, 0, 0))), (5.6, snap, dict(arm_r=(20, -4, 10), arm_l=(-34, 0, 22), body=(24, 0, 0), leg_l=(66, 4, 6), leg_r=(-56, 4, 6), head=(-14, 0, 0), root=(-.36,))), (22, smooth, dict(arm_r=(22, -4, 10), arm_l=(-30, 0, 22), body=(20, 0, 0), leg_l=(62, 4, 6), leg_r=(-52, 4, 6), head=(-14, 0, 0), root=(-.33,))))
