"""Pyre of the Last Library: the flying pages and his pose are baked. The five bookcases are firm bodies with a surface now (Props.java, modelled by ../models/props.py); the fire, the letters, the book sigil and the edge are PyreOfTheLastLibrary.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "cinder_sage/effects/pyre_of_the_last_library.py")
from hearth import *
def tone(a, b, k): return 0xFF000000 | sum(int((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * clamp(k)) << s for s in (0, 8, 16))
def pages(m, t):
    """torn loose as the shelves lean, carried up and round: each a leaf bent along its middle; it browns and shrinks as it burns. The same path stands in the Java class"""
    q = t - 20
    if q <= 0: return
    for j in range(5 if t < 38 else 14):
        r = (3.4 + 1.2 * sin(j * 2.3)) * (.7 + .5 * ease(q / 25)); a = j * 2.4 + t * (.05 + .012 * (j % 3)); y = 1.6 + (j % 5) * .8 + q * .085; e = t * .3 + j; z = .9 * (1 - clamp((t - 48 - j % 5) / 10)) * (1 if j < 5 else ease((t - 38) / 3)); f = .5 + .3 * sin(e)
        if z < .08: continue
        c = add(C, (cos(a) * r, y, sin(a) * r)); w = mul((cos(a), 0, sin(a)), .26 * z)
        for s in (1, -1):
            g = f * s + .35 * sin(e * .7); v = mul((-sin(a) * cos(g), sin(g) * s, cos(a) * cos(g)), .42 * z * s); p = [add(c, mul(w, -1)), add(c, w), add(c, w, v), add(c, mul(w, -1), v)]; n = (sin(a) * sin(g), cos(g), -cos(a) * sin(g)); col = tone(PAPER if j % 3 else 0xFFD9A860, 0xFF6A3A20, (t - 44 - j % 4) / 9)
            m.face(p, col, n); m.face(p, col, mul(n, -1))
solids = pages
effect = solids
