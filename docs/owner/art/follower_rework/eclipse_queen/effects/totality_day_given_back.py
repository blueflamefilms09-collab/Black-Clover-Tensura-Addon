"""Day Given Back (78 ticks): she knocks at the dark with the sceptre and opens both arms to the light (26). The magic is EclipseBMoves."""
from eclipseb_lib import cast
DURATION = 78
ALLIES = [(4.6, 3.6), (-4.8, 2.6), (1.6, -5.4)]
pose, turns = cast(78, (9, (150, 10, -12), (80, 24, 0), (18, 0, 0), None, (0, 0), .04), (12, (134, 8, -16), (90, 30, 0), (18, 0, 0), None), (15, (150, 10, -12), (100, 40, 0), (20, 0, 0), None, (0, 0), .05), (26, (112, 20, -30), (116, 68, 0), (20, 0, 0), None, (0, 0), .06), (56, (104, 18, -32), (110, 66, 0), (14, 0, 0), None, (0, 0), .04))
def effect(m, t): pass
