"""It Rains Upwards: the open hand turns palm up and lifts, slowly, as if something heavy lay on it; the staff follows. When the cloud is full they hold it up there with two fingers, wait, and close the hand: everything falls."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 62
LOW = dict(arm_r=(60, 10, -50), rod=(0, 0), arm_l=(52, 14, 60), head=(10, 0, 0), body=(8, 0, 0), leg_l=(10, 0, -4), leg_r=(-8, 0, 4), root=(-.05,))
LIFT = dict(arm_r=(120, 16, -16), rod=(10, 0), arm_l=(120, 10, 70), head=(-8, 0, 0), body=(-4, 0, 0), leg_l=(14, 0, -4), leg_r=(-12, 0, 4), hair=(-8, 0, 0), mantle=(6, 0, 0))
FULL = dict(arm_r=(146, 30, -10), rod=(7, -60), arm_l=(158, 10, 60), head=(-22, 0, 0), body=(-7, 0, 0), leg_l=(6, 0, -3), leg_r=(-6, 0, 3), root=(.03,))
SHUT = dict(arm_r=(72, 6, -20), rod=(16, 0), arm_l=(62, 4, 10), head=(8, 0, 0), body=(12, 0, 0), leg_l=(24, 0, -5), leg_r=(-20, 0, 5), root=(-.09,), hair=(-16, 0, 0), mantle=(22, 0, 0), train=(14, 0, 0))
ar.make(globals(), (8, smooth, LOW), (14, smooth, LOW), (19, blow, LIFT), (34, smooth, FULL), (43, smooth, FULL), (47, blow, SHUT), (52, smooth, SHUT), (62, smooth, {}))
