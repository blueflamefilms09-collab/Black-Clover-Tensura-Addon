"""Nine Candles: they lead the running flame round with the free hand, the crook planted; at the ninth both arms go up and the flames with them, then the hands sink and they breathe the candles out."""
from dusk_pose import REST, crook, keys, lean, planted
DURATION = 44
def arm(t): return keys(t, (0, REST["arm_r"]), (6, planted(4, -36)), (14, planted(4, -36)), (18, (128, 20, -16)), (22, (124, 20, -16)), (31, planted(2, -42)), (43, REST["arm_r"]), (44, REST["arm_r"]))
def shaft(t): return lean(keys(t, (0, (0, 1, 0)), (14, (0, 1, 0)), (18, (-.10, 1, .10)), (22, (-.10, 1, .06)), (31, (0, 1, 0)), (44, (0, 1, 0))))
def pose(t):
    return {"arm_r": arm(t), "arm_l": keys(t, (0, REST["arm_l"]), (3, (70, 2, -20)), (8, (76, 48, 6)), (12, (40, 76, 0)), (15, (66, 30, 0)), (18, (148, 24, 8)), (22, (142, 26, 8)), (28, (94, 6, -12)), (33, (84, 4, -16)), (43, REST["arm_l"])), "head": keys(t, (0, (0, 0, 0)), (4, (-4, 0, 14)), (9, (-6, 0, -30)), (14, (-4, 0, 26)), (18, (26, 0, 0)), (23, (22, 0, 0)), (30, (-16, 0, 0)), (42, (0, 0, 0))),
            "body": keys(t, (0, (0, 0, 0)), (15, (2, 0, 0)), (18, (-5, 0, 0)), (23, (-4, 0, 0)), (30, (4, 0, 0)), (42, (0, 0, 0)))}
def turns(t): return {"weapon": crook(arm(t), shaft(t)), "veil": keys(t, (0, (0, 0, 0)), (15, (2, 0, 0)), (19, (20, 0, 0)), (30, (3, 0, 0)), (42, (0, 0, 0)))}
def effect(m, t): pass
