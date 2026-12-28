"""Long Shadow: they lift the crook a hand's breadth and set it down hard before them, stand still in front of the sun and let the free hand rise as the hands of dusk do."""
from dusk_pose import REST, crook, keys, lean, planted
DURATION = 40
SET = planted(2, -34)
def arm(t): return keys(t, (0, REST["arm_r"]), (5, (84, 6, -30)), (6.5, (86, 6, -30)), (9, SET), (28, SET), (39, REST["arm_r"]), (40, REST["arm_r"]))
def pose(t):
    return {"arm_r": arm(t), "arm_l": keys(t, (0, REST["arm_l"]), (6, (34, 10, 0)), (10, (52, 12, 4)), (14, (104, 14, 0)), (19, (96, 10, -8)), (27, (90, 10, -8)), (38, REST["arm_l"])), "head": keys(t, (0, (0, 0, 0)), (6, (8, 0, 0)), (10, (-14, 0, 0)), (26, (-10, 0, 0)), (38, (0, 0, 0))),
            "body": keys(t, (0, (0, 0, 0)), (6, (-3, 0, 0)), (10, (4, 0, 0)), (28, (2, 0, 0)), (38, (0, 0, 0))), "leg_r": keys(t, (0, (0, 0, 0)), (9, (8, 3, 0)), (28, (8, 3, 0)), (38, (0, 0, 0))), "leg_l": keys(t, (0, (0, 0, 0)), (9, (-10, 3, 0)), (28, (-10, 3, 0)), (38, (0, 0, 0)))}
def turns(t): return {"weapon": crook(arm(t), lean()), "veil": keys(t, (0, (0, 0, 0)), (6, (2, 0, 0)), (10, (18, 0, 0)), (16, (10, 0, 4)), (28, (8, 0, -4)), (38, (0, 0, 0)))}
def effect(m, t): pass
