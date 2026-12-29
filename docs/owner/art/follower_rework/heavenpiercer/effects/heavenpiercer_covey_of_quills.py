"""Covey of Quills (volley, 44 ticks, lands 16 to 26): four folded birds lie on the string like one thick arrow; the shot sends them up whirring. The magic is PiercerAMoves.covey"""
from piercera import *
DURATION = 44
FOES = [(-3.4, 8.0), (-1.1, 10.4), (1.7, 9.0), (4.0, 7.2)]
pose, turns = act("heavenpiercer_covey_of_quills", ((0, R, 0, 0), (4, ("aim", 0, 15), 0, 0), (9, ("aim", 1, 15), 1, 0), (10, ("aim", 1, 15), 1, 0), (11, ("aim", 1, 15, (60, 60, 0)), 0, 0), (17, ("aim", .9, 10, FREE), 0, 0), (28, ("aim", .6, 0, FREE), 0, 0), (40, R, 0, 0), (44, R, 0, 0)), (10,), DURATION)
def effect(m, t): pass
