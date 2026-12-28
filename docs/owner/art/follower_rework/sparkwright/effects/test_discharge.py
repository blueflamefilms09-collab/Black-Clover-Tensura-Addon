"""Test Discharge. Both gloves are pushed out, they lean into it with a wide step and hold on; when the bolt lets go the gloves are thrown up and back, and they shake out their hands. The bolt: SparkwrightMoves.java."""
from math import sin
from stance import *
DURATION = 28
HIDE = lambda t: ("weapon_turn",) if 1 <= t <= 27 else ()      # the ball and its sparks: SparkwrightMoves.held draws them alive, between the hands wherever these are
def effect(m, t): pass
solids = effect
def pose(t):
    pull = span(t, 0, 2.5, 3, 5); push = span(t, 3, 5.5, 11.5, 13.5); kick = span(t, 11.5, 14, 17, 26); shake = push * smooth((t - 5) / 1.5) * 1.6 * sin(t * 3.1)
    return stand(up=-16 * pull + 14 * push + 46 * kick + shake, gap=-14 * push, r=(0, 0, 4 * push), l=(0, 0, 6 * push), head=(3 * push - 12 * kick, 0, -5 * kick), body=(-6 * pull + 11 * push - 13 * kick, 0, 0),
                 lr=(-6 * pull + 24 * push - 10 * kick, 0, 0), ll=(6 * pull - 26 * push + 8 * kick, 0, 0), lift=-.05 * push)
def turns(t):
    b = span(t, 5, 7, 12, 22); return {"hair": (7 * b + 2 * b * sin(t * 1.7), 0, 0), "tail": (18 * b, 0, 0), "coat": (16 * b + 3 * b * sin(t), 0, 0), "apron": (-6 * b, 0, 0)}
