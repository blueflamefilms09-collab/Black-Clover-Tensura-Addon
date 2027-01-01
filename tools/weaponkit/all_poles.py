"""Big redesign, part 2: axes, hammers, clubs, spears, glaives, tridents, scythes, whips. PREVIEW ONLY."""
from arms import *
import samples
R = {}
def add(**k): R.update(k)
def rec(seed, L, wood=WOOD, fit=GOLDC, wd=6, wrap=None, top=None, **kw):
    """Decorator: a haft, then the recipe adds the head."""
    def d(f):
        def g(): w = pole(seed, L, top or L, wood, fit, wd, wrap, **kw); f(w); return w, L
        R[f.__name__] = g; return g
    return d
dbl = lambda w, y, k, h, c, **o: [axe(w, y, k, h, c, s, **o) for s in (-1, 1)]
two = lambda w, x_, y, n, c, k=2, g=200, d=4.5: [spr(w, x_, y, n, c, k, g, z) for z in (d, -d)]

# ---------------------------------------------------------------- axes
@rec(0, 140, "2A2A72", GOLDC, 6.5, "4A4AA8", grips=((.12, .38),), end="gem")
def astralaria(w): axe(w, 112, 36, 58, "2A2478", kind="moon", glow="A08AFF", aura="4A2AE0", lore=both(stars("C8B8FF", "FFFFFF", 7), spots("5A4AD0", .1)), mote=("star", "D8C8FF"), n=6); w.band(100, 24, 12, M(GOLDC), d=12); w.gem(112, 9, "F4F0FF", "FFFFFF"); curve(w, [(3, 118), (16, 124), (20, 138), (12, 150)], 4, GOLDC, "horn", th=3); ring(w, 0, 112, 9, GOLDC, 1.4, "FFE080", 5)
@rec(1, 140, "5A3820", "B08440", 6.5, "D8CCB0", grips=((.05, .3),))
def axe_of_the_crimson_saint(w): axe(w, 116, 34, 34, "9AA0AE", kind="beard", glow="FF3A48", aura="900A18", lore=both(emblem("cross", "C01828", "FF6A70", .55, .4, 2), spots("7A1A24", .06)), mote=("drop", "E01830"), n=5); w.band(104, 22, 11, M("7A8294"), d=11); curve(w, [(0, 126), (0, 142)], 4, "9AA0AE", "horn", th=2.4); curve(w, [(4, 116), (14, 116)], 6, "7A8294", "taper", th=4)
def sloth(k):
    def g():
        w = pole([2, 3, 71][k], 142, 128, "2A2038", "4A3A68", 7, "6A4AA0", end="spike"); f = dbl if k == 2 else axe
        f(w, 112, 32, 56, "322848", kind="moon", glow="C8A0FF", aura="4A1A90", lore=both(veins("C8A0FF", n_=1), spots("1E1630", .1, 3)), mote=("moon", "B890FF"), n=5); w.band(100, 26, 13, M("4A3A68"), d=13); [two(w, xx, 112, "eye", "E8D8FF", 1.9, 220, 3.4) for xx in ((-18, 18) if k == 2 else (-18,))]
        curve(w, [(0, 124), (0, 146)], 5, "3A2E54", "horn", "C8A0FF", 3)
        if k != 2: curve(w, [(4, 114), (15, 110), (20, 98)], 5, "3A2E54", "horn", None, 3)
        if k == 1: chain(w, [(-26, 88), (-20, 62), (0, 48), (16, 66), (4, 96)], "8A7AA8", 6); chain(w, [(2, 6), (14, -4), (10, -20)], "8A7AA8", 6)
        return w, 144
    return g
add(black_axe_of_sloth=sloth(0), black_axe_of_sloth_chains=sloth(1), black_axe_of_sloth_titan=sloth(2))
@rec(4, 140, "4A7A98", "8FC8E0", 6, "2A5A7A", grips=((.1, .36),), top=108, end="spike")
def frostfang(w):
    box(w, 102, 128, 26, 20, "8FC4D8", lore=None, ch=5); box(w, 96, 104, 16, 16, "7AB0C8", ch=3); [w.gem(116, 6, "4FF0FF", "FFFFFF", x=q) for q in (-6, 6)]; [two(w, q, 117, "dot", "4FF0FF", 2.6, 250, 10.6) for q in (-6, 6)]
    for s in (1, -1): curve(w, [(s * 11, 124), (s * 25, 128), (s * 28, 142), (s * 18, 152)], 4.6, "E0F6FF", "horn", "BFF0FF", 3, 12)
    for i in range(6): curve(w, [(-12, 104 + i * 4), (-32 + abs(i - 2) * 3, 92 + i * 7)], 3.6, "B8E8F8", "horn", "BFF0FF", 2.2, 4)
    two(w, 0, 107, "skull", "E8FBFF", .9, 0, 10.6); about(w, 116, 36, 34, "snow", "D8F6FF", 7, 1)
@rec(5, 142, BONE, "5A4A48", 6, "5A2A20", grips=((.1, .36),), end="claw")
def minotaur_kings_labrys(w):
    dbl(w, 112, 32, 60, "5A5058", kind="saw", glow="FF6A3A", aura="801A08", lore=both(draw([(.2, .3), (.8, .2), (.8, .8), (.3, .7), (.3, .45), (.65, .4), (.65, .6)], "E8D8B8", "FF6A3A", 1)), mote=("flame", "FF6A3A"), n=3); w.band(98, 28, 13, M("4A4248"), d=13); two(w, 0, 113, "skull", BONE, 2, 0, 7)
    for s in (1, -1): curve(w, [(s * 5, 126), (s * 15, 130), (s * 17, 144)], 4, BONE, "horn", None, 3)
@rec(6, 140, "5A3A24", "4A4A52", 7, "3A2818", grips=((.1, .36),))
def orc_cleaver(w): axe(w, 114, 34, 38, "7A7874", kind=lambda u: .7 + .3 * u - .16 * (int(u * 9) % 3 == 1), lore=both(spots("5E5048", .14, 3), spots("8A4A2E", .06)), glow=None); w.band(106, 16, 12, M("4A4248"), d=12); coil(w, 98, 126, 7, "A08A60", 2, 2, 1.3); curve(w, [(4, 116), (17, 122), (20, 138)], 5, BONE, "horn", None, 3); about(w, 100, 7, 4, "feather", "B03A2A", 2, 1.6)
@rec(7, 140, "7A2420", GOLDC, 6.5, "4A1814", grips=((.1, .36),), end="gem")
def rune_splitter(w): axe(w, 114, 33, 54, "D09A2E", kind="leaf", glow="FFE070", aura="FFA018", lore=runes("FFF0A0", "FFFFFF", 9), mote=("sun", "FFE070"), n=5); w.band(102, 24, 12, M("8A6A3A"), d=12); two(w, -18, 114, "sun", "FFF0A0", 2.2, 240, 3); w.gem(130, 8, "FFF0A0", "FFFFFF"); curve(w, [(5, 114), (18, 114)], 6, "D09A2E", "diamond", "FFE070", 3)
@rec(8, 140, "8A5A30", "7A8088", 7.5, None, bands=(.12, .2, .28, .36), end="cap")
def the_lumberjack(w): axe(w, 116, 32, 36, "A0A6B0", kind="beard", lore=both(spots("7E848E", .1), draw([(.1, .15), (.1, .85)], "C03028", None, 3))); w.band(106, 22, 12, M("6A7078"), d=12); box(w, 104, 126, 16, 9, "8A9098", cx=9); [w.band(q, 5, 9, M("A83028"), d=9) for q in (20, 32, 44)]; about(w, 70, 10, 26, "leaf", "7AB04A", 4, 1.2)
@rec(9, 140, "4A3228", "2E3038", 7, "2A2A34", grips=((.1, .36),))
def vassal_axe(w): axe(w, 112, 34, 76, "8A92A0", kind="moon", glow="4FF4FF", aura="108AB0", lore=both(mid("4FF4FF", a0=.35, a1=.9), spots("6A7280", .08)), mote=("spark", "6FF4FF"), n=5); w.band(100, 26, 15, M("32343E"), d=15); w.gem(113, 8, "4FF4FF", "FFFFFF"); box(w, 104, 120, 12, 11, "32343E", cx=12)
@rec(72, 140, "6A4028", "9A8E84", 7, "3A2418", grips=((.1, .36),), end="spike")
def hunger(w):
    axe(w, 114, 33, 56, "B0A498", kind="saw", glow="B0FF40", aura="4A8A08", lore=both(spots("8A5A50", .1, 3), draw([(.35, .5), (.6, .2), (.95, .3)], "6A1420", None, 2), draw([(.35, .5), (.6, .8), (.95, .7)], "6A1420", None, 2)), mote=("drop", "B0FF40"), n=6); w.band(102, 24, 13, M("6A5A54"), d=13); two(w, -9, 114, "eye", "C8FF50", 1.8, 230, 4)
    for i in range(5): curve(w, [(-22, 96 + i * 9), (-13, 100 + i * 7)], 2.4, "F4ECD8", "horn", None, 3.4, 3)
    axe(w, 114, 20, 34, "B0A498", 1, "fan"); curve(w, [(0, 126), (3, 144)], 5, "B0A498", "horn", None, 3)
