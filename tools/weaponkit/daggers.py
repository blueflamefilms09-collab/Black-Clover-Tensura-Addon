"""Relic redesign, batch 1: five daggers, each with its own blade, guard and particles. PREVIEW ONLY.   python -B daggers.py <out dir>"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
from samples import *


def P(*c): return pal(*c)


def motes(rows, c, hi): return dict(motes=7, mote=sprite(rows, {"c": c, "W": hi}))


def hilt(w, fit, same, ito, gem, hi):
    w.band(34, 5, 9, fit, d=6); w.grip(9, 34, 6.6, same, ito); w.band(5, 4, 8, fit, d=6); w.gem(3, 5, gem, hi)


def disintegration_dagger():                                             # a blade coming apart: bitten edge, the tip already loose pieces
    w = Weapon(21); w.mote_scale = 1.4
    steel = P("10140E", "2A3424", "7AA050", "D8FF90")
    wa = lambda u: max(.0, (5.4 - 2 * u) - (3.2 if int(u * 9) % 3 == 1 else 0))
    w.blade([(0, 40), (0, 62), (.5, 80)], wa, pts((0, 4.6), (1, 2.6)), pal=steel, edge="ab", th=1.5, seg=28, glow="8CFF30",
            **motes(["cc.", "cWc", ".cc"], "5AA020", "D8FF90"))
    for x, y, s in ((-1.5, 87, 3.4), (2.5, 95, 2.6), (-.5, 103, 1.8), (4.5, 108, 1.2)):
        w.blade([(x, y - s), (x + .5, y + s)], pts((0, 0), (.5, s), (1, 0)), edge="a", th=1.2, seg=4, pal=steel, hamon=0, glow="8CFF30", part="shard")
    for s in (1, -1):
        w.blade([(s * 2, 38), (s * 9, 36), (s * 8, 30)], pts((0, 2.6), (1, .6)), edge="", th=1.8, seg=5, pal=P("101408", "3A4424", "8AA040", "C0E060"), part="guard")
    hilt(w, ("4A5430", "A8C060", "20260F"), ("2A2E20", "1A1D14"), ("0A0C06", "1C2410", "3A4A20"), "8CFF30", "F0FFD0")
    return w


def goblin_fang_dagger():                                                # one big curved fang lashed to a bone and leather handle
    w = Weapon(22)
    w.blade([(0, 40), (-1, 58), (1, 76), (7, 92), (14, 102)], pts((0, 7), (.5, 5.6), (1, 0)), pts((0, 4.6), (.6, 3), (1, 0)), pal=P("6A5C40", "CBBB92", "F4EAC8", "FFFBE8"),
            edge="a", th=2.6, seg=18, hamon=1.0)
    for y in (39, 43.5): w.band(y, 3, 11, ("6A4424", "A8743C", "34200E"), d=8)
    for s, ln in ((1, 9), (-1, 12)):                                     # two small tusks for a guard
        w.blade([(s * 3, 38), (s * 10, 40), (s * ln, 50)], pts((0, 2.8), (1, 0)), edge="", th=2.2, seg=6, pal=P("6A5C40", "CBBB92", "F4EAC8", "FFFBE8"), part="guard")
    w.grip(9, 37, 7, ("7A8A3A", "5A6828"), ("24140A", "4A2C14", "7A4A24")); w.band(3, 6, 8.5, ("CBBB92", "F4EAC8", "6A5C40"), d=7)
    return w


def rimefang_dagger():                                                   # an icicle: faceted, crystal spurs, frost falling
    w = Weapon(23); w.mote_scale = 1.4
    ice = P("1A4A78", "5AA8E0", "C8F0FF", "FFFFFF")
    w.blade([(0, 40), (0, 70), (0, 108)], pts((0, 4.2), (.35, 5.6), (.55, 3.4), (1, 0)), edge="ab", th=2.2, seg=8, pal=ice, hamon=2.2, glow="60D8FF", aura="1070C0",
            **motes(["..c..", "c.W.c", ".WWW.", "c.W.c", "..c.."], "80D8FF", "FFFFFF"))
    for y, s, ln in ((50, 1, 11), (58, -1, 9), (68, 1, 7)):
        w.blade([(s * 3, y), (s * ln, y + 9)], pts((0, 2.4), (1, 0)), edge="a", th=1.0, seg=4, pal=ice, hamon=0, glow="60D8FF", part="spur")
    for a in (-1.0, -.35, .35, 1.0):                                     # a snowflake guard
        for s in (1, -1):
            w.blade([(0, 38), (s * 12 * math.cos(a * .7), 38 + 9 * math.sin(a))], pts((0, 2), (.7, 1.2), (1, 0)), edge="", th=1.4, seg=4, pal=ice, hamon=0, part="guard")
    hilt(w, SILVER, ("E8F6FF", "B8D4E8"), ("0E2A48", "24588A", "5A9AD0"), "60D8FF", "FFFFFF")
    return w


def unicorn_dagger():                                                    # the horn itself: a white spiral, gold hooves-and-mane guard, rainbow sparks
    w = Weapon(24); w.mote_scale = 1.4
    horn = P("A89CC0", "E8E0F4", "FFFFFF", "FFF0FA")
    w.blade([(0, 42), (0, 74), (0, 110)], pts((0, 4.6), (.5, 3), (1, 0)), edge="", th=3.4, seg=16, pal=horn, hamon=0, glow="FFB0F0", aura="B080FF",
            **motes(["..c..", ".cWc.", "cWWWc", ".cWc.", "..c.."], "FF90E0", "FFFFFF"))
    rain = (("B04060", "FF8AA8"), ("B07020", "FFC870"), ("8A9020", "F0F080"), ("20905A", "80F0B0"), ("2060A0", "80C8FF"), ("6040A0", "C0A0FF"))
    for k, y in enumerate(range(45, 98, 7)):                             # the twist, one rainbow colour a turn
        half = 4.6 * (1 - (y - 42) / 72); d, l = rain[k % 6]
        w.blade([(-half - .6, y), (half + .6, y + 6)], pts((0, 1.4), (.5, 2.6), (1, 1.4)), edge="", th=3.9, seg=3, pal=P(d, l, l, l), hamon=0, part="twist")
    for s in (1, -1):                                                    # the two gold curls
        curl = [(s * (2 + 12 * min(1, t * 1.6) - (0 if t < .62 else (t - .62) * 14)), 37 + 9 * math.sin(t * 4.4) - (0 if t > .1 else 0)) for t in (i / 12 for i in range(13))]
        curl = [(s * (10 + 6.5 * math.cos(a) * r), 43 + 6.5 * math.sin(a) * r) for a, r in ((-math.pi / 2 + i * .42, 1 - i * .045) for i in range(13))]
        w.blade([(s * 2, 36.5)] + curl, pts((0, 1.5), (1, .7)), edge="", th=1.6, seg=26, pal=P("7A5418", "D9A93F", "FFE9A0", "FFF6D0"), hamon=0, part="guard")
    w.gem(39, 6, "B080FF", "F0E0FF")
    hilt(w, GOLD, ("FFFFFF", "D8D0E8"), ("6A4AA0", "A880E0", "FFB8E8"), "FF90E0", "FFFFFF")
    return w


def the_dagger_of_many_daggers():                                        # one dagger and the others it splits into, fanned behind it
    w = Weapon(25); w.mote_scale = 1.3
    steel = P("2A3040", "7A869C", "E0E8F4", "FFFFFF")
    w.blade([(0, 40), (0, 70), (0, 102)], pts((0, 4.8), (.7, 4), (1, 0)), edge="ab", th=1.8, seg=10, pal=steel, hamon=1.6,
            **motes(["..W..", "..c..", "..c..", ".ccc.", "..c.."], "B8C4D8", "FFFFFF"))
    for s in (1, -1):
        for a, ln, z in ((.34, 42, -1.4), (.66, 30, -2.6)):
            tip = (s * ln * math.sin(a), 40 + ln * math.cos(a))
            w.blade([(s * 3, 41), tip], pts((0, 1.2), (.25, 2.8), (.7, 2.2), (1, 0)), edge="ab", th=.8, seg=6, pal=P("202838", "4A5468", "8A94A8", "B0B8C8"), hamon=.8, part="copy", z=z)
    w.blade([(-12, 40), (0, 36), (12, 40)], pts((0, 0), (.2, 3), (.8, 3), (1, 0)), edge="", th=3, seg=8, pal=P("7A5418", "D9A93F", "FFE9A0", "FFF6D0"), part="guard")
    w.gem(39, 6, "FFD050", "FFFFF0")
    for cy, r in ((44, 7.5), (-3, 5.0)):                                 # the two gold rings of the original
        w.blade([(r * math.cos(a), cy + r * math.sin(a)) for a in (i * math.pi / 8 for i in range(17))], pts((0, 1.2), (1, 1.2)), edge="", th=1.2, seg=18,
                pal=P("7A5418", "D9A93F", "FFE9A0", "FFF6D0"), hamon=0, part="ring", z=0 if cy < 0 else 2.0)
    hilt(w, GOLD, ("D8D0C0", "A89C88"), ("0E1220", "1E2A48", "4A5C90"), "FFD050", "FFFFF0")
    return w


def main(out):
    models = os.path.join(out, "models"); cells = []
    for f in (disintegration_dagger, goblin_fang_dagger, rimefang_dagger, unicorn_dagger, the_dagger_of_many_daggers):
        i = f.__name__; mesh, skin = old_of(i); old = V.load(mesh); js = os.path.join(V.A, "models/item", i + ".json")
        q, _ = export(f(), i, models, old, V.grip_of(old, "dagger"), 21, 100)
        new = V.load(os.path.join(models, i + ".txt")); sc = V.gl.read_display(A.display(i), "thirdperson_righthand")[2]
        span = lambda m: max(np.ptp(m["quads"][1][..., 1]), np.ptp(m["quads"][1][..., 0]) * 2.4) * m["place"][3] * sc * 1.08
        sp = max(span(old), span(new)); name = i.replace("_", " ")
        cells.append([V.label(A.side(old, skin, sc, 620, 250, sp, bg=V.DARK), "NOW  " + name), V.label(A.side(new, os.path.join(models, i), sc, 620, 250, sp, bg=V.DARK), "NEW  %d  %s" % (len(cells) + 1, name))])
        print(i, q)
    V.grid(cells).save(os.path.join(out, "daggers.png"), optimize=True)


if __name__ == "__main__":
    main(sys.argv[1])
