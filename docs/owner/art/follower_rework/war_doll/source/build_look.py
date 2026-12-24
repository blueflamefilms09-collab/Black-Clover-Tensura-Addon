"""War-Doll Seraph, new look (PREVIEW). SCRIPT-MADE with npc_skin_guide/tools/skin_kit.py: not Blender, not Blockbench.
Writes ../model/: war_doll.png (skin), war_doll_parts (hair, halo, wings), war_doll_armour, and one glow mask for each.   python3 -B build_look.py"""
import json, os, sys
import numpy as np
H = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(H, "..", "model"); sys.path.insert(0, os.path.join(H, *[".."] * 6, "npc_skin_guide", "tools"))
import skin_kit; from skin_kit import *
_shade = skin_kit.shade
def shade(rows, widths, seed=1, folds=.3, hair=False):
    """glazed plates have no streaks at all; only hair keeps its strands"""
    strands = sum(r.count("h") for r in rows) * 2 > sum(len(r) for r in rows); return _shade(rows, widths, seed, .45 if strands else 0, hair)
skin_kit.shade = shade
from heads import paint_head

M = {"s": ["#d2a7a2", "#e8c8be", "#f7e4da", "#fdf0e8", "#fffaf4"], "h": ["#56679c", "#7a8dbd", "#a3b5da", "#c3d3ee", "#e2edfd"], "p": ["#c9beb8", "#e3dbd3", "#f5f0e8", "#fdfaf4", "#ffffff"],
     "g": ["#d3a03c", "#e3b148", "#f0c557", "#f9da7c", "#fff1b4"], "n": ["#1c1a52", "#26307a", "#3243a0", "#4559b6", "#6b82d6"], "v": ["#2b1a5c", "#3c2878", "#4d3796", "#3243a0", "#4559b6"],
     "k": ["#1d1a2b", "#2a2639", "#3b364e", "#514b66", "#6a6480"], "b": ["#7f9fdc", "#9ab6ea", "#b4ccf6", "#cfe0fc", "#e8f2ff"],
     "c": ["#2b7de0", "#45a5f5", "#74cbff", "#aee6ff", "#eafaff"], "e": ["#eafaff"] * 5, "l": ["#ffd257", "#ffdc72", "#ffe794", "#fff0b4", "#fffbe0"]}
GLOW = {hexrgb(x) for m in "cl" for x in M[m]}

