"""The other Black Clover armours as the series has them (owner, 2026-12-28: "Start on the other Black Clover armours"): the two Magic Knight ranks and the Heart, Diamond, Spade and devil-host outfits.
What each one is drawn from is written down in docs/owner/armour_plan.md. PICTURES ONLY until the owner says yes. `python3 -B tools/armour/older/robes.py kingdoms <out.jpg>`"""
from kit import *
from squads import CLOTH, GOLD, O, clothes, hood_down, mantle, pin
R4 = lambda c: "|".join([c * 4] * 4)


def coat(a, m, edge, front, lining=None, hem=None, long=20, open_=3, inf=.5, start=22.6):
    """A long open coat over what is on already: back and sides down to the ankles, in front only `open_` pixels at each side. The skirt hangs from the legs, so it walks along."""
    k = open_ - 1; gap = "." * (8 - 2 * open_); f = m * k + edge + gap + edge + m * k
    body(a, *[f"{m*4}|{f}|{m*4}|{m*8}"] * 12, inf=inf, top=[m * 8] * 4); n = long; back = [m * 11] * (n - 1) + [edge * 11]
    if hem: back = back[:-1] + [hem]
    a.box("armorBody", [-5.5, start - n, 2.9], [11, n, 1], {"back": back, "front": [(lining or m) * 11] * (n - 1) + [back[-1][::-1]], "right": [m] * (n - 1) + [edge], "left": [m] * (n - 1) + [edge]}, 0, [4, 0, 0], [0, start, 2.9], seed=4)
    flank(a, "armorRightLeg", [-5.5, 2.2, -2.4], [m * 5] * 9 + [edge * 5], (0, 0, -3), (-5, 12, 0)); plank(a, "armorRightLeg", [-4.9, 2.2, -3], [m + edge] * 9 + [edge * 2], (3, 0, 0), (-3.7, 12.2, -2.5), mirror=True)


def fur(a, f, tip, arm=5, front=6, back=6, gap=4, spread=.9, badge=None):
    """A mantle of long fur over shoulders and upper arms, tufts all round its lower edge."""
    w = (8 - gap) // 2; r = f * w + "." * gap + f * w
    body(a, *[f"{f*4}|{r}|{f*4}|{f*8}"] * front, inf=spread, y=24 - front, top=[f * 8] * 2 + [r] * 2); limb(a, "armorRightArm", *[f"{f*4}|{f*4}|{O if i > 2 else f*4}|{f*4}" for i in range(arm)], inf=spread, top=[f * 4] * 4)
    tuft = lambda n: [f + f] * (n - 2) + [f + tip, tip + "."]
    for i, x in enumerate((-9.2, -7.4, -5.8)): plank(a, "armorRightArm", [x, 24 - arm - 2.4 - i % 2, -3.2], tuft(4), (4, 0, 4), mirror=True, seed=3 + i); plank(a, "armorRightArm", [x, 24 - arm - 2.4 - (i + 1) % 2, 2.2], tuft(4), (-4, 0, 4), mirror=True, seed=6 + i)
    for i, z in enumerate((-2.6, -.7, 1.2)): flank(a, "armorRightArm", [-9.4, 24 - arm - 2 - i % 2, z], [f + f] * 2 + [f + tip, tip + "."], (0, 0, -10), (-9, 27 - arm, 0), seed=5 + i)
    for i, x in enumerate((-5, -3, -1, 1, 3)): plank(a, "armorBody", [x, 24 - back - 2.6 - i % 2, 3.3], tuft(4), (-8, 0, 0), (0, 23.4, 3.3), back=[q[::-1] for q in tuft(4)], seed=2 + i)
    for s, x in ((1, -4.9), (-1, 3)): plank(a, "armorBody", [x, 24 - front - 2 - (abs(x) > 4), -3.6], [q[::s] for q in tuft(4)], (4, 0, 0), seed=int(9 + x))
    a.box("armorBody", [-4.5, 22.8, -3], [9, 2, 6], full(f, 9, 2, 6, front=[f * 3 + "..." + f * 3] * 2, top=[f * 3 + "..." + f * 3, f * 2 + "." * 5 + f * 2, f + "." * 7 + f, f + "." * 7 + f, f * 9, f * 9], bottom=["." * 9] * 6), .5, seed=9)
    if badge: a.box("armorBody", [-2.5, 18.2, 3.7], [5, 5, 1], {"back": badge}, 0, seed=1)


