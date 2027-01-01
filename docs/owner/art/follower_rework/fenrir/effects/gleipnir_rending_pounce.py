"""Rending Pounce: he sinks down on all his strength, leaps with both arms high and tears down through the foes; the great paws over his arms are FenrirAMoves.pounce. The sabre is away while they cover his hands"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrira import *
DURATION = 32
HIDE = lambda t: ("weapon",) if 4 <= t <= 26 else ()
LOW = dict(arm_r=(-38, 26, 0), arm_l=(-38, 26, 0), leg_r=(34, 6, 0), leg_l=(-34, 6, 0), head=(-12, 0, 0), body=(10, 0, 0), root=(-.20,), jaw=4, tail=-10)
pose, turns = play(DURATION, (4, smooth, dict(LOW, arm_r=(40, 30, 0), arm_l=(40, 30, 0), root=(-.08,))), (8.5, smooth, LOW), (10.5, burst, dict(arm_r=(158, 14, 0), arm_l=(158, 14, 0), leg_r=(-46, 6, 0), leg_l=(-14, 6, 0), head=(-10, 0, 0), body=(-4, 0, 0), root=(.75,), jaw=-18, tail=16)), (12.5, smooth, dict(arm_r=(150, 12, 0), arm_l=(150, 12, 0), leg_r=(-40, 6, 0), leg_l=(-20, 6, 0), head=(-4, 0, 0), root=(.95,), jaw=-18, tail=16)),
    (16, snap, dict(arm_r=(52, 6, 0), arm_l=(52, 6, 0), leg_r=(30, 6, 0), leg_l=(-30, 6, 0), head=(6, 0, 0), body=(12, 0, 0), root=(-.14,), jaw=-10, tail=-6)), (23, smooth, dict(arm_r=(44, 10, 0), arm_l=(44, 10, 0), leg_r=(28, 6, 0), leg_l=(-30, 6, 0), head=(-6, 0, 0), body=(10, 0, 0), root=(-.14,), jaw=-4)))
def effect(m, t): pass
