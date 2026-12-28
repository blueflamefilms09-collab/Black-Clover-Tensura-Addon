"""The Unwritten Page. They lift the quill; every stroke the great quill makes on the page over there, theirs makes in the air. A breath, quite still. Then the hand comes down, and what was written is true. Drawn by RuneboundMoves.page."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from rb import *
import rb
DURATION = 82
RUNE = (((-.25, .95), (.15, .58), (-.32, -.10), (-.12, -.95)), ((-.16, -.34), (-1.0, -.62), (-1.0, .46), (-.42, .40)), ((-.10, .28), (.52, .78), (1.02, .10), (.42, -.14)), ((.42, -.14), (.02, -.34), (.48, -.98), (.95, -.66)), ((.16, .84), (.40, 1.0), (.60, .66), (.90, .90)))
FROM, TO = (9.5, 13.4, 16.9, 19.4, 22.6), (12.6, 16.3, 19.4, 22.0, 24.3)      # the same as in RuneboundMoves
bez = lambda p, u: tuple(sum(p[i][k] * c for i, c in enumerate(((1 - u) ** 3, 3 * u * (1 - u) ** 2, 3 * u * u * (1 - u), u ** 3))) for k in (0, 1))
def pen(t):
    s = 0
    while s < 4 and t > TO[s]: s += 1
    if t >= FROM[s]: return bez(RUNE[s], smooth((t - FROM[s]) / (TO[s] - FROM[s])))
    if s == 0: return bez(RUNE[0], 0)
    k = smooth((t - TO[s - 1]) / (FROM[s] - TO[s - 1])); a, b = bez(RUNE[s - 1], 1), bez(RUNE[s], 0); return tuple(x + (y - x) * k for x, y in zip(a, b))
def state(t):
    x, y = pen(min(24.3, max(9.5, t))); w = dict(arm_r=reach(-.62 - .26 * x, 1.52 + .30 * y, .75), nib=(.10, -.12, 1), arm_l=(46, 20, 0), head=(-14 - 5 * y, 5 * x, 0), body=(-3, 0, 0), lean=4)
    up = dict(arm_r=(150, 14, 0), nib=(.05, .55, 1), arm_l=(50, 20, 0), head=(-16, 0, 0), body=(-5, 0, 0), lean=6, root=(.02,)); hit = dict(arm_r=(44, 16, 0), nib=(.0, -.75, .8), arm_l=(38, 22, 0), head=(9, 0, 0), body=(9, 0, 0), leg_r=(-14, 2, 0), leg_l=(16, 2, 0), root=(-.05,), cape=14.)
    return at(t, (9.5, smooth, {**w}), (24.3, smooth, w), (28, smooth, up), (29.5, smooth, up), (32, snap, hit), (37, smooth, {**hit, "cape": 26.}), (52, smooth, dict(hit, head=(-10, 0, 0), body=(2, 0, 0), arm_r=(56, 22, 0), cape=8.)), (80, smooth, {})) if t < 9.5 or t > 24.3 else {**REST, **w}
def pose(t): return rb.pose(state(t))
def turns(t): return rb.turns(state(t))
def effect(m, t): pass
solids = effect
