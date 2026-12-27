"""Lantern of Dusk: the crook goes up, straight over them, and stays there while the great lantern is built and lit; the free hand opens towards the friends. The lantern itself is DuskAcolyteMoves.java."""
from dusk_pose import REST, crook, keys, lean
DURATION = 76
ALLIES = [(3.4, 2.2), (-3.2, 3.0), (1.2, -4.2)]
def arm(t): return keys(t, (0, REST["arm_r"]), (3, REST["arm_r"]), (15, (150, 4, -14)), (23, (146, 4, -14)), (26, (160, 4, -12)), (58, (156, 4, -14)), (71, REST["arm_r"]), (76, REST["arm_r"]))
def shaft(t): return lean(keys(t, (0, (0, 1, 0)), (4, (0, 1, 0)), (15, (.10, 1, .06)), (23, (.10, 1, .02)), (27, (.12, 1, .10)), (58, (.10, 1, .06)), (71, (0, 1, 0)), (76, (0, 1, 0))))
def pose(t):
    return {"arm_r": arm(t), "arm_l": keys(t, (0, REST["arm_l"]), (6, REST["arm_l"]), (18, (96, 14, 10)), (26, (74, 52, 20)), (56, (70, 48, 20)), (70, REST["arm_l"])),
            "head": keys(t, (0, (0, 0, 0)), (14, (32, 0, 0)), (26, (34, 0, 0)), (40, (10, 0, 8)), (56, (22, 0, 0)), (70, (0, 0, 0))), "body": keys(t, (0, (0, 0, 0)), (18, (-3, 0, 0)), (56, (-3, 0, 0)), (70, (0, 0, 0))),
            "leg_r": keys(t, (0, (0, 0, 0)), (16, (-7, 3, 0)), (58, (-7, 3, 0)), (72, (0, 0, 0))), "leg_l": keys(t, (0, (0, 0, 0)), (16, (6, 3, 0)), (58, (6, 3, 0)), (72, (0, 0, 0)))}
def turns(t): return {"weapon": crook(arm(t), shaft(t)), "veil": keys(t, (0, (0, 0, 0)), (20, (7, 0, 0)), (28, (16, 0, 0)), (54, (6, 0, 0)), (72, (0, 0, 0)))}
def effect(m, t): pass