@rec(73, 142, "5A3A22", "9098A8", 7, "2E3A5A", grips=((.1, .36),))
def mountainguards_greataxe(w):
    dbl(w, 112, 31, 58, "8E96A8", kind="square", glow="FFD060", lore=both(draw([(.15, .5), (.5, .15), (.85, .5), (.5, .85), (.15, .5)], "D9A93F", "FFD060", 1), frame("A88430", 1))); box(w, 98, 126, 15, 14, "6A7284"); w.gem(112, 9, "FFC040", "FFF4D0"); [curve(w, [(0, 112), (s * 26, 112 + q)], 1.6, GOLDC, "even", "FFD060", 4.4, 4) for s in (1, -1) for q in (-18, 18)]; curve(w, [(0, 126), (0, 142)], 5, "8E96A8", "horn", None, 3)
@rec(74, 142, "5A3820", GOLDC, 6.5, "7A4A20", bands=(.12, .42, .7), end="gem")
def noon_cleaver(w): dbl(w, 112, 33, 66, "E0A828", kind="crescent", glow="FFF0A0", aura="FFB020", lore=both(*[draw([(0, .5), (1, .1 + .2 * i)], "FFF0A0", None, 1) for i in range(5)]), mote=("sun", "FFE070"), n=4); w.band(102, 22, 12, M("C8902A"), d=12); two(w, 0, 113, "sun", "FFFFFF", 2.6, 250, 7); blade(w, 124, 144, 5, "FFF0C0", "leaf", glow="FFF8D0", seg=5)
@rec(112, 126, WOOD, IRONC, 6.5, None, end="cap")
def adventurers_handaxe(w): axe(w, 104, 28, 40, "8E96A2", kind="fan", lore=both(spots("6E7682", .1), draw([(.2, .3), (.4, .3)], "5A626E", None, 1))); w.band(95, 18, 12, M(IRONC), d=12); w.grip(12, 38, 8, ("A07848", "7A5630"), ("3A2414", "6A4426", "A07848")); box(w, 96, 111, 10, 9, IRONC, cx=9)
@rec(113, 126, BONE, "8A5A38", 6.5, "6A3420", grips=((.12, .4),), end="cap")
def axe_of_the_exile(w): axe(w, 104, 32, 34, "8A4A2A", kind="beard", glow="FFB070", aura="803008", lore=both(bars("E8D0A0", 9, 2), emblem("wave", "E8D0A0", None, .5, .35, 1)), mote=("feather", "E89A60"), n=4); coil(w, 94, 116, 7, "4A2A1A", 2.5, 2, 1.4); [curve(w, [(0, 4), (q, -8), (q * 1.6, -20)], 3, c, "petal", th=.9) for q, c in ((-6, "B04A2A"), (0, "E8D8B8"), (6, "6A3420"))]
def chak(seed, c, fit, glow, aura, mote, n, spikes, spoke, R_=44):
    def g():
        w = Weapon(seed); T = 64; w.blade([(R_ * math.cos(a), T + R_ * math.sin(a)) for a in np.linspace(math.pi, -math.pi, 25)], con(7), con(4), edge="a", th=2, seg=30, pal=C(c), hamon=2, glow=glow, aura=aura, lore=bars(fit, 16, 3), part="ring", motes=n, mote=ico(*mote)); ring(w, 0, T, R_ - 8, fit, 1.6, glow, 3, seg=24)
        for i in range(spikes): a = 2 * math.pi * i / spikes; curve(w, [((R_ + 4) * math.cos(a), T + (R_ + 4) * math.sin(a)), ((R_ + 15) * math.cos(a + .2), T + (R_ + 15) * math.sin(a + .2))], 5, c, "horn", glow, 1.8, 3)
        if spoke == 4: [curve(w, [(0, T), (36 * math.cos(a), T + 36 * math.sin(a))], 1.5, fit, "even", None, 2, 3) for a in np.radians((45, 135, 225, 315))]; w.gem(T, 9, glow, "FFFFFF")
        w.grip(T - 34, T - 8 if spoke == 4 else T + 34, 7, (lt(fit, .3), fit), (dk(c, .7), dk(c, .4), c)); return w, 128
    return g
add(cardinal_halo_chakram=chak(114, "E0B040", "9FF0E0", "FFF0A0", "FFC030", ("cross", "FFF0A0"), 8, 8, 4), tidebreaker_chakram=chak(120, "2A7AC8", "CFE4F4", "8FE0FF", "1A60D0", ("wave", "8FE0FF"), 8, 12, 0), black_chakrams=chak(125, "D01E3A", "3A2028", "FF5A70", "900A20", ("flame", "FF4A60"), 7, 9, 0))
@rec(115, 126, WOOD, IRONC, 6.5, "A08050", grips=((.12, .4),), bands=(.6,))
def delvers_pickaxe(w): curve(w, [(3, 104), (-16, 106), (-34, 98), (-46, 80)], 7, "8A929E", "horn", None, 4, 14, lore=spots("6A727E", .1)); curve(w, [(-3, 104), (12, 106), (22, 103)], 7, "8A929E", "taper", None, 4, 6); w.band(95, 18, 13, M(IRONC), d=13); w.gem(118, 5, "6FE8F0", "FFFFFF"); chain(w, [(2, 4), (10, -6), (6, -18)], "8A929E", 5)
add(leviathan_axe=lambda: samples.leviathan_axe()[:2])
@rec(117, 126, "7A5230", "B07A40", 6.5, None)
def random_axe_of_charity(w): axe(w, 104, 32, 48, "9AA2B0", kind="fan", glow="FF7A80", lore=both(emblem("heart", "C01E2E", "FF8A90", .5, .5, 3)), mote=("heart", "FF7A90"), n=4); w.band(95, 18, 12, M(IRONC), d=12); [w.gem(q, 4.5, "D08A3A", "FFD8A0", x=xx, glow=False) for xx, q in ((8, 80), (-8, 68), (9, 56))]; w.grip(10, 36, 8, ("A07848", "7A5630"), ("5A1A1E", "8A2A2E", "D06A6A"))
@rec(118, 126, "B08044", "3A5A8A", 6.5, None)
def returning_hand_axe(w): axe(w, 104, 32, 48, "24547A", kind=lambda u: .4 + .6 * u + .07 * math.sin(u * 25), glow="8FE8FF", aura="1A80D0", lore=lambda a, g, R: [draw([(i / 10, .5 + q + .1 * math.sin(i * 1.4)) for i in range(11)], "8FE8FF", None, 1)(a, g, R) for q in (-.2, .05, .28)], mote=("drop", "8FE8FF"), n=8); coil(w, 92, 118, 7, "2E3A50", 3, 1, 1.6); curve(w, [(4, 104), (15, 110), (20, 102)], 5, "3A7AA8", "horn", "8FE8FF", 3)
@rec(119, 126, "4A3420", "2E7A5A", 6.5, "2E6A48", grips=((.1, .4),))
def thornblight(w): axe(w, 104, 33, 50, "1E5A48", kind="saw", glow="8FFFC8", aura="0E8A58", lore=both(veins("8FFFC8", n_=3, amp=.5)), mote=("leaf", "8FFFB8"), n=6); coil(w, 44, 118, 6.5, "3E7A3A", 2.5, 2, 1.3); teeth(w, 48, 92, 5, 4, 7, "8FE8B8", 1, .8, "8FFFC8"); curve(w, [(4, 106), (16, 114), (13, 126)], 4, "2E6A48", "horn", "8FFFC8", 2.4)
@rec(38, 146, "8A2028", "B08440", 6, "4A1018", grips=((.1, .34),), top=112)
def sorrows_edge(w):
    w.blade([(-20 + 40 * math.cos(a), 104 + 44 * math.sin(a)) for a in np.linspace(5.1, 1.18, 11)], W("spindle", 6), W("spindle", 17), edge="a", th=2.6, seg=30, pal=C("1E1A40"), hamon=2.6, glow="D8D8FF", aura="3A2AA0", lore=both(stars("D8D8FF", "FFFFFF", 9), spots("4A3A90", .06)), motes=8, mote=ico("star", "D8D8FF")); box(w, 90, 118, 30, 12, "2A1E1C", lore=lambda a, g, R: [draw(q, "FFC84A", "FFB030", 1)(a, g, R) for q in ([(.1, .3), (.5, .6), (.9, .25)], [(.2, .8), (.5, .6), (.8, .85)])], glow=True)
    [curve(w, [(q, 114), (q * 1.25, 134)], 4, "4A3E34", "horn", None, 3) for q in (-14, 0, 14)]; two(w, 0, 100, "eye", "FFC84A", 1.3, 230, 6.6)

# ---------------------------------------------------------------- hammers
def ham(seed, L, wood, fit, wrap, f, wd=6.5, **kw):
    def g(): w = pole(seed, L, L - 34, wood, fit, wd, wrap, grips=((.08, .36),), **kw); f(w, L - 38); return w, L
    return g
