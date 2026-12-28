"""Vepar's second look: the teal, gold and pearls of the game's own set, and from her picture in Magi the moth: great wings with eye spots, feathered feelers, a robe of rose, a pale train."""
import math
from djinn_blocky_parts import foot, frame, hand, locks, mirror, ring, stone


def wing(cx, cy, rx, ry, spots, i, j, w, h):
    """One pixel of a moth's wing whose root is at the lower left corner: a pale stepped rim, a dark band, teal between dark veins, eyes."""
    x, y = (i + .5) / w, (j + .5) / h; r = math.hypot((x - cx) / rx, (y - cy) / ry); a = math.atan2(y - cy, x - cx)
    e = 1 + .035 * math.cos(a * 10)
    if r > e: return None
    for sx, sy, sr in spots:
        d = math.hypot((x - sx) * w, (y - sy) * h) / sr
        if d < 1: return ("pearl", 3) if d < .28 else ("night", 1) if d < .5 else ("aqua", 1) if d < .62 else ("rose", 3) if d < .84 else ("night", 0)
    if r > e - .06: return ("pearl", 3)
    if r > e - .17: return ("night", 1 + (r < e - .12))
    if r > e - .22: return ("gold", 2)
    return ("teal", 1 + (r > .3) + (r > .55) + (round(a * 12) % 4 == 0))


def build(s):
    B, Z = s.box, s.bolt
    frame(B, "teal", "gold"); locks(s, "raven", 14, tip="night")
    B("crest", (-4.6, -7.7, -4.75), (4.6, -6.6, -4.2), "gold"); stone(B, "crest", (0, -7.4, -4.8), 1.7, "aqua")
    for x in (-1, 1):
        for k in range(2): stone(B, "crest", (x * (2.3 + k * 1.3), -7.2 - k * .2, -4.7), .6, "pearl", "gold", .6)
        for k in range(3): B("ears", (min(x * 4.4, x * 5.6), -5.6 + k * 1.3, -1.6 + k * 1.1), (max(x * 4.4, x * 5.6), -4 + k * 1.3, 3.6 + k * .4), ("teal", "gold", "teal")[k], (("y", x * 24),), (x * 4.6, -4, -1))
        B("ears", (min(x * 4.6, x * 5.4), -1.4, -2.6), (max(x * 4.6, x * 5.4), .2, -1.8), "gold"); B("ears", (min(x * 4.5, x * 5.5), .1, -2.7), (max(x * 4.5, x * 5.5), 1.3, -1.7), "pearl")
    # ---- feelers: a gold stem with pale combs, like a silk moth's
    st = [(1.6, -8, -4), (2.6, -11, -4.4), (4.4, -14, -4.2), (7, -16.4, -3.6), (10, -17.6, -2.8)]
    s.limb("horn_l", st, [.9, .8, .7, .6], ["gold"])
    for k in range(9):
        t = .6 + k * .37; i = min(3, int(t)); f = t - i; p = [st[i][n] + (st[i + 1][n] - st[i][n]) * f for n in range(3)]; ln = 3.4 - abs(k - 4) * .45
        s.limb("horn_l", [p, (p[0] - ln * .55, p[1] - ln * .75, p[2])], [.75], ["pearl"], .7); s.limb("horn_l", [p, (p[0] + ln * .8, p[1] + ln * .2, p[2])], [.75], ["pearl"], .7)
    # ---- body: teal plate, a collar of big pearls, the rose robe
    for x in (-1, 1):
        a, b = sorted((x * .1, x * 4.3)); B("chest", (a, .8, -2.85), (b, 5.2, -1.95), "teal", (("y", x * 6),), (0, 3, -2.4), trim="gold")
        a, b = sorted((x * 3.95, x * 4.3)); B("chest", (a, 1, -2.2), (b, 9, 2.2), "teal")
        for k in range(4): z = -3.1 + k * .45; y = 1.9 - k * .75; w = .95 - k * .08; X = x * (k * 1.35 + .0 + .7); B("chest", (X - w, y - w, z - .7), (X + w, y + w, z + .7), "pearl")
    for k in range(2): B("chest", (-3.6, 5.5 + k * 1.9, -2.5), (3.6, 7.2 + k * 1.9, -1.95), "rose", trim="gold" if k else None)
    B("chest", (-4.3, .4, 1.95), (4.3, 9.4, 2.55), "teal", trim="gold"); B("chest", (-4.4, -.8, -2.5), (4.4, .4, 2.7), "gold"); stone(B, "chest", (0, 4, -3), 1.3, "aqua")
    B("belt", (-4.4, 9.2, -2.4), (4.4, 10.8, 2.4), "gold"); stone(B, "belt", (0, 10, -2.9), 1.5, "aqua")
    for x in (-1, 1):
        for a, b, z0, z1, ln, r, m in ((.4, 4.6, -3, -2.4, 9, (("x", -5), ("z", -x * 6)), "rose"), (4.3, 4.9, -2.7, 2.7, 9.4, (("z", -x * 9),), "rose"), (.05, 4.7, 2.4, 3, 9.8, (("x", 8), ("z", -x * 3)), "rose"), (1.8, 4.8, -3.5, -2.9, 4.4, (("x", -5), ("z", -x * 11)), "teal"), (4.6, 5.3, -2.9, 2.9, 4.6, (("z", -x * 13),), "teal")):
            a, b = sorted((x * a, x * b)); B("belt", (a, 10.6, z0), (b, 10.6 + ln, z1), m, r, (x * 3, 10.8, 0), trim="gold")
    # ---- arm and leg
    B("pauldron_l", (-1.3, -3.1, -2.6), (3.6, -.9, 2.6), "teal", (("z", 8),), (0, -2, 0), trim="gold"); B("pauldron_l", (.8, -1.2, -2.8), (4, 1, 2.8), "rose", (("z", 12),), (2, -1, 0), trim="pearl")
    B("pauldron_l", (1, .8, -2.6), (3.9, 2.6, 2.6), "rose", (("z", 14),), (2, 1, 0), trim="pearl"); B("pauldron_l", (1.2, -4, -.9), (3, -2.6, .9), "pearl", (("z", 8),))
    B("vambrace_l", (-1.25, 3, -2.25), (3.25, 7.8, 2.25), "night")
    for y, m in ((3, "gold"), (4.4, "teal"), (6, "gold")): B("vambrace_l", (-1.5, y, -2.5), (3.5, y + (1.4 if m == "teal" else .8), 2.5), m)
    B("vambrace_l", (3.3, 4.4, -.7), (4.1, 5.8, .7), "aqua", (("x", 45),))
    for k in range(3): B("vambrace_l", (3.2, 6.4 - k * 1.5, -.4), (5.8 - k * .5, 7.4 - k * 1.5, .4), "teal", (("z", -44),), (3.2, 7 - k * 1.5, 0))
    hand(B, "teal", "gold", "night", .8)
    for y, m in ((1.4, "night"), (3.4, "night"), (6.6, "teal"), (8.4, "teal")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .3 if m == "teal" else .05, "gold" if y > 8 else None)
    stone(B, "greave_l", (0, 5.8, -2.7), 1.1, "aqua", d=.8); foot(B, "teal", "gold", "night", .7)
    # ---- the moth's wings: two sheets a side, a rib along the upper edge
    up, lo = ((.5, .44, 5.2), (.3, .8, 2)), ((.5, .42, 4.1),)
    for w, h, a, u, v, sp, e in ((24, 26, (1.4, -18.5, 3.6), (22.5, -2.5, 7), (0, 25, 0), up, (0, 1, 1.02, .98)), (18, 19, (1.6, 5.4, 3.9), (17.5, 1.5, 5.6), (0, 18, .8), lo, (0, .1, 1.0, .9))):
        s.sheet("wing_in_l", a, u, v, w, h, lambda i, j: wing(*e, sp, i, j, w, h), .2)
    s.limb("wing_in_l", [(1.4, 6, 3.4), (6.5, -4.5, 4.6), (9.4, -8, 5.8)], [1.5, 1], ["gold", "teal"]); s.limb("wing_in_l", [(1.4, 6, 3.4), (6, 9, 4.8), (8.6, 12, 5.7)], [1.2, .8], ["gold", "teal"])
    s.hang("wing_in_l"); s.mirror("wing_in_l", "wing_in_r")
    # ---- a pale train instead of a tail
    B("tail_seg", (-1.9, -.4, -.6), (1.9, .4, 6.2), "pearl"); B("tail_seg", (-2.6, -.3, 1), (2.6, .3, 4.6), "rose")
    for x in (-1, 1): B("tail_tip", (min(x * .3, x * 3.6), -.6, -1), (max(x * .3, x * 3.6), .6, 8), "pearl", (("y", x * 16),), (0, 0, 0), trim="rose"); B("tail_tip", (min(x * 1, x * 3), -.5, 7.6), (max(x * 1, x * 3), .5, 12), "rose", (("y", x * 22),), (0, 0, 0))
    mirror(s, "horn")