# ------------------------------------------------------------- skin: a porcelain body with dark open joints
def skin():
    s = Skin(M, slim=True); paint_head(s, "hinata", "#1f4fa8", "#7cc4ff", "#4a5272", "#b9c2dc")
    s.strip("body", ["kggk|gkssssk" "g|kggk|gkkkkkkg"] + ["pppp|pppppppp|pppp|pppppppp"] * 5 + ["pppp|pppggppp|pppp|pppggppp"] * 2 + ["kkkk|kkkggkkk|kkkk|kkkggkkk", "gggg|gggggggg|gggg|gggggggg", "nnnn|nnnnnnnn|nnnn|nvvvvvvn", "nnnn|nnnnnnnn|nnnn|nvnvvnvn"], seed=4)
    s.cap("body", "top", ["pppppppp"] * 4); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    e = "....|........|....|........"
    s.strip("body", [e] * 9 + ["gggg|gggggggg|gggg|gggggggg", e, e], over=True, seed=5)
    a = lambda c: "|".join(c * n for n in (4, 3, 4, 3))
    s.strip("arm_r", [a("p")] * 5 + ["kggk|kgk|kggk|kgk"] + [a("p")] * 6, seed=5)      # white upper arm as shipped; the open joint is one row
    s.cap("arm_r", "top", ["ggg"] * 4); s.cap("arm_r", "bottom", ["ppp"] * 4)
    s.strip("arm_r", [a(".")] * 6 + [a("g")] + [a("p")] * 3 + [a("g"), a(".")], over=True, seed=7)      # gold elbow ring, white bracer, one gold trim at the wrist
    b = lambda c: "|".join([c * 4] * 4)
    s.strip("leg_r", [b("n")] + [b("p")] * 4 + [b("k")] + [b("p")] * 5 + [b("g")], seed=6); s.cap("leg_r", "top", ["nnnn"] * 4); s.cap("leg_r", "bottom", ["gggg"] * 4)
    s.strip("leg_r", [b(".")] * 5 + ["....|gggg|....|....", b("g"), "pppp|pggp|pppp|pppp", "pppp|pggp|pppp|pppp", b("p"), b("p"), b("g")], over=True, seed=9)     # gold knee, white shin with a gold line, gold sole
    # the face: smooth glaze, one thin lash row, clear white beside the iris, a pale mouth, pink cheeks, and the crack under her LEFT eye
    a, b, w, h = s.rect("head", "front"); hair = {(x, y): s.img.getpixel((a + x, b + y))[:3] in s.mats["h"] for x in range(w) for y in range(h)}
    for y in range(2, h):
        for x in range(w):
            if y > 2 or not hair[x, y]: s.px("head", "front", x, y, ("s", 1 if y == 2 else 2 if x in (0, 7) or y == 7 else 3)); s.px("head", "front", x, y, None, over=True)
    s.eyes("#1f4fa8", "#6fbcff", "#4a4f78", row=EYE, white="#ffffff", shadow="#e6ecfa")
    pink = "#f8c6bf"
    for x, y, c in ((0, 5, pink), (1, 5, pink), (6, 5, pink), (7, 5, pink), (3, 6, "#f0c4ba"), (4, 6, "#f0c4ba"),
                    (5, 5, M["l"][0]), (5, 6, M["l"][2]), (6, 6, M["l"][1]), (6, 7, M["l"][0]), (5, 7, "#b48c8c"), (7, 6, "#b48c8c")): s.px("head", "front", x, y, c)
    s.save(os.path.join(OUT, "war_doll.png")); return s
EYE = 3                                                        # one row higher than the template, so a mouth, the cheeks and the crack fit under the eyes

# ------------------------------------------------------------- cubes
def euler(R):
    """rotation matrix -> the geo json's [x, y, z] degrees (skin_render.rot and GachaBodyParts: Z(-z) Y(y) X(-x))"""
    return [round(float(v), 2) for v in np.degrees([-np.arctan2(R[2, 1], R[2, 2]), np.arcsin(-R[2, 0]), -np.arctan2(R[1, 0], R[0, 0])])]

class Kit(Armour):
    KIT = dict(Armour.KIT)
    def two(self, bone, origin, size, art, inflate=0, rot=None, pivot=None, seed=1, lift=0):
        """a box on the head or body and its mirror image on the other side; both share one piece of the sheet"""
        self.box(bone, origin, size, art, inflate, rot, pivot, seed, mirror=False, lift=lift); c = self.cubes[bone][-1]; m = dict(c, origin=[-origin[0] - size[0], origin[1], origin[2]], mirror=True)
        if rot: m["rotation"], m["pivot"] = [rot[0], -rot[1], -rot[2]], [-pivot[0], pivot[1], pivot[2]]
        self.cubes[bone].append(m)
    def done(self, name, kit):
        self.save(os.path.join(OUT, name), kit=kit); a = np.array(self.img); keep = np.array([[tuple(p[:3]) in GLOW and p[3] > 0 for p in r] for r in a]); a[~keep] = 0; Image.fromarray(a).save(os.path.join(OUT, name + "_glow.png"))
        n = sum(map(len, self.cubes.values())); print(name, n, "cubes, glow", f"{keep.sum() / (np.array(self.img)[..., 3] > 0).sum():.1%} of the painted pixels"); return n

def slab(rows, sides=None):
    """a plate 1 thick from its front picture; the edge faces follow the outline, so cut-outs stay solid"""
    w = len(rows[0]); L = [r[0] for r in rows]; R = [r[-1] for r in rows]
    return {"front": rows, "back": [r[::-1] for r in rows], "right": L, "left": R, "top": [rows[0]], "bottom": [rows[-1]]}

