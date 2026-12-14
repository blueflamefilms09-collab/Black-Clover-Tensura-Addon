"""Icon forge v3: CHARACTER icons for the grimoire magics that belong to one hero of the anime (owner request: "William Vangeance's World Tree Magic should show William and a
giant magical tree behind him; Asta's his own signature, the same for the others"). Each is a symbol scene (0..100 units) like the other forge icons, with a small
pixel hero (a figure helper: head, cloak, arms, a pose) in front of the magic's own sign, painted by the same pixel painter (pxr), so they match the Veldanava and
Sharingan quality. Written as plain stills over grimoire/<key>.png by write_characters.py (the old picture is kept under textures/skill_old/).
"""
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "skills"))
from icon3_lib import blur, circle, line, poly, ring, star, taper  # noqa: E402
from icon3_symbols import pal, M                                    # noqa: E402

CHARS = []


def char(key, cls, palette):
    def deco(fn):
        CHARS.append(dict(id=key, cls=cls, pal=palette, fn=fn))
        return fn
    return deco


def hero(c, x, y, h, cloak, skin=(236, 190, 150), hair=(60, 40, 30), arm_up=0.0, cape=True):
    """A small pixel hero standing with his feet at (x, y), h units tall: legs, cloak, head, hair, one arm raised by arm_up (0 down .. 1 up)."""
    s = h / 40.0
    c.part(poly([(x - 4 * s, y - 14 * s), (x - 1 * s, y - 14 * s), (x - 1 * s, y), (x - 5 * s, y)], round_=0.6), (50, 44, 60), bevel=1.2)
    c.part(poly([(x + 1 * s, y - 14 * s), (x + 4 * s, y - 14 * s), (x + 5 * s, y), (x + 1 * s, y)], round_=0.6), (50, 44, 60), bevel=1.2)
    if cape:
        c.part(poly([(x - 8 * s, y - 32 * s), (x + 8 * s, y - 32 * s), (x + 11 * s, y - 8 * s), (x - 11 * s, y - 8 * s)], round_=1.2), cloak, bevel=2.2, spec=0.3)
    c.part(poly([(x - 5 * s, y - 32 * s), (x + 5 * s, y - 32 * s), (x + 5 * s, y - 14 * s), (x - 5 * s, y - 14 * s)], round_=1.0), cloak, bevel=2.0, spec=0.3)
    ax, ay = x + 6 * s, y - 30 * s
    tip = (ax + 5 * s * arm_up + 2 * s, ay - 14 * s * arm_up + 10 * s * (1 - arm_up))
    c.part(taper((ax, ay), tip, 2.2 * s, 1.8 * s), cloak, bevel=1.2)
    c.part(circle(tip[0], tip[1], 2.0 * s), skin, bevel=1.0)
    c.part(circle(x, y - 38 * s, 5.4 * s), skin, bevel=2.0, spec=0.3)
    c.part(poly([(x - 6 * s, y - 38 * s), (x - 4 * s, y - 45 * s), (x + 3 * s, y - 46 * s), (x + 6 * s, y - 40 * s), (x + 4 * s, y - 40 * s), (x, y - 42 * s), (x - 3 * s, y - 39 * s)], round_=0.8), hair, bevel=1.6)
    return tip


@char("world_tree", "extra", pal((120, 220, 100), (60, 140, 70), (220, 255, 190), (110, 255, 130), (22, 70, 40), (4, 16, 10)))
def _(c):
    # a giant world tree behind William: wide crown of three leaf clouds, a thick trunk with roots, and William before it casting with a raised hand
    for (cx, cy, r) in ((50, 26, 17), (30, 36, 13), (70, 36, 13), (40, 20, 11), (60, 20, 11)):
        c.part(circle(cx, cy, r, r * 0.82), (56, 150, 70), bevel=4.2, spec=0.25)
    c.part(circle(50, 22, 12, 9), (86, 190, 94), bevel=3.0, spec=0.35)
    c.part(poly([(44, 40), (56, 40), (60, 76), (68, 90), (32, 90), (40, 76)], round_=2.0), (110, 74, 44), bevel=3.6, spec=0.2)
    for (x0, x1) in ((40, 22), (60, 78), (46, 40), (54, 62)):
        c.part(taper((x0, 84), (x1, 94), 3.0, 1.0), (96, 62, 38), bevel=1.2)
    for (x, y) in ((24, 30), (50, 14), (76, 30), (36, 40), (64, 40)):
        c.dot(x, y, 1.6, (230, 255, 200), 0.95, glow=True)
    tip = hero(c, 30, 90, 40, (40, 80, 150), hair=(220, 210, 120), arm_up=0.9)
    c.add(blur(circle(tip[0], tip[1], 5), 2.5), (170, 255, 170), 0.9)