HELD = 1.6, 3


def weapon(s):
    """Her curved sword: a pale blade with a teal back, an open wing for a guard, pearls down the grip."""
    B = s.box; pts = [(0, -4), (-.7, -10), (-.8, -16), (0, -22), (1.5, -27), (3.4, -31)]
    for i, w in enumerate((3.2, 3.2, 3, 2.6, 1.6)):
        (xa, ya), (xb, yb) = pts[i:i + 2]; s.limb("weapon", [(xa, ya, 0), (xb, yb, 0)], [w], ["pearl"], .28); s.limb("weapon", [(xa + w * .28, ya, 0), (xb + w * .22, yb, 0)], [w * .45], ["teal"], .9)
    for k in range(3): B("weapon", (-.5, -8.6 - k * 4, -.8), (.5, -7.6 - k * 4, .8), "aqua", (("z", 45),))
    for x in (-1, 1):
        for k, (ln, a) in enumerate(((6.4, 62), (5.2, 88), (3.8, 114))): B("weapon", (-.9, -3 - ln, -.7 + k * .08), (.9, -3, .7 - k * .08), ("teal", "gold", "night")[k], (("z", x * a),), (0, -3, 0), trim="pearl")
    stone(B, "weapon", (0, -3.2, -.9), 1.5, "aqua"); B("weapon", (-1.2, -4.4, .2), (1.2, -2, 1.5), "gold", (("z", 45),))
    for k in range(5): B("weapon", (-.9, -1.2 + k * 1.7, -.9), (.9, .2 + k * 1.7, .9), "night"); B("weapon", (-1.05, .1 + k * 1.7, -1.05), (1.05, .6 + k * 1.7, 1.05), "gold")
    B("weapon", (-1.5, 7.2, -1.5), (1.5, 9.6, 1.5), "pearl"); B("weapon", (-.5, 9.4, -.5), (.5, 13, .5), "rose")
