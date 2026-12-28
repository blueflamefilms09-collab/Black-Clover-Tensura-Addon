"""Draft looks of dungeon monster group 1 (floors 1 to 20): goblin, skeleton, slime, wolf, bandit, hollow knight. Picture only, nothing of it is in the mod yet.
    python3 -B tools/dungeon_monsters/group1.py <out folder> [name ...]
Writes <name>.geo.json, <name>.png (1 texel = 1 model unit) and a turnaround <name>_view.png. Made by script, not in Blockbench."""
import json, os, sys
import numpy as np
from PIL import Image
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from skin_kit import ramp, shade, face_rects, hexrgb  # noqa: E402
from skin_render import geo_quads, draw  # noqa: E402


class Model:
    def __init__(self, mats, tex=128):
        self.mats = {k: (ramp(v[0], *v[1:]) if isinstance(v, tuple) else ramp(v)) for k, v in mats.items()}
        self.alpha, self.tex, self.img, self.row, self.bones, self.seed = {}, tex, Image.new("RGBA", (tex, tex)), [0, 0, 0], {}, 1

    def bone(self, name, pivot, rot=None, parent=None):
        self.bones[name] = {"name": name, "pivot": list(pivot), **({"rotation": list(rot)} if rot else {}), **({"parent": parent} if parent else {}), "cubes": []}

    def box(self, bone, o, s, art, rot=None, pivot=None, inflate=0, folds=.22, lift=0, plate=False, twin=None):
        """art = a letter, or {face: rows, '*': letter for the others}. plate: bright upper and dark lower edge. twin = the bone of the mirrored copy."""
        w, h, d = s; x, y, r = self.row
        if x + 2 * (w + d) > self.tex: x, y, r = 0, y + r, 0
        assert y + h + d <= self.tex, "sheet full"
        self.row = [x + 2 * (w + d), y, max(r, h + d)]; self.seed += 1
        for f, (a, b, fw, fh) in face_rects(x, y, s).items():
            rows = [art * fw] * fh if isinstance(art, str) else art.get(f) or ([art["*"] * fw] * fh if "*" in art else None)
            if not rows or not fw or not fh: continue
            assert len(rows) == fh and all(len(q) == fw for q in rows), (bone, f, (fw, fh), [len(q) for q in rows])
            L = shade(rows, (fw,), self.seed, folds) + lift + (1 if f == "top" else -1 if f == "bottom" else 0)
            if plate and fh > 2 and f not in ("top", "bottom"): L[0] += 1; L[-1] -= 1
            for j, q in enumerate(rows):
                for i, m in enumerate(q):
                    if m != ".": self.img.putpixel((a + i, b + j), (*self.mats[m][int(np.clip(L[j, i], 0, 4))], self.alpha.get(m, 255)))
        c = {"origin": list(o), "size": list(s), "uv": [x, y], "inflate": inflate}
        if rot: c["rotation"], c["pivot"] = list(rot), list(pivot)
        self.bones[bone]["cubes"].append(c)
        if twin:
            m = dict(c, origin=[-o[0] - w, o[1], o[2]], mirror=True)
            if rot: m["rotation"], m["pivot"] = [rot[0], -rot[1], -rot[2]], [-pivot[0], pivot[1], pivot[2]]
            self.bones[twin]["cubes"].append(m)

    def save(self, stem):
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + os.path.basename(stem), "texture_width": self.tex, "texture_height": self.tex}, "bones": list(self.bones.values())}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png")


