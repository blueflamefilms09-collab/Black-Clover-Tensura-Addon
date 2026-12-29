"""Paints the Tempest Dancer's two pictures: magic_sign_fandance.png (an open fan of nine ribs in a ring of small fans and dance steps, white on clear) and magic_kit_fandance.png (silk, feather, folding screen, metals, pixel by pixel).
  python3 -B paint.py <folder>
The sheet, 256 x 256: rows 0-31 violet sash, 32-63 turquoise sash, 64-111 the wide silk of the dash (all three repeat along x); 0,112 five panels of 40 x 80 (drawing for light); 200,112 the feather 48 x 80 (for light);
0,192 fan silk 32 x 32; 32,192 hem of the wind fans 64 x 32 (for light); 96,192 gold 32 x 16; 128,192 lacquer 32 x 16; 160,192 wrap 32 x 16; 192,192 steel 32 x 16; 96,208 tassel 32 x 16; 128,208 gem 16 x 16; 0,224 silk of the screen 40 x 32"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
OUT = sys.argv[1]; tau = 2 * math.pi
# ------------------------------------------------------------------ the sign
S = 8; N = 256 * S; C = N / 2; U = C * .93; im = Image.new("L", (N, N)); d = ImageDraw.Draw(im)
P = lambda a, r: (C + math.cos(a) * r * U, C + math.sin(a) * r * U)
def ring(r, w, a0=0, a1=360): q = r * U; d.arc((C - q, C - q, C + q, C + q), a0, a1, 255, int(w * S))
def line(pts, w=1.6): d.line(pts, 255, int(w * S), joint="curve"); [d.ellipse((x - w * S / 2, y - w * S / 2, x + w * S / 2, y + w * S / 2), 255) for x, y in (pts[0], pts[-1])]
def curve(f, n=28, w=1.6): line([f(i / n) for i in range(n + 1)], w)
def dot(p, r, w=0): r *= U; b = (p[0] - r, p[1] - r, p[0] + r, p[1] + r); d.ellipse(b, 255) if not w else d.ellipse(b, None, 255, int(w * S))
ring(1., 2.4)
for k in range(36):                                            # the outer hem: pleats, every fourth with an eye
    a, b = tau * k / 36, tau * (k + 1) / 36; m = (a + b) / 2
    line([P(a, .985), P(a, .885)], 1.); curve(lambda t: P(a + (b - a) * t, .885 - .030 * math.sin(math.pi * t)), 10, 1.8)
    if k % 4 == 0: dot(P(m, .935), .020)
ring(.815, 1.2)
for k in range(9):                                             # nine small fans, between them the steps of a dance
    a = tau * k / 9; f = P(a, .635)
    for j in range(5): q = a + (j - 2) * .42; line([f, (f[0] + math.cos(q) * .125 * U, f[1] + math.sin(q) * .125 * U)], 1.3)
    curve(lambda t: (f[0] + math.cos(a + (t - .5) * 1.68) * .125 * U, f[1] + math.sin(a + (t - .5) * 1.68) * .125 * U), 16, 1.9); curve(lambda t: (f[0] + math.cos(a + (t - .5) * 1.68) * .075 * U, f[1] + math.sin(a + (t - .5) * 1.68) * .075 * U), 16, 1.); dot(f, .014)
    b = a + tau / 18; s = 1 if k % 2 else -1
    if k % 3 == 0: curve(lambda t: P(b + (t - .5) * .20, .70 + .045 * math.sin(tau * t) * s)); dot(P(b + .13, .70), .012)
    elif k % 3 == 1: [dot(P(b + x, .70 + y * s), r) for x, y, r in ((-.07, -.025, .020), (-.02, -.022, .012), (.05, .03, .020), (.10, .033, .012))]
    else: curve(lambda t: P(b + .11 * math.cos(4.6 * t) * (1 - .75 * t), .70 + .065 * math.sin(4.6 * t) * (1 - .75 * t) * s))
ring(.602, 1.8)
o = (C, C + .36 * U); lo, hi = .30, .86; SP = 1.22; ray = lambda a, r: (o[0] + math.sin(a) * r * U, o[1] - math.cos(a) * r * U)      # the great fan: nine ribs
fr = [-SP + 2 * SP * i / 8 for i in range(9)]
def reach(a):                                                  # as far as the inner ring lets it
    lo_, hi_ = .1, 1.2
    for _ in range(30): m = (lo_ + hi_) / 2; p = ray(a, m); lo_, hi_ = (m, hi_) if math.hypot(p[0] - C, p[1] - C) < .545 * U else (lo_, m)
    return min(lo_, .86)
for i, a in enumerate(fr):
    line([ray(a, .03), ray(a, reach(a))], 2.4 if i in (0, 8) else 1.7); dot(ray(a, reach(a)), .016)
    if i < 8:
        b = fr[i + 1]; m = (a + b) / 2; curve(lambda t: ray(a + (b - a) * t, (reach(a) * (1 - t) + reach(b) * t) * (1 - .05 * math.sin(math.pi * t))), 12, 2.); q = lambda k: (lambda t: ray(a + (b - a) * t, (reach(a) * (1 - t) + reach(b) * t) * k)); curve(q(.88), 12, 1.); curve(q(.45), 12, 1.5)
        e = ray(m, reach(m) * .70); dot(e, .030, 1.2); dot(e, .012); curve(lambda t: ray(m + .05 * math.sin(math.pi * t), reach(m) * (.50 + .13 * t)), 8, 1.)
dot(o, .035); dot(o, .058, 1.3); curve(lambda t: (o[0] + .05 * U * math.sin(5 * t), o[1] + (.06 + .12 * t) * U), 14, 1.5)
for s in (1, -1): curve(lambda t: (C + s * (.10 + .24 * t) * U, C + (.42 + .05 * math.sin(4 * t)) * U), 18, 1.4)
im = im.resize((256, 256), Image.LANCZOS); a = np.clip(np.asarray(im, float) / 255 * .97 + np.asarray(im.filter(ImageFilter.GaussianBlur(2.6)), float) / 255 * .40, 0, 1); y, x = np.mgrid[0:256, 0:256]; a[np.hypot(x - 127.5, y - 127.5) > 124] = 0
Image.fromarray(np.dstack([np.full((256, 256, 3), 255), np.round(a * 255)]).astype("uint8"), "RGBA").save(os.path.join(OUT, "magic_sign_fandance.png"))
# ------------------------------------------------------------------ the sheet
A = np.zeros((256, 256, 4), "uint8"); RNG = np.random.RandomState(5); H = lambda h, a=255: (h >> 16 & 255, h >> 8 & 255, h & 255, a)
VIO = [0x3B1D66, 0x4E2787, 0x6635A6, 0x8248C6, 0xA26BE2, 0xC79AF6]; TEAL = [0x0F5A63, 0x167A7C, 0x229C98, 0x36BDB2, 0x66DDCD, 0xA9F4E6]; GOLD = [0x7A4716, 0xA86A20, 0xD99C32, 0xF4CC5E, 0xFFEFA8]
def put(x, y, c, a=255): A[y, x] = H(c, a)
pick = lambda r, v: r[int(max(0, min(len(r) - 1, v)))]
def strip(y0, h, R, other, big):
    """silk that runs along x: soft folds, a gold hem on both edges, an eye like a peacock's every 32 pixels"""
    for y in range(h):
        for x in range(256):
            u = x % 32; e = min(y, h - 1 - y); fold = math.sin(tau * (y / h * 1.5 + .10 * math.sin(tau * x / 64))) + .4 * math.sin(tau * x / 128 + y * .3); c = pick(R, 2.6 + 1.1 * fold)
            if e < 3: c = GOLD[(1, 3, 2)[e]]
            elif e == 4 and u % 4 < 2: c = GOLD[2]
            q = math.hypot((u - 15.5) * (.8 if big else 1), y - (h - 1) / 2); s = h / 32
            if q < 2 * s: c = VIO[0] if R is TEAL else TEAL[0]
            elif q < 4.2 * s: c = other[4]
            elif q < 6.0 * s: c = GOLD[3 if y < h / 2 else 2]
            elif big and 7.6 * s < q < 8.6 * s and (u + y) % 3: c = other[3]
            put(x, y0 + y, c)
