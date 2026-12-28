"""Tempest Dancer icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RIM, TEAL, AQUA, VIO, LILAC, GILT, CLAW, SKIN, HAIR = (62, 204, 192), (22, 138, 132), (110, 240, 226), (98, 50, 150), (164, 108, 220), (236, 182, 76), (222, 230, 238), (172, 112, 82), (62, 36, 98)
PALE, MIST = (255, 234, 164), (214, 250, 246)
STILL = {"fandance_turn_on_one_foot": 9, "fandance_nine_fan_waltz": 6, "fandance_behind_the_fan": 7, "fandance_borrowed_fan": 3, "fandance_peacocks_eyes": 5, "fandance_sash_draw": 9}


def scene(kind, f=0, inner=(30, 104, 118), outer=(16, 26, 58), mid=(16, 14)):   # deep blue-green air with long bent streaks of wind that wander
    s = Scene(kind, RIM, f); q = s.im.load()
    for y in range(32):
        for x in range(32):
            c = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 18); b = (y + 3.4 * sin(tau * (x / 32 - s.t))) % 8; q[x, y] = (mix(c, AQUA, .13) if b < 1 else c) + (255,)
    return s
def finish(s):                                           # a violet cloth corner with a gold hem
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in ((1, 1, LILAC), (2, 1, LILAC), (1, 2, LILAC), (3, 1, GILT), (2, 2, GILT), (1, 3, GILT), (4, 1, VIO), (1, 4, VIO), (3, 2, VIO), (2, 3, VIO))]
    return im
def at(x, y, a, k=1): return lambda v, u=0: (x + (sin(a) * v + cos(a) * u) * k, y + (cos(a) * v - sin(a) * u) * k)      # v along the angle (0 = down, pi/2 = right), u across
def bez(a, b, c, n=14): return [((1 - u) ** 2 * a[0] + 2 * u * (1 - u) * b[0] + u * u * c[0], (1 - u) ** 2 * a[1] + 2 * u * (1 - u) * b[1] + u * u * c[1]) for u in (i / n for i in range(n + 1))]
def fan(s, x, y, a, r, op=1.25, ribs=7, claws=1, handle=1, sq=1):   # a war fan: pivot (x, y), direction a, op = half its opening; silk in turquoise, gold ribs and band, steel claws with a bright edge; sq < 1 lays it flat
    P = lambda v, o: (x + sin(a + o) * v, y + cos(a + o) * v * sq); A = lambda i: -op + 2 * op * i / ribs; k = r / 12
    if handle: Q = lambda v: (x - sin(a) * v, y - cos(a) * v * sq); p = Pen(); p.limb([Q(0), Q(6 * k)], VIO, 2.2 * k + .6); p.line([Q(6 * k), Q(6.8 * k)], GILT, 2); s.put(p)
    if claws:
        p = Pen(); w = op / ribs * .62
        for i in range(ribs): o = (A(i) + A(i + 1)) / 2; t = .1 * (o > 0) - .1 * (o < 0); p.poly([P(r * .9, o - w), P(r * 1.2, o - w * .8 + t * .4), P(r * 1.42, o + t * 1.6), P(r * 1.16, o + w * .9 + t * .3), P(r * .9, o + w)], CLAW); p.poly([P(r * .9, o + w * .2), P(r * 1.2, o + w * .2 + t * .3), P(r * 1.42, o + t * 1.6), P(r * 1.16, o + w * .9 + t * .3), P(r * .9, o + w)], (128, 214, 220))
        s.put(p)
    p = Pen()
    for i in range(ribs): p.poly([(x, y)] + [P(r, A(i) + (A(i + 1) - A(i)) * j / 3) for j in range(4)], TEAL if i % 2 else (40, 176, 164))
    p.poly([P(r, A(ribs) * j / 8) for j in range(-8, 9)] + [P(r * .84, A(ribs) * j / 8) for j in range(8, -9, -1)], GILT); r > 7 and [p.line([(x, y), P(r * .9, A(i))], GILT, .7 + .2 * k) for i in range(ribs + 1)]
    [p.line([(x, y), P(r * .98, o)], VIO, 1.6 * k) for o in (-op, op)]; s.put(p); p = Pen(); p.oval(x, y, 1.7 * k + .3, GILT); p.oval(x, y, .9 * k + .1, AQUA); s.put(p, r > 7)
def ribbon(p, pts, c, w, hem=GILT):                      # a band of silk along points: dark back where it runs to the left, gold hem below
    for i in range(len(pts) - 1): (x0, y0), (x1, y1) = pts[i], pts[i + 1]; p.poly([(x0, y0 - w / 2), (x1, y1 - w / 2), (x1, y1 + w / 2), (x0, y0 + w / 2)], c if x1 >= x0 else dim(c, .4)); p.poly([(x0, y0 + w / 2 - w * .24), (x1, y1 + w / 2 - w * .24), (x1, y1 + w / 2), (x0, y0 + w / 2)], hem if x1 >= x0 else dim(hem, .4))
FACE = ["....hHHHHHHh....", "..hHHHGGGGHHHh..", ".hHHHGGAAGGHHHh.", ".HHhHHHGGHHHhHH.", "hHhHHhHSSHHhHHHh", "HHHHhSSSSSShHHHH", "HHhSSSSSSSSSSHHH", "HHSKKKSSSSKKKSHH", "HHSWEsSSSSWEsSHH", "HHSWESSssSWESSHH", "GHSSSSSssSSSSSHG", "GH.SSSSSSSSSS.HG", "Ah.sSSmMMmSSs.hA", ".h..sSSSSSSs..h.", ".h...GssssG...h.", ".VVGGGGAAGGGGVV.", "VVLVVGGAAGGVVLVV", "VLVVVVGGGGVVVVLV"]
FC = {"H": HAIR, "h": (112, 72, 160), "G": GILT, "A": AQUA, "S": SKIN, "s": (126, 74, 62), "K": (44, 24, 60), "W": W, "E": (20, 178, 172), "m": (120, 46, 60), "M": (150, 56, 74), "V": VIO, "L": LILAC}


# ---------------------------------------------------------------- Extra: still
def opening_bow(f):                                      # one iron fan snaps open and a sheet of wind goes out of it, pleated like the fan itself, wider and wider, with ragged silk ends
    s = scene("Extra", mid=(8, 24)); x, y, a = 6.6, 25.4, pi * .75; p = Pen(); n = 9; op = .98
    for i in range(n):
        o0, o1 = -op + 2 * op * i / n, -op + 2 * op * (i + 1) / n; m = (o0 + o1) / 2; R = 27 + 2.6 * sin(i * 2.4); P = lambda v, o: (x + sin(a + o) * v, y + cos(a + o) * v); c = (LILAC, MIST, AQUA)[i % 3]
        p.poly([P(13, o0), P(R - 2, o0), P(R + 2.4, m), P(R - 3, o1), P(13, o1)], c); p.poly([P(13, m), P(R + 2.4, m), P(R - 3, o1), P(13, o1)], dim(c, .28))
    s.put(p); fan(s, x, y, a, 11, 1.14, 6); return finish(s)
def hem_in_the_wind(f):                                  # the violet skirt with a gold hem opens like a bell in a turn, turquoise trousers and pointed gold slippers off the ground, a curl of wind under them
    s = scene("Extra", mid=(16, 24)); p = Pen(); [p.line(q, c, w) for c, w in ((TEAL, 2.4), (MIST, 1.1)) for q in (bez((3, 24), (14, 31), (28, 25.6)), bez((28, 25.6), (30, 20), (25, 20.4)))]; s.put(p)
    px(s.im, ["........GGGGGGGG........", "........GGGAAGGG........", ".......vVLVLLVLVv.......", "......vVVLVLLVLVVv......", "....vVVVLLVLLVLLVVVv....", "..vVVVVLLVVLLVVLLVVVVv..", ".vVVVVLLVVVLLVVVLLVVVVv.", "vVVVVLLVVVVLLVVVVLLVVVVv", "VVVVLLVVVVLLLLVVVVLLVVVV", "GGVVLVVVGGLLLLGGVVVLVVGG", "PGGGVVGGGGGLLGGGGGVVGGGP", ".PPGGGGPddPGGPddPGGGGPP.", "...PPPddTTTPPTTTdddPP...", ".......TtTT..TTtT.......", ".......TtTT..TTtTT......", ".......TtT....TTtTT.....", ".......TtT.....TTtTT....", ".......GGG......GGGGP...", "......PPPG.......PPPPPP.", ".....PPP................", ".....PP.................", "....P..................."], 4, 4, {"G": GILT, "P": PALE, "A": AQUA, "V": VIO, "v": (74, 36, 118), "L": LILAC, "d": (44, 22, 78), "T": TEAL, "t": (70, 214, 200)}); return finish(s)
CRANE = ["mmmmmmmmmmmmmmmmmmyyyymm", "mmmmmmmmmmmmmmmmmyyyyyym", "mmmmmmmmmmmmmmmmmyyyyyym", "nnnnnnnWWnnnKKnnnyyyyyyn", "nnnnnnnWWWnnWKKnnnyyyynn", "nnnnnnnnWWWnWWWKnnnnnnnn", "nnnnnnnnWWWWnWWWnnnnnnnn", "nnnnnnnnnWWWWWWWnnnnnnnn", "orrooooooWWWWWWWoooooooo", "bWWWWoooWWWWWWWWWooooooo", "oooWWWWWWWWWWWWWWWWKKKKo", "oooooooWWWWWWWWWWKKKooob", "ooooooooooWWWWoobbbbbbbo", "oooooooooooooooooooooooo", "aaaaaaaaaaaaaaaaaCCCCaaa", "aCCCaaaaaaaaaaaaCCCCCCaa", "CCCCCaaaaCCCaaaCCCCCCCCC", "CCCCCCaaCCCCCaCCCCCCCCCC", "CCCCCCCCCCCCCCCCCCCCCCCC"]
CC = {"m": (72, 48, 146), "n": (66, 84, 172), "o": (60, 128, 188), "a": (70, 176, 194), "y": PALE, "W": W, "r": (226, 62, 66), "K": (36, 30, 66), "b": (240, 160, 70), "C": (206, 246, 242)}


# ---------------------------------------------------------------- Unique row: 16 frames
def nine_winds(f):                                       # a wide grin of the eyes over the shoulder; the long rope of hair whips round the head and back, two rings of wind glide along it; one blink
    s = scene("Unique", f, mid=(14, 12)); k = sin(tau * s.t); c = cos(tau * s.t); shut = f in (9, 10); q = bez((12, 8), (24 + 2 * k, -4 + 2 * c), (26 + 1.4 * k, 14)) + bez((26 + 1.4 * k, 14), (28 - 2 * k, 22 + c), (22 + 3.4 * k, 28 - 1.4 * c))[1:]; n = len(q) - 1; p = Pen()
    [p.oval(X, Y, 3.6 * (1 - .55 * (i / n) ** 2), HAIR) for i, (X, Y) in enumerate(q)]; [p.oval(X - .8, Y - .8, 1.5 * (1 - .5 * i / n), (112, 72, 160)) for i, (X, Y) in enumerate(q) if i % 5 < 3]; s.put(p)
    for o in (.36, .72): i = int((o + .1 * sin(tau * s.t + o * 4)) * n); X, Y = q[i]; dx, dy = q[i + 1][0] - q[i - 1][0], q[i + 1][1] - q[i - 1][1]; L = hypot(dx, dy); nx, ny = -dy / L * 4.2, dx / L * 4.2; p = Pen(); p.line([(X - nx, Y - ny), (X + nx, Y + ny)], AQUA, 2); p.line([(X - nx * .6, Y - ny * .6), (X + nx * .6, Y + ny * .6)], W, .9); s.put(p); s.e.ellipse((X - 3, Y - 3, X + 3, Y + 3), fill=(10, 50, 50))
    s.bake(); px(s.im, [v.replace("WE", "SS") if shut and i == 8 else v.replace("WE", "KK") if shut and i == 9 else v for i, v in enumerate(FACE)], 5, 9 + (k > .5), FC); return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def borrowed_fan(f):                                     # the fan flies out flat and spinning in a round edge of wind, smaller in the distance (8), and comes back another way
    s = scene("Unique", f, mid=(20, 10)); path = lambda u: (13.8 + 6.4 * (.5 - .5 * cos(tau * u)) + 2 * sin(tau * u), 19 - 7.4 * (.5 - .5 * cos(tau * u)) + 2.6 * sin(tau * u), 13.4 - 4.6 * (.5 - .5 * cos(tau * u))); u = s.t; x, y, R = path(u); q = .74
    for i in range(4, 0, -1): X, Y, Q = path(u - i * .045); s.e.arc((X - Q, Y - Q * q, X + Q, Y + Q * q), 0, 359, fill=(4, 34 - 6 * i, 36 - 6 * i))
    s.bake(); a = u * tau * 2; r = R * .78; p = Pen(); p.oval(x, y, R * .96, (24, 92, 116), R * .96 * q); s.put(p); fan(s, x - sin(a) * r * .42, y - cos(a) * r * .42 * q, a, r, 1.35, 6, 1, 1, q); p = Pen(); ring(p, x, y, R, R * q, AQUA, 1.5); s.put(p, False); b = -u * tau * 2; p = Pen()
    for v in (0, tau / 3, 2 * tau / 3): p.line([(x + R * cos(b + v + o), y + R * q * sin(b + v + o)) for o in (0, .2, .4)], W, 1.8)
    s.put(p, False); return finish(s)
def peacocks_eyes(f):                                    # a peacock's tail of wind trembles open (0-4); the eyes of its feathers look at us, come loose one after another and fly (6-11), new ones open
    s = scene("Unique", f, (44, 74, 120), (18, 20, 54), (16, 20)); g = (.8, .9, .97, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, .97, .9, .8)[f]; tr = .025 * (-1) ** f if 3 <= f <= 6 else 0; n = 9; x0, y0 = 16, 25; E = []; p = Pen()
    for i in range(n): o = (-1.42 + 2.84 * i / (n - 1)) * g + tr; R = 19 - 1.2 * abs(i - 4) * .5; P = at(x0, y0, pi - o); p.poly([P(4, -1), P(R * .7, -3.2), P(R, -2.6), P(R + 2.8), P(R, 2.6), P(R * .7, 3.2), P(4, 1)], TEAL if i % 2 else (38, 168, 150)); E.append(P(R - 1.4))
    s.put(p); p = Pen(); [p.line([at(x0, y0, pi - (-1.42 + 2.84 * i / (n - 1)) * g)(v) for v in (5, 14)], GILT, .8) for i in range(n)]; s.put(p, False)
    def eye(X, Y, k=1): p = Pen(); p.oval(X, Y, 2.9 * k, GILT); p.oval(X, Y + .2, 2.1 * k, AQUA); p.oval(X, Y + .4, 1.2 * k, (54, 20, 110)); s.put(p, k > 1)
    go = {1: 6, 7: 7, 3: 8, 5: 9}
    for i, (X, Y) in enumerate(E):
        t0 = go.get(i, 99); u = f - t0
        if u < 0: eye(X, Y)
        elif u > 4: eye(X, Y, min(1, .3 + .25 * (u - 4)))
    p = Pen(); p.oval(16, 25.6, 4.6, (28, 70, 170), 4.8); p.poly([(14, 24), (13.6, 15), (16, 12.6), (18.4, 15), (18, 24)], (36, 92, 200)); p.oval(16, 14.4, 2.8, (52, 120, 226)); s.put(p); d = ImageDraw.Draw(s.im); [d.point((x, 14), fill=W) for x in (14, 17)]; d.rectangle((15, 15, 16, 17), fill=GILT); [d.point(v, fill=AQUA) for v in ((13, 10), (16, 9), (18, 10))]; [d.point(v, fill=GILT) for v in ((14, 11), (16, 10), (17, 11))]
    for i, t0 in go.items():
        u = f - t0
        if 0 <= u <= 4: X, Y = E[i]; w = u / 4; eye(X + (X - 16) * .5 * w, Y + (Y - 14) * .3 * w + 3 * w * w * 4, 1.25 + .35 * w)
    return finish(s)
def sash_draw(f):                                        # two long sashes, violet and turquoise, snap in from the sides (0-3), cross behind a foe and tie one knot (4-6), pull tight (7-10); the knot slips open
    s = scene("Unique", f, mid=(16, 16)); u = ease(span(f, -.6, 3.4)) if f < 12 else 1 - ease(span(f, 11, 15.4)); kn = 4 <= f <= 12; sq = 7 <= f <= 10; big = foe(16, 28.4, (190, 86, 78), arms=((.4, .4) if kn else (2.2, 2.4)), hurt=.6 if f == 7 else 0).resize((40, 40), 0); L = Image.new("RGBA", (32, 32)); L.paste(big, (-4, -8 + (f in (7, 8)) - (f in (10,)))); s.paste(L); w = .7 * sin(tau * s.t * 3)
    for v, c, y in ((-1, LILAC, 17.6), (1, (44, 190, 178), 21)):
        X0, X1 = 16 + v * 14, 16 + v * 14 - v * 26 * u; n = 12; q = [(X0 + (X1 - X0) * i / n, y + (0 if sq else 1.6) * sin(i * .8 + w * 2) * (1 - .4 * u) + (1 if v < 0 else -1) * 2.4 * (i / n - .5)) for i in range(n + 1)]; q = q if v < 0 else q[::-1]; p = Pen(); ribbon(p, q, c, 4.6 if not sq else 3.8); s.put(p)
    if kn:
        k = (0, 0, 0, 0, .5, .85, 1.1, 1, 1, 1, 1, .8, .5)[f]; p = Pen()
        for v, c in ((-1, LILAC), (1, (44, 190, 178))): p.poly([(16, 19.4), (16 + v * 5 * k, 14.6 - w * .4), (16 + v * 9 * k, 15.6), (16 + v * 9.4 * k, 20), (16 + v * 5 * k, 21.4)], c); p.poly([(16 + v * 2.6 * k, 18.8), (16 + v * 6 * k, 16.6), (16 + v * 7.6 * k, 18.4), (16 + v * 5 * k, 19.8)], dim(c, .55)); p.poly([(16, 20), (16 + v * 2.4, 20.4), (16 + v * (5.4 + w * .4) * k, 27.6), (16 + v * 2 * k, 26.6)], dim(c, .2))
        s.put(p); p = Pen(); p.ball(16, 19.6, 2.5, GILT); s.put(p)
    return finish(s)
def behind_the_fan(f):                                   # a folding screen of wind with a gold frame unfolds (0-5): a white crane flies past the moon over clouds; a gust runs along its four panels (7-10), it is snapped shut
    g = (.18, .36, .56, .76, .92, 1, 1, 1, 1, 1, 1, 1, .88, .64, .4, .2)[f]; s = scene("Unique", f, mid=(16, 8)); n = 4; w = max(1, round(6 * g)); z = 1 if g > .7 else 2; X0 = 16 - (w * n) // 2; L = Image.new("RGBA", (32, 32)); q = L.load()
    for i in range(n):
        for x in range(w):
            a = X0 + i * w + x; u = (x / max(1, w - 1)); e = round(z * 1.4 * (u if i % 2 == 0 else 1 - u)) + (1 if f in (7 + i, 8 + i) and f < 12 else 0); sx = min(23, int((i + (x + .5) / w) * 6))
            for y in range(23):
                Y = 4 + e + y; c = GILT if y in (0, 1, 21, 22) else CC[CRANE[y - 2][sx]]
                if x == w - 1 and i < n - 1 or a in (X0, X0 + w * n - 1): c = GILT if y > 1 else PALE
                if i % 2: c = dim(c, .06)
                if f - 7 == i or (f - 8 == i): c = mix(c, W, .45 if f - 7 == i else .16)
                if 3 <= a <= 28 and Y < 28: q[a, Y] = c + (255,)
    a = L.getchannel("A"); o = Image.new("RGBA", (32, 32), (16, 14, 30, 255)); [s.im.paste(o, (dx, dy), a) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))]; s.im.paste(L, (0, 0), a); return finish(s)
DAN = {"f": ["...hHHh....", "..hGGGGh...", "..HHAAHH...", "..HESSEH...", "..HSSSSH...", "S..SmmS..S.", ".SGVGGVGS..", "..GVAAVG...", "...VGGV....", "..GGGGGG...", "..VLVLVL...", ".LVLVLVLV..", ".GGGGGGGG..", "...TTT.....", "...TT......", "...GG......", "....G......"],
       "b": ["...hHHh....", "..hHHHHh...", "..HHhHHH...", "..HHhhHH...", "..HHHhHH...", "S..HHHH..S.", ".SGVhHVGS..", "..GVHhVG...", "...VhHV....", "..GGGGGG...", "..LVLVLV...", ".VLVLVLVL..", ".GGGGGGGG..", "...TTT.....", "...TT......", "...GG......", "....G......"],
       "s": ["....hHHh...", "...hHHGGh..", "...HHHHHG..", "...HHHSEH..", "...hHSSSS..", "....HSSm...", ".SS.GVVGSSS", "..SGVVVG...", "....VVV....", "...GGGGG...", "...VLVLV...", "..LVLVLVL..", "..GGGGGGG..", "....TT.....", "....TT.....", "....GG.....", "....G......"]}
def turn_on_one_foot(f):                                 # one long turn on the tip of one foot: front, side, back, side; behind the dancer one wide band of silk with a gold hem draws a great spiral
    s = scene("Unique", f, (44, 118, 132), mid=(16, 12)); a = tau * s.t; p = Pen(); p.oval(16, 27.2, 7, (18, 40, 66), 1.3); s.put(p, False); j = (f % 8) // 2; rows = DAN[("f", "s", "b", "s")[j]]; rows = [v[::-1] for v in rows] if j == 3 else rows; p = Pen(); q = []
    for i in range(61): u = i / 60; b = a - u * tau * 1.3; R = 12.4 - 6.4 * u; w = 5 * (1 - u) ** .6 * min(1, .25 + u * 6) + .4; q.append((16 + sin(b) * R, 15 - cos(b) * R * .96, 16 + sin(b) * (R - w), 15 - cos(b) * (R - w) * .96, 16 + sin(b) * (R - w * .28), 15 - cos(b) * (R - w * .28) * .96, cos(b * 2 - .6)))
    for A, B in zip(q, q[1:]): p.poly([A[:2], B[:2], B[2:4], A[2:4]], LILAC if A[6] > 0 else (122, 72, 178)); p.poly([A[:2], B[:2], B[4:6], A[4:6]], GILT if A[6] > 0 else dim(GILT, .22))
    s.put(p); L = Image.new("RGBA", (32, 32)); px(L, rows, 10.5, 6, {**FC, "T": (44, 190, 178)}); D = L.crop((9, 4, 24, 26)).resize((18, 24), 0); s.im.paste(D, (7, 4), D); return finish(s)
def nine_fan_waltz(f):                                   # nine fans, two of iron and seven of wind, dance in a ring, wider and closer (0-10), close with one clap (11-12), and a gust goes out to all sides
    s = scene("Unique", f, (44, 90, 128), (18, 18, 52), (16, 16)); R = (8.4, 8.8, 9.2, 9.4, 9.2, 8.8, 9, 9.4, 9.4, 8.4, 5.6, 2, 0, 0, 3, 6.4)[f]; op = (.7, .8, .9, .95, .95, .95, .95, .95, .95, .8, .5, .2, 0, 0, .3, .5)[f]; a0 = tau * s.t * 1 + (f > 11) * 0
    if f in (11, 12, 13): r = (6, 13, 12.6)[f - 11]; p = Pen(); f < 13 and burst(p, 16, 16, r, AQUA, 9, .2); f > 11 and (ring(p, 16, 16, r - 1, r - 1, MIST, 1.6), f == 13 and ring(p, 16, 16, 7, 7, AQUA, 1.2)); s.put(p)
    if R:
        for i in range(9):
            a = a0 + i * tau / 9; iron = i in (0, 4); x, y = 16 + sin(a) * R * .42, 16 + cos(a) * R * .42; r = R * .92 + 1; P = lambda v, o: (x + sin(a + o) * v, y + cos(a + o) * v); c = (GILT if iron else (LILAC if i % 2 else (72, 220, 206))); w = op * .42; p = Pen(); p.poly([(x, y)] + [P(r, -w + w * j / 2) for j in range(5)], c); p.poly([P(r * .7, -w), P(r * .7, w)] + [P(r * .86, w - w * j / 2) for j in range(5)], CLAW if iron else mix(c, W, .6)); p.poly([(x, y), P(r * .7, w * .2), P(r * .7, w)], dim(c, .3)); p.line([(x, y), P(r * .8, 0)], (50, 26, 86), .8); s.put(p)
        p = Pen(); p.oval(16, 16, 2.4, GILT); p.oval(16, 16, 1.3, AQUA); s.put(p)
    return finish(s)


ICONS = [("fandance_opening_bow", "Opening Bow", "Extra", "Attack. The iron fan snaps open and a pleated sheet of wind goes out of it.", opening_bow),
         ("fandance_hem_in_the_wind", "Hem in the Wind", "Extra", "Passive. The skirt opens like a bell, both slippers off the ground: higher jumps.", hem_in_the_wind),
         ("fandance_dance_of_nine_winds", "Dance of Nine Winds", "Unique", "The rope of hair whips round them with its rings of wind. Wakes five passives and holds six attacks.", nine_winds),
         ("fandance_borrowed_fan", "Borrowed Fan", "Unique", "Attack. The fan flies out flat and spinning, and comes back another way.", borrowed_fan),
         ("fandance_peacocks_eyes", "Peacock's Eyes", "Unique", "Attack. A peacock's tail of wind; its eyes come loose and fly.", peacocks_eyes),
         ("fandance_sash_draw", "Sash Draw", "Unique", "Attack. Two sashes tie a foe in one big knot and pull.", sash_draw),
         ("fandance_behind_the_fan", "Behind the Fan", "Unique", "Attack. A folding screen of wind with a painted crane unfolds.", behind_the_fan),
         ("fandance_turn_on_one_foot", "Turn on One Foot", "Unique", "Attack. One long turn on the tip of a foot, a band of silk round the body.", turn_on_one_foot),
         ("fandance_nine_fan_waltz", "Nine-Fan Waltz", "Unique", "Attack, the big one. Nine fans dance in a ring and close with one clap.", nine_fan_waltz)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Tempest Dancer icons (scripted pixel art, preview only)", steps=(1, 5, 8, 12))
