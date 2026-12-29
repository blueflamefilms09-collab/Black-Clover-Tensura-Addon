"""Fang Rend: both daggers are crossed before the face while frost creeps along them, then torn wide open and driven shut like a pair of jaws. The magic is WinterMoves.rend."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 40
CROSS = dict(arm_r=(104, -30, 0), arm_l=(98, -30, 0), body=(-8, 0, 0), head=(-6, 0, 0), leg_r=(-18, 5, 0), leg_l=(20, 5, 0), root=(-.08,), tail=(-8, 0, 0))
WIDE = dict(arm_r=(112, 56, 0), arm_l=(112, 56, 0), body=(10, 0, 0), head=(6, 0, 0), leg_r=(-26, 6, 0), leg_l=(20, 6, 0), root=(-.06,), tail=(16, 0, 0), mane=(-8, 0, 0))
SHUT = dict(arm_r=(62, -34, 0), arm_l=(74, -34, 0), body=(-22, 0, 0), head=(8, 0, 0), leg_r=(-40, 6, 0), leg_l=(38, 6, 0), root=(-.20,), tail=(28, 0, 0), mane=(-14, 0, 0))
pose, turns = move(40, (3.5, smooth, CROSS), (7, smooth, {**CROSS, "head": (-12, 0, 0), "root": (-.12,)}), (10, smooth, WIDE), (12, snap, SHUT), (16, ease, {**SHUT, "root": (-.24,)}), (26, smooth, {**SHUT, "root": (-.16,), "tail": (18, 10, 0)}))
