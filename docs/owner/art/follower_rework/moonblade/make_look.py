"""PREVIEW, script-made (fallback of rules 14 / 15: skin_kit.py, not Blender, not Blockbench). Writes the Moonblade Dancer's skin, 3D pieces and glow mask next to this file.
  python3 -B make_look.py            the weapons are NOT made here: weapon_snapshot/, copied from ../weapons/moonblades_v2 (real Blender)"""
import json, math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(D, *[".."] * 5, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head
import numpy as np
SKIN = ["#b98474", "#d9ab92", "#f0cdb4", "#f8dfcd", "#fff0e4"]      # his fair skin of today
M = {"s": SKIN, "h": ramp("#43345a", 1.35), "k": ramp("#a8263a", 1.2), "g": ramp("#c9ccdc", .9), "i": ramp("#3b3c8c", 1.15), "b": ramp("#3a72ae", 1.1), "e": ramp("#5a3a28", .9), "w": ramp("#cdc8e4", .75), "m": ramp("#8f94ab", 1.15), "n": ramp("#2b2745", 1.2), "o": ramp("#d2a544", 1.0),
     "l": ["#8f7bd8", "#b19ff0", "#cabdfa", "#e2daff", "#f6f3ff"]}      # l = moonlight: the only material of the glow mask; b = the blue and e = the belt leather he wears today

def skin():
    s = Skin(M); paint_head(s, "asta", "#2c6cb4", "#6cbcf4", "#231934", "#b4aecb"); [s.px("head", "front", x, y, c) for x, y, c in ((1, 6, "#eea999"), (6, 6, "#eea999"), (3, 7, "#c9807c"), (4, 7, "#c9807c"))]      # his blue eyes, cheeks and mouth
    r4, blank = lambda a, f, b=None: f"{a}|{f}|{a}|{b or a * 2}", "....|........|....|........"
    s.strip("body", [r4("bbbb", "bwssssnb"), r4("bbbb", "bbwssnbb"), r4("bbbb", "bbbwnbbb")] + [r4("bbbb", "bbbbnbbb")] * 5 + [r4("nnnn", "nnnnnnnn")] * 2 + [r4("iiii", "iiiiiiii")] * 2, seed=3)
    s.cap("body", "top", ["bbbbbbbb"] * 3 + ["bwsssswb"]); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    s.strip("body", [r4("wwww", "ww....ww", "wwwwwwww"), r4("....", ".ww..ww.", "...ww..."), r4("....", "..w.w...")] + [blank] * 5 + [blank] * 2 + [r4("iiii", "iii..iii"), r4("wwww", "www..www")], over=True, seed=8, lift=1)
    a4 = lambda m: f"{m * 4}|{m * 4}|{m * 4}|{m * 4}"
    s.strip("arm_r", [a4("b")] * 6 + [a4("s"), a4("n"), a4("n"), a4("n"), a4("s"), a4("s")], seed=5); s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", ["....|....|....|...."] * 6 + [a4("m"), "k..k|.kk.|k..k|.kk.", ".kk.|k..k|.kk.|k..k", a4("m"), "....|nn..|....|..nn", "....|....|....|...."], over=True, seed=7, lift=1)
    s.strip("leg_r", [a4("i")] * 7 + [a4("n")] * 5, seed=6); s.cap("leg_r", "top", ["iiii"] * 4); s.cap("leg_r", "bottom", ["nnnn"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 7 + ["k..k|.kk.|k..k|.kk.", ".kk.|k..k|.kk.|k..k", "k..k|.kk.|k..k|.kk.", "oooo|oooo|oooo|oooo", "m..m|mmmm|m..m|...."], over=True, seed=2, lift=1)
    s.save(os.path.join(D, "moonblade.png"))

class Parts(Armour):
    """skin_kit.Armour plus bones that move. sway_* is the name the avatars already use (client/avatarpath/AvatarWardrobe)."""
    MOVE = {"sway_hair": ("x_head", (0, 32.5, 3.5)), "sway_ribbon": ("x_head", (0, 29.5, 4.8)), "sway_coat": ("x_body", (0, 13.5, 0)), "sway_charm": ("x_body", (4.6, 14, -1.5))}
    ROOT = {"x_head": (0, 24, 0), "x_body": (0, 24, 0)}
    PIV = {**Armour.PIV, **{k: (None, v) for k, v in ROOT.items()}, **{k: v for k, v in MOVE.items()}}
    def hang(self, bone, at, segs, art, bend=0, side=0, seed=1, tip=False):
        """a chain of boxes. segs = (width, length, depth, back): back = degrees away from hanging straight down (90 = straight back, 150 = up). Each starts where the last one ends."""
        x, y, z = at
        for k, (w, l, d, a) in enumerate(segs):
            A = art[k] if isinstance(art, list) else art; tilt = side + bend * k
            self.box(bone, [x - w / 2, y - l, z - d / 2], [w, l, d], A, .03 * (len(segs) - k), [a, 0, tilt], [x, y, z], seed=seed + k, mirror=False, lift=1 - (k == len(segs) - 1))
            n = (l - .5) * np.array([math.sin(math.radians(-tilt)) * 1, -math.cos(math.radians(tilt)) * math.cos(math.radians(a)), math.cos(math.radians(tilt)) * math.sin(math.radians(a))]); x, y, z = x + n[0], y + n[1], z + n[2]
    def write(self, name, bones):
        g = []
        for b in bones:
            par, pv = self.PIV[b] if b in self.MOVE else (None, self.PIV[b][1]); g.append({"name": b, **({"parent": par} if par else {}), "pivot": list(pv), "cubes": self.cubes[b]})
        have = {b["name"] for b in g}; g = [{"name": r, "pivot": list(p)} for r, p in self.ROOT.items() if r not in have and any(b.get("parent") == r for b in g)] + g
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": self.tex, "texture_height": self.tex, "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.25, 0]}, "bones": g}]}, open(os.path.join(D, name + ".geo.json"), "w"), indent=1)
        self.img.save(os.path.join(D, name + ".png")); a = np.asarray(self.img).copy(); lit = np.zeros(a.shape[:2], bool)
        for c in self.mats["l"]: lit |= (a[..., :3] == c).all(-1) & (a[..., 3] > 0)
        a[~lit] = 0; Image.fromarray(a).save(os.path.join(D, name + "_glow.png")); used = (np.asarray(self.img)[..., 3] > 0).sum(); print(name, sum(len(b.get("cubes", [])) for b in g), "cubes, glow", f"{lit.sum() / used:.1%} of the painted surface")

