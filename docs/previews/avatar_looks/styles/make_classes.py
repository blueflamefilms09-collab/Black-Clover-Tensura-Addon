"""Class outfits, group 1 of 3: paladin, assassin, berserker, wizard, samurai, druid. Own designs; each has its own outline. For the owner's yes, not in the mod yet."""
import os, sys, random
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_styles import *
solid = lambda w, h, m: [m * w] * h
def rag(w, h, m, n=2, seed=1): r = random.Random(seed); cut = [r.randint(0, n) for _ in range(w)]; return ["".join(m if y < h - cut[x] else "." for x in range(w)) for y in range(h)]
def hem(w, h, m, t, k=1): return [m * w] * (h - k) + [t * w] * k
def sheetbox(a, bone, o, sz, rows, rot=None, piv=None, mirror=True, seed=3):
    """a cloth 1 thick: the same drawing in front and behind, closed edges"""
    w, h, d = sz; a.box(bone, o, sz, {"front": rows, "back": rows, "left": [r[-1] * d for r in rows], "right": [r[0] * d for r in rows], "top": [rows[0]] * d}, 0, rot, piv, seed=seed, mirror=mirror)
def skirt(a, m, t, h=8, y=12.2, out=6, split=True, n=0):
    """one half per leg, so it opens when the legs swing"""
    A = "armorRightLeg"; lo = y - h; f = lambda w: rag(w, h, m, n, w) if n else hem(w, h, m, t)
    a.box(A, [-4.7, lo, -2.8], [4 if split else 5, h, 1], {"front": f(4 if split else 5), "back": f(4 if split else 5), "left": [m] * h, "right": [m] * h}, 0, [-out, 0, 0], [-2, y, -2])
    a.box(A, [-4.7, lo, 1.8], [5, h, 1], {"front": f(5), "back": f(5), "left": [m] * h, "right": [m] * h}, 0, [out, 0, 0], [-2, y, 2])
    a.box(A, [-5.1, lo, -2.5], [1, h, 5], {"left": f(5), "right": f(5), "front": [m] * h, "back": [m] * h}, 0, [0, 0, out], [-4, y, 0])

