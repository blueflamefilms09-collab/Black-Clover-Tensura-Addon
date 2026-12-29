"""Thousand Cut: he shows the blade, lays it to the mouth of the sheath at his left hip and pushes it home, slowly; click. He does not move while the ruby is cut; when it has burst he draws again. The magic is CrimsonBMoves.thousandCut: HIP and IN here and there must be the same."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cb import *
DURATION = 46
IN = unit((.34, -.34, -.88)); GRIP = V(.20, .98, .30)
SHOW = dict(arm_r=(96, -6, 0), arm_l=(0, 14, 0), head=(0, 4, 0), tip=(.62, .78, .10), edge=(0, -.1, 1))
MOUTH = dict(arm_r=reach(*(GRIP - IN * .95)), arm_l=reach(.34, .92, .22, True), head=(-14, -10, 0), body=(-3, 0, 0), tip=IN, edge=(0, -1, .4))
HOME = dict(arm_r=reach(*GRIP), arm_l=reach(.34, .92, .22, True), head=(-18, -8, 0), body=(-8, 0, 0), leg_l=(16, 3, 0), leg_r=(-14, 4, 0), root=-.03, tip=IN, edge=(0, -1, .4))
pose, turns = act(46, (3, smooth, SHOW), (5.6, smooth, MOUTH), (9.6, line, {**HOME, "arm_r": reach(*(GRIP - IN * .06))}), (10.2, snap, HOME), (23, smooth, {**HOME, "head": (-20, -6, 0)}), (30, smooth, {**HOME, "head": (4, 0, 0)}), (35, smooth, MOUTH), (38, smooth, dict(arm_r=(70, 24, 0), tip=(-.3, .45, .84))), more=lambda t: cloth(t, 11, 24, 16, 5, 1.1, 3))
