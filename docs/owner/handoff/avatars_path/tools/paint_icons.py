"""All ability icons of Creator of Avatars and God of Avatars, painted with our own shapes: every part gets light, shine, edge and shadow.
64 x 64, 12 moving frames, 3 ticks each.  python tools/paint_icons.py [names]   (needs pillow, numpy, scipy)
Writes assets/... and the previews images/icons.gif and images/icons_still.png."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from art import *
from art import blur

SOUL, SOUL2, SILVER, VIO, TEAL, BLOOD, HOLY, EMBER = (120, 220, 255), (70, 150, 230), (200, 214, 232), (170, 90, 255), (60, 200, 190), (200, 16, 40), (255, 236, 150), (255, 120, 40)

# ---------------- the plate every icon sits on: a soul crystal with six sides
def hexa(x, y, r, a0=-pi / 2): return poly(*[v for i in range(6) for v in (x + r * cos(a0 + i * pi / 3), y + r * sin(a0 + i * pi / 3))])
def plate(ult, w):
    """the soul crystal: bevelled rim, a deep inner glass lit from the middle, and the thread web of one mind behind every icon"""
    c = Art(); g = .5 + .5 * sin(w); rim, deep, lite, thread = ((226, 176, 64), (30, 10, 46), (92, 44, 130), (200, 140, 255)) if ult else (SILVER, (8, 34, 56), (34, 98, 132), (130, 220, 255))
    if ult:
        c.glow(hexa(32, 33, 29), (190, 90, 255), 2.4, .3 + .3 * g)
    c.put(hexa(32, 33, 29), rim, .9, 1.3); c.flat(np.clip(hexa(32, 33, 27.6) - hexa(32, 33, 26.4), 0, 1), tuple(min(255, v + 50) for v in rim), .8)  # bright inner bevel
    c.put(hexa(32, 33, 25.4), deep, .2, .5, .7, 0, .5)
    inner = hexa(32, 33, 25); c.over(np.clip(blur(ell(32, 30, 15), 5 * Q) * 1.4, 0, 1) * inner * .85, lite)   # light from inside the glass
    V = [(32 + 18 * cos(-pi / 2 + i * pi / 3), 33 + 18 * sin(-pi / 2 + i * pi / 3)) for i in range(6)]
    for i, (x, y) in enumerate(V):  # the web: six knots tied to the middle; a pulse runs along it
        c.flat(line(.5, 32, 33, x, y) * inner, thread, .18); c.flat(line(.5, x, y, *V[(i + 1) % 6]) * inner, thread, .14); c.flat(ell(x, y, .9), thread, .35)
        t = ((w / TAU) * 2 + i / 6) % 1; c.flat(ell(32 + (x - 32) * t, 33 + (y - 33) * t, .8), (255, 255, 255), .35 * sin(t * pi))
    for i in range(6):  # facets of the rim catch the light one after the other
        a = -pi / 2 + i * pi / 3; f = max(0, sin(w - i))
        c.flat(line(1, 32 + 27.6 * cos(a), 33 + 27.6 * sin(a), 32 + 27.6 * cos(a + pi / 3), 33 + 27.6 * sin(a + pi / 3)), (255, 255, 255), .35 * f)
    return c

def crown(c, w):
    """a real crown sitting on the top tip of the plate: a band, three clear points with gems"""
    m = np.maximum(poly(21, 12.5, 21, 3, 26.5, 8, 32, 0.5, 37.5, 8, 43, 3, 43, 12.5), rbox(20, 10, 44, 14.5, 1.2))
    c.put(m, GOLD, 1, 1.2, 1, .5); c.flat(rbox(21, 11.2, 43, 13.3, .8), (170, 110, 30), .6)
    for x, y, col in ((21, 3.4, (120, 220, 255)), (32, 1.6, (255, 80, 200)), (43, 3.4, (120, 220, 255))): c.glow(ell(x, y, 1.6), col, 1, .6 + .3 * sin(w + x)); c.flat(ell(x, y, 1.3), col); c.flat(ell(x - .4, y - .4, .5), (255, 255, 255))
    for x in (26, 32, 38): c.flat(ell(x, 12.3, .9), (255, 90, 120))

# ---------------- people: the maker solid, the avatars as glowing copies
def body(x, y, k):
    """a real figure: head apart from the shoulders, arms, two legs"""
    return np.maximum.reduce([ell(x, y - 11.6 * k, 3.9 * k, 4.3 * k), curve(x, y - 7.2 * k, x - 6.6 * k, y - 6 * k, x - 6 * k, y + 1 * k, x - 3.8 * k, y + 5.4 * k, x + 3.8 * k, y + 5.4 * k, x + 6 * k, y + 1 * k, x + 6.6 * k, y - 6 * k),
                              line(2.6 * k, x - 6.6 * k, y - 4.6 * k, x - 8 * k, y + 5 * k), line(2.6 * k, x + 6.6 * k, y - 4.6 * k, x + 8 * k, y + 5 * k),
                              line(3.2 * k, x - 2.3 * k, y + 4 * k, x - 2.7 * k, y + 14 * k), line(3.2 * k, x + 2.3 * k, y + 4 * k, x + 2.7 * k, y + 14 * k)])
def person(c, x, y, k, col=SILVER, shine=.6):
    m = body(x, y, k); c.put(m, col, shine, 1.1); c.flat(np.clip(m - nshift(m, (-.9 * Q, -.9 * Q), order=1), 0, 1), (255, 255, 255), .45)  # rim light
def copy_(c, x, y, k, a=.7, col=SOUL):
    """an avatar: same shape, made of soul light, with bands of light running down it"""
    m = body(x, y, k); c.glow(m, col, 1.6, .5 * a); c.over(m * min(1, .55 + a), tuple(v * .22 for v in col)); c.over(m * .55 * a, col)
    band = mask(lambda d: [d.rectangle([0, int((y - 16 * k + i * 4.5 * k) * Q), Z, int((y - 15 * k + i * 4.5 * k) * Q)], fill=255) for i in range(8)])
    c.over(m * band * .35 * a, (230, 250, 255)); c.over(np.clip(m - nshift(m, (1.2 * Q, 1.2 * Q), order=1), 0, 1) * a, (240, 252, 255))
def orb(c, x, y, r, col=SOUL, a=1.0): c.glow(ell(x, y, r), col, 1.4, .8 * a); c.flat(ell(x, y, r * .6), (255, 255, 255), a)
def arrow(c, x, y, a, L, col, w=2.4):
    T = lambda *v: turn([(x if i % 2 == 0 else y) + q for i, q in enumerate(v)], a, x, y)
    c.put(line(w, *T(0, 0, L - 4, 0)), col, .8); c.put(poly(*T(L, 0, L - 6, -4, L - 6, 4)), col, .9)

P = {}
def icon(f): P[f.__name__] = f; return f

# ================= the skills themselves
@icon
def avatar(c, w, b):
    d = 9 + 2.4 * sin(w)
    for s in (-1, 1): copy_(c, 32 + s * d, 36, .86, .55 + .25 * b)
    c.flat(line(.7, 32 - d, 24, 32, 22, 32 + d, 24), (160, 230, 255), .6); person(c, 32, 35, 1.05)
@icon
def sovereign(c, w, b):
    for i in range(6):
        a = w / 3 + i * TAU / 6; x, y = 32 + 17 * cos(a), 36 + 7 * sin(a)
        if sin(a) < 0: copy_(c, x, y - 2, .5, .45, VIO)
    person(c, 32, 36, .95, (230, 220, 240)); c.put(poly(25.6, 20, 27, 14, 29.6, 18, 32, 12.6, 34.4, 18, 37, 14, 38.4, 20), GOLD, 1, 1.1)
    for i in range(6):
        a = w / 3 + i * TAU / 6; x, y = 32 + 17 * cos(a), 36 + 7 * sin(a)
        if sin(a) >= 0: copy_(c, x, y - 2, .5, .75, VIO)
# ================= modes
@icon
def make_avatar(c, w, b):
    q = (w / TAU) % 1; m = body(32, 37, 1.05); cut = mask(lambda d: d.rectangle([0, (58 - 40 * q) * Q, Z, Z], fill=255))
    c.over(m * .4, SOUL2); c.over(np.clip(m - nshift(m, (1.2 * Q, 1.2 * Q), order=1), 0, 1) * .7, (200, 240, 255)); c.glow(m * cut, SOUL, 1.6, .8); c.over(m * cut * .95, (200, 244, 255)); y = 58 - 40 * q; c.glow(line(1.6, 14, y, 50, y), SOUL, 1.4, .9); c.flat(line(1.2, 14, y, 50, y), (255, 255, 255), 1)
    R = random.Random(3)
    for i in range(9): x = R.uniform(14, 50); yy = 56 - ((R.uniform(0, 40) + 40 * q * 1.4) % 42); star(c, x, yy, 1.6, (200, 240, 255), .7)
@icon
def focus(c, w, b):  # your mind moves to the avatar: two small arrows turning between you and it
    person(c, 16, 37, .78); copy_(c, 48, 37, .78, .95)
    a = (w / TAU) * pi
    for col, a0 in ((GOLD, a), (SOUL, a + pi)):
        c.put(arc(32, 34, 5.6, a0 + .35, a0 + pi - .35, 1.6), col, .8, .6, .6, .3)
        e = a0 + pi - .35; hx, hy = 32 + 5.6 * cos(e), 34 + 5.6 * sin(e); t = e + pi / 2
        c.put(poly(hx + 3.2 * cos(t), hy + 3.2 * sin(t), hx + 2.4 * cos(t + 2.2), hy + 2.4 * sin(t + 2.2), hx + 2.4 * cos(t - 2.2), hy + 2.4 * sin(t - 2.2)), col, .9, .6, .6, .3)
@icon
def avatar_cloud(c, w, b):  # shared storage: items go up and come down far away
    c.put(np.maximum.reduce([ell(22, 26, 9), ell(33, 20, 11), ell(43, 27, 9), rbox(15, 24, 50, 36, 6)]), (220, 236, 250), .4, .9)
    c.put(rbox(20, 42, 44, 56, 2), WOOD, .6, 1.1); c.put(rbox(20, 42, 44, 47, 2), (150, 100, 56), .7); c.put(rbox(30, 45, 34, 50, 1), GOLD, 1)
    for i, x in enumerate((26, 38)):
        t = ((w / TAU) + i / 2) % 1; y = 40 - 14 * t if i == 0 else 26 + 14 * t; c.glow(ell(x, y, 2.4), SOUL, 1.4, .8); c.put(rbox(x - 1.6, y - 1.6, x + 1.6, y + 1.6, .6), (200, 240, 255), .8)
@icon
def convergence(c, w, b):
    q = .5 + .5 * sin(w)
    for i in range(4):
        a = pi / 4 + i * pi / 2; r = 22 - 9 * q; copy_(c, 32 + r * cos(a), 35 + r * sin(a) * .8, .42, .8)
    c.glow(ell(32, 35, 5), SOUL, 2, .5 + .4 * q); person(c, 32, 35, .6, (240, 244, 252))
@icon
def projection(c, w, b):
    person(c, 32, 40, .8); m = body(32, 35, 1.25); s = .5 + .5 * sin(w * 2)
    c.glow(m, VIO, 2.2, .3 + .2 * b); c.over(m * (.25 + .15 * s), (190, 140, 255)); c.over(np.clip(m - nshift(m, (1.4 * Q, 1.4 * Q), order=1), 0, 1), (240, 220, 255))
@icon
def dismiss(c, w, b):
    q = (w / TAU) % 1; m = body(32, 38, 1.0); cut = mask(lambda d: d.rectangle([0, (20 + 38 * q) * Q, Z, Z], fill=255))
    c.glow(m * cut, SOUL, 1.4, .6); c.over(m * cut * .8, (190, 240, 255)); R = random.Random(7)
    for i in range(12): x = R.uniform(20, 44); y = (20 + 38 * q) - ((R.uniform(0, 30) + 60 * q) % 30); star(c, x, y, 1.4, (220, 245, 255), .8 * (1 - q * .5))
    c.put(arc(32, 12, 7, pi * .15, pi * .85, 1.6), SILVER, .8)
@icon
def deploy(c, w, b):  # the stored avatar steps out of a circle on the ground
    q = .5 + .5 * sin(w); c.glow(ell(32, 52, 18, 5), SOUL, 2, .5 + .3 * q); c.put(ring(32, 52, 16, 1.4, 4.4), (180, 236, 255), .9)
    m = body(32, 44 - 6 * q, 1.0); cut = mask(lambda d: d.rectangle([0, 0, Z, 52 * Q], fill=255)); c.glow(m * cut, SOUL, 1.6, .5); c.over(m * cut * .85, (200, 244, 255))
    c.over(np.clip(m - nshift(m, (1.2 * Q, 1.2 * Q), order=1), 0, 1) * cut, (240, 252, 255))

# ================= always on
@icon
def mind_hub(c, w, b):
    for i in range(6):
        a = i * TAU / 6 + .3; x, y = 32 + 19 * cos(a), 33 + 19 * sin(a); c.flat(line(1.1, 32, 33, x, y), (150, 220, 255), .7)
        t = ((w / TAU) * 2 + i / 6) % 1; orb(c, 32 + (x - 32) * t, 33 + (y - 33) * t, 1.2, SOUL, .9); c.put(ell(x, y, 3.2), SOUL2, .9); c.flat(ell(x, y, 1.2), (14, 30, 50))
    c.put(curve(19, 33, 25, 26, 32, 24, 39, 26, 45, 33, 39, 40, 32, 42, 25, 40), (246, 248, 252), .4, .8); c.put(ell(32, 33, 5.4), TEAL, .9); c.flat(ell(32, 33, 2.4), (10, 20, 30)); c.flat(ell(30.4, 31.4, 1.1), (255, 255, 255))
@icon
def mind_fortress(c, w, b):
    S = curve(32, 12, 19, 17, 15, 17, 16, 31, 21, 44, 32, 54, 43, 44, 48, 31, 49, 17, 45, 17); c.glow(S, SOUL, 2.6, .4 + .3 * b); c.put(S, (52, 120, 190), .9, 1.2)
    for j in range(3):
        for i in range(4): x, y = 22 + i * 6.6 + 3.3 * (j % 2), 22 + j * 8; c.over(hexa(x, y, 3.2) * S * .5, (150, 230, 255))
    for i in range(3): a = w + i * TAU / 3; r = 22 + 2 * sin(w * 3); x, y = 32 + r * cos(a), 33 + r * sin(a); c.flat(line(1.6, x, y, x + 3 * cos(a), y + 3 * sin(a)), (255, 80, 60))
@icon
def shared_traits(c, w, b):
    for k, x in ((-1, 20), (1, 44)): copy_(c, x, 40, .6, .5 + .3 * b)
    S = curve(32, 16, 23, 19, 21, 30, 24, 42, 32, 50, 40, 42, 43, 30, 41, 19); c.put(S, SILVER, .9, 1.2); c.put(line(3, 32, 20, 32, 46), (120, 160, 210), .8); c.put(line(3, 25, 30, 39, 30), (120, 160, 210), .8)
    for k in (-1, 1): c.flat(arc(32 + k * 12, 40, 9, pi * (.9 if k > 0 else -.1), pi * (1.4 if k > 0 else .4), 1.2), SOUL, .6 + .4 * b)
@icon
def karma(c, w, b):
    person(c, 32, 46, .6, (240, 236, 220))
    for i, x in enumerate((14, 50)): copy_(c, x, 48, .42, .8)
    for i in range(8):
        t = ((w / TAU) + i / 8) % 1; x0 = 14 if i % 2 else 50; x = x0 + (32 - x0) * t; y = 40 - 20 * sin(t * pi) * .8 - 6 * t; c.glow(ell(x, y, 1.6), GOLD, 1.2, .8); c.flat(ell(x, y, 1), (255, 250, 220))
    c.glow(ell(32, 20, 6), GOLD, 2.4, .4 + .4 * b); coin(c, 32, 20, 5.2)
@icon
def persona(c, w, b):
    for s, col, mood in ((-1, (246, 240, 226), 1), (1, (60, 40, 70), -1)):
        x = 32 + s * 8; y = 33 + s * 2 + 1.2 * sin(w + s); c.put(curve(x, y - 13, x - 10, y - 9, x - 10, y + 4, x, y + 13, x + 10, y + 4, x + 10, y - 9), col, .7, 1.1)
        dark = (20, 10, 20) if mood > 0 else (255, 200, 120)
        for e in (-1, 1): c.flat(curve(x + e * 4.6 - 2.6, y - 3, x + e * 4.6, y - 5 - mood, x + e * 4.6 + 2.6, y - 3, x + e * 4.6, y - 1.4), dark)
        c.flat(arc(x, y + 2 - 4 * mood, 4.4, pi * .2 if mood > 0 else pi * 1.2, pi * .8 if mood > 0 else pi * 1.8, 1.4), dark)
# ================= Sovereign powers
@icon
def legion(c, w, b):  # back rows smaller and darker, each row stands in front of the one behind
    for row, (y, k, a, n, gap) in enumerate(((28, .4, .5, 4, 9.5), (37, .48, .7, 3, 12), (48, .58, .95, 2, 15))):
        for i in range(n): x = 32 + (i - (n - 1) / 2) * gap; copy_(c, x, y + .8 * sin(w + i + row), k, a, VIO if row < 2 else SOUL)
@icon
def barrage(c, w, b):
    c.put(ring(32, 33, 7, 2), BLOOD, 1); c.put(ring(32, 33, 3, 1.6), BLOOD, 1); q = (w / TAU) % 1
    for i in range(8):
        a = i * TAU / 8 + .2; r = 26 - 16 * ((q + i / 8) % 1); x, y = 32 + r * cos(a), 33 + r * sin(a); c.glow(line(2, x, y, x + 5 * cos(a), y + 5 * sin(a)), VIO, 1.2, .8); c.flat(line(1.2, x, y, x + 5 * cos(a), y + 5 * sin(a)), (240, 220, 255))
    star(c, 32, 33, 3 + 4 * b, (255, 220, 220), b)
@icon
def two_faces(c, w, b):
    L = mask(lambda d: d.rectangle([0, 0, 32 * Q, Z], fill=255)); H = curve(32, 12, 19, 18, 17, 32, 22, 46, 32, 54, 42, 46, 47, 32, 45, 18)
    t = Art(); t.put(H, SILVER, .9, 1.2); c.over(t.a * L, t.rgb); t = Art(); t.put(H, (150, 26, 40), .7, 1.2); c.over(t.a * (1 - L), t.rgb)
    c.put(rbox(19, 30, 31, 33, 1), (40, 50, 70), .3); c.put(poly(37, 18, 44, 5, 46, 20), BONE, .8); g = ell(39, 31, 2.6); c.glow(g, (255, 60, 30), 1.4, .6 + .4 * b); c.flat(g, (255, 210, 140))
    c.flat(line(1.2, 32, 10, 32, 56), (255, 240, 200), .7); c.flat(line(1.4, 36, 44, 42, 42), (40, 0, 10))
@icon
def vessel(c, w, b):
    f = .5 + .5 * sin(w); skull(c, 18, 25, .5, BONE, (100, 100, 120), 0); c.over(ell(18, 25, 9) * .5 * f, (14, 52, 76))
    arrow(c, 24, 34, .45, 14, GOLD); c.glow(body(44, 40, .8), SOUL, 2.4, .4 + .4 * b); person(c, 44, 40, .8, (230, 246, 255))
@icon
def trait_choice(c, w, b):  # three offers, you take one
    pick = int((w / TAU) * 3) % 3
    for k, x in enumerate((17, 32, 47)):
        on = k == pick; y = 36 - (4 if on else 0)
        if on: c.glow(ell(x, y, 8, 10), TEAL, 2.4, .5 + .4 * b)
        c.put(curve(x, y - 9, x - 7, y - 2, x - 7, y + 6, x, y + 10, x + 7, y + 6, x + 7, y - 2), (150, 100, 60) if on else (120, 104, 84), .7, 1.1)
        c.put(line(1.6, x, y - 8, x, y - 14), (110, 210, 100) if on else (100, 150, 96), .6); c.put(curve(x, y - 13, x - 6, y - 17, x - 6, y - 12, x - 2, y - 11), (130, 230, 110) if on else (110, 170, 104), .6)
        if on: orb(c, x, y + 1, 1.8, (210, 255, 240), .8)

# ================= the Tensura race families (both skills can make all of them)
def face(c, x, y, skin, rx=12, ry=14, eyes=(30, 20, 20), ey=0, shine=.5):
    c.put(ell(x, y, rx, ry), skin, shine, 1.1)
    for e in (-1, 1): c.flat(ell(x + e * rx * .38, y - 1 + ey, 1.9, 2.4), eyes); c.flat(ell(x + e * rx * .38 - .5, y - 1.8 + ey, .7), (255, 255, 255))
@icon
def race_human(c, w, b):
    face(c, 32, 35, (240, 196, 160)); c.put(curve(19, 32, 21, 20, 32, 16, 43, 20, 45, 32, 40, 25, 32, 23, 24, 25), (110, 70, 40), .5)
    c.flat(arc(32, 40, 4, .3, pi - .3, 1.2), (150, 70, 60)); c.glow(ring(32, 35, 17, 1, 19), SOUL, 1.4, .3 + .3 * b)
@icon
def race_elf(c, w, b):
    for e in (-1, 1): c.put(poly(32 + e * 11, 32, 32 + e * 23, 22 + sin(w) * .8, 32 + e * 12, 38), (238, 206, 170), .5)
    face(c, 32, 35, (244, 214, 184), 11, 14, (40, 130, 80)); c.put(curve(20, 30, 23, 19, 32, 16, 41, 19, 44, 30, 38, 24, 26, 24), (240, 220, 140), .6)
    c.put(curve(32, 14, 27, 9, 30, 5, 34, 8), (90, 200, 100), .6)
@icon
def race_dwarf(c, w, b):
    face(c, 32, 31, (230, 180, 140), 11, 11); c.put(curve(21, 32, 22, 46, 27, 54, 32, 57, 37, 54, 42, 46, 43, 32, 32, 38), (180, 90, 40), .5)
    c.put(curve(19, 28, 21, 16, 32, 12, 43, 16, 45, 28, 32, 25), STEEL, .9, 1.1); c.put(rbox(18, 26, 46, 30, 1), (150, 156, 170), .8)
    c.flat(line(1.6, 27, 40, 37, 40), (120, 50, 20))
@icon
def race_goblin(c, w, b):
    for e in (-1, 1): c.put(poly(32 + e * 9, 30, 32 + e * 25, 24 + e * 0 + 2 * sin(w), 32 + e * 10, 38), (120, 170, 70), .5)
    face(c, 32, 35, (130, 186, 80), 11, 13, (240, 200, 40)); c.flat(curve(27, 42, 32, 44, 37, 42, 32, 46), (50, 30, 20))
@icon
def race_orc(c, w, b):
    face(c, 32, 34, (110, 140, 80), 14, 14, (230, 60, 30), -2); c.put(rbox(20, 24, 44, 28, 2), (80, 100, 60), .4)
    for e in (-1, 1): c.put(curve(32 + e * 6, 42, 32 + e * 8, 34, 32 + e * 9, 41), BONE, .9)
    c.flat(ell(29.6, 37, 1.4, 1), (40, 30, 20)); c.flat(ell(34.4, 37, 1.4, 1), (40, 30, 20))
@icon
def race_ogre(c, w, b):
    for e in (-1, 1): c.put(curve(32 + e * 6, 22, 32 + e * 9, 10, 32 + e * 12, 4 + sin(w), 32 + e * 11, 16, 32 + e * 10, 24), BONE, .8)
    face(c, 32, 36, (200, 70, 60), 13, 14, (255, 220, 120), -1); c.put(curve(19, 30, 22, 22, 32, 20, 42, 22, 45, 30, 32, 27), (30, 20, 30), .4)
    c.flat(line(1.4, 27, 44, 37, 44), (70, 10, 10))
@icon
def race_giant(c, w, b):
    face(c, 32, 36, (170, 150, 130), 16, 17, (80, 200, 255), -2, .3); c.put(rbox(16, 24, 48, 30, 3), (130, 112, 96), .3)
    for i in range(4): c.flat(line(.8, 20 + i * 7, 44 + (i % 2) * 2, 24 + i * 7, 50), (110, 90, 80))
    c.glow(ell(32, 36, 18), (255, 200, 120), 2, .15 + .2 * b)
@icon
def race_beastfolk(c, w, b):
    for e in (-1, 1): c.put(poly(32 + e * 6, 26, 32 + e * 14, 10 + sin(w + e), 32 + e * 15, 28), (190, 120, 60), .6)
    face(c, 32, 36, (210, 140, 70), 13, 13, (250, 200, 40)); c.put(ell(32, 42, 7, 5), (245, 225, 200), .4); c.flat(curve(30, 39, 34, 39, 32, 41.5), (40, 20, 20))
@icon
def race_harpy(c, w, b):
    a = sin(w) * 2
    for e in (-1, 1):
        for i in range(4): c.put(curve(32 + e * 6, 36, 32 + e * (12 + i * 4), 20 - i * 3 + a, 32 + e * (16 + i * 4), 24 - i * 2 + a, 32 + e * (10 + i * 2), 40), (120 + i * 30, 160 + i * 15, 210), .5)
    face(c, 32, 38, (240, 200, 170), 8, 10, (40, 60, 120))
@icon
def race_merfolk(c, w, b):
    a = sin(w) * 3; c.put(curve(32, 14, 25, 26, 26, 40, 30 + a * .3, 48, 34 + a * .3, 48, 38, 40, 39, 26), (60, 170, 190), .8, 1.1)
    c.put(curve(31 + a * .3, 46, 20 + a, 56, 26 + a, 52, 32 + a * .3, 50, 38 + a, 52, 44 + a, 56, 33 + a * .3, 46), (40, 140, 170), .8)
    for j in range(4): c.over(arc(32, 22 + j * 6, 4, .3, pi - .3, 1) * .6, (180, 240, 250))
    for i in range(3): t = ((w / TAU) + i / 3) % 1; orb(c, 20 + i * 12, 52 - 40 * t, 1.2, (200, 240, 255), .7)
@icon
def race_slime(c, w, b):
    q = 1 + .06 * sin(w * 2); m = curve(32, 18 / q, 20, 34, 16, 46, 22, 52, 42, 52, 48, 46, 44, 34)
    c.glow(m, (80, 170, 255), 2, .4); c.put(m, (80, 160, 250), 1.1, 1.3); c.flat(ell(25, 30, 3, 5), (255, 255, 255), .5)
    for e in (-1, 1): c.flat(ell(32 + e * 5, 40, 2, 3), (20, 30, 60)); c.flat(ell(32 + e * 5 - .6, 39, .8), (255, 255, 255))

# ================= more powers of the God (owner chose them)
@icon
def body_swap(c, w, b):  # you and an avatar far away trade places: two figures and two portals
    q = .5 + .5 * sin(w)
    for x, col in ((17, (255, 210, 120)), (47, SOUL)): c.glow(ell(x, 48, 10, 3), col, 1.6, .5); c.put(ring(x, 48, 9, 1.2, 2.6), col, .8, .6, .6, 0)
    person(c, 17, 37 - 3 * q, .62); copy_(c, 47, 37 - 3 * (1 - q), .62, .95)
    c.put(curve(22, 20, 32, 13, 42, 20, 32, 16), GOLD, .8, .6, .6, .2); c.put(poly(42, 17, 45, 22, 39, 22), GOLD, .9, .6, .6, .2)
    c.put(curve(42, 25, 32, 31, 22, 25, 32, 28), SOUL, .8, .6, .6, .2); c.put(poly(22, 28, 19, 23, 25, 23), SOUL, .9, .6, .6, .2)
@icon
def double_projection(c, w, b):  # two avatars laid over you at once
    person(c, 32, 40, .7)
    for e, col in ((-1, VIO), (1, SOUL)):
        m = body(32 + e * 4, 35, 1.15); c.glow(m, col, 2, .25 + .2 * b); c.over(m * .22, col); c.over(np.clip(m - nshift(m, (1.2 * Q, 1.2 * Q), order=1), 0, 1) * .8, (240, 240, 255))
@icon
def power_lending(c, w, b):  # one avatar hands its race power to another
    copy_(c, 16, 38, .6, .9, VIO); copy_(c, 48, 38, .6, .9, SOUL); t = (w / TAU) % 1; x = 18 + 28 * t; y = 26 - 10 * sin(t * pi)
    c.flat(arc(32, 34, 15, pi * 1.1, pi * 1.9, .8), (220, 200, 255), .5); c.glow(ell(x, y, 3), (255, 200, 100), 1.8, .9); star(c, x, y, 3, (255, 240, 200))
@icon
def all_seeing(c, w, b):  # one eye over a map, the avatars as glowing points on it
    c.put(poly(12, 46, 22, 40, 32, 46, 42, 40, 52, 46, 52, 56, 42, 50, 32, 56, 22, 50, 12, 56), PAPER, .3, .8)
    for x, y in ((18, 49), (30, 51), (40, 47), (47, 52)): orb(c, x, y, 1.4, SOUL, .6 + .4 * b)
    c.put(curve(16, 24, 24, 16, 32, 14, 40, 16, 48, 24, 40, 32, 32, 34, 24, 32), (246, 248, 252), .4, .8); c.put(ell(32 + 3 * sin(w), 24, 6), TEAL, .9); c.flat(ell(32 + 3 * sin(w), 24, 2.6), (10, 20, 30)); c.flat(ell(30.4 + 3 * sin(w), 22.4, 1.1), (255, 255, 255))
@icon
def race_wight(c, w, b):
    for x, k in ((22, .8), (42, .8), (32, 1.15)): flame(c, x, 40, k, w + x, [(40, 160, 70), (90, 230, 120), (210, 255, 200)])
    skull(c, 32, 38, .85, BONE, (90, 255, 120), .6 + .4 * b)
@icon
def race_vampire(c, w, b):
    for k in (-1, 1): c.put(poly(*[v for x, y in ((4, -4), (12, -10), (24, -12), (21, -5), (25, 0), (17, 1), (13, 7), (6, 3)) for v in (32 + k * x, 30 + y + (1.6 * sin(w) if x > 10 else 0))]), (60, 20, 40), .6, 1.1)
    c.glow(curve(32, 26, 26, 38, 27, 46, 32, 49, 37, 46, 38, 38), BLOOD, 2, .3 + .3 * b); c.put(curve(32, 26, 26, 38, 27, 46, 32, 49, 37, 46, 38, 38), BLOOD, 1.1, 1.2)
    for k in (-1, 1): c.put(poly(32 + k * 3, 52, 32 + k * 5, 52, 32 + k * 4, 58), BONE, .8)
@icon
def race_daemon(c, w, b):
    for k in (-1, 1): c.put(curve(*[v for x, y in ((6, 22), (12, 14), (16, 4), (19, 15), (14, 26)) for v in (32 + k * x, y)]), BONE, .7)
    c.put(curve(32, 18, 20, 24, 18, 38, 26, 50, 32, 54, 38, 50, 46, 38, 44, 24), (150, 24, 40), .6, 1.2)
    for k in (-1, 1): m = poly(32 + k * 3, 36, 32 + k * 12, 30, 32 + k * 10, 37); c.glow(m, (255, 120, 20), 1.6, .6 + .4 * b); c.flat(m, (255, 230, 120))
    c.flat(curve(25, 44, 32, 47, 39, 44, 32, 50), (30, 0, 6))
@icon
def race_lizardman(c, w, b):
    c.put(ell(32, 33, 22), (40, 120, 90), .5, 1.1)
    for j in range(5):
        for i in range(5): x, y = 16 + i * 8 + 4 * (j % 2), 16 + j * 8; c.over(arc(x, y, 4, .2, pi - .2, 1.2) * ell(32, 33, 21), (20, 70, 50))
    o = 2.4 * sin(w) * 0 + 1.5 * b; c.put(curve(14, 33, 23, 25, 32, 23, 41, 25, 50, 33, 41, 41, 32, 43, 23, 41), (255, 196, 40), 1); c.flat(ell(32, 33, 1.6 + o, 9), (20, 10, 6))
MAIN = ["avatar", "sovereign"]
FILE = {"avatar": "creator_of_avatars", "sovereign": "god_of_avatars"}  # the skill ids
ULT = MAIN[1:] + ["legion", "barrage", "two_faces", "body_swap", "double_projection", "power_lending", "mind_fortress", "all_seeing"]
def frame(n, t, ult=None):
    u = n in ULT if ult is None else ult; w = TAU * t / N; base = plate(u, w); c = Art(); c.rgb, c.a = base.rgb.copy(), base.a.copy()
    P[n](c, w, .5 + .5 * sin(w))
    M = blur(hexa(32, 33, 26), .4 * Q)[..., None]  # nothing spills over the rim
    c.rgb = c.rgb * M + base.rgb * (1 - M); c.a = c.a * M[..., 0] + base.a * (1 - M[..., 0])
    if u: crown(c, w)
    return c.out()
def strip(n, f, ult=None):
    st = Image.new("RGBA", (64, 64 * N)); [st.paste(frame(n, t, ult), (0, 64 * t)) for t in range(N)]; st.save(f, optimize=True)
    with open(f + ".mcmeta", "w") as q: json.dump({"animation": {"frametime": 3}}, q)
def build(names, root):
    folder = f"{root}/textures/skill/avatars_path"; os.makedirs(folder, exist_ok=True); os.makedirs(f"{root}/textures/skill/anim", exist_ok=True)
    for n in names:
        if n in MAIN: f = FILE[n]; frame(n, 0).save(f"{root}/textures/skill/{f}.png"); strip(n, f"{root}/textures/skill/anim/{f}_anim.png")
        else: strip(n, f"{folder}/{n}.png")
        if n in ("make_avatar", "deploy", "dismiss", "focus", "avatar_cloud", "projection"): strip(n, f"{folder}/{n}_god.png", True)  # both stages have the modes
def previews(root, out):
    os.makedirs(out, exist_ok=True); sk = f"{root}/textures/skill"
    files = [f"{sk}/anim/creator_of_avatars_anim.png", f"{sk}/anim/god_of_avatars_anim.png"] + [f"{sk}/avatars_path/{n}.png" for n in P if n not in MAIN]
    cols = 7; rows = (len(files) + cols - 1) // cols; S = 128; pad = 10; strips = [Image.open(f).convert("RGBA") for f in files]
    def sheet(t):
        im = Image.new("RGB", (cols * (S + pad) + pad, rows * (S + pad) + pad), (24, 22, 30))
        for i, st in enumerate(strips): fr = st.crop((0, 64 * t, 64, 64 * t + 64)).resize((S, S), Image.NEAREST); im.paste(fr, (pad + (i % cols) * (S + pad), pad + (i // cols) * (S + pad)), fr)
        return im
    fr = [sheet(t) for t in range(N)]; fr[0].save(f"{out}/icons_still.png"); fr[0].save(f"{out}/icons.gif", save_all=True, append_images=fr[1:], duration=150, loop=0)
if __name__ == "__main__":
    names = sys.argv[1:] or list(P); here = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    build(names, f"{here}/assets/anime_multiverse"); previews(f"{here}/assets/anime_multiverse", f"{here}/images")
