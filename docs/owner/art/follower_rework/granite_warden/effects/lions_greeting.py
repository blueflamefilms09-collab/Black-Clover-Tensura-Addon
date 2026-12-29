"""Lion's Greeting: the shield comes up before the face, a breath is taken behind it, and the lion on it is let go. Only the body is baked here; the rest is GraniteMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gr
DURATION = 50
FEET = dict(leg_r=(-24, 6, 0), leg_l=(24, 6, 0), root=(-.06,)); SHIELD = dict(arm_l=(88, -6, 0), arm_r=(34, 24, 0), head_up=96, **FEET); ROAR = {**SHIELD, "arm_l": (100, -4, 0), "arm_r": (18, 30, 0), "head": (6, 0, 0), "body": (-5, 0, 0), "leg_l": (30, 6, 0), "leg_r": (-30, 6, 0), "root": (-.10,)}
def state(t):
    s = gr.at(t, (4, gr.smooth, SHIELD), (11, gr.smooth, {**SHIELD, "arm_l": (74, -4, 0), "lean": -14, "head": (8, 0, 0), "body": (5, 0, 0), "leg_l": (14, 6, 0), "root": (-.03,)}), (13, gr.smooth, {**SHIELD, "arm_l": (70, -4, 0), "lean": -16, "head": (10, 0, 0), "body": (6, 0, 0), "leg_l": (12, 6, 0), "root": (-.03,)}), (15, gr.snap, ROAR), (31, gr.smooth, ROAR), (44, gr.smooth, {}))
    k = gr.smooth((t - 14.5) / 1) * (1 - gr.smooth((t - 28) / 4)); a = s["arm_l"]; s["arm_l"] = (a[0] + 1.6 * k * __import__("math").sin(t * 2.4), a[1], a[2]); return s
pose = lambda t: gr.pose(state(t)); turns = lambda t: gr.turns(state(t))
def effect(m, t): pass
