"""Unkindness of Ravens (the big line, 78 ticks, lands at 28): a slow draw behind the sigil, the cloak lifts and is gone, the shot; then they follow the ravens and wait for their feathers. The magic itself is RavenshotMoves.unkindness"""
from ravens import *
DURATION = 78
def more(t):
    k = span(t, 5, 16, 66, 77); w = A.math.sin(t * .9)
    return {"cloak": (46 * k + 5 * k * w, 0, 0), "ruff": (-20 * k, 0, 0), "pinions": (0, 0, 14 * k), "raven_wing": (-12 * k, 0, -20 * k), "raven_skull": (0, 24 * span(t, 2, 7, 60, 70), 0)}
pose, turns = act("ravenshot_unkindness_of_ravens", ((0, R, 0, 0), (7, ("aim", 0, 0), 0, 1), (10, ("aim", 0, 0), 0, 1), (22, ("aim", 1, 0), 1, 1), (26, ("aim", 1, 0), 1, 1), (27, ("aim", 1, 0, (60, 60, 0)), 0, 0), (32, ("aim", .9, 0, FREE), 0, 0), (50, ("aim", .8, 6, FREE), 0, 0), (62, ("palm", (30, 34, 0), (10, 0, 0)), 0, 0), (68, ("palm", (30, 34, 0), (6, 0, 0)), 0, 0), (76, R, 0, 0), (78, R, 0, 0)), (26,), DURATION, more)
HIDE = lambda t: CLOAK if 17 <= t <= 69 else ()
def effect(m, t): pass
