"""Fireside Stand: they plant the hearth, lift the hammer like a lamp while the house is drawn round them, and light the fire with one blow. Only the body is baked here; the fireplace, the house of light and the flames are HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION, ALLIES = 70, ((2.4, 1.8), (-2.6, 1.2), (-1.5, 3.0), (2.0, -1.0))
KNEEL = dict(leg_r=(-26, 5, 0), leg_l=(24, 5, 0), root=(-.075,)); PLANT = dict(arm_l=(38, 0, 14), lean=-10, **KNEEL)
def state(t): return hg.at(t, (4, hg.smooth, dict(arm_l=(82, 0, 0), lean=-8, arm_r=(96, 0, 6), head_up=128)), (8, hg.snap, dict(arm_r=(100, 0, 6), head_up=112, **PLANT)), (17, hg.smooth, dict(arm_r=(150, 8, 0), head_up=100, head=(14, 0, 0), **PLANT)), (19, hg.smooth, dict(arm_r=(154, 8, 0), head_up=112, head=(14, 0, 0), **PLANT)),
    (22, hg.snap, dict(arm_r=(52, 12, -10), head_up=-34, head=(-10, 0, 0), **PLANT)), (56, hg.smooth, dict(arm_r=(50, 12, -10), head_up=-33, **PLANT)), (63, hg.smooth, dict(arm_r=(80, 4, 4), head_up=90)), (70, hg.smooth, {}))
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
