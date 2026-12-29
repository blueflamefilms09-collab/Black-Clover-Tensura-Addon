"""Belial's second look, after Magi and the owner's notes (docs/belial_rework.md): long white hair swept back with dragon bones in it, two more eyes on the forehead, four arms, jagged black wings, gold jewelry, pale blue light.
From his picture: a cage of ribs over black, a spine down the back, shoulder skulls with horns, hands and feet of bone, a tail of vertebrae."""
import math
from djinn_blocky_parts import foot, frame, hand, locks, mirror, ring, stone


def skull(s, piece, at, k=1.0, x=1):
    """A small dragon skull looking outward: brow, jaw, teeth, a lit eye, two horns."""
    B = s.box; X, Y, Z = at; q = lambda a, b, m, r=(): B(piece, (min(X + x * a[0] * k, X + x * b[0] * k), Y + a[1] * k, Z + a[2] * k), (max(X + x * a[0] * k, X + x * b[0] * k), Y + b[1] * k, Z + b[2] * k), m, r, at)
    q((-1.4, -1.6, -2.4), (2.4, 1, 2.4), "skull"); q((2, -.8, -1.7), (5, .8, 1.7), "skull"); q((-.6, 1, -1.6), (4.4, 1.8, 1.6), "skull", (("z", x * 10),))
    for z in (-1, 1): q((1, -.9, min(z * 1.6, z * 2.7)), (2.2, .1, max(z * 1.6, z * 2.7)), "hollow"); s.limb(piece, [(X - x * .6 * k, Y - 1.2 * k, Z + z * 1.9 * k), (X - x * 1.6 * k, Y - 3.4 * k, Z + z * 2.7 * k), (X - x * .6 * k, Y - 5.6 * k, Z + z * 3 * k)], [1.3 * k, .8 * k], ["skull", "claw"])
    for z in (-1.1, 0, 1.1): q((3.9, .6, z - .25), (4.5, 1.5, z + .25), "claw")