def spade():
    """Dante and Zenon (the owner's own reference pictures): navy fur coat to the ankles, white fur mantle with the spade behind, brown quilted jacket with black straps, two belts, black trousers, brown boots; Dante's crown."""
    a = Armour(CLOTH | {"n": ramp("#26304f", 1.15), "N": ramp("#34406a", 1), "f": ramp("#e6e4ee", .75), "h": ramp("#aeb0c6", .8), "J": ramp("#7c543b", 1), "j": ramp("#5a3a29", 1.1), "q": ramp("#26252e", 1.2), "i": ramp("#8a93a3", 1), "L": ramp("#7a5647", 1), "R": ramp("#b5242e", .8)})
    s = "JJJJ"; body(a, "qqqq|qqqqqqqq|qqqq|qqqqqqqq", f"{s}|JqJJJJqJ|{s}|JJJjjJJJ", f"{s}|JJqJJqJJ|{s}|JJJjjJJJ", f"{s}|jJJqqJJj|{s}|JJJjjJJJ", f"{s}|jJqJJqJj|{s}|JJJjjJJJ", f"{s}|jJJjjJJj|{s}|JJJjjJJJ", f"{s}|jJJjjJJj|{s}|JJJjjJJJ", "qqqq|qqqiiqqq|qqqq|qqqqqqqq", f"{s}|jJJjjJJj|{s}|JJJjjJJJ", "qqqq|qqqqqiiq|qqqq|qqqqqqqq", f"{s}|JJJ..JJJ|{s}|JJJJJJJJ", f"{s}|JJ....JJ|{s}|JJJJJJJJ", inf=.25)
    body(a, *["qqqq|qqqqqqqq|qqqq|qqqqqqqq"] * 12, inf=.15); limb(a, "armorRightArm", *[R4("n")] * 9, "NNNN|NNNN|NNNN|NNNN", inf=.35, top=["nnnn"] * 4)
    leg(a, *[R4("q")] * 6, "LLLL|LLLL|LLLL|LLLL", *[R4("L")] * 3, "LjjL|jjjj|LjjL|LLLL", "kkkk|kkkk|kkkk|kkkk", boot=6, inf=.22); limb(a, "armorRightBoot", R4("L"), inf=.6, drop=6)
    plank(a, "armorBody", [-3.6, 8.6, -3], ["q", "q", "q", "q", "q"], (3, 0, 0)); pin(a, -.5, 19.4, ["i"], -2.9, .1)
    coat(a, "n", "N", None, "n", "N.NNN.NN.NN", 16, open_=2, start=17.8); fur(a, "f", "h", badge=["..n..", ".nnn.", "nnnnn", "n.n.n", ".nnn."])
    ring = "gRgRgRgR"; a.box("armorHead", [-3, 31.6, -3], [6, 2, 6], full("g", 6, 2, 6, front=["gRggRg", "gggggg"], back=["gRggRg", "gggggg"], right=["gRggRg", "gggggg"], left=["gRggRg", "gggggg"], top=["." * 6] * 6, bottom=["." * 6] * 6), .2, seed=2)
    for x, z in ((-3, -3), (-.5, -3.1), (2, -3), (2.1, -.5), (2, 2), (-.5, 2.1), (-3, 2), (-3.1, -.5)): a.box("armorHead", [x, 33.4, z], [1, 5, 1], full("g", 1, 5, 1), -.12, seed=3); a.box("armorHead", [x, 38, z], [1, 1, 1], "g", -.32, seed=3)
    return a