def h_cairn(w, y): box(w, y, y + 34, 42, 26, "8A7E6C", spots("6A6050", .16, 4), 5, ch=5); box(w, y - 4, y + 38, 18, 30, "9A8E78", spots("7A6E5A", .14, 3), 6, ch=3); [two(w, q, y + 18, "rune", "FFB050", 2.4, 220, 13.6) for q in (-14, 14)]; about(w, y + 40, 20, 5, "leaf", "7AA04A", 4, 1.4)
def h_ladle(w, y): [w.prism("bowl", y - 4 + i * 7, y + 3 + i * 7, a, a, a * .28, w.metal(7, 12, *M("7E8894")), w.metal(7, 12, *M("7E8894")), w1=b, d1=b) for i, (a, b) in enumerate(((12, 26), (26, 36), (36, 40), (40, 41)))]; w.prism("stew", y + 24, y + 26, 35, 35, 10, w.metal(2, 12, "C8702A", "FFC060", "8A3A10"), w.metal(12, 12, "C8702A", "FFC060", "8A3A10")); [w.gem(y + 27, 6, c, lt(c, .5), x=q, glow=False) for q, c in ((-9, "E8882A"), (3, "7AB04A"), (11, "D8C080"))]; about(w, y + 40, 12, 6, "bubble", "F0E8DC", 4, 1.2)
def h_mace(w, y):
    w.prism("core", y, y + 32, 13, 13, 3, w.metal(32, 13, *M("5A6070")), w.metal(13, 13, *M("5A6070")))
    for i in range(8): a = i * math.pi / 4; s = math.cos(a); curve(w, [(s * 5, y + 1), (s * 21, y + 15), (s * 5, y + 31)], 4.6, "7A8296", "spindle", "FF9A4A", 2.4, 8, z=math.sin(a) * 13) if abs(s) > .1 else None
    blade(w, y + 30, y + 44, 5, "7A8296", "horn", th=4, seg=4); two(w, 0, y + 16, "flame", "FF9A4A", 1.8, 220, 7); w.band(y - 4, 5, 14, M("B0702E"), d=14)
def h_golem(w, y): box(w, y, y + 32, 44, 28, "6E6C70", spots("58565C", .14, 4), 8, ch=4); [w.band(y + 13, 6, 46, M("4A4850"), d=30)]; two(w, 0, y + 16, "gear", "FF9A40", 2.6, 230, 15.6); [two(w, q, y + 24, "dot", "FF9A40", 1.4, 200, 14.6) for q in (-15, 15)]
def h_mjol(w, y):
    knot = lambda a, g, R: [draw(q, "D8ECFF", "8FD0FF", 1)(a, g, R) for q in ([(.12, .2), (.12, .8)], [(.88, .2), (.88, .8)], [(.3, .5), (.5, .2), (.7, .5), (.5, .8), (.3, .5)], [(.3, .25), (.7, .75)], [(.7, .25), (.3, .75)])]
    box(w, y, y + 30, 54, 28, "8A96A8", knot, 9, ch=5, glow=True); [w.band(y - 1 + q, 4, 56, M("A8B4C8"), d=30) for q in (0, 28)]; [curve(w, p, 1.4, "CFEFFF", "horn", "8FD8FF", 1, 5) for p in ([(27, y + 24), (36, y + 34), (31, y + 38), (42, y + 50)], [(-27, y + 6), (-37, y - 4), (-32, y - 9), (-42, y - 20)])]; about(w, y + 15, 40, 32, "bolt", "BFE8FF", 6, 1.2); curve(w, [(0, 0), (8, -10), (0, -18), (-8, -10), (0, 0)], 1.2, "8A5A34", "even", th=1.6)
def h_sage(w, y): box(w, y - 2, y + 32, 34, 24, "26306A", None, 10, ch=4); [box(w, y + 1, y + 29, 9, 28, "D9A93F", None, 11, cx=q, ch=2) for q in (-19, 19)]; [ring(w, 0, y + 15, r, c, 1.2, c, 1, z=z) for r, c in ((11, "6FE8FF"), (7, "FFD060")) for z in (12.2, -12.2)]; two(w, 0, y + 15, "star", "BFF8FF", 1.4, 250, 13.8); curve(w, [(0, y + 32), (0, y + 46)], 5, GOLDC, "horn", None, 3); about(w, y + 15, 32, 26, "rune", "6FE8FF", 6, 1.1)
def h_legacy(w, y):
    w.gem(y - 6, 11, "5FD8FF", "FFFFFF"); w.gem(y + 1, 6, "5FD8FF", "FFFFFF"); y += 8; box(w, y, y + 26, 22, 24, "6A6E7C", None, 12, ch=3); [box(w, y - 4, y + 30, 13, 28, "50545F", None, 13, cx=q, ch=3) for q in (-19, 19)]; two(w, 0, y + 13, "crown", "FFD860", 2, 230, 12.6); [two(w, q, y + 13, "rune", "5FD8FF", 2, 230, 14.6) for q in (-19, 19)]; about(w, y - 8, 14, 7, "spark", "8FE8FF", 5, 1.1)
def h_book(w, y): box(w, y - 2, y + 40, 46, 22, "1E6A6A", None, 14, ch=2); box(w, y + 1, y + 37, 44, 17, "E4D8B4", bars("C0B088", 4, 1, False), 15, ch=1, cx=3); [box(w, y - 3 + q, y + 5 + q, 8, 24, "D9A93F", None, 16, ch=1, cx=-20) for q in (0, 36)]; two(w, 0, y + 20, "eye", "8FFFF0", 2.6, 230, 11.6); [two(w, q, y + 33, "rune", "8FFFF0", 1.5, 220, 11.6) for q in (-10, 10)]; curve(w, [(8, y), (12, y - 14), (9, y - 26)], 2.6, "C03040", "even", th=.8); about(w, y + 20, 36, 32, "rune", "8FFFF0", 6, 1)
def h_time(w, y): box(w, y, y + 30, 42, 26, "A89C8C", spots("8A7E70", .12, 3), 17, ch=4); [box(w, y - 3, y + 33, 9, 30, "8A7E70", None, 18, cx=q, ch=2) for q in (-22, 22)]; [ring(w, 0, y + 15, 11, "FF8A40", 1.4, "FF9A50", 1, z=z) for z in (13.2, -13.2)]; curve(w, [(0, y + 15), (0, y + 23)], 1, "FFD0A0", "even", "FF9A50", 1, 2, z=13.6); curve(w, [(0, y + 15), (6, y + 12)], 1, "FFD0A0", "even", "FF9A50", 1, 2, z=13.6); [box(w, y + q, y + q + 6, 7, 7, "B8AC9C", None, 19, cx=xx, ch=1) for xx, q in ((-32, 34), (31, 38), (34, -6), (-34, -4))]; about(w, y + 15, 38, 30, "gear", "FF9A50", 5, 1.1)
def h_vassal(w, y): box(w, y - 3, y + 33, 40, 28, "5A3E38", spots("7A4A3A", .1, 3), 20, ch=5); [w.band(y + q, 5, 43, M("8A92A4"), d=31) for q in (-3, 28)]; box(w, y + 6, y + 24, 16, 30, "A8B0C0", None, 21, ch=2); two(w, 0, y + 15, "paw", "4FF4FF", 1.8, 230, 15.8); curve(w, [(20, y + 15), (32, y + 15)], 8, "8A92A4", "taper", None, 5, 4); about(w, y + 15, 34, 28, "spark", "6FF4FF", 5, 1.1)
def h_will(w, y): box(w, y - 4, y + 36, 44, 24, "6A6672", None, 22, ch=3); [box(w, y - 6, y + 38, 6, 28, "4A4650", None, 23, cx=q, ch=1) for q in (-22, 22)]; two(w, 0, y + 16, "eye", "FF3A48", 3, 240, 12.8); [curve(w, [(3, q), (15, q - 6), (22, q - 18)], 2.6, "D02030", "petal", None, .8, 7) for q in (62, 50, 38)]; [curve(w, [(q, y + 36), (q, y + 47)], 4, "6A6672", "horn", None, 3, 3) for q in (-14, 0, 14)]; about(w, y + 16, 36, 30, "skull", "FF8A90", 5, 1.1)
add(cairnbreaker_maul=ham(101, 140, "6A4A34", "B08A4A", "4A3424", h_cairn), dungeon_cooks_ladle=ham(102, 140, "8A5C34", IRONC, None, h_ladle, 5.5), familia_smiths_mace=ham(103, 140, "6A4426", "B0702E", "3A2A24", h_mace), golem_maul=ham(104, 140, "4E5058", "3A3C44", "6A5A50", h_golem, 7),
    mjolnir=ham(105, 118, "6A3A24", "8A96A8", "8A5030", h_mjol, 7.5), sage_forge_hammer=ham(106, 136, "26306A", GOLDC, "6A4830", h_sage, 7, end="gem"), the_legacy=ham(107, 140, "4A4E5A", GOLDC, "1E7A64", h_legacy, 7), the_librarians_maul=ham(108, 146, "7A5A34", GOLDC, "1E5A5A", h_book),
    time_hammer=ham(109, 140, "9A8E7E", "7A6E60", "6A4A3A", h_time, 7, end="spike"), vassal_hammer=ham(110, 140, "5A3E2E", "6A7080", "3A2A26", h_vassal, 7), willbreaker=ham(111, 144, "4E4A56", "6A6672", "2E2A34", h_will, 6))