def paladin(s):
    s.mats["i"] = ramp("#d3d6e2", 1.1)
    torso(s, [BODY("c")] * 8 + ["bbbb|bbbaabbb|bbbb|bbbbbbbb"] + [BODY("n")] * 3,
          ["iiii|iiiiiiii|iiii|iiiiiiii", "iiii|iiiaaiii|iiii|iiiiiiii", "iiii|iaiaaiai|iiii|iiiaaiii", "iiii|iiaaaaii|iiii|iiaaaaii", "iiii|iaiaaiai|iiii|iiiaaiii", "iiii|iiiaaiii|iiii|iiiiiiii", "iiii|iiiiiiii|iiii|iiiiiiii", "aaaa|aaaaaaaa|aaaa|aaaaaaaa", NB, "iiii|ii....ii|iiii|iiiiiiii", "aaaa|aa....aa|aaaa|aaaaaaaa", NB], ["iiiiiiii"] * 4)
    arms(s, [FULL("c")] * 6 + [FULL("i")] * 6, [NL] * 6 + [FULL("a"), FULL("i"), FULL("i"), R4("iaai", "iaai", "iaai", "iaai"), FULL("i"), NL])
    legs(s, [FULL("n")] * 5 + [FULL("i")] * 7, [NL] * 4 + [FULL("a"), R4("iiii", "iaai", "iiii", "iiii"), FULL("i"), FULL("a"), NL, FULL("i"), FULL("i"), NL])
    a = Armour({**s.mats, "e": ["#8a5a12", "#d9a93c", "#ffe58a", "#fff6c8", "#ffffff"]}, 128); R = "armorRightArm"
    a.box(R, [-9.6, 20.4, -3.5], [6, 5, 7], {f: ["i" * w] * 4 + ["a" * w] for f, w in (("front", 6), ("back", 6), ("left", 7), ("right", 7))} | {"top": solid(6, 7, "i")}, 0, [0, 0, 8], [-5, 22, 0])
    a.box(R, [-10.6, 23.6, -3], [6, 2, 6], "a", 0, [0, 0, 16], [-5, 22, 0]); a.box(R, [-10.8, 25, -2.5], [4, 4, 5], {f: ["a" * w] + ["i" * w] * 3 for f, w in (("front", 4), ("back", 4), ("left", 5), ("right", 5))} | {"top": solid(4, 5, "a")}, 0, [0, 0, 14], [-5, 22, 0])
    a.box(R, [-9.3, 17.8, -3], [5, 3, 6], "i", 0, [0, 0, 5], [-5, 22, 0])
    B = "armorBody"                                                                     # gorget, sun gem, cape, tabard
    for o, z in (([-4.6, 23.2, -3.1], [9, 3, 1]), ([-4.6, 23.2, 2.2], [9, 4, 1])): a.box(B, o, z, {f: ["a" * 9] + ["i" * 9] * (z[1] - 1) for f in ("front", "back")} | {"top": ["a" * 9], "left": ["i"] * z[1], "right": ["i"] * z[1]}, 0, mirror=False)
    a.box(B, [-1.5, 18.5, -3.2], [3, 3, 1], {"front": ["aea", "eee", "aea"], "top": ["aaa"], "bottom": ["aaa"], "left": ["a"] * 3, "right": ["a"] * 3}, 0, mirror=False)
    cape = ["m" * 11] * 3 + ["am" + "m" * 7 + "ma"] * 14 + ["a" * 11]; cape[6:11] = ["ammmmammmma", "ammamamamma", "ammmaaammma", "ammamamamma", "ammmmammmma"]
    sheetbox(a, B, [-5.5, 5.5, 2.9], [11, 18, 1], cape, [9, 0, 0], [0, 23.5, 3], False)
    a.box("armorRightLeg", [-2.1, 2.6, -3], [2, 9, 1], {"front": ["mm"] * 3 + ["am", "am", "am"] + ["mm"] * 2 + ["aa"], "back": ["mm"] * 9, "left": ["m"] * 9, "right": ["a"] * 9}, 0, [-4, 0, 0], [-1, 12, -2])
    a.box("armorRightLeg", [-5.4, 6, -2.5], [1, 6, 5], hem(5, 6, "i", "a") and {f: hem(5, 6, "i", "a") for f in ("left", "right")} | {"front": ["i"] * 6, "back": ["i"] * 6, "top": ["i"] * 5}, 0, [0, 0, 12], [-4, 12, 0])
    a.box("armorHead", [-4.9, 28.6, -4.9], [10, 1, 10], {f: ["a" * 10] for f in ("front", "back", "left", "right")}, 0, mirror=False); a.box("armorHead", [-1, 29.2, -5.4], [2, 2, 1], "e", 0, mirror=False)
    for x in (-6, 5): a.box("armorHead", [x, 28.6, -1.5], [1, 5, 5], {f: r if f == "left" else [q[::-1] for q in r] for f, r in (("left", ["...ii", "..iii", ".iiii", "iiii.", "aii.."]), ("right", ["...ii", "..iii", ".iiii", "iiii.", "aii.."]))}, 0, [-18, 0, 0], [0, 29, 0], mirror=False)
    return a

