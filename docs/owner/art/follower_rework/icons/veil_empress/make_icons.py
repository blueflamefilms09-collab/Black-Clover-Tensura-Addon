"""Veil-Dancer Empress skill icons (preview only, scripted pixel art). usage: python make_icons.py [frames.png]
Shared kit for pen, frames and sheet; the empress, the Veilbow, the palace, the crown and the veils are drawn here."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
from icon_kit import *


def gif(fr, path):
    """The kit's palette gives the few green pixels no slot; here small areas count too and the greens have a reserved part."""
    seen = {}
    for x in fr:
        for n, c in x.getcolors(1 << 20): seen[c] = seen.get(c, 0) + 1 + n // 400
    def part(cs, n): im = Image.new("RGB", (len(cs), 1)); im.putdata(cs); return im.quantize(n, method=0).getpalette()[:n * 3]
    green = lambda c: c[1] > c[0] + 12 and c[1] > c[2] + 6; cols = [c for c, n in seen.items() for _ in range(min(n, 24))]; g = [c for c in cols if green(c)]; full = part([c for c in cols if not green(c)], 215) + (part(g, 40) if g else [])
    pal = Image.new("P", (1, 1)); pal.putpalette(full)                                         # the greens get 40 places of their own
    q = [x.quantize(palette=pal, dither=0) for x in fr]; q[0].save(path, save_all=True, append_images=q[1:], duration=TICKS * 50, loop=0)
icon_kit.gif = gif
ROSE, DEEP, SILVER, PEARL, MOON = (240, 112, 148), (190, 44, 92), (206, 212, 236), (250, 244, 250), (232, 234, 252)
SKIN, HAIR, NIGHT, PLUM, LEAF, LIGHT = (250, 214, 190), (62, 48, 92), (40, 62, 168), (150, 44, 84), (72, 176, 110), (255, 150, 214)
C = {"H": HAIR, "L": lit(HAIR, .36), "D": dim(HAIR, .5), "S": SKIN, "s": dim(SKIN, .22), "W": W, "E": (214, 40, 104), "b": (246, 158, 164), "M": (196, 54, 88), "P": PEARL, "R": DEEP, "r": ROSE, "V": SILVER, "v": dim(SILVER, .32), "K": K, "l": W, "G": GOLD, "g": dim(GOLD, .3)}
FACE = ["..LLHHHHHH..", ".LPHHHDHHPH.", "LLHHHHDHHHHD", "LHPHHHDHHPHD", "LHHHHDSDHHHD", "HHDHDSSSDHHD", "HDSWESSSWEHD", "HDSWESSSWEHD", "HDbSSSSSbsHD", "HD.SSMMSs.HD", "H...SSSs...D"]
FRONT = ["..LLHHHHHH..", ".LPHHDDHHPD.", "LLHHHDDHHHHD", "LHPHHDDHHPHD", "LHHHDSSDHHHD", "HHDDSSSSDDHD", "HDWESSSSEWHD", "HDWESSSSEWHD", "HDbSSSSSSbHD", "HD.SSMMSS.HD", "H...SSss...D"]
CROWN = ["l..l..l", "V.lWV.v", "VVVRVvv"]     # points, then a solid band that sits on the hair


def face(im, x, y, rows=FACE, shut=False, glow=None, crown=True):
    q = [r if not shut or i not in (6, 7) else "".join("S" if c in "WE" and i == 6 else "K" if c in "WE" else c for c in r) for i, r in enumerate(rows)]
    if crown: px(im, CROWN, x - 3, y - 2, C)
    px(im, q, x - 6, y, {**C, **({"W": glow, "E": W} if glow else {})})
    if crown: px(im, CROWN, x - 3, y - 2, C, False)       # again without outline: no black row between crown and hair


def veilbow(p, x, y, a, k=1.0, nock=None, glow=0.0):      # grip at (x, y), arrow points along a. Pearl back, woven rose light, gold clasps, a bud on each tip, a blossom on the grip
    d, n = (sin(a), cos(a)), (cos(a), -sin(a)); at = lambda v, w=0: (x + (d[0] * v + n[0] * w) * k, y + (d[1] * v + n[1] * w) * k); q = [at(.4 - 4.6 * (i / 8) ** 2, i) for i in range(-8, 9)]
    p.line([q[0], nock or at(-4.2), q[-1]], W, .7); p.line(q, SILVER, 2 * max(.8, k)); p.line(q[2:-2], mix(LIGHT, W, glow), 1.1 * max(.8, k)); [p.oval(*q[i], .95 * k, GOLD) for i in (4, 12)]; [p.oval(*q[i], 1.35 * k, ROSE) for i in (0, 16)]; p.oval(*at(.8), 1.5 * k, ROSE); p.oval(*at(.8), .6 * k, W); return q[0], q[-1]


