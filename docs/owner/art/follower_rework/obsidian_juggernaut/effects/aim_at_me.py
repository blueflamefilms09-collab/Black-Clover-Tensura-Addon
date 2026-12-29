"""Aim at Me: both hands take hold of the breast, press, and pull its slabs apart with the chest pushed out and the head thrown back; the arms stay wide open, a challenge; then they clap together and the doors slam. The magic is JuggernautMoves.oven."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from jg import *
DURATION = 54
WIDE = dict(leg_r=(-8, 14, 0), leg_l=(8, 14, 0), root=(-.05,)); GRIP = dict(arm_r=(60, -26, 0), arm_l=(66, -30, 0), head=(-14, 0, 0), body=(-4, 0, 0), **WIDE); OPEN = dict(arm_r=(48, 64, 0), arm_l=(42, 70, 0), head=(16, 0, 0), body=(6, 0, 0), spines=(-9, 0, 0), **WIDE)
pose, turns = move(54, (5, smooth, GRIP), (11.5, smooth, {**GRIP, "arm_r": (62, -20, 0), "arm_l": (68, -24, 0), "head": (-18, 0, 0)}), (16, snap, OPEN), (18, ease, {**OPEN, "arm_r": (52, 70, 0), "arm_l": (46, 76, 0)}), (38, smooth, OPEN), (40, smooth, {**OPEN, "arm_r": (50, 74, 0), "arm_l": (44, 80, 0)}), (42, snap, dict(arm_r=(78, -22, 0), arm_l=(82, -26, 0), head=(-10, 0, 0), body=(-5, 0, 0), **WIDE)), (46, smooth, dict(arm_r=(72, -18, 0), arm_l=(76, -20, 0), head=(-8, 0, 0), **WIDE)))
