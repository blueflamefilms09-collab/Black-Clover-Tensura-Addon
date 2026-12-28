"""Updraft Vault (dash, 36 ticks, lands at 8): they crouch, the pinions push down, they fly up and ahead with both arms spread and come down in a deep knee. The magic is PiercerAMoves.vault"""
from piercera import *
DURATION = 36
up = lambda t: 1.55 * np.sin(np.pi * min(1, max(0, (t - 6) / 11))) ** .8 if 6 < t < 17 else 0.
CROUCH = ("hand", (30, 34, 0), (14, 0, 0), ((38, 6, 0), (-22, 6, 0)), (14, 8, 0))
pose, turns = act("heavenpiercer_updraft_vault", ((0, R, 0, 0), (5, CROUCH, 0, 0), (6, CROUCH, 0, 0), (9, ("leap",), 0, 0), (14, ("leap",), 0, 0), (17, CROUCH, 0, 0), (21, CROUCH, 0, 0), (30, R, 0, 0), (36, R, 0, 0)), (), DURATION, up, lambda t: {"sway_wing_r": (0, 0, 24 * span(t, 6, 9, 14, 18)), "sway_wing_l": (0, 0, -24 * span(t, 6, 9, 14, 18)), "sway_coat": (26 * span(t, 6, 9, 14, 19), 0, 0)})
def effect(m, t): pass
