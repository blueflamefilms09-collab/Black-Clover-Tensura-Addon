"""The Magic Knight robes as the series has them (owner, 2026-12-28: the first drawings had horns and headgear the robes do not have). Short mantles over plain clothes, the hood hangs
down the back; what each one looks like is written down in docs/owner/armour_plan.md with its source. HOOD: the squads whose robe has a hood (put up with the head piece)."""
from kit import *

GOLD, WHITE = ramp("#d9a93c", 1.1), ramp("#dcdbe6", .8)
CLOTH = {"g": GOLD, "w": WHITE, "s": ramp("#8d8a99", .9), "b": ramp("#6b4632", 1.1), "k": ramp("#2a2833", 1.2), "t": ramp("#4a4652", 1), "B": ramp("#8a6040", 1), "x": ramp("#c9c6d2", .7)}
O = "...."


def clothes(a, shirt="w", legs="t", boots="b", belt="b", buckle="g", vest=None, boot=5):
    """Plain clothes under the robe: they are not part of the squad's look."""
    v = vest or shirt; body(a, *[f"{v*4}|{v*3}{shirt*2}{v*3}|{v*4}|{v*8}"] * 8, f"{belt*4}|{belt*3}{buckle*2}{belt*3}|{belt*4}|{belt*8}", *[f"{legs*4}|{legs*8}|{legs*4}|{legs*8}"] * 3, inf=.25)
    limb(a, "armorRightArm", *["|".join([shirt * 4] * 4)] * 8, *["|".join([belt * 4] * 4)] * 2, inf=.25, top=[shirt * 4] * 4)
    leg(a, *["|".join([legs * 4] * 4)] * (12 - boot), "BBBB|BBBB|BBBB|BBBB", f"{boots*4}|{boots}BB{boots}|{boots*4}|{boots*4}", *["|".join([boots * 4] * 4)] * (boot - 3), "kkkk|kkkk|kkkk|kkkk", boot=boot, inf=.25)
    limb(a, "armorRightBoot", "BBBB|BBBB|BBBB|BBBB", inf=.6, drop=12 - boot); a.box("armorBody", [-5.6, 11.6, -2.2], [2, 4, 4], full("b", 2, 4, 4, right=["bbbb", "bggb", "bggb", "bbbb"]), 0, seed=6)      # the grimoire's pouch


def mantle(a, m, t, front, arm=6, back=11, art=None, hem=None, sides=None, top=None, flare=True, arms=None, tilt=-5):
    """The robe: front rows (8 wide), over both upper arms, down the back. `art` is the picture on the back (10 wide), `hem` a ragged or scalloped last row (10 wide)."""
    n = len(front); last = lambda i, k: t if i == k - 1 else m
    body(a, *["|".join([(sides or last(i, n)) * 4, r, (sides or last(i, n)) * 4, m * 8]) for i, r in enumerate(front)], inf=.62, y=24 - n, top=[m * 8] * 3 + [front[0]] if top is None else top)
    limb(a, "armorRightArm", *(arms or ["|".join([last(i, arm) * 4, last(i, arm) * 4, last(i, arm) * 4 if i < 3 else O, last(i, arm) * 4]) for i in range(arm)]), inf=.62, top=[m * 4] * 4)
    if flare: flank(a, "armorRightArm", [-9, 24 - arm - .9, -2.5], [m * 5, m * 5, t * 5], (0, 0, -9), (-8.5, 27 - arm, 0))
    rows = art or [m * 10] * (back - 1) + [t * 10]; rows = rows + [hem] if hem else rows
    if len(rows) > 15: return long_back(a, -5, 23.4, 2.7, rows, tilt)
    plank(a, "armorBody", [-5, 23.4 - len(rows), 2.7], [r.replace(".", "." if i == len(rows) - 1 else m) for i, r in enumerate([m * 10] * (len(rows) - 1) + [rows[-1]])], (tilt, 0, 0), (0, 23.4, 2.7), back=rows)


