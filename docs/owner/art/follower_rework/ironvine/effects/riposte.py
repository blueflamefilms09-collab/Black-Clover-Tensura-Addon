"""Thorn Riposte: high, low, and a lunge through the middle. The point is out at 5, 9 and 13."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from iron import use
DURATION = 24
BACK = dict(yaw=46, ar=(62, 40), al=(44, 22), lr=(10, 2), ll=(-14, 8), head=(0, 6))
OUT = dict(yaw=38, lift=-.07, al=(-30, 26), lr=(30, 2), ll=(-28, 8), head=(-2, 6))
KEYS = [(0, {}), (2.6, dict(BACK, blade=(.12, .10, 1))), (5, dict(OUT, ar=(112, -4), blade=(.07, .10, 1))), (7, dict(BACK, blade=(.12, -.10, 1))), (9, dict(OUT, ar=(76, -4), blade=(.07, -.16, 1))), (11, dict(BACK, blade=(.12, .02, 1))),
        (13, dict(yaw=40, lift=-.20, ar=(96, -4), al=(-54, 30), lr=(50, 2), ll=(-46, 8), blade=(.07, .02, 1), head=(-3, 6))), (16.5, dict(yaw=40, lift=-.19, ar=(96, -4), al=(-52, 30), lr=(48, 2), ll=(-44, 8), blade=(.07, .03, 1), head=(-3, 6))), (24, {})]
use(globals(), KEYS)