# ---------------------------------------------------------------- clubs
def tray():
    w = Weapon(27); [w.prism("tray", 0, 3, 60, 40, 8, w.metal(3, 40, *M("B8C2D4")), w.metal(30, 40, *M("9AA6BC")))]; w.prism("rim", 3, 6, 62, 42, 8, w.metal(3, 40, *M("DCE4F0")), w.metal(30, 40, *M("8A96AC")))
    orb(w, 26, 18, "4FD8E8"); w.pole(40, 56, 9, "8FE8F4", "FFFFFF", "3AA8C0", part="neck"); w.band(38, 5, 13, M(GOLDC), d=13); w.band(54, 4, 13, M(GOLDC), d=13); w.pole(58, 66, 8, "8A5A34", "C08A50", "5A3820", part="cork"); ring(w, 0, 26, 19, GOLDC, 1.4, "FFE090", 3); [curve(w, [(q, 40), (q * 1.8, 58), (q * .8, 74), (q * 1.8, 90)], 2.4, c, "horn", c, .8, 9) for q, c in ((-14, "8FFFD0"), (14, "C8A0FF"), (8, "8FC8FF"))]; two(w, 0, 27, "heart", "FFFFFF", 2, 220, 19); about(w, 34, 32, 26, "spark", "BFFBFF", 7, 1.1); return w, 92
def clubby(c, prof, k=9, L=130, lore=None, **o):
    def g(): w = Weapon(L + int(k)); w.blade([(0, 34), (0, 80), (0, L)], prof, edge="", th=k * .8, seg=14, pal=C(c), hamon=0, lore=lore, glow=o.get("glow"), motes=o.get("n", 0), mote=ico(*o["mote"]) if "mote" in o else None); hilt(w, o.get("wrap", "5A3A22"), o.get("fit", IRONC), 6, 34); [f(w) for f in o.get("fs", ())]; return w, L + 2
    return g
wood = lambda c: both(spots(dk(c, .25), .14), draw([(.05, .3), (.9, .35)], dk(c, .4), None, 1), draw([(.1, .7), (.95, .62)], dk(c, .4), None, 1))
grow = pts((0, .42), (.7, 1), (.94, 1), (1, .7))
def morning():
    w = Weapon(33); haft(w, 66, "26305A", "A8B4CC", 7, "3A4A8A", grips=((.1, .55),)); chain(w, [(0, 66), (10, 82), (18, 98), (10, 112)], "A8B4CC", 6); orb(w, 126, 14, "8A92A8")
    for i in range(12): a = i * math.pi / 6; curve(w, [(6 + 13 * math.cos(a), 126 + 13 * math.sin(a)), (6 + 27 * math.cos(a), 126 + 27 * math.sin(a))], 4, "D0D8E8", "horn", "BFD8FF", 3, 3)
    n = [i for i, q in enumerate(w.q) if q[0].startswith("orb")]; [w.q.__setitem__(i, (*w.q[i][:3], [np.array(v) + (6, 0, 0) for v in w.q[i][3]], w.q[i][4])) for i in n]; [curve(w, [(0, 70), (s * 10, 78), (s * 12, 66)], 3.4, "F4F6FF" if s > 0 else "5A7AD0", "petal", None, 1, 5) for s in (1, -1)]; return w, 152
def scept():
    w = pole(31, 180, 150, "D9A93F", "F0F4FF", 5, "C8E8F4", grips=((.3, .5),), end="gem"); coil(w, 20, 140, 5, "9FE8FF", 4, 1, 1, "9FE8FF"); [feathers(w, 0, 146, s, "8FE0FF", 6, 40, 0, 76, "CFF8FF", tip="FFFFFF") for s in (1, -1)]; blade(w, 146, 184, 8, "F4FAFF", "diamond", glow="E8FCFF", seg=6, th=4); w.band(140, 8, 12, M(GOLDC)); about(w, 162, 42, 30, "feather", "D8F8FF", 6, 1.1); return w, 184
def shovel():
    w = pole(30, 160, 108, "6A3A28", "4A4256", 6, None, top=None) if 0 else pole(30, 108, 108, "6A3A28", "4A4256", 6, "3A2A44", grips=((.3, .6),), end="none"); ring(w, 0, 0, 12, "6A6478", 2.4, None, 4); w.band(96, 14, 11, M("4A4256")); w.blade([(0, 104), (0, 134), (0, 166)], W("spade", 25), edge="ab", th=3, seg=16, pal=C("B060E8"), hamon=2.4, glow="F0A8FF", aura="8A20E0", lore=both(draw([(.05, .5), (.8, .5)], "F4D0FF", "F0A8FF", 2), emblem("skull", "5A1E8A", "F4D0FF", .45, .5, 3)), motes=7, mote=ico("flame", "E890FF")); [curve(w, [(s * 20, 112), (s * 30, 102)], 4, "4A4256", "horn", None, 3, 3) for s in (1, -1)]; return w, 168
add(aurora_tonic_tray=tray, demon_shovel=shovel, lightworkers_scepter=scept, rems_morning_star=morning,
 axel_frontier_club=clubby("7A5230", lambda u: 11 * grow(u), 11, lore=wood("7A5230"), fs=[lambda w: [curve(w, [(s * 9, y), (s * 17, y + 2)], 2.2, "A8B0BC", "horn", None, 2.4, 3) for s in (1, -1) for y in (92, 106, 120)], lambda w: [w.band(q, 4, 21 - (q == 78) * 3, M(IRONC), d=16) for q in (78, 114)]]),
 club_of_rot=clubby("C8BC98", lambda u: 15 * grow(u), 13, lore=both(spots("5A7A2A", .12, 3), spots("3A3428", .08, 2)), glow="A0FF40", mote=("bubble", "A0FF40"), n=9, wrap="8A7E60", fit=BONE, fs=[lambda w: [w.gem(y, 7, "8AE030", "E8FFB0", x=q) for q, y in ((-12, 92), (11, 100), (-9, 118), (13, 122))], lambda w: teeth(w, 80, 128, 13, 3, 9, "E8DCC0", 1, .3), lambda w: [w.gem(3, 9, BONE, "F8F0DC", x=q, glow=False) for q in (-6, 6)]]),
 magnas_soul_bat=clubby("8A3A18", lambda u: 8.5 * grow(u), 8, lore=both(spots("FFB030", .08), lambda a, g, R: [draw([(0, .2 + .3 * i), (.5, .35 + .15 * i), (1, .2 + .3 * i)], "FFC050", "FF7A10", 1)(a, g, R) for i in range(3)]), glow="FFA030", mote=("flame", "FF8A20"), n=10, wrap="2A1C1C", fit="D9A93F", fs=[lambda w: [curve(w, [(s * 7, y), (s * 14, y + 3)], 2.4, "FFC050", "horn", "FF9A30", 2.4, 3) for s in (1, -1) for y in (86, 100, 114, 126)], lambda w: [curve(w, [(q, 124), (q * 1.6, 140), (q * .5, 156)], 5, "FF8A20", "petal", "FFD060", 2, 7) for q in (-7, 0.1, 7)]]),
 stick_of_youth=clubby("8A6238", lambda u: 7 * (1 + .14 * math.sin(u * 17)) * min(1, (1 - u) * 12), 7, lore=wood("8A6238"), wrap="6A4A2A", fit="7A5630", glow="C8FF90", mote=("leaf", "9FE860"), n=6, fs=[lambda w: [curve(w, [(s * 5, y), (s * 15, y + 10)], 3, "7A5630", "horn", None, 2.6, 4) for s, y in ((1, 70), (-1, 98))], lambda w: [spr(w, q, y, "leaf", "7AD04A", 2, 120) for q, y in ((17, 82), (-17, 110), (3, 134))]]))

# ---------------------------------------------------------------- spears, glaives, tridents
def spear(seed, wood, fit, wrap, f, L=200, wd=5.6, y=150, **kw):
    kw.setdefault("grips", ((.3, .5), (.62, .76)))
    def g(): w = pole(seed, L, y, wood, fit, wd, wrap, **{"bands": (.1, .55, .9), **kw}); f(w); w.band(y - 8, 10, wd + 4, M(fit)); return w, L
    return g
