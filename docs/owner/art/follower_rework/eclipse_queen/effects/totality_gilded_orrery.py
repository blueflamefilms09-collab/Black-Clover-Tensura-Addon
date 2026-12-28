"""Gilded Orrery (62 ticks): the orrery unfolds from her palm; she spins it with slow turns of her hand and names each foe with the sceptre (20 to 34). The magic is EclipseBMoves."""
from eclipseb_lib import cast
DURATION = 62
FOES = [(-2.4, 9.0), (.4, 11.0), (2.8, 9.4), (-.6, 7.6)]
pose, turns = cast(62, (5, (50, 0, -44), (72, 22, 0), (-8, 0, -6), None), (11, (56, 0, -44), (88, 46, 0), (0, 0, -8), None), (17, (86, 0, -24), (92, 50, 10), (0, 0, 4), 60), (22, (98, 0, -8), (86, 54, -10), (0, 0, 4), 84, (-6, 9)), (34, (100, 0, -2), (90, 50, 10), (0, 0, 0), 88, (-6, 9)), (44, (60, 0, -40), (74, 36, 0), (0, 0, -6), None))
def effect(m, t): pass
