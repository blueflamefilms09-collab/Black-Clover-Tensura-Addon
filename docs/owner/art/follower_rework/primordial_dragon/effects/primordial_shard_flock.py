"""Shard Flock (volley, 50 ticks, hits from 16 to 28): they crush the rock in the left claw and send the birds off with an open hand. The magic is DragonBMoves.flock"""
from dragonb_lib import *
FOES = [(-2.6, 8.0), (1.4, 10.5), (3.8, 6.8), (-.8, 12.5)]
DURATION = 50
pose, turns = move(50, (6, smooth, dict(arm_l=(128, 34, 0), head=(-8, 14, 0), body=(-3, 0, 0))), (8, snap, dict(arm_l=(136, 26, 0), head=(-10, 10, 0), wing=(10,))), (13, smooth, dict(arm_l=(96, 6, 0), head=(-6, 0, 0), body=(4, 0, 0), wing=(20,), beat=(12,), jaw=(12,))), (30, smooth, dict(arm_l=(86, 10, 0), body=(4, 0, 0), wing=(12,))))
