"""Blade Crown (volley, 46 ticks, lands from 16 to 26): the left hand takes the crown off, turns it upside down and shakes it like a dice cup; the four blades line up on the flat hand, and the hand sends them off one after the other. Then the crown goes back on. The magic is CrimsonAMoves.crown."""
from ca import *
DURATION = 46
FOES = [(-2.4, 0, 9.5), (1.8, 0, 11), (3.8, 0, 8), (-.4, 0, 6.5)]
LOW = dict(arm_r=(-8, 14, 0), tip=(-.10, -.62, .55), edge=(0, -.7, -.7))
CUP = lambda x, y, z: dict(LOW, reach=1., at=(x, y, z))
def throw(t): return [(t - 1.4, smooth, dict(CUP(.50, 1.62, .24), body=(-4, 12, 0), head=(-4, -6, 0))), (t, snap, dict(CUP(.34, 1.40, .62), body=(8, -10, 0), head=(0, 4, 0), leg_l=(16, 2, 0), leg_r=(-12, 2, 0)))]
pose, turns = act(DURATION, (2.6, smooth, dict(CUP(.10, 1.95, .16), head=(12, 0, 0), body=(0, 6, 0))), (5, smooth, dict(CUP(.50, 1.80, .36), head=(-10, -10, 0), body=(-4, 8, 0))), (5.8, line, dict(CUP(.50, 1.62, .40), head=(-8, -10, 0))), (6.6, line, dict(CUP(.52, 1.88, .30), head=(-10, -10, 0), body=(-4, 8, 0))), (7.4, line, dict(CUP(.50, 1.60, .40), head=(-8, -10, 0))), (8.2, line, dict(CUP(.52, 1.88, .30), head=(-10, -10, 0), body=(-5, 8, 0))), (9, snap, dict(CUP(.48, 1.56, .44), head=(-4, -8, 0), body=(4, 4, 0))),
                  *throw(11), *throw(14.3), *throw(17.6), *throw(20.9), (27, line, dict(CUP(.34, 1.40, .62), body=(6, -8, 0), leg_l=(14, 2, 0), leg_r=(-10, 2, 0))), (32, smooth, dict(CUP(.10, 1.95, .16), head=(8, 0, 0))), (36, line, dict(CUP(.10, 1.95, .16), head=(0, 0, 0))), (44, smooth, {}), more=lambda t: cloth(t, 9, 26, -14, 5, .8, 3))
def effect(m, t): pass
if __name__ == "__main__": pose.say(2.6, 5, 7.4, 9, 11, 27)
