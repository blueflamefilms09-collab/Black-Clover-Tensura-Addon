"""Nest of a Thousand Years (burst, 84 ticks, lands at 34): the bowl goes up slowly while the twigs come flying, then it is tipped and one ember rolls out of it, high over to the nest. The magic is VestalMoves.nest"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 84
pose, turns = move(84, arms=((10, (66, 0, 5)), (18, (78, 0, 5)), (22, (92, 0, 5)), (32, (70, 0, 5)), (48, (80, 0, 5)), (66, (74, 0, 5))), head=((10, (-6, 0, 0)), (20, (-10, 0, 0)), (27, (-16, 0, 0)), (34, (2, 0, 0)), (46, (-14, 0, 0)), (62, (-10, 0, 0)), (74, (6, 0, 0))), body=((20, (-4, 0, 0)), (27, (5, 0, 0)), (46, (-3, 0, 0)), (66, (-2, 0, 0))),
    leg_l=((22, (0, 0, 0)), (27, (10, 0, 0)), (50, (6, 0, 0))), turn={"weapon": ((15, (0, 0, 0)), (20, (-10, 0, 0)), (23, (26, 0, 0)), (29, (10, 0, 0)), (40, (0, 0, 0))), "hair": ((26, (10, 0, 0)), (40, (4, 0, 0)), (52, (12, 0, 0)), (68, (6, 0, 0))), "ribbon": ((44, (18, 0, 0)), (60, (12, 0, 4)))})
def effect(m, t): pass
