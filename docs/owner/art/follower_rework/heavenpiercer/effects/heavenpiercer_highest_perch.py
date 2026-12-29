"""The Highest Perch: both arms lift the mountain out of the ground, are held high while it grows, and open to the wind when it lands at 28. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 90
LOW = ("arms", (38, 30, 0), (42, 34, 0), (-.5, .05, .85), (.30, 1, .1), (-8, 10), 9, -8); HIGH = ("arms", (142, 26, 0), (150, 24, 0), (-.45, .2, .86), (.15, 1, -.1), (-4, 6), 9, 16); OPEN = ("arms", (88, 60, 0), (80, 70, 0), (-.72, .10, .68), (.30, 1, .12), (-8, 8), 10, 2)
pose, turns = act("heavenpiercer_highest_perch", ((0, R, 0, 0), (9, LOW, 0, 0), (22, HIGH, 0, 0), (26, HIGH, 0, 0), (30, OPEN, 0, 0), (62, OPEN, 0, 0), (80, R, 0, 0), (90, R, 0, 0)), (), DURATION)
def effect(m, t): pass
