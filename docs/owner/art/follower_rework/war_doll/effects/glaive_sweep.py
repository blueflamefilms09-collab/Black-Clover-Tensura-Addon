"""Glaive Sweep: the halberd goes far back over her right side while its blade opens like a mechanical wing; one full level sweep to the left, and the organ stands where it passed. The magic is DollMoves.organ."""
from doll_pose import *
DURATION = 44
def extra(t): w = span(t, 4, 10, 11, 13) * -8 + span(t, 12, 14, 22, 34) * 18; return {"wings": (w, 0, 0), "tail": (-10 * span(t, 11, 15, 20, 34), -14 * span(t, 11, 15, 20, 34), 0), "tabard": (5 * span(t, 11, 15, 20, 34), 0, 0)}
BACK = dict(arm_r=(62, 52, 0), arm_l=(52, -30, 0), body=(6, 0, 34), head=(4, 0, -28), leg_r=(-22, 6, 0), leg_l=(20, 6, 0), aim=(-.78, .46, -.42), face=(0, 1, 0))
MID = dict(arm_r=(84, 6, 0), arm_l=(40, 6, 0), body=(10, 0, 4), head=(2, 0, -4), leg_r=(-12, 5, 0), leg_l=(14, 5, 0), aim=(-.10, .10, .99), face=(0, 1, 0))
END = dict(arm_r=(74, -40, 0), arm_l=(-10, 46, 0), body=(8, 0, -30), head=(2, 0, 22), leg_r=(14, 6, 0), leg_l=(-14, 6, 0), aim=(.88, .22, .42), face=(0, 1, 0))
pose, turns = move(DURATION, (7, smooth, BACK), (10, line, dict(BACK, body=(6, 0, 38))), (12, pull, MID), (15, snap, END), (24, line, END), (34, smooth, dict(arm_r=(66, -10, -20), arm_l=(4, 12, 0), aim=(.10, .96, .25))), (41, smooth, {}))
def effect(m, t): pass
