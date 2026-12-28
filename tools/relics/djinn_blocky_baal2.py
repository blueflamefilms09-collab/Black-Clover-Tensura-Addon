"""Baal's second look (owner, 2026-12-28: "the same design the original had, its Minecraft blockiness, but the new claws, his tail and stuff"): helm, horns, chest, wheel, drums and wings of the first one,
with the scaled arms and claws, the clawed feet, the tail, the long blue hair, the white robe and the red tassel of his picture in Magi."""
import djinn_blocky_baal as first
from djinn_blocky_parts import ring


def build(s):
    first.build(s)
    B, Z = s.box, s.bolt
    for p in ("vambrace_l", "vambrace_r", "gauntlet_l", "gauntlet_r", "greave_l", "greave_r", "belt"): del s.pieces[p]
    # ---- the left arm (x -1..3): rows of scales, a gold bracelet, fins on the outside, a hand of claws
    for k, (y, m) in enumerate(((1.4, "scale"), (3.2, "scale"), (5.0, "deep"))): ring(B, "vambrace_l", -1.25, 3.25, -2.25, 2.25, y, 1.8, m)
    B("vambrace_l", (-1.7, 6.7, -2.7), (3.7, 7.9, 2.7), "gold")
    B("vambrace_l", (3.5, 6.6, -.8), (4.1, 8, .8), "bolt", (("x", 45),))
    for k, (y, ln) in enumerate(((2.2, 2.2), (4.0, 3), (5.8, 3.8))):
        B("vambrace_l", (3.2, y - .5, -.45), (3.2 + ln * .6, y + .7, .45), "scale", (("z", -38),), (3.2, y, 0))
        B("vambrace_l", (3.2 + ln * .5, y - .3, -.35), (3.2 + ln, y + .4, .35), "belly", (("z", -38),), (3.2, y, 0))
    ring(B, "gauntlet_l", -1.4, 3.4, -2.4, 2.4, 7.9, 2.3, "scale", .3)
    for k in range(4):
        z = -2.55 + k * 1.32; out = (-14, -5, 5, 14)[k]
        B("gauntlet_l", (1.3, 10, z), (3.3, 11.7, z + 1.12), "deep", (("x", -out),), (2, 10, z + .5))
        B("gauntlet_l", (1.55, 11.4, z + .12), (3.0, 13, z + 1), "claw", (("x", -out), ("z", 10)), (2, 10, z + .5))
        B("gauntlet_l", (1.75, 12.8, z + .28), (2.6, 14.2, z + .84), "claw", (("x", -out), ("z", 18)), (2, 10, z + .5))
    B("gauntlet_l", (-1.6, 9.2, -3.1), (-.2, 11, -1.8), "deep", (("x", -18),))
    B("gauntlet_l", (-1.4, 10.8, -3.5), (-.4, 12.4, -2.6), "claw", (("x", -8),))
    # ---- the left leg (x -2..2)
    for y, m in ((1.6, "scale"), (3.4, "scale"), (6.2, "deep"), (8.0, "scale")): ring(B, "greave_l", -2.2, 2.2, -2.25, 2.25, y, 1.8, m, .3)
    B("greave_l", (-1.3, 4.4, -3.3), (1.3, 7, -2.5), "gold", (("z", 45),))
    B("greave_l", (-.6, 5.1, -3.7), (.6, 6.3, -3), "bolt", (("z", 45),))
    B("greave_l", (-2.7, 9.8, -2.7), (2.7, 10.6, 2.7), "gold")
    B("greave_l", (-2.5, 10.5, -3.2), (2.5, 12, 2.6), "scale")
    for k in range(3):
        x = -2.45 + k * 1.7; t = (14, 0, -14)[k]
        B("greave_l", (x, 10.7, -4.9), (x + 1.5, 12, -3), "deep", (("y", t),), (x + .75, 11, -3))
        B("greave_l", (x + .2, 11, -6.2), (x + 1.3, 12, -4.7), "claw", (("y", t),), (x + .75, 11, -3))
        B("greave_l", (x + .45, 11.4, -7.1), (x + 1.05, 12, -6), "claw", (("y", t),), (x + .75, 11, -3))
    B("greave_l", (-.6, 10.9, 2.4), (.6, 12, 4.2), "claw")
    B("greave_l", (2.4, 7.4, -.4), (4, 8.6, .4), "belly", (("z", -40),), (2.4, 8, 0))
    # ---- belt: his gold wheel, the white robe open in front over the blue sash
    B("belt", (-4.35, 9.3, -2.35), (4.35, 11.3, 2.35), "iron")
    B("belt", (-4.5, 9.1, -2.5), (4.5, 9.6, 2.5), "gold")
    B("belt", (-1.7, 8.6, -3.3), (1.7, 12, -2.4), "gold")
    B("belt", (-1.7, 8.6, -3.2), (1.7, 12, -2.5), "gold", (("z", 45),))
    B("belt", (-.8, 9.5, -3.8), (.8, 11.1, -3), "bolt", (("z", 45),))
    B("belt", (-1.3, 11.6, -2.9), (1.3, 18.2, -2.4), "cloth", trim="gold")
    for x in (-1, 1):
        a, b = sorted((x * 1.9, x * 4.7)); B("belt", (a, 11, -3), (b, 19.4, -2.4), "white", (("x", -5), ("z", -x * 5)), (x * 3, 11, -2.6), trim="gold")
        a, b = sorted((x * 4.4, x * 5)); B("belt", (a, 11, -2.6), (b, 20, 2.6), "white", (("z", -x * 7),), (x * 4.6, 11, 0), trim="gold")
        a, b = sorted((x * .1, x * 4.8)); B("belt", (a, 11, 2.4), (b, 20.6, 3), "white", (("x", 7), ("z", -x * 3)), (0, 11, 2.6), trim="gold")
    # ---- the red tassel under the chest gem, the long blue hair in its gold ring
    B("chest", (-.6, 5.2, -3.1), (.6, 6, -2.5), "gold")
    B("chest", (-.5, 5.9, -3), (.5, 8.8, -2.5), "crim")
    B("helm", (-1.7, -9.6, 4.2), (1.7, -7.2, 6.8), "gold")
    for x, w, a, ln, m in ((0, 3.4, 9, 11.5, "hair"), (-2.7, 2.6, 12, 9.5, "hair"), (2.7, 2.6, 12, 10.4, "hair")):
        B("helm", (x - w / 2, -8.2, 4.9 + (w > 3) * .3), (x + w / 2, -8.2 + ln, 6.3 + (w > 3) * .4), m, (("x", a), ("z", -x * 1.5)), (x, -8.2, 5.6))
    B("helm", (-1.3, 2.6, 6.5), (1.3, 8.4, 7.7), "hair", (("x", -3),))
    B("helm", (-.7, 8, 6.7), (.7, 11.4, 7.5), "hair", (("x", -6),))
    for x, y in ((-2.6, .8), (2.8, 1.8)): B("helm", (x - .8, y - .4, 6.3), (x + .8, y + 3.6, 7.2), "hair", (("z", -x * 2),))
    for x in (-1, 1): B("crest", (min(x * 2.6, x * 4.2), -6.6, -4.9), (max(x * 2.6, x * 4.2), -4.4 + x * .5, -4.3), "hair")
    # ---- the tail: five links and a tip of lightning
    B("tail_seg", (-1.9, -1.8, -.6), (1.9, 1.7, 6.2), "deep")
    for z, k in ((-.2, .55), (2.9, .3)):
        B("tail_seg", (-1.9 - k, -1.8 - k, z), (1.9 + k, 1.7 + k * .5, z + 2.3), "scale")
        B("tail_seg", (-.45, -3.7 - k, z + .3), (.45, -1.9, z + 1.7), "belly", (("x", 28),))
    B("tail_seg", (-1.3, 1.5, -.4), (1.3, 2.15, 6), "belly")
    B("tail_tip", (-2.6, -2.4, -1), (2.6, 2.4, 3.4), "scale"); B("tail_tip", (-1.9, -1.8, 3), (1.9, 1.8, 7), "deep"); B("tail_tip", (-2.4, -2.2, 6.4), (2.4, 2.2, 7.8), "gold")
    for a, b, w in ((7.4, 12, 1.5), (11.6, 16, 1), (15.6, 19, .5)): B("tail_tip", (-w, -w, a), (w, w, b), "bolt")
    for x in (-1, 1): B("tail_tip", (min(x * 1.6, x * 2.6), -.5, 5), (max(x * 1.6, x * 2.6), .5, 12), "claw", (("y", x * 24),), (x * 2, 0, 6))
    for p in ("vambrace", "gauntlet", "greave"): s.mirror(p + "_l", p + "_r")


