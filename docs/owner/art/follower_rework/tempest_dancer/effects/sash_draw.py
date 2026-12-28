"""SASH DRAW: the hips sway and both sashes wake and rise; the arms throw them out, cross, and haul them in, hand over hand, leaning back; then the hands open and the knot slips. The silk is FandanceMoves.sashes"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dancer import *
DURATION = 42
CHARM = stand((-.60, -.10, .78), ((-.62, .70, .35), (.3, -.1, .95)), (.60, .30, .74), ((.62, .70, .35), (-.3, -.1, .95)), head=(6, 0, 8), turn=-10, legs=((-6, 5, 0), (14, 6, 0)), lift=-.02, tail=(4, 0, 10))
CHARM2 = stand((-.60, .30, .74), ((-.62, .70, .35), (.3, -.1, .95)), (.60, -.10, .78), ((.62, .70, .35), (-.3, -.1, .95)), head=(6, 0, -8), turn=10, legs=((12, 6, 0), (-6, 5, 0)), lift=-.02, tail=(4, 0, -10))
THROW = stand((-.50, .22, .90), ((-.80, .35, .48), (.1, .8, -.6)), (.50, .22, .90), ((.80, .35, .48), (-.1, .8, -.6)), head=(-4, 0, 0), legs=((30, 5, 0), (-26, 5, 0)), lift=-.07, tail=(-14, 0, 0))
CROSS = stand((.20, .06, .98), ((-.52, .80, .30), (.5, .1, .85)), (-.20, -.14, .98), ((.52, .80, .30), (-.5, .1, .85)), head=(-2, 0, 0), legs=((24, 5, 0), (-22, 5, 0)), lift=-.05)
HAUL = stand((-.80, -.05, -.05), ((-.40, .82, .40), (.4, 0, .9)), (.80, -.05, -.05), ((.40, .82, .40), (-.4, 0, .9)), head=(8, 0, 0), legs=((34, 5, 0), (-30, 5, 0)), lift=-.13, tail=(14, 0, 0))
OPEN = stand((-.76, .10, .52), ((-.60, .76, .20), (.3, 0, .95)), (.76, .10, .52), ((.60, .76, .20), (-.3, 0, .95)), head=(2, 0, 0), legs=((10, 5, 0), (-10, 5, 0)), lift=-.03)
pose, turns = play(((0, None), (3.5, CHARM), (7, CHARM2), (9.6, THROW, fast), (12.6, CROSS), (15, CROSS), (22, HAUL), (26, HAUL), (30, OPEN), (33, OPEN), (41, None), (42, None)), DURATION)
def HIDE(t): return ["sash"] if 1 <= t <= 40 else []
def effect(m, t): pass
