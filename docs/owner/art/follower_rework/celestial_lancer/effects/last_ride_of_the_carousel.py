"""Last Ride of the Carousel: the free hand turns the crank of a barrel organ (it sticks twice), then they stand on the platform as ringmaster, turn once with open arms while the horses run, and bow at the end. The magic is LancerMoves.carousel."""
from lancer_pose import *
DURATION = 88
run = lambda t: smooth((t - 30) / 8) * (1 - smooth((t - 62) / 10))
def extra(t):
    w = run(t); f = 6 * w * math.sin(t * .8)
    return {"ribbon": (-26 * w + f, 16 * w, 0), "hair": (-10 * w + f, 10 * w, 0), "locks": (-10 * w - f, 0, 0), "skirt": (-14 * w + f, 0, 0), "wing": (0, 10 * w + f, 0), "curl": (-8 * w + f, 0, 0), "charm": (-24 * w + f, 0, 0), "root": (0, 360 * smooth((t - 34) / 32) % 360, 0)}
def crank(t, a): return (t, line, dict(arm_r=(56, 6, -40), arm_l=(52 + 22 * math.sin(a), 6 + 14 * math.cos(a), 0), body=(6, 0, 0), head=(-12, 0, 0), leg_r=(-6, 3, 0), leg_l=(8, 3, 0), aim=(-.34, .92, .2)))
WIDE = dict(arm_r=(64, 66, -30), arm_l=(66, 72, 0), leg_r=(0, 5, 0), leg_l=(4, 5, 0), body=(-6, 0, 0), head=(12, 0, 0), aim=(-.80, .55, .20))
pose, turns = move(DURATION, crank(4, 0), crank(6, 1.7), crank(8, 1.7), crank(10, 3.6), crank(12, 3.6), *[crank(13 + i, 3.6 + i * .95) for i in range(12)], (31, smooth, WIDE), (36, snap, dict(WIDE, arm_l=(120, 60, 0), arm_r=(90, 60, -30), aim=(-.66, .74, .1))), (62, line, dict(WIDE, arm_l=(112, 70, 0), arm_r=(80, 66, -30), aim=(-.74, .66, .1))),
                   (72, smooth, dict(arm_r=(50, 40, -40), arm_l=(40, 56, 0), body=(26, 0, 0), head=(-10, 0, 0), leg_r=(-20, 4, 0), leg_l=(14, 4, 0), aim=(-.70, .70, .1))), (78, line, dict(arm_r=(50, 40, -40), arm_l=(36, 56, 0), body=(24, 0, 0), head=(-8, 0, 0), leg_r=(-18, 4, 0), leg_l=(12, 4, 0), aim=(-.70, .70, .1))),
                   lift=lambda t: .52 * smooth((t - 5) / 7) * (1 - smooth((t - 77) / 6)), extra=extra)
def effect(m, t): pass
