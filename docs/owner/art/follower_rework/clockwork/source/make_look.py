"""Clockwork Golem: skin + cube pieces, PREVIEW ONLY. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback, not Blender, not Blockbench).
python3 -B make_look.py   -> ../model/clockwork*.png, *.geo.json"""
import json, os, sys
from collections import defaultdict
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6))
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from PIL import Image
from skin_kit import Skin, Armour, ramp

# b bronze (outer plates only), d dark iron (joints, inner surfaces), g brass, k copper, s blue-grey steel, c crimson cloth, w cream cloth and dial, v steam, a amber light (the only thing that glows)
M = {"b": ramp("#a9744a", 1.05), "d": ramp("#3f3338", 1.15), "g": ramp("#dcaa4a", 1.0), "k": ramp("#b9572f", 1.0), "s": ramp("#7c8896", 1.0), "c": ramp("#9c2833", 1.0), "w": ramp("#e2d6b6", .75), "v": ramp("#d9d4cf", .6), "a": ["#c85a12", "#f0861c", "#ffae38", "#ffd674", "#fff3c0"]}
AMBER = {tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) for h in M["a"]}

# ---------------------------------------------------------------- the skin
def skin():
    s = Skin(M)
    row = lambda r, f, l, b: "|".join((r, f, l, b)); N8, N4 = "........", "...."
    s.strip("head", [row(N8.replace(".", "b"), "bbbkkbbb", N8.replace(".", "b"), "bbbkkbbb")] * 2 + [row("dddddddd", "dddddddd", "dddddddd", "dddddddd"),
                     row("bbbbddbb", "dddddddd", "bbddbbbb", "bbbddbbb"), row("bbbbddbb", "dddddddd", "bbddbbbb", "bbbddbbb"), row("bbbbbbbb", "bddddddb", "bbbbbbbb", "bbbbbbbb"),
                     row("dbbbbbbb", "bkdkdkdb", "bbbbbbbd", "bbbbbbbb"), row("ssssssss", "ssssssss", "ssssssss", "ssssssss")], seed=3, folds=.12)
    for x in (1, 2, 5, 6):                                     # two lamps behind the slit: 2 wide, 2 high, hot towards the nose
        for y, lv in ((4, 3 if x in (2, 5) else 2), (5, 2 if x in (2, 5) else 1)): s.px("head", "front", x, y, ("a", lv))
    s.cap("head", "top", ["bbbkkbbb"] * 8); s.cap("head", "bottom", ["dddddddd"] * 8)
    hat = [N8 + "|" + f + "|" + N8 + "|" + b for f, b in (("...kk...", "...kk..."), ("...kk...", "...kk..."), ("bbbkkbbb", "...kk..."), ("b......b", "...kk..."), ("........", "...kk..."), ("b......b", "........"), ("bb....bb", "........"), (".b....b.", "........"))]
    hat = [("bb....bb" if y in (0, 1) else "bbbbbbbb" if y == 2 else ".....bbb" if y < 6 else ".......b") + h[8:18] + ("bb....bb" if y in (0, 1) else "bbbbbbbb" if y == 2 else "bbb....." if y < 6 else "b.......") + h[26:] for y, h in enumerate(hat)]
    s.strip("head", hat, over=True, seed=5, folds=.1, lift=1)
    s.strip("body", [row("dddd", "bbbbbbbb", "dddd", "bbbbbbbb")] * 2 + [row("dddd", "bddddddb", "dddd", "bddddddb")] * 5 + [row("dddd", "bbddddbb", "dddd", "bbbbbbbb"),
            row("dsds", "dkddddkd", "sdsd", "dkddddkd"), row("dddd", "dkddddkd", "dddd", "dkddddkd"), row("kkkk", "kkkkkkkk", "kkkk", "kkkkkkkk"), row("cccc", "cccccccc", "cccc", "cccccccc")], seed=2, folds=.14)
    s.cap("body", "top", ["dddddddd"] * 4); s.cap("body", "bottom", ["dddddddd"] * 4)
    s.strip("body", [N4 + "|" + "s......s" + "|" + N4 + "|" + "s......s"] + [N4 + "|" + "b......b" + "|" + N4 + "|" + "b......b"] * 6 + [N4 + "|bb....bb|" + N4 + "|bb....bb"] + [N4 + "|" + N8 + "|" + N4 + "|" + N8] * 2 + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk", "cccc|cccccccc|cccc|cccccccc"], over=True, seed=7, folds=.1, lift=1)
    s.strip("arm_r", ["bbbb|bbbb|bbbb|bbbb"] * 3 + ["dddd|dddd|dddd|dddd"] * 2 + ["dssd|dssd|dssd|dssd"] + ["dddd|dddd|dddd|dddd"] * 6, seed=4, folds=.14)
    s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["dddd"] * 4)
    s.strip("arm_r", ["....|....|....|...."] * 4 + ["ssss|ssss|ssss|ssss"] + ["....|....|....|...."] * 7, over=True, lift=0)
    s.strip("leg_r", ["cccc|cccc|cccc|cccc"] + ["bbbb|bbbb|bbbb|bbbb"] * 3 + ["dddd|dddd|dddd|dddd", "dsds|dssd|sdsd|dssd", "dddd|dddd|dddd|dddd"] + ["bbbb|bbbb|bbbb|bbbb"] * 3 + ["dddd|dddd|dddd|dddd"] * 2, seed=6, folds=.14)
    s.cap("leg_r", "top", ["dddd"] * 4); s.cap("leg_r", "bottom", ["dddd"] * 4)
    s.strip("leg_r", ["....|....|....|....", "bbbb|bbbb|bbbb|bbbb", "bsbb|bssb|bbsb|bbbb", "kkkk|kkkk|kkkk|kkkk"] + ["....|....|....|...."] * 8, over=True, lift=1)
    im = s.save(os.path.join(OUT, "clockwork.png")); glow(im, "clockwork_glow.png")

