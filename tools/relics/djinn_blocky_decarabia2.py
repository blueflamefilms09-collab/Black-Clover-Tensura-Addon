"""Decarabia's second look, his own (not in Magi): the star crab of the deep. A round shell on the back with a five-armed star in it, a shell cap with two eyes on stalks, six small legs folded round the hips, one huge claw on the left arm; plates like a crab's, the light of the star between them."""
import math
from djinn_blocky_parts import *


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    for k, (w, y, z) in enumerate(((5.1, -8, 5), (4.6, -9.4, 4.6), (3.6, -10.6, 3.8), (2.2, -11.4, 2.6))): B("helm", (-w, y - .2, -z - .2), (w, y + 1.5, z), "crab", trim="straw" if k == 0 else None)
    B("helm", (-4.5, -7, 3.9), (4.5, -2, 4.9), "crab", trim="straw"); S("helm", (4, -7, -1.6), (4.8, -1, 4.2), "crab"); S("helm", (3.6, -3.4, -4.9), (5, .8, -1.4), "crab", (("z", 6),), trim="straw")
    for k in range(5): a = math.radians(k * 72); P("crest", (math.sin(a) * .5, -8 - math.cos(a) * .5, -5.5), 2.6, 1.3, k * 72, ("straw", "sun"), bend=0, n=2)
    for x, y, z in ((-3, -9.8, 1), (3, -9.8, -1), (-1, -11.2, -1.4), (1.6, -11.2, 1.6)): B("helm", (x - .6, y - .7, z - .6), (x + .6, y + .4, z + .6), "straw")
    L("horn_l", [(2.4, -9.6, -3.4), (3.4, -12.4, -4.2), (3.2, -14.6, -4.6)], [1.1, .9], ["straw"]); B("horn_l", (2.1, -16.8, -5.8), (4.3, -14.4, -3.6), "ermine"); B("horn_l", (2.6, -16.3, -6.1), (3.8, -14.9, -5.6), "jet"); B("horn_l", (3.3, -16.1, -6.3), (3.7, -15.6, -6), "sun")
    # ---- the belly: broad ridged plates, light between them
    B("chest", (-4.2, .8, -2.4), (4.2, 9.4, 2.4), "sun")
    for k in range(5): B("chest", (-4.6 + k * .22, .7 + k * 1.75, -3.2 + k * .12), (4.6 - k * .22, 2.2 + k * 1.75, 2.5), "sand" if k else "crab", trim="straw"); S("chest", (3.6 - k * .15, .6 + k * 1.75, -3 + k * .1), (5 - k * .2, 2.3 + k * 1.75, 2.4), "crab")
    stone(B, "chest", (0, 2.2, -3.8), 1.7, "sun", "straw"); S("chest", (.3, -1.4, -3.4), (4.9, .9, 3), "crab", (("z", 9),), (0, 0, 0), trim="straw")
    # ---- the shell on his back, in steps, with the star
    c = 5.6
    for k, (r, z) in enumerate(((8.6, 3.6), (7.4, 4.9), (5.8, 6.1), (4, 7.2))):      # clean rows, each as wide as the circle is there
        n = round(r / 1.2)
        for i in range(n): y = -r + (i + .5) * 2 * r / n; w = math.sqrt(r * r - y * y); B("chest", (-w, c + y - r / n, z), (w, c + y + r / n, z + 1.4), "crab", trim="straw" if k == 0 and i in (0, n - 1) else None)
    for k in range(5):                                                              # the star, as five broad arms lying on the steps
        a = k * 72; B("chest", (-1.5, c - 4.4, 8.2), (1.5, c, 9.2), "straw", (("z", a),), (0, c, 8.6)); B("chest", (-1.1, c - 6.4, 7), (1.1, c - 4, 8.2), "straw", (("z", a),), (0, c, 8.6)); B("chest", (-.45, c - 6, 8), (.45, c - .4, 9.5), "sun", (("z", a),), (0, c, 8.6))
    B("chest", (-1.5, c - 1.5, 8.4), (1.5, c + 1.5, 9.9), "sun", (("z", 45),))
    for k in range(10): a = math.radians(k * 36 + 18); P("chest", (math.sin(a) * 8, c - math.cos(a) * 8, 4.3), 2.6, 1.8, k * 36 + 18, ("crab", "straw"), bend=0, n=2)
    # ---- hips: small legs, folded; a skirt of plates
    B("belt", (-4.6, 9.3, -2.6), (4.6, 11, 2.6), "crab", trim="straw"); stone(B, "belt", (0, 10.1, -3.1), 1.4, "sun", "straw")
    for k in range(3):
        for x in (-1, 1): z = -1.8 + k * 1.9; L("belt", [(x * 4.4, 10.4, z), (x * 7.4, 9.4 + k * .4, z - .8 + k * .6), (x * 8.6, 13 + k * .4, z - 1.4 + k), (x * 7.4, 16.4, z - 1.6 + k * 1.2)], [1.6, 1.4, .9], ["crab", "crab", "straw"])
    for k in range(3): w = 3.6 - k * .7; B("belt", (-w, 10.8 + k * 2.4, -3.3 + k * .1), (w, 13.5 + k * 2.4, -2.7 + k * .1), "sand" if k % 2 else "crab", trim="straw"); B("belt", (-w - .8, 10.8 + k * 2.6, 2.7), (w + .8, 13.7 + k * 2.6, 3.3), "crab", trim="straw")
    # ---- the right arm: plates. The left: the great claw
    for l, x in (("l", 1), ("r", -1)):
        q = lambda p, a, b, *r, **k: B(p + l, (min(x * a[0], x * b[0]), a[1], a[2]), (max(x * a[0], x * b[0]), b[1], b[2]), *r, **k)
        for k in range(3): q("pauldron_", (-1.4 + k * .9, -3.6 + k * 1.7, -3 + k * .15), (4.3 + k * .1, -1.6 + k * 1.7, 3 - k * .15), "crab", (("z", x * (8 + k * 5)),), trim="straw")
        for k in range(3): P("pauldron_" + l, (x * 3, -2.8 + k * .5, -1.8 + k * 1.8), 3, 1.6, x * 48, ("crab", "straw"), bend=0, n=2)
        for k, y in enumerate((2.8, 4.5, 6.2)): g = k * .35 * (l == "l"); ring(B, "vambrace_" + l, *sorted((x * (-1.2 - g), x * (3.2 + g))), -2.2 - g, 2.2 + g, y, 1.8, "crab" if k % 2 == 0 else "sand", .3, "straw")
    hand(B, "crab", "straw", "crab", .8); s.mirror("gauntlet_l", "gauntlet_r"); s.pieces["gauntlet_l"] = []
    B("gauntlet_l", (-2, 7.8, -3), (4, 11.4, 3), "crab", trim="straw"); L("gauntlet_l", [(1, 10.4, -1.6), (1, 14.6, -4), (1, 18.6, -3.8), (1, 21.4, -1.6)], [5, 4.2, 2.4], ["crab", "crab", "straw"]); L("gauntlet_l", [(1, 10.6, 2), (1, 14.4, 4), (1, 17.6, 3.4), (1, 19.6, 1.4)], [3.6, 3, 1.8], ["crab", "crab", "straw"])
    for z, y in ((-1.9, 13), (-1.9, 15), (-1.5, 17), (2, 13.6), (1.8, 15.6)): B("gauntlet_l", (.3, y, z - .1), (1.7, y + 1.2, z + 1 if z < 0 else z + .8), "ermine")
    B("gauntlet_l", (3.3, 9.4, -1.2), (4.7, 11.4, 1.2), "sun", (("x", 45),))
    rows(B, "greave_l", (1.2, 3, 4.8, 6.6, 8.4), ("crab", "sand"), .35, ("straw",), x=(-2.15, 2.15)); P("greave_l", (0, 5.4, -2.6), 3.4, 1.9, 0, ("crab", "straw"), bend=0, n=2); foot(B, "crab", "straw", "crab", 1.4); s.mirror("greave_l", "greave_r"); s.mirror("horn_l", "horn_r")


