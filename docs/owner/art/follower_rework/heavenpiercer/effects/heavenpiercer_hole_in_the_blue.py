"""Hole in the Blue: one shot into the sky at 12, then the free hand hauls upward while the hole drags the foes, and closes when it snaps shut. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 74
HAUL = ("arms", (30, 30, 0), (104, 20, 0), (-.55, .05, .83), (.28, 1, .1), (-12, 16), 9, 12); HAUL2 = ("arms", (30, 32, 0), (146, 16, 0), (-.55, .05, .83), (.28, 1, .1), (-12, 16), 9, 20); SHUT = ("arms", (26, 26, 0), (66, 12, 0), (-.55, .05, .83), (.28, 1, .1), (-8, 10), 8, -4)
pose, turns = act("heavenpiercer_hole_in_the_blue", ((0, R, 0, 0), (5, ("aim", 0, 48), 0, 1), (10, ("aim", 1, 48), 1, 1), (12, ("aim", 1, 48), 1, 1), (13, ("aim", 1, 48, (60, 60, 0)), 0, 0), (22, ("aim", .8, 36, FREE), 0, 0), (28, HAUL, 0, 0), (54, HAUL2, 0, 0), (60, SHUT, 0, 0), (70, R, 0, 0), (74, R, 0, 0)), (12,), DURATION)
def effect(m, t): pass
