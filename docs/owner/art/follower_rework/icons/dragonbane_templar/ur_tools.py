"""What the six UR icon scripts share on top of sssr_tools.py: keyed movement that closes its loop, an outlined object as a 'with' block, local coordinates.
Self-check: python ur_tools.py"""
import os, sys; sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "abyss_harpooner"))
from sssr_tools import *
from contextlib import contextmanager


def key(f, *ks):
    """Value at frame f between (frame, value) keys. The way from the last key back to the first is part of the loop, so frame 16 = frame 0."""
    f %= F; b = next((k for k in ks if k[0] > f), (ks[0][0] + F, ks[0][1])); a = next((k for k in reversed(ks) if k[0] <= f), (ks[-1][0] - F, ks[-1][1])); u = ease((f - a[0]) / (b[0] - a[0]))
    return tuple(p + (q - p) * u for p, q in zip(a[1], b[1])) if isinstance(a[1], tuple) else a[1] + (b[1] - a[1]) * u


@contextmanager
def obj(s, outline=True):                                # one outlined object: with obj(s) as p: ...
    p = Pen(); yield p; s.put(p, outline)


class Lay:                                               # a loose layer to rotate, tint or fade before it goes into the scene
    def __init__(s): s.im = Image.new("RGBA", (32, 32))
    def put(s, p, outline=True): s.im.alpha_composite(shrink(p.im, outline))


def loc(x, y, k=1, r=0, sx=1):                           # local (right, down) coordinates round (x, y): scaled by k, turned clockwise by r, sx = -1 mirrored
    c, n = cos(r), sin(r); return lambda *q: [(x + (a * sx * c - b * n) * k, y + (a * sx * n + b * c) * k) for a, b in q]
def rows(*r): return ["".join(v) for v in r]
def flame(p, x, y, h, w, t, cs):                         # heavy flame with one side tongue: three layers of cs, dark to light
    for c, k in zip(cs, (1, .7, .38)):
        q, g, b = w * k / 2, h * k, sin(tau * t) * .9 * k; p.poly([(x - q * .7, y), (x - q, y - g * .3), (x - q * .75 + b * .4, y - g * .55), (x - q * .9 + b, y - g * .8), (x - q * .2 + b * .6, y - g * .68), (x + b * 1.6, y - g), (x + q * .55 + b, y - g * .6), (x + q, y - g * .34), (x + q * .7, y)], c)
def ground(s, y, top, c): d = ImageDraw.Draw(s.im); d.rectangle((3, y, 28, 28), fill=c + (255,)); d.line((3, y, 28, y), fill=top + (255,))
def shade(p, x, y, r, c, ry=None): ry = ry or r; p.oval(x, y, r, dim(c), ry); p.oval(x - r * .1, y - ry * .12, r * .86, c, ry * .84); p.oval(x - r * .26, y - ry * .32, r * .46, lit(c), ry * .42)      # ball without the white point


if __name__ == "__main__":
    assert key(0, (4, 1), (8, 3)) == key(16, (4, 1), (8, 3)) and key(4, (4, 1), (8, 3)) == 1 and key(6, (4, 1), (8, 3)) == 2 and key(8, (4, (0, 0)), (8, (2, 4))) == (2, 4)
    a, b = loc(10, 10, 2)((1, 0), (0, 1)); assert a == (12, 10) and b == (10, 12); print("ok")
