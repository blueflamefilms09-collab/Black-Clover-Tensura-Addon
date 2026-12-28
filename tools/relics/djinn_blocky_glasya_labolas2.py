"""Glasya-Labolas' second look, after Magi: an officer in black and red, a wide standing collar, a corset of narrow hoops, a greatcoat over the shoulders with a broad pale hem, and half a sun behind his head: rays standing on an arch, no full ring."""
import math
from djinn_blocky_parts import foot, frame, hand, mirror, ring, stone


def build(s):
    B, L, P = s.box, s.limb, s.spire
    for a, b in (((-4.4, -8.7, -4.4), (4.4, -7, 4.4)), ((-4.4, -7.1, 4), (4.4, -1, 4.6))): B("helm", a, b, "rust")
    for x in (-1, 1): B("helm", (min(x * 4, x * 4.6), -7.2, -3), (max(x * 4, x * 4.6), -2.6, 4.2), "rust"); B("helm", (min(x * 2, x * 4.5), -9.4, -3.6), (max(x * 2, x * 4.5), -8, 3.6), "rust", (("z", x * 14),))
    for k in range(5): x = -3.5 + k * 1.75; B("crest", (x - .95, -8.2, -4.95), (x + .95, -5.2 + (0, .5, -.6, .7, -.2)[k], -4.2), "rust", (("z", (2 - k) * 5),))
    B("crest", (-4.65, -8, -5.1), (4.65, -7.3, -4.4), "jet", trim="gold"); stone(B, "crest", (0, -7.6, -5.1), 1.2, "gore")
    # ---- the collar, three steps, open in front; the corset
    for x in (-1, 1):
        for k in range(3): a, b = sorted((x * (.6 + k * .4), x * (5.4 + k * .5))); B("chest", (a, -.6 - k * 1.3, -3.5 - k * .1), (b, 1 - k * 1.2, -2.6), ("jet", "crim", "jet")[k], (("z", x * -20), ("y", x * 8)), (x * 2, 0, -3), trim="silver")
        a, b = sorted((x * 4.5, x * 5.5)); B("chest", (a, -3, -2.8), (b, .6, 3.2), "jet", (("z", x * 10),), (x * 4.6, .6, 0), trim="silver")
        a, b = sorted((x * .4, x * 4.4)); B("chest", (a, 1, -2.9), (b, 4, -2), "jet", (("y", x * 6),), (0, 3, -2.4), trim="crim")
        for k in range(6): a, b = sorted((x * .15, x * (3.95 - k * .08))); B("chest", (a, 4 + k * .92, -2.75 - (k % 2) * .15), (b, 4.8 + k * .92, -2), "silver" if k % 2 else "jet")
        a, b = sorted((x * 3.95, x * 4.4)); B("chest", (a, 1, -2.2), (b, 9.2, 2.2), "jet")
    B("chest", (-.35, 1.2, -3.2), (.35, 9.4, -2.6), "gold"); B("chest", (-4.4, -3.2, 2.6), (4.4, .6, 3.4), "jet", trim="silver"); B("chest", (-4.4, .5, 1.95), (4.4, 9.4, 2.6), "jet", trim="crim"); stone(B, "chest", (0, 2, -3.4), 1.4, "gore", "silver")
    # ---- the greatcoat: from the shoulders to the shins, black, lined red, a pale hem
    for k, (x, ln) in enumerate(((-6, 19), (-3, 20.6), (0, 21.4), (3, 20.6), (6, 19))):
        r = (("x", 7), ("z", -x * 1.7)); z = 3.4 + (k % 2) * .35; at = (x * .8, 0, 3.4)
        B("chest", (x * .8 - 1.75, -.4, z), (x * .8 + 1.75, ln - 2.2, z + .45), "jet", r, at); B("chest", (x * .8 - 1.75, -.4, z - .3), (x * .8 + 1.75, ln - 2.2, z), "crim", r, at); B("chest", (x * .8 - 1.9, ln - 2.4, z - .4), (x * .8 + 1.9, ln, z + .55), "silver", r, at)
    B("belt", (-4.5, 9.4, -2.5), (4.5, 10.8, 2.5), "crim", trim="gold"); stone(B, "belt", (0, 10.1, -3), 1.4, "gore")
    for x in (-1, 1):
        for a, b, z0, z1, ln, r, m in ((.3, 2.4, -3, -2.5, 6.4, (("x", -3), ("z", -x * 5)), "jet"), (2.3, 4.7, -3.1, -2.6, 9.6, (("x", -4), ("z", -x * 6)), "jet"), (4.35, 4.95, -2.6, 2.6, 10, (("z", -x * 8),), "jet")): a, b = sorted((x * a, x * b)); B("belt", (a, 10.7, z0), (b, 10.7 + ln, z1), m, r, (x * a, 11, 0), trim="crim")
    # ---- half a sun
    for k in range(9):
        a = -80 + k * 20; w = 8 * math.tan(math.radians(10)) + .2; B("backdrop", (-w, -8.6, -.45), (w, -7.4, .45), "gold", (("z", a),), (0, 0, 0))
        q = math.radians(a); P("backdrop", (math.sin(q) * 8.2, -math.cos(q) * 8.2, 0), 7.6 if k % 2 == 0 else 4.4, 1.9 if k % 2 == 0 else 1.4, a, ("gold", "crim", "crim") if k % 2 == 0 else ("gold", "gold"), bend=0, n=3)
    s.pieces["backdrop"] = [(g, [(x, y - 1.5, z, *v) for x, y, z, *v in q]) for g, q in s.pieces["backdrop"]]
    # ---- the sleeves of the coat, plated gauntlets
    B("pauldron_l", (-1.5, -3.4, -3), (4.3, -1.6, 3), "jet", (("z", 7),), trim="silver"); B("pauldron_l", (.4, -1.8, -2.9), (4.5, 1.6, 2.9), "jet", (("z", 10),), trim="crim")
    for k in range(4): B("pauldron_l", (2.6, -1.9, -2.5 + k * 1.35), (5, -1.3, -1.7 + k * 1.35), "gold", (("z", 24),), (2.6, -1.6, 0)); B("pauldron_l", (4.5, -1, -2.5 + k * 1.35), (5, 1, -1.7 + k * 1.35), "gold")      # epaulettes
    for y, m in ((2.4, "jet"), (4.2, "jet")): ring(B, "vambrace_l", -1.2, 3.2, -2.2, 2.2, y, 1.9, m, .2)
    ring(B, "vambrace_l", -1.5, 3.5, -2.5, 2.5, 6, 2.2, "crim", .3, "silver"); stone(B, "vambrace_l", (1, 7, -2.9), .9, "gore", d=.8); hand(B, "silver", "claw", "jet", 1)
    for y, m in ((1.4, "jet"), (3.2, "jet"), (6.4, "silver"), (8.2, "silver")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .2 if m == "jet" else .4, None if m == "jet" else "crim")
    B("greave_l", (-2.5, 4.9, -2.8), (2.5, 6.6, 2.5), "jet", trim="silver"); stone(B, "greave_l", (0, 5.7, -3), 1, "gore", d=.8); foot(B, "silver", "claw", "jet", 1); mirror(s)


