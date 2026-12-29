"""In Brackets. The quill writes two small curved strokes in the air, a hand wide apart; then the fist is drawn to the book, and the brackets snap shut. Drawn by RuneboundMoves.brackets."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from rb import *
import rb
DURATION = 38
FOES = [(0, 0, 7), (3.2, 0, 9), (-3.0, 0, 10)]                # the examples of the preview; in the game they are the real foes
A = lambda x, y: dict(arm_r=reach(-.42 + x, 1.55 + y, .85), nib=(.05, .10, 1), arm_l=(44, 24, 0), head=(-2, 6 - 20 * x, 0), body=(-2, 2, 0), lean=4)
OPEN = dict(arm_r=reach(-1.15, 1.75, .30), nib=(-.45, .45, .6), arm_l=(34, 58, 0), head=(-6, 0, 0), body=(-6, 8, 0), leg_r=(8, 3, 0), leg_l=(-8, 3, 0), lean=0)
SHUT = dict(arm_r=reach(.02, 1.42, .70), nib=(.62, .10, .45), arm_l=(52, 6, 0), head=(6, 0, 0), body=(9, -8, 0), leg_r=(-16, 3, 0), leg_l=(16, 3, 0), root=(-.05,), cape=16., lean=4)
def state(t): return at(t, (1.6, smooth, A(-.06, .28)), (2.9, smooth, A(-.24, .0)), (4.2, smooth, A(-.06, -.28)), (5.1, smooth, A(.12, .28)), (6.4, smooth, A(.30, .0)), (7.7, smooth, A(.12, -.28)), (10.8, smooth, OPEN), (13, snap, SHUT), (16, smooth, dict(SHUT, cape=26.)), (22, smooth, dict(SHUT, body=(3, -3, 0), cape=6.)), (36, smooth, {}))
def pose(t): return rb.pose(state(t))
def turns(t): return rb.turns(state(t))
def effect(m, t): pass
solids = effect
