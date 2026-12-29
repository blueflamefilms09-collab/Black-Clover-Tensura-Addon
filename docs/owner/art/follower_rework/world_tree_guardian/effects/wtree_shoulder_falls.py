"""Shoulder Falls (heal, 66 ticks, lands at 20): the root hand lifts the rock out of the ground beside him, then opens, palm up, and lets the water go to his friends. The magic is TreeBMoves.falls"""
from treeb_lib import *
DURATION = 66
ALLIES = [(2.8, 3.4), (-1.2, 5.6), (4.4, -.6)]
pose, turns = move(66, arm_r=((4, (16, 34, -30)), (11, (74, 58, -30)), (20, (82, 18, -34)), (46, (78, 16, -34))), arm_l=((11, (12, 22, 28)), (46, (14, 22, 28))), head=((9, (6, -26, 0)), (20, (3, -4, 0)), (46, (6, 4, 0))), body=((10, (3, 0, 2)), (20, (4, 0, 0)), (46, (3, 0, 0))), turn={"tree": ((10, (0, 0, 7)), (18, (0, 0, -4)), (30, (0, 0, 0))), "leaves": ((12, (0, 0, 4)), (24, (0, 0, 0))), "beard": ((20, (5, 0, 0)), (46, (4, 0, 0)))})
def effect(m, t): pass