tip = lambda w, c, k=9, kind="leaf", y0=152, y1=200, **o: blade(w, y0, y1, k, c, kind, **{**dict(th=2.4, seg=10, n=4), **o})
def vanity(m):
    def f(w):
        tip(w, "3A1E34", 9, "leaf", glow="FF9AD0", aura="7A1A58", lore=veins("FF9AD0", n_=2), mote=("spark", "FF9AD0"), y0=158)
        if m == 0: [curve(w, [(s * 2, 154), (s * 14, 158), (s * 12, 176)], 3.4, "5A2E4E", "horn", "FF9AD0", 2.4, 9) for s in (1, -1)]
        if m == 1: ring(w, 0, 150, 15, "C890B8", 2.4, "FF9AD0", 3); w.prism("mirror", 138, 162, 22, 2, .6, face("D8E4F4", "FFFFFF", "9AAAC8", 1, 24, 22), face("D8E4F4", "FFFFFF", "9AAAC8", 1, 4, 22)); two(w, 0, 150, "eye", "FF9AD0", 1.6, 200, 1.6); [curve(w, [(15 * math.cos(a), 150 + 15 * math.sin(a)), (23 * math.cos(a), 150 + 23 * math.sin(a))], 2.6, "C890B8", "horn", None, 2.4, 3) for a in np.radians((0, 45, 135, 180, 225, 315))]
        if m == 2:
            for i in range(9): a = math.radians(10 + 160 * i / 8); L = 40 - 3 * abs(i - 4) * .4; curve(w, [(0, 148), (L * .6 * math.cos(a), 148 + L * .6 * math.sin(a)), (L * math.cos(a), 148 + L * math.sin(a))], 4.4, "2E7A6A" if i % 2 else "5A2E6A", "leaf", None, 1, 5, z=(i % 2) - .5); w.gem(148 + L * .86 * math.sin(a), 5, "FF9AD0", "FFF0F8", x=L * .86 * math.cos(a))
    return spear(297 + m, "3A2030", "8A4A78", "9A3A70", f)
def s_greed(w): tip(w, "1A141E", 10, "saw", glow="FF5AA8", aura="80104A", lore=veins("FF5AA8"), mote=("spark", "FF5AA8")); [curve(w, [(s * 2, 150), (s * 15, 152), (s * 17, 170)], 3.4, "3A2A40", "horn", None, 2.6, 9) for s in (1, -1)]; two(w, 0, 151, "eye", "FF5AA8", 1.3, 220, 5.4)
def s_bone(w): tip(w, "DCD0AC", 8, "horn", lore=spots("A89870", .12), y0=146); [curve(w, [(s * 4, y), (s * 13, y + 12)], 3, "DCD0AC", "horn", None, 2.4, 4) for s, y in ((1, 150), (-1, 156), (1, 168), (-1, 174))]; coil(w, 126, 150, 5, "8A7A58", 3, 2, 1); two(w, 0, 146, "skull", "E8DEC4", 1.5, 0, 5)
def s_lion(w):
    for i in range(11): a = math.radians(-20 + 220 * i / 10); curve(w, [(0, 148), (13 * math.cos(a), 148 + 11 * math.sin(a)), (24 * math.cos(a), 146 + 21 * math.sin(a))], 4.4, "E0601E" if i % 2 else "F0A030", "petal", "FF9A30", 1.6, 6, z=(i % 2) - .5)
    tip(w, pal("901808", "F06A1E", "FFD060", "FFF8D0"), 9, "flame", glow="FFC040", aura="FF3A08", mote=("flame", "FF8A20"), n=7, lore=mid("FFF0A0", a1=.8)); two(w, 0, 148, "crown", "FFE080", 1.5, 200, 5)
def s_harp(w): tip(w, "7FD8E0", 8, "leaf", glow="B0FFFF", aura="1A9AB0", lore=scales("2A8A9A"), mote=("bubble", "B0FFFF"), n=6); [curve(w, [(s * 2, y + 14), (s * 15, y)], 3.6, "7FD8E0", "horn", "B0FFFF", 2, 4) for s in (1, -1) for y in (150, 166)]; coil(w, 84, 146, 6, "D8F4F8", 5, 1, .9, "B0FFFF"); curve(w, [(3, 90), (16, 74), (12, 50), (3, 42)], 1, "D8F4F8", "even", None, 1); w.gem(144, 8, "4FF0FF", "FFFFFF")
def s_wolf(w): tip(w, "E8E0CC", 7, "horn", y0=152, y1=202, bend=-12, edge="a", glow="C8D8F0"); [curve(w, [(q * .3, 154), (q, 142), (q * 1.3, 128)], 4, "8A8E9A" if i % 2 else "B8BCC8", "petal", None, 1.2, 6, z=(i % 2) - .5) for i, q in enumerate((-12, -7, -2, 3, 8, 13))]; two(w, 0, 140, "paw", "E8ECF8", 1.4, 60, 5); [w.gem(q, 5, "E8E0CC", "FFFFFF", x=xx, glow=False) for xx, q in ((8, 118), (-8, 112))]
def s_elder(w): tip(w, "2E2A30", 10, "leaf", glow="E03A28", aura="70100A", lore=mid("FF5A40", a1=.75), mote=("spark", "FF6A50")); chain(w, [(-4, 146), (-17, 132), (-13, 114), (-2, 106)], "6A6470", 5); [curve(w, [(3, q), (15, q - 8), (12, q - 26), (20, q - 38)], 2.8, c, "taper", None, .7, 9) for q, c in ((148, "C02A20"), (140, "7A1A18"))]; curve(w, [(3, 150), (14, 158), (12, 172)], 3, "4A4450", "horn", None, 2.4)
def s_gae(w): tip(w, "6A0E1C", 6, "saw", y0=134, glow="FF3A58", aura="900818", lore=veins("FF5A70", n_=2), mote=("drop", "FF3050"), n=7); [curve(w, [(s * 3, y + 12), (s * (16 - i * 1.6), y - 3)], 3.2, "8A1426", "horn", "FF3A58", 2, 5) for i, y in enumerate((138, 149, 160, 171, 181)) for s in (1, -1)]; coil(w, 40, 132, 4.6, "D01E3A", 6, 1, 1)
def s_gung(w): tip(w, "E8D8A0", 9, "leaf", glow="FFF4B0", aura="E0B030", lore=runes("6A8AF0", "FFFFFF", 7), mote=("rune", "FFF0A0"), n=5, y0=156); [curve(w, [(s * 2, 152), (s * 16, 150), (s * 19, 164), (s * 12, 176)], 4, GOLDC, "horn", "FFE890", 2.6, 10) for s in (1, -1)]; [curve(w, [(s * 3, 148), (s * 14, 140)], 3, GOLDC, "horn", None, 2.4, 4) for s in (1, -1)]; w.gem(152, 9, "6A9AFF", "FFFFFF"); coil(w, 30, 140, 4.6, "D9A93F", 5, 1, 1, "FFE890")
def s_leg(w): tip(w, "C4CEE0", 9, "leaf", glow="8FC8FF", aura="3A78E0", lore=fuller("3A78E0", "D8ECFF"), mote=("star", "9FD8FF"), y0=156); [curve(w, [(s * 2, 150), (s * 14, 148), (s * 19, 158), (s * 14, 168), (s * 9, 162)], 3, "C4CEE0", "horn", "8FC8FF", 2.4, 12) for s in (1, -1)]; w.gem(151, 9, "3FB0FF", "FFFFFF")
def s_liz(w): tip(w, "C08A40", 8, "diamond", lore=both(spots("8A5A24", .14), bars("E0B870", 14, 1, False)), y0=154); [curve(w, [(q * .2, 154), (q, 142), (q * 1.2, 126)], 3.8, "3E8A3A" if i % 2 else "7AB04A", "petal", None, 1, 6, z=(i % 2) - .5) for i, q in enumerate((-12, -6, 0.1, 6, 12))]; two(w, 0, 118, "eye", "E8E060", 1, 90, 4)
def s_rift(w): tip(w, "C03A98", 10, "diamond", glow="FF9AF0", aura="8A18C0", lore=draw([(0, .5), (.3, .2), (.5, .7), (.8, .4)], "FFFFFF", "FF9AF0", 1), mote=("shard", "FF9AF0"), n=6); [blade(w, y, y + 20, 3, "E070D0", "diamond", x=q, glow="FF9AF0", seg=4) for q, y in ((-15, 160), (15, 154), (-13, 184), (14, 180))]; ring(w, 0, 150, 13, "7A3AC0", 1.3, "D080FF", 1.4, 200, 520); ring(w, 0, 6, 11, "C03A98", 1.6, "FF9AF0", 2)
def s_storm(w): tip(w, "B4C4D8", 9, "horn", y0=136, y1=204, glow="BFE8FF", aura="3A88F0", lore=bars("5A86C8", 12, 3), mote=("bolt", "BFE8FF"), n=7, th=5); [curve(w, [(s * 6, 136), (s * 21, 126), (s * 27, 146)], 6, "4A6AC0", "horn", "9FD0FF", 1.8, 8) for s in (1, -1)]; coil(w, 40, 132, 6.6, "E0F0FF", 5, 1, 1, "9FD8FF"); w.band(130, 10, 17, M("8A9AB8"), d=17)
def s_drill():
    w = Weapon(313); w.pole(0, 72, 7, "24508A", "6FB0E8", "122A50"); w.grip(18, 46, 9, ("8FD0F4", "4A90D0"), ("122A50", "2A60A8", "8FD0FF")); w.band(66, 12, 30, M("4A7AC0"), d=30); n = 11
    for i in range(n): a, b = 34 * (1 - i / n) + 2, 34 * (1 - (i + 1) / n) + 2; y = 78 + i * 10; c = "3A88E0" if i % 2 else "8FD0F8"; w.prism("drill", y, y + 10, a, a, a * .28, w.metal(10, 14, *M(c)), w.metal(8, 14, *M(c)), w1=b, d1=b)
    [curve(w, [((1 - (i + .5) / n) * 17 * s, 80 + i * 10), ((1 - (i + .5) / n) * 17 * s + s * 12, 96 + i * 10)], 4.4, "CFF0FF", "horn", "8FE0FF", 2, 4, part="drill_fin") for i in range(9) for s in (1, -1)]; [feathers(w, s * 12, 66, s, "6AA8F0", 4, 34, -50, 10, "8FE0FF", tip="FFFFFF") for s in (1, -1)]; about(w, 130, 32, 60, "drop", "9FE8FF", 9, 1.2); return w, 192
