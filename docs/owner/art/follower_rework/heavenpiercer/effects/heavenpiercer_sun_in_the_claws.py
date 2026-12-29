"""Sun in the Claws: the free hand calls the eagle down, is held up under the sun, and strikes down when it falls at 34. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 82
CALL = ("arms", (30, 26, 0), (142, 30, 0), (-.55, .05, .83), (.26, 1, .1), (-8, 10), 9, 20); CALL2 = ("arms", (36, 34, 0), (166, 14, 0), (-.55, .05, .83), (.26, 1, .1), (-8, 10), 9, 28); STRIKE = ("arms", (44, 52, 0), (40, 50, 0), (-.7, .05, .7), (.30, 1, .1), (-16, 20), 11, -14); STRIKE2 = ("arms", (40, 46, 0), (36, 46, 0), (-.7, .05, .7), (.30, 1, .1), (-12, 14), 10, 4)
pose, turns = act("heavenpiercer_sun_in_the_claws", ((0, R, 0, 0), (9, CALL, 0, 0), (27, CALL2, 0, 0), (31, CALL2, 0, 0), (34, STRIKE, 0, 0), (54, STRIKE2, 0, 0), (72, R, 0, 0), (82, R, 0, 0)), (), DURATION)
def effect(m, t): pass
