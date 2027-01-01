"""One function per staff: the pole, its own centrepiece, its own runes. y = 0 is the middle of the head, +z faces the viewer.
Entry: id: (element, centrepiece, rune layout, idea, why, keeps, left out). Text is reused by sheets.py for the pictures and CONCEPTS.md."""
import math
import kit
from kit import R
C, I = {}, {}
sin, cos = (lambda d: math.sin(math.radians(d))), (lambda d: math.cos(math.radians(d)))


def staff(i, **k):
    def w(f): C[i], I[i] = f, k; return f
    return w


def pole(S, a, b, w=1.3, top=-5, foot=-46, wrap=None, band=None, gy=(-31, -22), lean=False):
    S.pole(foot, top, w, a, b, 2.5)
    if wrap:
        for k in range(int((gy[1] - gy[0]) / 1.5)): S.box(0, gy[0] + .75 + k * 1.5, 0, w + .45 + (k % 2) * .15, 1.3, w + .45 + (k % 2) * .15, wrap)
    if band:
        for y in (gy[0] - .6, gy[1] + .6, top - 1, foot + .6): S.box(0, y, 0, w + .8, .9, w + .8, band)


def wand(S, a, b, w=1.5, top=-5, wrap=None, band=None): pole(S, a, b, w, top, -26, wrap, band, (-22, -14))


def arcpts(r, a0, a1, n, x=0, y=0, z=0): return [(x + cos(a0 + (a1 - a0) * i / n) * r, y + sin(a0 + (a1 - a0) * i / n) * r, z) for i in range(n + 1)]


def card(S, el, k, x, y, z, size, ry=0, rz=0, rx=0, back=True, mirror=False):
    """One loose rune."""
    p = R.Part()
    R.card(p, el, k, (0, 0, 0), (-1, 0, 0) if mirror else (1, 0, 0), (0, 1, 0), size, back)
    if mirror: p.quads = [(t, (q[1], q[0], q[3], q[2]), (u[2], u[1], u[0], u[3])) for t, q, u in p.quads]
    with S.at(x, y, z, rx, ry, rz): S.runes([p])


FL = ["..a...", ".aa.a.", ".abaa.", "abbba.", "abccba", "abccba", ".bccb."]


# ================================================================ fire
@staff("cantors_cinderstaff", el="Fire", centre="a burning hymn book, open on a charred lectern", rune="a crooked line of song rising off the page",
       idea="The hymn book lies open and burns without ending. Its verses leave the page as glowing runes.",
       why="The Ashen Cantor sings his spells from burning pages.", keeps="charred ring, thorns, ember cracks, chain, flames, floating pages, red wrap, the yellow ember")
def _(S):
    k, k2, pg = "2b2224", "3b3032", "c9a884"
    pole(S, k, k2, 1.7, -6, wrap="6b2430", band="8a5a2a")
    for y in (-10, -15, -37): S.box(.3, y, .88, .35, 2, .1, "ff9a30", 1)
    S.ring(6.4, 18, 1.9, 1.1, 1.3, [k, k2, k], a0=-60, a1=240)
    for t in (90, 0, 180, 45, 135): S.seg((cos(t) * 6.6, sin(t) * 6.6, 0), (cos(t) * 9, sin(t) * 9, 0), .7, k2)
    S.box(0, -5, 0, 3, 1.4, 3, k2); S.box(0, -3.8, 0, 1.4, 2, 1.4, k)
    for s in (-1, 1):
        with S.at(0, -2.4, .4, rx=28):
            with S.at(0, 0, 0, rz=s * 14):
                S.box(s * 2.7, -.1, 0, 5.4, .5, 5.2, "5a1f1c"); S.box(s * 2.6, .45, 0, 4.9, .6, 4.7, pg)
                for r in range(4): S.box(s * 2.6, .78, -1.5 + r, 3.5, .06, .3, "7a3a20")
                S.box(s * 5, .55, 0, .4, .5, 4.6, "ff7a1c", 1)
    S.pix(FL, .62, {"a": "ff6a14", "b": "ffb02e", "c": "fff0a0"}, .7, 1, y0=-1.2, z=-1.3)
    S.path([(-5.8, -3, 0), (-6.8, -5, .6), (-6.2, -7.4, .8), (-7, -9.6, .5)], .5, .5, ["8a5a2a", "5e3d1c"])
    with S.at(5.6, 4.4, 1.6, ry=-20, rz=-18, magic=True): S.box(0, 0, 0, 2.2, 2.8, .15, pg); S.box(0, -1.4, .02, 2.2, .35, .2, "ff8a20", 1)
    with S.at(-5, 7.6, .4, ry=25, rz=22, magic=True): S.box(0, 0, 0, 1.8, 2.3, .15, "a88460")
    for i, (x, y, s) in enumerate([(-1.7, 3.8, 1.8), (.4, 5.6, 1.65), (2.4, 7.0, 1.5), (1.3, 9.0, 1.3), (-.9, 10.4, 1.1)]): card(S, "fire", (2, 6, 8, 4, 0)[i], x, y, 1.2, s, rz=(12, -8, -14, 10, 16)[i])
    S.halo(0, 1, -.2, 6, "ff8a28", .45)


@staff("staff_of_ember_visions", el="Fire", centre="a pale flame-bird spreading its wings on an open ember bud", rune="three runes riding the red ribbon, one per charge",
       idea="The bud has opened and the flame-bird stands in it, wings up. The ribbon trails behind like a tail.",
       why="The staff shapes a small harmless flame into a vision, a hummingbird among them. Three charges, three runes: a spent one goes dark.",
       keeps="slim black staff, ember bud and petals, flame-bird, long red ribbon, ember specks (fewer)")
def _(S):
    pole(S, "241f2e", "322b40", 1.1, -5, band="7a2a20")
    for t in range(0, 360, 60):
        with S.at(0, -4.6, 0, ry=t): S.path([(0, 0, .6), (0, 1.4, 2.2), (0, 3.0, 2.9), (0, 4.3, 2.4)], 1.7, .8, ["8f2a16", "d2521a", "ff9a34"])
    S.box(0, -3, 0, 2.2, 2.4, 2.2, "ffb648", 1)
    w, o, y = "fff2cc", "ffc05a", "ff8c30"
    S.pix(["..cc..", ".wwww.", ".wkwk.", "..bb..", ".wwww.", "wwccww", "wwccww", ".wwww.", "..ww.."], .55, {"w": w, "b": "ff6a14", "k": "3a1408", "c": o}, 1.5, 1, y0=-.6, z=.4)
    wing = ["oo......", "yooo....", ".yowoo..", "..ywwoo.", "..yowwww", "...yowww", "....yoww", "......yo"]
    for s in (-1, 1):
        with S.at(s * 1.5, 1.6, 0, ry=s * 18, rz=-s * 22): S.pix([r if s < 0 else r[::-1] for r in wing], .74, {"w": "ffe2a0", "o": "ffb040", "y": "f0701c"}, .45, 1, cx=8 if s < 0 else 0, y0=-1.6)
    for x, h in ((-.6, 3.2), (0, 4.2), (.6, 3.2)): S.seg((x, -.4, -.4), (x * 3, -h, -3.2), .6, o, 1)
    pts = [(.6, -4.4, -.8), (3.4, -2.4, -1.6), (6.0, -2.6, -1.4), (7.8, -5, -.8), (8.4, -8.6, -.2), (7.4, -12.4, .2), (8.2, -15.4, .4)]
    S.path(pts, .75, .5, ["b01c28", "8c1420"])
    for i, (x, y_) in enumerate([(6.7, -4), (8.2, -8.4), (7.6, -13)]): card(S, "fire", (2, 6, 0)[i], x, y_, .7, 2.1 - .2 * i)
    for x, y, z in ((-3.6, 7.6, 1), (3, 8.8, 0), (-6.4, -1.6, .6)): S.box(x, y, z, .45, .45, .45, "ffc050", 1, rz=45)
    S.halo(0, 2, 0, 6.5, "ff9a40", .4)


@staff("explosion_wizards_staff", el="Fire", centre="a crimson stone caught in the moment it blows apart", rune="two flat rune circles stacked over the stone",
       idea="The stone is frozen in mid-blast: a white-hot heart, and shards that hang a hand's width apart.",
       why="Its owner knows one spell. The stacked circles are the chant that comes before the blast.",
       keeps="crooked brown staff, gold bands, claws, crimson stone, embers (as the shards)")
def _(S):
    pole(S, "4a2c1e", "5c3826", 1.4, -8, wrap="3a2016", band="c8923a")
    S.path([(0, -8.5, 0), (.9, -7, 0), (.2, -5.6, 0)], 1.6, 1.6, "5c3826"); S.box(0, -5, 0, 3, 1, 3, "c8923a")
    for t in range(0, 360, 90):
        with S.at(0, -5, 0, ry=t + 45): S.path([(0, 0, 1.2), (0, 1.8, 3.6), (0, 4.2, 4.2), (0, 6.2, 3.4)], .95, .5, ["d9a84a", "b07c2e"])
    S.box(0, -.4, 0, 1.9, 1.9, 1.9, "fff3c4", 1, rz=45)
    n = [(-1.9, -1.8, .8, 20), (1.9, -2, .6, -25), (0, -3.2, .5, 0), (-2.4, .6, .2, -20), (2.5, .4, -.2, 28), (-1.1, 2.1, .7, 12), (1.4, 2.3, .3, -30), (0, .2, -2.4, 10), (.2, -.6, 2.5, -14)]
    for i, (x, y, z, a) in enumerate(n): S.box(x, y, z, 1.6, 1.9 - i % 3 * .3, 1.5, ("c4142a", "e8283a", "8f0c20")[i % 3], .55, rz=a, ry=a)
    S.runes(R.hoop("fire", 5.0, 2.1, c=(0, 4.2, 0), tilt=0, runes=20, segs=10, speed=1) + R.hoop("fire", 2.6, 1.1, c=(0, 7.2, 0), tilt=0, runes=20, segs=10, speed=-1.4))
    S.halo(0, 0, 0, 5.5, "ff5030", .55)


# ================================================================ water, storm, wind
@staff("wand_of_bubbles", el="Water", centre="a soap ring blowing one bubble that has not let go yet", rune="one rune sealed in each loose bubble",
       idea="A proper bubble wand. The film in the ring swells into a big wobbling bubble; three small ones drift off.",
       why="It blows harmless bubbles, and once a day one of them holds enough air to breathe under water.",
       keeps="long bubble, pastel shine, pale blue wire, brown wrap, three loose bubbles, end bead")
def _(S):
    wand(S, "8fa6f0", "a9bcf8", .9, -4.6, wrap="7a4a2a"); S.box(0, -26.5, 0, 1.8, 1.8, 1.8, "d8e4ff")
    pas = ["ffb8e0", "b8f0ff", "c8ffd8", "fff0b8", "d8c8ff", "b8e0ff"]
    S.ring(4.4, 18, 1.6, .9, 1, ["8fa6f0", "a9bcf8"]); S.box(0, -4.6, 0, 1.6, 1, 1.6, "6f86d8")
    for z, r in ((.8, 3.4), (2.0, 4.1), (3.2, 3.9), (4.4, 2.9)):                        # the bubble, one stepped slice after another
        n = 7
        for j in range(n):
            y = r * (2 * (j + .5) / n - 1); h = math.sqrt(r * r - y * y); c = pas[(j + int(z)) % 6]
            S.box(0, y, z, 2 * h, 2 * r / n, 1.2, c, .7, .13)
            for q in (-1, 1): S.box(q * (h - .25), y, z, .5, 2 * r / n, 1.2, c, .9, .3)
    S.box(-1.3, 1.7, 5.2, .9, .9, .2, "ffffff", 1); S.box(-2.1, .9, 5.1, .5, .5, .2, "ffffff", 1)
    for k, (x, y, z, r) in enumerate([(6.6, 5.4, 1, 1.6), (-6.4, 6.6, 0, 1.25), (5.6, -7.2, 1, 1.05)]):
        card(S, "water", (1, 6, 9)[k], x, y, z, r * 1.2)
        with S.at(x, y, z, ry=10, magic=True):
            for w, h in ((2, 1.3), (1.3, 2)): S.box(0, 0, 0, r * w, r * h, r * 1.3, pas[k + 1], .8, .3, faces="s")
            S.box(-r * .5, r * .5, r * .7, .35, .35, .1, "ffffff", 1, faces="s")


@staff("stormcaller_staff", el="Storm", centre="a thunderhead locked in an iron cage", rune="three torn pieces of a broken orbit",
       idea="A dark cloud pushes against the bars of its cage, with lightning inside and rain under it. The rod on top feeds it.",
       why="Storm Magic does not come from a book here; it comes from the staff, so the staff has to hold a whole storm.",
       keeps="cloud belly, silver horns (now the cage bars), long lightning rod with ring and fins, rain drops, bolt inlay, gust wire")
def _(S):
    pole(S, "4a5060", "5a6274", 1.3, -7, wrap="2c3448", band="b8c4d8")
    S.path([(sin(a * 40) * 1.2, -16 + a, cos(a * 40) * 1.2) for a in range(9)], .3, .3, "b8c4d8")
    S.box(0, -6.6, 0, 3.4, 1, 3.4, "b8c4d8"); S.box(0, 5.4, 0, 2.6, .9, 2.6, "b8c4d8")
    for t in range(0, 360, 60):
        with S.at(0, 0, 0, ry=t): S.path([(0, -6.2, 1.2), (0, -3.6, 4.4), (0, 0, 5.2), (0, 3.4, 3.8), (0, 5.4, 1)], .6, .6, ["c8d2e4", "98a4ba"])
    for x, y, z, w, h, c in [(0, 0, 0, 5, 3, "3c4468"), (-2.2, .5, .5, 3, 2.6, "4b5480"), (2.2, .3, .6, 3, 2.8, "4b5480"), (.4, 1.9, -.2, 3.6, 2, "6a74a4"), (-.8, 1.5, 1.8, 2.4, 2, "6a74a4"), (1.2, .1, 2, 2.4, 2, "565f90"), (0, -1.2, 0, 4.4, 1, "282e4c")]: S.box(x, y, z, w, h, 3.4, c)
    S.path([(.6, .6, 3.6), (-.5, -.7, 3.7), (.5, -1, 3.7), (-.7, -3.4, 3.4)], .6, .4, "e4dcff", 1)
    S.path([(-2, -1.4, 2), (-2.6, -2.6, 2), (-2.1, -2.8, 2), (-2.8, -4.2, 1.8)], .4, .3, "b9a4ff", 1)
    for x, y in ((1.4, -2.6), (2.4, -3.4), (.8, -4.2)): S.box(x, y, 1, .3, .9, .3, "9cc8ff", 1)
    S.box(0, 9, 0, .7, 7, .7, "c8d2e4"); S.ring(1.4, 8, 1.1, .4, .4, "e4ecfa", "y"); S.box(0, 8, 0, 2.6, .4, .4, "98a4ba"); S.box(0, 8.6, 0, .4, .4, 2.6, "98a4ba"); S.box(0, 12.7, 0, 1.1, 1.1, 1.1, "f4f0ff", 1, rz=45)
    S.runes(R.broken_orbit("storm", 7.2, 2.7, [(210, 80, 30, 5, 0, 5), (335, 64, 12, 60, 5, 4), (88, 80, 24, -30, 5, 5)]))
    S.halo(0, -.6, 1, 5.5, "8a78ff", .45)


@staff("windwheel_staff", el="Wind", centre="a six-sail pinwheel turning in a steel ring", rune="one rune on each sail, spinning with the wheel",
       idea="The pinwheel gets real sails, folded like paper. Each sail carries one wind rune, lit when a charge is stored.",
       why="Spells store wind charges until they are let go. You can count them on the sails.",
       keeps="blue-steel ring, gold bosses and crystals, pinwheel, hub, two hanging gold rings, red-brown staff")
