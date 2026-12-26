"""Judgement Beam without the slab: only his movement and the light in the hilt stay. The guard, the blade of sunlight, its fall and its end are JudgementBeam.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "dawnbreaker/fx_judgement_beam.py", ("if t < 30:", "# 3 the Sunbrand"), ("if g > .03:", "# 4 where it lands"), ("# 4 where it lands", None), ("for i in range(8):", "# 5 light drawn"), ("# 5 light drawn", "if t < 20"), ("if t < 20", None))
solids = effect
