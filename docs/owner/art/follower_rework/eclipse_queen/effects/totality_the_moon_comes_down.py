"""The Moon Comes Down (74 ticks): she lifts the little moon off her palm, holds the great one up, and brings her arm down with it (34). The magic is EclipseBMoves."""
from eclipseb_lib import cast
DURATION = 74
HIDE = (2, 72, ("moon",))          # the little moon on her palm is the one that grows
pose, turns = cast(74, (5, (48, 0, -44), (76, 16, 0), (-8, 0, 0), None), (14, (54, 0, -44), (130, 14, 0), (12, 0, 0), None), (25, (70, 0, -40), (152, 16, 0), (18, 0, 0), None, (0, 0), .06), (34, (60, 0, -42), (62, 10, 0), (-8, 0, 0), None, (-10, 14), -.05), (48, (56, 0, -42), (58, 14, 0), (-4, 0, 0), None, (-8, 11), -.03))
def effect(m, t): pass
