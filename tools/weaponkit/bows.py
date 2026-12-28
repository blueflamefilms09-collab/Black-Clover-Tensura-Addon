"""The bows with a shape each (PREVIEW). y 0..200, grip at 100, +x is forward, the string sits behind (-x).
The two Black Clover bows (Silver Eagle's Galewing, Spirit of Euros) are not here: they stay as they are.
python -B bows.py <model dir> <sheet.jpg>     BEFORE next to AFTER, named"""
import math, os, sys
from arms import *
from all_magic import curse, scissor, two

T = 100


def new(seed, icon, col):
    w = Weapon(seed); w.elem, w.seen = (icon, col), set(); return w


def limb(w, P, k, c, u, prof="taper", glow=None, th=2.6, lore=None, edge="", seg=14, z=0, part="limb"):
    first = part == "limb" and u not in w.seen; w.seen.add(u) if first else None                  # the element's particles, once a limb
    w.blade([(x, T + u * y) for x, y in P], W(prof, k), edge=edge, th=th, seg=seg, pal=C(c) if isinstance(c, str) else c, hamon=1.2 if edge else 0, glow=glow, lore=lore, z=z, part=part, motes=4 if first else 0, mote=ico(*w.elem) if first else None)


def cord(w, tx, ty, col, glow=None):
    w.blade([(tx, T - ty), (tx, T), (tx, T + ty)], con(.6), edge="", th=.5, seg=2, pal=C(col), hamon=0, glow=glow, part="string")


def handle(w, col, fit=GOLDC, half=11, wide=8.5):
    w.grip(T - half, T + half, wide, (lt(col, .5), col), (dk(col, .5), col, lt(col, .35)))
    for q in (T - half - 4, T + half): w.band(q, 4, wide + 2, M(fit))


def done(w, col, glow=None): w.arrow = (col, glow or col); return w, 200


def arash():                                                              # a great Persian composite war bow: thick red limbs, stiff gold ears
    w = new(10, "star", "FFE8A0")
    for u in (1, -1):
        limb(w, [(2, 8), (17, 28), (15, 50), (-6, 70)], 7.6, "8A1C18", u, "even", th=3.6, lore=draw([(0, .5), (1, .5)], "E0A83C", "FFD060", 1))
        limb(w, [(-6, 70), (-15, 80), (-16, 97)], 4.4, GOLDC, u, "even", th=3.6)
        for q in (24, 46, 68): curve(w, [(13 if q < 60 else -6, T + u * (q - 3)), (19 if q < 60 else -4, T + u * q)], 2.6, GOLDC, "even", th=4)
        orb(w, T + u * 97, 4, "FF5A3A", x=-16)
    cord(w, -19, 97, "FFF0C0", "FFE8A0"); handle(w, "A02028", half=14, wide=10); w.gem(T, 9, "FF5A3A", "FFC0A0", x=7)
    return done(w, "FFF0C0", "FFE8A0")


def greed():                                                              # two black swords joined at their hilts
    w = new(11, "spark", "FF5AA8"); c = "2A2032"
    for u in (1, -1):
        limb(w, [(2, 15), (9, 38), (6, 66), (-14, 98)], 7.5, c, u, "falchion", "FF5AA8", edge="a", lore=veins("FF5AA8", n_=1))
        curve(w, [(-9, T + u * 14), (2, T + u * 15), (17, T + u * 13), (23, T + u * 20)], 3.6, "4A3A58", "taper", "FF5AA8", 3.4)        # crossguard
        w.gem(T + u * 15, 6, "FF5AA8", "FFD0E8", x=3)
    cord(w, -16, 96, "FF8AC8", "FF5AA8"); handle(w, "4A1C28", "4A3A58", half=10)
    two(w, 9, T, "eye", "FF5AA8", 1.8, 230, 5.4)
    return done(w, "FF8AC8", "FF5AA8")


