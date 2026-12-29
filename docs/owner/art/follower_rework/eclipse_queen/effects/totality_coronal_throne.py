"""Coronal Throne (84 ticks): she opens both arms like a queen before her throne; the steps breathe out (22). The magic is EclipseBMoves."""
from eclipseb_lib import cast
DURATION = 84
pose, turns = cast(84, (8, (60, 0, -42), (70, 20, 0), (-8, 0, 0), None), (18, (74, 10, -46), (72, 62, 0), (6, 0, 0), None, (0, 0), .04), (22, (80, 6, -30), (96, 40, 0), (0, 0, 0), None, (-5, 7)), (32, (66, 6, -44), (64, 56, 0), (4, 0, 0), None), (66, (66, 6, -44), (62, 56, 0), (4, 0, 0), None))
def effect(m, t): pass