def goblin():
    m = Model({"g": "#6f8f3a", "p": "#a9b45c", "k": "#20180f", "y": "#ffd23a", "w": "#e9e0bf", "l": "#6b4427", "h": "#4a3a2c", "r": "#8c2f22", "i": "#8b8f94", "u": "#8a5a30", "o": "#c79b4a", "n": "#c96a5a"})
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 7, 0), (16, 0, 0), "root"); m.bone("head", (0, 15, -1), (-14, 8, 0), "body")
    m.bone("arm_r", (-5, 14, 0), (-38, 0, 8), "body"); m.bone("arm_l", (5, 14, 0), (-46, 0, -6), "body"); m.bone("leg_r", (-2.5, 7, 0), (-14, 0, 0), "root"); m.bone("leg_l", (2.5, 7, 0), (12, 0, 0), "root")
    m.box("leg_r", (-4, 1, -2), (3, 6, 3), {"*": "h", "front": ["hhh", "hhh", "uuh", "hhh", "ggg", "ggg"]}, twin="leg_l"); m.box("leg_r", (-4, 0, -4), (3, 2, 5), {"*": "l", "front": ["lll", "wgw"]}, twin="leg_l")
    m.box("body", (-4, 7, -2), (8, 8, 5), {"*": "l", "front": ["lppggppl", "lpggggpl", "lppggppl", "llppppll", "lwlppwll", "llllllll", "oouooooo", "hhhhhhhh"], "back": ["llllllll", "llwlllll", "lwuwllll", "llwlllll", "llllluul", "llllluul", "oooooooo", "hhhhhhhh"]})
    m.box("body", (-4, 4, -2), (8, 4, 5), {"*": "h", "front": ["hhhhhhhh", "hhhuuhhh", "h.huuh.h", "...hh..."], "back": ["hhhhhhhh", "hhhhhhhh", "hh.hhh.h", "...h...."], "left": ["hhhhh", "hhhhh", "h.hh.", "..h.."], "right": ["hhhhh", "hhhhh", ".hh.h", "..h.."]}, inflate=.3)
    m.box("body", (4, 5, -1), (2, 4, 3), {"*": "u", "front": ["ll", "uu", "uo", "uu"]}); m.box("body", (-3, 15, -1), (6, 2, 3), "g")
    m.box("body", (-6, 13, -2), (3, 3, 5), {"*": "l", "right": ["lwllw", "lllll", "h.hh."]}, rot=(0, 0, 14), pivot=(-4, 14, 0), plate=True); m.box("body", (-7, 16, -1), (1, 3, 1), "w", rot=(0, 0, 26), pivot=(-6, 15, 0)); m.box("body", (-7, 15, 1), (1, 2, 1), "w", rot=(0, 0, 30), pivot=(-6, 15, 1))
    m.box("head", (-5, 15, -7), (10, 8, 8), {"*": "g", "front": ["gggggggggg", "gggggggggg", "kkkkggkkkk", "yyykggkyyy", "yykkggkkyy", "gkkggggkkg", "gkkkkkkkkg", "gwkwkkwkwg"], "right": ["gggggggg", "gggggggg", "ggggpggg", "ggggpggg", "gggggggg", "gggnnggg", "gggggggg", "gggggggg"]})
    m.box("head", (-1, 17, -9), (2, 2, 2), "p", lift=-1); m.box("head", (-1, 15.6, -11), (2, 2, 3), {"*": "p", "front": ["pp", "kk"]}, lift=-1); m.box("head", (-4, 14, -8), (8, 2, 4), {"*": "p", "top": ["kkkkkkkk", "kkkkkkkk", "kkkkkkkk", "pppppppp"]})
    m.box("head", (-4, 15, -9), (1, 2, 1), "w"); m.box("head", (3, 15, -9), (1, 3, 1), "w")
    for t in (0, 1):
        k = -1 if t == 0 else 1
        m.box("head", (-12 if t == 0 else 5, 18, -3), (7, 4, 1), {"*": "g", "front": ["ggggggg", "gnnnnng", ".gnnnng", "...gggg"] if t == 0 else ["ggggggg", "gnnnnng", "gnnnng.", "gggg..."], "back": ["ggggggg", "ggggggg", "gggggg.", "gggg..."] if t == 0 else ["ggggggg", "ggggggg", ".gggggg", "...gggg"], "top": None, "bottom": None}, rot=(0, -24 * k, -16 * k), pivot=(5 * k, 20, -3))
    m.box("head", (-13, 21, -3), (1, 2, 1), "o", rot=(0, 24, 16), pivot=(-5, 20, -3))
    m.box("head", (-5, 15, -7), (10, 8, 8), {"top": ["rrrrrrrrrr"] * 8, "back": ["rrrrrrrrrr"] * 6 + ["rr.rrrr.rr", "...r..r..."], "right": ["rrrrrrrr", "rrrrrrrr", "rrrr...r", "rrr....r", "rrr.....", "rrrr....", "rr......", "r......."], "left": ["rrrrrrrr", "rrrrrrrr", "r...rrrr", "r....rrr", ".....rrr", "....rrrr", "......rr", ".......r"], "front": ["rrrrrrrrrr", "rwrrrruurr"] + [".........."] * 6}, inflate=.5)
    m.box("head", (-1, 22, 0), (3, 3, 4), "r", rot=(-30, 0, 0), pivot=(0, 23, 0))
    m.box("arm_r", (-7, 6, -2), (3, 9, 3), {"*": "g", "front": ["ggg", "ggg", "gpg", "ggg", "lll", "uuu", "lll", "ggg", "gkg"], "right": ["ggg", "gpg", "ggg", "ggg", "lll", "uuu", "lll", "ggg", "ggg"]}, twin="arm_l")
    m.box("arm_r", (-6, 6, -7), (1, 1, 7), "u"); m.box("arm_r", (-6, 5, -18), (1, 5, 11), {"*": "i", "right": ["..iiiiiiiii", ".iiiihiiiii", "iiiiiiihiii", "iirriiiiiii", "i.irii.iiii"], "left": ["iiiiiiiii..", "iiiiihiiii.", "iiihiiiiiii", "iiiiiiirrii", "iiii.iiri.i"]}, folds=.1); m.box("arm_r", (-7, 6, 0), (3, 2, 1), "o")
    m.box("arm_l", (1, 3, -5), (10, 10, 1), {f: ["...uuuu...", ".uuluuluu.", ".uuluuluu.", "uuuliiluuu", "iiiiooiiii", "iiiiooiiii", "uuuliiluuu", ".uuluuluu.", ".uuluuluu.", "...uuuu..."] for f in ("front", "back")}, rot=(46, 0, 0), pivot=(5, 8, -4)); m.box("arm_l", (5, 7, -7), (2, 2, 2), "o", rot=(46, 0, 0), pivot=(5, 8, -4))
    return m


