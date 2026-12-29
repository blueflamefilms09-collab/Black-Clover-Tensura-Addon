"""Pounce Rend: crouched and quite still, only the point of the tail moves; then three cuts one after another, each from another side, each with one of the snow leopards. The magic is WinterMoves.pounce."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 44
SIT = dict(arm_r=(56, 16, 0), arm_l=(52, 16, 0), body=(-34, 0, 0), head=(24, 0, 0), leg_r=(-34, 12, 0), leg_l=(42, 12, 0), root=(-.36,), tail=(30, 0, 0))
A = dict(arm_r=(78, -34, 0), arm_l=(-20, 30, 0), body=(-22, 0, 0), head=(10, 0, 0), leg_r=(-40, 7, 0), leg_l=(36, 7, 0), root=(-.20,), yaw=(24,), tail=(24, -20, 0), mane=(-10, 0, 0))
B = dict(arm_r=(-20, 34, 0), arm_l=(78, -34, 0), body=(-22, 0, 0), head=(10, 0, 0), leg_r=(34, 7, 0), leg_l=(-38, 7, 0), root=(-.20,), yaw=(-24,), tail=(24, 20, 0), mane=(-10, 0, 0))
C = dict(arm_r=(58, -20, 0), arm_l=(58, -20, 0), body=(-30, 0, 0), head=(18, 0, 0), leg_r=(-46, 8, 0), leg_l=(44, 8, 0), root=(-.28,), tail=(40, 0, 0), mane=(-16, 0, 0))
pose, turns = move(44, (4, smooth, SIT), (6, smooth, {**SIT, "tail": (34, 24, 0)}), (8, smooth, {**SIT, "tail": (34, -24, 0), "root": (-.40,)}), (10, smooth, {**SIT, "arm_r": (120, 50, 0), "body": (-10, 0, 0), "root": (-.2,)}), (13, snap, A), (17, snap, B), (19, smooth, dict(arm_r=(150, 20, 0), arm_l=(150, 20, 0), body=(8, 0, 0), head=(4, 0, 0), root=(.10,))), (21, snap, C), (28, smooth, {**C, "root": (-.22,)}), (35, smooth, dict(arm_r=(40, 10, 0), arm_l=(36, 10, 0), body=(-10, 0, 0), root=(-.06,))))
