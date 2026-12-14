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


@char("mirror", "extra", pal((200, 170, 255), (110, 80, 190), (240, 230, 255), (190, 150, 255), (50, 30, 100), (8, 4, 24)))
def _(c):
    # Gauche: a tall ornate violet mirror with a pale reflection, the caster before it with a hand raised
    c.part(circle(60, 46, 30, 38), (150, 110, 230), bevel=4.4, spec=0.5)
    c.part(circle(60, 46, 24, 32), (225, 215, 255), bevel=3.0, spec=0.7)
    c.flat(taper((46, 20), (76, 60), 5.0, 1.0), (255, 255, 255), 0.5)
    c.part(circle(60, 12, 4.2), (255, 220, 120), bevel=1.6, spec=0.7)
    hero(c, 28, 94, 40, (90, 60, 160), hair=(40, 30, 40), arm_up=0.7)


@char("dream", "extra", pal((190, 160, 255), (110, 80, 190), (255, 230, 250), (220, 170, 255), (40, 24, 90), (6, 4, 24)))
def _(c):
    # Dorothy: a crescent moon over a soft cloud bed, dream stars drifting, the dreamer asleep-standing under it
    c.part(circle(62, 30, 22), (250, 230, 160), bevel=4.0, spec=0.6)
    c.cut(circle(72, 26, 19), (60, 40, 120), 1.0)
    for (x, y, r) in ((22, 16, 3.6), (40, 8, 3.0), (86, 62, 3.4), (16, 52, 2.8), (80, 8, 2.8)):
        c.part(star(x, y, r, r * 0.35, 4), (255, 240, 200), bevel=1.2, spec=0.6)
    for (x, y, r) in ((38, 80, 12), (58, 78, 14), (78, 82, 11)):
        c.part(circle(x, y, r, r * 0.7), (236, 226, 255), bevel=3.0, spec=0.3)
    hero(c, 40, 78, 34, (150, 110, 210), hair=(250, 210, 120), arm_up=0.35)


@char("cotton", "extra", pal((255, 240, 250), (240, 170, 210), (255, 255, 255), (255, 180, 230), (130, 60, 120), (24, 8, 30)))
def _(c):
    # Charmy: a fat white sheep-cloud with a pink face, the cook in front with a spoon-wand
    for (x, y, r) in ((34, 40, 14), (52, 32, 16), (70, 40, 14), (44, 52, 14), (62, 52, 14)):
        c.part(circle(x, y, r), (250, 246, 250), bevel=3.6, spec=0.2)
    c.part(circle(52, 48, 8, 9), (250, 190, 200), bevel=2.0)
    c.dot(49, 46, 1.4, (60, 30, 50), 1.0, glow=False); c.dot(56, 46, 1.4, (60, 30, 50), 1.0, glow=False)
    hero(c, 28, 94, 36, (240, 130, 180), hair=(200, 100, 160), arm_up=0.6)


@char("painting", "extra", pal((255, 190, 120), (200, 90, 90), (255, 245, 220), (255, 160, 90), (100, 40, 50), (20, 8, 14)))
def _(c):
    # Rill: a wooden palette with paint dabs and a long brush, the painter holding it up
    c.part(poly([(30, 20), (74, 14), (92, 40), (80, 70), (50, 76), (26, 52)], round_=5.0), (190, 130, 80), bevel=3.8, spec=0.3)
    for (x, y, col) in ((44, 30, (230, 60, 60)), (60, 28, (240, 200, 60)), (74, 42, (60, 150, 230)), (66, 58, (80, 200, 100)), (48, 54, (180, 80, 220))):
        c.part(circle(x, y, 5.0), col, bevel=2.2, spec=0.7)
    c.part(taper((84, 90), (46, 36), 2.2, 1.2), (150, 100, 60), bevel=1.2)
    c.part(taper((46, 36), (38, 24), 1.6, 0.4), (240, 70, 90), bevel=1.0)
    hero(c, 24, 94, 36, (230, 120, 90), hair=(80, 50, 40), arm_up=0.5)