strip(0, 32, VIO, TEAL, False); strip(32, 32, TEAL, VIO, False)
for y in range(48):                                            # the wide silk: turquoise that runs into violet, clouds drawn in gold thread
    for x in range(256):
        e = min(y, 47 - y); f = y / 47; k = f + .10 * math.sin(tau * x / 128); fold = math.sin(tau * (f * 2.2 + .12 * math.sin(tau * x / 64))); c = pick(TEAL if k < .5 + .12 * ((x + y) % 2) else VIO, 2.7 + 1.0 * fold)
        if e < 4: c = GOLD[(1, 3, 3, 1)[e]]
        put(x, 64 + y, c)
sheet = Image.fromarray(A, "RGBA"); D = ImageDraw.Draw(sheet)
for k in range(4):
    cx, cy = 32 + 64 * k, 64 + (17 if k % 2 else 30)
    for dx, dy, r, a0, a1 in ((0, 0, 7, 150, 400), (11, 2, 5, 200, 400), (-10, 3, 5, 100, 330), (0, 1, 3, 0, 250)): D.arc((cx + dx - r, cy + dy - r, cx + dx + r, cy + dy + r), a0, a1, H(GOLD[3]), 1)
    D.line((cx - 20, cy + 8, cx + 18, cy + 8), H(GOLD[2]), 1)
