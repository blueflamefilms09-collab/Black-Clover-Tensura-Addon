"""Wreath of Blades: a whole turn with the blade held out sends the wreath off, a turn back the other way calls it home."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from iron import use
DURATION = 42
COIL = dict(yaw=-34, lift=-.06, ar=(58, -30), al=(-24, 34), lr=(16, 8), ll=(-20, 10), blade=(.90, .05, .35), head=(0, 0))
SWEEP = dict(yaw=10, lift=-.08, ar=(74, 62), al=(-34, 46), lr=(18, 12), ll=(-18, 12), blade=(-.90, .02, .42), head=(0, 0))
KEYS = [(0, {}), (3.5, dict(COIL, spin=-20)), (10, dict(SWEEP, spin=360)), (18.3, dict(SWEEP, spin=360)), (25.5, dict(COIL, spin=0)), (29, COIL), (42, {})]
use(globals(), KEYS)
