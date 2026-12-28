"""Thornwood Volley (volley, 48 ticks, lands 16 to 28): the shield comes up before him and kicks back with every thorn that leaves its bark. The magic is TreeBMoves.thorns"""
from treeb_lib import *
DURATION = 48
FOES = [(-3.2, 8.0), (-.9, 10.0), (1.6, 9.0), (3.8, 7.4)]
pose, turns = move(48, arm_l=((7, (60, 8, 32)), (11, (58, 8, 32)), (12.5, (50, 10, 32)), (15, (59, 8, 32)), (16.5, (50, 10, 32)), (19, (59, 8, 32)), (20.5, (50, 10, 32)), (23, (59, 8, 32)), (24.5, (50, 10, 32)), (34, (48, 10, 31))), arm_r=((8, (24, 30, -26)), (28, (22, 32, -26))), head=((8, (4, -6, 0)), (28, (3, 8, 0))), body=((8, (5, 0, 0)), (28, (5, 0, 0))), leg_r=((8, (-16, 5, 0)), (32, (-16, 5, 0))), leg_l=((8, (16, 5, 0)), (32, (16, 5, 0))), turn={"leaves": ((12, (0, 0, 4)), (24, (0, 0, -4))), "beard": ((8, (4, 0, 0)), (28, (4, 0, 0)))})
def effect(m, t): pass
