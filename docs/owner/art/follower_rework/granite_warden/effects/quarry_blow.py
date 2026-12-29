"""Quarry Blow: a stamp brings a slab up out of the ground, two taps find where it wants to break, one blow splits it. Only the body is baked here; the rest is GraniteMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gr
DURATION = 36
FEET = dict(leg_r=(-20, 6, 0), leg_l=(20, 6, 0), root=(-.05,)); READY = dict(arm_r=(88, 4, -14), head_up=52, plumb=1, arm_l=(24, 26, 0), **FEET); TAP = {**READY, "arm_r": (84, 4, -14), "head_up": 10}
def state(t): return gr.at(t, (1.0, gr.smooth, dict(arm_r=(74, 6, -4), head_up=84, leg_l=(52, 5, 0), leg_r=(-6, 4, 0), arm_l=(24, 24, 0), root=(.02,))), (2.0, gr.snap, {**READY, "head_up": 78, "head": (-10, 0, 0)}), (4.6, gr.smooth, READY), (5.8, gr.snap, TAP), (6.7, gr.smooth, READY), (7.8, gr.snap, TAP),
    (10.2, gr.smooth, dict(arm_r=(158, 8, 0), head_up=136, plumb=.25, arm_l=(52, 10, 0), leg_r=(-8, 5, 0), leg_l=(10, 5, 0), head=(6, 0, 0), body=(4, 0, 0), root=(.02,))), (12, gr.snap, {**READY, "arm_r": (80, 4, -14), "head_up": 4, "body": (-6, 0, 0)}), (13.2, gr.smooth, {**READY, "arm_r": (56, 4, -14), "head_up": -20, "body": (-6, 0, 0), "head": (-6, 0, 0)}), (19, gr.smooth, {**READY, "arm_r": (56, 4, -14), "head_up": -18}), (32, gr.smooth, {}))
pose = lambda t: gr.pose(state(t)); turns = lambda t: gr.turns(state(t))
def effect(m, t): pass
