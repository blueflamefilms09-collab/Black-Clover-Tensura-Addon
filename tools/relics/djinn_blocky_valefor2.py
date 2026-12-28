"""Valefor's second look: the violet plate, silver trim and white lightning of the game's own set, and from his picture in Magi the fox: great ears, white hair and collar, paws, nine tails with violet tips, the red jewel."""
import math
from djinn_blocky_parts import foot, frame, hand, locks, mirror, ring, stone

BOLT = ["...w", "..w.", ".ww.", "ww..", ".www", "..w.", ".w..", "w..."]


def build(s):
    B, Z = s.box, s.bolt
    frame(B, "violet", "silver"); locks(s, "fur", 15, tip="dusk")
    B("crest", (-4.6, -7.7, -4.75), (4.6, -6.5, -4.2), "silver"); stone(B, "crest", (0, -7.2, -4.8), 1.5, "fox", "silver")
    for x in (-1, 1):
        for k in range(2): B("crest", (min(x * (1.9 + k * 1.3), x * (3.1 + k * 1.3)), -6.7, -4.65), (max(x * (1.9 + k * 1.3), x * (3.1 + k * 1.3)), -5.2 + k * 1.5, -4.15), "fur")
        for k in range(3): B("helm", (min(x * 4.3, x * 5.4), -3.4 + k * 1.4, -3.2 + k * .5), (max(x * 4.3, x * 5.4), -1.6 + k * 1.4, -.8 + k * .5), "fur", (("z", -x * (18 + k * 8)),))
    # ---- the great ears: steps of fur round a violet hollow
    for k, (w, h) in enumerate(((5.4, 1.7), (4.8, 1.7), (3.8, 1.7), (2.5, 1.6), (1.2, 1.4))):
        y = -8 - k * 1.45; r = (("z", 22), ("y", 14)); at = (3, -8, 0)
        B("horn_l", (3 - w / 2, y - h, -.5), (3 + w / 2, y, 1.1), "fur" if k < 4 else "dusk", r, at)
        if k < 4: B("horn_l", (3 - w * .27, y - h - (k == 3) * .3, -.8), (3 + w * .27, y, -.3), "dusk" if k % 3 else "rose", r, at)
    B("horn_l", (5.2, -11.6, -.4), (6.2, -10.2, 1), "silver", (("z", 45),))
    # ---- body
    for x in (-1, 1):
        a, b = sorted((x * .1, x * 4.3)); B("chest", (a, 1, -2.75), (b, 5.6, -1.95), "violet", (("y", x * 5),), (0, 3, -2.4), trim="silver")
        a, b = sorted((x * .2, x * 3.7))
        for k in range(2): B("chest", (a, 5.9 + k * 1.8, -2.45), (b, 7.5 + k * 1.8, -1.95), "sash")
        a, b = sorted((x * 3.95, x * 4.3)); B("chest", (a, 1, -2.2), (b, 8.8, 2.2), "sash")
        for k in range(4): B("chest", (min(x * k * 1.25, x * (k * 1.25 + 1.7)), -.6 + (3 - k) * .55, -3.5 + k * .2), (max(x * k * 1.25, x * (k * 1.25 + 1.7)), 1.6 + (3 - k) * .75, -2.3), "fur", (("z", x * (6 + k * 7)),))      # the white collar
        for k in range(3): B("chest", (min(x * (1 + k * 1.4), x * (3 + k * 1.4)), -1, 1.6 - (k == 2) * 1.2), (max(x * (1 + k * 1.4), x * (3 + k * 1.4)), 1.8 - k * .3, 3.2 - (k == 2)), "fur", (("z", x * k * 7),))
    B("chest", (-4.3, .4, 1.95), (4.3, 9.4, 2.55), "violet", trim="silver", back=BOLT)
    stone(B, "chest", (0, 3.9, -3.2), 1.25, "boom", "silver"); B("chest", (-.4, 5.3, -3.2), (.4, 8, -2.7), "crim")
    B("belt", (-4.35, 9.3, -2.35), (4.35, 11, 2.35), "sash", trim="silver"); stone(B, "belt", (0, 10.2, -2.9), 1.6, "fox", "silver")
    B("belt", (-1.2, 11.4, -2.8), (1.2, 18.4, -2.35), "violet", trim="silver")
    for x in (-1, 1):
        for a, b, z0, z1, ln, r in ((1.3, 4.6, -2.95, -2.4, 8.4, (("x", -4), ("z", -x * 5))), (4.3, 4.85, -2.6, 2.6, 9, (("z", -x * 7),)), (.1, 4.7, 2.4, 2.95, 9.6, (("x", 6), ("z", -x * 3)))):
            a, b = sorted((x * a, x * b)); B("belt", (a, 10.8, z0), (b, 10.8 + ln, z1), "fur", r, (x * 3, 11, 0), trim="dusk")
    # ---- the arm: violet shoulder with a bolt, fur in steps, a dark hand
    B("pauldron_l", (-1.3, -3, -2.6), (3.6, -.9, 2.6), "violet", (("z", 8),), (0, -2, 0), trim="silver")
    B("pauldron_l", (.9, -1.3, -2.5), (3.75, 1, 2.5), "fur", (("z", 12),), (2, -1, 0)); B("pauldron_l", (1.2, .5, -2.4), (3.65, 2.2, 2.4), "fur", (("z", 14),), (2, 1, 0))
    Z("pauldron_l", [(2, -3), (3.2, -4.8), (2.6, -5.4), (4.2, -7.8)], 0, .6)
    for y, m in ((2, "sash"), (3.8, "fur"), (5.4, "fur")): ring(B, "vambrace_l", -1.2, 3.2, -2.2, 2.2, y, 1.6, m, .4 if m == "fur" else .05)
    B("vambrace_l", (-1.6, 7, -2.6), (3.6, 7.9, 2.6), "silver"); B("vambrace_l", (3.4, 6.9, -.7), (4, 8, .7), "fox", (("x", 45),))
    hand(B, "sash", "silver", "violet")
    # ---- the leg: a paw
    for y, m in ((1.4, "sash"), (3.2, "sash"), (6.4, "fur"), (8.2, "fur")): ring(B, "greave_l", -2.15, 2.15, -2.2, 2.2, y, 1.8, m, .5 if m == "fur" else .05)
    B("greave_l", (-2.35, 5.3, -2.4), (2.35, 6.2, 2.4), "silver"); stone(B, "greave_l", (0, 5.7, -2.6), 1, "fox", "silver", .8)
    foot(B, "fur", "dusk", long=.7)
    # ---- nine tails: four on each side in the wing pieces, the ninth is the chain of links
    for a, up, ln, k in ((62, 13, 20, 0), (84, 7, 21, 1), (106, 1, 20, 2), (128, -3, 17, 3)):
        r = math.radians(a); dx, dy = math.sin(r), -math.cos(r); at = [1.2 + k * .2, 8.6 + k * .7, 3 + k * .5]
        pts = [tuple(at)] + [(at[0] + dx * ln * t, at[1] + dy * ln * t - up * t * t, at[2] + 2.6 * math.sin(math.pi * t) + 1.5 * t) for t in (.16, .34, .54, .72, .87, 1)]
        s.limb("wing_in_l", pts, [2, 3.2, 4.3, 4.3, 3.2, 1.7], ["fur", "fur", "fur", "fur", "dusk", "dusk"], .8)
    s.hang("wing_in_l"); s.mirror("wing_in_l", "wing_in_r")
    B("tail_seg", (-1.7, -1.7, -.6), (1.7, 1.7, 6.2), "fur"); B("tail_seg", (-2.2, -2.2, 1.6), (2.2, 2.2, 5), "fur")
    B("tail_tip", (-3, -3, -1), (3, 3, 5), "fur"); B("tail_tip", (-2.6, -2.6, 4.6), (2.6, 2.6, 8.6), "dusk"); B("tail_tip", (-1.6, -1.6, 8.2), (1.6, 1.6, 12), "dusk"); B("tail_tip", (-.7, -.7, 11.6), (.7, .7, 14), "fox")
    mirror(s, "horn")


