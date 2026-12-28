"""Lion of the Mountain: a deep breath, the hammer is set down head first like a chisel and turned three times while the sigil is cut into the ground; then hammer and shield are heaved up and the mountain sits up behind them. Only the body is baked here; the rest is GraniteMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gr
DURATION, ALLIES = 82, ((2.0, 1.4), (-2.0, 1.2), (-1.1, 2.9), (1.2, 3.0))
STAND = dict(leg_r=(-14, 6, 0), leg_l=(16, 6, 0), root=(-.03,)); KNEEL = dict(leg_r=(-30, 6, 0), leg_l=(28, 6, 0), root=(-.10,)); PLANT = dict(arm_r=(48, 6, -16), head_up=-34, plumb=1, arm_l=(52, 20, 0), lean=-4, head=(-16, 0, 0), body=(-4, 0, 0), **KNEEL)
RAISE = dict(arm_r=(142, 14, 0), head_up=100, plumb=.4, arm_l=(94, 26, 0), lean=-14, head=(14, 0, 0), body=(5, 0, 0), **STAND); GUARD = dict(arm_r=(72, 14, 0), head_up=88, plumb=0, arm_l=(66, 4, 0), lean=0, head=(2, 0, 0), **STAND)
def state(t): return gr.at(t, (4, gr.smooth, dict(arm_r=(128, 12, -6), head_up=118, plumb=.35, head=(8, 0, 0), **STAND)), (6.5, gr.snap, PLANT), (9, gr.smooth, {**PLANT, "arm_r": (55, 6, -16), "head_up": -24}), (10.4, gr.snap, PLANT), (13, gr.smooth, {**PLANT, "arm_r": (55, 6, -16), "head_up": -24}), (14.4, gr.snap, PLANT),
    (17.5, gr.smooth, PLANT), (24, gr.smooth, RAISE), (27, gr.smooth, RAISE), (30, gr.snap, GUARD), (62, gr.smooth, GUARD), (70, gr.smooth, dict(arm_r=(66, 10, 0), arm_l=(44, 12, 0), head=(-6, 0, 0))), (82, gr.smooth, {}))
pose = lambda t: gr.pose(state(t)); turns = lambda t: gr.turns(state(t))
def effect(m, t): pass
