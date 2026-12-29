"""Full Moon Reverie: both blades go up slowly in a wide bow and touch over his head; he stands on his toes, looks up at them, stays; then he leads the light down with both arms, opens them, bows his head. The magic is MoonbladeMoves.reverie."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mb import *
DURATION = 62
ALLIES = [(-2.6, 1.6), (2.8, 1.0), (.6, 3.2)]
WIDE = dict(arm_r=(60, 92, 0), arm_l=(60, 92, 0), body=(6, 0, 0), head=(8, 0, 0))
UP = dict(arm_r=(116, -14, 0), arm_l=(116, -14, 0), body=(7, 0, 0), head=(26, 0, 0), leg_r=(-2, 2, 0), leg_l=(2, 2, 0), hair=(-8, 0, 0))
OPEN = dict(arm_r=(74, 58, 0), arm_l=(74, 58, 0), body=(4, 0, 0), head=(8, 0, 0), leg_r=(-4, 4, 0), leg_l=(4, 4, 0))
pose, turns = move(62, (6, smooth, WIDE), (12.5, smooth, UP), (24, smooth, {**UP, "body": (10, 0, 0)}), (33, smooth, OPEN), (42, smooth, {**OPEN, "arm_r": (66, 66, 0), "arm_l": (66, 66, 0)}), (52, smooth, dict(arm_r=(40, 20, 0), arm_l=(36, 18, 0), head=(-16, 0, 0), body=(-8, 0, 0))))
