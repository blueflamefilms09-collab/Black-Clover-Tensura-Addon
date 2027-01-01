"""Focalor, the handsome lord of the wind: light jade plate, much gold jewellery, long swept hair of feathers. Kept from the old set: the feather crest, the ear plumes, the gem on the brow, the skirt. His wings have no bone:
fourteen loose feathers that the wind itself holds up (one mesh, drawn fourteen times). Feathers, jewellery and the marks under the eyes are from the English wiki."""
import math

SWIRL = ["..ggg..", ".g...g.", "g.gg..g", "g.g.g.g", "g...g.g", ".ggg.g."]


def plume(s, piece, at, ln, w, ang, mats=("jade", "mist", "mist"), axis="z", quill=True, eye=False, bend=5, r=(), prof=(.6, 1, .8, .35)):
    """A feather: vanes in four steps either side of a gold quill, curving a little. ang 0 points up."""
    x, y, z = at
    if quill: s.box(piece, (x - .16, y - ln * .72, z - .3), (x + .16, y, z + .3), "gold", ((axis, ang + bend * 1.2), *r), at)
    for k, f in enumerate(prof):
        h, a = ln / len(prof), ang + bend * k
        s.box(piece, (x - w * f / 2, y - h - .2, z - .16 + k * .03), (x + w * f / 2, y + .1, z + .16 - k * .03), mats[k * len(mats) // len(prof)], ((axis, a), *r), (x, y, z))
        if eye and k == len(prof) - 2: s.box(piece, (x - w * .16, y - h * .9, z - .38), (x + w * .16, y - h * .1, z + .38), "gale", ((axis, a), *r), (x, y, z))
        q = math.radians(a)
        if axis == "z": x, y = x + math.sin(q) * h, y - math.cos(q) * h
        else: z, y = z - math.sin(q) * h, y - math.cos(q) * h


def build(s):
    B, Z = s.box, s.bolt
    # ---- head: a light circlet, the hair is feathers that sweep back
    B("helm", (-4.5, -8.7, -4.3), (4.5, -7.1, 4.5), "jade", trim="gold")
    B("helm", (-4.5, -7.2, 3.9), (4.5, -1.4, 4.6), "jade", trim="gold")
    for x in (-1, 1):
        a, b = sorted((x * 4, x * 4.7))
        B("helm", (a, -7.2, -.6), (b, -2.2, 4.2), "jade", trim="gold")
        for k in range(2): B("helm", (min(x * (1.9 + k), x * (2.25 + k)), -2.9, -4.2), (max(x * (1.9 + k), x * (2.25 + k)), -2 + k * .5, -4.05), "jade")          # the feather marks under the eyes
        B("helm", (min(x * 4.5, x * 5.1), -1.8, -.8), (max(x * 4.5, x * 5.1), .4, -.2), "gold")
        B("helm", (min(x * 4.3, x * 5.3), .3, -1), (max(x * 4.3, x * 5.3), 1.4, 0), "gale", (("x", 45),))
    for i, (x, a, ln) in enumerate(((0, -58, 17), (-1.9, -66, 16), (1.9, -66, 16), (-3.4, -78, 15), (3.4, -78, 15), (-1, -92, 14), (1, -92, 14))):
        plume(s, "helm", (x, -8.4 + i * .3, .6 + i * .5), ln, 2.6, a, ("jade", "jade", "mist") if i % 2 else ("jade", "mist", "mist"), "x", bend=-9)
    B("crest", (-4.4, -7.6, -4.8), (4.4, -6.7, -4.2), "gold")
    B("crest", (-1.2, -8.5, -5.3), (1.2, -6.1, -4.4), "gold", (("z", 45),))
    B("crest", (-.7, -8, -5.8), (.7, -6.6, -4.9), "gale", (("z", 45),))
    for k in (-2, -1, 1, 2): plume(s, "crest", (k * 1.3, -7.6, -4.6), 5.6 - abs(k), 1.5, k * 24, ("mist",), bend=k * 2)
    plume(s, "crest", (0, -8.6, -4.6), 7, 1.8, 0, ("jade", "mist"), eye=True, bend=0)
    for k in range(3): plume(s, "ears_l", (4.7, -5 + k * 1.2, .6), 8.5 - k * 1.4, 1.9, 0, ("jade", "mist", "mist"), r=(("x", -48 - k * 24), ("y", 26)), bend=0)
    # ---- body: slim plate, a jewelled collar, strings of gold
    for x in (-1, 1):
        a, b = sorted((x * .2, x * 4.4))
        B("chest", (a, .8, -2.9), (b, 5.2, -1.9), "jade", (("y", x * 7),), (0, 3, -2.4), trim="gold")
        a, b = sorted((x * 3.9, x * 4.5))
        B("chest", (a, 1, -2.2), (b, 8.8, 2.2), "jade")
        for k in range(3): Z("chest", [(x * 4.2, 1.6 + k * 1.5), (x * 2.2, 3 + k * 1.7), (0, 3.7 + k * 1.8)], -3.1 - k * .1, .32, "gold")
    B("chest", (-3.4, 5.4, -2.5), (3.4, 9.2, -1.9), "mist", trim="gold")
    B("chest", (-4.5, .2, 1.9), (4.5, 9.2, 2.6), "jade", trim="gold", back=SWIRL)
    B("chest", (-4.3, -.9, -2.8), (4.3, .5, 2.8), "gold")
    for k in range(-2, 3): B("chest", (k * 1.5 - .55, .2 + (2 - abs(k)) * .35, -3.7), (k * 1.5 + .55, 1.5 + (2 - abs(k)) * .35, -2.8), "gale" if k % 2 == 0 else "mist", (("z", 45),))
    B("chest", (-1.1, 3.2, -4), (1.1, 5.4, -2.8), "gold", (("z", 45),))
    B("chest", (-.7, 3.6, -4.5), (.7, 5, -3.4), "gale", (("z", 45),))
    for x in (-1, 1):
        for k in range(3): plume(s, "chest", (x * (2.6 + k * .7), .4, 2.4), 7 - k, 2.2, x * (30 + k * 24), ("mist", "mist", "jade"), bend=x * 3)
    B("belt", (-4.4, 9.4, -2.7), (4.4, 10.8, 2.7), "gold")
    B("belt", (-1, 9.1, -3.5), (1, 11.1, -2.5), "gale", (("z", 45),))
    B("belt", (-1.3, 10.6, -2.9), (1.3, 19.6, -2.5), "mist", trim="gold")
    for x in (-1, 1):
        for k in range(4): plume(s, "belt", (x * (1.9 + k * .75), 10.6, -2.6 + k * 1.5), 11 - k * .8, 2.7, 180 - x * (7 + k * 5), ("jade", "mist", "mist") if k % 2 else ("mist", "jade", "mist"), bend=-x * 2)
        for k in range(2): B("belt", (min(x * (1.8 + k * 1.6), x * (2.3 + k * 1.6)), 10.6, -3), (max(x * (1.8 + k * 1.6), x * (2.3 + k * 1.6)), 13 + k, -2.7), "gold")
    for x in (-2.8, 0, 2.8): plume(s, "belt", (x, 10.4, 2.6 + abs(x) * .1), 13.4 - abs(x) * .4, 3.6, 180 - x * 2.4, ("jade", "mist", "mist"), eye=True, bend=0)
    # ---- the left arm
    B("pauldron_l", (-1.3, -3, -2.7), (3.6, -1, 2.7), "jade", (("z", 9),), (0, -2, 0), trim="gold")
    for k in range(3): plume(s, "pauldron_l", (1.6, -2.4 + k * .5, -1.7 + k * 1.7), 6.4 - k * .4, 2.7, 102 + k * 9, ("jade", "mist", "mist"), bend=9)
    B("pauldron_l", (.4, -3.6, -1), (2.4, -2.2, 1), "gold")
    B("pauldron_l", (.9, -4.2, -.5), (1.9, -3.2, .5), "gale", (("y", 45),))
    for y in (3.6, 5.4, 7.4): B("vambrace_l", (-1.4, y, -2.4), (3.4, y + .8, 2.4), "gold")
    B("vambrace_l", (-1.2, 4, -2.2), (3.2, 8, 2.2), "jade")
    for k in range(3): plume(s, "vambrace_l", (3, 7.4 - k * 1.2, -.9 + k * .9), 5.6 - k * .6, 1.8, 34 + k * 10, ("jade", "mist"), bend=5)
    B("gauntlet_l", (-1.4, 8.8, -2.3), (3.4, 10.4, 2.3), "mist", trim="gold")
    for k in range(4): B("gauntlet_l", (2.3, 10.1, -2 + k * 1.15), (3.1, 11.4, -1.3 + k * 1.15), "gold")
    # ---- the left leg: winged heels
    B("greave_l", (-2.3, 6.2, -2.5), (2.3, 10.4, 2.4), "jade", trim="gold")
    B("greave_l", (-.9, 5, -3.1), (.9, 6.8, -2.3), "gale", (("z", 45),))
    B("greave_l", (-2.3, 2, -2.3), (2.4, 3, 2.3), "gold")
    B("greave_l", (-2.4, 10.4, -3), (2.4, 12.1, 2.5), "mist", trim="gold")
    for k in range(3): plume(s, "greave_l", (2.2, 10.8 - k * .9, 1), 5.6 - k * .8, 1.7, 40 + k * 8, ("jade", "mist"), r=(("y", 34),), bend=4)
    # ---- one loose wing feather, its root at the origin, pointing up
    plume(s, "feather", (0, 0, 0), 21, 4.2, 0, ("jade", "jade", "jade", "mist"), eye=True, bend=3, prof=(.45, .85, 1, .9, .62, .3))
    B("feather", (-.45, -.8, -.45), (.45, 1.6, .45), "gold")
    # ---- the knot of wind the feathers turn round: a gold spiral with a gem
    for k in range(20):
        a, r = k * 27, 1.6 + k * .2
        B("backdrop", (-.5 - k * .03, -r - .35, -.35), (.5 + k * .03, -r + .35, .35), "gold", (("z", a),), (0, 0, 0))
    B("backdrop", (-1.1, -1.1, -.8), (1.1, 1.1, .8), "gale", (("z", 45),))
    s.slim("chest", (-4, 4), None, (-2, 2), .55)
    s.slim("belt", (-4, 4), None, (-2, 2), .6)
    for p in ("gauntlet_l", "greave_l"): s.slim(p, (-2, 3), None, (-2, 2), .8)
    for p in ("pauldron", "vambrace", "gauntlet", "greave", "ears"): s.mirror(p + "_l", p + "_r")
    s.pieces["ears"] = s.pieces.pop("ears_l") + s.pieces.pop("ears_r")
