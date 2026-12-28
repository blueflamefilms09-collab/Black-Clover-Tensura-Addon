"""Thousand Quill Dawn: both arms are drawn far back with the wings and thrown forward with them at 26. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 72
OUT = ("arms", (70, 62, 0), (76, 64, 0), (-.75, .12, .64), (.30, 1, .1), (-8, 10), 9, 10); BACK = ("arms", (46, 88, 0), (40, 92, 0), (-.80, .12, .58), (.30, 1, .1), (-16, 20), 9, 16); BEAT = ("arms", (88, 14, 0), (92, 10, 0), (-.30, .05, .95), (.30, 1, .1), (24, -20), 8, -8); BEAT2 = ("arms", (80, 22, 0), (84, 20, 0), (-.38, .05, .92), (.30, 1, .1), (16, -14), 8, 0)
pose, turns = act("heavenpiercer_thousand_quill_dawn", ((0, R, 0, 0), (10, OUT, 0, 0), (21, BACK, 0, 0), (23, BACK, 0, 0), (26, BEAT, 0, 0), (44, BEAT2, 0, 0), (62, R, 0, 0), (72, R, 0, 0)), (), DURATION)
def effect(m, t): pass