def mercy():                                                              # two angel wings: a thin gold limb carrying long white-gold feathers, a halo
    w = new(12, "feather", "FFF0B0")
    for u in (1, -1):
        limb(w, [(2, 8), (14, 30), (14, 58), (0, 90)], 3, "E0B048", u, "even", "FFF0B0")
        for i in range(7):                                                   # long soft feathers lying over each other: one wing, not teeth
            t = i / 6; rx, ry = 13 - 13 * t ** 2.2, 18 + 66 * t
            tip = (rx + 26 + 10 * math.sin(math.pi * t) - 6 * t, ry + 16 + 12 * t)
            limb(w, [(rx, ry), (rx + 15, ry + 3), tip], 8.5 - 2 * t, "FFF4D0" if i % 2 else "F4D888", u, "petal", "FFF0B0" if i % 2 else None, th=1.2, seg=7, z=(i - 3) * .35, part="wing")
        for i in range(5):
            t = i / 4; rx, ry = 13 - 13 * t ** 2.2, 20 + 64 * t
            limb(w, [(rx, ry), (rx + 9, ry + 4), (rx + 14, ry + 13)], 4.6, "E0B048", u, "petal", None, th=2.4, seg=5, z=1.6, part="wing")
    cord(w, -2, 90, "FFF4D0", "FFF0B0"); handle(w, "F0E8D8", half=11)
    ring(w, 25, T, 10, "FFE890", 1.5, "FFF4C0", 1.6); w.gem(T, 8, "FFF4C0", "FFFFFF", x=6)
    return done(w, "FFF4D0", "FFF0B0")


def embrasure():                                                          # two living vines braided round each other, a big red crystal to hold
    w = new(13, "leaf", "8FD060"); base = [(2, 8), (15, 28), (15, 52), (2, 76), (-12, 92)]
    for u in (1, -1):
        for s, col in ((1, "4A7A34"), (-1, "6A8E3A")):
            limb(w, [(x + s * 4.5 * math.sin(y / 9.0), y) for x, y in ((a + (b - a) * f, c_ + (d - c_) * f) for (a, c_), (b, d) in zip(base, base[1:]) for f in (0, .5))] + [base[-1]], 2.8, col, u, "even" if s > 0 else "taper", z=s * 1.2, seg=22)
        for x, y, s in ((19, 30, 1), (20, 56, 1), (7, 76, 1), (8, 22, -1), (6, 62, -1)): curve(w, [(x, T + u * y), (x + 9 * s, T + u * (y + 3)), (x + 14 * s, T + u * (y + 12))], 4.6, "6AB04A", "petal", None, 1.2, 4)
        limb(w, [(2, 8), (10, 14), (3, 22)], 3, "C03048", u, "spindle", "FF5A70", th=3)
    cord(w, -15, 92, "D8F0C0"); handle(w, "C03048", "6A4A2A", half=10)
    limb(w, [(14, 0), (14, 24)], 7, "FF5A70", 1, "spindle", "FF8A90", th=5, seg=4, part="gem"); limb(w, [(14, 0), (14, 24)], 7, "FF5A70", -1, "spindle", "FF8A90", th=5, seg=4, part="gem")
    spr(w, 24, T + 46, "petal", "FF9AB0", 2); spr(w, 24, T - 46, "petal", "FF9AB0", 2)
    return done(w, "D8F0C0", "FF7A8A")


def _legendary(w, frame, inner, glow, gem):                               # the open double limb of the Legendary weapons, one great gem in a ring
    for u in (1, -1):
        limb(w, [(4, 9), (25, 26), (24, 50), (2, 76), (-14, 93)], 4, frame, u, "even", edge="a")
        limb(w, [(0, 12), (7, 32), (8, 52), (2, 76)], 2.6, inner, u, "even", glow, th=1.8)
        for x, y in ((3, 34), (4, 54)): curve(w, [(x, T + u * y), (24, T + u * (y + 3))], 2, GOLDC, "even", th=2)
        curve(w, [(20, T + u * 18), (36, T + u * 26), (38, T + u * 44)], 5, GOLDC, "petal", None, 1.8, 8)              # the small gold fin
    ring(w, 15, T, 12, GOLDC, 2.6, None, 3); orb(w, T, 8, gem, x=15)


