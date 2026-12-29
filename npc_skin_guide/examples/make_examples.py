"""Three finished NPCs made with tools/skin_kit.py. Run: python make_examples.py   (writes the .png / .geo.json files and preview_*.png next to this file)"""
import math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, "..", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround
out = lambda n: os.path.join(D, n)
SKIN = ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"]

def asta():
    s = Skin({"s": SKIN, "h": ramp("#b9bac6", .95), "k": ramp("#2b2a35", 1.2), "K": ramp("#3d3b49", 1.1), "g": ramp("#d9a93c"), "n": ramp("#343c5e", 1.1), "b": ramp("#7a4a2c", 1.1), "w": ramp("#d8d6de"), "t": ramp("#5b5d72")})
    paint_head(s, "asta", "#1d5a3c", "#54b06a", "#3a3a48", "#b4b6c6")
    # body: right 4 | front 8 | left 4 | back 8
    s.strip("body", ["ssss|ttsssst" "t|ssss|tttttttt", "tttt|tttsst" "tt|tttt|tttttttt"] + ["tttt|tttttttt|tttt|tttttttt"] * 7 + ["bbbb|bbbggbbb|bbbb|bbbbbbbb", "nnnn|nnnnnnnn|nnnn|nnnnnnnn", "nnnn|nnnnnnnn|nnnn|nnnnnnnn"], seed=3)
    s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    # overlay: the short Black Bulls robe. Open at the front, ragged hem, gold edge = it reads as a separate garment
    s.strip("body", ["KKKK|KKKggKKK|KKKK|KKKKKKKK", "KKKK|KKg..gKK|KKKK|KKKKKKKK", "KKKK|KKg..gKK|KKKK|KwKKKKwK", "KKKK|Kg....gK|KKKK|KwwwwwwK", "KKKK|Kg....gK|KKKK|KKwkkwKK", "KKKK|Kg....gK|KKKK|KKwwwwKK", "KKKK|g......g|KKKK|KKKwwKKK", "gggg|g......g|gggg|gggggggg"] + ["....|........|....|........"] * 4, over=True, seed=8)
    s.cap("body", "top", ["KKKKKKKK", "KKKKKKKK", "KKKKKKKK", "KKg..gKK"], over=True)
    # arm (4 wide): right=outside 4 | front 4 | left=inside 4 | back 4. Mirrored to the left arm
    s.strip("arm_r", ["ssss|ssss|ssss|ssss"] * 8 + ["bbbb|bbbb|bbbb|bbbb", "bbbb|bbbb|bbbb|bbbb", "ssss|ssss|ssss|ssss", "ssss|ssss|ssss|ssss"], seed=5, folds=.12)
    s.cap("arm_r", "top", ["KKKK"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", ["KKKK|KKKK|KKKK|KKKK", "KKKK|KKKK|KKKK|KKKK", "KKKK|KKKK|KKKK|KKKK", "gggg|gggg|....|gggg"] + ["....|....|....|...."] * 4 + ["wwww|wwww|....|wwww"] + ["....|....|....|...."] * 3, over=True, seed=7); s.cap("arm_r", "top", ["KKKK"] * 4, over=True)
    s.strip("leg_r", ["nnnn|nnnn|nnnn|nnnn"] * 7 + ["bbbb|bbbb|bbbb|bbbb"] * 4 + ["kkkk|kkkk|kkkk|kkkk"], seed=6); s.cap("leg_r", "top", ["nnnn"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 6 + ["bbbb|bbbb|bbbb|bbbb", "bb.b|b.bb|b.bb|bb.b"] + ["....|....|....|...."] * 2 + ["gbbg|bggb|....|bbbb", "....|....|....|...."], over=True, seed=2, lift=1)
    s.save(out("asta.png"))
    # spikes: wide wedges that fan out ALL ROUND the skull, like the anime. Every piece is narrower than the one before and all pieces of a spike turn on one pivot.
    # Never equal sticks in a row (= a crown), never all leaning to the middle (= an onion), never a perfect mirror (= a helmet).
    e = Armour({"h": s.mats["h"]}, 128)
    def spike(n, yaw, lean, sizes):                                                           # yaw 0 = front, 90 = his right side, 180 = back; lean 0 = straight up, 90 = flat outwards
        a = math.radians(yaw); r = min(2.4 / max(abs(math.sin(a)), abs(math.cos(a))), 2.9) * min(1, lean / 45)
        x, y, z = round(-math.sin(a) * r, 2), round(30.9 - max(0, lean - 30) * .035, 2), round(-math.cos(a) * r, 2); top = y - 1
        for k, (wide, tall) in enumerate(sizes): e.box("armorHead", [x - wide / 2, top, z - wide / 2], [wide, tall, wide], "h", 0, [lean, yaw, 0], [x, y, z], seed=n + k, mirror=False, lift=k - 1); top += tall - .25
    big, mid, small = ((4, 3), (4, 2), (3, 2), (2, 2), (1, 2)), ((4, 2), (4, 2), (3, 2), (2, 1), (1, 2)), ((4, 2), (3, 1), (2, 1), (1, 2))
    for n, a in enumerate(((160, 6, big), (34, 30, big), (-30, 34, mid), (76, 44, big), (-72, 49, big), (178, 42, big), (126, 58, mid), (-128, 54, big), (2, 24, mid), (94, 74, mid), (-96, 78, mid), (150, 76, small), (-157, 72, mid), (-12, 46, small))): spike(n * 5, *a)
    e.save(out("pmx_asta_spikes"), kit=True); return skin_quads(s.img, False) + geo_quads(out("pmx_asta_spikes.geo.json"), e.img), s

def noelle():
    s = Skin({"s": SKIN, "h": ramp("#c4c3d6", .9), "B": ramp("#3a4fa8", 1.1), "w": ramp("#dcdbe8", .8), "b": ramp("#6b4632", 1.1), "K": ramp("#33313f", 1.2), "g": ramp("#d9a93c"), "v": ramp("#8a5fc0")}, slim=True)
    paint_head(s, "noelle", "#6d3a78", "#c679bd", "#6a5f80", "#b5afc9")
    s.strip("body", ["wwww|wwwsswww|wwww|wwwwwwww", "wwww|BwwwwwwB|wwww|BBBBBBBB"] + ["BBBB|BBBwwBBB|BBBB|BBBBBBBB"] * 4 + ["BBBB|BBBwwBBB|BBBB|BBBBBBBB", "bbbb|bbbggbbb|bbbb|bbbbbbbb"] + ["BBBB|BBBBBBBB|BBBB|BBBBBBBB"] * 4, seed=4)
    s.cap("body", "top", ["wwwwwwww"] * 4); s.cap("body", "bottom", ["BBBBBBBB"] * 4)
    s.strip("body", ["KKKK|KKKggKKK|KKKK|KKKKKKKK", "KKKK|KKg..gKK|KKKK|KwKKKKwK", "KKKK|Kg....gK|KKKK|KwwwwwwK", "KKKK|g......g|KKKK|KKwKKwKK", "gKKK|........|KKKg|KKwwwwKK", ".ggg|........|ggg.|KKKwwKKK", "....|........|....|gggggggg", "....|........|....|........"] + ["BBBB|BBBBBBBB|BBBB|BBBBBBBB"] * 3 + ["wwww|wwwwwwww|wwww|wwwwwwww"], over=True, seed=10)
    s.cap("body", "top", ["KKKKKKKK", "KKKKKKKK", "KKKKKKKK", "KKg..gKK"], over=True)
    s.strip("arm_r", ["wwww|www|wwww|www"] * 9 + ["wwww|www|wwww|www", "ssss|sss|ssss|sss", "ssss|sss|ssss|sss"], seed=5); s.cap("arm_r", "top", ["www"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    s.strip("arm_r", ["KKKK|KKK|KKKK|KKK", "KKKK|KKK|....|KKK", "gggg|gg.|....|.gg"] + ["....|...|....|..."] * 5 + ["wwww|www|wwww|www", "BBBB|BBB|BBBB|BBB", "....|...|....|...", "....|...|....|..."], over=True, seed=3, lift=1); s.cap("arm_r", "top", ["KKK"] * 4, over=True)
    s.strip("leg_r", ["BBBB|BBBB|BBBB|BBBB", "ssss|ssss|ssss|ssss", "ssss|ssss|ssss|ssss", "ssss|ssss|ssss|ssss"] + ["bbbb|bbbb|bbbb|bbbb"] * 7 + ["KKKK|KKKK|KKKK|KKKK"], seed=6, folds=.2); s.cap("leg_r", "top", ["BBBB"] * 4); s.cap("leg_r", "bottom", ["KKKK"] * 4)
    s.strip("leg_r", ["BBBB|BBBB|BBBB|BBBB", "wBBw|BwBB|BBwB|BBwB", ".ww.|w.ww|ww.w|ww.w", "....|....|....|....", "bbbb|bbbb|bbbb|bbbb", "b..b|.gg.|b..b|b..b"] + ["....|....|....|...."] * 6, over=True, seed=12)
    s.save(out("noelle.png"))
    # twin tails: two 3D locks on the head, same pixel size as the skin (an "extra", not a texture trick)
    a = Armour({"h": s.mats["h"], "v": s.mats["v"]}, 64); tail = lambda w, h, t: [("h" * w)] * (h - t) + ["h" * (w - 1) + "."] * (t - 1) + ["." * (w - 1) + "h" if w > 1 else "h"]
    for sx in (1, -1):
        x = -7.5 if sx > 0 else 4.5; a.box("armorHead", [x, 29, -1], [3, 2, 3], "v", .15, seed=2)
        a.box("armorHead", [x, 18, -1], [3, 11, 3], {f: tail(3, 11, 1) for f in ("front", "back", "left", "right")} | {"top": ["hhh"] * 3}, .3, [0, 0, 9 * sx], [x + 1.5, 29, .5], seed=3 + sx)
        a.box("armorHead", [x + .5, 10, -.5], [2, 9, 2], {f: tail(2, 9, 3) for f in ("front", "back", "left", "right")}, .25, [0, 0, 5 * sx], [x + 1.5, 29, .5], seed=6 + sx)
    a.save(out("pmx_noelle_tails"), kit=True); return skin_quads(s.img, True) + geo_quads(out("pmx_noelle_tails.geo.json"), a.img), s

def charlotte():
    s = Skin({"s": SKIN, "h": ramp("#d9bb6a", 1), "n": ramp("#2c4f86", 1.1), "w": ramp("#d5d8e4", .8), "k": ramp("#2b3040", 1.2), "g": ramp("#d9a93c"), "v": ramp("#7fa3d8")}, slim=True)
    paint_head(s, "charlotte", "#23508e", "#6fa8e0", "#6b5128", "#aab4cc")
    s.strip("body", ["nnnn|nnnssnnn|nnnn|nnnnnnnn"] + ["nnnn|nnnnnnnn|nnnn|nnnnnnnn"] * 6 + ["kkkk|kkkggkkk|kkkk|kkkkkkkk"] + ["nnnn|nnnwwnnn|nnnn|nnnnnnnn"] * 4, seed=4); s.cap("body", "top", ["nnnnnnnn"] * 4); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    s.strip("body", ["....|.wwwwww.|....|........", "....|..wwww..|....|........"] + ["....|........|....|........"] * 6 + ["nnnn|nnn..nnn|nnnn|nnnnnnnn"] * 2 + ["nnnn|nnw..wnn|nnnn|nnnnnnnn", "wwww|www..www|wwww|wwwwwwww"], over=True, seed=5)
    s.strip("arm_r", ["nnnn|nnn|nnnn|nnn"] * 7 + ["wwww|www|wwww|www"] * 3 + ["kkkk|kkk|kkkk|kkk"] * 2, seed=5); s.cap("arm_r", "top", ["nnn"] * 4); s.cap("arm_r", "bottom", ["kkk"] * 4)
    s.strip("arm_r", ["....|...|....|..."] * 5 + ["wwww|www|wwww|www", "n..n|n.n|n..n|n.n"] + ["....|...|....|..."] * 5, over=True, seed=3)
    s.strip("leg_r", ["nnnn|nnnn|nnnn|nnnn"] * 2 + ["kkkk|kkkk|kkkk|kkkk"] * 10, seed=6); s.cap("leg_r", "top", ["nnnn"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", ["nnnn|nnn.|.nnn|nnnn", "nnnn|nnn.|.nnn|nnnn", "wnnw|nnw.|.wnn|nnnn", ".ww.|ww..|..ww|wwww"] + ["....|....|....|...."] * 8, over=True, seed=8); s.save(out("charlotte.png"))
    a = Armour({"p": ramp("#b9c2d6", 1.15), "q": ramp("#8f9ab6", 1.2), "g": ramp("#d9a93c", 1.1), "n": s.mats["n"], "v": ramp("#4f8fe0", 1.2)})
    chest = ["gppppppg", "pgppppgp", "ppgppgpp", "pppggppp", "pppggppp", ".pppppp.", ".qppppq.", "..gggg.."]; back = ["gppppppg"] + ["pppppppp"] * 5 + ["qqqqqqqq", "gggggggg"]; side = ["p..p", "pqqp", "pppp", "pppp", "pppp", "qppq", "qqqq", "gggg"]
    a.box("armorBody", [-4, 16, -2], [8, 8, 4], {"front": chest, "back": back, "left": side, "right": side}, .55, seed=3)                         # breastplate shell
    a.box("armorBody", [-3.5, 18.4, -3.35], [7, 4, 1], {"front": ["pppgppp", "ppgvgpp", "qppgppq", ".qqqqq."], "top": ["ppppppp"], "left": ["p", "p", "q", "."], "right": ["p", "p", "q", "."], "bottom": ["qqqqqqq"]}, .1, seed=5)   # raised chest plate + gem
    cape = ["nnnnnnnnnn"] * 4 + ["nnnnggnnnn", "nnngnngnnn", "nngnggngnn", "nnngnngnnn", "nnnnggnnnn"] + ["nnnnnnnnnn"] * 6 + ["gggggggggg"]
    a.box("armorBody", [-5, 7.6, 2.9], [10, 16, 1], {"front": ["n" * 10] * 16, "back": cape, "left": ["n"] * 16, "right": ["n"] * 16}, 0, [-5, 0, 0], [0, 24, 3], seed=6)
    plate = lambda w: ["g" + "p" * (w - 2) + "g"]
    a.box("armorRightArm", [-8.6, 20.6, -2.5], [5, 4, 5], {f: ["ppppp", "ppppp", "qpppq", "ggggg"] for f in ("front", "back", "right")} | {"top": ["gpppp", "gpppp", "gpppp", "gpppp", "gpppp"]}, .2, [0, 0, 8], [-5, 24, 0], seed=2)          # pauldron
    a.box("armorRightArm", [-8.9, 18.7, -2.5], [4, 2, 5], {f: ["q" * w, "g" * w] for f, w in (("front", 4), ("back", 4), ("right", 5))}, .05, [0, 0, 14], [-5, 24, 0], seed=4)   # second lame under it
    a.box("armorRightArm", [-7, 12, -2], [3, 5, 4], {"front": ["ggg", "ppp", "pqp", "ppp", "ggg"], "back": ["ggg", "ppp", "pqp", "ppp", "ggg"], "right": ["gggg", "pppp", "pqqp", "pppp", "gggg"], "left": ["gggg", "qqqq", "qqqq", "qqqq", "gggg"]}, .4, seed=7)   # gauntlet
    tas = {f: r for f, r in (("right", ["gggggg", "pppppp", "pppppp", "pqppqp", "qqqqqq", ".gggg."]), ("left", ["qqqqqq"] * 5 + [".qqqq."]), ("front", ["g", "p", "p", "p", "q", "."]), ("back", ["g", "p", "p", "p", "q", "."]), ("top", ["g"] * 6))}
    a.box("armorRightLeg", [-5.2, 7, -3], [1, 6, 6], tas, .1, [0, 0, 16], [-4.2, 13, 0], seed=3)                                                        # hip plate, hinged outward
    boot = {"front": ["gppg", ".gg.", "pppp", "pqqp", "pppp", "pppp", "gggg"], "right": ["pppp", "....", "pppp", "pqqp", "pppp", "pppp", "gggg"], "left": ["qqqq", "....", "qqqq", "qqqq", "qqqq", "qqqq", "gggg"], "back": ["pppp", "....", "qqqq", "pppp", "pppp", "pppp", "gggg"], "bottom": ["qqqq"] * 4}
    a.box("armorRightBoot", [-4, 0, -2], [4, 7, 4], boot, .45, seed=8); a.save(out("charlotte_armour")); a.save(out("pmx_charlotte_armour"), kit=True); return skin_quads(s.img, True), skin_quads(s.img, True) + geo_quads(out("charlotte_armour.geo.json"), a.img), s

if __name__ == "__main__":
    q, _ = asta(); turnaround(q, 12, size=(28, 44), center=(0, 20, 0)).save(out("preview_asta.png")); q, _ = noelle(); turnaround(q, 12).save(out("preview_noelle.png"))
    q, r, _ = charlotte(); turnaround(q, 12, size=(28, 36)).save(out("preview_charlotte.png")); turnaround(r, 12, size=(28, 36)).save(out("preview_charlotte_armour.png")); print("ok")
