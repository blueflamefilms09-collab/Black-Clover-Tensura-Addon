"""Amon, the stern old sage of fire: charred plate over a white cloth, ram horns, a braided beard, a crown of flame. Kept from the old set: the ram horns, the sun ring, the pale cloth, the clawed hands. No wings: he stands on two jets of fire.
The third eye on the brow and the white cloth over back and arms are from the English wiki."""
import math

FL = ("fire",)
EYE = [".gGGg.", "gkwwkg", ".gGGg."]


def build(s):
    B, Z, F = s.box, s.bolt, s.spire
    # ---- head
    B("helm", (-4.6, -8.9, -4.5), (4.6, -7, 4.6), "char", trim="gold")
    B("helm", (-4.6, -7.2, 3.9), (4.6, -.4, 4.8), "char", trim="gold")
    B("helm", (-4.2, -1.4, 3.6), (4.2, 1.6, 4.9), "linen", (("x", 8),), (0, -1, 4))
    for x in (-1, 1):
        a, b = sorted((x * 4, x * 4.9))
        B("helm", (a, -7.2, -1.6), (b, -1.2, 4.2), "char", trim="gold")
        B("helm", (a, -3.2, -4.5), (b, .3, -1.4), "red", trim="gold")
    B("helm", (-4.4, -.9, -4.7), (4.4, .5, -3.6), "char", trim="gold")                       # the beard hangs from a chin guard, three braids with gold rings
    for x, ln in ((-2.2, 4.2), (0, 6.4), (2.2, 4.2)):
        for k in range(3): B("helm", (x - .95 + k * .2, .2 + ln * k / 3, -5.1 - k * .12), (x + .95 - k * .2, .4 + ln * (k + 1) / 3, -3.9 - k * .12), "linen", (("x", -7),), (0, 0, -4.4))
        B("helm", (x - .85, ln * .62, -5.4), (x + .85, ln * .62 + .8, -4), "gold", (("x", -7),), (0, 0, -4.4))
    B("crest", (-4.5, -7.8, -5), (4.5, -6.4, -4.2), "gold")
    B("crest", (-1.7, -8.8, -5.5), (1.7, -5.4, -4.5), "gold", (("z", 45),))
    B("crest", (-.9, -8, -6), (.9, -6.2, -5), "fire", (("z", 45),))
    for k in range(-3, 4): F("crest", (k * 1.25, -8.4, -4.2 + abs(k) * .5), 6 - abs(k) * 1.1, 1.7 - abs(k) * .12, k * 11, ("red", "fire", "fire"), bend=7, n=3)
    r = [(4.4, -7), (6.8, -8.6), (9.2, -7.8), (10.4, -5.2), (9.8, -2.4), (7.8, -1), (6.4, -2.2)]              # ram horns: they curl round and come forward
    for i, k in enumerate((2.6, 2.5, 2.2, 1.9, 1.5, 1)):
        (xa, ya), (xb, yb) = r[i], r[i + 1]
        ln, ang = math.hypot(xb - xa, yb - ya), math.degrees(math.atan2(yb - ya, xb - xa))
        z = 1.2 - i * .8
        B("horn_l", (xa - .4, ya - k / 2, z - k / 2), (xa + ln + .4, ya + k / 2, z + k / 2), "ram", (("z", ang),), (xa, ya, z))
        B("horn_l", (xa + ln * .3, ya - k / 2 - .25, z - k / 2 - .25), (xa + ln * .3 + .7, ya + k / 2 + .25, z + k / 2 + .25), "gold" if i % 2 == 0 else "char", (("z", ang),), (xa, ya, z))
    # ---- body
    for x in (-1, 1):
        a, b = sorted((x * .1, x * 4.6))
        B("chest", (a, .4, -3.3), (b, 5.8, -1.9), "char", (("y", x * 9),), (0, 3, -2.6), trim="gold")
        a, b = sorted((x * .3, x * 3.7))
        for k in range(2): B("chest", (a, 6 + k * 1.8, -2.8), (b, 7.6 + k * 1.8, -1.9), "red")
        a, b = sorted((x * 3.9, x * 4.6))
        B("chest", (a, 1, -2.3), (b, 8.8, 2.3), "linen")
    B("chest", (-4.6, .2, 1.9), (4.6, 9.4, 2.7), "char", trim="gold")
    B("chest", (-4.4, -1, -3), (4.4, .6, 3), "linen", trim="gold")
    for k in range(8): F("chest", (math.sin(k * math.pi / 4) * 1.5, 3.2 - math.cos(k * math.pi / 4) * 1.5, -3.8), 2.4 if k % 2 else 3.2, 1.1, k * 45, ("gold", "red"), bend=0, n=2)
    B("chest", (-1.3, 1.9, -4.7), (1.3, 4.5, -3.2), "gold")
    B("chest", (-.9, 2.3, -5.3), (.9, 4.1, -4), "fire", (("z", 45),))
    for x in (-1, 1): Z("chest", [(x * 1.6, 5.2), (x * 2.6, 6.6), (x * 1.7, 7.6), (x * 2.5, 9)], -3, .35, "fire")          # embers glow in the cracks of the plate
    B("belt", (-4.5, 9.2, -2.8), (4.5, 11, 2.8), "gold")
    B("belt", (-1.7, 8.8, -3.7), (1.7, 11.4, -2.6), "char", trim="gold")
    B("belt", (-.7, 9.4, -4.2), (.7, 10.8, -3.2), "fire", (("z", 45),))
    B("belt", (-1.6, 11, -3), (1.6, 19.4, -2.5), "linen", trim="gold", front=EYE)
    for x in (-1, 1):
        a, b = sorted((x * 1.9, x * 4.9))
        B("belt", (a, 10.8, -2.8), (b, 14.6, 2.3), "char", (("z", -x * 8),), (x * 3.4, 11, 0), trim="gold")
        a, b = sorted((x * 2, x * 4.6))
        B("belt", (a, 13.8, -2.6), (b, 17, 2.1), "red", (("z", -x * 7),), (x * 3.4, 11, 0), trim="gold")
    # ---- the left arm: a wide sleeve of the white cloth with a scorched hem, claws of iron
    B("pauldron_l", (-1.4, -3.4, -2.9), (4, -.8, 2.9), "char", (("z", 10),), (0, -2, 0), trim="gold")
    B("pauldron_l", (.4, -1.2, -2.7), (4.2, 1.6, 2.7), "red", (("z", 13),), (2, -1, 0), trim="gold")
    B("pauldron_l", (-1.2, 1, -2.3), (3.3, 4.6, 2.3), "linen")
    for k, z in enumerate((-1.6, 0, 1.6)): F("pauldron_l", (2.6, -3 + abs(z) * .3, z), 4.4 - abs(z) * .7, 1.5, 24, ("red", "fire", "fire"), bend=9, n=3)
    B("vambrace_l", (-1.4, 4.4, -2.5), (3.4, 6.4, 2.5), "gold")
    B("vambrace_l", (-1.7, 6.2, -2.9), (3.9, 9, 3), "linen", trim="red")
    B("vambrace_l", (3.2, 3.6, -1.4), (4.6, 7.4, 1.4), "char", (("z", 7),), trim="gold")
    B("vambrace_l", (4.3, 4.4, -.4), (5, 6.6, .4), "fire", (("z", 7),))
    B("gauntlet_l", (-1.5, 9, -2.4), (3.5, 10.6, 2.4), "char", trim="gold")
    for k in range(4): F("gauntlet_l", (2.6, 10.4, -1.9 + k * 1.25), 2.8, .9, 176, ("char", "gold"), bend=4, n=2)
    # ---- the left leg
    B("greave_l", (-2.4, 1.6, -2.5), (2.5, 5, 1), "red", trim="gold")
    B("greave_l", (-2.4, 6.4, -2.6), (2.4, 10.6, 2.5), "char", trim="gold")
    B("greave_l", (-1.2, 4.6, -3.4), (1.2, 7, -2.4), "gold", (("z", 45),))
    B("greave_l", (-.6, 5.2, -3.8), (.6, 6.4, -3.2), "fire", (("z", 45),))
    B("greave_l", (-2.5, 10.4, -3.3), (2.5, 12.1, 2.6), "char", trim="gold")
    for k in range(3): F("greave_l", (2.2, 8.6 + k * 1.1, .8), 3 - k * .5, 1, 38, ("red", "fire"), bend=8, n=2)
    # ---- the white cloth on his back, two lengths on a hinge, its hem burning
    B("cloak_a", (-4.6, 0, -.3), (4.6, 11, .3), "linen", trim="gold", back=[".......G.......", "...g...G...g...", "....g.GGG.g....", ".....GgggG.....", ".gGGGggwggGGGg.", ".....GgggG.....", "....g.GGG.g....", "...g...G...g...", ".......G......."])
    B("cloak_a", (-4.8, -.6, -.7), (4.8, .8, .7), "gold")
    for k in range(5): B("cloak_b", (-5 + k * 2, -.2, -.25 + (k % 2) * .25), (-2.9 + k * 2, 8.6 + (1.2, 0, 1.8, .4, 1)[k], .15 + (k % 2) * .25), "linen", trim="red")
    for k in range(5): F("cloak_b", (-4 + k * 2, 8 + (1.2, 0, 1.8, .4, 1)[k], .1), 2.2, 1, 180, ("red", "fire"), bend=8, n=2)
    # ---- the sun behind his head: a gold ring and twelve tongues of flame
    for R, w, mat, n in ((9.4, .9, "gold", 16), (7.9, .5, "char", 16)):
        for k in range(n):
            ln = R * math.tan(math.pi / n) + w * .35
            B("backdrop", (-ln, -R - w / 2, -w / 2), (ln, -R + w / 2, w / 2), mat, (("z", k * 360 / n),), (0, 0, 0))
    for k in range(12):
        a = math.radians(k * 30)
        F("backdrop", (math.sin(a) * 9.6, -math.cos(a) * 9.6, 0), 6 if k % 2 else 8.4, 3, k * 30, ("red", "fire", "fire", "fire"), bend=9, n=4)
    s.slim("chest", (-4, 4), (0, 12), (-2, 2), .4)
    s.slim("belt", (-4, 4), None, (-2, 2), .36)
    s.slim("helm", (-4, 4), None, (-4, 4), .5)
    s.slim("pauldron_l", (-1, 3), None, (-2, 2), .5)
    for p in ("vambrace_l", "gauntlet_l"): s.slim(p, (-1, 3), None, (-2, 2), .4)
    s.slim("greave_l", (-2, 2), None, (-2, 2), .4)
    for p in ("horn", "pauldron", "vambrace", "gauntlet", "greave"): s.mirror(p + "_l", p + "_r")
