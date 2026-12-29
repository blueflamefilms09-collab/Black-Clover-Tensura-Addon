"""A Black Cat Crosses (dash, 38 ticks, 7): they go down, ears flat; the panther closes round them (they lie along inside it) and leaps three times, slows, stretches, yawns, and is them again. The magic itself is HuntressMoves.panther"""
from night import *
DURATION = 38
HIDE = (4, 34, ("cape", "hair", "locks", "ear", "eclipse", "mantle", "skirt", "sleeve", "charm", "weapon", "arrow"))
def inside(t): return span(t, 2.6, 4.4, 33, 35)
def more(t): low = span(t, 0, 3, 4, 5); return {"ear": (-40 * low, 0, 0), "cape": (12 * low, 0, 0)}
LOW = ("palm", (62, 8, 0), (20, 0, 0), ((40, 6, 0), (-34, 4, 0))); IN = LOW; UP = ("palm", (30, 8, 0), (12, 0, 0), ((34, 6, 0), (-26, 4, 0)))
base, turns = act("huntress_a_black_cat_crosses", ((0, R, 0, 0), (3, LOW, 0, 0), (4.4, IN, 0, 0), (33, IN, 0, 0), (35, UP, 0, 0), (37, R, 0, 0), (38, R, 0, 0)), (), DURATION, more)
def pose(t): return {**base(t), "root": (-2.6 * inside(t),)}                           # sinks into their own shadow, and the panther leaps out of it: it IS them until it yawns
def effect(m, t): pass
