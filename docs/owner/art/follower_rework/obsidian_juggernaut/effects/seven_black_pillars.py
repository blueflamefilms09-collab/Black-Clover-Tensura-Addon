"""Seven Black Pillars: both fists are drawn apart and knocked together before the breast, twice the ground answers; then they are pressed down side by side while the pillars push up, and he stands guard with the great fist before him. The magic is JuggernautMoves.pillars."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from jg import *
DURATION, ALLIES = 82, ((2.6, 1.8), (-2.6, 1.6), (-1.2, 3.2), (1.6, -2.8))
W_ = dict(leg_r=(-12, 13, 0), leg_l=(14, 13, 0), root=(-.05,)); MEET = dict(arm_r=(68, -14, 0), arm_l=(72, -26, 0), head=(-8, 0, 0), body=(-4, 0, 0), **W_); GUARD = dict(arm_r=(50, 10, 0), arm_l=(38, 26, 0), head=(6, 0, 0), body=(1, 0, 0), **W_)
pose, turns = move(82, (4, smooth, dict(arm_r=(66, 34, 0), arm_l=(66, 40, 0), head=(-4, 0, 0), **W_)), (6.5, snap, MEET), (9, smooth, {**MEET, "arm_r": (66, 6, 0), "arm_l": (70, 0, 0)}), (11, snap, MEET), (14, smooth, dict(arm_r=(40, 6, 0), arm_l=(44, 4, 0), body=(-10, 0, 0), head=(-6, 0, 0), leg_r=(-26, 13, 0), leg_l=(34, 13, 0), root=(-.14,))),
    (26, smooth, dict(arm_r=(112, 30, 0), arm_l=(108, 36, 0), body=(5, 0, 0), head=(12, 0, 0), spines=(-8, 0, 0), **W_)), (34, smooth, GUARD), (56, smooth, GUARD), (62, smooth, dict(arm_r=(66, 20, 0), arm_l=(20, 24, 0), **W_)), (66, snap, dict(arm_r=(30, 16, 0), body=(-5, 0, 0), **W_)))
