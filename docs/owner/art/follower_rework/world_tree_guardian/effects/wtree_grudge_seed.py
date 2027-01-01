"""Grudge Seed (control, 58 ticks, lands at 22): he drops something dark from his fist, presses it into the ground from afar, and turns the hand open like a key. The magic is TreeBMoves.seed"""
from treeb_lib import *
DURATION = 58
pose, turns = move(58, arm_r=((4, (92, 10, -10)), (8, (58, 8, 10)), (13, (44, 8, 40)), (20, (52, 6, 30)), (24, (98, 14, -40)), (42, (88, 14, -36))), arm_l=((10, (22, 20, 30)), (42, (20, 20, 30))), head=((10, (14, 0, 0)), (20, (16, 0, 0)), (25, (-4, 0, 0)), (42, (2, 0, 0))), body=((12, (9, 0, 0)), (20, (10, 0, 0)), (25, (-2, 0, 0))), leg_r=((12, (10, 5, 0)), (40, (8, 5, 0))), leg_l=((12, (-6, 5, 0)), (40, (-4, 5, 0))), turn={"beard": ((13, (8, 0, 0)), (25, (-5, 0, 0))), "leaves": ((25, (0, 0, 6)), (36, (0, 0, -2)))})
def effect(m, t): pass
