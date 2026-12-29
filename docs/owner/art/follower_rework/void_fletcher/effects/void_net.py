"""Void Net (control, 60 ticks, lands at 19): a steep shot into the sky with the spool at 9; then the free hand lets the weaver down on her thread, presses at 19, holds, and pulls thread and web up again hand over hand. The magic itself is FletcherMoves.weaver"""
from fletch import *
DURATION = 60
UP = 40
def more(t): p = span(t, 9, 10, 12, 20); return {"cloak": (-16 * p, 0, 0), "hair": (-12 * p, 0, 0), "locks": (-8 * p, 0, 0), "peak": (-8 * p, 0, 0), "skirt": (-8 * p, 0, 0)}
HIGH = (164, 16, 0); LOW = (46, 22, 0)
pose, turns = act("void_net", ((0, R, 0, 0), (4, ("aim", 0, UP), 0, 0), (8, ("aim", 1, UP), 1, 0), (9, ("aim", 1, UP), 1, 0), (10, ("aim", 1, UP, (60, 60, 0)), 0, 0), (14, ("hand", HIGH, (-24, 0, 0)), 0, 0), (17, ("hand", HIGH, (-18, 0, 0)), 0, 0), (20, ("hand", LOW, (4, 0, 0), ((14, 6, 0), (-10, 6, 0))), 0, 0), (42, ("hand", LOW, (2, 0, 0), ((14, 6, 0), (-10, 6, 0))), 0, 0), (46, ("hand", (108, 14, 0), (-6, 0, 0)), 0, 0), (49, ("hand", (70, 18, 0), (-10, 0, 0)), 0, 0), (53, ("hand", HIGH, (-22, 0, 0)), 0, 0), (60, R, 0, 0)), (9,), DURATION, more)
def effect(m, t): pass
