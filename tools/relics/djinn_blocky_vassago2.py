"""Vassago's second look, after Magi: split down the middle, his right half black, his left half white. Short white hair, a high soft collar, a long robe, feathered wings (one black, one white) that stand tall behind him, a dark belt with one eye in it."""
from djinn_blocky_focalor import plume
from djinn_blocky_parts import ring, stone

SIDES = ((1, "white", "pearl", "silver", ("white", "white", "pearl")), (-1, "sash", "night", "azure", ("raven", "raven", "azure")))


def build(s):
    B, L = s.box, s.limb
    for x, m, m2, t, f in SIDES:
        S = lambda p, a, b, *r, **k: B(p, (min(x * a[0], x * b[0]), a[1], a[2]), (max(x * a[0], x * b[0]), b[1], b[2]), *r, **k); l = "l" if x > 0 else "r"
        # ---- half a hood of hair, half a mask line
        S("helm", (.05, -8.6, -4.35), (4.4, -7.1, 4.4), "snow" if x > 0 else "raven"); S("helm", (.05, -7.2, 4), (4.4, -.6, 4.6), "snow" if x > 0 else "raven"); S("helm", (4, -7.2, -1.6), (4.5, -2.4, 4.2), "snow" if x > 0 else "raven")
        for k in range(6): s.spire("helm", (x * (.7 + (k % 3) * 1.6), -8 + (k > 2) * 1.2, -2.6 + k * 1.5), 3.8 - (k % 3) * .4, 2.3, x * (12 + (k % 3) * 26), ("snow", "snow") if x > 0 else ("raven", "night"), bend=x * 7, n=3)
        for k in range(3): S("crest", (.3 + k * 1.35, -7.4, -4.8), (1.5 + k * 1.35, -4.9 - (k == 1) * .9, -4.2), "snow" if x > 0 else "raven", (("z", x * (6 - k * 8)),))
        S("crest", (4, -6.4, -4.7), (4.6, -5.4, -2), t)
        # ---- the collar, stepping outwards; the robe crossing over the chest
        for k in range(3): S("chest", (.1, -1.9 + k * 1.3, -3.7 + k * .5), (4.9 - k * .3, -.3 + k * 1.3, -2.4 + k * .3), m, (("z", x * (10 - k * 4)),), (0, 0, -3)); S("chest", (.1, -2 + k * 1.2, 2), (4.9 - k * .2, -.4 + k * 1.2, 3.4 - k * .3), m, (("z", x * 6),), (0, 0, 3))
        S("chest", (4.1, -1.6, -2.8), (5, .6, 2.8), m); S("chest", (.05, 1.6, -2.75), (4.35, 9.2, -2.05), m2, trim=t); S("chest", (.05, .8, 2), (4.4, 9.4, 2.6), m, trim=t); S("chest", (3.95, 1, -2.2), (4.4, 9, 2.2), m)
        for k in range(4): s.bolt("chest", [(x * 4, 2.6 + k * 1.5), (x * .4, 4.2 + k * 1.5)], -2.9, .38, t)
        # ---- the long robe in folds
        S("belt", (.05, 9.2, -2.5), (4.5, 11, 2.5), "sash", trim="silver")
        for a, b, z0, z1, ln, r in ((.1, 1.9, -3.1, -2.5, 11, (("x", -3),)), (1.8, 3.4, -3.3, -2.7, 11.6, (("x", -4), ("z", -x * 3))), (3.2, 4.9, -3.1, -2.5, 11.2, (("x", -4), ("z", -x * 6))), (4.4, 5, -2.7, 0, 11.4, (("z", -x * 7),)), (4.4, 5, -.1, 2.7, 11.8, (("z", -x * 8),)), (.08, 2.6, 2.5, 3.1, 12, (("x", 5),)), (2.4, 4.9, 2.6, 3.2, 11.8, (("x", 6), ("z", -x * 4)))):
            S("belt", (a, 10.8, z0), (b, 10.8 + ln, z1), m2 if a in (1.8, 2.4) else m, r, (x * a, 11, 0), trim=t)
        # ---- wide sleeves, bare plated hands
        B("pauldron_" + l, (-1.4 if x > 0 else -3.8, -3.2, -2.8), (3.8 if x > 0 else 1.4, -1, 2.8), m, (("z", x * 8),), trim=t); S("pauldron_" + l, (.4, -1.2, -2.6), (3.9, 1.6, 2.6), m2, (("z", x * 10),), trim=t)
        x0, x1 = (-1.3, 3.3) if x > 0 else (-3.3, 1.3)
        for k, y in enumerate((1.6, 3.4, 5.2, 7)): ring(B, "vambrace_" + l, x0 - k * .16, x1 + k * .16, -2.3 - k * .16, 2.3 + k * .16, y, 1.8, m2 if k % 2 else m, .25, t if k == 3 else None)
        B("gauntlet_" + l, (x0 + .1, 8.9, -2.3), (x1 - .1, 10.4, 2.3), t)
        for k in range(4): z = -2.3 + k * 1.2; S("gauntlet_" + l, (1.2, 10.2, z), (3, 11.8, z + 1), m); S("gauntlet_" + l, (1.6, 11.6, z + .15), (2.7, 12.9, z + .85), t)
        for y in (1.6, 3.4, 5.2, 7): ring(B, "greave_" + l, -2.15, 2.15, -2.2, 2.2, y, 1.8, m2 if y in (3.4, 7) else m, .15)
        B("greave_" + l, (-2.4, 9, -2.5), (2.4, 10, 2.5), t); B("greave_" + l, (-2.4, 10, -3.4), (2.4, 12, 2.5), m, trim=t); B("greave_" + l, (-1.4, 10.8, -4.8), (1.4, 12, -3.2), t)
        # ---- the wing: an arm of small feathers, long ones hanging, tall at the bend
        W = "wing_in_" + l; L(W, [(0, 0, 0), (x * 6, -.8, 0), (x * 11.4, 0, 0)], [2.6, 2.3], [f[0]], .7)
        for k in range(7): plume(s, W, (x * (1 + k * 1.6), .4, .3 * (k % 2)), 10.5 + k * .9, 2.5, 180 - x * (k * 3 - 4), f, quill=False, bend=x * -3)
        for k in range(6): plume(s, W, (x * (1.2 + k * 1.8), -.2, -.7), 4.8, 2.5, 180 - x * (k * 3), f[:1], quill=False, bend=0)
        W = "wing_out_" + l; B(W, (-1.5, -1.5, -1.1), (1.5, 1.5, 1.1), t); L(W, [(0, 0, 0), (x * 7, -1.4, 0), (x * 13, -.8, 0)], [2.4, 1.6], [f[0]], .7)
        for k in range(8): plume(s, W, (x * k * 1.6, 0 - (k > 2) * .8, .3 * (k % 2)), (13, 14, 15, 15.6, 16, 15.4, 14, 11)[k], 2.6, 180 - x * (6 + k * 9), f, quill=False, bend=x * -3)
        for k in range(6): plume(s, W, (x * (.4 + k * 1.9), -.4, -.7), 5.6, 2.6, 180 - x * (6 + k * 10), f[:1], quill=False, bend=0)
    stone(B, "belt", (0, 10.1, -3), 1.9, "abyss", "silver", 1.2); stone(B, "chest", (0, 2, -3.5), 1.1, "abyss", "silver")


