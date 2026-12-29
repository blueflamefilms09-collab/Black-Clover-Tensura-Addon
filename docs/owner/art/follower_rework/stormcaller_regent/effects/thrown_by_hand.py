"""Thrown by Hand: the little cloud leaves the open left hand and becomes the great arm behind them; the hand is held to the sky, closes, draws back over the shoulder, throws, opens. The arm of cloud does the same (StormcallerMoves.java)."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc
DURATION = 74
from sc import smooth, fast
SKY = dict(arm_l=(158, 18, 0), arm_r=(38, 10, -30), rod=(12, -60), head=(18, 0, 0), body=(-5, 0, 0), hair=(-6, 0, 0), leg_l=(8, 0, -3), leg_r=(-8, 0, 3))
BACK = dict(arm_l=(192, 22, 0), arm_r=(62, 14, -10), rod=(20, -50), head=(4, 14, 0), body=(-9, -24, 0), hair=(-10, 0, 0), mantle=(10, 0, 0), leg_l=(-26, 0, -4), leg_r=(24, 0, 4), root=(-.05,))
THROW = dict(arm_l=(76, -14, 0), arm_r=(-14, 26, -20), rod=(26, -140), head=(-2, -8, 0), body=(16, 26, 0), hair=(12, 0, 0), mantle=(30, 0, 0), train=(16, 0, 0), leg_l=(34, 0, -4), leg_r=(-34, 0, 4), root=(-.10,))
OPEN = dict(arm_l=(96, 0, -16), arm_r=(36, 0, -36), rod=(6, -40), head=(2, 0, 0), body=(2, 0, 0), leg_l=(10, 0, -3), leg_r=(-8, 0, 3), mantle=(8, 0, 0))
sc.make(globals(), (7, smooth, SKY), (13, smooth, SKY), (21, smooth, BACK), (22, smooth, BACK), (26, fast, THROW), (33, smooth, THROW), (44, smooth, OPEN), (56, smooth, OPEN), (74, smooth, {}))
def HIDE(t): return ["weapon_l", "weapon_turn"] if 3 <= t < 66 else []