def _(S):
    pole(S, "6e3426", "7f4030", 1.3, -7.6, wrap="4a2018", band="c8a040"); S.box(0, -7.4, 0, 2.4, 2, 2.4, "d8b04c")
    S.ring(7, 24, 2.0, 1.1, 1.5, ["4c5f8a", "5c70a0"])
    for t in range(0, 360, 60): S.box(cos(t + 30) * 7, sin(t + 30) * 7, 0, 1.3, 1.3, 2, "e4c050", rz=t + 30); S.box(cos(t + 30) * 7, sin(t + 30) * 7, 1.1, .7, .7, .3, "c8fff0", 1, rz=t + 30)
    for i in range(6):
        with S.at(0, 0, 0, rz=i * 60 + 12):
            S.box(1.5, 2.9, .3, 2.7, 3.6, .35, "d8f4ec", .35, ry=28); S.box(2.5, 4.6, .55, 1.3, 1.2, .3, "f4c84a", .2, ry=28); S.box(.3, 3.0, -.1, .5, 5.2, .5, "e4c050")
            card(S, "wind", (0, 2, 3, 5, 8, 4)[i], 1.5, 3.0, .95, 1.75, ry=28, back=False)
    S.box(0, 0, .6, 1.9, 1.9, 1.9, "e4c050", rz=45); S.box(0, 0, 1.7, 1, 1, .4, "b8ffe8", 1, rz=45)
    for s in (-1, 1):
        with S.at(s * 6.2, -6.6, 0): S.ring(1.5, 10, 1, .5, .5, "d8b04c")


# ================================================================ wood and nature
@staff("hedge_wizards_oak_staff", el="Nature", centre="a tiny oak tree growing from the top, with a glowing knothole", rune="three crooked marks he carved himself",
       idea="The staff never stopped being a tree: it grew a small crown of leaves. Green light sits in the knothole.",
       why="Cut from a hedge by a mage who wanted to look the part. The spark jumps off the knot, so the knot is where the light is.",
       keeps="knotted oak, fork branches, leaf crystal (hangs as an acorn), leaf cord and leaves")
def _(S):
    a, b = "5b3b22", "6d4a2c"
    pole(S, a, b, 1.8, -5); S.box(.7, -19, 0, 1.6, 1.4, 1.6, b); S.box(-.6, -36, 0, 1.6, 1.4, 1.6, a)
    S.box(0, -3, 0, 3.4, 5, 3, b); S.box(0, -2.8, 1.5, 1.9, 2.5, .3, "24160c"); S.box(0, -2.8, 1.65, 1, 1.5, .2, "9cff5a", 1)
    S.path([(-1, -.6, 0), (-2.6, 1.4, 0), (-3.6, 3.2, 0)], 1.3, .8, a); S.path([(1, -.6, 0), (2.4, 1.2, .3), (4.6, 2, .5)], 1.2, .8, b); S.seg((0, -.6, 0), (.2, 3.4, -.5), 1.2, a)
    for i, (x, y, z, w) in enumerate([(-3.8, 4.4, 0, 4), (0, 5.6, -.6, 5), (3.6, 3.6, .4, 3.6), (-1.4, 7.8, 0, 3.6), (1.8, 6.4, 1, 3.2), (-2.2, 3.8, 1.8, 2.6)]): S.box(x, y, z, w, w * .72, w * .9, ("3f7a2c", "4f8f36", "346824")[i % 3])
    S.seg((4.6, 1.6, .5), (4.6, -.6, .5), .25, "8a6a3a"); S.box(4.6, -.8, .5, 1.5, .7, 1.5, "7a5230"); S.box(4.6, -1.8, .5, 1.1, 1.4, 1.1, "a8ffb0", 1); S.box(4.6, -2.8, .5, .5, .6, .5, "e4ffd0", 1)
    S.box(0, -11, 0, 2.3, .8, 2.3, "4f8f36")
    for s in (-1, 1): S.box(s * 1.3, -12.2, .4, .5, 2.2, 1, "3f7a2c", rz=s * 18)
    for k, (y, r) in enumerate([(-7.0, 14), (-9.2, -12), (-14.3, 9)]): card(S, "nature", (4, 6, 2)[k], .1 * k, y, .98, 1.5, rz=r, back=False)
    S.halo(0, -2.8, 1.9, 3, "80ff50", .4, 1)


@staff("apprentice_birch_wand", el="Nature", centre="one closed blossom bud, green light between its petals", rune="none: she has not learned any yet",
       idea="Four birch splinters open like fingers round a pale bud that is just about to flower.",
       why="Made for a first apprentice; magic mostly means patience. Petal Spark is the first petal coming loose.",
       keeps="birch bark, splinter cradle, pale crystal (the heart of the bud), leaf ring and leaf bands")
def _(S):
    wand(S, "e4dcc8", "d4cab2", 1.5, -4.4)
    for i, y in enumerate((-7, -10, -12.5, -17, -20, -24)): S.box((-.3, .3, .1)[i % 3], y, .78, .8, .35, .08, "4a4238")
    for t in range(0, 360, 90):
        with S.at(0, -4.6, 0, ry=t + 45): S.path([(0, 0, .5), (0, 1.9, 2.2), (0, 4.2, 2.8), (0, 6, 2.5)], 1.1, .45, ["d4cab2", "e4dcc8", "c0b498"])
    S.gem(0, -3.6, 0, 6.4, 2.6, ["4fae5a", "a8ffc0", "d8ffe0", "ffffff"], 1)
    for t in range(0, 360, 72):
        with S.at(0, -3.4, 0, ry=t): S.path([(0, 0, .9), (0, 1.8, 2.1), (0, 4, 2.0), (0, 5.8, .8)], 2.0, 1.1, ["f4b8cc", "ffd4e0", "fff0f4"], .15)
    with S.at(3.6, 4.6, 1.5, rz=-35, magic=True): S.box(0, 0, 0, 1.1, 1.6, .25, "ffd4e0", .5)
    for t in range(0, 360, 60):
        with S.at(0, -12, 0, ry=t): S.box(0, -.8, 1.4, 1, 2.6, .3, "3f8a3a", rx=-28)
    for y in (-14.4, -16.8, -19.2): S.box(0, y, 0, 2, .6, 2, "4a9a44")
    S.halo(0, 0, 0, 4.2, "90ffb0", .35)


@staff("staff_of_the_apprentice", el="All eight schools", centre="an eight-sided die held in curling roots", rune="a rune on every face of the die",
       idea="A blue-violet crystal cut as a big d8, with crystals growing from the roots under it.",
       why="The staff rolls a d8 once and is bound to that school of magic. The die shows which one: its rune stays lit.",
       keeps="gnarled wood, vines, cord wrap, charms and beads, head curls, blue-violet crystals, a few sparkles")
def _(S):
    a, b = "5a4230", "6b503a"
    pole(S, a, b, 1.7, -6, wrap="b89a6a"); S.box(.5, -13, .2, 1.8, 2, 1.8, a)
    S.path([(sin(t * 50) * 1.25, -20 + t * 1.2, cos(t * 50) * 1.25) for t in range(12)], .4, .4, "4a7a3a")
    for t, h in ((0, 5.6), (72, 4.4), (144, 5.6), (216, 4.4), (288, 5)):
        with S.at(0, -6.2, 0, ry=t + 20): S.path([(0, 0, .6), (0, 1.6, 2.8), (0, h - 1.2, 4.2), (0, h, 3.6), (0, h - .8, 2.9)], 1.2, .55, [b, a])
    n = 4; col = ["5a4ad8", "7a6cf0", "9c94ff"]                                   # the die: two stepped pyramids
    for k in range(n):
        w = 5.6 - k * 1.5
        for s in (-1, 1): S.box(0, 1.6 + s * (.5 + k * 1.05), 0, w, 1.05, w, col[min(2, k) if s > 0 else (0 if k > 1 else 1)], .4, ry=45)
    for f in range(4):
        for s in (-1, 1):
            with S.at(0, 1.6, 0, ry=f * 90 + 45):
                p = R.Part(); R.card(p, "star" if f % 2 else "mind", (f * 2 + (s > 0)) % 10, (0, 0, 0), (1, 0, 0), (0, 1, 0), 2.0, False)
                with S.at(0, s * 1.95, 2.35, rx=-s * 36): S.runes([p])
    for x, z, h, r in ((-2.4, 1.6, 3, 24), (2.6, 1.4, 2.6, -28), (1, 2.6, 2.2, -8)): S.gem(x, -5.4, z, h, 1.1, ["6a5ae0", "b0a8ff", "e8e4ff"], .7, (1, 1, .7, .35), rz=r)
    for i, y in enumerate((-9.5, -11)): S.seg((-1 - i * .2, -8.4, 1), (-1.9 - i * .5, y, 1.1), .2, "b89a6a"); S.box(-1.9 - i * .5, y - .5, 1.1, .8, .8, .8, ("d84a4a", "4ac8d8")[i])
    for x, y, z in ((-4.6, 6.2, 1), (4.8, 5, 0), (3.4, 7.6, 0)): S.box(x, y, z, .5, .5, .5, "e4dcff", 1, rz=45)
    S.halo(0, 1.6, 0, 6, "8070ff", .35)


@staff("serpant_head_staff", el="Venom and ice", centre="a five-headed silver hydra, jaws open round ice crystals", rune="scale-runes in the hollow of the twined bodies",
       idea="The five snakes rear up apart with open jaws, each head turned its own way, a cold crystal between the fangs.",
       why="Ten charges, a petrifying gaze and Venom Strike. Five heads with two fangs each are the ten charges.",
       keeps="all five silver heads and crystals, twined bodies, throat gem, scales, collar spikes, foot loop")
def _(S):
    a, b = "8c94a4", "a8b0c0"
    pole(S, "6e7686", "7c8494", 1.2, -14); S.path(arcpts(1.6, 0, 360, 8, 0, -48), .6, .6, a)
    for p in (0, 180): S.path([(sin(t * 36 + p) * 1.15, -24 + t * 1.0, cos(t * 36 + p) * 1.15) for t in range(20)], 1.15, 1.15, [a, b])
    S.box(0, -4.4, 0, 3, 1.4, 3, b); S.box(0, -4.4, 1.6, 1, 1, .4, "a8f4ff", 1, rz=45)
    for x, z in ((-1.9, .4), (1.9, .4), (0, -1.9)): S.seg((x, -4.2, z), (x * 1.7, -3, z * 1.7), .5, a)
    for i, (x, y, z, yaw) in enumerate([(0, 6.6, -.8, 0), (-3.4, 4.2, .2, -28), (3.4, 4.2, .2, 28), (-5.6, .4, 1, -50), (5.6, .4, 1, 50)]):
        S.path([(x * .12, -3.8, 0), (x * .5, -2 + y * .1, -.8), (x * .95, y * .55, -1.3), (x, y - .2, z - .6)], 1.2, 1.0, [a, b])
        with S.at(x, y, z, ry=yaw):
            S.box(0, .75, .8, 1.7, .8, 2.8, b, rx=-16); S.box(0, -.75, .7, 1.4, .5, 2.4, a, rx=20); S.box(0, .2, -.4, 1.6, 1.7, 1.2, a)
            for s in (-1, 1): S.box(s * .5, .1, 2, .25, .9, .25, "f4f8ff"); S.box(s * .8, 1, .7, .2, .4, .5, "c8ff40", 1)
            S.box(0, 0, 1.2, .8, .8, .8, "b8f6ff", 1, rz=45)
    S.runes(R.spiral("venom", 1.9, 1.9, -23, -7, 1.6, 8, 1.7, speed=.3))


# ================================================================ sun, moon, stars
@staff("staff_of_moonlight", el="Moon", centre="a cracked full moon hung like a lamp from a great crescent", rune="the moon's phases in a low arc under it",
       idea="The crescent is a hook now. A pale moon with craters hangs from it on a chain, and moonlight shows in its cracks.",
       why="Made by the first moon elf sages and filled with pure moonlight. A lamp fits: it lights the dark for you.",
       keeps="silver crescent, full moon, stem, blue ribbon, silver collars")
def _(S):
    a, b = "b8c0d4", "d4dcec"
    pole(S, "5a68a8", "4a5894", 1.2, -9, band=b); S.box(0, -8, 0, 2.2, 2.4, 2.2, a); S.box(0, -6.6, 0, 1.5, 1.2, 1.5, b)
    for i in range(23):
        t = -100 + i * 9.4; w = .7 + 2.5 * sin(i / 22 * 180) ** .8
        S.box(1.2 + cos(t) * (6.6 - w * .0), 1 + sin(t) * 6.6, 0, w, 1.35, 1.2, (a, b)[i % 2], .1, rz=t)
    S.path([(.2, 7.4, 0), (-.8, 6.6, 0), (-1, 4.6, 0)], .4, .4, ["e8eefa", a])
    rows = [".www.", "wwgww", "wgwww", "wwwgw", ".wgw."]
    S.pix(rows, 1.05, {"w": ("f4f6ff", .75), "g": ("c0c8e0", .6)}, 2.4, y0=-.9, cx=3.4)
    S.path([(-2, 3.6, 1.35), (-1.2, 2.5, 1.35), (-1.8, 1.6, 1.35), (-.6, .3, 1.35), (-1, -.7, 1.35)], .28, .2, "7ab4ff", 1)
    S.path([(sin(t * 32) * 1.5 + t * .0, -11 - t * 1.6, cos(t * 32) * 1.3) for t in range(14)] + [(2.6, -33, 0), (3.2, -36, .4)], .7, .5, ["3c4c9c", "5468c0"])
    S.runes(R.arc("moon", 7.6, 118, 242, 7, 1.9, c=(0, 1.4, 1.6), ease=.25, order=[0, 1, 2, 3, 4, 7, 9]))
    S.halo(-1, 1.7, 0, 5.5, "a8c4ff", .45)


@staff("scepter_of_the_double_moon", el="Day and night", centre="a marble globe, half day and half night, under two crescents", rune="a rune belt running round the globe",
       idea="The globe is split: warm marble with a gold sun on one side, dark marble with silver stars on the other.",
       why="The sky decides which spells hit twice. The half that rules now turns to the front. (Its lore names an orb, so it keeps one.)",
       keeps="marble orb, rubies, brass belt and strap, two brass crescents, neck, lattice grip")
def _(S):
    pole(S, "7a4c28", "8a5a32", 1.3, -7, wrap="5a3418", band="c89a40"); S.box(0, -13, .8, .8, .8, .3, "e02840", .6, rz=45)
    S.box(0, -6, 0, 2, 1.4, 2, "c89a40"); S.box(0, -4.8, 0, 3.4, 1, 3.4, "e0b454")
    for j, r in enumerate((2.4, 3.6, 4.2, 4.2, 3.6, 2.4)):
        y = -3.6 + j * 1.3
        for s in (-1, 1): S.box(s * r / 2, y, 0, r, 1.3, r * 1.75, ("26345c", "e8dcc4")[s > 0] if j % 2 else ("30406c", "dccdb0")[s > 0]); 
        S.box(0, y, 0, .7, 1.32, r * 1.78 + .2, "c89a40")
    for x, y in ((-1.6, 1.6), (-2.6, .4), (-1.2, -2.2)): S.box(x, y, 3.75, .5, .5, .2, "ffffff", 1)
    S.box(1.9, 1.7, 3.7, 1.2, 1.2, .3, "ffc840", 1); S.box(1.9, 1.7, 3.65, 1.2, 1.2, .3, "ffb020", 1, rz=45)
    for i in range(4): S.box(sin(i * 90 + 20) * 1.9, 3.7, cos(i * 90 + 20) * 1.9, .7, .7, .7, "e02840", .6, ry=i * 90)
    S.runes(R.hoop("moon", 5.0, 2.1, c=(0, -.4, 0), tilt=10, yaw=30, runes=20, segs=20, speed=.4))
    for s in (-1, 1): S.path([(s * .5 + x * s, y, 0) for x, y in ((.6, 4.6), (2.6, 5.2), (3.8, 6.8), (3.8, 8.8), (2.6, 10.4), (1.2, 11))], 1.1, .5, ["e0b454", "c89a40"])


@staff("superlunary_staff", el="Sun", centre="a small spiked sun turning inside three tilted gold rings", rune="one rune riding on each ring, like a planet",
       idea="The sun has real rays now and sits free in the middle. Each ring moves at its own pace.",
       why="Its Sunburst dazzles everything near. The three runes mark the places it remembers and can show again.",
       keeps="small sun and flare, all gold rings, spokes, bronze staff with bulbs")
