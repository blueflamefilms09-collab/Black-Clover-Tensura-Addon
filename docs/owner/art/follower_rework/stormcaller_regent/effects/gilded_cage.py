"""Gilded Cage: the sceptre is held straight up while the ring comes down, a short knock when it strikes; they stand quite still inside with the cloud in the hand, open the door with a push of the hand, and it is over."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc
DURATION = 54
from sc import smooth, snap
UP = dict(arm_r=(140, 16, 0), rod=(0, 0), arm_l=(52, 4, -40), head=(16, 0, 0), body=(-4, 0, 0), hair=(-5, 0, 0))
KNOCK = dict(arm_r=(56, 8, -36), rod=(0, 0), arm_l=(60, 0, -44), head=(-8, 0, 0), body=(3, 0, 0), hair=(5, 0, 0), leg_l=(8, 0, -3), leg_r=(-8, 0, 3))
REST = {**KNOCK, "head": (-4, 0, 0), "body": (0, 0, 0)}
PUSH = dict(arm_l=(88, -8, -4), arm_r=(48, 6, -42), head=(-4, 0, 0), body=(6, -14, 0), leg_l=(16, 0, -3), leg_r=(-14, 0, 3), mantle=(6, 0, 0))
sc.make(globals(), (5, smooth, UP), (11, smooth, UP), (14, snap, KNOCK), (20, smooth, REST), (34, smooth, {**REST, "head": (-2, -12, 0)}), (38, smooth, REST), (42, smooth, PUSH), (45, smooth, PUSH), (54, smooth, {}))
