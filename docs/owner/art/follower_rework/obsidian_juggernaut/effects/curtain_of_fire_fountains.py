"""Curtain of Fire Fountains: down on one knee, the fingers of both hands go into the ground side by side; a heave, and it is torn apart like bread, arms wide; they stay open while the curtain stands, then the hands come together and shut it. The magic is JuggernautMoves.curtain."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from jg import *
DURATION = 78
KNEE = dict(leg_l=(72, 8, 0), leg_r=(-46, 8, 0), root=(-.32,)); OPEN = dict(arm_r=(62, 52, 0), arm_l=(58, 56, 0), body=(-4, 0, 0), head=(12, 0, 0), spines=(-7, 0, 0), leg_l=(26, 14, 0), leg_r=(-26, 14, 0), root=(-.10,))
pose, turns = move(78, (2.5, smooth, dict(arm_r=(84, 6, 0), arm_l=(78, 2, 0), body=(4, 0, 0), head=(4, 0, 0))), (6, snap, dict(arm_r=(44, 4, 0), arm_l=(46, -2, 0), body=(-14, 0, 0), head=(-8, 0, 0), **KNEE)), (9, smooth, dict(arm_r=(42, 6, 0), arm_l=(44, 0, 0), body=(-15, 0, 0), head=(-6, 0, 0), **KNEE)),
    (15, smooth, OPEN), (18, ease, {**OPEN, "arm_r": (70, 56, 0), "arm_l": (66, 60, 0)}), (54, smooth, {**OPEN, "arm_r": (66, 50, 0), "arm_l": (60, 54, 0)}), (66, smooth, dict(arm_r=(62, 4, 0), arm_l=(60, 0, 0), body=(-4, 0, 0), head=(-4, 0, 0), leg_l=(14, 10, 0), leg_r=(-14, 10, 0))), (70, smooth, dict(arm_r=(58, 6, 0), arm_l=(56, 2, 0), body=(-4, 0, 0))))
