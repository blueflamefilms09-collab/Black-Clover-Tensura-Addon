"""Palace Garden of Veils: only her pose is baked. The six columns with their crowns are firm bodies with a surface now (Props.java, modelled by ../models/props.py); the veils, the moon, the roses, the court of lace and the blossoms are PalaceGarden.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "veil_empress/effects/palace_garden.py")
def solids(m, t): pass
effect = solids
