"""Bookmark. A leaf is turned; they duck in between two pages as if between curtains and are pulled through. The way itself is added by the game. Drawn by RuneboundMoves.bookmark."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from rb import *
import rb
DURATION = 30
TURN = dict(arm_r=reach(-.05, 1.62, .62), nib=(-.35, -.10, .8), arm_l=(44, 20, 0), head=(14, 12, 0), body=(2, 8, 0), lean=6)
OVER = dict(arm_r=reach(.35, 1.70, .45), nib=(.55, .25, .6), arm_l=(40, 24, 0), head=(6, -10, 0), body=(6, -14, 0), leg_r=(14, 2, 0), leg_l=(-14, 2, 0), root=(-.06,))
FLY = dict(arm_r=reach(-.35, 1.45, .95), nib=(.0, .02, 1), arm_l=(26, 34, 0), head=(-14, 0, 0), body=(26, 0, 0), leg_r=(38, 3, 0), leg_l=(-20, 3, 0), root=(-.10,), cape=52., lean=8, yaw=-8)
LAND = dict(FLY, arm_r=reach(-.7, 1.1, .75), nib=(-.1, -.3, 1), body=(12, 0, 0), leg_r=(-24, 3, 0), leg_l=(24, 3, 0), root=(-.12,), cape=20., head=(-4, 0, 0))
def state(t): return at(t, (2, smooth, TURN), (5, smooth, OVER), (7.5, snap, FLY), (13.5, smooth, dict(FLY, cape=62.)), (17, smooth, LAND), (28, smooth, {}))
def pose(t): return rb.pose(state(t))
def turns(t): return rb.turns(state(t))
def effect(m, t): pass
solids = effect
