"""Loose Screws. They dip both gloves to the pouch and toss the screws up, keep them humming over the parted hands, push them off towards the foes and lean into the drilling. The screws: SparkwrightMoves.java."""
from math import sin
from stance import *
DURATION = 36; FOES = [(-2.2, 7.5), (.4, 9), (2.6, 7), (-.6, 5.5)]
HIDE = lambda t: ("weapon_turn",) if 1 <= t <= 35 else ()      # the ball and its sparks: SparkwrightMoves.held draws them alive, between the hands wherever these are
def effect(m, t): pass
solids = effect
def pose(t):
    dip = span(t, 0, 1.0, 1.2, 2.6); toss = span(t, 1.2, 3.2, 6.0, 7.6); fling = span(t, 5.8, 7.4, 10, 16); drill = span(t, 10, 12, 19, 23); pop = span(t, 21, 22.5, 24.5, 32)
    return stand(up=-20 * dip + 26 * toss + toss * sin(t * 3.1) + 10 * fling + 5 * drill + 1.2 * drill * sin(t * 2.8) - 5 * pop, gap=9 * toss - 8 * fling, r=(0, 3 * toss, 0), l=(0, 3 * toss, 0), head=(9 * dip - 15 * toss + 3 * fling + 6 * drill - 7 * pop, 8 * drill * sin(t * .35), 7 * pop),
                 body=(6 * dip - 6 * toss + 7 * fling + 3 * drill, 0, 0), lr=(-6 * dip + 16 * fling, 0, 0), ll=(5 * dip - 16 * fling, 0, 0), lift=-.03 * dip - .02 * fling)
def turns(t):
    b = span(t, 3, 5, 8, 18); return {"hair": (6 * b, 0, 0), "tail": (14 * b, 0, 6 * b), "coat": (12 * b, 0, 0)}
