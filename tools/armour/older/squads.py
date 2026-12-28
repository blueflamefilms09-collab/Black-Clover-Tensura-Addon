"""Group 1: the Magic Knight squads. Robes after the descriptions on the Black Clover wiki (see docs/owner/armour_plan.md for the links)."""
from kit import *

GOLD, WHITE = ramp("#d9a93c", 1.1), ramp("#dcdbe6", .8)


def black_bull():
    """Short black mantle, gold edge and button, a torn hem, the bull on the back; belts over a grey shirt. The horns of the old hood stay."""
    a = Armour({"K": ramp("#34323f", 1.15), "k": ramp("#232230", 1.2), "g": GOLD, "c": ramp("#6d6a78"), "b": ramp("#7a4a2c", 1.1), "n": ramp("#343c5e", 1.1), "w": WHITE, "r": ramp("#a33434")})
    body(a, *["cccc|cccccccc|cccc|cccccccc"] * 3, *["cccc|ccccccbb|cccc|cccccccc", "cccc|ccccbbcc|cccc|cccccccc", "cccc|ccbbcccc|cccc|cccccccc"], *["cccc|bbcccccc|cccc|cccccccc"], "cccc|cccccccc|cccc|cccccccc", "bbbb|bbbggbbb|bbbb|bbbbbbbb", "bbbb|bbbggbbb|bbbb|bbbbbbbb", *["nnnn|nnnnnnnn|nnnn|nnnnnnnn"] * 2)
    limb(a, "armorRightArm", *["cccc|cccc|cccc|cccc"] * 7, "bbbb|bbbb|bbbb|bbbb", "gbbg|gbbg|gbbg|gbbg", "bbbb|bbbb|bbbb|bbbb", *["....|....|....|...."] * 2)
    leg(a, *["nnnn|nnnn|nnnn|nnnn"] * 7, "bbbb|bbbb|bbbb|bbbb", "bggb|bggb|bbbb|bbbb", *["bbbb|bbbb|bbbb|bbbb"] * 2, "kkkk|kkkk|kkkk|kkkk")
    limb(a, "armorRightBoot", "bbbb|bbbb|bbbb|bbbb", "gggg|gggg|gggg|gggg", inf=.75, drop=6)
    # the mantle: over the chest, over each shoulder, down the back
    body(a, "KKKK|KKKggKKK|KKKK|KKKKKKKK", "KKKK|KKg..gKK|KKKK|KKKKKKKK", "KKKK|KKg..gKK|KKKK|KKKKKKKK", "KKKK|Kg....gK|KKKK|KKKKKKKK", "KKKK|Kg....gK|KKKK|KKKKKKKK", "KKKK|g......g|KKKK|KKKKKKKK", "gggg|g......g|gggg|KKKKKKKK", inf=.8, y=17, top=["KKKKKKKK"] * 3 + ["KKg..gKK"])
    limb(a, "armorRightArm", *["KKKK|KKKK|KKKK|KKKK"] * 5, "gggg|gggg|....|gggg", inf=.8, top=["KKKK"] * 4)
    flank(a, "armorRightArm", [-9.4, 15.6, -2.5], ["KKKKK", "KKKKK", "KKKKK", "gKgKg", ".g.g."], (0, 0, -12), (-9, 20.4, 0))
    bull = ["KKKKKKKKKK", "KKKKKKKKKK", "KgKKKKKKgK", "KggKKKKggK", "KKggggggKK", "KKgkggkgKK", "KKKggggKKK", "KKKgkkgKKK", "KKKKggKKKK", "KKKKKKKKKK", "KKKKKKKKKK", "KKKKKKKKKK", "gKKgKKKgKK", ".gK.gKg.Kg", "..g..g..g."]
    plank(a, "armorBody", [-5, 8.6, 3], ["K" * 10] * 15, (-6, 0, 0), (0, 23.6, 3), back=bull); cowl(a, "K")
    a.box("armorBody", [-3.4, 20.6, -3.4], [2, 2, 1], full("g", 2, 2, 1), 0, seed=1); a.box("armorBody", [1.6, 18.4, -3.3], [3, 3, 1], full("g", 3, 3, 1, front=["g.g", "ggg", "kgk"]), 0, seed=2)      # the button, the badge
    a.box("armorBody", [-6, 11.6, -2.6], [2, 4, 5], full("b", 2, 4, 5, right=["bbbbb", "bgggb", "bbgbb", "bbbbb"]), 0, seed=6)      # the grimoire's pouch
    plank(a, "armorRightLeg", [-4.4, 7.6, -3], ["nnn", "nnn", "nbn", "nnn", "n.n"], (4, 0, 0)); hood(a, "K", "g", "k")
    for s in (1, -1):                                                                                            # the horns: plain steps, no tilt
        for dx, y, w, h, m in ((0, 29.6, 2, 3, "g"), (1.8, 30, 2, 2, "w"), (3.4, 30.8, 2, 2, "w"), (4.3, 32.4, 1.6, 2, "w"), (4.7, 34.2, 1, 1.6, "g")): a.box("armorHead", [s * (5.6 + dx) - w / 2, y, -1.5], [max(1, round(w)), max(1, round(h)), 2 if w > 1 else 1], m, 0, seed=3)
    return a


