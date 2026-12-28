"""The Old Road: a step onto the first stone, then behind the shield down the road that lays itself. Only the body is baked here; the rest is GraniteMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gr
DURATION = 32
DASH = True; FRONT = dict(arm_l=(86, -4, 0), lean=6, arm_r=(26, 20, 0), head_up=118, head=(-4, 0, 0), body=(-9, 0, 0))
def state(t):
    s = gr.at(t, (2.2, gr.smooth, dict(arm_l=(70, 4, 0), leg_l=(40, 4, 0), leg_r=(-6, 4, 0), arm_r=(48, 14, 0), root=(.01,))), (3.4, gr.snap, {**FRONT, "leg_l": (18, 4, 0), "leg_r": (-18, 4, 0), "root": (-.03,)}), (7, gr.smooth, {**FRONT, "leg_l": (30, 4, 0), "leg_r": (-34, 4, 0), "root": (-.08,)}), (16.5, gr.smooth, FRONT), (18.5, gr.snap, {**FRONT, "arm_l": (94, -4, 0), "leg_l": (30, 5, 0), "leg_r": (-28, 5, 0), "root": (-.09,), "body": (-4, 0, 0)}), (22, gr.smooth, {**FRONT, "leg_l": (24, 5, 0), "leg_r": (-22, 5, 0), "root": (-.06,), "body": (0, 0, 0)}), (31, gr.smooth, {}))
    import math; k = gr.smooth((t - 6.5) / 1.5) * (1 - gr.smooth((t - 15.5) / 1.5)); w = 46 * k * math.sin((t - 6.5) * .95 + .9); s["leg_r"] = (s["leg_r"][0] * (1 - k) - w, 3, 0); s["leg_l"] = (s["leg_l"][0] * (1 - k) + w, 3, 0); s["root"] = (s["root"][0] * (1 - k) - .05 * k + .06 * k * abs(math.cos((t - 6.5) * .95 + .9)),); return s
pose = lambda t: gr.pose(state(t)); turns = lambda t: gr.turns(state(t))
def effect(m, t): pass