def build(s):
    B, L, P = s.box, s.limb, s.spire
    frame(B, "snow", "skull"); locks(s, "snow", 21, wide=4.8, tip="snow", n=7)
    for x in (-1, 1): L("helm", [(x * 4.6, -5, -2), (x * 5.1, 1, -2.6), (x * 4.6, 7, -3)], [1.5, 1.4, .9], ["snow"], .7)
    B("crest", (-4.7, -7.9, -5), (4.7, -6.6, -4.2), "skull"); stone(B, "crest", (0, -8.4, -5.1), 1.2, "hollow", "gold")
    for x in (-1, 1): B("crest", (min(x * 1.2, x * 3.2), -7, -5.4), (max(x * 1.2, x * 3.2), -5.9, -4.3), "dread", (("z", x * -10),)); B("crest", (min(x * 1.6, x * 2.8), -6.8, -5.6), (max(x * 1.6, x * 2.8), -6.1, -4.5), "hollow", (("z", x * -10),)); B("crest", (min(x * .3, x * 4), -6.2, -4.7), (max(x * .3, x * 4), -5.2, -4.2), "snow")
    for x in (-1, 1):
        a, b = sorted((x * 3.8, x * 4.7)); B("helm", (a, -7, -4.8), (b, -2, .6), "skull"); s.box("helm", (min(x * 2.6, x * 3.8), -2.6, -4.9), (max(x * 2.6, x * 3.8), -1.6, -4.2), "claw", (("z", x * 30),))
        for k in range(3): P("crest", (x * (1.2 + k * 1.3), -7.6, -4.4), 5.4 - k * .9, 1.7, x * (12 + k * 20), ("snow", "snow", "skull"), bend=x * 8, n=3)
    for k in range(4): P("helm", (0, -8.6 + k * .7, -2 + k * 2), 3.6 - k * .4, 1.6, 0, ("skull", "claw"), bend=0, n=2)
    for k, (p, w) in enumerate((([(3.8, -7.4, .4), (6.6, -9.4, 1.6), (7.8, -13, 3), (7, -16.4, 5)], 2.2), ([(4.4, -5, 1), (7.4, -5, 2.4), (9.4, -7, 4)], 1.5))): L("horn_l", p, [w, w * .8, w * .5], ["skull", "skull", "claw"])
    # ---- ribs over black
    B("chest", (-4.1, .4, -2.3), (4.1, 9.4, 2.4), "dread"); B("chest", (-.7, .8, -3.2), (.7, 7.4, -2.2), "skull")
    for x in (-1, 1):
        B("chest", (min(x * .3, x * 4.5), -.6, -2.8), (max(x * .3, x * 4.5), .7, -2), "skull", (("z", x * -8),), (0, 0, -2.4))
        for k in range(5): w = 4.5 - (k > 2) * (k - 2) * .55; L("chest", [(x * .5, 1.5 + k * 1.35, -2.9), (x * w * .75, 1.2 + k * 1.4, -2.9), (x * (w + .15), 1.9 + k * 1.4, -1.4), (x * (w + .1), 1.6 + k * 1.4, 1.6), (x * .8, .9 + k * 1.4, 2.8)], [.95, .95, .9, .8], ["skull"], .8)
    for k in range(7): B("chest", (-.95, .2 + k * 1.35, 2.3), (.95, 1.3 + k * 1.35, 3.5), "skull"); P("chest", (0, .8 + k * 1.35, 3.4), 1.6, .8, 24, ("claw",), bend=0, n=1) if k % 2 else None
    stone(B, "chest", (0, 3.2, -3.5), 1.6, "hollow", "skull")
    B("belt", (-4.4, 9.3, -2.4), (4.4, 10.8, 2.4), "skull"); stone(B, "belt", (0, 10, -2.9), 1.6, "hollow", "gold"); s.bolt("belt", [(-4.2, 10.8), (-1.6, 12.6), (1.6, 12.6), (4.2, 10.8)], -3.4, .5, "gold"); B("belt", (-1.2, 11.2, -2.9), (1.2, 19, -2.45), "dread", trim="gold")
    for x in (-1, 1):
        for k in range(3): L("belt", [(x * (1.8 + k * 1.3), 10.4, -2.7 + k * .9), (x * (2.8 + k * 1.2), 13, -3.2 + k * 1.1), (x * (2.8 + k * 1), 16.2 - k, -3 + k * 1.2)], [1.3, .8], ["skull", "claw"], .7)
        for a, b, z0, z1, ln, r in ((1.3, 4.6, -2.75, -2.3, 9, (("x", -3), ("z", -x * 5))), (4.3, 4.75, -2.4, 2.4, 9.6, (("z", -x * 7),)), (.1, 4.6, 2.4, 2.85, 11, (("x", 6), ("z", -x * 3)))): a, b = sorted((x * a, x * b)); B("belt", (a, 10.7, z0), (b, 10.7 + ln, z1), "dread", r, (x * 2, 11, 0), trim="gold")
    L("chest", [(-4.2, .8, -3), (-2, 2.2, -3.6), (2, 2.2, -3.6), (4.2, .8, -3)], [.6], ["gold"], .6)
    # ---- the second pair of arms, bare bone, hooked hands (DjinnArmorLayer hangs them at the flanks)
    for q, c in ((1, "l"), (-1, "r")):
        p = "arm2_" + c; B(p, (-1.4, -1.4, -1.4), (1.4, 1.4, 1.4), "skull"); L(p, [(0, 0, 0), (q * .6, 5, 0)], [1.9], ["skull"], .8); ring(B, p, q * .3 - 1.1, q * .3 + 1.1, -1.1, 1.1, 2.4, 1, "gold", .2)
        B(p, (q * .6 - 1.2, 4.2, -1.2), (q * .6 + 1.2, 6.4, 1.2), "skull"); L(p, [(q * .3, 5.4, 0), (q * .1, 8, -1.6), (q * -.3, 11, -3)], [1.4, 1.3], ["skull"]); L(p, [(q * 1.2, 5.4, .4), (q * 1, 8, -1), (q * .5, 11, -2.4)], [1, .9], ["skull"]); B(p, (q * .1 - 1.5, 10.4, -4.4), (q * .1 + 1.5, 12.4, -1.8), "skull")
        for k in range(4): x = q * .1 - 1.3 + k * .87; L(p, [(x, 12, -3.4), (x * 1.3, 13.8, -4.6), (x * 1.2, 15.4, -4.2)], [.85, .6], ["skull", "claw"])
    # ---- arms and legs of bone
    B("pauldron_l", (-1.3, -2.8, -2.4), (3.3, -.6, 2.4), "dread"); skull(s, "pauldron_l", (1.8, -2.2, 0), 1.05); L("pauldron_l", [(3, -.4, -2.4), (3.7, 1, 0), (3, -.4, 2.4)], [.8, .8], ["skull"], .8)
    for y in (2.4, 4.2): ring(B, "vambrace_l", -1.1, 3.1, -2.1, 2.1, y, 1.9, "dread", .1)
    for z in (-1.3, 1.3): L("vambrace_l", [(3.2, 3.4, z), (3.5, 5.6, z), (3.1, 8, z)], [1.2, 1.1], ["skull"])
    for k in range(3): ring(B, "vambrace_l", -1.4, 3.3, -2.3, 2.3, 3.2 + k * 1.7, .8, "skull", .3)
    P("vambrace_l", (3.5, 4.4, 0), 4.8, 1.7, 26, ("skull", "claw"), bend=0, n=3); hand(B, "skull", "claw", "dread", 1.4)
    for y in (1.4, 3.2, 6.6, 8.3): ring(B, "greave_l", -2.1, 2.1, -2.15, 2.15, y, 1.8, "dread", .1)
    for x in (-1.2, 1.2): B("greave_l", (x - .55, 6.4, -3), (x + .55, 10.2, -2.1), "skull"); B("greave_l", (x - .7, 1, -2.8), (x + .7, 4.6, -2.1), "skull")
    B("greave_l", (-1.9, 4.6, -3.3), (1.9, 6.6, 2.5), "skull"); P("greave_l", (0, 5.4, -3), 3.4, 1.8, 0, ("skull", "claw"), bend=0, n=2)
    for k in range(3): B("greave_l", (-2.4, 7.2 + k * 1.1, -2.5), (2.4, 7.8 + k * 1.1, 2.5), "skull")
    foot(B, "skull", "claw", "dread", 1.5)
    # ---- the wing: arm bones, three fingers, torn skin between them
    L("wing_in_l", [(0, 0, 0), (5.6, -1, .2), (11.4, 0, 0)], [2, 1.7], ["skull"]); B("wing_in_l", (4.8, -2.2, -1.2), (6.8, .4, 1.4), "skull", (("z", 20),))
    for k, h in enumerate((7.4, 9.4, 8.2, 10.4, 9)): B("wing_in_l", (.8 + k * 2.1, -.4, -.12 + (k % 2) * .1), (3 + k * 2.1, h, .12 + (k % 2) * .1), "dread")
    B("wing_out_l", (-1.4, -1.4, -1.1), (1.4, 1.4, 1.1), "skull"); P("wing_out_l", (0, -1, 0), 4, 1.5, -12, ("skull", "claw"), bend=0, n=2); tips = []
    for k, (a, ln) in enumerate(((96, 16), (124, 15), (152, 13), (180, 11))):
        q = math.radians(a); bend = lambda t: (math.sin(q) * ln * t, -math.cos(q) * ln * t + math.sin(t * math.pi) * -.9, 0); L("wing_out_l", [bend(t) for t in (0, .35, .7, 1)], [1.3, 1, .7], ["skull", "skull", "claw"], .8); tips.append((a, ln))
    for k in range(3):
        (a, p), (b, r) = tips[k], tips[k + 1]
        for i, f in enumerate((.86, .7, .74, .82)): ang = a + (b - a) * (i + .5) / 4; w = min(p, r) * f * math.tan(math.radians((b - a) / 8)) * 1.15; B("wing_out_l", (-w, -min(p, r) * f, -.1 + (i % 2) * .08), (w, -.6, .1 + (i % 2) * .08), "dread", (("z", ang),), (0, 0, 0))
    B("tail_seg", (-1, -1, -.6), (1, 1, 6.2), "skull"); B("tail_seg", (-1.7, -1.5, 1), (1.7, 1.5, 3.4), "skull"); P("tail_seg", (0, -1.3, 2.2), 2.6, 1.2, 0, ("claw",), bend=0, n=1)
    for x in (-1, 1): L("tail_seg", [(x * 1.5, 0, 2.2), (x * 3.2, .6, 3.4)], [.9], ["claw"], .7)
    B("tail_tip", (-1.2, -1.2, -1), (1.2, 1.2, 5), "skull")
    for a, ln in ((0, 12), (-30, 8), (30, 8)): q = math.radians(a); L("tail_tip", [(0, 0, 3), (math.sin(q) * ln * .6, 0, 3 + ln * .5), (math.sin(q) * ln * .6, 0, 3 + ln)], [2.2, 1.3], ["skull", "claw"], .5)
    mirror(s, "horn", "wing_in", "wing_out")