def hood_down(a, m, e, inner=None):
    """The hood hanging behind the neck, open at the top, its edge round the neck."""
    i = inner or m
    a.box("armorHoodDown", [-3.5, 20.4, 3], [7, 3, 3], full(m, 7, 3, 3, top=[e * 7, e + i * 5 + e, i * 7], back=[m * 7, m * 7, "." + m * 5 + "."]), .1, [-10, 0, 0], [0, 23.5, 3], seed=7)
    a.box("armorHoodDown", [-4, 23, -2.5], [8, 1, 5], full(e, 8, 1, 5, top=[e * 8] + [e + "." * 6 + e] * 3 + [e * 8], bottom=["." * 8] * 5), .3, seed=8)


def pin(a, x, y, art, z=-3.4, inf=0, seed=1):
    a.box("armorBody", [x, y, z], [len(art[0]), len(art), 1], full(next(c for c in art[0] + art[-1] if c != "."), len(art[0]), len(art), 1, front=art, top=[art[0]], bottom=[art[-1]], left=[r[-1] for r in art], right=[r[0] for r in art]), inf, seed=seed)


def black_bull(kit=CLOTH):
    a = Armour(kit | {"K": ramp("#2f2d39", 1.15), "r": ramp("#a33434")}); clothes(a, "s", "t", "b")
    mantle(a, "K", "g", ["KKKKKKKK", "KKKKKKKK", "KKKgKKKK", "KKg.gKKK", "KKg.gKKK", "KKg.gKKK", "KKg.gKKK", "ggg.gggg"])
    pin(a, -2, 20.4, ["gg", "gg"]); pin(a, 1.2, 17.6, ["g.g", "ggg", ".g."], -3.2); hood_down(a, "K", "g", "k"); return a


def golden_dawn(cord="n"):
    a = Armour(CLOTH | {"G": ramp("#d2a748", .95), "y": ramp("#e6c566", .85), "e": ramp("#4f78c4", 1.05), "n": ramp("#2f55ad", 1.05), "r": ramp("#b03038", 1.05), "S": ramp("#fff0b0", .4)}); clothes(a, "w", "t", "b")
    p = lambda n, k: "".join("y" if (i + 2 * k) % 4 == 0 and k % 2 else "G" for i in range(n))
    arms = ["|".join([p(4, k)] * 2 + [p(4, k) if k < 3 else O, p(4, k)]) for k in range(5)] + ["yyyy|yyyy|....|yyyy"]
    mantle(a, "G", "y", [p(8, k) for k in range(5)] + ["GGGy.yGG", "GGGy.yGG", "yyyy.yyy"], arms=arms, art=[p(10, k) for k in range(10)] + ["y" * 10])
    for y, r in ((22, 9), (20.9, 9)): a.box("armorBody", [-2.6, y - .6, -3.5], [7, 1, 1], full(cord, 7, 1, 1), -.1, [0, 0, r], [0, y, -3], seed=2)
    pin(a, -3.4, 20, ["gg", "gg"], -3.7); pin(a, 1.1, 16.6, ["S.S", ".S.", "S.S"], -3.2); hood_down(a, "G", "e", "G"); return a


def feathers(a, xs, y, n, z, back, c="S", tip="s", step=0):
    for k, x in enumerate(xs):
        r = [c + c] * (n - 2) + [c + tip, tip + "."]; r = r if x < 0 else [q[::-1] for q in r]
        plank(a, "armorBody", [x, y + (k % 2) * step, z], r, (-5 if back else 3, 0, 0), (0, 23.4, z), back=[q[::-1] for q in r], seed=3 + k)