def skeleton():
    m = Model({"b": ("#cfc3a0", 1.1), "d": "#1a1712", "c": "#59e0d0", "i": "#6d655c", "s": "#97512b", "t": "#4b2f52", "u": "#5e4630", "o": "#a98a45", "e": "#8c8a84"})
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 11, 0), (6, 0, 0), "root"); m.bone("head", (0, 23, 0), (4, -10, 4), "body"); m.bone("arm_r", (-6, 22, 0), (-40, 0, 8), "body"); m.bone("arm_l", (6, 22, 0), (-46, 0, 0), "body"); m.bone("leg_r", (-2, 11, 0), (-14, 0, 2), "root"); m.bone("leg_l", (2, 11, 0), (12, 0, -2), "root")
    m.box("leg_r", (-3, 6, -1), (2, 5, 2), "b", twin="leg_l"); m.box("leg_r", (-4, 5, -2), (3, 2, 3), "b", twin="leg_l"); m.box("leg_r", (-3, 1, -1), (2, 4, 2), {"*": "b", "front": ["bb", "bd", "bd", "bb"]}, twin="leg_l"); m.box("leg_r", (-4, 0, -4), (3, 1, 6), {"*": "b", "top": ["bbb", "bbb", "bbb", "bdb", "bdb", "b.b"]}, twin="leg_l")
    m.box("leg_l", (.5, 1, -2), (3, 5, 4), {"*": "i", "front": ["iii", "isi", "iii", "iis", "i.i"]}, inflate=.3, plate=True)
    m.box("body", (-4, 10, -2), (8, 3, 4), {"*": "b", "front": ["bbbbbbbb", "bdbbbbdb", ".bb..bb."], "back": ["bbbbbbbb", "bdbbbbdb", "..bbbb.."]}); m.box("body", (-1, 13, 0), (2, 10, 2), {"*": "b", "front": ["bb", "dd"] * 5, "back": ["bb", "db"] * 5})
    for i, (w, y) in enumerate(((8, 14), (10, 16), (10, 18), (10, 20))): h = w // 2 - 1; m.box("body", (-w / 2, y, -3), (w, 1, 5), {"*": "b", "front": ["b" * h + ("..") + "b" * h], "top": ["b" * w] + ["b" + "." * (w - 2) + "b"] * 3 + ["b" * h + ".." + "b" * h], "bottom": ["b" * w] + ["b" + "." * (w - 2) + "b"] * 3 + ["b" * h + ".." + "b" * h]}, rot=(8, 0, 0), pivot=(0, y, 2))
    m.box("body", (-1, 15, -3.5), (2, 6, 1), "b"); m.box("body", (-7, 21, -1), (14, 2, 2), "b"); m.box("body", (-4, 4, -3), (8, 7, 1), {f: ["uuuoouuu", "tttttttt", "ttottott", "tttootot", "tt.ttt.t", "t..tt...", "...t...."] for f in ("front", "back")}, rot=(-6, 0, 0), pivot=(0, 11, -3)); m.box("body", (-4, 5, 2), (8, 6, 1), {f: ["uuuuuuuu", "tttttttt", "tttttttt", "t.tttt.t", "..tt.t..", "..t....."] for f in ("front", "back")}, rot=(10, 0, 0), pivot=(0, 11, 2))
    m.box("body", (-9, 20, -3), (6, 4, 6), {"*": "i", "front": ["iiiiii", "iisiii", "oooooo", "s.ii.i"], "right": ["iiiiii", "iiiisi", "oooooo", ".ii.is"]}, rot=(0, 0, 12), pivot=(-6, 22, 0), plate=True)
    m.box("body", (-4, 16, -4), (8, 5, 1), {"front": ["ssiiiiis", "siiiiii.", ".iioii..", "..iii...", "...s...."]}, rot=(0, 0, -20), pivot=(0, 19, -3))
    m.box("head", (-4, 25, -4), (8, 7, 8), {"*": "b", "front": ["bbbbbbbb", "bbbbbdbb", "bbbbbbdb", "bdddbddd", "bdcdbdcd", "bdddbddd", "bbbddbbb"], "right": ["bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbdb", "bbbbbbbb", "b.bbbbbb"]}); m.box("head", (-3, 24, -4), (6, 1, 3), {"*": "b", "front": ["bdbdbb"]}); m.box("head", (-3, 22, -4), (6, 2, 5), {"*": "b", "front": ["bdbdbd", "bbbbbb"], "top": ["dddddd"] * 5}, rot=(12, 0, 0), pivot=(0, 23, 1))
    m.box("head", (-4, 28, -4), (8, 4, 8), {"front": ["iiisiiii", "iiiisiii", "oooooooo", "...ii..."], "right": ["iiiiiiii", "issiiiii", "oooooooo", "iiiii..."], "left": ["iiiiiiii", "iiiiiiii", "oooooooo", "..iii..."], "back": ["iiiiiiii", "iiisiiii", "oooooooo", "iiiiiiii"], "top": ["iiiiiiii"] * 8}, inflate=.55, plate=True); m.box("head", (-3, 32.5, -3), (6, 1, 6), "i"); m.box("head", (-1, 33, -1), (2, 3, 2), "o"); m.box("head", (-.5, 27, -5), (1, 3, 1), "i"); m.box("head", (-5.4, 25, -2), (1, 4, 4), {"*": "i", "right": ["iiii", "isii", "iiii", ".ii."]}, plate=True)
    m.box("arm_r", (-7, 17, -1), (2, 6, 2), "b", twin="arm_l"); m.box("arm_r", (-7, 11, -1), (2, 6, 2), {"*": "b", "front": ["bb", "bd", "bd", "bd", "bb", "bb"]}, twin="arm_l"); m.box("arm_r", (-8, 10, -2), (4, 2, 3), {"*": "b", "front": ["bbbb", "b.b."]}, twin="arm_l")
    m.bone("spear", (-6, 11, -2), (40, 0, -8), "arm_r"); m.box("spear", (-7, -7, -3), (1, 30, 1), "u"); m.box("spear", (-8, 23, -3), (3, 8, 1), {f: [".e.", ".e.", "eee", "ees", "eee", "see", "eee", ".o."] for f in ("front", "back")}, folds=.05); m.box("spear", (-7.5, 19, -3.5), (2, 3, 2), "t"); m.box("spear", (-9, 15, -3), (3, 5, 0), {f: ["ttt", "ttt", ".tt", "t.t", "..t"] for f in ("front", "back")})
    m.bone("shield", (6, 12, -3), (40, -14, 0), "arm_l"); m.box("shield", (0, 3, -5), (12, 17, 1), {f: [".iiiiiiiiii.", "iuuuuiiuuuui", "iuuuuiiuuuui", "iuutuiiutuui", "iututiitutui", "iuutuiiutuui", "iiiiioooiiii", "iiiiioooiii.", "iuuuuiiuuud.", "iuuuuiiuud..", "iuutuiiudu..", "iututiiduuui", "iuutuiiutuui", "iuuuuiiuuuui", "i.uuuiiuuu.i", "..uuuiiuu...", "...iiiiii..."] for f in ("front", "back")}, plate=True); m.box("shield", (4, 10, -7), (4, 4, 2), "o", plate=True); m.box("shield", (5, 11, -9), (2, 2, 2), "e")
    return m


