"""Lunar Eclipse keeps nothing solid, only his movement: the moon, its shadow, the ring, the sigil and the falling crescents are LunarEclipse.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "moonblade/fx_lunar_eclipse.py")
def effect(m, t): pass
solids = effect