def arrow(p, x, y, a, ln, w=1.9, shaft=W, feathers=True):                         # petal arrow, tip at (x, y): shaft of light, one rose petal as the head, two as the feathers
    d, n = (sin(a), cos(a)), (cos(a), -sin(a)); at = lambda v, o=0: (x + d[0] * v + n[0] * o, y + d[1] * v + n[1] * o); h = min(w * 2.4, ln * .5)
    p.line([at(-ln), at(-h * .6)], shaft, .9); p.poly([at(0), at(-h * .55, w), at(-h, 0), at(-h * .55, -w)], ROSE); p.poly([at(0), at(-h * .55, -w), at(-h, 0)], lit(ROSE, .55)); p.poly([at(0), at(-h * .55, w), at(-h, 0)], DEEP)
    if ln > 9 and feathers: p.poly([at(-ln + 2.6), at(-ln - .4, 1.7), at(-ln + .8), at(-ln - .4, -1.7)], ROSE)


def petals(s, pts, big=False):                            # single petals, placed pixel by pixel
    for i, (x, y) in enumerate(pts): px(s.im, (["lr.", "rrR", ".R."] if big else [["lr", ".R"], ["r.", "lR"]][i % 2]), x, y, {**C, "l": lit(ROSE, .7)})


def empress(x, y, t, arms=(-.5, .5), bow=None, draw=0, sway=0, shut=False, glow=None, lean=0, run=0, hair=0, k=.8, charge=0):
    """Feet at (x, y), 20 high, looking right. arms: angles, 0 = down, pi/2 = right, pi = up. bow = where it points: it sits in the front hand and the other hand pulls the string by draw (0..1), as on her card."""
    im = Image.new("RGBA", (32, 32)); hx, top = x + lean, y - 20; put = lambda p: im.alpha_composite(shrink(p.im)); w = .6 * sin(tau * t); p = Pen()
    lock(p, hx - 2, top + 5, 9 + hair, hair, 3.6, dim(HAIR, .3), t, 0, 9 - hair); lock(p, hx - 3, top + 3, 9 + hair, hair, 1.8, lit(HAIR, .25), t, 1, 7 - hair); put(p); p = Pen()
    lock(p, hx - 2, top + .6, 8 + hair, hair, 1.7, SILVER, t, 2, 3 - hair); lock(p, hx - 2, top, 8 + hair, hair, .8, W, t, 2, 2 - hair); put(p)          # the veil from her crown
    sh = [(x + lean * .7 - 2.7, y - 8.6), (x + lean * .7 + 2.7, y - 8.6)]; hand = [(sx + sin(a) * 5, sy + cos(a) * 5) for (sx, sy), a in zip(sh, arms)]; nock = None
    if bow is not None: g = (hand[1][0] + sin(bow) * .4, hand[1][1] + cos(bow) * .4); u = 3.4 + 4.6 * draw; nock = (g[0] - sin(bow) * u, g[1] - cos(bow) * u); hand[0] = nock if draw else hand[0]
    def arm(i):
        (sx, sy), (ax, ay) = sh[i], hand[i]; p = Pen(); m = ((sx + ax) / 2 - (1.6 if i == 0 and draw else 0), (sy + ay) / 2 + (1.8 if i == 0 and draw else 0)); p.limb([(sx, sy), m, (ax, ay)], SKIN if i == 0 else dim(SKIN, .1), 2.1); p.oval((m[0] + ax * 2) / 3, (m[1] + ay * 2) / 3, 1.2, SILVER); p.oval(ax, ay, 1.2, SKIN); put(p)
    p = Pen()                                             # bare feet, then the skirt: rose under, three silver veils over it
    for i in (1, 0): fx = x - 1.6 + 3.2 * i + (run * (2.6 if i else -3)); p.limb([(x - 1 + 2 * i, y - 4), (fx, y - .6)], SKIN if i else dim(SKIN, .15), 1.8); p.line([(fx, y - .3), (fx + 1.2, y - .3)], SKIN, 1.2)
    put(p); p = Pen(); a, b = x - 5 + sway + w - run, x + 4.6 + sway * .5 + w
    p.poly([(x - 2.4, y - 6.4), (x + 2.4, y - 6.4), (b, y - 1.4), (a, y - 1)], ROSE); p.poly([(x + .9, y - 6.4), (x + 2.4, y - 6.4), (b, y - 1.4), (x + 1.8 + sway * .3 + w, y - 1.2)], DEEP)
    p.poly([(x - 2.4, y - 6.4), (x - .9, y - 6.4), (a + 3, y - 1.1), (a - .6, y - 1.6)], SILVER); p.poly([(x + 1.6, y - 6.4), (x + 2.5, y - 6.4), (b + .6, y - 1.9), (b - 1.3, y - 1.4)], SILVER); p.line([(a + .2, y - 1.3), (b - .4, y - 1.7)], W, .8)
    p.poly([(x - 2.7 + lean * .7, y - 9.8), (x + 2.7 + lean * .7, y - 9.8), (x + 2.3, y - 6), (x - 2.3, y - 6)], SILVER); p.poly([(x + 1 + lean * .7, y - 9.8), (x + 2.7 + lean * .7, y - 9.8), (x + 2.3, y - 6), (x + 1, y - 6)], dim(SILVER, .3)); p.rect(x - 1 + lean * .5, y - 8.8, x + 1 + lean * .5, y - 7.4, DEEP); p.rect(x - 2.6, y - 6.8, x + 2.6, y - 5.6, ROSE); put(p)
    if not draw: arm(0)
    face(im, round(hx), round(top), shut=shut, glow=glow)
    if bow is not None: p = Pen(); tips = veilbow(p, *g, bow, k, nock, charge); put(p)
    arm(1); draw and arm(0)
    if bow is not None: d = ImageDraw.Draw(im); [d.line([(int(v[0]), int(v[1])), (int(nock[0]), int(nock[1]))], fill=W) for v in tips]      # the string: one clear bright pixel
    if draw: p = Pen(); arrow(p, g[0] + sin(bow) * 5, g[1] + cos(bow) * 5, bow, 10 + 3 * draw, 1.7); put(p); d.line([(int(nock[0]), int(nock[1])), (int(g[0] + sin(bow)), int(g[1] + cos(bow)))], fill=W)
    return im, hand