def silver_eagle(royal=False):
    a = Armour(CLOTH | {"f": ramp("#eceef6", .6), "S": ramp("#c2cbdf", .85), "s": ramp("#8fa0c0", 1), "n": ramp("#26356a", 1.15), "v": ramp("#5a6fb8", 1)}); clothes(a, "x", "t", "b", vest="n")
    if royal:                                                                                                   # Nozel's: a short fur mantle with long panels to the elbow, dark blue below the fur
        mantle(a, "f", "f", ["ffffffff"] * 4 + ["f.ffff.f"], arm=4, art=["f" * 10] * 5, hem="f.ff.ff.ff", flare=False)
        for z in (-2.6, -.6, 1.4): flank(a, "armorRightArm", [-9, 14.4, z], ["nn", "SS", "SS", "SS", "Ss", "s."], (0, 0, -6), (-8.6, 20, 0), seed=int(5 + z))
        plank(a, "armorBody", [-5, 11.6, 2.5], ["n" * 10] * 8, (-5, 0, 0), (0, 23.4, 2.7)); feathers(a, (-4.9, -2.9, -1, 1, 3), 10.8, 8, 3, True); feathers(a, (-4, -2, 0, 2), 14.6, 5, -3.1, False)
        pin(a, -1, 20.6, ["ss", "ss"], -3.6)
    else:
        sc = "|".join(["SsSs"] * 2 + [O, "SsSs"]); mantle(a, "S", "s", ["SSSSSSSS"] * 3 + ["SSSs.sSS"] * 3 + ["SsSs.sSs", "s.s...s."], arms=["|".join(["SSSS"] * 4)] * 3 + ["SSSS|SSSS|....|SSSS"] * 2 + [sc, "s.s.|s.s.|....|s.s."], art=["S" * 10] * 7 + ["SSsSSSSsSS", "SsSsSsSsSs"], hem="s.s.s.s.s.", flare=False)
        pin(a, -1, 20.9, ["ss", "ss"], -3.6)
    pin(a, 1.3, 17.6, ["v.v", "vvv", ".v."], -3.2)
    a.box("armorBody", [-4.5, 22, -3], [9, 2, 6], full("f", 9, 2, 6, front=["fffffffff", ".fff.fff."], top=["f" * 9, "f" * 9, "f.......f", "f.......f", "f.......f", "f" * 9], bottom=["." * 9] * 6), .3, seed=9); return a


def crimson_lion(royal=False):
    a = Armour(CLOTH | {"r": ramp("#ad262e", 1.05), "R": ramp("#c93b3b", .95), "d": ramp("#7a1b27", 1.1), "p": ramp("#8a4fc0", 1)}); clothes(a, "w", "t", "b", vest="k")
    lion = ["r" * 10, "r" * 10, "rggrrrrggr", "rdggggggdr", "rggggggggr", "gggdggdggg", "gggggggggg", "rgggddgggr", "rrggddggrr", "rrrggggrrr", "r" * 10, "g" * 10]
    mantle(a, "r", "g", ["rrrrrrrr", "rrrrrrrr"] + ["rrrd.drr"] * 4 + ["rgrg.grg", "gggg.ggg"], art=lion, arms=["rrrr|rrrr|rrrr|rrrr", "rddr|rrrr|rrrr|rrrr", "rkkr|rrrr|rrrr|rrrr", "rkkr|rrrr|....|rrrr", "rddr|rgrg|....|rrrr", "gggg|gggg|....|gggg"])
    a.box("armorBody", [-4.5, 21.8, -3], [9, 2, 6], full("R", 9, 2, 6, front=["RRRRRRRRR", "RRdRRRdRR"], top=["R" * 9, "R.......R", "R.......R", "R.......R", "R.......R", "R" * 9], bottom=["." * 9] * 6), .3, seed=8)      # the scarf
    plank(a, "armorBody", [1.4, 17.4, -4], ["RRR", "RRR", "RdR", "R.R"], (3, 0, 0))
    if royal:
        for s in (-2.6, 1.6): pin(a, s, 15.2, ["g", "b", "g", "b", "g", "b"], -3.8, -.05); pin(a, s - .5, 13.4, ["pp", "pp"], -4)
    return a