@char("slash", "extra", pal((230, 240, 255), (110, 130, 170), (255, 255, 255), (180, 220, 255), (40, 50, 80), (6, 8, 16)))
def _(c):
    # Jack the Ripper: three bright mana-blade slashes across the dark, a hooded stalker with a mask below
    for (x0, y0, x1, y1) in ((14, 20, 86, 58), (20, 52, 90, 16), (12, 38, 88, 36)):
        c.part(taper((x0, y0), (x1, y1), 0.6, 4.2, curve=0.1), (230, 244, 255), bevel=1.2, spec=0.8)
        c.add(blur(line([(x0, y0), (x1, y1)], 3.0, False), 2.5), (170, 220, 255), 0.5)
    c.part(poly([(42, 56), (62, 56), (68, 96), (36, 96)], round_=2.0), (46, 50, 74), bevel=2.8, spec=0.2)
    c.part(circle(52, 52, 8), (30, 34, 54), bevel=2.4)
    c.part(poly([(46, 50), (58, 50), (58, 56), (46, 56)], round_=0.5), (235, 235, 245), bevel=1.0, spec=0.5)
    c.dot(49, 52, 1.3, (255, 70, 70), 1.0); c.dot(55, 52, 1.3, (255, 70, 70), 1.0)


@char("compass", "extra", pal((255, 214, 120), (176, 120, 56), (255, 246, 210), (255, 200, 100), (90, 56, 20), (20, 12, 6)))
def _(c):
    # Letoile: a brass compass with a gold-and-red needle and cardinal ticks, the navigator beside it
    c.part(ring(62, 44, 30, 5.0), (210, 150, 60), bevel=2.6, spec=0.7)
    c.part(circle(62, 44, 25), (250, 236, 190), bevel=2.0, spec=0.3)
    for a in range(0, 360, 45):
        r = math.radians(a)
        c.flat(line([(62 + 21 * math.cos(r), 44 + 21 * math.sin(r)), (62 + 25 * math.cos(r), 44 + 25 * math.sin(r))], 1.4, False), (120, 70, 30), 1.0)
    c.part(poly([(62, 18), (67, 44), (62, 70), (57, 44)], round_=0.6), (220, 60, 50), bevel=2.0, spec=0.6)
    c.part(poly([(62, 70), (67, 44), (62, 44), (57, 44)], round_=0.4), (250, 250, 250), bevel=1.0)
    c.part(circle(62, 44, 3.4), (255, 214, 90), bevel=1.4, spec=0.8)
    hero(c, 24, 94, 36, (150, 100, 60), hair=(200, 60, 50), arm_up=0.4)


@char("game", "extra", pal((140, 240, 200), (60, 150, 120), (240, 255, 250), (120, 255, 210), (16, 70, 60), (4, 16, 16)))
def _(c):
    # Gifso: a great die and a checkered board, the game-master standing over his game
    c.part(poly([(14, 80), (86, 80), (96, 94), (4, 94)], round_=1.0), (60, 150, 120), bevel=2.4, spec=0.3)
    for i in range(5):
        for j in range(2):
            if (i + j) % 2 == 0:
                c.flat(poly([(14 + i * 14.4 - j * 5, 80 + j * 7), (28.4 + i * 14.4 - j * 5, 80 + j * 7), (29 + i * 14.4 - j * 5, 87 + j * 7), (13 + i * 14.4 - j * 5, 87 + j * 7)], round_=0.2), (220, 255, 240), 0.8)
    c.part(poly([(52, 22), (82, 22), (82, 52), (52, 52)], round_=3.4), (240, 250, 246), bevel=3.8, spec=0.6)
    for (x, y) in ((58, 28), (76, 28), (67, 37), (58, 46), (76, 46)):
        c.dot(x, y, 2.4, (30, 130, 100), 1.0, glow=False)
    hero(c, 28, 90, 38, (40, 150, 120), hair=(30, 30, 50), arm_up=0.5)