def full_moon(s, x, y, r, k=1.0, c=MOON):
    p = Pen(); p.oval(x, y, r, dim(c, .2)); p.oval(x - .6, y - .6, r - .8, mix(NIGHT, c, k)); p.oval(x - r * .3, y - r * .35, r * .36, mix(NIGHT, lit(c, .8), k))
    for a, b, q in ((.4, -.1, .2), (-.2, .45, .17), (.25, .5, .12), (-.55, .1, .12)): p.oval(x + a * r, y + b * r, r * q, dim(mix(NIGHT, c, k), .14))
    s.im.alpha_composite(shrink(p.im, False))
def twinkle(s, x, y, n=1, c=W): [s.im.putpixel((x + a, y + b), c + (255,)) for a, b in ((0, 0), (n, 0), (-n, 0), (0, n), (0, -n)) if 0 <= x + a < 32 and 0 <= y + b < 32]


def petal_shot(f):
    """Still. Her fist on the great bow, five petal arrows leaving it in a fan, loose petals curling off the middle one."""
    s = Scene("Extra", ROSE, 0, sky=(150, 50, 150)); q = [(11.2 - 6 * v * v, 15.5 + 11.4 * v) for v in (i / 8 for i in range(-8, 9))]
    p = Pen(); p.limb([(3, 18.6), (6, 17.8), (10.4, 16.4)], SKIN, 2); s.put(p); ImageDraw.Draw(s.im).line((5, 5, 5, 26), fill=W)
    p = Pen(); p.line(q, ROSE, 3.4); p.line([(x - .6, y) for x, y in q], PEARL, 2.5); [p.oval(q[i][0], q[i][1], 1.8, GOLD) for i in (4, 12)]; [p.oval(q[i][0], q[i][1], 1.5, DEEP) for i in (0, 16)]; s.put(p)
    p = Pen(); p.oval(11, 15.9, 2.3, SKIN, 2); s.put(p); [s.im.putpixel((x, 16), C["s"] + (255,)) for x in (10, 12)]
    for i in (0, 4, 1, 3, 2): j = i - 2; a = pi / 2 - j * .2; p = Pen(); arrow(p, 28.4 - .9 * abs(j), 13.4 + j * 4.9, a, 10.6 - .5 * abs(j), 2.2, feathers=False); s.put(p)
    petals(s, [(14, 18), (13, 22), (16, 25), (20, 26)]); return s.done()


def pearl_mirror(f):
    """Still. The pearl mirror held up by its handle: her own face looks out of the bright glass, a rose petal lies on it, its glare flies off."""
    s = Scene("Extra", ROSE, 0, "rays", sky=(226, 60, 150)); cx, cy = 16, 12; s.e.ellipse((4, 1, 28, 23), fill=(34, 26, 50)); s.bake()
    p = Pen(); p.rect(14.6, 20, 17.6, 29, ROSE); p.rect(14.6, 20, 15.6, 29, PEARL); p.rect(16.8, 20, 17.6, 29, DEEP); s.put(p)
    p = Pen(); p.oval(cx, cy, 9.2, (226, 158, 190), 9.2); s.put(p); p = Pen(); p.oval(cx, cy, 7.5, (70, 110, 214), 7.5); p.oval(cx, cy, 7, (138, 196, 255), 7); s.im.alpha_composite(shrink(p.im, False))
    for i in range(16): a = tau * (i + .5) / 16; px(s.im, ["WP", "Pp"], round(cx - 1 + 8.3 * cos(a)), round(cy - 1 + 8.3 * sin(a)), {"W": W, "P": (240, 232, 246), "p": (206, 176, 214)}, False)      # the pearls
    g = Image.new("RGBA", (32, 32)); p = Pen(); p.oval(16, 20.4, 4.6, SILVER, 3.6); g.alpha_composite(shrink(p.im)); px(g, [r[1:11] for r in FRONT], 11, 7, C); m = Pen(); m.oval(cx, cy, 6.9, W, 6.9); m = shrink(m.im, False).split()[3]
    g = tint(g, (164, 208, 255), .14); g.putalpha(ImageChops.multiply(m, g.split()[3])); s.im.alpha_composite(g)
    p = Pen(); p.line([(9.6, 13.4), (12.8, 6)], W, 1.3); s.im.alpha_composite(shrink(p.im, False)); petals(s, [(19, 14)], True)
    px(s.im, [".SSSSS.", "SssssSs", "SSSSSSs", ".ssssss"], 13, 25, C); [twinkle(s, *v) for v in ((5, 4), (26, 4), (26, 21), (5, 21))]; return s.done()


