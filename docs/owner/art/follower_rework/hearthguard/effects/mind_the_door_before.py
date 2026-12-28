"""Mind the Door: shoulder behind the shield, running steps, hammer low at the side; a jolt where the door slams. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 30
import math
def state(t):
    s = hg.at(t, (4, hg.smooth, dict(arm_l=(78, 0, 20), yaw=0, lean=6, arm_r=(24, 10, 0), head_up=196, head=(-8, 0, 0))), (18, hg.smooth, dict(arm_l=(80, 0, 20), yaw=0, lean=6, arm_r=(30, 10, 0), head_up=196, head=(-8, 0, 0))), (20, hg.snap, dict(arm_l=(96, 0, 14), yaw=0, lean=10, arm_r=(20, 14, 0), head_up=200)), (29, hg.smooth, {}))
    k = hg.smooth((t - 2) / 3) * (1 - hg.smooth((t - 17) / 3)); w = 40 * k * math.sin(t * .95); s["leg_r"] = (s["leg_r"][0] * (1 - k) + w, 3, 0); s["leg_l"] = (s["leg_l"][0] * (1 - k) - w, 3, 0); s["root"] = (-.04 * k + .05 * k * abs(math.cos(t * .95)),); return s
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