@char("water", "extra", pal((120, 200, 255), (50, 110, 200), (230, 250, 255), (110, 210, 255), (20, 50, 120), (4, 10, 30)))
def _(c):
    # Noelle: a great water dragon of waves coiling behind the caster, Valkyrie-blue armour glint
    c.part(ring(58, 56, 36, 7.0, 150, 400), (60, 150, 230), bevel=3.0, spec=0.6)
    c.part(circle(84, 30, 9, 7), (110, 190, 250), bevel=3.0, spec=0.6)
    c.part(poly([(88, 24), (100, 20), (92, 30)], round_=0.6), (230, 250, 255), bevel=1.0)
    c.dot(86, 28, 1.6, (255, 255, 255), 1.0)
    for (x, y) in ((24, 20), (44, 14), (70, 12)):
        c.part(circle(x, y, 4.0, 5.2), (190, 235, 255), bevel=2.0, spec=0.8)
    hero(c, 30, 94, 38, (60, 90, 200), hair=(210, 215, 235), arm_up=0.8)


@char("mercury", "extra", pal((210, 218, 235), (110, 120, 160), (255, 255, 255), (190, 205, 255), (40, 46, 80), (8, 10, 24)))
def _(c):
    # Nozel: liquid silver forming a great eagle with spread wings behind the caster
    c.part(poly([(50, 30), (14, 18), (4, 46), (26, 56), (40, 52), (50, 62)], round_=2.0), (200, 208, 228), bevel=3.6, spec=0.9)
    c.part(poly([(50, 30), (86, 18), (96, 46), (74, 56), (60, 52), (50, 62)], round_=2.0), (200, 208, 228), bevel=3.6, spec=0.9)
    c.part(circle(50, 36, 9, 11), (230, 236, 250), bevel=3.0, spec=0.9)
    c.part(poly([(50, 40), (58, 44), (50, 50)], round_=0.4), (250, 200, 90), bevel=1.0)
    c.dot(48, 34, 1.2, (20, 20, 40), 1.0, glow=False)
    hero(c, 50, 96, 34, (70, 80, 140), hair=(230, 230, 245), arm_up=0.2)


@char("dark", "extra", pal((150, 120, 200), (60, 40, 110), (230, 210, 255), (160, 100, 255), (20, 10, 50), (2, 2, 10)))
def _(c):
    # Yami: a long black blade of dark slashing across a violet void, the captain's black coat and bandana
    c.part(circle(50, 44, 36), (30, 18, 60), bevel=3.0, spec=0.2)
    c.part(taper((10, 84), (92, 14), 2.0, 7.0, curve=0.1), (24, 16, 40), bevel=2.0, spec=0.8)
    c.add(blur(line([(12, 82), (90, 16)], 4.0, False), 3.0), (170, 110, 255), 0.55)
    hero(c, 36, 96, 38, (20, 18, 30), hair=(20, 20, 30), arm_up=0.9)
    c.part(poly([(30, 56), (42, 56), (42, 60), (30, 60)], round_=0.4), (210, 190, 60), bevel=0.8)


@char("lightning", "extra", pal((255, 240, 120), (200, 160, 40), (255, 255, 230), (255, 240, 100), (90, 70, 10), (16, 12, 4)))
def _(c):
    # Luck: a forked bolt coming down through a gold sky onto the grinning fighter, lightning cloaking his fists
    pts = [(62, 4), (46, 30), (58, 30), (40, 58), (54, 56), (34, 88)]
    c.add(blur(line(pts, 6.0, False), 4.0), (255, 240, 120), 0.8)
    c.part(line(pts, 4.2, False), (255, 250, 200), bevel=1.4, spec=0.9)
    c.part(line([(54, 56), (76, 70), (88, 62)], 3.0, False), (255, 240, 120), bevel=1.0, spec=0.8)
    hero(c, 28, 94, 38, (230, 190, 50), hair=(250, 230, 120), arm_up=1.0)


