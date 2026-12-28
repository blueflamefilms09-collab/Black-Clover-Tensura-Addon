"""The 13 Saiyan race skill icons: painted 32x32 scenes in a thick frame, 12-frame loops, the same painter as the Black Cat race icons (tools/fran_race). Original warriors in form colours.
usage: python tools/saiyan/gen_race_skill_icons.py textures/skill [--sheet FILE]"""
import math, os, sys
from PIL import Image, ImageChops, ImageDraw, ImageFilter
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "fran_race"))
from gen_icon import K, W, Pen, mix
from gen_skill_icons import done, shine, slash
N = 12
TAU = math.tau
SKIN, SHADE, LIT = (244, 196, 150), (196, 136, 100), (255, 222, 184)
BLACK = ((30, 30, 48), (78, 80, 122), (14, 14, 26))           # base, light, dark
GOLD = ((255, 206, 46), (255, 246, 160), (206, 130, 16))
UMBER = ((110, 52, 40), (178, 94, 60), (66, 28, 26))
LIME = ((180, 232, 60), (240, 255, 170), (96, 156, 26))
CRIMSON = ((224, 44, 70), (255, 128, 130), (140, 16, 50))
SILVER = ((196, 208, 236), (255, 255, 255), (118, 130, 178))
PURPLE = ((160, 66, 222), (222, 150, 255), (92, 30, 146))

