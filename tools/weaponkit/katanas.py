"""Every katana from one recipe + one spec each.   python -B katanas.py <out dir>   (previews only)

Left out on purpose: shishou_form_katana and vassal_katana (the owner has not said which is "the Shinso one"); white tiger, siderite and
void origin already have their own remakes (docs/owner/art/follower_rework/weapons/katanas)."""
import math, os, sys
import numpy as np
from kit import ROOT, Weapon, export, sprite, glow_of, is_, rgb
import view as V
import audit as A
from build_katanas import tsuba_of
from samples import pal, con, pts, stars

GUARDS = {  # hole(i, j) on a 17 px disc, lobes
    "ring": (lambda i, j: 4.2 <= math.hypot(i, j) < 6.4 and abs(abs(i) - abs(j)) > 1, 0),
    "claws": (lambda i, j: 4 <= abs(j) <= 6 and (i * (1 if j > 0 else -1) + abs(j)) in (2, 5, 8), 0),
    "mokko": (lambda i, j: abs(i) + abs(abs(j) - 5) <= 1, .45),
    "petals": (lambda i, j: (abs(abs(i) - 4) + abs(abs(j) - 4)) <= 1, 1.1),
    "bars": (lambda i, j: abs(i) in (3, 4) and abs(j) <= 4, 0),
    "plain": (lambda i, j: False, 0),
}


def K(steel, glow, aura, ito, same=("E9E4DA", "BDB6A8"), fit="D9A93F", dark="2A2E3C", guard="ring", hamon=2.0, wave=1.0, mote=None, motes=7, **extra):
    return dict(steel=steel, glow=glow, aura=aura, ito=ito, same=same, fit=fit, dark=dark, guard=guard, hamon=hamon, wave=wave, mote=mote or (glow or "FFFFFF", "FFFFFF"), motes=motes, **extra)


def metal(c):
    v = rgb(c); h = lambda a: "%02X%02X%02X" % tuple(int(max(0, min(255, x))) for x in a)
    return c, h(v + (255 - v) * .55), h(v * .5)


