"""Hollow Sun Pull without its planks: the dead stars of the halo stay. The black sun, its disc, the halo, the pull, the edge and the break are HollowSun.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "hollow_star/effects/hollow_sun_pull.py", ("if burst <= 0:", "# the disc"), ("for b, (n, rad", "# her broken gold halo"), ("if k < t * .75 and half", None), ("# the pull", "m.glow(C"), ("m.glow(C", None))
solids = effect
