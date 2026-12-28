"""Crownfall (ultimate burst, 84 ticks, lands at 34): the open hand raises a tree, holds it for a breath, and bends slowly over to the side with it. The magic is TreeBMoves.crownfall"""
from treeb_lib import *
DURATION = 84
pose, turns = move(84, arm_r=((4, (40, 20, -30)), (15, (158, 4, -10)), (21, (164, -4, 0)), (34, (52, 58, -60)), (54, (50, 50, -54))), arm_l=((15, (24, 26, 28)), (34, (26, 12, 32)), (54, (22, 14, 31))), head=((14, (-16, 0, 0)), (21, (-20, 4, 0)), (34, (10, -10, 0)), (54, (6, -6, 0))), body=((14, (-6, 0, 0)), (21, (-8, 0, 3)), (34, (10, 0, -5)), (54, (5, 0, -2))), leg_r=((16, (-10, 5, 0)), (34, (10, 8, 0)), (60, (4, 6, 0))), leg_l=((16, (12, 5, 0)), (34, (-8, 6, 0)), (60, (0, 5, 0))), turn={"leaves": ((20, (0, 0, 6)), (34, (0, 0, -10)), (46, (0, 0, 2))), "tree": ((21, (0, 0, 5)), (35, (0, 0, -9)), (48, (0, 0, 2))), "beard": ((20, (-6, 0, 0)), (34, (9, 0, 0)))})
def effect(m, t): pass
