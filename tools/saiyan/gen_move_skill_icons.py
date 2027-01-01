#!/usr/bin/env python3
"""Icons of the Saiyan tree's moves: a framed, moving scene per move, in the same painter as gen_race_skill_icons.py.
Usage: python3 tools/saiyan/gen_move_skill_icons.py <textures/skill dir> [--sheet out.png]"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_race_skill_icons import *
from PIL import Image

def orb(im, x, y, r, outer, mid):
    for k, c in ((0, outer), (1.4, mid), (2.8, W)):
        if r - k > .5: disc(im, x, y, r - k, c)

def rays(im, f, x, y, r0, r1, col, n=8, turn=1.0):
    for i in range(n):
        a = TAU * i / n + TAU * f / N * turn / n
        L = r1 + 1.5 * math.sin(TAU * f / N + i * 2)
        poly(im, [(x + math.cos(a - .16) * r0, y + math.sin(a - .16) * r0), (x + math.cos(a) * L, y + math.sin(a) * L), (x + math.cos(a + .16) * r0, y + math.sin(a + .16) * r0)], col, None)

def hand(im, pts, skin=SKIN): poly(im, pts, skin)

def figure(im, x, y, col, hairc=None):
    """A small warrior seen whole: spiked head, broad shoulders, two legs."""
    poly(im, [(x - 3, y + 6), (x + 3, y + 6), (x + 4, y + 12), (x + 1.6, y + 12), (x, y + 8), (x - 1.6, y + 12), (x - 4, y + 12)], col)
    poly(im, [(x - 4.6, y), (x + 4.6, y), (x + 3, y + 7), (x - 3, y + 7)], col)
    poly(im, [(x - 2.6, y - 1), (x - 4, y - 5), (x - 1.6, y - 4), (x, y - 8), (x + 1.6, y - 4), (x + 4, y - 5), (x + 2.6, y - 1)], hairc or col)

def saiyan_ki_blast(f):          # an arm thrust out, fingers spread, one bright ball leaving it
    im = back((170, 230, 255), (20, 74, 170), (4, 8, 30), cx=22, cy=10)
    r = 7 + flicker(f, .9)
    rays(im, f, 22, 10, r, r + 5, (110, 190, 255)); orb(im, 22, 10, r, (50, 130, 240), (150, 220, 255))
    poly(im, [(0, 26), (8, 18), (13, 23), (6, 32), (0, 32)], (232, 122, 36)); poly(im, [(7, 19), (10, 16), (16, 22), (12, 24)], (46, 70, 160))
    poly(im, [(9, 16), (12, 14), (17, 15), (19, 19), (17, 22), (14, 22)], SKIN)
    for a, b in (((11, 15), (10, 7)), ((13.6, 15), (14.6, 9)), ((16.6, 17), (21, 17)), ((17, 20), (21, 23))):
        poly(im, [(a[0] - 1.2, a[1]), (b[0] - 1, b[1]), (b[0] + 1, b[1] + .4), (a[0] + 1.4, a[1] + 1)], SKIN)
    sparks(im, f, (200, 240, 255), [(29, 26), (4, 10), (25, 29)])
    return im, {(150, 220, 255), W}, (70, 160, 255)

def saiyan_ki_barrage(f):        # a rain of golden shots flying one after another
    im = back((255, 236, 150), (170, 90, 10), (30, 10, 4), cx=6, cy=25)
    for i, (dx, dy) in enumerate(((0, 0), (6, 9), (-7, -6), (9, -2), (-1, -12))):
        t = ((f + i * 2.4) % N) / N
        x, y = 4 + t * 24 + dx * .6, 27 - t * 22 + dy * .6
        poly(im, [(x - 7, y + 6), (x - 1, y - 1.6), (x + 1.6, y + 1)], (255, 170, 30), None)
        orb(im, x, y, 2.4 + 2 * t, (255, 180, 30), (255, 240, 130))
    hand(im, [(0, 32), (1, 24), (6, 22), (9, 26), (8, 32)])
    return im, {(255, 240, 130), W}, (255, 186, 36)

def saiyan_kamehameha(f):        # cupped hands and a broad blue beam bursting from them
    im = back((180, 236, 255), (14, 60, 150), (2, 6, 28), cx=10, cy=18)
    w = flicker(f, 1)
    poly(im, [(10, 17), (32, 1 - w), (32, 21 + w), (14, 23)], (40, 120, 235))
    poly(im, [(11, 18), (32, 5), (32, 17), (14, 22)], (130, 214, 255), None)
    poly(im, [(12, 19), (32, 9), (32, 13), (14, 21)], W, None)
    for i in range(3):
        x = 16 + (f + i * 4) % N * 1.3
        poly(im, [(x, 21 - (x - 12) * .55), (x + 1.6, 21 - (x - 12) * .55), (x + 4, 25 - (x - 12) * .3), (x + 2.4, 25 - (x - 12) * .3)], (210, 244, 255), None)
    orb(im, 11, 20, 6 + w * .6, (60, 150, 245), (170, 230, 255))
    hand(im, [(3, 17), (8, 11), (13, 12), (13, 15), (9, 16), (7, 21)]); hand(im, [(7, 24), (12, 26), (18, 24), (19, 27), (13, 31), (6, 29)])
    poly(im, [(0, 17), (4, 16), (8, 23), (8, 32), (0, 32)], (232, 122, 36))
    return im, {(170, 230, 255), W}, (60, 150, 255)

def saiyan_meteor_rush(f):       # one fist falling like a meteor, fire streaming behind it
    im = back((255, 210, 150), (130, 40, 20), (20, 6, 16), cx=9, cy=24)
    w = flicker(f, 1.4)
    poly(im, [(3, 17), (30 + w, 0), (25, 8), (32, 7 + w), (25, 15), (31, 17), (17, 29)], (232, 74, 20))
    poly(im, [(6, 17), (27, 3 + w), (22, 11), (27, 12), (16, 27)], (255, 150, 30), None)
    poly(im, [(8, 18), (21, 9), (17, 16), (20, 17), (15, 25)], (255, 230, 120), None)
    poly(im, [(4, 18), (10, 14), (18, 20), (18, 27), (12, 31), (4, 29), (2, 23)], SKIN)
    for x, y in ((5, 23), (9, 25), (13, 26)): poly(im, [(x, y), (x + 3, y - 2.6), (x + 4, y - 1.6), (x + 1, y + 1.2)], SHADE, None)
    poly(im, [(12, 15), (16, 11), (23, 17), (19, 21)], (46, 70, 160))
    sparks(im, f, (255, 230, 160), [(27, 26), (22, 29), (5, 9), (29, 21)])
    return im, {(255, 230, 120), W}, (255, 120, 40)

def saiyan_dragon_fist(f):       # a golden dragon in profile, coiling up from a fist, jaws open
    im = back((255, 226, 130), (96, 40, 8), (12, 4, 2), cx=20, cy=10)
    sw = math.sin(TAU * f / N)
    spine = [(9, 24), (15, 27), (23, 25 + sw), (25, 21), (20, 18), (12 + sw, 18), (8, 14), (11, 10), (17, 9)]
    for i in range(len(spine) - 1):
        (x0, y0), (x1, y1) = spine[i], spine[i + 1]
        for k in range(5): disc(im, x0 + (x1 - x0) * k / 5, y0 + (y1 - y0) * k / 5, 2.4, (222, 140, 20), line=K)
    for i in range(len(spine) - 1):
        (x0, y0), (x1, y1) = spine[i], spine[i + 1]
        for k in range(5): disc(im, x0 + (x1 - x0) * k / 5, y0 + (y1 - y0) * k / 5, 1.5, (255, 206, 50), line=None)
        dot(im, round((x0 + x1) / 2), round((y0 + y1) / 2), (255, 248, 190))
    poly(im, [(14, 6), (21, 3), (30, 7), (29, 10), (22, 9), (20, 12), (15, 12)], (255, 206, 50))          # skull and upper jaw
    poly(im, [(18, 12), (21, 12), (28, 16), (20, 16), (16, 13)], (255, 190, 40))                           # lower jaw
    poly(im, [(21, 10), (29, 10), (27, 14), (21, 12)], (150, 20, 20), None)
    for x in (23, 26): dot(im, x, 10, W); dot(im, x - 1, 14, W)
    poly(im, [(16, 6), (7, 1), (13, 8)], (255, 240, 170)); poly(im, [(19, 5), (14, 0), (21, 4)], (255, 240, 170))
    poly(im, [(14, 8), (7, 7), (13, 11)], (232, 90, 20))
    rect(im, 20, 6, 22, 7, (220, 30, 30)); dot(im, 21, 6, W)
    for k, (x, y) in enumerate(((29, 9), (30, 11), (31, 13), (31, 15))): dot(im, x, y + (1 if (f + k) % 6 < 3 else 0), (255, 240, 170))
    fist(im, 4, 22); poly(im, [(0, 30), (8, 29), (8, 32), (0, 32)], (46, 70, 160))
    sparks(im, f, W, [(28, 29), (4, 16), (29, 21)])
    return im, {(255, 248, 190)}, (255, 206, 46)

def saiyan_breaker(f):           # a green-glowing fist smashing the ground apart
    im = back((200, 255, 170), (30, 100, 40), (6, 18, 8), cy=22)
    d = 1 if f % 6 < 3 else 0
    poly(im, [(0, 24), (32, 24), (32, 32), (0, 32)], (96, 70, 56))
    for x0, x1, x2 in ((16, 9, 2), (16, 23, 31), (16, 14, 11), (16, 20, 24)):
        poly(im, [(x0, 23), (x1 + d, 26), (x2, 32), (x1 - 1.6, 27)], (150, 255, 110), None)
    for i, x in enumerate((3, 8, 25, 28)):
        y = 21 - (f + i * 3) % N * .9
        poly(im, [(x, y), (x + 3, y - 2), (x + 4, y + 1), (x + 1, y + 2)], (130, 96, 74))
    rays(im, f, 16, 21, 5, 13, (150, 255, 110), 10)
    poly(im, [(11, 0), (21, 0), (20, 13), (12, 13)], (214, 150, 104)); poly(im, [(9, 12), (23, 12), (24, 21), (20, 24), (11, 24), (8, 20)], SKIN)
    for x in (12, 16, 20): rect(im, x, 19, x, 23, SHADE)
    return im, {(150, 255, 110)}, (110, 220, 70)

def saiyan_ki_sphere(f):         # one huge orb held overhead by a small warrior
    im = back((224, 255, 200), (40, 130, 90), (4, 18, 24), cy=10)
    r = 9.6 + flicker(f, .8)
    orb(im, 16, 11, r, (40, 170, 90), (150, 250, 140))
    for i in range(3):
        a = TAU * (f / N + i / 3)
        dot(im, round(16 + 13 * math.cos(a)), round(11 + 4 * math.sin(a)), W); dot(im, round(16 + 13 * math.cos(a - .3)), round(11 + 4 * math.sin(a - .3)), (170, 255, 150))
    figure(im, 16, 22, (20, 26, 40))
    poly(im, [(11, 23), (8, 17), (10, 16), (14, 22)], (20, 26, 40)); poly(im, [(21, 23), (24, 17), (22, 16), (18, 22)], (20, 26, 40))
    return im, {(150, 250, 140), W}, (70, 210, 120)

def saiyan_god_bind(f):          # a dark shape held by three turning golden rings
    im = back((255, 190, 170), (160, 30, 60), (26, 4, 24))
    figure(im, 16, 12, (34, 16, 34))
    dot(im, 15, 10, (255, 80, 80)); dot(im, 17, 10, (255, 80, 80))
    for i, y in enumerate((8, 16, 23)):
        w = 11 + 1.6 * math.sin(TAU * f / N + i * 2)
        for a in range(0, 360, 4):
            c = (255, 244, 170) if (a // 30 + f + i) % 3 else W
            x, yy = 16 + w * math.cos(math.radians(a)), y + 2.6 * math.sin(math.radians(a))
            if math.sin(math.radians(a)) > 0 or abs(x - 16) > 5: dot(im, round(x), round(yy), c); dot(im, round(x), round(yy) + 1, (232, 150, 30))
    sparks(im, f, (255, 220, 150), [(3, 27), (28, 28), (28, 6)])
    return im, {(255, 244, 170), W}, (240, 70, 90)

def saiyan_vanish(f):            # a warrior torn into sideways slices as they leave the spot
    im = back((255, 255, 255), (96, 130, 220), (14, 18, 52), cx=16, cy=16)
    fig = Image.new("RGBA", (32, 32))
    poly(fig, [(11, 13), (21, 13), (19, 22), (13, 22)], (232, 122, 36)); poly(fig, [(12, 21), (20, 21), (23, 31), (18, 31), (16, 25), (14, 31), (9, 31)], (46, 70, 160))
    poly(fig, [(12, 14), (7, 20), (9, 22), (13, 18)], SKIN); poly(fig, [(20, 14), (25, 20), (23, 22), (19, 18)], SKIN)
    disc(fig, 16, 10, 3.6, SKIN); poly(fig, [(12, 10), (9, 5), (13, 6), (13, 1), (17, 4), (21, 1), (20, 6), (24, 5), (20, 11), (18, 7), (14, 7)], BLACK[0])
    s = (1 - math.cos(TAU * f / N)) / 2
    for i, y in enumerate(range(0, 32, 4)):
        k = max(0.0, 1 - y / 30)
        dx = round((1 if i % 2 else -1) * (1 + 7 * s) * (1 - k * .8))
        im.alpha_composite(fig.crop((0, y, 32, y + 4)), (max(0, dx), y), (max(0, -dx), 0))
        if i % 2 == 0: rect(im, 2 if dx > 0 else 22, y, 9 if dx > 0 else 29, y, W)
    return im, {W}, (180, 204, 255)

def saiyan_counter(f):           # crossed arms, a blow breaking on them
    im = back((246, 160, 255), (90, 20, 130), (14, 4, 26), cy=13)
    hit = f % 6 < 3
    rays(im, f, 16, 11, 5, 15 if hit else 12, (236, 110, 255), 9, 2)
    orb(im, 16, 11, 5 if hit else 4, (170, 40, 220), (240, 150, 255))
    poly(im, [(1, 30), (6, 32), (26, 13), (22, 9)], (214, 150, 104)); poly(im, [(31, 30), (26, 32), (6, 13), (10, 9)], SKIN)
    fist(im, 3, 8); fist(im, 22, 8)
    poly(im, [(1, 30), (6, 32), (11, 27), (7, 24)], (40, 34, 70)); poly(im, [(31, 30), (26, 32), (21, 27), (25, 24)], (40, 34, 70))
    zap(im, f, (255, 190, 255), 2, 2, 3); zap(im, f, (255, 190, 255), 27, 3, 3, 2)
    return im, {(240, 150, 255), W}, (190, 80, 255)

def saiyan_ki_barrier(f):        # a warrior curled inside a dome of light
    im = back((180, 240, 255), (30, 90, 180), (6, 12, 40), cy=18)
    r = 13 + flicker(f, .5)
    for a in range(0, 360, 3):
        for k, c in ((0, (150, 226, 255)), (1, (70, 150, 240))):
            x, y = 16 + (r - k) * math.cos(math.radians(a)), 17 + (r - k) * math.sin(math.radians(a))
            if y < 29: dot(im, round(x), round(y), W if (a // 24 + f) % 5 == 0 else c)
    for x, y in ((9, 10), (21, 8), (24, 18), (7, 20)):
        poly(im, [(x - 2, y), (x, y - 1.6), (x + 2, y), (x + 2, y + 2), (x, y + 3.6), (x - 2, y + 2)], (120, 206, 255) if (f + x) % N < 6 else (60, 130, 220), None)
    figure(im, 16, 17, (24, 30, 60))
    poly(im, [(2, 29), (30, 29), (32, 32), (0, 32)], (90, 200, 255))
    return im, {(150, 226, 255), W}, (86, 176, 255)

def saiyan_rush(f):              # a storm of fists coming straight at you
    im = back((255, 248, 220), (150, 70, 160), (18, 6, 30))
    rays(im, f, 16, 16, 7, 18, (255, 220, 240), 14, 3)
    for i, (x, y, s) in enumerate(((2, 3, 0), (21, 5, 4), (3, 20, 8), (20, 21, 2), (11, 11, 6))):
        g = Image.new("RGBA", (32, 32)); fist(g, x, y)
        a = 255 if (f + s) % N < 6 else 120
        g.putalpha(g.split()[3].point(lambda v: v * a // 255)); im.alpha_composite(g)
    sparks(im, f, W, [(15, 27), (29, 16), (14, 6)])
    return im, {W}, (240, 130, 220)

def saiyan_ki_wave(f):           # a red-silver beam drilled round by a second spiral
    im = back((255, 170, 180), (120, 10, 40), (14, 2, 10), cx=5, cy=27)
    poly(im, [(3, 25), (25, 0), (32, 0), (32, 7), (8, 30)], (220, 30, 70))
    poly(im, [(4, 26), (27, 1), (31, 5), (7, 29)], (255, 190, 200), None); poly(im, [(5, 27), (29, 3), (6, 28)], W, None)
    for i in range(46):
        t = i / 45
        a = t * TAU * 3.2 - TAU * f / N
        x, y = 5 + 24 * t + 4.6 * math.sin(a) * .72, 27 - 24 * t + 4.6 * math.sin(a) * .72
        c = (255, 214, 60) if math.cos(a) > 0 else (170, 90, 20)
        if 0 <= x < 30 and 0 <= y < 30: rect(im, round(x), round(y), round(x) + 1, round(y) + 1, c)
    orb(im, 5, 27, 4.4 + flicker(f, .8), (200, 30, 70), (255, 170, 190))
    zap(im, f, (255, 200, 210), 3, 4, 4); zap(im, f, (255, 200, 210), 26, 18, 3, 2)
    return im, {(255, 190, 200), W}, (240, 60, 100)

ALL = (saiyan_ki_blast, saiyan_ki_barrage, saiyan_kamehameha, saiyan_meteor_rush, saiyan_dragon_fist, saiyan_breaker, saiyan_ki_sphere, saiyan_god_bind, saiyan_vanish, saiyan_counter, saiyan_ki_barrier, saiyan_rush, saiyan_ki_wave)

if __name__ == "__main__":
    write(ALL, sys.argv)