def veil_step(f):
    """Still. She darts out of a swirl of veils: two empty silver veils stand where she was, the beaded veil arches over them, her dress still sweeps back to them."""
    s = Scene("Extra", ROSE, 0, floor=(150, 70, 130), sky=(210, 60, 160))
    for x, c in ((5.6, (124, 118, 172)), (11, SILVER)):
        p = Pen(); p.poly([(x - 1.4, 10.6), (x + 1.4, 10.6), (x + 2.6, 14.6), (x + 2.2, 18), (x + 3.4, 28.6), (x - 4.6, 28.6), (x - 2.6, 18), (x - 2.8, 14.6)], c); p.poly([(x + .8, 10.8), (x + 2.6, 14.6), (x + 2.2, 18), (x + 3.4, 28.6), (x + 1.6, 28.6), (x + .8, 18)], dim(c, .4)); p.poly([(x - 1.2, 11), (x - .2, 11), (x - .8, 19), (x - 1.8, 28.6), (x - 3.4, 28.6), (x - 1.8, 18)], lit(c, .7)); p.oval(x + .4, 14.6, 1.5, dim(c, .75), 2); s.put(p)
    p = Pen(); q = [(4 + 21 * i / 16, 11.4 - 6.4 * sin(pi * i / 16) ** .6) for i in range(14)]; p.line(q, dim(SILVER, .3), 2.6); p.line([(a, b - .5) for a, b in q], SILVER, 1.5); s.put(p)
    for i in (1, 3, 5, 7, 9, 11): s.im.putpixel((int(q[i][0]), int(q[i][1])), (W if i % 4 == 1 else DEEP) + (255,))
    s.paste(empress(22.4, 26.4, .1, arms=(-.9, 1.9), lean=.4, sway=-1.2, hair=-3.5)[0])
    p = Pen(); p.poly([(20.2, 19.6), (24.8, 19.6), (27.4, 24), (29, 30), (10, 30), (15.6, 26.6), (18.6, 23.4)], ROSE); p.poly([(23, 19.6), (24.8, 19.6), (27.4, 24), (29, 30), (24.4, 30)], DEEP); p.poly([(20.2, 19.6), (21.2, 19.6), (19.8, 24), (16.6, 27.4), (12.4, 30), (10, 30), (15.6, 26.6), (18.6, 23.4)], SILVER); p.line([(21.8, 21.6), (20.6, 25.6), (18.6, 29)], lit(ROSE, .5), .9); s.put(p)
    d = ImageDraw.Draw(s.im)
    for x, y, n, c in ((12, 13, 4, W), (11, 17, 5, lit(ROSE, .5)), (12, 21, 5, W)): d.line((x, y, x + n, y), fill=c); d.line((x, y + 1, x + n - 2, y + 1), fill=K)      # the step: three streaks from the veils to her
    petals(s, [(4, 5), (9, 25)]); return s.done()


def bloom(p, x, y, r, a=0):                               # the shipped eight-petal rose, light and dark petals in turn, a wine line round each; a small inner cup and a gold heart
    wine = (112, 8, 48)
    def leaf(b, l, w, c, hi):
        u, v = cos(b), sin(b); at = lambda k, o: (x + u * l * k - v * w * o, y + v * l * k + u * w * o); q = [(.1, .1), (.45, .75), (.7, 1), (.88, .8), (1, .25), (1, -.25), (.88, -.8), (.7, -1), (.45, -.75), (.1, -.1)]
        g = [at(*z) for z in q]; p.poly(g, c); p.line([at(.5, .1), at(.82, .1)], hi, w * .55); p.line(g + g[:1], wine, .85)
    for i in range(8):
        b = a + tau * i / 8; k = -(cos(b) * .5 + sin(b) * .85); c = (255, 168, 192) if i % 2 else (244, 92, 136); c = lit(c, .25 * k) if k > 0 else mix(c, (206, 22, 84), -.75 * k); leaf(b, r, r * .345, c, mix(c, (255, 214, 224), .55 if k > -.3 else .2))
    p.oval(x, y, r * .36, wine); p.oval(x, y, r * .27, (222, 30, 92)); p.oval(x - .3, y - .3, r * .13, GOLD)


