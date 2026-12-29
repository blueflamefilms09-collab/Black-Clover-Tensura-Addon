"""New Order / Themis icons, third try: 32x32, 16 frames, all own drawings. usage: python icons3.py <out dir> <check.png>
Shapes are drawn 8x too big, shrunk, then outlined. Every icon shows one action that moves the main shape, not only sparks."""
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops
from math import sin, cos, pi, tau, hypot
import sys, os
F = 16; Z = 8; K = (10, 10, 20); W = (255, 252, 240)
GOLD = (255, 200, 72); GD = (186, 118, 34); TEAL = (84, 224, 214); VIO = (176, 122, 255); RED = (222, 56, 60); RD = (140, 26, 44); NAVY = (44, 74, 176); ND = (24, 38, 104); MASK = (158, 26, 54); WH = (240, 242, 250); STR = (216, 44, 56)
SKIN = (246, 206, 166); SKD = (196, 142, 106); HAIR = (255, 214, 92); HD = (206, 146, 40); AIR = (132, 200, 255); AD = (62, 112, 196); ICE = (190, 236, 255); ST = (150, 154, 168); SL = (200, 204, 214); SD = (90, 94, 112)
N = [("new_order", "New Order"), ("themis", "Themis"), ("body", "Body"), ("weapon", "Weapon"), ("giant", "Giant"), ("vacuum", "Vacuum"), ("bind", "Bind"), ("volley", "Volley"), ("catch", "Catch"), ("wall", "Wall"), ("rebel", "Rebel"),
     ("hazard", "Hazard"), ("footing", "Footing"), ("slick", "Slick"), ("shove", "Shove"), ("heal_cut", "Heal Cut"), ("world", "World of Order"), ("gravity", "Gravity"), ("sanctuary", "Sanctuary"), ("refuse", "Refuse")]