def feather(n, lead):
    """a blade feather: gold only on the leading one's edge, a blue band before a long bare point"""
    tip = ["bbb", "bbb", "nnn", "ppp", ".pp", ".pp", ".pp", "..p", "..p"] if lead else ["bbb", "ppp", ".pp", ".pp", "..p", "..p"]; r = ["ppg" if lead else "ppp"] * (n - len(tip)) + tip; r[0] = "kkk"; return r

def wing(a, root, sweep, up, fore, fan, seed):
    """one mechanical wing on her right (mirrored to the left): upper arm, dark open joint with a gold pin, forearm, blade feathers in stepped lengths, longest at the leading edge.
    up, fore = (degrees, length) of the two arm parts; fan = (place on the forearm 0..1, degrees, length), leading feather first"""
    out = V3(-np.cos(sweep), 0, np.sin(sweep)); n = V3(-np.sin(sweep), 0, -np.cos(sweep)); d = lambda deg: out * np.cos(np.radians(deg)) + V3(0, 1, 0) * np.sin(np.radians(deg))
    def turn(deg): y = -d(deg); return euler(np.stack([np.cross(y, -n), y, -n], 1))
    root = V3(*root); r3 = lambda v: [round(float(q), 2) for q in v]; elbow = root + d(up[0]) * up[1]
    rows = ["pp"] * (up[1] - 2) + ["gg", "kk"]; a.two("armorBody", r3(root - (1, up[1], 1)), (2, up[1], 2), {**{f: rows for f in ("front", "back", "left", "right")}, "bottom": ["kk"] * 2}, 0, turn(up[0]), r3(root), seed)
    rows = ["kk", "gg"] + ["pp"] * (fore[1] - 2); q = elbow - d(fore[0]) * .6; a.two("armorBody", r3(q - (1, fore[1], 1)), (2, fore[1], 2), {**{f: rows for f in ("front", "back", "left", "right")}, "top": ["kk"] * 2, "bottom": ["gg"] * 2}, .15, turn(fore[0]), r3(q), seed + 1)
    for k, (t, deg, L) in enumerate(fan):
        p = elbow + d(fore[0]) * fore[1] * t + n * (.6 - .6 * k)                       # each feather lies on the one before it
        a.two("armorBody", r3(p - (1.5, L, .5)), (3, L, 1), slab(feather(L, k == 0)), 0, turn(deg), r3(p), seed + k)
V3 = lambda *v: np.array(v, float)