def s_zeph(w): tip(w, "5AC89A", 12, "petal", glow="B0FFD8", aura="1A9A68", lore=lambda a, g, R: [draw([(.1 + .13 * i, .5), (.2 + .13 * i, .5 + q)], "D8FFE8", None, 1)(a, g, R) for i in range(5) for q in (.35, -.35)], mote=("leaf", "8FFFC0"), n=6); [curve(w, [(s * 2, 148), (s * 16, 154), (s * 20, 170)], 4.4, GOLDC, "horn", None, 2.4, 8) for s in (1, -1)]; [curve(w, loops(150, 80, s * 13, 1, 12), 2.4, "D8F4E4", "horn", "B0FFD8", .8, 12) for s in (1, -1)]
G2 = lambda seed, wood, fit, wrap, f, **k: spear(seed, wood, fit, wrap, f, **{**dict(L=204), **k})
def g_aur(w): axe(w, 160, 24, 34, "E8E0C4", kind="fan", glow="FFF4C0", aura="F0C040", lore=runes("E0B040", "FFFFFF", 6)); [feathers(w, s * 2, 144, s, "F0E8D0", 5, 28, 0, 74, "FFF4C0", tip="FFFFFF") for s in (1, -1)]; tip(w, "F4ECD4", 6, "leaf", y0=164, y1=206, glow="FFF4C0", mote=("feather", "FFF0C0")); w.gem(150, 8, "FFE080", "FFFFFF"); ring(w, 0, 190, 14, "FFE080", 1, "FFF4C0", 1)
def g_dead(w): w.blade([(-4, 128), (-9, 160), (-6, 186), (3, 206)], lambda u: 6 + 18 * math.sin(math.pi * min(1, u * 1.05)) ** .8, lambda u: 4 * (1 - u), edge="a", th=2.6, seg=18, pal=C("7A1E6A"), hamon=2, glow="FF7AE0", aura="A018A0", lore=both(*[emblem("skull", "F0B0E0", "3A0A34", q, y, 1) for q, y in ((.2, .4), (.36, .25), (.38, .68), (.54, .4), (.7, .3), (.68, .68), (.84, .5))]), motes=8, mote=ico("skull", "FF9AE8")); two(w, 0, 128, "skull", BONE, 1.8, 60, 5)
def g_drag(w): axe(w, 154, 26, 32, "D0A038", kind="leaf", lore=scales("8A6418"), glow="FFE080"); axe(w, 154, 15, 20, "D0A038", 1, "fan"); tip(w, "3A6AC0", 7, "leaf", y0=160, y1=208, glow="8FC0FF", aura="2A50C0", mote=("flame", "6FB0FF")); [curve(w, [(s * 5, 166), (s * 13, 170), (s * 12, 182)], 3, "E8DCC0", "horn", None, 2.4, 6) for s in (1, -1)]; two(w, 0, 154, "eye", "FFE040", 1.3, 230, 5.4)
def g_emp(w): axe(w, 156, 27, 44, "17121C", kind="moon", glow="FF5AA0", aura="80104A", lore=emblem("clover", "FF5AA0", "FFC0E0", .55, .5, 2)); curve(w, [(3, 156), (16, 160), (20, 176)], 5, "2A2030", "horn", "FF5AA0", 2.6, 8); tip(w, "17121C", 6, "leaf", y0=164, y1=208, glow="FF5AA0", aura="80104A", mote=("clover", "FF5AA0")); w.gem(150, 7, "FF5AA0", "FFFFFF")
def g_over(w): axe(w, 154, 25, 40, "9AA2B4", kind="beard", glow="FFB0B8"); axe(w, 154, 18, 28, "9AA2B4", 1, "crescent"); tip(w, "B0B8C8", 5.6, "leaf", y0=160, y1=206, glow="FFB0B8"); [curve(w, [(s * 3, q), (s * 14, q - 8), (s * 9, q - 24), (s * 18, q - 38)], 2.8, "D02838", "taper", None, .7, 10) for s, q in ((1, 146), (-1, 140), (1, 130))]; two(w, 0, 154, "heart", "FF5A70", 1.6, 230, 5.4); about(w, 160, 32, 26, "heart", "FF8A98", 4, 1)
def g_phx(w):
    for s, n, z in ((1, 6, 32), (-1, 7, 40)): feathers(w, 0, 146, s, "F07A20", n, z, 6, 84, "FFC040", tip="FFE060")
    curve(w, [(0, 144), (1, 166), (-3, 184), (-10, 192)], 6, "E05018", "taper", "FFC040", 3, 10); curve(w, [(-8, 191), (-19, 188)], 3.4, "FFE080", "horn", "FFF0A0", 2.6, 3); w.gem(190, 3.6, "FFFFFF", "FFFFFF", x=-8); [curve(w, [(q * .2, 146), (q, 126), (q * 1.8, 104)], 3, "FF9A30", "petal", "FFC040", 1, 8) for q in (-8, 1, 9)]; about(w, 160, 42, 40, "flame", "FF9A30", 7, 1.2)
def g_raven(w): w.blade([(0, 136), (-3, 164), (-14, 190), (-32, 206)], lambda u: 9 * (1 - u * .8), lambda u: 5 * (1 - u), edge="a", th=2, seg=14, pal=C("2E3A58"), hamon=2, glow="8FA8E8", aura="2A3A80", motes=6, mote=ico("feather", "8FA8E8")); [curve(w, [(2 - 26 * u * u, 140 + 58 * u), (16 - 22 * u, 148 + 60 * u)], 5, "26304A" if i % 2 else "3E4E74", "petal", None, 1.2, 4, z=(i % 2) - .5) for i, u in enumerate((0, .16, .32, .48, .64, .8))]; w.gem(140, 7, "C8D8FF", "FFFFFF"); curve(w, [(0, 4), (-7, -4), (0, -12), (6, -8)], 2, "8A9AC0", "horn", None, 2.4, 8)
def g_seraph(w): [feathers(w, 0, 140, s, "9AB0F0", 8, 44, -24, 80, "D8E8FF", tip="FFFFFF") for s in (1, -1)]; ring(w, 0, 186, 21, "FFF4D0", 1.4, "FFFFFF", 1.4); tip(w, "F0F4FF", 7, "diamond", y0=146, y1=206, glow="FFFFFF", aura="8AA8FF", mote=("feather", "E8F0FF"), n=6); w.gem(142, 10, "FFE080", "FFFFFF")
def g_silver(w):
    for s in (0, 1):
        y = lambda v: 204 - v if s else v
        w.blade([(0, y(44)), (0, y(22)), (0, y(-4))], W("petal", 14), edge="ab", th=1.8, seg=12, pal=C("A8B4C4"), hamon=1.8, glow="D8F0FF", aura="6A98C0", lore=draw([(0, .5), (.8, .5)], "5A6A84", None, 2), motes=5, mote=ico("wave", "D0ECFF")); curve(w, [(4, y(48)), (14, y(38)), (10, y(24)), (18, y(14))], 1.8, "E8F4FF", "horn", "D8F0FF", .8, 9)
def g_sun(w):
    for s in (0, 1):
        y = lambda v: 204 - v if s else v
        w.blade([(0, y(42)), (0, y(20)), (0, y(-4))], W("leaf", 10), edge="ab", th=2, seg=12, pal=C("E8DCB8"), hamon=2, glow="FFF0A0", aura="FFB020", lore=draw([(0, .5), (.7, .5)], "E0A020", "FFE070", 2), motes=4, mote=ico("sun", "FFE070")); [curve(w, [(q * 2, y(44)), (q * 14, y(42)), (q * 15, y(56)), (q * 8, y(62))], 2.8, GOLDC, "horn", None, 2.4, 9) for q in (1, -1)]; w.gem(y(45), 8, "FFD040", "FFFFFF")
def prongs(w, c, glow, aura, mote, k=6, sp=17, y=150, n=6, curved=True, lore=None):
    blade(w, y, 206, k, c, "leaf", glow=glow, aura=aura, mote=mote, n=n, th=2.6, lore=lore)
    for s in (1, -1): w.blade([(0, y - 2), (s * sp, y + 4), (s * (sp + 3), y + 24), (s * (sp - 2 if curved else sp + 1), y + 46)] if curved else [(s * sp, y), (s * sp, y + 22), (s * sp, y + 44)], pts((0, k * .5), (.5, k * .8), (1, 0)), edge="ab", th=2.4, seg=14, pal=C(c), hamon=1.4, glow=glow, part="prong", lore=lore)
