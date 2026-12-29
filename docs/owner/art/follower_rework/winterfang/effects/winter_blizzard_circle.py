"""Blizzard Circle: one blade lifted with a small bell on its point, it rings twice; then she draws the storm down with both blades and holds it there, until she lets it lie down. The magic is WinterMoves.blizzard."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 64
BELL = dict(arm_l=(112, 12, 0), body=(2, 0, 0), head=(4, 0, 0), tail=(6, 0, 0))
CALL = dict(arm_r=(140, 30, 0), arm_l=(140, 30, 0), body=(8, 0, 0), head=(16, 0, 0), leg_r=(-10, 6, 0), leg_l=(12, 6, 0), tail=(14, 0, 0))
PRESS = dict(arm_r=(76, 26, 0), arm_l=(76, 26, 0), body=(-16, 0, 0), head=(6, 0, 0), leg_r=(-30, 7, 0), leg_l=(28, 7, 0), root=(-.14,), tail=(26, 0, 0), mane=(-16, 0, 0))
pose, turns = move(64, (3, smooth, BELL), (4.5, smooth, {**BELL, "arm_l": (104, 4, 0)}), (6, smooth, BELL), (7.5, smooth, {**BELL, "arm_l": (104, 4, 0)}), (9, smooth, BELL), (15, smooth, CALL), (20, snap, PRESS), *[(t, smooth, {**PRESS, "arm_r": (76 + 5 * (-1) ** (t // 4), 26, 0), "arm_l": (76 - 5 * (-1) ** (t // 4), 26, 0), "tail": (24, 10 * (-1) ** (t // 4), 0), "mane": (-12 - 4 * (t // 4 % 2), 0, 0)}) for t in range(24, 46, 4)], (52, smooth, dict(arm_r=(40, 18, 0), arm_l=(34, 18, 0), body=(-10, 0, 0), head=(-14, 0, 0), root=(-.04,))))
