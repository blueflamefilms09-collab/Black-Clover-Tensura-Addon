"""Kite and Key: the left hand lets the kite go and gives line, a small pull, the arm goes up with it; when the light has run down the string the hand springs open and the sceptre points along the line."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc
DURATION = 46
from sc import smooth, fast
LET = dict(arm_l=(112, 8, -6), arm_r=(36, 8, -36), rod=(8, -60), head=(10, 0, 0), body=(-4, 6, 0), leg_l=(14, 0, -3), leg_r=(-12, 0, 3))
PULL = {**LET, "arm_l": (92, 6, -10), "body": (-8, 0, 0), "head": (16, 0, 0), "leg_l": (22, 0, -3), "hair": (-6, 0, 0)}
GIVE = {**LET, "arm_l": (138, 8, 0), "head": (20, 0, 0)}
OUCH = dict(arm_l=(98, 34, 0), arm_r=(94, 4, -8), rod=(70, 0), head=(-4, 0, 0), body=(6, -10, 0), leg_l=(24, 0, -4), leg_r=(-22, 0, 4), hair=(-14, 0, 0), mantle=(14, 0, 0))
sc.make(globals(), (3, smooth, LET), (6.5, smooth, PULL), (10, smooth, GIVE), (12.5, smooth, PULL), (15.5, smooth, GIVE), (17.5, fast, OUCH), (26, smooth, OUCH), (34, smooth, {**LET, "head": (12, 0, 0)}), (46, smooth, {}))
def HIDE(t): return ["weapon_l", "weapon_turn"] if 1.5 <= t < 38 else []
