"""The picture behind the Black Cat chapter of the quest book, and the icons of her six ranks. Painted from nothing by this script; the tiger of stars is the one of her Celestial Roar (the same points as vfx/client/flow/CelestialRoar.java).
The places of the quests (in cells of the book) come from tools/quests/spec_q_blackcat.py, so the bolt always runs through the ranks and the sword under the bond.
usage: python tools/fran_race/gen_quest_page.py [OUT_DIR]   (writes black_cat.png and black_cat_1..6.png; default: the textures of the mod)"""
import math, os, sys
import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFilter
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [HERE, os.path.join(HERE, "..", "quests")]
from gen_icon import K, Pen, bolt
from gen_skill_icons import GOLD, LIT, FUR, DARK, VIO, shine, tiger
from spec_q_blackcat import AT, FORKS, IMAGE_CELLS
CELL, Q = 126, 2                                                                # pixels of one cell in the finished picture; painted twice as large
X0, Y0, X1, Y1 = IMAGE_CELLS
W, H = round((X1 - X0) * CELL), round((Y1 - Y0) * CELL)
rng = np.random.default_rng(6)
def at(x, y): return ((x - X0) * CELL * Q, (y - Y0) * CELL * Q)
def noise(fx, fy, seed, octaves=5):
    r = np.random.default_rng(seed); out = np.zeros((H * Q // 2, W * Q // 2), np.float32); a = 1; s = 0
    for _ in range(octaves):
        g = Image.fromarray(r.random((max(2, int(fy)) + 3, max(2, int(fx)) + 3)).astype(np.float32)); out += a * np.asarray(g.resize((W * Q // 2, H * Q // 2), Image.BICUBIC)); s += a; a *= .5; fx *= 2; fy *= 2
    return np.clip(np.asarray(Image.fromarray(out / s).resize((W * Q, H * Q), Image.BILINEAR)), 0, 1)
def step(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)
def curve(pts, closed=True, n=10):                                              # soft through all points
    m = len(pts); out = []
    for i in range(m if closed else m - 1):
        a, b, c, d = (pts[(i + k) % m] if closed else pts[min(m - 1, max(0, i + k))] for k in (-1, 0, 1, 2))
        for j in range(n):
            t = j / n; out.append(tuple(b[k] + .5 * t * (c[k] - a[k] + t * (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k] + t * (3 * (b[k] - c[k]) + d[k] - a[k]))) for k in (0, 1)))
    return out if closed else out + [pts[-1]]
class Sheet:                                                                    # colour in 0..1 and light can go over 1 before the end
    def __init__(s): s.a = np.zeros((H * Q, W * Q, 3), np.float32)
    def mask(s, draw, blur=0):
        m = Image.new("L", (W * Q, H * Q)); draw(ImageDraw.Draw(m)); return np.asarray(m.filter(ImageFilter.GaussianBlur(blur)) if blur else m, np.float32) / 255
    def paint(s, m, c, k=1.): s.a += (np.asarray(c, np.float32) / 255 - s.a) * (m * k)[..., None]
    def light(s, m, c, k=1.): s.a += (m * k)[..., None] * (np.asarray(c, np.float32) / 255)
    def glow(s, m, c, r, k): s.light(np.asarray(Image.fromarray((m * 255).astype(np.uint8)).resize((W // 2, H // 2), Image.BOX).filter(ImageFilter.GaussianBlur(r / 4)).resize((W * Q, H * Q), Image.BICUBIC), np.float32) / 255, c, k)
def jag(a, b, amp, seed, deep=5):                                               # the way of a flash from a to b
    r = np.random.default_rng(seed); p = [a, b]
    for d in range(deep):
        q = [p[0]]
        for u, v in zip(p, p[1:]):
            dx, dy = v[0] - u[0], v[1] - u[1]; o = (r.random() - .5) * amp * .62 ** d; q += [((u[0] + v[0]) / 2 - dy * o, (u[1] + v[1]) / 2 + dx * o), v]
        p = q
    return p
def ribbon(p, w0, w1, seed=0, sharp=True):                                      # a stroke that gets thinner, with uneven edges
    r = np.random.default_rng(seed); L, R = [], []; n = len(p) - 1
    for i, (x, y) in enumerate(p):
        a, b = p[max(0, i - 1)], p[min(n, i + 1)]; dx, dy = b[0] - a[0], b[1] - a[1]; l = math.hypot(dx, dy) or 1; w = (w0 + (w1 - w0) * i / n) * (.72 + .56 * r.random() if sharp else 1) * (min(1, i / 3 + .15) if sharp else 1)
        L.append((x - dy / l * w, y + dx / l * w)); R.append((x + dy / l * w, y - dx / l * w))
    return L + R[::-1]
def flash(s, p, w0, w1, seed, heat=1., halo=1.):                                 # her lightning: black heart, white rim, violet round it
    f = lambda k: s.mask(lambda d: d.polygon(ribbon(p, w0 * k, w1 * k, seed), fill=255), 1)
    a = f(1.9); s.glow(a, (118, 60, 255), 130, .85 * halo); s.glow(a, (150, 84, 255), 34, .75 * halo); s.paint(a, (134, 72, 240), .9 * heat); s.paint(f(1.32), (240, 226, 255), heat); s.paint(f(.86), (9, 5, 18))
def star(s, x, y, r, k=1., c=(236, 222, 255)):
    def d(q):
        for a in range(4):
            u, v = math.cos(a * math.pi / 2), math.sin(a * math.pi / 2); q.polygon([(x + u * r, y + v * r), (x - v * r * .09, y + u * r * .09), (x + v * r * .09, y - u * r * .09)], fill=255)
        q.ellipse((x - r * .16, y - r * .16, x + r * .16, y + r * .16), fill=255)
    m = s.mask(d, .8); s.light(m, c, k); return m

def page():
    s = Sheet(); yy, xx = np.mgrid[0:H * Q, 0:W * Q].astype(np.float32); cx, cy = xx / (CELL * Q) + X0, yy / (CELL * Q) + Y0           # every pixel in cells
    # ---- the sky: clear night on the left, her storm on the right
    storm = step(2.5, 9.5, cx - .55 * (cy - 2)); low = step(0, 5.2, cy)
    for c, m in (((13, 14, 40), None), ((40, 46, 92), low * (1 - storm)), ((25, 13, 52), storm), ((74, 40, 132), storm * low * .8)): s.a[:] = np.asarray(c, np.float32) / 255 if m is None else s.a + (np.asarray(c, np.float32) / 255 - s.a) * m[..., None]
    warp = noise(5, 4, 11, 4); n1 = noise(7, 5, 3, 6); n2 = noise(13, 11, 8, 6)
    puff = step(.44, .72, n1 * .62 + n2 * .28 + warp * .1 + .15 * storm); under = np.roll(puff, (-26, -18), (0, 1)); rim = np.clip(puff - under, 0, 1)
    s.paint(puff, (20, 12, 42), .30 + .62 * storm); s.paint(puff * step(.5, .8, n2), (66, 42, 116), .5 * storm + .12); s.light(rim, (150, 104, 240), .85 * storm + .10); 
    # ---- stars and the moon
    d = lambda q: [q.ellipse((x - r, y - r, x + r, y + r), fill=int(v)) for x, y, r, v in zip(rng.random(520) * W * Q, rng.random(520) * H * Q * .7, .7 + 2.1 * rng.random(520) ** 4, 90 + 165 * rng.random(520))]
    s.light(s.mask(d, .6) * (1 - puff * .9) * (1 - storm * .8), (222, 226, 255), .95)
    mx, my = AT["moon"]; r = np.hypot(cx - mx, cy - my); disc = step(1.03, 1.01, r); s.light(np.exp(-np.clip(r - .9, 0, 9) * 1.5) * (1 - disc), (110, 120, 210), .55); s.light(np.exp(-np.clip(r - 1, 0, 9) * 7) * (1 - disc), (190, 200, 255), .5)
    sea = step(.42, .62, noise(15, 11, 21, 5)); s.paint(disc, (232, 232, 250)); s.paint(disc * sea, (178, 180, 222), .6); s.paint(disc * step(.35, 1.05, np.hypot(cx - mx + .3, cy - my + .28)), (120, 116, 190), .42)
    # ---- the tiger of stars
    tx, ty, z = AT["tiger"]; src = open(os.path.join(HERE, "..", "..", "src", "main", "java", "com", "newuniverse", "nusmp", "vfx", "client", "flow", "CelestialRoar.java"), encoding="utf-8").read()
    def table(name):
        import re
        body = re.search(r"\b%s = \{\{(.*?)\}\}" % name, src, re.S).group(1); return [[float(v.strip().rstrip("f")) for v in part.split(",") if v.strip()] for part in re.split(r"\},\s*\{", body)]
    side, jaw, teeth, lines = table("SIDE"), table("JAW"), table("TEETH"), table("LINES"); op = .85
    P = lambda x, y: at(tx + x * z, ty - y * z); J = lambda o, m: P(m * o[0], o[1] - .60 * op * o[3])
    ring = [P(o[0], o[1]) for o in side] + [P(-o[0], o[1]) for o in side[-2:0:-1]]; mouth = [P(o[0], o[1]) for o in side[14:]] + [P(-o[0], o[1]) for o in side[-2:13:-1]] + [J(o, -1) for o in teeth] + [J(o, 1) for o in teeth[-2::-1]]
    lowr = [J(o, 1) for o in jaw] + [J(o, -1) for o in jaw[-2::-1]] + [J(o, -1) for o in teeth] + [J(o, 1) for o in teeth[-2::-1]]
    body = s.mask(lambda q: (q.polygon(ring, fill=255), q.polygon(lowr, fill=255)), 2); gap = s.mask(lambda q: q.polygon(mouth, fill=255), 2); s.glow(np.maximum(body, gap), (96, 48, 220), 190, .75)
    edge = np.clip(np.hypot((cx - tx) / z / 1.1, (cy - ty + .25 * z) / z / 1.0), 0, 1.2); s.paint(gap, (8, 3, 18), .95); s.light(gap * np.exp(-((cx - tx) ** 2 * 9 + (cy - ty - .62 * z) ** 2 * 11) / z ** 2), (120, 50, 235), 1.1)
    s.paint(body, (7, 4, 20), .93); s.paint(body * edge ** 3, (52, 28, 120), .85); s.light(body * step(.5, .8, n2) * edge, (120, 70, 220), .20)
    for m in (1, -1):
        for i, l in enumerate(lines):
            c = curve([P(m * l[k], l[k + 1]) for k in range(0, len(l), 3)], False, 12); stripe, hair = 3 < i < 11, i > 10; a, b = ((.062, .004) if stripe else (.013, .002) if hair else (.016, .009))
            g = s.mask(lambda q: q.polygon(ribbon(c, a * z * CELL * Q, b * z * CELL * Q, i, False), fill=255), 1); s.glow(g, (140, 70, 255), 26, .5); s.paint(g, (176, 116, 255) if stripe else (236, 220, 255), .95)
        ex = [P(m * (.15 + .41 * f), .15 + .16 * f + e * .078 * max(0, math.sin(math.pi * f)) ** .8) for e, fs in ((1, np.linspace(0, 1, 12)), (-1, np.linspace(1, 0, 12))) for f in fs]
        g = s.mask(lambda q: q.polygon(ex, fill=255), 1); s.glow(g, (255, 176, 30), 60, .95); s.paint(g, (255, 200, 44)); s.paint(g * step(-.03, .05, (ty - cy) / z - .15 - .16 * (abs(cx - tx) / z - .15) / .41), (255, 236, 150), .7)
        s.paint(s.mask(lambda q: q.polygon([P(m * (.355 + e * .02 * math.sin(math.pi * f)), .235 + .17 * (f - .5)) for e, fs in ((1, np.linspace(0, 1, 9)), (-1, np.linspace(1, 0, 9))) for f in fs], fill=255), 1), (12, 5, 22))
        for x, top, n, wd in ((.27, -.17, .40, .062), (.12, -.17, .13, .036), (.21, -.30 - .54 * op, -.24, .055), (.10, -.30 - .54 * op, -.11, .034)):
            t = [P(m * (x - wd), top), P(m * (x + wd), top), P(m * (x + wd * .55 - .015), top - n * .55), P(m * (x - .03), top - n), P(m * (x - wd * .6 - .02), top - n * .5)]; g = s.mask(lambda q: q.polygon(t, fill=255), 1); s.glow(g, (140, 80, 255), 18, .4); s.paint(g, (246, 238, 255))
        s.paint(s.mask(lambda q: q.polygon([P(0, -.02), P(m * .13, -.01), P(m * .03, -.14), P(0, -.15)], fill=255), 1), (166, 116, 240))
        for o in (side, jaw):
            pts = [(P(m * a[0], a[1]) if o is side else J(a, m)) for a in o]; way = [pts[0]]
            for i, (u, v) in enumerate(zip(pts, pts[1:])): way += jag(u, v, .16, 60 + i + 40 * (m > 0), 2)[1:]
            g = s.mask(lambda q: q.polygon(ribbon(way, 5.2, 5.2, 5), fill=255), 1); s.glow(g, (140, 72, 255), 30, .9); s.paint(g, (238, 224, 255), .96)
            for i, (x, y) in enumerate(pts): g = star(s, x, y, (27 if i % 3 == 0 else 18) * z / 1.2, 1.); s.glow(g, (170, 110, 255), 14, .9)
    # ---- far hills, the hill of the cat, grass
    lines_ = ((4.30, .55, 31, (26, 24, 58)), (4.95, .50, 37, (17, 15, 40)), (5.75, .34, 41, (10, 9, 25))); u = np.linspace(X0, X1, 400)
    for base, amp, seed, c in lines_:
        r = np.random.default_rng(seed); f = sum(amp / k * np.sin(u * k * .55 + r.random() * 9) for k in (1, 2.3, 4.1)) + base; p = [at(X0, Y1)]
        for i in range(len(u)):
            p.append(at(u[i], f[i]))
            if seed != 41 and r.random() < .62: h = .10 + .17 * r.random(); p += [at(u[i] + .008, f[i] - h * .4), at(u[i] + .014, f[i] - h), at(u[i] + .022, f[i] - h * .35)]      # firs
        g = s.mask(lambda q: q.polygon(p + [at(X1, Y1)], fill=255), 1); s.paint(g, c, .97); s.light(np.clip(g - np.roll(g, 5, 0), 0, 1) * (1 - storm * .5), (92, 96, 170), .22); s.light(g * np.exp(-np.clip(cy - base, 0, 9) * 2.4), (70, 52, 130), .20)
    hx, hy = AT["cat"]; hill = curve([(X0 - 1, hy + .75), (hx - .9, hy + .12), (hx, hy), (hx + .8, hy + .22), (hx + 1.7, hy + .95), (hx + 3.2, hy + 1.75), (hx + 5, hy + 2.6), (hx + 6.4, hy + 4.2), (X0 - 1, hy + 5)]); g = s.mask(lambda q: q.polygon([at(*p) for p in hill], fill=255), 1)
    s.paint(g, (7, 6, 17)); s.light(np.clip(g - np.roll(g, 6, 0), 0, 1), (150, 156, 236), .75); s.light(g * noise(60, 40, 5, 3) * np.exp(-((cx - hx) ** 2) * .3), (40, 38, 84), .30)
    blades = [(x, y) for x, y in hill[2:44] if X0 < x < hx + 3.6]; r = np.random.default_rng(4)
    def tuft(q):
        for x, y in blades:
            for _ in range(7): a = x + r.random() * .1; h = .05 + .11 * r.random(); l = (r.random() - .5) * .09; q.polygon([at(a - .011, y + .04), at(a + .011, y + .04), at(a + l, y - h)], fill=255)
    s.paint(s.mask(tuft, .8), (9, 8, 21))
    # ---- the little black cat, looking up
    cat = [(-.30, 0), (-.335, -.10), (-.30, -.25), (-.215, -.41), (-.135, -.53), (-.09, -.63), (-.105, -.735), (-.095, -.80), (-.10, -.955), (-.025, -.875), (.035, -.88), (.115, -.945), (.115, -.82), (.165, -.745), (.18, -.70), (.145, -.655), (.085, -.62), (.075, -.54), (.10, -.42), (.115, -.25), (.125, -.10), (.185, -.03), (.18, .01), (0, .02)]
    tail = curve([(-.24, -.03), (-.42, .0), (-.56, -.09), (-.60, -.27), (-.535, -.42), (-.44, -.46)], False, 10); k = .93; g = s.mask(lambda q: (q.polygon([at(hx + x * k, hy + .03 + y * k) for x, y in curve(cat, True, 5)], fill=255), q.polygon(ribbon([at(hx + x * k, hy + .03 + y * k) for x, y in tail], .052 * CELL * Q, .034 * CELL * Q, 0, False), fill=255), [q.ellipse((x - 8, y - 8, x + 8, y + 8), fill=255) for x, y in [at(hx - .44 * k, hy + .03 - .46 * k)]]), 1)
    s.paint(g, (6, 4, 14)); s.light(np.clip(g - np.roll(g, (5, -5), (0, 1)), 0, 1), (196, 176, 255), .55); e = at(hx + .085 * k, hy + .03 - .765 * k); s.light(s.mask(lambda q: q.ellipse((e[0] - 6, e[1] - 4, e[0] + 6, e[1] + 4), fill=255), .8), (255, 206, 60), 1.3)
    # ---- the sword
    (ax, ay), (bx, by) = at(*AT["hilt"]), at(*AT["tip"]); L = math.hypot(bx - ax, by - ay); ux, uy = (bx - ax) / L, (by - ay) / L; w = lambda l, o: (ax + ux * l * CELL * Q - uy * o * CELL * Q, ay + uy * l * CELL * Q + ux * o * CELL * Q); E = L / (CELL * Q); G = .92
    blade = [w(G, -.19), w(E - .75, -.155), w(E, 0), w(E - .75, .155), w(G, .19)]; m = lambda *polys, b=1: s.mask(lambda q: [q.polygon(p, fill=255) for p in polys], b); g = m(blade)
    s.glow(g, (70, 170, 255), 150, .60); s.glow(g, (150, 210, 255), 36, .45); s.paint(m([w(G - .02, -.225), w(E - .74, -.185), w(E + .07, 0), w(E - .74, .185), w(G - .02, .225)]), (14, 16, 40)); s.paint(g, (150, 166, 200)); s.paint(m([w(G, -.19), w(E - .75, -.155), w(E, 0), w(G, 0)]), (236, 244, 255)); s.paint(m([w(G, .19), w(E - .75, .155), w(E - .1, .02), w(G, .13)]), (104, 118, 164), .8)
    core = m([w(G, -.075), w(E - 1.25, -.05), w(E - .95, 0), w(E - 1.25, .05), w(G, .075)]); s.paint(core, (34, 66, 128)); s.light(m([w(G, -.02), w(E - 1.2, -.012), w(E - 1.1, 0), w(E - 1.2, .012), w(G, .02)]), (90, 200, 255), .9); s.glow(core, (60, 170, 255), 22, .7)
    glint = np.exp(-(((cx + cy * .4) % 2.1 - 1.0) ** 2) * 26); s.light(g * glint, (255, 255, 255), .30)
    for sg in (1, -1):
        wing = curve([w(G - .10, 0), w(G + .02, sg * .16), w(G + .05, sg * .36), w(G + .20, sg * .60), w(G + .36, sg * .66), w(G + .25, sg * .74), w(G + .02, sg * .66), w(G - .12, sg * .42), w(G - .17, sg * .18)], True, 8); s.paint(m(wing, b=9), (6, 5, 16), .8); s.paint(m(wing), (206, 156, 62)); s.paint(m(curve([w(G - .07, sg * .05), w(G + .04, sg * .36), w(G + .19, sg * .60), w(G + .10, sg * .60), w(G - .05, sg * .38)], True, 8)), (255, 228, 140))
    s.paint(m([w(.20, -.075), w(G - .10, -.09), w(G - .10, .09), w(.20, .075)]), (44, 36, 74)); s.paint(m(*[[w(.24 + i * .11, -.085), w(.29 + i * .11, -.085), w(.34 + i * .11, .085), w(.29 + i * .11, .085)] for i in range(5)]), (112, 98, 160))
    o = w(.11, 0); s.paint(s.mask(lambda q: q.ellipse((o[0] - 30, o[1] - 30, o[0] + 30, o[1] + 30), fill=255), 1), (206, 156, 62)); s.paint(s.mask(lambda q: q.ellipse((o[0] - 17, o[1] - 17, o[0] + 17, o[1] + 17), fill=255), 1), (96, 206, 255))
    for i in range(26): l, h = G + .3 + rng.random() * (E - G), -.25 - 1.0 * rng.random() ** 1.6; star(s, *w(l, h), 5 + 15 * rng.random() ** 3, .85 * (1 + h * .6), (168, 220, 255))
    # ---- the bolt that is her way: from the hill into the crown of the storm
    ranks = [at(*AT[f"rank_{i}"]) for i in range(1, 7)]; end = at(AT["rank_6"][0] + 1.9, AT["rank_6"][1] - 2.5); start = at(AT["intro"][0] + .35, AT["intro"][1] - .12); way = [start]
    for i, (a, b) in enumerate(zip([start] + ranks, ranks + [end])):
        dx, dy = b[0] - a[0], b[1] - a[1]; legs = [a] + [(a[0] + dx * f - dy * o, a[1] + dy * f + dx * o) for f, o in ((.20, .13), (.33, -.05), (.60, .11), (.72, -.10))] + [b]
        for j, (u, v) in enumerate(zip(legs, legs[1:])): way += jag(u, v, .22, 90 + i * 7 + j, 2)[1:]
    for i, (skill, home) in enumerate(FORKS.items()):                           # a fork to every skill, and small ones that go on from it
        a, b = at(*AT[home]), at(*AT[skill]); p = jag(a, b, .42, 140 + i, 4); dx, dy = b[0] - a[0], b[1] - a[1]; flash(s, p, 6.5, 3, i, .85, .55)
        for j, (f, turn) in enumerate(((.55, .9), (1, .35), (1, -.7))):
            u = p[int((len(p) - 1) * f)]; e = (u[0] + (dx * math.cos(turn) - dy * math.sin(turn)) * .55, u[1] + (dx * math.sin(turn) + dy * math.cos(turn)) * .55); flash(s, jag(u, e, .4, 170 + i * 3 + j, 4), 3, 1, i, .65, .3)
    flash(s, way, 7, 19, 77); f = AT["rank_6"]; s.light(np.exp(-((cx - f[0]) ** 2 + (cy - f[1]) ** 2) * 1.1), (150, 96, 255), .55)
    for i in range(40): t = way[int(rng.random() * len(way))]; star(s, t[0] + rng.normal() * 70, t[1] + rng.normal() * 70, 6 + 16 * rng.random() ** 3, .9)
    # ---- soft into the page of the book
    a = 1 - np.exp(-np.clip(s.a, 0, None) * 1.32); a = np.clip(a / (1 - math.exp(-1.32)), 0, 1); a += (rng.random(a.shape[:2])[..., None] - .5) / 128
    dx, dy = np.minimum(cx - X0, X1 - cx), np.minimum(cy - Y0, Y1 - cy); fade = step(0, .62, dx + .28 * (n1 - .5)) * step(0, .50, dy + .28 * (n2 - .5))
    im = Image.fromarray((np.dstack([np.clip(a, 0, 1), fade]) * 255).astype(np.uint8), "RGBA"); return im.resize((W, H), Image.LANCZOS)

def rank(i):                                                                    # one face that grows: cat, shadow, tiger, storm, stars, crown
    im = Image.new("RGBA", (32, 32)); eyes = GOLD
    if i in (4, 6): bolt(im, [(7, 1), (3.6, 1), (2, 12), (4.8, 12), (3, 23), (9, 9.5), (6, 9.5)]); bolt(im, [(28, 1), (24.6, 1), (25, 10), (27.4, 10), (26.4, 21), (30.6, 8), (27.8, 8)])
    if i == 5:
        p = Pen()
        for x, y, r in ((4, 5, 3.6), (28, 6, 3), (3.6, 25, 2.4), (28.4, 24, 3), (16, 3, 3)): p.p([(x, y - r), (x + r * .28, y - r * .28), (x + r, y), (x + r * .28, y + r * .28), (x, y + r), (x - r * .28, y + r * .28), (x - r, y), (x - r * .28, y - r * .28)], (236, 220, 255))
        p.put(im, (92, 52, 168))
    p = Pen()
    if i < 3:
        fur, lit, dark = ((40, 33, 58), (84, 72, 118), (24, 19, 38)) if i == 1 else ((20, 14, 34), (60, 34, 108), (13, 9, 24))
        for m in (0, 1):
            f = lambda pts: [(31 - x, y) for x, y in pts] if m else pts
            p.p(f([(5.4, 15), (5.6, 3.6), (13, 9.4)]), fur); p.p(f([(7.2, 11), (7.4, 7), (11, 10)]), (214, 116, 150) if i == 1 else (110, 60, 190))
        p.p([(9, 9), (22, 9), (26, 14), (26.4, 20), (22, 25.4), (9, 25.4), (4.6, 20), (5, 14)], fur); p.p([(10, 9), (21, 9), (23, 11.4), (8, 11.4)], lit); p.p([(5, 19), (9, 23), (22, 23), (26, 19), (22, 25.4), (9, 25.4)], dark)
        for m in (0, 1):
            f = lambda pts: [(31 - x, y) for x, y in pts] if m else pts
            p.p(f([(7, 14.4), (10.6, 13), (14, 15.4), (13.6, 19), (10.4, 20.4), (7.4, 18.4)]), K); p.p(f([(8, 15), (10.6, 14), (13, 16), (12.6, 18.4), (10.4, 19.4), (8.4, 17.8)]), eyes); p.p(f([(10, 14), (11.4, 14), (11.4, 19.4), (10, 19.4)]), K)
        p.p([(14.4, 20), (16.6, 20), (15.5, 21.6)], (238, 140, 170) if i == 1 else (150, 90, 230))
        if i == 2:
            for x, h, l in ((3, 21, 1), (7, 24, 1.4), (12, 25.4, .6), (17, 25, -.6), (22, 24, -1.4), (26, 21, -1)): p.p([(x - .6, 31), (x + 4, 31), (x + 1.8 + l, h)], (74, 42, 132))
    else: tiger(p, 0, 2.4 if i < 6 else 5, 0)
    p.put(im, K if i in (1, 3) else (150, 90, 236))
    if i == 6: p = Pen(); p.p([(7.6, 11.4), (6.4, 2.8), (11.4, 6.6), (15.5, 1), (19.6, 6.6), (24.6, 2.8), (23.4, 11.4)], GOLD); p.p([(7.6, 11.4), (7.3, 8.8), (23.7, 8.8), (23.4, 11.4)], (214, 140, 24)); p.p([(14.2, 6.4), (15.5, 4.6), (16.8, 6.4), (15.5, 8.2)], VIO); p.put(im)
    a = im.split()[3]; g = Image.new("RGB", (32, 32))
    for x, y, c in shine(im.convert("RGB"), {GOLD}, .5): g.putpixel((x, y), c)
    im = ImageChops.add(im.convert("RGB"), g.filter(ImageFilter.GaussianBlur(1.2))).convert("RGBA"); im.putalpha(a); return im

if __name__ == "__main__":
    args = [a for a in sys.argv[1:] if a != "--icons"]; out = args[0] if args else os.path.join(HERE, "..", "..", "src", "main", "resources", "assets", "anime_multiverse", "textures", "gui", "quests"); os.makedirs(out, exist_ok=True)
    for i in range(1, 7): rank(i).save(os.path.join(out, f"black_cat_{i}.png"), optimize=True)
    if "--icons" not in sys.argv: page().save(os.path.join(out, "black_cat.png"), optimize=True)
