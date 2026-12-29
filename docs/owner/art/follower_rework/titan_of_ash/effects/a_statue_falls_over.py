"""A Statue Falls Over: they stand as the statue stands, shield at the chest, quite still; lean, slowly, then faster, and go down with it, face first; at the far end they push themselves up out of the ash and brush off a shoulder. The magic is TitanMoves.statue."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 50
DASH = True
S = dict(arm_r=(6, 10, 0), arm_l=(50, 8, 0), head=(0, 0, 0), leg_r=(0, 3, 0), leg_l=(0, 3, 0))
DOWN = dict(arm_r=(60, 20, 0), arm_l=(44, 14, 0), head=(8, 0, 0), body=(-58, 0, 0), leg_r=(-34, 5, 0), leg_l=(46, 5, 0), root=(-.42,), robe=(16, 0, 0), sash=(-26, 0, 0), tongue=(-20, 0, 0), hair=(-8, 0, 0))
KNEE = dict(arm_r=(40, 16, 0), arm_l=(34, 20, 0), head=(-14, 0, 0), body=(-24, 0, 0), leg_l=(76, 6, 0), leg_r=(-40, 5, 0), root=(-.40,), robe=(14, 0, 0))
BRUSH = dict(arm_r=(104, -34, 40), arm_l=(20, 12, 0), head=(-8, 34, 0), body=(2, 0, 0))
pose, turns = move(50, (4, smooth, S), (9, smooth, {**S, "body": (-3, 0, 0)}), (15, smooth, {**S, "body": (-14, 0, 0), "leg_r": (-10, 3, 0), "leg_l": (-6, 3, 0)}), (20, snap, DOWN), (27, smooth, DOWN), (33, smooth, KNEE), (38.5, smooth, BRUSH), (40.5, smooth, {**BRUSH, "arm_r": (92, -38, 40)}), (42.5, smooth, BRUSH), (44.5, smooth, {**BRUSH, "arm_r": (94, -36, 40)}))
