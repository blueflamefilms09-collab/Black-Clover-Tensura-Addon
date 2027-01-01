"""Something Hungry Grows Here (pull, 84 ticks, the jaws clap shut at 44): they hold the seed out over the ground as one offers a treat, lean forward to look, start back at the clap, tilt the head while it chews, nod when it is done. The magic is OracleMoves.hungry"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 84
pose, turns = move(84, arms=((7, (52, 0, 38)), (14, (26, 0, 42)), (30, (48, 0, 40)), (41, (56, 0, 38)), (45, (20, 0, 46)), (52, (30, 0, 42)), (64, (40, 0, 42)), (70, (30, 0, 42))), head=((7, (12, 0, 0)), (20, (6, 0, 0)), (30, (-8, 0, 0)), (41, (4, 0, 0)), (45, (-14, 0, 0)), (54, (0, 14, 0)), (62, (0, 16, 0)), (68, (-6, -6, 0)), (74, (10, 0, 0))),
    body=((7, (8, 0, 0)), (18, (2, 0, 0)), (41, (9, 0, 0)), (45, (-9, 0, 0)), (54, (-2, 0, 0))), leg_r=((40, (0, 0, 0)), (45, (-16, 2, 0)), (60, (-10, 2, 0))), leg_l=((40, (0, 0, 0)), (45, (12, 2, 0)), (60, (6, 2, 0))), turn={"hair": ((41, (0, 0, 0)), (47, (16, 0, 0)), (56, (-3, 0, 0))), "twigs": ((41, (0, 0, 0)), (48, (-18, 0, 0)), (58, (4, 0, 0)))})
def effect(m, t): pass