def _(S):
    a, b, g, g2 = "8a5426", "a0662e", "e8bc50", "c89632"
    pole(S, a, b, 1.2, -9, band=g2)
    for y, w in ((-10, 2.4), (-13, 2), (-16, 2.4)): S.box(0, y, 0, w, 1.8, w, b)
    S.path([(0, -8.8, 0), (0, -7.4, 0)], 1.8, 1.4, g2)
    for n, (r, m) in enumerate(((7, dict(ry=-10)), (5.7, dict(ry=62)), (4.5, dict(rx=78, rz=16)))):
        with S.at(0, 0, 0, **m):
            S.ring(r, 24, r * .265, .65, .65, [g, g2])
            t = (48, 120, 235)[n]
            with S.at(cos(t) * r, sin(t) * r, 0, rx=-m.get("rx", 0)): card(S, "light", (0, 2, 8)[n], 0, 0, 1, 2.6)
    S.box(0, 0, 0, 2.6, 2.6, 2.6, "fff2b0", 1); S.box(0, 0, 0, 2.5, 2.5, 2.5, "ffe078", 1, rz=45); S.box(0, 0, 0, 2.5, 2.5, 2.5, "ffe078", 1, rx=45)
    for i in range(8): S.seg((cos(i * 45) * 1.8, sin(i * 45) * 1.8, 0), (cos(i * 45) * (3.6 if i % 2 else 3), sin(i * 45) * (3.6 if i % 2 else 3), 0), .7, ("ffb030", "ffd050")[i % 2], 1)
    S.seg((-6.8, 0, 0), (-3.4, 0, 0), .3, g2); S.seg((3.4, 0, 0), (6.8, 0, 0), .3, g2)
    S.halo(0, 0, 0, 5.4, "ffc040", .5)


@staff("orials_starfall_staff", el="Stars", centre="a falling star caught by its tail in a silver cradle", rune="a constellation written round it, joined by lines",
       idea="A five-pointed star comes down at a slant and the cradle has just caught it. Its long tail still burns above.",
       why="The archivist's pointer: by night it writes the sky on its enemies. The small eyes watch and record.",
       keeps="silver cradle, falling star and tail, ring of small eyes, star script, violet shaft and bands")
def _(S):
    pole(S, "3a2c6c", "46387c", 1.2, -7, band="c4c8dc")
    for i, y in enumerate(range(-20, -8, 2)): S.box((-.3, .35)[i % 2], y, .62, .35, .35, .1, "e4d8ff", 1)
    S.path([(0, -7.6, 0), (0, -6, 0)], 1.8, 1.4, "c4c8dc")
    for s in (-1, 1): S.path([(0, -6, 0), (s * 2.4, -5.4, 0), (s * 4.2, -3.6, 0), (s * 4.8, -1.2, 0), (s * 4, .6, 0)], 1.2, .55, ["d8dcec", "b0b4cc"])
    for i, x in enumerate((-3.4, -1.7, 0, 1.7, 3.4)): y = -5.2 + abs(x) * .42 - (.3 if not x else 0); S.box(x, y, .9, 1.1, .8, .5, "f4f0ff"); S.box(x, y, 1.2, .4, .5, .2, "5a2cc0", .5)
    with S.at(-.3, -.6, .2, rz=-24):
        S.pix(["....c....", "...ccc...", "...cwc...", "ccccwcccc", ".cwwwwwc.", "..cwwwc..", "..cwwwc..", ".ccc.ccc.", ".c.....c."], .68, {"c": "ffd870", "w": "fff8d8"}, 1.2, 1, y0=-3)
        for x, h, c in ((-1.3, 5.6, "ffb860"), (0, 8.4, "ffe8a8"), (1.3, 6.6, "ffa0c8"), (.6, 5, "ffffff")): S.box(x, 2.4 + h / 2, -.5, .6, h, .4, c, 1, .75)
    S.runes(R.chart("star", [(-6.4, -5.2, 1), (-7, -.4, .4), (-5.8, 4.4, 0), (-2.4, 7.8, 0)], 1.8) + R.chart("star", [(6.2, -6.4, 1), (6.8, -2, .4), (6.6, 3, 0), (7.4, 7.4, 0)], 1.8))
    with S.at(0, -1, -.8): S.ring(5.6, 24, 1.5, .22, .22, "e8e4f8", light=.7)
    S.halo(-.3, -.4, 0, 5, "ffd070", .4)


@staff("astralis_the_eye_of_the_universe", el="Cosmos", centre="a wide open eye with a turning galaxy for an iris", rune="a fan of lash-runes over the upper lid",
       idea="Silver lids open round a black iris. Two starry arms turn slowly in it, with a bright pupil in the centre.",
       why="Its gem is the eye of the universe. It scries far places and blinds with stars.",
       keeps="silver staff, silver and violet crystals (corners of the eye), gold thread, the gem, armillary rings (two thin ones), feather wings (small, under the eye), rune zodiac (the lash runes), star shards (5 instead of 19)",
       left="the light cards of today's upgraded model: rays, light pillar and comets, and the third armillary ring. The game model can keep them behind the eye if wanted")