def golden_dawn():
    """Gold mantle with a woven pattern, blue fur round the hood, two blue cords to a gold button; white and red under it, the sun on the back and on the brow."""
    a = Armour({"G": ramp("#cfa445", 1), "y": ramp("#e8c96c", .9), "g": ramp("#a87722", 1.1), "f": ramp("#4f78c4", 1.05), "w": WHITE, "r": ramp("#a8323a", 1.1), "n": ramp("#2f4f9a", 1.1), "k": ramp("#3a3346", 1.1), "s": ramp("#fff0a8", .5)})
    body(a, *["wwww|wwwrrwww|wwww|wwwwwwww"] * 7, "wwww|wwwrrwww|wwww|wwwwwwww", "nnnn|nnnyynnn|nnnn|nnnnnnnn", "yyyy|yyyyyyyy|yyyy|yyyyyyyy", *["wwww|wwwrrwww|wwww|wwwwwwww"] * 2)
    limb(a, "armorRightArm", *["wwww|wwww|wwww|wwww"] * 7, "yyyy|yyyy|yyyy|yyyy", "nnnn|nnnn|nnnn|nnnn", "nyyn|nnnn|nnnn|nnnn", "yyyy|yyyy|yyyy|yyyy", "....|....|....|....")
    leg(a, *["wwww|wwww|wwww|wwww"] * 6, "ywwy|wwww|wwww|wwww", "yyyy|yyyy|yyyy|yyyy", "wwww|wyyw|wwww|wwww", "wwww|wyyw|wwww|wwww", "wwww|wwww|wwww|wwww", "kkkk|kkkk|kkkk|kkkk")
    limb(a, "armorRightBoot", "yyyy|yyyy|yyyy|yyyy", "ynny|ynny|ynny|ynny", inf=.8, drop=6)
    pat = lambda n, k: "".join("y" if (i + k) % 4 == 0 and k % 2 == 0 else "G" for i in range(n)); P = lambda k: f"{pat(4, k)}|{pat(8, k)}|{pat(4, k)}|{pat(8, k)}"
    body(a, "GGGG|GGGGGGGG|GGGG|GGGGGGGG", P(0), P(1), P(2), P(3), P(0), "gggg|gggggggg|gggg|gggggggg", "yyyy|yy....yy|yyyy|yyyyyyyy", inf=.8, y=16, top=["GGGGGGGG"] * 4)
    limb(a, "armorRightArm", *["|".join([pat(4, k)] * 4) for k in range(5)], "gggg|gggg|....|gggg", "yyyy|yyyy|....|yyyy", inf=.8, top=["GGGG"] * 4)
    flank(a, "armorRightArm", [-9.5, 15, -2.5], [pat(5, 0), pat(5, 1), pat(5, 2), "ggggg", "yyyyy"], (0, 0, -14), (-9, 20, 0))
    sun = ["G" * 10] * 4 + ["GGGnnnnGGG", "GGnnssnnGG", "GnsnssnsnG", "GnnssssnnG", "nssssssssn", "nssssssssn", "GnnssssnnG", "GnsnssnsnG", "GGnnssnnGG", "GGGnnnnGGG", "gggggggggg", "yyyyyyyyyy"]
    plank(a, "armorBody", [-5, 7.6, 3], ["G" * 10] * 16, (-6, 0, 0), (0, 23.6, 3), back=sun); cowl(a, "f", fur=True)
    for y in (19.6, 17.8): a.box("armorBody", [-3.2, y, -3.5], [7, 1, 1], full("n", 7, 1, 1, front=["nfnfnfn"]), 0, [0, 0, 14], [0, y, -3], seed=2)      # the cords, shoulder to button
    a.box("armorBody", [-4.4, 18, -3.8], [2, 2, 1], full("y", 2, 2, 1), .1, seed=1)
    plank(a, "armorRightLeg", [-4.4, 5.4, -3.1], ["www", "wGw", "wGw", "wGw", "wGw", "www", "yyy"], (5, 0, 0)); flank(a, "armorRightLeg", [-5, 5.4, -2.5], ["wwwww", "wwwww", "wwwww", "wwyww", "wyGyw", "wwyww", "yyyyy"], (0, 0, -6))
    hood(a, "G", "f", "g")
    a.box("armorHead", [-1.5, 31.6, -5.8], [3, 3, 1], full("s", 3, 3, 1, front=["sss", "sns", "sss"]), .1, seed=2)                    # the sun stands on the brow, its rays only go up and out
    for r, l in ((-90, 2), (-45, 2), (0, 3), (45, 2), (90, 2)): a.box("armorHead", [-.5, 34.8, -5.7], [1, l, 1], "s" if r % 90 == 0 else "y", 0, [0, 0, r], [0, 33.1, -5.2], seed=2)
    return a


