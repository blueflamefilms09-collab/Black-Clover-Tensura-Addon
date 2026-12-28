"""Garden Shears: both arms open wide with the two blades, as if they held the handles, and clap together."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from iron import use
DURATION = 34
OPEN = dict(yaw=0, lift=-.03, ar=(66, 66), al=(66, 66), lr=(12, 6), ll=(-14, 8), blade=(-.72, .12, .70), head=(-2, 0))
WIDER = dict(yaw=0, lift=-.05, ar=(60, 80), al=(60, 80), lr=(14, 8), ll=(-18, 10), blade=(-.90, .16, .45), head=(-2, 0))
SHUT = dict(yaw=10, lift=-.12, ar=(80, -26), al=(76, -20), lr=(34, 6), ll=(-28, 10), blade=(.34, -.02, .95), head=(2, 0))
KEYS = [(0, {}), (5.5, OPEN), (10.3, WIDER), (12, SHUT), (20, SHUT), (34, {})]
use(globals(), KEYS)