A = np.array(sheet)
# the five panels: line and wash as height, white (their colour comes from the corners). One long picture: clouds below, five cranes that rise through it
Z = 6; pic = Image.new("L", (200 * Z, 80 * Z)); D = ImageDraw.Draw(pic)
def cloud(cx, cy, s, on=1.):
    b = [(-15, 2, 5.5), (-7, -2, 7.5), (3, -5, 9), (12, 0, 6.5), (19, 3, 4)]
    for x, y, r in b: D.ellipse([(cx + (x - r) * s) * Z, (cy + (y - r) * s) * Z, (cx + (x + r) * s) * Z, (cy + (y + r) * s) * Z], int(78 * on))
    for x, y, r in b[:4]: D.arc([(cx + (x - r) * s) * Z, (cy + (y - r) * s) * Z, (cx + (x + r) * s) * Z, (cy + (y + r) * s) * Z], 180, 385, int(235 * on), int(1.05 * Z)); D.arc([(cx + (x - r * .5) * s) * Z, (cy + (y - r * .5 + 1) * s) * Z, (cx + (x + r * .5) * s) * Z, (cy + (y + r * .5 + 1) * s) * Z], 20, 290, int(190 * on), int(.8 * Z))
    for j, (l, r) in enumerate(((-24, 20), (-14, 27))): D.line([((cx + l * s) * Z), (cy + (6 + 3 * j) * s) * Z, (cx + r * s) * Z, (cy + (6 + 3 * j) * s) * Z], int((215 - 60 * j) * on), int(1. * Z))
def crane(cx, cy, s, flap, a):
    """a crane in flight: long neck ahead, legs behind, two wings of separate feathers"""
    ca, sa = math.cos(a), math.sin(a); T = lambda x, y: ((cx + (x * ca - y * sa) * s) * Z, (cy + (x * sa + y * ca) * s) * Z); g = lambda pts, v: D.polygon([T(*p) for p in pts], v); l = lambda pts, w, v=250: D.line([T(*p) for p in pts], v, max(1, int(w * s * Z)), joint="curve")
    l([(-5, 1), (-16, 4)], .7, 215); l([(-5, 1.6), (-15, 6)], .7, 215); g([(-7, 0), (-2, -2.2), (4, -1.8), (7, 0), (3, 2), (-3, 2)], 235); l([(6, -.3), (9, -2.4), (12, -2), (15, -3.4)], 1.3); l([(15, -3.4), (19.5, -3)], .8, 235); g([(14, -4.6), (16, -4.4), (16, -2.6), (14, -2.8)], 255)
    for w, (ex, k) in enumerate(((1, 1.), (-3.2, .82))):
        for j in range(8): f = j / 7; tip = (ex - 2 + 1.5 * f - 11 * f * f, -flap * (17 - 7 * f - 2 * f * f) * k); g([(ex + 2.6 - 6 * f, -1), (ex + 1.4 - 6 * f, -1), (tip[0] - .9, tip[1]), (tip[0] + .7, tip[1] - .4)], 250 - 9 * j - 45 * w)
