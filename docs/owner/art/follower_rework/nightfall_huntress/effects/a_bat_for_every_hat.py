"""A Bat for Every Hat (volley, 46 ticks, 14 to 22): two fingers at the lips, a whistle, the cloak flies open; the hand points, waits, and lets them back in. The magic itself is HuntressMoves.bats"""
from night import *
DURATION = 46
FOES = ((-2.6, 6.4), (.6, 8.6), (3.1, 6.), (-.6, 11.))
def more(t): o = span(t, .5, 5, 41, 45.5); f = 5 * math.sin(t * .5) * o; return {"cape": (22 * o + f, 0, 0), "hair": (6 * o + f, 0, 0), "ear": (-12 * span(t, 1, 4, 8, 14), 0, 0), "skirt": (8 * o, 0, 0), "sleeve": (0, 0, 8 * o), "eclipse": (0, 0, 25 * smooth(t / 44))}
LIPS = ("palm", (128, -40, 0), (6, 0, 0)); POINT = ("palm", (92, 4, 0), (4, 0, 0)); UP = ("palm", (150, 12, 0), (26, 0, 0)); IN = ("palm", (60, 40, 0), (10, 0, 0))
pose, turns = act("huntress_a_bat_for_every_hat", ((0, R, 0, 0), (4, LIPS, 0, 0), (8, LIPS, 0, 0), (13, POINT, 0, 0), (23, POINT, 0, 0), (30, UP, 0, 0), (35, UP, 0, 0), (40, IN, 0, 0), (45, R, 0, 0), (46, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