def slime():
    m = Model({"a": ("#3fc7a6", 1.0), "A": ("#3fc7a6", 1.1), "q": "#eafff5", "k": "#07322d", "c": "#ff9a3c", "b": "#ddd2ae", "d": "#1c1712", "e": "#a9b3bb", "o": "#c79b4a", "u": "#5e4630"})
    m.alpha = {"a": 120, "A": 165}
    m.bone("root", (0, 0, 0)); m.bone("inside", (0, 6, 0), None, "root"); m.bone("body", (0, 0, 0), None, "root")
    m.box("inside", (1, 1, 1), (5, 5, 5), {"*": "b", "front": ["bbbbb", "bbbbb", "ddbdd", "ddbdd", "bbdbb"]}, rot=(16, -20, -18), pivot=(4, 3, 3)); m.box("inside", (2, 0, 0), (4, 1, 3), {"*": "b", "front": ["bdbd"]}, rot=(16, -20, -18), pivot=(4, 3, 3))
    m.box("inside", (-2, 2, 2), (1, 13, 2), "e", rot=(12, 0, 26), pivot=(-1, 8, 2)); m.box("inside", (-4, 14, 2), (5, 1, 2), "o", rot=(12, 0, 26), pivot=(-1, 8, 2)); m.box("inside", (-2, 15, 2), (1, 5, 2), "u", rot=(12, 0, 26), pivot=(-1, 8, 2)); m.box("inside", (-1, 6, -2), (4, 4, 4), "c", rot=(20, 30, 10), pivot=(1, 8, 0), lift=1)
    m.box("inside", (4, 1, -4), (3, 1, 3), "o", rot=(10, 20, 0), pivot=(5, 2, -3)); m.box("inside", (-3, 1, 5), (6, 1, 1), "b", rot=(0, 30, 10), pivot=(0, 1, 5))
    face = ["AAAAAAAAAAAAAAAAAA", "AqqqAAAAAAAAAAAAAA", "AqaaaaaaaaaaaaaaAA", "AqaaaaaaaaaaaaaaaA", "AaakkkaaaaaakkkaaA", "AaakqkaaaaaakqkaaA", "AaakkkaaaaaakkkaaA", "AaakkkaaaaaakkkaaA", "AaaaakaaaaaakaaaaA", "AaaaaakkkkkkaaaaaA", "AaaaaaakkkkaaaaaaA", "AAaaaaaaaaaaaaaaAA", "AAAAAAAAAAAAAAAAAA"]
    side = ["AAAAAAAAAAAAAAAAAA", "AAAAAAAAAAAAAAqqAA"] + ["AaaaaaaaaaaaaaaqaA"] * 2 + ["AaaaaaaaaaaaaaaaaA"] * 7 + ["AAaaaaaaaaaaaaaaAA", "AAAAAAAAAAAAAAAAAA"]
    m.box("body", (-9, 0, -9), (18, 13, 18), {"front": face, "right": side, "left": side, "back": side, "top": ["A" * 18] * 2 + ["AA" + "a" * 14 + "AA"] * 14 + ["A" * 18] * 2}, folds=.05)
    m.box("body", (-6, 13, -6), (12, 3, 12), {"*": "a", "front": ["aAAAAAAAAAAa", "AqqaaaaaaaaA", "AaaaaaaaaaaA"]}, folds=.05); m.box("body", (-3, 16, -3), (6, 2, 6), "A", folds=.05)
    skirt = ["AA.AAAA..AAAAA.AAAA.", "AAAAAAAAAAAAAAAAAAAA"]
    m.box("body", (-10, 0, -10), (20, 2, 20), {"front": skirt, "back": skirt, "left": skirt, "right": skirt, "top": ["A" * 20] + ["A" + "." * 18 + "A"] * 18 + ["A" * 20]}, folds=.05)
    for x, y, z, s in ((-12, 0, -4, 3), (11, 0, 3, 2), (6, 0, -13, 3), (-5, 18, 1, 2), (4, 19, -1, 1)): m.box("body", (x, y, z), (s, s, s), "A", folds=.05)
    return m


