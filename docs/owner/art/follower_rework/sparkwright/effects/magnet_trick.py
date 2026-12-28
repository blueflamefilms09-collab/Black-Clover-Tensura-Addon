"""Magnet Trick. Both gloves go up as if they held the great magnet on a rope, drag it down over the foes and strain against its pull; then they let go (off!) and duck when it lands. The magnet: SparkwrightMoves.java."""
from math import sin
from stance import *
DURATION = 50
HIDE = lambda t: ("weapon_turn",) if 1 <= t <= 49 else ()      # the ball and its sparks: SparkwrightMoves.held draws them alive, between the hands wherever these are
def effect(m, t): pass
solids = effect
def pose(t):
    reach = span(t, 0, 5, 7, 13); drag = span(t, 7, 14, 33, 35.5); off = span(t, 34, 36, 38, 46); thud = span(t, 39.3, 40.6, 41.5, 48); strain = drag * 1.4 * sin(t * 1.9)
    return stand(up=62 * reach + 30 * drag + 8 * off + strain, gap=6 * reach + 3 * drag, r=(0, 3 * off, 0), l=(0, 3 * off, 0), head=(-20 * reach - 9 * drag + 10 * thud, 0, 6 * off), body=(-7 * reach - 9 * drag + 8 * thud, 0, 0),
                 lr=(-4 * reach + 16 * drag - 8 * thud, 2 * drag, 0), ll=(4 * reach - 18 * drag + 6 * thud, 2 * drag, 0), lift=-.03 * drag + .10 * span(t, 40, 41.5, 42, 44))
def turns(t):
    b = span(t, 12, 18, 33, 36); return {"hair": (-9 * b + 1.5 * b * sin(t * 1.4), 0, 0), "tail": (-10 * b, 0, 0), "apron": (-26 * b - 3 * b * sin(t * .8), 0, 0), "coat": (-2 * b, 0, 0)}
