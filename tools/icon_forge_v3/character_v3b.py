"""Icon forge v3, second batch (5.96.0): the remaining CHARACTER magics, same painter and hero helper as character_v3.py. Zora, Klaus, Kirsch, Karna, Finral, Julius, Mimosa, Kaiser, Nacht, Grey, Gordon, Henry,
Secre, Zagred, Vanica, Zenon, Dante, Lucius and Mars each stand before their magic's own sign. Plain stills over grimoire/<key>.png via write_characters.py (old pictures are kept in textures/skill_old/)."""
import math
from character_v3 import char, hero
from icon3_lib import blur, circle, line, poly, ring, star, taper
from icon3_symbols import pal


def glow(c, tip, col, r=5):
    c.add(blur(circle(tip[0], tip[1], r), 2.5), col, 0.85)


@char("ash", "extra", pal((200, 200, 205), (90, 90, 100), (245, 245, 250), (255, 150, 90), (40, 40, 46), (8, 8, 10)))
def _(c):  # Zora: drifting ash clouds and sparks round a grinning caster
    for (x, y, r) in ((30, 24, 14), (56, 18, 16), (76, 34, 12), (44, 36, 11)):
        c.part(circle(x, y, r, r * 0.8), (150, 150, 158), bevel=3.0, spec=0.2)
    for (x, y) in ((20, 50), (84, 56), (70, 70), (60, 46), (88, 22)):
        c.dot(x, y, 1.5, (255, 160, 90), 0.9, glow=True)
    glow(c, hero(c, 34, 94, 36, (60, 60, 70), hair=(30, 30, 30), arm_up=0.6), (230, 230, 240))


@char("steel", "extra", pal((180, 200, 220), (90, 110, 140), (240, 248, 255), (150, 220, 255), (30, 40, 56), (6, 8, 14)))
def _(c):  # Klaus: a great steel blade and shield plates floating behind him
    for (x, rot) in ((28, -8), (72, 8)):
        c.part(poly([(x - 8, 22), (x + 8, 22), (x + 10, 58), (x, 70), (x - 10, 58)], round_=1.2), (170, 190, 210), bevel=3.0, spec=0.8)
    c.part(poly([(45, 4), (55, 4), (57, 56), (50, 64), (43, 56)], round_=1.0), (210, 225, 240), bevel=2.8, spec=0.9)
    c.flat(line([(50, 6), (50, 56)], 1.2, False), (255, 255, 255), 0.6)
    glow(c, hero(c, 50, 96, 34, (50, 70, 110), hair=(240, 240, 235), arm_up=0.5), (200, 230, 255))


@char("cherry_blossom", "extra", pal((255, 190, 215), (200, 110, 150), (255, 240, 246), (255, 160, 200), (92, 40, 66), (20, 8, 16)))
def _(c):  # Kirsch: a big cherry tree in bloom, petals streaming, the caster in front
    c.part(poly([(46, 44), (54, 44), (57, 90), (43, 90)], round_=1.6), (100, 66, 56), bevel=2.8)
    for (x, y, r) in ((50, 24, 18), (30, 34, 13), (70, 34, 13), (40, 18, 11), (60, 18, 11)):
        c.part(circle(x, y, r, r * 0.85), (250, 170, 200), bevel=3.6, spec=0.3)
    for (x, y) in ((16, 52), (30, 62), (82, 50), (90, 66), (70, 74), (22, 74)):
        c.part(circle(x, y, 2.2, 1.4), (255, 215, 230), bevel=0.8)
    glow(c, hero(c, 30, 94, 36, (230, 130, 170), hair=(250, 210, 120), arm_up=0.85), (255, 200, 225))


@char("light", "extra", pal((255, 244, 200), (230, 200, 110), (255, 255, 245), (255, 240, 150), (70, 56, 24), (14, 10, 4)))
def _(c):  # Karna / Lemiel: a crescent moon with a shaft of pale light
    c.add(blur(circle(62, 30, 24), 6), (255, 244, 190), 0.55)
    c.part(ring(62, 30, 20, 8, 40, 320), (255, 246, 205), bevel=3.2, spec=0.7)
    for (x, y, r) in ((20, 14, 3), (88, 12, 2.6), (14, 44, 2.4)):
        c.part(star(x, y, r, r * 0.35, 4), (255, 250, 220), bevel=1.2, spec=0.6)
    c.flat(poly([(54, 40), (70, 40), (84, 96), (40, 96)], round_=0.5), (255, 250, 210), 0.25)
    glow(c, hero(c, 38, 94, 36, (40, 60, 130), hair=(60, 60, 80), arm_up=0.7), (255, 245, 200))