def diamond():
    """The Eight Shining Generals: a black fur coat to the ground with gems down its edges, a white suit with seams, knee plates and gems, a studded belt, black arms, dark boots; Ragus's black headband with diamonds."""
    a = Armour(CLOTH | {"W": ramp("#dfe1ea", .8), "u": ramp("#a7abbc", .9), "q": ramp("#23222b", 1.25), "F": ramp("#2b2932", 1.35), "e": ramp("#4a4754", 1.1), "D": ramp("#4fa6e8", .9), "R": ramp("#7d2230", 1)})
    body(a, "WWWW|WWqqqqWW|WWWW|WWWWWWWW", "WWWW|WWqqqqWW|WWWW|WWWuuWWW", "WWWW|WuqDDqWW|WWWW|WWWuuWWW", *["uWWW|WuWqqWuW|WWWu|WWWuuWWW"] * 2, "uWWW|WuWuWWuW|WWWu|WWWuuWWW", "uWWW|WuWuWWuW|WWWu|WWWuuWWW", "qDqD|qDqqDqqD|DqDq|qDqqDqqD", "WWWW|WWWWWWWW|WWWW|WWWWWWWW", "WuWW|WWWuuWWW|WWuW|WWWWWWWW", *["WuWW|WWWqqWWW|WWuW|WWWWWWWW"] * 2, inf=.25)
    limb(a, "armorRightArm", *[R4("q")] * 8, R4("W"), "DWWD|WWWW|WWWW|WWWW", inf=.25, top=["qqqq"] * 4)
    leg(a, *["uWWW|WWuW|WWWW|WWWW"] * 4, "WWWW|WWWW|WWWW|WWWW", "WWWW|WuuW|WWWW|WWWW", "WWWW|WuuW|WWWW|WWWW", R4("R"), *[R4("q")] * 3, "kkkk|kkkk|kkkk|kkkk", boot=5, inf=.25); a.box("armorRightLeg", [-3.2, 4.6, -3], [3, 3, 1], full("W", 3, 3, 1, front=["uWu", "WWW", "uWu"]), .1, seed=2)
    coat(a, "F", "e", None, "F", "e.FeF.eF.Fe", 17, open_=2, start=18.8); fur(a, "F", "e")
    for y in (14.6, 12.4): pin(a, -4.3, y, ["D"], -3, -.12); pin(a, 3.3, y, ["D"], -3, -.12)
    for y in (9.6, 7.2, 4.8): a.box("armorRightLeg", [-4.6, y, -3.45], [1, 1, 1], "D", -.12, seed=1)
    a.box("armorHead", [-4, 29, -4], [8, 2, 8], full("q", 8, 2, 8, front=["qqqDDqqq", "qDqDDqDq"], right=["qqDqqqDq", "qqqqqqqq"], left=["qDqqqDqq", "qqqqqqqq"], top=["." * 8] * 8, bottom=["." * 8] * 8), .7, seed=2); return a


