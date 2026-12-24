"""One For All icons: 32x32, 16 frames, all own drawings. usage: python icons.py <out dir>
Shapes are drawn 8x too big, shrunk to 32x32, then given a dark outline, so they read as solid pixel art."""
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops
from math import sin, cos, pi, tau, hypot
import random, sys, os
OUT = sys.argv[1]; F = 16; Z = 8; K = (10, 10, 18); W = (255, 255, 250)
SKIN = (240, 200, 160); SKD = (186, 134, 100); GLOVE = (238, 240, 244); GLD = (150, 160, 184); HAIR = (104, 66, 38); HAID = (70, 42, 26); SUIT = (28, 116, 92); SUD = (14, 62, 56); BOOT = (214, 44, 48); BOD = (128, 18, 34)
GREEN = (110, 255, 170); TEAL = (70, 240, 220); BLUE = (90, 170, 255); RED = (255, 70, 60); YEL = (255, 226, 80); PUR = (170, 110, 235)
# frame colour = the past holder's own glow
HOLD = {"yoichi": (240, 244, 255), "gearshift": (80, 150, 255), "fa_jin": (255, 72, 66), "danger_sense": (90, 220, 110), "blackwhip": (255, 152, 50), "smokescreen": (172, 100, 240), "float": (255, 140, 200)}
N = [("one_for_all", "One For All"), ("evolved", "Evolved"), ("smash", "Smash"), ("blackwhip", "Blackwhip"), ("float", "Float"), ("danger_sense", "Danger Sense"), ("smokescreen", "Smokescreen"), ("fa_jin", "Fa Jin"), ("gearshift", "Gearshift")]
def mix(a, b, t): t = max(0, min(1, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
class Pen:                                      # draws in 32x32 units on a big sheet
    def __init__(s): s.im = Image.new("RGBA", (32 * Z, 32 * Z)); s.d = ImageDraw.Draw(s.im)
    def p(s, pts, c): s.d.polygon([(x * Z, y * Z) for x, y in pts], fill=c + (255,))
    def r(s, x0, y0, x1, y1, c, rad=0): s.d.rounded_rectangle((x0 * Z, y0 * Z, x1 * Z, y1 * Z), rad * Z, fill=c + (255,))
    def o(s, x, y, r, c, ry=None): ry = ry or r; s.d.ellipse(((x - r) * Z, (y - ry) * Z, (x + r) * Z, (y + ry) * Z), fill=c + (255,))
    def l(s, pts, c, w=1):
        s.d.line([(x * Z, y * Z) for x, y in pts], fill=c + (255,), width=int(w * Z), joint="curve")
        for x, y in pts: s.o(x, y, w / 2, c)
    def small(s, line=True):
        a = s.im.resize((32, 32), Image.BOX); m = a.split()[3].point(lambda v: 255 if v > 118 else 0); a.putalpha(m)
        if not line: return a
        o = Image.new("RGBA", (32, 32), K + (0,)); o.putalpha(ImageChops.lighter(ImageChops.lighter(ImageChops.offset(m, 1, 0), ImageChops.offset(m, -1, 0)), ImageChops.lighter(ImageChops.offset(m, 0, 1), ImageChops.offset(m, 0, -1))))
        o.alpha_composite(a); return o
def bg(c, f):
    a, b = mix(c, (20, 24, 44), .62), mix(c, (8, 9, 20), .9); im = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32): im.putpixel((x, y), mix(a, b, (hypot(x - 15.5, y - 15) // 2 * 2) / 16) + (255,))
    return im
def frame(im, c, f, big=False):
    d = ImageDraw.Draw(im); lo = mix(c, K, .5)
    d.rectangle((0, 0, 31, 31), outline=K); d.rectangle((1, 1, 30, 30), outline=lo); d.rectangle((2, 2, 29, 29), outline=c); d.rectangle((3, 3, 28, 28), outline=mix(c, K, .75))
    for x, y in ((1, 1), (30, 1), (1, 30), (30, 30)): d.point((x, y), fill=W)
    if big:
        for x, y in ((15, 1), (16, 1), (15, 30), (16, 30), (1, 15), (1, 16), (30, 15), (30, 16)): d.point((x, y), fill=W)
    p = int(f / F * 112)
    for k in range(6):
        q = (p - k) % 112; x, y = (2 + q, 2) if q < 28 else (29, 2 + q - 28) if q < 56 else (29 - (q - 56), 29) if q < 84 else (2, 29 - (q - 84)); d.point((min(29, x), min(29, y)), fill=mix(W, c, k / 6))
def glow(im, g, r=1.1):                          # light added on top, with a soft edge
    b = im.convert("RGB"); g = g.convert("RGB"); return ImageChops.add(ImageChops.add(b, g), g.filter(ImageFilter.GaussianBlur(r))).convert("RGBA")
def bolt(d, x0, y0, x1, y1, seed, c, n=4, j=2.2):
    r = random.Random(seed); pts = [(x0 + (x1 - x0) * i / n + (r.uniform(-j, j) if 0 < i < n else 0), y0 + (y1 - y0) * i / n + (r.uniform(-j, j) if 0 < i < n else 0)) for i in range(n + 1)]; d.line(pts, fill=c)
def fist(p, dy=0):                              # a raised fist, back of the hand to you: smooth glove, four short fingers folded on top
    c, cd = (222, 227, 238), (150, 160, 190)
    p.p([(11, 20 + dy), (21, 20 + dy), (22, 30), (10, 30)], SUIT); p.p([(17.5, 20 + dy), (21, 20 + dy), (22, 30), (18.2, 30)], SUD); p.r(9.4, 20.4 + dy, 22, 23.2 + dy, BOOT, .6); p.r(18, 20.4 + dy, 22, 23.2 + dy, BOD, .6)
    p.r(8.6, 9.4 + dy, 22.8, 21 + dy, cd, 2.6); p.r(8.6, 9.4 + dy, 20.8, 21 + dy, c, 2.6); p.r(21, 11.4 + dy, 24.2, 17.6 + dy, cd, 1.4)
    for i in range(4): x = 8.7 + i * 3.6; p.r(x, 6.6 + dy + (.8 if i in (0, 3) else 0), x + 3, 12 + dy, c if i < 3 else cd, 1.2)
    for i in range(3): p.r(11.8 + i * 3.6, 8 + dy, 12.4 + i * 3.6, 12.4 + dy, (84, 94, 128))
def whips(im, all_pts, w0=1.35, w1=.55):         # solid black whips with one shared teal rim
    a, b = Pen(), Pen()
    for pts in all_pts:
        for k, (x, y) in enumerate(pts): w = w0 + (w1 - w0) * k / (len(pts) - 1); a.o(x, y, w + 1.0, TEAL); b.o(x, y, w + .1, (12, 14, 26))
    im.alpha_composite(a.small()); im.alpha_composite(b.small(False))
def puff(p, x, y, r, v=0): p.o(x, y, r, mix((70, 38, 116), K, v)); p.o(x - .5, y - .7, r * .85, mix((116, 72, 176), K, v)); p.o(x - 1, y - 1.4, r * .58, mix((162, 114, 220), K, v * .6)); p.o(x - 1.4, y - 2, r * .26, (208, 172, 246))
FACE = ["HHHHHHHH", "HHHHHHHH", "HHhSSHHH", "HSSSSSSH", "SwgSSgwS", "SSSssSSS", "SSmmmmSS", "sSSSSSSs"]      # own face, 8x8 like a player skin
SIDE = ["HHHHHHHH", "HHHHHHHH", "HHHHHHHh", "HHHHHHhh", "hHHshhhh", "sHsshhhh", "ssssshhh", "ssssssss"]
def head(im, x0, y0, look=0, wide=False, eyes=None, blaze=None, z=2):      # a real player head: square front, top and side
    C = {"H": blaze or HAIR, "h": mix(blaze or HAIR, K, .35), "S": SKIN, "s": SKD, "w": W, "g": eyes or (42, 150, 92), "m": (150, 92, 72)}; d = ImageDraw.Draw(im); T = 8 * z
    d.polygon([(x0 - 1, y0 - 1), (x0 + 3, y0 - 6), (x0 + T + 5, y0 - 6), (x0 + T + 5, y0 + T - 4), (x0 + T, y0 + T), (x0 - 1, y0 + T)], fill=K)
    for k in range(5): d.line((x0 + k, y0 - 1 - k, x0 + T - 1 + k, y0 - 1 - k), fill=mix(C["H"], W, .16 + (.08 if k == 2 else 0)))
    for i in range(4):
        for r in range(8):
            for q in range(z): im.putpixel((x0 + T + i, y0 + r * z + q - 1 - i), mix(C[SIDE[r][i * 2]], K, .3) + (255,))
    for r in range(8):
        for i in range(8):
            ch = FACE[r][i]
            if look and r == 4: ch = "SgwSSgwS"[i] if look < 0 else "SwgSSwgS"[i]
            if wide and r == 3 and i in (1, 2, 5, 6): ch = "w"
            if wide and r == 6 and i in (3, 4): ch = "m"
            elif wide and r == 6: ch = "S"
            d.rectangle((x0 + i * z, y0 + r * z, x0 + i * z + z - 1, y0 + r * z + z - 1), fill=C[ch])
GLYPH = {"L": "100100100100111", "O": "111101101101111", "W": "101101101111101", "M": "101111111101101", "I": "111010010010111", "D": "110101101101110", "H": "101101111101101", "G": "111100101101111", "T": "111010010010010", "P": "111101111100100", "0": "111101101101111", "1": "010110010010111", "2": "111001111100111", "5": "111100111001111", "7": "111001001010010", "%": "101001010100101"}
def label(im, tx, c):                            # tiny readout along the bottom, so the icon itself says the state
    d = ImageDraw.Draw(im); d.rectangle((4, 21, 27, 27), fill=(10, 12, 24)); d.line((4, 21, 27, 21), fill=mix(c, K, .45)); x = 16 - (len(tx) * 4 - 1) // 2
    for ch in tx:
        for i, b in enumerate(GLYPH[ch]):
            if b == "1": d.point((x + i % 3, 22 + i // 3), fill=c)
        x += 4
HERO = ["....h.....h.......", ".h..hh...hL...h...", ".hh.hLh.hhL..hh..h", "..hhhLhhhLhh.hLhh.", "h.hhLhhhLhhhhhLh..", "hhhhhhhLhhhhhhhhhh", ".HhhLhhhhhhLhhhhH.", "HHhhhhHhhhhHhhhhHH", "..HhHhHHhhHHhHhH..", "..HHhHsHhHHsHhHH..",
        "..HKKHssHHssHKKH..", "..sEEKKssssKKEEs..", "..SsEeEKssKEeEsS..", "..SSssSSssSSssSS..", "...SSSSskSSSSSs...", "...sSSSSSSSSSSs...", "....sSSKKKKSSs....", ".....sSssssSs.....", "......ssssss......"]      # own drawing: wild hair, brows pulled down, mouth shut tight
LEFT = (75, 50, 25, 10)                          # Last Embers: how much of the old power is left
GEARS, CHARGE = ("LOW", "MID", "HIGH", "TOP"), (25, 50, 75, 100, 200)
def draw(n, f, st=None):                         # st = the live state to show (gear 0-3, charge 0-4); without it the icon runs through them
    t = f / F; s = sin(tau * t); p = Pen(); g = Image.new("RGB", (32, 32)); e = ImageDraw.Draw(g); big = n == "one_for_all"
    c = (92, 226, 150) if n == "one_for_all" else (255, 208, 92) if n == "evolved" else (226, 232, 240) if n == "smash" else (255, 128, 44) if n == "last_embers" else HOLD[n]; im = bg(c if n != "evolved" else BLUE, f)
    if big:
        ev = n == "evolved"; cc = list(HOLD.values()) + [YEL]
        if ev:                                    # solid tongues of blue light stand round the fist
            q = Pen()
            for col, k in (((26, 70, 190), 1), ((60, 150, 255), .74), ((170, 230, 255), .46)):
                for i in range(7):
                    x = 6.2 + i * 3.15; h = (8.5 + 3.4 * sin(tau * (t * 2 + i * .37)) + (4 if i in (2, 4) else 6.5 if i == 3 else 0)) * k; q.p([(x - 2.6 * k, 27), (x - 2.5 * k, 17), (x + .8 * sin(tau * (t + i * .3)), 15.5 - h), (x + 2.5 * k, 17), (x + 2.6 * k, 27)], col)
            im.alpha_composite(q.small())
        fist(p, .4 * s); im.alpha_composite(p.small()); p = Pen(); d = ImageDraw.Draw(im)
        veins = [[(12, 29), (12, 24), (11, 20), (13, 17), (12, 14)], [(16, 29), (16, 21), (15, 18), (17, 15)], [(20, 28), (19, 23), (20, 19), (19, 16)]]
        for i, v in enumerate(veins):             # the power runs up the arm as thin lines
            v = [(x, y + round(.4 * s)) for x, y in v]; d.line(v, fill=(255, 206, 70) if ev else (255, 122, 58)); q = (t * 2 + i * .23) % 1 * (len(v) - 1); a, b = v[int(q)], v[min(len(v) - 1, int(q) + 1)]; u = q - int(q); x, y = round(a[0] + (b[0] - a[0]) * u), round(a[1] + (b[1] - a[1]) * u); d.point((x, y), fill=W); e.point((x, y), fill=(120, 60, 40))
        if not ev:
            for i, h in enumerate(cc):            # the eight holders' lights circle the fist
                a = tau * (i / 8 + t / 8); x, y = round(15.3 + cos(a) * 11), round(15 + sin(a) * 11); d.rectangle((x, y, x + 1, y + 1), fill=h); d.point((x, y), fill=mix(h, W, .6))
        if f % 4 < 3:
            for q in range(3 if ev else 2): bolt(e, *random.Random(f // 2 * 7 + q).choice([(5, 8, 7, 23), (26, 7, 24, 22), (6, 25, 25, 27), (7, 5, 24, 6)]), f // 2 * 31 + q, mix(BLUE, W, .2) if ev else GREEN, 4, 1.8)
    if n == "evolved":                            # fierce close-up: head low, burning eyes, hair blown up, whips, blue fire, smoke and red charge all at once
        q = Pen()
        for col, k in (((24, 64, 190), 1), ((50, 135, 250), .84), ((150, 220, 255), .6)):
            for x, h in ((5.5, 15), (9, 21), (15.5, 25), (22, 21), (25.5, 15)): h = (h + 1.6 * sin(tau * (t * 2 + x * .21))) * k; w = 3.2 * k; q.p([(x - w, 29), (x - w * .9, 29 - h * .5), (x + 1.2 * sin(tau * t + x), 29 - h), (x + w * .9, 29 - h * .5), (x + w, 29)], col)
        im.alpha_composite(q.small(False)); al = []
        for sx in (-1, 1): al.append([(15.5 + sx * (5 + 6.6 * sin(k / 33 * 2.5)), 24 - 17.5 * (k / 33) ** 1.25 + 1.1 * k / 33 * sin(tau * (k / 33 - t) + sx)) for k in range(34)])
        whips(im, al, .5, .1)
        for x0, h in ((5, 12), (8, 17), (23, 17), (26, 12), (12, 23), (19, 23), (15.5, 25)):      # blue fire stands close round the head
            for c1, k in (((30, 84, 220), 1), ((70, 165, 255), .72), ((185, 235, 255), .42)): w = 1.9 * k; h1 = (h + 2 * sin(tau * (t * 2 + x0 * .23))) * k; p.p([(x0 - w, 25), (x0 - w, 25 - h1 * .55), (x0 + .8 * sin(tau * t + x0), 25 - h1), (x0 + w, 25 - h1 * .55), (x0 + w, 25)], c1)
        im.alpha_composite(p.small(False)); p = Pen()
        p.p([(4, 29), (5.4, 24.6), (10, 22), (21, 22), (25.6, 24.6), (27, 29)], SUIT); p.p([(18, 22), (21, 22), (25.6, 24.6), (27, 29), (19, 29)], SUD); w1 = sin(tau * t); p.p([(20, 23), (27, 20.6 + w1), (28, 23.4 + w1), (21, 26.4)], (176, 128, 48)); p.p([(9.4, 22), (21.8, 22), (22.6, 25), (15.8, 27.4), (8.6, 25)], (222, 176, 70)); p.p([(8.8, 24.2), (15.8, 25.4), (22.4, 24.2), (22.6, 25), (15.8, 27.4), (8.6, 25)], (160, 112, 42)); im.alpha_composite(p.small()); p = Pen(); d = ImageDraw.Draw(im)
        hot = mix((210, 40, 40), (255, 160, 90), .5 + .5 * sin(tau * t * 2)); d.line([(6, 27), (8, 25)], fill=hot); d.line([(25, 27), (23, 25)], fill=hot); d.point([(9, 27), (22, 27)], fill=hot)
        C = {"H": (12, 62, 62), "h": (26, 138, 122), "L": (128, 255, 222), "S": (222, 176, 140), "s": (168, 118, 96), "k": (92, 58, 62), "K": K, "W": (244, 246, 250), "E": (240, 255, 255), "e": (90, 200, 255), "G": (196, 204, 220), "g": (98, 108, 138)}
        px = {}
        for r, row in enumerate(HERO):            # the hair tips whip about, the face stays still
            sway = (0, 1, 1, 0, 0, -1, -1, 0)[(f + r) % 8] if r < 3 else 0
            for i, ch in enumerate(row):
                if ch != ".": px[7 + i + sway, 4 + r] = C[ch]
        for x, y in list(px):
            for q1 in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                if q1 not in px and 4 <= q1[0] < 28 and 4 <= q1[1] < 28: im.putpixel(q1, K + (255,))
        for q1, c1 in px.items(): im.putpixel(q1, c1 + (255,))
        lit = (f // 2) % 4                              # fire streams from the outer eye corners
        for sx, x0 in ((-1, 9), (1, 22)):
            for i in range(4): d.point((x0 + sx * i, 15 - i - (1 if (i + lit) % 4 == 0 and i else 0)), fill=mix((230, 252, 255), (50, 130, 255), i / 3))
        for X, Y in ((10, 15), (11, 16), (12, 16), (13, 16), (21, 15), (20, 16), (19, 16), (18, 16)): e.point((X, Y), fill=(20, 60, 110))
        q = Pen(); [puff(q, x, y, r) for x, y, r in ((5.6 + s * .5, 28.4, 2.7), (25.6 - s * .5, 28.4, 2.7))]; im.alpha_composite(q.small())
        if f % 4 < 2: bolt(e, *random.Random(f).choice([(5, 6, 8, 24), (26, 6, 23, 24), (6, 22, 13, 27)]), f * 17, mix(BLUE, W, .35), 5, 1.8)
    if n == "smash":                              # the fist drives into a stone block, it cracks and bursts into chunks
        hit = 4; k = f / hit if f < hit else 1; x = -9 + 12.4 * k ** 2 + (1.4 if f > hit else 0) - (max(0, f - 11) * 2.4); r = random.Random(4); u = (f - hit - 2) / 9
        st1, st2, st3 = (146, 150, 160), (188, 192, 200), (88, 92, 106)
        if f < hit + 2:                           # whole block, real sides, cracks run out from the hit
            j = 1 if f == hit else 0; p.r(17 + j, 8, 25.6 + j, 25, st1); p.p([(17 + j, 8), (19.4 + j, 5.6), (28 + j, 5.6), (25.6 + j, 8)], st2); p.p([(25.6 + j, 8), (28 + j, 5.6), (28 + j, 22.6), (25.6 + j, 25)], st3)
            for a, b, c2, d2 in ((18, 10, 21, 11), (22, 13, 25, 14), (18, 21, 20, 22), (22, 19, 24, 20)): p.r(a + j, b, c2 + j, d2, (122, 126, 138))
        im.alpha_composite(p.small()); p = Pen(); d = ImageDraw.Draw(im)
        if hit <= f < hit + 2:
            for pts in ([(17, 16), (20, 14), (21, 11), (24, 8)], [(17, 16), (21, 17), (23, 15), (27, 14)], [(17, 16), (19, 19), (22, 21), (23, 24)]): d.line(pts[:2 + (f - hit) * 2], fill=(24, 24, 34) if f == hit else (255, 250, 220))
        if f >= hit + 2:                          # chunks: little cubes thrown out and falling
            for i in range(13):
                cx, cy = 18.5 + i % 3 * 3.2, 9 + i // 3 * 3.6; vx, vy = 2 + r.random() * 9, (cy - 16) * 1.3 + r.uniform(-3, 2); X, Y, q = cx + vx * u ** .7, cy + vy * u ** .7 + 7 * u * u, (1.75 - .5 * (i % 3) * .6) * (1 - .55 * u)
                p.r(X - q, Y - q, X + q, Y + q, st1); p.p([(X - q, Y - q), (X - q + .9, Y - q - .9), (X + q + .9, Y - q - .9), (X + q, Y - q)], st2); p.p([(X + q, Y - q), (X + q + .9, Y - q - .9), (X + q + .9, Y + q - .9), (X + q, Y + q)], st3)
            im.alpha_composite(p.small()); p = Pen()
            if u < .4:
                for a in (-1.2, -.7, -.2, .3, .8, 1.3): r0, r1 = 3 + u * 14, 7 + u * 16; e.line((17 + cos(a) * r0, 16 + sin(a) * r0, 17 + cos(a) * r1, 16 + sin(a) * r1), fill=mix((190, 230, 200), K, u * 2))
        if f in (hit, hit + 1, hit + 2): R = 3.4 - (f - hit) * .8; e.ellipse((17 - R, 16 - R, 17 + R, 16 + R), fill=(150, 150, 120))
        p.p([(1, 12.4), (x + 5, 11.4), (x + 5, 21), (1, 21.6)], SUIT); p.p([(1, 18.5), (x + 5, 18), (x + 5, 21), (1, 21.6)], SUD); p.r(x + 3.4, 10.4, x + 5.8, 21.8, BOOT, .8)
        p.r(x + 5.2, 10, x + 13, 22, GLD, 2); p.r(x + 5.2, 10, x + 12.2, 20.8, GLOVE, 2)
        for i in range(4): p.r(x + 10, 10.1 + i * 2.85, x + 14, 12.5 + i * 2.85, GLOVE, 1); p.r(x + 10, 12 + i * 2.85, x + 13.6, 12.6 + i * 2.85, GLD, .3)
        if f < hit:
            for i in range(3): e.line((4, 12 + i * 4, max(4, 4 + x + 4), 12 + i * 4), fill=(50, 150, 110))
    if n == "blackwhip":                          # a raised glove throws three whips that sway and hook at the tip
        al = []
        for i, (ax, ln, cu) in enumerate(((-7.6, 11.5, -1), (0, 14.5, 1), (7.6, 11.5, 1))):
            pts = []
            for k in range(48):
                u = k / 47; b = min(1, u / .7); x = 15.4 + ax * b ** 1.1 + 1.2 * b * sin(tau * (b * .6 - t) + i * 2.1); y = 22.5 - ln * b
                if u > .7: a = (u - .7) / .3 * 3.7; r = 2.5 * (1 - .4 * (u - .7) / .3); x += cu * (2.5 - r * cos(a)); y -= r * sin(a)
                pts.append((x, y))
            al.append(pts)
        whips(im, al, 1.5, .3); d = ImageDraw.Draw(im)
        for i, pts in enumerate(al): x, y = pts[8 + int((t + i / 3) % 1 * 22)]; d.point((round(x - .5), round(y - .5)), fill=(60, 190, 180))      # light runs up each whip
        p.p([(11.4, 25), (19.6, 25), (20.6, 29.6), (10.4, 29.6)], SUIT); p.p([(17.4, 25), (19.6, 25), (20.6, 29.6), (17.8, 29.6)], SUD); p.r(10.4, 25.6, 20.6, 27.6, BOOT, .5)
        p.r(10.6, 20.4, 20.4, 26, GLD, 1.4); p.r(10.6, 20.4, 18.6, 25.6, GLOVE, 1.4); [p.r(12.8 + j * 2.4, 20.4, 13.3 + j * 2.4, 22.8, (96, 106, 140)) for j in range(3)]
    if n == "float":                              # a hero hangs in the air, tiny trees far below
        dy = 1 - 1.3 * sin(tau * t); q = Pen(); q.r(4, 26.4, 28, 29, (74, 156, 84)); q.r(4, 27.8, 28, 29, (112, 76, 50))
        for x in (6.4, 24): q.r(x, 24.4, x + 1, 26.6, (96, 62, 38)); q.r(x - 1.4, 22.2, x + 2.4, 25, (40, 112, 60), .4)
        im.alpha_composite(q.small())
        p.p([(13, 9.6 + dy), (8.4 + s, 11.4 + dy), (6.6 + s * 1.4, 17 + dy), (12.4, 14.6 + dy)], (246, 206, 84)); p.p([(13, 12.6 + dy), (7.6 + s, 15 + dy), (6.6 + s * 1.4, 17 + dy), (12.4, 14.6 + dy)], (196, 146, 50))
        p.r(13, 4 + dy, 18.2, 9 + dy, SKIN, .8); p.r(12.6, 3.4 + dy, 18.8, 5.8 + dy, HAIR, .8); p.r(12.6, 4 + dy, 14, 7.6 + dy, HAIR, .4); p.r(16, 6.2 + dy, 17, 7.4 + dy, (40, 60, 60))
        p.r(12.8, 9 + dy, 18.6, 14.8 + dy, SUIT, .5); p.r(17, 9 + dy, 18.6, 14.8 + dy, SUD, .4); p.l([(13, 10.2 + dy), (10.4, 12.4 + dy)], SUIT, 1.9); p.l([(18.4, 10.2 + dy), (21.4, 11.6 + dy)], SUD, 1.9); p.o(10, 13 + dy, 1.2, GLOVE); p.o(22.4, 11.8 + dy, 1.2, GLOVE)
        p.l([(14.2, 14.8 + dy), (13.8, 17.4 + dy)], SUIT, 2.1); p.l([(17.2, 14.8 + dy), (18.6, 16.2 + dy)], SUD, 2.1); p.r(12.4, 17.2 + dy, 15.4, 19.6 + dy, BOOT, .4); p.r(17.4, 16 + dy, 20.2, 18.4 + dy, BOD, .4)
        for x, dl in ((12, 0), (15, 5), (18, 2), (20, 7)): u = ((f + dl) % 8) / 8; y = 20.6 + dy + u * 4; ImageDraw.Draw(im).rectangle((x, y, x + 1, y), fill=mix((255, 214, 236), (120, 60, 100), u) + (255,))
    if n == "danger_sense":                       # a real player head turns its eyes as the bolt strikes at it
        q = f % 8; on = q < 5; k = min(1, (q + 1) / 2); head(im, 5, 11, look=1 if on else 0, wide=1 <= q < 5)
        if on:
            b = [(28, 4), (23.4, 4), (19, 10.6), (22.4, 10.6), (19, 17.4), (27.8, 8.8), (24, 8.8)]; mv = (1 - k); z = Pen(); z.p([(x + mv * 3, y - mv * 4) for x, y in b], YEL); z.p([(x + mv * 3, y - mv * 4) for x, y in ((26.4, 4.7), (23.8, 4.7), (20.8, 9.7), (23, 9.7))], (255, 252, 214)); p = z
            if q > 0:
                for a in (-1.2, -.5, .2): r = 2.5 + q * 1.1; ImageDraw.Draw(im).point((round(21 + cos(a) * r), round(17 - sin(a) * r)), fill=YEL)
    if n == "smokescreen":                        # a thick wall of smoke rolls upward; a dark hero stands inside, only the eyes are clear
        for i, (x, y, r) in enumerate(((8, 20, 5), (23, 20, 5), (11, 13, 5), (20.5, 13, 5), (15.5, 16, 7))): puff(p, x + .5 * sin(tau * t + i), y + .4 * cos(tau * t + i * 2), r, .3)
        pf = []
        for i in range(12): u = (t + i * .618) % 1; a = (i * 5) % 12 - 5.5; pf.append((25 - 16.5 * u, 15.5 + a * (1.25 + .25 * u) + .7 * sin(tau * (t + i * .3)), 4.6 * sin(pi * (.12 + .88 * u)) ** .7, i))
        for y, x, r, i in sorted(pf, reverse=True): puff(p, x, y, max(.3, r), .1 * (i % 3))
        im.alpha_composite(p.small()); p = Pen(); z = Image.new("RGBA", (32, 32)); d = ImageDraw.Draw(z); dk = (36, 16, 62, 190); d.rectangle((12, 11, 19, 17), fill=dk); d.rectangle((10, 18, 21, 27), fill=dk); im.alpha_composite(z); d = ImageDraw.Draw(im)
        if f != 11:
            for X in (13, 17): d.rectangle((X, 13, X + 1, 14), fill=GREEN); d.point((X, 13), fill=W); e.rectangle((X, 13, X + 1, 14), fill=(16, 60, 34))
        for x, y, r in ((7.5 + s, 26, 4.2), (23.5 - s, 26, 4.2), (13 + .6 * s, 27.4, 3.6), (18.6, 27.6 + .4 * s, 3.4), (9, 20 + .7 * s, 2.4), (22.4, 19 - .7 * s, 2.4)): puff(p, x, y, r)
    if n == "fa_jin":                             # the boot presses the spring down; each step stores more, 200% bursts
        lv = st if st is not None else (0, 0, 0, 1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4, 4, 4)[f]; k = (.2, .45, .7, 1, 1)[lv]; pulse = .5 + .5 * sin(tau * t * 2); hot = mix((160, 44, 44), (255, 110, 60), k) if lv < 4 else mix((255, 150, 60), (255, 244, 170), pulse); j = (f % 2) * .6 if lv == 4 else 0
        top = 9 + k * 4.6 + .35 * pulse; wire = Pen(); h = (18.6 - top - 3) / 3
        [wire.l([(7.6 if i % 2 else 17.6, top + 3 + i * h), (17.6 if i % 2 else 7.6, top + 3 + (i + 1) * h)], hot, 1.6) for i in range(3)]; im.alpha_composite(wire.small())
        p.r(5.6, 18.6, 20, 20.8, (70, 74, 92), .4); p.r(5.6, 18.6, 20, 19.4, (150, 156, 178), .3)
        p.p([(8.6 + j, top - 6), (15 + j, top - 6), (15 + j, top - 2.4), (8.6 + j, top - 2.4)], SUIT); p.r(8 + j, top - 4.4, 15.6 + j, top + 1.6, BOOT, .8); p.r(8 + j, top - 1.6, 19.4 + j, top + 1.6, BOOT, 1.2); p.r(13.6 + j, top - 4.4, 15.6 + j, top - 1.6, BOD, .4); p.r(7.6 + j, top + 1, 19.6 + j, top + 2.6, (244, 238, 230), .5)
        for i in range(4):
            lit = lv >= i; y = 17 - i * 4.2; p.r(23, y, 27.4, y + 3.2, ((255, 214, 90) if lv == 4 else (255, 84, 70)) if lit else (70, 28, 36), .3)
            if lit and i == min(lv, 3): e.rectangle((24, y + 1, 26, y + 2), fill=mix(K, (140, 80, 50), pulse))
        im.alpha_composite(p.small()); p = Pen()
        if lv == 4:                               # the overcharge cannot stay inside
            for i in range(9): a = tau * i / 9 + .3; r = 6.5 + ((f * 1.3 + i * 2) % 5); e.line((13 + cos(a) * r, 12 + sin(a) * r * .8, 13 + cos(a) * (r + 2.4), 12 + sin(a) * (r + 2.4) * .8), fill=(230, 110, 40))
        else:
            for i in range(2 + lv): e.point((6 + (i * 5) % 16, 18 - ((f * 2 + i * 5) % 13)), fill=RED)
        label(im, f"{CHARGE[lv]}%", (255, 224, 110) if lv == 4 else (255, 150, 130))
    if n == "gearshift":                          # like the gear display in a car: LOW at the bottom, TOP at the top; a spinning cog stands at the gear you are in
        gr = st if st is not None else f // 4; d = ImageDraw.Draw(im); d.rectangle((4, 4, 27, 27), fill=(10, 14, 32))
        cols = ((60, 130, 255), (70, 175, 255), (120, 220, 255), (255, 255, 255))
        for j in range(4):
            y = 22 - j * 6; on = j == gr; past = j < gr
            d.rectangle((12, y, 27, y + 5), fill=mix(cols[j], K, .35 if on else .72 if past else .9)); d.line((12, y + 5, 27, y + 5), fill=(8, 10, 22))
            if on: d.rectangle((12, y, 27, y + 5), fill=(24, 84, 190) if j < 3 else (60, 150, 235))
            x = 13
            for ch in GEARS[j]:
                for i, g1 in enumerate(GLYPH[ch]):
                    if g1 == "1": d.point((x + i % 3, y + i // 3), fill=W if on else mix(cols[j], K, .3 if past else .62))
                x += 4
            if on: e.rectangle((12, y, 27, y + 5), fill=mix((0, 0, 0), (30, 60, 90), .5 + .5 * sin(tau * t * 2)))
        pv = max(0, gr - 1) if st is None else gr; u = min(1, (f % 4 + 1) / 2); cy = 24.5 - (pv + (gr - pv) * u) * 6; cy = max(8, min(23.8, cy)); q = Pen()
        for i in range(6): a = tau * (i / 6 + t * (1 + gr) / 6); q.o(8 + cos(a) * 3, cy + sin(a) * 3, 1, cols[gr])
        q.o(8, cy, 3, cols[gr]); q.o(8, cy, 1.2, (10, 14, 32)); im.alpha_composite(q.small())
    if n == "last_embers":                        # a flame on glowing coal: the less power is left, the smaller the flame and the darker the coal
        lv = st if st is not None else f // 4; k = (1, .74, .52, .32)[lv]; d = ImageDraw.Draw(im)
        for i in range((8, 6, 4, 3)[lv]):         # sparks fly up, near the end it is only smoke
            u = (t + i * .618) % 1; x = 6 + (i * 7) % 20 + 1.6 * sin(tau * (u + i * .3)); d.point((round(x), round(17 - 13 * u)), fill=mix((255, 200, 90), (120, 40, 20), u) if lv < 3 else mix((130, 120, 126), (50, 40, 48), u))
        for col, m in (((206, 40, 18), 1), ((255, 126, 24), .74), ((255, 232, 120), .42)):      # three tongues that bend left and right
            for x0, h, w, ph in ((9.4, 8.4, 2.3, .3), (22, 9, 2.3, .62), (15.6, 14, 4.6, 0)):
                h1 = h * (.2 + .8 * k) * m * (1 + .14 * sin(tau * (t * 2 + ph))); w1 = w * m * (.4 + .6 * k); a = (3.2 * k + .5) * sin(tau * (t + ph)); L = []; R = []
                for q in range(9): v = q / 8; g1 = w1 * (sin(pi * (.2 + .8 * v ** .85)) ** .8); cx = x0 + a * v * v; y = 18 - h1 * v; L.append((cx - g1, y)); R.append((cx + g1, y))
                p.p(L + R[::-1], col)
        im.alpha_composite(p.small()); p = Pen(); heat = .5 + .5 * sin(tau * t * 2)
        for x0, y0, x1, i in ((5.4, 16.4, 12, 0), (19, 16.4, 26, 1), (10.6, 15, 20.6, 2)):      # three lumps of coal, each with a top and a side
            c0 = mix((40, 38, 48), (74, 40, 40), k * .5); p.r(x0, y0 + 1.6, x1, 21, c0); p.p([(x0, y0 + 1.6), (x0 + 1.6, y0), (x1 + 1, y0), (x1, y0 + 1.6)], mix((92, 90, 106), (255, 120, 40), .75 * k * (.35 + .65 * (.5 + .5 * sin(tau * (t * 2 + i * .3)))))); p.p([(x1, y0 + 1.6), (x1 + 1, y0), (x1 + 1, 21), (x1, 21)], mix(c0, K, .5))
        im.alpha_composite(p.small()); p = Pen(); d = ImageDraw.Draw(im)
        for i, v in enumerate([[(12, 18), (14, 19), (16, 18), (18, 20)], [(7, 20), (8, 18), (10, 19)], [(22, 18), (23, 20)]][:3 if lv < 2 else 4 - lv]): q = .5 + .5 * sin(tau * (t * 2 + i * .3)); d.line(v, fill=mix((200, 50, 20), (255, 236, 130), q * (.4 + .6 * k))); e.line(v, fill=mix(K, (110, 50, 14), q * k))
        label(im, f"{LEFT[lv]}%", mix((255, 214, 120), (190, 90, 60), 1 - k))
    im.alpha_composite(p.small()); im = glow(im, g); frame(im, c, f, n in ("one_for_all", "evolved")); return im.convert("RGB")
def font(s): return ImageFont.truetype("C:/Windows/Fonts/verdanab.ttf", s)
def gif(fr, path, ms=90, cols=255):
    pal = Image.new("RGB", (fr[0].width, fr[0].height * 4)); [pal.paste(fr[i * len(fr) // 4], (0, i * fr[0].height)) for i in range(4)]; pal = pal.quantize(cols, method=0); q = [x.quantize(palette=pal, dither=0) for x in fr]; q[0].save(path, save_all=True, append_images=q[1:], duration=ms, loop=0)
if __name__ == "__main__":
    os.makedirs(OUT + "/icons", exist_ok=True); A = {n: [draw(n, f) for f in range(F)] for n, _ in N}
    for n, _ in N:
        st = Image.new("RGB", (32, 32 * F)); [st.paste(A[n][f], (0, 32 * f)) for f in range(F)]; st.save(f"{OUT}/icons/{n}_strip.png"); assert len({x.tobytes() for x in A[n]}) > 8, n + " does not move"
    fs = []
    for f in range(F):
        s = Image.new("RGB", (780, 840), (16, 19, 34)); d = ImageDraw.Draw(s)
        for i, (n, tx) in enumerate(N): x, y = 50 + i % 3 * 250, 24 + i // 3 * 272; s.paste(A[n][f].resize((192, 192), 0), (x, y)); s.paste(A[n][f], (x + 196, y + 160)); d.text((x + 96, y + 216), tx, font=font(19), fill=W, anchor="mm")
        fs.append(s)
    LIVE = [("gearshift", [(g, g.lower()) for g in GEARS]), ("fa_jin", [(f"{c}%", str(c)) for c in CHARGE])]; ls = [Image.new("RGB", (1010, 480), (16, 19, 34)) for _ in range(F)]
    for r, (n, sts) in enumerate(LIVE):
        for q, (tx, fn) in enumerate(sts):
            fr = [draw(n, f, q) for f in range(F)]; st = Image.new("RGB", (32, 32 * F)); [st.paste(a, (0, 32 * f)) for f, a in enumerate(fr)]; st.save(f"{OUT}/icons/{n}_{fn}_strip.png")
            for f in range(F): x, y = 25 + q * 195, 20 + r * 230; ls[f].paste(fr[f].resize((160, 160), 0), (x, y)); ImageDraw.Draw(ls[f]).text((x + 80, y + 184), tx, font=font(17), fill=W, anchor="mm")
    gif(ls, OUT + "/2_live_icons.gif"); ls[2].save(OUT + "/2_live_still.png")
    gif(fs, OUT + "/1_icons.gif"); chk = Image.new("RGB", (32 * 8 * 4, 32 * 4 * len(N)))
    for r, (n, _) in enumerate(N): [chk.paste(A[n][c * 2].resize((128, 128), 0), (c * 128, r * 128)) for c in range(8)]
    chk.save(sys.argv[2]); fs[3].save(OUT + "/1_icons_still.png")
    ls = [Image.new("RGB", (1000, 250), (16, 19, 34)) for _ in range(F)]      # Last Embers, the skill a former holder keeps
    for q, (tx, fn) in enumerate([("Loop", "")] + [(f"{c}% left", f"_{c}") for c in LEFT]):
        fr = [draw("last_embers", f, q - 1 if q else None) for f in range(F)]; st = Image.new("RGB", (32, 32 * F)); [st.paste(a, (0, 32 * f)) for f, a in enumerate(fr)]; st.save(f"{OUT}/icons/last_embers{fn}_strip.png"); assert len({a.tobytes() for a in fr}) > 7, "Last Embers does not move"
        for f in range(F): ls[f].paste(fr[f].resize((160, 160), 0), (20 + q * 195, 24)); ImageDraw.Draw(ls[f]).text((100 + q * 195, 212), tx, font=font(17), fill=W, anchor="mm")
    gif(ls, OUT + "/8_last_embers.gif")
