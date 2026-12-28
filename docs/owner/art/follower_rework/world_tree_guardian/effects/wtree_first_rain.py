"""First Rain (ultimate heal, 84 ticks, lands at 24): he lifts his open root hand under the great leaf, waits while it fills, tips the hand, and lets the rain fall on his own face. The magic is TreeBMoves.rain"""
from treeb_lib import *
DURATION = 84
ALLIES = [(3.4, 3.0), (-3.6, 3.6), (4.0, -3.0)]
pose, turns = move(84, arm_r=((8, (150, 16, -20)), (17, (158, 12, -20)), (24, (128, 30, -50)), (54, (118, 34, -46))), arm_l=((10, (18, 26, 28)), (26, (28, 34, 26)), (54, (26, 32, 26))), head=((8, (-18, 0, 0)), (17, (-22, 0, 0)), (26, (-16, 0, 4)), (54, (-14, 0, 3))), body=((10, (-5, 0, 0)), (54, (-4, 0, 0))), turn={"leaves": ((10, (0, 0, 4)), (26, (0, 0, -5)), (40, (0, 0, 3)), (56, (0, 0, -2))), "tree": ((27, (0, 0, -5)), (42, (0, 0, 3))), "beard": ((12, (-6, 0, 0)), (54, (-4, 0, 0)))})
def effect(m, t): pass