def assassin(s):
    s.mats["i"] = ramp("#8d93a6", 1.2)
    torso(s, [BODY("c")] * 8 + [BODY("a")] + [BODY("n")] * 3,
          ["mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|mmbmmbmm|mmmm|mmmmmmmm", "mmmm|mmmbbmmm|mmmm|mmbmmbmm", "mmmm|mmmbbmmm|mmmm|mmmbbmmm", "mmmm|mmbmmbmm|mmmm|mmmbbmmm", "m..m|mbm..mbm|m..m|mmbmmbmm", "....|mm....mm|....|mmmmmmmm", "aaaa|aaaaaaaa|aaaa|aaaaaaaa", "bbbb|bbbiibbb|bbbb|bbbbbbbb", "....|.....aa.|....|........", "....|.....aa.|....|........", "....|......a.|....|........"], ["mmmmmmmm"] * 4)
    arms(s, [FULL("c")] * 7 + [FULL("k")] * 5, [NL] * 5 + [FULL("a"), R4("bbbb", "bbbb", "ibbb", "bbbb"), R4("bbbb", "baab", "iibb", "bbbb"), R4("bbbb", "bbbb", "ibbb", "bbbb"), FULL("a"), NL, NL])
    legs(s, [FULL("n")] * 5 + [FULL("b")] * 7, [NL, NL, R4("aaaa", "aaaa", "aaaa", "aaaa"), NL, R4("bbbb", "biib", "bbbb", "bbbb"), R4("bbbb", "biib", "bbbb", "bbbb"), NL, FULL("a"), NL, NL, NL, NL])
    a = Armour({**s.mats, "d": s.mats["c"]}, 128); H = "armorHead"
    a.box(H, [-5, 32.4, -4.6], [10, 1, 10], "m", 0, mirror=False)
    a.box(H, [-5, 23.4, 4.6], [10, 9, 1], {"back": solid(10, 9, "m"), "front": solid(10, 9, "d")}, 0, mirror=False)
    side = ["m" * 10] * 5 + ["m" * 9 + "."] * 2 + ["m" * 8 + ".."] * 2 + ["m" * 7 + "..."]
    for x, f in ((-5.6, 1), (4.6, -1)): a.box(H, [x, 23, -4.9], [1, 10, 10], {"right": side if f > 0 else [r[::-1] for r in side], "left": side if f > 0 else [r[::-1] for r in side], "front": ["m"] * 6 + ["."] * 4, "top": ["m"] * 10}, 0, mirror=False)
    a.box(H, [-4, 32.2, -6.6], [8, 1, 3], "m", 0, [-14, 0, 0], [0, 32, -4], mirror=False); a.box(H, [-1.5, 31.5, -8.4], [3, 1, 3], "m", 0, [-26, 0, 0], [0, 32, -5], mirror=False)          # the beak of the hood
    a.box(H, [-2.5, 31, 5], [5, 3, 3], "m", 0, [-32, 0, 0], [0, 32, 5], mirror=False); a.box(H, [-4.6, 23.4, -4.9], [9, 3, 1], {"front": ["a" * 9, "a" * 9, ".aaaaaaa."], "top": ["a" * 9]}, 0, mirror=False)      # tail of the hood, mask
    B = "armorBody"; a.box(B, [-5.2, 22.4, -3.2], [10, 2, 6], "m", 0, mirror=False); a.box(B, [-1, 22, -3.7], [2, 2, 1], "i", 0, mirror=False)
    half = [q[:7] for q in rag(7, 8, "m", 3, 4)]; sheetbox(a, B, [-.5, 15, 2.9], [7, 8, 1], half, [10, 0, 3], [3, 23, 3], False)
    a.box("armorLeftArm", [3.9, 15.8, -3], [5, 9, 6], {"left": rag(6, 9, "m", 4, 8), "front": rag(5, 9, "m", 4, 2), "back": rag(5, 9, "m", 3, 6), "top": solid(5, 6, "m")}, 0, mirror=False)
    for r in (52, -52): a.box(B, [-.5, 9.5, 3.2 if r > 0 else 4.3], [1, 6, 1], "i", 0, [0, 0, r], [0, 12.5, 4], mirror=False); a.box(B, [-.5, 15.5, 3.2 if r > 0 else 4.3], [1, 3, 1], "a", 0, [0, 0, r], [0, 12.5, 4], mirror=False)      # crossed daggers
    for x in (-4.6, .6): sheetbox(a, "armorRightLeg" if x < 0 else "armorLeftLeg", [x, 2, 2.3], [4, 10, 1], rag(4, 10, "m", 4, 5 if x < 0 else 9), [9, 0, 0], [x + 2, 12, 2], False)
    return a