def legendary():
    w = new(14, "star", "9FD8FF"); _legendary(w, "E8F0FC", "4A78D8", "8FC8FF", "FFC030")
    cord(w, -17, 93, "E8F4FF", "8FC8FF"); handle(w, "2A3A7A")
    return done(w, "E8F4FF", "8FC8FF")


def legendary_curse():                                                    # the same frame turned: black, barbed, an eye where the gem was
    w = new(15, "moon", "C080FF"); _legendary(w, "4A2A78", "1E1030", "D08AFF", "B040C0"); curse(w, T)
    cord(w, -17, 93, "E0B0FF", "D08AFF"); handle(w, "2A1A3E", "8A6A9A")
    return done(w, "E0B0FF", "D08AFF")


def nightfall():                                                          # one great crescent moon of black wood, its inner edge pale, the eclipse inside
    w = new(16, "moon", "D8C8FF"); arc = [(40 * math.cos(a) - 14, 96 * math.sin(a)) for a in (math.radians(v) for v in (4, 18, 34, 50, 66, 80))]
    for u in (1, -1):
        limb(w, arc, 8.5, "1E1A2A", u, "taper", "D8C8FF", th=3, lore=mid("E8E0FF", a0=.05, a1=.92))
        curve(w, [(arc[-1][0], T + u * arc[-1][1]), (-14, T + u * 99), (-20, T + u * 96)], 2.6, "E8E0FF", "horn", "D8C8FF", 2)
    cord(w, -10, 95, "E8E0FF", "D8C8FF"); handle(w, "3A3450", "8A7AB0")
    ring(w, 8, T, 14, "E8E0FF", 1.6, "D8C8FF", 2); orb(w, T, 9, "1A1626", x=8)
    return done(w, "E8E0FF", "D8C8FF")


def aeon():                                                               # star-metal in straight broken pieces that do not touch, a star for a heart
    w = new(19, "star", "E0D0FF")
    for u in (1, -1):
        for (a, b), k in zip((((3, 9), (19, 32)), ((21, 37), (17, 62)), ((14, 67), (-1, 82)), ((-4, 85), (-16, 99))), (7, 6, 5, 3.8)):
            limb(w, [a, b], k, "D8D8EC", u, "spindle", "C8B8FF", th=3, lore=stars("8A6AF0", "FFFFFF", 9), edge="a", seg=5)
        for x, y in ((21, 35), (17, 65), (-3, 84)): spr(w, x, T + u * y, "dot", "E0D0FF", 1.8, 230)
        limb(w, [(-16, 99), (-30, 92), (-42, 78)], 2.6, "9A80F0", u, "taper", "E0D0FF", th=1)                          # the comet's tail
    cord(w, -18, 98, "FFFFFF", "C8B8FF"); handle(w, "3A3470", "B8A8E8")
    star4(w, 15, T, 17, "FFE8A0"); ring(w, 15, T, 11, "C8B8FF", 1.1, "E0D0FF", 1.4)
    return done(w, "FFFFFF", "C8B8FF")


