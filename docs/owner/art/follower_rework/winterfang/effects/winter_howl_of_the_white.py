"""Howl of the White: she breathes in deep with the head going back, then howls with all her body, arms thrown back; the snow runs past her while she holds it, then the breath is spent. The magic is WinterMoves.howl."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 52
IN = dict(arm_r=(-24, 24, 0), arm_l=(-24, 24, 0), body=(10, 0, 0), head=(26, 0, 0), leg_r=(-10, 5, 0), leg_l=(14, 5, 0), root=(0,), tail=(-10, 0, 0), mane=(6, 0, 0))
OUT = dict(arm_r=(-46, 40, 0), arm_l=(-46, 40, 0), body=(-20, 0, 0), head=(40, 0, 0), leg_r=(-34, 7, 0), leg_l=(34, 7, 0), root=(-.14,), tail=(34, 0, 0), mane=(-18, 0, 0))
pose, turns = move(52, (6, smooth, {**IN, "head": (14, 0, 0)}), (11, smooth, IN), (13.5, snap, OUT), *[(t, smooth, {**OUT, "head": (40 - 3 * (t % 4 // 2), 0, 0), "mane": (-18 + 5 * (t % 4 // 2), 0, 0), "tail": (30, 9 * (-1) ** (t // 2), 0)}) for t in range(16, 30, 2)], (36, smooth, dict(arm_r=(6, 14, 0), arm_l=(0, 14, 0), body=(-14, 0, 0), head=(-8, 0, 0), root=(-.05,))), (42, smooth, dict(body=(-3, 0, 0), head=(4, 0, 0))))