def berserker(s):
    s.mats["f"] = ramp("#7d6a58", 1.35); s.mats["w"] = ramp("#d9d2bf")
    torso(s, ["ssss|ssssssss|ssss|ssssssss", "ssss|sassssas|ssss|ssssssss", "ssss|ssassass|ssss|ssassass", "ssss|ssssssss|ssss|sssaasss", "ssss|ssssssss|ssss|ssassass", "ssss|sssaasss|ssss|ssssssss", "ssss|ssssssss|ssss|ssssssss", "ssss|ssssssss|ssss|ssssssss", BODY("b")] + [BODY("n")] * 3,
          ["....|b......b|....|b......b", "....|.b....b.|....|.b....b.", "....|..b..b..|....|..b..b..", "....|...bb...|....|...bb...", "....|...bb...|....|...bb...", "....|..b..b..|....|..b..b..", "....|.b....b.|....|.b....b.", "bbbb|bbbbbbbb|bbbb|bbbbbbbb", "bbbb|bbbwwbbb|bbbb|bbbbbbbb", NB, NB, NB])
    arms(s, [FULL("s")] * 3 + [R4("aaaa", "aaaa", "aaaa", "aaaa"), FULL("s"), R4("aaaa", "aaaa", "aaaa", "aaaa")] + [FULL("s")] * 6, [NL] * 6 + [FULL("f"), FULL("b"), R4("bbbb", "bwwb", "bbbb", "bbbb"), FULL("b"), NL, NL])
    legs(s, [FULL("n")] * 6 + [FULL("b")] * 6, [NL] * 5 + [FULL("f"), FULL("f"), R4("f.ff", "ff.f", "f.ff", "ff.f"), R4("aaaa", "aaaa", "aaaa", "aaaa"), NL, NL, NL])
    a = Armour({**s.mats, "x": ramp("#1a1716"), "t": ramp("#e8e2d0")}, 128); H = "armorHead"
    # wolf pelt worn as a hood: skull and muzzle over the brow, ears, neck fur
    a.box(H, [-5, 31.4, -4.4], [10, 3, 10], "f", 0, mirror=False); a.box(H, [-3, 31.2, -8.2], [6, 3, 4], {"front": ["ffffff", "ffxxff", "ffffff"], "top": solid(6, 4, "f"), "left": ["ffff", "ffff", "ffff"], "right": ["ffff", "ffff", "ffff"], "bottom": solid(6, 4, "x")}, 0, [8, 0, 0], [0, 32, -4], mirror=False)
    for x in (-3, 2): a.box(H, [x, 29.6, -8], [1, 2, 1], "t", 0, [8, 0, 0], [0, 32, -4], mirror=False)
    for x in (-1.2, .2): a.box(H, [x, 30.3, -8.1], [1, 1, 1], "t", 0, [8, 0, 0], [0, 32, -4], mirror=False)
    for x in (-3.4, 2.4): a.box(H, [x, 33, -5], [1, 1, 1], "a", 0, mirror=False)
    for x, r in ((-4.8, 14), (1.8, -14)): a.box(H, [x + .5, 33.8, -2.4], [2, 3, 2], {f: ["ff", "fx" if f == "front" else "ff", "xf" if f == "front" else "ff"] for f in ("front", "back", "left", "right")} | {"top": ["ff"] * 2}, 0, [0, 0, r], [x + 1.5, 34, -2], mirror=False)
    for x in (-5.7, 4.7): a.box(H, [x, 23.5, -1.5], [1, 9, 7], {f: rag(7, 9, "f", 4, 3) for f in ("left", "right")} | {"front": ["f"] * 7 + [".."[:1]] * 2, "back": ["f"] * 9}, 0, mirror=False)
    a.box(H, [-5, 22, 4.8], [10, 10, 1], {f: rag(10, 10, "f", 3, 6) for f in ("front", "back")}, 0, mirror=False)
    R = "armorRightArm"; ff = lambda w, h, n, k: rag(w, h, "f", n, k)                     # shoulder fur in two shaggy layers
    a.box(R, [-10, 20, -3.6], [6, 6, 7], {"front": ff(6, 6, 2, 1), "back": ff(6, 6, 2, 2), "left": ff(7, 6, 2, 3), "right": ff(7, 6, 3, 4), "top": solid(6, 7, "f")}, 0, [0, 0, 8], [-5, 22, 0]); a.box(R, [-10.8, 23, -3], [6, 4, 6], {"front": ff(6, 4, 2, 5), "back": ff(6, 4, 2, 6), "left": ff(6, 4, 2, 7), "right": ff(6, 4, 2, 8), "top": solid(6, 6, "f")}, 0, [0, 0, 18], [-5, 22, 0])
    for z in (-2, 1): a.box(R, [-10.6, 26, z], [1, 4, 1], "t", 0, [0, 0, 38], [-9, 25, 0])                    # bone spikes
    a.box("armorBody", [-4.5, 21.6, -3.4], [9, 3, 1], {"front": ff(9, 3, 1, 9), "top": ["f" * 9]}, 0, mirror=False); a.box("armorBody", [-5, 14.5, 2.6], [10, 9, 1], {f: rag(10, 9, "f", 5, 12) for f in ("back", "front")} | {"top": ["f" * 10]}, 0, [6, 0, 0], [0, 23, 3], mirror=False)
    for x in (-3, -1, 1): a.box("armorBody", [x + .4, 20.6, -3.8], [1, 1, 1], "t", 0, mirror=False)              # tooth necklace
    skirt(a, "f", "f", 6, 12.4, 10, n=2)
    return a