@char("flame", "extra", pal((255, 170, 60), (200, 70, 20), (255, 240, 180), (255, 140, 40), (110, 26, 8), (22, 4, 2)))
def _(c):
    # Leopold: a lion-maned fire crown over a roaring flame, the fire mage with a hand raised, sparks
    from icon3_symbols import flame
    flame(c, 62, 84, 70, 30)
    c.part(circle(62, 36, 16), (255, 190, 80), bevel=3.0, spec=0.5)
    for k in range(8):
        a = math.radians(45 * k)
        c.part(poly([(62 + 14 * math.cos(a), 36 + 14 * math.sin(a)), (62 + 26 * math.cos(a + 0.2), 36 + 26 * math.sin(a + 0.2)), (62 + 26 * math.cos(a - 0.2), 36 + 26 * math.sin(a - 0.2))], round_=0.4), (240, 110, 30), bevel=1.4, spec=0.5)
    hero(c, 26, 94, 38, (180, 40, 30), hair=(255, 190, 60), arm_up=0.9)


@char("briar", "extra", pal((230, 90, 140), (110, 40, 80), (255, 220, 235), (255, 110, 170), (60, 14, 40), (10, 2, 8)))
def _(c):
    # Charlotte: thorned briar vines climbing round the caster, pink roses, a hand sweeping out
    for (x0, x1) in ((14, 62), (90, 40)):
        c.part(taper((x0, 96), (x1, 14), 2.6, 1.0, curve=0.3), (60, 130, 70), bevel=1.4, spec=0.3)
    for (x, y) in ((24, 70), (36, 52), (80, 60), (66, 36), (52, 22)):
        c.part(poly([(x, y - 4), (x + 3, y), (x, y + 4)], round_=0.3), (110, 170, 80), bevel=0.8)
    for (x, y) in ((70, 24), (40, 36), (82, 70)):
        c.part(circle(x, y, 7.0), (236, 80, 130), bevel=3.0, spec=0.6)
        c.part(circle(x, y, 3.2), (255, 170, 200), bevel=1.4, spec=0.7)
    hero(c, 46, 94, 38, (150, 40, 90), hair=(180, 40, 60), arm_up=0.7)


@char("explosion", "extra", pal((255, 150, 60), (190, 60, 20), (255, 240, 180), (255, 120, 40), (100, 24, 10), (20, 4, 2)))
def _(c):
    # Mereoleona: a fiery blast bursting from a raised fist, shock rays and rubble
    c.add(blur(circle(66, 34, 28), 5.0), (255, 190, 80), 0.7)
    for k in range(12):
        a = math.radians(30 * k)
        c.part(taper((66 + 10 * math.cos(a), 34 + 10 * math.sin(a)), (66 + 32 * math.cos(a), 34 + 32 * math.sin(a)), 4.0, 0.6), (255, 150 + 6 * (k % 3), 50), bevel=1.2, spec=0.5)
    c.part(circle(66, 34, 12), (255, 236, 150), bevel=3.0, spec=0.7)
    for (x, y) in ((40, 70), (88, 74), (24, 52), (92, 50)):
        c.part(poly([(x - 3, y), (x, y - 3), (x + 3, y), (x, y + 3)], round_=0.3), (120, 90, 70), bevel=1.0)
    hero(c, 26, 94, 40, (190, 40, 30), hair=(220, 40, 40), arm_up=1.0)


@char("thread", "extra", pal((255, 190, 120), (170, 80, 60), (255, 240, 220), (255, 170, 110), (90, 36, 30), (18, 6, 6)))
def _(c):
    # Vanessa: a web of crimson threads spun between her fingers, three bobbins and a drifting needle
    pts = [(20, 20), (82, 30), (30, 52), (88, 62), (24, 80)]
    for i in range(len(pts) - 1):
        c.part(line([pts[i], pts[i + 1]], 1.8, False), (240, 90, 80), bevel=0.8, spec=0.6)
    for (x0, y0, x1, y1) in ((20, 20, 30, 52), (82, 30, 88, 62), (30, 52, 24, 80)):
        c.flat(line([(x0, y0), (x1, y1)], 1.2, False), (255, 200, 170), 0.8)
    for (x, y) in ((20, 20), (82, 30), (88, 62)):
        c.part(circle(x, y, 4.0), (230, 170, 120), bevel=2.0, spec=0.7)
    c.part(taper((60, 8), (74, 44), 1.0, 0.4), (240, 240, 250), bevel=0.8, spec=0.9)
    hero(c, 46, 96, 38, (150, 50, 70), hair=(120, 70, 140), arm_up=0.6)