def rosebloom_heal(f):
    """Still. The rose stands open, her silver veil tied round its stem; petals and the green healing light fall from it."""
    s = Scene("Extra", ROSE, 0, "rays", sky=(150, 70, 200)); s.e.ellipse((5, 4, 22, 21), fill=(44, 14, 30)); s.bake(); p = Pen(); p.limb([(14, 14), (14, 29)], LEAF, 2); s.put(p)
    for q, h in ((-1, 21.4), (1, 21)): p = Pen(); shard(p, 14, 27, 14 + q * 11, h, 5.6, LEAF); s.put(p)
    p = Pen(); p.poly([(14, 24.4), (8, 25.6), (6.6, 28.2), (10, 27.6), (14.4, 26)], SILVER); p.poly([(14.6, 24.4), (20, 25.8), (22, 28.2), (18, 27.8), (14, 26)], dim(SILVER, .22)); p.oval(14.3, 25.2, 1.3, W); s.put(p)
    p = Pen(); bloom(p, 13.5, 13, 10.3, pi / 8); s.put(p); g = {"L": (150, 255, 180), "W": W, "G": (48, 208, 110)}
    px(s.im, ["..G..", "..L..", "GLWLG", "..L..", "..G.."], 23, 4, g); px(s.im, [".G.", "GWG", ".G."], 25, 14, g); petals(s, [(24, 20), (25, 25), (3, 24)]); return s.done()


LITTLE = [".HHHHHH..", "LHLHHHHH.", "LHHHHDDHD", "HHHDDSSHD", "HHDSESSED", "HHDSESSED", "HHDbSSSb.", "HHHSSMS..", "HHDDsss.."]      # her head at three quarters of the size, for scenes that need room
def little_empress(im, x, y, t, u, shut):                 # feet at (x, y), 18 high; u = arms rise 0..1, close to her body so the palace stays free
    p = Pen(); w = .5 * sin(tau * t); p.poly([(x - 1.8, y - 9), (x + 1.8, y - 9), (x + 1.6, y - 6), (x + 4.2 + w, y), (x - 4.6 + w, y), (x - 1.6, y - 6)], ROSE); p.poly([(x + .6, y - 6), (x + 1.6, y - 6), (x + 4.2 + w, y), (x + 1.8 + w, y)], DEEP)
    p.poly([(x - 1.6, y - 6), (x - .6, y - 6), (x - 2.4 + w, y), (x - 4.6 + w, y)], SILVER); p.rect(x - 1.8, y - 9, x + 1.8, y - 6.2, SILVER); im.alpha_composite(shrink(p.im))
    for q in (-1, 1): p = Pen(); p.limb([(x + q * 2, y - 8), (x + q * 3.6, y - 6.4 - 1.4 * u), (x + (3.9 if q > 0 else -3.6), y - 4 - 10 * u)], SKIN, 1.7); u > .5 and q < 0 or im.alpha_composite(shrink(p.im))
    X, Y = round(x) - 5, round(y) - 17; rows = [r.replace("E", "K" if i == 5 else "S") if shut and i in (4, 5) else r for i, r in enumerate(LITTLE)]
    cr = ["l..l..l", "VVVRVvv"]; px(im, rows, X, Y, C); px(im, cr, X, Y - 1, C); px(im, rows[1:2], X, Y + 1, C, False)


def mirror_lake_court(f):
    """0-2 the lake lies still under the moon, she touches it with one foot; 3-7 her arms rise and the palace rises out of the water; 8-10 it stands before the moon, whole, and once more in the lake; 11-15 it sinks back"""
    s = Scene("Unique", ROSE, f, "stars", sky=(48, 76, 200)); u = ease(span(f, 2, 7)) * (1 - ease(span(f, 11, 15))); cx = 20.5; my = 11
    p = Pen(); p.oval(cx, my, 6.9, (150, 172, 232)); p.oval(cx, my, 6.2, W); s.im.alpha_composite(shrink(p.im, False)); s.e.ellipse((14, 5, 27, 18), fill=(int(6 + 8 * u),) * 3); s.bake()
    h = round(13 * (1 - u)); navy = (40, 44, 118); lay = Image.new("RGBA", (32, 32)); d = ImageDraw.Draw(lay)      # the palace, pixel by pixel round x = 20.5; h = how far it is still under water
    for y, a, c in ((6, 0, GOLD), (7, 0, GOLD), (8, 1, navy), (9, 2, navy), (10, 3, navy), (11, 3, navy), (12, 5, SILVER), (13, 5, dim(SILVER, .35))): d.line((20 - a, y + h, 21 + a, y + h), fill=c)
    d.rectangle((16, 14 + h, 25, 19 + h), fill=(24, 24, 78)); [d.line((x, 14 + h, x, 19 + h), fill=GOLD) for x in (16, 19, 22, 25)]; [d.line((x, 10 + h, x, 11 + h), fill=ROSE) for x in (15, 26)]; d.line((18, 10 + h, 19, 9 + h), fill=(112, 124, 214)); d.line((18, 11 + h, 18, 10 + h), fill=(112, 124, 214))
    lay.paste((0, 0, 0, 0), (0, 19, 32, 32)); s.im.alpha_composite(lay)
    d = ImageDraw.Draw(s.im); d.rectangle((4, 19, 27, 27), fill=(30, 52, 138))
    for r in range(8):                                     # the mirror: the palace turned over, in darker blues with muted gold
        y = 18 - round(r * 1.6); wave = round(.8 * sin(tau * (s.t * 2 + r / 5))) if r > 2 and .02 < u < .98 else 0
        for x in range(14, 28):
            a = lay.getpixel((x, y)); m = hypot(x + .5 - 21, y + .5 - my) < 6.9; X = min(27, max(4, x + wave))
            if a[3]: s.im.putpixel((X, 20 + r), mix(a[:3], (22, 40, 118), .5) + (255,))
            elif m: s.im.putpixel((X, 20 + r), (104, 138, 220, 255))
    d.line((4, 19, 27, 19), fill=(150, 190, 255))
    for r in range(8): q = r // 4 + (r + f // 2) % 2 * (r > 1); d.line((20 - q, 20 + r, 21 + q, 20 + r), fill=mix((150, 184, 246), W, .35 + .6 * u))      # the white path of moonlight
    if 2 <= f <= 9: v = (f - 2) / 7; p = Pen(); ring(p, 8.5, 26.4, 3 + 9 * v, .8 + 2 * v, mix(W, (90, 140, 236), v * .8), .8); s.im.alpha_composite(shrink(p.im, False))
    petals(s, [(24 + round(sin(tau * s.t)), 24), (14 - round(sin(tau * s.t)), 22)]); little_empress(s.im, 9, 27.4, s.t, u, f < 3 or f > 13); return s.done()


