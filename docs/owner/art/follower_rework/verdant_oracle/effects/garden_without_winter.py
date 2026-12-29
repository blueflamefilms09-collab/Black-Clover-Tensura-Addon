"""Garden Without Winter (heal, 116 ticks, the garden is open at 56): they kneel and let the seed sink into the ground, draw the shoulders up in the cold, look up when the arbour closes over them, open the arms to the warmth, and take the seed back. The magic is OracleMoves.garden"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 116; ALLIES = FRIENDS
HIDE = (9, 107, ("weapon",))
pose, turns = move(116, calm=False, arms=((9, (44, 0, 40)), (16, (30, 6, 34)), (30, (52, -4, 56)), (44, (52, -4, 56)), (56, (72, 52, 10)), (86, (66, 46, 10)), (100, (36, 2, 40)), (108, (40, 0, 42))), head=((9, (24, 0, 0)), (30, (18, 0, 0)), (40, (6, 0, 0)), (50, (-24, 0, 0)), (66, (-16, 14, 0)), (80, (-14, -14, 0)), (96, (22, 0, 0)), (107, (14, 0, 0))),
    body=((9, (12, 0, 0)), (30, (15, 0, 0)), (42, (13, 0, 0)), (56, (-4, 0, 0)), (86, (-3, 0, 0)), (98, (12, 0, 0)), (107, (6, 0, 0))), leg_r=((9, KNEEL_R), (102, KNEEL_R)), leg_l=((9, KNEEL_L), (102, KNEEL_L)), root=((9, (-.10,)), (102, (-.10,))),
    turn={"hair": ((9, (5, 0, 0)), (30, (6, 0, 0)), (54, (7, 0, 0)), (70, (4, 0, 0)), (86, (5, 0, 0)), (102, (3, 0, 0))), "twigs": ((30, (0, 0, 0)), (54, (-16, 0, 0)), (72, (-6, 0, 0)), (88, (-10, 0, 0))), "side": ((54, (0, 0, 0)), (62, (8, 0, 0)), (80, (3, 0, 0)))})
def effect(m, t): pass
