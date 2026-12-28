"""Comet Charge: the lance held high in salute, lowered slowly under the arm, the wait, and then they go; a slide on both heels, lance up. The magic is LancerMoves.comet."""
from lancer_pose import *
DURATION = 104
LOW = dict(arm_r=(38, 16, -8), arm_l=(34, 30, 0), leg_r=(-26, 6, 0), leg_l=(26, 6, 0), body=(16, 0, 0), head=(-10, 0, 0), aim=(-.02, .03, 1))
wind = lambda t: smooth((t - 14) / 36) * (1 - smooth((t - 66) / 14)); rush = lambda t: smooth((t - 54) / 3) * (1 - smooth((t - 63) / 7))
def extra(t):
    w, r = wind(t), rush(t); f = 6 * w * math.sin(t * .9) + 5 * r * math.sin(t * 2.3)
    return {"ribbon": (-34 * w - 40 * r + f, 8 * math.sin(t * .5) * w, 0), "hair": (-14 * w - 22 * r + f * .6, 0, 0), "locks": (-12 * w - 24 * r - f * .5, 0, 0), "curl": (-10 * w - 14 * r + f, 0, 0), "skirt": (-8 * w - 14 * r + f * .5, 0, 0), "wing": (0, 14 * w + 16 * r + f * .5, 0), "charm": (-20 * w - 20 * r + f, 0, 0)}
pose, turns = move(DURATION, (9, smooth, dict(arm_r=(128, 6, -6), arm_l=(4, 26, 0), leg_r=(0, 3, 0), leg_l=(0, 3, 0), body=(-5, 0, 0), head=(12, 0, 0), aim=(-.06, 1, .10))), (15, line, dict(arm_r=(132, 6, -6), arm_l=(4, 28, 0), leg_r=(0, 3, 0), leg_l=(0, 3, 0), body=(-6, 0, 0), head=(14, 0, 0), aim=(-.06, 1, .06))),
                   (32, smooth, LOW), (50, line, dict(LOW, body=(20, 0, 0), leg_r=(-32, 6, 0), leg_l=(32, 6, 0))), (55, smooth, dict(LOW, arm_r=(6, 18, -8), body=(26, 0, 0), leg_r=(-40, 6, 0), leg_l=(42, 6, 0), aim=(-.02, .0, 1))),
                   (58, snap, dict(LOW, arm_r=(66, 6, -4), arm_l=(-40, 24, 0), body=(34, 0, 0), head=(-26, 0, 0), leg_r=(-54, 4, 0), leg_l=(24, 4, 0), aim=(-.02, .04, 1))), (64, line, dict(LOW, arm_r=(70, 6, -4), arm_l=(-46, 26, 0), body=(36, 0, 0), head=(-28, 0, 0), leg_r=(-58, 4, 0), leg_l=(10, 4, 0), aim=(-.02, .04, 1))),
                   (69, snap, dict(LOW, arm_r=(50, 14, -8), arm_l=(20, 66, 0), body=(-14, 0, 0), head=(8, 0, 0), leg_r=(34, 8, 0), leg_l=(20, 10, 0), aim=(-.10, .45, .9))), (79, smooth, dict(arm_r=(140, 10, -6), arm_l=(-8, 30, 0), leg_r=(0, 5, 0), leg_l=(4, 5, 0), body=(-5, 0, 0), head=(14, 0, 0), aim=(-.08, 1, .12))), (90, line, dict(arm_r=(138, 10, -6), arm_l=(-8, 28, 0), leg_r=(0, 5, 0), leg_l=(4, 5, 0), body=(-4, 0, 0), head=(12, 0, 0), aim=(-.08, 1, .12))),
                   lift=lambda t: .10 * smooth((t - 40) / 14) * (1 - smooth((t - 64) / 5)) + .35 * smooth((t - 55) / 3) * (1 - smooth((t - 63) / 5)), extra=extra)
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 9, 32, 50, 55, 58, 64, 79)
