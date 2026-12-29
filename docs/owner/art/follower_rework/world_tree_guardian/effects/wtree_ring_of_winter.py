"""Ring of Winter (ultimate control, 84 ticks, lands at 26): he draws the shield's rings to his chest, bows over them as if listening, and opens both arms when the ring stands. The magic is TreeBMoves.winter"""
from treeb_lib import *
DURATION = 84
pose, turns = move(84, arm_l=((10, (56, -4, 34)), (20, (58, -6, 34)), (27, (40, 36, 28)), (58, (36, 32, 28))), arm_r=((10, (66, -8, -30)), (20, (70, -10, -30)), (27, (58, 48, -34)), (58, (52, 44, -32))), head=((10, (18, 8, 0)), (20, (20, 10, 0)), (27, (-6, 0, 0)), (58, (2, 0, 0))), body=((12, (8, 0, 0)), (20, (9, 0, 0)), (27, (-3, 0, 0))), leg_r=((26, (-10, 7, 0)), (62, (-10, 7, 0))), leg_l=((26, (12, 7, 0)), (62, (12, 7, 0))), turn={"beard": ((14, (7, 0, 0)), (27, (-4, 0, 0))), "leaves": ((27, (0, 0, 6)), (36, (0, 0, 2)), (60, (0, 0, 2))), "tree": ((28, (0, 0, 4)), (60, (0, 0, 1)))})
def effect(m, t): pass
