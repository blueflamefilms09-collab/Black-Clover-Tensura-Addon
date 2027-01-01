"""Chain Snap Nova: crouched, he pulls Gleipnir together before him until the last link breaks between his claws"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 72, ()
def stance(t):
    hold = dict(arm_r=(56, -8, 0), up=8, arm_l=(58, -10, 0), body=(16, 0, 0), head=(-6, 0, 0), leg_r=(-26, 8, 0), leg_l=(24, 8, 0), root=(-.10,), jaw=8); full = dict(hold, arm_r=(64, 14, 0), up=12, arm_l=(66, 14, 0), body=(10, 0, 0), root=(-.13,), jaw=18)
    burst = dict(arm_r=(66, 82, 0), up=14, arm_l=(66, 82, 0), body=(-15, 0, 0), head=(-20, 0, 0), leg_r=(-14, 12, 0), leg_l=(14, 12, 0), jaw=30, tail=20)
    s = at(t, (4, smooth, dict(arm_l=(30, 24, 0), body=(5, 0, 0))), (13, smooth, hold), (24, smooth, full), (29.2, smooth, dict(full, arm_r=(66, 22, 0), arm_l=(68, 22, 0))), (31, snap, burst), (40, smooth, dict(burst, body=(-11, 0, 0), jaw=22)), (54, smooth, dict(body=(-3, 0, 0))), (66, smooth, {}))
    k = max(0., min(1., (t - 17) / 9)) * (t < 29.6); s["arm_l"] = (s["arm_l"][0] + 1.6 * k * math.sin(t * 5), *s["arm_l"][1:]); s["arm_r"] = (s["arm_r"][0] + 1.6 * k * math.sin(t * 5 + 1), *s["arm_r"][1:]); return s
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