HELD = 1.1, 2


def weapon(s):
    """A fang: a short thick blade that bends forward, a bolt in it, a fox's cuff for a guard."""
    B, Z = s.box, s.bolt; pts = [(0, -3.6), (-.3, -8), (0, -12), (.9, -15.6), (2.4, -18.6), (4, -20.6)]
    for i, w in enumerate((4, 3.9, 3.4, 2.5, 1.3)):
        (xa, ya), (xb, yb) = pts[i:i + 2]; s.limb("weapon", [(xa, ya, 0), (xb, yb, 0)], [w], ["silver"], .26); s.limb("weapon", [(xa + w * .2, ya, 0), (xb + w * .15, yb, 0)], [w * .5], ["violet"], .75)
    for z in (-.85, .85): Z("weapon", [(.4, -4.4), (-.7, -7), (.3, -8.4), (-.5, -11.4), (.6, -13)], z, .45)
    for k, (w, y) in enumerate(((3, -4.4), (2.5, -3), (2, -1.8))): B("weapon", (-w, y, -1.5 + k * .2), (w, y + 1.6, 1.5 - k * .2), "fur" if k < 2 else "silver")
    B("weapon", (-1, -4, -2), (1, -2, 2), "fox", (("z", 45),))
    for k in range(4): B("weapon", (-1, -.4 + k * 1.6, -1), (1, .9 + k * 1.6, 1), "sash"); B("weapon", (-.85, .8 + k * 1.6, -.85), (.85, 1.3 + k * 1.6, .85), "silver")
    B("weapon", (-1.4, 5.8, -1.4), (1.4, 7.8, 1.4), "silver"); B("weapon", (-.9, 7.4, -.9), (.9, 9.2, .9), "fur"); B("weapon", (-.6, 9, -.6), (.6, 11, .6), "dusk")
