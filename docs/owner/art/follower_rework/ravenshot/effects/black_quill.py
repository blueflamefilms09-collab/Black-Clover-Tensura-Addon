"""Black Quill (the long line, 32 ticks, lands at 8): the bird on the shoulder pulls out a feather, it goes on the string, a real draw and shot. The magic itself is RavenshotMoves.quill"""
from ravens import *
DURATION = 32
def more(t): k = span(t, 0, 1.6, 2.4, 5); return {"raven": (0, 20 * k, 0), "raven_skull": (10 * k, -95 * k, 0), "raven_wing": (-16 * k, 0, -16 * k), "cloak": (12 * span(t, 6, 9, 11, 20), 0, 0)}
pose, turns = act("ravenshot_black_quill", ((0, R, 0, 0), (3, ("aim", 0, 0, (60, 30, 0)), 0, 0), (4, ("aim", 0, 0), 0, 1), (6, ("aim", 1, 0), 1, 1), (7, ("aim", 1, 0), 1, 1), (8, ("aim", 1, 0, (60, 60, 0)), 0, 0), (13, ("aim", .85, 0, FREE), 0, 0), (19, ("aim", .6, 0, FREE), 0, 0), (29, R, 0, 0), (32, R, 0, 0)), (7,), DURATION, more)
def effect(m, t): pass
