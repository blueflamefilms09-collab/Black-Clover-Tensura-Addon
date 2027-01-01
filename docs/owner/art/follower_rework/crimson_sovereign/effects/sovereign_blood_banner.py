"""Blood Banner: the left fist strikes the breastplate, once, twice; the frame rises behind him; as the cloth falls he throws the sword up, and holds it there while the drums beat. The magic is CrimsonBMoves.bloodBanner."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cb import *
DURATION = 66
ALLIES = [(3.4, 2.2), (-3.6, 1.6), (4.6, -2.6), (-1.2, 5.2)]
AWAY = dict(arm_l=(58, 34, 0), head=(4, 0, 0), body=(3, 0, 0), tip=(-.26, -.40, .88)); BEAT = dict(reach=1., at=(.02, 1.10, .34), head=(-6, 0, 0), tip=(-.26, -.40, .88))
UP = dict(arm_r=(164, 10, 0), arm_l=(10, 20, 0), head=(12, 0, 0), body=(6, 0, 0), leg_l=(10, 5, 0), leg_r=(-8, 5, 0), tip=(-.06, .97, .24), edge=(0, -.2, 1))
pose, turns = act(66, (2.4, smooth, AWAY), (4, pull, BEAT), (6, smooth, {**AWAY, "arm_l": (48, 24, 0)}), (7.6, pull, BEAT), (12, smooth, BEAT), (15, smooth, dict(arm_r=(60, 20, 0), arm_l=(6, 16, 0), body=(-5, 0, 0), tip=(-.3, -.2, .93))), (18, pull, UP), *((20 + 8 * i + d, smooth, {**UP, "root": r, "arm_r": (164 + 10 * r / .05, 10, 0)}) for i in range(4) for d, r in ((0, .05), (3, 0.), (7, 0.))), (56, smooth, UP), more=lambda t: cloth(t, 17, 54, 24, 7, .7))