def heart():
    """Potrof, a Spirit Guardian: dark green shirt and trousers, light green sleeveless tunic, dark brown belt and wristbands with hearts, a necklace, black fur collar and a green wide-brimmed hat."""
    a = Armour(CLOTH | {"d": ramp("#2f5a40", 1.1), "l": ramp("#8cc07a", .85), "m": ramp("#6da262", .9), "c": ramp("#4c3226", 1.1), "H": ramp("#e07a94", .8), "F": ramp("#2a2830", 1.35), "e": ramp("#4a4754", 1.1), "G": ramp("#4d8a55", 1), "z": ramp("#3b6e46", 1.05)})
    body(a, *["dddd|dddddddd|dddd|dddddddd"] * 12, inf=.15); limb(a, "armorRightArm", *[R4("d")] * 6, R4("c"), "cHHc|cHHc|cHHc|cHHc", R4("c"), inf=.22, top=["dddd"] * 4); limb(a, "armorRightArm", R4("c"), "cHcc|cHcc|ccHc|cHcc", R4("c"), inf=.42, drop=6)
    leg(a, *[R4("d")] * 7, *[R4("c")] * 4, "kkkk|kkkk|kkkk|kkkk", boot=5, inf=.22); limb(a, "armorRightBoot", R4("c"), inf=.6, drop=7)
    body(a, "llll|lldddd".replace("lldddd", "lddddddl") + "|llll|llllllll", "llll|llddddll|llll|llllllll", "llll|lllddlll|llll|llllllll", *["llll|lllmmlll|llll|lllmmlll"] * 4, "cccc|ccHccHcc|cccc|cHccHccH", "cccc|cccggccc|cccc|cccccccc", *["llll|lllmmlll|llll|lllmmlll"] * 3, inf=.45, top=["l......l"] * 4)
    for z, k in ((-2.95, 1), (1.95, 0)): plank(a, "armorRightLeg", [-4.3, 5.2, z], ["llll"] * 5 + ["mmmm"], (3 if k else -3, 0, 0), (-2, 11.2, z), back=["llll"] * 5 + ["mmmm"], mirror=True, seed=3 + k)
    flank(a, "armorRightLeg", [-4.9, 5.2, -2.5], ["lllll"] * 5 + ["mmmmm"], (0, 0, -4), (-4.4, 11.2, 0))
    a.box("armorBody", [-4.5, 21.6, -3], [9, 3, 6], full("F", 9, 3, 6, front=["FFF...FFF", "FFFF.FFFF", "e.FFFFF.e"], back=["F" * 9, "F" * 9, "eFe.eFe.e"], right=["F" * 6, "F" * 6, "eF.eF."], left=["F" * 6, "F" * 6, "eF.eF."], top=["FFF...FFF"] + ["F.......F"] * 4 + ["F" * 9], bottom=["." * 9] * 6), .5, seed=8)
    for x, y in ((-2, 20.6), (-1, 19.8), (1, 20.6), (0, 19.2)): pin(a, x, y, ["g"], -3.6, -.1)
    pin(a, -1, 17.6, ["HH", "HH"], -3.6, -.25)
    a.box("armorHead", [-7, 30.4, -7], [14, 1, 14], full("G", 14, 1, 14, front=["z" * 14], back=["z" * 14], left=["z" * 14], right=["z" * 14], top=["z" * 14] + ["z" + "G" * 12 + "z"] * 12 + ["z" * 14]), 0, [-3, 0, 0], [0, 31, 0], seed=5)
    a.box("armorHead", [-4, 31, -4], [8, 4, 8], full("G", 8, 4, 8, front=["GGGGGGGG", "GGGGGGGG", "cccHHccc", "cccHHccc"], back=["GGGGGGGG"] * 2 + ["cccccccc"] * 2, right=["GGGGGGGG"] * 2 + ["cccccccc"] * 2, left=["GGGGGGGG"] * 2 + ["cccccccc"] * 2, bottom=["." * 8] * 8), .45, [-3, 0, 0], [0, 31, 0], seed=6); return a


