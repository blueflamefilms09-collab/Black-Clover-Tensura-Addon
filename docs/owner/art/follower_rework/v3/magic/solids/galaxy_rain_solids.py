"""Galaxy Rain without its blocks: the dead stars and the falling gold stars stay. The galaxy, the break, the tails, the landing rings and the edge are GalaxyRain.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "hollow_star/effects/galaxy_rain.py", ("# two halves, each", "# five dead stars"), ("else:", "# the edge of the hit area"), ("if t < 88", None))
_e = effect
def effect(m, t): m.glow = lambda *a: None; g = m.gem; m.gem = lambda c, d, w, l, *a, **k: None if l > 1.2 else g(c, d, w, l, *a, **k); _e(m, t)
solids = effect