def silver_eagle():
    """White fur over dark blue, long silver feathers to the elbows and down the back; a silver circlet with eagle wings."""
    a = Armour({"f": ramp("#e4e6f0", .7), "n": ramp("#2b3a6e", 1.15), "s": ramp("#a9b8d4", 1), "S": ramp("#c9d4ea", .85), "b": ramp("#5a86c8", 1.05), "k": ramp("#2a2f48", 1.15), "g": ramp("#8f9fc2", 1.1), "c": ramp("#8fe0ff", .7), "v": ramp("#7a66b8", 1)})
    body(a, *["ssss|sssvvsss|ssss|ssssssss"] * 7, "nnnn|nnnnnnnn|nnnn|nnnnnnnn", "vvvv|vvvccvvv|vvvv|vvvvvvvv", *["ssss|sssvvsss|ssss|ssssssss"] * 3)
    limb(a, "armorRightArm", *["nnnn|nnnn|nnnn|nnnn"] * 7, "SSSS|SSSS|SSSS|SSSS", "sbbs|sbbs|ssss|sbbs", "ssss|ssss|ssss|ssss", "SSSS|SSSS|SSSS|SSSS", "....|....|....|....")
    leg(a, *["ffff|ffff|ffff|ffff"] * 6, "ssss|ssss|ssss|ssss", "SSSS|SSSS|SSSS|SSSS", "nssn|nssn|nnnn|nnnn", "nnnn|nssn|nnnn|nnnn", "nnnn|nnnn|nnnn|nnnn", "kkkk|kkkk|kkkk|kkkk")
    limb(a, "armorRightBoot", "SSSS|SSSS|SSSS|SSSS", ".SS.|S..S|S..S|S..S", inf=.8, drop=5)
    body(a, *["ffff|ffffffff|ffff|ffffffff"] * 4, "ffff|fff..fff|ffff|ffffffff", ".ff.|f.f..f.f|.ff.|f.f.ff.f", inf=.95, y=18, top=["ffffffff"] * 4)
    limb(a, "armorRightArm", *["ffff|ffff|ffff|ffff"] * 4, "ffff|ffff|....|ffff", "f.f.|.f.f|....|f.f.", inf=.95, top=["ffff"] * 4)
    quill = lambda n, c="S": [c + "s"] * (n - 3) + ["s" + c, "bs", "b."]
    for k, z in enumerate((-2.6, -.6, 1.4)): flank(a, "armorRightArm", [-9.3 - .15 * k, 12.6 + (k % 2), z], quill(7 - k % 2), (0, 0, -9), (-9, 20, 0), seed=3 + k)                          # feathers to the elbow
    for x in (-3.9, -1.9): plank(a, "armorBody", [x, 13.4 + abs(x) * .3, -3.2], quill(6), (3, 0, 0), seed=int(5 - x)); plank(a, "armorBody", [-x - 2, 13.4 + abs(x) * .3, -3.2], [r[::-1] for r in quill(6)], (3, 0, 0), seed=int(6 - x))
    plank(a, "armorBody", [-5, 8, 2.9], ["n" * 10] * 15, (-5, 0, 0), (0, 23, 3), back=["n" * 10] * 14 + ["v" * 10])
    for row, (y, n, xs) in enumerate(((6.6, 8, (-5, -3, -1, 1, 3)), (11, 7, (-4, -2, 0, 2)), (15, 6, (-5, -3, -1, 1, 3)))):
        for k, x in enumerate(xs): plank(a, "armorBody", [x, y - (1 - abs(x + 1) / 4), 4 + row * .35], quill(n), (-7, 0, 0), (0, 23, 3), back=quill(n), seed=4 + k + row)
    cowl(a, "f", fur=True); a.box("armorBody", [-1, 21, -4], [2, 2, 1], full("g", 2, 2, 1, front=["Sg", "gS"]), .1, seed=1)
    a.box("armorBody", [1.6, 17.6, -3.6], [3, 3, 1], full("S", 3, 3, 1, front=["S.S", "bSb", ".S."]), 0, seed=2)
    flank(a, "armorRightLeg", [-4.9, 6, -2.5], ["sssss", "sbsbs", "sbsbs", "sssss", "S.S.S", "S...S"], (0, 0, -7))
    a.box("armorHead", [-4, 29.4, -4], [8, 2, 8], {f: ["SSSSSSSS", "gsgsgsgs"] for f in FACES}, .7, seed=4); a.box("armorHead", [-1, 29.4, -5.6], [2, 3, 1], full("c", 2, 3, 1, front=["SS", "cc", "cc"]), .1, seed=1)
    a.box("armorHead", [-.5, 28.2, -5.7], [1, 1, 1], "S", 0, seed=2)
    for s in (1, -1):                                                                                            # the wings at the temples
        for k, (y, l, r) in enumerate(((29.2, 5, -18), (30.4, 6, -34), (31.6, 7, -52))):
            rows = ["S" * l, "s" * (l - 1) + "b"]; art = {"right": rows, "left": [q[::-1] for q in rows], "top": ["S"] * l, "bottom": ["s"] * l, "front": ["S", "s"], "back": ["b", "b"]}
            a.box("armorHead", [4.9 + .25 * k if s > 0 else -5.9 - .25 * k, y, -3], [1, 2, l], art, 0, [-r, 0, 0], [0, y + 1, -3], seed=2 + k)
    return a


