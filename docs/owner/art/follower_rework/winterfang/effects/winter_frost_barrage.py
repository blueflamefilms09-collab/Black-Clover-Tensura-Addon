"""Frost Barrage: she shakes herself like a wet animal so that the frost flies out of the mane, looks up at the roof edge, and sends the icicles off one by one, right and left blade in turn. The magic is WinterMoves.barrage."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 50
FOES = [(-3.0, 8.0), (-.9, 9.6), (1.4, 8.6), (3.4, 7.0)]
READY = dict(arm_r=(150, 18, 0), arm_l=(150, 18, 0), body=(6, 0, 0), head=(20, 0, 0), leg_r=(-10, 6, 0), leg_l=(12, 6, 0), tail=(10, 0, 0))
RIGHT = dict(arm_r=(80, 0, 0), arm_l=(140, 24, 0), body=(-10, 0, 0), head=(4, 0, 0), leg_r=(-26, 6, 0), leg_l=(24, 6, 0), root=(-.10,), tail=(18, 8, 0), mane=(-8, 0, 0))
LEFT = {**RIGHT, "arm_r": (140, 24, 0), "arm_l": (80, 0, 0), "tail": (18, -8, 0)}
shake = [(1.4 + 1.1 * i, smooth, dict(body=(-14, 0, 0), head=(-14, 0, (-1) ** i * 20), mane=(8, (-1) ** i * -16, 0), arm_r=(20, 22, 0), arm_l=(16, 22, 0), tail=(0, (-1) ** i * 22, 0), root=(-.06,))) for i in range(5)]
pose, turns = move(50, *shake, (9.5, smooth, READY), (11, smooth, READY), *[(12.6 + 2.4 * i, smooth, (RIGHT, LEFT)[i % 2]) for i in range(6)], (31, smooth, {**RIGHT, "arm_l": (70, 30, 0)}), (40, smooth, dict(arm_r=(40, 10, 0), arm_l=(30, 10, 0), body=(-4, 0, 0))))
