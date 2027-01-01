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
    "sakura": (lambda i, j: any(math.hypot(i - 4.4 * math.cos(k * 1.2566 - 1.5708), j - 4.4 * math.sin(k * 1.2566 - 1.5708)) < 1.6 for k in range(5)), 1.6),
    "yami": (lambda i, j: any(abs(u - 5) + abs(v) <= 1 or (u == 4 and abs(v) == 2) for u, v in ((i, j), (-i, j), (j, i), (-j, i))), 0),
}


def K(steel, glow, aura, ito, same=("E9E4DA", "BDB6A8"), fit="D9A93F", dark="2A2E3C", guard="ring", hamon=2.0, wave=1.0, mote=None, motes=7, **extra):
    return dict(steel=steel, glow=glow, aura=aura, ito=ito, same=same, fit=fit, dark=dark, guard=guard, hamon=hamon, wave=wave, mote=mote or (glow or "FFFFFF", "FFFFFF"), motes=motes, **extra)


def metal(c):
    v = rgb(c); h = lambda a: "%02X%02X%02X" % tuple(int(max(0, min(255, x))) for x in a)
    return c, h(v + (255 - v) * .55), h(v * .5)


SPEC = {
    # Demon Slasher = Yami's katana, one for one from the owner's picture: black wrap over white, gold cap and collar, black openwork guard, dark blade, pale temper line, nothing added
    "demon_slasher_katana": K(("08080A", "1D1D22", "8C8C96", "F0F0F6"), None, None, ("08080A", "17171C", "36363E"), same=("F2F0EA", "C9C5BA"), fit="C9A23A", dark="141416",
                              guard="yami", hamon=2.2, motes=0, tsuba=("3A3A42", "17171B", "101013", "26262C"), long=True),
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
    "hellblaze_the_demon_sin": K(("4A0C08", "7A160C", "E03818", "FFB070"), "FF4418", "A01000", ("0A0506", "40080A", "A8181C"), fit="5A1416", dark="0E0608", guard="claws", wave=2.2, cord=("5A0A0A", "FF6030"), flame=True),
    "soul_eater_katana": K(("08201E", "144440", "6AD8CC", "E8FFFC"), "70FFF0", "0A8A80", ("0E2A28", "2A5A56", "8AC8C0"), same=("D0E0D8", "9AB0A8"), fit="7A9A90", guard="ring", teeth="BFE8E0", plume=("70FFF0", "D8A8FF"), long=True),
    "sakura_stone_katana": K(("4A424E", "8A8090", "F4A8CC", "FFF0F8"), "FF9AC8", "C0407A", ("4A1028", "8A2A50", "D86890"), same=("FFF0F6", "E8C0D4"), fit="E8A8C0", dark="3A1426",
                             guard="sakura", hamon=2.6, motes=5, petals="FFC0DC", tsuba=("FFE0EE", "D86890", "B84A74", "FFB0D0"), long=True),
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


def petals(colour):
    def lore(a, g, R):
        h, n = a.shape[:2]
        for c in range(7, n - 12, 13):
            r = R.randrange(1, max(2, h - 4))
            for dy, dx in ((0, 1), (1, 0), (1, 2), (2, 1), (1, 1)):
                y, x = min(h - 1, r + dy), min(n - 1, c + dx)
                a[y, x, :3] = rgb("FFFFFF" if (dy, dx) == (1, 1) else colour); g[y, x] = [*rgb(colour), 160]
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
    if key == "demon_yami_a": return shape("miasma_infused_katana")
    path, wa, wb, kw = BASE, WA, WB, {}
    if key == "miasma_infused_katana":                                    # flame-wave: the whole blade ripples
        path = [(x + 3.2 * math.sin((y - 56) / 11) * min(1, (y - 56) / 25) * min(1, (204 - y) / 20), y) for x, y in ((float(np.interp(v, [q[1] for q in BASE], [q[0] for q in BASE])), v) for v in range(56, 204, 4))]
        kw = dict(seg=46)
    elif key == "bloodbound_katana":                                      # a few bites out of the edge
        wa, kw = chips(pts((0, 4.6), (.86, 4.2), (1, 0)), (.3, .5, .68, .8), 3.4), dict(seg=60)
    elif key == "hakurou_school_practice_katana":                         # a clean training blade: blunt rounded tip, no temper line
        path, wa, wb, kw = [(0, 56), (.2, 90), (1.8, 135), (4.6, 172), (7, 192)], pts((0, 3.6), (.9, 3.4), (1, 1.4)), pts((0, 3.2), (.9, 3), (1, 1)), dict(seg=30, hamon=0, edge="", aura=None)
    elif key == "selection_hopefuls_bokken":                              # thick round wood, rounded end
        wa = wb = pts((0, 4.4), (.93, 4.2), (1, 1.6))
        kw = dict(th=2.8)
    elif key == "katana_of_carnage":                                      # smooth heavy war blade
        path = [(0, 56), (.2, 95), (2.4, 145), (6, 185), (11, 208)]
        wa, wb, kw = pts((0, 4.6), (.75, 6.4), (1, 0)), pts((0, 4), (.8, 3.6), (1, .4)), dict(seg=30)
    elif key == "katana_of_the_crimson_shogun":                           # great sword: long broad point
        path = [(0, 56), (.4, 95), (3.5, 142), (9, 180), (17, 214)]
        wa, wb = pts((0, 5), (.72, 4.6), (.8, 7.4), (1, 0)), pts((0, 3.6), (.75, 3.4), (.82, 1.8), (1, .4))
        kw = dict(seg=30)
    elif key == "shadowsteel_katana":                                     # one slow shadow ripple
        path, kw = [(0, 56), (-1, 80), (-5, 108), (3.5, 140), (1.5, 170), (6, 188), (13, 204)], dict(seg=44)
    elif key == "corpse_eater":
        wa, kw = chips(WA, (.34, .62), 2), dict(seg=50)
        path = [(0, 56), (.2, 95), (2, 140), (6, 175), (8, 194), (4, 206), (-3, 203)]
    elif key == "ilmare_gin_the_starlight_silver":                        # slender, a star point
        path = [(0, 56), (.2, 100), (2, 150), (6, 204)]
        wa = pts((0, 2.8), (.2, 1.8), (.76, 1.7), (.88, 5.4), (1, 0))
        wb, kw = pts((0, 2.4), (.2, 1.5), (.76, 1.5), (.88, 4.4), (1, 0)), dict(seg=36, edge="ab", th=.7)
    elif key == "dragon_tooth_blade_red":                                 # a little heavier at the root, a fang's curve
        path = [(0, 56), (-1, 92), (1.5, 132), (10, 168), (23, 196)]
        wa, wb, kw = pts((0, 6.2), (.35, 5.4), (.75, 3.2), (1, 0)), pts((0, 3.8), (.7, 3), (1, .2)), dict(seg=24)
    elif key == "wavebreaker":                                            # gentle swells along the edge
        wa = lambda u: (4 + 2.6 * abs(math.sin(u * math.pi * 4.5)) ** .5) * min(1, (1 - u) * 7)
        kw = dict(seg=54)
    elif key == "kusanagi_the_grass_cutter":                              # long, swelling a little like a grass blade
        path = [(0, 56), (.2, 95), (2.4, 145), (6, 185), (11, 214)]
        wa, kw = pts((0, 3.4), (.28, 2.8), (.68, 6.6), (.85, 5), (1, 0)), dict(seg=36)
        wb = pts((0, 3.2), (.28, 2.8), (.68, 4.6), (.9, 3), (1, .2))
    elif key == "hellblaze_the_demon_sin":                                # one solid blade whose two sides lick like flame
        wa = lambda u: (4.4 + (2.6 * (1 - (u * 6) % 1) if .15 < u < .85 else 0)) * min(1, (1 - u) * 7)
        wb = lambda u: (3.8 + (3.2 * ((u * 5) % 1) ** 2 if .12 < u < .84 else 0)) * min(1, (1 - u) * 5) + .2
        kw = dict(seg=70, hamon=2.6)
    elif key == "soul_eater_katana":                                      # broad, swallowed souls in the steel, a bite by the point
        wa = pts((0, 4.6), (.55, 5.6), (.85, 6.4), (1, 0))
        wb, kw = chips(pts((0, 4.6), (.6, 5.4), (.9, 4.6), (1, .2)), (.8, .86), 3.4, .03), dict(seg=50)
    elif key == "wind_king_katana":                                       # long and slender
        path = [(0, 56), (.3, 100), (3, 150), (8, 190), (13, 218)]
        wa, wb, kw = pts((0, 3.6), (.8, 3), (1, 0)), pts((0, 3), (.9, 2.4), (1, .2)), dict(seg=30)
    return path, wa, wb, kw


def extras(w, key, S, path):
    """The one thing only this katana has."""
    if key == "demon_yami_a": key = "miasma_infused_katana"
    X = lambda y: float(np.interp(y, [p[1] for p in path], [p[0] for p in path]))
    steel = pal(*S["steel"])

    def spur(pt, ws, col=steel, part="spur", glow=None, th=.9, seg=6):
        w.blade(pt, pts((0, ws), (1, 0)), edge="a", th=th, seg=seg, pal=col, hamon=.8, glow=glow or S["glow"], part=part)

    if key == "katana_of_the_crimson_shogun":                             # twin crest horns at the root
        gold = pal(*metal(S["fit"]), "FFFFFF")
        spur([(3, 57), (10, 64), (11, 76), (7, 88)], 2.6, gold, "crest", "FFD060")
        spur([(-3, 57), (-9, 62), (-10, 70)], 2.2, gold, "crest", "FFD060")
    elif key == "corpse_eater":                                           # the small spine spikes and the eye it always had
        for y in range(100, 180, 19):
            spur([(X(y) + 1, y), (X(y) + 5, y + 3), (X(y) + 6, y + 8)], 1.6, pal(S["steel"][0], S["teeth"], "FFFFFF", "FFFFFF"), "tooth", seg=3)
    elif key == "dragon_tooth_blade_red":                                 # two teeth on the root
        for k, y in enumerate((68, 90)):
            spur([(X(y), y), (X(y) + 8 - k, y + 5), (X(y) + 9 - k, y + 15)], 3 - .5 * k)
    elif key == "bloodbound_katana":                                      # drops falling from the chips
        for y in (96, 134):
            w.gem(y - 6, 3.2, "C0101C", "FF8A8A", x=X(y) - 9, part="drop")
    elif key == "katana_of_carnage":                                      # the barb that tears on the way out
        spur([(X(178) + 1, 172), (X(178) + 9, 172), (X(178) + 12, 160), (X(178) + 11, 148)], 4.2, seg=9)
    elif key == "hakurou_school_practice_katana":                         # the school's red sash: a wrap at the root, two tails from the pommel
        for y in (58, 63): w.band(y, 3.4, 9.6, metal("B8202A"), part="sash", d=6.5, x=X(y))
        for dx in (-6, -12):
            w.blade([(0, 1), (dx * .6, -10), (dx, -26)], pts((0, 1.6), (.8, 2.4), (1, .6)), edge="", th=.5, seg=6, pal=pal("7A1018", "B8202A", "E05058", "E05058"), hamon=0, part="sash")
    elif key == "wind_king_katana":                                       # split point, short wind fins
        spur([(X(178) - 1, 178), (X(190) - 6, 192), (X(214) - 6, 214)], 2.4, seg=9)
        for s_, ln in ((1, 18), (-1, 14)):
            spur([(2 * s_, 58), (8 * s_, 63), (10 * s_, 62 + ln)], 2.6, pal("1E5A50", "7AB8AC", "E0FFF6", "FFFFFF"), "fin")
    elif key == "sakura_stone_katana":                                    # real blossoms on the steel, a few in the air, one hanging from the pommel
        col = {"c": "FF9CCB", "W": "FFE6F2", "C": "F0609C", "Y": "FFE070"}
        for y, size, dx in ((68, 15, -1), (92, 10, 3), (116, 13, -2), (146, 9, 2), (176, 7, 0)):
            stick(w, X(y) + dx, y, size, BLOSSOM, col)
        for y, size, dx in ((82, 9, -13), (132, 8, 13), (165, 10, -12), (196, 7, 9)):
            stick(w, X(y) + dx, y, size, BLOSSOM, col, z=0.3)
        w.blade([(0, 1), (-4, -4), (-8, -9)], pts((0, .9), (1, .9)), edge="", th=.6, seg=6, pal=pal("8A2A50", "C0407A", "E8A0C0", "E8A0C0"), hamon=0, part="cord")
        stick(w, -10, -13, 12, BLOSSOM, col, z=0.6, part="charm")
    elif key == "miasma_infused_katana":                                  # smoke tendrils off the guard
        for s_ in (1, -1):
            w.blade([(3 * s_, 58), (10 * s_, 68), (6 * s_, 80), (13 * s_, 94)], pts((0, 2), (1, 0)), edge="", th=.5, seg=8, pal=pal("2A0C50", "6A2AB0", "C090FF", "C090FF"), glow=S["glow"], hamon=0, part="smoke")
    elif key == "selection_hopefuls_bokken":                              # cloth tied round the root
        for y in (60, 66, 72):
            w.band(y, 3.6, 10.4, metal("D8CCB0"), part="cloth", d=8, x=X(y))


def _pol(i, j): return math.hypot(i, j), math.atan2(j, i)


def _star(n, out, inn, turn=0.0):
    def on(i, j):
        r, a = _pol(i, j)
        return r <= inn + (out - inn) * max(0.0, 1 - abs(((a - turn) * n / (2 * math.pi)) % 1 - .5) * 2)
    return on


def _swirl(n, twist, out=8.6, inn=3.0):
    def on(i, j):
        r, a = _pol(i, j)
        return r < inn or (r <= out and ((a + r * twist) * n / (2 * math.pi)) % 1 < .55)
    return on


def _petals(i, j):                                                       # the blade's own blossom, as a guard
    x, y = round((i + 8) * 12 / 16), round((j + 8) * 12 / 16)
    return 0 <= x < 13 and 0 <= y < 12 and BLOSSOM[y][x] != "."


# one guard per katana (the owner: they must not all be the same disc). on(i, j): is this pixel metal
OWN_GUARD = {
    "miasma_infused_katana": _swirl(3, .45),
    "bloodbound_katana": lambda i, j: math.hypot(i, j) < 3.6 or any(math.hypot(u, v - 5.6) < 2.7 or (abs(u) < (v - 1) * .45 and 1 < v < 5.6) for u, v in ((i, j), (i, -j), (j, i), (j, -i))),
    "hakurou_school_practice_katana": lambda i, j: max(abs(i), abs(j)) <= 6 and abs(i) + abs(j) <= 10,
    "selection_hopefuls_bokken": lambda i, j: (i / 8.0) ** 2 + (j / 5.0) ** 2 <= 1,
    "katana_of_carnage": _star(10, 8.6, 4.8),
    "katana_of_the_crimson_shogun": lambda i, j: abs(i) + abs(j) <= 8 and not (abs(i) + abs(j) in (5,) and i and j),
    "shadowsteel_katana": lambda i, j: math.hypot(i, j) <= 8.4 and math.hypot(i, j + 6) > 7.2 or math.hypot(i, j) < 3.4,
    "corpse_eater": lambda i, j: (math.hypot(i, j + 1.5) < 7 or (abs(i) <= 4 and 0 < j < 8)) and not math.hypot(abs(i) - 3.6, j + 1.5) < 2 and not (j > 5 and i % 2),
    "ilmare_gin_the_starlight_silver": _star(8, 8.6, 3.4),
    "dragon_tooth_blade_red": lambda i, j: math.hypot(i, j) < 3.8 or (4.6 < math.hypot(i, j) < 8.6 and abs(i) > 2) or (abs(j) <= 1 and abs(i) < 6),
    "wavebreaker": lambda i, j: _swirl(5, -.3, 8.6, 3.6)(i, j),
    "kusanagi_the_grass_cutter": lambda i, j: math.hypot(i, j) < 3.6 or any(((u - v) / 7.6) ** 2 + ((u + v) / 3.0) ** 2 <= 1 for u, v in ((abs(i) - 3.6, abs(j) - 3.6),)) ,
    "hellblaze_the_demon_sin": _swirl(7, .28, 8.6, 4.2),
    "vassal_katana__soul_eater_katana": lambda i, j: math.hypot(i, j) <= 8.5 and not any(math.hypot(i - 4.6 * math.cos(t), j - 4.6 * math.sin(t)) < 2.6 for t in (-1.57, .52, 2.62)),
    "vassal_katana__sakura_stone_katana": _petals,
    "legendary_sword__wind_king_katana": lambda i, j: math.hypot(i, j) < 3.2 or any((0 <= u <= 8 and 0 <= v <= 5 and v <= u * .8) for u, v in ((i, j), (-j, i), (-i, -j), (j, -i))),
}


def guard_of(key, S):
    on = OWN_GUARD.get(ID.get(key, key))
    return (lambda i, j: not on(i, j), 0) if on else GUARDS[S["guard"]]           # Demon Slasher keeps Yami's guard from the picture


# the particles of each sword, shaped like its element: (rows, main colour, highlight, how many). Demon Slasher, practice sword and bokken have none
ELEMENT = {
    "miasma_infused_katana": ([".cc..", "c..c.", "..Wc.", ".c...", "..cc."], "8A4AD0", "E0B8FF", 9),                 # smoke wisps
    "bloodbound_katana": (["..c..", "..c..", ".cWc.", ".ccc.", "..c.."], "B0101C", "FF8A8A", 9),                    # blood drops
    "katana_of_carnage": (["....c", "...cW", "..cc.", ".c...", "c...."], "D02030", "FFD0D0", 10),                   # slash streaks
    "katana_of_the_crimson_shogun": (["..c..", ".cWc.", "cWWWc", ".cWc.", "..c.."], "E8B030", "FFF4C0", 8),         # war-gold diamonds
    "shadowsteel_katana": (["..ccc.", ".cW...", "cW....", "cW....", ".cW...", "..ccc."], "6A30B0", "D0A8FF", 9),                   # dark crescents
    "corpse_eater": ([".ccc.", "cWcWc", "c.c.c", "ccccc", ".c.c."], "B8A890", "F4ECD8", 6),                          # little skulls
    "ilmare_gin_the_starlight_silver": (["..c..", "..c..", "ccWcc", "..c..", "..c.."], "B8D0FF", "FFFFFF", 12),     # stars
    "dragon_tooth_blade_red": (["cc...", "cWc..", ".cWc.", "..cc.", "...c."], "E86030", "FFE0B0", 9),               # fang shards
    "wavebreaker": (["..c..", "..c..", ".cWc.", "cWccc", ".ccc."], "2AB8E0", "E0FFFF", 10),                          # water drops
    "kusanagi_the_grass_cutter": (["...cc", "..cWc", ".cWc.", "cWc..", "c...."], "4AA83A", "C8F8A0", 12),           # grass blades and leaves
    "hellblaze_the_demon_sin": (["..c..", ".cc..", ".cWc.", "cWWWc", ".ccc."], "FF5A10", "FFE070", 11),             # flames
    "soul_eater_katana": ([".ccc.", "cWWWc", "cWcWc", ".ccc.", "..c.c"], "50E8D0", "E8FFFA", 7),                     # lost souls
    "sakura_stone_katana": (["cc.cc", "cWcWc", ".cWc.", "..c.."], "FF86BC", "FFE4F0", 16),                           # falling petals
    "wind_king_katana": ([".c...", ".c..c", "cW..W", "cW.cW", ".W.cW", ".c.c."], "3AD8B0", "FFFFFF", 9),                               # gusts
}
BLOSSOM = ["....WW.WW....", "...WccWccW...", "...cccCccc...", ".WW.ccCcc.WW.", "Wcccc.C.ccccW", "cccCCYYYCCccc", "Wcc.cYYYc.ccW", "...ccCcCcc...", "..WccC.CccW..", "..cccc.cccc..", "..Wcc...ccW..", "...WW...WW..."]


def stick(w, x, y, size, rows, colours, z=1.9, part="blossom"):
    """A flat pixel sprite on both faces (two quads): cheap, crisp."""
    img = sprite(rows, colours); h, n = img.shape[:2]; at = w.alloc(img, glow_of(img, lambda a: a[..., 3] > 0, "FF9AC8", 70))
    for side in (1, -1):
        q = [np.array((x + size / 2 * sx, y + size / 2 * sy, z * side)) for sx, sy in ((-1, 1), (1, 1), (1, -1), (-1, -1))]
        w.quad(part, q, w.rect(at, n, h), np.array((0, 0, side)), 0)


def katana(key, S):
    w = Weapon(len(S["ito"][1]) + int(S["wave"] * 10))
    w.mote_scale = 1.45
    path, wa, wb, kw = shape(key)
    lore = petals(S["petals"]) if S.get("petals") else grain_lore if S.get("wood") else marks(S["marks"], S["glow"], 17) if S.get("marks") else stars(S["stars"], "FFFFFF", 11) if S.get("stars") else None
    kw = {"edge": "" if S.get("wood") else "a", "hamon": S["hamon"] * (.8 + .2 * S["wave"]), **kw}
    kw = {"aura": S["aura"], **kw}
    el = ELEMENT.get(key)
    w.blade(path, wa, wb, pal=pal(*S["steel"]), glow=S["glow"], motes=el[3] if el else 0, mote=sprite(el[0], {"c": el[1], "W": el[2]}) if el else None, lore=lore, **kw)
    extras(w, key, S, path)
    fit = metal(S["fit"]); dk = metal(S["dark"])
    w.band(52, 6, 9.5, fit, d=4.5, x=0); w.band(46, 3, 10, dk, d=7)
    hole, lobes = guard_of(key, S)
    img = tsuba_of(hole, *S.get("tsuba", (fit[1], S["dark"], fit[2], S["fit"])), lobes)
    w.plate("tsuba", img, 1.8, lambda p: np.array([p[0], 50.5 + p[2], p[1]]), glow_of(img, is_(S["fit"]), S["glow"], 90) if S["glow"] else None)
    w.band(42, 4, 10, dk, d=7.5); w.band(1, 5, 10.5, dk, d=8); w.band(0, 1.4, 7.5, fit, d=5.5)
    w.grip(6, 42, 8.8, S["same"], S["ito"])
    for s, y in ((1, 27), (-1, 20)):
        w.gem(y, 2.4, S["fit"], fit[1], x=s * 1.2, part="menuki", glow=False)
    if S.get("knobs"):
        for x in (-11, 11): w.gem(50.5, 5, "E8D060", "FFF4B0", x=x, part="knob", glow=False)
        w.gem(-1, 6, "F4FFF8", "FFFFFF", part="stone")
    if S["guard"] == "yami": w.band(-1.5, 3.4, 10.8, fit, d=8.2)                  # the gold pommel cap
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
