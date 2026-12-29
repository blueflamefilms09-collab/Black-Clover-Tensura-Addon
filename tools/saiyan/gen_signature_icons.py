#!/usr/bin/env python3
"""Icons of the Saiyan signature moves (framed, moving scenes, the painter of gen_race_skill_icons.py).
Usage: python3 tools/saiyan/gen_signature_icons.py <textures/skill dir> [--sheet out.png]"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_race_skill_icons import *
from gen_move_skill_icons import orb, rays, figure

def beam(im, f, p0, p1, w, outer, mid):
    (x0, y0), (x1, y1) = p0, p1
    dx, dy = x1 - x0, y1 - y0; n = math.hypot(dx, dy); ux, uy = -dy / n, dx / n
    for k, c in ((1.0, outer), (.62, mid), (.26, W)):
        a, b = w[0] * k, w[1] * k + flicker(f, .7)
        poly(im, [(x0 + ux * a, y0 + uy * a), (x1 + ux * b, y1 + uy * b), (x1 - ux * b, y1 - uy * b), (x0 - ux * a, y0 - uy * a)], c, K if k == 1.0 else None)

def sig_galick_gun(f):           # hands thrust to one side, a violet beam crossing the frame
    im = back((230, 180, 255), (90, 20, 140), (12, 2, 24), cx=7, cy=16)
    beam(im, f, (9, 17), (34, 11), (3, 8), (140, 40, 210), (214, 110, 255))
    orb(im, 9, 17, 5.4 + flicker(f, .8), (170, 60, 230), (232, 160, 255))
    poly(im, [(1, 10), (6, 9), (9, 13), (5, 15), (2, 15)], W); poly(im, [(1, 20), (5, 19), (9, 22), (6, 26), (1, 25)], W)
    zap(im, f, (240, 190, 255), 6, 3, 4); zap(im, f, (240, 190, 255), 17, 22, 3, 2)
    return im, {(232, 160, 255), W}, (190, 90, 255)

def sig_big_bang(f):             # one open palm, a swelling gold-white orb ringed by force
    im = back((255, 250, 200), (200, 120, 20), (26, 10, 2), cx=19, cy=13)
    r = 8 + 2.2 * (1 - math.cos(TAU * f / N)) / 2
    for a in range(0, 360, 6): dot(im, round(19 + (r + 3) * math.cos(math.radians(a))), round(13 + (r * .45) * math.sin(math.radians(a) )), (255, 244, 170) if (a // 30 + f) % 3 else W)
    orb(im, 19, 13, r, (255, 170, 30), (255, 232, 110))
    poly(im, [(0, 32), (3, 23), (8, 19), (12, 22), (14, 27), (10, 32)], W); poly(im, [(8, 19), (10, 15), (13, 17), (12, 22)], W)
    poly(im, [(0, 27), (6, 26), (9, 32), (0, 32)], (46, 70, 160))
    return im, {(255, 232, 110), W}, (255, 190, 40)

def sig_final_flash(f):          # arms spread wide, a huge golden blast filling the middle
    im = back((255, 244, 150), (170, 100, 0), (24, 12, 0), cy=15)
    rays(im, f, 16, 15, 8, 18, (255, 214, 50), 12, 2)
    orb(im, 16, 15, 9 + flicker(f, 1.2), (255, 176, 0), (255, 236, 90))
    poly(im, [(0, 7), (4, 5), (9, 14), (7, 18)], (46, 70, 160)); poly(im, [(32, 7), (28, 5), (23, 14), (25, 18)], (46, 70, 160))
    poly(im, [(5, 13), (9, 12), (11, 17), (7, 19)], W); poly(im, [(27, 13), (23, 12), (21, 17), (25, 19)], W)
    zap(im, f, W, 3, 22, 4); zap(im, f, W, 26, 22, 4, 2)
    return im, {(255, 236, 90), W}, (255, 206, 30)

def sig_god_kamehameha(f):       # a blue beam wrapped in two turning red-gold god rings
    im = back((255, 170, 150), (40, 40, 160), (8, 4, 30), cx=8, cy=24)
    beam(im, f, (8, 24), (31, 1), (3, 7), (30, 100, 230), (110, 206, 255))
    for i, t in enumerate((.35, .72)):
        cx, cy, r = 8 + 23 * t, 24 - 23 * t, 7 + 3 * t
        for a in range(0, 360, 5):
            u, v = r * math.cos(math.radians(a)), 2.4 * math.sin(math.radians(a))
            x, y = cx + (u + v) * .707, cy + (u - v) * .707
            if 0 <= x < 32 and 0 <= y < 32: dot(im, int(x), int(y), W if (a // 30 + f + i) % 4 == 0 else ((255, 90, 60) if i == 0 else (255, 208, 70)))
    orb(im, 8, 24, 5 + flicker(f, .7), (60, 140, 245), (180, 232, 255))
    return im, {(180, 232, 255), W}, (255, 110, 80)

def sig_masenko(f):              # crossed hands above the head, a yellow burst fanning down
    im = back((255, 255, 190), (210, 140, 10), (40, 16, 2), cy=9)
    for i, x in enumerate((0, 8, 16, 24, 32)):
        j = (f + i * 3) % 6 < 3
        poly(im, [(16, 10), (x - 2.4, 32), (x + 2.4 + j, 32)], (255, 226, 60), None)
    orb(im, 16, 10, 7 + flicker(f, .9), (255, 180, 20), (255, 244, 120))
    poly(im, [(7, 1), (13, 3), (18, 9), (14, 11), (9, 7)], SKIN); poly(im, [(25, 1), (19, 3), (14, 9), (18, 11), (23, 7)], (214, 150, 104))
    figure(im, 16, 22, (60, 30, 90), BLACK[0])
    return im, {(255, 244, 120), W}, (255, 216, 50)

def sig_father_son(f):           # two warriors, one tall behind one small, one shared wave
    im = back((190, 240, 255), (30, 80, 180), (4, 8, 34), cx=22, cy=16)
    g = Image.new("RGBA", (32, 32)); figure(g, 10, 9, (150, 210, 255), (150, 210, 255))
    g.putalpha(g.split()[3].point(lambda v: v * (200 if f % 6 < 3 else 150) // 255)); im.alpha_composite(g)
    figure(im, 11, 18, (30, 34, 70), BLACK[0])
    beam(im, f, (17, 19), (34, 15), (3, 9), (40, 120, 235), (130, 214, 255))
    orb(im, 18, 19, 4.6 + flicker(f, .7), (60, 150, 245), (170, 230, 255))
    sparks(im, f, W, [(27, 4), (20, 28), (29, 28)])
    return im, {(170, 230, 255), W}, (90, 190, 255)

def sig_beast_cannon(f):         # two fingers at the brow, a red drilling beam
    im = back((255, 150, 190), (110, 10, 60), (12, 2, 14), cx=13, cy=10)
    poly(im, [(13, 10), (32, 24), (32, 30)], (240, 40, 70))
    for i in range(34):
        t = i / 33; a = t * TAU * 3 - TAU * f / N
        x, y = 13 + 19 * t + 3.6 * math.sin(a) * -.6, 10 + 16 * t + 3.6 * math.sin(a) * .7
        if 0 <= x < 31 and 0 <= y < 31: rect(im, int(x), int(y), int(x) + 1, int(y) + 1, (255, 220, 70) if math.cos(a) > 0 else (190, 90, 20))
    poly(im, [(14, 11), (31, 26), (32, 27)], W, None)
    poly(im, [(1, 32), (1, 20), (7, 14), (10, 17), (6, 22), (9, 32)], SKIN)
    poly(im, [(6, 15), (11, 9), (13, 11), (9, 17)], SKIN); poly(im, [(8, 18), (13, 13), (15, 15), (11, 19)], (214, 150, 104))
    orb(im, 13, 10, 3.6 + flicker(f, .9), (240, 40, 70), (255, 170, 190))
    sparks(im, f, (255, 190, 210), [(24, 5), (28, 12), (17, 28)])
    return im, {(255, 170, 190), W}, (240, 60, 110)

def sig_eraser_cannon(f):        # a huge open hand behind a ringed green sphere
    im = back((210, 255, 180), (20, 130, 60), (2, 20, 12), cx=18, cy=14)
    poly(im, [(0, 32), (0, 20), (6, 16), (12, 20), (14, 32)], (214, 150, 104))
    for x0, y0, x1, y1 in ((3, 19, 3, 9), (7, 18, 9, 8), (10, 20, 15, 13)):
        poly(im, [(x0 - 1.6, y0), (x1 - 1.4, y1), (x1 + 1.4, y1), (x0 + 1.6, y0)], SKIN)
    r = 7.6 + flicker(f, 1)
    orb(im, 20, 14, r, (30, 180, 70), (140, 255, 120))
    for a in range(0, 360, 5):
        u, v = (r + 3.4) * math.cos(math.radians(a)), 3 * math.sin(math.radians(a))
        x, y = 20 + u * .85 - v * .5, 14 + u * .5 + v * .85
        if 0 <= x < 32 and (math.sin(math.radians(a)) > 0): dot(im, int(x), int(y), W if (a // 25 + f) % 4 == 0 else (190, 255, 150))
    sparks(im, f, (220, 255, 200), [(28, 27), (22, 3), (30, 6)])
    return im, {(140, 255, 120), W}, (80, 230, 100)

def sig_gigantic_meteor(f):      # an enormous green sphere falling on a tiny figure
    im = back((230, 255, 190), (50, 110, 30), (10, 16, 4), cy=8)
    d = (1 - math.cos(TAU * f / N)) * 1.2
    for x in (4, 12, 22, 28): rect(im, x, 0, x, 6 + (x + f) % 5, (190, 255, 150))
    orb(im, 16, 8 + d, 13, (50, 150, 40), (130, 236, 90))
    zap(im, f, W, 9, 6, 5); zap(im, f, W, 21, 9, 4, 2)
    poly(im, [(0, 29), (9, 28), (16, 30), (24, 28), (32, 29), (32, 32), (0, 32)], (70, 50, 36))
    figure(im, 16, 24, (16, 12, 16))
    for i, x in enumerate((5, 26)):
        y = 27 - (f + i * 5) % N * .5
        poly(im, [(x, y), (x + 2.6, y - 1), (x + 2, y + 2)], (150, 110, 80))
    return im, {(130, 236, 90), W}, (130, 220, 70)

def sig_silver_kamehameha(f):    # a silver-white wave, calm silver hair behind it
    im = back((255, 255, 255), (130, 140, 190), (16, 18, 40), cx=12, cy=18)
    poly(im, [(2, 14), (0, 4), (5, 8), (7, 0), (11, 6), (16, 1), (15, 9), (20, 8), (15, 14)], SILVER[0]); disc(im, 9, 14, 4.4, SKIN)
    dot(im, 10, 13, (170, 190, 230)); dot(im, 11, 13, (170, 190, 230))
    beam(im, f, (11, 22), (34, 17), (3.4, 10), (150, 166, 224), (214, 226, 255))
    orb(im, 11, 22, 5.6 + flicker(f, .8), (170, 186, 236), (228, 238, 255))
    poly(im, [(3, 20), (8, 17), (11, 18), (7, 22), (8, 27), (3, 25)], SKIN)
    sparks(im, f, W, [(24, 4), (28, 9), (4, 29), (19, 29)])
    return im, {(228, 238, 255), W}, (206, 218, 255)

def sig_hakai(f):                # a raised hand, the thing in front of it breaking into violet dust
    im = back((250, 160, 240), (100, 16, 110), (8, 0, 14), cx=22, cy=13)
    orb(im, 22, 13, 5 + flicker(f, .8), (120, 20, 150), (210, 80, 230))
    for i in range(26):
        t = ((f / N) + i * .137) % 1
        a = i * 2.4
        x, y = 22 + math.cos(a) * (3 + 11 * t), 13 + math.sin(a) * (3 + 11 * t) - 3 * t
        if 0 <= x < 30 and 0 <= y < 30:
            c = (240, 170, 255) if t < .5 else (150, 60, 190)
            rect(im, int(x), int(y), int(x) + (t < .6), int(y) + (t < .6), c)
    poly(im, [(1, 32), (2, 22), (6, 18), (12, 20), (13, 26), (9, 32)], (170, 120, 190))
    for x0, x1, y1 in ((3, 3, 11), (6, 7, 9), (9, 11, 10), (11, 15, 14)):
        poly(im, [(x0 - 1.2, 21), (x1 - 1.1, y1), (x1 + 1.1, y1), (x0 + 1.4, 21)], (196, 146, 214))
    return im, {(240, 170, 255)}, (210, 90, 235)

ALL = (sig_galick_gun, sig_big_bang, sig_final_flash, sig_god_kamehameha, sig_masenko, sig_father_son, sig_beast_cannon, sig_eraser_cannon, sig_gigantic_meteor, sig_silver_kamehameha, sig_hakai)

if __name__ == "__main__":
    write(ALL, sys.argv)