HELD = 2.05, 4


def weapon(s):
    """The black flame sword he leans on: a long blade that waves like water, a winged guard, one eye."""
    B, L = s.box, s.limb; y = -5; x = 0
    for k in range(9):
        w = 3.5 - k * .16 - (k == 8) * 1; nx, ny = (.8 if k % 2 else -.8) * (k < 8), y - 3.5; p = [(x, y, 0), (nx, ny, 0)]; L("weapon", p, [w], ["azure"], .2); L("weapon", p, [w * .66], ["sash"], .5); L("weapon", p, [.45], ["abyss"], 1.9); x, y = nx, ny
    B("weapon", (-2, -6.4, -1.1), (2, -3.6, 1.1), "sash", trim="silver")
    for q in (-1, 1):
        L("weapon", [(q * 1.4, -4.6, 0), (q * 4.4, -4.2, 0), (q * 6.6, -5.6, 0)], [1.9, 1.3], ["silver", "silver"], .8)
        for k in range(2): plume(s, "weapon", (q * (2 + k * 1.6), -4.2, 0), 4.6 - k, 1.6, 180 - q * (24 + k * 14), ("raven", "azure") if q < 0 else ("white", "pearl"), quill=False, bend=0)
    B("weapon", (-1.1, -6, -1.6), (1.1, -3.8, 1.6), "abyss", (("z", 45),))
    for k in range(6): B("weapon", (-.95, -3.4 + k * 1.8, -.95), (.95, -1.9 + k * 1.8, .95), "white" if k % 2 else "sash"); B("weapon", (-1.1, -2 + k * 1.8, -1.1), (1.1, -1.5 + k * 1.8, 1.1), "silver")
    B("weapon", (-1.5, 7.4, -1.5), (1.5, 9.4, 1.5), "silver"); B("weapon", (-.8, 9, -.8), (.8, 10.6, .8), "abyss", (("z", 45),))
