"""The two scroll screens in 3D. Own drawings. python tools/make_scrolls.py [gui|pictures]
gui writes the parts to textures/gui/silver_tongue/, pictures writes images/ for the owner. Icons: paint_icons.py, run that first."""
import math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
import paint_icons as A
from paint_icons import Art, blur, ell, line, poly, ring, rbox, curve, arc, skull, coin, star, GOLD, BONE, RED, STEEL
from functools import lru_cache
from PIL import Image, ImageDraw, ImageFilter, ImageFont
G = "assets/anime_multiverse/textures/gui/silver_tongue/"; I = "assets/anime_multiverse/textures/skill/silver_tongue/"
N, TAU = 12, 2 * math.pi; sin, cos = math.sin, math.cos
UNI = ["handshake", "gag_clause", "small_print", "collection", "instalments", "loan", "honeyed_words", "read_the_room", "witness", "poker_face"]
TABS = {"War": ["default", "debt_collector", "liquidate", "asset_freeze", "hostile_takeover", "blackmail", "marionette", "exchange", "forged_signature", "clerks"],
        "Law": ["court", "ironclad", "null_and_void", "counteroffer", "insurance", "rewrite", "surrender", "last_bargain", "soul_clause", "crystallize"],
        "Stage": ["conduct", "encore", "grand_finale", "house_wins", "true_form", "wings", "vault", "merger", "enter_the_mind", "wager"]}
UTAB = {"Deals": ["deal_creation", "contract_book", "end_deal", "storage"], "Tricks": UNI}
TABS = {"Deals": ["deal_creation", "contract_book", "end_deal", "storage", "enter_the_mind"], "War": TABS["War"], "Law": [n for n in TABS["Law"] if n not in ("soul_clause", "crystallize")], "Stage": [n for n in TABS["Stage"] if n != "enter_the_mind"]}
LAB = {"deal_creation": "Make a Deal", "contract_book": "Contract Book", "end_deal": "End a Deal", "storage": "Storage", "handshake": "Handshake", "gag_clause": "Gag Clause", "small_print": "Small Print", "collection": "Collection", "instalments": "Pay in Parts", "loan": "Loan", "honeyed_words": "Honeyed Words", "read_the_room": "Read the Room", "witness": "Witness", "poker_face": "Poker Face", "court": "The Court", "conduct": "Conduct", "encore": "Encore", "default": "Default", "last_bargain": "Last Bargain", "exchange": "Exchange", "forged_signature": "Forgery", "crystallize": "Crystallize", "enter_the_mind": "Enter Mind", "soul_clause": "Soul Clause", "clerks": "Clerks", "wager": "Wager Table", "wings": "Ink Wings", "true_form": "True Form"}
LAB.update(ironclad="Ironclad", null_and_void="Null and Void", counteroffer="Counteroffer", insurance="Insurance", rewrite="Rewrite", surrender="Surrender", debt_collector="Debt Collector", liquidate="Liquidate", asset_freeze="Asset Freeze", hostile_takeover="Takeover", blackmail="Blackmail", marionette="Marionette", grand_finale="Grand Finale", house_wins="House Wins", vault="The Vault", merger="Merger")
INFO = {"Deals": ("Make a Deal", "Choose what they give and what they get. You receive a book with your name in it.", "Hand it to them. They read it and sign, or they do not.", 0), "Tricks": ("Gag Clause", "The skill your foe used last is forbidden for 6 seconds.", "Costs 2 % magicule.  Wait 25 s.  Bosses: 2 seconds.", 1), "War": ("Debt Collector", "A horned bailiff with a scythe hunts one foe. Each seal makes the blows harder.", "Costs 5 % magicule.  Wait 60 s.", 1), "Law": ("The Court", "24 blocks, 20 seconds. You write three laws. They bind everyone, you too.", "Costs 8 % magicule.  Wait 180 s.", 0), "Stage": ("Grand Finale", "The whole dark orchestra plays the last note. Every seal in 32 blocks rings.", "Costs 30 % magicule.  Wait 10 min.", 2)}
PASS = ["Your Word", "The Small Letters", "Nobody Reads Mine", "Edit", "Infernal Body", "Clause of Health", "Compound Interest", "Collateral", "Hidden Clause", "Executor", "Open Ledger", "Devil's Luck", "Intimidation", "Fifth One Free", "Binding Contract", "Company of Mine"]
# 384 x 232 in the game's own pixels, all parts are drawn 3 times as fine
W, H, K = 384, 232, 3
SK = {"unique": dict(ink=(66, 40, 22), accent=(176, 26, 34), trim=(206, 150, 58), soft=(150, 112, 66), glow=(255, 214, 120), tint=(120, 80, 30, 34)),
      "ultimate": dict(ink=(236, 214, 200), accent=(220, 26, 44), trim=(132, 26, 42), soft=(116, 34, 52), glow=(255, 60, 60), tint=(0, 0, 0, 110))}
def font(sz, bold=False, sign=False):
    for f in ("georgiai.ttf" if sign else "georgiab.ttf" if bold else "georgia.ttf", "arial.ttf"):
        try: return ImageFont.truetype("C:/Windows/Fonts/" + f, round(sz))
        except OSError: pass
    return ImageFont.load_default()
def big(f): im = Image.new("L", (W * K, H * K)); f(ImageDraw.Draw(im)); return np.asarray(im, np.float32) / 255
def relief(m, col, **o): # one raised thing on the large canvas, worked out only where it is
    ys, xs = np.nonzero(m > .01); p = 24; a, b, c, d = max(0, ys.min() - p), ys.max() + p, max(0, xs.min() - p), xs.max() + p; q = m[a:b, c:d]; r = Art(*q.shape)
    if o.pop("cast", True): r.over(np.roll(blur(q, 4), (5, 4), (0, 1)) * .55, (8, 2, 4))
    r.put(q, col, **o); return r.out(0), (int(c), int(a))
def stick(im, x): im.alpha_composite(x[0], x[1])

# ---- paper with a thick torn edge, dents, and a bend where it runs onto the rolls
SLASH = [((357, 17), (322, 62), 2.6), ((349, 15), (309, 57), 3.2), ((339, 14), (302, 47), 2.2), ((27, 146), (40, 214), 2.2), ((32, 140), (48, 212), 2.8), ((38, 146), (55, 205), 1.8)]
def slash(p, q, w, n=24): # thin at both ends, a little bent and ragged
    R = random.Random(p[0] * 7 + q[1]); dx, dy = q[0] - p[0], q[1] - p[1]; l = math.hypot(dx, dy); nx, ny = -dy / l, dx / l; up, dn = [], []
    for i in range(n + 1): t = i / n; e = w * sin(math.pi * t) ** .7; b = 3 * sin(math.pi * t); x, y = p[0] + dx * t + nx * b, p[1] + dy * t + ny * b; up += [(x + nx * (e + R.uniform(-.4, .4))) * K, (y + ny * (e + R.uniform(-.4, .4))) * K]; dn = [(x - nx * e * R.uniform(.6, 1)) * K, (y - ny * e * R.uniform(.6, 1)) * K] + dn
    return lambda d: d.polygon(up + dn, fill=255)
