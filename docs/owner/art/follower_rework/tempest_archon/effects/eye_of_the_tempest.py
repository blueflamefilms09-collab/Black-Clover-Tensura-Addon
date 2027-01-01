"""Eye of the Tempest: the staff is lifted high and held there while the wall of the storm grows; both hands take it down, foot first, into the ground; the open arm pulls the storm in and throws it out again. Where they stand not one hair moves: only at the blow do hair and mantle jump once."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 112
UP = dict(arm_r=(150, 30, -8), rod=(7, -120), arm_l=(64, 40, -10), head=(-14, 0, 0), body=(-4, 0, 0), leg_l=(6, 0, -4), leg_r=(-6, 0, 4), drums=(-8, 0, 0))
HIGH = {**UP, "arm_r": (158, 30, -8), "arm_l": (110, 40, -10), "head": (-20, 0, 0), "root": (.02,), "crown": (0, 120, 0)}
LIFT = {**HIGH, "arm_r": (170, 28, -8), "arm_l": (150, 24, 8), "root": (.10,), "crown": (0, 150, 0), "body": (-8, 0, 0)}
DOWN = dict(arm_r=(74, 6, 4), rod=(0, 0), arm_l=(76, 12, 34), head=(14, 0, 0), body=(12, 0, 0), leg_l=(34, 0, -6), leg_r=(-26, 0, 6), root=(-.13,), hair=(-12, 0, 0), mantle=(20, 0, 0), train=(12, 0, 0), crown=(0, 190, 0), drums=(14, 0, 0))
PULL = {**DOWN, "arm_l": (92, 10, 30), "head": (4, 0, 0), "body": (6, 0, 0), "hair": (0, 0, 0), "mantle": (0, 0, 0), "train": (0, 0, 0), "crown": (0, 270, 0), "drums": (0, 0, 0)}
OPEN = dict(arm_r=(78, 26, -30), rod=(0, 0), arm_l=(88, 84, 0), head=(-10, 0, 0), body=(-6, 0, 0), leg_l=(10, 0, -5), leg_r=(-10, 0, 5), crown=(0, 330, 0), drums=(-10, 0, 0))
END = {"crown": (0, 360, 0)}
ar.make(globals(), (10, smooth, UP), (28, smooth, HIGH), (43, smooth, HIGH), (47, smooth, LIFT), (50, blow, DOWN), (54, smooth, DOWN), (62, smooth, PULL), (69, smooth, PULL), (74, fast, OPEN), (92, smooth, OPEN), (112, smooth, END))
