"""War-Doll Seraph, new look (PREVIEW). SCRIPT-MADE with npc_skin_guide/tools/skin_kit.py: not Blender, not Blockbench.
Writes ../model/: war_doll.png (skin), war_doll_parts (hair, halo, wings), war_doll_armour, and one glow mask for each.   python3 -B build_look.py"""
import json, os, sys
import numpy as np
H = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(H, "..", "model"); sys.path.insert(0, os.path.join(H, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *
from heads import paint_head

M = {"s": ["#b49a9c", "#dcc2bc", "#f3e0d6", "#fceee4", "#fffaf4"], "h": ["#7f8bb0", "#a3aecd", "#c4cde3", "#dfe6f4", "#f6f9ff"], "p": ["#a3a8c6", "#c6cadd", "#e2e5ef", "#f3f5fb", "#ffffff"],
     "g": ["#94602a", "#bd8433", "#dfab43", "#f4cd68", "#ffeeaa"], "n": ["#161a45", "#212a68", "#303f92", "#4559b6", "#6b82d6"], "k": ["#1d1a2b", "#2a2639", "#3b364e", "#514b66", "#6a6480"],
     "c": ["#2b7de0", "#45a5f5", "#74cbff", "#aee6ff", "#eafaff"], "l": ["#ffc84a", "#ffd766", "#ffe58c", "#fff0b4", "#fffbe0"]}
GLOW = {hexrgb(x) for m in "cl" for x in M[m]}

# ------------------------------------------------------------- skin: a porcelain body whose joints are really open
def skin():
    s = Skin(M, slim=True); paint_head(s, "hinata", "#1f4fa8", "#7cc4ff", "#4a5272", "#b9c2dc")
    s.strip("body", ["kggk|gkssssk" "g|kggk|gkkkkkkg"] + ["pppp|pppppppp|pppp|pppppppp"] * 5 + ["kkkk|kkkggkkk|kkkk|kkkggkkk", "kkgk|kgkggkgk|kgkk|kgkggkgk", "gggg|gggggggg|gggg|gggggggg"] + ["nnnn|nnnnnnnn|nnnn|nnnnnnnn"] * 3, seed=4, folds=.12)
    s.cap("body", "top", ["pppppppp"] * 4); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    e = "....|........|....|........"
    s.strip("body", [e] * 6 + ["p..p|pp....pp|p..p|pp....pp", "p..p|p......p|p..p|p......p", e, "pppp|pppggppp|pppp|pppggppp", "p.pp|pp.gg.pp|pp.p|pp.pp.pp", e], over=True, seed=5, folds=.12)
    a = lambda c: "|".join(c * n for n in (4, 3, 4, 3))
    s.strip("arm_r", [a("p")] * 3 + ["pgpp|ppp|pppp|ppp", a("k"), "gggg|ggg|gggg|ggg", a("k"), "pppp|pgp|pppp|ppp", "pggp|gpg|pppp|ppp", "pppp|pgp|pppp|ppp", a("g"), "pkpk|pkp|kpkp|pkp"], seed=5, folds=.1)
    s.cap("arm_r", "top", ["ggg"] * 4); s.cap("arm_r", "bottom", ["ppp"] * 4)
    s.strip("arm_r", ["....|...|....|..."] * 3 + ["pppp|ppp|pppp|ppp", "....|...|....|...", ".gg.|.g.|.gg.|.g.", "....|...|....|...", "gggg|ggg|gggg|ggg", "pppp|ppp|pppp|ppp", "p..p|p.p|p..p|p.p", "....|...|....|...", "....|...|....|..."], over=True, seed=7, folds=.1)
    b = lambda c: "|".join([c * 4] * 4)
    s.strip("leg_r", [b("n"), b("p"), b("p"), "gggg|gppg|gggg|gggg", b("p"), b("k"), b("g"), b("k"), b("p"), "pppp|pggp|pppp|pppp", b("p"), b("g")], seed=6, folds=.1); s.cap("leg_r", "top", ["nnnn"] * 4); s.cap("leg_r", "bottom", ["gggg"] * 4)
    s.strip("leg_r", [b(".")] * 3 + ["p..p|p..p|p..p|p..p", b("p")] + [b(".")] * 3 + [b("p"), "p..p|p..p|p..p|p..p"] + [b(".")] * 2, over=True, seed=9, folds=.1)
    # the crack in the glaze: light leaks out under her LEFT eye only
    a, b, w, h = s.rect("head", "front")                          # glazed porcelain is smooth: no folds in the face, only the shadow under the hair
    for y in range(3, h):
        for x in range(w):
            if s.img.getpixel((a + x, b + y))[:3] in s.mats["s"]: s.px("head", "front", x, y, ("s", 1 if y == 3 else 2 if x in (0, 7) or y == 7 else 3))
    for x, y, c in ((7, 5, M["l"][0]), (6, 6, M["l"][2]), (5, 7, M["l"][0]), (7, 7, M["g"][2])): s.px("head", "front", x, y, c); s.px("head", "front", x, y, None, over=True)
    s.save(os.path.join(OUT, "war_doll.png")); return s

# ------------------------------------------------------------- cubes
def euler(R):
    """rotation matrix -> the geo json's [x, y, z] degrees (skin_render.rot and GachaBodyParts: Z(-z) Y(y) X(-x))"""
    return [round(float(v), 2) for v in np.degrees([-np.arctan2(R[2, 1], R[2, 2]), np.arcsin(-R[2, 0]), -np.arctan2(R[1, 0], R[0, 0])])]

class Kit(Armour):
    KIT = dict(Armour.KIT)
    def two(self, bone, origin, size, art, inflate=0, rot=None, pivot=None, seed=1):
        """a box on the head or body and its mirror image on the other side; both share one piece of the sheet"""
        self.box(bone, origin, size, art, inflate, rot, pivot, seed, mirror=False); c = self.cubes[bone][-1]; m = dict(c, origin=[-origin[0] - size[0], origin[1], origin[2]], mirror=True)
        if rot: m["rotation"], m["pivot"] = [rot[0], -rot[1], -rot[2]], [-pivot[0], pivot[1], pivot[2]]
        self.cubes[bone].append(m)
    def done(self, name, kit):
        self.save(os.path.join(OUT, name), kit=kit); a = np.array(self.img); keep = np.array([[tuple(p[:3]) in GLOW and p[3] > 0 for p in r] for r in a]); a[~keep] = 0; Image.fromarray(a).save(os.path.join(OUT, name + "_glow.png"))
        n = sum(map(len, self.cubes.values())); print(name, n, "cubes, glow", f"{keep.sum() / (np.array(self.img)[..., 3] > 0).sum():.1%} of the painted pixels"); return n

def slab(rows, sides=None):
    """a plate 1 thick from its front picture; the edge faces follow the outline, so cut-outs stay solid"""
    w = len(rows[0]); L = [r[0] for r in rows]; R = [r[-1] for r in rows]
    return {"front": rows, "back": [r[::-1] for r in rows], "right": L, "left": R, "top": [rows[0]], "bottom": [rows[-1]]}

def feather(n):
    r = ["ppg"] * (n // 2) + ["pph"] * (n - n // 2); r[0] = "ggg"      # gold leading edge on the inner half only, bare porcelain outside
    for y in range(3, n - 2, 3): r[y] = "h" + r[y][1:]
    r[-2], r[-1] = ".ph", "..p"; return r

def wing(a, root, sweep, up, reach, fan, seed):
    """one jointed wing on her right (mirrored to the left): gold strut, ball joint, three porcelain feathers fanned from the ball"""
    out = V3(-np.cos(sweep), 0, np.sin(sweep)); n = V3(-np.sin(sweep), 0, -np.cos(sweep)); d = lambda deg: out * np.cos(np.radians(deg)) + V3(0, 1, 0) * np.sin(np.radians(deg))
    def turn(deg): y = -d(deg); return euler(np.stack([np.cross(y, -n), y, -n], 1))
    root = V3(*root); hub = root + d(up) * reach; r3 = lambda v: [round(float(q), 2) for q in v]
    a.two("armorBody", r3(root - (.5, reach, .5)), (1, reach, 1), {f: ["g"] * reach for f in ("front", "back", "left", "right")}, .1, turn(up), r3(root), seed)
    a.two("armorBody", r3(hub - (1, 1, 1)), (2, 2, 2), "g", .15, turn(up), r3(hub), seed + 1)
    for k, (deg, L) in enumerate(fan):
        p = hub + n * (.55 - .55 * k)                          # each feather lies on the one before it
        a.two("armorBody", r3(p - (1.5, L + .5, .5)), (3, L, 1), slab(feather(L)), 0, turn(deg), r3(p), seed + k)
V3 = lambda *v: np.array(v, float)

def parts(run=0.):
    """run 0 = standing, 1 = full stride: the middle and lower wings then fold back so the arms can swing (in the game: a moving group, like the vanilla cape)"""
    a = Kit(M); hd = "armorHead"; r = np.radians
    # hair: a short bob, 8 cubes at 6 angles
    a.box(hd, [-4, 32.3, -3.5], [8, 1, 7], {"top": ["hhhhhhhh"] * 7, "front": ["hhhhhhhh"], "back": ["hhhhhhhh"], "left": ["h" * 7], "right": ["h" * 7]}, .1, seed=2, lift=1)
    a.box(hd, [-4.5, 29, -5.2], [5, 4, 1], slab(["hhhhh", "hhhhh", "hhhh.", "h.h.."]), 0, [-3, 0, 6], [-2, 33, -4.7], seed=3, lift=1)
    a.box(hd, [.2, 28.8, -5.3], [4, 4, 1], slab(["hhhh", "hhhh", ".hhh", "..hh"]), 0, [-5, 0, -8], [2, 33, -4.7], seed=5, lift=1)
    a.two(hd, [-5.5, 23.4, -4.6], [1, 8, 3], {"front": ["h"] * 8, "back": ["h"] * 8, "right": ["hhh"] * 6 + ["hh.", "h.."], "left": ["hhh"] * 6 + [".hh", "..h"], "top": ["h"] * 3}, 0, [0, 0, 7], [-4.6, 31, -3], seed=6)
    bob = lambda w: {"front": ["h" * w] * 7, "back": ["h" * w] * 5 + ["h.hh"[:w], "h..h"[:w]], "left": ["hh"] * 7, "right": ["hh"] * 7, "bottom": ["h" * w] * 2}
    a.two(hd, [-5, 22.8, 3.2], [4, 7, 2], bob(4), .1, [15, -14, 9], [-2, 30, 4], seed=8)
    a.box(hd, [-2, 22.2, 3.8], [4, 7, 2], bob(4), .1, [22, 0, 0], [0, 30, 4], seed=11)
    # the wing-shaped gold receiver over her LEFT ear only
    a.box(hd, [4.7, 28.6, -2.5], [1, 5, 5], {"left": ["....g", "..ggg", ".gggp", "gclgg", "ggg.."], "right": ["g....", "ggg..", "pggg.", "gglcg", "..ggg"], "front": [".", ".", ".", "g", "g"], "back": ["g", "g", "p", "g", "."], "bottom": ["g"] * 5}, .1, [-14, 0, -8], [5, 30, 0], seed=4)
    # the halo: eight curved blades in a ring, all facing one way round, tilted back behind the head
    blade = ["......p", "....ppp", ".gppppg", "lllllll"]; C = V3(0, 30.6, 6.2); tilt = r(-14); T = np.array([[1, 0, 0], [0, np.cos(tilt), np.sin(tilt)], [0, -np.sin(tilt), np.cos(tilt)]])
    for k in range(8):
        q = r(45 * k + 22.5); Z = np.array([[np.cos(q), -np.sin(q), 0], [np.sin(q), np.cos(q), 0], [0, 0, 1.]]); c = [float(v) for v in C]
        if k == 0: a.box(hd, [c[0] - 3.5, c[1] + 7.6, c[2] - .5], [7, 4, 1], slab(blade), 0, euler(T @ Z), c, seed=7, lift=1, mirror=False)
        else: a.cubes[hd].append(dict(a.cubes[hd][-1], rotation=euler(T @ Z)))
    # six wings, three to a side
    s = r(28); wing(a, (-1.5, 21.5, 2.9), s, 40, 7, ((78, 12), (57, 14), (36, 12)), 20); wing(a, (-1.8, 19.2, 3.6), r(38 + 24 * run), 6, 8, ((22, 11), (3, 13), (-16, 11)), 30); wing(a, (-1.5, 17, 3.4), r(34 + 42 * run), -32, 6, ((-32, 9), (-52, 11), (-72, 9)), 40)
    return a.done("war_doll_parts", True)

def armour(run=0.):
    a = Kit(M); b, ra, rl, rb = "armorBody", "armorRightArm", "armorRightLeg", "armorRightBoot"
    a.box(b, [-4, 17, -2], [8, 7, 4], {"front": ["gp....pg", "pgp..pgp", "ppgppgpp", "pgpggpgp", "ppppgppp", ".pppgpp.", "..gggg.."], "back": ["gppppppg", "pggppggp", "ppggggpp", "pppggppp", "pppggppp", ".ppggpp.", "..gggg.."], "left": ["g..g", "pggp", "pppp", "pppp", "pppp", "pppp", "gggg"], "right": ["g..g", "pggp", "pppp", "pppp", "pppp", "pppp", "gggg"]}, .5, seed=3)
    a.box(b, [-1.5, 19, -3.5], [3, 3, 1], {"front": ["gcg", "clc", "gcg"], "left": ["g"] * 3, "right": ["g"] * 3, "top": ["ggg"], "bottom": ["ggg"]}, -.1, [0, 0, 45], [0, 20.5, -3], seed=1)
    # two long tails behind: porcelain cloth over a navy lining, gold hem and a star
    tail = ["pppp"] * 3 + ["pppn", "ppnn", "ppgn", "pggg", "ppgn", "ppnn", "nnnn", "nnnn", "gggg", ".gg."]
    a.two(b, [-4.6, 1.5, 2.2], [4, 13, 1], {**slab(["nnnn"] * 11 + ["gggg", ".gg."]), "back": tail}, 0, [18 + 46 * run, -8 + 8 * run, 13 - 16 * run], [-2.4, 14.5, 2.4], seed=6)
    a.box(ra, [-8.2, 20.4, -2.5], [4, 4, 5], {**{f: ["pppp"[:4], "pppp", "gppg", ".gg."] for f in ("front", "back")}, "right": ["ppppp", "ppgpp", "gpppg", ".ggg."], "top": ["gppp", "gppp", "ggpp", "gppp", "gppp"]}, .2, [0, 0, 10], [-5, 24, 0], seed=2)
    # her LEFT shoulder carries a second, longer lame
    a.box("armorLeftArm", [4.6, 18, -2.5], [4, 3, 5], {"front": ["pppp", "pppp", "gggg"], "back": ["pppp", "pppp", "gggg"], "left": ["ppppp", "ppgpp", "ggggg"]}, .1, [0, 0, -17], [5, 24, 0], seed=4)
    # skirt halves ride on the legs, so a step never cuts through them
    sk = lambda w, cut="": ["g" * w, "p" * w, "p" * w, ("pn" * w)[:w], "n" * w, "g" * w]
    a.box(rl, [-4.4, 6.6, -2.5], [4, 6, 5], {"front": ["gggg", "pppp", "pppn", "ppnn", "nnn.", "gg.."], "right": sk(5), "back": ["gggg", "pppp", "npnp", "nnnn", ".nnn", "..gg"], "left": ["....."] * 6}, .35, [0, 0, 7], [-2.5, 12.5, 0], seed=3)
    a.box(rl, [-3, 4.6, -2.95], [2, 2, 1], "g", .25, seed=2, lift=1)
    boot = {"front": ["gppg", "pggp", "pppp", "pggp", "gggg"], "right": ["gggg", "pppp", "pppp", "pppg", "gggg"], "left": ["gggg", "pppp", "pppp", "gppp", "gggg"], "back": ["pppp"] * 4 + ["gggg"], "bottom": ["gggg"] * 4}
    a.box(rb, [-4, 0, -2], [4, 5, 4], boot, .4, seed=8, lift=1)
    return a.done("war_doll_armour", False)

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); n = parts() + armour(); print("total", n); assert n <= 60, "over the SSSR cube budget"