CUT = big(lambda d: [slash(*s)(d) for s in SLASH])
@lru_cache(None)
def paper(sk):
    R = random.Random(5); r = np.random.default_rng(5); u = sk == "unique"; n = lambda s: (lambda a: (a - a.mean()) / a.std())(blur(r.standard_normal((H * K, W * K)).astype(np.float32), s))
    def torn(d):
        pts = []
        for side in (0, 1):
            x = 19; row = []
            while x < W - 19: v = (R.choice([0, 1, 1, 2, 3]) if u else R.choice([0, 1, 3, 4, 7, 10])) + R.random(); row += [(x * K, ((12 + v) if side == 0 else (H - 12 - v)) * K)]; x += R.uniform(1.5, 5) if u else R.uniform(2, 7)
            pts += (row + [((W - 19) * K, row[-1][1])]) if side == 0 else (row + [((W - 19) * K, row[-1][1])])[::-1]
        d.polygon([v for q in pts for v in q], fill=255)
    m = big(torn); hole = m * (1 if u else 1 - CUT); h = blur(hole, 2) * 5 + blur(hole, 6) * 6 + n(14) * .9 + n(4) * .16 + n(1.1) * .1
    for x, y, x2, y2 in ((70, 12, 96, 220), (300, 12, 282, 220), (19, 120, 365, 112)): # old folds
        yy, xx = np.mgrid[0:H * K, 0:W * K].astype(np.float32); l = math.hypot(x2 - x, y2 - y) * K; s = ((xx - x * K) * (y2 - y) - (yy - y * K) * (x2 - x)) * K / l; h += np.tanh(s / 5) * .5 * np.exp(-(s / 60) ** 2)
    X = np.arange(W * K, dtype=np.float32) / K; e = np.minimum(X - 19, W - 19 - X); bend = np.clip(1 - e / 26, 0, 1); side = np.where(X < W / 2, 1, -1)
    gy, gx = np.gradient(h); nrm = np.sqrt(gx * gx + gy * gy + 1); lit = (gx * .6 + gy * .8) / nrm
    base = np.array((228, 203, 150) if u else (54, 34, 50), np.float32); burn = np.array((128, 84, 40) if u else (12, 5, 14), np.float32); yy = np.arange(H * K, dtype=np.float32)[:, None] / K; ed = np.minimum(yy - 12, H - 12 - yy)
    k = np.clip(np.minimum(ed, 60) / 24 + .25 + n(22) * .13 + n(5) * .05, 0, 1)[..., None]; c = burn + (base - burn) * k; c = c * (1 + lit[..., None] * (1.1 if u else 1.7)); c = c * (1 - .62 * bend[None, :, None] ** 1.6) * (1 + .16 * np.exp(-((e - 30) / 7) ** 2) * (1 + .4 * side))[None, :, None]
    rim = np.clip(hole - np.roll(hole, (3, 2), (0, 1)), 0, 1)[..., None]; c = c + rim * ((255, 240, 200) if u else (150, 60, 66)) * .5
    if not u: c = c + (np.clip(blur(CUT, 5) * 1.5, 0, 1) * m)[..., None] * np.array((120, 4, 16), np.float32) * .8
    return Image.fromarray(np.dstack([np.clip(c, 0, 255), hole * 255]).astype(np.uint8), "RGBA")

# ---- rods and corners
@lru_cache(None)
def rod(sk):
    u = sk == "unique"; n = 26 * K; x = (np.arange(n) + .5) / K; a = np.zeros((H * K, n, 4), np.float32)
    def cyl(x0, x1, y0, y1, col, shine=.6):
        t = np.clip((x - x0) / (x1 - x0) * 2 - 1, -1, 1); z = np.sqrt(1 - t * t); l = np.clip(-t * .55 + z * .75, 0, 1); s = np.clip(-t * .5 + z * .86, 0, 1) ** 26 * shine; c = np.array(col)[None] * (.22 + .95 * l)[:, None]; c = c + (255 - c) * s[:, None]; i = (x >= x0) & (x <= x1); a[int(y0 * K):int(y1 * K), i, :3] = np.clip(c[i], 0, 255); a[int(y0 * K):int(y1 * K), i, 3] = 255
    if u:
        cyl(8, 18, 4, H - 4, (140, 80, 40)); cyl(3, 23, 15, H - 15, (238, 214, 164), .25)
        for y in range(18 * K, (H - 18) * K): # the paper is wound up: fine layers along the roll
            v = 1 + .05 * sin(y * .9) * sin(y * .13); a[y, :, :3] *= v
        for q in (5.2, 20.6): i = int(q * K); a[16 * K:(H - 16) * K, i:i + 1, :3] *= .62
        for y in (13, H - 18): cyl(2, 24, y, y + 5, GOLD, .9); a[int((y + 2.3) * K):int((y + 2.8) * K), :, :3] *= .6
        for y in (54, H - 57): cyl(2.6, 23.4, y, y + 3, GOLD, .9)
        return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA")
    cyl(9, 17, 8, H - 8, (70, 56, 66), .5); im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA"); v = Art() # a spine, bone by bone
    v.put(np.maximum.reduce([curve(8, 26, 4, 20, 14, 22, 32, 20, 50, 22, 60, 20, 56, 26, 46, 36, 40, 42, 24, 42, 18, 36)]), BONE, .5, 1.1); v.put(ell(32, 30, 9, 8), (246, 238, 216), .6, 1, .4, 0); v = v.out(24 * K)
    for y in range(24, H - 34, 13): im.alpha_composite(v, (K, (y - 6) * K))
    return im
@lru_cache(None)
def knob(t): # the golden end of a roll
    c = Art(); c.put(line(12, 32, 40, 32, 62), (150, 84, 42), .6); c.put(ell(32, 50, 17, 5), GOLD, .9); c.put(ell(32, 28, 19), GOLD, 1, 1.2); c.put(ell(32, 28, 8), RED, 1.2, 1.2); c.put(ell(32, 7, 5), GOLD, 1); a = t / N * TAU; star(c, 24, 19, 4 + 3 * max(0, sin(a)), (255, 250, 220), max(0, sin(a))); return c.out(28 * K)
