"""Creeping Runner: the blade goes into the ground before them on one knee; the free hand calls the runners up; then it is drawn out again."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from iron import use
DURATION = 46
FOES = [(0, 8.4), (-2.7, 6.6), (2.5, 7.2)]
HIGH = dict(yaw=16, ar=(142, 8), al=(118, 6), lr=(6, 4), ll=(-8, 8), blade=(.05, -.55, .80), head=(-4, 4))
STUCK = dict(yaw=12, lift=-.27, ar=(62, -6), al=(-20, 26), lr=(62, 6), ll=(-46, 8), blade=(.02, -1, .16), head=(14, 4))
CALL = dict(yaw=2, lift=-.24, ar=(62, -6), al=(112, 22), lr=(58, 6), ll=(-44, 8), blade=(.02, -1, .16), head=(-6, 0))
KEYS = [(0, {}), (4, HIGH), (6.2, STUCK), (11, STUCK), (14, CALL), (31, CALL), (37, dict(yaw=12, ar=(100, 6), blade=(.05, -.5, .8), lr=(10, 4), ll=(-10, 8))), (46, {})]
use(globals(), KEYS)