def glow(im, name):
    g = Image.new("RGBA", im.size); n = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3] and p[:3] in AMBER: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name)); full = sum(1 for p in im.get_flattened_data() if p[3]); print(name, f"{n} lit texels, {n / full:.1%} of the painted ones")

# ---------------------------------------------------------------- the pieces
WHEEL, COG = (-.6, 17.4), (5.7, 23)                       # centres of the great wheel and of the small cog that meshes with it
class Pieces(Armour):
    """skin_kit's Armour with free bone names (moving groups) and shared texture blocks."""
    BONE = {"x_head": (None, [0, 24, 0]), "x_body": (None, [0, 24, 0]), "turn_wheel": ("x_body", [*WHEEL, 8.6]), "turn_cog": ("x_body", [*COG, 8.6]), "turn_key": ("x_body", [*WHEEL, 12]), "sway_sash_front_r": ("x_body", [-2.5, 13, -4.8]), "sway_sash_front_l": ("x_body", [2.5, 13, -4.8]), "sway_sash_side": ("x_body", [5, 13, 0]), "sway_sash_back": ("x_body", [0, 13, 3]),
            **{k: (None, v[1]) for k, v in Armour.PIV.items()}}
    def __init__(self): super().__init__(M); self.cubes = defaultdict(list)
    def again(self, bone, rot, pivot, move=(0, 0, 0)):          # the last cube once more, turned or moved, same texels
        c = dict(self.cubes[bone][-1]); c["origin"] = [a + b for a, b in zip(c["origin"], move)]; c["rotation"], c["pivot"] = list(rot), list(pivot); self.cubes[bone].append(c)
    def write(self, stem):
        need = [b for b in self.BONE if self.cubes.get(b)]; need = ["x_body"] * (any(self.BONE[b][0] for b in need) and "x_body" not in need) + need
        bones = [{"name": b, **({"parent": self.BONE[b][0]} if self.BONE[b][0] else {}), "pivot": self.BONE[b][1], "cubes": self.cubes.get(b, [])} for b in need]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + stem, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.25, 0]}, "bones": bones}]}, open(os.path.join(OUT, stem + ".geo.json"), "w"), indent=1)
        self.img.save(os.path.join(OUT, stem + ".png")); stem.endswith("parts") and glow(self.img, stem + "_glow.png"); n = sum(len(b["cubes"]) for b in bones); print(stem, n, "cubes"); return n