def cloth(w, l, d, main="i", hem="w", trim="o", edge="lr"):
    """a coat panel: main colour, pale side edges, a gold wave near the hem."""
    f = [(hem if "l" in edge else main) + main * (w - 2) + (hem if "r" in edge else main)] * (l - 3) + [hem + "".join(trim if i % 2 else main for i in range(w - 2)) + hem, hem + trim * (w - 2) + hem, hem * w]
    return {"front": f, "back": [q[::-1] for q in f], "left": [hem * d] * l, "right": [hem * d] * l, "top": [main * w] * d, "bottom": [hem * w] * d}

def hair():
    p = Parts(M); H = "x_head"; t = lambda *a, **k: p.box(H, *a, mirror=False, **k)
    # a real headband that stands off the hair, and strands that fall over it at different angles; the forehead stays open so the red is seen
    t([-4, 29.3, -4], [8, 1, 8], {f: ["kkkkkkkk"] for f in ("front", "back", "left", "right")}, .72, seed=1, lift=1)
    t([-4.5, 26.8, -5.5], [2, 5, 1], "h", .05, [-8, 0, 17], [-3.4, 31.8, -4.8], seed=2, lift=1); t([-1.2, 28.4, -5.7], [1, 4, 1], "h", .1, [-10, 0, 14], [-.6, 32.4, -4.8], seed=5, lift=2)
    t([.6, 29.8, -5.6], [2, 3, 1], "h", .05, [-16, 0, -10], [1.4, 32.6, -4.6], seed=7, lift=1); t([3.1, 25.5, -5.3], [1, 6, 1], "h", .1, [-5, 0, -10], [3.6, 31.5, -4.8], seed=9)
    # crown: tufts pulled back towards the tie
    t([-3, 30.6, -3.6], [6, 2, 6], "h", .1, [-14, 0, 0], [0, 32, 2.5], seed=11, lift=1); t([-4.9, 29.6, -1.5], [2, 3, 5], "h", .05, [-12, 0, 14], [-4, 31, 1], seed=12); t([2.9, 29.6, -1.5], [2, 3, 5], "h", .05, [-12, 0, -14], [4, 31, 1], seed=13)
    # side locks, uneven
    t([-5.2, 22.4, -3.2], [1, 6, 2], "h", .1, [6, 0, 7], [-4.6, 28.4, -2.2], seed=14); t([4.2, 24.4, -3], [1, 4, 2], "h", .1, [4, 0, -9], [4.6, 28.4, -2], seed=15); t([-3, 22.8, 3.9], [6, 3, 1], "h", .05, [9, 0, 0], [0, 25.8, 4.4], seed=16)
    # high tail: tie, then an arc up, back and down to the waist
    p.box("sway_hair", [-1.5, 32.2, 2.6], [3, 2, 3], "k", .25, [35, 0, 0], [0, 32.6, 3.6], seed=3, mirror=False)
    p.hang("sway_hair", (0, 33.4, 4.2), [(4, 4, 3, 122), (5, 5, 4, 72), (4, 5, 3, 34), (3, 5, 3, 14), (2, 4, 2, 32)], "h", bend=2, side=-3, seed=20)
    p.hang("sway_hair", (1.4, 34, 4.2), [(2, 4, 2, 140), (1, 5, 1, 84)], "h", bend=-8, side=-16, seed=30); p.hang("sway_hair", (-1.6, 33.4, 4), [(2, 5, 1, 80)], "h", bend=6, side=22, seed=36)
    # headband ends, one long, one short
    p.box("sway_ribbon", [-1, 28.4, 4.4], [2, 2, 1], "k", .2, None, None, seed=4, mirror=False)
    p.hang("sway_ribbon", (-.8, 29.4, 5.2), [(2, 6, 1, 48), (2, 6, 1, 74)], "k", bend=8, side=24, seed=40); p.hang("sway_ribbon", (.8, 29.4, 5.2), [(2, 5, 1, 30)], "k", side=-26, seed=44)
    p.write("moonblade_parts", ["x_head", "sway_hair", "sway_ribbon"])

