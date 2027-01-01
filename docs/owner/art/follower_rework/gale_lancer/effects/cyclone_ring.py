"""Cyclone Ring (nova, 50 ticks, lands 16): the spear turns level over his head, slow, then a blur, and slows again. The whirlwind is GaleMoves.cyclone"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gale_pose import *
DURATION = 50; UP = 147; A, B = 4., 45.
def spin(t):
    """while the arm stands up the shaft turns round the arm, in a plane that climbs towards his back and so clears his head; before and after it slides there from the resting hold"""
    k = smooth(t / A) * (1 - smooth((t - B) / (DURATION - B))); x = max(0., min(1., (t - 1) / 44)); go = 720 * (3 * x * x - 2 * x ** 3) * 2      # four turns
    return (k * (90 - TILT + 8), k * 40 + go, 0)
pose, turns = move(50, (4, smooth, dict(arm_r=(UP, 0, 0), arm_l=(20, 34, 0), head=(6, 0, 0))), (14, smooth, dict(arm_r=(UP, 0, 0), arm_l=(34, 58, 0), head=(4, 0, 0), leg_l=(4, 8, 0), leg_r=(-4, 8, 0), root=(-.03,))), (16, snap, dict(arm_r=(UP, 0, 0), arm_l=(20, 82, 0), head=(10, 0, 0), body=(6, 0, 0), leg_l=(12, 12, 0), leg_r=(-10, 12, 0), root=(-.10,))),
                   (30, smooth, dict(arm_r=(UP, 0, 0), arm_l=(26, 66, 0), head=(4, 0, 0), leg_l=(6, 8, 0), leg_r=(-4, 8, 0), root=(-.04,))), (45, smooth, dict(arm_r=(UP, 0, 0), arm_l=(10, 20, 0), head=(-4, 8, 0))), spin=spin)
def effect(m, t): pass
