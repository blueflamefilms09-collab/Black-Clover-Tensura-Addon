"""Spring Boots. They stand on a steel spring, press it flat with bent knees, and are shot off: chest forward, one glove out in front, legs trailing; they land in a wide slide. The spring and its loops of light: SparkwrightMoves.java."""
from math import sin
from stance import *
DURATION = 28
def effect(m, t): pass
solids = effect
def pose(t):
    press = span(t, 0, 5.2, 5.8, 7); fly = span(t, 5.9, 7.6, 13, 17); land = span(t, 14, 17, 19, 26); on = smooth(t / 2.5) * (1 - smooth((t - 6) / 4))
    return stand(up=-24 * press + 14 * fly - 10 * land, gap=6 * fly, r=(0, 0, 6 * fly), l=(0, 0, 0), head=(16 * press - 24 * fly + 4 * land, 0, 0), body=(18 * press + 30 * fly + 8 * land, 0, 0),
                 lr=(26 * press - 34 * fly + 26 * land, 0, 0), ll=(-22 * press - 58 * fly - 24 * land, 0, 0), lift=on * (.935 - .42 * smooth(t / 5.2)) * (1 - .5 * smooth((t - 6) / 2)) - .12 * press + .34 * fly - .07 * land)
def turns(t):
    b = span(t, 6, 8, 14, 22); return {"hair": (13 * b + 2 * b * sin(t * 2), 0, 0), "tail": (34 * b, 0, 0), "coat": (34 * b + 5 * b * sin(t * 1.5), 0, 0), "apron": (42 * b, 0, 0)}
