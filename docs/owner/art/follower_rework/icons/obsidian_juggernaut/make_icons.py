"""Obsidian Juggernaut icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "abyss_harpooner"))
from sssr_tools import *
RIM, GILT, PALE = (156, 134, 178), (218, 156, 54), (255, 230, 148)
G0, G1, G2, G3, G4 = (20, 14, 26), (46, 36, 58), (78, 66, 94), (126, 112, 146), (190, 176, 206)      # black glass, from the deep to the sharp bright edge
L0, L1, L2, L3, L4 = (110, 24, 22), (200, 56, 22), (255, 132, 30), (255, 206, 84), (255, 246, 190)     # lava, from dark red to pale yellow
STILL = {"juggernaut_kilnfist": 8, "juggernaut_aim_at_me": 7, "juggernaut_broken_shackles": 7, "juggernaut_blown_glass": 8, "juggernaut_thin_crust": 6, "juggernaut_lava_bomb": 8, "juggernaut_the_mountain_under_the_skin": 8,
         "juggernaut_glass_mountain_fist": 8, "juggernaut_curtain_of_fire_fountains": 8, "juggernaut_seven_black_pillars": 8}
def done(s): return finish(s, L2)
def hot(kind, f=0, hi=(246, 150, 84), lo=(96, 30, 48), mid=(16, 20), R=22): return sky(kind, RIM, f, hi, lo, mid, R)
def smoke(kind, f=0, hi=(196, 176, 208), lo=(82, 66, 104), mid=(16, 10), R=22): return sky(kind, RIM, f, hi, lo, mid, R)
def heat(u, *cs): u = max(0, min(1, u)) * (len(cs) - 1); i = min(len(cs) - 2, int(u)); return mix(cs[i], cs[i + 1], u - i)
def spike(p, x, y, tx, ty, w, red=.35):                  # a crystal of black glass that glows dark red where it grows out
    dx, dy = tx - x, ty - y; L = hypot(dx, dy); nx, ny = -dy / L * w / 2, dx / L * w / 2
    if nx > 0: nx, ny = -nx, -ny
    mx, my = x + dx * .8, y + dy * .8; p.poly([(x + nx, y + ny), (mx + nx, my + ny), (tx, ty), (mx - nx, my - ny), (x - nx, y - ny)], G1); p.poly([(x + nx, y + ny), (mx + nx, my + ny), (tx, ty), (x, y)], G3); p.poly([(mx + nx, my + ny), (tx, ty), (mx, my)], G4)
    if red: p.poly([(x + nx, y + ny), (x + nx + dx * red, y + ny + dy * red), (x - nx + dx * red * .7, y - ny + dy * red * .7), (x - nx, y - ny)], L0); p.poly([(x + nx, y + ny), (x + nx + dx * red * .6, y + ny + dy * red * .6), (x, y)], L1)
MINI = ["...m..m...", ".lmdmmdml.", "ldmllllmdl", "mkOkkkkOkm", "dkYOOOOYkd", "ddkkYYkkdd", "lddkkkkddl", "mGGkOOkGGm", "dmdkYYkdmd", ".ddkOOkdd."]
MC = {"m": G2, "l": G3, "d": G1, "k": G0, "O": L2, "Y": L3, "G": GILT}


# ---------------------------------------------------------------- Extra: still
def kiln_haze(f):                                        # a foe's good sword in the haze of the kiln: it goes soft, hangs down and drips
    s = hot("Extra", hi=(255, 182, 100), lo=(126, 34, 44), mid=(20, 28), R=27); q = s.im.load()
    for x in range(4, 28):
        for y in range(4, 28):
            if sin(x * 1.05 + 1.3 * sin(y * .55)) > .8: q[x, y] = mix(q[x, y][:3], (255, 226, 160), .34) + (255,)
    c = [(8.6, 21.4), (11, 18.6), (13.4, 15.8)] + bez((13.4, 15.8), (23.4, 3.4), (24.6, 18.4), 14)[1:]; n = len(c) - 1; H = lambda u, *cs: heat(max(0, u * 1.35 - .25), *cs); p = Pen()
    for w, o, cs in ((5.4, 0, ((132, 142, 172), (150, 150, 176), L1, L2)), (2.6, -.9, ((236, 242, 252), W, L3, L4))): [p.line([(c[i][0] + o, c[i][1] + o * .6), (c[i + 1][0] + o, c[i + 1][1] + o * .6)], H(i / n, *cs), w * (1 if i < n - 6 else .46 + .09 * (n - i))) for i in range(n)]
    s.put(p); p = Pen(); p.oval(24.8, 22.6, 1.4, L3, 1.9); s.put(p); p = Pen(); p.limb([(8, 22), (4.4, 26)], (120, 74, 52), 2.8); p.ball(4.8, 26, 1.9, GILT); s.put(p); p = Pen(); p.limb([(5, 18), (12.4, 25.2)], GILT, 2.8); s.put(p); dots(s, [(5, 17), (6, 18)], PALE)
    p = Pen(); p.poly([(13, 30), (14, 27.6), (18, 26.6), (30, 26.8), (30, 30)], L1); p.poly([(16, 30), (18, 27.8), (30, 28), (30, 30)], L3); s.put(p, False); return done(s)
def still_warm(f):                                       # a lump of black glass, broken open: inside it is still liquid, layer by layer to the pale heart
    s = smoke("Extra", hi=(206, 190, 214), lo=(76, 62, 100), mid=(16, 15), R=18); p = Pen(); p.poly([(5, 13), (9, 6), (16, 3.6), (23, 5.6), (27.4, 12), (27, 20), (22, 26.4), (14, 27.6), (7, 24.4), (4, 18.6)], G1); p.poly([(5, 13), (9, 6), (16, 3.6), (17, 8), (10, 13)], G4); p.poly([(5, 13), (10, 13), (9, 20), (7, 24.4), (4, 18.6)], G3); p.poly([(16, 3.6), (23, 5.6), (27.4, 12), (22, 12), (17, 8)], G2); p.poly([(27.4, 12), (27, 20), (22, 26.4), (21, 21), (22, 12)], G0); s.put(p)
    p = Pen(); H = lambda k: [(16 + (x - 16) * k, 16.4 + (y - 16.4) * k) for x, y in ((16.6, 6.6), (19, 10.4), (22.4, 11), (21.4, 15), (23.6, 18.4), (19.4, 21.4), (17.4, 25.4), (13.6, 22.6), (9.4, 21.6), (10.6, 17.4), (8.4, 13), (13, 11.6))]
    [p.poly(H(k), c) for k, c in ((1, L0), (.88, L1), (.7, L2), (.5, L3))]; s.put(p); p = Pen(); p.poly([(16, 11.6), (19.4, 16.4), (16, 21.4), (12.6, 16.4)], L4); p.poly([(16, 11.6), (16, 16.4), (12.6, 16.4)], W); p.poly([(16, 21.4), (19.4, 16.4), (16, 16.4)], L3); s.put(p, False); glow(s, 16, 16, 5, (50, 26, 6)); dots(s, [(9, 8), (10, 7), (6, 14), (24, 7)], W); return done(s)


# ---------------------------------------------------------------- Unique row
def remembers(f):                                        # the heavy face between raised shoulders; the glass goes from black to glowing and back, slow as breath; the V of fire burns on
    g = .5 - .5 * cos(tau * f / F); s = smoke("Unique", f, mix((150, 130, 168), (255, 168, 90), g * .7), mix((58, 46, 80), (110, 34, 46), g * .7), (16, 8), 22); H = lambda c, k=.55: mix(c, L1, g * k); y = -.8 * g; p = Pen(); [spike(p, x, 13 + y, tx, ty + y, w, .35 + .3 * g) for x, tx, ty, w in ((9, 4.6, 3, 4.4), (23, 27.4, 3, 4.4), (13, 11.6, 1.4, 4), (19.4, 21, 1.4, 4))]; s.put(p)
    p = Pen()
    for v in (-1, 1): X = lambda x: 16 + v * x; p.poly([(X(6), 17 + y), (X(9), 13.6 + y), (X(13), 15 + y), (X(14), 21 + y), (X(13.4), 29), (X(3), 29)], H(G1)); p.poly([(X(6), 17 + y), (X(9), 13.6 + y), (X(13), 15 + y), (X(11), 18.6 + y)], H(G4 if v < 0 else G3)); p.poly([(X(13), 15 + y), (X(14), 21 + y), (X(13.4), 29), (X(11), 18.6 + y)], H(G2 if v < 0 else G0)); p.line([(X(11), 19 + y), (X(9.6), 23 + y), (X(11.4), 28)], heat(g, L1, L3), 1.3)
    s.put(p); p = Pen(); p.poly([(8, 10.4 + y), (12, 7.4 + y), (20, 7.4 + y), (24, 10.4 + y), (24, 18 + y), (20.6, 24 + y), (11.4, 24 + y), (8, 18 + y)], H(G0, .3)); p.poly([(8, 10.4 + y), (12, 7.4 + y), (16, 9 + y), (16, 15.6 + y), (8, 13 + y)], H(G4)); p.poly([(24, 10.4 + y), (20, 7.4 + y), (16, 9 + y), (16, 15.6 + y), (24, 13 + y)], H(G2)); p.poly([(12, 7.4 + y), (20, 7.4 + y), (16, 9.4 + y)], H(W, .4)); p.poly([(11.4, 24 + y), (12.6, 20.6 + y), (19.4, 20.6 + y), (20.6, 24 + y)], H(G2)); p.poly([(8, 17 + y), (10.4, 18.6 + y), (12, 23.6 + y), (11.4, 24 + y), (8, 18 + y)], H(G3)); s.put(p)
    p = Pen(); [p.poly([(16 + v * 7.6, 13.2 + y), (16, 16.6 + y), (16, 19.4 + y), (16 + v * 7.2, 16.4 + y)], L2) for v in (-1, 1)]; [p.poly([(16 + v * 6.8, 14.2 + y), (16 + v * 2, 16.4 + y), (16 + v * 2, 17.8 + y), (16 + v * 6.6, 15.8 + y)], heat(.4 + .6 * g, L3, L4)) for v in (-1, 1)]; s.put(p); p = Pen(); p.poly([(16, 23), (19.4, 26), (16, 30), (12.6, 26)], L2); p.poly([(16, 24.2), (18, 26), (16, 29), (14, 26)], heat(g, L3, W)); s.put(p); glow(s, 16, 26, 3 + 2 * g, (50, 22, 4)); return done(s)


# ---------------------------------------------------------------- the seven attacks of the wheel
def kilnfist(f):                                         # the giant fist at the chest goes from black to pale yellow (0-4), punches at us (5-7), molten glass splashes, freezes to a black fan (9-11), falls to splinters
    h = (0, .2, .45, .7, .9, 1, 1, .85, .6, .35, .15, .05, 0, 0, 0, 0)[f]; k = (.72, .72, .7, .68, .66, .76, .88, .9, .88, .84, .8, .78, .76, .74, .73, .72)[f]; y = (0, .4, .8, 1.2, 1.4, .6, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)[f]; s = sky("Unique", RIM, f, mix((172, 152, 190), (255, 170, 90), h), mix((70, 56, 92), (120, 34, 44), h), (16, 16), 20); fr = f in (6, 7, 8, 9, 10, 11, 12); r = random.Random(5)
    if fr:
        z = (.7, 1, 1.05, 1.05, 1.05, 1.05, 1.02)[f - 6]; cold = (0, 0, .2, .6, 1, 1, 1)[f - 6]; p = Pen()
        for i in range(11): a = i * tau / 11 + .2; L = (13 + 3 * (i % 3)) * z; P = at(16, 16, a); p.poly([P(6, -2.4), P(L, -.9 - .5 * (1 - cold)), P(L + 1.6 * (1 - cold), .3), P(L, .9), P(6, 2.4)], mix(L2 if i % 2 else L3, G1 if i % 2 else G3, cold)); cold < .5 and p.oval(*P(L), 1.5, L3)
        s.put(p)
    if f > 12: p = Pen(); [p.poly([(x, Y), (x + 2.6, Y - 1.6), (x + 1.8, Y + 1.8)], G3 if i % 2 else G1) for i in range(8) for x, Y in [(4 + i * 3, 10 + (i * 7) % 9 + (f - 12) * 5)] if Y < 29]; s.put(p)
    C = lambda *c: heat(h, c[0], c[1], c[2]); X = lambda x: 16 + (x - 16) * k; Y = lambda v: 16.4 + y + (v - 16.4) * k; p = Pen(); p.poly([(X(6), Y(9)), (X(9), Y(5)), (X(23), Y(5)), (X(26), Y(9)), (X(26), Y(23)), (X(23), Y(27)), (X(9), Y(27)), (X(6), Y(23))], GILT); p.poly([(X(9), Y(5)), (X(23), Y(5)), (X(22), Y(7)), (X(8), Y(7))], PALE); s.put(p)
    for i in range(4): p = Pen(); x0 = 6.4 + i * 4.8; b = .8 * (i in (1, 2)); p.rect(X(x0), Y(8.4 - b), X(x0 + 4.6), Y(20.4), C(G1, L1, L2), 1 * k); p.rect(X(x0 + .4), Y(8.4 - b), X(x0 + 3.8), Y(14), C(G3, L2, L4), .9 * k); p.rect(X(x0 + .4), Y(8.4 - b), X(x0 + 2.4), Y(10.8), C(G4, L3, W), .6 * k); p.rect(X(x0 + .2), Y(15.4), X(x0 + 4.4), Y(16.6), C(L1, L3, W)); s.put(p)
    p = Pen(); p.poly([(X(8), Y(19.4)), (X(19), Y(18.4)), (X(21.6), Y(20.6)), (X(20), Y(24.6)), (X(9), Y(25)), (X(6.6), Y(22.4))], C(G2, L2, L3)); p.poly([(X(8), Y(19.4)), (X(19), Y(18.4)), (X(20), Y(20.4)), (X(8), Y(21.2))], C(G4, L3, W)); s.put(p); h > .5 and glow(s, 16, 15, 8 * k, (30, 14, 2)); return done(s)
def aim_at_me(f):                                        # the chest slabs open like two furnace doors (1-4), a flood of light and heat falls out at us, sparks drift; the doors slam (13)
    o = (0, .1, .35, .75, 1, 1, 1, 1, 1, 1, 1, 1, .95, .3, 0, 0)[f]; s = sky("Unique", RIM, f, G2, G0, (16, 4), 24); d = ImageDraw.Draw(s.im); b = .5 + .5 * sin(tau * s.t * 3); p = Pen(); p.poly([(5, 4), (27, 4), (26, 24), (6, 24)], L1); p.poly([(6, 5), (26, 5), (25, 24), (7, 24)], L2); p.poly([(9, 7), (23, 7), (22, 22), (10, 22)], L3); s.put(p, False)
    q = s.im.load(); [q.__setitem__((x, y), mix(q[x, y][:3], L4, .7) + (255,)) for x in range(5, 27) for y in range(4, 24) if sin(9 * np.arctan2(y - 14, x - 15.6) + tau * s.t) > .5 and hypot(x - 15.6, y - 14) > 5]; p = Pen(); r = 5.4 + .8 * b; p.poly([(16, 14 - r * 1.2), (16 + r, 14), (16, 14 + r * 1.2), (16 - r, 14)], L4); p.poly([(16, 14 - r * 1.2), (16, 14), (16 - r, 14)], W); s.put(p)
    p = Pen(); p.poly([(2, 23), (30, 23), (30, 30), (2, 30)], G1); p.poly([(2, 23), (30, 23), (30, 24.4), (2, 24.4)], G3); p.rect(2, 25, 30, 28.4, GILT); p.rect(2, 25, 30, 26, PALE); s.put(p); p = Pen(); p.poly([(2, 3), (30, 3), (30, 5), (20, 6.4), (16, 5.4), (12, 6.4), (2, 5)], G2); s.put(p)
    for v in (-1, 1):
        w = 11.4 * (1 - o) + 4.6 * o; X0 = 16 + v * 12.4 * 1.02; X1 = X0 - v * w; sk = 1.6 * o; p = Pen(); p.poly([(X0, 5), (X1, 5 - sk), (X1, 23.6 + sk), (X0, 23)], G1); p.poly([(X0, 5), (X1, 5 - sk), (X1 + v * w * .3, 12), (X0, 10)], G4 if v < 0 else G3); p.poly([(X1, 5 - sk), (X1, 23.6 + sk), (X1 + v * w * .3, 12)], G2 if v < 0 else G0); p.poly([(X0, 10), (X1 + v * w * .3, 12), (X1, 23.6 + sk), (X0, 23)], G1 if v < 0 else G0); p.line([(X0 - v * w * .5, 14), (X0 - v * w * .3, 18), (X0 - v * w * .6, 21)], L1, 1.2); o > .2 and p.line([(X1, 5 - sk), (X1, 23 + sk)], L4, 1); s.put(p); p = Pen(); p.limb([(16 + v * (2.4 + 8 * o), 11.6), (16 + v * (2.4 + 8 * o), 17.4)], GILT, 2); s.put(p)
    if o > .8: dots(s, [(8 + (i * 7) % 17 + sin(f + i), 25 - (i * 5 + f * 2) % 21) for i in range(9)], W); glow(s, 16, 14, 7, (30, 16, 4))
    if o == 0: d = ImageDraw.Draw(s.im); d.line((15, 7, 15, 21), fill=L3); d.line((16, 7, 16, 21), fill=L2)
    return done(s)
def shackles(f):                                         # an open gold shackle rises round a foe like a trap (0-4), snaps shut (5), the red-hot chain jerks tight and drags him off (8-13)
    y = (12, 8, 4, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 14, 16)[f]; o = (1, 1, 1, 1, 1.05, .15, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1)[f]; x = (0, 0, 0, 0, 0, 0, 0, 0, 1, 3, 6, 11, 18, 26, 0, 0)[f]; s = hot("Unique", f, (236, 142, 92), (84, 30, 50), (20, 26), 24); d = ImageDraw.Draw(s.im); d.rectangle((4, 26, 27, 27), fill=(66, 38, 52)); d.line((4, 26, 27, 26), fill=(120, 74, 80))
    if f > 8 and f < 14: d.rectangle((4, 26, 4 + x, 27), fill=L2); d.line((4, 26, 4 + x, 26), fill=L3)
    s.paste(foe(14, 27.6, (226, 104, 88), arms=(.4, .4) if f < 5 or f > 13 else (2.4, 2.4), hurt=.7 if f == 5 else 0), x if f < 14 else (-20 + (f - 14) * 10)); X = 14 + x; Yc = 20 + y; H = min(1, max(0, (f - 4) / 4)) if f < 14 else 0; c1, c2, c3 = mix(GILT, L2, H * .5), PALE, dim(GILT, .4); R = 9.8
    p = Pen(); f < 14 and chain_links(p, [(X + 9 + i * .3, Yc - i * (.42 if f > 7 else .34 + .1 * sin(i * .3))) for i in range(48)], heat(H, GILT, L2, L3), 2.3); s.put(p); p = Pen()
    for v in (-1, 1):                                    # front halves, hinged at the sides, teeth along the edge
        q = [(X + v * (R * cos(a)) + v * o * 1.6, Yc + 4.6 * sin(a) - o * 7.4 * sin(a) ** 1.4) for a in (i * pi / 2 / 8 for i in range(9))]; p.line(q, c3, 6); p.line([(a, b - .4) for a, b in q], c1, 4.6); p.line([(a, b - 1.8) for a, b in q[1:]], c2, 1.4)
    s.put(p); p = Pen(); [p.ball(X + v * (R + 1 + o), Yc, 2.1, c1) for v in (-1, 1)]; o < .5 and p.rect(X - 1.8, Yc + 1.6, X + 1.8, Yc + 7.4, c3, .6); o < .5 and p.rect(X - 1.2, Yc + 2.2, X + .8, Yc + 5.4, c2, .4); s.put(p)
    if f == 5: dots(s, [(X - 5, 16), (X + 5, 16), (X, 14), (X - 9, 18), (X + 9, 18), (X - 3, 13), (X + 3, 13)], L4)
    return done(s)
def chain_links(p, pts, c, r=2):
    last = -9
    for i, (x, y) in enumerate(pts):
        if i * .5 - last >= r * 1.4: last = i * .5; k = getattr(p, "n", 0); p.n = k + 1; (p.oval(x, y, r, c), p.cut(x, y, r * .42)) if k % 2 else p.oval(x, y, r * .7, dim(c, .3), r * .5)
def blown_glass(f):                                      # a glowing drop on a breath grows to a honey-orange bubble (0-5), cools from the top to smoky glass with them inside (6-11), a crack runs round, it bursts (13, 14)
    r = (2.4, 4.4, 6.6, 8.8, 10.4, 11.2, 11.4, 11.4, 11.4, 11.4, 11.4, 11.4, 11.4, 12.4, 0, 1.4)[f]; c = (0, 0, 0, 0, .05, .2, .45, .75, 1, 1, 1, 1, 1, 1, 1, 0)[f]; s = hot("Unique", f, mix((255, 178, 100), (214, 180, 196), c), mix((104, 32, 46), (92, 66, 100), c), (16, 24), 24); w = .7 * sin(tau * s.t * 3) * (c < .5); y = 27.4 - r if r > 10 else 26 - r
    if c > .3 and r: px(s.im, MINI, 11, 17, MC)
    if r and r < 12:
        o = Pen(); o.oval(16, y, r + w, W, r - w); m = np.asarray(shrink(o.im, False))[..., 3] > 0; q = s.im.load()
        for Y in range(32):
            for x in range(32):
                if m[Y, x]: u = hypot(x + .5 - 16, Y + .5 - y) / r; k = max(0, min(1, c * 2.2 - (Y - y + r) / (2 * r) * 1.1)); a = heat(1 - u * .9 + .25 * sin(x * .5 + Y * .8 + f), L1, L2, L3, L4); g = mix((60, 48, 74), (150, 136, 168), .5 + .5 * sin(x * .5 + Y * .3)); al = (.94 * (1 - k) + k * (.2 if u < .78 else .62)); q[x, Y] = mix(q[x, Y][:3], mix(a, g, k), al) + (255,)
        d = ImageDraw.Draw(s.im); e = mix(L1, G0, c); d.ellipse((16 - r - w, y - r + w, 16 + r + w, y + r - w), outline=e); p = Pen(); k = r / 11.4; p.poly([(9.4 + (1 - k) * 6, y - 4 * k), (11.4 + (1 - k) * 4, y - 7 * k), (14 + (1 - k) * 2, y - 8.4 * k), (12.6 + (1 - k) * 3, y - 3.4 * k)], W); p.rect(20.6 - (1 - k) * 3, y + 3 * k, 22.4 - (1 - k) * 3, y + 6 * k, (255, 240, 220)); r > 4 and s.put(p, False)
        if f in (11, 12): z = [(6, 17), (9, 15), (12, 18), (15, 15), (18, 17), (21, 14), (24, 16), (26, 15)]; d.line(z[:5 if f == 11 else 8], fill=W)
        if f in (9, 10): d.line((25, 9, 28, 5), fill=W); d.line((24, 7, 24, 4), fill=W)
    if f in (13, 14): p = Pen(); [(P := at(16, 16, i * tau / 9), z := 9 + (f - 13) * 4, p.poly([P(z, -2), P(z + 3.4, .4), P(z, 2), P(z - 1.6, 0)], G4 if i % 2 else G2)) for i in range(9)]; s.put(p)
    return done(s)
def red_river(f):                                        # shoulder first, no hurry, they walk off over the plain; behind them the ground lies open to our feet, a river of lava with dark crusts that drift towards us
    s = sky("Unique", RIM, f, (250, 190, 150), (120, 66, 92), (16, 9), 18); d = ImageDraw.Draw(s.im); d.rectangle((4, 13, 27, 27), fill=(60, 44, 66)); d.line((4, 13, 27, 13), fill=(110, 82, 106)); p = Pen(); [p.poly([(x, 13.4), (x + 3, 9 + i % 2), (x + 6, 13.4)], (92, 62, 92)) for i, x in enumerate((2, 6, 20, 25))]; s.put(p, False)
    E = lambda y: (2 + max(0, y - 14) * .8, 16 + 2.4 * sin((y - 14) * .5) * min(1, (28 - y) / 8)); ys = [14 + i * .5 for i in range(32)]; p = Pen()
    for k, c in ((1.24, G0), (1, L1), (.78, L2), (.46, L3), (.16, L4)): p.poly([(E(y)[1] - E(y)[0] * k, y) for y in ys] + [(E(y)[1] + E(y)[0] * k, y) for y in ys[::-1]], c)
    s.put(p, False)
    for i in range(7): u = (i * .618 + s.t) % 1; z = 14.6 + 16 * u ** 1.6; w, cx = E(z); r = .5 + 3 * u; v = (-.55, .55, -.1, .7, -.75, .25, -.35)[i]; p = Pen(); p.poly([(cx + v * w - r * 1.3, z), (cx + v * w - r * .3, z - r * .6), (cx + v * w + r * 1.2, z - r * .2), (cx + v * w + r * .7, z + r * .55), (cx + v * w - r * .8, z + r * .5)], G1); p.poly([(cx + v * w - r * 1.3, z), (cx + v * w - r * .3, z - r * .6), (cx + v * w + r * 1.2, z - r * .2), (cx + v * w, z)], G3); z > 15.6 and s.put(p, u > .4)
    a = tau * s.t * 2; b = round(abs(sin(a)) * 1.2); x = round(1.2 * sin(a)); px(s.im, BACK, 10 + x, 4 - b, MC); return done(s)
BACK = ["..l.lm.m....", ".ml.lm.md...", ".mOmmmmOd...", "llllmmmmdd..", "lllmmOmmdddd", "lmmmOmmddGGG", ".mmmmOmddllm", ".GGGGGGGdlmd", "..mmkkmd.mmd", "..mm..md...."]
def thin_crust(f):                                       # a leg of black glass stamps (4): the mirror cracks like a frozen pond, light shoots up through it, floes tilt; it goes dark crack by crack
    y = (0, -3, -7, -10, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)[f]; g = (.1, .2, .3, .4, 1, 1, 1, .95, .9, .8, .7, .6, .45, .35, .25, .15)[f]; j = 1 if f in (4, 6) else 0; t = (0, 0, 0, 0, .3, .8, 1, 1.05, 1, .9, .7, .5, .3, .15, .05, 0)[f]; s = sky("Unique", RIM, f, mix((176, 150, 186), (255, 176, 104), g * .8), mix((74, 56, 92), (118, 36, 50), g * .8), (16, 22), 24)
    if g > .5: p = Pen(); [p.poly([(16 + v * x - 1.2, 24), (16 + v * (x + 3) - 1.6, 24 - h * g), (16 + v * (x + 3) + 1.6, 24 - h * g), (16 + v * x + 1.2, 24)], c) for v in (-1, 1) for x, h, c in ((8, 15, L2), (4.6, 18, L3))]; s.put(p, False); s.im = Image.blend(s.im, s.im, 0)
    p = Pen(); p.poly([(2, 21.6), (30, 21.6), (30, 30), (2, 30)], G1); p.poly([(2, 21.6), (30, 21.6), (30, 22.8), (2, 22.8)], G4); s.put(p); c = heat(g, L0, L2, L4); d = ImageDraw.Draw(s.im); [d.line(q, fill=c) for q in (((16, 24), (11, 25), (7, 23), (4, 25)), ((16, 24), (21, 26), (25, 24), (28, 26)), ((11, 25), (9, 28)), ((21, 26), (22, 28)), ((16, 24), (15, 28)))]
    for v, x in ((-1, 6.4), (1, 25.6)): p = Pen(); P = lambda a, b: (x + v * (a * cos(t * .8) + b * .3), 24 - a * sin(t * .8) * 1.5 + b); t > .02 and (p.poly([P(-4, 0), P(4.4, 0), P(4, 2.4), P(-3.4, 2.6)], G3), p.poly([P(-4, 0), P(4.4, 0), P(4.2, .8), P(-3.8, .8)], W), s.put(p))
    q = lambda u, w: (u + j * .6, w + y); p = Pen(); p.poly([q(10.6, -2), q(21.6, -2), q(22.4, 9), q(20.4, 15), q(11.6, 15), q(9.8, 8)], G1); p.poly([q(10.6, -2), q(15, -2), q(15.6, 8), q(13, 15), q(11.6, 15), q(9.8, 8)], G3); p.poly([q(10.6, 2), q(13, 5), q(12, 9), q(9.8, 8)], G4); p.line([q(17.4, 0), q(19.4, 5), q(17, 9), q(18.6, 14)], heat(.4 + g * .6, L1, L3), 1.6); s.put(p); p = Pen(); p.rect(*q(9.8, 12.6), *q(22.4, 16), GILT, .6); p.rect(*q(9.8, 12.6), *q(18, 13.8), PALE, .4); s.put(p)
    p = Pen(); p.poly([q(9, 16.4), q(23, 16.4), q(26.4, 20.4), q(26, 23.6), q(6.4, 23.6), q(6.4, 20)], G2); p.poly([q(9, 16.4), q(16, 16.4), q(14, 20), q(6.4, 21)], G4); p.poly([q(19, 16.4), q(23, 16.4), q(26.4, 20.4), q(26, 23.6), q(19, 23.6)], G0); [p.line([q(a, 20.4), q(a, 23.4)], G0, 1) for a in (11.4, 16.4)]; s.put(p)
    if 4 <= f <= 7: dots(s, [(16 + v * (6 + i * 2 + (f - 4)), 20 - i * 2 - (f - 4) * 2) for v in (-1, 1) for i in range(3)], L4)
    return done(s)
def lava_bomb(f):                                        # a glowing lump in a black bread crust flies in with a tail (0-3), lands and rocks (4), swells, splits crosswise (6-8), pops open like a loaf (9-11)
    x, y = ((-17, -14), (-11, -11), (-6, -6), (-2, -1), (0, 1), (0, 0), (0, 0), (0, 0), (0, 0), (0, 0), (0, 0), (0, 0), (0, 1), (0, 2), (0, 3), (-22, -16))[f]; r = (6.4, 7, 7.4, 8, 8.4, 8.4, 9, 9.6, 10.2, 10.6, 10.4, 9.8, 9, 7.6, 6, 6)[f]; o = (.1, .1, .12, .14, .16, .22, .34, .5, .7, 1.1, 1.15, 1, .8, .5, .3, .1)[f]; g = 1 if f < 12 else (15 - f) / 4; s = smoke("Unique", f, mix((190, 164, 190), (255, 184, 110), min(1, o)), (92, 50, 76), (16, 14), 22); d = ImageDraw.Draw(s.im); d.rectangle((4, 26, 27, 27), fill=(66, 44, 60)); X, Y = 16 + x, 25.6 - r + y
    if f in (0, 1, 2, 3, 15): p = Pen(); [p.oval(X - i * 3.6, Y - i * 3 , r * (.72 - i * .14), c) for i, c in ((3, (92, 72, 100)), (2, L1), (1, L2))]; s.put(p)
    if f in (13, 14): p = Pen(); p.oval(16, 27, 10 - (f - 13) * 2, L1, 2.4); s.put(p)
    if f in (9, 10, 11, 12): k = f - 9; p = Pen(); [(p.line(q := bez((16, Y - 2), (16 + v * (4 + 2 * j + k), -2 + j * 4), (16 + v * (8 + 3 * j + k), 8 + j * 5 + k * 5), 8)[max(0, k * 2 - 1):], L2, 2.6 - k * .3), p.oval(*q[-1], 2 - k * .2, L3)) for v in (-1, 1) for j in (0, 1)]; s.put(p)
    C = lambda c: mix(c, L0, (1 - g) * .3); rk = .22 if f == 4 else -.14 if f == 5 else 0; p = Pen(); p.oval(X, Y, r + .8, C(G1), r); p.oval(X - r * .14, Y - r * .16, r * .84, C(G2), r * .8); p.oval(X - r * .34, Y - r * .4, r * .46, C(G3), r * .36); s.put(p); p = Pen(); Q = at(X, Y, pi + rk)
    for a in (-.95, 0, .95) if o < .6 else (-1.15, -.4, .4, 1.15): t0, t1 = Q(r * 1, a * r * .74), Q(-r * .3, a * r * 1.02); w = .9 + o * 2.6; m = ((t0[0] + t1[0]) / 2, (t0[1] + t1[1]) / 2 + .4); p.poly([t0, (m[0] - w, m[1]), t1, (m[0] + w, m[1])], heat(g * .8, L0, L2)); p.poly([t0, (m[0] - w * .5, m[1]), t1, (m[0] + w * .5, m[1])], heat(g, L1, L3, L4))
    s.put(p, False)
    if o > .8: p = Pen(); p.oval(X, Y - r * .34, r * .86, L1, r * .5); p.oval(X, Y - r * .36, r * .68, L2, r * .36); p.oval(X, Y - r * .38, r * .42, L4, r * .2); [p.poly([(X + u * r * .8, Y - r * (.12 if abs(u) < .6 else .4)), (X + (u + .3) * r * .8, Y - r * (.02 if abs(u) < .6 else .2)), (X + (u + .16) * r * (1.1 + .12 * o), Y - r * (.5 if abs(u) < .6 else .86))], G3 if u < 0 else G2) for u in (-1.1, -.5, .12, .74)]; s.put(p)
    d = ImageDraw.Draw(s.im); [d.point((round(X + a * r), round(Y + b * r)), fill=C(G4)) for a, b in ((-.6, .2), (-.3, -.75), (.5, .5), (.1, .7), (-.75, -.2))]; f in (9, 10) and glow(s, X, Y - 4, 4, (40, 18, 4)); return done(s)


# ---------------------------------------------------------------- Ultimate row
def mountain_skin(f):                                    # the glass skin over a sleeping mountain cracks (1-4), the eyes open, the top blows off: fire, smoke, streams of lava down the slopes; it cools and closes
    e = (0, 0, .05, .15, .3, .6, .9, 1, 1, 1, .95, .85, .6, .35, .15, .05)[f]; o = (.1, .2, .5, 1, 1, 1, 1, 1, 1, 1, 1, 1, .9, .6, .35, .15)[f]; s = sky("Ultimate", RIM, f, mix((150, 128, 170), (255, 158, 80), e), mix((44, 34, 70), (92, 26, 52), e), (16, 8), 22); j = (f % 2) * .5 * (e > .5)
    if e > .1: p = Pen(); puffs(p, [(16 + a * (.6 + .4 * e) + .5 * sin(f + a), 5.6 - b * e, r * (.5 + .5 * e)) for a, b, r in ((-9.6, 0, 4), (9.6, 0, 4), (-5.6, 3, 4), (5.6, 3, 4))], ((70, 48, 72), (118, 84, 104), (180, 136, 140))); s.put(p); p = Pen(); t = s.t * 2; [tongue(p, 16 + a, 13, h * e, w, t + i * .3, (L1, L2, L4)) for i, (a, h, w) in enumerate(((-2.6, 9, 5), (2.6, 9, 5), (0, 13, 6)))]; s.put(p); [dots(s, [(16 + v * (3 + u * 9), 5 + (u - .4) ** 2 * 20)], L4) for i in range(6) for v, u in [((-1) ** i, (s.t * 2 + i * .17) % 1)]]
    p = Pen(); B = [(0, 30), (4, 24), (6.4, 17.4), (10.4, 12.6), (12, 10), (20, 10), (21.6, 12.6), (25.6, 17.4), (28, 24), (32, 30)]; p.poly([(x + j, y) for x, y in B], G1); p.poly([(x + j, y) for x, y in ((0, 30), (4, 24), (6.4, 17.4), (10.4, 12.6), (12, 10), (15, 10), (13, 15), (9, 20), (7, 30))], G3); p.poly([(x + j, y) for x, y in ((6.4, 17.4), (10.4, 12.6), (12, 10), (13.4, 10), (11, 14), (8, 18.4))], G4); p.poly([(x + j, y) for x, y in ((20, 10), (21.6, 12.6), (25.6, 17.4), (28, 24), (32, 30), (25, 30), (22.4, 20))], G0); s.put(p)
    p = Pen(); [p.line([(x + j, y) for x, y in q[:max(2, int(len(q) * min(1, o + e)))]], heat(max(o * .5, e), L0, L2, L3), 1 + e * 1.1) for q in (((13, 10), (11, 14), (7.4, 17), (6, 22), (3.6, 28)), ((19, 10), (21.6, 14), (24.6, 17), (25, 22), (28, 28)))]; e > .2 and p.oval(16 + j, 10.4, 4.4, heat(e, L1, L3), 1.4); s.put(p, False)
    p = Pen(); [p.poly([(16 + v * 8 + j, 15.6), (16 + v * .8 + j, 18.8), (16 + v * .8 + j, 20 + 1.4 * o), (16 + v * 7.6 + j, 17 + 1.6 * o)], heat(o, L0, L2)) for v in (-1, 1)]; [p.poly([(16 + v * 7 + j, 16.8), (16 + v * 2 + j, 19), (16 + v * 2 + j, 20), (16 + v * 6.8 + j, 18)], heat(o * .6 + e * .4, L1, L3, W)) for v in (-1, 1) if o > .3]; s.put(p); p = Pen(); p.poly([(10.4 + j, 23.4), (13, 22.4), (16, 24), (19, 22.4), (21.6 + j, 23.4), (20, 26.4 + e), (12, 26.4 + e)], G0); e > .3 and p.poly([(12, 24.4), (14, 23.6), (16, 25), (18, 23.6), (20, 24.4), (19, 26 + e), (13, 26 + e)], heat(e, L1, L2)); s.put(p, False)
    if 2 <= f <= 6: p = Pen(); k = f - 2; [p.poly([(16 + v * (6 + k * 2.4 + i * 2), 8 + i * 3 - k * 1.6 + k * k * .9), (16 + v * (9 + k * 2.4 + i * 2), 7 + i * 3 - k * 1.6 + k * k * .9), (16 + v * (8 + k * 2.4 + i * 2), 10.6 + i * 3 - k * 1.6 + k * k * .9)], G4) for v in (-1, 1) for i in (0, 1)]; s.put(p)
    return done(s)


# ---------------------------------------------------------------- the three attacks of the Ultimate
def mountain_fist(f):                                    # a fist as large as a house comes down (0-5), hits (6): glass splashes up on both sides and freezes to a mountain of spikes (7-10), it rings white (11), shatters down its slopes
    y = (-26, -22, -17, -11, -5, 0, 2, 1.4, 1, 1, .6, .4, -3, -9, -17, -30)[f]; g = (0, 0, 0, 0, 0, .1, .6, 1, 1.05, 1, 1, 1, .7, .4, .15, 0)[f]; h = (0, .05, .1, .2, .35, .6, 1, .8, .6, .35, .2, .1, .05, 0, 0, 0)[f]; s = sky("Ultimate", RIM, f, mix((190, 164, 196), (255, 190, 110), h), mix((70, 50, 90), (134, 40, 48), h), (16, 25), 25); cold = max(0, min(1, (f - 7) / 3)); ring_ = f == 11; d = ImageDraw.Draw(s.im)
    p = Pen()
    for v in (-1, 1):
        for i, (x, tx, ty, w) in enumerate(((10.4, 11.4, 5, 5.6), (13, 15, 12, 5), (9, 7.4, 17, 4.4))):
            if g > .05: spike(p, 16 + v * x * .9, 28, 16 + v * tx * (.6 + .4 * g), 28 - (28 - ty) * g, w, .1 + .75 * (1 - cold))
    s.put(p)
    q = lambda a, b: (16 + (a - 16) * .72, 3 + b * .84 + y); C = lambda c, u=1: mix(c, W, .75) if ring_ else mix(c, L1, h * .28 * u); p = Pen(); p.poly([q(9.6, -4), q(22.4, -4), q(23, 5), q(9, 5)], C(G1)); s.put(p); p = Pen(); p.rect(*q(7.6, 3.6), *q(24.4, 7.4), GILT, .8); p.rect(*q(8, 3.6), *q(20, 4.8), PALE, .4); s.put(p)
    p = Pen(); p.poly([q(7.6, 7.4), q(24.4, 7.4), q(26.4, 11), q(26, 17), q(6, 17), q(5.6, 11)], C(G2)); p.poly([q(7.6, 7.4), q(15, 7.4), q(12.4, 12), q(5.6, 13), q(5.6, 11)], C(G4)); p.poly([q(20, 7.4), q(24.4, 7.4), q(26.4, 11), q(26, 17), q(20, 17)], C(G1)); p.line([q(17, 8), q(14.4, 11.4), q(17.6, 13.4), q(15.6, 17)], heat(.4 + h, L1, L3), 1.5); s.put(p)
    for i in range(4): x = 5.4 + i * 5.3; p = Pen(); p.rect(*q(x, 15.6), *q(x + 5, 24.4 - .8 * (i in (0, 3))), C(G1), 1.2); p.rect(*q(x + .4, 15.6), *q(x + 4, 20.4), C(G3 if i < 3 else G2), 1); p.rect(*q(x + .4, 15.6), *q(x + 2.4, 17.6), C(G4), .6); p.rect(*q(x + .6, 21), *q(x + 4.4, 22.2), heat(.4 + h * .6, L1, L3)); s.put(p)
    d = ImageDraw.Draw(s.im); d.rectangle((4, 27, 27, 27), fill=(60, 40, 58)); 6 <= f <= 8 and (glow(s, 16, 26, 9 - (f - 6) * 2, (110, 60, 14)), dots(s, [(16 + v * (4 + i * 3 + (f - 6) * 2), 22 - i * 4 - (f - 6) * 3) for v in (-1, 1) for i in range(3)], L4)); f < 6 and [d.line((6 + i * 5, 28 - 26 + y + 26, 6 + i * 5, 0), fill=W) for i in ()]
    f > 11 and f < 15 and dots(s, [(5 + i * 2.4, 14 + (i * 5) % 7 + (f - 12) * 5) for i in range(10)], G4); return done(s)
def curtain(f):                                          # a crack runs away along the line and fountain after fountain of lava rises out of it, side by side, each higher than the last, drops fall in arcs
    s = sky("Ultimate", RIM, f, (132, 92, 140), (40, 24, 58), (14, 18), 23); d = ImageDraw.Draw(s.im); T = tau * s.t; order = ((25.4, 21.6, 15.4, 3), (20.6, 23, 18, 3.6), (14.4, 25, 21, 4.6), (7.4, 27.6, 17, 5.6))
    p = Pen(); p.poly([(29, 18), (30, 21), (12, 30), (0, 30), (0, 26)], (54, 30, 48)); p.poly([(29, 19), (29, 20.6), (10, 30), (2, 30), (2, 28)], L1); p.poly([(28, 19.8), (8, 28.4), (4, 28.6)], L3); s.put(p)
    for i, (x, b, H, w, m) in enumerate(((25.4, 20.4, 10, 3.2, .4), (20.6, 23, 14.4, 5, .2), (10.4, 28, 20, 8.4, 0))):       # far, middle, near: the jet shoots up, opens like an umbrella and falls round itself in long curtains
        C = lambda c: mix(c, (60, 20, 50), m); k = .86 + .14 * sin(T - i * 1.7); top = b - H * k; hh = H * k; p = Pen()
        for c, u in ((L1, 1), (L2, .62)):
            for v in (-1, 1): [band(p, bez((x + v * w * .1, top + w * .5), (x + v * w * r * .7, top - w * .34 + .4 * sin(T * 2 + v)), (x + v * w * r, top + hh * fall), 12), w * .3 * u, w * .24 * u, C(c)) for r, fall in ((.84, .62), (.5, .8))]
            p.oval(x, top + w * .34, w * .5 * u, C(c), w * .3 * u)
        s.put(p); p = Pen(); p.poly([(x - w * .3, b + 1), (x - w * .12, top + hh * .4), (x - w * .16, top + w * .2), (x, top - w * .06), (x + w * .16, top + w * .2), (x + w * .12, top + hh * .4), (x + w * .3, b + 1)], C(L3)); p.poly([(x - w * .14, b + 1), (x - w * .05, top + hh * .4), (x, top + w * .1), (x + w * .06, top + hh * .4), (x + w * .14, b + 1)], C(L4)); s.put(p, False)
        for q in range(4): u = (s.t * 2 + q * .25 + i * .1) % 1; v = -1 if q % 2 else 1; dots(s, [(x + v * w * (.84 if q < 2 else .5), top + hh * (.1 + .6 * u) + o) for o in (0, 1)], C(L4))
        p = Pen(); [p.poly([(x + a * w - w * .3, b + 1.6), (x + a * w, b - w * h), (x + a * w + w * .3, b + 1.6)], c) for a, h, c in ((-.7, .4, G4), (.7, .42, G2), (-.34, .22, G3), (.36, .24, G1))]; s.put(p)
    return done(s)
def pillars(f):                                          # seven six-sided pillars of black glass push up out of the ground one after another (0-6), different heights, lava in their joints; warm light and the eyes behind them; blows ring off; they go down
    s = sky("Ultimate", RIM, f, (232, 178, 190), (92, 60, 108), (16, 6), 25); G = lambda i: ease((f - i * .75) / 2.6) if f < 11 else ease((15.6 - f - i * .12) / 3.4); g = G(3); q = s.im.load(); d = ImageDraw.Draw(s.im)
    for i, (x, H, w, b) in enumerate(((16, 24, 5.4, 0), (10, 20.4, 5, 0), (22, 18, 5, 0), (4.8, 15.4, 4.8, 1), (27.2, 21, 4.8, 1), (7.4, 8, 5, 2), (24.6, 10, 5, 2))):
        if i == 3 and g > .4: p = Pen(); p.poly([(7, 29), (8, 17), (24, 17), (25, 29)], L1); p.poly([(9, 29), (10, 19), (22, 19), (23, 29)], L2); s.put(p); px(s.im, MINI, 11, 17, MC)
        k = G(i); t = 29 - H * k
        if k < .05: continue
        p = Pen(); sl = 1.4 if i % 2 else -1.4; p.poly([(x - w / 2, t + sl), (x + w / 2, t - sl), (x + w / 2, 30), (x - w / 2, 30)], G1); p.poly([(x - w / 2, t + sl), (x - w * .16, t + sl * .4), (x - w * .16, 30), (x - w / 2, 30)], G4 if b else G3); p.poly([(x - w * .16, t + sl * .4), (x + w * .24, t - sl * .5), (x + w * .24, 30), (x - w * .16, 30)], G2); p.poly([(x - w / 2, t + sl), (x - w * .1, t + sl - 1.6), (x + w / 2, t - sl), (x + w * .1, t - sl + 1.4)], W if b else G4)
        [p.line([(x - w / 2, y), (x - w * .16, y + .7), (x + w * .24, y + .7), (x + w / 2, y)], heat(.5 + .5 * sin(tau * s.t * 2 + i + j), L1, L3), 1) for j, y in enumerate((t + 5, t + 11)) if y < 28]; s.put(p)
    k = G(0); t = 29 - 24 * k
    if f in (7, 8, 9): p = Pen(); burst(p, *((26, 8), (5, 14), (23, 11))[f - 7], 4, (255, 220, 160), 8, .2); s.put(p)
    p = Pen(); p.poly([(2, 30), (2, 28), (8, 26.8), (16, 27.6), (24, 26.8), (30, 28), (30, 30)], (70, 44, 66)); s.put(p); 0 < f < 8 and dots(s, [(4 + (i * 5 + f) % 24, 25 - (i * 3 + f) % 5) for i in range(7)], L4); return done(s)


ICONS = [
    ("juggernaut_kiln_haze", "Kiln Haze", "Extra", "Passive. A foe's sword goes soft in the heat and hangs down.", kiln_haze),
    ("juggernaut_still_warm_inside", "Still Warm Inside", "Extra", "Passive. Black glass, broken open: inside it is still liquid.", still_warm),
    ("juggernaut_glass_remembers_the_fire", "Glass Remembers the Fire", "Unique", "The face of black glass begins to glow, slowly like a breath. Wakes five passives and holds seven attacks.", remembers),
    ("juggernaut_kilnfist", "Kilnfist", "Unique", "Attack. The giant fist heats up, punches at us, the splash freezes to a black fan.", kilnfist),
    ("juggernaut_aim_at_me", "Aim at Me", "Unique", "Attack. The chest opens like two furnace doors.", aim_at_me),
    ("juggernaut_broken_shackles", "Broken Shackles", "Unique", "Attack. A gold shackle snaps shut round a foe, the chain drags him off.", shackles),
    ("juggernaut_blown_glass", "Blown Glass", "Unique", "Attack. A glowing bubble is blown and cools to smoky glass round them.", blown_glass),
    ("juggernaut_red_river_road", "Red River Road", "Unique", "Attack. They walk on, behind them the ground is a river of lava.", red_river),
    ("juggernaut_thin_crust", "Thin Crust", "Unique", "Attack. One stamp, the black glass cracks, light shoots up.", thin_crust),
    ("juggernaut_lava_bomb", "Lava Bomb", "Unique", "Attack. A lump of lava in a bread crust lands, swells and pops open.", lava_bomb),
    ("juggernaut_the_mountain_under_the_skin", "The Mountain Under the Skin", "Ultimate", "The mountain in there opens its eyes and blows its top. Wakes two passives and holds three attacks.", mountain_skin),
    ("juggernaut_glass_mountain_fist", "Glass Mountain Fist", "Ultimate", "Attack, the big one. A fist as large as a house comes down, a mountain of glass shoots up.", mountain_fist),
    ("juggernaut_curtain_of_fire_fountains", "Curtain of Fire Fountains", "Ultimate", "Attack. Fountain after fountain of lava rises along a crack.", curtain),
    ("juggernaut_seven_black_pillars", "Seven Black Pillars", "Ultimate", "Attack. Pillars of black glass push up round them, warm light inside.", pillars),
]
if __name__ == "__main__": run(HERE, ICONS, "Obsidian Juggernaut")