def blue_rose(royal=False):
    a = Armour(CLOTH | {"n": ramp("#2f62ae", 1.05), "N": ramp("#4d83cc", .95), "d": ramp("#22355f", 1.1), "f": ramp("#e8ebf4", .6)}); clothes(a, "x", "t", "b", vest="d")
    rose = ["n" * 10] * 4 + ["nnnwwwwnnn", "nnwNNNNwnn", "nnwNwwNwnn", "nnwNNwNwnn", "nnnwwwwnnn", "nnwwnwnwwn", "nnnnwwnnnn", "N" * 10]
    mantle(a, "n", "N", ["nnnnnnnn", "nnnnnnnn"] + ["nnnN.Nnn"] * 5 + ["NNNN.NNN"], art=rose)
    if royal: a.box("armorBody", [-4.5, 21.6, -3], [9, 2, 6], full("d", 9, 2, 6, front=["fffffffff", "ddddddddd"], back=["f" * 9, "d" * 9], top=["f" * 9, "f.......f", "f.......f", "f.......f", "f.......f", "f" * 9], bottom=["." * 9] * 6), .35, seed=8); pin(a, -1.5, 19.6, [".g.", "gwg", ".g."], -4.1, .15)
    else: pin(a, -1, 20.6, ["gg", "gg"], -3.5, .1)
    hood_down(a, "n", "n" if royal else "N", "d"); return a


def green_mantis(jack=False):
    a = Armour(CLOTH | {"m": ramp("#5b8b46", 1.05), "M": ramp("#76a85a", .9), "d": ramp("#3a5c34", 1.1), "e": ramp("#c8dc7a", .8)}); clothes(a, "s", "t", "b")
    mantle(a, "m", "m", ["mmmmmmmm", "mmmmmmmm"] + (["mm....mm"] * 5 if jack else ["mmmd.dmm"] * 5) + ["mm....mm" if jack else "mmmm.mmm"])
    pin(a, 1.3, 17.4, ["e.e", "eee", ".e."], -3.2)
    if jack:
        pin(a, -2.5, 20.2, ["sxsxs"], -3.5)
        for x, n in ((-4.4, 6), (-3, 4), (3.6, 5)): plank(a, "armorBody", [x, 16 - n, -3.3], ["b"] * n, (3, 0, 0))
        for x in (-4.6, -1.8, 1.4, 3.6): plank(a, "armorBody", [x, 8.6, 3.6], ["b"] * (4 + int(x) % 2), (-5, 0, 0), (0, 23.4, 2.7))
    hood_down(a, "m", "M", "d"); return a


def coral_peacock():
    a = Armour(CLOTH | {"p": ramp("#ec8fae", .85), "q": ramp("#d5668e", .95), "f": ramp("#f4eef2", .55)}); clothes(a, "w", "t", "b")
    back = ["p" * 10] * 4 + ["pppkkkkppp", "pppkffkppp", "pppkkkkppp", "kkkppppkkk", "kfkppppkfk", "kkkppppkkk", "qppqppqppq"]
    mantle(a, "p", "q", ["pppppppp", "pppppppp", "pkppppkp", "kkkppkkk", "pkpp.pkp", "pppp.ppp", "qppq.ppq", ".qq...q."], art=back, hem=".qq.qq.qq.", arms=["pppp|pppp|pppp|pppp", "pppp|pppp|pppp|pppp", "pkkp|pppp|pppp|pppp", "pkkp|pppp|....|pppp", "qppq|qppq|....|qppq", ".qq.|.qq.|....|.qq."], flare=False)
    pin(a, -1, 20.6, ["gg", "gg"], -3.5); hood_down(a, "p", "f", "q"); return a


