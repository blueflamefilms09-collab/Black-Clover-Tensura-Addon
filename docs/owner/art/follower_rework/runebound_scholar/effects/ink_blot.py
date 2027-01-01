"""Ink Blot. The inkwell tips on the rim of the book, a drop creeps down the page; they look up at what gathers over there and call it down with the quill. Drawn by RuneboundMoves.blot."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from rb import *
import rb
DURATION = 52
TIP = dict(arm_r=reach(-.35, 1.75, .5), nib=(.55, -.45, .35), arm_l=(48, 20, 0), head=(17, -20, 0), body=(3, -5, 0), lean=-3)
UP = dict(arm_r=reach(-.75, 2.35, .45), nib=(.0, .55, .85), arm_l=(44, 24, 0), head=(-20, 0, 0), body=(-7, 4, 0), leg_r=(6, 2, 0), leg_l=(-6, 2, 0), lean=0)
DOWN = dict(arm_r=reach(-.45, .95, .75), nib=(.05, -.70, .70), arm_l=(34, 28, 0), head=(10, 0, 0), body=(12, -4, 0), leg_r=(-18, 3, 0), leg_l=(18, 3, 0), root=(-.06,), cape=14.)
def state(t): return at(t, (3, smooth, TIP), (7.5, smooth, TIP), (11, smooth, UP), (13, smooth, UP), (16, snap, DOWN), (19, smooth, dict(DOWN, cape=26.)), (30, smooth, dict(DOWN, arm_r=reach(-.75, 1.25, .7), nib=(.1, -.2, 1), body=(4, 0, 0), head=(2, 0, 0), cape=6.)), (48, smooth, {}))
def pose(t): return rb.pose(state(t))
def turns(t): return rb.turns(state(t))
def effect(m, t): pass
solids = effect
