"""Ground the Sky: he aims almost straight up, looses at 10, looks after the arrow until the light falls at 30, and lowers the bow. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 60
pose, turns = act("heavenpiercer_ground_the_sky", ((0, R, 0, 0), (4, ("aim", 0, 72), 0, 1), (9, ("aim", 1, 72), 1, 1), (10, ("aim", 1, 72), 1, 1), (11, ("aim", 1, 72, (60, 60, 0)), 0, 0), (17, ("aim", .8, 66, FREE), 0, 0), (28, ("aim", .5, 45, FREE), 0, 0), (34, ("aim", .4, 0, FREE), 0, 0), (50, R, 0, 0), (60, R, 0, 0)), (10,), DURATION)
def effect(m, t): pass
