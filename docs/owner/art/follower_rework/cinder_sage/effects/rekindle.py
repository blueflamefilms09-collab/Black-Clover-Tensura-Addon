"""Rekindle (heal, 60 ticks, lands 20): bellows stand before his left hand; he takes the handle and squeezes them three times (9, 14.5, 20). Bellows, campfires and kettles are CinderMoves.hearth"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cinder_pose import *
DURATION = 60; UP = (-.12, 1, .12)
ALLIES = [(-2.6, 1.8), (2.9, 1.0), (-1.0, 4.4)]
HIGH = lambda k: dict(arm_l=(122, 6, 4), head=(-2, -8, 0), body=(-6 * k, 0, 0), arm_r=(46, 14, -20), staff=UP); LOW = lambda k: dict(arm_l=(66, 6, 4), head=(8, -8, 0), body=(14 * k, 0, 0), root=(-.05 * k,), leg_l=(12, 2, 0), leg_r=(-8, 2, 0), arm_r=(46, 14, -20), staff=UP)
pose, turns = move(60, (5.5, smooth, HIGH(1)), (9, snap, LOW(1)), (11.5, smooth, HIGH(1)), (14.5, snap, LOW(1)), (17, smooth, HIGH(1.2)), (20, snap, LOW(1.2)), (34, smooth, dict(arm_l=(60, 10, 0), head=(-2, -6, 0), arm_r=(46, 12, -20), staff=UP)))
def effect(m, t): pass
