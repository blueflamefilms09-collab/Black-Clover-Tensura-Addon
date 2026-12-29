"""One Column, Then the Next: while the row grows they stand quite still, chin up, a hand open as if to say listen; then the staff goes out and taps the first column, hardly more than a knock; the arm stays out while the row goes down and they lean to look along it, and flinch a little at every blow."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 56
HUSH = dict(arm_r=(64, 6, -60), rod=(0, 0), arm_l=(84, 30, 20), head=(-12, 0, 0), body=(-3, 0, 0), leg_l=(4, 0, -3), leg_r=(-4, 0, 3))
DRAW = dict(arm_r=(50, 18, -40), rod=(18, 180), arm_l=(60, 40, 10), head=(-6, 0, 0), body=(-8, -10, 0), leg_l=(-8, 0, -4), leg_r=(10, 0, 4))
TAP = dict(arm_r=(86, 4, -12), rod=(72, 0), arm_l=(36, 44, 0), head=(-2, 0, 0), body=(12, 6, 0), leg_l=(26, 0, -5), leg_r=(-24, 0, 5), root=(-.06,), hair=(-10, 0, 0), mantle=(18, 0, 0))
SEE = {**TAP, "rod": (62, 0), "head": (-10, -16, 0), "body": (8, -4, 0), "arm_l": (40, 50, 0), "hair": (8, 0, 0), "mantle": (14, 0, 0)}
def flinch(t, s):
    k = sum(math.exp(-((t - 20 - 2.35 * i) / .9) ** 2) for i in range(7)) * (t > 18); s = dict(s); s["root"] = (s["root"][0] - .035 * k,); s["hair"] = (s["hair"][0] + 7 * k, 0, 0); s["mantle"] = (s["mantle"][0] + 6 * k, 0, 0); s["drums"] = (6 * k, 0, 0); return s
ar.make(globals(), (7, smooth, HUSH), (11, smooth, HUSH), (13.5, smooth, DRAW), (15.5, blow, TAP), (20, smooth, SEE), (38, smooth, SEE), (56, smooth, {}), more=flinch)
