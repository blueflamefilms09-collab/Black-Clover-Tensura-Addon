"""Basket Guard: the duellist's salute, the sword upright before the face, the vine arm behind the back; at the end the blade opens to the side with the basket."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from iron import use
DURATION = 44
SALUTE = dict(yaw=14, ar=(104, 6), al=(-22, 26), lr=(5, 4), ll=(-6, 6), blade=(.06, 1, .10), head=(-3, 0))
LOW = dict(yaw=14, lift=-.05, ar=(86, 12), al=(-26, 30), lr=(12, 6), ll=(-14, 8), blade=(.05, 1, .04), head=(2, 0))
OPEN = dict(yaw=-8, ar=(66, 58), al=(30, 52), lr=(6, 6), ll=(-6, 8), blade=(-.62, .55, .5), head=(-3, 0))
KEYS = [(0, {}), (6, SALUTE), (9, SALUTE), (12, LOW), (31, LOW), (36, OPEN), (38, OPEN), (44, {})]
use(globals(), KEYS)
