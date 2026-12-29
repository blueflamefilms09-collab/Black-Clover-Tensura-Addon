"""Sword Rain without its hoop: only his pose is baked. The twelve throne swords are firm bodies with a surface now (Props.java, modelled by ../models/props.py), the seal, the crown and the light are SwordRain.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "crimson_sovereign/effects/sword_rain.py")            # his pose, his place
def solids(m, t): pass
effect = solids