def dragon():                                                             # slim dark wood, three crystal claws at each tip, a horned head over the hand
    w = new(20, "flame", "6FF0FF")
    for u in (1, -1):
        limb(w, [(2, 8), (15, 32), (11, 56), (-8, 78), (-13, 89)], 4, "4A3224", u, "taper", lore=scales("2E1E16"))
        for tip, k in (((10, 104), 4.2), ((0, 108), 3.6), ((-22, 102), 3)):
            curve(w, [(-13, T + u * 87), ((tip[0] - 13) / 2 + (4 if tip[0] > -13 else -3), T + u * (tip[1] - 6)), (tip[0], T + u * (tip[1] - 9))], k, "8FF4FF", "horn", "BFFCFF", 2.6, 6)
    cord(w, -16, 87, "BFF8FF", "6FF0FF"); handle(w, "7A5A34", "A08050")
    curve(w, [(6, T + 4), (22, T + 9), (40, T + 4)], 9, "3E8A6A", "taper", None, 6)                                    # upper jaw
    curve(w, [(8, T - 6), (22, T - 11), (36, T - 13)], 4.6, "2E6A50", "horn", None, 4.6)                                # lower jaw, open
    for x, y, d in ((22, 3, -6), (29, 2, -6), (24, -8, 5), (31, -10, 5)): curve(w, [(x, T + y), (x + 1.5, T + y + d)], 1.6, "F4F0E0", "horn", None, 2, 3)      # teeth
    for x, y in ((14, 13), (8, 9)): curve(w, [(x, T + y), (x - 6, T + y + 12), (x - 20, T + y + 18)], 3.8, "E8D8A8", "horn", None, 3)
    for s in (1, -1): w.gem(T + 9, 5, "4FF0FF", "E0FFFF", x=19 + .01 * s)
    return done(w, "BFF8FF", "6FF0FF")


def reaver():                                                             # a tall black war bow with axe-fins, a spike to impale on, the old scissors
    w = new(21, "drop", "FF4A5A")
    for u in (1, -1):
        limb(w, [(3, 8), (13, 35), (12, 65), (-2, 92), (-6, 99)], 5.4, "2A2630", u, "taper", th=3.4, lore=veins("C02A3A", n_=1))
        curve(w, [(11, T + u * 46), (27, T + u * 56), (30, T + u * 70), (22, T + u * 86)], 11, "6A6478", "spindle", "C02A3A", 1.8, 10)
        curve(w, [(-3, T + u * 92), (8, T + u * 97), (6, T + u * 104)], 3.4, "5A5466", "horn", "C02A3A", 2, 4)
    cord(w, -9, 98, "FF9AA0", "FF4A5A"); handle(w, "8A1A24", "4A4454", half=12)
    limb(w, [(8, 0), (8, 6)], 4, "4A4454", 1, "even"); curve(w, [(8, T), (28, T), (50, T)], 7, "B0B0C0", "taper", "FF5A6A", 3, 8)
    for u in (1, -1): curve(w, [(28, T + u * 2), (34, T + u * 9), (26, T + u * 13)], 2.8, "B0B0C0", "horn", "FF5A6A", 2)
    scissor(w, T)
    return done(w, "FF9AA0", "FF4A5A")


def rose(w, x, y, c, r=6.5, z=3):
    for a in range(0, 360, 72): curve(w, [(x, y), (x + r * math.cos(math.radians(a + 18)), y + r * math.sin(math.radians(a + 18)))], r * .55, c, "petal", None, 1.4, 3, z=z + a / 900)
    w.gem(y, r * .7, "E8C040", "FFF0A0", x=x)


def briar():                                                              # a spine of living briar: knuckle after knuckle, long pale thorns, a white rose
    w = new(22, "leaf", "A8F060")
    for u in (1, -1):
        P = [(2, 8), (12, 24), (15, 40), (13, 56), (7, 72), (-4, 86), (-12, 97)]
        for i, ((x0, y0), (x1, y1)) in enumerate(zip(P, P[1:])):
            k = 6.4 - .6 * i
            limb(w, [(x0, y0), ((x0 + x1) / 2 + 1.5, (y0 + y1) / 2), (x1 - 1, y1 - 3)], k, "4A5A2A", u, "round", th=3.2, seg=6, lore=spots("2E3E1A", .2))
            limb(w, [(x0, y0), (x1, y1)], 2, "6A5A34", u, "even", seg=2, th=2)
            curve(w, [((x0 + x1) / 2 + 3, T + u * (y0 + y1) / 2), ((x0 + x1) / 2 + 17 - i, T + u * ((y0 + y1) / 2 + 7))], 2.6, "E8E0B8", "horn", None, 2, 3)
        rose(w, 22, T + u * 34, "F4F0E0"); curve(w, [(14, T + u * 58), (26, T + u * 60), (32, T + u * 72)], 5, "8AD050", "petal", "A8F060", 1.2, 6)
    cord(w, -15, 97, "E0F8B0", "C8FF80"); handle(w, "2E5A2E", "6A5A34")
    rose(w, 18, T, "F4F0E0", 9, 4)
    return done(w, "E0F8B0", "C8FF80")


