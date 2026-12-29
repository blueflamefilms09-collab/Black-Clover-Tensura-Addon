"""Lantern Flash: she lifts the lantern high in front of her, where everybody sees the fist round its grip, the free hand winds the key at its foot; for one blink she looks away from it, then she turns with the light. The magic is MaidMoves.lighthouse."""
from maid_pose import *
DURATION = 50
def HIDE(t): return ("lantern",) if 3 <= t <= 46 else ()
UP = dict(arm_r=(136, 12, 0), arm_l=(120, 20, 0), head=(-12, 0, 0)); AWAY = dict(arm_r=(140, 10, 0), arm_l=(76, 58, 0), head=(16, 0, 18), body=(4, 0, 8)); FLASH = dict(arm_r=(144, 12, 0), arm_l=(60, 84, 0), head=(-6, 0, -8), body=(-8, 0, -14), leg_r=(9, 3, 0), leg_l=(-9, 3, 0))
pose = move(DURATION, (5, smooth, UP), (9, line, dict(UP, arm_l=(128, 14, 0))), (12, smooth, AWAY), (14, line, AWAY), (16, snap, FLASH), (30, line, dict(FLASH, body=(-6, 0, 14), head=(-4, 0, 10))), (42, smooth, dict(arm_r=(120, 20, 0))))
def effect(m, t): pass