def armour():
    p = Parts(M); B = "armorBody"; t = lambda b, *a, **k: p.box(b, *a, mirror=False, **k)
    STRAP = ["kgbbbbbb", "nggbbbbb", "bnggbbbb", "bbnggbbb", "bbbnggbb", "bbbbnggb"]      # his silver strap with the red stud, from the left shoulder down
    # breastplate: a dark under-shell, a grey plate with a crescent, a belly plate that stands under it
    crescent = ["mmmmmmmm", "mmmlllmm", "mmllkkmm", "mmlmkkmm", "mmllkkmm", "mmmlllmm", "mmmmmmmm"]
    t(B, [-4, 16.4, -2], [8, 6, 4], {"front": ["n" * 8] * 6, "left": ["nnnn"] * 6, "right": ["nnnn"] * 6, "top": ["n" * 8] * 4, "back": STRAP}, .42, seed=2); t(B, [-4, 16.6, -3.05], [8, 7, 1], {"front": [r.replace("m", "g") if i == 0 else r for i, r in enumerate(crescent)], "left": ["m"] * 7, "right": ["m"] * 7, "top": ["g" * 8], "bottom": ["m" * 8]}, .16, seed=3, lift=1); t(B, [-3, 14.6, -2.9], [6, 2, 1], "m", .1, [-9, 0, 0], [0, 16.6, -2.4], seed=4)
    # red cord belt with a bow at his right hip
    t(B, [-4, 13, -2], [8, 2, 4], {f: ["kkkkkkkk"[:w], "eeeooeee"[:w] if w > 4 else "eeee"] for f, w in (("front", 8), ("back", 8), ("left", 4), ("right", 4))}, .62, seed=5); t(B, [-3.6, 12.6, -3.6], [2, 3, 1], "k", .1, [0, 0, 18], [-2.6, 14, -3], seed=6)
    # split coat: long at the back, one long panel on his left, one short on his right. Two pieces each, so it bends
    p.hang("sway_coat", (-2.3, 13.4, 2.6), [(4, 9, 1, 16)], [cloth(4, 9, 1, edge="l")], side=5, seed=50); p.hang("sway_coat", (2.3, 13.4, 2.6), [(4, 11, 1, 24)], [cloth(4, 11, 1, edge="r")], side=-6, seed=52)
    for x, l, a in ((4.7, 10, -20), (-4.7, 6, 17)): t("sway_coat", [x - .5, 13.4 - l, -2], [1, l, 4], {f: cloth(4, l, 1)["front"] for f in ("left", "right")} | {"front": ["w"] * l, "back": ["w"] * l, "bottom": ["w"] * 4}, .05, [0, 0, a], [x, 13.4, 0], seed=int(x + 60), lift=1)
    p.hang("sway_coat", (3.4, 13.6, -2.9), [(2, 8, 1, -12)], ["w"], side=-9, seed=70)
    # moon charm: a cord, a half-lit moon, a red tassel. His left hip only
    t("sway_charm", [4.9, 11.2, -3.2], [1, 3, 1], "k", -.2, None, None, seed=8); half = ["nnll", "nlll", "nlwl", "nnll"]
    t("sway_charm", [3.4, 7.6, -4.7], [4, 4, 4], {"front": half, "back": [r[::-1] for r in half], "left": ["llll", "lwll", "lllw", "llll"], "right": ["nnnn", "ninn", "nnni", "nnnn"], "top": ["nnll"] * 4, "bottom": ["nnll"] * 4}, 0, [0, -20, 0], [5.4, 9.6, -2.7], seed=9, lift=0); t("sway_charm", [4.9, 4.6, -3.2], [1, 3, 1], "k", .1, None, None, seed=10)
    # wide sleeves with a pale hem; a layered crescent pauldron on the right shoulder only
    p.box("armorRightArm", [-8, 17.4, -2], [4, 6, 4], {f: ["gggg", "mmmm"] + ["bbbb"] * 4 for f in ("front", "back", "left", "right")} | {"top": ["gggg"] * 4, "bottom": ["nnnn"] * 4}, .38, seed=11); p.box("armorRightArm", [-8.7, 15.6, -2.5], [5, 2, 5], {f: ["wwwww", "owowo"] for f in ("front", "back", "left", "right")} | {"bottom": ["nnnnn"] * 5, "top": ["wwwww"] * 5}, .22, [0, 0, 5], [-6, 17.6, 0], seed=12, lift=1)
    t("armorRightArm", [-9, 22.6, -2.5], [5, 2, 5], {f: ["ggggg", "mmmmm"] for f in ("front", "back", "left", "right")} | {"top": ["ggggg"] * 5}, .25, [0, 0, 10], [-5, 23.4, 0], seed=13); t("armorRightArm", [-9.6, 20.6, -2], [1, 3, 4], {"right": ["mllm", "lmmm", "mllm"], "front": ["g"] * 3, "back": ["g"] * 3, "top": ["g"] * 4}, .3, [0, 0, 20], [-9, 23, 0], seed=14)
    # hakama: full at the knee, tied under it
    p.box("armorRightLeg", [-4, 4.8, -2], [4, 6, 4], {f: ["eeee"] + ["iiii"] * 3 + ["wwww", "kkkk"] for f in ("front", "back", "left", "right")} | {"bottom": ["nnnn"] * 4}, .42, seed=15)
    p.write("moonblade_armour", ["armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg", "sway_coat", "sway_charm"])

