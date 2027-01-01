"""Dead Tree Roost (weaken, 60 ticks, lands at 16): an arrow into the ground, then the open hand lifts and the tree with it; at the end the hand sinks. The magic itself is RavenshotMoves.tree"""
from ravens import *
DURATION = 60
def more(t): return {"raven": (0, 18 * span(t, 14, 20, 40, 50), 0), "raven_skull": (0, 22 * span(t, 14, 18, 42, 52), 0)}
pose, turns = act("ravenshot_dead_tree_roost", ((0, R, 0, 0), (4, ("aim", 0, -8), 0, 1), (7, ("aim", 1, -8), 1, 1), (8, ("aim", 1, -8), 1, 1), (9, ("aim", 1, -8, (60, 60, 0)), 0, 0), (13, ("palm", (46, 16, 0), (-4, 0, 0)), 0, 0), (20, ("palm", (112, 20, 0), (8, 0, 0)), 0, 0), (42, ("palm", (112, 20, 0), (8, 0, 0)), 0, 0), (52, ("palm", (34, 14, 0), (-4, 0, 0)), 0, 0), (58, R, 0, 0), (60, R, 0, 0)), (8,), DURATION, more)
def effect(m, t): pass
