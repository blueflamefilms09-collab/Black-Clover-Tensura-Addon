"""Noon Without Sun (90 ticks): she raises the sceptre, and the noon goes out; she strikes its foot down as the light falls (28). The magic is EclipseBMoves."""
from eclipseb_lib import cast
DURATION = 90
pose, turns = cast(90, (12, (120, 6, -20), (110, 48, 0), (10, 0, 0), None), (22, (160, 10, -10), (128, 58, 0), (16, 0, 0), None, (0, 0), .06), (28, (70, 0, -34), (80, 60, 0), (-6, 0, 0), None, (4, -5), -.04), (60, (74, 0, -34), (84, 60, 0), (0, 0, 0), None))
def effect(m, t): pass
