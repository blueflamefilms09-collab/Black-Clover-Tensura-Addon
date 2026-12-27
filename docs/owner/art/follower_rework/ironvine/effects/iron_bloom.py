"""Iron Bloom: drawn back beside the cheek, a long lunge, the point held out while the rose opens, then slowly back to guard. The rose is IronvineMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from iron import use
DURATION = 70
BACK = dict(yaw=52, lift=-.05, ar=(78, 46), al=(52, 20), lr=(16, 2), ll=(-24, 10), blade=(.16, .02, 1), head=(0, 8))
LUNGE = dict(yaw=40, lift=-.20, ar=(97, -4), al=(-52, 30), lr=(50, 2), ll=(-46, 8), blade=(.07, .05, 1), head=(-4, 6))
HOLD = dict(yaw=40, lift=-.20, ar=(99, -4), al=(-58, 34), lr=(50, 2), ll=(-46, 8), blade=(.07, .08, 1), head=(-6, 6))
UP = dict(yaw=16, lift=-.02, ar=(74, 6), al=(-10, 14), lr=(10, 2), ll=(-10, 4), blade=(.10, .62, .8), head=(-6, 4))
KEYS = [(0, {}), (5.5, BACK), (7, BACK), (9.5, LUNGE), (30, HOLD), (42, LUNGE), (52, UP), (58, UP), (69, {})]
use(globals(), KEYS)
