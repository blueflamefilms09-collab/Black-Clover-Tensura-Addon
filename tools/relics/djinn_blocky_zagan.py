"""Zagan, keeper of life, who thinks little of people: a wooden stag knight, bark plate grown over by leaves. Kept from the old set: the stag antlers, the branch arch with its white blossoms, the thorns on the arms, the leaf cloth.
No wings: a great flower opens under his feet and carries him (one petal mesh, drawn fourteen times)."""
import math


def leaf(s, piece, at, ln, w, ang, mat="leaf", axis="z", r=(), vein=True):
    x, y, z = at
    parts = (.75, 1, .45) if vein else (1, .55)                                # a leaf without a vein is a small one: two steps
    for k, f in enumerate(parts):
        h = ln / len(parts)
        s.box(piece, (x - w * f / 2, y - h * (k + 1) - .1, z - .18 + k * .03), (x + w * f / 2, y - h * k, z + .18 - k * .03), mat, ((axis, ang), *r), at)
    if vein: s.box(piece, (x - .14, y - ln * .85, z - .3), (x + .14, y, z + .3), "life", ((axis, ang), *r), at)


def flower(s, piece, at, r, mat="petal", face=-1, n=4):
    """A small blossom facing -z (or +z): petals round a glowing heart."""
    x, y, z = at
    for k in range(n): s.box(piece, (x - r * .5, y - r, z - .22), (x + r * .5, y - r * .2, z + .22), mat, (("x", 14 * -face), ("z", k * 360 / n)), at)
    s.box(piece, (x - r * .28, y - r * .28, z - .5), (x + r * .28, y + r * .28, z + .5), "life", (("z", 45),))