def plate(w, h, d, fill="b", edge="b", rows=None, trim="bottom"):
    """a plain plate; `edge` paints the chosen edge rows of every side face"""
    def side(n): return [(edge if (y == h - 1 and "bottom" in trim) or (y == 0 and "top" in trim) else fill) * n for y in range(h)]
    return {"front": rows or side(w), "back": side(w), "right": side(d), "left": side(d), "top": [fill * w] * d, "bottom": ["d" * w] * d}
def octagon(n, hole, depth, m="b", inner="b"):
    """an open octagon rim painted on one box; the same box turned 45 degrees gives the other four edges, so a rim costs 2 cubes"""
    def cell(x, y):
        u, v = abs(x + .5 - n / 2), abs(y + .5 - n / 2); q = max(u, v, (u + v) / 1.4142)
        return "." if (u + v) / 1.4142 > n / 2 - .7 or q < hole else inner if q < hole + 1 else m
    f = ["".join(cell(x, y) for x in range(n)) for y in range(n)]; e = [x for x in range(n) if abs(x + .5 - n / 2) < n * .21]
    return {"front": f, "back": f, **{k: ["".join(m if x in e else "." for x in range(n))] * depth for k in ("top", "bottom")}, **{k: [(m if y in e else ".") * depth for y in range(n)] for k in ("left", "right")}}

