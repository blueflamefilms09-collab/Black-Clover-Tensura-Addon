"""Dusk Acolyte icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
Frame 6 of every moving icon is its still picture."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
LAMP, VEIL, HAIR, INDIGO, SILVER, CROOK = (242, 181, 106), (136, 142, 220), (214, 218, 232), (40, 44, 108), (214, 200, 176), (92, 74, 92)
GLOW, PALE, STOLE, SKIN = (255, 224, 130), (255, 248, 214), (232, 228, 246), (240, 196, 172)


def scene(kind, f=0, top=(34, 30, 86), low=(150, 82, 104), lift=0):      # the sky after sunset: indigo above, rose at the edge of the land
    s = Scene(kind, LAMP, f); q = s.im.load()
    for y in range(32):
        for x in range(32): u = max(0, min(1, (y // 3 * 3 - 5 + lift) / 22)); q[x, y] = mix(mix(top, low, u ** 1.5), (14, 10, 34), .5 * hypot(x - 15.5, (y - 18) * .7) / 17) + (255,)
    for x, y in ((6, 6), (25, 5), (21, 9), (10, 11), (27, 12)): q[x, y] = mix(top, W, .55) + (255,)
    return s
def finish(s):                                           # a small silver crescent in each corner of the lamp-gold rim
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in ((1, 1, W), (2, 1, (226, 230, 255)), (3, 1, VEIL), (1, 2, (226, 230, 255)), (1, 3, VEIL), (2, 2, INDIGO))]
    return im
def lantern(s, x, y, r, on=1, a=0, parts=1):             # crescent lantern, opens to the right, turned by a: dark frame, glowing glass, bars, a crystal below
    c = lambda b, k: (x + sin(b + a) * k, y - cos(b + a) * k); q = Pen()
    def shape(p, grow, col):                             # crescent as a polygon: outer arc and inner arc
        o = [c(b / 10 * 2.36 - pi / 2 * 1.0 - 1.18 * 0 - 0, 0) for b in range(0)]; A = 2.45; out = [c(-pi / 2 + A * (i / 10 - 1), r + grow) for i in range(21)]; ox, oy = c(pi / 2, r * .5); ri = r * .78 - grow; B = 2.05; inn = [(ox + sin(-pi / 2 + B * (1 - i / 10) + a) * ri, oy - cos(-pi / 2 + B * (1 - i / 10) + a) * ri) for i in range(21)]; p.poly(out + inn, col)
    shape(q, .9, CROOK); g = mix((86, 76, 110), GLOW, on); shape(q, -.35, g)
    q2 = Pen(); shape(q2, -.35, g); k = Pen(); ov = c(-pi / 2 - .25, r * .72); k.oval(*ov, r * .42, mix((120, 110, 150), W, on)); k.im.putalpha(ImageChops.multiply(k.im.split()[3], q2.im.split()[3])); q.im.alpha_composite(k.im)
    if r > 6:
        b = Pen(); [b.line([c(v, r * .3), c(v + .18, r)], mix(CROOK, (160, 100, 50), on), max(.7, r * .09)) for v in (-.5, -1.1, -2.1, -2.7)]; b.im.putalpha(ImageChops.multiply(b.im.split()[3], q2.im.split()[3])); q.im.alpha_composite(b.im)
    s.put(q); return c
def moth(s, x, y, k, flap):                              # flap 1 = wings wide, .2 = nearly shut
    p = Pen()
    for sx in (-1, 1):
        X = lambda v: x + sx * v * k * (.3 + .7 * flap); Y = lambda v: y + v * k - (1 - flap) * 3 * k
        p.poly([(X(.6), Y(1.4)), (X(5.6), Y(2)), (X(7.4), Y(5.4)), (X(5.4), Y(8)), (X(3.6), Y(7)), (X(1), Y(4.4))], (224, 132, 58)); p.poly([(X(.8), Y(1.8)), (X(4.8), Y(2.6)), (X(6), Y(5.2)), (X(4.6), Y(6.6)), (X(1.4), Y(4))], (255, 188, 92))
        p.poly([(X(.4), Y(1.6)), (X(1.6), Y(-3.4)), (X(6.4), Y(-7.6)), (X(11), Y(-7)), (X(11.4), Y(-3)), (X(8.6), Y(1.6)), (X(4), Y(2.8))], (240, 150, 66)); p.poly([(X(.8), Y(1)), (X(2.2), Y(-2.8)), (X(6.4), Y(-6.2)), (X(9.8), Y(-5.8)), (X(10), Y(-3)), (X(7.8), Y(.4)), (X(3.6), Y(1.6))], GLOW); p.poly([(X(1), Y(.2)), (X(2.8), Y(-2.6)), (X(5.6), Y(-4.2)), (X(4.4), Y(-.4))], PALE)
        p.oval(X(7.2), Y(-3), 1.7 * k * (.4 + .6 * flap), (120, 60, 110), 1.7 * k); p.oval(X(7), Y(-3.3), .8 * k * (.4 + .6 * flap), W, .8 * k)
    s.put(p); p = Pen(); p.line([(x - .6 * k, y - 4 * k), (x - 3 * k, y - 8 * k)], (120, 76, 70), .7 * k); p.line([(x + .6 * k, y - 4 * k), (x + 3 * k, y - 8 * k)], (120, 76, 70), .7 * k); p.oval(x, y + .6 * k, 1.4 * k, (120, 76, 70), 4.8 * k); p.oval(x - .2 * k, y - 2 * k, 1.3 * k, PALE, 1.8 * k); s.put(p)
def crook(s, pts, w, c=LAMP, core=PALE): p = Pen(); p.line(pts, dim(c, .35), w); p.line(pts, c, w * .72); p.line([(x - w * .1, y - w * .1) for x, y in pts], core, w * .34); s.put(p)
FACE = ["....VVVVVVVV....", "..VVlVVVVVVvVV..", ".VVlVVVVVVVVvVv.", ".TTTTTTBBTTTTTv.", "VVTHhHHBBHHhTTvv", "VVHHhHSHHSHhHHvv", "VlHhSSSSSSSShHvv", "VlHSKKSSSSKKsHvv", "VlHSWBSSSSBWsHvv", "VVHSWBSSSSBWsHvv", "VVHSSSSSSSSSsHvv", "VvHhSSSMMSSshHvv", "VvHh.SSSSSs.hHvv", "vvNTT.SSss.TTNvv", "v.NNNTIIIITNNN.v", ".VNNNNTIITNNNNV."]
def face(s, x, y, shut=False, warm=0):
    r = [v.replace("WB", "SS").replace("BW", "SS") if shut and i == 8 else v.replace("WB", "KK").replace("BW", "KK") if shut and i == 9 else v.replace("KK", "SS") if shut else v for i, v in enumerate(FACE)]; m = lambda c, k=.35: mix(c, (255, 206, 130), k * warm)
    px(s.im, r, x, y, {"V": m(VEIL), "l": m(lit(VEIL, .5)), "v": dim(VEIL), "T": SILVER, "B": (40, 92, 220), "H": m(HAIR), "h": m(dim(HAIR, .25)), "S": m(SKIN, .2), "s": dim(SKIN, .2), "K": (74, 60, 110), "W": W, "M": (200, 106, 110), "N": INDIGO, "I": W})


# ---------------------------------------------------------------- Extra: still
def moth_light(f):                                       # one great moth of warm light just lifted off the open hand
    s = scene("Extra", low=(108, 62, 104)); p = Pen(); p.limb([(1, 31), (9, 28)], INDIGO, 7); p.rect(4.6, 24, 7.4, 31, SILVER); s.put(p); p = Pen(); p.poly([(8, 25.4), (22, 25.4), (26.6, 24), (27.6, 25.6), (22, 28.6), (12, 30), (8, 29.6)], SKIN); p.poly([(10, 27.6), (22, 27.4), (27.6, 25.6), (22, 28.6), (12, 30), (8, 29.6)], dim(SKIN, .25)); p.limb([(11, 26), (14.6, 23.4)], SKIN, 2.2); s.put(p)
    moth(s, 16, 13.4, 1.12, 1); [s.e.point(q, fill=(200, 140, 60)) for q in ((6, 21), (26, 20), (22, 23), (9, 22))]
    return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def last_light(f):                                       # the crescent lantern swings from its crook beside the calm face; each swing toward them lights hood and hair; one slow blink
    s = scene("Unique", f, lift=2); a = .4 * sin(tau * (f - 2) / 16); warm = .5 + .5 * sin(tau * (f - 2) / 16)
    face(s, 14, 9 + (f in (10, 11, 12, 13, 14)), f in (11, 12), warm); X, Y = 8.6 + sin(a) * 2.6, 6.4 + cos(a) * 2.6; cx, cy = X + sin(a) * 5.4 - .4, Y + cos(a) * 5.4 + .6; s.e.ellipse((cx - 8, cy - 8, cx + 8, cy + 8), fill=mix((10, 6, 6), (52, 34, 14), warm)); s.bake()
    crook(s, [(5, 32), (5.4, 24), (4.4, 15), (4, 8), (5.4, 4.8), (8.6, 4.6)], 1.9, CROOK, lit(CROOK, .5)); p = Pen(); p.line([(8.6, 5), (X, Y)], SILVER, 1); s.put(p); lantern(s, cx, cy, 5.8, .7 + .3 * warm, -a)
    p = Pen(); p.poly([(cx - 1.2, cy + 7.4), (cx, cy + 6), (cx + 1.2, cy + 7.4), (cx, cy + 10)], (120, 180, 246)); s.put(p)
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def shepherds_hook(f):                                   # a giant crook of light comes in from the side (0-3), its curl goes round two foes (4-6), it draws them off (8-12), the next two walk up
    s = scene("Unique", f); dx = (26, 19, 11, 5, 1, 0, 0, 0, 1, 4, 9, 15, 21, 27, 30, 30)[f]; drag = dx if f >= 8 else 0; k = -1 if f in (6, 7) else 0
    X = drag; Z = (-15, -10, -5, -2)[f - 12] if f > 11 else None; q = [(12.6 + 9 * sin(a) + dx, 12.8 - 8.6 * cos(a)) for a in [-1.9 + i * .232 for i in range(16)]] + [(21.4 + dx, 17), (22.6 + dx, 24), (23.4 + dx, 34)]
    if Z is not None: X = Z
    s.paste(foe(9.4 + X - k, 27, (150, 66, 92), hurt=.4 if f == 5 else 0)); s.paste(foe(16 + X + k, 28.4, (212, 92, 84), arms=(1.2, 1.4) if f < 6 else (2.3, 2.5), hurt=.4 if f == 5 else 0))
    crook(s, q, 3.6); p = Pen(); p.oval(q[0][0], q[0][1], 2.2, LAMP); p.oval(q[0][0] - .3, q[0][1] - .4, 1.2, W); s.put(p)
    if dx < 14: p = Pen(); c = (24.6 + dx, 20 + (f % 3 == 0)); p.poly([(c[0] - 2.2, c[1] + 2), (c[0] - 1.4, c[1] - 2), (c[0] + 1.4, c[1] - 2), (c[0] + 2.2, c[1] + 2)], GOLD); p.oval(c[0] + (.8 if f % 2 else -.8), c[1] + 2.6, .9, PALE); s.put(p)
    return finish(s)


def nine_candles(f):                                     # nine candles in a ring, a running flame lights them clockwise (0-5), they stretch up and flare together (6-9), nine threads of smoke (11-14)
    s = scene("Unique", f, (24, 20, 58), (74, 44, 84)); order = sorted(range(9), key=lambda i: -cos(tau * i / 9)); H = (7, 9.4, 6, 8.4, 10, 6.6, 9, 6, 8); flare = {5: .3, 6: 1, 7: 1.25, 8: 1.1, 9: .6}.get(f, 0)
    p = Pen(); ring(p, 16, 21.6, 10.4, 4.6, (120, 76, 110), 1.2); s.put(p, False)
    if flare: p = Pen(); p.oval(16, 21.6, 9.6 * min(1, flare), (190, 104, 70), 4 * min(1, flare)); p.oval(16, 21.6, 6 * min(1, flare), (250, 178, 90), 2.4 * min(1, flare)); s.put(p, False)
    for i in sorted(range(9), key=lambda i: -cos(tau * (i + .5) / 9)):       # back to front
        a = tau * (i + .5) / 9; x, y = 16 + sin(a) * 10, 22.4 - cos(a) * 4.4; on = f * 1.7 + 1 > i and f < 11; h = H[i]; c = mix((190, 170, 190), (250, 238, 214), 1 if on else .3); p = Pen(); p.rect(x - 1.5, y - h, x + 1.5, y + 1.6, c); p.rect(x + .4, y - h, x + 1.5, y + 1.6, dim(c, .3)); p.rect(x - 1.5, y - h, x + 1.5, y - h + .9, W if on else c); s.put(p)
        if on: p = Pen(); k = 1 + flare * .9; tongue(p, x + (16 - x) * .1 * flare, y - h - .2, 4.6 * k, 3.4 + .6 * flare, s.t * 3 + i * .3, ((232, 120, 44), (255, 198, 84), W)); s.put(p)
        elif f >= 11 and f < 15: u = (f - 10) / 5; p = Pen(); p.line([(x + sin(j * 1.3 + f + i) * .9, y - h - 1 - j * 2.2 - 3 * u) for j in range(4)], mix((206, 200, 226), (90, 70, 110), u), 1); s.put(p, False)
    return finish(s)


HAND = ["..D.D....", ".DDDD.D..", ".DDDDDD.D", ".DDDDDDDD", "..DDDDDD.", "..DDDDD..", "...DDDD..", "...DDDD..", "...DDDD.."]
def long_shadow(f):                                      # the last sun stands behind the crook, its shadow runs out towards us (0-5), hands of dusk rise from it (4-6), grasp (7-10) and sink
    s = scene("Unique", f, (72, 40, 108), (238, 128, 78), 4); g = ease(span(f, -2, 4.6)) * (1 - ease(span(f, 11.4, 15.6))); hy = ease(span(f, 2.6, 5.6)) * (1 - ease(span(f, 10, 13.4))); p = Pen(); p.oval(12, 14.4, 10, (255, 150, 70)); p.oval(12, 14.4, 8.2, (255, 206, 104)); p.oval(12, 13.4, 5.6, PALE); s.put(p, False)
    p = Pen(); p.rect(0, 14.6, 32, 32, (196, 104, 78)); p.rect(0, 14.6, 32, 16, (255, 190, 110)); p.rect(0, 20, 32, 24, (160, 78, 78)); p.rect(0, 24, 32, 32, (124, 58, 76)); s.put(p, False); V, L = (52, 24, 84), 14.4 * g
    p = Pen()                                            # the shadow: the crook laid along the ground, wider towards us, gold at its rim
    for w, c in ((1.2, (255, 206, 104)), (0, V)):
        p.poly([(15 - w * .5, 15), (17 + w * .5, 15), (17 + .22 * L + w, 15 + L * .62), (15 - .22 * L - w, 15 + L * .62)], c)
        if g > .4: k = (g - .4) / .6; p.line([(16 + 4 * sin(-1.5 + v * .5 * k) * 2 * g + 0, 15 + L * .8 + 2.8 * cos(-1.5 + v * .5 * k) * -1.2 * g + 1.2) for v in range(8)], c, 3.6 * g + 1.6 * w)
    s.put(p, False)
    crook(s, [(14.6, 17), (14.6, 9), (15.4, 5), (18.2, 3.8), (21.6, 4.4), (22.4, 6.6)], 1.9, (60, 36, 62), (110, 70, 80)); lantern(s, 22.6, 11.6, 5, 1)
    if hy > .05:
        for sx in (-1, 1):                               # two hands of dusk
            rows = HAND; rows = [r[::-1] for r in rows] if sx < 0 else rows; X = 16 + sx * (8.6 - (f in (7, 9)) * 1.6) - 4.5; Y = 29 - 13 * hy + (f % 2 if 7 <= f <= 10 else 0); im = Image.new("RGBA", (32, 32)); px(im, rows + [rows[-1]] * 6, X, Y, {"D": (92, 50, 138)}); q = im.load()
            for y in range(1, 32):
                for x in range(1, 31):
                    if q[x, y][:3] == (92, 50, 138) and q[x - 1, y][:3] == K and q[x, y][3]: q[x, y] = (178, 116, 206, 255)
            s.paste(im)
    return finish(s)


def lullaby(f):                                          # two notes that are lamps sway like a cradle, three lines of music wind past them, two closed eyes watch over it
    s = scene("Unique", f, (26, 26, 84), (84, 58, 120)); a = .22 * sin(tau * s.t - 2.36 + pi / 2 + .9); g = .5 + .5 * sin(tau * s.t * 2)
    d = ImageDraw.Draw(s.im); [d.arc((x, 3 + (f in (8, 9, 10, 11)), x + 8, 9 + (f in (8, 9, 10, 11))), 15, 165, fill=(255, 226, 150)) for x in (6, 17)]; [d.point((x, 10 + (f in (8, 9, 10, 11))), fill=(255, 226, 150)) for x in (7, 13, 18, 24, 10, 21)]
    def lines(front):
        p = Pen()
        for i in range(3):
            pts = [(x, 21 + i * 2.6 + 3.4 * sin(tau * (x / 26 - s.t)) + (0 if front else 0)) for x in range(-1, 34)]; run = []
            for (x, y) in pts:
                if (cos(tau * (x / 26 - s.t)) > 0) == front: run.append((x, y))
                else: len(run) > 1 and p.line(run, (178, 170, 246) if front else (92, 84, 172), 1.1); run = []
            len(run) > 1 and p.line(run, (178, 170, 246) if front else (92, 84, 172), 1.1)
        s.put(p, front)
    lines(False); R = lambda x, y: (16 + (x - 16) * cos(a) - (y - 10) * sin(a), 10 + (x - 16) * sin(a) + (y - 10) * cos(a)); p = Pen()
    p.line([R(12, 23), R(12, 11.6)], GOLD, 1.7); p.line([R(23.4, 21.6), R(23.4, 10.2)], GOLD, 1.7); p.poly([R(11.2, 11), R(24.2, 9.2), R(24.2, 13), R(11.2, 14.8)], GOLD); p.poly([R(11.2, 11), R(24.2, 9.2), R(24.2, 10.2), R(11.2, 12)], PALE); s.put(p)
    lines(True)
    for x, y in ((9.4, 23.4), (20.8, 22)): X, Y = R(x, y); p = Pen(); p.oval(X, Y, 4, (214, 120, 50), 3.4); p.oval(X, Y, 3.1, GLOW, 2.6); p.oval(X, Y, 1.4 + .6 * g, W, 1.3 + .5 * g); s.put(p)
    return finish(s)


def stole_of_mercy(f):                                   # the two bands of the stole unroll and wrap round them crosswise, layer on layer (0-5), a cocoon with only the face free (6-10), they flutter off
    s = scene("Unique", f, (36, 34, 92), (118, 72, 118)); g = ease(span(f, -.6, 5)) * (1 - ease(span(f, 11, 15.6))); shut = 5 <= f <= 11; p = Pen(); p.poly([(10, 19), (22, 19), (26, 32), (6, 32)], VEIL); p.poly([(18, 19), (22, 19), (26, 32), (19, 32)], dim(VEIL)); p.rect(12.6, 19, 19.4, 32, INDIGO); s.put(p); face(s, 8, 4, shut, .5 * g)
    for i in range(4):                                   # each layer: one band of each side, laid across to the other
        k = max(0, min(1, g * 4.4 - i * .9))
        if k <= .02: continue
        y = 28.6 - i * 3.2; sx = 1 if i % 2 else -1; x0 = 16 - sx * 12.4; x1 = x0 + sx * 24.8 * k; bow = lambda x, o: y + 3.4 * (1 - ((x - 16) / 12.4) ** 2) - 2.4 + sx * (x - 16) * -.12 + o; xs = [x0 + (x1 - x0) * j / 12 for j in range(13)]; p = Pen(); c = STOLE if sx > 0 else (204, 196, 236)
        p.poly([(x, bow(x, -2.2)) for x in xs] + [(x, bow(x, 2.2)) for x in xs[::-1]], c); p.line([(x, bow(x, 1.7)) for x in xs], (222, 176, 96), 1); p.line([(x, bow(x, -1.8)) for x in xs], W, .8)
        if k < .98: [p.line([(x1, bow(x1, v)), (x1 + sx * 2.6, bow(x1, v) + 1.4 + sin(f + v))], GOLD, .9) for v in (-1.4, .2, 1.8)]
        s.put(p); d = ImageDraw.Draw(s.im)
        for x in (10, 16, 22):
            if (x - x0) * sx < 24.8 * k - 2: Y = round(bow(x, 0)); [d.point(q, fill=(84, 92, 200)) for q in ((x, Y - 1), (x - 1, Y), (x, Y + 1))]
    if g < .95 and f != 0:                               # free ends flying at the sides
        p = Pen()
        for sx in (-1, 1): u = 1 - g; q = [(16 + sx * (9 + j * 1.6 * u), 18 - j * 1.6 * u + 1.2 * sin(j * 1.3 + f)) for j in range(6)]; p.line(q, (206, 198, 236), 3 * u + .4); p.line(q, W, 1.2 * u)
        s.put(p)
    return finish(s)


def lantern_of_dusk(f):                                  # a great crescent lantern: dark at first, the wick is lit (2-4), it blazes and rings of warm light fall slowly (5-11), it goes out softly
    s = scene("Unique", f, (30, 24, 74), (110, 62, 94)); on = ease(span(f, 1, 5)) * (1 - ease(span(f, 11, 15))); a = .1 * sin(tau * s.t); bob = .5 * sin(tau * s.t * 1)
    if on > .1:
        for i in range(3):
            u = (s.t * 1.0 * 2 + i / 3) % 1; r = 8 + 9 * u; p = Pen(); q = [(16 + sin(v) * r * 1.05, 16 - cos(v) * r) for v in [tau * j / 40 for j in range(41)]]; p.line(q, mix((70, 40, 80), mix(LAMP, (120, 60, 84), u), on), 1.8 * (1 - .4 * u)); s.put(p, False)
    p = Pen(); [p.oval(16, y, 1.3, SILVER) for y in (2, 4.6)]; p.cut(16, 2, .5); p.poly([(13.4, 7.4), (16, 4.6), (18.6, 7.4)], CROOK); s.put(p)
    lantern(s, 16.6, 17 + bob, 10.6, on, a + .32)
    X, Y = 19.6, 18 + bob                                # the flame hangs in the bow of the moon
    if on > .15: p = Pen(); tongue(p, X, Y + 4.4, 9.4 * on, 6.4, s.t * 4, ((240, 130, 50), (255, 206, 96), W)); s.put(p); s.e.ellipse((X - 7, Y - 7, X + 7, Y + 7), fill=mix((0, 0, 0), (54, 34, 12), on))
    else: p = Pen(); p.line([(X, Y + 4.4), (X, Y + 1.6)], SILVER, 1); s.put(p)
    p = Pen(); p.rect(X - 2.6, Y + 4, X + 2.6, Y + 5.6, SILVER); s.put(p); p = Pen(); p.poly([(13.6, 28.2 + bob), (15, 26.6 + bob), (16.4, 28.2 + bob), (15, 31 + bob)], (120, 180, 246)); s.put(p)
    return finish(s)


ICONS = [("dusk_moth_light", "Moth Light", "Extra", "A great moth of warm light lifts off the open hand.", moth_light),
         ("dusk_last_light_of_evening", "Last Light of Evening", "Unique", "Their crescent lantern swings beside them. Wakes five passives and holds six attacks.", last_light),
         ("dusk_shepherds_hook", "Shepherd's Hook", "Unique", "Attack. A giant crook of light goes round two foes and draws them off.", shepherds_hook),
         ("dusk_nine_candles", "Nine Candles", "Unique", "Attack. Nine candles are lit one after another and flare together.", nine_candles),
         ("dusk_long_shadow", "Long Shadow", "Unique", "Attack. The crook's shadow runs out and hands of dusk rise from it.", long_shadow),
         ("dusk_lullaby", "Lamplighter's Lullaby", "Unique", "Attack. Two notes that are lamps sway while lines of music wind past.", lullaby),
         ("dusk_stole_of_mercy", "Stole of Mercy", "Unique", "Attack. The bands of the stole wrap round them like a cocoon.", stole_of_mercy),
         ("dusk_lantern_of_dusk", "Lantern of Dusk", "Unique", "Attack, the big one. A great crescent lantern is lit and its rings of light spread.", lantern_of_dusk)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Dusk Acolyte icons (scripted pixel art, preview only)", steps=(2, 6, 9, 12))
