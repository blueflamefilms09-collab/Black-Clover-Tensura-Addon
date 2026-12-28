"""NINE-FAN WALTZ: both arms open slowly while the sign draws itself; the two iron fans are let go into the air, the dancer turns once in the middle of the nine, a hand high, a hand low; one clap over the head; the iron fans are caught, held wide, and the dancer bows to the hall. Everything that flies is FandanceMoves.waltz"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dancer import *
DURATION = 78
GATHER = stand((-.62, -.60, .50), ((-.70, .30, .64), (.45, .85, .1)), (.62, -.60, .50), ((.70, .30, .64), (-.45, .85, .1)), head=(-16, 0, 0), lift=-.09, legs=((-22, 5, 0), (20, 5, 0)), tail=(8, 0, 0))
TOSS = stand((-.42, .86, .28), ((-.35, .86, -.36), (0, .4, .9)), (.42, .86, .28), ((.35, .86, -.36), (0, .4, .9)), head=(18, 0, 0), lift=.06, legs=((-4, 3, 0), (6, 3, 0)), tail=(-8, 0, 0))
A = stand((-.30, .95, .10), None, (.92, -.12, .36), None, head=(10, 0, 14), lift=.05, legs=((-4, 2, 0), (32, 10, 0)), tail=(-10, 0, 24), sash=(0, 16, 10))
C = stand((-.92, -.12, .36), None, (.30, .95, .10), None, head=(10, 0, -14), lift=.05, legs=((22, 10, 0), (-6, 2, 0)), tail=(-10, 0, 24), sash=(0, 16, 10))
WIDE = stand((-.90, .30, .10), None, (.90, .30, .10), None, head=(12, 0, 0), legs=((8, 8, 0), (-8, 8, 0)), tail=(-6, 0, 10))
CLAP = stand((.33, .80, .52), None, (-.33, .80, .52), None, head=(10, 0, 0), lift=-.05, legs=((16, 6, 0), (-14, 6, 0)))
CATCH = stand((-.88, .34, .30), ((-.55, .82, .10), (.1, 0, 1)), (.88, .34, .30), ((.55, .82, .10), (-.1, 0, 1)), head=(6, 0, 0), lift=-.03, legs=((12, 8, 0), (-14, 8, 0)))
BOW = stand((-.84, -.30, .46), ((-.80, .36, .48), (.3, .88, -.2)), (.84, -.30, .46), ((.80, .36, .48), (-.3, .88, -.2)), head=(-32, 0, 0), lift=-.17, legs=((-34, 5, 0), (32, 5, 0)), tail=(14, 0, 0))
def turn(t): k = min(1, max(0, (t - 9) / 15)); return 360 * k * k * (3 - 2 * k)
pose, turns = play(((0, None), (5, GATHER), (8, TOSS), (12, A), (18, C), (23.5, WIDE), (25.7, CLAP, slow), (27, CLAP), (30, CATCH, fast), (44, CATCH), (50, BOW), (56, BOW), (70, None), (78, None)), DURATION, turn)
def HIDE(t): return ["weapon", "weapon_l"] if 8 <= t <= 28 else []
def effect(m, t): pass
