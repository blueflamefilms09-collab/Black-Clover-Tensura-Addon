"""Runaway Millstone: the hammer is swung up and a millstone comes out of the ground on its edge; a good kick, and it runs. Only the body is baked here; the rest is GraniteMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gr
DURATION = 44
CALL = dict(arm_r=(128, 14, 0), head_up=112, plumb=.5, arm_l=(60, 22, 0), leg_r=(-10, 5, 0), leg_l=(12, 5, 0), head=(4, 0, 0), root=(-.02,)); KICK = dict(leg_r=(74, 2, 0), leg_l=(-10, 5, 0), arm_r=(40, 26, 0), head_up=110, arm_l=(46, 30, 0), body=(6, 0, 0), head=(-4, 0, 0), root=(.01,))
def state(t): return gr.at(t, (2, gr.smooth, dict(arm_r=(34, 12, -6), head_up=30, plumb=.6, leg_r=(-16, 5, 0), leg_l=(16, 5, 0), root=(-.05,), head=(-8, 0, 0))), (5.5, gr.smooth, CALL), (7.4, gr.smooth, dict(leg_r=(-46, 3, 0), leg_l=(8, 5, 0), arm_r=(70, 22, 0), head_up=100, arm_l=(56, 28, 0), body=(-6, 0, 0), root=(-.01,))), (9, gr.snap, KICK), (10.4, gr.smooth, KICK), (14, gr.smooth, dict(leg_r=(18, 5, 0), leg_l=(-16, 5, 0), root=(-.03,), arm_r=(58, 12, 0))),
    (28, gr.smooth, dict(leg_r=(12, 5, 0), leg_l=(-10, 5, 0), root=(-.01,))), (40, gr.smooth, {}))
pose = lambda t: gr.pose(state(t)); turns = lambda t: gr.turns(state(t))
def effect(m, t): pass
