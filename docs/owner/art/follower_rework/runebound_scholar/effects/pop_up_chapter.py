"""Pop-Up Chapter. The quill comes down, and a big shut book lies over there; the hand is lifted slowly, and thrown up: the chapter opens. At the end it is clapped shut again. Drawn by RuneboundMoves.chapter."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from rb import *
import rb
DURATION = 56
UP = dict(arm_r=reach(-.55, 2.3, .40), nib=(.1, .5, .8), arm_l=(48, 22, 0), head=(-14, 0, 0), body=(-6, 0, 0))
PUT = dict(arm_r=reach(-.45, .95, .75), nib=(.05, -.25, .95), arm_l=(38, 24, 0), head=(8, 0, 0), body=(10, 0, 0), leg_r=(-12, 2, 0), leg_l=(14, 2, 0), root=(-.05,), cape=12.)
DRAW = dict(arm_r=reach(-.50, 1.10, .85), nib=(.0, .15, 1), arm_l=(42, 26, 0), head=(0, 0, 0), body=(6, 0, 0), leg_r=(-8, 2, 0), leg_l=(10, 2, 0), root=(-.03,))
THROW = dict(arm_r=reach(-.85, 2.35, .35), nib=(-.1, .85, .5), arm_l=(62, 34, 0), head=(-16, 0, 0), body=(-9, 6, 0), leg_r=(-10, 3, 0), leg_l=(10, 3, 0), root=(.02,), cape=18.)
def state(t): return at(t, (4, smooth, UP), (7, snap, PUT), (9, smooth, PUT), (15, smooth, DRAW), (18, snap, THROW), (22, smooth, dict(THROW, cape=26.)), (40, smooth, dict(THROW, arm_r=reach(-.85, 1.8, .6), nib=(0, .3, 1), body=(-2, 0, 0), head=(-8, 0, 0), arm_l=(48, 26, 0), cape=4.)), (43, smooth, UP), (46, snap, PUT), (55, smooth, {}))
def pose(t): return rb.pose(state(t))
def turns(t): return rb.turns(state(t))
def effect(m, t): pass
solids = effect