def crimson_lion():
    """Red mantle, split in front, slits over the shoulders, a scarf, gold work at the hem, braided ropes with purple stones; the lion on the back and a hood with ears and mane."""
    a = Armour({"r": ramp("#a3262c", 1.1), "R": ramp("#c43a34", 1), "d": ramp("#6d1a26", 1.15), "g": GOLD, "k": ramp("#2e2831", 1.2), "w": WHITE, "p": ramp("#8a4fc0", 1), "o": ramp("#e07a2c", 1), "b": ramp("#6b4030", 1.1)})
    body(a, *["kkkk|kkkwwkkk|kkkk|kkkkkkkk"] * 7, "kkkk|kkkkkkkk|kkkk|kkkkkkkk", "gggg|ggggdggg|gggg|gggggggg", "dddd|dddggddd|dddd|dddddddd", *["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 2)
    limb(a, "armorRightArm", *["kkkk|kkkk|kkkk|kkkk"] * 6, "gggg|gggg|gggg|gggg", "rRRr|rRRr|rrrr|rRRr", "rggr|rggr|rrrr|rggr", "rRRr|rRRr|rrrr|rRRr", "gggg|gggg|gggg|gggg", "....|....|....|....")
    leg(a, *["wwww|wwww|wwww|wwww"] * 6, "bbbb|bbbb|bbbb|bbbb", "gggg|gggg|gggg|gggg", "kkkk|krrk|kkkk|kkkk", "kkkk|krrk|kkkk|kkkk", "kggk|kggk|kkkk|kkkk", "kkkk|kkkk|kkkk|kkkk")
    limb(a, "armorRightBoot", "gggg|gggg|gggg|gggg", "rrrr|grrg|rrrr|rrrr", ".rr.|.gg.|.rr.|.rr.", inf=.8, drop=5)
    body(a, *["rrrr|rrr..rrr|rrrr|rrrrrrrr"] * 5, "rrrr|rrd..drr|rrrr|rrrrrrrr", *["rrrr|rrd..drr|rrrr|rrrrrrrr"] * 2, "ggrg|grg..grg|grgg|rgrggrgr", "gggg|ggg..ggg|gggg|gggggggg", inf=.8, y=14, top=["rrrrrrrr"] * 4)
    limb(a, "armorRightArm", "rrrr|rrrr|rrrr|rrrr", *["rkkr|rrrr|rrrr|rrrr"] * 4, "rggr|rrrr|....|rrrr", "gggg|gggg|....|gggg", inf=.8, top=["rrrr", "rkkr", "rkkr", "rrrr"])       # the slit
    for z in (-2.7, 1.3): flank(a, "armorRightArm", [-9.5, 14, z], ["rr", "rr", "rr", "rR", "gg", "g."][:6], (0, 0, -13), (-9, 20.2, 0))
    lion = ["r" * 10] * 4 + ["rroggggorr", "rogoooogor", "oggggggggo", "ogkggggkgo", "oggggggggo", "oggwkkwggo", "roggwwggor", "rroggggorr", "rrroooorrr", "r" * 10, "grggrrggrg", "gggggggggg"]
    plank(a, "armorBody", [-5, 7.4, 3], ["r" * 10] * 16, (-6, 0, 0), (0, 23.4, 3), back=lion)
    a.box("armorBody", [-4.5, 21.6, -3], [9, 3, 6], full("R", 9, 3, 6, front=["RRRRRRRRR", "RRRRdRRRR", "ddRRRRRdd"], top=["R" * 9, "R.......R", "R.......R", "R.......R", "R.......R", "R" * 9]), .4, seed=8)      # the scarf, and its end in front
    plank(a, "armorBody", [3, 13.4, -4], ["RR"] * 6 + ["dd", "gg", "R."], (4, 0, 3), (4, 22.4, -3.5))
    for s in (1, -1): a.box("armorBody", [s * 2.6 - .5, 14.6, -3.7], [1, 7, 1], full("g", 1, 7, 1, front=["g", "b", "g", "b", "g", "b", "g"]), -.05, seed=2); a.box("armorBody", [s * 2.6 - 1, 12.7, -4], [2, 2, 1], full("p", 2, 2, 1), .05, seed=1)
    plank(a, "armorRightLeg", [-4.5, 5, -3.1], ["rrr", "rrr", "rrr", "rrr", "rgr", "grg", "ggg"], (5, 0, 0)); flank(a, "armorRightLeg", [-5, 5, -2.5], ["rrrrr"] * 4 + ["rgrgr", "grgrg", "ggggg"], (0, 0, -7))
    # the lion's head: gold band, ears, a mane of tufts
    a.box("armorHead", [-4, 24, -4], [8, 8, 8], {"top": ["rrrrrrrr"] * 7 + ["gggggggg"], "back": ["rrrrrrrr"] * 5 + ["ororororo"[:8], "oooooooo", "o.oo.oo."], "right": ["rrrrrrrg", "rrrrrrro", "rrrrroo.", "rrroo...", "ooo.....", "oo......", "oo......", "o......."], "left": ["grrrrrrr", "orrrrrrr", ".oorrrrr", "...oorrr", ".....ooo", "......oo", "......oo", ".......o"], "front": ["gggppggg", "gg.pp.gg"] + ["........"] * 6}, .8, seed=6)
    for s in (1, -1):
        a.box("armorHead", [s * 4 - 1.5, 32.2, -2.5], [3, 3, 2], full("r", 3, 3, 2, front=[".r.", "ror", "ror"], back=[".r.", "rrr", "rrr"]), 0, [0, 0, -12 * s], [s * 4, 32, -2], seed=3)
        for k, (y, z, l, r) in enumerate(((29.6, -3.6, 4, 24), (27.4, -2.6, 5, 16), (25.4, -.4, 5, 10), (28.6, -.6, 5, 28), (26.6, 2, 5, 14))): a.box("armorHead", [s * 5.2 - 1, y - l + 2.4, z], [2, l, 2], full("o" if k % 2 else "g", 2, l, 2), 0, [0, 0, -r * .6 * s], [s * 5, y + 2, z + 1], seed=2 + k)
    for k, x in enumerate((-4, -1.6, .8, 3)): a.box("armorHead", [x - 1, 23.4 + (k % 2), 4.4], [2, 4, 2], full("o" if k % 2 else "g", 2, 4, 2), 0, [-8, 0, 0], [x, 27, 5], seed=3 + k)
    return a


def coral_peacock():
    """Pink mantle, white fur on the hood, scalloped hem, black diamonds in front and three black eyespots behind; teal and purple under it, peacock feathers at the hood."""
    a = Armour({"p": ramp("#ee92ae", .85), "q": ramp("#d86a90", 1), "f": ramp("#f2ecf0", .6), "k": ramp("#33283c", 1.1), "t": ramp("#2f9c9a", 1.1), "T": ramp("#52c4b8", .95), "v": ramp("#8450ac", 1.1), "g": GOLD, "w": WHITE, "b": ramp("#2d56b0", 1.1)})
    body(a, *["tttt|tttTTttt|tttt|tttttttt"] * 7, "vvvv|vvvvvvvv|vvvv|vvvvvvvv", "gggg|ggggqggg|gggg|gggggggg", "vvvv|vvvvvvvv|vvvv|vvvvvvvv", *["tttt|tttTTttt|tttt|tttttttt"] * 2)
    limb(a, "armorRightArm", *["tttt|tttt|tttt|tttt"] * 7, "tTTt|tTTt|tttt|tTTt", "vvvv|vvvv|vvvv|vvvv", "gggg|gggg|gggg|gggg", *["....|....|....|...."] * 2)
    limb(a, "armorRightArm", "tttt|tttt|tttt|tttt", "tTTt|tTTt|tTTt|tTTt", "vvvv|vvvv|vvvv|vvvv", inf=.95, drop=7)
    leg(a, *["wwww|wwww|wwww|wwww"] * 6, "wwww|wwww|wwww|wwww", "gggg|gggg|gggg|gggg", "vvvv|vTTv|vvvv|vvvv", "vvvv|vTTv|vvvv|vvvv", "vvvv|vvvv|vvvv|vvvv", "kkkk|kkkk|kkkk|kkkk")
    limb(a, "armorRightBoot", "pppp|pppp|pppp|pppp", ".pp.|p..p|.pp.|p..p", inf=.8, drop=6)
    body(a, *["pppp|pppppppp|pppp|pppppppp"] * 2, "pppp|pppppppp|pppp|pppppppp", "pppp|pppppppp|pppp|pppppppp", "pkpp|pkppppkp|ppkp|pppppppp", "kkkp|kkkppkkk|pkkk|pppppppp", "pkpp|pkppppkp|ppkp|pppppppp", "qppq|pppqqppp|qppq|qppqqppq", ".qq.|qqq..qqq|.qq.|.qq..qq.", inf=.8, y=15, top=["pppppppp"] * 4)
    limb(a, "armorRightArm", "pppp|pppp|pppp|pppp", "pppp|pppp|pppp|pppp", "pkkp|pppp|pppp|pppp", "kppk|pppp|pppp|pppp", "pkkp|pppp|pppp|pppp", "qppq|qppq|....|qppq", ".qq.|.qq.|....|.qq.", inf=.8, top=["pppp"] * 4)
    flank(a, "armorRightArm", [-9.6, 14.8, -2.5], ["ppppp", "ppppp", "ppppp", "qppPq".replace("P", "p"), ".q.q."], (0, 0, -15), (-9, 20, 0))
    eyes = ["p" * 11] * 4 + ["ppppkkkpppp", "pppkkfkkppp", "pppkfTfkppp", "pppkkfkkppp", "ppppkkkpppp", "ppkpppppkpp", "pkfkpppkfkp", "pkTkpppkTkp", "ppkpppppkpp", "qpppqqqpppq", "qqpqq.qqpqq", ".qqq...qqq."]
    plank(a, "armorBody", [-5.5, 7.4, 3], ["p" * 11] * 16, (-7, 0, 0), (0, 23.4, 3), back=eyes); cowl(a, "f", fur=True)
    a.box("armorBody", [-1, 20.6, -4], [2, 2, 1], full("g", 2, 2, 1, front=["gT", "Tg"]), .15, seed=1); a.box("armorBody", [1.7, 18, -3.6], [2, 2, 1], full("v", 2, 2, 1), 0, seed=2)
    plank(a, "armorRightLeg", [-4.5, 4.6, -3.1], ["ttt", "tTt", "tTt", "tTt", "tTt", "vvv", "ggg", ".g."], (5, 0, 0)); flank(a, "armorRightLeg", [-5.1, 4.6, -2.5], ["ttttt", "ttttt", "tTtTt", "tTtTt", "tTtTt", "vvvvv", "ggggg", ".g.g."], (0, 0, -8))
    hood(a, "p", "f", "q")
    a.box("armorHead", [-5, 31.6, -5.2], [10, 2, 2], full("f", 10, 2, 2), 0, seed=5)
    for s in (1, -1): a.box("armorHead", [s * 5 - 1, 23.6, -5.2], [2, 8, 2], full("f", 2, 8, 2), 0, seed=5)
    eye = [".TTT.", "TgggT", "TgbgT", "TgkgT", "TgggT", ".TTT.", "..t..", "..g.."]
    for k, r in enumerate((-46, -23, 0, 23, 46)): plank(a, "armorHead", [-2.5, 32, 2.6 + .3 * abs(k - 2)], eye, (12, 0, r), (0, 31, 3), back=eye, seed=3 + k)
    return a


def senior_robe():
    """The kingdom's own robe for a senior knight: long, white, red hems, the clover on chest and back, and the stars of the rank."""
    a = Armour({"w": ramp("#e2e1ea", .75), "W": ramp("#cfcedd", .8), "r": ramp("#b02c38", 1.1), "R": ramp("#d4505a", .9), "g": GOLD, "k": ramp("#3a3444", 1.1), "b": ramp("#74472e", 1.1), "c": ramp("#3f9a58", 1.05), "n": ramp("#4a4f6a", 1)})
    body(a, *["nnnn|nnnwwnnn|nnnn|nnnnnnnn"] * 7, "nnnn|nnnnnnnn|nnnn|nnnnnnnn", "bbbb|bbbggbbb|bbbb|bbbbbbbb", *["wwww|wwwrrwww|wwww|wwwwwwww"] * 3)
    limb(a, "armorRightArm", *["wwww|wwww|wwww|wwww"] * 8, "rrrr|rrrr|rrrr|rrrr", "wwww|wwww|wwww|wwww", *["....|....|....|...."] * 2)
    limb(a, "armorRightArm", "wwww|wwww|wwww|wwww", "wwww|wwww|wwww|wwww", "rrrr|rrrr|rrrr|rrrr", "gggg|gggg|gggg|gggg", inf=.95, drop=6)
    leg(a, *["nnnn|nnnn|nnnn|nnnn"] * 7, "bbbb|bbbb|bbbb|bbbb", "bbbb|bggb|bbbb|bbbb", *["bbbb|bbbb|bbbb|bbbb"] * 2, "kkkk|kkkk|kkkk|kkkk")
    limb(a, "armorRightBoot", "bbbb|bbbb|bbbb|bbbb", "gggg|gggg|gggg|gggg", inf=.75, drop=6)
    body(a, "wwww|wwrrrrww|wwww|wwwwwwww", *["wwww|wwr..rww|wwww|wwwwwwww"] * 7, "bbbb|bbg..gbb|bbbb|bbbbbbbb", *["wwww|wwr..rww|wwww|wwwwwwww"] * 3, inf=.65, y=12, top=["wwwwwwww"] * 4)
    body(a, *["wwww|www..www|wwww|wwwwwwww"] * 3, "rrrr|rrr..rrr|rrrr|rrrrrrrr", "gggg|ggg..ggg|gggg|gggggggg", inf=1, y=19, top=["wwwwwwww"] * 4)
    limb(a, "armorRightArm", *["wwww|wwww|wwww|wwww"] * 3, "rrrr|rrrr|....|rrrr", "gggg|gggg|....|gggg", inf=1, top=["wwww"] * 4)
    clover = ["w" * 10] * 4 + ["wwcwwwwcww", "wcccwwcccw", "wccccccccw", "wwccggccww", "wwccggccww", "wccccccccw", "wcccwwcccw", "wwcwwcwcww", "wwwwwcwwww", "wwwwwwcwww", "w" * 10, "w" * 10, "r" * 10, "g" * 10]
    plank(a, "armorBody", [-5, 5.2, 3.1], ["w" * 10] * 18, (-5, 0, 0), (0, 23.2, 3), back=clover); cowl(a, "w", "r")
    a.box("armorBody", [1.5, 18.4, -3.9], [3, 3, 1], full("c", 3, 3, 1, front=["cgc", "ggg", "cgc"]), 0, seed=2)
    for k in range(3): a.box("armorBody", [-4.4 + 1.3 * k, 19.8 - .3 * k, -3.7], [1, 1, 1], "g", .05, [0, 0, 45], [-3.9 + 1.3 * k, 20.3 - .3 * k, -3.2], seed=1)
    pan = ["wwww", "wwww", "wwwr", "wwwr", "wwwr", "wwwr", "wwwr", "rrrr", "gggg"]
    plank(a, "armorRightLeg", [-4.4, 3.2, -3.1], pan, (4, 0, 0)); plank(a, "armorRightLeg", [-4.4, 3.2, 2.1], ["wwww"] * 7 + ["rrrr", "gggg"], (-4, 0, 0)); flank(a, "armorRightLeg", [-5, 3.2, -2.5], ["wwwww"] * 7 + ["rrrrr", "ggggg"], (0, 0, -5))
    a.box("armorBody", [-6, 11.4, -2.6], [2, 4, 5], full("b", 2, 4, 5, right=["bbbbb", "bbcbb", "bcccb", "bbbbb"]), 0, seed=6)
    hood(a, "w", "r", "W"); a.box("armorHead", [-1, 30.6, -5.7], [2, 2, 1], full("g", 2, 2, 1, front=["gc", "cg"]), .15, seed=1)
    return a


SETS = [("black_bull_robe", "BLACK BULL ROBE", black_bull), ("golden_dawn_mantle", "GOLDEN DAWN MANTLE", golden_dawn), ("silver_eagle_cloak", "SILVER EAGLE CLOAK", silver_eagle),
        ("crimson_lion_mantle", "CRIMSON LION MANTLE", crimson_lion), ("coral_peacock_robe", "CORAL PEACOCK ROBE", coral_peacock), ("magic_knight_robe_senior", "MAGIC KNIGHT ROBE (SENIOR)", senior_robe)]
