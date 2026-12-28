"""Fairy Ring After Rain (control, 64 ticks, the caps puff at 18): they hold out one drop on the seed and let it fall, wait with the head tilted, sway with the toadstools, and shake the last spores off. The magic is OracleMoves.fairyRing"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 64
sway = [(26 + 7 * i, ((0, 0, (-1) ** i * 7))) for i in range(4)]
pose, turns = move(64, arms=((5, (58, 0, 38)), (9, (30, 0, 42)), (16, (24, 0, 44)), (20, (62, 0, 38)), (30, (54, 0, 40)), (46, (50, 0, 40)), (56, (30, 0, 42))), head=((5, (12, 0, 0)), (10, (16, -12, 6)), (17, (6, -10, 6)), (20, (-10, 0, 0)), *[(a, (-2, 0, -2 * c[2] / 1.6)) for a, c in sway], (56, (8, 0, 0))),
    body=((5, (6, 0, 0)), (16, (4, 0, 0)), (20, (-6, 0, 0)), *[(a, (0, 0, c[2] * .8)) for a, c in sway], (56, (3, 0, 0))), turn={"hair": ((17, (0, 0, 0)), (22, (10, 0, 0)), *[(a + 2, (2, 0, -c[2])) for a, c in sway]), "twigs": ((16, (0, 0, 0)), (21, (-14, 0, 0)), (32, (0, 0, 0)))})
def effect(m, t): pass