SMALL = {"hazard", "footing", "slick", "shove", "heal_cut"}; LAW = {"themis", "world", "gravity", "sanctuary", "refuse"}
def mix(a, b, t): t = max(0, min(1, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
def ease(u): u = max(0, min(1, u)); return u * u * (3 - 2 * u)
class Pen:
    def __init__(s): s.im = Image.new("RGBA", (32 * Z, 32 * Z)); s.d = ImageDraw.Draw(s.im)
    def p(s, pts, c): s.d.polygon([(x * Z, y * Z) for x, y in pts], fill=c + (255,))
    def r(s, x0, y0, x1, y1, c, rad=0): s.d.rounded_rectangle((x0 * Z, y0 * Z, x1 * Z, y1 * Z), rad * Z, fill=c + (255,))
    def o(s, x, y, r, c, ry=None): ry = ry or r; r > 0 and s.d.ellipse(((x - r) * Z, (y - ry) * Z, (x + r) * Z, (y + ry) * Z), fill=c + (255,))
    def l(s, pts, c, w=1):
        s.d.line([(x * Z, y * Z) for x, y in pts], fill=c + (255,), width=int(w * Z), joint="curve")
        for x, y in pts: s.o(x, y, w / 2, c)
    def box(s, x, y, w, h, c, d=2):                 # a block: front, lit top, dark side
        s.r(x, y, x + w, y + h, c); s.p([(x, y), (x + d, y - d), (x + w + d, y - d), (x + w, y)], mix(c, W, .4)); s.p([(x + w, y), (x + w + d, y - d), (x + w + d, y + h - d), (x + w, y + h)], mix(c, K, .45))
    def ball(s, x, y, r, c):                        # a real ball: dark rim, body, light, shine
        s.o(x, y, r, mix(c, K, .5)); s.o(x - r * .12, y - r * .14, r * .84, c); s.o(x - r * .26, y - r * .3, r * .52, mix(c, W, .4)); s.o(x - r * .36, y - r * .42, r * .22, W)
    def star(s, x, y, r, c, a=0, sq=1):             # a thick star; sq < 1 = turned sideways
        for dx, k in ((.9, mix(c, K, .5)), (0, c)): s.p([(x + dx * (1 if r > 2.4 else .5) + sin(a + i * pi / 5) * (r if i % 2 == 0 else r * .46) * sq, y + dx * .4 - cos(a + i * pi / 5) * (r if i % 2 == 0 else r * .46)) for i in range(10)], k)
    def small(s, line=True):
        a = s.im.resize((32, 32), Image.BOX); m = a.split()[3].point(lambda v: 255 if v > 118 else 0); a.putalpha(m)
        if not line: return a
        o = Image.new("RGBA", (32, 32), K + (0,)); e = m
        for q in ((1, 0), (-1, 0), (0, 1), (0, -1)): e = ImageChops.lighter(e, ImageChops.offset(m, *q))
        o.putalpha(e); o.alpha_composite(a); return o
def put(im, p, line=True): im.alpha_composite(p.small(line))
def bg(c):
    a, b = mix(c, (24, 30, 74), .7), mix(c, (8, 9, 24), .92); im = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32): im.putpixel((x, y), mix(a, b, (hypot(x - 15.5, y - 15) // 2 * 2) / 16) + (255,))
    return im
def frame(im, c, f, big):
    d = ImageDraw.Draw(im); d.rectangle((0, 0, 31, 31), outline=K); d.rectangle((1, 1, 30, 30), outline=mix(c, K, .5)); d.rectangle((2, 2, 29, 29), outline=c); d.rectangle((3, 3, 28, 28), outline=mix(c, K, .75))
    for x, y in ((1, 1), (30, 1), (1, 30), (30, 30)): d.point((x, y), fill=W)
    if big:
        for x, y in ((15, 1), (16, 1), (15, 30), (16, 30), (1, 15), (1, 16), (30, 15), (30, 16)): d.point((x, y), fill=W)
def glow(im, g, r=1.2): b = im.convert("RGB"); return ImageChops.add(ImageChops.add(b, g), g.filter(ImageFilter.GaussianBlur(r))).convert("RGBA")
FACE = ["HHHHHHHH", "HHhHHhHH", "HhSSSShH", "RRRSSRRR", "RwbRRbwR", "SSSssSSS", "SSSMMSSS", "sSSSSSSs"]; ZOMB = ["GGgGGGgG", "GGGGGGGG", "gGGGGgGG", "GGGGGGGG", "GkkGGkkG", "GGGggGGG", "GgkkkkgG", "gGGGGGGg"]
def head(im, x0, y0, z=2, face=FACE, talk=False, band=None, dp=4, top=HAIR):   # a player head: square front, top and side
    C = {"H": top, "h": mix(top, HD if top == HAIR else K, .7 if top == HAIR else .35), "S": SKIN, "s": SKD, "w": W, "b": (30, 90, 220), "R": MASK, "M": (150, 70, 66), "G": (110, 170, 92), "g": (78, 130, 70), "k": (20, 30, 24)}
    d = ImageDraw.Draw(im); T = 8 * z; x0, y0 = round(x0), round(y0); zomb = face is ZOMB; hc = C["G"] if zomb else top
    d.polygon([(x0 - 1, y0 - 1), (x0 + dp - 1, y0 - dp - 1), (x0 + T + dp, y0 - dp - 1), (x0 + T + dp, y0 + T - dp), (x0 + T, y0 + T), (x0 - 1, y0 + T)], fill=K)
    for k in range(dp): d.line((x0 + k, y0 - 1 - k, x0 + T - 1 + k, y0 - 1 - k), fill=mix(hc, W, .4))
    for k in range(dp): d.line((x0 + T + k, y0 - 1 - k, x0 + T + k, y0 + T - 2 - k), fill=mix(hc, K, .4)); (not zomb) and d.line((x0 + T + k, y0 + T * 5 // 8 - k, x0 + T + k, y0 + T - 2 - k), fill=mix(SKD, K, .3))
    for r in range(8):
        for i in range(8):
            c = C[face[r][i]]
            if band and r in (3, 4): c = band if r == 3 else mix(band, K, .25)
            if talk and r in (6, 7) and 2 <= i <= 5: c = (110, 24, 36) if r == 6 else (232, 110, 110)
            d.rectangle((x0 + i * z, y0 + r * z, x0 + i * z + z - 1, y0 + r * z + z - 1), fill=c)
def cape(p, x, y, ln, dr, w0, w1, ph, n=5):      # her cape: red and white stripes, one end held at (x, y), blown to the left, it waves
    for i in range(n):
        up, dn = [], []
        for q in range(9): u = q / 8; X = x - ln * u; wd = w0 + (w1 - w0) * u; mid = y + dr * u + wd * .22 * u * sin(tau * (ph - u * .7)); up.append((X, mid + wd * (i / n - .5))); dn.append((X, mid + wd * ((i + 1.06) / n - .5)))
        p.p(up + dn[::-1], STR if i % 2 == 0 else WH)
def fig(p, x, y, k=1, a=(0, 0), l=(0, 0), hero=True, c=None, skin=None, hair=None, ph=0):     # a block person, feet at y; a / l = arm and leg swing in radians; hero without c = her
    her = hero and c is None; s, sd = (c or NAVY, mix(c, K, .4) if c else ND) if hero else (c or (150, 40, 48), mix(c or (150, 40, 48), K, .4)); leg = NAVY if her else WH if hero else (70, 60, 80); h = skin or (SKIN if hero else (110, 170, 92)); hc = hair or (HAIR if hero else None)
    def arm(sx, q, cs, ch):
        X, Y = x + sx * 2.4 * k, y - 10 * k; at = lambda v: (X + sin(q) * v * k, Y + cos(q) * v * k); p.l([at(0), at(4.4)], cs, 1.8 * k)
        if her: p.l([at(0), at(.9)], STR if sx < 0 else mix(STR, K, .3), 2 * k); p.l([at(2.6), at(3.7)], mix(STR, K, .15), 2 * k); p.o(*at(2.5), .95 * k, GOLD)
        hero and p.o(*at(4.9), 1.05 * k, ch) or (not hero and sx < 0 and p.o(*at(4.9), 1.05 * k, ch))
    if her: cape(p, x + 1 * k, y - 9.6 * k, 8 * k, 4.4 * k, 2.6 * k, 8 * k, ph, 3)
    for i, q in ((1, l[1]), (0, l[0])): X = x + (-.95 + 1.9 * i) * k; p.l([(X, y - 5.4 * k), (X + sin(q) * 4.4 * k, y - 5.4 * k + cos(q) * 4.4 * k)], leg if i == 0 else mix(leg, K, .35), 1.9 * k); p.o(X + sin(q) * 4.6 * k, y - 5.4 * k + cos(q) * 4.6 * k, 1.1 * k, RED if hero else K)
    arm(1, a[1], sd, mix(h, K, .15)); p.r(x - 2.2 * k, y - 11 * k, x + 2.2 * k, y - 5 * k, s); p.r(x + 1.1 * k, y - 11 * k, x + 2.2 * k, y - 5 * k, sd)
    if her: p.r(x - 2.2 * k, y - 11 * k, x + 2.2 * k, y - 8 * k, WH); [p.r(x + v * k, y - 11 * k, x + (v + .9) * k, y - 8 * k, STR) for v in (-1.8, -.1, 1.4)]; p.r(x - 2.2 * k, y - 8.2 * k, x + 2.2 * k, y - 5.6 * k, GOLD); p.r(x + 1 * k, y - 8.2 * k, x + 2.2 * k, y - 5.6 * k, GD)
    arm(-1, a[0], s, h); p.box(x - 2.3 * k, y - 15.4 * k, 4.4 * k, 4.4 * k, h, 1 * k)
    if hc:
        hs = mix(hc, (150, 80, 20) if hc == HAIR else K, .35); w = .5 * sin(tau * ph) * k
        if her: p.p([(x - 1.6 * k, y - 11.4 * k), (x - 6.4 * k, y - 13.4 * k + w), (x - 1.6 * k, y - 15.6 * k)], hs)
        p.p([(x - 2.7 * k, y - 13 * k), (x - 5.2 * k, y - 16.6 * k + w), (x - 1 * k, y - 15.8 * k)], hs); p.p([(x - 2.4 * k, y - 15 * k), (x - 4.2 * k, y - 18.4 * k + w), (x + .8 * k, y - 15.8 * k)], hc); p.p([(x - .2 * k, y - 15 * k), (x - 1.2 * k, y - 18.8 * k + w), (x + 2.7 * k, y - 15 * k)], hc); p.r(x - 2.7 * k, y - 16.2 * k, x + 2.7 * k, y - 14.4 * k, hc, .5 * k)
    if her: p.r(x - 2.3 * k, y - 14 * k, x + 2.9 * k, y - 12.5 * k, MASK); p.r(x - 2.6 * k, y - 11.8 * k, x + 2.7 * k, y - 10.6 * k, NAVY); p.o(x, y - 11.2 * k, .5 * k, W)
def spin(p, im, deg, cx, cy, line=True): q = Pen(); q.im = p.im.rotate(deg, Image.BICUBIC, center=(cx * Z, cy * Z)); put(im, q, line)
def flame(p, x, y, h, w, t, cs=((226, 74, 30), (255, 158, 44), (255, 236, 130))):
    for c, k in zip(cs, (1, .7, .4)): p.p([(x - w * k, y), (x - w * k, y - h * k * .45), (x + sin(tau * t) * 1.2, y - h * k), (x + w * k, y - h * k * .45), (x + w * k, y)], c); p.o(x, y - h * k * .3, w * k, c)
STAR9 = ["....#....", "....#....", "...###...", "#########", ".#######.", "..#####..", "..#####..", ".###.###.", ".#.....#."]; STAR7 = ["...#...", "..###..", "#######", ".#####.", "..###..", ".##.##.", ".#...#."]; STAR5 = ["..#..", "#####", ".###.", ".#.#."]
def pixstar(im, x, y, c, m=STAR9):                  # a real five-pointed star, placed pixel by pixel so it never blurs; light from the upper left
    n = len(m[0]); X, Y = round(x - n / 2), round(y - len(m) / 2); on = {(i, r) for r, row in enumerate(m) for i, ch in enumerate(row) if ch == "#"}
    pt = lambda i, r, v: 4 <= X + i < 28 and 4 <= Y + r < 28 and im.putpixel((X + i, Y + r), v + (255,))
    for i, r in on: [pt(i + a, r + b, K) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)) if (i + a, r + b) not in on]
    for i, r in on: pt(i, r, mix(c, W, .55) if i <= n // 2 and r < len(m) // 2 else mix(c, K, .28) if i > n // 2 and r >= len(m) // 2 else c)
def draw(n, f):
    t = f / F; s = sin(tau * t); co = cos(tau * t); c = VIO if n in LAW else TEAL if n in SMALL else GOLD; im = bg(NAVY if c == GOLD else c); g = Image.new("RGB", (32, 32)); e = ImageDraw.Draw(g); p = Pen()
    if n == "new_order":                            # she says the order; two star seals (her two rules) circle her head while the wind blows her hair
        orb = [(16 + 7.6 * cos(tau * (t + i / 2)), 8.9 + 1.4 * sin(tau * (t + i / 2)), sin(tau * (t + i / 2)), i) for i in (0, 1)]; cols = ((236, 240, 255), (255, 60, 64))
        def seals(front):
            for x, y, z, i in orb:
                if (z > 0) == front: pixstar(im, x, y, cols[i], STAR9 if z > .45 else STAR7 if z > .1 or z < -.3 else STAR5)
        def lock(x, y, ln, up, b, c, i):              # one lock of hair, blown to the left, its tip waves
            up2, dn = [], []
            for q in range(9): u = q / 8; X = x - ln * u; Y = y - up * u ** .7 + 1.7 * u * sin(tau * (t * 2 - u * .5 - i * .21)); h = b * (1 - u) ** .8 + .1; up2.append((X, Y - h)); dn.append((X, Y + h))
            p.p(up2 + dn[::-1], c)
        cape(p, 17, 22.6, 14.5, 0, 7, 14.5, t, 5); lock(16, 14, 12.6, 1.4, 2.6, HD, 0); seals(False); put(im, p); p = Pen(); talk = f % 8 < 5; head(im, 12, 9, 2, talk=talk, dp=1)
        lock(19, 10.6, 15, 1.6, 2.2, HD, 3); lock(24, 9.6, 17, 3.2, 2.5, HAIR, 4); lock(28.4, 9, 13, 4.2, 2, mix(HAIR, W, .35), 5)
        p.p([(10.6, 22.8), (13.4, 25.6), (25.6, 25.6), (29, 22.8), (29, 29), (9.6, 29)], NAVY); p.p([(25.6, 25.6), (29, 22.8), (29, 29), (24.6, 29)], ND); put(im, p); p = Pen(); k = f % 8
        for X, Y in ((13, 27), (19, 27), (25, 27)): d = ImageDraw.Draw(im); d.point([(X, Y), (X - 1, Y), (X + 1, Y), (X, Y - 1), (X, Y + 1)], fill=W)
        if talk: [e.arc((20 - r, 22 - r, 20 + r, 22 + r), 0, 180, fill=mix((190, 140, 50), K, k / 5)) for r in (5 + k * 1.6, 7 + k * 1.6)]
        seals(True)
    elif n == "themis":                             # the lady of law: eyes bound in light, her great scales tip from side to side
        tl = 3.4 * s; X0, X1, cy = 6.6, 25, 7.4; LI = (222, 204, 255); LD = (134, 92, 222); cape(p, 17, 23, 13, 1, 9, 13, t, 5); p.p([(16, 18), (27, 15), (28.6, 28), (16, 29)], HD); put(im, p); p = Pen(); head(im, 8, 10, 2, dp=2); d = ImageDraw.Draw(im); q = int(t * 32) % 32
        for i in range(16):
            v = max(0, 1 - abs((i - q + 8) % 32 - 8) / 4); d.line((8 + i, 16, 8 + i, 19), fill=mix((196, 150, 255), W, .25 + .75 * v)); (i in (2, 3, 4, 11, 12, 13)) and d.line((8 + i, 18, 8 + i, 19), fill=W)
        p.p([(6.6, 23.6), (10, 26.4), (22.6, 26.4), (26.8, 23), (27.4, 29), (5.6, 29)], NAVY); p.p([(22.6, 26.4), (26.8, 23), (27.4, 29), (22, 29)], ND); put(im, p); p = Pen(); [d.point([(X, Y), (X - 1, Y), (X + 1, Y), (X, Y - 1), (X, Y + 1)], fill=GOLD) for X, Y in ((10, 27), (16, 27), (23, 27))]
        p.l([(X0, cy + tl), (15.8, cy - .4), (X1, cy - tl)], LD, 2.6); p.l([(X0, cy + tl - .5), (15.8, cy - .9), (X1, cy - tl - .5)], LI, 1.7); p.star(15.8, 6.8, 3.8, GOLD); put(im, p); p = Pen()
        for X, Y, col in ((X0, cy + tl, (255, 84, 80)), (X1, cy - tl, (90, 200, 255))):
            p.l([(X, Y), (X - 2.7, Y + 9)], LI, .8); p.l([(X, Y), (X + 2.7, Y + 9)], LI, .8); p.ball(X, Y + 7.4, 2.2, col); p.o(X, Y + 9.6, 3.3, LD, 2.4); p.r(X - 3.6, Y + 8.6, X + 3.6, Y + 10, LI, .6); e.ellipse((X - 2, Y + 5, X + 2, Y + 9), fill=mix(col, K, .8))
    elif n == "body":                               # she lifts a great block over her head, down and up
        u = ease(.5 - .5 * co); y = 12.5 - 5.6 * u; an = 2.0 + .9 * u; p.r(4, 27, 28, 29, (60, 70, 120)); fig(p, 15.5, 27.6, 1.02, (-an, an), (-.35 - .2 * (1 - u), .35 + .2 * (1 - u)), ph=t); put(im, p); p = Pen(); p.box(6.4, y - 4.4, 16.5, 5.6, ST, 2.4)
        for a, b in ((8.5, 1.4), (14, -.8), (18.6, 1)): p.r(a, y - 2.6 + b * .5, a + 2.6, y - 2 + b * .5, SD)
        if u > .9: e.line((4, 12, 6, 14), fill=(120, 90, 30)); e.line((27, 12, 25, 14), fill=(120, 90, 30))
    elif n == "weapon":                             # one swing, then a golden second swing follows it by itself
        def sword(a, bl, bd, ln=True):
            q = Pen(); q.r(14.3, 5, 17.7, 21, bl); q.p([(14.3, 5), (16, 2.4), (17.7, 5)], bl); q.r(16.2, 4.6, 17.7, 21, bd); q.r(11.6, 20.6, 20.4, 22.8, GOLD, .5); q.r(14.8, 22.8, 17.2, 27, (110, 64, 34)); q.o(16, 27.4, 1.6, RED); q.star(16, 21.7, 1.7, W); r = Pen(); r.im = q.im.rotate(-a, Image.BICUBIC, center=(16 * Z, 25 * Z), translate=(0, 1 * Z)); put(im, r, ln)
        def ang(k): return -52 + 104 * ease(k / 6)
        for q in range(4, 0, -1):
            k = f - 5 - q
            if 0 <= k <= 6: a = ang(k) * pi / 180; e.line((16 + 9 * sin(a), 26 - 9 * cos(a), 16 + 21 * sin(a), 26 - 21 * cos(a)), fill=mix((200, 140, 40), K, q / 5))
        a1 = ang(f) if f < 11 else 52 - 104 * ease((f - 11) / 5); f >= 5 and f < 13 and sword(ang(f - 5), GOLD, GD); sword(a1, (226, 234, 250), (140, 158, 200))
    elif n == "giant":                              # a giant made of air throws the same punch as she does
        u = ease(f / 5) if f < 9 else 1 - ease((f - 9) / 6); p.o(16, 27, 12, AD, 11); p.r(7, 15, 25, 29, AD, 3); p.box(11, 5.4, 9.6, 9.4, AIR, 2.4); p.p([(10.6, 9), (5.4, 4.6 + .6 * s), (13, 4.4)], mix(AIR, W, .45)); p.p([(12, 6), (9.4, 3 + .6 * s), (17, 4.6)], mix(AIR, W, .6)); p.r(10.8, 4.6, 21.4, 7.4, mix(AIR, W, .6), 1); p.r(11, 8.8, 20.6, 11.2, (44, 84, 176)); p.r(12.6, 9.2, 14.6, 10.6, W); p.r(17, 9.2, 19, 10.6, W); p.p([(8.6, 13), (11, 15.4), (20.6, 15.4), (23.4, 13), (23, 17.6), (9, 17.6)], (44, 84, 176)); [p.o(X, 16.2, .8, W) for X in (11, 15.8, 20.6)]; put(im, p); p = Pen()
        x, y, r = 24.2 - 3.4 * u, 14 + 6.4 * u, 2.8 + 4 * u; p.l([(24.4, 17), (x, y)], AIR, 3 + 2 * u); p.r(x - r, y - r * .9, x + r, y + r * .9, mix(AIR, K, .25), r * .35); p.r(x - r, y - r * .9, x + r * .8, y + r * .7, AIR, r * .35)
        for i in range(4): p.r(x - r + i * r * .47, y - r * .95, x - r + i * r * .47 + r * .36, y - r * .1, mix(AIR, W, .55), r * .12)
        put(im, p); p = Pen(); fig(p, 8.6, 28.6, .72, (.3 + 1.3 * u, -.4), (-.3, .4), ph=t); u > .9 and e.ellipse((x - 8, y - 7, x + 8, y + 7), outline=(60, 110, 160))
    elif n == "vacuum":                             # blocks are pulled round and into a dark ball
        for k in range(3):
            for i in range(26): u = i / 25; a = tau * (k / 3 + u * .62 + t / 3 * 1); r = 12.5 * (1 - u * .8); p.o(15.7 + r * cos(a), 15.7 + r * sin(a) * .86, .5 + 1.5 * (1 - u), mix(AIR, AD, u))
        put(im, p); p = Pen()
        for i in range(5): u = (t + i / 5) % 1; a = tau * (i * .38 + u * 1.25); r = 13 * (1 - u) ** .8; q = 1.9 * (1 - u) + .5; r > 3.6 and p.box(15.2 + r * cos(a) - q, 15.7 + r * sin(a) * .86 - q, 2 * q, 2 * q, ((126, 90, 58), (96, 160, 80), ST, (126, 90, 58), RED)[i], q * .5)
        put(im, p); p = Pen(); r = 4.6 + .5 * s; p.o(15.7, 15.7, r + .9, mix(AIR, W, .5)); p.o(15.7, 15.7, r, (10, 12, 34)); p.o(14.2, 14, r * .3, (60, 84, 170)); e.ellipse((9, 9, 22, 22), outline=(40, 70, 110))
    elif n == "bind":                               # chains fly in and pull tight round a zombie that still tries to move
        u = ease(f / 5) if f < 13 else 1 - ease((f - 12) / 4); sh = (1 if f % 4 < 2 else -1) if 5 <= f < 12 else 0; head(im, 7 + sh, 10, 2, ZOMB, dp=4)
        for (x0, y0, x1, y1) in ((3, 9, 28, 23), (28, 9, 3, 23)):
            m = 9
            for i in range(m):
                k = i / (m - 1); on = abs(k - .5) >= .5 - .52 * u
                if on: X, Y = x0 + (x1 - x0) * k + sh * .4, y0 + (y1 - y0) * k + 1.2 * sin(pi * k); q = 1.9 if i % 2 == 0 else 1.2; p.o(X, Y, q, GOLD if i % 2 == 0 else GD); i % 2 == 0 and p.o(X, Y, .7, K)
        put(im, p); p = Pen()
        if u >= 1: k = 1 - abs(f - 7) / 6; p.star(15.6, 17, 3.6 + .8 * k, GOLD); e.ellipse((11, 12, 20, 21), fill=(int(70 * k), int(50 * k), 12))
    elif n == "volley":                             # three arrows bend in the air and all hit the same mark
        tx = 24; j = 1.2 * max(max(0, 1 - abs(f - 7 - i * 2) / 2) for i in range(3)); p.o(tx + j + 1.4, 15.7, 4, SD, 8.6); [p.o(tx + j, 15.7, a, col, b) for a, b, col in ((3.8, 8.6, W), (2.9, 6.4, RED), (1.9, 4.2, W), (.9, 2, RED))]; put(im, p); p = Pen()
        for i, (ay, my, ey) in enumerate(((27, 1, 12), (4, 30, 19.4), (16, 12, 15.7))):
            u = (f + 2 - i * 2) / 7
            if 0 <= u:
                at = lambda v: ((1 - v) ** 2 * -4 + 2 * v * (1 - v) * 10 + v * v * (tx - 1), (1 - v) ** 2 * ay + 2 * v * (1 - v) * my + v * v * ey); v = min(1, u); h, b = at(v), at(v - .06); L = hypot(h[0] - b[0], h[1] - b[1]); dx, dy = (h[0] - b[0]) / L, (h[1] - b[1]) / L; b = (h[0] - dx * 7, h[1] - dy * 7); off = 12 * ease((f - 13) / 3); h = (h[0], h[1] + off); b = (b[0], b[1] + off)
                q = Pen(); q.l([b, h], (190, 128, 66), 1.4); u < 1 and q.p([(h[0] + dx * 2.8, h[1] + dy * 2.8), (h[0] - dy * 2.1, h[1] + dx * 2.1), (h[0] + dy * 2.1, h[1] - dx * 2.1)], GOLD); q.p([(b[0] - dx - dy * 2, b[1] - dy + dx * 2), (b[0] + dx * 2.4, b[1] + dy * 2.4), (b[0] - dx + dy * 2, b[1] - dy - dx * 2)], RED); put(im, q)
                if u < 1: e.line([at(max(0, v - w)) for w in (.55, .48, .41, .34)], fill=(120, 84, 24))
    elif n == "catch":                              # a fire ball flies at her, stops in the air, turns blue and flies back
        fig(p, 8.4, 28, .98, (1.55, -.3), (-.25, .3), ph=t); put(im, p); p = Pen(); u = f / 5; x = 30 - 11.6 * ease(u) if f <= 5 else 18.4 if f < 10 else 18.4 + 13 * ((f - 9) / 6) ** 1.6; k = 0 if f < 5 else min(1, (f - 5) / 4); col = mix((255, 110, 40), (70, 160, 255), k); y = 17.4; r = 4.4 + (.5 * sin(tau * f / 4) if 5 <= f < 10 else 0)
        dr = 1 if f <= 5 else -1
        if f < 5 or f > 9: [p.o(x + dr * i * 2.2, y + .7 * sin(f * 2 + i), r - i * .95, mix(col, K, .16 * i)) for i in (3, 2, 1)]
        p.ball(x, y, r, col); e.ellipse((x - 5, y - 5, x + 5, y + 5), fill=mix(col, K, .8))
        if 5 <= f < 10: q = Pen(); q.star(18.4, y, 2.6, GOLD, tau * (f - 5) / 25); put(im, p); p = q; R = 6 + (f - 5) * .7; e.ellipse((18.4 - R, y - R, 18.4 + R, y + R), outline=(130, 96, 30))
    elif n == "wall":                               # blocks of hard air drop in and lock; a shot breaks on them
        B = [(x, y) for y in (3, 2, 1, 0) for x in (0, 1, 2)]
        for i, (bx, by) in enumerate(B): u = min(1, max(0, (f + .6 - i * .42) / 2.6)); out = ease((f - 11 - (3 - by) * .5) / 4.2); X = 8.2 + bx * 5.6 + (1.4 if by % 2 else -.4); Y = 6.6 + by * 5.4 - 26 * (1 - ease(u)) + 27 * out; hitk = max(0, 1 - abs(f - 9) / 3) if by in (1, 2) else 0; p.box(X, Y, 5, 4.8, mix(mix(AD, AIR, .45 + .2 * ((bx + by) % 2)), W, .55 * hitk), 1.6)
        put(im, p); p = Pen()
        if 5 <= f <= 8: p.ball(.4 + (f - 5) * 2, 16, 2.6, RED)
        if 9 <= f <= 13: u = (f - 9) / 4; [p.o(6.4 - 6 * u * cos(a), 16 + 9 * u * sin(a) + 4 * u * u, 1.5 * (1 - u * .6), (255, 130, 60)) for a in (-1.2, -.6, 0, .6, 1.2)]; e.ellipse((7 - 5 * u - 1, 16 - 8 * u - 1, 7 + 5 * u + 1, 16 + 8 * u + 1), outline=mix((160, 200, 255), K, u))
    elif n == "rebel":                              # a thief's hand grabs the star; the star turns red and throws it back
        a = ease(f / 6) if f <= 6 else 1 - ease((f - 7) / 3) if f >= 7 else 1; b = max(0, 1 - abs(f - 8) / 4); r = 5.4 + 2 * b; col = mix(GOLD, (255, 60, 50), b); p.star(11, 16, r, col, .12 * s); p.o(11, 16, 1.6, mix(W, col, .3)); put(im, p); p = Pen(); e.ellipse((11 - r, 16 - r, 11 + r, 16 + r), fill=(int(20 + 110 * b), int(24 * (1 - b)), 6))
        x = 27 - 9.4 * a; h, hd = (112, 80, 150), (66, 44, 98); y = 16 - 3.5 * (b if f > 7 else 0); p.l([(x + 4, y), (34, y + 2)], (50, 34, 74), 5.4); p.r(x, y - 4, x + 6.4, y + 4.2, hd, 1.4); p.r(x, y - 4, x + 6, y + 3, h, 1.4); op = 1 if f > 7 else 0
        for i in range(4): p.l([(x + 1, y - 3 + i * 2.1), (x - 3 - op, y - 4.2 + i * 2.6 + (i - 1.5) * op)], h if i % 2 else mix(h, W, .16), 1.5)
        if f >= 7: u = (f - 7) / 8; [e.line((11 + cos(q) * (5 + 11 * u), 16 + sin(q) * (5 + 11 * u), 11 + cos(q) * (8 + 12 * u), 16 + sin(q) * (8 + 12 * u)), fill=mix((230, 60, 50), K, u)) for q in [tau * i / 9 for i in range(9)]]
    elif n == "hazard":                             # fire all round her, and she is calm inside a ball of air
        for i, (x, h) in enumerate(((5.6, 15), (10, 21), (15.6, 24), (21, 21), (26, 15))): flame(p, x, 29, h + 3 * sin(tau * (t * 2 + i * .37)), 3.6, t * 2 + i * .3)
        put(im, p); p = Pen(); p.o(15.7, 18.4, 8.9 + .5 * s, ICE); p.o(15.7, 18.4, 7.7 + .5 * s, (30, 66, 110)); put(im, p); p = Pen(); q = Image.new("RGBA", (32, 32)); head(q, 11, 15, 1, dp=2); q = q.crop((9, 11, 23, 25)).resize((14, 14), 0)
        im.alpha_composite(q.resize((14, 14), 0), (9, 11)); fl = Pen()
        for i, x in enumerate((5, 10.5, 20.5, 26.4)): flame(fl, x, 30, 7 + 2.4 * sin(tau * (t * 2 + i * .29)), 2.9, t * 2 + i * .4)
        put(im, fl); a = tau * t; e.arc((7, 10, 24, 27), int(a * 57.3), int(a * 57.3) + 80, fill=(150, 190, 200))
    elif n == "footing":                            # she runs over blocks of air that pop up under her feet
        for i in range(4): X = 30 - ((i * 9 + f * 9 / 8 * 1) % 36); up = ease((26 - X) / 8); dn = ease((X - 0) / 7); Y = 24.6 + 6 * (1 - up) + 7 * (1 - dn); p.box(X - 3.6, Y, 7.4, 2.8, mix(AD, ICE, .35 + .4 * up * dn), 1.8)
        for x, y, w in ((7, 7, 5), (24, 10, 4), (16, 5, 3)): X = 3 + (x - f * 25 / 16) % 25; p.r(X, y, X + w, y + 1.2, (190, 226, 240), .6)
        q = sin(tau * t * 2); put(im, p, False); p = Pen(); fig(p, 15.4, 24.6 - 1.4 * abs(cos(tau * t * 2)), 1, (q, -q), (-.85 * q, .85 * q), ph=t)
    elif n == "slick":                              # a zombie steps on ice, both feet fly up, and down it goes
        p.p([(4, 25), (9, 20.6), (28, 20.6), (24, 25)], ICE); p.p([(4, 25), (24, 25), (24, 28.4), (4, 28.4)], (92, 170, 220)); p.p([(24, 25), (28, 20.6), (28, 24.6), (24, 28.4)], (48, 104, 160)); X = 4 + (f * 1.5) % 22; p.l([(X + 2, 24), (X + 5, 21.6)], W, .8); put(im, p); p = Pen()
        u = f / 4 if f < 4 else 1; k = ease((f - 4) / 5) if f < 13 else 1 - ease((f - 13) / 3); x = 6.5 + 8 * ease(u) + 2 * k if f < 13 else 16.5 - 10 * ease((f - 13) / 3); lift = 5 * sin(pi * min(1, max(0, (f - 4) / 5))); wob = .6 * sin(f * 1.6); q = Pen(); fig(q, x, 24, .92, (-1.4 * k + wob * (1 - k), 1.6 * k - wob * (1 - k)), (.4 * sin(f * 1.6) + .5 * k, -.4 * sin(f * 1.6) + 1.1 * k), False); r = Pen(); r.im = q.im.rotate(82 * k, Image.BICUBIC, center=(x * Z, 18 * Z), translate=(0, int((3.6 * k - lift) * Z))); put(im, r)
        if 9 <= f <= 12: u = (f - 9) / 3; e.line((8 - 3 * u, 23, 6 - 4 * u, 21 - 2 * u), fill=(120, 190, 210)); e.line((23 + 2 * u, 22, 25 + 3 * u, 20 - 2 * u), fill=(120, 190, 210))
    elif n == "shove":                              # hard rings of air burst from her hand and throw the foe away
        fig(p, 8, 28.4, .95, (1.2 + .4 * ease(f / 3), -.4), (-.4, .4), ph=t); put(im, p); p = Pen(); u = ease((f - 5) / 7) if f >= 5 else 0; back = f >= 14; x = 22.6 + 11 * u; q = Pen(); (not back) and fig(q, 22.6, 28.4, .82, (-.3 - 1.4 * min(1, u * 3), .3 + 1.4 * min(1, u * 3)), (-.2, .3), False)
        r = Pen(); r.im = q.im.rotate(-150 * u, Image.BICUBIC, center=(22.6 * Z, 21 * Z), translate=(int(11 * u * Z), int(-13 * u * Z))); put(im, r)
        for i in range(3):
            v = (f - 2 - i * 1.7) / 8
            if 0 < v < 1: X = 13 + 15 * v; R = 2.4 + 7.4 * v; q = Pen(); q.o(X, 18.4, R * .5, mix(ICE, TEAL, v), R); q.im.paste((0, 0, 0, 0), None) if 0 else None; h = ImageDraw.Draw(q.im); w = 1.5 * (1 - .4 * v); h.ellipse(((X - R * .5 + w) * Z, (18.4 - R + w) * Z, (X + R * .5 - w * .4) * Z, (18.4 + R - w) * Z), fill=(0, 0, 0, 0)); put(im, q, False)
        if back: q = Pen(); fig(q, 22.6 + (15 - f) * 5 + 2, 28.4, .82, (-.3, .3), (-.2, .3), False); put(im, q)
    elif n == "heal_cut":                           # a beating heart is cut; the halves slide apart, then close again
        b = 1 + .1 * max(0, sin(tau * f / 4)) if f < 5 else 1; o = ease((f - 6) / 3) if f < 12 else 1 - ease((f - 12) / 4); q = Pen(); hc = (232, 48, 74)
        def heart(q, c, dx=0, dy=0, k=1): k *= b; q.o(11.6 + dx - .4 * (k - 1), 12.6 + dy, 5 * k, c); q.o(20 + dx, 12.6 + dy, 5 * k, c); q.p([(7 + dx - 5 * (k - 1), 14.6 + dy), (24.6 + dx + 5 * (k - 1), 14.6 + dy), (15.8 + dx, 25.4 * (1 + .3 * (k - 1)) + dy)], c)
        heart(q, (128, 18, 46), 1, 1); heart(q, hc); q.o(10.6, 11.2, 1.9, (255, 176, 180)); L = Image.new("L", q.im.size); ImageDraw.Draw(L).polygon([(0, 0), (26 * Z, 0), (5 * Z, 32 * Z), (0, 32 * Z)], fill=255)
        o <= .02 and put(im, q)
        for m, sx in () if o <= .02 else ((L, -1), (ImageChops.invert(L), 1)): h = Pen(); h.im = Image.composite(q.im, Image.new("RGBA", q.im.size), m); h.im = ImageChops.offset(h.im, 0, 0).transform(h.im.size, Image.AFFINE, (1, 0, -sx * 2.6 * o * Z, 0, 1, -sx * 1.5 * o * Z)); put(im, h)
        if 3 <= f <= 7: u = (f - 3) / 3; a, b2 = max(0, u - .55), min(1, u); X = lambda v: (28 - 23 * v, 3 + 26 * v); q = Pen(); q.l([X(a), X(b2)], W, 1.5); put(im, q, False); e.line(X(a) + X(b2), fill=(60, 150, 150), width=2)
        if o > .5: [e.point((15.6 + (i - 2) * 2.6, 18 + ((f * 1.4 + i * 3) % 9)), fill=(230, 60, 80)) for i in range(5)]
    elif n == "world":                              # the world turns inside a heavy ring; the ban bar closes over it
        q = Pen(); q.o(15.7, 15.7, 9, (18, 44, 110)); q.o(15.2, 15.2, 8.2, (44, 104, 206)); m = Image.new("L", q.im.size); ImageDraw.Draw(m).ellipse([v * Z for v in (6.9, 6.9, 24.5, 24.5)], fill=255); land = Pen()
        for lon, lat, w, h in ((0, -3.4, 3.6, 3), (.9, 2.6, 2.6, 3.8), (2.4, -1.6, 4.4, 3.4), (3.5, 4, 2.4, 2), (4.5, -3, 3, 2.6), (5.3, 2.4, 2.8, 2.6)): a = lon + tau * t; z = cos(a); R = (81 - lat * lat) ** .5; z > -.1 and land.o(15.7 + R * sin(a), 15.7 + lat, max(.3, w * max(.12, z)), mix((74, 190, 98), K, .35 * (sin(a) > .4)), h)
        q.im.paste(land.im, (0, 0), ImageChops.multiply(m, land.im.split()[3])); q.o(12, 11, 1.6, (190, 226, 255)); put(im, q); k = ease((f - 3) / 3) if f < 13 else 1 - ease((f - 13) / 3)
        q = Pen(); a0 = tau * t; q.o(15.7, 15.7, 12.2, mix(VIO, K, .35)); q.o(15.4, 15.3, 11.8, VIO); [q.o(15.6 + 11 * cos(a0 + i * tau / 8), 15.6 + 11 * sin(a0 + i * tau / 8), 1.2, W if i % 2 else GOLD) for i in range(8)]; ImageDraw.Draw(q.im).ellipse([v * Z for v in (6.1, 6.1, 25.3, 25.3)], fill=(0, 0, 0, 0)); put(im, q)
        if k > .05: q = Pen(); L = 9.4 * k; q.l([(15.7 - L * .72, 15.7 - L * .72 + .8), (15.7 + L * .72, 15.7 + L * .72 + .8)], RD, 3.4); q.l([(15.7 - L * .72, 15.7 - L * .72), (15.7 + L * .72, 15.7 + L * .72)], (255, 70, 74), 2.8); put(im, q)
    elif n == "gravity":                            # a huge weight comes down on a zombie, the ground breaks, it rises again
        y = -4 + 23.4 * (f / 5) ** 2 if f <= 5 else 19.4 if f < 11 else 19.4 - 23.4 * ease((f - 10) / 5.5); hit = 5 <= f < 11; sh = 1 if f == 5 else 0; k = max(0, min(1, (y - 13.8) / 5.6)); p.r(4, 26 + sh, 28, 29, (74, 60, 116)); p.r(4, 26 + sh, 28, 27.2 + sh, (124, 104, 184))
        if hit: [p.p([(X, 26), (X + dx, 23 - h), (X + dx + 1.8, 26)], (150, 126, 214)) for X, dx, h in ((4.6, -.6, 1.6), (7, .2, 0), (23, 1, 0), (25.4, 1.6, 1.6))]
        put(im, p); p = Pen(); H = 9 - 5.6 * k; w = 9 + 5 * k; p.box(15.4 - w / 2, 26 - H + sh, w, H, (110, 170, 92), 1.4); ey = 26 - H + H * .3; p.r(15.4 - w * .3, ey, 15.4 - w * .08, ey + max(1, H * .24), K); p.r(15.4 + w * .1, ey, 15.4 + w * .32, ey + max(1, H * .24), K); put(im, p); p = Pen()
        p.box(8, y - 6.4, 15, 12.6 - 4.8 + .2, (112, 84, 190), 2.6); p.r(12.4, y - 9.8, 18.6, y - 8, VIO, .8); p.p([(13, y - 4.4), (18, y - 4.4), (18, y - 1.4), (20.4, y - 1.4), (15.5, y + 1), (10.6, y - 1.4), (13, y - 1.4)], W)
        if 5 <= f <= 9: u = (f - 5) / 4; e.ellipse((15.5 - 6 - 8 * u, 25 - 1 - 2 * u, 15.5 + 6 + 8 * u, 25 + 1 + 2 * u), outline=mix((190, 140, 255), K, u))
    elif n == "sanctuary":                          # a dome closes over three friends; shots bounce off it
        p.r(4, 26.4, 28, 29, (64, 54, 118)); [fig(p, x, 27.6 - (1.2 * max(0, sin(tau * (t * 2 + x * .3)))), k, (-.2 - q, .2 + q), (-.15, .15), True, col, sk, hr, t) for x, k, q, col, sk, hr in ((8.7, .66, 0, (52, 150, 96), (170, 116, 80), (60, 40, 34)), (22.6, .66, 0, (214, 112, 44), SKIN, (150, 70, 40)), (15.7, .74, 1.9, None, None, None))]; put(im, p); p = Pen(); k = 1
        d2 = Pen(); d2.o(15.7, 27, 12.4, VIO, 17.6); d2.o(15.2, 27.6, 11.6, mix(VIO, W, .5), 16.8); h = ImageDraw.Draw(d2.im); h.ellipse([v * Z for v in (5.4, 11.9, 26, 43.2)], fill=(0, 0, 0, 0)); h.rectangle((0, 27.4 * Z, 32 * Z, 32 * Z), fill=(0, 0, 0, 0)); put(im, d2)
        for i in range(3): a = pi * ((t + i / 3) % 1); X, Y = 15.7 - 11.7 * cos(a), 27 - 16.9 * sin(a); p.star(X, Y, 2.2, GOLD, a)
        for i, (vx, x0) in enumerate(((1, 9), (-1, 22.4))):
            u = ((f + i * 8) % F) / 5; q = Pen(); X, Y = (x0 - vx * 7 * (1 - u), 11.4 - 12 * (1 - u)) if u <= 1 else (x0 - vx * 5.4 * (u - 1), 11.4 - 9 * (u - 1) + 5 * (u - 1) ** 2)
            if u < 2: q.ball(X, Y, 2.1, (255, 110, 70)); put(im, q)
            if 1 <= u < 1.7: R = 2 + (u - 1) * 9; e.ellipse((x0 - R, 11.4 - R * .7, x0 + R, 11.4 + R * .7), outline=mix((220, 180, 255), K, (u - 1) / .7))
    else:                                           # refuse: a poison skull flies at her; her shield turns and sends it away in pieces
        fig(p, 8.6, 28, .92, (1.3, -.3), (-.25, .3), ph=t); put(im, p); p = Pen(); wd = 2.7 + (.0 if f < 6 else 2.4 * sin(pi * min(1, (f - 6) / 5))); p.o(16.8, 17.2, wd + .7, GOLD, 9); p.o(16.4, 17.2, wd - .3, (118, 74, 206), 7.7); p.star(16.4, 17.2, 3.2, W, 0, wd / 5.1); put(im, p); p = Pen()
        if f <= 6: X, Y, q = 31 - 9.4 * (f / 6), 6 + 10 * (f / 6), 1
        else: u = (f - 6) / 9; X, Y, q = 21.6 + 9.5 * u, 16 - 17 * u + 8 * u * u, 1
        r = Pen(); gc = (130, 214, 84); r.box(X - 3.4, Y - 3.6, 6.4, 5.4, gc, 1.4); r.r(X - 2.2, Y + 1.8, X + 1.8, Y + 3.6, gc); r.r(X - 2.6, Y - 1.8, X - .8, Y + .4, K); r.r(X + .4, Y - 1.8, X + 2.2, Y + .4, K); v = Pen(); v.im = r.im.rotate(0 if f <= 6 else -34 * (f - 6), Image.BICUBIC, center=(X * Z, Y * Z)); f < 15 and put(im, v)
        if f < 6: [e.point((round(X + 4 + i * 1.6), round(Y - 4 - i * 1.5)), fill=mix((120, 200, 70), K, i / 4)) for i in range(4)]
        if 6 <= f <= 10: u = (f - 6) / 4; e.arc((20 - 2 - 7 * u, 16 - 2 - 8 * u, 20 + 2 + 7 * u, 16 + 2 + 8 * u), -100, 100, fill=mix((220, 170, 255), K, u))
    put(im, p); im = glow(im, g); frame(im, c, f, n in ("new_order", "themis")); return im.convert("RGB")
def font(s): return ImageFont.truetype("C:/Windows/Fonts/verdanab.ttf", s)
def gif(fr, path, ms=100):
    pal = Image.new("RGB", (fr[0].width, fr[0].height * 4)); [pal.paste(fr[i * len(fr) // 4], (0, i * fr[0].height)) for i in range(4)]; pal = pal.quantize(255, method=0); q = [x.quantize(palette=pal, dither=0) for x in fr]; q[0].save(path, save_all=True, append_images=q[1:], duration=ms, loop=0, disposal=1)
if __name__ == "__main__":
    OUT = sys.argv[1]; os.makedirs(OUT + "/icons", exist_ok=True); A = {n: [draw(n, f) for f in range(F)] for n, _ in N}
    for n, _ in N:
        st = Image.new("RGB", (32, 32 * F)); [st.paste(A[n][f], (0, 32 * f)) for f in range(F)]; st.save(f"{OUT}/icons/{n}_strip.png"); gif([a.resize((256, 256), 0) for a in A[n]], f"{OUT}/icons/{n}.gif")
        far = max(sum(1 for a, b in zip(A[n][0].get_flattened_data(), A[n][f].get_flattened_data()) if sum(abs(x - y) for x, y in zip(a, b)) > 60) for f in range(F)) / 1024; print(f"{n}: at most {far:.0%} of the picture moves"); assert far > .08, n + " hardly moves"
    chk = Image.new("RGB", (32 * 8 * 3, 32 * 3 * len(N)))
    for r, (n, _) in enumerate(N): [chk.paste(A[n][c * 2].resize((96, 96), 0), (c * 96, r * 96)) for c in range(8)]
    chk.crop((0, 0, 768, 960)).save(sys.argv[2] + "_a.png"); chk.crop((0, 960, 768, 1920)).save(sys.argv[2] + "_b.png")
    fs = []
    for f in range(F):
        s = Image.new("RGB", (1010, 850), (16, 19, 34)); d = ImageDraw.Draw(s)
        for i, (n, tx) in enumerate(N): x, y = 30 + i % 5 * 196, 18 + i // 5 * 208; s.paste(A[n][f].resize((160, 160), 0), (x, y)); d.text((x + 80, y + 179), tx, font=font(16), fill=W, anchor="mm")
        fs.append(s)
    gif(fs, OUT + "/1_all_icons.gif")
