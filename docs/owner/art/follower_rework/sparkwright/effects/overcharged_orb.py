"""Overcharged Orb. They wind the ball up between the gauntlets, bent over it and shaking more and more, throw it with the whole body, see what they have done, hide behind both gloves, and look out again. The orb, the gauges and the flower: SparkwrightMoves.java."""
from math import sin
from stance import *
DURATION = 74
HIDE = lambda t: ("weapon_turn",) if 1 <= t <= 62 else ()
def effect(m, t): pass
solids = effect
def pose(t):
    w = span(t, 0, 10, 13, 16); back_ = span(t, 11.5, 14, 14.5, 16.5); push = span(t, 14, 16.5, 20, 25); duck = span(t, 24, 26.5, 40, 48); peek = span(t, 38, 44, 58, 68); shake = w * (.5 + 1.6 * smooth(t / 13)) * sin(t * 2.3) + 1.2 * duck * sin(t * 1.9)
    return stand(up=10 * w + 34 * back_ + 14 * push + 34 * duck + 2 * peek + shake, gap=17 * w - 21 * push - 6 * duck, r=(0, 6 * w - 6 * duck, 8 * duck), l=(0, 6 * w - 6 * duck, 8 * duck),
                 head=(8 * w - 12 * back_ + 4 * push + 22 * duck - 8 * peek, 0, 7 * peek), body=(4 * w - 9 * back_ + 13 * push - 8 * duck, 0, 0),
                 lr=(-9 * w - 14 * back_ + 32 * push - 14 * duck, 2 * w, 0), ll=(6 * w + 6 * back_ - 28 * push + 12 * duck, 2 * w, 0), lift=-.02 * w - .05 * push - .04 * duck)
def turns(t):
    b = span(t, 25.5, 28, 34, 48); w = span(t, 2, 12, 14, 18)
    return {"hair": (6 * w + 9 * b + b * 2 * sin(t * 1.4), 0, 0), "tail": (10 * w + 26 * b, 0, 0), "apron": (-16 * b, 0, 0), "coat": (20 * b + 3 * b * sin(t * .9), 0, 0)}
