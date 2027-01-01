"""Diamond Ring (70 ticks): she holds up her hand as if to look at a ring on it, then lets it sink: the light falls (30). The magic is EclipseBMoves."""
from eclipseb_lib import cast
DURATION = 70
pose, turns = cast(70, (10, (54, 0, -44), (124, 24, 0), (12, 0, -4), None), (24, (58, 0, -44), (138, 20, 0), (16, 0, -4), None, (0, 0), .05), (30, (94, 0, -20), (70, 30, 0), (0, 0, 0), 56, (-8, 12)), (46, (90, 0, -24), (64, 34, 0), (0, 0, 0), 50, (-6, 9)))
def effect(m, t): pass
