"""Red Banner: the free hand catches the lance high over the head and drives it into the ground at 18, stays at the shaft, then lets go. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 62
ALLIES = ((-2.4, 1.6), (2.9, 1.2), (-1.7, -2.2), (2.0, -2.4))
UP = ("arms", (8, 16, 0), (158, 6, 0), (-.5, .05, .85), (.25, 1, .1), (-10, 14), 8, 14); DOWN = ("arms", (20, 24, 0), (74, 10, 0), (-.5, .05, .85), (.25, 1, .1), (-18, 24), 8, -10); HOLD = ("arms", (14, 20, 0), (84, 10, 0), (-.5, .05, .85), (.25, 1, .1), (-10, 14), 8, 6)
pose, turns = act("heavenpiercer_red_banner", ((0, R, 0, 0), (8, UP, 0, 0), (14, UP, 0, 0), (18, DOWN, 0, 0), (44, HOLD, 0, 0), (56, R, 0, 0), (62, R, 0, 0)), (), DURATION)
def effect(m, t): pass
