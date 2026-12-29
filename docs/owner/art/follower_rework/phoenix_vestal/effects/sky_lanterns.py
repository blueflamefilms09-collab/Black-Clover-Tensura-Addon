"""Sky Lanterns (buff, 56 ticks, lands at 16): they bend over the coals and blow, a flame jumps onto a wick; then the bowl is lifted after the lanterns and they look up. The magic is VestalMoves.lanterns"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 56
ALLIES = [(3.4, 3.2), (-3.6, 2.8), (2.8, -3.6)]
pose, turns = move(56, arms=((3, (66, 0, 5)), (7, (66, 0, 5)), (12, (52, 0, 5)), (18, (82, 0, 5)), (36, (86, 0, 5)), (47, (62, 0, 5))), head=((3, (10, 0, 0)), (7, (18, 0, 0)), (11, (6, 0, 0)), (19, (-20, 0, 0)), (38, (-28, 0, 0)), (48, (-6, 0, 0))), body=((4, (-3, 0, 0)), (7, (9, 0, 0)), (12, (2, 0, 0)), (19, (-4, 0, 0)), (40, (-5, 0, 0))), turn={"hair": ((7, (-6, 0, 0)), (20, (8, 0, 0)), (40, (10, 0, 0)))})
def effect(m, t): pass