for q in ((18, 70, .95), (62, 62, .8), (104, 72, 1.05), (146, 64, .82), (184, 71, .95), (40, 40, .42), (168, 36, .46), (94, 30, .38)): cloud(*q)
for q in ((21, 33, 1.0, 1., -.25), (60, 24, .92, -.75, -.15), (101, 46, 1.05, 1., -.32), (141, 22, .92, -.8, -.12), (180, 46, .95, .95, -.28)): crane(*q)
pic = np.asarray(pic.resize((200, 80), Image.LANCZOS), float); yy, xx = np.mgrid[0:80, 0:200]
for k in range(5):
    bx = 40 * k; g = np.minimum(np.minimum(xx[:, bx:bx + 40] - bx, bx + 39 - xx[:, bx:bx + 40]), np.minimum(yy[:, :40], 79 - yy[:, :40])); p = pic[:, bx:bx + 40].copy(); p[g < 1] = 0; p[(g == 2)] = np.maximum(p[g == 2], 120); A[112:192, bx:bx + 40] = 255; A[112:192, bx:bx + 40, 3] = p.astype("uint8")
# the feather, root at the bottom: a quill, long barbs that lean outwards with gaps of air, room for the eye at the top
Z = 8; f = Image.new("L", (48 * Z, 80 * Z)); D = ImageDraw.Draw(f); mid = lambda v: (24 + 1.2 * math.sin(v * 3)) * Z
for i in range(74):
    v = i / 73; y = (78 - 74 * v); w = (4.5 + 17.5 * math.sin(math.pi * min(1, .06 + .94 * v ** 1.25)) ** .75) * (1 if v < .93 else 1 - (v - .93) * 6)
    for s in (1, -1):
        l = w * (.82 + .18 * RNG.rand()); pts = [(mid(v) + s * l * u * Z, (y - 7 * u ** 1.4 * (1 - .4 * v)) * Z) for u in np.linspace(0, 1, 9)]
        for j in range(8): D.line([pts[j], pts[j + 1]], int((205 - 95 * j / 8) * (.78 + .22 * RNG.rand())), int((1.05 - .5 * j / 8) * Z))
D.line([(mid(i / 40), (79 - 70 * i / 40) * Z) for i in range(41)], 255, int(1.5 * Z), joint="curve")
A[112:192, 200:248] = 255; A[112:192, 200:248, 3] = np.asarray(f.resize((48, 80), Image.LANCZOS))
for y in range(32):                                            # 0,192 the leaf of the iron fans, rim at the top
    for x in range(32):
        u = abs(x - 15.5) / 16; c = TEAL[0 if y > 22 else 1 if y > 12 else 2]; c = TEAL[3] if u < .22 and y < 14 else c; q = math.hypot((x - 15.5) * .72, y - 13)
        if 3.6 < q < 5.2 and not (x > 16 and y > 13): c = GOLD[2]
        if 14 <= x <= 16 and 17 < y < 25: c = GOLD[1]
        if y < 4 or y > 28: c = GOLD[3 if y in (0, 1, 31) else 2]
        if x in (0, 31): c = GOLD[1] if y % 3 else GOLD[2]
        put(x, 192 + y, c)