HELD = 1.75, 3                                                                  # blocks long, the height of the fist


def weapon(s):
    """His straight sword: a white blade with a dark fuller and a bolt running up it, two scaled claws for a guard, a red grip."""
    B, Z = s.box, s.bolt
    B("weapon", (-1.7, -31, -.45), (1.7, -4, .45), "white")
    B("weapon", (-.75, -29, -.75), (.75, -4, .75), "deep")
    for w, y in ((1.35, 32.6), (.9, 34.2), (.45, 35.8)): B("weapon", (-w, -y, -.4), (w, -y + 2, .4), "white")
    for z in (-.8, .8): Z("weapon", [(-.3, -5), (.45, -9), (-.45, -11), (.4, -16), (-.4, -18), (.35, -23), (-.2, -25), (.1, -29)], z, .42)
    B("weapon", (-2.6, -4.6, -1.3), (2.6, -2.2, 1.3), "gold")
    B("weapon", (-1, -4.4, -1.8), (1, -2.4, 1.8), "bolt", (("z", 45),))
    for x in (-1, 1):
        for (a, b, y0, y1, m, r) in ((2.2, 5.2, -4.2, -2.3, "scale", 14), (4.4, 6.2, -7.2, -3.4, "deep", 6), (4.2, 5.4, -10, -6.8, "claw", -14), (3.7, 4.4, -12, -9.6, "claw", -26)):
            B("weapon", (min(x * a, x * b), y0, -.95), (max(x * a, x * b), y1, .95), m, (("z", x * r),))
        B("weapon", (min(x * 3, x * 4), -5.4, -.6), (max(x * 3, x * 4), -3.8, .6), "claw", (("z", x * 20),))
    for k in range(5): B("weapon", (-.95, -2.2 + k * 1.7, -.95), (.95, -.7 + k * 1.7, .95), "crim"); B("weapon", (-.8, -.8 + k * 1.7, -.8), (.8, -.4 + k * 1.7, .8), "gold")
    B("weapon", (-1.4, 6.2, -1.4), (1.4, 8.4, 1.4), "gold")
    B("weapon", (-.8, 8, -.8), (.8, 9.6, .8), "bolt", (("z", 45),))
