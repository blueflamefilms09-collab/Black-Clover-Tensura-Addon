"""Pyre of the Last Library without its flat flames: the five bookcases, the pages and what is left of the boards stay (the wood chars while it burns and crumbles board by board from tick 35 on). The fire, the letters, the book sigil and the edge are PyreOfTheLastLibrary.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cut import cut
cut(globals(), "cinder_sage/effects/pyre_of_the_last_library.py", ("else:", "def effect"), ("n = 13;", "# the great fire"), ("if grow > .02:", "# pages"), ("q = t - 20", None), ("if q > 0:", None), ("for j in range(5", None), ("r = (3.4", None), ("if z > .1", None))
from hearth import *
flame = lambda *a, **k: None
_shelf, _slab, _G, _at = shelf, slab, globals(), [0, 0, 0.]
def tone(a, b, k): return 0xFF000000 | sum(int((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * clamp(k)) << s for s in (0, 8, 16))
def slab(m, c, ax, ay, az, colour, skip="", lit=True, top=None):
    """a board or book of a case: after tick 35 one after the other glows, shrinks and sinks into the fire"""
    _at[0] += 1; g = clamp((_at[2] - 35 - 3.2 * (_at[0] * .618 % 1)) / 3.8); z = 1 - g * g * (3 - 2 * g)
    if z > .06: _slab(m, (c[0], max(.1, c[1] - 1.3 * g * g), c[2]), mul(ax, z), mul(ay, z), mul(az, z), tone(colour, 0xFF6A2A1A, g * 1.6), skip if g == 0 else "", lit, top)
def shelf(m, i, t):
    k = ease((t - 21 - i) / 12); _G.update(OAK=tone(0xFF6B4632, 0xFF2A1E22, k), RUST=0xFF4A1E18, FIRE=0xFF7A2E16)      # charred books: the fire on them is drawn by the magic
    _at[:] = i * 7, i, t
    if t < 42: _shelf(m, i, min(t, 37.9))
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
_cases = effect
def solids(m, t): _cases(m, t); pages(m, t)
