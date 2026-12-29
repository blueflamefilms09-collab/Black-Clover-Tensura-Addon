"""Berry Poultice (heal, 46 ticks, lands at 14): berries are pressed in the open left hand; the magic itself is ThornbowMoves.poultice"""
from scout import *
DURATION = 46
ALLIES = ((-2.8, 1.6), (2.6, 2.4), (1.6, -2.6))
R = ("rest",)
pose, turns = act("thornbow_berry_poultice", ((0, R, 0, 0), (5, ("palm", (78, 4, 0), 14), 0, 0), (9, ("palm", (78, 4, 0), 16), 0, 0), (12, ("palm", (84, 0, 0), 16), 0, 0), (15, ("palm", (76, 6, 0), 12), 0, 0), (22, ("palm", (58, 34, 0), 4), 0, 0), (31, ("palm", (58, 34, 0), 4), 0, 0), (41, R, 0, 0), (46, R, 0, 0)), (), DURATION)
def effect(m, t): pass
