"""Underline. The quill is dipped into the light of the book and comes up with a drop on its nib; one low stroke, and the ground under the foes is underlined. Drawn by RuneboundMoves.underline."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from rb import *
import rb
DURATION = 34
DIP = dict(arm_r=reach(.25, 1.52, .55), nib=(.50, -.28, .34), arm_l=(40, 18, 0), head=(20, -22, 0), body=(5, -6, 0), lean=6)
LIFT = dict(arm_r=reach(-1.0, 1.9, .35), nib=(-.10, -.55, .85), arm_l=(46, 26, 0), head=(4, 14, 0), body=(-4, 16, 0), leg_r=(12, 2, 0), leg_l=(-10, 2, 0), lean=4)
LINE = dict(arm_r=reach(-.25, .72, .72), nib=(.10, -.62, .78), arm_l=(30, 34, 0), head=(8, -4, 0), body=(17, -14, 0), leg_r=(-26, 3, 0), leg_l=(26, 3, 0), root=(-.10,), cape=20., lean=2)
def state(t): return at(t, (3.5, smooth, DIP), (5, smooth, DIP), (8.6, smooth, LIFT), (11, snap, LINE), (13, smooth, dict(LINE, cape=34.)), (18, smooth, dict(LINE, arm_r=reach(.0, 1.0, .8), nib=(.2, -.2, .9), body=(10, -10, 0), cape=12.)), (32, smooth, {}))
def pose(t): return rb.pose(state(t))
def turns(t): return rb.turns(state(t))
def effect(m, t): pass
solids = effect