def parts(run=0., skip=()):
    """run = the stride in degrees (0 = standing): wings, tails and tabard give way to the limbs (in the game: moving groups, like the vanilla cape). skip: "wings", "halo" = left out, for the moments an ability has taken them off her"""
    a = Kit(M); hd = "armorHead"; r = np.radians; f = min(1., run / 30)
    # hair, 12 cubes: a crown of two plates that fall away from a parting left of the middle, three fringe locks of different length, side locks, a bob in three parts, two flicked ends
    a.box(hd, [-4.7, 31.6, -4.3], [6, 2, 9], {"top": ["h" * 6] * 9, "front": ["h" * 6, "hhh.hh"], "back": ["h" * 6, "hh.hhh"], "right": ["h" * 9, "hh.hhhh.h"], "left": ["h" * 9] * 2}, 0, [7, 0, -11], [1.2, 33.6, 0], seed=2, lift=1); a.box(hd, [1.2, 31.6, -4.2], [4, 2, 8], {"top": ["hhhh"] * 8, "front": ["hhhh", "hh.h"], "back": ["hhhh", "h.hh"], "left": ["h" * 8, "h.hhh.hh"], "right": ["h" * 8] * 2}, 0, [-3, 0, 19], [1.2, 33.6, 0], seed=9, lift=1)
    a.box(hd, [-4.4, 28.6, -5.1], [3, 4, 1], slab(["hhh", "hhh", "hh.", "h.."]), 0, [-4, 0, 9], [-2.6, 32.6, -4.6], seed=3, lift=1)
    a.box(hd, [-1.8, 29.2, -5.4], [3, 4, 1], slab(["hhh", "hhh", ".hh", "..h"]), 0, [-7, 0, 14], [1, 33, -4.7], seed=5, lift=1)
    a.box(hd, [1.2, 29.6, -5.2], [4, 3, 1], slab(["hhhh", "hhhh", "..hh"]), 0, [-5, 0, -13], [1.4, 32.6, -4.7], seed=12, lift=1)
    a.two(hd, [-5.4, 23.2, -4.6], [1, 9, 3], {"front": ["h"] * 9, "back": ["h"] * 9, "right": ["hhh"] * 7 + [".hh", "..h"], "left": ["hhh"] * 7 + ["hh.", "h.."], "top": ["h"] * 3}, 0, [0, 0, 7], [-4.6, 32, -3], seed=6)
    bob = lambda n, w: {"front": ["h" * w] * n, "back": ["h" * w] * (n - 1) + ["h.hh"[:w]], "left": ["hh"] * n, "right": ["hh"] * n, "bottom": ["h" * w] * 2, "top": ["h" * w] * 2}
    a.two(hd, [-5, 24.2, 2.7], [4, 8, 2], bob(8, 4), .05, [11, -12, 6], [-2, 32, 4], seed=8)
    a.box(hd, [-2, 22.6, 3.1], [4, 9, 2], bob(9, 4), .1, [15, 0, 0], [0, 32, 4], seed=11)
    a.two(hd, [-5.8, 23.2, .4], [1, 4, 2], {"front": ["h"] * 4, "back": ["h"] * 4, "left": ["hh", "hh", "hh", "h."], "right": ["hh", "hh", "hh", ".h"], "top": ["h"] * 2, "bottom": ["h"] * 2}, .05, [0, 0, 26], [-4.9, 27.2, 1], seed=13, lift=-2)
    # the gold wing receiver on her LEFT ear: outside the hair, and it rises over the crown
    ear = ["......g", "....ggg", "...gggg", ".kgggg.", "kccggg.", "kccgg..", ".kk...."]
    a.box(hd, [5.8, 26.2, -3.2], [1, 7, 7], {"left": ear, "right": [q[::-1] for q in ear], "front": [".", ".", ".", ".", "k", "k", "."], "back": ["g", "g", "g", ".", ".", ".", "."], "top": ["g", ".", ".", ".", ".", ".", "."], "bottom": ["."] * 7}, .1, [-10, 0, -7], [5.8, 28, 0], seed=4)
    # the halo: eight loose curved blades, all swept the same way, a thin line of gold light on the inner edge
    if "halo" not in skip:
        blade = ["p..", "pp.", ".pp", ".pp", ".pl", ".pl", ".pl", "..l"]; C = V3(0, HALO[1], HALO[2]); tilt = r(8); T = np.array([[1, 0, 0], [0, np.cos(tilt), np.sin(tilt)], [0, -np.sin(tilt), np.cos(tilt)]])
        rz = lambda q: np.array([[np.cos(q), -np.sin(q), 0], [np.sin(q), np.cos(q), 0], [0, 0, 1.]])
        for k in range(8):
            q = r(45 * k + 22.5); p = C + T @ rz(q) @ V3(0, HALO[0], 0); rot = euler(T @ rz(q) @ rz(r(HALO[3]))); o = [round(float(v), 2) for v in p - (1.5, 4, .5)]; p = [round(float(v), 2) for v in p]
            if k == 0: a.box(hd, o, [3, 8, 1], slab(blade), 0, rot, p, seed=7, lift=1, mirror=False)
            else: a.cubes[hd].append(dict(a.cubes[hd][-1], origin=o, pivot=p, rotation=rot))
    # six wings, three to a side
    if "wings" not in skip:
        wing(a, (-1.5, 20.5, 3.2), r(24), (70, 5), (36, 5), ((.95, 64, 15), (.55, 44, 12), (.1, 24, 9)), 20)
        m = lambda idle, stride: idle + (stride - idle) * f
        wing(a, (-1.8, 18.8, 3.6), r(m(32, 38)), (m(28, 62), 5), (m(-8, 32), 5), ((.95, m(14, 36), 14), (.55, m(-5, 18), 11), (.1, m(-24, 0), 8)), 30)
        wing(a, (-1.5, 15.6, 3.6), r(m(32, LOW[1])), (m(30, LOW[0]), 6), (m(-46, LOW[2]), 5), ((.95, m(-34, -26), 12), (.45, m(-58, -48), 9)), 40)      # arched over the halberd's foot; in a stride it reaches out below the arm
    return a.done("war_doll_parts", True)
