"""Storm Kept in Jars: they look the five over like a cook his shelf, then the staff points and points again, one small jerk for every jar that leaves; at the end the open hand asks: more?"""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 48
FOES = [(-3.2, 8.0), (-.9, 10.0), (1.6, 9.0), (3.8, 7.4)]
LOOK = dict(arm_r=(70, 10, -50), rod=(0, 0), arm_l=(92, 74, 0), head=(2, 44, 0), body=(0, 14, 0), leg_l=(4, 0, -4), leg_r=(-4, 0, 4))
BACK = dict(arm_r=(96, 24, -20), rod=(24, 180), arm_l=(80, 60, 0), head=(-4, 10, 0), body=(-8, -10, 0), leg_l=(-8, 0, -4), leg_r=(10, 0, 4))
AIM = dict(arm_r=(92, 4, -14), rod=(58, 0), arm_l=(56, 50, 0), head=(-2, 0, 0), body=(9, 4, 0), leg_l=(24, 0, -5), leg_r=(-20, 0, 5), root=(-.05,), hair=(-14, 0, 0), mantle=(20, 0, 0), train=(10, 0, 0))
MORE = dict(arm_r=(66, 6, -60), rod=(0, 0), arm_l=(70, 50, 50), head=(-6, -8, 6), body=(0, 0, 0))
def jerk(t, s):
    k = sum(math.exp(-((t - 11.4 - 2.4 * i) / .55) ** 2) for i in range(5)); s = dict(s); s["arm_r"] = (s["arm_r"][0] - 12 * k, *s["arm_r"][1:]); s["rod"] = tuple(s["rod"] + (0, .0)); s["hair"] = (s["hair"][0] - 6 * k, 0, 0); return s
ar.make(globals(), (5, smooth, LOOK), (7.5, smooth, LOOK), (9.5, smooth, BACK), (11.5, blow, AIM), (24, smooth, AIM), (33, smooth, MORE), (38, smooth, MORE), (48, smooth, {}), more=jerk)
