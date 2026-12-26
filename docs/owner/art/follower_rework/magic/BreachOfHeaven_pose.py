"""Breach of Heaven, the body only (the magic is BreachOfHeaven.java): feet apart, the bow goes up over the head, comes down as the string is drawn, one held breath, the shot, the string hand flies back; then the bow points at the
torn sky while the spears fall, and comes down as the tear is sewn shut.   python3 -B tools/followers/film/pose.py heavenpiercer_breach_of_heaven <out> <this file>"""
import bake_fx
DURATION = 46
KEYS = {   # tick: forward, outward, twist
    "arm_r": ((0, 34, 8, 0), (5, 128, 4, 0), (7, 128, 3, 0), (11, 90, 0, 0), (14, 90, 0, 0), (15.5, 101, 0, 0), (18, 92, 2, 0), (21, 96, 3, 0), (25, 132, 8, 0), (33, 128, 8, 0), (41, 40, 9, 0), (46, 34, 8, 0)),
    "arm_l": ((0, -6, 8, 0), (3.5, 100, 0, 58), (5, 120, 0, 60), (7, 122, 0, 60), (11, 92, 0, 72), (14, 92, 0, 74), (15.5, 60, 52, 20), (18, 20, 78, 0), (22, 4, 52, 0), (33, 2, 34, 0), (42, -6, 8, 0), (46, -6, 8, 0)),
    "leg_r": ((0, 0, 0, 0), (5, 20, 3, 0), (13, 22, 3, 0), (15.5, 15, 3, 0), (19, 22, 3, 0), (35, 18, 3, 0), (43, 0, 0, 0), (46, 0, 0, 0)),
    "leg_l": ((0, 0, 0, 0), (5, -18, 5, 0), (13, -22, 5, 0), (15.5, -27, 5, 0), (19, -20, 5, 0), (35, -16, 5, 0), (43, 0, 0, 0), (46, 0, 0, 0)),
    "head": ((0, 0, 0, 0), (5, 20, 0, 0), (7, 18, 0, 0), (11, -2, 0, 0), (14, -3, 0, 0), (16, 5, 0, 0), (24, 20, 0, 0), (33, 18, 0, 0), (42, 0, 0, 0), (46, 0, 0, 0)),
    "root": ((0, 0), (5, -.04), (14, -.06), (15.5, -.02), (19, -.05), (35, -.03), (43, 0), (46, 0)),
}
smooth = lambda x: x * x * (3 - 2 * x)
def at(rows, t):
    for a, b in zip(rows, rows[1:]):
        if t <= b[0]: k = smooth((t - a[0]) / (b[0] - a[0])); return [x + (y - x) * k for x, y in zip(a[1:], b[1:])]
    return list(rows[-1][1:])
def pose(t): return {n: at(r, t) for n, r in KEYS.items()}
def effect(m, t): pass
def roll(t): return bake_fx.BOW_ROLL * at(((0, 0), (5, 1), (33, 1), (42, 0), (46, 0)), t)[0]
bake_fx.FOLLOWER["heavenpiercer_breach_of_heaven"] = lambda e, t: (pose(t), {"weapon": (0, 0, roll(t))})      # instead of bow_shot
