"""TURN ON ONE FOOT: the toe draws a short line on the ground, the dancer rises on it, and one long turn carries them away, one leg stretched out, one arm high; they come down softly out of it. The silk is FandanceMoves.glide"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dancer import *
DURATION = 30
DRAW = stand((-.70, -.40, .58), ((-.72, .40, .56), (.4, .85, -.2)), (.60, .74, .24), ((.35, .92, .10), (-.2, 0, 1)), head=(-16, 0, 14), legs=((36, 14, 0), (-6, 4, 0)), lift=-.05, tail=(8, 0, 0))
TOE = stand((-.94, -.02, .34), ((-.70, .62, .32), (.4, .7, -.5)), (.28, .94, .10), ((.30, .92, -.20), (-.2, .1, 1)), head=(6, 0, 10), legs=((-26, 20, 0), (0, 0, 0)), lift=.09, tail=(-8, 0, 18), sash=(0, 14, 8))
SPIN = stand((-.98, .10, .12), ((-.66, .70, -.24), (.3, .55, .75)), (.22, .97, .02), ((.36, .90, -.24), (-.2, .1, 1)), head=(8, 0, 12), legs=((-46, 16, 0), (2, 0, 0)), lift=.11, tail=(-14, 0, 34), sash=(0, 20, 12))
LAND = stand((-.88, -.26, .36), ((-.76, .46, .44), (.4, .8, -.3)), (.84, .32, -.30), ((.50, .84, -.10), (-.3, .1, 1)), head=(-4, 0, 6), legs=((-22, 8, 0), (22, 6, 0)), lift=-.09, tail=(10, 0, 12), sash=(0, 6, 4))
def turn(t): k = min(1, max(0, (t - 4) / 13)); return 360 * (.35 * k + .65 * k * k * (3 - 2 * k))
pose, turns = play(((0, None), (2.4, DRAW), (4.4, TOE), (7, SPIN), (14, SPIN), (17.5, LAND), (21, LAND), (29, None), (30, None)), DURATION, turn)
def effect(m, t): pass
