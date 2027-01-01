"""Ragnarok Bolts: his sabre splits the sky, and falls a little with every spear that comes through it"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 70, ()
FOES = ((1.4, 7.5), (-4.4, 10), (4.8, 11.5), (-.8, 14.5))
FALL = (18, 22, 26.5, 31, 35, 39.5, 44, 48)
def stance(t):
    high = dict(arm_r=(152, 10, 0), up=86, arm_l=(30, 28, 0), body=(-8, 0, 0), head=(-18, 0, 0), leg_r=(-16, 6, 0), leg_l=(16, 6, 0), jaw=8)
    s = at(t, (3, smooth, dict(arm_r=(48, 16, 0), up=4, body=(5, 0, 0), root=(-.04,))), (7, snap, high), (14, smooth, high), (49, smooth, high), (54, smooth, dict(arm_r=(60, 12, 0), up=14, arm_l=(24, 16, 0))), (64, smooth, {}))
    k = min(1., sum(max(0., 1 - abs(t - h) / (1.6 if t < h else 2.6)) for h in FALL)); s["arm_r"] = (s["arm_r"][0] - 40 * k, *s["arm_r"][1:]); s["up"] -= 42 * k; s["body"] = (s["body"][0] + 13 * k, *s["body"][1:]); s["head"] = (s["head"][0] + 8 * k, 0, 0); return s
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
