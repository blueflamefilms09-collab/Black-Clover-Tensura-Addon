"""Folded Cloak (dash, 30 ticks, goes at 7): they crouch, pull the cloak round them and are the bird; at the end it opens and they stand. The magic itself is RavenshotMoves.cloak"""
from ravens import *
DURATION = 30
def more(t): k = span(t, 0, 5, 23, 29); return {"cloak": (34 * k, 0, 0), "ruff": (-16 * k, 0, 0), "raven_wing": (-10 * k, 0, -20 * k)}
F = ("fold",)
pose, turns = act("ravenshot_folded_cloak", ((0, R, 0, 0), (5, F, 0, 0), (21, F, 0, 0), (28, R, 0, 0), (30, R, 0, 0)), (), DURATION, more); _p = pose
def pose(t): return {**_p(t), "root": (-.22 * span(t, 1, 6, 20, 26), 0, 0)}
HIDE = lambda t: (*CLOAK, *BIRD, "skirt", "gem", "chain") if 6 <= t <= 23 else ()
def effect(m, t): pass