def veil():                                                               # a tall slender silver longbow, ends curled into blossoms, veils trailing
    w = new(23, "petal", "FFB0D0")
    for u in (1, -1):
        limb(w, [(2, 8), (12, 40), (9, 72), (-2, 90), (4, 101), (11, 96), (8, 90)], 3.4, "D8DEEC", u, "even", "FFC8E8", seg=22)
        for i, a in enumerate(range(0, 360, 60)): curve(w, [(8, T + u * 92), (8 + 11 * math.cos(math.radians(a)), T + u * (92 + 11 * math.sin(math.radians(a))))], 3.8, "FF9AC8" if i % 2 else "FFD0E8", "petal", "FFC8E8", 1.4, 3)
        for k, col in enumerate(("FFD8EE", "E8E0FF")):
            limb(w, [(-2, 90), (-17 - 9 * k, 76 - 4 * k), (-22 - 13 * k, 54 - 8 * k), (-18 - 16 * k, 28 - 6 * k)], 7.5 - 2.5 * k, col, u, "petal", "FFC8E8", th=.6, z=(k * 2 - 1) * 1.5, part="veil", seg=16)
    cord(w, -2, 92, "FFE8F8", "FFB0D8"); handle(w, "7A5040", "D9A93F"); w.gem(T, 8, "FFB0D8", "FFE8F8", x=6)
    return done(w, "FFE8F8", "FFB0D8")


R = dict(arashs_stella_bow=arash, black_sword_greed_bow=greed, divine_mercy=mercy, embrasure=embrasure, legendary_bow=legendary, legendary_bow_curse=legendary_curse,
         nightfalls_reach=nightfall, starforged_aeon_bow=aeon, the_dragons_spirit=dragon, the_reaver=reaver, thornmothers_briar_bow=briar, veilbow=veil)

if __name__ == "__main__":
    import json, all_run
    from PIL import Image, ImageDraw, ImageFont
    out, dst = sys.argv[1:3]; os.makedirs(out, exist_ok=True)
    lang = json.load(open(os.path.join(V.A, "lang/en_us.json")))
    W_, H = 270, 620; font = ImageFont.load_default(19); sheet = Image.new("RGB", (4 * (2 * W_ + 12), 3 * (H + 36)), (60, 64, 80)); d = ImageDraw.Draw(sheet)

    def draw_(m, skin):
        ly, P = m["quads"][0], m["quads"][1]; q = P[ly == 0]
        return A.side(m, skin, .7, H, W_, max(np.ptp(q[..., 1]), np.ptp(q[..., 0]) * H / W_) * m["place"][3] * .7 * 1.06, bg=(.2, .22, .29)).rotate(-90, expand=True).convert("RGB")      # stood up, the string on the archer's side

    most = 0
    for n, (i, f) in enumerate(R.items()):
        all_run.RS[i] = f; all_run.classes[i] = "bow"
        m, q = all_run.build(i, out); most = max(most, q); x, y = n % 4 * (2 * W_ + 12), n // 4 * (H + 36)
        for k, (mesh, skin) in enumerate(((V.load(all_run.mesh_of(i)[0]), all_run.mesh_of(i)[1]), (m, os.path.join(out, i)))): sheet.paste(draw_(mesh, skin), (x + k * W_, y))
        d.text((x + 8, y + H + 6), lang.get("item.anime_multiverse." + i, "Legendary Bow (curse)"), fill="white", font=font); d.text((x + 8, y + 6), "NOW", fill=(200, 200, 200), font=font); d.text((x + W_ + 8, y + 6), "NEW", fill=(255, 214, 110), font=font)
    sheet.save(dst, quality=90); assert most <= 1500, most; print(len(R), "bows, most quads", most)
