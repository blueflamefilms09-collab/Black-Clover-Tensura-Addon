"""Old North Wind: a cold comes over them; they pull the mantle close and look up over the shoulder, then breathe in together with him, chest out; the open hand shows him where. The blast goes past them from behind: hair, mantle and train fly to the front. At the end they rap the staff once and laugh at his cough."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 80
COLD = dict(arm_r=(70, -6, -50), rod=(0, 0), arm_l=(74, -14, 60), head=(-6, 24, 0), body=(8, 0, 0), leg_l=(4, 0, -2), leg_r=(-4, 0, 2), root=(-.03,), mantle=(-6, 0, 0))
IN = dict(arm_r=(80, 34, -20), rod=(12, 180), arm_l=(80, 60, 0), head=(-22, 0, 0), body=(-12, 0, 0), leg_l=(-4, 0, -4), leg_r=(8, 0, 4), root=(.02,), hair=(26, 0, 0), mantle=(34, 0, 0), train=(22, 0, 0))
SHOW = dict(arm_r=(62, 24, -40), rod=(8, -90), arm_l=(94, 8, 0), head=(4, 0, 0), body=(14, 0, 0), leg_l=(32, 0, -6), leg_r=(-26, 0, 6), root=(-.10,), hair=(-34, 0, 0), mantle=(-20, 0, 0), train=(-26, 0, 0), front=(-34, 0, 0), tassels=(0, 0, 0))
LAUGH = dict(arm_r=(66, 6, -56), rod=(0, 0), arm_l=(50, 40, 20), head=(-16, 28, 0), body=(-4, 8, 0), leg_l=(6, 0, -3), leg_r=(-4, 0, 3))
SHOW.pop("tassels")
def flap(t, s):
    w = smooth((t - 35) / 3) * smooth((58 - t) / 5); q = math.sin(t * 1.9); a = dict(s)
    for n, k in (("hair", 7), ("mantle", 6), ("train", 8), ("front", 7)): a[n] = (s[n][0] + w * k * q, s[n][1] + w * k * .6 * math.sin(t * 1.3 + k), 0)
    return a
ar.make(globals(), (10, smooth, COLD), (17, smooth, COLD), (30, smooth, IN), (35, blow, SHOW), (55, smooth, SHOW), (63, smooth, LAUGH), (70, smooth, LAUGH), (80, smooth, {}), more=flap)
