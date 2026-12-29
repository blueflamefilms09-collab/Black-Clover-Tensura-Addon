"""Mantling Wings: the arms open with the wings, close with them in front of the breast at 18, and open once more when they lift away. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 76
WIDE = ("arms", (112, 58, 0), (118, 58, 0), (-.70, .20, .68), (.30, 1, .05), (-8, 8), 9, 12); FOLD = ("arms", (60, 14, 0), (72, -22, 0), (-.35, .05, .93), (.30, 1, .1), (-10, 12), 10, -10)
pose, turns = act("heavenpiercer_mantling_wings", ((0, R, 0, 0), (9, WIDE, 0, 0), (13, WIDE, 0, 0), (18, FOLD, 0, 0), (52, FOLD, 0, 0), (60, WIDE, 0, 0), (70, R, 0, 0), (76, R, 0, 0)), (), DURATION)
def effect(m, t): pass