def specs():
    # tilt 100, the lengths and the grips are worked out from models/item/w*_moonblade.json (0 -90 55, scale .85) and the meshes' own place and grip lines: the same turn and hand point for both hands, old and new
    W = "weapon_snapshot/"; sword = lambda hand, n, L, new, grip=.12: {"hand": hand, "mesh": (W if new else "assets:weapon_meshes/") + f"{n}_moonblade.txt", **{k: (W if new else "assets:textures/entity/weapon/") + f"{n}_moonblade{x}.png" for k, x in (("tex", ""), ("glow", "_glow"))}, "length": L, "grip": grip, "tilt": 100}
    pose = {"arm_r": [18, 30, 0], "arm_l": [-10, 22, 0], "leg_r": [-8, 3, 0], "leg_l": [10, 3, 0]}
    old = {"name": "BEFORE: the Moonblade Dancer as he is in the mod", "skin": "assets:textures/entity/gacha/moonblade_dancer.png", "pose": pose, "weapons": [sword("r", "waxing", 1.1, 0), sword("l", "waning", 1.1, 0)]}
    new = {"name": "AFTER: Moonblade Dancer (proposal)", "skin": "moonblade.png", "pose": pose, "pieces": [{"geo": f"moonblade_{k}.geo.json", "tex": f"moonblade_{k}.png", "glow": f"moonblade_{k}_glow.png"} for k in ("parts", "armour")], "weapons": [sword("r", "waxing", 1.25, 1, .124), sword("l", "waning", 1.11, 1, .14)]}
    for n, s in (("before", old), ("after", new)): json.dump(s, open(os.path.join(D, n + ".json"), "w"), indent=1)

if __name__ == "__main__": skin(); hair(); armour(); specs()
