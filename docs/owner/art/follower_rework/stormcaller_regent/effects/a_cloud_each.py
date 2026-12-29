"""A Cloud Each: the rod is held aside like a spoon, the open hand comes up, is stirred, throws the cloud out in one round movement and stays open while the four clouds are away; at the end the cloud is back."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc
DURATION = 50
FOES = [(-2.6, 7.2), (2.4, 6.4), (-0.6, 9.8), (3.6, 9.6)]
from sc import smooth, fast
LOOK = dict(arm_l=(58, 12, -36), arm_r=(88, -22, -34), rod=(38, 62), head=(-14, 14, 0), body=(3, 6, 0))
s = lambda a, b, r, q: {**LOOK, "arm_r": (88 + a, -22 + b, -34), "rod": (r, q)}
SEND = dict(arm_l=(104, 26, -6), arm_r=(50, 10, -36), rod=(12, -70), head=(2, 0, 0), body=(6, -10, 0), leg_l=(14, 0, -3), leg_r=(-14, 0, 3), hair=(5, 0, 0), mantle=(10, 0, 0))
CALL = {**SEND, "arm_l": (80, 14, -14), "head": (-6, 0, 0), "body": (2, 0, 0)}
sc.make(globals(), (3, smooth, LOOK), (4.5, smooth, s(5, 6, 44, 40)), (6, smooth, s(0, 0, 30, 88)), (7.5, smooth, s(-4, 6, 44, 50)), (11, fast, SEND), (16, smooth, {**SEND, "arm_l": (116, 20, -8)}), (18, fast, CALL), (36, smooth, CALL), (50, smooth, {}))
def HIDE(t): return ["weapon_l", "weapon_turn"] if 6.5 <= t < 43 else []
