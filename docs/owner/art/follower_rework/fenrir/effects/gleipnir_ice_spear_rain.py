"""Ice Spear Rain: his left claw lifts the spears out of the ground, his sabre shows each its mark"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 56, ()
FOES = ((1.2, 10.5), (-3.6, 12.5), (4.4, 13.5), (-1.2, 15.5))
SHOT = (20, 23, 26, 29, 32, 35)
def stance(t):
    aim = dict(arm_r=(74, 6, 0), up=6, arm_l=(126, 24, 0), leg_r=(-18, 6, 0), leg_l=(16, 6, 0), head=(-2, 0, 0))
    s = at(t, (3, smooth, dict(arm_l=(8, 22, 0), body=(8, 0, 0), head=(6, 0, 0), root=(-.05,))), (9, smooth, dict(arm_l=(142, 26, 0), body=(-7, 0, 0), head=(-8, 0, 0))), (14, smooth, aim), (36, smooth, aim), (42, smooth, dict(arm_r=(40, 10, 0), up=0, arm_l=(40, 16, 0))), (50, smooth, {}))
    k = sum(max(0., 1 - abs(t - (h - 3.6)) / 1.5) for h in SHOT); s["arm_l"] = (s["arm_l"][0] - 34 * k, *s["arm_l"][1:]); s["body"] = (s["body"][0] + 7 * k, *s["body"][1:]); s["up"] -= 3 * k
    return s
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
