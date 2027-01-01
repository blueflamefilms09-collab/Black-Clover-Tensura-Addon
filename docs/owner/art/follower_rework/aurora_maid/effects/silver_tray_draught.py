"""Silver Tray Draught: she lifts the tray to her shoulder and lets it spin on one finger, looks up as the great dome comes down, then opens the hand to it like a waiter who says: it is served. The magic is MaidMoves.served."""
from maid_pose import *
DURATION = 62
ALLIES = [(3.2, 1.8), (-3.2, 2.2), (.4, -3.6)]
def HIDE(t): return ("tray",) if 2 <= t <= 58 else ()
SPIN = dict(arm_l=(160, 22, 0), head=(-14, 0, -8), body=(0, 0, -6)); SERVE = dict(arm_l=(118, 58, 0), arm_r=(40, 46, 0), head=(-18, 0, 0), body=(-6, 0, 0), leg_r=(6, 2, 0), leg_l=(-7, 2, 0)); GIVE = dict(arm_l=(84, 74, 0), arm_r=(30, 58, 0), head=(6, 0, 0), body=(6, 0, 0))
pose = move(DURATION, (5, smooth, SPIN), (10, line, SPIN), (15, snap, SERVE), (18, line, SERVE), (23, smooth, GIVE), (40, line, dict(GIVE, arm_l=(88, 70, 0))), (48, smooth, dict(head=(16, 0, 0), body=(12, 0, 0), arm_l=(76, 34, 0))), (54, smooth, dict(arm_l=(110, 40, 0))))
def effect(m, t): pass
