"""Balam's second look, his own (not in Magi): the king with three heads. In the old books he has the heads of a bull, a man and a ram, and a serpent's tail: a bronze bull looks out over his right shoulder, a ram over his left, his own face stands between them under a crown of flame. Dark red and bronze; each head has a fire of its own."""
from djinn_blocky_parts import *


def flame(s, p, at, h, w, a=0, m=("rust", "ember", "ember")): s.spire(p, at, h, w, a, m, bend=6, n=3); s.spire(p, (at[0] + w * .5, at[1], at[2] + .3), h * .6, w * .7, a + 16, m, bend=-6, n=2); s.spire(p, (at[0] - w * .5, at[1], at[2] - .3), h * .7, w * .7, a - 16, m, bend=6, n=2)


def build(s):
    B, L, P = s.box, s.limb, s.spire; S = pair(B)
    frame(B, "red", "copper"); locks(s, "wolf", 11, wide=4.4, tip="ember", n=5); B("crest", (-4.9, -8.8, -5), (4.9, -7, 4.8), "copper", trim="gold"); stone(B, "crest", (0, -7.9, -5.2), 1.5, "ember")
    for k in range(-2, 3): B("crest", (k * 2 - .8, -10.4 - (2 - abs(k)) * .8, -4.9), (k * 2 + .8, -8.6, -3.9), "copper", trim="gold")
    for x, z, h in ((0, -1, 7.4), (-2.6, .8, 5.4), (2.6, .8, 5.4), (0, 2.8, 5)): flame(s, "crest", (x, -8.6, z), h, 2.2, x * 4)
    # ---- body: a mask of the sun on dark plates
    torso(s, "red", "copper", "char", side="char"); S("chest", (.2, -1.5, -3.3), (4.8, .9, 3.2), "copper", (("z", 9),), (0, 0, 0), trim="gold")
    for k in range(3): S("chest", (.3, 3.6 + k * 1.8, -3.3), (4.3 - k * .3, 5 + k * 1.8, -2.6), "copper" if k % 2 else "red", (("z", -9),), (0, 4 + k * 1.8, -3), trim="gold" if k == 0 else None)
    stone(B, "chest", (0, 2.6, -3.8), 1.8, "ember", "gold"); S("chest", (.9, 5.5, -3.55), (3.4, 5.85, -3.2), "ember", (("z", -9),), (0, 5.6, -3)); S("chest", (.9, 7.3, -3.45), (3, 7.65, -3.1), "ember", (("z", -9),), (0, 7.4, -3))
    skirt(s, "red", "copper", "char", "gold", 9.2, "ember", "gold")
    for k in range(3): S("belt", (1.8 + k, 10.9, -3.7 + k * .4), (3.6 + k, 15 + k * .9, -3.1 + k * .4), "copper", (("z", -6 - k * 4), ("x", -5)), (3, 10.9, -3), trim="gold")
    # ---- the left shoulder: the ram
    B("pauldron_l", (-1.4, -3, -2.9), (4, .4, 2.9), "red", (("z", 8),), trim="copper"); B("pauldron_l", (.2, -7.4, -2.8), (4.4, -2.6, 2.2), "copper", trim="gold"); B("pauldron_l", (.8, -6.2, -5.4), (3.8, -3, -2.6), "copper"); B("pauldron_l", (1.2, -5.4, -6.4), (3.4, -3.2, -5.2), "ram"); B("pauldron_l", (1.2, -2.9, -5.2), (3.4, -2.3, -2.8), "ram")
    for a, b in ((.9, 1.7), (2.9, 3.7)): B("pauldron_l", (a, -6.6, -3.2), (b, -5.8, -2.7), "ember")
    for x, q in ((4.4, 1), (.2, -1)): L("pauldron_l", [(x, -6.8, -.6), (x + q * 1.6, -8, 1.4), (x + q * 2, -5.8, 3.2), (x + q * 2, -3.2, 1.6), (x + q * 2.2, -3.4, -1.4), (x + q * 2.4, -5, -2.4)], [2, 1.9, 1.6, 1.3, .8], ["bone", "ram", "bone", "ram", "bone"])
    flame(s, "pauldron_l", (2.3, -7.2, .4), 3.8, 1.7)
    # ---- the right shoulder: the bull
    B("pauldron_r", (-4, -3, -2.9), (1.4, .4, 2.9), "red", (("z", -8),), trim="copper"); B("pauldron_r", (-4.6, -7.2, -2.8), (-.2, -2.6, 2.2), "copper", trim="gold"); B("pauldron_r", (-4, -5.8, -5.8), (-.8, -2.8, -2.6), "copper"); B("pauldron_r", (-4.2, -4.9, -6.8), (-.6, -2.6, -5.6), "ram"); B("pauldron_r", (-3, -3.4, -7.1), (-1.8, -1.9, -6.7), "gold")
    for a, b in ((-4.1, -3.2), (-1.6, -.7)): B("pauldron_r", (a, -6.4, -3.2), (b, -5.6, -2.7), "ember")
    for x, q in ((-4.4, -1), (-.4, 1)): L("pauldron_r", [(x, -6.4, -1), (x + q * 2.2, -7, -2), (x + q * 2.8, -9.4, -3)], [1.9, 1.5, .8], ["bone", "bone", "gold"])
    flame(s, "pauldron_r", (-2.4, -7, .4), 3.8, 1.7)
    # ---- arms, legs
    rows(B, "vambrace_l", (2.6, 4.4, 6.2), ("char", "red", "copper"), .35, (None, "copper", "gold")); stone(B, "vambrace_l", (1, 6.2, -2.9), 1, "ember", "gold", .7)
    for k in range(3): P("vambrace_l", (3.4, 7 - k * 1.6, 0), 3 - k * .4, 1.4, 58, ("copper", "ember"), bend=-10, n=2)
    hand(B, "char", "gold", "red", 1.1); rows(B, "greave_l", (1.4, 3.2, 6.6, 8.4), ("char", "red", "copper", "red"), .3, (None, "copper", "gold", "copper"), x=(-2.15, 2.15)); B("greave_l", (-2.5, 4.9, -2.9), (2.5, 6.7, 2.5), "copper", trim="gold"); stone(B, "greave_l", (0, 5.8, -3), 1.1, "ember", d=.8); foot(B, "red", "gold", "copper", 1.3)
    for p in ("vambrace", "gauntlet", "greave"): s.mirror(p + "_l", p + "_r")
    B("tail_seg", (-1.5, -1.5, -.6), (1.5, 1.5, 6.2), "red"); B("tail_seg", (-1.7, -.6, .6), (1.7, .6, 5), "char"); P("tail_seg", (0, -1.4, 3), 1.8, 1.3, 0, ("copper", "gold"), "x", bend=0, n=2); B("tail_tip", (-2.1, -1.8, -1), (2.1, 1.6, 5), "red"); B("tail_tip", (-1.6, -1.4, 4.6), (1.6, 1, 8), "copper"); B("tail_tip", (-2.2, -1.9, 2.4), (-1.6, -1, 3.6), "ember"); B("tail_tip", (1.6, -1.9, 2.4), (2.2, -1, 3.6), "ember"); L("tail_tip", [(0, .4, 7.8), (0, .2, 11), (1, -.8, 14)], [1.6, .9], ["ember"])


