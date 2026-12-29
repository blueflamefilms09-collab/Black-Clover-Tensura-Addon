"""Serpent Made of Weather: they call it over the shoulder with the open hand, knees soft; as it comes gliding past the left ear the hand strokes along its cheek, then staff and arm send it down the line. They look after it like after a big dog."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 86
CALL = dict(arm_r=(60, 8, -40), rod=(0, 0), arm_l=(150, 40, 0), head=(-8, 26, 0), body=(-3, 6, 0), leg_l=(8, 0, -4), leg_r=(-8, 0, 4))
WAIT = {**CALL, "arm_l": (138, 62, 0), "head": (-12, 30, 0), "hair": (6, 0, 0)}
WIND = dict(arm_r=(40, 16, -50), rod=(14, 180), arm_l=(120, 60, 0), head=(-4, 10, 0), body=(-8, 10, 0), leg_l=(-10, 0, -4), leg_r=(12, 0, 4), hair=(-14, 0, 0), mantle=(26, 0, 0))
SEND = dict(arm_r=(96, 6, -10), rod=(48, 0), arm_l=(98, 20, 0), head=(-4, 0, 0), body=(10, -8, 0), leg_l=(26, 0, -5), leg_r=(-22, 0, 5), root=(-.06,), hair=(-24, 0, 0), mantle=(44, 0, 0), train=(28, 0, 0), front=(-14, 0, 0))
HOLD = {**SEND, "arm_l": (92, 30, 0), "body": (6, -5, 0), "hair": (-14, 0, 0), "mantle": (30, 0, 0), "train": (16, 0, 0)}
LOOK = dict(arm_r=(70, 0, -50), rod=(0, 0), arm_l=(60, 30, -10), head=(-16, 0, 0), body=(0, 0, 0), leg_l=(6, 0, -3), leg_r=(-6, 0, 3))
ar.make(globals(), (9, smooth, CALL), (19, smooth, WAIT), (24, smooth, WIND), (28, blow, SEND), (44, smooth, HOLD), (56, smooth, LOOK), (72, smooth, LOOK), (86, smooth, {}))