@char("anti_magic", "extra", pal((230, 230, 240), (120, 120, 140), (255, 255, 255), (255, 80, 70), (36, 20, 28), (6, 4, 8)))
def _(c):
    # Asta: the black five-leaf demon-slayer sword held high, a five-leaf clover on the dark behind, his spiky hair and bared shoulder
    for k in range(5):
        a = math.radians(-90 + 72 * k)
        c.part(circle(50 + 20 * math.cos(a), 36 + 20 * math.sin(a), 11), (150, 40, 44), bevel=3.2, spec=0.5)
    c.part(circle(50, 36, 9), (20, 18, 26), bevel=2.0)
    c.flat(line([(50, 36), (50, 70)], 1.4, False), (200, 60, 60), 0.9)
    c.part(poly([(44, 6), (56, 6), (58, 48), (50, 56), (42, 48)], round_=1.0), (18, 16, 24), bevel=2.8, spec=0.7)
    c.flat(line([(50, 8), (50, 50)], 1.2, False), (255, 255, 255), 0.55)
    c.part(poly([(40, 56), (60, 56), (60, 60), (40, 60)], round_=0.8), (170, 150, 80), bevel=1.6, spec=0.6)
    c.part(taper((50, 60), (50, 70), 2.0, 2.0), (90, 60, 40), bevel=1.2)
    hero(c, 50, 96, 34, (30, 70, 60), hair=(225, 225, 235), arm_up=0.8, cape=False)
    c.add(blur(poly([(46, 6), (54, 6), (54, 48), (50, 54), (46, 48)], round_=0.4), 3), (255, 120, 110), 0.18)


@char("star", "extra", pal((255, 224, 120), (120, 90, 200), (255, 250, 220), (255, 240, 130), (40, 24, 100), (6, 4, 26)))
def _(c):
    # Star Magic: a great four-point star falling in a tail of smaller stars over the caster, who points up at it
    c.add(blur(circle(62, 34, 20), 5.0), (255, 230, 140), 0.55)
    for (x, y, r) in ((22, 14, 4.5), (36, 8, 3.4), (84, 12, 3.8), (88, 44, 3.0), (14, 40, 3.0)):
        c.part(star(x, y, r, r * 0.35, 4), (255, 240, 170), bevel=1.4, spec=0.6)
    c.part(taper((16, 12), (58, 32), 1.0, 5.0), (255, 214, 110), bevel=1.2, spec=0.4)
    c.part(star(64, 36, 26, 8, 4), (255, 226, 120), bevel=3.4, spec=0.7)
    c.part(circle(64, 36, 6), (255, 252, 220), bevel=2.0, spec=0.8)
    tip = hero(c, 30, 94, 34, (70, 60, 150), hair=(40, 30, 60), arm_up=1.0)


@char("wind", "extra", pal((130, 230, 190), (60, 160, 150), (230, 255, 245), (120, 255, 210), (16, 74, 70), (4, 18, 20)))
def _(c):
    # Wind Magic: a green four-leaf clover over a great wind spiral, the caster below with his cloak and a hand thrown out, blades of wind flying from it
    for k in range(4):
        a = math.radians(-45 + 90 * k)
        c.part(circle(50 + 13 * math.cos(a), 30 + 13 * math.sin(a), 9), (60, 190, 110), bevel=3.2, spec=0.4)
    c.part(circle(50, 30, 6), (110, 230, 150), bevel=2.0, spec=0.5)
    for (r, a0, a1) in ((40, 200, 340), (30, 20, 160)):
        c.part(ring(50, 62, r, 3.4, a0, a1), (200, 255, 240), bevel=1.2, spec=0.6)
    for y in (66, 76, 86):
        c.flat(taper((56, y), (94, y - 4), 3.0, 0.4), (210, 255, 240), 0.8)
    hero(c, 34, 94, 34, (50, 120, 70), hair=(20, 20, 30), arm_up=0.45)
