"""Thousand Gates: the sword is put away, two sticks of wood are struck together, twice; then they draw and run through the gates, one cut at each; at the end they stand with their back to them. The magic is RoninMoves.thousandGates"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 64
OPEN = dict(HOME, arm_r=reach(-.40, 1.42, .55), arm_l=reach(.40, 1.42, .55, left=True), head=(4, 0, 0)); SHUT = dict(HOME, arm_r=reach(-.08, 1.36, .62), arm_l=reach(.08, 1.36, .62, left=True), head=(8, 0, 0))
def run(t):
    u = min(1, max(0, (t - 15) / 2)) * min(1, max(0, (35 - t) / 2)); s = math.sin((t - 15) * .95); side = math.sin((t - 15) * math.pi / 2.9)          # a cut to each side, from gate to gate
    return dict(arm_r=reach(-.62 + .30 * side * u, 1.28, .62), tip=(-.75 + .95 * side, .10 + .12 * side, .75), edge=(-side or .1, -.2, .5), arm_l=(-34 * s * u - 10, 14, 0), leg_r=(52 * s * u, 3, 0), leg_l=(-52 * s * u, 3, 0), body=(17 * u, 9 * side * u, 0), head=(-8 * u, 0, 0), root=-.07 * u + .05 * abs(math.cos((t - 15) * .95)) * u)
def state(t):
    if 16.5 < t < 34: return {**REST, **run(t)}
    return at(t, (2.5, smooth, HOME), (3.6, smooth, OPEN), (4.6, snap, SHUT), (6.8, smooth, OPEN), (7.8, snap, SHUT), (9, smooth, SHUT), (11, smooth, GRIP), (13, smooth, dict(HOME, arm_r=reach(.10, 1.15, .85), tip=(.8, .1, -.3), leg_l=(24, 4, 0), leg_r=(-24, 4, 0), body=(10, -14, 0), root=-.12)), (16.5, smooth, run(16.5)), (34, smooth, run(34)),
              (38, smooth, dict(arm_r=reach(-.75, .95, .35), tip=(-.72, -.45, .52), edge=(-.5, -.8, 0), head=(6, 0, 0), leg_l=(6, 4, 0), leg_r=(-6, 4, 0))), (54, smooth, dict(arm_r=reach(-.72, .95, .35), tip=(-.72, -.42, .54), edge=(-.5, -.8, 0), head=(10, 0, 0))), (62, smooth, {}))
pose = lambda t: kr.pose(state(t)); turns = lambda t: kr.turns(state(t))
HIDE = (3, 12, ("weapon",)); HILT = (3, 12)
def effect(m, t): pass
