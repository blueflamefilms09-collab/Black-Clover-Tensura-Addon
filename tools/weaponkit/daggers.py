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
            motes=4, mote=sprite([".W.", "WcW", ".W."], {"c": "80D8FF", "W": "FFFFFF"}))
    for s in (1, -1):                                                    # one small ice crystal each side for a guard
        w.blade([(0, 38), (s * 6, 38.5), (s * 10, 42)], pts((0, 2.6), (1, 0)), edge="", th=1.8, seg=5, pal=ice, hamon=0, part="guard")
    hilt(w, SILVER, ("E8F6FF", "B8D4E8"), ("0E2A48", "24588A", "5A9AD0"), "60D8FF", "FFFFFF")
    return w


def unicorn_dagger():                                                    # the horn itself: a white spiral, gold hooves-and-mane guard, rainbow sparks
    w = Weapon(24); w.mote_scale = 1.4
    horn_cone(w, 41, 112, 5.4)
    w.motes, w.mote_scale = 0, 1.0
    for x, y in ((-10, 58), (9, 72), (-8, 90), (7, 104), (-3, 117)):
        stick_(w, x, y, 4.5, ["..c..", ".cWc.", "cWWWc", ".cWc.", "..c.."], {"c": "FF90E0", "W": "FFFFFF"})
    for s in (1, -1):                                                    # the two gold curls
        curl = [(s * (2 + 12 * min(1, t * 1.6) - (0 if t < .62 else (t - .62) * 14)), 37 + 9 * math.sin(t * 4.4) - (0 if t > .1 else 0)) for t in (i / 12 for i in range(13))]
        curl = [(s * (10 + 6.5 * math.cos(a) * r), 43 + 6.5 * math.sin(a) * r) for a, r in ((-math.pi / 2 + i * .42, 1 - i * .045) for i in range(13))]
        w.blade([(s * 2, 36.5)] + curl, pts((0, 1.5), (1, .7)), edge="", th=1.6, seg=26, pal=P("7A5418", "D9A93F", "FFE9A0", "FFF6D0"), hamon=0, part="guard")
    w.gem(39, 6, "B080FF", "F0E0FF")
    hilt(w, GOLD, ("FFFFFF", "D8D0E8"), ("6A4AA0", "A880E0", "FFB8E8"), "FF90E0", "FFFFFF")
    return w


def the_dagger_of_many_daggers():                                        # one dagger, and four full little copies of it flying beside it
    w = Weapon(25)
    steel = P("2A3448", "8494B0", "E8F0FC", "FFFFFF")
    fit = P("5A4418", "B08830", "F0D080", "FFF0C0")
    def dagger(x, y, k, part, glow=None, th=1.0):
        w.blade([(x, y), (x, y + 26 * k), (x, y + 58 * k)], pts((0, 4.2 * k), (.65, 4.6 * k), (1, 0)), edge="ab", th=1.7 * th, seg=10, pal=steel, hamon=1.4, glow=glow, part=part)
        w.blade([(x - 9 * k, y + 1), (x, y - 1), (x + 9 * k, y + 1)], pts((0, .8 * k), (.5, 2.6 * k), (1, .8 * k)), edge="", th=2.6 * th, seg=8, pal=fit, hamon=0, part=part)
        if part != "blade":
            w.blade([(x, y - 16 * k), (x, y - 1)], pts((0, 2.2 * k), (1, 2.2 * k)), edge="", th=2.2 * th, seg=3, pal=P("10162A", "24304E", "4A5C90", "6A7CB0"), hamon=0, part=part)
            w.gem(y - 18 * k, 5 * k, "60A8FF", "E0F0FF", x=x, part=part)
    dagger(0, 40, 1.08, "blade", th=1.1)
    for x, y, k in ((-11.5, 56, .5), (11.5, 56, .5), (-17, 40, .4), (17, 40, .4)):
        dagger(x, y, k, "copy", glow="60A8FF", th=.8)
    w.gem(39, 6, "60A8FF", "E0F0FF")
    hilt(w, GOLD, ("D8D0C0", "A89C88"), ("0E1220", "1E2A48", "4A5C90"), "60A8FF", "E0F0FF")
    return w


def horn_cone(w, y0, y1, R, sides=16, rings=24):
    """A round, tapering, twisted horn: the colours blend into each other along the spiral."""
    import colorsys
    H, Wd = 96, 64
    tex, glow = np.zeros((H, Wd, 4)), np.zeros((H, Wd, 4))
    for r in range(H):
        for c in range(Wd):
            v, a = r / H, c / Wd
            groove = (a * 2 + v * 7) % 1                                   # the spiral groove
            light = .80 if groove < .14 else 1.0 if groove < .6 else .93
            sat = .42 if groove > .14 else .55
            rgb_ = colorsys.hsv_to_rgb((v * 1.15 + a * .35 + .83) % 1, sat * (1 - .5 * v ** 3), light)
            tex[r, c] = [*(255 * x for x in rgb_), 255]; glow[r, c] = [*(255 * x for x in rgb_), 45]
    at = w.alloc(tex, glow)

    def point(j, i):
        t = j / rings; a = 2 * math.pi * i / sides
        r = R * (1 - t) ** .85 * (1 + .16 * math.sin(2 * a + t * 7 * 2 * math.pi)) + .15
        return np.array((r * math.cos(a), y0 + (y1 - y0) * t, r * math.sin(a)))
    for j in range(rings):
        for i in range(sides):
            p = [point(j, i), point(j, i + 1), point(j + 1, i + 1), point(j + 1, i)]
            uv = [(at[0] + Wd * i / sides + .02, at[1] + H * j / rings + .02), (at[0] + Wd * (i + 1) / sides - .02, at[1] + H * j / rings + .02),
                  (at[0] + Wd * (i + 1) / sides - .02, at[1] + H * (j + 1) / rings - .02), (at[0] + Wd * i / sides + .02, at[1] + H * (j + 1) / rings - .02)]
            mid = sum(p) / 4
            w.quad("horn", p, uv, np.array((mid[0], 0, mid[2])), 0)


def stick_(w, x, y, size, rows, colours):
    img = sprite(rows, colours); h, n = img.shape[:2]; at = w.alloc(img, glow_of(img, lambda a: a[..., 3] > 0, "FF90E0", 90))
    for side in (1, -1):
        q = [np.array((x + size / 2 * sx, y + size / 2 * sy, .3 * side)) for sx, sy in ((-1, 1), (1, 1), (1, -1), (-1, -1))]
        w.quad("spark", q, w.rect(at, n, h), np.array((0, 0, side)), 0)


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