def _(S):
    a, b = "b4bac8", "d8dce8"
    pole(S, "8c92a4", "a0a6b8", 1.3, -8, band="d0a850", wrap="4a3a78"); S.box(0, -7, 0, 2.2, 1.8, 2.2, b)
    S.path([(0, -6.4, 0), (0, -4.8, -.4)], 1.4, 1.2, a)
    for i in range(15):
        x = -6.6 + i * 6.6 / 7; h = 4.2 * (1 - (x / 7.2) ** 2)
        S.box(x, h, .3, 1.1, 1.3, 2, (a, b)[i % 2]); S.box(x, -h, .2, 1.1, 1.1, 1.8, (b, a)[i % 2]); S.box(x, h - .75, .9, 1.1, .3, 1.2, "d0a850")
        if h > .6: S.box(x, 0, -.3, .96, 2 * h - .6, .6, "0e0a20")
    for k in range(20):                                                               # the galaxy: two arms
        t, r = (k // 2) * 26 + (k % 2) * 180, .7 + (k // 2) * .29
        S.box(cos(t) * r * 1.0, sin(t) * r, .2 + (k % 3) * .05, .75 - k * .012, .75 - k * .012, .4, ("ffffff", "d8b8ff", "9a6cff", "6a7cff")[min(3, k // 5)], 1, faces="s")
    S.box(0, 0, .5, 1.1, 1.1, .5, "ffffff", 1, rz=45)
    for s in (-1, 1):
        for y, r, l, c in ((0, 0, 4, b), (.7, 22, 3, "8a5cf0"), (-.7, -22, 3, "8a5cf0")): S.gem(s * 6.9, y, 0, l, 1.1, [c, "e8e4ff"], .3, (1, .9, .6, .3), rz=-s * (90 - r * s * s))
    S.runes(R.arc("star", 7.6, -58, 58, 7, 1.9, c=(0, -.2, .3), ease=.3))
    for r, m in ((5.6, dict(rx=78, rz=14)), (6.4, dict(rx=70, rz=-20))):
        with S.at(0, -3.4, 0, **m): S.ring(r, 24, r * .27, .25, .25, "e8d090", light=.5)
    for s in (-1, 1):
        for j in range(4): S.box(s * (2.2 + j * .8), -6 - j * .15, -.6, 1, 3.6 - j * .4, .4, ("d8dce8", "f0f2fa")[j % 2], .15, rz=-s * (46 + j * 13))
    for i in range(5): S.box(sin(i * 80) * 2.2, -10 - i * 3, cos(i * 80) * 2.2, .5, 1.1, .5, "d8c8ff", .8, rz=20)
    S.halo(0, 0, .6, 4.6, "9070ff", .4, 1)


# ================================================================ the dead
@staff("lich_wand", el="Necromancy", centre="a skeletal hand cupping green fire", rune="one rune over each of three fingertips, the spells stored that day",
       idea="The hand opens upward and holds the flame in its palm. Three fingers each keep one stolen spell.",
       why="Each dawn it stores three random necromancy spells. You see which ones are left by the fingers.",
       keeps="bone shaft with joints, claw, skull beads and collars, green flame and wisps")
def _(S):
    a, b = "b8b0c4", "cfc8d6"
    wand(S, "a098ae", a, 1.5, -6, band="6c6478")
    for y in (-9, -12): S.box(0, y, 0, 2.3, 1, 2.3, b)
    S.box(0, -7.4, 0, 2.6, 2, 2.4, "e4dfe0")
    for s in (-1, 1): S.box(s * .6, -7.3, 1.2, .7, .7, .2, "3cff9a", 1)
    S.box(0, -4.8, 0, 3.4, 2.6, 1.6, b); S.box(0, -3.4, 0, 4.2, .8, 1.8, a)
    F = [(-2.8, 24, 5.4), (-.95, 7, 7.0), (.95, -7, 6.6), (2.8, -24, 5.2)]
    for i, (x, t, L) in enumerate(F):
        S.path([(x * .75, -3.2, 0), (x + sin(-t) * L * .4, -3.2 + L * .42, -.5), (x + sin(-t) * L * .62, -3 + L * .78, .4), (x + sin(-t) * L * .5, -3 + L, 1.6)], .95, .55, [b, a, "e4dfe8"])
        if i < 3: card(S, "soul", (1, 7, 5)[i], x + sin(-t) * L * .5, -.7 + L, 1.8, 1.9)
    S.path([(1.8, -5, .6), (4, -3.6, 1.6), (4.6, -1.6, 2.2)], .95, .6, [b, a])
    S.pix(FL, .66, {"a": "1fae66", "b": "4cff9c", "c": "e0ffe8"}, .9, 1, y0=-2.9, z=1.1)
    S.halo(0, -.4, .6, 5, "38ff90", .45)


@staff("nameless_sceptre", el="Death", centre="a horned king's skull, its broken crown burning with a violet soul", rune="runes strung on a slack chain from horn to horn",
       idea="The crown grows out of the skull and the soul-crystal burns in its middle. A chain hangs from the horns with a rune in every gap.",
       why="It remembers every grudge. Each rune on the chain is one it still keeps.",
       keeps="bone skull, teeth, lit eyes, horns, gold crown, prongs, floating violet gem and core, shards, chain, rings")
def _(S):
    a, b, g = "c8c0a8", "ded6be", "c08c30"
    pole(S, "2e2a30", "3a343e", 1.4, -8, wrap="4a2c58", band=g); S.box(0, -7, 0, 2.8, 1.6, 2.8, g)
    S.box(0, -.6, 0, 6, 5, 5.4, b); S.box(0, -4, .4, 4, 2, 4, a)
    for s in (-1, 1): S.box(s * 1.45, -.8, 2.7, 1.7, 1.6, .3, "1c1422"); S.box(s * 1.45, -.8, 2.86, .8, .8, .15, "c050ff", 1); S.box(s * 2.7, -2.4, 2.2, .8, 1, 1.2, a)
    S.box(0, -2.2, 2.75, .8, 1, .2, "1c1422")
    for i in range(5): S.box(-1.5 + i * .75, -3.9, 2.45, .55, 1.2, .3, "f0ead6")
    for s in (-1, 1): S.path([(s * 3, .8, 0), (s * 4.8, 1.2, 0), (s * 6, 2.8, 0), (s * 6.1, 4.8, 0), (s * 5.3, 6.4, 0)], 1.6, .6, [a, b])
    S.box(0, 2.3, 0, 6.6, 1.1, 6, g)
    for x, h in ((-3, 2.6), (-1.6, 1.4), (0, 3.2), (1.6, 2.4), (3, 1)):
        for z in (-2.7, 2.7): S.box(x, 2.8 + h / 2, z, .85, h, .6, "e0b048")
    S.gem(0, 3, 0, 6.4, 2.4, ["6a20b0", "a848f0", "e0a0ff"], 1, (.5, .9, 1, .85, .6, .3)); S.gem(-1.8, 3, -.6, 3, 1, ["8a30d8", "d890ff"], 1, (.6, 1, .6, .3), rz=14)
    P = [(x, 3.3 + (x / 5.8) ** 2 * 1.4 - 9.4 * (1 - (x / 5.8) ** 2) * .82, 3.6 * (1 - (x / 6.2) ** 4)) for x in [-5.8 + 11.6 * i / 12 for i in range(13)]]
    for i in range(12):
        if i % 2 == 0: S.seg(P[i], P[i + 1], .5, "6c6474")
    for i in range(1, 12, 2): x, y, z = [(P[i][k] + P[i + 1][k]) / 2 for k in range(3)]; card(S, "soul", (1, 3, 5, 7, 8, 9)[i // 2], x, y - .3, z + .5, 1.7)
    S.halo(0, 6, 0, 4.8, "b040ff", .5)


@staff("dark_master_staff", el="Darkness", centre="six black claws closing on a tall soul-crystal", rune="an arc of runes closing like an eclipse behind it",
       idea="A raven's foot of six claws holds the soul-crystal. Jean du Vix's skull sits lower, as the wrist the claws grow from.",
       why="Its own text: a gnarled pole, six black claws and a soul-crystal that glows violet. Today's model has no claws; this one does.",
       keeps="skull with lit eyes and spark, gold band, violet crystals (four small ones round the tall one), rings, grip")
def _(S):
    k, k2 = "221c2a", "322a3c"
    pole(S, "3a2c30", "483840", 1.5, -10, wrap="2a2030", band="a87c38"); S.box(.6, -16, 0, 1.6, 1.6, 1.6, "483840")
    S.box(0, -7.4, 0, 4, 3.6, 3.8, "cfc7b0"); S.box(0, -9.4, .3, 2.8, .9, 2.8, "b8b09a"); S.box(0, -5.4, 0, 4.6, .8, 4.4, "a87c38")
    for s in (-1, 1): S.box(s * .95, -7.3, 1.95, 1.1, 1.1, .2, "18121e"); S.box(s * .95, -7.3, 2.05, .5, .5, .15, "d070ff", 1)
    for i in range(4): S.box(-.9 + i * .6, -8.9, 1.95, .4, .7, .2, "ece4cc")
    for t in range(0, 360, 60):
        with S.at(0, -5, 0, ry=t + 2): S.path([(0, 0, 1), (0, 1.4, 3.4), (0, 4.4, 4.6), (0, 7.4, 4), (0, 9.6, 1.9)], 1.4, .45, [k2, k])
    S.gem(0, -4.6, 0, 11, 2.7, ["5a1c98", "9038e0", "c070ff", "f0d0ff"], 1)
    for x, y, z, h in ((-2, -4.4, 1.2, 3.6), (2.1, -4.4, .8, 3), (.6, -4.4, 2, 2.4), (-.4, -4.4, -2, 3)): S.gem(x, y, z, h, 1, ["6a24b0", "c880ff"], .9, (.7, 1, .7, .35), rz=-x * 6)
    S.runes(R.arc("dark", 7.6, -150, 52, 8, 1.6, c=(0, .6, -2.4), ease=.6))
    S.halo(0, .6, 0, 5.6, "a040ff", .45)


@staff("wisp_staff", el="Spirit", centre="a cage of living roots with a small ghost inside", rune="two strands of runes twining up the pole to it",
       idea="The four prongs have grown together into a root cage. The wisp looks out through the gaps with two dark eyes.",
       why="A twisted staff that holds a spirit wisp like a lantern. The wisp gets a face and a tail, so it is somebody.",
       keeps="twisted wood, four prongs, vine, collars, pale green wisp with its bright core")
def _(S):
    a, b = "5c4630", "715840"
    pole(S, a, b, 1.6, -6, band="8a6c40"); S.box(-.5, -14, 0, 1.8, 1.6, 1.8, a)
    S.path([(sin(t * 45 + 60) * 1.3, -33 + t * .9, cos(t * 45 + 60) * 1.3) for t in range(13)], .4, .4, "4f8a3c")
    for t in range(0, 360, 90): 
        with S.at(0, 0, 0, ry=t + 18): S.path([(0, -6.2, .8), (1, -4.4, 3.4), (1.6, -1, 4.6), (.6, 2.8, 4.2), (-.6, 5.6, 2.4), (-.2, 7.6, .5), (.2, 9.4, -.4)], 1.35, .6, [a, b])
    for t in (40, 220): S.path([(sin(t + j * 30) * 4.4, -2.6 + j * .9, cos(t + j * 30) * 4.4) for j in range(4)], .6, .5, b)
    for x, y in ((4.8, 1.4), (-4.4, -3)): S.box(x, y, 1.4, 1.3, .5, .9, "5f9a48", rz=30)
    g = {"w": "d8fff0", "g": "7affc8", "k": "123c34", "d": "38c896"}
    S.pix(["..gg....", ".gwwg...", "gwwwwg..", "gkwwkg..", "gwwwwg..", "gwkkwg..", ".gwwwgd.", "..ggwgdd", "....gd.."], .68, g, 1.9, 1, cx=3.2, y0=-3)
    S.runes(R.spiral("soul", 2.5, 2.9, -19, -7.6, .8, 4, 1.7, speed=.5, phase=-60, stem=6) + R.spiral("soul", 2.5, 2.9, -19, -7.6, .8, 4, 1.7, speed=.5, phase=120, first=5, stem=6))
    S.halo(0, 0, 0, 5.2, "60ffc0", .45)


@staff("wand_o_wisp", el="Faerie light", centre="a silver sewing needle, its glowing thread carried by two winged wisps", rune="seven runes strung on the thread like beads",
       idea="The point is a real needle with an eye. A thread of light runs through it, and the two wisps fly with its ends.",
       why="Seven charges, seven beads: each spent charge puts one out. Faerie Fire is the thread pulled round a foe.",
       keeps="silver needle and ridges, teal crystal grip, collar and pommel, both winged wisps")
def _(S):
    a, b = "aeb8c8", "d4dcea"
    S.box(0, -26, 0, 3, 1.4, 3, a); S.box(0, -19, 0, 2.2, 12.6, 2.2, "4ed8cc", .45); S.box(0, -19, 0, 1.2, 12.7, 2.6, "a8fff4", .6); S.box(0, -12.2, 0, 3.2, 1.3, 3.2, b); S.box(0, -11, 0, 2.2, 1.2, 2.2, a)
    S.box(0, -7.6, 0, 1.6, 6, 1.4, b)
    for s in (-1, 1): S.box(s * .95, -2.4, 0, .75, 5, 1.2, (a, b)[s > 0])
    S.box(0, .5, 0, 2.6, 1.2, 1.3, b)
    for i in range(5): S.box(0, 2 + i * 1.9, 0, 1.7 - i * .3, 2, 1.1 - i * .15, (a, b)[i % 2])
    P = [(-6.6, 5.4, .6), (-6.2, 2.2, 1.6), (-3.6, -.6, 2.4), (-.2, -2.4, 0), (3, -4.6, 2), (5.8, -4.4, 1.4), (6.8, -1.6, .8), (6, 1.4, .6)]
    S.path(P, .3, .3, "9cfff0", 1)
    for i in range(7): x, y, z = [(P[i][k] + P[i + 1][k]) / 2 for k in range(3)]; card(S, "soul", (0, 2, 4, 6, 8, 9, 5)[i], x, y, z + .6 + (i in (2, 3)) * 1.4, 1.55)
    for x, y, s in ((-6.7, 7, 1), (6.2, 3.2, -1)):
        with S.at(x, y, .6):
            S.box(0, 0, 0, 1.7, 1.7, 1.7, "f0fffc", 1, rz=45); S.box(-.3, .1, 1.2, .3, .5, .1, "1c5c58"); S.box(.4, .1, 1.2, .3, .5, .1, "1c5c58")
            for q in (-1, 1): S.box(q * 1.7, .9, -.3, 1.8, 1.1, .3, "b0f4ff", .8, .7, rz=q * 32); S.box(q * 1.4, -.5, -.3, 1.2, .8, .3, "80e0f0", .8, .7, rz=-q * 25)
    S.halo(-6.7, 7, .4, 2.6, "80fff0", .5, 1); S.halo(6.2, 3.2, .4, 2.6, "80fff0", .5, 1)


@staff("wand_of_spider_summoning", el="Spiders", centre="a black widow hugging a magenta thorn blade", rune="runes caught in a web stretched behind the legs",
       idea="A whole spider now: she clings to the blade with eight legs, a red-violet hourglass on her back.",
       why="A wand like a spider's leg that calls spiders. Eight charges, eight legs. The web is where they come from.",
       keeps="spined leg shaft, joints, hub, guard legs, eyes, magenta blade with thorns and core, hooked claw at the end")
def _(S):
    k, k2, m = "231c2a", "342a40", "e03cc0"
    wand(S, k, k2, 1.5, -6, band="4a3a58"); S.path([(0, -26, 0), (1, -28, 0), (2.4, -28.4, 0), (3.2, -27, 0)], 1, .4, m, .5)
    for y in (-9, -12, -24): S.box(0, y, .9, .4, .5, 1.2, k2, rx=-30); S.box(.9, y - 1.2, 0, 1.2, .5, .4, k2, rz=30)
    for i in range(8): S.box((i % 2) * .2 - .1, -4 + i * 1.9, 0, 1.9 - i * .2, 1.95, .8, ("b02898", m, "ff80e0")[i // 3], .5)
    for i, y in enumerate((-1, 3, 6.4, 9)): S.box((-1, 1)[i % 2] * 1.2, y, 0, 1.2, .5, .4, "ff9cec", .6, rz=(-1, 1)[i % 2] * 35)
    S.box(0, -4.6, 1.8, 3.8, 4, 3.2, k); S.box(0, -4.6, 1.8, 4.4, 2.8, 2.6, k2); S.box(0, -1.4, 1.6, 2.4, 2.2, 2.2, k2); S.box(0, .2, 1.8, 1.4, .7, 1.2, k)
    S.box(0, -3.9, 3.5, 1.5, .6, .2, "ff3c88", 1); S.box(0, -4.6, 3.5, .6, .9, .2, "ff3c88", 1); S.box(0, -5.3, 3.5, 1.5, .6, .2, "ff3c88", 1)
    for x in (-.75, -.25, .25, .75): S.box(x, -.6 + abs(x) * .3, 2.75, .32, .32, .15, "ffb0f0", 1)
    for s in (-1, 1):
        for y0, kx, ky, tx, ty in ((-.6, 3.2, 4.8, 1.2, 7.6), (-1.2, 4.6, 1.8, 5.2, 4.4), (-2, 5, -2.4, 6.4, -4.4), (-2.6, 3.6, -6, 4.2, -9)): S.path([(s * .9, y0, 1.4), (s * kx, ky, 1.8), (s * tx, ty, .6)], .75, .45, [k2, k])
    p = R.Part()
    A = [(cos(t) * 7.6, sin(t) * 7.2 + .4, -1.4) for t in (20, 65, 115, 160, 205, 335)]; B = [(cos(t) * 4.2, sin(t) * 4 + .4, -1.4) for t in (20, 65, 115, 160, 205, 335)]
    for q in A: R.thread(p, "venom", (0, .4, -1.4), q, .16)
    for L in (A, B):
        for u, v in ((0, 1), (1, 2), (2, 3), (3, 4), (5, 0)): R.thread(p, "venom", L[u], L[v], .13)
    S.runes([p])
    for i, q in enumerate(A[:4]): card(S, "venom", (4, 3, 8, 1)[i], q[0], q[1], -1.1, 1.9)


# ================================================================ blood, light, crystal
@staff("staff_of_blood_magic", el="Blood", centre="a bone chalice running over, one red drop hanging above it", rune="runes dripping down on both sides",
       idea="The cup holds the blood you paid. It spills over the rim, and the red orb floats above it as the next drop.",
       why="It casts without magicules and takes health instead. The cup is where the price goes.",
       keeps="bone-grey staff with joints and knobs, cup, red orb and its ring, broken crescents circling (floating)")
def _(S):
    a, b, r = "8f8a84", "aaa49c", "c01020"
    pole(S, a, b, 1.5, -9, band="77706a"); S.box(.5, -15, .2, 2, 1.8, 2, b); S.box(-.4, -36, 0, 2, 1.6, 2, a)
    S.box(0, -8, 0, 3.4, 1, 3.4, b); S.box(0, -6.6, 0, 1.6, 2, 1.6, a); S.box(0, -5.2, 0, 3.6, 1, 3.6, b)
    S.box(0, -3.4, 0, 6, 2.8, 6, a); S.box(0, -1.4, 0, 7.2, 1.4, 7.2, b); S.box(0, -.75, 0, 6, .3, 6, "e01c2c", .6)
    for x, z, h in ((-2.6, 3.7, 3.4), (-1.2, 3.7, 1.8), (2.2, 3.7, 4.2), (3.7, 1.4, 2.6), (-3.7, .6, 3)): S.box(x, -.6 - h / 2, z, 1 if abs(z) > 3 else .3, h, .3 if abs(z) > 3 else 1, r, .4)
    for s in (-1, 1): S.path([(s * 3.4, -2, 0), (s * 5.2, -1, 0), (s * 5.4, -3.4, 0), (s * 3.2, -4.4, 0)], .8, .6, b)
    S.gem(0, 1.4, 0, 5, 2.9, ["a00c1c", "e02434", "ff5a60", "ff9c98"], .85, (.7, 1, 1, .8, .5, .25)); S.box(-.7, 3, 1.5, .5, .8, .2, "ffd8d0", 1)
    with S.at(0, 3.2, 0, rx=12): S.ring(2.6, 14, 1.1, .3, .3, "ff5a60", "y", light=.8)
    for a0, a1, t, z in ((-4, 48, 0, .6), (64, 118, 0, -.8), (134, 186, 0, .6)):
        for i in range(7):
            t2 = a0 + (a1 - a0) * i / 6; w = .4 + 1.5 * sin(i / 6 * 180); S.box(cos(t2) * 5.6, 3 + sin(t2) * 5.4, z, w, 1.0, .8, ("c8c2b8", "aaa49c")[i % 2], rz=t2)
    S.runes(R.column("blood", 0, -5.4, -13.4, 4, 2.2, s1=1.2, line=.18, c=(5, 0, 1)) + R.column("blood", 0, -6.4, -11, 3, 1.8, s1=1.1, line=.16, c=(-4.8, 0, 1), first=5))
    S.halo(0, 3.4, 0, 4.4, "ff2030", .45)


@staff("lightworkers_scepter", el="Holy light", centre="two raised feather wings closing round a crystal lily", rune="a halo of light runes lying above it",
       idea="The wings rise and close toward each other. The crystal cluster opens between their tips.",
       why="A sentient scepter with a kind voice: compassion, mercy, virtue. The halo answers when it speaks.",
       keeps="ice-blue feather wings (front and back pairs), crystal cluster and core, vine and leaves, bronze shaft, white wrap, pommel crystal")
def _(S):
    pole(S, "b08a48", "c49c58", 1.3, -8, foot=-40, wrap="f0f0f4", band="8a6428"); S.gem(0, -44, 0, 3.6, 1.8, ["8ae4ff", "ffffff"], .8)
    S.box(0, -7.4, 0, 2.8, 1.2, 2.8, "c49c58"); S.path([(sin(t * 50) * 1.1, -20 + t * 1.2, cos(t * 50) * 1.1) for t in range(10)], .35, .35, "7ad0e8", .3)
    for s in (-1, 1):
        for z, k in ((.8, 1), (-1, .82)):
            for i, (L, t, x) in enumerate(((10.6, 4, 2.6), (9.4, 14, 3.4), (7.6, 26, 3.9), (5.6, 40, 4), (3.6, 56, 3.6))):
                L *= k; n = 4
                with S.at(s * x * .62, -6 - i * .12, z * (1 + i * .2), rz=-s * (t - 4)):
                    for j in range(n): S.box(-s * (j == 3) * .5, L * (j + .5) / n, 0, (1.5, 1.9, 1.7, 1.0)[j], L / n, .45, ("58b4dc", "84d4f0", "b4ecfc", "ffffff")[j if z > 0 else max(0, j - 1)], .3)
    for x, z, h, r in ((0, .4, 7.6, 0), (-1.3, .6, 5.6, 14), (1.3, .6, 5.4, -14), (0, 1.6, 4.4, 0)): S.gem(x, -5.6, z, h, 1.5, ["bfeeff", "e8fbff", "ffffff"], .8, (.6, 1, 1, .7, .35), rz=r)
    for i in range(4): S.box((1, -1)[i % 2] * 1.4, -11 - i * 2.4, .6, 1.3, .6, .4, "a8ecff", .3, rz=(1, -1)[i % 2] * 28)
    S.runes(R.dial("light", 5.6, 1.4, 8, c=(0, 7.4, 0), tilt=24, yaw=0, speed=.35, at=.83))
    S.halo(0, -1, 0, 5.6, "a0e8ff", .4)


@staff("the_bifrost", el="Rainbow", centre="a small white gate with the rainbow bridge springing over it", rune="seven key-stones in the arch, one rune each",
       idea="Heimdall's gate stands on the staff. The rainbow comes out of it, arcs over and falls down along the pole.",
       why="Once a week it opens a Gate and the bridge carries you home. The gate stones light up when it is ready again.",
       keeps="white and gold twisted staff, all six rainbow bands down the pole, grip bands, the egg finial with its spikes (now the gate's top)")
def _(S):
    w, w2, g = "e8e8f0", "d0d2de", "d8ac48"
    pole(S, w2, w, 1.5, -8, wrap="d8ac48", band=g)
    S.path([(sin(t * 40) * 1.05, -21 + t * .9, cos(t * 40) * 1.05) for t in range(15)], .5, .5, g)
    S.box(0, -7.2, 0, 7.4, 1.2, 3, w); S.box(0, -8.2, 0, 4, 1, 2.6, g)
    for s in (-1, 1): S.box(s * 3, -4.6, 0, 1.7, 4.4, 2.4, w); S.box(s * 3, -2.2, 0, 2.1, .5, 2.8, g)
    with S.at(0, -2, 0):
        for i in range(7):
            t = i * 30; S.box(cos(t) * 3, sin(t) * 3, 0, 1.8, 1.45, 2.4, (w, w2)[i % 2], rz=t); 
            card(S, "light", (0, 1, 2, 8, 3, 4, 9)[i], cos(t) * 3, sin(t) * 3, 1.32, 1.05, rz=t - 90, back=False)
    S.box(0, -3.4, 0, 3.9, 6.2, .3, "c8f4ff", 1, .55); S.box(0, 2.1, 0, 1.5, 1, 1.5, g); S.box(0, 3.2, 0, 1.9, 1.6, 1.9, w); S.box(0, 4.4, 0, 1.1, 1, 1.1, w2)
    for s in (-1, 1): S.seg((s * .9, 2.7, 0), (s * 2.1, 3.7, 0), .45, g)
    for k, c in enumerate(("ff5a5a", "ff9c3c", "ffe64a", "5ee07a", "4aa8ff", "b070ff")):
        r = 7.6 - k * .48
        P = [(1.6 + cos(t) * r * .92, -1 + sin(t) * r, -1.4 + (180 - t) / 18 * .28) for t in range(180, -1, -18)]
        S.path(P, .5, .5, c, .85)
        S.path([P[-1], (P[-1][0] * .8, -5, 1.6), (2.2 - k * .25, -10, 1.6), (1.2 - k * .1 + .5, -20, 1.2 - k * .4), (-1.2 + k * .1, -30, 1.1), (1.0, -40, .9 - k * .3)], .42, .3, c, .85)


@staff("staff_of_the_magi", el="Pure magic", centre="a tall violet-white prism cut in three slices that hover apart", rune="six loose runes and light motes on a tilted orbit",
       idea="The crystal is cut clean in three. The slices hang one above the other and light shows in the gaps.",
       why="Magic aimed at it turns back: the gaps open when Retributive Strike throws a spell away.",
       keeps="twisted violet shaft, gold strands and bands, gold cradle, floating crystal, halo and orbit ring (fine gold rings), satellites (the motes), runes")
def _(S):
    v, v2, g = "5a3490", "7044ac", "d8ac48"
    pole(S, v, v2, 1.4, -8, band=g)
    for p in (0, 180): S.path([(sin(t * 40 + p) * 1.0, -21 + t * .95, cos(t * 40 + p) * 1.0) for t in range(14)], .5, .5, (g, "8c5cd0")[p > 0])
    S.box(0, -7.4, 0, 2.6, 1.4, 2.6, g)
    for t in range(45, 405, 90):
        with S.at(0, -6.8, 0, ry=t): S.path([(0, 0, 1), (0, 1.6, 2.8), (0, 3.4, 3), (0, 4.6, 2.2)], .9, .45, [g, "b8882c"])
    for y, h, w0, w1, c in ((-3.6, 3, 1.6, 3.4, "b48cf8"), (.6, 4, 3.6, 3.6, "d8c0ff"), (5.8, 4.4, 3.2, .8, "f8f0ff")):
        for j in range(4): k = w0 + (w1 - w0) * j / 3; S.box((0, .3, -.2)[(y > 0) + (y > 5)], y + h * (j + .5) / 4 - .9, 0, k, h / 4, k, c, .75, ry=(0, 14, 30)[(y > 0) + (y > 5)])
    for y in (-.6, 4.3): S.box(0, y, 0, 1.4, .5, 1.4, "ffffff", 1)
    with S.at(0, 2, 0, rx=-8, rz=12): S.ring(5, 24, 1.35, .3, .3, "f0cc70", "y", light=.4)
    S.runes(R.ring("star", 7.2, 2.2, 6, c=(0, 2, 0), tilt=14, yaw=60, motes=True))
    with S.at(0, 2, -.6, ry=20): S.ring(6, 26, 1.5, .25, .25, "fff0c0", light=.7)
    S.halo(0, 2, 0, 5.6, "b080ff", .45)


# ================================================================ mind
@staff("wand_of_the_wisdom_king", el="Reason", centre="a glass thinking machine: two cogs meshed inside a hexagon lens", rune="an answer rune at each of the six corners",
       idea="The Great Sage as a small machine. A big and a small cog turn against each other behind the glass, with a cube of light as the axle.",
       why="It thinks faster than its wielder and says so. The corners light one by one while it finishes the sum.",
       keeps="hexagon frame, cog ring, orbit ring, bright core crystal, cradle, satellites, pale crystal shaft")
def _(S):
    a, b, c = "a8bce8", "c8d8f8", "e8f2ff"
    wand(S, "8ca4d8", a, 1.6, -7.4, wrap="3a4680", band="e4ecff")
    S.box(0, -7, 0, 3, 1, 3, c)
    for s in (-1, 1): S.path([(s * .8, -6.8, 0), (s * 2.2, -5.8, 0), (s * 3, -4.8, 0)], .9, .6, a)
    H = [(cos(t) * 7, sin(t) * 7 + .8, 0) for t in range(30, 391, 60)]
    for i in range(6): S.seg(H[i], H[i + 1], .9, (a, c)[i % 2], .25)
    def cog(x, y, r, n, col, z, off):
        with S.at(x, y, z, rz=off):
            S.ring(r, n * 2, 6.283 * r / n / 2 + .1, .9, .8, col, light=.25)
            for i in range(n): t = i * 360 / n; S.box(cos(t) * (r + .8), sin(t) * (r + .8), 0, .9, .85, .8, col, .25, rz=t)
            for t in (0, 60, 120): S.box(0, 0, 0, 2 * r, .45, .5, col, .25, rz=t)
    cog(-1, 1.4, 2.9, 10, "dce8ff", 0, 6); cog(2.9, -1.9, 1.5, 6, "f0cc6c", .3, 14)
    S.box(-1, 1.4, .3, 1.7, 1.7, 1.7, "ffffff", 1, rz=45); S.box(2.9, -1.9, .7, .8, .8, .8, "fff0b0", 1)
    S.box(0, .8, 1.1, 8, 10.4, .15, "a8d0ff", .8, .16, faces="s"); S.box(-2.4, 3.8, 1.25, .5, 3.4, .05, "ffffff", 1, .6, rz=-30, faces="s")
    for i in range(6): card(S, "mind", (0, 3, 4, 7, 8, 9)[i], H[i][0], H[i][1], .8, 2.1)
    with S.at(-1, 1.4, 0, rx=12, rz=-14): S.ring(4.6, 20, 1.5, .25, .25, "e4f0ff", "y", light=.6); S.box(4.6, 0, 0, .8, .8, .8, "ffffff", 1); S.box(-4.6, 0, 0, .8, .8, .8, "ffffff", 1)
    S.halo(-1, 1.4, 0, 4.4, "80a8ff", .4)


@staff("dreamcore_woven_wand", el="Dreams", centre="a woven dream-catcher with the dream-crystal in its web", rune="three rune charms hanging on threads, one per dream",
       idea="The tendrils bend round and close into a hoop, crimson cloth is wound over it, and pink and blue threads hold the crystal.",
       why="Three dreams a day: sweet dream, nightmare, waking. Each has its own charm, and it goes dark when used.",
       keeps="twisted wood, tendrils and tip curls, crimson wrap, vine and knots, pink and blue dream-crystal, foot spike")
def _(S):
    a, b, r = "5a3a28", "704a34", "a41c38"
    wand(S, a, b, 1.6, -7, wrap=r); S.box(0, -27, 0, .9, 2, .9, b)
    S.path([(sin(t * 50) * 1.2, -13 + t * .8, cos(t * 50) * 1.2) for t in range(8)], .4, .4, b)
    with S.at(0, 0, 0):
        S.ring(6.2, 22, 1.95, 1.2, 1.3, [b, a, r, r, a])
        for i, t in enumerate((70, 110, 95)): S.path([(cos(t) * 6.4, sin(t) * 6.4, 0), (cos(t - 14) * 8.2, sin(t - 14) * 8.2, .4), (cos(t - 30 + i * 22) * 9.2, sin(t - 30) * 9, 0)], .6, .35, a)
        for i in range(8):
            t, t2 = i * 45, i * 45 + 67
            S.seg((cos(t) * 5.8, sin(t) * 5.8, 0), (cos(t2) * 3, sin(t2) * 3, 0), .2, ("ff9cd8", "8cc8ff")[i % 2], .9); S.seg((cos(t2) * 3, sin(t2) * 3, 0), (cos(t2 + 45) * 3, sin(t2 + 45) * 3, 0), .2, ("8cc8ff", "ff9cd8")[i % 2], .9)
    S.gem(0, -2.9, 0, 5.8, 2.3, ["6cb4ff", "a8c8ff", "ffb0e4", "ff8cd4"], .9)
    for i, (x, h) in enumerate(((-4.4, 5.4), (4.4, 5.4), (6.2, 3))):
        y = -4.4 if i < 2 else -1
        S.seg((x, y, .4), (x, y - h + 1.8, .4), .22, "e8c8e8", .5); S.box(x, y - h + 1.7, .4, .7, .7, .7, r); card(S, "mind", (2, 5, 0)[i], x, y - h + .4, .5, 2.1); S.box(x, y - h - 1.4, .3, .8, 1.7, .25, ("ff9cd8", "8cc8ff", "f4e4f8")[i], .3)
    S.halo(0, 0, 0, 4.4, "e090ff", .4)


@staff("millennium_rod", el="Shadow Games", centre="the golden eye between two raised blades, a third short point above", rune="two floating stone tablets, a sealed monster-rune on each",
       idea="The famous shape stays: ball, eye, two crescent blades. It gets thicker gold, a sharper brow and tear, and a light in the pupil.",
       why="It bends minds and seals spirit monsters in stone tablets, so the tablets float beside it.",
       keeps="everything: eye on both faces, brow, tear, crescents, necks, finial, rings, long rod")
def _(S):
    g, g2, g3 = "d8a430", "f0c450", "a87820"
    pole(S, g3, g, 1.2, -6, band=g2); S.box(0, -5.6, 0, 2.6, 1.2, 2.6, g2); S.box(0, -4.2, 0, 3.6, 1.4, 3.2, g)
    for y, w in ((-3, 4.6), (-1.6, 6), (0, 6.6), (1.6, 6), (3, 4.6)): S.box(0, y, 0, w, 1.6, w * .8, (g, g2)[int(y * 10) % 2 == 0])
    for f in (1, -1):
        with S.at(0, 0, 0, ry=0 if f > 0 else 180):
            S.box(0, 0, 2.75, 4.6, 2.2, .3, g3); S.box(0, 0, 2.9, 3.6, 1.4, .3, "fff6dc", .3); S.box(0, 0, 3.05, 1.4, 1.5, .3, "3a2008"); S.box(0, 0, 3.2, .5, .6, .2, "ffd850", 1)
            S.path([(-2.8, 1.5, 2.9), (-.8, 2.3, 2.9), (1.6, 2.1, 2.9), (3, 1.3, 2.6)], .6, .5, g3); S.path([(-.6, -1.2, 2.9), (-.8, -2.6, 2.7), (-1.6, -3.4, 2.4)], .55, .45, g3); S.path([(1, -1.2, 2.9), (2.2, -2, 2.6), (2.8, -1.4, 2.4)], .5, .4, g3)
    S.gem(0, 3.6, 0, 4, 1.6, [g, g2], 0, (1, .9, .6, .3))
    for s in (-1, 1):
        S.box(s * 4, 0, 0, 2.4, 1.3, 1.6, g3)
        for j in range(17):
            y = -6.6 + j * .98; u = (y - .6) / 7.6; S.box(s * (5.2 + 2.6 * u * u + (.5 if y > 5 else 0)), y, 0, .7 + 2.5 * (1 - abs(u) ** 1.6), 1.1, 1.3, (g, g2)[j % 2], rz=-s * 38 * u)
    for s, y, e in ((-1, -7.2, 7), (1, -8.4, 5)):
        with S.at(s * 5.2, y, 1, rz=s * 8, ry=-s * 12, magic=True):
            S.box(0, 0, 0, 3, 3.8, .7, "8a8478"); card(S, "mind", e, 0, 0, .42, 2.3, back=False)


@staff("lokis_scepter", el="Mind Stone", centre="a spear blade rising between two swept-back horns, the blue stone at their root", rune="five runes set in the groove of the blade",
       idea="The horned helmet as a weapon. The horns curve back and out, and the blade leans forward over the stone.",
       why="Loki's own sign. With the Mind Stone in, the light climbs the blade rune by rune before a blast.",
       keeps="gold staff, leaf blade with bright edge, oval socket prongs, blue Mind Stone, grip rings, butt cap")
def _(S):
    g, g2, g3 = "c89a34", "e4b84c", "8c6820"
    pole(S, g3, g, 1.3, -8, wrap="2c3a30", band=g2); S.box(0, -7.4, 0, 2.8, 1.4, 2.4, g2)
    for s in (-1, 1): S.path([(s * .8, -7, 0), (s * 2.4, -5.4, 0), (s * 2.5, -3.2, 0), (s * 1.2, -1.6, 0)], 1, .8, [g, g2]); S.path([(s * 1.8, -5.8, -.4), (s * 4.4, -4.8, -1), (s * 6, -2, -1.6), (s * 6, 1.6, -1.6), (s * 4.9, 4.6, -1), (s * 5.3, 6.6, -.4)], 1.5, .5, [g2, g])
    for w, h in ((2.6, 1.8), (1.8, 2.6)): S.box(0, -4.2, 0, w, h, 1.9, "3c9cff", .9)
    S.box(-.4, -3.8, 1, .7, .7, .15, "e0f4ff", 1)
    for i, w in enumerate((1.6, 2.6, 3.2, 3.4, 3.2, 2.9, 2.5, 1.9, 1.3, .7)): 
        S.box(0, -1.2 + i * 1.32, 0, w, 1.34, 1.3 - i * .06, (g, g2)[i % 2])
        for s in (-1, 1): S.box(s * (w / 2 + .15), -1.2 + i * 1.32, 0, .3, 1.34, .5, "fff0c0", .5)
    S.box(0, 4, .62, 1.5, 9, .2, g3)
    for i in range(5): card(S, "mind", (0, 1, 4, 9, 6)[i], 0, .6 + i * 1.75, .85, 1.35, back=False)
    S.halo(0, -4.2, .4, 4, "3c9cff", .5)


@staff("paradox", el="Time", centre="an hourglass grown from violet thorns, its sand falling upward", rune="a rune spiral that narrows at the waist and opens again",
       idea="Two crystal bulbs held by twisted thorn posts. The bright sand piles up at the top.",
       why="The God of Time's staff turns clocks back and stops moments. An hourglass, not clock rings, so it stays apart from Time Magic.",
       keeps="violet crystal cluster (the spikes on top), thorn spray, collar thorns, cage ring and spikes, green binding, crystal orb (the light at the waist), foot claws, white helix on the lower shaft, one halo ring")
def _(S):
    v, v2, d = "8a5ce0", "b894ff", "3c2468"
    pole(S, d, "4c3080", 1.3, -9, wrap="2f6a48", band="6a48a8")
    for i, y in enumerate((-12, -14.5, -17, -19.5)): S.seg((0, y, .3), ((-1, 1)[i % 2] * 2, y + 1.3, .8), .5, v)
    for t in range(0, 360, 120):
        with S.at(0, -45.6, 0, ry=t): S.path([(0, 0, .4), (0, -1.2, 2), (0, -3.4, 1.6)], .8, .4, v)
    S.box(0, -8, 0, 3, 1.4, 3, d)
    for y in (-7, 7): S.box(0, y, 0, 7, .9, 7, d); S.box(0, y + .5, 0, 5, .6, 5, "6a48a8")
    for j in range(6):
        w = (5.2, 4.8, 3.6, 2.2, 1.2, .9)[j]
        for s in (-1, 1): S.box(0, s * (6 - j * 1.1), 0, w, 1.1, w, v2, .4, .3)
    for j, w in enumerate((3.9, 3.3, 2.1)): S.box(0, 5.9 - j * .9, 0, w, .9, w, ("ffd0ff", "f0a0ff", "d880ff")[j], 1)
    S.box(0, 0, 0, .55, 7, .55, "ffd0ff", 1); S.box(0, 0, 0, 1.3, 1.3, 1.3, "ffffff", 1, rz=45); S.box(0, -5.9, 0, 2, .7, 2, "d880ff", 1)
    for t in range(45, 405, 90):
        with S.at(0, 0, 0, ry=t): S.path([(0, -6.6, 4), (1.0, -3, 3.5), (0, 0, 3), (-1.0, 3, 3.5), (0, 6.6, 4)], .8, .8, [d, "5a3c98"]); S.seg((.9, -3, 3.6), (1.6, -2, 5), .4, v); S.seg((-.9, 3, 3.6), (-1.6, 4.2, 5), .4, v)
    for x, z, h, r in ((0, 0, 5.6, 0), (-1.8, .6, 3.8, 18), (1.9, .4, 4.2, -18), (.4, 2, 3, -4), (3, -.6, 2.4, -34), (-3, -.4, 2.6, 34)): S.gem(x, 7.2, z, h, 1.5, [v, v2, "f0e0ff"], .6, (1, .9, .6, .3), rz=r)
    S.runes(R.spiral("dark", 7.2, 3.8, -6, 0, .55, 5, 2, s1=1.3, speed=-.5, phase=-60) + R.spiral("dark", 3.8, 7.2, 1.2, 6.6, .55, 5, 1.3, s1=2, speed=-.5, phase=150, first=5))
    S.path([(sin(t * 45) * 1.6, -42 + t * 1.0, cos(t * 45) * 1.6) for t in range(16)], .25, .25, "e8d8ff", 1)
    with S.at(0, 9, 0, rx=80, rz=12): S.ring(4.6, 20, 1.5, .25, .25, "c8a0ff", light=.7)
    S.halo(0, 0, 0, 4.4, "c070ff", .45)


# ================================================================ animals and heroes
@staff("catstaff", el="Cat spirits", centre="a carved cat sitting on top, tail wrapped round the pole", rune="glowing paw prints walking up the staff (instead of letters)",
       idea="Not only a head: the whole cat sits there, chest out, eyes lit, looking down at everybody.",
       why="The spirits of heroic, feisty old cats live in it. It meows when you jump. Only a cat lover should carry it.",
       keeps="carved wood grain, cat head with red ears and whiskers, haunches and paws, red cloth, tail")
def _(S):
    a, b, r = "96703c", "b0884e", "a4262c"
    pole(S, a, b, 1.5, -7, wrap=r, band="7a5a2e"); S.box(0, -45, 0, 3, 3, 3, a)
    for s in (-1, 1): S.box(s * .9, -46.4, 1.2, 1.3, 1, 2, b)
    S.box(0, -6.4, 0, 4.4, 1.2, 4.8, "7a5a2e"); S.box(0, -4, -.6, 4.8, 4, 4, a); S.box(0, -1.4, .2, 3.6, 5, 3, b); S.box(0, -1.6, 1.75, 1.8, 3.2, .3, "d8b888")
    for s in (-1, 1): S.box(s * 1.05, -4, 1.9, 1.1, 3.8, 1.2, b); S.box(s * 1.05, -5.5, 2.3, 1.3, .8, 1.6, "d8b888"); S.box(s * 2.4, -4.6, .2, 1.4, 2.4, 3, a)
    S.box(0, 1.2, .2, 3.4, .7, 3, r); S.box(0, .7, 1.9, .9, .9, .5, "f0c850", .4)
    S.box(0, 4, .4, 5, 4, 4, b); S.box(0, 2.9, 2.6, 2.2, 1.4, .8, "d8b888"); S.box(0, 3.5, 3.05, .7, .5, .2, "e07080")
    for s in (-1, 1):
        for j, w in enumerate((1.6, 1.1, .6)): S.box(s * (1.6 + j * .12), 6.4 + j * .8, .2, w, .8, 1, a)
        S.box(s * 1.65, 6.5, .75, .8, 1.1, .1, r); S.box(s * 1.3, 4.4, 2.45, 1.1, 1.1, .15, "ffe04a", 1); S.box(s * 1.3, 4.4, 2.55, .3, 1.0, .1, "1c1408")
        for q in (0, 1): S.seg((s * 1.1, 2.9 + q * .5, 2.8), (s * 4.2, 2.6 + q * 1.1, 2.4), .16, "f4e8d0")
    S.path([(2, -5, -1.6), (3.2, -7, -.6), (2.2, -9, 1.4), (-.4, -10.6, 1.6), (-1.9, -12, .2), (-.8, -13.6, -1.5)], 1.1, .8, [a, b])
    for k in range(4):
        with S.at((-.25, .25)[k % 2], -20.6 + k * 1.9, .85, rz=(-12, 12)[k % 2], magic=True):
            S.box(0, 0, 0, .7, .55, .1, "ffe890", 1, faces="s")
            for x, y in ((-.42, .5), (0, .68), (.42, .5)): S.box(x, y, 0, .3, .34, .1, "ffe890", 1, faces="s")
    S.halo(0, 4.2, 1.2, 4, "ffd850", .25)


@staff("ruyi_power_pole", el="Legend", centre="a gold cap that slides out of itself in three sleeves", rune="growth marks engraved round every step of the cap",
       idea="It stays a plain red pole; that is its joke. Only the caps change: gold sleeves that slide out when it grows.",
       why="The rod that touches the sky when asked. The marks on the sleeves show how far it has grown, like a ruler.",
       keeps="red lacquer, all gold bands, both caps, both pearl tips, runes")
def _(S):
    r, r2, g, g2 = "b01c1c", "c42a24", "d8a030", "f4c850"
    pole(S, r, r2, 1.6, -7, band=g)
    for y in (-14, -38): S.box(0, y, 0, 2.3, 1, 2.3, g)
    for i, (y, w, h) in enumerate(((-5, 3.4, 5), (-.6, 2.7, 4.4), (3.4, 2.0, 4))):
        S.box(0, y, 0, w, h, w, (g, g2, "ffe08c")[i]); S.box(0, y + h / 2 - .3, 0, w + .7, .7, w + .7, g2); S.box(0, y - h / 2 + .3, 0, w + .4, .5, w + .4, "a87420")
        S.runes(R.engraved("earth", w / 2, y - .1, y - .1, 1, (2.3, 1.9, 1.5)[i], faces=4))
        for k in range(3): S.box(w / 2 + .05, y - 1 + k * .9, w / 2 - .3, .1, .2, .5, "7a4c10")
    S.box(0, 6, 0, 1.3, 1.2, 1.3, "fff0c0", .8); S.box(0, -46.6, 0, 2.6, 2.6, 2.6, g2); S.box(0, -48.2, 0, 1.3, 1, 1.3, "fff0c0", .8)
    for s, y in ((-1, 1.5), (1, 5)): S.path([(s * 3.4, y, .5), (s * 4.4, y + .9, .5), (s * 5.6, y + .7, .5), (s * 6, y - .3, .5), (s * 5, y - .8, .5), (s * 4.2, y - .2, .5)], .5, .35, "ffe08c", .7)


@staff("black_sword_greed_staff", el="Greed", centre="a black jaw biting down on a crimson flame", rune="runes dragged in a tightening spiral into its mouth",
       idea="The claw head becomes two halves of a mouth, hooked teeth inside. The black-red fire never gets out.",
       why="Greed eats what is put before it, curses too. The runes round it are other people's magic on its way in.",
       keeps="black shaft and grip, prongs (the jaw ribs), collar with the pink eye-gem, crimson black flame")
def _(S):
    k, k2 = "18141a", "2a222c"
    pole(S, k, k2, 1.5, -8, wrap="5a1820", band="3c323e"); S.box(0, -7.2, 0, 3, 2.4, 2.8, k2); S.box(0, -7.2, 1.45, 1.2, 1.2, .3, "ff5c88", 1, rz=45); S.box(0, -7.2, 1.6, .4, 1, .2, "3a0814")
    for s in (-1, 1):
        for z in (-1.5, 0, 1.5): S.path([(s * .9, -6.2, z * .5), (s * 3.8, -4.4, z), (s * 5.4, -.6, z * 1.1), (s * 4.9, 3.6, z), (s * 2.7, 6.6, z * .7), (s * 1.1, 7.6, z * .3)], 1.6, .7, [k2, k])
        for y, x, t in ((-3, 3.4, 20), (-.8, 4, 8), (1.6, 4, -8), (3.8, 3.2, -24), (5.4, 2.2, -36)): S.seg((s * x, y, .9), (s * (x - 1.7), y + t * -.02, .9), .75, "e8dcd8")
        S.path([(s * 5.4, .4, 0), (s * 7, 1.6, -.6), (s * 7.4, 3.4, -1)], .9, .4, k)
    S.pix(["...a...", "..aa...", "..aba..", ".abbaa.", ".abcba.", "abbccba", "abcccba", ".abcba.", "..bbb.."], .72, {"a": "5c0c1c", "b": "d81c3c", "c": "ff7080"}, 1.3, .9, y0=-4.6)
    S.runes(R.spiral("dark", 8, 1.6, 1, 8.4, 1.35, 10, 2.0, s1=1.1, speed=1.1, phase=20))
    S.halo(0, -1, 0, 4.6, "ff2048", .4)


# ================================================================ Vassal Staff, five forms
@staff("vassal_staff", el="Seven Star", centre="an open silver ring that is not closed yet, a blue crystal floating in it", rune="seven small star marks inlaid down the shaft",
       idea="The first form stays quiet: one crystal in a ring with a gap at the top, and a crescent lies in the gap.",
       why="It is the apprentice form. Every later form adds something; the gap says it is unfinished.",
       keeps="open ring, floating crystal, crescent tip, fluted socket, prongs, wrap, foot")
def _(S):
    a, b = "7c8294", "a8b0c4"
    pole(S, "2c3060", "363a70", 1.4, -8.4, wrap="5a3c34", band=a); S.box(0, -8, 0, 2.6, 2.4, 2.6, a); S.box(0, -6.8, 0, 3.4, .8, 3.4, b)
    for i in range(24):
        t = 72 - i * 288 / 23; w = 1.1 + .7 * abs(cos((t + 90) / 2)); S.box(cos(t) * 5.6, sin(t) * 5.6 - .8 + .4, 0, w, 1.5, 1.5, (a, b)[i % 2], rz=t)
    for s in (-1, 1): S.path([(s * 1.2, -6.6, 1), (s * 2.6, -5.6, 1), (s * 3.2, -4, .8)], .8, .5, b)
    S.path([(-1.7, 6.6, 0), (-.8, 5.3, 0), (.8, 5.3, 0), (1.7, 6.6, 0)], 1, .5, "e7d79a")
    with S.at(0, 0, 0, ry=20, rz=-10): S.gem(0, -4.4, 0, 8.6, 2.9, ["3c78d8", "68b4ff", "a8e0ff", "e8faff"], .85, (.3, .65, .9, 1, .9, .65, .3))
    S.runes(R.engraved("star", .7, -20.6, -10, 7, 1.15, faces=1))
    S.halo(0, 0, 0, 4.6, "60b0ff", .4)


@staff("vassal_staff__focus_staff", el="Amethyst", centre="a jeweller's lens on a brass arm in front of an amethyst point", rune="one single rune, seen big through the glass",
       idea="The crystal stands behind, the brass lens swings in front. A tiny rune in the crystal shows large in the glass.",
       why="The Focus form: Analyze marks a foe, and a marked foe takes more. This is the eyepiece.",
       keeps="amethyst crystal cluster, brass gimbal rings, lens and its arm, lapis on the shaft, collar, one spark line, a few motes")
def _(S):
    g, g2, p = "b8883c", "dcb05c", "a03cc8"
    pole(S, "2c3060", "363a70", 1.4, -8, wrap="3c2848", band=g); S.box(0, -12, .8, .9, .9, .3, "2c5cd8", .4, rz=45); S.box(0, -7.2, 0, 3.2, 1.6, 3.2, g); S.box(0, -6, 0, 2.4, 1, 2.4, g2)
    for x, z, h, r, w in ((0, 0, 12, 0, 2.7), (-1.9, .2, 6.6, 16, 1.7), (2, -.4, 7.4, -16, 1.7), (.8, 1.6, 4, -8, 1.3), (-1, -1.6, 5, 8, 1.4)): S.gem(x, -5.6, z, h, w, ["7a24a8", p, "e070f0", "ffd0ff"], .65, (.8, 1, 1, .95, .6, .3), rz=r)
    with S.at(0, -1, 0, rx=80, rz=10): S.ring(4.8, 20, 1.55, .5, .5, g2)
    with S.at(0, -1, 0, ry=70): S.ring(5.4, 22, 1.6, .5, .5, g)
    S.path([(0, -6.8, 1.4), (-2.6, -6.4, 3.6), (-4.6, -4.4, 4.8), (-4.6, -3, 5)], .7, .6, [g, g2])
    with S.at(-3, .6, 5, ry=-20):
        S.ring(3.5, 20, 1.2, .8, 1, [g, g2]); S.box(0, 0, -.1, 4.9, 4.9, .15, "e8c8ff", .8, .28, faces="s"); S.box(0, 0, -.1, 6.2, 3, .15, "e8c8ff", .8, .2, faces="s"); S.box(0, 0, -.1, 3, 6.2, .15, "e8c8ff", .8, .2, faces="s")
        card(S, "mind", 0, 0, 0, .25, 4.2, back=False); S.box(-1.7, 1.7, .3, .9, .4, .1, "ffffff", 1, rz=40, faces="s"); S.box(3.9, 2, 0, .9, .9, .9, g)
    for x, y in ((4.6, 5), (5.6, 1.4), (-4.4, 7.4)): S.box(x, y, 0, .6, .6, .6, "f4a0ff", 1, rz=45)
    S.path([(4.4, -1, 1), (5.2, -3, 1), (4.7, -4, 1), (5.8, -6.6, 1)], .2, .15, "ffffff", 1)
    S.halo(0, 0, 0, 5, "c050ff", .35)


@staff("vassal_staff__rune_staff", el="Runes", centre="a shepherd's crook with a four-sided lantern on a chain", rune="one rune cut in each pane of the lantern, shining out",
       idea="The light is inside, the runes are the windows. As the lantern sways, the runes would fall across the ground.",
       why="The Runic form lays a rune field on the floor. The lantern is what throws it there.",
       keeps="wooden crook, hanging lantern with yellow stone, runes, ferrule, grip")
def _(S):
    a, b, k = "4a3228", "5c4034", "3a3438"
    pole(S, a, b, 1.6, -2, wrap="3c2820", band="8a6c40")
    P = [(0, -3, 0), (.2, 1, 0), (0, 5, 0), (-1.2, 8, 0), (-3.4, 9.6, 0), (-6, 9.4, 0), (-7.6, 7.6, 0), (-7.4, 5.8, 0), (-6.3, 5.4, 0)]
    S.path(P, 1.8, .9, [a, b]); S.box(0, -2.6, 0, 2.4, 1.2, 2.4, "8a6c40")
    x = -6.6
    for y in (4.6, 3.7): S.box(x, y, 0, .5, .8, .5, "8a6c40", rz=45 * (y > 4))
    S.box(x, 2.9, 0, 2, .8, 2, k); S.box(x, 2.1, 0, 4.4, .9, 4.4, k); S.box(x, -4.1, 0, 4.4, .9, 4.4, k); S.box(x, -5, 0, 1.6, .9, 1.6, k)
    for s in (-1, 1):
        for z in (-1, 1): S.box(x + s * 1.85, -1, z * 1.85, .6, 5.4, .6, k)
    S.box(x, -1, 0, 3, 5.2, 3, "ffc030", 1, .5); S.gem(x, -3.4, 0, 4.6, 1.7, ["ff9c20", "ffd858", "fff4c0"], 1)
    for t in range(0, 360, 90):
        with S.at(x, -1, 0, ry=t): card(S, "star", (0, 3, 5, 9)[t // 90], 0, 0, 1.75, 3.3, back=False)
    S.halo(x, -1, 0, 6.2, "ffb838", .5)
I["vassal_staff__rune_staff"].update(cx=-2.6)


@staff("vassal_staff__mirror_staff", el="Reflection", centre="an oval mirror with one crack, a small twin mirror floating by it", rune="two arcs of the same runes, the right one a mirror image of the left",
       idea="One crack runs through the glass and a few splinters have drifted out. In the reflection the runes run backwards.",
       why="The Float Mirror catches arrows and the Mirror form sends magic back. What comes in on the left goes out on the right.",
       keeps="oval glass, brass frame with pearls and curls, crown, float mirror, shards, silver twisted shaft, gem")
def _(S):
    g, g2, s1 = "b8903c", "dcb460", "a8b0c0"
    pole(S, "8c94a6", s1, 1.4, -8.4, wrap="4a5470", band=g); S.box(0, -7.8, 0, 2.6, 1.8, 2.6, g); S.box(0, -6.8, 0, 1.6, 1, 1.6, g2)
    for i in range(26):
        t = i * 360 / 26; x, y = cos(t) * 4.2, sin(t) * 6.0 + .2
        S.box(x, y, 0, 1.5, 1.1, 1.2, (g, g2)[i % 2], rz=math.degrees(math.atan2(6 * cos(t), -4.2 * sin(t))))
        if i % 3 == 0: S.box(cos(t) * 5, sin(t) * 6.8 + .2, .1, .6, .6, .6, "f8f4f0", .3)
    for j in range(11):
        y = -5 + j * 1.0; h = 3.9 * math.sqrt(max(.05, 1 - (y / 5.7) ** 2)); S.box(0, y + .2, 0, 2 * h, 1.0, .4, ("c8dcec", "dcecf8", "b4cce0")[j % 3], .4)
    S.path([(-.6, 5.4, .3), (.4, 3, .3), (-.8, 1.4, .3), (.9, -.8, .3), (.2, -2.4, .3)], .2, .14, "46566c"); S.path([(.4, 3, .3), (2.2, 2, .3)], .16, .1, "46566c"); S.box(-1.8, 2.6, .3, .5, 3.4, .1, "ffffff", 1, rz=-28)
    for s in (-1, 1): S.path([(s * .4, 6.8, 0), (s * 1.6, 8.2, 0), (s * 2.8, 7.8, 0), (s * 2.4, 6.9, 0)], .6, .4, g2)
    for s in (-1, 1): S.path([(s * 4.4, -3.6, 0), (s * 5.6, -4.6, 0), (s * 6.4, -3.6, 0), (s * 5.8, -2.7, 0)], .5, .35, g2)
    S.box(0, 7.4, 0, 1, 1.4, .8, "ff9cb0", .4)
    with S.at(6.2, -7.2, 1.4, ry=-18, rz=12): S.box(0, 0, 0, 2.2, 3.4, .5, g2); S.box(0, 0, .2, 1.5, 2.6, .3, "e4f2fc", .6)
    for x, y, r in ((-5.6, 6.8, 20), (5.8, 6.4, -30)): S.box(x, y, 1, .8, 1.5, .2, "e0f0ff", .7, rz=r)
    for s in (-1, 1):
        for i, k in enumerate((0, 4, 5, 8)): t = 34 - i * 27; card(S, "ice", k, s * cos(t) * 7.4, sin(t) * 7.4 + .2, .6, 1.9, mirror=s > 0)


@staff("vassal_staff__archmage_staff", el="Seven Star", centre="a pink spire with the seven stars of the Dipper hooked round it", rune="a ribbon of star script climbing the spire to its point",
       idea="The finished form. The Dipper is a real silver ladle of seven stars, and its handle holds the spire.",
       why="The Seven Star Weapons and their last form. The stars go bright one after another during Bombardment.",
       keeps="tall pink crystal spire, dark cradle arm, all seven stars joined by silver, violet-black shaft")
def _(S):
    d, d2, s1 = "2e2838", "40384e", "c8ccdc"
    pole(S, d, d2, 1.4, -8, wrap="4a2c50", band="8c86a0"); S.box(0, -7.2, 0, 3.2, 1.8, 3.2, d2)
    for t in (0, 120, 240):
        with S.at(0, -6.6, 0, ry=t + 30): S.path([(0, 0, 1.2), (0, 2, 2.4), (0, 5, 2.3), (0, 6.6, 2.8)], .9, .45, d2)
    for i, w in enumerate((1.5, 2.3, 2.7, 2.7, 2.4, 2.0, 1.6, 1.2, .8, .4)): S.box(0, -5.6 + i * 1.8, 0, w, 1.8, w, ("c04ca8", "e874c8", "ffa4e0", "ffe0f6")[min(3, i // 3)], .75)
    P = [(-2.8, -4.4, 1.6), (-5.6, -3, 1.4), (-6.4, .4, 1), (-5.2, 3.4, .8), (-6.6, 5.8, .6), (-4, 8.6, .4), (-2.0, 5.8, .8)]
    S.path(P[:6] + [P[6], P[3]], .32, .32, s1)
    for x, y, z in P: S.box(x, y, z, 1.25, 1.25, .7, "f4f6ff", .8, rz=45); S.box(x, y, z, 2.3, .4, .4, "f4f6ff", .9); S.box(x, y, z, .4, 2.3, .4, "f4f6ff", .9)
    S.runes(R.coil("star", 1.9, 4.4, 9.4, -4, 2.2, 1.3, 2.7, speed=.8, segs=20, copies=2, phase=-60))
    S.halo(0, 2, 0, 5.4, "ff70d0", .4)


def djinn_dark(S, plate, blade, y=-8.6):
    """Parts all five black staffs carry today: the gold name plate and the pair of side blades."""
    S.box(0, plate, .95, 1.3, 2.6, .3, "e0c060"); [S.box(0, plate + q, 1.12, .7, .2, .05, "5a3c10") for q in (-.8, 0, .8)]
    for s in (-1, 1): S.path([(s * 1, y, 0), (s * 3, y + .5, 0), (s * 5, y + .3, 0)], 1, .4, blade)


# ================================================================ Djinn staffs, light form and black form
@staff("djinn_weapon_buer", el="Healing wheel", centre="a living wheel that walks: five spokes, five goat hooves", rune="one rune in each window between the spokes",
       idea="The wheel of the demon Buer: five legs run round one hub and never get anywhere. Leaves grow on the rim.",
       why="Buer teaches healing herbs and moves as a wheel of legs. Wheel Mend and Cleansing Spokes turn it.",
       keeps="green wheel, five spokes, five leaves, gold hub gem, rim lights, vine shaft with leaves and thorns")
def _(S):
    a, b, g = "5c7a24", "7a9c30", "d8b04c"
    pole(S, "4c5e24", "5a6e2c", 1.5, -8, wrap="6a4a28", band=g); S.box(0, -8, 0, 3, 1.8, 2.8, g)
    for i, y in enumerate((-12, -15, -18, -35, -38)): S.box((1, -1)[i % 2] * 1.5, y, 0, 2.2, .9, 1, b, rz=(1, -1)[i % 2] * 30)
    S.ring(5.4, 20, 1.8, 1.3, 1.4, [a, b])
    for i in range(5):
        t = 90 + i * 72
        with S.at(0, 0, 0, rz=t - 90):
            S.box(0, 2.8, 0, 1.2, 3.8, 1.1, "8a6a40"); S.box(0, 5.4, .1, 1.7, 1.8, 1.7, "a88450"); S.box(.5, 7, .1, 1.3, 1.8, 1.4, "8a6a40", rz=-22); S.box(1.1, 8.4, .1, 1.9, 1.1, 1.7, "2e2418", rz=-10)
            S.box(-1.9, 6.4, .2, 1.4, 1.9, .5, b, rz=35); S.box(3.2, 4.4, .75, .5, .5, .3, "f0ffb0", 1)
        card(S, "nature", (0, 5, 7, 1, 4)[i], cos(t + 36) * 3.4, sin(t + 36) * 3.4, .3, 2.0)
    S.box(0, 0, .2, 2.8, 2.8, 1.8, g, rz=0); S.box(0, 0, 1.2, 1.5, 1.5, .8, "f4ffc0", 1, rz=45)


@staff("djinn_weapon_camio", el="Crows and sound", centre="a crow perched on a collar, a tall writing quill at its back", rune="one slanted line of ink runes running out of its beak",
       idea="The crow speaks and the words come out written. The quill is its own feather, white shaft, blue edge.",
       why="Camio takes the shape of a bird and teaches the speech of birds. His arts are crow flocks.",
       keeps="great black quill with pale shaft and blue edge, small crow, feathered collar, pale rings")
def _(S):
    k, k2, bl = "343c50", "4a566e", "8ab8ff"
    pole(S, k2, "3a4252", 1.3, -8, wrap="4a5670", band="c8d0e0")
    for s in (-1, 1):
        for j in range(3): S.box(s * (1.6 + j * .9), -9.2 - j * .5, 0, 2.4, 1, 1.2, (k2, k)[j % 2], rz=-s * (24 + j * 14))
    S.box(0, -7.4, 0, 3.4, 1.2, 3.4, "c8d0e0")
    P = [(1.8, -7, -1.6), (2.4, -3, -1.8), (2.6, 1, -1.8), (2.2, 5, -1.6), (.8, 8.6, -1.4), (-1.4, 11.4, -1.2)]
    S.path(P, .5, .25, "e8e4d8")
    for i in range(12):
        u = i / 11; j = min(4, int(u * 5)); f = u * 5 - j; x, y, z = [P[j][q] + (P[j + 1][q] - P[j][q]) * f for q in range(3)]
        if y < -4: continue
        w = 2.6 * sin(min(1, .25 + u * .85) * 180) ** .7 + .3; tl = 6 + u * 34
        S.box(x + w * .5, y + .4, z, w, 1.5, .4, (k, k2)[i % 2], rz=tl); S.box(x - w * .42, y + .4, z, w * .8, 1.5, .4, (k2, k)[i % 2], rz=tl); S.box(x + w * 1.02, y + .5, z, .28, 1.4, .45, bl, .5, rz=tl)
    with S.at(-.8, -5.4, 1.4, ry=-20):
        S.box(.6, .6, 0, 4.6, 2.8, 2.6, k, rz=24); S.box(2.9, -.9, 0, 2.8, .8, 1.8, k2, rz=30); S.box(.9, .9, 1.35, 3.2, 1.8, .3, k2, rz=20)
        S.box(-1.6, 2.7, 0, 2.3, 2.2, 2.2, k); S.box(-3.2, 3.0, 0, 1.6, .55, .9, "8a8f9c", rz=-8); S.box(-3.1, 2.25, 0, 1.3, .4, .8, "6a6f7c", rz=14); S.box(-2, 3.1, 1.15, .5, .5, .15, "a8ccff", 1)
        for x in (0, .9): S.box(x, -1.3, .4, .3, 1.2, .3, "8a8f9c")
    for i in range(4): card(S, "dark", (3, 8, 2, 4)[i], -5.2 - i * .75, -1.4 + i * 2.2, 1.8, 1.5 + i * .16, rz=14)


@staff("djinn_weapon_crocell", el="Frost", centre="a great six-armed snowflake standing in a crown of ice spikes", rune="a six-sided crystal dial turning behind it",
       idea="A clean, symmetrical snowflake with a bright heart. The spikes hold it like petals. The dial is thin as frost on a window.",
       why="Crocell is the calm sage of frozen water. Everything here is exact, nothing is wild.",
       keeps="white ice spikes, snowflake branches, pale teal shaft, frozen collar with icicles")
def _(S):
    a, b, w = "7cc4d8", "a8e0ec", "f0fcff"
    pole(S, "6aa8b8", "80bccc", 1.4, -8, wrap="4a7c94", band="d8f4fc"); S.box(0, -7.4, 0, 3.4, 1.4, 3.4, b)
    for i, (x, z) in enumerate(((-1.5, 0), (1.5, .3), (.3, 1.5), (-.6, -1.5))): S.box(x, -9.4 - i % 2 * .6, z, .6, 2.8 + i % 2, .6, w, .3)
    for x, h, r in ((-1.5, 6.4, 26), (1.5, 6.4, -26), (-2.2, 4.4, 50), (2.2, 4.4, -50), (0, 4, 0)): S.gem(x, -7, .4, h, 1.4, [a, b, w], .4, (1, .95, .7, .4), rz=r)
    for i in range(6):
        with S.at(0, 1.6, 0, rz=i * 60):
            S.box(0, 2.9, 0, .95, 5.4, .95, (b, w)[i % 2], .45); S.box(0, 6, 0, .6, 1.2, .6, "ffffff", .8)
            for s in (-1, 1): S.seg((0, 2.6, 0), (s * 1.6, 4.0, 0), .6, w, .5); S.seg((0, 4.2, 0), (s * 1.2, 5.2, 0), .5, w, .5)
    S.box(0, 1.6, .2, 1.8, 1.8, 1.6, "ffffff", .9, rz=30); S.box(0, 1.6, 1.1, .8, .8, .4, "8adcff", 1, rz=45)
    S.runes(R.dial("ice", 7.8, 2.1, 6, c=(0, 1.6, -1.6), speed=.25, at=.8))
    S.halo(0, 1.6, 0, 4.4, "90e0ff", .35)


@staff("djinn_weapon_dantalion", el="Knowledge", centre="a closed book with a face on its cover, two more masks hung beside it", rune="four torn pages flying off, one rune on each",
       idea="The book stands upright and looks at you. The side masks smile and frown.",
       why="Dantalion has many faces and a book in his hand, and knows what everybody thinks.",
       keeps="violet standing book with pale face, gold needles through it, page lines, gold corners, violet feather collar, loose pages")
def _(S):
    v, v2, g, p = "7c5cb8", "9474d0", "d8b04c", "e8dcc4"
    pole(S, "6a54a0", "7c64b4", 1.4, -8, wrap="4a3470", band=g)
    for s in (-1, 1):
        for j in range(3): S.box(s * (1.5 + j * .7), -9.6 - j * .9, 0, 1.3, 3, .8, (v, v2)[j % 2], rz=s * (18 + j * 14))
    S.box(0, -7.4, 0, 3, 1.3, 3, g)
    S.box(0, .4, 0, 7.4, 10.6, 2.2, p); S.box(0, .4, 1.3, 8, 11.4, .6, v); S.box(0, .4, -1.3, 8, 11.4, .6, v); S.box(-3.9, .4, 0, .7, 11.4, 3.1, v2)
    for x in (-3.3, 3.5):
        for y in (-4.6, 5.4): S.box(x, y, 1.45, 1.5, 1.5, .7, g)
    for y in (-3.8, -2.9, 4, 4.9): S.box(.1, y, 1.65, 4.6, .3, .1, "e8d8ff", .6)
    S.box(0, .6, 1.8, 3.6, 4.4, .9, "e4d8c8"); S.box(0, -1.9, 1.8, 2.4, 1, .8, "e4d8c8"); S.box(0, .6, 2.4, .7, 1.5, .5, "cfc0ae")
    for s in (-1, 1): S.box(s * .95, 1.1, 2.3, .95, .55, .15, "241a38"); S.box(s * .95, 1.1, 2.4, .4, .4, .1, "d8a8ff", 1); S.box(s * 5.2, .8, 1.8, 3, .35, .35, g)
    S.box(0, -1.3, 2.3, 1.2, .3, .15, "7a4a58")
    for s in (-1, 1):
        S.path([(s * 4.2, 5, .6), (s * 5.6, 5.8, .6), (s * 6.6, 4.8, .6)], .3, .3, g)
        with S.at(s * 6.7, 3, .8, ry=s * 16):
            S.box(0, 0, 0, 2.3, 2.9, .7, ("f4ecd8", "b8a8c8")[s > 0])
            for q in (-1, 1): S.box(q * .55, .5, .4, .5, .4, .1, "241a38"); S.box(q * .5, -.7 + (.2 if s < 0 else -.15), .4, .4, .25, .1, "241a38")
            S.box(0, -.72, .4, .7, .25, .1, "241a38")
    for i, (x, y, z, r, q) in enumerate(((-6, -3, 1.6, 20, 20), (5.8, -3.6, 2, -16, -20), (-4, 8.6, .4, 14, 10), (3, 9.6, 0, -20, -14))):
        with S.at(x, y, z, rz=r, ry=q, magic=True): S.box(0, 0, 0, 2.1, 2.7, .12, p, faces="sn"); card(S, "mind", (1, 6, 8, 5)[i], 0, 0, .1, 1.7, back=False)


@staff("djinn_weapon_zagan", el="Life", centre="a wide open six-petal lotus with a sun-bright heart", rune="a vine of runes climbing the pole into the flower",
       idea="A full flower, open to the sky, on a green cup. Dew light sits on the petals.",
       why="Zagan gives life to what is dry. In today's mesh the flower hangs loose above the stem; here it grows from it.",
       keeps="green outer petals, white heart, thorned stem with leaves")
def _(S):
    a, b, w = "2f7a34", "4a9c44", "f4ffe4"
    pole(S, "2c5e2c", "387034", 1.5, -5.6, wrap="6a4a2c")
    for i, y in enumerate((-15, -17, -33, -36, -39)): S.box((1, -1)[i % 2] * 1.6, y, 0, 2.6, 1.1, .8, b, rz=(1, -1)[i % 2] * 34); S.box((-1, 1)[i % 2] * 1.0, y + .8, .3, 1, .4, .4, "c8b078", rz=(-1, 1)[i % 2] * 30)
    S.box(0, -5.2, 0, 3.2, 1.6, 3.2, a); S.box(0, -4, 0, 4.4, 1.2, 4.4, b)
    for i in range(6):
        with S.at(0, -3.6, 0, ry=i * 60 + 30): S.path([(0, 0, 1.6), (0, .8, 4.4), (0, 2.2, 6.6), (0, 4.4, 7.8)], 2.6, .9, [a, b, "7cc860"])
        with S.at(0, -3.2, 0, ry=i * 60): S.path([(0, 0, 1.4), (0, 2.2, 3.6), (0, 4.8, 4.8), (0, 7.2, 4.6)], 2.7, 1.2, ["b8e89c", "dcf8c8", w], .2)
        with S.at(0, -2.6, 0, ry=i * 60 + 30): S.path([(0, 0, .8), (0, 2.4, 2.2), (0, 4.8, 2.4)], 1.7, .9, ["f4ffe4", "ffffff"], .35)
    S.box(0, -1.4, 0, 2.6, 2.4, 2.6, "ffe070", .8); S.box(0, .2, 0, 1.8, 1.2, 1.8, "fff8c8", 1)
    for t in range(0, 360, 90): S.seg((sin(t) * .8, .4, cos(t) * .8), (sin(t) * 1.5, 2.8, cos(t) * 1.5), .3, "ffe890", .8); S.box(sin(t) * 1.6, 3, cos(t) * 1.6, .7, .7, .7, "ffc848", 1)
    S.runes(R.spiral("nature", 1.9, 3.6, -20, -6.4, 1.6, 7, 1.5, s1=2.2, speed=.35, phase=-40, stem=14))
    S.halo(0, .4, 0, 5, "c8ff90", .4)


@staff("djinn_weapon_buer_dark", el="Sickness", centre="the wheel broken in two halves, slid apart along the break", rune="two runes fallen out and hanging from the rim by threads",
       idea="It snapped through the hub and the halves slipped past each other. The broken rim ends are sharp, the hooves are black.",
       why="The black form undoes the wheel of mending: what was whole is split and the cure runs out of it.",
       keeps="dark wheel, gold hub gem, gold ring (bent round the break), side blades, thorned shaft, lights, name plate, second gold ring (small, on the grip)")
def _(S):
    a, b, g = "2e3a18", "3e4a22", "b08c34"
    pole(S, "26281a", "323422", 1.5, -8, wrap="3a2a1c", band=g); S.box(0, -8, 0, 3, 1.8, 2.8, g); S.box(0, -8, 1.5, 1.4, 1.8, .2, "e0c060")
    for i, y in enumerate((-12, -15, -18, -35)): S.box((1, -1)[i % 2] * 1.3, y, 0, 1.8, .5, .5, "5a5a30", rz=(1, -1)[i % 2] * 40)
    for h, (x, y, ry, a0) in enumerate(((-1.7, 2.0, 24, 80), (1.7, -1.6, 24, -100))):
        with S.at(x, y, 0, ry=ry):
            S.ring(5.8, 11, 1.9, 1.5, 1.2, [a, b], a0=a0, a1=a0 + 180)
            for t in (a0 + 24, a0 + 90, a0 + 156):
                with S.at(0, 0, 0, rz=t - 90): S.box(0, 3, 0, .9, 4.6, .9, "4a4028"); S.seg((0, 5.8, 0), (1.4, 8.4, 0), 1.1, "1c1810"); S.seg((1.2, 8, 0), (2.6, 9, 0), .7, "c8c4a0")
            for t in (a0, a0 + 180): S.seg((cos(t) * 5.8, sin(t) * 5.8, 0), (cos(t) * 6 - sin(t) * (1.6 if t == a0 + 180 else -1.6), sin(t) * 6 + cos(t) * (1.6 if t == a0 + 180 else -1.6), 0), .8, "d8d4a8")
    with S.at(0, 0, 0, rx=70, rz=16): S.ring(3.6, 14, 1.4, .45, .45, g, a0=30, a1=310)
    S.box(0, 0, 0, 2.6, 2.6, 2.2, "3a3018"); S.box(0, 0, 1.2, 1.4, 1.4, .8, "ffe060", 1, rz=45)
    djinn_dark(S, -11, ["5a6448", "444c38"])
    with S.at(0, -20.6, 0, rx=8): S.ring(2.2, 14, 1, .35, .35, "d8b850", "y")
    p = R.Part(); R.thread(p, "nature", (-7.4, 1.8, 2), (-7.4, -2.4, 2), .2); R.thread(p, "nature", (5, -6, 2), (5, -8.2, 2), .2); S.runes([p])
    card(S, "nature", 7, -7.4, -3.6, 2.2, 2.2, rz=24); card(S, "nature", 5, 5, -9.4, 2.1, 2, rz=-30)
    for x, y in ((-4.4, 6.4), (5.8, 2.2)): S.box(x, y, 1.2, .6, .6, .4, "ffffff", 1)
    S.halo(0, 0, .4, 3.4, "c8b030", .4)


@staff("djinn_weapon_camio_dark", el="Carrion", centre="a crow's skull with an open beak in a bent bird-ring", rune="three winged runes circling it like carrion birds",
       idea="Only the skull is left, long beak, one lit socket. The gold ring is its old perch, twisted over it.",
       why="His black arts are Carrion and a Murder of Crows. The three runes are the crows that stay with the dead one.",
       keeps="black quill (three broken feathers behind the skull), gold ring as the perch, blue edge light, bells, dark shaft with gold bands, lower ring, name plate, side blades")
def _(S):
    k, k2, g, bo = "1a1820", "282632", "a88440", "d8d0bc"
    pole(S, k, k2, 1.3, -7.6, wrap="3a3a50", band=g); S.box(0, -7, 0, 3, 1.4, 3, k2)
    with S.at(0, -9.6, 0): S.ring(2.6, 12, 1.4, .4, .4, g, "y")
    with S.at(.4, 1.6, -1, ry=14, rz=-20): S.ring(6.6, 22, 1.8, .8, .8, [g, "8a6a30"], a0=-60, a1=236)
    S.box(0, -5.2, 0, 1.4, 2.6, 1.4, bo)
    with S.at(.8, -1, .4, ry=-16):
        S.box(.6, .8, 0, 5, 4.4, 4.2, bo); S.box(1.4, 2.4, 0, 3.4, 1.4, 3.4, "e8e2d0"); S.box(2.9, .2, 0, 1.4, 2.6, 3, "b8b09c")
        S.box(-.4, 1.2, 2.15, 1.9, 1.9, .2, "14101c"); S.box(-.4, 1.2, 2.3, .8, .8, .15, "8ab8ff", 1); S.box(1.9, .2, 2.15, .9, 1.2, .2, "14101c")
        for i in range(5): S.box(-2.6 - i * 1.15, 1.2 - i * i * .1, 0, 1.3, 2 - i * .34, 2.4 - i * .4, ("c8bfa8", "4a4652")[i > 2]); S.box(-1.6 - i * .95, -1.6 - i * .22, 0, 1.1, .8 - i * .08, 1.8 - i * .3, ("b8b09c", "4a4652")[i > 2])
        S.box(-3.4, 1.5, .95, .8, .3, .1, "14101c")
    for x, t, h in ((2, -14, 8.4), (3.4, -34, 7), (.4, 4, 6.4)):
        with S.at(x, 1.6, -1.8, rz=t):
            S.box(0, h / 2, 0, .35, h, .35, "8a8894")
            for j in range(int(h) - 1): S.box((.7, -.7)[j % 2] * (1 if j < h - 3 else .5), 1.6 + j, 0, 1.4, .8 + (j % 3) * .3, .3, (k, k2)[j % 2], rz=(24, -24)[j % 2])
            S.box(1.3, h * .5, 0, .2, h * .5, .3, "6a9cf0", .8)
    for s in (-1, 1): S.box(s * 2.4, -9.9 - .9, 0, 1, 1.1, 1, g)
    djinn_dark(S, -12.6, ["4a4a5c", "34343f"], -7.4)
    for i, (x, y, z) in enumerate(((-6.4, 6.4, 1.6), (-1, 9.6, 0), (6.6, -3.4, 2))):
        card(S, "dark", (3, 7, 4)[i], x, y, z, 1.9)
        with S.at(x, y, z - .2, magic=True):
            for q in (-1, 1): S.box(q * 1.7, .5, 0, 1.7, .5, .12, "7a5cd8", .7, rz=q * 24, faces="s"); S.box(q * 2.7, .5, 0, 1, .35, .12, "5a40b0", .7, rz=-q * 18, faces="s")


@staff("djinn_weapon_crocell_dark", el="Black ice", centre="a jagged block of black ice with a gold crown frozen inside", rune="runes locked in the ice at three depths",
       idea="You look into the ice and see a crown, and signs behind it that go dim the deeper they are. A white crack runs through.",
       why="The black form is the frozen tide: whatever it takes stays there, the sage's own crown first.",
       keeps="ice spikes and snowflake (small, frozen into the top), gold ring (now the crown), dark ribbons, dark shaft, lights, second gold ring (round the ice), name plate, side blades")
def _(S):
    a, b, i1, g = "1c2630", "283642", "2c5874", "d8a840"
    pole(S, a, b, 1.4, -8, wrap="3a5264", band="a88440"); S.box(0, -7.4, 0, 3.6, 1.6, 3.6, b)
    for t in (30, 150, 270):
        with S.at(0, -7.2, 0, ry=t): S.path([(0, 0, 1.4), (0, 1.4, 3.6), (0, 4, 4.2)], 1.3, .6, [b, "3a4c5c"])
    with S.at(0, -.6, 0, rx=10):
        S.ring(2.3, 12, 1.3, .7, 1.5, g, "y", light=.45)
        for t in range(0, 360, 60): S.box(cos(t) * 2.3, 1.6, sin(t) * 2.3, .7, 2, .7, "f0c858", .5, ry=-t); S.box(cos(t) * 2.3, 2.8, sin(t) * 2.3, .5, .5, .5, "a8f0ff", 1)
    for k, x, y, z, s, r in ((0, -1.7, 3.4, 2.5, 2.1, 8), (5, 1.7, -3.2, 2.5, 2.1, -14), (7, 1.6, 4.4, .6, 1.8, 12), (3, -1.9, -3.4, .6, 1.8, -8), (9, .2, 5.4, -1.4, 1.5, 0)): card(S, "ice", k, x, y, z, s, rz=r, back=False)
    for x, y, z, w, h, d, r, al in ((0, .6, 0, 6.6, 9.4, 6, 0, .34), (-2.4, 2.6, .4, 3.4, 8.4, 4.4, 10, .22), (2.5, -.6, .4, 3.4, 8, 4.4, -9, .22)): S.box(x, y, z, w, h, d, i1, .35, al, rz=r)
    for x, y, h, r in ((-2.2, 5.4, 4.4, 14), (.4, 5, 5.6, -4), (2.6, 3.8, 4, -20)): S.gem(x, y, -.4, h, 1.7, [i1, "6cb4d0", "e0f8ff"], .3, (1, .9, .6, .3), rz=r, alpha=.8)
    S.path([(-2.6, 5, 3.1), (-1, 2.4, 3.1), (-1.8, .2, 3.1), (.8, -2, 3.1), (.2, -4, 3.1)], .3, .18, "f0fcff", 1); S.path([(-1, 2.4, 3.1), (1.6, 3.2, 3.1)], .22, .14, "f0fcff", 1)
    djinn_dark(S, -11, ["7a98a8", "52707e"], -7.6)
    with S.at(0, -1, 0, rx=12, rz=-6): S.ring(5.4, 20, 1.75, .35, .35, g, "y")
    for s in (-1, 1): S.path([(s * 2, -7, .4), (s * 3.6, -9, .6), (s * 3, -11.4, .4), (s * 4, -14, .5)], .9, .5, ["34495a", b])


@staff("djinn_weapon_dantalion_dark", el="Madness", centre="a totem of three faces, joy, grief and rage, the black book lying open on top as a hat", rune="two ribbons of runes crossed round the faces",
       idea="The masks are stacked into one pillar and each looks its own way. The book has bitten onto the top one.",
       why="A Thousand Faces: he shows whichever face you fear. The black form cannot take them off any more.",
       keeps="black book, pale face, gold needles and corners, both gold rings (inside the rune ribbons), violet ribbons, name plate, torn pages")
def _(S):
    k, v, g = "241a30", "4a2f6c", "b08c40"
    pole(S, k, "30243e", 1.4, -8, wrap="3e2458", band=g); S.box(0, -7.2, 0, 3.4, 1.4, 3.4, g); S.box(0, -9, 1, 1.2, 2, .3, "e0c060")
    fc = ("e4d8c4", "a898c0", "8a3a50")
    for i, (y, ry) in enumerate(((3.2, -10), (-.8, 34), (-4.6, -30))):
        with S.at(0, y, 0, ry=ry):
            S.box(0, 0, 0, 4.2, 3.7, 4, fc[i]); S.box(0, -1.4, .3, 3, 1.2, 4, fc[i]); S.box(0, 0, 2.2, .6, 1.3, .5, fc[i])
            for s in (-1, 1): S.box(s * 1, .6, 2.05, 1, .7, .2, "160e1e", rz=s * (0, -14, 22)[i]); S.box(s * 1, .55, 2.18, .4, .4, .1, ("ffd060", "90c0ff", "ff5060")[i], 1); S.box(s * .75, -.95 + (.25, -.2, .15)[i], 2.15, .5, .35, .2, "160e1e")
            S.box(0, -.95, 2.15, 1.2, (.35, .3, .7)[i], .2, "160e1e")
            if i == 1: S.box(1, -.4, 2.2, .25, 1.4, .1, "90c0ff", 1)
            if i == 2:
                for s in (-1, 1): S.seg((s * 1.4, 1.6, 1), (s * 2.6, 2.6, 1), .6, "3a1420")
    for s in (-1, 1):
        with S.at(0, 6.2, 0, rz=-s * 22): S.box(s * 2.4, 0, 0, 4.9, .6, 5, k); S.box(s * 2.3, -.5, 0, 4.4, .5, 4.4, "cfc0a4"); S.box(s * 4.6, 0, 2.2, .9, .9, .9, g); S.box(s * 4.6, 0, -2.2, .9, .9, .9, g)
    S.box(0, 6.5, 0, 1, .8, 5.2, v); S.seg((-5.4, -.8, 0), (5.4, -.8, 0), .3, g)
    for s in (-1, 1): S.path([(s * 1.8, -7.6, 0), (s * 3.4, -10, .4), (s * 2.8, -12.6, .2)], .9, .5, [v, k])
    for r, rx in ((7.0, 60), (5.7, -54)):
        with S.at(0, 0, 0, rx=rx, ry=62): S.ring(r, 26, r * .245, .25, .25, g, "y")
    for x, y, r in ((-5.8, -5.6, 24), (6.2, 5, -20)): S.box(x, y, 1, 1.6, 2, .15, "4a3a58", rz=r)
    S.runes(R.hoop("mind", 7.2, 2.1, tilt=60, yaw=62, segs=15, speed=.5, runes=30) + R.hoop("mind", 5.9, 1.7, tilt=-54, yaw=62, segs=15, runes=30, speed=-.7))


@staff("djinn_weapon_zagan_dark", el="Decay", centre="a wilted flower head hanging from a bent neck, one live seed still glowing in it", rune="petals falling below it, a rune on each",
       idea="The stem bends over and the flower looks at the ground. Three dry petals are on their way down.",
       why="The black form takes life back. The seed is the bit it has not eaten, so the light form can return.",
       keeps="dark green and gold, thorns, white heart (the seed), leaves, gold ring (a thorn hoop the neck hangs in), second gold ring (small, caught on a thorn), lights, name plate, side blades")
def _(S):
    a, b, d, g = "2a3420", "3a4628", "5a4a2c", "a08838"
    pole(S, a, b, 1.5, -6, wrap="3c2c20", band=g)
    for i, y in enumerate((-9, -12, -15, -18, -34, -37)): S.seg(((1, -1)[i % 2] * .6, y, .2), ((1, -1)[i % 2] * 2.2, y + 1.2, .4), .5, "b8a878")
    N = [(0, -6, 0), (.6, -2, 0), (1.6, 2.4, 0), (1.2, 6.2, 0), (-1, 8.4, 0), (-3.4, 7.8, 0), (-4.4, 6, 0)]
    S.path(N, 1.5, 1.1, [a, b]); S.seg((1.5, 1.6, 0), (4.2, 3.4, .4), .5, "b8a878"); S.seg((1, 5.6, 0), (3, 7.8, 0), .5, "b8a878")
    S.path([(1.4, .4, 0), (4, .6, .6), (5.6, -1, .8), (6, -3, .6)], 1.6, .7, [d, b])
    with S.at(.6, .6, -1.6, ry=18):
        S.ring(7.2, 24, 1.8, .55, .55, [g, "80692c"], a0=-50, a1=250)
        for t in (0, 60, 130, 190): S.seg((cos(t) * 7.2, sin(t) * 7.2, 0), (cos(t + 6) * 8.8, sin(t + 6) * 8.8, 0), .45, "d8c890")
    with S.at(-4.6, 5.4, 0, rz=-12):
        S.box(0, 0, 0, 2.6, 1.6, 2.6, b); S.box(0, -2, .3, 2.2, 2.6, 2.2, "e8ffd0", 1); S.box(0, -3.8, .3, 1.2, 1, 1.2, "ffffff", 1)
        for t in (100, 150, 200, 250, 300):
            with S.at(0, -.4, 0, ry=t): S.path([(0, 0, 1), (0, -1.8, 2.6), (0, -4.2, 2.8), (0, -6, 1.8)], 1.9, .8, [d, "7a6238", "9c8450"])
    djinn_dark(S, -8.4, ["5a6a50", "3c4a38"], -6)
    with S.at(4.3, 3.2, .4, rx=70): S.ring(1.3, 10, .85, .3, .3, "d8b850")
    for i, (x, y, z, r) in enumerate(((-2, -2.6, 1.6, 34), (-5.4, -5, 1, -20), (-3, -8.2, 2, 14))):
        with S.at(x, y, z, rz=r, ry=12, magic=True): S.box(0, 0, 0, 1.9, 2.3, .15, "7a6238", faces="sn"); S.box(0, -1.3, 0, 1, .5, .15, "7a6238", faces="sn"); card(S, "nature", (1, 3, 9)[i], 0, 0, .12, 1.7, back=False)
    S.halo(-4.6, 4, 0, 3.6, "c8ff80", .45)
