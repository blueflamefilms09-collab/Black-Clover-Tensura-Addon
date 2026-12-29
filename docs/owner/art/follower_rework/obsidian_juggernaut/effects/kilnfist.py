"""Kilnfist: the great fist is held before the furnace in the breast until it glows, is torn back behind the shoulder with a turn of the hips, and struck straight forward out of the legs; it stays there while the glass freezes, and is jerked back when it breaks. The magic is JuggernautMoves.kiln (KILN there has the same arm)."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from jg import *
DURATION = 42
SET = dict(leg_r=(-26, 11, 0), leg_l=(28, 11, 0), root=(-.10,))
pose, turns = move(42, (4, smooth, dict(arm_r=(66, -24, 0), arm_l=(58, 4, 0), head=(-16, 0, 0), body=(-4, 0, 0))), (8.5, smooth, dict(arm_r=(70, -26, 0), arm_l=(62, 2, 0), head=(-18, 0, 0), body=(-5, 0, 0))),
    (11.2, smooth, dict(arm_r=(22, 34, 0), arm_l=(74, 8, 0), head=(0, 0, 0), body=(2, 0, 0), yaw=(0, -34, 0), spines=(-6, 0, 0), leg_r=(-22, 12, 0), leg_l=(16, 12, 0), root=(-.08,))), (13, snap, dict(arm_r=(90, 26, 0), arm_l=(-26, 34, 0), body=(-7, 0, 0), yaw=(0, 30, 0), spines=(8, 0, 0), **SET)),
    (24, smooth, dict(arm_r=(88, 24, 0), arm_l=(-18, 34, 0), body=(-5, 0, 0), yaw=(0, 26, 0), **SET)), (30, smooth, dict(arm_r=(88, 24, 0), arm_l=(-18, 34, 0), body=(-5, 0, 0), yaw=(0, 26, 0), **SET)), (32, snap, dict(arm_r=(62, 28, 0), arm_l=(4, 26, 0), yaw=(0, 8, 0))))
