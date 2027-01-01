"""The nine race skill icons of the Black Cat line, in the style of her Black Thunder Awakening icon (gen_icon.py): 32x32, one big blocky subject, hard dark outline, thick frame.
usage: python tools/fran_race/gen_skill_icons.py OUT_DIR   (textures/skill), then a sheet with --sheet FILE"""
import math, os, sys
from PIL import Image, ImageChops, ImageDraw, ImageFilter
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_icon import BLK, C, HEAD, HOT, K, VIO, W, Pen, bolt, mix, px
GOLD = (255, 200, 40); FUR = (58, 48, 84); LIT = (112, 98, 156); DARK = (34, 27, 52); TOOTH = (255, 250, 240); TONGUE = (206, 84, 176)
def back(hue=VIO, cx=15.5, cy=14):
    im = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32): im.putpixel((x, y), mix(mix(hue, (20, 24, 44), .45), (12, 8, 24), min(1, (((x - cx) ** 2 + (y - cy) ** 2) ** .5) // 2 * 2 / 16)) + (255,))
    return im
def done(im, glow=(), edge=VIO):                # soft light on the bright pixels, then the frame
    g = Image.new("RGB", (32, 32))
    for x, y, c in glow: g.putpixel((x, y), c)
    im = ImageChops.add(im.convert("RGB"), g.filter(ImageFilter.GaussianBlur(1.3))).convert("RGBA"); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 31, 31), outline=K); d.rectangle((1, 1, 30, 30), outline=mix(edge, K, .5)); d.rectangle((2, 2, 29, 29), outline=edge); d.rectangle((3, 3, 28, 28), outline=mix(edge, K, .75))
    for q in ((1, 1), (30, 1), (1, 30), (30, 30), (15, 1), (16, 1), (15, 30), (16, 30), (1, 15), (1, 16), (30, 15), (30, 16)): d.point(q, fill=W)
    return im
def shine(im, cols, power=.6): return [(x, y, tuple(int(c * power) for c in im.getpixel((x, y))[:3])) for y in range(32) for x in range(32) if im.getpixel((x, y))[:3] in cols]
def arc(cx, cy, r, a0, a1, n=10): return [(cx + r * math.cos(math.radians(a0 + (a1 - a0) * i / n)), cy + r * math.sin(math.radians(a0 + (a1 - a0) * i / n))) for i in range(n + 1)]
def band(cx, cy, r0, r1, a0, a1): return arc(cx, cy, r1, a0, a1) + arc(cx, cy, r0, a1, a0)
def slash(x0, y0, x1, y1, w, bend):             # a claw mark: sharp at both ends
    n = 8; dx, dy = x1 - x0, y1 - y0; l = math.hypot(dx, dy); nx, ny = -dy / l, dx / l; a, b = [], []
    for i in range(n + 1):
        t = i / n; s = math.sin(math.pi * t); cx, cy = x0 + dx * t + nx * bend * s, y0 + dy * t + ny * bend * s; a.append((cx + nx * w * s, cy + ny * w * s)); b.append((cx - nx * w * s, cy - ny * w * s))
    return a + b[::-1]
def tiger(p, dx=0, dy=0, jaw=0):                # her lightning tiger from the front; jaw = how far the mouth is open
    q = lambda pts, c: p.p([(x + dx, y + dy) for x, y in pts], c)
    for m in (0, 1):
        f = lambda pts: [(31 - x, y) for x, y in pts] if m else pts
        q(f([(6, 13), (6.4, 4), (12.5, 8)]), DARK); q(f([(7.6, 10), (7.8, 6.6), (11, 8.8)]), (150, 84, 214))
    q([(9, 8), (22, 8), (26, 13), (26, 20), (21, 23), (10, 23), (5, 20), (5, 13)], FUR)
    q([(9, 8), (22, 8), (24, 10.4), (7, 10.4)], LIT); q([(5, 16), (8, 18), (8, 22), (5, 20)], DARK); q([(26, 16), (23, 18), (23, 22), (26, 20)], DARK)
    for m in (0, 1):
        f = lambda pts: [(31 - x, y) for x, y in pts] if m else pts
        for s in ([(5, 13.4), (9, 14.4), (5, 15.4)], [(5, 17), (9.6, 17.6), (5, 19)], [(11, 8), (13, 8), (12.6, 11.4)]): q(f(s), VIO)
        q(f([(7.6, 11.6), (14, 14.6), (13, 16.6), (8.6, 15.4)]), K); q(f([(8.8, 12.8), (13.2, 14.8), (12.4, 16), (9.2, 15)]), GOLD)
    q([(14.8, 7.4), (16.2, 7.4), (16.2, 12), (14.8, 12)], VIO)
    if jaw:
        q([(9.5, 19), (21.5, 19), (20.6, 21 + jaw), (18, 23 + jaw), (13, 23 + jaw), (10.4, 21 + jaw)], K); q([(12.6, 18.5 + jaw * .7), (18.4, 18.5 + jaw * .7), (17.4, 21.5 + jaw), (13.6, 21.5 + jaw)], TONGUE)
        q([(9.4, 20), (11, 20), (11.4, 20 + jaw), (13.4, 22.4 + jaw), (17.6, 22.4 + jaw), (19.6, 20 + jaw), (20, 20), (21.6, 20), (21.8, 21 + jaw), (18.6, 24.6 + jaw), (12.4, 24.6 + jaw), (9.2, 21 + jaw)], FUR)
        q([(11.6, 22 + jaw), (12.2, 17.4 + jaw), (13.8, 22.6 + jaw)], TOOTH); q([(19.4, 22 + jaw), (18.8, 17.4 + jaw), (17.2, 22.6 + jaw)], TOOTH)
    q([(11, 16.4), (20, 16.4), (21.6, 20.6), (9.4, 20.6)], LIT); q([(13.6, 16), (17.4, 16), (16.4, 18.4), (14.6, 18.4)], K)
    q([(10.4, 20.4), (13.2, 20.4), (11.8, 25 if jaw else 24)], TOOTH); q([(20.6, 20.4), (17.8, 20.4), (19.2, 25 if jaw else 24)], TOOTH)

def cat_instinct():                             # one great eye in the dark
    im = back((90, 70, 190)); p = Pen()
    p.p([(3, 3), (29, 3), (29, 13), (22, 8.4), (13, 8.6), (3, 15)], FUR); p.p([(3, 29), (29, 29), (29, 18), (22, 24.6), (12, 24.6), (3, 19)], DARK)
    for x in (6, 11, 16, 21, 26): p.p([(x, 3), (x + 2.4, 3), (x + .4, 7)], LIT)
    p.put(im); p = Pen(); p.p([(4, 17), (10, 10.4), (17, 8.6), (24, 11), (28, 15.4), (23, 21.6), (16, 23.8), (9, 21.8)], (196, 130, 20)); p.p([(6, 16.6), (11, 11.6), (17, 10), (23, 12), (26, 15.6), (22, 20), (16, 22), (10, 20.4)], GOLD); p.p([(11, 11.6), (17, 10), (23, 12), (24.4, 14), (9, 14)], (255, 236, 130)); p.put(im)
    p = Pen(); p.p([(16, 9.6), (18.8, 16), (16, 22.4), (13.2, 16)], K); p.put(im, None); d = ImageDraw.Draw(im); d.rectangle((18, 12, 20, 13), fill=W); d.point((13, 19), fill=W)
    return done(im, shine(im, {GOLD}, .28))
def cat_reflex():                               # the blow cuts her shadow, she is beside it
    im = back(); g = Image.new("RGBA", (32, 32)); px(g, HEAD, 4, 4, {k: (92, 52, 168) for k in C}); m = g.split()[3]; e = m
    for d in ((1, 0), (-1, 0), (0, 1), (0, -1)): e = ImageChops.lighter(e, ImageChops.offset(m, *d))
    v = Image.new("RGBA", (32, 32), VIO + (0,)); v.putalpha(e); im.alpha_composite(v); im.alpha_composite(g)
    px(im, HEAD, 12, 10, C); p = Pen(); p.p(slash(3.6, 22, 21, 4, 1.4, -1), W); p.put(im)
    return done(im, shine(im, {GOLD}, .5))
def shadow_prowl():                             # only the eyes are left
    im = back((80, 50, 170), cy=20); p = Pen()
    p.p([(6, 29), (7, 13), (8.6, 5), (13, 9.6), (18, 9.6), (22.4, 5), (24, 13), (25, 29)], (16, 11, 28)); p.put(im, VIO); p = Pen()
    for x, h, l in ((4, 13, 1), (8, 19, 1.6), (12, 22, 1), (17, 21, -.6), (21, 19, -1.6), (25, 12, -1)): p.p([(x - .4, 30), (x + 3.8, 30), (x + 1.7 + l, h)], (62, 34, 112))
    p.put(im); p = Pen()
    for m in (0, 1): p.p([(31 - x if m else x, y) for x, y in ((8.4, 13), (14.4, 15.6), (13, 18.6), (9.4, 17.4))], GOLD); p.p([(31 - x if m else x, y) for x, y in ((11, 13.8), (12.4, 14.4), (12, 18), (10.8, 17.6))], K)
    p.put(im); return done(im, shine(im, {GOLD}, .9))
def tiger_instinct():
    im = back(); bolt(im, [(7, 3), (4, 3), (3, 11), (5.4, 11), (4, 20), (9, 9), (6, 9)]); bolt(im, [(27.6, 3), (24.6, 3), (25, 10), (27, 10), (26, 19), (30, 8), (27, 8)])
    p = Pen(); tiger(p, 0, 2.4); p.put(im); return done(im, shine(im, {GOLD}, .6))
def predators_mark():                           # three claws through the prey, gold fangs shut on it
    im = back((210, 50, 90)); p = Pen(); p.p([(16, 6), (22, 8), (24.6, 14), (22, 21), (16, 25), (10, 21), (7.4, 14), (10, 8)], (70, 22, 44)); p.p([(16, 8.6), (20.6, 10), (22, 14), (20, 19), (16, 22), (12, 19), (10, 14), (11.4, 10)], (128, 30, 56)); p.put(im)
    p = Pen()
    for o in (-6.4, 0, 6.4): p.p(slash(20 + o, 4.4 + abs(o) * .3, 11 + o, 27 - abs(o) * .3, 1.9, 1.6), HOT)
    p.put(im); p = Pen()
    for x, y in ((5, 5), (26.4, 5), (5, 26.4), (26.4, 26.4)): sx, sy = (1 if x < 16 else -1), (1 if y < 16 else -1); p.p([(x + 3.6 * sx, y - .6 * sy), (x + 5.6 * sx, y + 5.6 * sy), (x - .6 * sx, y + 3.6 * sy)], GOLD)
    p.put(im); return done(im, shine(im, {HOT}, .35))
def storm_charge():                             # three held charges, joined by bolts
    im = back(cy=17); P = ((16, 9.4), (9, 21.6), (23, 21.6)); p = Pen()
    for a, b, c in ((160, 206, 9.4), (-26, 20, 9.4), (62, 118, 9.4)):
        pts = arc(16, 17.4, c + 1.6, a, b, 5); inn = arc(16, 17.4, c - .4, b, a, 5); p.p([(x + (.8 if i % 2 else -.6), y) for i, (x, y) in enumerate(pts)] + inn, HOT)
    p.put(im, (120, 64, 210))
    for x, y in P:
        p = Pen(); p.p([(x, y - 5), (x + 4.6, y - 2.5), (x + 4.6, y + 2.5), (x, y + 5), (x - 4.6, y + 2.5), (x - 4.6, y - 2.5)], (44, 24, 78)); p.p([(x, y), (x + 4.6, y - 2.5), (x + 4.6, y + 2.5), (x, y + 5)], (24, 14, 44)); p.p([(x, y - 5), (x + 4.6, y - 2.5), (x, y), (x - 4.6, y - 2.5)], (124, 72, 206)); p.put(im, VIO)
        ImageDraw.Draw(im).rectangle((int(x) - 2, int(y) - 3, int(x), int(y) - 2), fill=W)
    return done(im, shine(im, {HOT}, .35))
def celestial_instinct():                       # a heart that will not stop, held by lightning
    im = back((230, 180, 60)); bolt(im, [(9, 3), (5, 3), (3, 13), (5.4, 13), (4, 22), (9.4, 10), (6.6, 10)]); bolt(im, [(27, 9), (24, 9), (23, 17), (25.4, 17), (23.4, 28), (29.4, 14.6), (26.4, 14.6)])
    p = Pen(); H = [(16, 26), (6.4, 16.4), (6.4, 10.6), (9.6, 7), (13, 7), (16, 10), (19, 7), (22.4, 7), (25.6, 10.6), (25.6, 16.4)]
    p.p(H, (224, 60, 92)); p.p([(16, 26), (25.6, 16.4), (25.6, 10.6), (22.4, 7), (21, 7), (22, 12), (19, 18)], (156, 30, 70)); p.p([(8.4, 11), (10.4, 9), (12.4, 9), (10.4, 11.4), (9.6, 14), (8.4, 14)], (255, 190, 200)); p.put(im)
    p = Pen(); p.p([(17.6, 8), (13, 15.6), (16, 16), (13.4, 25), (20.6, 13.8), (17.2, 13.4), (19.4, 8.6)], GOLD); p.put(im)
    return done(im, shine(im, {GOLD}, .4), GOLD)
def celestial_roar():
    im = back(); p = Pen()
    for r in (13.4, 17.6): p.p(band(15.5, 17, r, r + 1.7, 200, 250), HOT); p.p(band(15.5, 17, r, r + 1.7, 290, 340), HOT); p.p(band(15.5, 17, r, r + 1.7, 20, 60), HOT); p.p(band(15.5, 17, r, r + 1.7, 120, 160), HOT)
    p.put(im, (110, 62, 190)); p = Pen(); tiger(p, 0, -2, 5); p.put(im); return done(im, shine(im, {GOLD}, .6))
def sovereigns_domain():                        # her crown, and the strike that comes down on her ground
    im = back(cy=22); ring = lambda rx, ry: [(15.5 + rx * math.cos(math.radians(a)), 24.4 + ry * math.sin(math.radians(a))) for a in range(0, 360, 15)]
    p = Pen(); p.p(ring(11.6, 4), VIO); p.p(ring(9, 2.4), (30, 16, 56)); p.put(im)
    p = Pen()
    for x, h in ((5.6, 9), (25.4, 9)): p.p([(x - 2, 25), (x + 2, 25), (x, 25 - h)], (104, 54, 184))
    p.put(im, HOT); p = Pen(); p.p([(18.4, 11), (12.4, 11), (10.8, 18.4), (14.6, 18.4), (13.4, 25.4), (20.4, 16), (16.6, 16)], HOT); p.put(im)
    p = Pen(); p.p([(8, 11.6), (6.6, 4.4), (11.4, 7.4), (15.5, 3.4), (19.6, 7.4), (24.4, 4.4), (23, 11.6)], GOLD); p.p([(7.8, 10.4), (23.2, 10.4), (23, 12.2), (8, 12.2)], (196, 130, 20)); p.p([(14.2, 7.6), (16.8, 7.6), (16.8, 9.8), (14.2, 9.8)], (176, 60, 220)); p.put(im)
    return done(im, shine(im, {GOLD, HOT}, .3), GOLD)
ALL = (cat_instinct, cat_reflex, shadow_prowl, tiger_instinct, predators_mark, storm_charge, celestial_instinct, celestial_roar, sovereigns_domain)
if __name__ == "__main__":
    out = sys.argv[1]; ims = [(f.__name__, f()) for f in ALL]
    for n, im in ims: im.save(os.path.join(out, n + ".png"), optimize=True)
    if "--sheet" in sys.argv:
        s = Image.new("RGB", (5 * 200, 2 * 200), (52, 52, 58))
        for i, (n, im) in enumerate(ims): s.paste(im.convert("RGB").resize((160, 160), 0), (i % 5 * 200 + 8, i // 5 * 200 + 8)); s.paste(im.convert("RGB"), (i % 5 * 200 + 168, i // 5 * 200 + 8)); ImageDraw.Draw(s).text((i % 5 * 200 + 8, i // 5 * 200 + 172), n, fill=(230, 230, 230))
        s.save(sys.argv[sys.argv.index("--sheet") + 1])
