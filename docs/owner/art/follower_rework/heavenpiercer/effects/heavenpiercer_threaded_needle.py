"""Threaded Needle: two shots after one another on the same line: the first arrow leaves at 13, the needle at 19. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 48
pose, turns = act("heavenpiercer_threaded_needle", ((0, R, 0, 0), (4, ("aim", 0, 0), 0, 1), (10, ("aim", 1, 0), 1, 1), (13, ("aim", 1, 0), 1, 1), (14, ("aim", 1, 0, (74, 40, 0)), 0, 0), (16, ("aim", .55, 0), 0, 1), (18, ("aim", 1, 0), 1, 1), (19, ("aim", 1, 0), 1, 1), (20, ("aim", 1, 0, (60, 60, 0)), 0, 0), (30, ("aim", .9, 0, FREE), 0, 0), (42, R, 0, 0), (48, R, 0, 0)), (13, 19), DURATION)
def effect(m, t): pass