def wolf():
    m = Model({"f": ("#4b5160", 1.15), "l": "#8b8f96", "k": "#14151b", "b": "#d8ccaa", "y": "#ff7a2a", "w": "#f2ead0", "r": "#a13a3a", "i": "#6a6660", "n": "#2b2e3a", "s": "#7d3f37"})
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 13, 0), None, "root"); m.bone("neck", (0, 16, -8), (-14, 0, 0), "body"); m.bone("head", (0, 18, -11), (22, 12, 0), "neck"); m.bone("jaw", (0, 17, -16), (20, 0, 0), "head"); m.bone("tail", (0, 17, 10), (-18, 0, 0), "body")
    fur = lambda w, h, a="f", b="l": [a * w] * (h - 3) + [(a + a + b) * (w // 3) + a * (w % 3), (b + a + b) * (w // 3) + b * (w % 3), b * w]
    m.box("body", (-5, 9, -9), (10, 11, 10), {"*": "f", "front": fur(10, 11), "right": fur(10, 7) + ["l" * 10] * 2 + ["l.ll.lll.l", "...l...l.."], "left": ["ffffffffff", "ffsfffffff", "fffsffffff", "ffffsfffff"] + ["ffffffffff"] * 2 + ["fllffllffl"] + ["l" * 10] * 2 + ["l.lll.ll.l", "..l...l..."], "bottom": ["l" * 10] * 10, "top": ["ffffnnffff"] * 10}); m.box("body", (-4, 10, 1), (8, 9, 10), {"*": "f", "right": fur(10, 9), "left": fur(10, 9), "top": ["fffnnfff"] * 10, "bottom": ["llllllll"] * 10})
    for i, (y, z, h) in enumerate(((19, -9, 4), (19, -6, 4), (19, -3, 3), (18, 1, 3), (18, 4, 2))): m.box("body", (-2, y, z), (4, h, 2), "n", rot=(-34, 0, 0), pivot=(0, y, z))
    m.box("neck", (-6, 11, -13), (12, 12, 6), {"*": "f", "front": ["ffffffffffff"] * 6 + ["lfflllllfffl", "llllllllllll", "llllllllllll", "l.lllllll.ll", "..ll.lll..l.", "...l..l....."], "right": ["ffffff"] * 8 + ["lfflfl", "llllll", ".ll.l.", "..l..."], "left": ["ffffff"] * 8 + ["lfflfl", "llllll", ".l.ll.", "...l.."], "top": ["fffffnnfffff"] * 6}); m.box("neck", (-5, 12, -15), (10, 10, 3), {"*": "f", "front": ["ffffffffff"] * 4 + ["flllllllff", "llllllllll", "llllllllll", "l.llllll.l", "..ll.ll...", "...l......"]})
    m.box("neck", (-6, 13, -12), (12, 2, 5), {"*": "i", "bottom": None}, inflate=.4, plate=True)
    for x in (-7, 6): m.box("neck", (x - (1 if x < 0 else 0), 13.5, -11), (2, 1, 1), "w"); m.box("neck", (x - (1 if x < 0 else 0), 13.5, -9), (2, 1, 1), "w")
    m.box("head", (-4, 16, -18), (8, 7, 7), {"*": "f", "front": ["ffnnnnff", "ffnnnnff", "ffffffff", "kykffkyk", "fkyffykf", "llffffll", "llllllll"], "right": ["fffffff"] * 4 + ["ffffffk", "lllffff", "lllllll"]}); m.box("head", (-4, 16, -18), (8, 7, 7), {"front": ["..bbbb..", ".bbbbbb.", "bbbbbdbb".replace("d", "k"), "b..bb..b", "b..bb..b", ".b.bb.b.", "...bb..."], "top": ["........"] * 3 + [".bbbbbb."] * 4, "right": [".......", "....bbb", "....bbb", "......b", "......b", ".......", "......."], "left": [".......", "bbb....", "bbb....", "b......", "b......", ".......", "......."]}, inflate=.35)
    m.box("head", (-2, 17, -24), (4, 3, 6), {"*": "l", "front": ["kkkk", "lkkl", "llll"], "top": ["ffff"] * 5 + ["kkkk"]}); m.box("head", (-2, 16, -24), (4, 1, 6), {"front": ["w..w"], "right": [".w.w.w"], "left": ["w.w.w."]}); m.box("head", (-2, 20, -23), (4, 1, 5), {"*": "b", "top": ["bbbb", "bbbb", "bkbb", "bbbb", ".bb."]}, inflate=.1)
    m.box("jaw", (-2, 15, -23), (4, 1, 6), {"*": "l", "top": ["rrrr"] * 5 + ["rrrr"]}); m.box("jaw", (-2, 16, -23), (4, 1, 6), {"front": ["w..w"], "right": ["w.w..w"], "left": ["w..w.w"]})
    for x, z in ((-4, 1), (2, -1)): m.box("head", (x, 22, -13), (2, 5, 1), {"*": "f", "front": ["n.", "fn", "ff", "rf", "rf"] if x < 0 else [".n", "n.", "ff", "fr", "fr"]}, rot=(-12, 0, 10 * z), pivot=(x + 1, 22, -13))
    for i, (x, z, r) in enumerate(((-5, -8, -16), (2, -8, 14), (-4, 6, 16), (1, 6, -12))):
        b = "leg%d" % i; m.bone(b, (x + 1.5, 11, z + 1.5), (r, 0, 0), "body"); back = i > 1
        m.box(b, (x, 6, z - (1 if back else 0)), (3, 7, 5 if back else 4), {"*": "f"}); m.box(b, (x, 1, z + (2 if back else 1)), (3, 6, 3), {"*": "l", "front": ["fff", "flf", "lll", "lll", "lll", "lll"]}); m.box(b, (x, 0, z - (1 if not back else 0)), (3, 2, 5), {"*": "l", "front": ["lll", "wkw"]})
    m.box("tail", (-2, 14, 9), (4, 4, 5), "f"); m.box("tail", (-2.5, 13.5, 13), (5, 5, 6), {"*": "f"}, rot=(12, 0, 0), pivot=(0, 16, 13)); m.box("tail", (-1.5, 14, 19), (3, 4, 4), "l", rot=(12, 0, 0), pivot=(0, 16, 13))
    return m


def bandit():
    m = Model({"s": "#d9a77f", "k": "#17130f", "c": "#3d4a3a", "h": "#59402c", "l": "#7a4f2c", "r": "#9c2f2a", "p": "#3a3430", "o": "#d0a04a", "i": "#a4adb5", "t": "#c7b48c", "g": "#5fae7a", "e": "#e8b23a", "w": "#f0eee6", "u": "#4a3524"})
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 12, 0), (5, 0, 0), "root"); m.bone("head", (0, 24, 0), (2, 14, 0), "body"); m.bone("arm_r", (-5, 22, 0), (-52, 14, 6), "body"); m.bone("arm_l", (5, 22, 0), (-24, 0, -14), "body"); m.bone("leg_r", (-2, 12, 0), (-16, 0, 3), "root"); m.bone("leg_l", (2, 12, 0), (14, 0, -4), "root")
    m.box("leg_r", (-4, 0, -2), (4, 12, 4), {"*": "p", "front": ["pppp"] * 4 + ["pttp", "pppp", "uuuu", "uuuu", "luul", "uuuu", "uuuu", "kkkk"], "right": ["pppp"] * 6 + ["uuuu"] * 5 + ["kkkk"], "left": ["pppp"] * 6 + ["uuuu"] * 5 + ["kkkk"], "back": ["pppp"] * 6 + ["uuuu"] * 5 + ["kkkk"]}, twin="leg_l"); m.box("leg_r", (-4, 5, -2), (4, 2, 4), {"*": "l", "bottom": None, "top": None}, inflate=.45, twin="leg_l"); m.box("leg_r", (-4, 0, -4), (4, 2, 2), {"*": "u", "front": ["uuuu", "kkkk"]}, twin="leg_l")
    m.box("body", (-4, 12, -2), (8, 12, 4), {"*": "t", "front": ["ttssssTT".replace("T", "t"), "tttsstTT".replace("T", "t"), "tttkkttt"] + ["ttttkttt"] * 6 + ["pppppppp"] * 3}); m.box("body", (-4, 13, -2), (8, 11, 4), {"*": "c", "front": ["cc....cc", "ccc..ccc", "clc..ccc", "clcc.ccc", "cllc.ccc", "cccl.ccc", "ccclcccc", "cccl.lcc", "ccc..clc", "llllolll", "ccc..ccc"], "back": ["cccccccc", "clcccccc", "cclccccc", "ccclcccc", "cccclccc", "ccccclcc", "cccccclc", "cccccccc", "cccccccc", "llllllll", "cccccccc"]}, inflate=.35)
    m.box("body", (-5, 5, -3), (4, 9, 1), {f: ["cccc"] * 6 + ["cctc", "ccc.", ".c.."] for f in ("front", "back")}, rot=(-6, 0, 4), pivot=(-3, 14, -2)); m.box("body", (1, 5, -3), (4, 9, 1), {f: ["cccc"] * 6 + ["cccc", ".ccc", "..c."] for f in ("front", "back")}, rot=(-9, 0, -4), pivot=(3, 14, -2)); m.box("body", (-5, 4, 2), (10, 10, 1), {f: ["cccccccccc"] * 6 + ["ccccccctcc", "cc.ccccccc", "c...ccc.cc", "......c..c"] for f in ("front", "back")}, rot=(12, 0, 0), pivot=(0, 14, 2))
    for i, (x, y) in enumerate(((-3, 21), (-2, 19), (-1, 17), (0, 15))): m.box("body", (x - .5, y - 1, -4), (1, 2, 1), {"*": "g" if i % 2 else "r", "top": ["t"]})
    m.box("body", (4, 11, -2), (2, 4, 4), {"*": "l", "right": ["llll", "loll", "llll", "llll"], "left": ["llll", "llol", "llll", "llll"]}, plate=True); m.box("body", (-6, 12, -1), (2, 3, 3), "u", plate=True)
    m.box("body", (3, 18, -3), (6, 6, 6), {"*": "h", "front": ["hhhhhh", "hhhhhh", "hhhhhh", "llllll", "h.hh.h", "..h..."], "left": ["hhhhhh", "hhhhhh", "hhhhhh", "llllll", "h.hh.h", "..h..."], "back": ["hhhhhh"] * 3 + ["llllll", "h.hh.h", "..h..."], "right": None}, rot=(0, 0, -8), pivot=(5, 23, 0))
    m.box("head", (-4, 24, -4), (8, 8, 8), {"*": "s", "front": ["ssssssss", "ssssssss", "ssssssss", "skkssksk".replace("sksk", "skks"), "swesseWs".replace("W", "w"), "swesseWs".replace("W", "w"), "rrrrrrrr", "rrrrrrrr"]}); m.box("head", (-4, 23, -4), (8, 4, 8), {"*": "r", "top": None, "bottom": None, "front": ["r......r", "rrrrrrrr", "rrrrrrrr", "rrrrrrrr"]}, inflate=.35); m.box("head", (-4, 22, -4), (8, 2, 8), "r", inflate=.8)
    m.box("body", (1, 14, 2.6), (3, 9, 1), {f: ["rrr", "rrr", "rrr", "rrr", "rrr", "rrr", "rrr", "r.r", "r.."] for f in ("front", "back")}, rot=(22, 0, -10), pivot=(2, 23, 3)); m.box("body", (-1, 16, 2.8), (2, 7, 1), {f: ["rr"] * 6 + [".r"] for f in ("front", "back")}, rot=(34, 0, 8), pivot=(0, 23, 3))
    m.box("head", (-4, 24, -4), (8, 8, 8), {"*": "c", "bottom": None, "front": ["cccccccc", "cc....cc", "c......c", "c......c", "c......c", "c......c", "c......c", "cc....cc"], "right": ["cccccccc"] * 8, "left": ["cccccccc"] * 8}, inflate=.75); m.box("head", (-4, 31, -6), (8, 2, 3), {"*": "c", "front": ["cccccccc", "c.cccc.c"]}, rot=(12, 0, 0), pivot=(0, 32, -4)); m.box("head", (-3, 27, 4), (6, 5, 3), "c", rot=(-24, 0, 0), pivot=(0, 30, 4)); m.box("head", (-2, 26, 6), (4, 3, 2), "c", rot=(-24, 0, 0), pivot=(0, 30, 4))
    m.box("arm_r", (-8, 12, -2), (4, 12, 4), {"*": "t", "front": ["cccc"] * 3 + ["tttt"] * 3 + ["tttt", "llll", "loll", "llll", "ssss", "ssss"], "right": ["cccc"] * 3 + ["tttt"] * 4 + ["llll", "llll", "llll", "ssss", "ssss"], "left": ["cccc"] * 3 + ["tttt"] * 4 + ["llll", "llll", "llll", "ssss", "ssss"], "back": ["cccc"] * 3 + ["tttt"] * 4 + ["llll", "loll", "llll", "ssss", "ssss"]}, twin="arm_l"); m.box("arm_r", (-8, 14, -2), (4, 3, 4), {"*": "l", "top": None, "bottom": None}, inflate=.4, plate=True, twin="arm_l")
    for b, x in (("arm_r", -6.5), ("arm_l", 5.5)):
        m.box(b, (x, 11.5, -4), (1, 2, 6), "u"); m.box(b, (x - 1, 11, -5), (3, 3, 1), "o"); m.box(b, (x, 11, -14), (1, 3, 9), {"*": "i", "right": [".iiiiiiii", "iiiiiiiii", "..iiiiiii"] if b == "arm_r" else ["..iiiiiii", "iiiiiiiii", ".iiiiiiii"], "left": ["iiiiiiii.", "iiiiiiiii", "iiiiiii.."] if b == "arm_r" else ["iiiiiii..", "iiiiiiiii", "iiiiiiii."]}, folds=.05, rot=(-6, 0, 0), pivot=(x, 12, -5))
    m.box("body", (-6, 14, 3), (13, 1, 2), "u", rot=(0, 0, 38), pivot=(0, 18, 3)); m.box("body", (-1, 11, 3), (2, 12, 2), "l", rot=(0, 0, 38), pivot=(0, 18, 3))
    return m


