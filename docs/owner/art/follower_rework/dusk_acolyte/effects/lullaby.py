"""Lamplighter's Lullaby: the crook leads the music like a slow baton while the free hand beats soft time, then the palm sinks as if it laid a blanket over a child, and the head bows."""
import math
from dusk_pose import REST, crook, keys, lean
DURATION = 56
def on(t): return keys(t, (0, 0.), (6, 1.), (22, 1.), (32, 0.))
def arm(t): a = keys(t, (0, REST["arm_r"]), (7, (92, 10, -22)), (15, (100, 4, -26)), (24, (88, 6, -30)), (38, (62, 2, -40)), (54, REST["arm_r"]), (56, REST["arm_r"])); k = on(t); return a[0] + 5 * k * math.sin(t * .45), a[1] + 9 * k * math.cos(t * .45), a[2]
def shaft(t): k = on(t); return lean((.10 * k * math.sin(t * .45 + .6), 1, .16 * k + .07 * k * math.cos(t * .45)))
def pose(t):
    k = on(t); l = keys(t, (0, REST["arm_l"]), (8, (84, 24, 4)), (22, (92, 20, 0)), (28, (104, 10, -4)), (40, (46, 12, -6)), (45, (44, 12, -6)), (55, REST["arm_l"]))
    return {"arm_r": arm(t), "arm_l": (l[0] + 9 * k * math.sin(t * .45 + 2), l[1] + 6 * k * math.cos(t * .45 + 2), l[2]), "head": keys(t, (0, (0, 0, 0)), (8, (6, 6, -6)), (15, (8, -6, 6)), (22, (8, 6, -4)), (38, (-16, 4, 0)), (46, (-15, 4, 0)), (55, (0, 0, 0))), "body": (1.5 * k * math.sin(t * .3), 0, 0)}
def turns(t): return {"weapon": crook(arm(t), shaft(t)), "veil": (4 * on(t) * (1 + math.sin(t * .3)), 0, 3 * on(t) * math.sin(t * .22))}
def effect(m, t): pass
