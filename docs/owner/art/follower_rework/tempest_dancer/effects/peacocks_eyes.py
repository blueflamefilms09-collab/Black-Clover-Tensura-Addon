"""PEACOCK'S EYES: the arms spread slowly to a wide, proud line while the tail rises behind; the chin goes up; then both fans point the way for the eyes; the fans are lowered with the tail. The tail is FandanceMoves.peacock"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dancer import *
DURATION = 44; FOES = [(-4., 10.5), (0., 12.), (4., 10.), (1.6, 7.5)]
LOW = stand((-.70, -.62, .34), ((-.62, .30, .72), (.4, .9, .1)), (.70, -.62, .34), ((.62, .30, .72), (-.4, .9, .1)), head=(-10, 0, 0), lift=-.05, legs=((-14, 5, 0), (14, 5, 0)))
PROUD = stand((-.97, .20, -.08), ((-.45, .89, .05), (.15, 0, 1)), (.97, .20, -.08), ((.45, .89, .05), (-.15, 0, 1)), head=(12, 0, 0), lift=.02, legs=((2, 3, 0), (-6, 4, 0)), tail=(-8, 0, 0))
POINT = stand((-.46, .16, .88), ((-.42, .72, .55), (.1, -.62, .78)), (.46, .16, .88), ((.42, .72, .55), (-.1, -.62, .78)), head=(-4, 0, 0), lift=-.05, legs=((20, 5, 0), (-18, 5, 0)), tail=(-14, 0, 0))
pose, turns = play(((0, None), (2.5, LOW), (8, PROUD), (9.4, PROUD), (11.4, POINT, fast), (18, POINT), (25, PROUD), (29, PROUD), (36, LOW), (44, None)), DURATION)
def effect(m, t): pass