def big_crown(im, x, y):                                  # y = lower rim row: the shipped crown, silver-white and grey, one ruby, a thin band of pearls and rose
    px(im, ["........lv........", "........lv........", "l...l...lV...l...v", "lv..lv..RR..lV..vv", "lV..lV.RrMR.lV..Vv", "lVV.lVVRrMRVVv.VVv", "lVVVVVVRMMRVVvVvvv", "lWVVVVVVMMVVVVVvvv", "WrWrWrWrWrWrWrWrWr"], x - 9, y - 8, {**C, "R": (222, 28, 84), "r": (255, 170, 196), "M": (150, 12, 62)})


HEADS["empress"] = [r.replace("HDSWESSSWEHD", "HDSWBSSWBSHD").replace("b", "S").replace("P", "H") for r in FACE]
EYES = {"open": ["KKKK", "WIEW", "WEEW", "WMMW"], "glow": ["KKKK", "LWWL", "LWWL", "LLLL"], "shut": ["SSSS", "SSSS", "KSSK", "SKKS"]}      # both eyes the same, 4 wide, irises in the middle
FACELOOK = Look(SKIN, HAIR, (222, 48, 112), ROSE, PLUM, SILVER, front="empress", back="long")
def empress_of_petals(f):
    """0-3 eyes closed, petals circle in; 4 they become the crown, white flash; 5-10 she opens glowing eyes, the veils fall at both sides, the ruby pulses; 11-15 crown and veils break into petals again"""
    s = Scene("Unique", ROSE, f, "rays", sky=(240, 60, 140)); on = 4 <= f <= 11; fall = ease(span(f, 4, 7)) * (1 - ease(span(f, 11, 13))); y = 7 if f not in (4, 5) else 8
    s.paste(head(FACELOOK, 4, y, s.t, shut=not 5 <= f <= 12, eyes=(255, 96, 170) if f in (5, 6) else None))
    for x in (10, 18): px(s.im, EYES["glow" if f in (5, 6) else "open" if 7 <= f <= 12 else "shut"], x, y + 12, {**C, "I": (255, 150, 190), "L": (255, 96, 170)}, False); s.im.paste(SKIN + (255,), (x, y + 11, x + 4, y + 12))
    for i, (a, b) in enumerate(((6, 15), (6, 19), (25, 14), (25, 18))): px(s.im, ["W"], a, b, C, False)                                                            # pearls in her hair
    if fall > .05:                                        # the two silver veils of the old icon
        for q in (-1, 1):
            p = Pen(); X = lambda v: 16 + q * v; L = 12 + 18 * fall; w = .7 * sin(tau * s.t)
            for j, c in enumerate((dim(SILVER, .3), SILVER, W, mix(SILVER, ROSE, .35))): p.poly([(X(11.4 - j), 11), (X(10.4 - j), 11), (X(12.2 - j + w), L), (X(13.4 - j + w), L + 1.4 - j * .4)], c)
            s.put(p)
    if on: big_crown(s.im, 16, 13 if f != 4 else 12)
    if f in (5, 6, 7, 8, 9): k = (1, .5, .1, .25, .1)[f - 5]; s.e.ellipse((13, 7, 18, 13), fill=tuple(int(v * k * .6) for v in (255, 90, 150)))
    if f == 4: p = Pen(); burst(p, 16, 10, 11, LIGHT); s.im.alpha_composite(shrink(p.im, False))
    if not on or f == 11:                                 # petals in a ring that closes on the crown's place, or leaves it
        v = f / 4 if f < 4 else 1 - (f - 11) / 5; r = 14 - 7.5 * v; n = 9
        petals(s, [(15 + r * cos(tau * (i / n + s.t * 1.5)), 8 + r * .55 * sin(tau * (i / n + s.t * 1.5)) + 3 * (1 - v)) for i in range(n)], False)
    elif f > 4: v = (f - 4) / 7; petals(s, [(15 + (5 + 12 * v) * cos(a), 12 + (4 + 12 * v) * sin(a)) for a in (.5, 2.7, 3.7, 5.7)], True)
    return s.done()


