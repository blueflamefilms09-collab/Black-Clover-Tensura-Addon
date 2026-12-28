"""Three Wild Roses (volley, 40 ticks, lands at 12): three arrows off one string; the magic itself is ThornbowMoves.roses"""
from scout import *
DURATION = 40
FOES = ((-2.6, 6.2), (.4, 7.6), (3., 5.6))
R = ("rest",)
pose, turns = act("thornbow_three_wild_roses", ((0, R, 0, 0), (3, ("aim", 0, 0), 0, 1), (4, ("aim", 0, 0), 0, 1), (7, ("aim", 1, 0), 1, 1), (8, ("aim", 1, 0), 1, 1), (9, ("aim", 1, 0, (60, 60, 0)), 0, 0), (13, ("aim", .8, 0, (74, 62, 0)), 0, 0), (22, ("aim", .5, 0, FREE), 0, 0), (34, R, 0, 0), (40, R, 0, 0)), (8,), DURATION)
def effect(m, t): pass
