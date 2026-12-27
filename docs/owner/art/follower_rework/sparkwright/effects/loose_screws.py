"""Loose Screws. They rattle the ball like a box of screws, once, twice, and fling it open: the gloves fly apart, up and down, and close again. The screws: SparkwrightMoves.java."""
from math import sin
from stance import *
DURATION = 36; FOES = [(-2.2, 7.5), (.4, 9), (2.6, 7), (-.6, 5.5)]
def effect(m, t): pass
solids = effect
def pose(t):
    rattle = span(t, 0, 1.2, 2.2, 3.6); fling = span(t, 2.6, 4.6, 9, 16); drill = span(t, 10, 12, 19, 23); pop = span(t, 21, 22.5, 24.5, 32)
    return stand(up=-10 * rattle + 10 * rattle * sin(t * 4.5) + 8 * fling + 5 * drill + 1.2 * drill * sin(t * 2.8) - 5 * pop, gap=24 * fling, r=(0, 4 * fling, 0), l=(0, 10 * fling, 0), head=(4 * rattle - 3 * fling + 6 * drill - 7 * pop, 8 * drill * sin(t * .35), 7 * pop),
                 body=(5 * rattle - 6 * fling + 5 * drill, 0, 0), lr=(14 * fling, 0, 0), ll=(-14 * fling, 0, 0), lift=-.02 * fling)
def turns(t):
    b = span(t, 3, 5, 8, 18); return {"hair": (6 * b, 0, 0), "tail": (14 * b, 0, 6 * b), "coat": (12 * b, 0, 0)}
