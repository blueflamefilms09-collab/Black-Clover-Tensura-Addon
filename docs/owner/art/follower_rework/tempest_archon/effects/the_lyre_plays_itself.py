"""The Lyre Plays Itself: eyes shut, head on one side, they listen; the open hand strokes the air three times, wider each time, and the chord goes out; the last string they quiet with one finger."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 56
HEAR = dict(arm_r=(64, 4, -66), rod=(0, 0), arm_l=(120, 20, 40), head=(6, 8, 12), body=(0, 6, 0))
def chord(k): return dict(arm_r=(64 + 4 * k, 6 + 8 * k, -60 + 6 * k), rod=(6 + 5 * k, -90), arm_l=(88, 40 + 14 * k, 0), head=(-4 - 4 * k, 0, -4), body=(4 + 2 * k, -8 - 4 * k, 0), leg_l=(8 + 6 * k, 0, -4), leg_r=(-8 - 5 * k, 0, 4), root=(-.02 - .02 * k,), hair=(-8 - 5 * k, 0, 0), mantle=(12 + 7 * k, 0, 0), train=(8 + 6 * k, 0, 0), drums=(6, 0, 0))
def back(k): return dict(arm_r=(64, 4, -64), rod=(4, 0), arm_l=(104, -10 - 4 * k, 40), head=(4, 6, 8), body=(-3, 10 + 3 * k, 0), leg_l=(4, 0, -3), leg_r=(-4, 0, 3))
HUSH = dict(arm_r=(64, 4, -66), rod=(0, 0), arm_l=(100, 34, 30), head=(-6, 40, 0), body=(0, 14, 0))
ar.make(globals(), (8, smooth, HEAR), (11.5, smooth, back(0)), (14.5, blow, chord(0)), (19.5, smooth, back(1)), (22.5, blow, chord(1)), (27.5, smooth, back(2)), (30.5, blow, chord(2)), (37, smooth, chord(2)), (43, smooth, HUSH), (47, smooth, HUSH), (56, smooth, {}))
