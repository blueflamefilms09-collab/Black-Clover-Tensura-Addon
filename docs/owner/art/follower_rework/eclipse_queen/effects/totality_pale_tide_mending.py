"""Pale Tide Mending (66 ticks): she pours moonlight from her palm, then opens her arm as the tide runs out (20). The magic is EclipseBMoves."""
from eclipseb_lib import cast
DURATION = 66
ALLIES = [(3.6, 3.4), (-4.0, 2.6), (1.6, -4.4)]
pose, turns = cast(66, (8, (52, 0, -44), (92, 16, 10), (-10, 0, 0), None), (15, (54, 0, -44), (84, 14, 40), (-12, 0, 0), None), (24, (80, 0, -40), (88, 66, 0), (4, 0, 0), None), (50, (78, 0, -40), (92, 64, 0), (4, 0, -6), None))
def effect(m, t): pass
