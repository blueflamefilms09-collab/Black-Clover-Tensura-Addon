"""Mirror Lake (control, 74 ticks, lands at 20): she steps on the ground with the tip of the toe and it answers; both hands turn over and lift the pavilion out of its picture; then she stands on the water with open arms. The magic itself is VeilAMoves.lake"""
from va import *
DURATION = 74
def more(t): p = span(t, 18, 21, 26, 40); w = span(t, 20, 30, 56, 68); s = math.sin(t * .22); return {"sleeve": (0, 0, 14 * p + 5 * w * s), "veil": (-22 * p - 6 * w * (1 + s), 0, 0), "hair": (-12 * p - 3 * w * (1 + s), 0, 0), "skirt": (-7 * p, 0, 0), "train": (-9 * p, 0, 0)}
L_ = lambda a: ((a, 2, 0), (-5, 2, 0)); O_ = lambda l, h, legs, r: ("hand", l, h, legs, 0., r)
pose, turns = act("veil_mirror_lake", ((0, R, 0, 0), (3, O_((18, 40, 0), (16, 0, 0), L_(42), (16, 40, 0)), 0, 0), (5, O_((16, 34, 0), (18, 0, 0), L_(24), (14, 34, 0)), 0, 0), (10, O_((20, 30, 0), (12, 0, 0), L_(22), (18, 30, 0)), 0, 0), (13, O_((44, 26, 0), (8, 0, 0), L_(14), (40, 26, 0)), 0, 0), (19, O_((128, 34, 0), (-14, 0, 0), L_(8), (70, 34, 0)), 0, 0), (28, O_((96, 58, 0), (-6, 0, 0), L_(5), (60, 50, 0)), 0, 0), (52, O_((70, 52, 0), (0, 0, 0), L_(4), (48, 46, 0)), 0, 0), (64, R, 0, 0), (74, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
