"""BEHIND THE FAN: both fans go up before the face until only the eyes look over them; a lift of the brows, and the screen unfolds; the dancer stays behind it, swaying a little; the fans are swept down and it is snapped shut. The screen is FandanceMoves.screen"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dancer import *
DURATION = 46
F = lambda dy=0., roll=0., nod=-3: stand((.33, -.36 + dy, .87), ((-.30 + roll, .95, .06), (.10, 0, 1)), (-.33, -.36 + dy, .87), ((.30 + roll, .95, .06), (-.10, 0, 1)), head=(nod, 0, 60 * roll), lift=-.02, legs=((6, 6, 0), (-6, 6, 0)), tail=(4, 0, 0), sash=(0, 0, 0))
SWEEP = stand((-.74, -.52, .42), ((-.74, .30, .60), (.4, .85, .1)), (.74, -.52, .42), ((.74, .30, .60), (-.4, .85, .1)), head=(4, 0, 0), lift=-.04, legs=((12, 6, 0), (-12, 6, 0)), tail=(-8, 0, 0))
pose, turns = play(((0, None), (4.5, F()), (8, F()), (10.5, F(.05, 0, 3)), (17, F(0, .10)), (24, F(0, -.10)), (31, F()), (36, F()), (38.5, SWEEP, fast), (41, SWEEP), (46, None)), DURATION)
def effect(m, t): pass
