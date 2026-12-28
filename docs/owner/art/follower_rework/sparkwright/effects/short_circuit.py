"""Short Circuit. They drop into a deep crouch and slap both palms on the floor, watch the plan draw itself, jump up a hand's breadth when the fuses blow and stand up through their own smoke. The plan: SparkwrightMoves.java."""
from math import sin
from stance import *
DURATION = 40
HIDE = lambda t: ("weapon_turn",) if 1 <= t <= 39 else ()      # the ball and its sparks: SparkwrightMoves.held draws them alive, between the hands wherever these are
def effect(m, t): pass
solids = effect
def pose(t):
    up = span(t, 0, 1.6, 1.8, 3); down = span(t, 1.4, 3.6, 19, 29); jolt = span(t, 11.8, 13, 13.6, 17); buzz = down * span(t, 9, 11, 13, 19) * 1.2 * sin(t * 3)
    return stand(up=52 * up - 33 * down + buzz + 10 * jolt, gap=2 * down, r=(0, 2 * down, 2 * down), l=(0, -2 * down, 0), head=(-8 * up + 2 * down - 15 * jolt, 0, 4 * down * sin(t * .3)), body=(-5 * up + -14 * down - 10 * jolt, 0, 0),
                 lr=(62 * down, 4 * down, 0), ll=(-58 * down, 0, 0), lift=.05 * up - .46 * down + .07 * jolt)
def turns(t):
    b = span(t, 11.5, 13, 16, 28); d = span(t, 1.5, 4, 19, 29); return {"hair": (9 * b, 0, 0), "tail": (-20 * d + 14 * b, 0, 0), "apron": (16 * d, 0, 0), "coat": (14 * b - 20 * d, 0, 0)}