def purple_orca():
    a = Armour(CLOTH | {"v": ramp("#6b4496", 1.1), "V": ramp("#8a62b8", .95), "y": ramp("#dcb63e", 1), "S": ramp("#ced4e2", .8)}); clothes(a, "w", "t", "b")
    mantle(a, "v", "y", ["vvvvvvvv", "vvvvvvvv", "vvvvvvvv", "vvyyyyvv", "vvy..yvv", "vvy..yvv", "vvy..yvv", "vvy..yvv", "vy....yv", "vy....yv", "y......y"], arm=5, art=["v" * 10] * 9 + ["y" * 10])
    pin(a, -1.5, 19.6, [".S.", "SkS", ".S."], -3.6, .05); pin(a, 1.8, 17.6, ["V.V", "VSV", ".V."], -3.2); hood_down(a, "v", "V", "y"); return a


def aqua_deer():
    a = Armour(CLOTH | {"a": ramp("#74c2c4", .85), "A": ramp("#a4dedb", .7), "d": ramp("#25406e", 1.1)}); clothes(a, "w", "t", "b")
    j = lambda n: ("aA" * n)[:n]; mantle(a, "a", "A", ["aaaaaaaa", "aAaaaaAa", "aaaa.aaa", "aaAa.aAa", "aaaa.aaa", "aAaa.aaa", "aaaa.aAa", "AaAa.AaA"], art=["a" * 10, "aAaaaaAaaa", "a" * 10, "aaaAaaaaAa", "a" * 10, "aAaaaAaaaa", "a" * 10, "aaaaAaaaAa", "a" * 10], hem="Aa.Aa.AaA.")
    a.box("armorBody", [-4.5, 21.8, -3], [9, 2, 6], full("A", 9, 2, 6, top=["A" * 9, "A.......A", "A.......A", "A.......A", "A.......A", "A" * 9], bottom=["." * 9] * 6), .35, seed=8)
    pin(a, -1.5, 19.4, [".d.", "dAd", ".d."], -4); pin(a, 1.3, 17.2, ["d.d", "ddd", ".d."], -3.2); return a


# ---- the main characters' own ones
def asta():
    """After the time skip: over the left shoulder only, on a red cord round the neck; black tight shirt with the gold clover on the right."""
    a = Armour(CLOTH | {"K": ramp("#2f2d39", 1.15), "r": ramp("#b03038", 1.05), "q": ramp("#1e1d27", 1.2)}); clothes(a, "q", "t", "b"); pin(a, -3.2, 16.4, ["g.g", ".g.", "g.g"], -2.95)
    a.box("armorLeftArm", [4, 17, -2], [4, 7, 4], st(*["KKKK|KKKK|KKKK|KKKK"] * 3, *["....|KKKK|KKKK|KKKK"] * 3, "....|gggg|gggg|gggg", top=["KKKK"] * 4), .62, seed=3, mirror=False)
    a.box("armorLeftArm", [8, 16, -2.5], [1, 3, 5], full("K", 1, 3, 5, left=["KKKKK", "KKKKK", "ggggg"], front=["K", "K", "g"], back=["K", "K", "g"]), 0, [0, 0, 9], [8.5, 19, 0], seed=4, mirror=False)
    body(a, "....|.....KKK|KKKK|KKKKK...", "....|.....gKK|KKKK|KKKKg...", *["....|.....gKK|KKKK|KKKKg..."] * 4, "....|......gg|gggg|gggg....", inf=.62, y=17, top=["...KKKKK", "....KKKK", ".....KKK", ".....KKK"])
    plank(a, "armorBody", [-.6, 11.6, 2.7], ["K" * 6] * 10 + ["gggggg"], (-5, 0, 0), (0, 23.4, 2.7), back=["gKKKKK"] * 10 + ["gggggg"])
    a.box("armorBody", [-4.4, 21.2, -3.3], [9, 1, 1], full("r", 9, 1, 1), -.1, [0, 0, -14], [0, 21.7, -3], seed=2); a.box("armorBody", [-4, 22.6, 2], [6, 1, 1], full("r", 6, 1, 1), .1, seed=2); a.box("armorBody", [-4.6, 22.4, -3], [1, 1, 6], full("r", 1, 1, 6), 0, seed=2)
    return a