def t_lev(w): prongs(w, "3AA8D0", "A0F4FF", "1A80C0", ("wave", "9FF0FF"), 7, 20, lore=scales("1E6A98")); [curve(w, [(0, 146), (s * 11, 140 + q), (s * 19, 150 + q)], 2.8, "E88A78", "horn", None, 2.4, 8) for s in (1, -1) for q in (-10, 2)]; w.gem(149, 9, "F4F8FF", "FFFFFF"); coil(w, 30, 138, 5, "2E8A7A", 5, 1, 1.4)
def t_other(w): prongs(w, "7A3AE0", "D0A0FF", "5A18C0", ("shard", "D0A0FF"), 7, 18, curved=False, lore=runes("F0E0FF", step=9)); w.band(144, 8, 46, M("3A2A54"), d=10); two(w, 0, 148, "eye", "D0A0FF", 1.5, 240, 6)
add(black_spear_of_vanity=vanity(0), black_spear_of_vanity_mirror=vanity(1), black_spear_of_vanity_peacock=vanity(2), black_sword_greed_spear=spear(300, "2A1E28", "3A2A40", "6A2438", s_greed), bone_lance=spear(301, "6A4A2E", "8A7A58", "4A3420", s_bone), crimson_lions_flame_lance=spear(302, "A01E1E", GOLDC, "6A1010", s_lion), deepwatch_harpoon=spear(303, "1E5A64", "8FC8D0", "123A44", s_harp),
 direwolf_fang_spear=spear(304, "7A5A38", "8A8E9A", "5A4430", s_wolf), elders_spear=spear(305, "5A3A2A", "4A4450", "8A2A20", s_elder), gae_bolg_heartseeker=spear(306, "3A0E16", "8A1426", "5A0E1C", s_gae), gungnir_the_unerring=spear(307, "22347A", GOLDC, "3A54B0", s_gung), legendary_spear=spear(308, "8A6038", "A8B4CC", "2A3A7A", s_leg), lizardman_scouts_spear=spear(309, "3E7A3A", "A87A3A", "8A6A3A", s_liz), magic_tool_spear=lambda: samples.magic_tool_spear()[:2],
 rift_breaker=spear(311, "4A1E6A", "B0A8C8", "7A2A9A", s_rift, end="none"), valkarins_stormlance=spear(312, "7A8AA8", "C8D4E8", "3A4E8A", s_storm, y=134), valkyrie_drill_lance=s_drill, zephyrs_sigh=spear(314, "2E6A50", GOLDC, "E0E8D8", s_zeph),
 aurliels_seraph_halberd=G2(61, "E0D8C0", GOLDC, "F4F0E4", g_aur), dead_blade=G2(62, "2A2030", "5A3A60", "4A2A50", g_dead, y=134), dragoons_halberd=G2(63, "24345A", GOLDC, "3A5AA0", g_drag), magic_emperors_black_halberd=G2(64, "17121C", "8A2A58", "3A1A2E", g_emp), overprotective_halberd=G2(65, "8A92A4", "C8D0DC", "A02030", g_over), phoenix_flame=G2(66, "8A2A18", GOLDC, "C04A20", g_phx),
 ravens_wing=G2(67, "26304A", "8A9AC0", "1A2036", g_raven, y=138), seraph_wing_halberd=G2(68, "E8ECF4", GOLDC, "2A3A9A", g_seraph, y=140), silver_wind_mountain_glaive=G2(69, "5A6070", "C8D4E4", "9A2A30", g_silver, y=164, end="none", y0=40, grips=((.36, .64),), bands=(.28,)), sun_gift=G2(70, "8A6420", GOLDC, "9A2028", g_sun, y=162, end="none", y0=40, grips=((.36, .64),), bands=(.28,)),
 leviathans_crown_trident=spear(344, "1E6A80", "8FD0D8", "0E3A4A", t_lev), otherworld_trident=spear(345, "2A1E44", "A8A0C0", "4A3480", t_other))

# ---------------------------------------------------------------- scythes
def scy(seed, L, wood, fit, wrap, path, wa, wb, c, glow, aura, lore, mote, f=None, n=8, wd=5.6, **kw):
    def g():
        w = pole(seed, L, L - 12, wood, fit, wd, wrap, **{"grips": ((.22, .36), (.55, .68)), "bands": (.12, .45, .88), **kw}); w.blade([(x_, L + y_) for x_, y_ in path], W("horn", 1) if 0 else pts(*wa), pts(*wb), edge="a", th=2.1, seg=20, pal=C(c), hamon=2.6, glow=glow, aura=aura, lore=lore, motes=n, mote=ico(*mote)); f and f(w, L); return w, L + 6
    return g
