"""Keystone Drop: hammer and shield call up both sides of an arch and bring them together; the hammer falls, and the keystone with it. Only the body is baked here; the rest is GraniteMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gr
DURATION = 54
FEET = dict(leg_r=(-14, 6, 0), leg_l=(16, 6, 0), root=(-.03,)); WIDE = dict(arm_r=(82, 46, 0), head_up=92, arm_l=(76, 50, 0), head=(6, 0, 0), **FEET); SHUT = dict(arm_r=(98, 4, -10), head_up=98, plumb=.7, arm_l=(92, 2, 0), head=(8, 0, 0), **FEET)
def state(t): return gr.at(t, (3, gr.smooth, dict(arm_r=(36, 40, 0), head_up=70, arm_l=(30, 44, 0), head=(-4, 0, 0), **FEET)), (9, gr.smooth, WIDE), (13, gr.smooth, SHUT), (17.6, gr.smooth, {**SHUT, "arm_r": (160, 8, 0), "head_up": 134, "plumb": .25, "head": (12, 0, 0), "body": (4, 0, 0)}), (20, gr.snap, dict(arm_r=(46, 6, -16), head_up=-30, plumb=1, arm_l=(54, 20, 0), head=(-8, 0, 0), body=(-5, 0, 0), leg_r=(-26, 6, 0), leg_l=(26, 6, 0), root=(-.08,))),
    (29, gr.smooth, dict(arm_r=(46, 6, -16), head_up=-28, plumb=1, arm_l=(50, 20, 0), leg_r=(-24, 6, 0), leg_l=(24, 6, 0), root=(-.07,))), (44, gr.smooth, {}))
pose = lambda t: gr.pose(state(t)); turns = lambda t: gr.turns(state(t))
def effect(m, t): pass
