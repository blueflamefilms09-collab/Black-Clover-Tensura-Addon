"""Vinea, Queen of the Deep: sea-blue plate, gold hems, pearls. Kept from the old set: the coral horns, the shell on the chest, the long skirt, the fin wings with trailing ribbons, the pearls behind her.
The ring of pearls is now a crescent moon, the moon that pulls the tide (our own idea)."""
import math


def build(s):
    B, Z = s.box, s.bolt
    # ---- head
    B("helm", (-4.6, -8.8, -4.4), (4.6, -6.9, 4.6), "sea", trim="gold")
    for k in range(5): B("helm", (-.35, -11.6 - (0, 1, 1.4, .8, 0)[k], -3.6 + k * 1.8), (.35, -8.6, -1.6 + k * 1.8), "silk", (("x", -20 - k * 6),))
    B("helm", (-4.6, -7.2, 3.9), (4.6, -.4, 4.7), "sea", trim="gold")
    B("helm", (-4, -1, 4), (4, 7, 4.5), "silk", (("x", 7),), (0, -1, 4), trim="gold")
    for x in (-1, 1):
        a, b = sorted((x * 4, x * 4.8))
        B("helm", (a, -7.2, -1), (b, -1, 4.2), "sea", trim="gold")
    B("crest", (-4.5, -7.6, -4.9), (4.5, -6.6, -4.2), "gold")
    for k in range(-2, 3): B("crest", (-.6, -11.2 + abs(k) * .7, -5.1), (.6, -7, -4.5), "pearl" if k % 2 else "silk", (("z", k * 21),), (0, -6.4, -4.8))
    B("crest", (-.9, -7.9, -5.7), (.9, -6.1, -4.6), "aqua", (("z", 45),))
    for path, w in (([(4.2, -7.6), (6.2, -9), (6.8, -11.6), (8.6, -13.4), (8.8, -16)], 1.3), ([(6.8, -11.6), (5.8, -13.8), (6.2, -15.4)], 1), ([(6.3, -9.6), (8.6, -10.2), (9.8, -9.6)], .9)): Z("horn_l", path, 0, w, "coral")
    for x, y in ((8.8, -16.6), (6.2, -15.9), (10.3, -9.4)): B("horn_l", (x - .7, y - .7, -.7), (x + .7, y + .7, .7), "pearl")
    for k in range(3):
        B("ears_l", (4.6, -5.4 + k * 1.2, -.3), (5, -4.6 + k * 1.2, 5.6 - k * 1.2), "gold", (("y", -30), ("x", 26 - k * 20)), (4.8, -4, 0))
        B("ears_l", (4.7, -5 + k * 1.2, .2), (4.9, -3.4 + k * 1.2, 4.9 - k * 1.2), "silk", (("y", -30), ("x", 18 - k * 20)), (4.8, -4, 0))
    # ---- body
    B("chest", (-4.6, .3, -3), (4.6, 6.4, -1.9), "sea", trim="gold")
    B("chest", (-3.6, 6.2, -2.7), (3.6, 9.6, -1.9), "silk")
    B("chest", (-4.6, .2, 1.9), (4.6, 9.4, 2.9), "sea", trim="gold")
    for x in (-1, 1):
        a, b = sorted((x * 3.9, x * 4.6))
        B("chest", (a, 1, -2.2), (b, 9, 2.2), "silk")
    B("chest", (-4.4, -.8, -2.9), (4.4, .6, 2.9), "gold")
    for k in range(-3, 4): B("chest", (-.65, -.1 + abs(k) * .35, -4), (.65, 4.6, -3), ("gold", "pearl")[k % 2], (("z", k * 24),), (0, 4.8, -3.4))
    B("chest", (-1.2, 3.6, -5), (1.2, 6, -3.2), "aqua", (("z", 45),))
    for k in range(-3, 4): B("chest", (k * 1.15 - .45, 6.9 - abs(k) * .45, -3.4), (k * 1.15 + .45, 7.8 - abs(k) * .45, -2.6), "pearl")
    B("belt", (-4.5, 9.4, -2.8), (4.5, 10.9, 2.8), "gold")
    B("belt", (-1.1, 9, -3.8), (1.1, 11.2, -2.6), "aqua", (("z", 45),))
    B("belt", (-1.5, 10.8, -3), (1.5, 20.6, -2.6), "silk", trim="gold")
    for x in (-1, 1):
        for k, (w, ln, mat, ang) in enumerate(((2.6, 10.4, "sea", 5), (2.4, 11.6, "silk", 11))):
            a, b = sorted((x * (1.5 + k * 2), x * (1.5 + k * 2 + w)))
            B("belt", (a, 10.7, -2.9 + k * .4), (b, 10.7 + ln, -2.5 + k * .4), mat, (("z", -x * ang),), (x * 2.4, 10.7, 0), trim="gold")
        a, b = sorted((x * 4.2, x * 4.7))
        B("belt", (a, 10.6, -2.4), (b, 22, 2.6), "silk", (("z", -x * 8),), (x * 4.3, 10.6, 0), trim="gold")
    for k, x in enumerate((-2.9, 0, 2.9)): B("belt", (x - 1.7, 10.6, 2.5 + (k % 2) * .4), (x + 1.7, 22.6 + (k % 2), 2.9 + (k % 2) * .4), ("silk", "sea")[k % 2], (("x", 8), ("z", -x * 1.6)), (0, 10.6, 2.6), trim="gold")
    # ---- the left arm, the scallop shell on the shoulder
    for k in range(-2, 3): B("pauldron_l", (1 - .9, -4.2 + abs(k) * .5, -3 + k * .1), (1 + .9, 1.6 - abs(k) * .3, 3 - k * .1), ("pearl", "sea")[k % 2], (("z", 14 + k * 20),), (1.2, 2, 0), trim="gold")
    B("pauldron_l", (1.8, .6, -3.5), (3.4, 2.2, -2.5), "pearl")
    B("vambrace_l", (-1.5, 4.4, -2.5), (3.5, 8, 2.5), "sea", trim="gold")
    for k in range(3): B("vambrace_l", (3.2, 3 + k * 1.5, -.3), (6 - k * .7, 4.2 + k * 1.5, .3), "silk", (("z", -34),), (3.3, 5 + k, 0))
    B("gauntlet_l", (-1.5, 8.6, -2.5), (3.5, 10.5, 2.5), "silk", trim="gold")
    for k in range(4): B("gauntlet_l", (2.1, 10.2, -2.2 + k * 1.2), (3.2, 11.8, -1.4 + k * 1.2), "pearl")
    # ---- the left leg
    B("greave_l", (-2.4, 6, -2.6), (2.4, 10.5, 2.5), "sea", trim="gold")
    B("greave_l", (-.9, 4.8, -3.3), (.9, 6.6, -2.4), "pearl", (("z", 45),))
    B("greave_l", (-2.5, 10.4, -3.2), (2.5, 12.1, 2.6), "silk", trim="gold")
    for k in range(3): B("greave_l", (2.2, 6 + k * 1.3, -.3), (4.6 - k * .6, 7 + k * 1.3, .3), "silk", (("z", -38),), (2.3, 7.4 + k, 0))
    # ---- the wings: fins, gold rays with a thin skin between them, and two trailing ribbons
    def fin(piece, x, a0, step, lens, w):
        for i, ln in enumerate(lens):
            ang = a0 - i * step
            B(piece, (x - .35, 0, -.4), (x + .35, ln, .4), "gold", (("z", ang),), (x, 0, 0))
            B(piece, (x - .6, ln - .6, -.6), (x + .6, ln + .6, .6), "pearl", (("z", ang),), (x, 0, 0))
            if i + 1 < len(lens):
                for k in range(3): B(piece, (x - w * (.35 + k * .3) / 2, ln * (.02 + k * .3), -.15), (x + w * (.35 + k * .3) / 2, ln * (.34 + k * .3), .15), ("sea", "silk", "silk")[k], (("z", ang - step / 2),), (x, 0, 0))
    B("wing_in_l", (-.8, -1.1, -1), (11.4, .9, 1), "gold")
    fin("wing_in_l", 5.5, 6, 20, (8.5, 9.5), 4)
    B("wing_out_l", (-1.2, -1.4, -1.2), (1.6, 1.4, 1.2), "pearl")
    fin("wing_out_l", 0, 22, 24, (13, 16, 17, 15, 11), 6.6)
    for x, y, n in ((-1, 12, 5), (-7, 14, 4)):
        for k in range(n): B("wing_out_l", (x - 1 + math.sin(k * 1.3) * .8, y + k * 2.8, -.2), (x + 1 + math.sin(k * 1.3) * .8, y + 3 + k * 2.8, .2), "silk", (("z", 8),), (x, y, 0))
    # ---- the crescent moon on her back, open at the top, pearls along it
    n = 22
    for k in range(n):
        a = -146 + 292 * (k + .5) / n
        w = .5 + 2.3 * math.cos(math.radians(a * .58)) ** 2
        ln = 13.4 * math.tan(math.radians(292 / n / 2)) + .35
        B("backdrop", (-ln, 13.4 - w, -.5), (ln, 13.4 + w * .15, .5), "pearl" if k in (0, n - 1) else "gold", (("z", a),), (0, 0, 0))
        if k % 3 == 1: B("backdrop", (-1, 14.2, -1), (1, 16.2, 1), "pearl", (("z", a),), (0, 0, 0))
    B("backdrop", (-1.4, -1.4, -2.2), (1.4, 1.4, 2.2), "sea", trim="gold")
    for p in ("horn", "pauldron", "vambrace", "gauntlet", "greave", "wing_in", "wing_out", "ears"): s.mirror(p + "_l", p + "_r")
    s.pieces["ears"] = s.pieces.pop("ears_l") + s.pieces.pop("ears_r")
