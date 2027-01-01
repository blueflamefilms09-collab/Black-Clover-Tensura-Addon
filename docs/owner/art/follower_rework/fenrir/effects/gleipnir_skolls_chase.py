"""Skoll's Chase: he crouches beside the wolf, then runs with it, low, the sabre trailing"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 34, ()
LOW = dict(arm_r=(-22, 22, 0), up=-6, arm_l=(38, 12, 0), body=(24, 0, 0), head=(-18, 0, 0), root=(-.04,), tail=24, jaw=10)
def stance(t):
    s = at(t, (5.8, smooth, dict(arm_r=(-10, 20, 0), up=-6, arm_l=(30, 16, 0), body=(20, 0, 0), head=(-14, 0, 0), leg_r=(-34, 6, 0), leg_l=(30, 6, 0), root=(-.14,), tail=8)), (7.5, snap, dict(LOW, leg_r=(0, 4, 0), leg_l=(0, 4, 0))), (16, smooth, dict(LOW, leg_r=(0, 4, 0), leg_l=(0, 4, 0))), (19, smooth, dict(arm_r=(46, 18, 0), up=8, arm_l=(-16, 26, 0), body=(-6, 0, 0), head=(0, 0, 0), leg_r=(-26, 6, 0), leg_l=(24, 6, 0), root=(-.08,), tail=-6)), (30, smooth, {}))
    run = smooth((t - 6.2) / 1.6) * (1 - smooth((t - 15) / 2.5)); c = math.sin((t - 6.2) * .98)
    s["leg_r"] = (s["leg_r"][0] + 58 * c * run, *s["leg_r"][1:]); s["leg_l"] = (s["leg_l"][0] - 58 * c * run, *s["leg_l"][1:]); s["arm_l"] = (s["arm_l"][0] + 40 * c * run, *s["arm_l"][1:]); s["root"] = (s["root"][0] + .07 * abs(c) * run,)
    return s
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
