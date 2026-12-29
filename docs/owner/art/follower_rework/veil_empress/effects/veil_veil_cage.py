"""Veil Cage (control, 56 ticks, lands at 16): she flicks a tailor's measure off her hand, reads it, draws her hand down as the ribbons fall and shuts the fist when the bow is tied; she holds it, one arm up, and at 43 pulls the bow open with a jerk. The magic itself is VeilBMoves.cage"""
from vb import *
DURATION = 56
def more(t):
    p = span(t, 14, 16, 18, 26) + span(t, 42, 44, 45, 53); return {"veil": (-10 * p, 0, 0), "hair": (-9 * p, 0, 0), "sleeve": (-8 * p, 0, 3 * math.sin(t * .3) * span(t, 18, 22, 38, 42)), "train": (8 * p, 0, 0), "pearls": (-5 * p, 0, 0)}
pose, turns = act("veil_veil_cage", ((0, R, 0, 0), (3, ("hand", (60, -50, 0), (6, -10, 0)), 0, 0), (6, ("hand", (92, 24, 0), (0, 4, 0)), 0, 0), (10, ("hand", (152, 6, 0), (-12, 0, 0)), 0, 0), (12, ("hand", (152, 6, 0), (-12, 0, 0)), 0, 0), (16, ("hand", (72, 4, 0), (4, 0, 0), ((12, 2, 0), (-12, 4, 0))), 0, 0), (22, ("hand", (96, 2, 0), (-4, 0, 0)), 0, 0), (40, ("hand", (100, 0, 0), (-6, 0, 0)), 0, 0), (44, ("hand", (40, 40, 0), (8, 14, 0), ((14, 2, 0), (-14, 4, 0)), 14), 0, 0), (48, ("hand", (34, 40, 0), (4, 10, 0), None, 8), 0, 0), (54, R, 0, 0), (56, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
