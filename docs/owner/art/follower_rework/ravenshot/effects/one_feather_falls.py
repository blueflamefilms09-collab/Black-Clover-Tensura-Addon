"""One Feather Falls (blast at a spot, 54 ticks, lands at 19): a shot into the sky, then they stand still and look up, and slowly down again. The magic itself is RavenshotMoves.feather"""
from ravens import *
DURATION = 54
def more(t): return {"raven_skull": (-26 * span(t, 8, 11, 15, 20), 0, 0), "cloak": (16 * span(t, 19, 22, 24, 36), 0, 0)}
pose, turns = act("ravenshot_one_feather_falls", ((0, R, 0, 0), (4, ("aim", 0, 34), 0, 1), (7, ("aim", 1, 60), 1, 1), (8, ("aim", 1, 60), 1, 1), (9, ("aim", 1, 60, (60, 60, 0)), 0, 0), (15, ("palm", (20, 26, 0), (24, 0, 0)), 0, 0), (19, ("palm", (20, 26, 0), (4, 0, 0)), 0, 0), (40, ("palm", (20, 26, 0), (2, 0, 0)), 0, 0), (50, R, 0, 0), (54, R, 0, 0)), (8,), DURATION, more)
def effect(m, t): pass