def build(s):
    B, Z, F = s.box, s.bolt, s.spire
    # ---- head
    B("helm", (-4.6, -8.9, -4.4), (4.6, -7, 4.6), "bark", trim="leaf")
    B("helm", (-4.6, -7.2, 3.9), (4.6, -.6, 4.8), "bark", trim="leaf")
    for x in (-1, 1):
        a, b = sorted((x * 4, x * 4.9))
        B("helm", (a, -7.2, -1.4), (b, -1.4, 4.2), "bark")
        F("helm", (x * 4.6, -.6, -4), 5.4, 1.2, x * -3, ("bark", "bark"), bend=0, n=2)                   # cheek roots
        for k in range(3): leaf(s, "helm", (x * 4.5, -6.6 + k * 1.6, 1 + k), 5 - k * .6, 2.2, x * (74 + k * 14), r=(("y", x * 30),), vein=k == 1)
    for k in range(-2, 3): leaf(s, "helm", (k * 1.6, -8.2, 3.6), 6 - abs(k) * .8, 2.4, k * 16, axis="z", r=(("x", 52),), vein=k == 0)
    B("crest", (-4.5, -7.8, -4.9), (4.5, -6.6, -4.2), "bark")
    for k in (-3, -2, 2, 3): leaf(s, "crest", (k * 1.1, -7.2, -4.8), 4 - abs(k) * .4, 1.5, k * 22, vein=False)
    flower(s, "crest", (0, -7.6, -5.2), 2.2)
    for path, w in (([(3, -8.4), (4.6, -11), (5, -14), (7.4, -16.6), (7.6, -20.4)], 1.5), ([(5, -14), (3.4, -16.4), (3.6, -19)], 1.1), ([(4.8, -11.6), (7.6, -12.6), (9.4, -15)], 1.1), ([(7.3, -16.4), (10, -17.6), (10.6, -19.8)], .9)): Z("horn_l", path, 0, w, "bark")
    for x, y, a in ((7.6, -20.4, 10), (3.6, -19, -20), (9.4, -15, 30), (10.6, -19.8, 26)): leaf(s, "horn_l", (x, y, 0), 2.8, 1.5, a)
    flower(s, "horn_l", (5.2, -13.6, -.9), 1.6, "white")
    # ---- body: ribs of bark that close over a glowing seed
    B("chest", (-4.6, .2, 1.9), (4.6, 9.4, 2.8), "bark", trim="leaf")
    B("chest", (-3.8, .8, -2.4), (3.8, 9, -1.9), "leaf")
    for x in (-1, 1):
        for k in range(4): Z("chest", [(x * 4.5, .8 + k * 2), (x * 2.6, 1.2 + k * 2.1), (x * (.9 + k * .15), 2.6 + k * 1.9)], -2.9, 1.15 - k * .1, "bark")
        a, b = sorted((x * 3.9, x * 4.6))
        B("chest", (a, .8, -2.4), (b, 9, 2.4), "bark")
        for k in range(3): leaf(s, "chest", (x * (1.4 + k * 1.3), .4, -2.7), 3.6, 2, x * (100 + k * 26), vein=k == 1)
    for r in range(3):                                                          # a cape of leaves, laid like tiles
        for k in range(3 + r % 2): leaf(s, "chest", ((k - 1 - (r % 2) / 2) * 3, .6 + r * 2.7, 3.2 - r * .15), 5, 3.6, 180 - (k - 1 - (r % 2) / 2) * 7, vein=k == 1)
    B("chest", (-4.4, -.8, -2.8), (4.4, .5, 2.9), "bark", trim="leaf")
    flower(s, "chest", (0, 3.6, -3.7), 2.9, n=5)
    for x in (-1, 1): Z("chest", [(x * .6, 5.4), (x * 1.5, 6.6), (x * .8, 7.8), (x * 1.6, 9)], -2.7, .35, "life")
    B("belt", (-4.5, 9.2, -2.7), (4.5, 10.8, 2.8), "bark", trim="leaf")
    Z("belt", [(-4.4, 9.6), (-2.6, 10.6), (-.8, 9.5), (1, 10.6), (2.8, 9.5), (4.4, 10.4)], -2.9, .5, "leaf")
    flower(s, "belt", (0, 10, -3.4), 1.7, "white")
    for i, (z, n0) in enumerate(((-2.7, 5), (2.8, 5))):
        for k in range(n0): x = (k - 2) * 1.9; leaf(s, "belt", (x, 10.4, z + (k % 2) * .3), 9.6 - abs(k - 2) * 1.2 + i * 2, 3, 180 - x * 4, vein=k == 2)
    for x in (-1, 1):
        for k in range(2): leaf(s, "belt", (x * 4.3, 10.4, -1.2 + k * 2.4), 8.4, 2.8, 180 - x * 14, vein=False)
    # ---- the left arm: roots wind down it, thorns stand out
    B("pauldron_l", (-1.3, -3.4, -2.8), (3.8, -.8, 2.8), "bark", (("z", 10),), (0, -2, 0), trim="leaf")
    for k in range(3): leaf(s, "pauldron_l", (1.4, -3 + k * .3, -1.9 + k * 1.9), 6.6, 3.2, 104 + k * 4, vein=k == 1)
    for k in range(1): leaf(s, "pauldron_l", (.4, -3.4, 0), 4.4, 2.4, 52, vein=False)
    flower(s, "pauldron_l", (2, -2.6, -3.2), 1.9)
    F("pauldron_l", (1.2, -3.4, 0), 5.2, 1.5, 16, ("bark", "bark", "leaf"), bend=12)
    B("vambrace_l", (-1.4, 3.6, -2.4), (3.4, 8, 2.4), "bark")
    for k in range(3): Z("vambrace_l", [(-1.4, 4 + k * 1.5), (1, 4.7 + k * 1.5), (3.4, 4.1 + k * 1.5)], -2.6, .5, "leaf")
    for k in range(3): F("vambrace_l", (3.2, 5 + k * 1.2, -.9 + k * .9), 3.2 - k * .4, 1, 62, ("bark", "bone"), bend=6, n=2)
    B("gauntlet_l", (-1.5, 8.4, -2.4), (3.5, 10.4, 2.4), "bark", trim="leaf")
    for k in range(3): F("gauntlet_l", (2.6, 10.2, -1.6 + k * 1.6), 2.4, .9, 176, ("bark", "leaf"), bend=4, n=2)
    # ---- the left leg: roots
    B("greave_l", (-2.4, 5.8, -2.6), (2.4, 10.6, 2.5), "bark", trim="leaf")
    for x0, x1 in ((-2, -.4), (1.9, .5)): Z("greave_l", [(x0, 1.4), (x1, 3), (x0, 4.8), (x1, 6.6), (x0, 8.6)], -2.8, .7, "leaf")
    flower(s, "greave_l", (0, 5.6, -3.2), 1.6, "white")
    B("greave_l", (-2.5, 10.4, -3.2), (2.5, 12.1, 2.6), "bark", trim="leaf")
    for k in range(2): F("greave_l", (-1.2 + k * 2.4, 11.4, -2.8), 2.2, 1, -100, ("bark", "bark"), axis="x", bend=0, n=2)
    for k in range(1): leaf(s, "greave_l", (2.2, 9.4 - k * 2, .4), 4, 2, 36 + k * 8, vein=False)
    # ---- the branch arch behind him, in leaf and white blossom, and a cape of leaves
    pts = [(math.sin(math.radians(a)) * 12.4, 2 - math.cos(math.radians(a)) * 13.4) for a in range(-120, 121, 20)]
    Z("backdrop", pts, 0, 1.3, "bark")
    Z("backdrop", [(x * (1 + .05 * (-1) ** i), y * (1 + .05 * (-1) ** i)) for i, (x, y) in enumerate(pts)], .7, .55, "leaf")
    for i, (x, y) in enumerate(pts):
        a = math.degrees(math.atan2(x, 2 - y))
        if i % 3 == 1: flower(s, "backdrop", (x, y, -.9), 2.3, "white" if i % 2 else "petal")
        else: leaf(s, "backdrop", (x, y, 0), 5.2, 2.6, a + (18 if i % 2 else -18), vein=i % 4 == 0)
    # ---- one petal of the flower that carries him: it lies along -z from the middle and lifts at the tip
    z0 = 0
    for k, (w, ln, lift) in enumerate(((2.2, 4, 0), (5, 5, 6), (6.2, 5, 16), (4.4, 4, 30), (1.8, 2.4, 44))):
        up = sum((4, 5, 5, 4)[j] * math.sin(math.radians((0, 6, 16, 30)[j])) for j in range(k))
        B("petal", (-w / 2, -.3 - up, -z0 - ln), (w / 2, .3 - up, -z0 + .3), "petal", (("x", -lift),), (0, -up, -z0))
        if k < 4: B("petal", (-.25, -.55 - up, -z0 - ln), (.25, -.2 - up, -z0), "life", (("x", -lift),), (0, -up, -z0))
        z0 += ln * math.cos(math.radians(lift))
    B("heart", (-3, -.9, -3), (3, .5, 3), "life")
    B("heart", (-3.6, -.5, -3.6), (3.6, .9, 3.6), "gold", (("y", 45),))
    s.slim("helm", (-4, 4), None, (-4, 4), .75)
    s.slim("chest", (-4, 4), None, (-2, 2), .5)
    for p in ("vambrace_l", "gauntlet_l", "greave_l"): s.slim(p, (-2, 3), None, (-2, 2), .7)
    for p in ("horn", "pauldron", "vambrace", "gauntlet", "greave"): s.mirror(p + "_l", p + "_r")