@char("spatial", "extra", pal((150, 230, 200), (60, 140, 120), (230, 255, 245), (130, 255, 220), (20, 64, 56), (4, 14, 14)))
def _(c):  # Finral: a green portal ring with a hand coming through
    c.add(blur(circle(62, 42, 26), 6), (120, 255, 210), 0.4)
    c.part(ring(62, 42, 24, 5, 0, 360), (110, 235, 200), bevel=2.6, spec=0.6)
    c.part(circle(62, 42, 18), (8, 40, 40), bevel=1.0)
    c.part(taper((62, 56), (74, 36), 3.0, 2.4), (236, 190, 150), bevel=1.0)
    for (x, y) in ((40, 20), (88, 22), (86, 70)):
        c.dot(x, y, 1.6, (200, 255, 235), 0.9, glow=True)
    glow(c, hero(c, 28, 94, 36, (50, 110, 90), hair=(70, 60, 40), arm_up=0.8), (150, 255, 220))


@char("time", "extra", pal((255, 230, 150), (200, 160, 70), (255, 250, 225), (255, 220, 120), (70, 52, 20), (14, 10, 4)))
def _(c):  # Julius: a great clock face with hands, sand and cracks of time round the wizard king
    c.part(ring(50, 38, 28, 4, 0, 360), (240, 205, 110), bevel=3.0, spec=0.7)
    c.part(circle(50, 38, 24), (60, 48, 28), bevel=1.2)
    for k in range(12):
        a = math.radians(30 * k)
        c.flat(line([(50 + 19 * math.cos(a), 38 + 19 * math.sin(a)), (50 + 22 * math.cos(a), 38 + 22 * math.sin(a))], 1.0, False), (255, 235, 170), 0.9)
    c.part(taper((50, 38), (50, 20), 1.8, 0.8), (255, 235, 170), bevel=1.0)
    c.part(taper((50, 38), (64, 44), 1.8, 0.8), (255, 235, 170), bevel=1.0)
    glow(c, hero(c, 50, 98, 36, (235, 225, 190), hair=(220, 220, 225), arm_up=0.6), (255, 230, 150))


@char("plant", "extra", pal((170, 240, 120), (80, 170, 80), (240, 255, 215), (190, 255, 130), (28, 72, 36), (6, 16, 8)))
def _(c):  # Mimosa: a flower of petals and vines growing from her hand
    for k in range(6):
        a = math.radians(60 * k)
        c.part(circle(62 + 13 * math.cos(a), 34 + 13 * math.sin(a), 8, 6), (255, 200, 120) if k % 2 else (250, 170, 190), bevel=2.6, spec=0.4)
    c.part(circle(62, 34, 7), (255, 230, 120), bevel=2.0, spec=0.5)
    c.part(taper((62, 48), (58, 90), 2.2, 1.6), (80, 170, 70), bevel=1.2)
    for (x0, y0, x1, y1) in ((60, 70, 82, 64), (59, 80, 40, 72)):
        c.part(taper((x0, y0), (x1, y1), 1.8, 0.6), (100, 190, 90), bevel=1.0)
    glow(c, hero(c, 28, 94, 34, (230, 130, 120), hair=(250, 220, 130), arm_up=0.85), (200, 255, 160))


@char("storm", "extra", pal((190, 170, 240), (110, 80, 190), (240, 232, 255), (200, 170, 255), (46, 30, 100), (8, 4, 22)))
def _(c):  # Kaiser: a whirling vortex of water and wind round a tall caster
    for (r, a0, a1) in ((38, 190, 350), (28, 10, 170), (18, 200, 330)):
        c.part(ring(54, 52, r, 4.2, a0, a1), (190, 170, 250), bevel=1.6, spec=0.6)
    c.part(circle(54, 52, 7), (240, 235, 255), bevel=1.8, spec=0.7)
    for y in (22, 34):
        c.flat(taper((70, y), (96, y - 6), 3.0, 0.4), (220, 210, 255), 0.7)
    glow(c, hero(c, 30, 96, 36, (90, 60, 150), hair=(40, 30, 50), arm_up=0.6), (210, 190, 255))


@char("shadow", "extra", pal((150, 150, 190), (60, 60, 90), (220, 220, 245), (160, 160, 255), (26, 26, 40), (4, 4, 8)))
def _(c):  # Nacht: his shadow rising behind him with glowing eyes and a hanging familiar
    c.part(poly([(14, 96), (22, 44), (40, 22), (60, 22), (78, 44), (88, 96)], round_=3), (30, 30, 44), bevel=3.0)
    for x in (42, 58):
        c.dot(x, 40, 2.2, (170, 170, 255), 1.0, glow=True)
    c.part(circle(80, 24, 6), (20, 20, 30), bevel=1.6)
    c.dot(82, 22, 1.2, (255, 120, 120), 1.0, glow=True)
    glow(c, hero(c, 50, 98, 34, (40, 40, 56), hair=(30, 30, 40), arm_up=0.5), (170, 170, 255))


