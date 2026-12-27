"""REED STEP: three long steps, bent forward, the crossbow close to the body. Water and reeds are MistwalkerMoves.reedStep"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 30
def step(s, up): return lambda q: q.hand((58, 16, 68), (50, 0, 10), ((-42 * s, 3, 0), (46 * s, 3, 0)), (16, 0, -4 * s), 9 * s, -.10 + up)
pose, turns = play(((0, None), (2, step(1, 0)), (3.6, step(0, .16)), (5.2, step(-1, 0)), (6.8, step(0, .16)), (8.4, step(1, 0)), (10, step(0, .13)), (11.6, step(-.8, 0)), (17, lambda q: q.hand((60, 18, 70), (52, 0, 10), ((-12, 5, 0), (16, 5, 0)), (10, 0, 0), lift=-.03)), (25, None), (30, None)), DURATION)
def effect(m, t): pass
