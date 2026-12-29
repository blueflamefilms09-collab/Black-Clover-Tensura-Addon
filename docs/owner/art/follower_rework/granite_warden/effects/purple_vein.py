"""Purple Vein: down on one knee, the ear to the ground, one light tap; then they listen how it runs. Only the body is baked here; the rest is GraniteMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gr
DURATION = 44
DOWN = dict(leg_r=(-46, 6, 0), leg_l=(44, 6, 0), root=(-.21,), body=(-9, 0, 0), head=(-24, 14, 16), arm_l=(40, 34, 0), lean=0)
def state(t): return gr.at(t, (3.4, gr.smooth, dict(arm_r=(62, 6, -16), head_up=10, plumb=1, **DOWN)), (4.4, gr.smooth, dict(arm_r=(66, 6, -16), head_up=16, plumb=1, **DOWN)), (6, gr.snap, dict(arm_r=(51, 6, -16), head_up=-23, plumb=1, **DOWN)), (9, gr.smooth, dict(arm_r=(56, 6, -16), head_up=-8, plumb=1, **DOWN)), (12, gr.smooth, dict(arm_r=(56, 6, -16), head_up=-8, plumb=1, **{**DOWN, "head": (-10, 0, 0)})), (13, gr.snap, dict(arm_r=(50, 6, -16), head_up=-20, plumb=1, **{**DOWN, "head": (4, 0, 0)})),
    (24, gr.smooth, dict(arm_r=(52, 6, -16), head_up=-16, plumb=1, **{**DOWN, "head": (6, 0, 0)})), (38, gr.smooth, {}))
pose = lambda t: gr.pose(state(t)); turns = lambda t: gr.turns(state(t))
def effect(m, t): pass