def noelle():
    a = black_bull(CLOTH | {"g": GOLD}); a.mats["c"] = ramp("#38b8b8", 1); pin(a, -3.5, 21.4, ["ccccccc"], -3.7, .05); pin(a, -.5, 17.8, ["c", "c", "c"], -3.7); return a


def julius():
    """The Magic Emperor: a red robe over the whole body, white fur round the shoulders, a gold necklace and medals; white shirt with purple and gold."""
    a = Armour(CLOTH | {"r": ramp("#a8242f", 1.05), "f": ramp("#f2eef0", .55), "v": ramp("#6b4496", 1), "R": ramp("#c43c44", .95)}); clothes(a, "w", "b", "b", belt="v")
    mantle(a, "f", "f", ["ffffffff"] * 4 + ["ff.ff.ff"], arm=4, art=["f" * 10] * 5, hem="f.ff.ff.f.", flare=False)
    limb(a, "armorRightArm", *["rrrr|rrrr|rrrr|rrrr"] * 6, "gggg|gggg|gggg|gggg", inf=.5, drop=3, mirror=False)
    a.box("armorLeftArm", [4, 12, -2], [4, 9, 4], st(*["....|r...|rrrr|...r"] * 8, "....|g...|gggg|...g"), .5, seed=3, mirror=False)
    long_back(a, -5, 21, 2.6, ["r" * 10] * 17 + ["R" * 10, "g" * 10], 3, ["r" * 10] * 19)
    body(a, *["rrrr|rg....gr|rrrr|rrrrrrrr"] * 6, inf=.5, y=12)
    plank(a, "armorRightLeg", [-4.6, 1.8, -2.9], ["rg"] * 9 + ["gg"], (2, 0, 0), mirror=True); flank(a, "armorRightLeg", [-5.5, 1.8, -2.5], ["rrrrr"] * 9 + ["ggggg"], (0, 0, -3), (-5, 11.8, 0))
    pin(a, -2.5, 20.6, ["g...g", ".g.g.", "..g.."], -3.5); pin(a, 1.8, 18.6, ["gg", "rr"], -3.5); return a


SQUADS = [("black_bull_robe", "BLACK BULL", black_bull, "KgK"), ("golden_dawn_mantle", "GOLDEN DAWN", golden_dawn, "GeG"), ("silver_eagle_cloak", "SILVER EAGLE", silver_eagle, ""),
          ("crimson_lion_mantle", "CRIMSON LION", crimson_lion, ""), ("blue_rose_robe", "BLUE ROSE", blue_rose, "nNd"), ("green_mantis_robe", "GREEN MANTIS", green_mantis, "mMd"),
          ("coral_peacock_robe", "CORAL PEACOCK", coral_peacock, "pfq"), ("purple_orca_robe", "PURPLE ORCA", purple_orca, "vVy"), ("aqua_deer_robe", "AQUA DEER", aqua_deer, "")]
HEROES = [("asta", "ASTA (AFTER THE TIME SKIP)", asta, ""), ("noelle", "NOELLE", noelle, "KgK"), ("vangeance", "WILLIAM VANGEANCE", lambda: golden_dawn("r"), "GeG"), ("nozel", "NOZEL", lambda: silver_eagle(True), ""),
          ("fuegoleon", "FUEGOLEON", lambda: crimson_lion(True), ""), ("charlotte", "CHARLOTTE", lambda: blue_rose(True), "nnd"), ("jack", "JACK THE RIPPER", lambda: green_mantis(True), "mMd"), ("julius", "JULIUS (MAGIC EMPEROR)", julius, "")]