@char("transmutation", "extra", pal((190, 200, 210), (100, 110, 130), (245, 248, 252), (180, 220, 255), (40, 46, 60), (8, 10, 14)))
def _(c):  # Grey: a swirling transmutation circle with hexagon ring over the caster
    c.part(ring(50, 38, 28, 3, 0, 360), (190, 200, 215), bevel=2.6, spec=0.7)
    c.flat(poly([(50, 12), (72, 25), (72, 51), (50, 64), (28, 51), (28, 25)], round_=0.5), (220, 235, 255), 0.5)
    c.part(star(50, 38, 14, 6, 6), (200, 215, 235), bevel=2.6, spec=0.6)
    glow(c, hero(c, 50, 98, 36, (90, 100, 120), hair=(180, 180, 190), arm_up=0.5), (200, 225, 255))


@char("poison", "extra", pal((170, 230, 100), (90, 150, 60), (235, 255, 200), (170, 255, 90), (38, 58, 24), (8, 12, 4)))
def _(c):  # Gordon: a green potion flask and curling poison fumes
    c.part(poly([(40, 36), (60, 36), (74, 66), (74, 80), (26, 80), (26, 66)], round_=3), (130, 210, 90), bevel=3.4, spec=0.7)
    c.part(poly([(44, 22), (56, 22), (56, 38), (44, 38)], round_=1), (190, 200, 190), bevel=1.6, spec=0.6)
    for (x, y, r) in ((46, 12, 5), (58, 6, 4), (36, 20, 3.4)):
        c.part(circle(x, y, r), (170, 230, 110), bevel=2.0, spec=0.4)
    c.part(circle(60, 70, 3), (210, 255, 150), bevel=1.2, spec=0.7)
    glow(c, hero(c, 18, 96, 34, (80, 100, 60), hair=(230, 230, 220), arm_up=0.5), (190, 255, 120))


@char("recombination", "extra", pal((230, 200, 140), (160, 120, 70), (255, 245, 220), (255, 210, 120), (70, 48, 26), (14, 8, 4)))
def _(c):  # Henry: a stitched-together beast of mismatched parts before him
    c.part(poly([(40, 30), (72, 24), (86, 50), (80, 76), (46, 80), (36, 56)], round_=3), (120, 100, 90), bevel=3.2)
    c.part(circle(66, 40, 9), (170, 140, 90), bevel=2.4, spec=0.3)
    c.part(circle(54, 62, 8), (90, 120, 100), bevel=2.4, spec=0.3)
    for (x0, y0, x1, y1) in ((60, 34, 72, 46), (48, 56, 60, 68)):
        c.flat(line([(x0, y0), (x1, y1)], 1.0, False), (240, 230, 200), 0.9)
    glow(c, hero(c, 22, 96, 34, (70, 56, 50), hair=(200, 160, 70), arm_up=0.45), (255, 220, 150))


@char("sealing", "extra", pal((140, 225, 255), (60, 120, 190), (225, 248, 255), (130, 240, 255), (20, 54, 92), (4, 12, 24)))
def _(c):  # Secre: a cyan sealing array of rings and runes round her raised hand
    c.add(blur(circle(62, 40, 26), 6), (120, 235, 255), 0.4)
    c.part(ring(62, 40, 26, 3, 0, 360), (130, 230, 255), bevel=2.4, spec=0.6)
    c.part(ring(62, 40, 17, 2.4, 0, 360), (180, 245, 255), bevel=1.6, spec=0.6)
    for k in range(8):
        a = math.radians(45 * k)
        c.flat(line([(62 + 18 * math.cos(a), 40 + 18 * math.sin(a)), (62 + 25 * math.cos(a), 40 + 25 * math.sin(a))], 1.0, False), (230, 255, 255), 0.9)
    c.part(star(62, 40, 10, 4, 5), (200, 245, 255), bevel=1.6, spec=0.7)
    glow(c, hero(c, 26, 96, 36, (50, 100, 170), hair=(240, 190, 200), arm_up=0.85), (160, 245, 255))


@char("kotodama", "unique", pal((170, 150, 240), (90, 70, 170), (235, 228, 255), (190, 170, 255), (34, 24, 80), (6, 4, 18)))
def _(c):  # Zagred: glowing word-glyphs spiralling from a dark five-leaf mark above the caster
    for k in range(5):
        a = math.radians(-90 + 72 * k)
        c.part(circle(50 + 16 * math.cos(a), 30 + 16 * math.sin(a), 9), (50, 36, 110), bevel=3.0, spec=0.4)
    c.part(circle(50, 30, 6), (10, 6, 28), bevel=1.6)
    for (x, y) in ((22, 20), (80, 18), (88, 46), (12, 48), (70, 60), (30, 62)):
        c.part(poly([(x - 3, y - 3), (x + 3, y - 3), (x + 3, y + 3), (x - 3, y + 3)], round_=0.4), (200, 180, 255), bevel=1.2, spec=0.5)
    glow(c, hero(c, 50, 98, 36, (50, 40, 100), hair=(30, 24, 50), arm_up=0.7), (200, 180, 255))