hook = [(4, -16), (-22, -4), (-54, -12), (-76, -36), (-82, -70)]; wa0, wb0 = ((0, 8), (.35, 12), (.75, 8), (1, 0)), ((0, 7), (.4, 6), (1, 0))
def c_greed(w, L): two(w, 0, L - 14, "eye", "FF5AA8", 1.8, 230, 5); [curve(w, [(3, L - 14), (18, L - 8 + q), (26, L + 4 + q)], 4, "2A2030", "horn", None, 2.4) for q in (0, -12)]; teeth(w, L - 22, L - 60, 60, 0, 5, "2A2030") if 0 else None
def c_belial(w, L): w.gem(L - 15, 11, "4FF0E8", "FFFFFF"); ring(w, 0, L - 15, 12, GOLDC, 1.8, "FFE090", 3); [curve(w, [(3, L - 14), (16, L - 4 + q), (30, L + 2 + q)], 4, "E0D8C8", "petal", None, 1.8) for q in (0, -10)]; [curve(w, [(-20 - 15 * i, L - 2 - 4 * i * i * .55), (-24 - 16 * i, L + 11 - 4 * i * i * .6)], 3, "C8BCA8", "horn", None, 2.4, 3) for i in range(4)]
def c_efr(w, L): chain(w, [(0, 4), (-14, -4), (-26, 14), (-34, 36), (-30, 58)], "8A5A34", 6); orb(w, 64, 7, "FF9A30", x=-30); about(w, 64, 0, 0, "flame", "FFB040", 1, 2); two(w, 0, L - 14, "flame", "FFC050", 2, 230, 5)
def c_nek(w, L): two(w, 0, L - 13, "skull", BONE, 2, 60, 5.4); [w.quad("page", [np.array((q + 5 * a, y + 7 * b, 0)) for a, b in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(w.alloc(face("E8DCB8", "FFFFFF", "B0A078", 4, 14, 10)), 10, 14), np.array((0, 0, s))) for q, y in ((15, 150), (-16, 108), (17, 90)) for s in (1, -1)]; coil(w, 60, 160, 5, "B45CFF", 4, 1, .9, "B45CFF"); curve(w, [(3, L - 14), (15, L - 8), (26, L - 14)], 5, "4A1F78", "horn", "B45CFF", 2.4)
def c_horse(w, L): [curve(w, [(-14 - 13 * i, L - 4 - 3 * i * i * .8), (-16 - 14 * i, L + 14 - 3 * i * i * .8)], 4.4, "A04AF0", "petal", "D08AFF", 1.4, 4) for i in range(6)]; curve(w, [(3, L - 14), (12, L - 2), (8, L + 12)], 4, "8A929E", "horn", None, 2.6); two(w, 0, L - 14, "skull", "E8E0F0", 1.9, 60, 5.4)
def c_vas(w, L): w.gem(L - 14, 12, "FF8AE8", "FFFFFF"); ring(w, 0, L - 14, 14, GOLDC, 2, "FFE090", 3); [curve(w, [(-16 - 15 * i, L - 3 - 4 * i * i * .55), (-18 - 17 * i, L + 11 - 4 * i * i * .6)], 3.4, GOLDC, "horn", "FFE090", 2.2, 3) for i in range(5)]; [curve(w, [(4, L - 16), (15, L - 26), (10, L - 42), (18, L - 54)], 2.8, "7A3AC0", "taper", None, .8, 9)]
add(black_sword_greed_scythe=scy(257, 190, "1E1620", "3A2A40", "5A1E30", [(4, -16), (-20, -4), (-46, -18), (-58, -52), (-50, -92)], ((0, 7), (.35, 9), (.75, 6), (1, 0)), ((0, 6), (.4, 5), (1, 0)), "1E1622", "FF5AA8", "80104A", veins("FF5AA8"), ("spark", "FF5AA8"), c_greed), calamity_scythe=lambda: samples.calamity_scythe()[:2],
 djinn_weapon_belial_scythe=scy(259, 190, "D8D0C4", GOLDC, "3A8A88", [(4, -14), (-26, 0), (-60, -14), (-78, -46), (-68, -84), (-52, -96)], ((0, 8), (.4, 12), (.8, 7), (1, 0)), wb0, "C8C0B4", "6FFFF0", "18A0A0", both(runes("6FFFF0", "FFFFFF", 9), spots("9A907E", .08)), ("eye", "6FFFF0"), c_belial, 6),
 efreetis_kusarigama=scy(260, 120, "6A1E18", "D9A93F", "2A1614", [(4, -14), (-20, -4), (-44, -14), (-56, -40), (-50, -66)], ((0, 7), (.35, 11), (.75, 7), (1, 0)), ((0, 5), (.4, 5), (1, 0)), "E8781E", "FFE080", "FF5A10", fade("FFE080", .4), ("flame", "FF9A30"), c_efr, 9, 6.5, grips=((.12, .5),)),
 nekrathuls_pact_scythe=scy(261, 196, "1E1230", "B8A8D0", "4A2A70", hook, wa0, wb0, "6A3AB0", "C88AFF", "5A18C0", runes("F0E0FF", step=10), ("rune", "D0A0FF"), c_nek, 7), the_last_horseman=scy(262, 190, "9AA2AE", GOLDC, "3A2A5A", [(4, -14), (-18, -2), (-44, -12), (-60, -38), (-60, -68)], ((0, 9), (.4, 16), (.8, 10), (1, 0)), wb0, "6A28B0", "D08AFF", "6A10D0", veins("E8C0FF", n_=2), ("flame", "C070FF"), c_horse, 9),
 vassal_scythe=scy(263, 192, "8A2430", GOLDC, "3A1A4A", hook, ((0, 7), (.35, 9), (.75, 6), (1, 0)), wb0, "C4C8D4", "E8B0FF", "7A2AC0", both(draw([(.05, .8), (.8, .8)], "7A3AC0", None, 2)), ("star", "F0C0FF"), c_vas))

# ---------------------------------------------------------------- whips
def wh(seed, wrap, fit, pom, gem, path, c, glow, f=None, mote=None, k=3, lore=None, L=170):
    def g(): w = Weapon(seed); hilt(w, wrap, fit, 8, 42, gem, pom); whip(w, [(0, 44)] + path, c, k, glow, None, lore, mote); f and f(w, *path[-1]); return w, L
    return g
spiral = [(6, 60)] + [(-6 + r * math.cos(a), 104 + r * math.sin(a)) for a, r in zip(np.linspace(-1.2, 4 * math.pi, 26), np.linspace(40, 9, 26))]
def w_jung(w, x_, y_): [curve(w, [(q * .2, 6), (q, -8), (q * 1.7, -18)], 4, c, "petal", None, 1.2, 6) for q, c in ((-9, "E0502A"), (-3, "F09A30"), (3, "B04AC0"), (9, "E0502A"))]; [curve(w, [(p[0], p[1]), (p[0] + 7, p[1] + 5)], 2.2, "D8C060", "horn", None, 2, 3) for p in loops(56, 150, 20, 2, 9)]; [spr(w, p[0] - 7, p[1], "leaf", "6AC040", 1.6, 100) for p in loops(60, 158, 20, 2, 6)]
def w_vas(w, x_, y_): w.gem(y_, 10, "E08AFF", "FFFFFF", x=x_); w.blade([(x_, y_ + 2), (x_, y_ + 22)], W("diamond", 5), edge="ab", seg=5, th=2, pal=C("8A7AA0"), hamon=1.2, glow="E08AFF"); w.band(40, 12, 17, M("5A5068"), d=17)
def w_viper(w, x_, y_): w.gem(y_, 12, "2EA84A", "B0FFB0", x=x_); [w.gem(y_ + 3, 3, "FFE040", "FFFFFF", x=x_ + q) for q in (-4, 4)]; [curve(w, [(x_ + q, y_ - 4), (x_ + q * 1.3, y_ - 12)], 1.5, "F4F0E0", "horn", None, 1.4, 2) for q in (-3, 3)]; curve(w, [(x_, y_ - 4), (x_ + 1, y_ - 16)], 1, "E03040", "even", None, .7, 3)
def w_sun(w, x_, y_): [ (w.gem(p[1], 9, "FFC030", "FFF8D0", x=p[0]), spr(w, *p, "sun", "FFE070", 2.4, 230)) for p in loops(56, 156, 20, 2, 6)]; w.blade([(x_, y_), (x_ + 8, y_ + 8), (x_ + 3, y_ + 17), (x_ - 5, y_ + 12)], W("horn", 3), edge="", seg=9, pal=C("FFE080"), hamon=0, glow="FFF0B0")
def broken():
    w = Weapon(355); hilt(w, "26345E", GOLDC, 8, 42, None, "ring"); [ring(w, 0, -2, 11, "7A8296", 2.6, None, 3.4, -60, 220)]; chain(w, [(0, 44), (12, 58), (6, 78), (-8, 94), (4, 114)], GOLDC, 8); chain(w, [(2, 48), (16, 64), (0, 84), (-4, 104), (8, 116)], "6A7284", 7)
    w.blade([(26, 158), (-6, 168), (-28, 146), (-20, 118), (6, 108)], W("spindle", 11), W("spindle", 5), edge="a", th=2.4, seg=20, pal=C("5AB0DC"), hamon=2.4, glow="BFF4FF", aura="2A88E0", lore=runes("E8FCFF", step=8), motes=8, mote=ico("snow", "CFF4FF")); w.gem(114, 9, "BFF4FF", "FFFFFF", x=5); return w, 172
def vchain():
    w = Weapon(357); hilt(w, "3A2A24", "6A7080", 8, 42, None, "ring"); chain(w, [(0, 46), (10, 70), (-6, 94), (6, 118)], "9AA2B4", 8); orb(w, 138, 15, "4A505E"); [w.band(q, 4, 31, M(GOLDC), d=31) for q in (128, 144)]
    for i in range(10): a = i * math.pi / 5; curve(w, [(14 * math.cos(a), 138 + 14 * math.sin(a)), (25 * math.cos(a), 138 + 25 * math.sin(a))], 3.8, "B8C0D0", "horn", "BFE8FF", 3, 3)
    two(w, 0, 137, "paw", "4FF4FF", 1.5, 230, 16); about(w, 138, 34, 30, "spark", "6FF4FF", 5); return w, 166
def towel():
    w = Weapon(358); w.blade(loops(24, 152, 6, 2, 20), lambda u: 7 * (1 + .12 * math.sin(u * 40)), edge="", th=5, seg=26, pal=pal("A8A4A0", "ECE8E2", "FFFFFF", "FFFFFF"), hamon=0, lore=both(lambda a, g, R: [draw([(i / 14, 0), (i / 14 + .05, 1)], "B8B2AA", None, 1)(a, g, R) for i in range(14)], draw([(.86, 0), (.86, 1)], "D04A5A", None, 3), draw([(.91, 0), (.91, 1)], "5A8AD0", None, 2)), glow="FFFFFF", part="towel")
    w.blade([(0, 28), (-3, 12), (-7, -4)], pts((0, 6), (1, 13)), edge="", th=1.4, seg=8, pal=pal("A8A4A0", "ECE8E2", "FFFFFF", "FFFFFF"), hamon=0, lore=both(draw([(.6, 0), (.6, 1)], "D04A5A", None, 3), draw([(.72, 0), (.72, 1)], "5A8AD0", None, 2), bars("C8C2BA", 3, 1, False) if 0 else None)); [curve(w, [(-7 + q, -3), (-8 + q, -10)], .9, "ECE8E2", "even", None, .8, 2) for q in (-10, -6, -2, 2, 6, 10)]; w.grip(30, 50, 14, ("F4F0EA", "D0CAC2"), ("A8A4A0", "D8D2CA", "FFFFFF")); about(w, 150, 16, 12, "drop", "BFE8FF", 4, 1.2); return w, 156
add(junglethorn_whip=wh(35, "2E6A2A", "8A6A3A", "none", None, loops(56, 160, 20, 2)[1:], "4A9A38", None, w_jung, ("leaf", "8FE060"), 3.4), vassal_whip=wh(36, "5A3A2A", "6A7080", "ring", None, loops(56, 146, 20, 1.6)[1:], "4A3A52", "E08AFF", w_vas, ("spark", "E8A8FF"), 3), viper_whip=wh(37, "5A3E26", "3A7A3A", "spike", None, spiral, "4AA03E", None, w_viper, ("drop", "9FFF60"), 4, both(scales("245A20"), None)), anheteps_sunscourge=wh(354, "B0782A", GOLDC, "gem", "7FE8F0", loops(56, 156, 20, 2)[1:], "FFE9A0", "FFF0A0", w_sun, None, 1.6),
 starlight_whip=wh(356, "C08A2A", "FFE080", "ring", None, loops(50, 158, 24, 2.4)[1:], "E8F0FF", "FFFFFF", lambda w, x_, y_: [star4(w, x_, y_ + 4, 13, "FFE890")] + [curve(w, [(q, 4), (q * 2.4, -2)], 2, "FFE080", "even", None, 2.4, 2) for q in (4, -4)], ("star", "D8E8FF"), 1.8), brokenbond=broken, vassal_chain=vchain, white_whip_of_welting=towel)