def wizard(s):
    torso(s, [BODY("c")] * 8 + ["bbbb|bbbaabbb|bbbb|bbbbbbbb"] + [BODY("m")] * 3,
          ["mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|mmmaammm|mmmm|mmmmmmmm", "mmmm|mmaccamm|mmmm|mmmmmmmm", "mmmm|mmaccamm|mmmm|mmmammmm", "mmmm|mmaccamm|mmmm|mmaaammm", "mmmm|mmaccamm|mmmm|mmmammmm", "mmmm|mmaccamm|mmmm|mmmmmmmm", "mmmm|mmaccamm|mmmm|mmmmmmam", "bbbb|b......b|bbbb|bbbbbbbb", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm"], ["mmmmmmmm"] * 4)
    arms(s, [FULL("c")] * 10 + [FULL("s")] * 2, [FULL("m")] * 8 + [NL] * 4)
    legs(s, [FULL("m")] * 9 + [FULL("b")] * 3, [NL] * 12)
    a = Armour({**s.mats, "g": ["#0f4a6a", "#1f86a8", "#46c8dc", "#a4f4ff", "#ffffff"], "p": ramp("#e6dcc0"), "l": ramp("#6a3a28", 1.1)}, 128); H = "armorHead"
    a.box(H, [-8, 30.6, -8], [16, 1, 16], {"front": ["a" * 16], "back": ["a" * 16], "left": ["a" * 16], "right": ["a" * 16], "top": ["." * 0 + "m" * 16] * 16, "bottom": ["m" * 16] * 16}, 0, [-5, 0, 3], [0, 31, 0], mirror=False)
    band = lambda w, h: ["m" * w] * (h - 1) + ["a" * w]
    a.box(H, [-4.7, 31.4, -4.7], [9, 3, 9], {f: band(9, 3) for f in ("front", "back", "left", "right")} | {"top": solid(9, 9, "m")}, 0, [-5, 0, 3], [0, 31, 0], mirror=False)
    a.box(H, [-3.6, 34.1, -3.2], [7, 3, 7], "m", 0, [-10, 0, 5], [0, 31, 0], mirror=False); a.box(H, [-2.6, 36.8, -1.6], [5, 3, 5], "m", 0, [-18, 0, 8], [0, 33, 0], mirror=False)
    a.box(H, [-1.8, 38.6, 1.6], [3, 4, 3], "m", 0, [-46, 0, 12], [0, 38, 2], mirror=False); a.box(H, [-1.2, 38, 6.4], [2, 4, 2], "m", 0, [-96, 0, 12], [0, 39, 6], mirror=False)
    a.box(H, [-1.5, 31.6, -5.6], [3, 3, 1], {"front": [".a.", "aga", ".a."], "top": ["aaa"], "left": ["a"] * 3, "right": ["a"] * 3}, 0, [-5, 0, 3], [0, 31, 0], mirror=False)
    B = "armorBody"; a.box(B, [-5.4, 21, -3.1], [11, 3, 6], {f: hem(w, 3, "m", "a") for f, w in (("front", 11), ("back", 11), ("left", 6), ("right", 6))} | {"top": solid(11, 6, "m")}, 0, mirror=False); a.box(B, [-1, 21.4, -3.8], [2, 2, 1], "g", 0, mirror=False)
    a.box("armorRightArm", [-9.3, 12.8, -3.2], [6, 5, 6], {f: hem(6, 5, "m", "a") for f in ("front", "back", "left", "right")}, 0)      # bell sleeves
    a.box("armorRightArm", [-9, 17, -2.8], [5, 2, 5], "m", .1)
    skirt(a, "m", "a", 11, 12.2, 7)
    a.box("armorLeftLeg", [5.2, 6.4, -2], [2, 5, 4], {"left": ["llll", "laal", "lggl", "laal", "llll"], "right": ["llll"] * 5, "front": ["lp", "lp", "lp", "lp", "lp"], "back": ["ll"] * 5, "top": ["lp"] * 4, "bottom": ["lp"] * 4}, 0, [0, 0, -7], [4, 12, 0], mirror=False)      # spell book
    return a

def samurai(s):
    s.mats["i"] = ramp("#3b3d4c", 1.35); lam = lambda k: [("m" if (k // 2) % 2 == 0 else "i")] and (BODY("m") if k % 3 else BODY("i"))
    torso(s, [BODY("c")] * 8 + [BODY("k")] + [BODY("n")] * 3, ["iiii|iiiiiiii|iiii|iiiiiiii", "iiii|iiiaaiii|iiii|iiiiiiii", "mmmm|mmaaaamm|mmmm|mmmmmmmm", "iiii|iiiaaiii|iiii|iiiiiiii", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "iiii|iiiiiiii|iiii|iiiiiiii", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "aaaa|aaaaaaaa|aaaa|aaaaaaaa", "kkkk|kkkaakkk|kkkk|kkkaakkk", NB, NB, NB], ["iiiiiiii"] * 4)
    arms(s, [FULL("c")] * 7 + [FULL("i")] * 5, [NL] * 6 + [FULL("a"), R4("iiii", "immi", "iiii", "iiii"), R4("iiii", "immi", "iiii", "iiii"), R4("iiii", "immi", "iiii", "iiii"), FULL("a"), NL])
    legs(s, [FULL("n")] * 7 + [FULL("b")] * 5, [R4("nnnn", "n..n", "n..n", "nnnn")] * 5 + [NL, FULL("a"), R4("iiii", "immi", "iiii", "...."), R4("iiii", "immi", "iiii", "...."), R4("iiii", "immi", "iiii", "...."), NL, NL])
    a = Armour(s.mats, 128); H = "armorHead"; J = dict(mirror=False)
    a.box(H, [-5, 30.4, -5], [10, 3, 10], {f: ["i" * 10, "iimiimiimi", "a" * 10] for f in ("front", "back", "left", "right")} | {"top": solid(10, 10, "i")}, 0, **J); a.box(H, [-3.5, 33.2, -3.5], [7, 1, 7], "i", 0, **J); a.box(H, [-1, 34, -1], [2, 1, 2], "a", 0, **J)
    a.box(H, [-4.5, 30, -6.6], [9, 1, 2], "i", 0, [10, 0, 0], [0, 30, -5], **J)
    a.box(H, [-.5, 32, -6], [1, 2, 1], "a", 0, **J)                                                     # crescent crest
    for x in (1, -1):
        for o, sz, r in (([.2, 33.3], [4, 1], 18), ([3.4, 34.2], [1, 4], -24), ([4.6, 37], [1, 3], 6)): w = sz[0]; X = o[0] if x > 0 else -o[0] - w; a.box(H, [X, o[1], -6], [w, sz[1], 1], "a", 0, [0, 0, -r * x], [X + w / 2, o[1], -5.5], **J)
    for k, (y, g) in enumerate(((27.6, 0), (25.2, 1.1))):                                                # neck guard, flaring out in two rows
        rw = lambda w: ["m" * w, "i" * w, "a" * w]; W = 11 + 2 * round(g)
        a.box(H, [-W / 2, y, 4.6 + g], [W, 3, 1], {"back": rw(W), "front": rw(W), "top": ["i" * W], "left": ["i"] * 3, "right": ["i"] * 3}, 0, [22, 0, 0], [0, y + 3, 5 + g], **J)
        for x in (1, -1): X = 4.8 + g if x > 0 else -5.8 - g; a.box(H, [X, y, -1.5], [1, 3, 7], {"left": rw(7), "right": rw(7), "front": ["m", "i", "a"], "back": ["m", "i", "a"], "top": ["i"] * 7}, 0, [0, 0, -20 * x], [X + .5, y + 3, 0], **J)
    pl = ["a" * 7] + [c * 7 for c in "mimimi"] + ["a" * 7]                                                # sode: big flat laced plates
    a.box("armorRightArm", [-9.6, 16.6, -3.5], [1, 8, 7], {"left": pl, "right": pl, "front": [r[0] for r in pl], "back": [r[0] for r in pl], "top": ["a"] * 7}, 0, [0, 0, 9], [-9, 24.5, 0]); a.box("armorRightArm", [-9, 24, -2.6], [4, 1, 5], "i", .1)
    for o, sz, r in (([-4.7, 6.4, -3], [4, 6, 1], [-9, 0, 0]), ([-4.7, 6.4, 2], [4, 6, 1], [9, 0, 0]), ([-5.4, 6.4, -2], [1, 6, 4], [0, 0, 13])):       # skirt plates, a gap between each
        w = 4; g = [c * w for c in "mimmi"] + ["a" * w]; fr = {"front": g, "back": g} if sz[0] == 4 else {"left": g, "right": g}; a.box("armorRightLeg", o, sz, fr | ({"left": [q[0] for q in g], "right": [q[0] for q in g]} if sz[0] == 4 else {"front": [q[0] for q in g], "back": [q[0] for q in g]}), 0, r, [-2, 12.4, 0])
    a.box("armorBody", [4.6, 11.5, -5], [1, 1, 4], "k", 0, [-18, 0, 0], [5, 12, 0], **J); a.box("armorBody", [4.1, 11, -1.4], [2, 2, 1], "a", 0, [-18, 0, 0], [5, 12, 0], **J); a.box("armorBody", [4.6, 11.5, -.4], [1, 1, 12], "b", 0, [-18, 0, 0], [5, 12, 0], **J)
    return a

def druid(s):
    s.mats["l"] = ramp("#5f8a3a", 1.4); s.mats["o"] = ramp("#6b4a2e", 1.35)
    torso(s, [BODY("c")] * 8 + ["bbbb|bbbaabbb|bbbb|bbbbbbbb"] + [BODY("n")] * 3,
          ["mmmm|mmm..mmm|mmmm|mmmmmmmm", "mmmm|mml..mmm|mmmm|mmmmlmmm", "mmmm|mlm..lmm|mmmm|mmmllmmm", "mmmm|mm....mm|mmmm|mmllllmm", "mlmm|mm....lm|mmlm|mmmllmmm", "mmmm|ml....mm|mmmm|mmmlmmmm", "mmmm|mm....mm|mmmm|mmmmmmmm", "mmml|mm....ml|lmmm|mmmmmmmm", "llll|llllllll|llll|llllllll", "mmmm|m......m|mmmm|mmmmmmmm", "m.mm|m......m|mm.m|mm.mmm.m", NB], ["mmmmmmmm"] * 3 + ["mmm..mmm"])
    arms(s, [FULL("c")] * 5 + [FULL("s")] * 7, [NL] * 5 + [R4("oooo", "oooo", "oooo", "oooo"), R4("oloo", "oolo", "ooll", "oooo"), R4("oool", "looo", "oloo", "oolo"), FULL("o"), NL, NL, NL])
    legs(s, [FULL("n")] * 7 + [FULL("o")] * 5, [NL] * 6 + [R4("llll", "llll", "llll", "llll"), R4("l.l.", ".l.l", "l.l.", ".l.l"), NL, R4("..l.", "l...", ".l..", "..l."), NL, NL])
    a = Armour({**s.mats, "t": ramp("#c9b48c", 1.2), "g": ["#2a6a2a", "#4fae3a", "#9af06a", "#d8ffb0", "#ffffff"]}, 128); H = "armorHead"; J = dict(mirror=False)
    a.box(H, [-5, 29.4, -5], [10, 1, 10], {f: ["oloolololo"] for f in ("front", "back", "left", "right")} | {"top": ["o" * 10] + ["o" + "." * 8 + "o"] * 8 + ["o" * 10]}, 0, **J)
    for x in (1, -1):                                                                                     # antlers: a beam and three tines a side
        for o, sz, r, z in (([3, 32], [1, 5], 38, 0), ([5.8, 35.2], [1, 6], 14, -.2), ([6.6, 36], [1, 3], 72, -.2), ([7, 40.2], [1, 3], -28, -.2), ([7.4, 39.6], [1, 3], 52, .1)):
            X = o[0] if x > 0 else -o[0] - 1; a.box(H, [X, o[1], z], [1, sz[1], 1], "t", .1 if sz[1] > 4 else 0, [0, 0, r * x], [X + .5, o[1], z + .5], **J)
        for k, (yy, r) in enumerate(((28.6, 40), (27.4, 70))): X = 4.6 if x > 0 else -7.6; a.box(H, [X, yy, -1 + k], [3, 2, 0], {f: ["lll", ".l."] for f in ("front", "back")}, 0, [0, 30 * x, r * x], [4.6 * x, yy + 1, 0], **J)
    lf = lambda w, h, k: ["".join("l" if (i + j + k) % 3 else "m" for i in range(w)) for j in range(h - 1)] + ["".join("l" if (i + k) % 2 else "." for i in range(w))]
    for k, (y, g, h) in enumerate(((21.6, 0, 3), (19.6, .7, 3))):                                            # leaf mantle in two rows
        W = 10 + 2 * k; a.box("armorBody", [-W / 2, y, -3 - g], [W, h, 1], {"front": [r[:W // 2 - 1 - k] + "." * (2 + 2 * k) + r[W // 2 + 1 + k:] for r in lf(W, h, k)], "back": lf(W, h, k), "top": ["l" * W]}, 0, [-8, 0, 0], [0, y + h, -3], **J); a.box("armorBody", [-W / 2, y, 2.2 + g], [W, h, 1], {f: lf(W, h, k + 1) for f in ("front", "back")} | {"top": ["l" * W]}, 0, [8, 0, 0], [0, y + h, 3], **J)
        a.box("armorRightArm", [-9.2 - g, y + .4, -3.2], [5, h, 6], {"front": lf(5, h, k), "back": lf(5, h, k), "right": lf(6, h, k + 2), "left": lf(6, h, k + 2), "top": solid(5, 6, "l")}, 0, [0, 0, 6 + 6 * k], [-5, 22, 0])
    cl = ["m" * 10] * 16; cl = ["".join("l" if (x * 5 + y * 3) % 13 == 0 else c for x, c in enumerate(r)) for y, r in enumerate(cl)]; cut = rag(10, 16, "m", 5, 21); cl = ["".join(c if q == "m" else "." for c, q in zip(r, k)) for r, k in zip(cl, cut)]
    sheetbox(a, "armorBody", [-5, 5, 2.9], [10, 16, 1], cl, [9, 0, 0], [0, 21, 3], False)
    a.box("armorBody", [-1, 21, -4], [2, 2, 1], "g", 0, **J); skirt(a, "m", "l", 7, 12.2, 8, n=3)
    a.box("armorRightLeg", [-5.6, 7, -1], [1, 4, 3], "b", 0, None, None, mirror=False)
    return a

GROUP1 = [("Paladin", paladin, ("#f0ece0", "#4a4d5c", "#d9a93c", "#565a70", "#6a4a30"), "charlotte", "#d9bb6a", "#2c5fa8"), ("Assassin", assassin, ("#2b2a36", "#3d3a48", "#9a2430", "#24232c", "#4a3830"), "folgen", "#2b2a35", "#8a3a2a"),
          ("Berserker", berserker, ("#6a5038", "#6a5038", "#a8322c", "#4a3a30", "#5a3d28"), "asta", "#a8402c", "#3a7a4a"), ("Mage", wizard, ("#2f3f8a", "#d8d0e8", "#e0b84a", "#2b2233", "#3a2a40"), "noelle", "#c9ccd8", "#4a3a9a"),
          ("Samurai", samurai, ("#a02a2a", "#e6e0d4", "#d9a93c", "#2f2c38", "#241f26"), "hinata", "#2b2a35", "#5a3d28"), ("Druid", druid, ("#4a5a34", "#b8a680", "#c98a3a", "#4f3f2c", "#5a4028"), "shizu", "#8a5a34", "#3f8a3a")]
def sheet(group, path):
    cells = []
    for n, f, c, head, hair, iris in group:
        s = base(c, HUMAN, hair, head, (iris, "#%02x%02x%02x" % ramp(iris)[4])); a = f(s); note(n, s.img); stem = os.path.join(D, "class_" + n.lower()); s.save(stem + ".png")
        cells.append((n, turnaround(quads(s, a, stem + "_parts"), 11, size=(30, 47), center=(0, 20, 0), yaws=(0, 35, 180)).convert("RGB"))); print("  boxes", sum(map(len, a.cubes.values())))
    grid(cells, 2, path)
if __name__ == "__main__": sheet(GROUP1, os.path.join(D, "sheet_classes1.png"))