def knight():
    m = Model({"e": ("#7d8489", 1.25), "d": ("#4a5157", 1.2), "o": "#b08a45", "r": "#7e2430", "k": "#0c0e12", "c": "#8fe6ff", "s": "#86502f", "u": "#40311f", "t": "#5f6b73", "w": "#cfd6da"})
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 12, 0), (3, 0, 0), "root"); m.bone("head", (0, 25, 0), (8, 10, 0), "body"); m.bone("arm_r", (-6, 23, 0), (-30, 0, 7), "body"); m.bone("arm_l", (6, 23, 0), (-24, 0, -14), "body"); m.bone("leg_r", (-2.5, 12, 0), (-13, 0, 3), "root"); m.bone("leg_l", (2.5, 12, 0), (12, 0, -3), "root")
    m.box("leg_r", (-5, 0, -2), (4, 12, 4), "t", folds=.5, twin="leg_l"); m.box("leg_r", (-5, 7, -2), (4, 5, 4), {"*": "d", "front": ["dddd", "dddd", "dsdd", "dddd", "oooo"]}, inflate=.5, plate=True, twin="leg_l"); m.box("leg_r", (-5, 5, -4), (4, 3, 2), {"*": "e", "front": ["eeee", "eooe", ".ee."]}, inflate=.3, plate=True, twin="leg_l"); m.box("leg_r", (-5, 1, -3), (4, 5, 5), {"*": "e", "front": ["eeee", "eewe", "eewe", "seee", "eeee"]}, inflate=.35, plate=True, twin="leg_l"); m.box("leg_r", (-5, 0, -5), (4, 2, 7), {"*": "d", "front": ["dddd", "eeee"]}, inflate=.3, plate=True, twin="leg_l")
    m.box("body", (-4, 12, -2), (8, 13, 4), "t", folds=.5); m.box("body", (-5, 17, -3), (10, 8, 6), {"*": "e", "front": ["oeeeeeeeeo", "eeeewweeee", "eseewweeee", "eeeewweeee", "eeeewweese", "eeeewweeee", ".eeeeeeee.", "..oooooo.."], "back": ["oeeeeeeeeo", "eeeeddeeee", "eeeeddeeee", "eseeddeeee", "eeeeddeeee", "eeeeddeese", ".eeeeeeee.", "..oooooo.."]}, plate=True); m.box("body", (-1, 18, -4), (2, 6, 1), "e", plate=True); m.box("body", (-4, 13, -2), (8, 4, 4), {"*": "d", "front": ["dddddddd", "eeeeeeee", "dddddddd", "eeeeeeee"]}, inflate=.5); m.box("body", (-5, 12, -3), (10, 2, 6), {"*": "u", "front": ["uuuuoouuuu", "uuuuoouuuu"]}, inflate=.2)
    for x, z in ((-6, 9), (3, -9)): m.box("body", (x, 7, -3), (3, 6, 6), {"*": "e", "front": ["eee", "ddd", "eee", "ddd", "ese", "ooo"], "top": None, "bottom": None}, rot=(0, 0, z), pivot=(x + 1.5, 13, 0), plate=True)
    tab = ["rrrrrr", "rrrrrr", "rroorr", "roooor", "rroorr", "rroorr", "rrrrrr", "rrr.rr", "r.r.r.", "..r..."]
    m.box("body", (-3, 2, -4), (6, 10, 1), {"front": tab, "back": tab}, rot=(-7, 0, 0), pivot=(0, 12, -4)); m.box("body", (-3, 3, 3), (6, 9, 1), {"front": tab[1:], "back": tab[1:]}, rot=(9, 0, 0), pivot=(0, 12, 3)); m.box("body", (-3, 24, -2), (6, 2, 4), "d", inflate=.4)
    cape = ["rrrrrrrrrr"] * 11 + ["rrrrrr.rrr", "rr.rrr.rrr", "r..rr...rr", "...r....r."]
    m.box("body", (-5, 9, 3), (10, 15, 1), {"front": cape, "back": cape}, rot=(13, 0, 0), pivot=(0, 24, 3))
    m.box("head", (-4, 25, -4), (8, 9, 8), {"*": "e", "front": ["eeeooeee", "eeeooeee", "eeeooeee", "kkkookkk", "kcckkcck".replace("kk", "oo", 1), "eeeooeee", "ekeooeke", "eekookee", "ekeooeke"], "right": ["eeeeeeee", "eeeeeeee", "eeeseeee", "eeeeeekk", "eeeeeekk", "eeeeeeee", "eesseeee", "eeseeeke", "oooooooo"], "left": ["eeeeeeee", "eeeeeeee", "eeeeeeee", "kkeeeeee", "kkeeeeee", "eeeeeeee", "eeeeesee", "ekeeeeee", "oooooooo"], "back": ["eeeeeeee"] * 8 + ["oooooooo"]}, inflate=.5, plate=True); m.box("head", (-3, 34, -3), (6, 1, 6), "e", inflate=.4); m.box("head", (-1, 35, -4), (2, 2, 8), "d")
    pl = ["....rrrrr...", ".rrrrrrrrrr.", "rrrrrrrrrrrr", "rrrrrrrrrrrr", "..rrrrrrrrrr", "......rrrrr."]
    m.box("head", (-.5, 36, -4), (1, 6, 12), {"right": [q[::-1] for q in pl], "left": pl, "top": ["r"] * 12}, folds=.6)
    m.box("arm_r", (-9, 13, -2), (4, 12, 4), "t", folds=.5, twin="arm_l"); m.box("arm_r", (-10, 21, -3), (6, 5, 6), {"*": "e", "front": ["eeeeee", "eeeese", "eeeeee", "oooooo", "dd..dd"], "right": ["eeeeee", "eeeeee", "eeseee", "oooooo", "dd..dd"]}, rot=(0, 0, 8), pivot=(-6, 24, 0), plate=True, twin="arm_l"); m.box("arm_r", (-9, 19, -2), (4, 2, 4), "d", inflate=.6, plate=True, twin="arm_l"); m.box("arm_r", (-9, 13, -2), (4, 5, 4), {"*": "e", "front": ["oooo", "eeee", "esee", "eeee", "dddd"], "right": ["oooo", "eeee", "eeee", "eese", "dddd"]}, inflate=.45, plate=True, twin="arm_l"); m.box("arm_r", (-9, 11, -2), (4, 3, 4), "d", inflate=.2, plate=True, twin="arm_l")
    m.bone("sword", (-7, 12, 0), (-12, 0, 0), "arm_r"); m.box("sword", (-7.5, 11.5, -4), (1, 1, 7), "u"); m.box("sword", (-8, 11, 3), (2, 2, 2), "o"); m.box("sword", (-8, 8, -5), (2, 8, 1), "o", plate=True); bl = ["..www.wwwwwwwwwww", "wwwwwtttttttttttt", "..wwwwwww.wwwwwww"]; m.box("sword", (-7.5, 10.5, -22), (1, 3, 17), {"right": [q[::-1] for q in bl], "left": bl, "top": ["w"] * 17, "bottom": ["w"] * 17}, folds=.05)
    if True: m.bones["sword"]["cubes"][-1]["mirror"] = True
    m.bone("shield", (7, 13, -3), (24, -52, 0), "arm_l"); sh = ["eeeeeeeeeee", "erronoorrre".replace("n", "o"), "errrrorrrre", "erorororore", "errooooorre", "eoooooooooe", "errooooorre", "erorororore", "errrrorrrre", "errrrorrre.", ".errrorr...", ".errrorrre.", "..errorre..", "..errorre..", "...eeeee...", "....eee....", ".....e....."]
    m.box("shield", (2, 3, -5), (11, 17, 1), {"front": sh, "back": sh}, plate=True); m.box("shield", (6, 11, -7), (3, 3, 2), "o", plate=True)
    return m


ALL = {f.__name__: f for f in (goblin, skeleton, slime, wolf, bandit, knight)}
if __name__ == "__main__":
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for n in sys.argv[2:] or ALL:
        m = ALL[n](); m.save(os.path.join(out, n)); q = geo_quads(os.path.join(out, n + ".geo.json"), m.img)
        h, deep = {"goblin": 30, "slime": 28, "wolf": 32, "knight": 45}.get(n, 40), n == "wolf"; k = 460 / h; ims = []
        for yaw, w in ((-32, .92), (90, 1.15 if deep else .92), (150, .92)): ims.append(draw(q, yaw, 10, k, size=(h * w * 1.2, h), center=(0, h / 2 - 2, 0)))
        o = Image.new("RGB", (sum(i.width for i in ims), 460)); x = 0
        for i in ims: o.paste(i, (x, 0)); x += i.width
        o.save(os.path.join(out, n + "_view.png"))
