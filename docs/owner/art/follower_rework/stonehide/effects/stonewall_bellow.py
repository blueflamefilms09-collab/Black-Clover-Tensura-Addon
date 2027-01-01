"""Stonewall Bellow: arms back, chest out, one deep breath; then he roars, bent forward, both fists low, shaking with it; then he stands like a stone, quite still, while the crust grows over him, and shakes it off. The magic is StoneMoves.bellow."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from st import *
DURATION = 52
IN = dict(arm_r=(-34, 40, 0), arm_l=(-26, 40, 0), body=(16, 0, 0), head=(16, 0, 0), leg_r=(-8, 6, 0), leg_l=(8, 6, 0), stones=(-10, 0, 0))
ROAR = dict(arm_r=(-20, 52, 0), arm_l=(-14, 50, 0), body=(-16, 0, 0), head=(24, 0, 0), leg_r=(-18, 10, 0), leg_l=(20, 10, 0), root=(-.10,), stones=(18, 0, 0))
STONE = dict(arm_r=(6, 24, 0), arm_l=(8, 26, 0), body=(0, 0, 0), head=(-4, 0, 0), leg_r=(-4, 7, 0), leg_l=(4, 7, 0))
shake = lambda t: {**ROAR, "head": (24 + 2 * math.sin(t * 2.4), 2.4 * math.sin(t * 2.9), 0), "body": (-16 + 1.5 * math.sin(t * 2.6), 0, 0)}
pose, turns = move(52, (7, smooth, IN), (12.5, smooth, {**IN, "body": (20, 0, 0), "head": (20, 0, 0)}), (15, snap, ROAR), *[(t, smooth, shake(t)) for t in range(16, 26)], (30, smooth, STONE), (43, smooth, STONE), (45, snap, {**STONE, "arm_r": (18, 34, 0), "arm_l": (20, 36, 0), "body": (-4, 0, 0)}), (47.5, smooth, {**STONE, "body": (3, 0, 0)}))