LOW = (-36, 64, -26)                                          # the lower wing in a stride: upper arm, sweep, forearm (walk_check.py: no cut at 20, 30 or 45 degrees)
HALO = (6.0, 34.8, 6.9, 46)                                    # radius, height, depth, sweep of the blades

def armour(run=0.):
    a = Kit(M); b, ra, rl = "armorBody", "armorRightArm", "armorRightLeg"; f = min(1., run / 30)
    side = ["pppp"] * 6
    a.box(b, [-4, 18, -2], [8, 6, 4], {"front": ["gppppppg", "pppppppp", "pppecppp", "pppccppp", "pppppppp", "pppggppp"], "back": ["gggggggg"] + ["pppggppp"] * 4 + ["pppggppp"], "left": side, "right": side}, .5, seed=3)
    # the reactor: a raised gold frame, the blue core lies sunk behind it
    a.box(b, [-2, 19, -3.4], [4, 4, 1], {"front": ["gggg", "g..g", "g..g", "gggg"], "left": ["g"] * 4, "right": ["g"] * 4, "top": ["gggg"], "bottom": ["gggg"]}, 0, seed=1)
    # the shipped tabard, to mid-thigh: navy cloth, gold hems, a gold star round a white core; it swings with the leading leg
    a.box(b, [-3, 4.6, -4 - .035 * run], [6, 7, 1], slab(["gggggg", "nnnnnn", "nnggnn", "ggeegg", "nnggnn", "nnnnnn", ".gggg."]), 0, [-3 - 1.3 * run, 0, 0], [0, 11.6, -3.5 - .035 * run], seed=2, lift=1)
    # two long tails behind, each bent in the middle: porcelain cloth, navy lining with the shipped purple step, gold hem
    t = 14 + 1.1 * run; g = min(1., run / 15); P = V3(-2.2 + .25 * g, 14.5, 3.2); R = p_rot((t, -8 + 8 * g, 9 - 8 * g)); knee = P + R @ V3(0, -7.6, 0); r3 = lambda v: [round(float(q), 2) for q in v]
    a.two(b, r3(P - (2, 8, .5)), (4, 8, 1), {**slab(["vvvv"] * 3 + ["nnnn"] * 5), "back": ["pppp"] * 6 + ["pppn", "ppnn"]}, 0, [t, -8 + 8 * g, 9 - 8 * g], r3(P), seed=6)
    a.two(b, r3(knee - (2, 6, .5)), (4, 6, 1), {**slab(["nnnn"] * 2 + ["vvvv"] * 2 + ["gggg", ".gg."]), "back": ["ppnn", "pnnn", "nngn", "nggg", "gggg", ".gg."]}, .02, [t - 16, -8 + 8 * g, 12 - 12 * g], r3(knee), seed=7)
    a.box(ra, [-8.0, 20.4, -2.5], [4, 4, 5], {**{q: ["pppp", "pppp", "pppp", "gggg"] for q in ("front", "back")}, "right": ["ppppp"] * 3 + ["ggggg"], "top": ["gppp"] * 5}, .2, [0, 0, 10], [-5, 24, 0], seed=2, lift=1)
    # skirt halves ride on the legs, so a step never cuts through them
    a.box(rl, [-4.2, 7.2, -2.5], [4, 5, 5], {"front": ["pppp"] * 3 + ["nnnn", "gggg"], "right": ["ppppp"] * 3 + ["nnnnn", "ggggg"], "back": ["pppp"] * 3 + ["vvvv", "gggg"]}, .3, [0, 0, 4], [-2.5, 12.5, 0], seed=3)
    return a.done("war_doll_armour", False)

def p_rot(d):
    """the geo json's degrees -> matrix, as skin_render.rot"""
    import skin_render; return skin_render.rot(d)

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); n = parts() + armour(); print("total", n); assert n <= 60, "over the SSSR cube budget"
