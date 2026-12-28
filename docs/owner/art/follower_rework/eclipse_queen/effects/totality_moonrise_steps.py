"""Moonrise Steps (58 ticks): she lifts her hand step by step, the stones follow it (16). The magic is EclipseBMoves."""
from eclipseb_lib import cast
DURATION = 58
ALLIES = [(2.6, 2.2), (-3.2, 1.2), (.9, -3.4)]
pose, turns = cast(58, (5, (48, 0, -44), (50, 20, 0), (-8, 0, 0), None), (10, (60, 0, -42), (84, 30, 0), (0, 0, 0), None), (16, (74, 0, -38), (112, 44, 0), (8, 0, 0), None, (0, 0), .05), (36, (72, 0, -38), (108, 48, 0), (8, 0, 10), None, (0, 0), .05))
def effect(m, t): pass
