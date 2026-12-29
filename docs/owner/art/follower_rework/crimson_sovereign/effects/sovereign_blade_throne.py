"""Blade Throne: he draws the sign with the point of the sword, turns his back to nobody and sits down where nothing is yet: the throne comes up under him. The sword over his knees, his cheek on the fist, he waits; in the end he gets up and it sinks. The magic is CrimsonBMoves.bladeThrone: throne(t) here and there must be the same."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cb import *
DURATION = 94
def throne(t):
    """how high the throne stands: from 8.6 under the ground to 0, and down again"""
    return -8.6 * (1 - smooth((t - 12) / 18)) - 8.6 * pull((t - 78) / 13)
seat = lambda t: 2.0 + throne(t)
DRAW = dict(arm_r=(38, 18, 0), arm_l=(4, 14, 0), head=(-18, -8, 0), body=(-4, 0, 0), tip=(-.12, -.90, .42), edge=(0, -.4, -.9))
SIT = dict(leg_r=(84, 9, 0), leg_l=(80, 8, 0), arm_r=(46, 8, 0), arm_l=(4, 16, 0), head=(2, 0, 0), tip=(.93, .06, .34), edge=(0, -1, 0))
REST_ = dict(leg_r=(84, 9, 0), leg_l=(76, 12, 0), arm_r=(42, 2, 0), arm_l=(118, -34, 0), head=(-7, 4, -13), body=(3, 0, 0), tip=(.94, .02, .32), edge=(0, -1, 0))
stance, turns = act(94, (4, smooth, DRAW), (8, smooth, {**DRAW, "tip": (.35, -.88, .32), "arm_r": (34, -4, 0)}), (12, smooth, {**DRAW, "tip": (-.45, -.80, .40), "arm_r": (40, 26, 0)}), (17, smooth, dict(arm_l=(10, 30, 0), arm_r=(20, 26, 0), head=(6, 0, 0))), (24.5, smooth, SIT), (30, smooth, SIT), (38, smooth, REST_), (56, smooth, {**REST_, "head": (-9, 7, -13)}), (74, smooth, REST_), (79, smooth, SIT), (88, smooth, dict(arm_l=(8, 16, 0), head=(-4, 0, 0))), more=lambda t: {"cape": (24 * span(t, 18, 26, 78, 88), 0, 0), "ribbon": (30 * span(t, 18, 26, 78, 88), 0, 0), "hair": (3 * span(t, 18, 26, 78, 88), 0, 0)})
def pose(t): return {**stance(t), "root": (max(0., seat(t) - .63),)}
def HIDE(t): return ("throne_sword_1", "throne_sword_2", "throne_sword_3") if 17 <= t <= 88 else ()
