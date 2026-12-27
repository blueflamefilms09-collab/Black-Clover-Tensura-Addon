"""Pyre of the Last Library: only his pose is baked. The five bookcases are firm bodies with a surface now (Props.java, modelled by ../models/props.py); the fire, the letters, the book sigil and the edge are PyreOfTheLastLibrary.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "cinder_sage/effects/pyre_of_the_last_library.py")
def solids(m, t): pass
effect = solids
