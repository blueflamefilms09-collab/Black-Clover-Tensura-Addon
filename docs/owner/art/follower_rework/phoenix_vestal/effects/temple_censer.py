"""Temple Censer (control, 62 ticks, lands at 17): three sticks of incense between the fingers of the left hand, lifted to the brow, then lowered: with it the censer comes down. The magic is VestalMoves.censer"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 62
pose, turns = move(62, arm_r=((8, (52, 0, 5)), (17, (40, 0, 5)), (48, (44, 0, 5))), arm_l=((7, (128, 4, 0)), (10, (130, 4, 0)), (16, (74, 6, 0)), (46, (78, 6, 0)), (55, (56, 2, 4))), head=((7, (12, 0, 0)), (10, (12, 0, 0)), (17, (4, 0, 0)), (48, (2, 0, 0))), body=((8, (-2, 0, 0)), (17, (7, 0, 0)), (46, (3, 0, 0))), turn={"hair": ((17, (-6, 0, 0)), (28, (2, 0, 0))), "sleeve": ((10, (-8, 0, 0)), (17, (12, 0, 0)), (30, (4, 0, 0)))})
def effect(m, t): pass