SPEC = {
    "demon_slasher_katana": K(("0B0508", "1E0A10", "8A1C28", "FF8A78"), "C01822", "800010", ("14070A", "4A0F18", "9A2A30"), guard="bars", hamon=1.7, mote=("C8102E", "FF8A78")),
    "miasma_infused_katana": K(("4A4458", "A9A6B8", "EDEAF6", "FFFFFF"), "9A4CFF", "3A0C70", ("3A3D46", "6A6E7A", "C9CCD6"), dark="1E1A2A", fit="8A8F9C", guard="mokko", marks="7A2AD0"),
    "bloodbound_katana": K(("12040A", "3A0712", "C0182C", "FF6A6A"), "FF2038", "70000C", ("1A0508", "5A0A14", "B01A2A"), fit="7A1C24", guard="claws", wave=1.6, cord=("8A0F1C", "FF4A5A")),
    "hakurou_school_practice_katana": K(("566070", "B4BCC8", "E8EDF4", "FFFFFF"), "B8D8FF", "4A6890", ("14161E", "2A2E3C", "5A6076"), fit="3A3E4A", guard="plain", hamon=1.6, motes=0),
    "selection_hopefuls_bokken": K(("3E2410", "8A5A2E", "C08A4E", "D8A868"), None, None, ("4A2C14", "8A6238", "C8A070"), same=("D8C098", "B89A70"), fit="6A4420", dark="3A2410", guard="plain", hamon=0, motes=0, wood=True),
    "katana_of_carnage": K(("4A3A3E", "B0A4A8", "F2E0E2", "FFFFFF"), "FF7A8A", "7A1828", ("3A0C10", "7A1C22", "C04048"), fit="8A8088", guard="bars", wave=1.9, marks="8A1420", cord=("7A1018", "FF8A90")),
    "katana_of_the_crimson_shogun": K(("5A5260", "C3C0CC", "FFFFFF", "FFFFFF"), "FFC860", "8A2A10", ("2A0608", "8A1018", "D04040"), fit="E0B040", dark="5A0C10", guard="petals"),
    "shadowsteel_katana": K(("06040C", "171028", "6A3AC0", "D6B8FF"), "9A50FF", "3A0A8A", ("0C0816", "2A1A4A", "6A48A8"), same=("5A4880", "3C2E5C"), fit="6A48A8", dark="120C22", guard="ring", wave=1.5),
    "corpse_eater": K(("0C1008", "2A3020", "8A9070", "F0C8B8"), "FF8A70", "4A1810", ("1A1812", "3A362A", "7A7458"), same=("D8D0B8", "A8A088"), fit="8A7C60", dark="201C14", guard="claws", wave=1.8, teeth="D8CFA8", eye=True),
    "ilmare_gin_the_starlight_silver": K(("060A20", "141E4A", "8AA0E0", "FFFFFF"), "B8CCFF", "2A40B0", ("0E1430", "26346A", "7A8CC8"), same=("E8ECF8", "B8C0D8"), fit="C3CEE8", guard="petals", stars="BFD0FF", motes=9),
    "dragon_tooth_blade_red": K(("7A6A58", "D8CCB8", "FFF6E8", "FFFFFF"), "FF5A38", "90180A", ("3A0A06", "8A1C10", "D8503A"), fit="B89058", guard="claws", cord=("D8CCB8", "FFFFFF")),
    "wavebreaker": K(("063A44", "14707E", "7AD8E0", "E8FFFF"), "5AF0FF", "0A6A9A", ("06303A", "14606E", "6AC8D4"), same=("D8F4F4", "A0CCD0"), fit="B8D8E0", guard="ring", wave=2.4, cord=("14606E", "BFF8FF")),
    "kusanagi_the_grass_cutter": K(("2A4A34", "6A9A78", "D0F0D8", "FFFFFF"), "8AFFB0", "1E7A48", ("0E2A18", "2A6A40", "8AC8A0"), fit="E8D060", guard="petals", wave=1.8, cord=("1E6A38", "9AF0B8"), knobs=True, long=True),
    "hellblaze_the_demon_sin": K(("0A0204", "24060A", "B01810", "FF9060"), "FF4418", "A01000", ("0A0506", "40080A", "A8181C"), fit="5A1416", dark="0E0608", guard="claws", wave=2.2, cord=("5A0A0A", "FF6030"), flame=True),
    "soul_eater_katana": K(("08201E", "144440", "6AD8CC", "E8FFFC"), "70FFF0", "0A8A80", ("0E2A28", "2A5A56", "8AC8C0"), same=("D0E0D8", "9AB0A8"), fit="7A9A90", guard="ring", teeth="BFE8E0", plume=("70FFF0", "D8A8FF"), long=True),
    "sakura_stone_katana": K(("8A5A6E", "D8A8BC", "FFE4EE", "FFFFFF"), "FF9AC8", "C0407A", ("5A1830", "A84A68", "F0A8C0"), fit="D8B0A0", dark="4A1C30", guard="petals", cord=("B8B0B4", "FFC8E0"), blossoms="FFB0D0", long=True),
    "wind_king_katana": K(("1E5A50", "7AB8AC", "E0FFF6", "FFFFFF"), "7AFFD8", "0E9A78", ("0E3A30", "2A7A66", "A0E0CC"), same=("E8F4EC", "B8D0C4"), fit="D8B850", guard="mokko", wave=1.7, plume=("B8FFE8", "7AB8AC"), long=True),
}
ID = {"soul_eater_katana": "vassal_katana__soul_eater_katana", "sakura_stone_katana": "vassal_katana__sakura_stone_katana", "wind_king_katana": "legendary_sword__wind_king_katana"}


def marks(colour, glow, step):
    def lore(a, g, R):
        h, n = a.shape[:2]
        for c in range(8, n - 16, step):
            r = R.randrange(1, max(2, h - 3))
            for k in range(R.choice((3, 5, 6))):
                y = min(h - 1, r + (k > 2))
                a[y, c + k, :3] = rgb(colour); g[y, c + k] = [*rgb(glow), 150]
    return lore


