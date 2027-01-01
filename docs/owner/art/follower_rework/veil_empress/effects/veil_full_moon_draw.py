"""Full Moon Draw (line, 90 ticks, lands at 36): she looks up to the sigil behind her, sets the bow, and draws slower than ever, because it is the moon that hangs on the string; one held breath; the shot at 33 pushes her back and throws veils and hair; she stays in the shot, then lowers the bow and looks round for the new moon. The magic itself is VeilBMoves.moon"""
from vb import *
DURATION = 90
def more(t):
    p = span(t, 33, 34.5, 38, 56); w = span(t, 14, 31, 33, 34) * math.sin(t * 1.3); g = span(t, 2, 14, 30, 34)
    return {"veil": (-24 * p + 5 * g, 0, 3 * w), "hair": (-22 * p + 4 * g, 0, 2 * w), "locks": (-12 * p, 0, 0), "pearls": (-14 * p, 0, 2 * w), "sleeve": (-10 * p, 0, 0), "skirt": (-9 * p, 0, 0), "train": (12 * p, 0, 0), "jewel": (12 * p, 0, 0)}
UPLOOK = ("hand", (70, 40, 0), (-24, 20, 0))
pose, turns = act("veil_full_moon_draw", ((0, R, 0, 0), (7, UPLOOK, 0, 0), (11, UPLOOK, 0, 0), (16, ("aim", 0, 0), 0, 1), (18, ("aim", 0, 0), 0, 1), (30.5, ("aim", 1, 0), 1, 1), (33, ("aim", 1, 0), 1, 1), (34, ("aim", 1, 0, (60, 60, 0)), 0, 0), (38, ("aim", .92, 0, (66, 62, 0)), 0, 0), (52, ("aim", .85, 0, (60, 58, 0)), 0, 0), (62, ("hand", (40, 30, 0), (-16, 26, 0)), 0, 0), (76, ("hand", (30, 16, 0), (-14, 22, 0)), 0, 0), (86, R, 0, 0), (90, R, 0, 0)), (33,), DURATION, more)
def effect(m, t): pass
