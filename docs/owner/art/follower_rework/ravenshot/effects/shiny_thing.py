"""Shiny Thing (pull, 52 ticks, lands at 16): a shot a little upward with the trinket on the arrow; then the free hand beckons, and closes with the claw. The magic itself is RavenshotMoves.shiny"""
from ravens import *
DURATION = 52
def more(t): return {"raven_skull": (0, 26 * span(t, 2, 5, 40, 48), 0), "raven": (6 * span(t, 12, 15, 32, 40), 0, 0)}
pose, turns = act("ravenshot_shiny_thing", ((0, R, 0, 0), (3, ("aim", 0, 18), 0, 1), (5, ("aim", 0, 18), 0, 1), (9, ("aim", 1, 18), 1, 1), (10, ("aim", 1, 18), 1, 1), (11, ("aim", 1, 18, (60, 60, 0)), 0, 0), (17, ("palm", (92, 18, 0), (2, 0, 0)), 0, 0), (24, ("palm", (104, 6, 0), (4, 0, 0)), 0, 0), (31, ("palm", (92, 18, 0), (4, 0, 0)), 0, 0), (37, ("palm", (74, -14, 0), (2, 0, 0)), 0, 0), (41, ("palm", (74, -14, 0), (2, 0, 0)), 0, 0), (50, R, 0, 0), (52, R, 0, 0)), (10,), DURATION, more)
def effect(m, t): pass