def nacht():
    """Nacht Faust, the devil host of the Black Bull: a dark jacket with a high collar, four blue belts round the waist, a greyish hooded cloak."""
    a = Armour(CLOTH | {"q": ramp("#262631", 1.2), "o": ramp("#3a3b4b", 1.1), "u": ramp("#3f63b8", 1.05), "i": ramp("#c3c9d8", .8), "Y": ramp("#7b7d8c", 1), "y": ramp("#9b9dac", .9), "z": ramp("#4b4c5a", 1.1)})
    body(a, *["qqqq|qqqooqqq|qqqq|qqqqqqqq"] * 5, "uuuu|uiuuuuuu|uuuu|uuuuuuuu", "qqqq|qqqooqqq|qqqq|qqqqqqqq", "uuuu|uuuuiiuu|uuuu|uuuuuuuu", "uuuu|uuiuuuuu|uuuu|uuuuuuuu", "qqqq|qqqooqqq|qqqq|qqqqqqqq", "uuuu|uuuuuuiu|uuuu|uuuuuuuu", "qqqq|qqqooqqq|qqqq|qqqqqqqq", inf=.28)
    a.box("armorBody", [-4, 23.2, -2], [8, 2, 4], full("q", 8, 2, 4, front=["oqq..qqo", "oqqooqqo"], top=["." * 8] * 4, bottom=["." * 8] * 4), .5, seed=3)
    limb(a, "armorRightArm", *[R4("q")] * 7, *[R4("o")] * 2, R4("q"), inf=.25, top=["qqqq"] * 4); leg(a, *[R4("z")] * 7, *[R4("q")] * 4, "kkkk|kkkk|kkkk|kkkk", boot=5, inf=.25)
    for x in (-4.2, 2.2): plank(a, "armorRightLeg" if x < 0 else "armorLeftLeg", [x, 6.4, -2.9], ["qo"] * 5 + ["oo"], (3, 0, 0), seed=5)
    mantle(a, "Y", "y", ["YYYYYYYY", "YYYYYYYY", "YYYz.zYY", "YYy...yY", "Yy.....y", "Yy.....y", "y......."], arm=7, art=["Y" * 10] * 19, hem="y.yyy.yy.y", tilt=2); pin(a, -.5, 20.4, ["i"], -3.6, .15); hood_down(a, "Y", "y", "z"); return a


def knight(senior):
    """The ranks have no robe of their own in the series (everybody wears the squad's): the common cut of all squad robes in plain colours, the four-leaf clover on the chest and the back, the stars of the rank."""
    a = Armour(CLOTH | ({"M": ramp("#e3e2ea", .7), "T": ramp("#b3262f", 1), "o": ramp("#c9a24a", 1), "v": ramp("#b3262f", 1), "V": ramp("#7d1a26", 1)} if senior else {"M": ramp("#5b647c", 1.05), "T": ramp("#c2c6d2", .8), "o": ramp("#c2c6d2", .8), "v": ramp("#7fae5c", .95), "V": ramp("#4f7a3c", 1)}))
    clothes(a, "w", "t", "b", vest="k" if senior else None)
    art = ["M" * 10] + ["MMvvMMvvMM", "MvvVvvVvvM", "MMvvVVvvMM", "MMMvVVvMMM", "MMvvVVvvMM", "MvvVvvVvvM", "MMvvMVvvMM", "MMMMMVMMMM"] + ["M" * 10] * (3 if senior else 1) + ["T" * 10]
    mantle(a, "M", "T", ["MMMMMMMM", "MMMMMMMM"] + ["MMMT.TMM"] * (6 if senior else 4) + ["TTTT.TTT"], arm=7 if senior else 6, art=art)
    pin(a, -2, 20.4, ["oo", "oo"]); a.box("armorBody", [0, 16, -4.4], [5, 5, 3], {"front": ["vv.vv", "vvVvv", ".VVV.", "vvVvv", "vv.vv"]}, -1, seed=1)
    for i in range(3 if senior else 1): pin(a, -3.9 + i * 1.45, 17.4, ["o"], -3.2, -.1)
    if senior: a.box("armorBody", [-4.4, 21.9, -3.4], [9, 1, 1], full("o", 9, 1, 1), -.15, [0, 0, 7], [0, 22, -3], seed=2)
    hood_down(a, "M", "T", "T" if senior else "k"); return a


KINGDOMS = [("magic_knight_robe_junior", "JUNIOR MAGIC KNIGHT", lambda: knight(False), "MTk"), ("magic_knight_robe_senior", "SENIOR MAGIC KNIGHT", lambda: knight(True), "MTT"), ("heart_kingdom_uniform", "HEART KINGDOM (POTROF)", heart, ""),
            ("diamond_mage_coat", "DIAMOND KINGDOM (SHINING GENERALS)", diamond, ""), ("spade_war_coat", "SPADE KINGDOM (DANTE, ZENON)", spade, ""), ("devil_bound_coat", "DEVIL-BOUND (NACHT)", nacht, "Yyz")]
