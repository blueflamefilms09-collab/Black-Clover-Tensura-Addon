"""First Strike: the sceptre is pointed at the place, the hair stands up while the thread feels its way down; at the touch the sceptre is flicked down and the arm springs back."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc
DURATION = 42
from sc import smooth, snap, fast
AIM = dict(arm_r=(96, 6, -8), rod=(62, 0), arm_l=(60, 18, -36), head=(4, 0, 0), body=(-3, 14, 0), leg_l=(-14, 0, -3), leg_r=(14, 0, 3), hair=(-6, 0, 0), mantle=(4, 0, 0))
FEEL = {**AIM, "arm_r": (108, 4, -8), "rod": (52, 6), "hair": (-15, 0, 0), "head": (10, 0, 0), "body": (-6, 18, 0)}
HIT = dict(arm_r=(74, 10, -10), rod=(82, 0), arm_l=(34, 34, -30), head=(-8, 0, 0), body=(8, -12, 0), leg_l=(22, 0, -4), leg_r=(-22, 0, 4), hair=(8, 0, 0), mantle=(16, 0, 0), root=(-.05,))
sc.make(globals(), (5, smooth, AIM), (13, smooth, FEEL), (15, fast, HIT), (20, smooth, HIT), (29, smooth, dict(arm_r=(60, 0, -36), rod=(18, 0), head=(-4, 0, 0))), (42, smooth, {}))