HELD = 2.2, 9


def weapon(s):
    """His scythe (Belior Goldoreza): a great pale blade swung out of a dragon's skull, a dark shaft of vertebrae."""
    B, L = s.box, s.limb; P = [(1.6, -20, 0), (-4, -22.6, 0), (-9.4, -21.8, 0), (-14, -18, 0), (-16.6, -12.6, 0)]
    for i, w in enumerate((5.2, 4.8, 3.9, 2.2)): p = P[i:i + 2]; L("weapon", p, [w], ["pearl"], .3); L("weapon", [(a, b + w * .5, c) for a, b, c in p], [w * .3], ["silver"], .5); L("weapon", [(a, b - w * .1, c) for a, b, c in p], [.5], ["hollow"], 3.6)
    skull(s, "weapon", (1.4, -18.6, 0), 1.0); B("weapon", (-1.3, -19.6, -1.3), (1.3, -15, 1.3), "skull")
    for k in range(9): B("weapon", (-.75, -15 + k * 4, -.75), (.75, -11.4 + k * 4, .75), "dread"); B("weapon", (-1.15, -12.2 + k * 4, -1.15), (1.15, -11 + k * 4, 1.15), "skull")
    for k in (1, 7): s.spire("weapon", (.8, -11.6 + k * 4, 0), 2.6, 1.1, 60, ("skull", "claw"), bend=0, n=2)
    s.spire("weapon", (0, 20.6, 0), 4.2, 1.9, 180, ("skull", "claw"), bend=0, n=3)