SLEEVE = "char"
HELD = 2.0, 5


def weapon(s):
    """The three-flame trident: each prong is a flame of forged bronze with fire inside; a bull's and a ram's horn hold the outer two."""
    B, L, P = s.box, s.limb, s.spire; shaft(B, -8.6, 15, ("char", "red"), "copper", 7); B("weapon", (-1.8, -11.4, -1.6), (1.8, -7.8, 1.6), "copper", trim="gold"); B("weapon", (-1, -10.6, -2), (1, -8.6, 2), "ember", (("z", 45),))
    def prong(pts, ws):
        for i, w in enumerate(ws): (xa, ya), (xb, yb) = pts[i:i + 2]; L("weapon", [(xa, ya, 0), (xb, yb, 0)], [w], ["copper" if i % 2 == 0 else "gold"], .3); L("weapon", [(xa, ya, 0), (xb, yb, 0)], [w * .45], ["ember"], .9)
    prong([(0, -10.8), (-.7, -14.6), (.6, -18.6), (-.3, -22.6), (.5, -27.4)], (2.6, 3.4, 2.7, 1.5))
    for q in (-1, 1): L("weapon", [(q * 1.4, -9.8, 0), (q * 4.4, -9.6, 0), (q * 5.8, -12.4, 0)], [2.1, 1.9], ["bone", "ram"], .8); prong([(q * 5.7, -12), (q * 6.4, -15.4), (q * 5, -19), (q * 5.9, -23)], (2.3, 2.6, 1.5)); P("weapon", (q * 3.6, -10.2, 0), 3.4, 1.5, q * 8, ("rust", "ember"), bend=0, n=2); B("weapon", (q * 4.5 - .7, -11, -1.1), (q * 4.5 + .7, -8.4, 1.1), "gold", (("z", q * 12),))
    for k in range(3): B("weapon", (-1.05, -5.6 + k * 1.3, -1.05), (1.05, -5 + k * 1.3, 1.05), "ember")
    s.spire("weapon", (0, 14.8, 0), 3.8, 1.8, 180, ("copper", "ember"), bend=0, n=2)