@char("blood", "unique", pal((255, 90, 100), (150, 20, 36), (255, 200, 205), (255, 60, 80), (70, 8, 18), (14, 2, 4)))
def _(c):  # Vanica: ribbons of blood and a curse circle round the devil
    for (x0, y0, x1, y1) in ((70, 20, 90, 60), (58, 14, 84, 70), (30, 20, 12, 60)):
        c.part(taper((x0, y0), (x1, y1), 4.0, 1.0), (200, 30, 50), bevel=1.6, spec=0.5)
    c.part(ring(56, 50, 24, 3, 0, 360), (240, 70, 90), bevel=2.2, spec=0.6)
    c.part(star(56, 50, 14, 5, 5), (255, 120, 130), bevel=2.0, spec=0.6)
    glow(c, hero(c, 28, 96, 36, (110, 14, 28), hair=(240, 200, 210), arm_up=0.7), (255, 120, 130))


@char("bone", "unique", pal((235, 235, 240), (140, 140, 156), (255, 255, 255), (200, 220, 255), (50, 50, 64), (8, 8, 12)))
def _(c):  # Zenon: a giant ribcage and spine of bone rising behind him
    c.part(taper((50, 12), (50, 90), 3.6, 3.6), (230, 230, 235), bevel=2.0, spec=0.6)
    for y in (24, 36, 48, 60):
        w = 30 - abs(y - 42) * 0.4
        c.part(ring(50, y + 8, w * 0.7, 3.0, 200, 340), (240, 240, 245), bevel=1.6, spec=0.6)
    c.part(circle(50, 10, 7, 6), (240, 240, 244), bevel=2.0)
    glow(c, hero(c, 24, 96, 36, (70, 70, 86), hair=(210, 210, 220), arm_up=0.6), (220, 235, 255))


@char("gravity", "unique", pal((190, 150, 240), (100, 70, 150), (240, 228, 255), (200, 150, 255), (44, 28, 70), (8, 4, 16)))
def _(c):  # Dante: a dark gravity well pulling rubble inward, the devil pressing down with a palm
    c.add(blur(circle(62, 56, 28), 7), (160, 110, 230), 0.45)
    c.part(circle(62, 56, 14), (12, 6, 26), bevel=2.0)
    for k in range(3):
        c.part(ring(62, 56, 16 + 7 * k, 2.4, 20 + 110 * k, 120 + 110 * k), (200, 160, 255), bevel=1.2, spec=0.5)
    for (x, y, r) in ((40, 22, 4), (84, 26, 3.4), (90, 70, 3.8), (34, 80, 3)):
        c.part(circle(x, y, r), (130, 100, 160), bevel=1.6)
    glow(c, hero(c, 24, 96, 36, (80, 50, 120), hair=(210, 180, 240), arm_up=0.7), (210, 160, 255))


@char("soul", "unique", pal((240, 240, 250), (150, 150, 180), (255, 255, 255), (220, 230, 255), (56, 56, 78), (8, 8, 14)))
def _(c):  # Lucius: pale souls rising in wisps round the vessel
    for (x, y, r) in ((30, 26, 9), (58, 18, 8), (80, 40, 9), (68, 66, 8), (24, 62, 8)):
        c.add(blur(circle(x, y, r + 3), 3), (210, 225, 255), 0.5)
        c.part(circle(x, y, r, r * 1.2), (240, 244, 255), bevel=2.6, spec=0.6)
        c.dot(x - 2.5, y - 1, 1.2, (40, 40, 70), 1.0)
        c.dot(x + 2.5, y - 1, 1.2, (40, 40, 70), 1.0)
    glow(c, hero(c, 50, 98, 34, (30, 30, 36), hair=(240, 240, 240), arm_up=0.6), (230, 235, 255))


@char("mineral", "extra", pal((210, 215, 235), (130, 140, 180), (250, 252, 255), (200, 220, 255), (44, 50, 80), (8, 10, 18)))
def _(c):  # Mars: a cluster of sharp crystals rising from the ground
    for (x, h, w) in ((34, 40, 9), (50, 58, 11), (66, 44, 9), (78, 28, 7), (22, 26, 7)):
        c.part(poly([(x - w, 78), (x - w * 0.5, 78 - h), (x, 72 - h), (x + w * 0.5, 78 - h), (x + w, 78)], round_=0.8), (170, 190, 230), bevel=3.2, spec=0.8)
    glow(c, hero(c, 14, 96, 34, (150, 70, 50), hair=(240, 230, 200), arm_up=0.6), (220, 235, 255))
