"""Pack Call: the whistle is lifted to the lips, two short calls with a deep breath before; she turns her head after the sled as it races round, and lifts a blade to it. The magic is WinterMoves.call."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 60
ALLIES = [(2.6, 1.8), (-2.7, 1.4), (1.2, -2.6)]
LIPS = dict(arm_l=(122, -34, 0), arm_r=(10, 14, 0), body=(4, 0, 0), head=(6, 0, 0), tail=(4, 0, 0))
CHEER = dict(arm_r=(156, 14, 0), arm_l=(10, 16, 0), body=(6, 0, 0), head=(12, 0, 0), leg_r=(-8, 6, 0), leg_l=(10, 6, 0), tail=(20, 0, 0), mane=(-6, 0, 0))
pose, turns = move(60, (4, smooth, LIPS), (6, snap, {**LIPS, "body": (-10, 0, 0), "head": (2, 0, 0)}), (8, smooth, LIPS), (10, snap, {**LIPS, "body": (-12, 0, 0), "head": (2, 0, 0), "mane": (-8, 0, 0)}), (13, smooth, LIPS), (18, snap, CHEER), *[(t, smooth, {**CHEER, "arm_r": (156 - 10 * (t // 5 % 2), 14, 0), "head": (10, (-26, -10, 14, 28)[(t - 20) // 5 % 4], 0), "tail": (18, 16 * (-1) ** (t // 5), 0)}) for t in range(20, 45, 5)], (50, smooth, dict(head=(4, 0, 0))))
