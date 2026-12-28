"""Baal, Lord of Thunder: navy plate, gold rims, white bolts. Kept from the old set: the gold crescent horns, the bolt gem, the feather-blade wings, the clawed gauntlets, the great ring. The ring is now a wheel
of eight thunder drums (our own idea)."""
import math

STAR = ["...g...", ".g.G.g.", "..GwG..", "gGwwwGg", "..GwG..", ".g.G.g.", "...g..."]
BOLT = ["...w", "..w.", ".ww.", "ww..", ".www", "..w.", ".w..", "w..."]


def build(s):
    B, Z = s.box, s.bolt
    # ---- head (the face stays free)
    B("helm", (-4.7, -9.2, -4.7), (4.7, -7.2, 4.7), "navy", trim="gold")
    B("helm", (-1.2, -10.6, -5.2), (1.2, -8.2, 3.6), "gold")
    for k in range(4): B("helm", (-1, -11.4 - k * .5, -2.4 + k * 2.3), (1, -9.2, .4 + k * 2.3), "navy" if k % 2 else "iron", (("x", -24 - k * 7),))
    B("helm", (-4.8, -7.4, 3.9), (4.8, -.6, 5), "navy", trim="gold", back=BOLT)
    for x in (-1, 1):
        a, b = sorted((x * 4.1, x * 5))
        B("helm", (a, -7.4, -1.4), (b, -1.6, 4.4), "navy")
        B("helm", (a, -4.6, -4.7), (b + .1, .4, -2.2), "gold")
        B("helm", (a - .1, -7.6, -4.8), (b + .1, -4.4, -3), "iron")
    B("crest", (-4.6, -7.9, -5), (4.6, -6.5, -4.2), "gold")
    B("crest", (-1.5, -9.6, -5.7), (1.5, -5.6, -4.6), "gold", (("z", 45),))
    B("crest", (-.8, -8.4, -6.2), (.8, -6.8, -5.2), "bolt", (("z", 45),))
    for x in (-1, 1): Z("crest", [(x * 2, -8.6), (x * 3, -10.4), (x * 2.5, -10.9), (x * 3.7, -13)], -5, .55)
    Z("crest", [(0, -10.2), (.8, -12), (-.4, -12.6), (.5, -15)], -5.1, .65)
    pts, sizes = [(4.2, -7.4), (7.4, -8), (9.4, -10.4), (9.6, -13.4), (8, -16), (6.2, -17.6)], (2, 1.8, 1.5, 1.2, .8)
    for i, k in enumerate(sizes): Z("horn_l", pts[i:i + 2], 0, k, "iron" if i == 0 else "gold")
    Z("horn_l", [(6.2, -17.6), (5.2, -18.4)], 0, .8)
    B("horn_l", (4.1, -8.6, -1.3), (5, -6.2, 1.3), "gold")
    for k in range(3): B("ears_l", (4.8, -6.4 + k * 1.5, -.4), (6, -5.2 + k * 1.5, 6 - k * 1.3), ("gold", "navy", "iron")[k], (("y", -28), ("x", 14 - k * 10)), (5, -5, 0))
    # ---- body
    for x in (-1, 1):
        a, b = sorted((x * .1, x * 4.7))
        B("chest", (a, .4, -3.5), (b, 5.6, -1.9), "navy", (("y", x * 9),), (0, 3, -2.6), trim="gold")
        a, b = sorted((x * .3, x * 3.8))
        for k in range(2): B("chest", (a, 5.9 + k * 1.9, -2.9), (b, 7.6 + k * 1.9, -1.9), "iron")
        a, b = sorted((x * 3.9, x * 4.7))
        B("chest", (a, 1, -2.4), (b, 8.6, 2.4), "iron")
    B("chest", (-4.7, .2, 1.9), (4.7, 9.4, 3), "navy", trim="gold", back=BOLT)
    B("chest", (-4.4, -1.1, -3.2), (4.4, .6, 3), "iron", trim="gold")
    B("chest", (-3.4, -1.3, -3.6), (3.4, -.5, -3), "gold")
    B("chest", (-1.7, 1.4, -4.4), (1.7, 4.8, -3.2), "gold", (("z", 45),))
    B("chest", (-1.1, 2, -5.5), (1.1, 4.2, -4), "bolt", (("z", 45),))
    B("belt", (-4.6, 9.2, -2.9), (4.6, 11.2, 2.9), "gold")
    B("belt", (-2, 8.7, -3.7), (2, 11.7, -2.7), "iron", trim="gold")
    B("belt", (-.8, 9.4, -4.2), (.8, 11, -3.2), "bolt", (("z", 45),))
    B("belt", (-1.4, 11.4, -3.2), (1.4, 17, -2.6), "cloth", trim="gold")
    for x in (-1, 1):
        a, b = sorted((x * 2.2, x * 5.2))
        B("belt", (a, 10.8, -2.9), (b, 13.8, 2.4), "navy", (("z", -x * 9),), (x * 3.4, 11, 0), trim="gold")
    B("belt", (-3.6, 11, 2.6), (3.6, 21, 3.3), "cloth", (("x", 6),), (0, 11, 3), trim="gold", back=STAR)
    # ---- the left arm (x -1..3); the right one is its mirror
    B("pauldron_l", (-1.4, -3.6, -3), (4, -.8, 3), "navy", (("z", 10),), (0, -2, 0), trim="gold")
    B("pauldron_l", (.6, -1.2, -2.7), (4.3, 1.4, 2.7), "iron", (("z", 14),), (2, -1, 0), trim="gold")
    B("pauldron_l", (1.2, .8, -2.5), (4.1, 3, 2.5), "navy", (("z", 16),), (2, 1, 0), trim="gold")
    B("pauldron_l", (-1, -4.5, -1.2), (3, -3.2, 1.2), "iron", (("z", 10),), (0, -2, 0))
    B("pauldron_l", (1.6, -2.6, -3.5), (2.9, -1.3, -2.6), "bolt", (("z", 45),))
    Z("pauldron_l", [(2.4, -3.6), (3.6, -5.4), (3, -6), (4.8, -8.6)], 0, .6)
    B("vambrace_l", (-1.7, 3.9, -2.7), (3.7, 8, 2.7), "iron")
    B("vambrace_l", (-1.9, 7.2, -2.9), (3.9, 8.2, 2.9), "gold")
    B("vambrace_l", (3.3, 2.4, -1.6), (4.8, 7.4, 1.6), "navy", (("z", 7),), trim="gold")
    B("vambrace_l", (4.4, 3.4, -.4), (5.4, 6.4, .4), "bolt", (("z", 7),))
    B("gauntlet_l", (-1.6, 8.4, -2.6), (3.6, 10.6, 2.6), "navy", trim="gold")
    for k in range(4): B("gauntlet_l", (2.2, 10.2, -2.3 + k * 1.25), (3.4, 12.4, -1.4 + k * 1.25), "white", (("z", 8),))
    B("gauntlet_l", (2.7, 8.8, -1.9), (4.2, 10, 1.9), "iron")
    # ---- the left leg (x -2..2)
    B("greave_l", (-2.4, 1.6, -2.7), (2.6, 5, 1), "navy", trim="gold")
    B("greave_l", (-2.4, 6.4, -2.7), (2.5, 10.6, 2.6), "iron")
    B("greave_l", (-1.7, 6.6, -3.3), (1.7, 10.8, -2.4), "navy", trim="gold")
    B("greave_l", (-1.1, 4.6, -3.6), (1.1, 6.8, -2.4), "gold", (("z", 45),))
    B("greave_l", (-.5, 5.2, -4), (.5, 6.2, -3.4), "bolt", (("z", 45),))
    B("greave_l", (-2.6, 10.3, -3.5), (2.6, 12.2, 2.7), "navy", trim="gold")
    B("greave_l", (-1.7, 10.9, -4.5), (1.7, 12.2, -3.3), "gold")
    Z("greave_l", [(2.5, 10.4), (3.8, 8.8), (3.2, 8.2), (4.6, 5.8)], .6, .5)
    # ---- the wings: feather blades of three steps, hung along the bone (x outward, y down)
    def feather(piece, x, ang, ln, w, mat, spine):
        for k, (a, b, n) in enumerate(((0, .45, 1), (.4, .78, .78), (.74, 1, .42))):
            B(piece, (x - w * n / 2, a * ln, -.45 + k * .12), (x + w * n / 2, b * ln, .45 - k * .12), mat, (("z", ang),), (x, 0, 0), trim="gold" if k == 0 and spine else None)
        if spine: B(piece, (x - .3, .3 * ln, -.7), (x + .3, .9 * ln, .7), "bolt", (("z", ang),), (x, 0, 0))
    B("wing_in_l", (-.8, -1.4, -1.2), (11.6, 1, 1.2), "iron")
    for x in (.6, 5.4, 10.2): B("wing_in_l", (x - .6, -1.8, -1.5), (x + 1.2, 1.4, 1.5), "gold")
    for i in range(4): feather("wing_in_l", 1.6 + i * 2.7, 8 - i * 7, 6.5 + i * 1.7, 2.9, ("navy", "iron")[i % 2], False)
    B("wing_out_l", (-1, -1.6, -1.4), (3, 1.6, 1.4), "gold")
    B("wing_out_l", (1, -1.2, -1), (11, .8, 1), "iron")
    for i in range(6): feather("wing_out_l", .6 + i * 1.9, 4 - i * 17, 13 + 1.5 * i - (3 if i == 5 else 0), 3, ("navy", "iron")[i % 2], i % 2 == 0)
    # ---- the thunder wheel behind the back (16 bars, a gold inner ring, an eight-point star hub); the drums are one mesh drawn eight times
    for R, w, mat, n in ((14.6, 1.1, "iron", 16), (12.8, .6, "gold", 16)):
        for k in range(n):
            ln = R * math.tan(math.pi / n) + w * .35
            B("backdrop", (-ln, -R - w / 2, -w / 2), (ln, -R + w / 2, w / 2), mat, (("z", k * 360 / n),), (0, 0, 0))
    for k in range(8):
        B("backdrop", (-.3, -12.6, -.3), (.3, -3.2, .3), "gold", (("z", k * 45),), (0, 0, 0))
    B("backdrop", (-2.6, -2.6, -.8), (2.6, 2.6, .8), "gold")
    B("backdrop", (-2.6, -2.6, -.7), (2.6, 2.6, .7), "gold", (("z", 45),))
    B("backdrop", (-1.5, -1.5, -1.2), (1.5, 1.5, 1.2), "bolt")
    B("backdrop", (-1.9, -1.9, .8), (1.9, 1.9, 2.8), "iron", trim="gold")                                # the mount the wings hang on, behind the wheel
    B("drum", (-1.6, -16.2, -1.3), (1.6, -13, 1.3), "navy", trim="gold")
    B("drum", (-1.1, -15.7, -1.6), (1.1, -13.5, 1.6), "white")
    B("drum", (-.5, -15.1, -1.9), (.5, -14.1, 1.9), "bolt")
    Z("drum", [(0, -16.2), (.8, -17.5), (-.4, -18), (.3, -19.8)], 0, .5)
    # the owner, 2026-12-25: "too thick, the original was thin on the character", so the plates hug the limbs
    s.slim("chest", (-4, 4), (0, 12), (-2, 2), .26)
    s.slim("belt", (-4, 4), None, (-2, 2), .34)
    s.slim("helm", (-4, 4), (-8, 0), (-4, 4), .3)
    s.slim("crest", None, None, (-4, 4), .6)
    s.slim("pauldron_l", (-1, 3), (-2, 10), (-2, 2), .36)
    for p in ("vambrace_l", "gauntlet_l"): s.slim(p, (-1, 3), None, (-2, 2), .26)
    s.slim("greave_l", (-2, 2), None, (-2, 2), .26)
    for p in ("horn", "pauldron", "vambrace", "gauntlet", "greave", "wing_in", "wing_out", "ears"): s.mirror(p + "_l", p + "_r")
    s.pieces["ears"] = s.pieces.pop("ears_l") + s.pieces.pop("ears_r")
