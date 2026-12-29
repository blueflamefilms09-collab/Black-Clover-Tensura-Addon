"""Stole of Mercy: both hands open wide as the bands run out, then come together on the crook before the breast; they stand inside with the head bowed, and open again to let the cloth go."""
from dusk_pose import REST, crook, keys, lean
DURATION = 48
def arm(t): return keys(t, (0, REST["arm_r"]), (6, (58, 34, -10)), (12, (58, 2, -56)), (33, (56, 2, -56)), (38, (60, 24, -20)), (47, REST["arm_r"]), (48, REST["arm_r"]))
def pose(t):
    return {"arm_r": arm(t), "arm_l": keys(t, (0, REST["arm_l"]), (6, (64, 44, 10)), (12, (62, -4, -42)), (33, (60, -4, -42)), (38, (92, 34, 0)), (47, REST["arm_l"])), "head": keys(t, (0, (0, 0, 0)), (6, (8, 0, 0)), (13, (-17, 0, 0)), (32, (-15, 0, 0)), (38, (14, 0, 0)), (47, (0, 0, 0))),
            "body": keys(t, (0, (0, 0, 0)), (6, (-4, 0, 0)), (13, (2, 0, 0)), (32, (2, 0, 0)), (38, (-3, 0, 0)), (47, (0, 0, 0)))}
def turns(t): return {"weapon": crook(arm(t), lean()), "veil": keys(t, (0, (0, 0, 0)), (6, (14, 0, 0)), (13, (1, 0, 0)), (33, (1, 0, 0)), (39, (18, 0, 0)), (47, (0, 0, 0))), "moth": keys(t, (0, (0, 0, 0)), (48, (0, 0, 0)))}
def effect(m, t): pass
