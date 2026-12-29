"""Firework With a Heart: the rocket is stood against the lance and lit, they turn away with a hand over one ear, follow it with their eyes, and throw both arms up at the bang. The magic is LancerMoves.firework."""
from lancer_pose import *
DURATION = 54
PROP = dict(arm_r=(66, 26, -34), arm_l=(74, -30, 0), body=(10, -10, 0), head=(-16, 14, 0), leg_r=(-10, 6, 0), leg_l=(10, 6, 0), aim=(-.34, .92, .20))
pose, turns = move(DURATION, (3, smooth, PROP), (6, line, dict(PROP, arm_l=(66, -34, 0))), (8, snap, dict(arm_r=(52, 30, -36), arm_l=(150, 16, 0), body=(-8, 20, 0), head=(6, -26, 8), leg_r=(-18, 8, 0), leg_l=(22, 8, 0), aim=(-.52, .84, .10))), (13, smooth, dict(arm_r=(50, 24, -36), arm_l=(128, 24, 0), body=(-10, 6, 0), head=(32, -4, 0), leg_r=(-10, 6, 0), leg_l=(14, 6, 0), aim=(-.46, .86, .16))), (23, line, dict(arm_r=(50, 24, -36), arm_l=(118, 26, 0), body=(-8, 4, 0), head=(26, 0, 0), leg_r=(-10, 6, 0), leg_l=(14, 6, 0), aim=(-.46, .86, .16))),
                   (26, snap, dict(arm_r=(146, 34, -10), arm_l=(150, 40, 0), body=(-12, 0, 0), head=(22, 0, 0), leg_r=(4, 10, 0), leg_l=(0, 10, 0), aim=(-.50, .86, -.05))), (38, line, dict(arm_r=(140, 34, -10), arm_l=(142, 42, 0), body=(-10, 0, 0), head=(18, 0, 0), leg_r=(4, 10, 0), leg_l=(0, 10, 0), aim=(-.48, .87, -.02))), (46, smooth, {}),
                   lift=lambda t: .28 * max(0., math.sin(math.pi * clamp((t - 24) / 6))), extra=lambda t: (lambda b: {"ribbon": (-26 * b, 0, 0), "hair": (-16 * b, 0, 0), "locks": (-16 * b, 0, 0), "skirt": (-10 * b, 0, 0), "wing": (0, 14 * b, 0)})(smooth((t - 24) / 2) * (1 - smooth((t - 28) / 12))))
def effect(m, t): pass
if __name__ == "__main__": pose.say(3, 6, 8, 26)
