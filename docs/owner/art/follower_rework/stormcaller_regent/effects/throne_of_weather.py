"""Throne of Weather: arms out while the cloud lifts them step by step; they sit down, raise the sceptre a hand's width and knock once; they stand up and are let down. The height is that of the steps in StormcallerMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc
DURATION = 80
from sc import smooth, snap
RIDE = dict(arm_r=(52, 26, -30), rod=(6, -90), arm_l=(52, 40, -20), head=(-8, 0, 0), body=(-3, 0, 0), leg_l=(6, 0, -5), leg_r=(-6, 0, 5), hair=(-5, 0, 0), mantle=(-6, 0, 0))
SIT = dict(arm_r=(62, 14, -12), rod=(0, 0), arm_l=(54, 16, -24), head=(-3, 0, 0), body=(-2, 0, 0), leg_l=(84, 0, -9), leg_r=(84, 0, 9), hair=(-3, 0, 0), mantle=(-14, 0, 0), train=(-30, 0, 0))
LIFT = {**SIT, "arm_r": (88, 14, -10), "head": (3, 0, 0), "body": (-5, 0, 0)}; KNOCK = {**SIT, "arm_r": (55, 14, -12), "head": (-8, 0, 0), "body": (3, 0, 0), "hair": (-9, 0, 0)}
rows = ((4, smooth, RIDE), (18, smooth, RIDE), (22, smooth, SIT), (25, smooth, LIFT), (28, snap, KNOCK), (46, smooth, KNOCK), (50, smooth, SIT), (56, smooth, RIDE), (74, smooth, RIDE), (80, smooth, {}))
sc.make(globals(), *rows)
def height(t): return 1.3 * .43 * sum(smooth((t - 1.5 - i * 3) / 5) for i in range(5)) * (1 - smooth((t - 58) / 17))
def state(t): s = sc.at(t, *rows); s["root"] = (height(t) + .16 * smooth((t - 18) / 4) * (1 - smooth((t - 50) / 6)),); return s