DIVE = [".f........", "fpf.......", ".fp.......", "...p......", "....p.....", ".....rr...", ".....Rrr..", "......Rrr.", ".......Rr.", ".........r"]      # one petal arrow flying down to the right, pixel by pixel
def dive(im, x, y):                                       # outlined only on the shadow side (below)
    c = {"f": lit(ROSE, .5), "F": ROSE, "p": (255, 214, 232), "r": ROSE, "R": DEEP}; px(im, [r.translate(str.maketrans("fFprR", "KKKKK")) for r in DIVE], x, y + 1, C, False); px(im, DIVE, x, y, c, False)


def ten_thousand_petal_arrows(f):
    """0-3 she draws, the moon fills behind the bow; 4 the one arrow leaves; 5 the moon bursts into light; 6-11 rows of petal arrows stream in from the upper left past the white moon; 12 only petals are left; 13-15 back to her"""
    s = Scene("Ultimate", ROSE, f, "stars", floor=(150, 90, 190), sky=(90, 60, 210))
    if 5 <= f <= 12:
        d = ImageDraw.Draw(s.im); g = f - 6
        if 6 <= f <= 11:                                  # the thousands behind: small, dim, no outline
            for c in range(-20, 24, 4):
                for n in range(-1, 5): x = 3 * g + n * 7 + c % 3 * 2 - 6; y = x - c; x < 26 and y < 24 and x - c < 6 * g + 12 and d.line((x, y, x + 2, y + 2), fill=(150, 70, 130))
        k = 1 if f < 12 else .75; p = Pen(); [p.oval(18.5, 12.6, r - (f in (5, 12)), mix(NIGHT, c, k)) for r, c in ((9.4, (96, 128, 206)), (8.3, (178, 204, 248)), (6.9, W))]; s.im.alpha_composite(shrink(p.im, False)); d = ImageDraw.Draw(s.im)
        for x, y in ((21, 9), (22, 9), (22, 10), (16, 15), (17, 15)): s.im.putpixel((x, y), mix(NIGHT, (222, 230, 250), k) + (255,))
        if f == 5: p = Pen(); burst(p, 18.5, 12.6, 12, LIGHT); s.im.alpha_composite(shrink(p.im, False))
        for lane, off in ((-18, 1), (-11, 7), (-4, 1), (13, 13)):    # neat rows; the middle of the moon stays free
            for n in range(4):
                x = 4 * g + off - 12 * n; y = x - lane
                if not 6 <= f <= 11: continue
                if y + 9 < 26 and x < 28: dive(s.im, x, y)
                elif f > 7 and 26 <= y + 9 < 30 and x + 6 < 26: px(s.im, ["l.r", ".W.", "r.l"], x + 5, 24, {"l": LIGHT, "r": ROSE, "W": W}, False)      # it bursts on the floor
        if f >= 11: petals(s, [(5 + 5 * i, 12 + i * 7 % 11 - 2 * (f - 11)) for i in range(5)])
        return s.done()
    full_moon(s, 20.4, 11.4, 7.2, {0: .45, 1: .6, 2: .8, 3: 1, 4: 1, 13: .7, 14: .55, 15: .45}[f]); s.bake()
    dr = {0: .35, 1: .7, 2: 1, 3: 1, 15: .1}.get(f, 0); aim = 1.75
    s.paste(empress(9.4, 27.2, s.t, arms=(-1.3 if f in (4, 13) else -.6, aim), bow=aim, draw=dr, k=.98, charge=dr, sway=1.2 * sin(tau * s.t), hair=1.5 if f == 4 else 0, glow=LIGHT if f in (3, 4) else None)[0])
    if f == 4: p = Pen(); arrow(p, 27, 14, aim, 10, 2.3); s.put(p)
    if f > 12: petals(s, [(17 + 5 * i, 20 - i % 2 * 5 - (f - 13)) for i in range(3)])
    return s.done()


