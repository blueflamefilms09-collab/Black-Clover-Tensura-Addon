"""Wool of the Golden Ram: the hand holds up a curl of gold and throws it over the head; they duck under what comes down, settle into it, chin over the collar, and push out once with both arms as something runs against it; then they shake with it."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 60
CURL = dict(arm_r=(64, 4, -64), rod=(0, 0), arm_l=(96, 10, 60), head=(8, 14, 0), body=(2, 4, 0))
THROW = dict(arm_r=(66, 8, -60), rod=(4, 180), arm_l=(172, 10, 20), head=(-24, 0, 0), body=(-9, 0, 0), leg_l=(6, 0, -4), leg_r=(-6, 0, 4), root=(.05,))
DUCK = dict(arm_r=(52, 10, -56), rod=(0, 0), arm_l=(56, 26, 50), head=(14, 0, 0), body=(12, 0, 0), leg_l=(22, 0, -8), leg_r=(-16, 0, 8), root=(-.13,), hair=(-12, 0, 0))
PUSH = dict(arm_r=(72, 22, -40), rod=(0, 0), arm_l=(82, 34, 20), head=(-4, 0, 0), body=(6, 0, 0), leg_l=(18, 0, -10), leg_r=(-14, 0, 10), root=(-.07,))
SNUG = dict(arm_r=(60, 4, -62), rod=(0, 0), arm_l=(66, 6, 60), head=(-6, 0, 0), body=(2, 0, 0), leg_l=(4, 0, -5), leg_r=(-4, 0, 5))
def shake(t, s):
    k = smooth((t - 44) / 2) * smooth((52 - t) / 3) * math.sin((t - 44) * 2.3); s = dict(s); s["head"] = (s["head"][0], s["head"][1] + 16 * k, 0); s["body"] = (s["body"][0], s["body"][1] - 8 * k, 0); s["hair"] = (s["hair"][0], 14 * k, 0); return s
ar.make(globals(), (6, smooth, CURL), (9.5, fast, THROW), (13, blow, DUCK), (16, fast, PUSH), (24, smooth, SNUG), (43, smooth, SNUG), (60, smooth, {}), more=shake)
