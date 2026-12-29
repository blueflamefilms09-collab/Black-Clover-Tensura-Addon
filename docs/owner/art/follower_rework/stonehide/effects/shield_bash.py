"""Shield Bash: the shield is set down before him, he puts the shoulder to it and pushes, legs digging in, the club dragged behind; at the end he leans on it, breathing, and stands up. The magic is StoneMoves.bash."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from st import *
DURATION = 34
DASH = True
SET = dict(arm_l=(66, 8, 0), arm_r=(10, 26, 0), body=(-10, -10, 0), head=(4, 0, 0), leg_r=(-20, 5, 0), leg_l=(26, 5, 0), root=(-.06,))
PUSH = dict(arm_l=(80, 2, 0), arm_r=(-34, 24, 0), body=(-30, -14, 0), head=(16, 0, 0), leg_r=(-44, 6, 0), leg_l=(40, 6, 0), root=(-.16,), stones=(16, 0, 0))
def run(t): k = 40 * math.cos((t - 7.5) * 1.25); return {**PUSH, "leg_r": (-8 - k, 6, 0), "leg_l": (-8 + k, 6, 0)}
pose, turns = move(34, (4, smooth, SET), (6, smooth, {**SET, "body": (-2, -8, 0)}), (7.5, snap, PUSH), *[(t, smooth, run(t)) for t in range(9, 18)], (21, smooth, {**PUSH, "body": (-20, -8, 0), "arm_r": (4, 22, 0), "leg_r": (-26, 5, 0), "leg_l": (30, 5, 0)}), (26, smooth, dict(arm_l=(50, 8, 0), body=(-12, 0, 0), head=(-8, 0, 0))))
