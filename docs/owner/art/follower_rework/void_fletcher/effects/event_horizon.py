"""Event Horizon (pull, ultimate, 96 ticks, lands at 36): the bow goes up to the sleeping eye, a long draw while the sigil writes itself behind her, the needle leaves at 23; the open eye pulls at her cloak and hair, a fist closes with the lid at 62, she lowers the bow while the seam is sewn. The magic itself is FletcherMoves.horizon"""
from fletch import *
DURATION = 96
UP = 22
def more(t): p = span(t, 33, 38, 60, 64) + .5 * span(t, 62, 64, 66, 74); f = p * (.85 + .15 * math.sin(t * .9)); return {"cloak": (-22 * f, 0, 4 * f), "hair": (-20 * f, 0, 0), "locks": (-12 * f, 0, 0), "peak": (-14 * f, 0, 0), "skirt": (-14 * f, 0, 0), "drape": (-10 * f, 0, 0), "quiver": (0, 0, 7 * span(t, 6, 16, 22, 25))}
CALL = (118, 26, 0); CLOSE = (96, 6, 0)
pose, turns = act("event_horizon", ((0, R, 0, 0), (7, ("aim", 0, UP), 0, 0), (9, ("aim", 0, UP), 0, 0), (20, ("aim", 1, UP), 1, 0), (23, ("aim", 1, UP), 1, 0), (24, ("aim", 1, UP, (60, 60, 0)), 0, 0), (30, ("aim", .8, UP, (74, 62, 0)), 0, 0), (36, ("aim", .6, UP, CALL), 0, 0), (58, ("aim", .6, UP, CALL), 0, 0), (62, ("aim", .5, UP, CLOSE), 0, 0), (70, ("aim", .5, UP, CLOSE), 0, 0), (84, R, 0, 0), (96, R, 0, 0)), (23,), DURATION, more)
def effect(m, t): pass
