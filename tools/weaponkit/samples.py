"""Eight sample recipes + their before/after sheets.   python -B samples.py <out dir>   (needs bpy, numpy, pillow, numba)"""
import math, os, sys
import numpy as np
from kit import ROOT, Weapon, export, sprite, glow_of, is_, rgb
import view as V
import audit as A

con = lambda w: (lambda u: w)
pts = lambda *kv: (lambda u: float(np.interp(u, [k for k, _ in kv], [v for _, v in kv])))


def stars(col, hi, every=17):
    def lore(a, g, R):
        h, n = a.shape[:2]
        for c in range(9, n - 12, every):
            r = h // 2 + (c // every) % 2
            for dx, dr in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
                if 0 <= r + dr < h:
                    a[r + dr, c + dx, :3] = rgb(hi if dx == dr == 0 else col); g[r + dr, c + dx] = [*rgb(col), 220]
    return lore


def fuller(col, hi):
    def lore(a, g, R):
        h, n = a.shape[:2]
        for c in range(6, int(n * .8)):
            for r in (h // 2 - 1, h // 2):
                a[r, c, :3] = rgb(hi if c % 22 < 11 else col); g[r, c] = [*rgb(col), 230]
    return lore


def pal(dark, body, light, edge): return dict(dark=dark, body=body, light=light, edge=edge)


GOLD, SILVER, IRON = ("D9A93F", "FFE9A0", "8A5F1C"), ("9FB0CC", "F2F8FF", "5A6884"), ("3A3F52", "8B94A6", "1B1E29")


def demon_slasher_katana():
    w = Weapon(3)
    w.blade([(0, 56), (.2, 90), (2.2, 135), (5.6, 172), (9.5, 200)], pts((0, 4), (.86, 3.5), (1, 0)), pts((0, 3.4), (.92, 3), (1, .2)), pal=pal("0B0508", "1E0A10", "8A1C28", "FF8A78"),
            hamon=1.7, glow="C01822", aura="800010", motes=7, mote=sprite(["cW", "Wc"], {"c": "C8102E", "W": "FF8A78"}))
    w.band(48, 8, 9.5, GOLD, d=4.5); w.band(45, 3, 18, IRON, d=12); w.band(1, 4, 11, IRON, d=8)
    w.grip(5, 45, 9, ("E9DCD4", "B7A49C"), ("14070A", "4A0F18", "9A2A30"))
    return w, 200, 25


def severing_greatsword():
    w = Weapon(4)
    w.blade([(0, 62), (0, 150), (0, 238)], pts((0, 12), (.08, 14), (.8, 12), (.9, 9), (1, 0)), edge="ab", th=2.6, seg=12, pal=pal("2C3242", "8E99AE", "F4FAFF", "FFFFFF"),
            hamon=3.0, glow="49B8FF", aura="1E5BFF", motes=10, lore=fuller("2E8BFF", "BFE8FF"))
    w.blade([(-30, 58), (-16, 55), (0, 57), (16, 55), (30, 58)], pts((0, 0), (.15, 4), (.5, 6), (.85, 4), (1, 0)), edge="", th=3.2, seg=8, pal=pal("7A5418", "D9A93F", "FFE9A0", "FFF6D0"), part="guard")
    w.gem(57, 9, "35B4FF", "E8FBFF"); w.pole(10, 54, 7.5, "5A3A20", "8A5F33", "3A2414"); w.grip(12, 50, 9, ("6B4A2E", "54391F"), ("1F1209", "4A2E17", "8A5C30"))
    w.band(50, 6, 11, GOLD, d=9); w.band(6, 6, 11, GOLD, d=9); w.gem(5, 8, "35B4FF", "E8FBFF")
    return w, 240, 30


def magic_tool_spear():
    w = Weapon(5)
    w.pole(5, 178, 5.5, "5B3B22", "8C6239", "3B2413")
    w.blade([(0, 186), (0, 210), (0, 240)], pts((0, 3), (.3, 10), (.55, 8), (1, 0)), edge="ab", th=2.2, seg=10, pal=pal("0F4C63", "39C9E0", "D8FBFF", "FFFFFF"),
            hamon=2.4, glow="6FF0FF", aura="1B9BD0", motes=6)
    for s in (1, -1):
        w.blade([(s * 3, 180), (s * 9, 184), (s * 11, 194)], pts((0, 2.6), (1, 0)), edge="", seg=4, th=1.2, pal=pal("5A6884", "9FB0CC", "F2F8FF", "FFFFFF"), part="wing")
    w.band(174, 12, 9, SILVER); w.band(166, 4, 7.5, SILVER); w.gem(180, 7, "4FE8FF", "FFFFFF")
    w.grip(60, 100, 7, ("8C6239", "5B3B22"), ("0F3A48", "1F7F95", "8FE8F5")); w.band(1, 8, 8.5, SILVER)
    return w, 240, None


def leviathan_axe():
    w = Weapon(6)
    w.pole(5, 128, 7, "1F3346", "3E6385", "101C28")
    w.grip(8, 52, 8.6, ("9FB8CC", "7590A8"), ("0B1622", "1B3550", "4E7FA8"))
    w.blade([(-22, 88), (-22, 119), (-22, 150)], pts((0, 0), (.1, 10), (.3, 16), (.5, 18), (.7, 16), (.9, 10), (1, 0)), pts((0, 0), (.1, 2), (.26, 7), (.38, 20), (.62, 20), (.74, 7), (.9, 2), (1, 0)),
            pal=pal("17374C", "4F7F9C", "BFE9F5", "FFFFFF"), hamon=3.2, glow="8FF4FF", aura="2A8FE0", motes=7, th=2.2, seg=20, part="head", lore=stars("8FF4FF", "FFFFFF", 14))
    w.blade([(4, 120), (16, 122), (27, 118)], pts((0, 7), (1, 1.5)), edge="", th=3, seg=4, pal=pal("17374C", "4F7F9C", "BFE9F5", "FFFFFF"), part="poll")
    w.band(107, 26, 11, ("35566E", "8FB8D0", "1B3346"), d=10); w.gem(120, 7, "8FF4FF", "FFFFFF", x=0)
    for y in (58, 102): w.band(y, 3, 9, SILVER)
    w.band(0, 7, 10, SILVER)
    return w, 140, 28


def calamity_scythe():
    w = Weapon(8)
    w.pole(6, 196, 5.5, "241238", "4A2A70", "130820")
    w.blade([(3, 188), (-24, 200), (-56, 193), (-80, 168), (-88, 132)], pts((0, 9), (.35, 13), (.75, 9), (1, 0)), pts((0, 7), (.4, 6), (1, 0)), th=2.0, seg=18,
            pal=pal("12061F", "4A1F78", "C79BFF", "F3E6FF"), hamon=3.2, glow="B45CFF", aura="5A18C0", motes=9, lore=stars("B45CFF", "F3E6FF", 24))
    w.blade([(3, 190), (13, 195), (25, 190)], pts((0, 4), (1, 0)), edge="", seg=5, pal=pal("12061F", "4A1F78", "C79BFF", "F3E6FF"), part="spur")
    w.gem(188, 11, "B45CFF", "F3E6FF"); w.band(178, 4, 8.5, SILVER); w.band(120, 3, 7.5, SILVER)
    for y in (50, 92): w.grip(y, y + 26, 7, ("D9CFC0", "A99C8A"), ("14081F", "341552", "7A3FB0"))
    w.band(0, 7, 8, ("CFC6B4", "FFF8E8", "7C715E"))
    return w, 210, None


def silver_eagles_galewing_bow(string_side, wing=True, pull=0.0):
    w = Weapon(9)
    s = string_side                                                      # +1 / -1: the x side the old string is on
    X = lambda x: -s * x
    wood = pal("5A6884", "C3CEE0", "FFFFFF", "FFFFFF")
    for up in (1, -1):
        Y = lambda y: 75 + up * y
        bend = lambda x, y: (X(x - 9 * pull * (y / 75) ** 2), Y(y))          # drawing bends the tips toward the string
        limb = [bend(x, y) for x, y in ((4, 8), (7, 28), (2, 50), (-9, 66), (-13, 75))]
        w.blade(limb, pts((0, 4.2), (.7, 2.8), (1, .6)), edge="", th=2.4, seg=10, pal=wood, glow="BFF4FF", hamon=0, part="limb")
        if wing:                                                         # one smooth eagle wing along the back of the limb
            w.blade([bend(x, y) for x, y in ((6, 12), (12, 30), (11, 50), (3, 68))], pts((0, 1), (.3, 4.5), (1, 0)), edge="a" if up * s < 0 else "b", th=1.0, seg=10,
                    pal=pal("6A7890", "B8C6DC", "F4FAFF", "FFFFFF"), hamon=1.6, glow="9FE8FF", part="wing")
        w.blade([(X(-13 - 9 * pull), Y(75)), (X(-13 - 20 * pull), Y(-1))], con(.45), edge="", th=.45, seg=2, pal=pal("9FE8FF", "E8FBFF", "FFFFFF", "FFFFFF"), glow="9FE8FF", hamon=0, part="string")
    w.grip(64, 86, 9, ("2E6B58", "1F4A3D"), ("0E2A22", "1F5A48", "59A88A"))
    w.band(60, 5, 11, SILVER); w.band(85, 5, 11, SILVER); w.gem(94, 6, "7FF0C8", "FFFFFF", x=X(5))
    return w, 150, 75


def staff_of_moonlight():
    w = Weapon(10)
    w.pole(10, 168, 6, "26336E", "5A6FBF", "141B40", part="shaft")
    w.blade([(0, 12), (0, 6), (0, 0)], pts((0, 3), (1, 0)), edge="ab", seg=3, pal=pal("5A6884", "B8C6DC", "FFFFFF", "FFFFFF"), part="spike")
    silver = pal("4C5874", "AAB8D4", "FFFFFF", "FFFFFF")
    cy = 214
    horn = [(20.5 * math.cos(t), cy + 20.5 * math.sin(t)) for t in np.radians(np.linspace(-132, 132, 13))]
    w.blade(horn, lambda u: 6.2 * math.sin(math.pi * u) ** .7, edge="b", th=2.4, seg=24, pal=silver, hamon=2.0, glow="CFE0FF", aura="4A6CFF", lore=stars("9FB4FF", "FFFFFF", 15), part="crescent")
    for tip in (horn[0], horn[-1]): w.gem(tip[1], 2.6, "C3CEE8", "FFFFFF", x=tip[0], glow=False)
    w.orb(cy, 11.5, "E4ECFF", "FFFFFF", "9FB4E8")
    w.blade([(12.8 * math.cos(t), cy + 12.8 * math.sin(t)) for t in np.radians(np.linspace(-90, 270, 25))], con(.7), edge="", th=.7, seg=28, pal=silver, hamon=0, glow="CFE0FF", part="ring")
    w.pole(184, 203, 2.2, "AAB8D4", "FFFFFF", "5A6884", part="rod"); w.gem(182, 8, "C3CEE8", "FFFFFF", glow=False)
    w.band(160, 9, 6.5, SILVER); w.band(169, 2, 9, SILVER); w.band(171, 8, 7, SILVER)
    for k in (0, 1):                                                     # the two night ribbons stay
        w.blade([(math.sin(y * .06 + k * 2.2) * 11, y) for y in range(24, 172, 12)], pts((0, 0), (.2, 1.8), (.8, 1.8), (1, 0)), edge="", th=.7, seg=20,
                pal=pal("1B2458", "3A4AA0", "9FB4FF", "FFFFFF"), hamon=0, glow="7A8CFF", part="ribbon", z=(k * 2 - 1) * 4,
                motes=5 if k == 0 else 0, mote=sprite(["..c..", ".cWc.", "cWWWc", ".cWc.", "..c.."], {"c": "7A8CFF", "W": "FFFFFF"}),
                lore=stars("9FB4FF", "FFFFFF", 13))
    w.grip(62, 104, 7.5, ("8FA0D8", "6A7BB8"), ("0F1538", "26336E", "7A8CD8")); w.band(58, 3, 8.5, SILVER); w.band(105, 3, 8.5, SILVER)
    return w, 240, None


def dagger_of_betrayal():
    w = Weapon(11)
    w.blade([(0, 40), (0, 68), (0, 100)], pts((0, 4.5), (.3, 5.5), (.7, 3.5), (1, 0)), edge="ab", th=1.5, seg=10, pal=pal("14040F", "33091F", "8A1E52", "FF9AC0"),
            hamon=1.3, glow="FF3F7F", aura="B01868", motes=5, mote=sprite(["W"], {"W": "FF9AC0"}))
    for k in (0, 1):                                                     # the two coiling vines stay, thinner
        w.blade([(math.sin((y - 38) * .17 + k * math.pi) * 8.5 * (1 - (y - 38) / 80), y) for y in range(38, 93, 6)], pts((0, 1.4), (.6, 1.2), (1, 0)), edge="", th=.7, seg=14,
                pal=pal("5A0F4A", "B0309A", "FF8AE0", "FFFFFF"), hamon=0, glow="FF5AD0", part="vine", z=(k * 2 - 1) * 2.2)
    for s in (1, -1):
        w.blade([(s * 2, 36), (s * 10, 37), (s * 13, 46)], pts((0, 3.2), (1, 0)), edge="", th=1.8, seg=5, pal=pal("7A5418", "D9A93F", "FFE9A0", "FFF6D0"), part="guard")
    w.band(34, 6, 9, GOLD, d=6); w.gem(37, 5.5, "FF3F7F", "FFE0EC"); w.grip(9, 34, 6.6, ("8A5A2E", "603C1C"), ("2A1206", "5A2E12", "C08A3A"))
    w.band(5, 4, 8, GOLD, d=6); w.gem(3, 5, "FF3F7F", "FFE0EC")
    return w, 100, 21


# id -> (recipe, grip class)
SAMPLES = {"demon_slasher_katana": "katana", "severing_greatsword": "greatsword", "magic_tool_spear": "spear", "leviathan_axe": "axe", "calamity_scythe": "scythe",
           "silver_eagles_galewing_bow": "bow", "staff_of_moonlight": "staff", "dagger_of_betrayal": "dagger"}


def old_of(i):
    return os.path.join(V.A, "weapon_meshes", i + ".txt"), os.path.join(V.A, "textures/entity/weapon", i)


def main(out):
    models = os.path.join(out, "models")
    from compare import hand
    wide, held = [], []
    for i, cls in SAMPLES.items():
        mesh, skin = old_of(i)
        old = V.load(mesh)
        grip = V.grip_of(old, cls)
        ly, P, _, _ = old["quads"]; body = P[ly == 0].reshape(-1, 3); y0, y1 = body[:, 1].min(), body[:, 1].max()
        kw = {}
        if cls == "bow":                                                 # keep the string on the side the old one is on
            tips = body[np.abs(body[:, 1] - (y0 + y1) / 2) > .47 * (y1 - y0)]
            kw["string_side"] = 1 if tips[:, 0].mean() > grip[0] else -1
        w, L, grip_px = globals()[i](**kw)
        if grip_px is None:                                              # long hafts: hold the same share of the length as before
            grip_px = (grip[1] - y0) / (y1 - y0) * L
        quads, rows = export(w, i, models, old, grip, grip_px, L)
        if cls == "bow":
            for k, p in enumerate((.35, .7, 1.0), 1):
                export(globals()[i](pull=p, **kw)[0], "%s_pull%d" % (i, k), models, old, grip, grip_px, L)
        new = V.load(os.path.join(models, i + ".txt"))
        disp = A.display(i); sc = V.gl.read_display(disp, "thirdperson_righthand")[2]
        span = lambda m: max(np.ptp(m["quads"][1][..., 1]), np.ptp(m["quads"][1][..., 0]) * 3.4) * m["place"][3] * sc * 1.04
        sp = max(span(old), span(new))
        row = [V.label(A.side(old, skin, sc, 900, 300, sp, bg=V.DARK), "NOW  " + i, "%d quads" % len(old["quads"][0])),
               V.label(A.side(new, os.path.join(models, i), sc, 900, 300, sp, bg=V.DARK), "NEW  " + i, "%d quads" % quads)]
        wide.append(row)
        js = os.path.join(V.A, "models/item", i + ".json")
        held.append([V.label(hand(old, skin, i, 300, 380, yaw=40, fov=34), "NOW " + cls), V.label(hand(new, os.path.join(models, i), i, 300, 380, yaw=40, fov=34), "NEW " + cls)])
        print(i, "quads", quads, "atlas rows", rows, "grip", np.round(grip, 2), flush=True)
    V.grid(wide[:4]).save(os.path.join(out, "samples_1.png"), optimize=True)
    V.grid(wide[4:]).save(os.path.join(out, "samples_2.png"), optimize=True)
    V.grid([sum(held[k:k + 4], []) for k in (0, 4)]).save(os.path.join(out, "samples_in_hand.png"), optimize=True)


if __name__ == "__main__":
    main(sys.argv[1])