def grain_lore(a, g, R):                                                 # bokken: wood grain instead of a temper line
    h, n = a.shape[:2]
    for c in range(n):
        for r in (int(2 + 1.4 * math.sin(c * .07)), int(5 + math.sin(c * .11 + 2))):
            if 0 <= r < h: a[r, c, :3] = a[r, c, :3] * .72


# ---------------------------------------------------------------- one silhouette per katana (-x cutting edge, the tip sweeps to +x)
BASE = [(0, 56), (.2, 90), (2.2, 135), (5.6, 172), (9.5, 200)]
WA, WB = pts((0, 4), (.86, 3.5), (1, 0)), pts((0, 3.4), (.92, 3), (1, .2))


def chips(f, at, depth=3.2, size=.022):
    """Bites out of an edge: at u the width drops and climbs back unevenly, like a broken tooth of steel."""
    def g(u):
        v = f(u)
        for k, c in enumerate(at):
            d = (u - c) / (size * (1.5 if k % 3 == 0 else 1))
            if -1 < d < 1: v -= depth * (.7 + .3 * (k % 2)) * (1 - (d if d > 0 else -d * .35))
        return max(v, .15 if u > .98 else .7)
    return g


def saw(f, n, depth, lo=.08, hi=.88):
    return lambda u: max(.2, f(u) - (depth * ((u * n) % 1) if lo < u < hi else 0))


