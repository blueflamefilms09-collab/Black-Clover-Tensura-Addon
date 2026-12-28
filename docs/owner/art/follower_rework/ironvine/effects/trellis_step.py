"""Trellis Step: a crouch, then the long lunge flies through the three panels with the point ahead; a cut to the side ends it."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from iron import use
DURATION = 30
CROUCH = dict(yaw=50, lift=-.12, ar=(70, 44), al=(40, 20), lr=(26, 2), ll=(-34, 10), blade=(.14, .05, 1), head=(0, 6))
FLY = dict(yaw=40, lift=-.12, ar=(96, -4), al=(-62, 34), lr=(56, 2), ll=(-60, 8), blade=(.07, .03, 1), head=(-6, 6))
CUT = dict(yaw=-22, lift=-.10, ar=(66, 60), al=(-20, 30), lr=(34, 4), ll=(-30, 8), blade=(-.95, -.10, .35), head=(0, 0))
KEYS = [(0, {}), (5, CROUCH), (6.5, CROUCH), (8.5, FLY), (15, FLY), (18.5, CUT), (21, CUT), (30, {})]
use(globals(), KEYS)
