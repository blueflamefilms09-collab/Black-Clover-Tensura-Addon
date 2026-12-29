"""Empress Stun (control, 86 ticks, lands at 28): she holds out one pearl between two fingers and lets go; she looks after it, stands quite still with bowed head while the hall rises behind her; when the great one opens her eyes she lifts her face and her palm to the foes; at the end a court bow. The magic itself is VeilBMoves.hall"""
from vb import *
DURATION = 86
def more(t):
    s = span(t, 24, 28, 54, 62); return {"veil": (-7 * s, 0, 2 * math.sin(t * .14) * s), "hair": (-5 * s, 0, 2 * math.sin(t * .14) * s), "pearls": (0, 0, 3 * math.sin(t * .18) * s), "sleeve": (-6 * s, 0, 0), "train": (6 * s, 0, 0)}
HOLD = ("hand", (92, 0, 0), (8, 0, 0)); DROP = ("hand", (92, 2, 0), (30, 0, 0)); STILL = ("hand", (58, -34, 0), (26, 0, 0)); STOP = ("hand", (98, 8, 0), (-10, 0, 0))
pose, turns = act("veil_empress_stun", ((0, R, 0, 0), (3, HOLD, 0, 0), (5, HOLD, 0, 0), (9, DROP, 0, 0), (14, DROP, 0, 0), (19, STILL, 0, 0), (25, STILL, 0, 0), (28, STOP, 0, 0), (54, STOP, 0, 0), (62, ("hand", (40, -30, 0), (28, 0, 0), ((14, 0, 0), (-12, 0, 0))), 0, 0), (72, ("hand", (40, -30, 0), (28, 0, 0), ((14, 0, 0), (-12, 0, 0))), 0, 0), (82, R, 0, 0), (86, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
