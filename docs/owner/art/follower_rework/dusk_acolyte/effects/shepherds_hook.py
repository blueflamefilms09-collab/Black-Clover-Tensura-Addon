"""Shepherd's Hook: they lift the crook out to their right as the great one grows there, bring it over and down as it falls, and draw it in to the breast as it closes."""
from dusk_pose import REST, crook, keys, lean
DURATION = 44
def arm(t): return keys(t, (0, REST["arm_r"]), (7, (112, 34, -10)), (9, (116, 36, -10)), (14, (74, 6, -46)), (22, (52, 2, -58)), (30, (50, 2, -52)), (43, REST["arm_r"]), (44, REST["arm_r"]))
def shaft(t): return lean(keys(t, (0, (0, 1, 0)), (7, (-.30, 1, -.12)), (9, (-.34, 1, -.16)), (14, (.42, .9, .62)), (22, (.10, 1, .02)), (30, (.06, 1, 0)), (42, (0, 1, 0)), (44, (0, 1, 0))), keys(t, (0, 0.), (9, 14.), (14, -26.), (24, -6.), (40, 0.)))
def pose(t):
    return {"arm_r": arm(t), "arm_l": keys(t, (0, REST["arm_l"]), (8, (66, 40, 14)), (14, (80, 26, 0)), (22, (60, 4, -14)), (30, (58, 4, -8)), (42, REST["arm_l"])), "head": keys(t, (0, (0, 0, 0)), (8, (12, 0, -28)), (14, (-6, 0, 4)), (30, (-4, 0, 0)), (42, (0, 0, 0))),
            "body": keys(t, (0, (0, 0, 0)), (8, (-3, 0, 0)), (14, (7, 0, 0)), (22, (-3, 0, 0)), (40, (0, 0, 0))), "leg_r": keys(t, (0, (0, 0, 0)), (8, (-10, 4, 0)), (14, (-14, 3, 0)), (30, (-10, 3, 0)), (42, (0, 0, 0))), "leg_l": keys(t, (0, (0, 0, 0)), (8, (6, 4, 0)), (14, (18, 2, 0)), (30, (10, 2, 0)), (42, (0, 0, 0)))}
def turns(t): return {"weapon": crook(arm(t), shaft(t)), "veil": keys(t, (0, (0, 0, 0)), (9, (4, 0, 8)), (14, (22, 0, -6)), (24, (4, 0, 0)), (42, (0, 0, 0)))}
def effect(m, t): pass