def shape(key):
    """(path, edge width, spine width, extra blade options)"""
    path, wa, wb, kw = BASE, WA, WB, {}
    if key == "miasma_infused_katana":                                    # flame-wave: the whole blade ripples
        path = [(x + 3.2 * math.sin((y - 56) / 11) * min(1, (y - 56) / 25) * min(1, (204 - y) / 20), y) for x, y in ((float(np.interp(v, [q[1] for q in BASE], [q[0] for q in BASE])), v) for v in range(56, 204, 4))]
        kw = dict(seg=46)
    elif key == "bloodbound_katana":                                      # saw-toothed edge
        wa, kw = saw(pts((0, 6), (.86, 6), (1, 0)), 13, 4.6), dict(seg=80, hamon=1.2)
    elif key == "hakurou_school_practice_katana":                         # a used school blade: short, straight, blunt, two nicks
        path, wa, wb, kw = [(0, 56), (.3, 100), (1.6, 150), (3, 182)], chips(pts((0, 3.6), (.96, 3.4), (1, 2.6)), (.45, .71), 2), pts((0, 3), (.96, 3), (1, 2)), dict(seg=50)
    elif key == "selection_hopefuls_bokken":                              # thick round wood, rounded end
        wa = wb = pts((0, 4.4), (.93, 4.2), (1, 1.6))
        kw = dict(th=3.6)
    elif key == "katana_of_carnage":                                      # butcher's cleaver: narrow root, huge chopping head, broken edge
        path = [(0, 56), (.1, 100), (1.5, 150), (3, 196)]
        wa = chips(pts((0, 3.5), (.3, 4.5), (.6, 8), (.84, 13), (.93, 12), (1, 1)), (.38, .52, .66, .8), 4.6, .03)
        wb, kw = pts((0, 3.4), (.82, 4), (1, 6)), dict(seg=70)
    elif key == "katana_of_the_crimson_shogun":                           # great sword: long broad point
        path = [(0, 56), (.4, 95), (3.5, 142), (9, 180), (17, 214)]
        wa, wb = pts((0, 5), (.72, 4.6), (.8, 7.4), (1, 0)), pts((0, 3.6), (.75, 3.4), (.82, 1.8), (1, .4))
        kw = dict(seg=30)
    elif key == "shadowsteel_katana":                                     # bendy: a thin whip blade that snakes
        path = [(0, 56), (0, 76), (-9, 100), (8, 128), (-8, 156), (10, 182), (4, 205), (17, 214)]
        wa, wb, kw = pts((0, 4), (.5, 3.2), (.9, 2.6), (1, 0)), pts((0, 3), (.9, 2), (1, .2)), dict(seg=64, hamon=1.2)
    elif key == "corpse_eater":                                           # a hooked beak of a point
        path = [(0, 56), (.2, 95), (2, 140), (6, 175), (8, 192), (4, 205), (-6, 207), (-10, 197)]
        wa, wb, kw = chips(pts((0, 4.6), (.7, 5), (1, 0)), (.3, .5), 2.6), pts((0, 3.6), (.8, 3.4), (1, .2)), dict(seg=50)
    elif key == "ilmare_gin_the_starlight_silver":                        # needle: a thin shaft ending in a star point
        path = [(0, 56), (0, 120), (1, 170), (2.5, 204)]
        wa = wb = pts((0, 3), (.14, 1.2), (.78, 1.1), (.88, 5), (1, 0))
        kw = dict(seg=40, hamon=.8, edge="ab")
    elif key == "dragon_tooth_blade_red":                                 # a fang: heavy root, hard curve, needle end
        path = [(0, 56), (-2, 92), (1, 130), (11, 165), (27, 193)]
        wa, wb, kw = pts((0, 7.5), (.3, 7), (.7, 4), (1, 0)), pts((0, 4.5), (.5, 3), (1, .2)), dict(seg=36, th=3)
    elif key == "wavebreaker":                                            # the edge swells in breakers
        wa = lambda u: (4 + 3.6 * abs(math.sin(u * math.pi * 4.5)) ** .5 * min(1, (1 - u) * 5)) * min(1, (1 - u) * 7)
        kw = dict(seg=54)
    elif key == "kusanagi_the_grass_cutter":                              # leaf blade, double edged
        path = [(0, 56), (0, 110), (1, 165), (4, 214)]
        wa = wb = pts((0, 3), (.2, 2.6), (.62, 6.8), (.82, 5.4), (1, 0))
        kw = dict(seg=36, edge="ab")
    elif key == "hellblaze_the_demon_sin":                                # black blade that burns: ragged flame edge
        wa = lambda u: (4.2 + (4.5 * (1 - (u * 7) % 1) if .1 < u < .86 else 0)) * min(1, (1 - u) * 7)
        kw = dict(seg=70, hamon=1.6)
    elif key == "soul_eater_katana":                                      # reaper tip: the point hooks back over the spine
        path = [(0, 56), (.2, 95), (2, 140), (4, 175), (3, 196), (-5, 209), (-19, 208), (-27, 195)]
        wa, wb, kw = pts((0, 4), (.55, 4), (.74, 8.5), (1, 0)), pts((0, 3.4), (.8, 3), (1, .2)), dict(seg=50)
    elif key == "sakura_stone_katana":                                    # chipped stone
        wa = chips(pts((0, 5), (.86, 4.6), (1, 0)), (.18, .29, .47, .55, .72, .9), 2.8)
        wb, kw = chips(pts((0, 3.6), (.92, 3.2), (1, .2)), (.36, .64, .8), 1.8), dict(seg=70, th=2.4)
    elif key == "wind_king_katana":                                       # long and slender, the point split in two
        path = [(0, 56), (.3, 100), (3, 150), (8, 190), (13, 218)]
        wa, wb, kw = pts((0, 3.6), (.8, 3), (1, 0)), pts((0, 3), (.9, 2.4), (1, .2)), dict(seg=30)
    return path, wa, wb, kw