Z = 8; f = Image.new("L", (64 * Z, 32 * Z)); D = ImageDraw.Draw(f)      # 32,192 the leaf of the wind fans, rim at the top: threads of wind that start at the foot, curls, a scalloped hem
for i in range(40): x = (i + .5) * 1.6; v = 60 + 90 * RNG.rand(); a = 31 - 6 * RNG.rand(); b = 3 + 9 * RNG.rand(); D.line([((x + .8 * math.sin(j * .5 + i)) * Z, (a + (b - a) * j / 12) * Z) for j in range(13)], int(v), int((.5 + .5 * RNG.rand()) * Z))
for i in range(4): cx = 8 + 16 * i; D.arc([(cx - 8) * Z, 1 * Z, (cx + 8) * Z, 13 * Z], 180, 360, 255, int(1.7 * Z)); D.arc([(cx - 5.6) * Z, 4.6 * Z, (cx + 5.6) * Z, 13 * Z], 180, 360, 170, int(.8 * Z)); D.ellipse([(cx - 2.2) * Z, 9.5 * Z, (cx + 2.2) * Z, 14.5 * Z], 210); D.arc([(cx - 4) * Z, 7.5 * Z, (cx + 4) * Z, 16.5 * Z], 0, 360, 225, int(.9 * Z)); D.arc([(cx - 3) * Z, 16 * Z, (cx + 3) * Z, 22 * Z], 150, 420, 170, int(.8 * Z))
A[192:224, 32:96] = 255; A[192:224, 32:96, 3] = np.asarray(f.resize((64, 32), Image.LANCZOS))
for (x0, y0, w, h), R, fn in (((96, 192, 32, 16), GOLD, lambda x, y: 2 + (y < 3) + (y in (1,)) - (y > 12) - (x % 8 == 7)), ((128, 192, 32, 16), [0x1A0E2C, 0x2A1745, 0x3D2362, 0x553583, 0x7A55AD], lambda x, y: 2 + (y < 3) - (y > 11) + (RNG.rand() < .1)),
                              ((160, 192, 32, 16), [0x1F1036, 0x331A55, 0x4A2878, 0x6A3FA3, 0xD99C32], lambda x, y: 4 if (x + y) % 8 == 0 else 2 + ((x + y) % 4 < 2) - (y > 11)), ((192, 192, 32, 16), [0x8B86A6, 0xB9BCD2, 0xDFE6EE, 0xF6FBFC], lambda x, y: 1 + (y < 9) + (y < 5) - (x < 3)),
                              ((96, 208, 32, 16), [0x0C4C54, 0x12686C, 0x1F8F8C, 0x3CB9AE, 0x7FE3D4], lambda x, y: 1 + 2 * (x % 4 < 2) + (y < 3) - (y > 12)), ((128, 208, 16, 16), [0x0F6E74, 0x22B3AC, 0x7AF5E4, 0xE2FFFA], lambda x, y: (x + y < 18) + (x + y < 10) + (x < 3))):
    for y in range(h):
        for x in range(w): put(x0 + x, y0 + y, pick(R, fn(x, y)))
A[204:208, 192:224] = H(0x6FF2E0); A[207, 192:224] = H(0x2FD0C0)   # the turquoise edge of the claws
for y in range(48):                                            # 208,208 the eye of the feathers, firm: gold rim, amber, turquoise, the violet heart with its notch, one spark
    for x in range(48):
        dx, dy = (x - 23.5) / 23, (y - 23.5) / 23; q = math.hypot(dx, dy * (.94 if dy > 0 else 1)) + .015 * math.sin(math.atan2(dy, dx) * 24); h = math.hypot(dx, dy - .16) + .20 * max(0, -dy + .1) * (abs(dx) < .13)
        c = None if q > 1 else 0x7A4A12 if q > .95 else 0xF6C858 if q > .84 else 0xC98426 if q > .76 else 0x0B4A5C if q > .71 else 0x7AF5E4 if q > .64 and dy < .2 else 0x22B3AC if q > .54 else 0x128089
        if h < .47: c = 0x2A1450
        if h < .40: c = 0x43207E if dy > .1 else 0x5A2FA4
        if math.hypot(dx + .13, dy + .02) < .085: c = 0xF4FFFC
        if c is not None: put(208 + x, 208 + y, c)
Image.fromarray(A, "RGBA").save(os.path.join(OUT, "magic_kit_fandance.png"))