@lru_cache(None)
def demon(t): # sits on each corner. Eyes glow, jaw moves, it drools blood
    c = Art(); w = t / N * TAU; b = .5 + .5 * sin(w); j = 1.6 * b; skin = (158, 26, 40)
    for k in (-1, 1):
        X = lambda *v: [32 + k * q if i % 2 == 0 else q for i, q in enumerate(v)]
        c.put(curve(*X(9, 22, 16, 19, 24, 14, 24, 6, 18, 2, 27, 2, 31, 10, 28, 21, 18, 28, 10, 28)), BONE, .7, 1.2)
        for p in ((17, 18.6, 20, 26), (22, 15, 27, 21.6), (24, 9, 30, 12)): c.flat(line(1, *X(*p)), (130, 104, 84), .8)
        c.put(poly(*X(16, 30, 29, 25, 25, 36, 16, 41)), skin, .5); c.put(poly(*X(18, 31.6, 26, 28.4, 23, 34.6, 18, 37.4)), (92, 10, 26), .3, 1, 0, 0)
    c.put(curve(32, 44, 21, 46, 23, 54 + j, 32, 60 + j, 41, 54 + j, 43, 46), (128, 18, 32), .5, 1.1); c.flat(curve(32, 43, 22, 45, 25, 51 + j, 32, 54 + j, 39, 51 + j, 42, 45), (30, 0, 8))
    for x in (26.5, 37.5): c.put(poly(x - 1.8, 53.4 + j, x + 1.8, 53.4 + j, x, 46.4 + j), BONE, .6, 1, .3, 0)
    c.put(curve(32, 14, 20, 18, 15, 29, 18, 40, 25, 47, 32, 45.6, 39, 47, 46, 40, 49, 29, 44, 18), skin, .7, 1.25)
    for x, l in ((24.6, 8), (28.6, 4.6), (32, 4), (35.4, 4.6), (39.4, 8)): c.put(poly(x - 1.9, 44, x + 1.9, 44, x, 45 + l), BONE, .6, 1, .4, .3)
    for k in (-1, 1):
        X = lambda *v: [32 + k * q if i % 2 == 0 else q for i, q in enumerate(v)]; m = poly(*X(3, 32.6, 13, 26.4, 12, 33, 6.4, 34.8)); c.flat(A.maximum_filter(m, size=7), (44, 0, 10)); c.glow(m, (255, 170, 30), 2, .6 + .4 * b); c.flat(m, (255, 232, 120)); c.flat(line(1.4, *X(8.4, 28.8, 8, 34)), (70, 0, 0)); c.put(line(3.4, *X(2.4, 29.4, 8, 25.6, 14.6, 22.4)), (120, 12, 30), .6, 1.1, .8); c.put(curve(*X(1.4, 37, 4.6, 36.6, 5.4, 40.4, 1.6, 40.6)), (196, 44, 56), .6, 1, .4, .2); c.flat(ell(32 + k * 3.2, 39.6, 1), (50, 0, 10))
    c.put(poly(29.6, 25, 32, 18, 34.4, 25, 32, 33), (196, 44, 56), .6, 1, 0, 0); f = t / N; c.put(np.maximum(line(1.5, 39.4, 50, 39.4, 53 + 3 * f), ell(39.4, 54 + 3.6 * f, 1.7, 2.3)), (200, 0, 18), 1, 1, .3, 0)
    return c.out(40 * K)
CORNER = {"unique": (knob, 28, 14, 218, True), "ultimate": (demon, 40, 20, 210, False)}

# ---- the scale: shown from the side of greed. lean -1 to 1, right side up
@lru_cache(None)
def scale(sk, t, lean=.8):
    u = sk == "unique"; c = Art(); w = t / N * TAU; m1, m2, gem = (GOLD, (255, 214, 120), RED) if u else ((104, 92, 112), BONE, (255, 30, 40)); a = -lean * .26 - .035 * sin(w); py = 15
    c.put(curve(13, 57, 14, 53.4, 32, 51.6, 50, 53.4, 51, 57, 32, 59.6), m1, .8, 1.2); c.put(curve(20, 52.6, 22, 49, 32, 47.6, 42, 49, 44, 52.6, 32, 54.4), m2, .9, 1.2); c.put(poly(29, 52, 30.6, 18, 33.4, 18, 35, 52), m1, .9, 1.2)
    for y, r in ((45.6, 4), (38, 3), (24, 3)): c.put(ell(32, y, r, r * .62), m2, .9, 1.1)
    P = lambda x, y: (32 + x * cos(a) - y * sin(a), py + x * sin(a) + y * cos(a)); pts = [v for i in range(21) for v in P(-21 + i * 2.1, 2.2 * sin(i / 20 * TAU * 1.0) * (-1 if i < 10 else 1) * .8 + 1.2 * cos(i / 20 * math.pi * 2))]; c.put(line(2.8, *pts), m1, 1, 1.3)
    for k in (-1, 1):
        x, y = P(k * 21.5, 1); c.put(ell(x, y, 2.3), m2, 1, 1.2); y2 = y + 19
        for s in (-1, 1):
            for i in range(8): q = i / 7; X, Yy = x + s * 8.4 * q, y + 2 + 16.4 * q; c.put(ring(X, Yy, 1.35, .62) if i % 2 else ell(X, Yy, .8, 1.2), m2 if u else STEEL, .8, 1, .25, 0)
        if k < 0: # heavy: what they give
            c.glow(ell(x, y2 - 2, 5), (255, 200, 90) if u else (255, 40, 40), 2, .7 + .3 * sin(w)); c.put(ell(x, y2 - 3, 4.6), (90, 150, 255) if u else (200, 20, 34), 1.3, 1.2); star(c, x - 1.4, y2 - 4.6, 2.4)
        else: coin(c, x, y2 - 1.4, 2.6)
        bowl = poly(*[v for i in range(17) for v in (x + 9.6 * cos(i / 16 * math.pi), y2 + 7.4 * sin(i / 16 * math.pi))]); c.put(bowl, m1, 1, 1.2); c.put(ell(x, y2, 9.8, 1.7), m2, .8, 1, .5, 0); c.flat(ell(x, y2 + .1, 8, .9), [v * .42 for v in m1])
    if u: c.put(ell(32, py, 4.2), m2, 1, 1.2); c.put(ell(32, py, 2.4), gem, 1.3, 1.2, .4, 0); c.put(poly(30.4, 11, 32, 4, 33.6, 11), m2, .9)
    return c.out(96 * K)
