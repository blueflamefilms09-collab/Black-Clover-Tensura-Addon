"""Twin Coils. They haul the two towers up out of the ground with both gloves, step by step, hold the arc between them like something on a string, and clap. The towers and arcs: SparkwrightMoves.java."""
from math import sin
from stance import *
DURATION = 54
HIDE = lambda t: ("weapon_turn",) if 1 <= t <= 53 else ()      # the ball and its sparks: SparkwrightMoves.held draws them alive, between the hands wherever these are
def effect(m, t): pass
solids = effect
def pose(t):
    crouch = span(t, 0, 3, 4, 10); haul = span(t, 3, 12, 34, 38); beat = sum(span(t, a, a + 6.5, a + 7.5, a + 9.5) for a in (13.4, 22, 30.6)); wide = span(t, 34, 37.5, 38.5, 40.5); clap = span(t, 38.8, 40.5, 44, 52)
    return stand(up=-17 * crouch + 26 * haul + 14 * beat + 20 * wide + 6 * clap + haul * sin(t * 1.6), gap=-6 * haul - 8 * clap, r=(0, 7 * haul + 5 * beat + 14 * wide, 0), l=(0, 7 * haul + 5 * beat + 14 * wide, 0), head=(10 * crouch - 6 * haul - 4 * beat + 4 * clap, 0, 5 * beat),
                 body=(9 * crouch - 3 * haul - 5 * wide + 7 * clap, 0, 0), lr=(-10 * crouch - 5 * haul, 3 * haul, 0), ll=(8 * crouch + 4 * haul, 3 * haul, 0), lift=-.06 * crouch)
def turns(t):
    b = span(t, 13, 16, 38, 48); return {"hair": (4 * b + 1.5 * b * sin(t * 1.3), 0, 0), "tail": (8 * b, 0, 4 * b), "apron": (8 * span(t, 0, 3, 4, 10), 0, 0), "coat": (6 * b, 0, 0)}
