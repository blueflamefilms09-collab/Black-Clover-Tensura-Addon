"""Crimson Sky Cleave (dash, 52 ticks, lands at 20): a deep crouch, a leap, the cape opens; the sword goes once round over the head and he comes down with it, on one knee. The magic is CrimsonAMoves.sky."""
from ca import *
DURATION = 52
UP = dict(leg_r=(34, 4, 0), leg_l=(-14, 6, 0), head=(-6, 0, 0))
KNEEL = dict(leg_r=(-84, 6, 0), leg_l=(46, 4, 0), root=-.42, body=(22, 0, 0), head=(4, 0, 0), arm_r=(62, -20, 0), tip=(.10, -.42, .90), edge=(0, -.9, -.4), both=1.)
pose, turns = act(DURATION, (3.4, smooth, dict(leg_r=(-46, 4, 0), leg_l=(38, 4, 0), root=-.30, body=(24, 0, 0), head=(-10, 0, 0), arm_r=(-24, 10, 0), tip=(-.20, -.10, -.98), edge=(0, -1, 0), arm_l=(-40, 18, 0))), (9, snap, dict(UP, root=3.1, body=(-8, 0, 0), arm_r=(60, 60, 0), tip=(-.86, .40, .2), edge=(0, -.4, .9), arm_l=(60, 60, 0))),
                  (13, line, dict(UP, root=3.55, body=(-12, 0, 0), arm_r=(150, 30, 0), tip=(-.70, .70, -.10), edge=(.7, .7, 0), arm_l=(40, 70, 0))), (15.4, smooth, dict(UP, root=3.6, body=(-10, -36, 0), arm_r=(160, 34, 0), tip=(-.92, .10, -.38), edge=(-.3, 0, .95), arm_l=(30, 60, 0))), (18, line, dict(UP, root=3.35, body=(4, 40, 0), arm_r=(130, -40, 0), tip=(.72, -.05, .70), edge=(.7, 0, -.7), arm_l=(20, 66, 0), yaw=0)), (18.6, line, dict(UP, root=2.9, body=(-8, 10, 0), arm_r=(172, -8, 0), both=1., tip=(.0, .80, -.60), edge=(0, .6, .8))),
                  (20, pull, KNEEL), (32, line, dict(KNEEL, body=(20, 0, 0), head=(-4, 0, 0))), (46, smooth, {}), more=lambda t: {**cloth(t, 4, 20, -30, 7, 1., 3), "cape": (-62 * span(t, 4, 8, 17, 21) + 40 * span(t, 18.4, 19.6, 20, 25) + 5 * math.sin(t) * span(t, 4, 7, 22, 30), 0, 0)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(3.4, 9, 13, 15.4, 18, 20); pose.java("SKY", *range(0, 27))
