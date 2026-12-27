"""World-Tree Guardian skill icons (preview only, scripted pixel art). usage: python make_icons.py [frames.png]
Shared kit for pen, frames and sheet; the guardian, the year-ring slice, roots, leaves and the river are drawn here."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RING, NIGHT, SPRING = (240, 199, 92), (40, 132, 128), (84, 226, 226)
BARK, WOOD, PALE, SOIL = (112, 70, 40), (170, 118, 66), (222, 186, 124), (74, 46, 34)
MOSS, LEAF, TIP, EYE = (44, 98, 40), (86, 150, 48), (176, 212, 78), (150, 255, 110)
C = {"b": BARK, "d": (62, 38, 28), "w": WOOD, "p": PALE, "q": (188, 146, 90), "m": MOSS, "l": LEAF, "t": TIP, "E": (212, 255, 150), "e": EYE, "i": (24, 150, 82), "k": (30, 18, 18), "c": SPRING, "W": W, "g": RING, "v": (36, 96, 80), "s": SOIL, "K": K, "C": (38, 158, 186)}
HEAD = [".....pq.....", ".p...pq...q.", ".pp..WW..qq.", ".bpw.cc.wqb.", ".wwwwccwwbb.", "kddddddddddk", "kEikkpqkkiEk", "kEekkpqkkeEk", "dkkppppqqkkd", ".ppppqqqqqq.", "ppq.wwwb.qqq", "p...wdbb...q", "....wwbb...."]      # split crown with the spring crystal, green eyes under the dark brow, pale moustache, beard
SHUT = {6: "kkkkkpqkkkkk", 7: "kiikkpqkkiik"}
BIG = ["........ppq.........", ".pp.....ppq.....qq..", ".ppq....WWc....pqq..", "..ppq...WWc...pqqb..", "..wppq..ccC..pqqbb..", "..wwpqw.ccC.wqqbbd..", ".wwwwwwwwwwwwwwbbbd.", ".wbwwwbwwqwwbwwbbbd.", "kddddddddddddddddddk", "kkEEiikkppqkkiiEEkkk", "kkEEiikkppqkkiiEEkkk", "kkEeeekkppqkkeeeEkkk", "dkkkkkkpppqqkkkkkkdd", "dbkppppppqqqqqqqkbbd", ".ppppppppqqqqqqqqqb.", "pppppqwwwwwwbqqqqqqq", "pppq.wwwdwwbbb.qqqqq", "pp...wwwdwwbdb...qqb", ".....wwwdwwbdb......", "......wwdwwbd.......", ".......wwwbb........"]


def way(pts, n=30):                                       # soft curve through the points (Catmull-Rom)
    q = [pts[0], *pts, pts[-1]]; o = []; m = len(pts) - 1
    for i in range(n + 1):
        u = i / n * m; j = min(int(u), m - 1); u -= j; a, b, c, d = q[j:j + 4]
        o.append(tuple(.5 * (2 * b[k] + (c[k] - a[k]) * u + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * u * u + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * u ** 3) for k in (0, 1)))
    return o
def root(p, pts, w0, w1, grow=1, joints=0, c=WOOD):       # thick at the foot, thin at the tip, light from the upper left; joints = dark notches
    q = way(pts); q = q[:max(2, round(len(q) * grow))]; n = len(q); w = lambda i: (w0 + (w1 - w0) * i / (n - 1)) / 2
    for col, k, o in ((dim(c, .5), 1, 0), (c, .72, .2), (lit(c, .42), .3, .5)):
        for i, (x, y) in enumerate(q): p.oval(x - w(i) * o, y - w(i) * o, max(.3, w(i) * k), col)
        for i in range(n - 1): p.d.line([(q[i][0] - w(i) * o) * Z, (q[i][1] - w(i) * o) * Z, (q[i + 1][0] - w(i) * o) * Z, (q[i + 1][1] - w(i) * o) * Z], fill=col + (255,), width=max(1, int(w(i) * 2 * k * Z)))
    for j in range(1, joints + 1):
        i = j * n // (joints + 1); a, b = q[i - 1], q[min(i + 1, n - 1)]; dx, dy = b[0] - a[0], b[1] - a[1]; L = hypot(dx, dy) or 1; h = w(i); p.line([(q[i][0] - dy / L * h, q[i][1] + dx / L * h), (q[i][0] + dy / L * h, q[i][1] - dx / L * h)], dim(c, .42), .7)
def clump(im, x, y, w, h):                                # a block of leaves as on the model: lit roof, two greens, dark foot. x, y = middle; whole pixels
    w, h = round(w), round(h)
    if w < 2 or h < 2: return
    R = random.Random(w * 7 + h); rows = []
    for j in range(h):
        r = "".join("t" if j == 0 or (j == 1 and h > 4 and (i * 5 + j) % 7 < 3) else "m" if j >= h - max(1, h // 3) or i == w - 1 else "m" if R.random() < .16 else "t" if R.random() < .1 else "l" for i in range(w)); rows.append("." + r[1:-1] + "." if w > 3 and h > 2 and j in (0, h - 1) else r)
    px(im, rows, x - w // 2, y - h // 2, C)
def leaf(im, x, y, i=0): px(im, [["tl", ".m"], ["l.", "tm"]][i % 2], x, y, C)


def slice_(p, x, y, r, lit_=1.0, turn_=0, n=4, rings=None):          # the World-Tree cut across: bark, then pale and gold rings to the bright heart. rings = brightness 0..1 of each, from outside
    for i in range(16): a = tau * i / 16 + turn_; p.oval(x + cos(a) * (r - .7), y + sin(a) * (r - .7), 1.35, (BARK, SOIL, WOOD, BARK)[i % 4])
    p.oval(x, y, r - .4, SOIL); step = (r - 1.6) / n; rings = rings or [lit_] * n
    for i in range(n): R = r - 1.6 - i * step; k = rings[i]; p.oval(x, y, R, mix((66, 40, 26), (150, 96, 44), .3 + .7 * k)); p.oval(x, y, R - .1, mix((92, 58, 34), RING if i < n - 1 else (255, 236, 160), k)); p.oval(x, y, R - step * .5, mix((66, 40, 26), (146, 90, 42), .3 + .7 * k)); 
    p.oval(x, y, step * .55, mix((110, 72, 40), W, rings[-1]))


def elderroot_fist(f):
    """Still. The open root hand flies in on its long arm, five jointed fingers spread, and shoves a foe over backwards."""
    s = Scene("Extra", RING, 0, floor=(96, 66, 44), sky=NIGHT); s.paste(turn(foe(23, 27, (226, 84, 74), arms=(2.0, 1.7)), -14, 23, 20), 1, 0); p = Pen()
    for x, y, n in ((4, 6.5, 2), (4, 9.5, 3), (4, 12.5, 2)): p.line([(x, y), (x + n, y)], (140, 226, 206), .9)
    s.im.alpha_composite(shrink(p.im, False)); p = Pen(); root(p, [(0, 23), (5, 20.6), (11, 17)], 7, 5, joints=2, c=mix(BARK, WOOD, .5)); s.put(p); p = Pen()
    for q in ([(11, 15), (12.6, 10), (17, 5.4)], [(12, 16), (16.4, 12), (20.6, 10.6)], [(12, 17.6), (17, 16.6), (21, 17)], [(11, 19), (14.6, 22.4), (19, 23.2)]): root(p, q, 4.4, 2.4, joints=2); s.put(p); p = Pen()
    root(p, [(9.6, 14), (8, 10), (9, 6)], 3.8, 2.4, joints=1); s.put(p); p = Pen(); p.oval(11, 17, 4.7, dim(WOOD, .4)); p.oval(10.6, 16.6, 4, WOOD); p.line([(8.4, 15), (11, 14.4), (13, 15.4)], PALE, 1); p.line([(8.6, 17.6), (11.4, 17), (13, 18)], dim(WOOD, .4), .9); s.put(p, False)
    clump(s.im, 6, 19, 5, 3); return s.done()


def rootbound_hold(f):
    """Still. Four roots have climbed out of the ground, lean in and knot over a foe; one moss clump sits on the knot."""
    s = Scene("Extra", RING, 0, floor=(96, 66, 44), sky=NIGHT); s.paste(foe(16, 26, arms=(.1, .1)))
    for q in (-1, 1): p = Pen(); root(p, [(16 + q * 9.4, 30), (16 + q * 11, 20), (16 + q * 9.6, 11), (16 + q * 5.6, 6.4), (16 + q * 2.4, 7.4)], 5, 1.8, joints=3, c=BARK if q > 0 else WOOD); s.put(p)
    for q in (1, -1): p = Pen(); root(p, [(16 + q * 9, 30.4), (16 + q * 5, 26), (16 - q * 2, 21.4), (16 - q * 7.4, 18.6)], 4.4, 2.2, joints=2, c=BARK if q > 0 else WOOD); s.put(p)
    clump(s.im, 16, 22, 8, 4); return s.done()


def moss_mantle(f):
    """Still. A coat of bark shingles, moss side out, closed round the guardian like a roof; a blade breaks on the shoulder, only the eyes look out."""
    s = Scene("Extra", RING, 0, "rays", sky=NIGHT)
    def tile(x, y, w, h):
        p = Pen(); sh = lambda a: [(x - w / 2, y + a), (x + w / 2, y + a), (x + w / 2, y + h * .7), (x + w * .28, y + h), (x - w * .28, y + h), (x - w / 2, y + h * .7)]
        p.poly(sh(0), LEAF); p.poly(sh(h * .58), WOOD); p.rect(x - w / 2, y, x + w / 2, y + 1.1, TIP); p.rect(x - w / 2, y, x - w / 2 + 1.1, y + h * .58, TIP); p.rect(x + w / 2 - 1.1, y + 1, x + w / 2, y + h * .58, MOSS); p.rect(x + w / 2 - 1.1, y + h * .58, x + w / 2, y + h * .75, BARK); s.put(p)
    for x in (6.5, 12.8, 19.2, 25.5): tile(x, 21, 6.4, 7)
    for q in (-1, 1): tile(16 + q * 11.4, 17, 5, 7)
    px(s.im, HEAD, 10, 6, C); p = Pen(); shard(p, 28, 3, 23, 11.4, 3.4, STEEL); s.put(p)
    for q in (-1, 1): tile(16 + q * 9, 13.4, 6, 7)
    for x in (9.6, 16, 22.4): tile(x, 18, 6.4, 7)
    p = Pen(); burst(p, 24.4, 11.6, 4, (255, 214, 110)); s.put(p); p = Pen(); shard(p, 27, 15, 28.6, 11, 2, STEEL); s.put(p); return s.done()


def saplings_gift(f):
    """Still. A knee-high tree with three glowing fruits, each with a white cross; one has fallen and rolls."""
    s = Scene("Extra", RING, 0, "rays", sky=NIGHT); p = Pen(); p.oval(15, 29.4, 12, BARK, 4.6); p.oval(15, 28.6, 11, LEAF, 4); p.oval(15, 30, 11, BARK, 4); s.put(p)
    p = Pen(); root(p, [(15, 27), (14, 22), (16, 16)], 4, 2.6); root(p, [(15, 21), (20, 18), (22, 14)], 2, 1.6); s.put(p)
    clump(s.im, 9, 13, 11, 8); clump(s.im, 23, 12, 10, 7); clump(s.im, 16, 10, 14, 7); clump(s.im, 15, 6, 8, 5)
    for x, y in ((8, 17), (22, 16), (23, 25)): fruit(s, x, y)
    return s.done()
def fruit(s, x, y): px(s.im, [".gml.", "RRWRr", "RWWWr", "RRWRr", ".rrr."], x - 2, y - 2, {**C, "R": (255, 96, 84), "r": (196, 40, 66)})


def thousandfold_rings(f):
    """0-1 bare bark, eyes shut; 2-8 the rings arrive from the bark in to the heart while the guardian rises behind; 8 white heart, the river splits it; 9-12 all lit; 13-15 rings go dark again"""
    s = Scene("Unique", RING, f, "rays", sky=NIGHT); on = [ease(span(f, .5 + i * 1.7, 2.5 + i * 1.7)) * (1 - ease(span(f, 12 + (3 - i) * .5, 14.6 + (3 - i) * .4))) for i in range(4)]; up = ease(span(f, 2, 7)) * (1 - ease(span(f, 13, 16)))
    px(s.im, [SHUT.get(i, r) if not 6 <= f <= 13 else r for i, r in enumerate(HEAD)], 10, round(10 - 6 * up), C)
    r = 9.5; cy = 22.8; p = Pen(); slice_(p, 16, cy, r, rings=on, turn_=tau / 16 * f / 4); s.put(p)
    if f in (8, 9): p = Pen(); ring(p, 16, cy, (4, 7)[f - 8], (4, 7)[f - 8], W, 1.2); s.im.alpha_composite(shrink(p.im, False))
    if 8 <= f <= 13: n = [(20, 13), (18.4, 16), (19, 19), (15.6, 22), (16, 25), (13, 28), (12.6, 31)][(f > 12) * 3:]; n = n[:max(2, (f - 7) * 3)]; p = Pen(); p.line(n, SPRING, 1.9); p.line(n, W, .7); s.im.alpha_composite(shrink(p.im, False))
    for q in (-1, 1): p = Pen(); [root(p, [(16 + q * 11.5, cy - 3 + j * 2.6), (16 + q * 7.6, cy - 2.4 + j * 2.4)], 2, 1.6, c=PALE if q < 0 else WOOD) for j in range(3)]; s.put(p)
    return s.done()


def keeper_of_the_canopy(f):
    """0-1 asleep, bare; 2-6 the boughs grow; 5-9 leaves burst out, the eyes open and shine; 12-15 the leaves fall, the boughs draw back"""
    s = Scene("Unique", (120, 196, 72), f, "rays", sky=(70, 160, 130)); g = pop(span(f, 1, 6)) * (1 - ease(span(f, 13, 16))); lf = [pop(span(f, 4 + i * .7, 7 + i * .7)) * (f < 12 + i * .5) for i in range(3)]
    for q in (-1, 1):
        if g > .1: p = Pen(); X = lambda v: 16 + q * v; root(p, [(X(5), 15), (X(8), 11), (X(11.5), 9), (X(12), 5)], 3.6, 2, g, c=WOOD); root(p, [(X(7), 12.5), (X(6), 8), (X(8), 4)], 2.6, 1.6, g, c=WOOD); s.put(p)
    b = [r for r in BIG]
    if not 5 <= f <= 13: b[9] = b[10] = "kkkkkkkkppqkkkkkkkkk"; b[11] = "kkiiiikkppqkkiiiikkk"
    px(s.im, b, 6, 8, {**C, "i": W if f in (7, 8) else C["i"]})
    for i, (x, y, w, h) in enumerate(((11, 13, 7, 5), (11, 7, 7, 5), (5, 5, 6, 4))):
        for q in (-1, 1): clump(s.im, 16 + q * x - (q > 0), y + (sin(tau * s.t * 2 + i * 2 + q) > .3), w * lf[i], h * lf[i])
    if f >= 12 or f < 2:
        v = (f - 11) % 16
        for i, (x, y) in enumerate(((6, 9), (25, 7), (11, 5), (21, 4), (27, 13), (4, 15))): Y = y + v * 3.4; Y < 27 and leaf(s.im, x + round(sin(v + i)), Y, i + v)
    return s.done()


TINY = ["w...p...w.", "ww..c..ww.", ".wwwwwww..", ".kEEkEEk..", ".dpppqggg.", "bbdppgbbbg", "bb.bpgbWbg", "b..bbgbbbg", "..vb.vggg.", ".bb..bb..."]      # the guardian 10 pixels high, for scenes that need room
def oath_of_the_world_tree(f):
    """0-1 the guardian alone; 2-5 gold rings open in the ground, roots braid up behind; 4-9 the crown bursts out clump by clump; 8-12 the river runs down the trunk; 13-15 crown first, it sinks away"""
    s = Scene("Ultimate", LEAF, f, "stars", sky=(66, 100, 170)); g = pop(span(f, 0, 6)) * (1 - ease(span(f, 13, 16))); d = ImageDraw.Draw(s.im); d.rectangle((3, 22, 28, 28), fill=(44, 84, 46)); d.line((3, 22, 28, 22), fill=(92, 140, 62))
    top = 25 - 13 * g; rg = [pop(span(f, i, 4 + i)) * (1 - ease(span(f, 13, 16))) for i in range(2)]
    def rings(h):
        p = Pen(); [p.line([(16 + (7.6 + 4 * i) * k * cos(a), 23.4 + (1.4 + 2.4 * i) * k * sin(a)) for a in (pi * (j / 24 + (h == "back")) for j in range(25))], RING if h == "front" else dim(RING, .35), 1.1) for i, k in enumerate(rg) if k > .2 and (i or h == "back")]; s.im.alpha_composite(shrink(p.im, False))
    rings("back")
    if g > .08:
        for q in (-1, 1): p = Pen(); root(p, [(16 + q * 7.6, 25), (16 + q * 4.4, 22.6), (16 + q * 2, top + 5), (16 + q * 6 * g, top - 1)], 4, 3, c=mix(BARK, SOIL, .3)); s.put(p)
        p = Pen(); root(p, [(15.6, 26), (16.2, (26 + top) / 2), (15.6, top)], 6, 5, c=BARK); s.put(p)
        if 7 <= f <= 13: y = top + (f - 6) * 4; q = [(16, top - 1), (15, top + 3), (16.8, top + 6), (16, 22)]; p = Pen(); q = [v for v in q if v[1] <= y] + [(16, min(22, y))]; p.line(q, SPRING, 2.2); p.line(q, W, .8); s.im.alpha_composite(shrink(p.im, False))
    for i, (x, y, w, h) in enumerate(((7, 13, 9, 6), (25, 13, 9, 6), (10, 9, 10, 6), (22, 9, 10, 6), (16, 6, 12, 5), (16, 10, 8, 4))):
        k = pop(span(f, 3 + i * .6, 6.5 + i * .6)) * (1 - ease(span(f, 12 + i * .3, 14.4 + i * .3))); clump(s.im, x, y + 7 * (1 - k), w * k, h * k)
    rings("front")
    if g > .5: p = Pen(); p.oval(16, 22, 4.8, (34, 22, 26), 5.4); s.im.alpha_composite(shrink(p.im, False))
    px(s.im, TINY, 12, 17, C)
    if 9 <= f <= 15: [leaf(s.im, x, y + (f - 9) * 2, i + f) for i, (x, y) in enumerate(((5, 16), (26, 13))) if y + (f - 9) * 2 < 27]
    return s.done()


def river_through_all_years(f):
    """0 the ring moon over a dry bed; 1-6 the flood runs down the bed toward us with a white crest; 6-12 full river, a trunk rolls down it, nearer and bigger; 12-15 it drains from the far end. The guardian watches from the bank"""
    s = Scene("Ultimate", SPRING, f, "stars", sky=(70, 90, 190)); full = ease(span(f, 1, 5)) * (1 - ease(span(f, 11, 15)))
    p = Pen(); slice_(p, 19, 10.4, 7.6, .45 + .55 * full, tau / 16 * f / 4, n=3); s.put(p); d = ImageDraw.Draw(s.im); d.rectangle((3, 12, 28, 28), fill=(40, 88, 52)); d.line((3, 12, 28, 12), fill=(104, 160, 72)); d.line((3, 11, 28, 11), fill=K)
    [d.line((x, y, x + 1, y), fill=(74, 130, 58)) for x, y in ((25, 15), (27, 22), (24, 25), (5, 27), (4, 22), (26, 18))]
    a, b = 11 + 19 * span(f, 0, 6), 11 + 19 * span(f, 11, 16)
    mid = lambda y: 18 + (1 + (y - 12) * .3) * sin((y - 12) / 16 * tau); wid = lambda y: 1.2 + (y - 12) * .36
    for y in range(12, 29):
        m, w = mid(y), wid(y); L, Q = round(m - w), round(m + w); d.line((L - 1, y, Q + 1, y), fill=(34, 26, 34)); d.line((L, y, Q, y), fill=(104, 72, 50))
        if b <= y <= a:
            for x in range(max(3, L), min(28, Q) + 1): u = (x - m) / w; z = sin(tau * (((y - 12) / 16) ** .7 * 3 - s.t * 3) + u * 1.6); s.im.putpixel((x, y), (W if y > a - 2.4 and a < 28 or x in (L, Q) else (200, 255, 248) if z > .62 else SPRING if z > -.35 else (36, 150, 200)) + (255,))
    if 5 <= f <= 12:                                      # the trunk: bark, and its rings turned to us
        v = (f - 5) / 7; y = 14.5 + 13 * v ** 1.3; x, r = mid(y), 1.5 + 2.2 * v; p = Pen(); root(p, [(x + r * 1.5 * cos(f * .8), y - r * 1.4), (x, y)], r * 1.8, r * 2, c=mix(BARK, WOOD, .5)); s.put(p); p = Pen(); slice_(p, x, y, r + .3, 1, f, n=2) if r > 2.6 else p.oval(x, y, r * .7, RING); s.im.alpha_composite(shrink(p.im, False))
    px(s.im, TINY, 4, 14, C); return s.done()


ICONS = [("wtree_elderroot_fist", "Elderroot Fist", "Extra", "The open root hand shoots forward on a long arm and shoves everyone in front of it.", elderroot_fist),
         ("wtree_rootbound_hold", "Rootbound Hold", "Extra", "Roots climb the legs of the foes at one spot and hold them still.", rootbound_hold),
         ("wtree_moss_mantle", "Moss Mantle", "Extra", "A thick coat of moss and bark takes the next blows and pushes close foes away.", moss_mantle),
         ("wtree_saplings_gift", "Sapling's Gift", "Extra", "A sapling pops up between friends and its fruit closes their wounds.", saplings_gift),
         ("wtree_thousandfold_rings", "Thousandfold Rings", "Unique", "Every ring is a wall. Wakes eight passives and holds seven attacks.", thousandfold_rings),
         ("wtree_keeper_of_the_canopy", "Keeper of the Canopy", "Unique", "The crown sees far and drops what it no longer needs. Five passives, five attacks.", keeper_of_the_canopy),
         ("wtree_oath_of_the_world_tree", "Oath of the World-Tree", "Ultimate", "Roots run deep. So does the oath. Two passives, three attacks.", oath_of_the_world_tree),
         ("wtree_the_river_through_all_years", "The River Through All Years", "Ultimate", "The rings count the years. The river remembers them. Two passives, three attacks.", river_through_all_years)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "World-Tree Guardian icons (scripted pixel art, preview only)", steps=(1, 4, 7, 12))
    if len(sys.argv) > 1:                                 # every frame, enlarged, then real size on dark and light, to look at
        big = [d[4] for d in done if len(d[4]) > 1]; y0 = len(big) * 392; im = Image.new("RGB", (8 * 196, y0 + 440), (90, 90, 100)); [im.paste(v.resize((192, 192), 0), (i % 8 * 196, r * 392 + i // 8 * 196)) for r, fr in enumerate(big) for i, v in enumerate(fr)]
        [im.paste(d[4][0].resize((384, 384), 0), (i * 392, y0)) for i, d in enumerate(done[:4])]
        for j, c in enumerate(((24, 26, 34), (226, 228, 232))): im.paste(c, (j * 400, y0 + 390, j * 400 + 390, y0 + 440)); [im.paste(d[4][7 if len(d[4]) > 1 else 0], (j * 400 + 10 + i * 46, y0 + 399)) for i, d in enumerate(done)]
        im.save(sys.argv[1])