def extras(w, key, S, path):
    """The one thing only this katana has."""
    X = lambda y: float(np.interp(y, [p[1] for p in path], [p[0] for p in path]))
    steel = pal(*S["steel"])

    def spur(pt, ws, col=steel, part="spur", glow=None, th=.9, seg=6):
        w.blade(pt, pts((0, ws), (1, 0)), edge="a", th=th, seg=seg, pal=col, hamon=.8, glow=glow or S["glow"], part=part)

    if key == "katana_of_the_crimson_shogun":                             # twin crest horns at the root
        gold = pal(*metal(S["fit"]), "FFFFFF")
        spur([(3, 57), (10, 64), (11, 76), (7, 88)], 2.6, gold, "crest", "FFD060")
        spur([(-3, 57), (-9, 62), (-10, 70)], 2.2, gold, "crest", "FFD060")
    elif key == "corpse_eater":
        for y in range(92, 178, 17):
            spur([(X(y) - .5, y), (X(y) + 6, y + 2), (X(y) + 8, y + 9)], 2.4, pal(S["steel"][0], S["teeth"], "FFFFFF", "FFFFFF"), "tooth")
    elif key == "dragon_tooth_blade_red":                                 # horn spikes on the root of the spine
        for k, y in enumerate((68, 86, 105)):
            spur([(X(y), y), (X(y) + 8 - k, y + 5), (X(y) + 10 - k, y + 14 - k)], 3 - .5 * k)
    elif key == "wavebreaker":                                            # one curling wave at the root
        spur([(2, 66), (10, 76), (13, 88), (9, 96), (5, 91)], 3.4, seg=9)
    elif key == "hellblaze_the_demon_sin":                                # flames licking off the spine
        for k, y in enumerate((74, 104, 134, 162)):
            spur([(X(y) - 1, y), (X(y) + 7, y + 8), (X(y) + 6, y + 17), (X(y) + 11, y + 26)], 3.4 - .4 * k, pal("2A0606", "8A1408", "FF6A20", "FFE090"), "flame", "FF7A20", seg=8)
    elif key == "sakura_stone_katana":                                    # a flowering branch wound up the blade
        br = [(X(y) + 6.5 * math.sin((y - 58) / 13), y) for y in range(58, 172, 6)]
        w.blade(br, pts((0, 1.3), (1, .5)), edge="", th=1.4, seg=30, z=1.6, pal=pal("2A1410", "5A3428", "8A5A48", "8A5A48"), hamon=0, part="branch")
        for x, y in br[2::3]:
            w.gem(y, 5, S["blossoms"], "FFFFFF", x=x, part="blossom", glow=False)
    elif key == "wind_king_katana":                                       # the second point and two wind fins
        spur([(X(178) - 1, 178), (X(190) - 6, 192), (X(214) - 6, 214)], 2.4, seg=9)
        for s_, ln in ((1, 30), (-1, 22)):
            spur([(2 * s_, 58), (10 * s_, 64), (13 * s_, 62 + ln)], 3, pal("1E5A50", "7AB8AC", "E0FFF6", "FFFFFF"), "fin")
    elif key == "miasma_infused_katana":                                  # smoke tendrils off the guard
        for s_ in (1, -1):
            w.blade([(3 * s_, 58), (10 * s_, 68), (6 * s_, 80), (13 * s_, 94)], pts((0, 2), (1, 0)), edge="", th=.5, seg=8, pal=pal("2A0C50", "6A2AB0", "C090FF", "C090FF"), glow=S["glow"], hamon=0, part="smoke")
    elif key == "bloodbound_katana":                                      # drops falling from the teeth
        for y in (86, 118, 150):
            w.gem(y - 8, 3.4, "C0101C", "FF8A8A", x=X(y) - 11, part="drop")
    elif key == "selection_hopefuls_bokken":                              # cloth tied round the root
        for y in (60, 66, 72):
            w.band(y, 3.6, 10.4, metal("D8CCB0"), part="cloth", d=8, x=X(y))


