"""Meteor Constellation without its sticks: the five meteors' dark stone, the broken ground they leave and the thrown stones stay. The bow, the string, the arrow, the burning trails, the fire in the craters and the edge are MeteorConstellation.java (it uses the same LIMB, Y and paths)."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "void_fletcher/effects/meteor_constellation.py", ("P = [sky(p, t)", "for i, (x, z, t0, src)"), ("b = -t * .4 + k", None), ("if q > .3: m.glow", None), ("if up > .03:", "if h < 8: tumble"))
Y = 10.6; LIMB = [(-7.7, -1.1), (-6.1, 1.5), (-3.4, 3.1), (0, 2.6), (3.4, 3.1), (6.1, 1.5), (7.7, -1.1)]      # a greater bow than before, with a real grip
solids = effect