def body():
    p = Pieces(); B = "x_body"
    # ---- head: a brow plate, and on top the clock tower's stepped roof: eave, tier, open belfry with a bell, pointed cap, finial
    H = "x_head"
    p.box(H, (-5, 28.6, -5.4), (10, 2, 2), plate(10, 2, 2, rows=["bbbbkkbbbb", "bbbbkkbbbb"]), rot=(-14, 0, 0), pivot=(0, 30, -4.5))
    p.box(H, (-5, 31.8, -5), (10, 1, 10), {**plate(10, 1, 10, "k"), "top": ["b" * 10] * 10}); p.box(H, (-4, 32.8, -4), (8, 2, 8), plate(8, 2, 8, "d", "b", trim="top"))
    arch = ["bddb", "bggb", "bggb"]; p.box(H, (-2, 34.8, -2), (4, 3, 4), {**{f: arch for f in ("front", "back", "left", "right")}, "top": ["dddd"] * 4})
    p.box(H, (-3, 37.8, -3), (6, 1, 6), plate(6, 1, 6, "k")); p.box(H, (-2, 38.8, -2), (4, 2, 4), plate(4, 2, 4)); p.box(H, (-1, 40.8, -1), (2, 3, 2), {**{f: ["gg", "bb", "bb"] for f in ("front", "back", "left", "right")}, "top": ["gg"] * 2})
    # ---- chest: barrel plate, a real cog (a square and the same square turned) seated in it, on it today's cream clock face, two dark hands, and the amber lamp as the hub
    c = (0, 19.4)
    p.box(B, (-5, 14.6, -4.6), (10, 9, 2), {**plate(10, 9, 2, "b", "b"), "front": ["sbbbbbbbbs"] + ["bbbbbbbbbb"] * 7 + ["sbbbbbbbbs"]})
    p.box(B, (-4, c[1] - 4, -5.3), (8, 8, 1), plate(8, 8, 1, "g", "g"), inflate=-.1); p.again(B, (0, 0, 45), (*c, -5), (0, 0, -.06))
    dial = ["..ddddd..", ".dwwwwwd.", "dwwwwwwwd", "dwwwwwwwd", "ddwwwwwdd", "dwwwwwwwd", "dwwwdwwwd", ".dwwwwwd.", "..ddddd.."]
    p.box(B, (-4.5, c[1] - 4.5, -6), (9, 9, 1), {"front": dial, "top": ["..ddddd.."], "bottom": ["..ddddd.."], "left": [q for q in "..ddddd.."], "right": [q for q in "..ddddd.."]}, inflate=-.15, lift=1)
    p.box(B, (-1.5, c[1] - 1.5, -6.9), (3, 3, 1), "a", lift=0); u, v = p.cubes[B][-1]["uv"]
    for y, r in enumerate(("131", "343", "131")):              # the lamp: hot heart, darker rim
        for x, l in enumerate(r): p.img.putpixel((u + 1 + x, v + 1 + y), (*p.mats["a"][int(l)], 255))
    p.box(B, (-.5, c[1] + .9, -6.5), (1, 3, 1), "d", inflate=-.12, rot=(0, 0, 0), pivot=(*c, -6)); p.box(B, (-.5, c[1] + .9, -6.45), (1, 2, 1), "d", inflate=-.02, rot=(0, 0, 120), pivot=(*c, -6))
    # the blue-grey neck ring with rivets; the belt with a steel buckle
    p.box(B, (-5, 23.4, -5), (10, 1, 10), {f: ["sgssssssgs"] for f in ("front", "back", "left", "right")} | {"top": ["s" * 10] * 10, "bottom": ["d" * 10] * 10}, inflate=-.05)
    p.box(B, (-5, 12.4, -4.4), (10, 2, 7), {**plate(10, 2, 7, "d", "d"), "front": ["kkksggskkk", "dddsggsddd"], "back": ["dddddddddd"] * 2})
    # boiler with today's framed copper hatch in the middle of the back, behind the open wheel; one pipe carries both smokestacks, upright behind the shoulders
    p.box(B, (-4, 13.6, 2.4), (8, 10, 4), plate(8, 10, 4, "d", "b", trim="topbottom")); x, y = WHEEL
    p.box(B, (x - 3.5, y - 3.5, 6), (7, 7, 1), {**plate(7, 7, 1, "d", "d"), "back": ["dkkkkkd"] + ["kkkkkkk"] * 5 + ["dkkkkkd"]})
    p.box(B, (-9, 21, 5.4), (18, 2, 2), plate(18, 2, 2, "d", "d"))
    for s in (-1, 1):
        p.box(B, (s * 9.6 - 1.5, 20.6, 5.2), (3, 9, 3), {**{f: ["ddd"] * 6 + ["kkk"] + ["ddd"] * 2 for f in ("front", "back", "left", "right")}, "bottom": ["ddd"] * 3}, seed=2); p.box(B, (s * 9.6 - 2, 29.6, 4.7), (4, 1, 4), {**{f: ["gggg"] for f in ("front", "back", "left", "right")}, "top": ["gggg", "gddg", "gddg", "gggg"], "bottom": ["dddd"] * 4})
    # ---- the great wheel: an octagon rim, four bars that are spokes and wide square teeth in one, a hub. The small cog is a square twice
    W, wc = "turn_wheel", (*WHEEL, 8.6); x, y = WHEEL
    p.box(W, (x - 6, y - 6, 7.6), (12, 12, 2), octagon(12, 4.2, 2), rot=(0, 0, 0), pivot=wc); p.cubes[W][-1]["inflate"] = 0; p.again(W, (0, 0, 45), wc); p.cubes[W][-1]["inflate"] = -.03
    e = ["gg"] * 2 + [".."] * 10 + ["gg"] * 2
    for k in (0, 1):                                           # teeth on all eight segments, spokes on every second one
        f = ["ggg"] * 2 + [".g." if k == 0 else "..."] * 10 + ["ggg"] * 2; p.box(W, (x - 1.5, y - 7, 7.6), (3, 14, 2), {"front": f, "back": f, "left": e, "right": e, "top": ["ggg"] * 2, "bottom": ["ggg"] * 2}, rot=(0, 0, 45 * k), pivot=wc, inflate=.04); p.again(W, (0, 0, 45 * k + 90), wc)
    hub = ["ddd", "dgd", "ddd"]; p.box(W, (x - 1.5, y - 1.5, 7.3), (3, 3, 3), {**plate(3, 3, 3, "d", "d"), "back": hub, "front": hub}, rot=(0, 0, 0), pivot=wc)
    C, (x, y) = "turn_cog", COG; sq = ["ggggg", "gdddg", "gdsdg", "gdddg", "ggggg"]
    p.box(C, (x - 2.5, y - 2.5, 8.3), (5, 5, 2), {**plate(5, 5, 2, "b", "b"), "back": sq, "front": sq}, rot=(0, 0, 22), pivot=(x, y, 9.3)); p.again(C, (0, 0, 67), (x, y, 9.3), (0, 0, -.12))
    # ---- the winding key, resting at 35 degrees: a long stem, and one butterfly bow with cut corners, three units behind the wheel
    K, kc, (x, y) = "turn_key", (*WHEEL, 12), WHEEL; bow = [".ss..ss.", "s..ss..s", "s..ss..s", ".ss..ss."]
    p.box(K, (x - .5, y - .5, 9.4), (1, 1, 5), "s", rot=(0, 0, 35), pivot=kc); p.box(K, (x - 4, y - 2, 13), (8, 4, 1), {"front": bow, "back": bow, "top": [bow[0]], "bottom": [bow[3]], "left": list(".ss."), "right": list(".ss.")}, rot=(0, 0, 35), pivot=kc)
    # ---- the cloths hang from the belt, clear of the thighs, and each front half follows its own leg: crimson on the right, on the left today's brass and steel cog-weave with a cream border
    hem = lambda m, w, h: {f: [m * w] * (h - 2) + ["g" * w, m * w] for f in ("front", "back")} | {"left": [m] * h, "right": [m] * h, "top": [m * w], "bottom": [m * w]}
    weave = ["wwwww"] + ["w" + "".join("gs"[(x + y) % 4 // 2] for x in range(3)) + "w" for y in range(6)] + ["wwwww"]
    p.box("sway_sash_front_r", (-4.7, 4, -5.5), (4, 9, 1), hem("c", 4, 9), rot=(6, 0, 0), pivot=(-2.5, 13, -4.8), lift=0)
    p.box("sway_sash_front_l", (.2, 5, -5.6), (5, 8, 1), {**hem("w", 5, 8), "front": weave, "back": weave}, rot=(6, 0, 0), pivot=(2.5, 13, -4.8))
    side = ["ccccc"] * 9 + ["ggggg", "ccccc"]; p.box("sway_sash_side", (5, 2.2, -2.2), (1, 11, 5), {"left": side, "right": side, "front": ["c"] * 11, "back": ["c"] * 11, "top": ["c"] * 5}, rot=(0, 0, -7), pivot=(5, 13, 0))
    p.box("sway_sash_back", (-4, 4, 3), (8, 9, 1), hem("c", 8, 9), rot=(5, 0, 0), pivot=(0, 13, 3))
    return p.write("clockwork_parts")

def armour():
    p = Pieces(); R, L = "armorRightArm", "armorLeftArm"
    # both shoulders alike, as today: a sloped pad with a cog painted into the plate, and a crenellated top
    cog = ["bbggbb", "bgddgb", "bgddgb", "bbggbb"]; cren = lambda n: ["".join("b" if x % 2 == 0 else "." for x in range(n)), "k" * n]
    p.box(R, (-11, 19.6, -4), (6, 4, 8), {**plate(6, 4, 8), "front": cog}, rot=(0, 0, 5), pivot=(-6, 21, 0))
    p.box(R, (-11.3, 23.2, -4.5), (7, 2, 9), {"front": cren(7), "back": cren(7), "left": cren(9), "right": cren(9), "bottom": ["d" * 7] * 9}, rot=(0, 0, 5), pivot=(-6, 21, 0))
    # right: a piston. Dark sleeve with a framed copper panel, a brass rod with air round it, a blocky fist with four knuckles and a thumb
    frame = lambda w, h, f="d": [f * w] + [f + "k" * (w - 2) + f] * (h - 2) + [f * w]
    p.box(R, (-9, 13, -3), (6, 5, 6), {**{f: frame(6, 5) for f in ("front", "back", "left", "right")}, "top": ["dddddd"] * 6, "bottom": ["dddddd"] * 6}, mirror=False)
    p.box(R, (-7.5, 9.4, -1.5), (3, 4, 3), {f: ["ggg"] * 4 for f in ("front", "back", "left", "right")}, mirror=False)
    p.box(R, (-9.5, 5.4, -3), (7, 4, 6), {**plate(7, 4, 6), "front": ["bbbbbbb", "ddddddd", "ddddddd", "bbbbbbb"], "top": ["d" * 7] * 6}, mirror=False)
    p.box(R, (-9.5, 5.8, -4), (7, 2, 1), {f: ["b.b.b.b"] * n for f, n in (("front", 2), ("top", 1), ("bottom", 1))} | {"left": ["b"] * 2, "right": ["b"] * 2}, mirror=False, lift=1)
    p.box(R, (-4.2, 6.6, -4.6), (2, 3, 3), "b", mirror=False, lift=1)
    # left: the bracer with today's framed copper panel, and a closed iron hand round the shield's grip
    p.box(L, (3.5, 15.4, -2.5), (5, 4, 5), {**{f: frame(5, 4, "b") for f in ("front", "back", "left", "right")}, "top": ["ddddd"] * 5, "bottom": ["ddddd"] * 5}, mirror=False)
    p.box(L, (3.5, 11.2, -2.5), (5, 4, 5), {**{f: ["sssss", "ddddd", "ddddd", "ddddd"] for f in ("front", "left", "right")}, "back": ["ddddd"] * 4, "top": ["ddddd"] * 5, "bottom": ["ddddd"] * 5}, mirror=False)
    # legs: knee plate, flared greave with today's yellow panel, toe cap with today's copper sole
    p.box("armorRightLeg", (-4.6, 5.8, -3.7), (4, 3, 1), {**plate(4, 3, 1), "front": ["bssb", "bssb", "bbbb"]}, rot=(-6, 0, 0), pivot=(-2.5, 7, -3))
    p.box("armorRightBoot", (-5, 1.6, -3), (5, 4, 6), {**plate(5, 4, 6), "front": ["bbbbb", "bgggb", "bgggb", "bbbbb"], "back": ["bbbbb", "bgggb", "bgggb", "bbbbb"]}); p.box("armorRightBoot", (-5.1, 0, -4.4), (5, 2, 7), plate(5, 2, 7, "d", "k", trim="bottom"))
    return p.write("clockwork_armour")

def steam():
    """one small solid puff over each stack: two cubes. In the game these rise and shrink as the Scalding Steam passive"""
    p = Pieces()
    for x in (-1, 1): p.box("x_body", (x * 9.6 - 1.5, 31, 5.2), (3, 3, 3), "v", rot=(0, 20 * x, 0), pivot=(x * 9.6, 31, 6.7), lift=1); p.box("x_body", (x * 10.2 - 1, 34.6, 5.2), (2, 2, 2), "v", rot=(0, 50, 0), pivot=(x * 10.2, 31, 6.2), lift=1)
    return p.write("clockwork_steam")

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); n = body() + armour() + steam(); print("cubes on top of the skin:", n); assert n <= 60, "SSSR budget is 60 cubes"