# ---- the one eye of Mephisto. lx, ly: where it looks, -1 to 1. shut: 0 open, 1 closed
@lru_cache(None)
def eye(lx, ly, shut=0.0, size=40, torn=True):
    c = Art(); o = 1 - shut
    if torn: # it looks through a hole in the paper
        R = random.Random(9); hole = poly(*[v for i in range(40) for v in (32 + (29 + R.uniform(-3, 2)) * cos(i / 40 * TAU), 32 + (18 + R.uniform(-2.4, 2.4)) * sin(i / 40 * TAU))]); c.glow(hole, (190, 0, 20), 1.6, .7); c.put(hole, (84, 52, 66), .5, 1, .6, 0); hole = poly(*[v for i in range(40) for v in (32 + (26.4 + R.uniform(-2.4, 1.4)) * cos(i / 40 * TAU), 32 + (15.6 + R.uniform(-2, 1.4)) * sin(i / 40 * TAU))]); c.flat(hole, (10, 0, 6))
    c.put(curve(5, 32, 15, 20, 32, 15.4, 49, 20, 59, 32, 49, 44, 32, 48, 15, 44), (116, 14, 30), .6, 1.1)
    U, D = 12.4 * o + .3, 11.4 * o + .3; op = curve(8.6, 32, 20, 32 - U * .78, 32, 32 - U, 44, 32 - U * .78, 55.4, 32, 44, 32 + D * .78, 32, 32 + D, 20, 32 + D * .78); b = Art(); b.put(op, (250, 226, 176), .5, .8, 0, 0, .5); R = random.Random(4)
    for i in range(16): # red veins
        a = R.uniform(0, TAU); x, y = 32 + 23 * cos(a), 32 + 13 * sin(a); p = [x, y]
        for s in range(4): x += (32 - x) * .16 + R.uniform(-1.5, 1.5); y += (32 - y) * .16 + R.uniform(-1.2, 1.2); p += [x, y]
        b.flat(line(.7, *p), (206, 30, 40), .7)
    x, y = 32 + lx * 11.5, 32 + ly * 4.6; b.flat(ell(x, y, 10.6), (70, 0, 10)); b.glow(ell(x, y, 8), (255, 60, 20), 1.4, .6); b.put(ell(x, y, 9.4), (232, 30, 30), .5, .7, 0, 0, .6)
    for i in range(26): a = i / 26 * TAU; b.flat(line(.7, x + 3.6 * cos(a), y + 3.6 * sin(a), x + 8.8 * cos(a), y + 8.8 * sin(a)), (255, 170, 50) if i % 2 else (110, 0, 14), .8)
    b.flat(curve(x, y - 9, x - 2.7, y, x, y + 9, x + 2.7, y), (8, 0, 4)); b.flat(ell(x - 3.6, y - 4, 2.2, 1.7), (255, 255, 255)); b.flat(ell(x + 3.6, y + 4, 1), (255, 220, 200), .8)
    sh = np.clip(np.roll(1 - op, 22, 0), 0, 1); c.over(op, b.rgb); c.over(blur(sh, 5) * op * .75, (40, 0, 8)); c.put(np.clip(A.maximum_filter(op, size=9) - op, 0, 1), (70, 6, 18), .6, 1, 0, 0)
    return c.out(size * K)

# ---- wax seal under a signed deal
@lru_cache(None)
def stamp(sk, t):
    w = t / N * TAU; c = A.seal("stamp", sk == "ultimate", w)
    if sk == "ultimate": skull(c, 32, 33, 1.15, (206, 30, 44), (255, 200, 60), .6 + .4 * sin(w))
    else: # an open mouth with a silver tongue
        c.put(curve(13, 29, 21, 22, 27, 20, 32, 22.4, 37, 20, 43, 22, 51, 29, 44, 38, 32, 41, 20, 38), (226, 56, 66), .8, 1.1); c.flat(curve(17, 29, 24, 26, 32, 27, 40, 26, 47, 29, 41, 34, 32, 36, 23, 34), (60, 0, 12)); c.put(rbox(23, 26.4, 41, 29, 1), (250, 246, 236), .4, 1, 0, 0); c.put(curve(25.6, 32, 32, 30.6, 38.4, 32, 39, 43, 32, 50, 25, 43), STEEL, 1.2, 1.2); c.flat(line(1, 32, 34, 32, 44), (104, 116, 140))
    return c.out(34 * K)

# ---- blood: thick drops run down, two of them out of the claw marks
DRIP = [(33, 15, 96, 1.9, 0), (40, 14, 30, 1.5, .45), (58, 15, 19, 1.5, .2), (71, 15, 12, 1.2, .7), (342, 46, 50, 1.4, .3), (348, 18, 150, 2, .6), (354, 15, 70, 1.5, .1), (44, 206, 12, 1.3, .5), (330, 16, 17, 1.4, .85)]
@lru_cache(None)
def blood(t):
    def f(d):
        for x, y, l, r, o in DRIP:
            p = (t / N + o) % 1; q = y + 4 + l * p ** 1.5; d.line([x * K, y * K, x * K, (y + l * .9) * K], fill=150, width=round(r * .7 * K)); d.line([x * K, y * K, x * K, q * K], fill=255, width=round(r * 1.15 * K)); s = r * (1 + .5 * sin(math.pi * p)); d.ellipse([(x - r * 1.4) * K, (y - r * .9) * K, (x + r * 1.4) * K, (y + r * .9) * K], fill=255); d.ellipse([(x - s) * K, (q - s * 1.1) * K, (x + s) * K, (q + s * 1.5) * K], fill=255); d.polygon([(x - s * .8) * K, q * K, (x + s * .8) * K, q * K, x * K, (q - s * 3) * K], fill=255)
    return relief(big(f), (196, 4, 22), shine=1, depth=.8, edge=.5, shadow=0)
@lru_cache(None)
def claw_glow(t): m = np.clip(blur(CUT, 6) * 1.6, 0, 1) * (.35 + .35 * sin(t / N * TAU)); return Image.fromarray(np.dstack([np.full(m.shape, 255), np.full(m.shape, 30), np.full(m.shape, 30), m * 255]).astype(np.uint8), "RGBA")
@lru_cache(None)
def icon(n, t, sk=""): s = Image.open(I + n + ("_mephisto" if sk == "ultimate" and n in A.DEALS[:4] else "") + ".png").convert("RGBA"); z = s.width; return s.crop((0, z * t, z, z * t + z)).resize((30 * K, 30 * K), Image.LANCZOS)

