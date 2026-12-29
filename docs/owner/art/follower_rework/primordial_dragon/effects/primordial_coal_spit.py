"""Coal Spit (volley, 46 ticks, lands from 16 to 26): the head goes back and jerks forward with each of three coughs. The magic is DragonAMoves.spit"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dragona_lib import *
DURATION = 46
FOES = [(-2.6, 0, 9.0), (0.4, 0, 11.0), (3.0, 0, 8.0)]
pose, turns = move(46, (8, smooth, dict(arm_l=(96, 18, 0), body=(-6, 0, 0), head=(-12, 0, 0), beat=(8,))), *[r for k in (11, 16, 21) for r in ((k - 1.5, smooth, dict(arm_l=(92, 20, 0), body=(-9, 0, 0), head=(-16, 0, 0), beat=(12,), jaw=(4,))), (k + .5, snap, dict(arm_l=(80, 12, 0), body=(7, 0, 0), head=(8, 0, 0), beat=(-6,), jaw=(30,))))], (30, smooth, dict(arm_l=(60, 14, 0), jaw=(6,))))
