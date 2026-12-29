"""Cathedral Light: she kneels for a moment with bowed head like in a church; the free hand calls the ruin up out of the ground and lets the light fall, then she stands in prayer until it is gone. The magic is DollMoves.cathedral."""
from doll_pose import *
DURATION = 58
def extra(t): w = 16 * span(t, 12, 20, 34, 50); return {"wings": (w, 0, 0), "halo": (14 * span(t, 4, 18, 36, 52), 0, 0), "tail": (-6 * span(t, 14, 20, 34, 50), 0, 0)}
BOW = dict(arm_l=(58, -34, 0), head=(26, 0, 0), body=(12, 0, 0), leg_r=(-6, 2, 0), leg_l=(10, 2, 0)); CALL = dict(arm_l=(118, 16, 0), head=(-12, 0, 0), body=(-4, 0, 0)); DOWN = dict(arm_l=(82, 24, 0), head=(-4, 0, 0), body=(4, 0, 0))
pose, turns = move(DURATION, (5, smooth, BOW), (8, line, BOW), (16, smooth, CALL), (18, line, dict(CALL, arm_l=(134, 16, 0))), (21, snap, DOWN), (36, line, dict(DOWN, arm_l=(78, 26, 0))), (46, smooth, dict(arm_l=(56, -34, 0), head=(18, 0, 0))), (52, line, dict(arm_l=(56, -34, 0), head=(18, 0, 0))))
def effect(m, t): pass
