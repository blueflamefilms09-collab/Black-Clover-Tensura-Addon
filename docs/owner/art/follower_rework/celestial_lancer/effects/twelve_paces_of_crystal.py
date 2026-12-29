"""Twelve Paces of Crystal: the lance under the arm, one foot far back, a breath, a single long thrust, held; then the arm comes back slowly. The magic is LancerMoves.paces."""
from lancer_pose import *
DURATION = 42
jab = lambda t: smooth((t - 11) / 2) * (1 - smooth((t - 17) / 12))
def extra(t): j = jab(t); f = 6 * j * math.sin(t * 2.1); return {"ribbon": (-38 * j + f, 0, 0), "hair": (-20 * j + f, 0, 0), "locks": (-20 * j - f, 0, 0), "skirt": (-14 * j + f, 0, 0), "wing": (0, 18 * j + f, 0), "curl": (-12 * j + f, 0, 0), "charm": (-24 * j, 0, 0)}
BACK = dict(arm_r=(-34, 22, -10), arm_l=(74, 10, 0), leg_r=(-40, 10, 0), leg_l=(34, 8, 0), body=(6, -34, 0), head=(-4, 24, 0), aim=(.02, .02, 1))
OUT = dict(arm_r=(86, 4, 0), arm_l=(-46, 30, 0), leg_r=(-46, 6, 0), leg_l=(44, 6, 0), body=(16, 30, 0), head=(-10, -20, 0), aim=(.0, .05, 1))
pose, turns = move(DURATION, (6, smooth, BACK), (10.0, line, dict(BACK, arm_r=(-42, 24, -10), body=(8, -40, 0))), (13, snap, OUT), (21, line, dict(OUT, arm_r=(82, 5, 0))), (30, smooth, dict(OUT, arm_r=(50, 10, -10), body=(8, 10, 0), leg_r=(-20, 6, 0), leg_l=(20, 6, 0), arm_l=(-20, 24, 0), head=(-6, -6, 0), aim=(-.1, .35, .9))), extra=extra)
def effect(m, t): pass
if __name__ == "__main__": pose.say(6, 10, 13, 21)