# ---- one page without the moving things
def spots(sk, page, tab):
    if page != "skills": return []
    names = (UTAB if sk == "unique" else TABS)[tab]; gap = 42; x0 = 124; return [(n, x0 + gap * (i % 5), (62 if sk == "unique" else 65) + 41 * (i // 5)) for i, n in enumerate(names)]
@lru_cache(None)
def still(sk, page, tab, pressed, signed):
    c = SK[sk]; u = sk == "unique"; im = Image.new("RGBA", (W * K, H * K), (0, 0, 0, 0)); im.alpha_composite(paper(sk)); txt = []
    if not u: back = Image.new("RGBA", im.size, (0, 0, 0, 0)); back.paste((70, 0, 10, 255), (0, 0), Image.fromarray((CUT * 255).astype(np.uint8))); back.alpha_composite(im); im = back
    T = lambda x, y, s, z=8, b=False, col=None, an="la": txt.append((x, y, s, z, b, col or c["ink"], an)); raised = []
    R = lambda m, col, **o: stick(im, relief(m, col, **o))
    def box(x, y, x2, y2): # sunk field with a raised frame
        s = Image.new("RGBA", im.size, (0, 0, 0, 0)); ImageDraw.Draw(s).rounded_rectangle([x * K, y * K, x2 * K, y2 * K], 3 * K, fill=c["tint"]); im.alpha_composite(s)
        R(big(lambda d: [d.rounded_rectangle([x * K, y * K, x2 * K, y2 * K], 3 * K, outline=255, width=round(1.8 * K))] + [d.ellipse([(a - 2.4) * K, (b - 2.4) * K, (a + 2.4) * K, (b + 2.4) * K], fill=255) for a in (x + 1, x2 - 1) for b in (y + 1, y2 - 1)]), c["trim"], shine=.8, edge=.5, shadow=0)
    def button(x, y, x2, y2, s, z, col, down=0, b=True): R(big(lambda d: d.rounded_rectangle([x * K, (y + down) * K, x2 * K, (y2 + down) * K], 4 * K, fill=255)), c["trim"] if u else (90, 70, 84), shine=.8, edge=.6, shadow=0, cast=not down); R(big(lambda d: d.rounded_rectangle([(x + 1.5) * K, (y + down + 1.5) * K, (x2 - 1.5) * K, (y2 + down - 1.5) * K], 3 * K, fill=255)), col, shine=.5, edge=0, shadow=0, cast=False); T((x + x2) / 2, (y + y2) / 2 + down, s, z, b, (255, 240, 214), "mm")
    title = lambda s, z, y, col: R(big(lambda d: d.text((W / 2 * K, y * K), s, font=font(z * K, True), fill=255, anchor="mm")), col, shine=.9, depth=1.1, edge=.7, shadow=0)
    if u: title("Silver Tongue", 17, 25, (206, 30, 38))
    else: title("MEPHISTO", 18, 21.5, (255, 226, 188)); title("Maestro of Bargains", 9, 35, (255, 92, 84))
    ty = 37.6 if u else 42.6; R(big(lambda d: [d.rectangle([72 * K, (ty - .8) * K, (W - 72) * K, (ty + .8) * K], fill=255)] + [d.polygon([x * K, (ty - 3.6) * K, (x + 3.6) * K, ty * K, x * K, (ty + 3.6) * K, (x - 3.6) * K, ty * K], fill=255) for x in (72, W - 72)]), c["trim"], shine=.9, edge=.5, shadow=0)
    if page == "skills":
        for i, n in enumerate(UTAB if u else TABS): button(46, 50 + i * 21, 88, 66 + i * 21, n, 7.4, c["accent"] if n == tab else (150, 112, 70) if u else (58, 40, 56))
        if tab == "Deals": # the rest of the fields: skills that came out of deals, used from here
            for i in range(len(spots(sk, page, tab)), 10):
                if i == 4: continue
                x, y = 124 + 42 * (i % 5), (62 if u else 65) + 41 * (i // 5); R(big(lambda d: d.ellipse([(x - 13) * K, (y - 13) * K, (x + 13) * K, (y + 13) * K], outline=255, width=round(1.6 * K))), c["trim"], shine=.6, edge=.5, shadow=0); T(x, y, "+", 9, False, c["soft"], "mm")
            T(208, 124 if u else 127, "Skills you got out of deals", 5.6, False, None, "mm")
        for n, x, y in spots(sk, page, tab): T(x, y + 19.6, LAB[n], 5.4, False, None, "mm")
        box(50, 143, W - 50, 191); h = INFO[tab][:3]; T(60, 148, h[0], 9, True); T(60, 161, h[1], 7); T(60, 172, h[2], 7)
        if tab == "Deals": T(60, 197, "Deals  7 of 50" if u else "Deals  31 of 200", 7, True); T(144, 197, "Power from deals  74 %" if u else "Power from deals  242 %", 7, False)
        else:
            T(60, 197, "Magicule", 7, True); full, half = [big(lambda d, e=e: d.rounded_rectangle([104 * K, 198 * K, e * K, 205 * K], 3 * K, fill=255)) for e in (204, 104 + (62 if u else 81))]; R(full, (150, 116, 74) if u else (52, 32, 46), shine=.2, edge=.6, shadow=0, cast=False); R(half, (70, 150, 226), shine=1, edge=0, shadow=0, cast=False)
        T(W - 56, 197, "Voice   ?" if u else "Always on   Voice   ?", 6.2, True, None, "ra")
    elif page == "passives":
        P = [(60 + 128 * (i % 2), 56 + 17 * (i // 2)) for i in range(16)]; R(big(lambda d: [d.ellipse([(x - 3.6) * K, (y - 3.6) * K, (x + 3.6) * K, (y + 3.6) * K], fill=255) for x, y in P]), c["accent"], shine=1.2, edge=.5, shadow=0)
        for (x, y), n in zip(P, PASS): T(x + 9, y, n, 7.8, True, None, "lm")
        T(W / 2, 197, "Always on. They need no slot and cost nothing.", 7, False, None, "mm")
    elif page == "list":
        T(W / 2, 53, "Contract Book", 9, True, None, "mm"); box(46, 60, W - 46, 190)
        for i, (a, b2, st, bt, on) in enumerate((("Spearhead for health", "Flex", "running, 6 days left", "End", 1), ("Guard my house", "Robin", "running, 12 of 20 minutes", "End", 1), ("Iron for a name", "Lina", "book not signed yet", "Take back", 0), ("Aura for diamonds", "anybody", "kept", "Write again", 0), ("Two swords", "Tom", "broken by Tom", "Write again", 0))):
            y = 76 + i * 24; T(56, y - 4, a, 7.6, True, None, "lm"); T(56, y + 5.4, "with " + b2 + ", " + st, 6, False, None, "lm"); button(W - 112, y - 8, W - 54, y + 7, bt, 6.4, c["accent"] if on else (150, 112, 70) if u else (58, 40, 56))
            if i < 4: R(big(lambda d: d.rectangle([56 * K, (y + 11.6) * K, (W - 56) * K, (y + 12.2) * K], fill=255)), c["soft"], shine=.2, edge=0, shadow=0, cast=False)
        T(W / 2, 199, "Only deals with a way out, or when both say yes, can be ended.", 6.4, False, None, "mm")
    else:
        for x, h, r in ((46, "They give", ["Spearhead (Unique)", "for ever"]), (W - 134, "They get", ["5 % health", "for 10 days"])): box(x, 47, x + 88, 143); T(x + 44, 56, h, 8, True, None, "mm"); T(x + 8, 68, r[0], 6.8, True); T(x + 8, 78, r[1], 6.4); button(x + 8, 123, x + 80, 137, "+ add", 7, c["accent"])
        T(W / 2, 139, "They are being robbed!", 6.6, True, c["accent"] if u else (255, 84, 84), "mm")
        for i, (s, on) in enumerate((("Time limit", 1), ("No violence", 1), ("Way out", 0), ("One time", 0))):
            x = 50 + i * 74; R(big(lambda d: d.rounded_rectangle([x * K, 152 * K, (x + 9) * K, 161 * K], 1.5 * K, outline=255, width=round(1.5 * K))), c["trim"], shine=.8, edge=.4, shadow=0); T(x + 14, 156.5, s, 7, False, None, "lm")
            if on: R(big(lambda d: [d.line([(x + 2.6) * K, (156.5 + q * 1.9) * K, (x + 6.4) * K, (156.5 - q * 1.9) * K], fill=255, width=round(1.5 * K)) for q in (-1, 1)]), (226, 24, 40), shine=.8, edge=.3, shadow=0, cast=False)
        T(W / 2, 169.5, "Flex gives you Spearhead for ever. You give Flex 5 % health for 10 days.", 6.8, False, None, "mm"); T(50, 200, "You", 6); button(186, 178, 250, 193, "Fine print", 6.6, (150, 112, 70) if u else (58, 40, 56)); T(186, 200, "Hand the book to Flex. Flex signs in it." if signed else "Your name goes in first.", 6)
        R(big(lambda d: [d.rectangle([a * K, 198 * K, b * K, 198.8 * K], fill=255) for a, b in ((50, 168),)]), c["soft"], shine=.3, edge=0, shadow=0, cast=False)
        if not signed: button(60, 177, 154, 195, "Write the book", 9, c["accent"], pressed)
    d = ImageDraw.Draw(im)
    for x, y, s, z, b, col, an in txt: f = font(z * K, b); hi = sum(col) < 330; d.text((x * K + 1, y * K + 1.5), s, font=f, fill=(255, 238, 196, 120) if hi else (0, 0, 0, 200), anchor=an); d.text((x * K, y * K), s, font=f, fill=col, anchor=an)
    return im
def look_at(mx, my, ex, ey): dx, dy = mx - ex, my - ey; l = max(1, math.hypot(dx, dy) / 70); q = lambda v: round(max(-1, min(1, v / 70 / l * min(1, l))) * 6) / 6; l = math.hypot(dx, dy) or 1; k = min(1, l / 60); r = lambda v: round(v / l * k * 6) / 6; return r(dx), r(dy)
@lru_cache(None)
def bookpic(sk, t, signed): return A.book_item(sk == "ultimate", signed, t).resize((38 * K, 38 * K), 0)
# ---- the contract itself: what the other one sees when he opens the book
@lru_cache(None)
def open_book(sk):
    u = sk == "unique"; im = Image.new("RGBA", (W * K, H * K), (0, 0, 0, 0)); R = lambda f, col, **o: stick(im, relief(big(f), col, **o)); cov, met = ((116, 66, 34), GOLD) if u else ((58, 18, 32), (150, 40, 54))
    R(lambda d: d.rounded_rectangle([20 * K, 12 * K, (W - 20) * K, (H - 10) * K], 5 * K, fill=255), cov, shine=.5, edge=.8, shadow=0); R(lambda d: d.rounded_rectangle([23 * K, 15 * K, (W - 23) * K, (H - 13) * K], 4 * K, outline=255, width=round(1.4 * K)), met, shine=.9, edge=.4, shadow=0)
    r = np.random.default_rng(3); n = lambda s: (lambda a: (a - a.mean()) / a.std())(blur(r.standard_normal((H * K, W * K)).astype(np.float32), s)); X = np.arange(W * K, dtype=np.float32) / K; mid = W / 2
    for k in range(4, -1, -1): # a pile of pages, the top one bends into the middle
        m = big(lambda d: d.polygon([v * K for i in range(61) for x in (28 - k * .9 + (W - 56 + k * 1.8) * i / 60,) for v in (x, 19 - 4.2 * math.exp(-((abs(x - mid) - 46) / 60) ** 2) + 5.5 * math.exp(-((x - mid) / 9) ** 2) + k * .5)] + [v * K for i in range(60, -1, -1) for x in (28 - k * .9 + (W - 56 + k * 1.8) * i / 60,) for v in (x, H - 22 - 3.4 * math.exp(-((abs(x - mid) - 46) / 60) ** 2) + 5 * math.exp(-((x - mid) / 9) ** 2) + k * 1.1)], fill=255))
        base = np.array((238, 220, 176) if u else (52, 34, 48), np.float32) * (1 - .07 * k); dist = np.abs(X - mid); sh = 1 - .55 * np.exp(-(dist / 9) ** 2) + .1 * np.exp(-((dist - 46) / 26) ** 2) - .16 * np.clip((dist - 130) / 36, 0, 1); h = n(9) * .5 + n(1.2) * .09; gy, gx = np.gradient(h); c = base * (sh[None, :, None]) * (1 + ((gx + gy) * (.6 if u else 1.3))[..., None]) * (1 + n(26)[..., None] * .035); e = np.clip(blur(m, 7) * 2 - 1, 0, 1)[..., None]; c = c * (.72 + .28 * e) if u else c * (.5 + .5 * e)
        rim = np.clip(m - np.roll(m, (2, 1), (0, 1)), 0, 1)[..., None]; c = c + rim * 46; im.alpha_composite(Image.fromarray(np.dstack([np.clip(c, 0, 255), m * 255]).astype(np.uint8), "RGBA"))
    for x in (24, W - 24):
        for y in (16, H - 14): k, j = (1 if x < mid else -1), (1 if y < 90 else -1); R(lambda d: d.polygon([v * K for v in (x - 4 * k, y - 4 * j, x + 14 * k, y - 4 * j, x - 4 * k, y + 14 * j)], fill=255), met, shine=1, edge=.6, shadow=0)
    return im
def book_screen(sk, t, signed=False, pressed=False, mouse=None, shut=0.0):
    c = SK[sk]; u = sk == "unique"; w = t / N * TAU; ink, red = c["ink"], c["accent"] if u else (255, 84, 84); im = Image.new("RGBA", (W * K, H * K), (24, 26, 34, 255) if u else (10, 5, 12, 255))
    if not u: g = Image.new("RGBA", im.size, (0, 0, 0, 0)); ImageDraw.Draw(g).ellipse([60, 60, W * K - 60, H * K - 60], fill=(150, 0, 20, 90 + int(30 * sin(w)))); im.alpha_composite(g.filter(ImageFilter.GaussianBlur(60)))
    sh = Image.new("RGBA", im.size, (0, 0, 0, 0)); sh.paste((0, 0, 0, 190), (9, 15), open_book(sk).getchannel("A")); im.alpha_composite(sh.filter(ImageFilter.GaussianBlur(9))); im.alpha_composite(open_book(sk)); im.alpha_composite(book_text(sk, signed, pressed)); pic = lambda s, x, y: im.alpha_composite(s, (round(x * K - s.width / 2), round(y * K - s.height / 2)))
    pic(scale(sk, t).resize((62 * K, 62 * K), Image.LANCZOS), 110, 164)
    if signed:
        f = font(14 * K, sign=True); nm = "Flex"; d = ImageDraw.Draw(im); d.text((213 * K, 187 * K), nm, font=f, fill=ink if u else (255, 84, 84), anchor="ls"); pic(stamp(sk, t), 322, 176)
    if not u:
        for x in (22, W - 22):
            for y in (16, H - 15): s = demon(t); im.alpha_composite(s, (max(0, min(im.width - s.width, round(x * K - s.width / 2))), max(0, min(im.height - s.height, round(y * K - s.height / 2)))))
        mx, my = mouse or (250, 190); pic(eye(*look_at(mx, my, W / 2, 20), shut, 34, True), W / 2, 20)
    if mouse: d = ImageDraw.Draw(im); d.polygon([(mouse[0] + a) * K if i % 2 == 0 else (mouse[1] + a) * K for i, a in enumerate((0, 0, 0, 12, 2.8, 9.4, 5, 14, 7, 13, 4.8, 8.6, 8.6, 8.6))], fill=(255, 255, 255), outline=(0, 0, 0), width=3)
    return im.convert("RGB")
@lru_cache(None)
def book_text(sk, signed, pressed):
    c = SK[sk]; u = sk == "unique"; ink, red = c["ink"], c["accent"] if u else (255, 96, 92); im = Image.new("RGBA", (W * K, H * K), (0, 0, 0, 0)); txt = []; T = lambda x, y, s, z=7, b=False, col=None, an="lm": txt.append((x, y, s, z, b, col or ink, an)); R = lambda m, col, **o: stick(im, relief(m, col, **o)); rule = lambda a, b, y: R(big(lambda d: d.rectangle([a * K, y * K, b * K, (y + .7) * K], fill=255)), c["trim"], shine=.5, edge=0, shadow=0, cast=False)
    def button(x, y, x2, y2, s, z, col, down=0): R(big(lambda d: d.rounded_rectangle([x * K, (y + down) * K, x2 * K, (y2 + down) * K], 4 * K, fill=255)), c["trim"] if u else (90, 70, 84), shine=.8, edge=.6, shadow=0, cast=not down); R(big(lambda d: d.rounded_rectangle([(x + 1.5) * K, (y + down + 1.5) * K, (x2 - 1.5) * K, (y2 + down - 1.5) * K], 3 * K, fill=255)), col, shine=.5, edge=0, shadow=0, cast=False); T((x + x2) / 2, (y + y2) / 2 + down, s, z, True, (255, 240, 214), "mm")
    T(110, 34, "Spearhead for health", 9.4, True, red, "mm"); T(110, 45, "a deal of Rimuru Tempest", 6.6, False, None, "mm"); rule(46, 174, 52)
    T(48, 63, "You give", 8, True); T(48, 75, "Spearhead  (Unique), for ever", 7); T(48, 92, "You get", 8, True); T(48, 104, "5 % of Rimuru's health, for 10 days", 7); rule(46, 174, 114); T(110, 126, "You are being robbed!", 7.6, True, red, "mm"); T(110, 203, "1 of 2", 5.6, False, None, "mm")
    T(212, 34, "Rules", 8, True); T(212, 46, "No fighting between you two.", 7); T(212, 57, "Ends after 10 days.", 7); T(212, 68, "No way out before that.", 7); rule(210, 338, 77); T(212, 87, "Small print", 8, True)
    for i, l in enumerate(("If you break this deal, they keep Spearhead", "and you have a debt of 60,000 magicule.", "First: one warning and 5 minutes.")): T(212, 98 + i * 9, l, 5.8)
    rule(210, 338, 124); T(212, 133, "Signed by", 6); n = font(13 * K, sign=True); ImageDraw.Draw(im).text((213 * K, 151 * K), "Rimuru Tempest", font=n, fill=ink, anchor="ls"); rule(210, 290, 153)
    if signed: rule(210, 290, 189); T(212, 196, "Signed. The goods have changed hands.", 5.8)
    else: button(210, 164, 282, 184, "Sign", 9.4, c["accent"], pressed); button(288, 166, 338, 182, "Refuse", 7.4, (150, 112, 70) if u else (58, 40, 56)); T(212, 194, "Your name is written in for you.", 5.8)
    T(274, 203, "2 of 2", 5.6, False, None, "mm"); d = ImageDraw.Draw(im)
    for x, y, s, z, b, col, an in txt: f = font(z * K, b); hi = sum(col) < 330; d.text((x * K + 1, y * K + 1.5), s, font=f, fill=(255, 244, 210, 120) if hi else (0, 0, 0, 200), anchor=an); d.text((x * K, y * K), s, font=f, fill=col, anchor=an)
    return im
def screen(sk, page, t, tab="Deals", mouse=None, shut=0.0):
    u = sk == "unique"; c = SK[sk]; w = t / N * TAU; mid = W * K // 2; signed = page == "deal" and t > 3; mx, my = mouse or (150, 120); im = Image.new("RGBA", (W * K, H * K), (24, 26, 34, 255) if u else (10, 5, 12, 255))
    if not u: g = Image.new("RGBA", im.size, (0, 0, 0, 0)); ImageDraw.Draw(g).ellipse([60, 60, W * K - 60, H * K - 60], fill=(150, 0, 20, 70 + int(30 * sin(w)))); im.alpha_composite(g.filter(ImageFilter.GaussianBlur(60)))
    full = still(sk, page, tab if page == "skills" else "", 1 if page == "deal" and t == 3 else 0, signed).copy(); pic = lambda s, x, y: full.alpha_composite(s, (round(x * K - s.width / 2), round(y * K - s.height / 2)))
    if not u: full.alpha_composite(claw_glow(t))
    S = spots(sk, page, tab)
    for i, (n, x, y) in enumerate(S):
        if i == INFO[tab][3]: g = Image.new("RGBA", (54 * K, 54 * K), (0, 0, 0, 0)); ImageDraw.Draw(g).ellipse([10 * K, 10 * K, 44 * K, 44 * K], fill=c["glow"] + (int(150 + 70 * sin(w)),)); pic(g.filter(ImageFilter.GaussianBlur(10)), x, y)
        pic(icon(n, t, sk), x, y)
    if page == "deal":
        pic(scale(sk, t), W / 2, 89)
        if signed:
            f = font(15 * K, sign=True); nm = "Rimuru Tempest"; q = 56 * K + int((ImageDraw.Draw(full).textlength(nm, font=f) + 30) * min(1, (t - 3) / 6)); la = Image.new("RGBA", im.size, (0, 0, 0, 0)); ImageDraw.Draw(la).text((56 * K, 196 * K), nm, font=f, fill=c["ink"] if u else (255, 84, 84), anchor="ls"); full.alpha_composite(la.crop((0, 0, q, im.height)))
        if t >= 9: q = bookpic(sk, t, False); g = Image.new("RGBA", (70 * K, 70 * K), (0, 0, 0, 0)); ImageDraw.Draw(g).ellipse([18 * K, 18 * K, 52 * K, 52 * K], fill=c["glow"] + (150,)); pic(g.filter(ImageFilter.GaussianBlur(14)), W - 62, 182); pic(q, W - 62, 182 - 2 * sin(w))
    if not u:
        ex, ey, z = (W / 2, 64, 30) if page == "deal" else (292, 52, 26) if page == "list" else (335, 95, 46); pic(eye(*look_at(mx, my, ex, ey), shut, z, page != "deal"), ex, ey); b = blood(t); full.alpha_composite(b[0], b[1])
    half = int((W / 2 - 19) * K); cut = full.crop((mid - half, 0, mid + half, H * K))
    sh = Image.new("RGBA", im.size, (0, 0, 0, 0)); sh.paste((0, 0, 0, 190), (mid - half + 8, 14), cut.getchannel("A")); im.alpha_composite(sh.filter(ImageFilter.GaussianBlur(9))); im.alpha_composite(cut, (mid - half, 0))
    f, z, y1, y2, flip = CORNER[sk]; s = f(t)
    for x in (mid - half, mid + half):
        sh = Image.new("RGBA", im.size, (0, 0, 0, 0)); sh.paste((0, 0, 0, 170), (x - 13 * K + 9, 8), rod(sk).getchannel("A")); im.alpha_composite(sh.filter(ImageFilter.GaussianBlur(7))); im.alpha_composite(rod(sk), (max(0, x - 13 * K), 0))
        for y in (y1, y2): q = s.transpose(Image.FLIP_TOP_BOTTOM) if flip and y == y2 else s; px, py = x - q.width // 2, y * K - q.height // 2; im.alpha_composite(q, (max(0, px), max(0, py)), (max(0, -px), max(0, -py)))
    if mouse and not u: d = ImageDraw.Draw(im); d.polygon([(mx + a) * K if i % 2 == 0 else (my + a) * K for i, a in enumerate((0, 0, 0, 12, 2.8, 9.4, 5, 14, 7, 13, 4.8, 8.6, 8.6, 8.6))], fill=(255, 255, 255), outline=(0, 0, 0), width=3)
    return im.convert("RGB")
def gif(sk, f): # story: make a deal, the book, the other one signs, then the extras
    fr, du = [], []; u = sk == "unique"; put = lambda im, ms: (fr.append(im), du.append(ms)); add = lambda *a, ms=120, **k: put(screen(sk, *a, **k), ms); way = lambda p: (192 + 130 * cos(p * TAU), 112 + 62 * sin(p * TAU))
    for t in range(N): add("skills", t, mouse=None if u else way(t / 24))
    for i, t in enumerate([0, 1, 1, 2] + list(range(3, N)) + [11] * 5): add("deal", t, mouse=None if u else (270 - 160 * min(1, i / 4), 80 + 106 * min(1, i / 4)), ms=170)
    for i in range(N): k = min(1, i / 8); put(book_screen(sk, i, mouse=(150 + 96 * k, 90 + 86 * k), pressed=i == N - 1), 170)
    for i in range(N): put(book_screen(sk, i, True, mouse=(246, 176 + i)), 150)
    for j, tab in enumerate(["Tricks"] if u else ["War", "Law", "Stage"]): [add("skills", t, tab=tab, mouse=None if u else way((j * N + t) / 36 + .5), shut=1.0 if j == 1 and t == 6 else .5 if j == 1 and t in (5, 7) else 0.0, ms=130) for t in range(0, N, 1 if u else 2)]
    names = [n for q in (UTAB if u else TABS).values() for n in q]; pal = Image.new("RGB", (640, 387 * 2 + 400)); pal.paste(fr[12].resize((640, 387)), (0, 0)); pal.paste(fr[-1].resize((640, 387)), (0, 387)) # the small icons get their own share of the colours
    for i, n in enumerate(names * 2): q = icon(n, 3, sk).convert("RGBA").resize((56, 56)); pal.paste(q, (i % 11 * 58, 780 + i // 11 * 58), q)
    pal = pal.quantize(208, kmeans=2); fr = [x.resize((640, 387), Image.LANCZOS).quantize(palette=pal, dither=Image.Dither.NONE) for x in fr]; fr[0].save(f, save_all=True, append_images=fr[1:], duration=du, loop=0)
def drip(): # the head of one blood drop. The trail above it is the top row, stretched
    c = Art(); c.put(np.maximum(line(13, 32, -8, 32, 30), curve(32, 12, 22, 34, 20, 46, 32, 58, 44, 46, 42, 34)), (196, 4, 22), 1, 1.1); return c.out(8 * K)
def strip(f, s): s = list(s); im = Image.new("RGBA", (s[0].width, s[0].height * len(s))); [im.paste(x, (0, x.height * i)) for i, x in enumerate(s)]; im.save(G + f + ".png", optimize=True)
def gui(): # the parts for the mod. Strips have 12 frames below each other
    os.makedirs(G, exist_ok=True)
    for sk in SK: paper(sk).save(G + f"paper_{sk}.png", optimize=True); rod(sk).save(G + f"rod_{sk}.png", optimize=True); strip(f"scale_{sk}", (scale(sk, t) for t in range(N))); strip(f"stamp_{sk}", (stamp(sk, t) for t in range(N)))
    [open_book(q).save(G + f"book_{q}.png", optimize=True) for q in SK]; strip("knob", (knob(t) for t in range(N))); drip().save(G + "drip.png"); strip("demon", (demon(t) for t in range(N))); strip("claw_glow", [claw_glow(0)])
    strip("eye", (eye(x / 2, y / 2) for y in range(-2, 3) for x in range(-2, 3))); strip("eye_lid", (eye(0, 0, s) for s in (.35, .7, 1.0)))
if __name__ == "__main__":
    what = sys.argv[1:] or ["gui", "pictures"]; os.makedirs("images", exist_ok=True)
    if "gui" in what: gui()
    if "pictures" in what:
        for sk, tabs in (("unique", UTAB), ("ultimate", TABS)):
            for q in tabs: screen(sk, "skills", 3, tab=q).save(f"images/screen_{sk}_{q.lower()}.jpg", quality=90)
            screen(sk, "deal", 0).save(f"images/screen_{sk}_make.jpg", quality=90); screen(sk, "deal", 11).save(f"images/screen_{sk}_made.jpg", quality=90); screen(sk, "list", 3).save(f"images/screen_{sk}_list.jpg", quality=90); book_screen(sk, 3).save(f"images/book_{sk}.jpg", quality=90); book_screen(sk, 3, True).save(f"images/book_{sk}_signed.jpg", quality=90); gif(sk, f"images/scroll_{sk}.gif")
        screen("ultimate", "passives", 3).save("images/screen_ultimate_passives.jpg", quality=90)
