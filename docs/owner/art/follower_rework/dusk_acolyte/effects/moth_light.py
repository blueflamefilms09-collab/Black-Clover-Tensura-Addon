"""Moth Light: the crook stays planted, the open left hand lifts the moth and lets it go; they look after it. The big moths are DuskAcolyteMoves.java; the small one on the look is away meanwhile."""
from dusk_pose import REST, crook, keys, lean, planted
DURATION = 48
ALLIES = [(3.0, 2.6), (-3.4, 3.2), (.8, -3.6)]
HIDE = (2, 44, ("moth",))
def arm(t): return keys(t, (0, REST["arm_r"]), (8, planted(3, -38)), (36, planted(3, -38)), (47, REST["arm_r"]), (48, REST["arm_r"]))
def pose(t):
    return {"arm_r": arm(t), "arm_l": keys(t, (0, REST["arm_l"]), (3, (50, 4, 0)), (9, (98, 5, -4)), (13, (106, 8, -4)), (24, (92, 10, -2)), (34, (84, 8, 0)), (46, REST["arm_l"])), "head": keys(t, (0, (0, 0, 0)), (4, (-14, 0, -10)), (12, (16, 0, -6)), (18, (4, 0, -22)), (30, (4, 0, 14)), (46, (0, 0, 0))),
            "body": keys(t, (0, (0, 0, 0)), (12, (-2, 0, 0)), (32, (-1, 0, 0)), (46, (0, 0, 0)))}
def turns(t): return {"weapon": crook(arm(t), lean()), "veil": keys(t, (0, (0, 0, 0)), (12, (7, 0, 0)), (34, (3, 0, 0)), (46, (0, 0, 0)))}
def effect(m, t): pass
