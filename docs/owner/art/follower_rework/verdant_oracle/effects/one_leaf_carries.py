"""One Leaf Carries (dash, 38 ticks, the leaf takes them along at 8): the wind lifts the hair, they look over the shoulder, step up on the leaf, ride it sideways with loose knees, are tipped off gently and look after it. The magic is OracleMoves.oneLeaf"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 38
pose, turns = move(38, arms=((4, (30, 0, 44)), (8, (58, 0, 38)), (14, (48, 0, 40)), (20, (56, 0, 40)), (26, (62, 0, 38)), (31, (26, 0, 44))), head=((4, (4, 34, 0)), (8, (-6, 0, 0)), (14, (-4, 0, 6)), (20, (-4, 0, -6)), (26, (-8, 0, 0)), (31, (10, 0, 0))),
    body=((4, (-3, 12, 0)), (8, (12, 0, 0)), (14, (9, 0, 7)), (20, (9, 0, -7)), (25, (-6, 0, 0)), (30, (8, 0, 0))), leg_r=((4, (8, 0, 0)), (7, (30, 3, 0)), (10, (-18, 5, 0)), (24, (-18, 5, 0)), (28, (20, 2, 0)), (33, (0, 0, 0))), leg_l=((5, (-6, 0, 0)), (10, (16, 5, 0)), (24, (16, 5, 0)), (28, (-14, 2, 0)), (33, (0, 0, 0))),
    root=((5, (0.,)), (8, (.42,)), (14, (.36,)), (20, (.44,)), (25, (.46,)), (30, (0.,))), turn={"hair": ((4, (14, 0, 0)), (9, (34, 0, 0)), (15, (28, 0, 6)), (21, (32, 0, -6)), (26, (20, 0, 0)), (31, (-4, 0, 0))), "twigs": ((8, (-16, 0, 0)), (24, (-12, 0, 0)), (30, (6, 0, 0)))})
def effect(m, t): pass
