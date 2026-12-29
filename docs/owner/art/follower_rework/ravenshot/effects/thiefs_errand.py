"""Thief's Errand (volley, 46 ticks, first peck at 13): two fingers to the mouth, a whistle; the bird goes, the hand points, then waits for it. The bird that flies is RavenshotMoves.errand"""
from ravens import *
DURATION = 46
FOES = ((-2.6, 6.2), (.4, 7.8), (3., 5.6), (1.2, 9.6))
def more(t): k = span(t, 1.5, 3, 40, 45); return {"raven_skull": (-6 * k, -40 * k, 0), "raven_wing": (-14 * k, 0, -30 * k)}
W = ("palm", (132, -24, 0), (-4, 0, 0)); P = ("palm", (88, 14, 0), (0, 0, 0)); L = ("palm", (52, 46, 0), (-8, -10, 0))
pose, turns = act("ravenshot_thiefs_errand", ((0, R, 0, 0), (3, W, 0, 0), (6, W, 0, 0), (10, P, 0, 0), (17, P, 0, 0), (28, L, 0, 0), (40, L, 0, 0), (45, R, 0, 0), (46, R, 0, 0)), (), DURATION, more)
HIDE = lambda t: BIRD if 4 <= t <= 43 else ()
def effect(m, t): pass
