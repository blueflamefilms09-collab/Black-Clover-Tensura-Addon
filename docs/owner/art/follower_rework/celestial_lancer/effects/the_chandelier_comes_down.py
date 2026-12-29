"""The Chandelier Comes Down: a bow and an open hand that lets it down, a look upward, one wide cut with the lance far over the head, a shrug behind the arm when it lands. The magic is LancerMoves.chandelier."""
from lancer_pose import *
DURATION = 86
blow = lambda t: smooth((t - 45) / 2) * (1 - smooth((t - 50) / 14))
def extra(t):
    b = blow(t); f = 7 * b * math.sin(t * 1.9)
    return {"ribbon": (-30 * b + f, 0, 0), "hair": (-18 * b + f, 0, 0), "locks": (-18 * b - f, 0, 0), "skirt": (-10 * b + f, 0, 0), "wing": (0, 12 * b + f, 0), "curl": (-10 * b + f, 0, 0)}
UP = dict(arm_r=(40, 14, -30), arm_l=(150, 26, 0), leg_r=(-8, 4, 0), leg_l=(10, 4, 0), body=(-8, 0, 0), head=(28, 0, 0), aim=(-.50, .78, .30))
pose, turns = move(DURATION, (6, smooth, dict(arm_r=(48, 16, -36), arm_l=(60, 40, 0), body=(16, 0, 0), head=(-18, 0, 0), leg_r=(-14, 4, 0), leg_l=(12, 4, 0), aim=(-.6, .7, .25))), (13, smooth, UP), (28, line, dict(UP, arm_l=(158, 18, 0), head=(32, 0, 0))),
                   (33, smooth, dict(arm_r=(86, 62, -20), arm_l=(70, 40, 0), body=(-6, -26, 0), head=(24, 0, 0), leg_r=(-22, 8, 0), leg_l=(20, 8, 0), aim=(-.92, .34, -.18))), (36, snap, dict(arm_r=(140, -24, 10), arm_l=(20, 50, 0), body=(6, 28, 0), head=(26, 0, 0), leg_r=(16, 8, 0), leg_l=(-14, 8, 0), aim=(.66, .74, .22))),
                   (43, line, dict(arm_r=(128, -20, 10), arm_l=(24, 48, 0), body=(4, 24, 0), head=(16, 0, 0), leg_r=(14, 8, 0), leg_l=(-12, 8, 0), aim=(.60, .78, .20))), (47, snap, dict(arm_r=(70, 20, -20), arm_l=(112, -24, 0), body=(-10, 10, 0), head=(-14, 0, 0), leg_r=(18, 8, 0), leg_l=(-26, 8, 0), aim=(-.4, .7, -.5))), (56, line, dict(arm_r=(66, 20, -20), arm_l=(96, -20, 0), body=(-6, 8, 0), head=(-8, 0, 0), leg_r=(14, 8, 0), leg_l=(-20, 8, 0), aim=(-.4, .75, -.4))), (68, smooth, {}), extra=extra)
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 13, 33, 36, 47)
