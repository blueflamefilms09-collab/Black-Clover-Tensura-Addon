"""Glacier Fang Slash: down on all fours, then she lets herself go: low and long down the frozen run, one blade ahead, one out over the ice; at the end she rises out of the slide with a last cut. The magic is WinterMoves.slash."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 38
DASH = True
LOW = dict(arm_r=(74, 14, 0), arm_l=(70, 14, 0), body=(-44, 0, 0), head=(30, 0, 0), leg_r=(-16, 12, 0), leg_l=(30, 12, 0), root=(-.36,), tail=(22, 0, 0), mane=(-6, 0, 0))
GO = dict(arm_r=(96, 6, 0), arm_l=(38, 74, 0), body=(-46, 0, 0), head=(34, 0, 0), leg_r=(-58, 8, 0), leg_l=(44, 8, 0), root=(-.34,), tail=(44, 0, 0), mane=(-24, 0, 0))
pose, turns = move(38, (4, smooth, LOW), (6.6, smooth, {**LOW, "root": (-.42,), "tail": (30, 0, 0)}), (8, snap, GO), (12, smooth, {**GO, "tail": (40, 14, 0)}), (16, smooth, {**GO, "tail": (40, -14, 0), "arm_l": (46, 66, 0)}), (19, snap, dict(arm_r=(118, 40, 0), arm_l=(60, -30, 0), body=(-10, 0, 0), head=(8, 0, 0), leg_r=(-30, 7, 0), leg_l=(30, 7, 0), root=(-.14,), tail=(10, 0, 0))), (27, smooth, dict(arm_r=(92, 34, 0), arm_l=(44, -20, 0), body=(-6, 0, 0), leg_r=(-22, 6, 0), leg_l=(22, 6, 0), root=(-.08,))))
