"""Dust Jacket. The book is clapped shut; the covers of a much bigger one stand up around them, and they wait behind the clasp, arms before the chest. Drawn by RuneboundMoves.jacket, their own book too while it is shut."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from rb import *
import rb
DURATION = 50
HIDE = lambda t: ("weapon_l",) if .5 < t < 48.5 else ()
SPREAD = dict(arm_r=reach(-1.0, 1.75, .55), nib=(-.2, .5, .7), arm_l=(52, 16, 0), head=(6, -14, 0), body=(-4, 0, 0))
CLAP = dict(arm_r=reach(.18, 1.42, .55), nib=(-.45, .55, .45), arm_l=(50, 12, 0), head=(16, -16, 0), body=(7, -6, 0), root=(-.03,), cape=6.)
WIDE = dict(arm_r=reach(-1.2, 1.5, .4), nib=(-.4, .6, .5), arm_l=(46, 26, 0), head=(-6, 0, 0), body=(-4, 0, 0), leg_r=(-2, 6, 0), leg_l=(4, 6, 0))
GUARD = dict(arm_r=reach(-.02, 1.50, .66), nib=(-.50, .75, .15), arm_l=(56, 12, 0), head=(10, 0, 0), body=(8, 0, 0), leg_r=(-16, 6, 0), leg_l=(18, 6, 0), root=(-.10,), cape=10.)
def state(t): return at(t, (2.6, smooth, SPREAD), (4.6, snap, CLAP), (6.2, smooth, CLAP), (10, smooth, WIDE), (13, snap, GUARD), (24, smooth, dict(GUARD, head=(6, 0, 0), root=(-.08,), cape=4.)), (39, smooth, GUARD), (43.5, smooth, WIDE), (49, smooth, {}))
def pose(t): return rb.pose(state(t))
def turns(t): return rb.turns(state(t))
def effect(m, t): pass
solids = effect