def katana(key, S):
    w = Weapon(len(S["ito"][1]) + int(S["wave"] * 10))
    path, wa, wb, kw = shape(key)
    lore = grain_lore if S.get("wood") else marks(S["marks"], S["glow"], 17) if S.get("marks") else stars(S["stars"], "FFFFFF", 11) if S.get("stars") else None
    kw = {"edge": "" if S.get("wood") else "a", "hamon": S["hamon"] * (.8 + .2 * S["wave"]), **kw}
    w.blade(path, wa, wb, pal=pal(*S["steel"]), glow=S["glow"], aura=S["aura"], motes=S["motes"], mote=sprite(["cW", "Wc"], {"c": S["mote"][0], "W": S["mote"][1]}), lore=lore, **kw)
    extras(w, key, S, path)
    fit = metal(S["fit"]); dk = metal(S["dark"])
    w.band(52, 6, 9.5, fit, d=4.5, x=0); w.band(46, 3, 10, dk, d=7)
    hole, lobes = GUARDS[S["guard"]]
    img = tsuba_of(hole, fit[1], S["dark"], fit[2], S["fit"], lobes)
    w.plate("tsuba", img, 1.8, lambda p: np.array([p[0], 50.5 + p[2], p[1]]), glow_of(img, is_(S["fit"]), S["glow"], 90) if S["glow"] else None)
    w.band(42, 4, 10, dk, d=7.5); w.band(1, 5, 10.5, dk, d=8); w.band(0, 1.4, 7.5, fit, d=5.5)
    w.grip(6, 42, 8.8, S["same"], S["ito"])
    for s, y in ((1, 27), (-1, 20)):
        w.gem(y, 2.4, S["fit"], fit[1], x=s * 1.2, part="menuki", glow=False)
    if S.get("knobs"):
        for x in (-11, 11): w.gem(50.5, 5, "E8D060", "FFF4B0", x=x, part="knob", glow=False)
        w.gem(-1, 6, "F4FFF8", "FFFFFF", part="stone")
    if S.get("eye"): w.gem(72, 5.5, "FFB060", "FFFFFF", part="eye")
    if S.get("cord"):
        c, hi = S["cord"]
        w.blade([(0, 1), (-7, -5), (-6, -14), (-12, -22)], con(.9), edge="", th=.9, seg=7, pal=pal(c, c, hi, hi), hamon=0, part="cord")
        w.gem(-24, 4.5, c, hi, x=-12.5, part="bead", glow=False)
        if S.get("blossoms"):
            for x, y in ((-8, -8), (-7, -17), (-14, -27), (-4, -3)):
                w.gem(y, 4.5, S["blossoms"], "FFFFFF", x=x, part="blossom", glow=False)
    if S.get("plume"):
        a, b = S["plume"]
        for dx, ln, col in ((-7, 24, a), (0, 30, b), (7, 22, a)):
            w.blade([(0, 0), (dx * .5, -ln * .5), (dx, -ln)], pts((0, 1), (.4, 2.6), (1, 0)), edge="", th=.6, seg=5, pal=pal(col, col, "FFFFFF", "FFFFFF"), glow=col, hamon=0, part="plume")
    return w


def old_of(i):
    mesh, skin, js, _ = A.LIST[i]
    return mesh, skin, js


def main(out):
    models = os.path.join(out, "models")
    from compare import hand
    wide, held = [], []
    for key, S in SPEC.items():
        i = ID.get(key, key)
        mesh, skin, js = old_of(i)
        old = V.load(mesh); grip = V.grip_of(old, "katana")
        sc = V.gl.read_display(A.display(js), "thirdperson_righthand")[2]
        blocks = 1.75 if S.get("long") else 1.57                          # blade + hilt in the hand, as the plain katanas are today
        if key == "demon_slasher_katana":
            n = os.path.join(out, "..", "relics_samples", "models", i)
        else:
            export(katana(key, S), i, models, old, grip, 24, 200, length=blocks / (old["place"][3] * sc))
            n = os.path.join(models, i)
        new = V.load(n + ".txt")
        sp = 2.25
        wide.append([V.label(A.side(old, skin, sc, 620, 170, sp, bg=V.DARK), "NOW  " + key), V.label(A.side(new, n, sc, 620, 170, sp, bg=V.DARK), "NEW  " + key, "%d quads" % len(new["quads"][0]))])
        held.append(V.label(hand(new, n, js, 310, 330, yaw=40, fov=34), key))
        print(key, len(new["quads"][0]), flush=True)
    V.grid(wide[:9]).save(os.path.join(out, "katanas_1.png"), optimize=True)
    V.grid(wide[9:]).save(os.path.join(out, "katanas_2.png"), optimize=True)
    V.grid([held[k:k + 6] for k in range(0, len(held), 6)]).save(os.path.join(out, "katanas_in_hand.png"), optimize=True)


if __name__ == "__main__":
    main(sys.argv[1])