def moonlit_empress(f):
    """0-1 folded in her veils like a bud before a dark moon; 2-6 her arms rise, the veils sweep open and the moon fills; 7-10 light runs from her heart out over the veils; 11-15 they fold again"""
    s = Scene("Ultimate", ROSE, f, "stars", sky=(90, 80, 230)); u = pop(span(f, 1, 6)) * (1 - ease(span(f, 11, 16))); w = tau * s.t
    full_moon(s, 16, 15, 10.6, .3 + .7 * u, (120, 132, 184)); p = Pen(); p.oval(16, 15, 10.6, mix((150, 164, 214), W, .2 + .8 * u)); p.cut(17.3, 16.5, 10.6); s.im.alpha_composite(shrink(p.im, False))      # the white crescent of the old icon on its upper left edge
    p = Pen(); ring(p, 16, 14.6, 7.8, 7.6, ROSE, 1.1); s.im.alpha_composite(shrink(p.im, False))                       # the rose halo of the old icon
    hand = [(16 + q * (2.6 + 7.8 * u), 21 - 9.6 * u) for q in (-1, 1)]; hy = 10 - round(u)
    p = Pen(); p.poly([(11.5, hy + 5), (20.5, hy + 5), (22, 21), (10, 21)], dim(HAIR, .25)); s.put(p); gown = (66, 48, 142)
    p = Pen(); p.poly([(13.4, 17), (18.6, 17), (21, 30), (11, 30)], gown); p.poly([(17, 17), (18.6, 17), (21, 30), (18, 30)], dim(gown, .4)); p.poly([(13.4, 17), (14.6, 17), (13.4, 30), (11, 30)], lit(gown, .25)); p.rect(13.2, 19.6, 18.8, 20.8, ROSE); p.rect(15.3, 17.6, 16.7, 19, DEEP); p.line([(16, 21), (16, 29)], SILVER, .8); s.put(p)
    for i, q in enumerate((-1, 1)):                       # veils: five pleats hanging from each hand, pearl hem
        X, Y = hand[i]; o, n = 16 + q * (6.5 + 6.6 * u + .5 * sin(w * 2)), 16 + q * (-.6 + 5.6 * u); p = Pen(); cs = (dim(SILVER, .36), SILVER, W, SILVER, mix(SILVER, ROSE, .45)); m = 16 + q * 2.6
        for j, c in enumerate(cs): a, b = j / 5, (j + 1) / 5; T = lambda v: (X + (m - X) * v, Y + (17.4 - Y) * v ** .7 + 2 * u * sin(pi * v)); B = lambda v: (o + (n - o) * v, 28 - 1.2 * abs(sin(5 * pi * v / 2 + w)) - 1.4 * (1 - v)); p.poly([T(a), T(b), B(b), B(a)], c)
        if 7 <= f <= 10:
            v = 1 - (f - 6) / 4; T2, B2 = T(v), B(v); T3, B3 = T(min(1, v + .3)), B(min(1, v + .3)); p.poly([T2, T3, B3, B2], LIGHT); p.poly([T2, T(v + .12), B(v + .12), B2], W)
        s.put(p); [s.im.putpixel((min(27, max(4, int(o + (n - o) * v))), 26), (ROSE if j % 2 else PEARL) + (255,)) for j, v in enumerate((.1, .35, .6, .85))]
    if u > .25:
        for i, q in enumerate((-1, 1)): X, Y = hand[i]; p = Pen(); p.limb([(16 + q * 2.6, 17.6), (16 + q * (3.4 + 2.6 * u), 17 - .6 * u), (X, Y)], SKIN, 2.2); p.oval(X, Y + .8, 1.4, SILVER); p.oval(X, Y - .4, 1.3, SKIN); s.put(p)
    face(s.im, 16, hy, FRONT, shut=u < .5, glow=LIGHT if 6 <= f <= 9 else None)
    if f in (6, 7): p = Pen(); burst(p, 16, 22, 4 - (f - 6) * .8, LIGHT); s.put(p)
    petals(s, [(5 + round(sin(w)), (5 + f) % 24 + 3), (25 - round(sin(w)), (17 + f * 1.5) % 24 + 3)]); return s.done()


ICONS = [("veil_petal_shot", "Petal Shot", "Extra", "Five petal arrows leave the bow of light in a fan.", petal_shot),
         ("veil_pearl_mirror", "Pearl Mirror", "Extra", "A mirror framed in pearls: extra hearts for her, and its glare pushes away anyone close.", pearl_mirror),
         ("veil_veil_step", "Veil Step", "Extra", "She blinks away in a swirl of veils and slows the foes where she comes out.", veil_step),
         ("veil_rosebloom_heal", "Rosebloom Heal", "Extra", "Rose petals fall and heal her and her allies.", rosebloom_heal),
         ("veil_mirror_lake_court", "Mirror-Lake Court", "Unique", "Her court rises out of the mirror-still lake. Wakes eight passives and holds seven moves.", mirror_lake_court),
         ("veil_empress_of_petals", "Empress of Petals", "Unique", "Petals become her crown and veils. Wakes five passives and holds five moves.", empress_of_petals),
         ("veil_ten_thousand_petal_arrows", "Ten Thousand Petal Arrows", "Ultimate", "One arrow into the full moon, and it pours down petal arrows. Two passives and three huge attacks.", ten_thousand_petal_arrows),
         ("veil_moonlit_empress", "Veil of the Moonlit Empress", "Ultimate", "She opens veils of moonlight that protect and heal everyone near her. Two passives and three moves.", moonlit_empress)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Veil-Dancer Empress icons (scripted pixel art, preview only)", steps=(2, 5, 8, 10))
    if len(sys.argv) > 1:                                 # every frame, enlarged, to look at
        big = [d[4] for d in done if len(d[4]) > 1]; im = Image.new("RGB", (8 * 196, len(big) * 392 + 256), (90, 90, 100)); [im.paste(v.resize((192, 192), 0), (i % 8 * 196, r * 392 + i // 8 * 196)) for r, fr in enumerate(big) for i, v in enumerate(fr)]
        [im.paste(d[4][0].resize((256, 256), 0), (i * 260, len(big) * 392)) for i, d in enumerate(v for v in done if len(v[4]) == 1)]; im.save(sys.argv[1])
