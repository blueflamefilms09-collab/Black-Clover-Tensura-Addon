"""Zepar, the vain imp of sound: heavy wine-red plate with a round belly gong, bone horns, bat wings, a great gong on his back. Kept from the old set: the bone horns, the closed red helm, the block-heavy boots, the wide shoulders.
He is the one of these four with real wings: the English wiki gives him horns, bat wings, a pot belly and a mischievous smile."""
import math

GRIN = ["w.........w", "ww.......ww", ".wwwwwwwww.", "..w.w.w.w.."]


def disc(s, piece, at, r, d, mat, rim, n=12, boss="boom"):
    """A round gong facing -z: overlapping bars make the disc, a ring of bars the rim, a boss in the middle."""
    x, y, z = at
    for k in range(n // 2): s.box(piece, (x - r * math.tan(math.pi / n) - .1, y - r, z - d / 2 + k * .02), (x + r * math.tan(math.pi / n) + .1, y + r, z + d / 2 - k * .02), mat, (("z", k * 360 / n),), at)
    for k in range(n): s.box(piece, (x - r * math.tan(math.pi / n) - .2, y - r - .45, z - d * .8), (x + r * math.tan(math.pi / n) + .2, y - r + .45, z + d * .8), rim, (("z", k * 360 / n),), at)
    s.box(piece, (x - r * .3, y - r * .3, z - d * 1.3), (x + r * .3, y + r * .3, z + d * .6), rim, (("z", 45),))
    s.box(piece, (x - r * .17, y - r * .17, z - d * 1.7), (x + r * .17, y + r * .17, z), boss, (("z", 45),))


def build(s):
    B, Z, F = s.box, s.bolt, s.spire
    # ---- head: a hood helm with a jester's grin on the back of it, the face stays free
    B("helm", (-4.7, -9, -4.6), (4.7, -7, 4.7), "wine", trim="gold")
    B("helm", (-4.7, -7.2, 3.9), (4.7, -.4, 4.9), "wine", trim="gold", back=GRIN)
    for x in (-1, 1):
        a, b = sorted((x * 4, x * 4.9))
        B("helm", (a, -7.2, -2), (b, -.8, 4.2), "wine", trim="gold")
        B("helm", (a, -3, -4.7), (b, .6, -1.8), "gold")
        for k in range(2): F("helm", (x * 4.6, -4.4 + k * 1.3, .8 + k), 5.6 - k * 1.8, 1.7 - k * .4, x * (74 + k * 12), ("hide", "wine"), bend=x * -5, n=3)          # pointed ears
    B("helm", (-3.6, -.6, -4.8), (3.6, .8, -3.8), "bone")
    for k in range(4): B("helm", (-3 + k * 1.7, -1.6, -4.9), (-2 + k * 1.7, -.4, -4.2), "bone")                       # the lower teeth of the grin
    B("crest", (-4.6, -7.9, -5), (4.6, -6.5, -4.2), "gold")
    disc(s, "crest", (0, -7.6, -5.2), 1.9, .6, "gold", "wine", 8)
    for k in (-2, -1, 1, 2): F("crest", (k * 1.5, -8.2, -4.6), 3.6 - abs(k) * .5, 1.2, k * 14, ("gold", "bone"), bend=0, n=2)
    h = [(3.6, -8.2), (6.6, -10), (8.8, -13), (8.9, -16.6), (6.9, -19.4)]
    for i, k in enumerate((2.8, 2.3, 1.7, 1)):
        Z("horn_l", h[i:i + 2], 0, k, "bone")
        if i < 3: Z("horn_l", [h[i + 1], tuple(h[i + 1][j] + (h[i + 1][j] - h[i][j]) * .12 for j in (0, 1))], 0, k + .3, "gold")
    # ---- body: broad chest, the belly is a gong
    for x in (-1, 1):
        a, b = sorted((x * .1, x * 4.7))
        B("chest", (a, .3, -3.6), (b, 4.6, -1.9), "wine", (("y", x * 9),), (0, 3, -2.6), trim="gold")
        a, b = sorted((x * 3.9, x * 4.8))
        B("chest", (a, .8, -2.5), (b, 9, 2.5), "hide")
        for k in range(2): F("chest", (x * (2.4 + k * 1.3), .4, 2.6), 3.4 - k, 1.3, x * (12 + k * 14), ("gold", "bone"), bend=0, n=2)
    B("chest", (-4.2, 4.4, -3), (4.2, 9.6, -1.9), "hide")
    disc(s, "chest", (0, 6.6, -3.5), 3, .7, "gold", "wine", 12)
    B("chest", (-4.7, .2, 1.9), (4.7, 9.4, 3), "wine", trim="gold")
    B("chest", (-4.6, -1.1, -3.2), (4.6, .6, 3.2), "gold", trim="wine")
    B("belt", (-4.7, 9.6, -2.9), (4.7, 11.4, 2.9), "wine", trim="gold")
    B("belt", (-2.2, 10.8, -3.2), (2.2, 16, -2.6), "hide", trim="gold", front=["..g..", ".g.g.", "g.G.g", ".g.g.", "..g.."])
    for x in (-1, 1):
        a, b = sorted((x * 2, x * 5.2))
        for k in range(2): B("belt", (a, 10.8 + k * 2.8, -2.9 + k * .3), (b, 14 + k * 2.8, 2.6 - k * .3), ("wine", "hide")[k], (("z", -x * (11 - k * 2)),), (x * 3.4, 11, 0), trim="gold")
        B("belt", (x * 2.6 - .7, 11.6, -3.9), (x * 2.6 + .7, 13.2, -2.8), "gold")                         # two bells on the belt
        B("belt", (x * 2.6 - .3, 13, -3.6), (x * 2.6 + .3, 13.8, -3), "boom")
    B("belt", (-3.4, 11, 2.7), (3.4, 18.6, 3.3), "hide", (("x", 6),), (0, 11, 3), trim="gold")
    for k in range(6): B("tail", (-.7 + k * .08, k * 3 - .2, -.7 + k * .08), (.7 - k * .08, k * 3 + 3, .7 - k * .08), "hide", (("x", 0),))
    B("tail", (-1.6, 17.4, -.3), (1.6, 20.6, .3), "wine", (("z", 45),))
    # ---- the left arm: shoulders like two war drums
    B("pauldron_l", (-1.5, -4, -3.3), (4.2, -.6, 3.3), "wine", (("z", 9),), (0, -2, 0), trim="gold")
    B("pauldron_l", (1.2, -2, -3), (4.7, 1.8, 3), "hide", (("z", 13),), (2, -1, 0), trim="gold")
    B("pauldron_l", (3.4, -3.2, -2.2), (5.4, .6, 2.2), "bone", (("z", 13),), (2, -1, 0), trim="gold")
    B("pauldron_l", (4.8, -2, -1), (5.9, -.4, 1), "boom", (("z", 13),), (2, -1, 0))
    for z in (-1.8, 1.8): F("pauldron_l", (1.4, -3.9, z), 4.2, 1.5, 14, ("gold", "bone"), bend=6, n=3)
    B("vambrace_l", (-1.6, 3.6, -2.6), (3.6, 8, 2.6), "wine", trim="gold")
    for k in range(3): B("vambrace_l", (-1.8, 4.2 + k * 1.4, -2.8), (3.8, 4.7 + k * 1.4, 2.8), "gold")
    B("vambrace_l", (3.4, 4, -1.3), (4.6, 7.4, 1.3), "bone")
    B("gauntlet_l", (-1.8, 8.2, -2.8), (3.8, 10.8, 2.8), "wine", trim="gold")
    for k in range(4): B("gauntlet_l", (2.4, 10.4, -2.4 + k * 1.3), (3.8, 11.8, -1.4 + k * 1.3), "bone")
    # ---- the left leg: heavy hooves
    B("greave_l", (-2.5, 1.4, -2.7), (2.7, 5, 1.6), "wine", trim="gold")
    B("greave_l", (-2.5, 6, -2.8), (2.6, 10.4, 2.7), "hide", trim="gold")
    B("greave_l", (-1.5, 4.6, -3.8), (1.5, 7, -2.5), "gold")
    B("greave_l", (-.7, 5.2, -4.3), (.7, 6.4, -3.4), "boom", (("z", 45),))
    B("greave_l", (-2.8, 9.8, -3.8), (2.8, 12.2, 2.9), "wine", trim="gold")
    for x in (-1.5, 1.5): B("greave_l", (x - 1.1, 10.6, -5), (x + 1.1, 12.2, -3.6), "bone")
    # ---- bat wings: a claw at the wrist, thin skin between the fingers
    B("wing_in_l", (-.8, -1.2, -1.1), (11.4, 1, 1.1), "wine")
    for x in (.4, 5.2, 10): B("wing_in_l", (x - .4, -1.5, -1.4), (x + 1, 1.3, 1.4), "gold")
    for k in range(5): B("wing_in_l", (.8 + k * 2.1, .8, -.13), (3 + k * 2.1, 8.4 - abs(k - 1) * .5 + k * .9, .13), ("hide", "wine")[k % 2])
    F("wing_out_l", (0, -1, 0), 5, 1.6, -18, ("gold", "bone"), bend=-8, n=3)
    B("wing_out_l", (-1.2, -1.4, -1.4), (1.6, 1.6, 1.4), "gold")
    s.fan("wing_out_l", (0, 0, 0), (0, 30, 60, 90), (15, 19, 22.5, 24), "wine", ("hide", "wine", "hide", "wine"), .95, 1.2, "bone")
    # ---- the great gong
    disc(s, "backdrop", (0, 0, 0), 8.6, .8, "gold", "wine", 16)
    for k in range(16): B("backdrop", (-.4, -6.4, -.75), (.4, -5.2, .75), "wine", (("z", k * 22.5),), (0, 0, 0))
    for k in range(8): B("backdrop", (-.7, -10.4, -1), (.7, -8.8, 1), "bone", (("z", k * 45 + 22.5),), (0, 0, 0))
    s.slim("chest", (-4, 4), None, (-2, 2), .55)
    s.slim("belt", (-4, 4), None, (-2, 2), .5)
    s.slim("helm", (-4, 4), None, (-4, 4), .7)
    s.slim("pauldron_l", (-1, 3), None, (-2, 2), .7)
    for p in ("vambrace_l", "gauntlet_l"): s.slim(p, (-1, 3), None, (-2, 2), .5)
    s.slim("greave_l", (-2, 2), None, (-2, 2), .55)
    for p in ("horn", "pauldron", "vambrace", "gauntlet", "greave", "wing_in", "wing_out"): s.mirror(p + "_l", p + "_r")