SLEEVE = "crab"
HELD = 1.4, 6


def weapon(s):
    """The star-shell pincers: two curved jaws of shell with a bright cutting edge inside, a star where they meet."""
    B, L, P = s.box, s.limb, s.spire
    for q, ln in ((-1, 1), (1, .84)):
        pts = [(q * 1.4, -4, 0), (q * 6, -9 * ln, 0), (q * 6.8, -15 * ln, 0), (q * 4.4, -20.4 * ln, 0), (q * .9, -24 * ln, 0)]; L("weapon", pts, [4.2, 4, 3.2, 1.8], ["crab", "crab", "crab", "straw"], .55)
        inner = [(q * .6, -5.6, 0), (q * 4.2, -9.8 * ln, 0), (q * 5, -14.8 * ln, 0), (q * 3.2, -19.4 * ln, 0), (q * .5, -22.6 * ln, 0)]; L("weapon", inner, [1, .9, .7], ["sun"], .5)
        for k, (x, y) in enumerate(((3.4, -10.6), (3.9, -13.6), (3.3, -16.8))): P("weapon", (q * (x + .8), y * ln, 0), 2.6, 1.5, -q * 90, ("ermine", "ermine"), bend=0, n=2)
        for k, (x, y, a) in enumerate(((7.4, -9, 80), (8, -13.4, 88), (6.8, -18, 62))): P("weapon", (q * x, y * ln, 0), 2.4, 1.6, q * a, ("crab", "straw"), bend=0, n=2)
    B("weapon", (-2.7, -6, -1.7), (2.7, -1.6, 1.7), "crab", trim="straw")
    for z in (-1.9, 1.9):
        for k in range(5): a = math.radians(k * 72); P("weapon", (math.sin(a) * .4, -3.8 - math.cos(a) * .4, z), 2.3, 1.2, k * 72, ("straw", "sun"), bend=0, n=2)
    grip(B, -1.6, 5, "sand", "straw", .95, 1.7); B("weapon", (-1.6, 6.8, -1.6), (1.6, 8.8, 1.6), "crab", trim="straw"); B("weapon", (-.8, 8.4, -.8), (.8, 10, .8), "sun", (("z", 45),))
