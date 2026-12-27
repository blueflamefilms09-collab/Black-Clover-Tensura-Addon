"""Rift Step without the two jagged tears: the panes of night, her arrow and the scraps stay. The two gates are RiftStep.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "void_fletcher/effects/rift_step.py", ("if k <= .03: return", "def effect"), ("if a > .05: m.glow", None), ("if b > .05: m.glow", None))
solids = effect