HELD = 2.1, 8


def weapon(s):
    """His poleaxe from Magi: a black spear blade grown out of a ring of sun spikes, a seal burning in its middle, a cutting edge on one side."""
    B, L, P = s.box, s.limb, s.spire; c = (0, -14, 0)
    for k in range(12): B("weapon", (-1.15, -18, -.9), (1.15, -16.5, .9), "jet", (("z", k * 30),), c)
    for k in range(3): B("weapon", (-1.6, -16.7, -.5), (1.6, -11.3, .5), "crim", (("z", k * 60),), c)
    B("weapon", (-1.4, -15.4, -1.1), (1.4, -12.6, 1.1), "gore", (("z", 45),))
    for a in (62, 90, 118, 146, 214, 242, 270, 298): q = math.radians(a); P("weapon", (math.sin(q) * 3.6, -14 - math.cos(q) * 3.6, 0), 3.8, 1.5, a, ("jet", "silver"), bend=0, n=2)
    for k, w in enumerate((3.4, 4.2, 3.4, 2.3, 1.1)): B("weapon", (-w / 2, -20.8 - k * 2.7, -.45), (w / 2, -17.6 - k * 2.7, .45), "jet"); B("weapon", (-w / 2 - .45, -20.6 - k * 2.7, -.18), (w / 2 + .45, -17.6 - k * 2.7, .18), "silver")
    B("weapon", (-.35, -28, -.7), (.35, -18, .7), "gore")
    for k in range(8): B("weapon", (-.8, -10 + k * 3.7, -.8), (.8, -6.6 + k * 3.7, .8), "crim" if k % 2 else "jet"); B("weapon", (-1, -7 + k * 3.7, -1), (1, -6.3 + k * 3.7, 1), "silver")
    P("weapon", (0, 19.4, 0), 4.6, 1.9, 180, ("jet", "silver"), bend=0, n=3)
