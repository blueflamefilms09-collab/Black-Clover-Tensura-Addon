"""A Windmill, No Hill: a finger goes up, wet, to feel where the wind comes from; then the staff draws the circle of the sails in the air, and the whole follower leans back against the pull, hair and toga blown to the front."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 64
FEEL = dict(arm_r=(64, 6, -62), rod=(0, 0), arm_l=(150, 16, 0), head=(-14, 16, 0), body=(-2, 0, 0))
AIM = dict(arm_r=(100, 6, -16), rod=(40, 0), arm_l=(60, 44, 0), head=(-6, 0, 0), body=(4, 0, 0), leg_l=(18, 0, -4), leg_r=(-16, 0, 4), root=(-.03,))
HOLD = dict(arm_r=(94, 12, -18), rod=(34, 0), arm_l=(76, 40, 0), head=(4, 0, 0), body=(-14, 0, 0), leg_l=(34, 0, -5), leg_r=(6, 0, 5), root=(-.09,), hair=(-34, 0, 0), mantle=(-22, 0, 0), train=(-26, 0, 0), front=(-30, 0, 0))
CALM = dict(arm_r=(66, 4, -62), rod=(0, 0), arm_l=(44, 40, 0), head=(-8, 0, 0))
def stir(t, s):
    k = smooth((t - 14) / 4) * smooth((46 - t) / 5); a = t * .55; s = dict(s); s["rod"] = tuple(s["rod"] + k * 13 * __import__("numpy").array((math.cos(a), math.sin(a)))); q = k * math.sin(t * 1.6)
    for n in ("hair", "mantle", "train", "front"): s[n] = (s[n][0] + 6 * q, 4 * q, 0)
    return s
ar.make(globals(), (7, smooth, FEEL), (11, smooth, FEEL), (16, smooth, AIM), (22, blow, HOLD), (44, smooth, HOLD), (52, smooth, CALM), (64, smooth, {}), more=stir)