def back(top, mid, low=(10, 8, 20), cx=15.5, cy=15):
    im = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32):
            d = min(1.0, (((x - cx) ** 2 + (y - cy) ** 2) ** .5) // 2 * 2 / 17)
            im.putpixel((x, y), (mix(top, mid, d * 2) if d < .5 else mix(mid, low, d * 2 - 1)) + (255,))
    return im

def poly(im, pts, c, line=K):
    p = Pen(); p.p(pts, c); p.put(im, line)

def dot(im, x, y, c):
    if 0 <= x < 32 and 0 <= y < 32: im.putpixel((int(x), int(y)), c + (255,))

def rect(im, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1): dot(im, x, y, c)

def flames(im, f, outer, inner, n=7, base=31, height=24, spread=14):
    """An aura that licks upward and loops."""
    for col, k, h in ((outer, 1.0, height), (inner, .68, height * .72)):
        p = Pen()
        for i in range(n):
            x = 16 + (i - (n - 1) / 2) * (2 * spread * k / n)
            wob = math.sin(TAU * (f / N + i * .37))
            tip = base - h * (1 - abs(i - (n - 1) / 2) / n * .9) - 2.4 * wob
            p.p([(x - 3.4 * k, base), (x - 2 * k, (base + tip) / 2 + 2), (x + wob, tip), (x + 2.4 * k, (base + tip) / 2), (x + 3.4 * k, base)], col)
        p.put(im, None)

def sparks(im, f, col, pts):
    for i, (x, y) in enumerate(pts):
        a = (f + i * 5) % N
        if a < 7:
            yy = y - a
            dot(im, x, yy, W if a < 3 else col); dot(im, x, yy + 1, col)

def zap(im, f, col, x, y, step, phase=0):
    if (f + phase) % 4 < 2:
        j = 1 if (f + phase) % 4 == 0 else -1
        p = Pen(); p.p([(x, y), (x + 2 * j + 1, y + step), (x + j, y + step), (x + 2, y + step * 2.4), (x + j + 2.6, y + step * 1.3), (x + 2, y + step * 1.3), (x + 2.4 * j + 1, y)], col); p.put(im, None)

def body(im, suit, trim, dx=0, dy=0):
    poly(im, [(4 + dx, 32), (6 + dx, 26.6 + dy), (11 + dx, 24 + dy), (21 + dx, 24 + dy), (26 + dx, 26.6 + dy), (28 + dx, 32)], suit)
    poly(im, [(12.6 + dx, 24 + dy), (19.4 + dx, 24 + dy), (16 + dx, 28.6 + dy)], SHADE)
    poly(im, [(5.4 + dx, 28.4 + dy), (11 + dx, 24.6 + dy), (12 + dx, 27 + dy), (7 + dx, 30.6 + dy)], trim)
    poly(im, [(26.6 + dx, 28.4 + dy), (21 + dx, 24.6 + dy), (20 + dx, 27 + dy), (25 + dx, 30.6 + dy)], trim)

def face(im, dx=0, dy=0, young=False):
    pts = [(10, 11), (22, 11), (22.4, 19), (19.4, 23.4), (16, 25), (12.6, 23.4), (9.6, 19)] if not young else [(10, 11), (22, 11), (22.6, 19.6), (20, 23), (16, 24.4), (12, 23), (9.4, 19.6)]
    poly(im, [(x + dx, y + dy) for x, y in pts], SKIN)
    poly(im, [(x + dx, y + dy) for x, y in ((19.6, 13), (22, 12), (22, 19), (19.4, 22.8), (17, 24.2), (19.6, 19))], SHADE, None)
    rect(im, 8 + dx, 16 + dy, 9 + dx, 18 + dy, SHADE)

def eyes(im, iris, dx=0, dy=0, mood="fierce", brow=(20, 14, 24)):
    for m in (0, 1):
        x = 11 + dx if m == 0 else 18 + dx
        inner = 1 if m == 0 else -1
        if mood == "closed":
            rect(im, x, 18 + dy, x + 2, 18 + dy, K)
        else:
            rect(im, x, 17 + dy, x + 2, 18 + dy, W)
            ix = x + 1 if m == 0 else x
            rect(im, ix, 17 + dy, ix + 1, 18 + dy, iris); dot(im, ix + (1 if m == 0 else 0), 18 + dy, K)
        hi, lo = (x, x + 3) if m == 0 else (x + 2, x - 1)
        tilt = 0 if mood == "calm" or mood == "closed" else 1
        dot(im, hi, 15 + dy - 0, brow); dot(im, hi + inner, 15 + dy, brow); dot(im, hi + 2 * inner, 15 + tilt + dy, brow); dot(im, lo, 16 + dy, brow)
    dot(im, 16 + dx, 20 + dy, SHADE)

def mouth(im, kind, dx=0, dy=0):
    M = (130, 40, 50)
    if kind == "shout":
        rect(im, 14 + dx, 21 + dy, 18 + dx, 23 + dy, K); rect(im, 15 + dx, 21 + dy, 17 + dx, 21 + dy, W); rect(im, 15 + dx, 23 + dy, 17 + dx, 23 + dy, (214, 84, 90))
    elif kind == "grin":
        rect(im, 13 + dx, 21 + dy, 18 + dx, 22 + dy, K); rect(im, 14 + dx, 21 + dy, 17 + dx, 21 + dy, W)
    elif kind == "smirk":
        rect(im, 14 + dx, 22 + dy, 17 + dx, 22 + dy, M); dot(im, 18 + dx, 21 + dy, M); dot(im, 17 + dx, 23 + dy, W)
    else:
        rect(im, 14 + dx, 22 + dy, 17 + dx, 22 + dy, M)

def hair(im, tones, mass, strands, fringe, dx=0, dy=0, sway=0.0):
    base, lit, dark = tones
    def mv(pts): return [(x + dx + sway * max(0, 12 - y) / 10, y + dy) for x, y in pts]
    poly(im, mv(mass), base)
    for s in strands: poly(im, mv(s), lit, None)
    for s in fringe: poly(im, mv(s), base)
    for s in fringe: poly(im, mv([s[0], ((s[0][0] + s[1][0]) / 2, (s[0][1] + s[1][1]) / 2), s[2]]), dark, None)

# original hair shapes
SWEPT = [(6, 20), (3, 14), (7, 14), (2.6, 8), (9, 9), (7.4, 2.6), (13.6, 6), (16.6, 1), (20, 6), (27, 3), (24, 9), (30, 10), (25, 13.6), (28, 19), (22.6, 16), (21, 11), (11, 11), (9.4, 17)]
SWEPT_L = [[(8, 4), (13, 8), (10, 10)], [(17, 3), (19, 8), (15, 8)], [(25, 5), (23, 10), (20, 8)], [(4, 9), (9, 11), (7, 13)]]
SWEPT_F = [[(10, 10), (15, 10), (11.6, 15.4)], [(14, 10), (19, 9.6), (18, 13.6)], [(19, 10), (22.6, 11), (22, 14.6)]]
TALL = [(7, 20), (5, 12), (8.6, 13), (6, 4), (11.6, 8), (12, 1), (16, 6), (20.4, .4), (20.6, 7.6), (27, 3.6), (24, 12), (27.4, 12), (24.6, 20), (22, 11), (10, 11)]
TALL_L = [[(8, 7), (12, 10), (9.4, 11)], [(13, 3), (15.6, 9), (12.6, 9)], [(20, 3), (20, 9), (17, 9)], [(25.4, 6), (23, 11.6), (21.6, 9)]]
TALL_F = [[(10, 10), (15.4, 9), (13.6, 14)], [(17, 9), (22.4, 10), (20, 13)]]
MANE = [(3, 30), (5, 20), (1.6, 19), (6, 13), (1.6, 9), (8, 8), (6, 1.6), (13, 5), (17, .6), (20, 5.4), (27, 1.6), (25, 8.6), (30.4, 9), (26.6, 14), (30.4, 20), (26, 20), (28.4, 30), (22, 22), (21, 11), (11, 11), (10, 22)]
MANE_L = [[(7, 4), (13, 8), (9, 10)], [(17, 3), (19, 8), (15, 8)], [(26, 4), (23, 10), (21, 8)], [(3, 18), (8, 14), (6, 22)], [(29, 19), (24, 14), (26, 23)]]
MANE_F = [[(10, 10), (14.6, 10), (12, 16)], [(13.6, 9.4), (19, 9.4), (15.6, 14)], [(18.4, 10), (22.6, 10.6), (21.4, 15.6)]]

def flicker(f, a=1.0): return math.sin(TAU * f / N) * a

def sh(pts, k=.84, cy=19): return [(16 + (x - 16) * k, cy + (y - cy) * k) for x, y in pts]

def crop_hair(im, tones, mass, strands, fringe, k=.84, dx=0, dy=0, sway=0.0):
    """Hair pulled in a little so the background and aura show around it."""
    hair(im, tones, sh(mass, k, 16), [sh(x, k, 16) for x in strands], fringe, dx=dx, dy=dy, sway=sway)

def fist(im, x, y, skin=SKIN):
    poly(im, [(x, y), (x + 7, y), (x + 8, y + 5), (x + 6, y + 8), (x + 1, y + 8), (x - 1, y + 4)], skin)
    for i in (2, 4): rect(im, x + i, y + 1, x + i, y + 3, SHADE)

def disc(im, cx, cy, r, col, n=18, line=None):
    poly(im, [(cx + r * math.cos(TAU * i / n), cy + r * math.sin(TAU * i / n)) for i in range(n)], col, line)

def fighting_spirit(f):          # a young fighter with a red headband, fist up
    im = back((140, 214, 255), (36, 84, 190)); flames(im, f, (70, 150, 250), (170, 222, 255), height=20)
    body(im, (232, 122, 36), (46, 70, 160), dx=-3); face(im, dx=-3); eyes(im, (50, 40, 70), dx=-3); mouth(im, "grin", dx=-3)
    crop_hair(im, BLACK, SWEPT, SWEPT_L, SWEPT_F, dx=-3, sway=flicker(f, .8))
    rect(im, 7, 12, 19, 13, (222, 44, 50)); poly(im, [(7, 12), (3, 10 + (f % 6 < 3)), (4, 15), (7, 14)], (222, 44, 50))
    up = 1 if f % 6 < 3 else 0
    fist(im, 21, 19 - up); poly(im, [(21, 27 - up), (28, 26 - up), (29, 32), (22, 32)], (46, 70, 160))
    return im, {(170, 222, 255)}, (255, 140, 40)

def battle_hunger(f):            # an elite soldier: scouter, shoulder plates, crooked smile
    im = back((230, 80, 70), (100, 14, 34), (14, 4, 10))
    body(im, (38, 44, 92), (44, 46, 66)); face(im); eyes(im, (60, 20, 20)); mouth(im, "smirk")
    crop_hair(im, UMBER, TALL, TALL_L, [[(10, 10), (15, 9), (12, 14)], [(17, 9), (22, 10), (21, 13)]], k=.95, sway=flicker(f, .5))
    for m in (0, 1):
        q = lambda pts: [(31 - x, y) for x, y in pts] if m else pts
        poly(im, q([(1, 27), (3, 21), (9, 23), (12, 27), (7, 30)]), (232, 232, 240)); poly(im, q([(3, 22), (8, 23.6), (7, 25), (3, 25)]), (255, 196, 40), None)
    poly(im, [(12, 26), (20, 26), (19, 32), (13, 32)], (232, 232, 240))
    lens = (110, 255, 140) if f % 6 < 4 else (200, 255, 210)
    rect(im, 22, 15, 24, 19, (200, 200, 214)); rect(im, 17, 16, 22, 19, lens); rect(im, 18, 17, 19, 17, W); rect(im, 17 + f % 5, 19, 17 + f % 5, 19, (20, 90, 50))
    return im, {(110, 255, 140)}, (232, 56, 56)

def rising_rage(f):              # the scream: golden hair straight up, both fists clenched
    im = back((255, 250, 180), (220, 120, 14), (40, 12, 8)); flames(im, f, (240, 140, 20), (255, 214, 60), n=9, height=30, spread=16)
    j = 1 if f % 3 == 0 else 0
    body(im, (232, 122, 36), (46, 70, 160), dx=j); face(im, dx=j); eyes(im, (30, 190, 170), dx=j, brow=(150, 92, 10))
    rect(im, 13 + j, 21, 19 + j, 24, K); rect(im, 14 + j, 21, 18 + j, 21, W); rect(im, 14 + j, 24, 18 + j, 24, (222, 90, 96))
    crop_hair(im, GOLD, [(8, 19), (6, 9), (9.4, 11), (8, 1), (13, 6), (16, 0), (19, 6), (24, 1), (22.6, 11), (26, 9), (24, 19), (22, 11), (10, 11)], TALL_L, TALL_F, k=.95, dx=j, sway=flicker(f, .9))
    fist(im, 1 + j, 23); fist(im, 24 - j, 23)
    zap(im, f, (255, 255, 230), 3, 6, 4); zap(im, f, (255, 255, 230), 26, 9, 4, 2)
    return im, {(255, 214, 60), (255, 246, 160)}, (255, 196, 30)

def ape_hide(f):
    im = back((70, 60, 140), (30, 24, 80), cx=22, cy=7)
    poly(im, [(22 + 6 * math.cos(TAU * i / 16), 9 + 6 * math.sin(TAU * i / 16)) for i in range(16)], (255, 244, 190), None)
    for x, y in ((24, 7), (20, 11), (25, 12)): rect(im, x, y, x + 1, y, (222, 204, 140))
    b = 1 if 3 <= f < 9 else 0
    fur, lit, dark = (128, 76, 42), (180, 116, 62), (78, 42, 28)
    poly(im, [(2, 32), (3, 25), (8, 21 - b), (24, 21 - b), (29, 25), (30, 32)], dark)
    poly(im, [(6, 25), (4, 17), (6.6, 17), (5, 11), (9, 12), (9.4, 7), (13, 9.4), (16, 5.6), (19, 9.4), (22.6, 7), (23, 12), (27, 11), (25.4, 17), (28, 17), (26, 25), (20, 29), (12, 29)], fur)
    poly(im, [(9, 12), (13, 9.6), (16, 7), (19, 9.6), (23, 12), (16, 13)], lit, None)
    poly(im, [(8.6, 15), (15, 13.6), (16, 15), (17, 13.6), (23.4, 15), (23, 27), (19, 28.6), (13, 28.6), (9, 27)], (212, 150, 100))
    poly(im, [(8.4, 14), (15.6, 16), (15, 17.6), (9, 16.4)], dark); poly(im, [(23.6, 14), (16.4, 16), (17, 17.6), (23, 16.4)], dark)
    eye = (255, 60, 40) if f % 6 else (255, 190, 90)
    for x in (11, 19): rect(im, x, 17, x + 1, 18, eye); dot(im, x, 17, (255, 220, 160))
    rect(im, 14, 20, 14, 20, K); rect(im, 17, 20, 17, 20, K)
    poly(im, [(11, 22), (21, 22), (20, 26 + b), (12, 26 + b)], (60, 14, 20))
    for x, d in ((11.6, 1), (19.2, 1)):
        poly(im, [(x, 22), (x + 1.8, 22), (x + .9, 25.4)], W, None); poly(im, [(x, 26 + b), (x + 1.8, 26 + b), (x + .9, 23 + b)], W, None)
    return im, {(255, 244, 190), eye}, (190, 120, 60)

def kings_blow(f):               # the king of the apes' blood: crown, beard, red cape, gauntlet
    im = back((255, 206, 110), (130, 24, 30), (20, 6, 10))
    wave = 1 if f % 6 < 3 else 0
    poly(im, [(2, 32), (4, 20), (10, 22), (22, 22), (28, 20), (30 + wave, 32)], (188, 28, 44))
    body(im, (38, 36, 60), (255, 196, 40)); face(im); eyes(im, (80, 20, 20)); 
    poly(im, [(10, 19), (13, 21), (16, 20), (19, 21), (22, 19), (21, 25), (16, 29), (11, 25)], (96, 44, 32)); rect(im, 14, 22, 18, 22, (60, 20, 16))
    hair(im, UMBER, sh([(7, 20), (5, 9), (9, 11), (9, 6), (23, 6), (23, 11), (27, 9), (25, 20), (22, 11), (10, 11)], .96), [], [[(10, 10), (14, 10), (11, 13)], [(18, 10), (22, 10), (21, 13)]])
    poly(im, [(9, 10), (7.6, 2), (12.4, 6), (16, 1), (19.6, 6), (24.4, 2), (23, 10)], (255, 206, 46)); rect(im, 10, 8, 21, 8, (255, 244, 160)); rect(im, 15, 5, 16, 7, (220, 30, 60))
    fist(im, 22, 22 - wave, (255, 200, 50))
    if f % N in (1, 2): dot(im, 8, 2, W); dot(im, 9, 2, W); dot(im, 8, 3, W)
    return im, {(255, 244, 160), (255, 206, 46)}, (255, 186, 36)

def ring(im, f, col, cy=19, k=3):
    for i in range(k):
        r = 6 + ((f / N + i / k) % 1) * 15
        for a in range(0, 360, 4):
            x, y = 15.5 + r * math.cos(math.radians(a)), cy + r * math.sin(math.radians(a))
            dot(im, round(x), round(y), col if r < 16 else mix(col, (16, 40, 20), .5))

def endless_power(f):            # the giant: a huge neck and chest, blank eyes, wild green-gold mane
    im = back((150, 240, 120), (24, 100, 50), (6, 20, 12)); ring(im, f, (190, 255, 120))
    hair(im, LIME, sh(MANE, .9, 14), [sh(x, .9, 14) for x in MANE_L], [], sway=flicker(f, .7))
    poly(im, [(1, 32), (2, 24), (9, 20), (23, 20), (30, 24), (31, 32)], (214, 150, 104))
    poly(im, [(8, 25), (15, 27), (16, 32), (6, 32)], SKIN); poly(im, [(24, 25), (17, 27), (16, 32), (26, 32)], SKIN); rect(im, 9, 29, 22, 29, SHADE)
    poly(im, [(11, 23), (21, 23), (16, 27)], (196, 136, 100))
    face(im, dy=-3); eyes(im, W, dy=-3, brow=(70, 120, 20))
    rect(im, 12, 14, 14, 15, W); rect(im, 19, 14, 21, 15, W); mouth(im, "grin", dy=-3)
    hair(im, LIME, [(9, 9), (7, 3), (12, 5), (16, 1), (20, 5), (25, 3), (23, 9)], [], [[(10, 8), (14.6, 8), (11.6, 13)], [(14, 7), (19, 7), (16, 11)], [(18.4, 8), (22.6, 8.6), (21.4, 13)]])
    return im, {(190, 255, 120), (240, 255, 170)}, (110, 220, 70)

def no_limit(f):                 # roaring, one arm raising a ball of green power
    im = back((200, 255, 160), (20, 96, 52), (4, 14, 10), cx=23, cy=7)
    r = 6 + flicker(f, .9)
    disc(im, 23, 8, r + 1.6, (60, 170, 40)); disc(im, 23, 8, r - .4, (150, 245, 90)); disc(im, 23, 8, r - 2.6, (232, 255, 196)); disc(im, 23, 8, r - 4.6, W)
    poly(im, [(21, 32), (23, 22), (22, 16), (25, 14), (29, 17), (30, 24), (29, 32)], (214, 150, 104)); poly(im, [(19, 15), (22, 12.6), (26, 13), (28, 15.6), (24, 17)], SKIN)
    poly(im, [(0, 32), (2, 25), (7, 22), (17, 22), (22, 26), (23, 32)], (214, 150, 104)); rect(im, 6, 29, 18, 29, SHADE); poly(im, [(2, 28), (8, 27), (9, 32), (1, 32)], (232, 196, 60))
    hair(im, LIME, [(2, 24), (3, 16), (0, 13), (4, 10), (2, 4), (8, 8), (9, 2), (13, 8), (18, 5), (17, 12), (21, 16), (18, 17), (19, 23), (15, 18), (6, 18)], [[(4, 6), (8, 12), (5, 13)], [(10, 4), (13, 10), (9, 11)]], [])
    face(im, dx=-4, dy=1); eyes(im, W, dx=-4, dy=1, brow=(70, 120, 20)); rect(im, 8, 18, 10, 19, W); rect(im, 15, 18, 17, 19, W)
    rect(im, 9, 22, 15, 25, K); rect(im, 10, 22, 14, 22, W); rect(im, 10, 25, 14, 25, W)
    hair(im, LIME, [(6, 13), (7, 9), (12, 10), (17, 9), (18, 13)], [], [[(6, 12), (11, 12), (7.6, 17)], [(10, 12), (16, 12), (13, 15)]])
    zap(im, f, (230, 255, 190), 14, 1, 3); zap(im, f, (230, 255, 190), 27, 17, 4, 2)
    return im, {(232, 255, 196), (150, 245, 90), W}, (110, 220, 70)

def god_ki(f):                   # in profile, eyes shut, palms together, a halo of red fire
    im = back((255, 190, 150), (150, 24, 66), (24, 6, 30), cx=13)
    for i in range(12):
        a = TAU * i / 12 + TAU * f / N / 12
        L = 14 + 2 * math.sin(TAU * f / N + i * 2.1)
        poly(im, [(14 + math.cos(a - .14) * 9, 13 + math.sin(a - .14) * 9), (14 + math.cos(a + .1) * L, 13 + math.sin(a + .1) * L), (14 + math.cos(a + .2) * 9, 13 + math.sin(a + .2) * 9)], (255, 92, 70), None)
    for a in range(0, 360, 3): dot(im, round(14 + 11 * math.cos(math.radians(a))), round(13 + 10 * math.sin(math.radians(a))), (255, 226, 150))
    poly(im, [(2, 32), (5, 26), (11, 23), (19, 24), (23, 32)], (232, 122, 36)); poly(im, [(9, 24), (16, 24), (14, 28)], (46, 70, 160))
    poly(im, [(10, 11), (20, 11), (21, 15), (23, 18), (21, 19), (21, 22), (18, 24), (13, 23), (10, 18)], SKIN)
    rect(im, 12, 17, 13, 19, SHADE); rect(im, 17, 16, 20, 16, K); rect(im, 17, 14, 20, 14, (120, 10, 40)); rect(im, 19, 21, 21, 21, (150, 60, 60))
    hair(im, CRIMSON, [(11, 21), (7, 17), (3, 18), (6, 13), (2, 10), (8, 9), (6, 3), (13, 6), (16, 2), (19, 7), (25, 7), (21, 11), (22, 15), (19, 12), (13, 12), (12, 17)], [[(8, 5), (12, 9), (9, 10)], [(4, 11), (9, 11), (7, 14)]], [[(15, 10), (21, 11), (21, 14)]], sway=flicker(f, .4))
    poly(im, [(22, 31), (23, 24), (25, 21), (27, 24), (28, 31)], SKIN); rect(im, 25, 23, 25, 30, SHADE); poly(im, [(21, 29), (29, 29), (30, 32), (20, 32)], (46, 70, 160))
    sparks(im, f, (255, 180, 120), [(4, 27), (27, 16), (26, 9)])
    return im, {(255, 226, 150)}, (240, 70, 90)

def body_moves_alone(f):         # leaning out of the way while a fist goes past
    im = back((220, 240, 255), (66, 96, 176), (12, 12, 40), cx=10)
    s = (1 - math.cos(TAU * f / N)) / 2
    d = -round(3 + 2 * s)
    ghost = Image.new("RGBA", (32, 32))
    face(ghost, dx=d + 6); hair(ghost, SILVER, sh(SWEPT, .8, 16), [], SWEPT_F, dx=d + 6)
    ghost.putalpha(ghost.split()[3].point(lambda v: v * 80 // 255)); im.alpha_composite(ghost)
    body(im, (58, 70, 150), (232, 122, 36), dx=d // 2 - 1); face(im, dx=d, dy=1); eyes(im, (150, 170, 220), dx=d, dy=1, mood="calm", brow=(90, 100, 150)); mouth(im, "calm", dx=d, dy=1)
    crop_hair(im, SILVER, SWEPT, SWEPT_L, SWEPT_F, k=.8, dx=d, dy=1, sway=flicker(f, .8))
    fx = 22 + round(2 * (1 - s))
    for y, x0 in ((11, 25), (14, 27), (26, 28), (29, 25)): rect(im, x0, y, 31, y, W)
    poly(im, [(fx + 7, 17), (32, 15), (32, 27), (fx + 7, 23)], (110, 40, 60))
    fist(im, fx, 16, (232, 168, 128))
    return im, {W}, (180, 204, 255)

def pride_of_destruction(f):     # head back, laughing, bare chest, a purple ball in his palm
    im = back((236, 130, 255), (80, 18, 126), (14, 4, 26)); flames(im, f, (110, 30, 176), (176, 66, 228), n=8, height=28, spread=16)
    poly(im, [(2, 32), (4, 25), (10, 22), (22, 22), (26, 25), (27, 32)], (226, 170, 130)); rect(im, 13, 27, 13, 31, SHADE); rect(im, 8, 26, 18, 26, SHADE); poly(im, [(2, 28), (6, 26), (9, 32), (2, 32)], (44, 36, 66))
    face(im, dx=-2, dy=-1); eyes(im, (210, 60, 255), dx=-2, dy=-1, brow=(70, 16, 110))
    rect(im, 11, 20, 17, 23, K); rect(im, 12, 20, 16, 20, W); rect(im, 12, 23, 16, 23, (214, 84, 120))
    dot(im, 9, 19, (150, 30, 180)); dot(im, 10, 20, (150, 30, 180)); dot(im, 10, 18, (150, 30, 180))
    hair(im, PURPLE, [(7, 18), (4, 11), (7, 11), (4, 4), (10, 6), (13, 1), (16, 6), (22, 0), (21, 6), (29, 3), (23, 9), (26, 13), (21, 15), (19, 10), (9, 10)], [[(6, 6), (10, 8), (8, 10)], [(20, 3), (19, 8), (16, 8)]], [[(13, 9), (20, 8), (19, 13)]], sway=flicker(f, .7))
    r = 4.4 + flicker(f, .8)
    disc(im, 26, 20, r, (130, 24, 190)); disc(im, 26, 20, r - 1.4, (236, 100, 255)); disc(im, 26, 20, r - 2.8, W)
    poly(im, [(22, 27), (25, 25), (30, 26), (29, 29), (24, 30)], SKIN); poly(im, [(24, 29), (29, 28), (31, 32), (25, 32)], (226, 170, 130))
    zap(im, f, (255, 180, 255), 2, 8, 4); zap(im, f, (255, 180, 255), 27, 3, 3, 2)
    return im, {(236, 100, 255), W}, (190, 80, 255)

def guarded_heart(f):            # a small boy with a bowl cut behind a shield
    im = back((190, 240, 255), (40, 110, 200), (8, 16, 44)); ring(im, f, (170, 232, 255), cy=17, k=2)
    poly(im, [(6, 32), (9, 27), (23, 27), (26, 32)], (112, 66, 160))
    face(im, dy=2, young=True)
    for x in (11, 18):
        rect(im, x, 18, x + 2, 21, W); rect(im, x + (1 if x == 11 else 0), 19, x + (2 if x == 11 else 1), 21, (44, 36, 70)); dot(im, x + 1, 19, W)
    rect(im, 11, 16, 13, 16, K); rect(im, 18, 16, 20, 16, K); rect(im, 14, 23, 17, 23, (130, 40, 50))
    poly(im, [(8, 20), (6, 12), (9, 7), (15, 5.4), (21, 6), (25, 10), (25.6, 20), (23, 19), (22, 14), (10, 14), (10, 20)], BLACK[0])
    poly(im, [(10, 9), (15, 7), (20, 8), (13, 10)], BLACK[1], None)
    poly(im, [(10, 13), (13, 16), (15, 13), (18, 16), (20, 13), (22, 15), (22, 12), (10, 12)], BLACK[0], None)
    poly(im, [(15, 6), (18 + flicker(f, 1), 1), (22, 3), (18, 3.6), (18, 6)], BLACK[0])
    p = 1 if f % 6 < 2 else 0
    poly(im, [(6, 23), (16, 21), (26, 23), (24, 29), (16, 32), (8, 29)], (74, 168, 255)); poly(im, [(9, 24.4), (16, 23), (23, 24.4), (21.6, 28), (16, 30), (10.4, 28)], (30, 90, 190), None)
    poly(im, [(16, 30 + p), (12 - p, 26.6), (13, 24.4), (15, 24.6), (16, 26), (17, 24.6), (19, 24.4), (20 + p, 26.6)], (255, 74, 96), None); dot(im, 14, 25, W)
    return im, {(170, 232, 255), (74, 168, 255)}, (86, 176, 255)

def untapped_reserve(f):         # close on the face: the eyes snap open
    im = back((250, 250, 255), (100, 90, 170), (12, 10, 30))
    poly(im, [(3, 8), (29, 8), (30, 20), (26, 28), (16, 32), (6, 28), (2, 20)], SKIN)
    poly(im, [(24, 10), (29, 9), (29, 20), (25, 28), (18, 31), (24, 22)], SHADE, None)
    opened = f >= 4
    for m in (0, 1):
        q = lambda pts: [(31 - x, y) for x, y in pts] if m else pts
        poly(im, q([(4, 13), (13, 16.4), (12.6, 18), (4, 15)]), BLACK[0], None)
        if opened:
            poly(im, q([(5, 17), (13, 19), (12, 22.4), (7, 22)]), W); x = 8 if not m else 20
            rect(im, x, 19, x + 3, 21, (214, 40, 54) if f < 8 else (60, 50, 80)); rect(im, x + 1, 20, x + 2, 20, K); dot(im, x, 19, W)
        else:
            poly(im, q([(5, 19), (13, 20), (13, 21), (5, 20)]), K, None)
    rect(im, 15, 23, 16, 24, SHADE); rect(im, 12, 27, 19, 27, (130, 40, 50))
    hair(im, BLACK, [(1, 20), (1, 6), (5, 8), (4, 1), (11, 5), (15, 1), (19, 5), (27, 1), (26, 8), (31, 6), (31, 20), (27, 11), (5, 11)], [[(6, 3), (10, 8), (7, 9)], [(24, 4), (25, 9), (20, 8)]], [[(5, 9), (11, 9), (6, 14)], [(9, 9), (15, 9), (12, 13)], [(14, 8), (21, 8), (13 + flicker(f, 1), 25)], [(21, 9), (27, 10), (26, 14)]])
    if opened: sparks(im, f, (230, 230, 255), [(3, 29), (28, 29), (30, 16)])
    return im, {(250, 250, 255)}, (188, 188, 255)

def beast_awakening(f):          # silver hair towering to the frame, red eyes burning from its shadow
    im = back((255, 100, 150), (110, 14, 88), (16, 4, 22), cy=8); flames(im, f, (130, 30, 170), (230, 56, 130), n=9, height=30, spread=17)
    body(im, (74, 50, 130), (220, 60, 60), dy=1); face(im, dy=3)
    rect(im, 10, 18, 21, 20, SHADE)
    glow = (255, 40, 40) if f % 6 < 3 else (255, 130, 110)
    for m in (0, 1):
        q = lambda pts: [(31 - x, y) for x, y in pts] if m else pts
        poly(im, q([(10, 18.4), (14.6, 20.6), (14, 22), (11, 21.4)]), glow); dot(im, 19 if m else 12, 20, W)
        poly(im, q([(9, 17), (15, 20), (15, 20.6), (9, 18.4)]), K, None)
    rect(im, 14, 25, 18, 25, K); dot(im, 19, 24, K); dot(im, 15, 26, W)
    hair(im, SILVER, [(8, 23), (4, 13), (8, 15), (5, 3), (10, 8), (11, 0), (15, 6), (19, 0), (20, 7), (27, 2), (23, 14), (28, 13), (23, 23), (22, 15), (10, 15)], [[(7, 6), (11, 12), (8, 12)], [(12, 3), (15, 10), (12, 11)], [(19, 3), (19, 10), (16, 10)], [(25, 5), (23, 12), (21, 10)]], [[(10, 14), (15, 13), (12, 18)], [(14, 12), (19, 12), (18.6, 24)], [(18, 13), (22, 15), (22, 19)]], sway=flicker(f, .4))
    zap(im, f, (255, 140, 226), 1, 9, 5); zap(im, f, (255, 140, 226), 27, 17, 4, 2)
    return im, {glow}, (240, 60, 130)

ALL = (fighting_spirit, battle_hunger, rising_rage, ape_hide, kings_blow, endless_power, no_limit, god_ki, body_moves_alone, pride_of_destruction, guarded_heart, untapped_reserve, beast_awakening)

def frame(fn, f):
    im, lights, edge = fn(f)
    return done(im, shine(im, lights, .3), edge)

def write(fns, argv):
    out = argv[1]; os.makedirs(os.path.join(out, "extra"), exist_ok=True)
    stills = []
    for fn in fns:
        frames = [frame(fn, f) for f in range(N)]
        strip = Image.new("RGBA", (32, 32 * N))
        for i, im in enumerate(frames): strip.paste(im, (0, 32 * i))
        still = frames[8]; stills.append(still)
        still.save(os.path.join(out, fn.__name__ + ".png"), optimize=True)
        strip.save(os.path.join(out, "extra", fn.__name__ + "_anim.png"), optimize=True)
        open(os.path.join(out, "extra", fn.__name__ + "_anim.png.mcmeta"), "w").write('{\n  "animation": {\n    "frametime": 3,\n    "interpolate": false\n  }\n}\n')
    if "--sheet" in argv:
        s = Image.new("RGB", (5 * 200, 3 * 200), (34, 36, 44))
        for i, im in enumerate(stills): s.paste(im.convert("RGB").resize((192, 192), Image.NEAREST), (i % 5 * 200 + 4, i // 5 * 200 + 4))
        s.save(argv[argv.index("--sheet") + 1])

if __name__ == "__main__":
    write(ALL, sys.argv)
