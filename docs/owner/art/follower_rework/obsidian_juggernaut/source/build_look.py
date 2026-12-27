"""Obsidian Juggernaut (PREVIEW, not in the mod): skin 64x64, head and body pieces, armour, glow masks.   python3 -B build_look.py   -> ../model/
Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench. The giant fist is made in Blender: ../weapon/make_fist.py.
The model faces -z, their right hand is -x, 1 texel = 1 unit. Glass = big flat facets with a lit edge; the joints between two facets are either dark or lava."""
import functools, json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour, face_rects
from heads import paint_head

ID = "obsidian_juggernaut"
M = {"o": ["#110c14", "#211924", "#372a3a", "#574557", "#8d7787"], "h": ["#0c080e", "#19121b", "#2a202d", "#453645", "#6d5a69"],        # black glass, and a darker one
     "e": ["#c23a10", "#f0641a", "#ff9328", "#ffc04a", "#fff0a6"],                                                                  # lava: the only thing on the glow mask
     "d": ["#2a0a12", "#4c0e14", "#7e1a16", "#a92c18", "#c8421a"],                                                                  # glass with fire behind it, does not shine by itself
     "g": ["#54280e", "#925216", "#cb8528", "#efb64a", "#ffe394"]}
M["s"] = M["o"]
def h3(a, b, s): return (a * 73856093 ^ b * 19349663 ^ s * 83492791) % 997 / 997

@functools.lru_cache(None)
def facets(seed, w, h, base, lava):
    """one face of a glass slab: slanted cells, each one flat value; the upper left edge of a cell is lit, its lower right edge is a joint: dark, or lava for some pairs of cells"""
    cw, ch = max(1, round(w / 3.9)), max(1, round(h / 3.9)); n = cw * ch; p = [((k % cw + .5 + (h3(k, 1, seed) - .5) * .95 + .3 * (k // cw % 2) - .15) * w / cw, (k // cw + .5 + (h3(k, 2, seed) - .5) * .95) * h / ch) for k in range(n)]
    lean = .55 if h3(1, 7, seed) > .5 else -.55
    def cell(i, j): return min(range(n), key=lambda k: math.hypot(i + .5 - p[k][0] + lean * (j + .5 - p[k][1]), j + .5 - p[k][1]))
    C = [[cell(i, j) for i in range(w)] for j in range(h)]; out = [[None] * w for _ in range(h)]
    for j in range(h):
        for i in range(w):
            c = C[j][i]; v = base + (-1, 1, 0)[(c % cw + 2 * (c // cw) + seed) % 3] + (j == 0) - (j == h - 1 and h > 3)
            up = j and C[j - 1][i] != c; left = i and C[j][i - 1] != c; dn = C[j + 1][i] if j < h - 1 else c; rt = C[j][i + 1] if i < w - 1 else c
            o = dn if dn != c else rt
            if o != c: out[j][i] = ("e", 1 + int(h3(i // 2, j // 2, seed) * 2.6)) if h3(min(c, o), max(c, o), seed + 3) < lava else ("o", max(0, v - 2))
            else: out[j][i] = ("o", max(0, min(4, v + bool(up or left))))
    return out
def glass(seed, base=2, lava=0.): return lambda i, j, w, h: facets(seed, w, h, base, lava)[j][i]
def every(seed, base=2, lava=0., **kw):
    """each side of the slab with facets of its own"""
    return {f: kw.get(f, glass(seed + k, base, lava if f != "bottom" else 0)) for k, f in enumerate(("front", "right", "left", "back", "top", "bottom"))}
def spike(t0, t1, seed):
    """a crystal: t runs from the tip (0) to the root (1). Black glass, one lit edge; towards the root the fire behind the glass climbs up in veins of different length"""
    def f(i, j, w, h):
        t = t0 + (t1 - t0) * (j + .5) / h; vein = (.0, .22, .10)[(i + seed) % 3] + h3(i, 1, seed) * .1
        if t > 1.06 - vein * .6: return "e", 1 + (vein > .2)
        if t > .86 - vein: return "d", 3 - (vein < .1)
        if t > .70 - vein: return "d", 1
        if t > .60 - vein: return "d", 0
        return "o", (4 if t < .3 else 3) if i == 0 else 1 if i == w - 1 else 2
    return f
def crack(base, path):
    """a vein of lava drawn by hand over a pane: rows of digits, 1 dull to 5 white hot"""
    return lambda i, j, w, h: ("e", int(path[j][i]) - 1) if path[j][i] != "." else base(i, j, w, h)
def pane(seed, fire=0):
    """a long splinter with a ridge down its middle: lit on one side, dark on the other, a broken lower edge; fire = rows at the top that still glow through"""
    def f(i, j, w, h):
        m = w / 2 + (h3(j // 3, 2, seed) > .6) - .5; v = 3 - (i > 0) * (h3(j // 3, 4, seed) > .5) if i < m else 1 - (h3(j // 2, 5, seed) > .6)
        if fire and j < fire + (i + seed) % 2: return ("d", 3 - j) if j < 3 else ("d", 0)
        return "o", 4 if i == 0 and j > 1 else 0 if j == h - 1 else v
    return f
def gold(i, j, w, h): return "g", (3 + (i % 5 == 1) if j == 0 else 0 if j == h - 1 else 1 if j == h - 2 else 2) if h > 2 else (3 if j == 0 else 1)
def rows(txt, **key): return lambda i, j, w, h: None if txt[j][i] == "." else (txt[j][i], 2) if txt[j][i] in M else key.get(txt[j][i]) or KEY[txt[j][i]]
KEY = {"0": ("o", 0), "1": ("o", 1), "2": ("o", 2), "3": ("o", 3), "4": ("o", 4), "a": ("e", 0), "b": ("e", 1), "c": ("e", 2), "y": ("e", 3), "w": ("e", 4), "G": ("g", 3), "L": ("g", 4), "k": ("g", 1), "K": ("g", 0), "D": ("d", 1), "R": ("d", 3)}
LINK_A = rows(["LGg", "G.g", "G.g", "G.k", "gkK"]); LINK_B = rows(["G", "g", "g", "g", "k"])                       # one link seen flat, and from its edge

def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def aim(d, twist):
    """a turn that brings +y to d, after a twist about the own axis"""
    y = np.array(d, float); y /= np.linalg.norm(y); x = np.cross(y, (0, 0, 1.)); x /= np.linalg.norm(x); a = math.radians(twist); c, s = math.cos(a), math.sin(a)
    return np.stack([x, y, np.cross(x, y)], 1) @ np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])

POINT = np.array([[1, 0, -1], [1, 1, 1], [1, -2, 1]]) / np.sqrt([[2], [3], [6]]); assert np.linalg.det(POINT) > .99                      # a cube with one corner straight up

class Pieces(Armour):
    """skin_kit's Armour with a pixel painter and bones of its own; every 'e' pixel also goes on the glow mask"""
    def __init__(self, bones):
        super().__init__(M, 128); self.bones = bones; self.cubes = {b: [] for b in bones}; self.glow = Image.new("RGBA", (128, 128)); self.n = 0; self.free = []
    def add(self, bone, o, size, art, inf=0, rot=None, pivot=None):
        art = art if isinstance(art, dict) else {"*": art}; self.free.append((bone, o, size, art, inf, rot, pivot)); self.cubes[bone].append(None); self.n += 1
    def flush(self):
        """tallest pieces first on the sheet, the cubes keep their order"""
        at = {b: 0 for b in self.bones}; todo = []
        for q in self.free: todo.append((q, at[q[0]])); at[q[0]] += 1
        x = y = r = 0
        for (bone, o, size, art, inf, rot, pivot), k in sorted(todo, key=lambda t: -(t[0][2][1] + t[0][2][2])):
            w, h, d = size; W, H = 2 * (w + d), h + d
            if x + W > 128: x, y, r = 0, y + r, 0
            assert y + H <= 128, ("sheet full", y + H)
            for f, (a, b, fw, fh) in face_rects(x, y, size).items():
                fn = art.get(f, art.get("*"))
                for j in range(fh if fn else 0):
                    for i in range(fw):
                        q = fn(i, j, fw, fh)
                        if q is None: continue
                        m, v = q; v = max(0, min(4, v if m == "e" or f in art else v + (f == "top") - (f == "bottom"))); c = (*self.mats[m][v], 255); self.img.putpixel((a + i, b + j), c)
                        if m == "e": self.glow.putpixel((a + i, b + j), c)
            c = {"origin": [round(v, 2) for v in o], "size": list(size), "uv": [x, y], "inflate": inf}
            if rot is not None: c["rotation"], c["pivot"] = [round(v, 2) for v in rot], [round(v, 2) for v in (pivot or [o[i] + size[i] / 2 for i in range(3)])]
            self.cubes[bone][k] = c; x += W; r = max(r, H)
        self.used = y + r
    def pair(self, bones, o, size, seed, base=2, lava=0., inf=0, rot=(0, 0, 0), pivot=None, **kw):
        """the same slab on both sides, each with facets of its own"""
        for s, b in zip((1, -1), bones):
            self.add(b, (o[0] if s > 0 else -o[0] - size[0], o[1], o[2]), size, every(seed + 11 * s, base, lava, **kw), inf, (rot[0], rot[1] * s, rot[2] * s), pivot and (pivot[0] * s, *pivot[1:]))
    def spike(self, bone, root, d, steps, twist, seed=1):
        """a crystal: one or two columns on one axis, grown to one corner, and a cube standing on its corner as the point: steps = (edge, height) of the columns, ... then the edge of the point"""
        A = aim(d, twist); R = euler(A); *steps, tip = steps; H = sum(h for _, h in steps) + tip * 1.2; y = 0; first = steps[0][0]
        for k, (s, h) in enumerate(steps): off = .35 * (first - s); self.add(bone, (root[0] - s / 2 + off, root[1] + y, root[2] - s / 2 + off), (s, h, s), {"*": spike(1 - (y + h) / H, 1 - y / H, seed + k), "top": lambda i, j, w, h, k=k: ("d", 1 + (i == 0)) if k == 0 else ("o", 2 - (i > w / 2)), "bottom": lambda *_: ("d", 2)}, 0, R, root); y += h
        c = np.array(root) + A @ (off, y + tip * .34, off); f = lambda v: lambda i, j, w, h: ("o", min(4, v + (i == 0 or j == 0) - (i == w - 1 and j == h - 1)))
        self.add(bone, c - tip / 2, (tip,) * 3, dict(front=f(3), right=f(4), left=f(3), back=f(2), top=f(4), bottom=f(2)), 0, euler(A @ POINT), tuple(c))
    def chain(self, bone, top, n, out=(0, 0, 0), first=0, lean=0):
        """n links hanging from a point, every second one turned by a quarter; lean = degrees the limb stands out at rest, so that the chain still hangs straight down"""
        q = (euler(aim((math.sin(math.radians(lean)), math.cos(math.radians(lean)), 0), 0)), top) if lean else ()
        for k in range(n):
            y = top[1] - 5 - k * 3.4; o = (top[0] + out[0] * k, y, top[2] + out[2] * k)
            if (k + first) % 2 == 0: self.add(bone, (o[0] - 1.5, y, o[2] - .5), (3, 5, 1), {"front": LINK_A, "back": LINK_A, "left": LINK_B, "right": LINK_B, "top": rows(["GGG"]), "bottom": rows(["kkk"])}, -.1, *q)
            else: self.add(bone, (o[0] - .5, y, o[2] - 1.5), (1, 5, 3), {"left": LINK_A, "right": LINK_A, "front": LINK_B, "back": LINK_B, "top": rows(["G"] * 3), "bottom": rows(["k"] * 3)}, -.1, *q)
    def save(self, name):
        self.flush(); stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); self.glow.save(stem + "_glow.png"); lit, all_ = (sum(v > 25 for v in i.getchannel("A").tobytes()) for i in (self.glow, self.img)); print(name, self.n, "cubes, sheet rows used", self.used, "of 128"); return self.n, lit, all_

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(M); paint_head(s, "folgen", "#ff9328", "#ffc04a", "#0c080e", "#c23a10")
    s.img.paste((0, 0, 0, 0), (32, 0, 64, 16))
    def plate(part, seed, base, lava, over=False, keep=None):
        for k, f in enumerate(("right", "front", "left", "back", "top", "bottom")):
            w, h = s.rect(part, f, over)[2:]; q = facets(seed + k, w, h, base, lava if f not in ("top", "bottom") else 0)
            for j in range(h):
                for i in range(w):
                    if keep and not keep(f, i, j): continue
                    s.px(part, f, i, j, q[j][i], over)
    for n, p in enumerate(("head", "body", "arm_r", "arm_l", "leg_r", "leg_l")): plate(p, 100 + 10 * n, 1, .35 if p != "head" else .15)
    # the raised plates of the second layer: broken panes, never a closed box
    for n, (p, k) in enumerate((("body", lambda f, i, j: f in ("front", "back") and (i + 2 * j) % 11 < 4), ("arm_r", lambda f, i, j: 2 < j < 9 and (i + j) % 5 < 2), ("arm_l", lambda f, i, j: 2 < j < 9 and (i + j) % 5 < 2), ("leg_r", lambda f, i, j: j > 2 and (i + j) % 7 < 3), ("leg_l", lambda f, i, j: j > 2 and (i + j) % 7 < 3), ("head", lambda f, i, j: f in ("right", "left", "back", "top") and (i + 2 * j) % 9 < 4))): plate(p, 200 + 10 * n, 2, 0, True, k)
    face = ["11221122", "12333321", "11133111", "yw0110wy", "0cwbbwc0", "010yy010", "11011011", "01122110"]                             # the V of fire: the two eyes run together over the nose
    for y, r in enumerate(face):
        for x, q in enumerate(r): s.px("head", "front", x, y, KEY[q])
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ head and body: what they are made of
def parts():
    B = {"x_head": (None, (0, 24, 0)), "x_body": (None, (0, 24, 0)), "spine_right": ("x_body", (-5, 24, 5)), "spine_left": ("x_body", (5, 24, 5)), "spine_mid": ("x_body", (0, 27, 6)), "tail_shards": ("x_body", (0, 12, 4))}
    a = Pieces(B); H, T = "x_head", "x_body"
    # ---- skull: cap, a heavy brow in a V over the eyes, crest, temple shards, jaw
    a.add(H, (-4.5, 29.6, -4.0), (9, 3, 9), every(1, 2, .2), .1, (4, 0, 0))
    a.pair((H, H), (-4.9, 28.9, -6.2), (5, 3, 3), 5, 3, 0, 0, (8, 0, 20), (0, 28.6, -5))
    a.add(H, (-1.5, 31.4, -5.2), (3, 3, 9), every(9, 3), 0, (10, 0, 0))
    a.add(H, (-1.0, 33.0, -2.0), (2, 4, 2), spike(0, .55, 3), 0, (-24, 45, 0))
    # no horns (at most three of all followers wear them): broken glass that lies back from the temples, two on their right, one on the left
    a.spike(H, (-1.8, 29.6, -.6), (-.8, .62, .7), ((3, 7), 2), 40, 20); a.spike(H, (1.8, 29.6, -.6), (.8, .55, .8), ((3, 6), 2), 40, 25); a.add(H, (-6.0, 27.4, -1.4), (2, 2, 5), every(27, 3), 0, (24, 14, 0))
    a.add(H, (-4.0, 26.0, -4.75), (8, 3, 1), {"front": rows(["yw....wy", ".cwbbwc.", "...yy..."])}, 0)                                       # the V of fire once more, in front of the skin, so that it shines
    a.add(H, (-3.0, 23.2, -6.0), (6, 3, 3), every(30, 2, front=rows(["321123", "210112", "110011"])), 0, (-6, 0, 0))
    a.pair((H, H), (-5.0, 23.6, -5.0), (2, 4, 7), 33, 1, .3, .05, (0, 0, -6))
    # ---- the hunch: two great plates over the back, one over the nape, shoulders pulled up beside the head
    a.add(T, (-8.0, 19.0, 2.4), (16, 9, 7), every(40, 2, .1, back=crack(glass(43, 2), ["...3......2.....", "...33....33.....", "....43..33......", ".....4443.......", "......55........", "......543.......", ".....33.........", "....332.........", "...2...........2"])), 0, (-14, 0, 0))
    a.add(T, (-5.5, 26.2, 4.2), (11, 6, 6), every(46, 2, .12), 0, (-28, 0, 4))
    a.add(T, (-5.0, 12.4, 1.8), (10, 8, 4), every(52, 1, .1, back=crack(glass(55, 1), ["..3.......", "..43......", "...4......", "...443....", ".....33...", "......32..", ".......2..", ".........."])), 0, (8, 0, 0))
    a.pair((T, T), (-11.4, 24.2, -4.4), (6, 5, 10), 60, 2, .12, 0, (8, 0, -22), (-5.5, 24, 0))
    # ---- chest: two slabs like shields, between them the heart
    a.add(T, (-8.4, 16.4, -6.2), (7, 8, 4), every(81, 2, .15, front=crack(glass(81, 2), [".2.....", ".33....", "..4....", "..543..", ".33.443", "22....4", "......3", "......."])), 0, (-8, 16, 5), (-4.5, 20, -3))
    a.add(T, (1.4, 16.4, -6.2), (7, 8, 4), every(61, 2, .15, front=crack(glass(61, 2), ["....2..", "....33.", ".....3.", "...345.", "444..33", "4.....3", "......2", "......."])), 0, (-8, -16, -5), (4.5, 20, -3))
    a.add(T, (-2.0, 17.6, -5.6), (4, 4, 2), rows_all(["bccb", "cywc", "cwyc", "bccb"]), 0, (0, 0, 45))
    a.add(T, (-3.5, 22.0, -6.6), (7, 3, 4), every(80, 3), 0, (14, 0, 0))
    a.add(T, (-4.0, 11.2, -3.0), (8, 6, 6), every(86, 1, .25), .35)
    # ---- the crystals of the back: bigger on the side of the great fist
    R, L, C, S = "spine_right", "spine_left", "spine_mid", "tail_shards"
    a.spike(R, (-5.6, 26.0, 6.0), (-.42, 1, .4), ((5, 7), (4, 6), (2, 5), 1), 40, 1); a.spike(R, (-9.0, 22.0, 6.5), (-1, .6, .7), ((4, 6), (2, 6), 1), 30, 4)
    a.spike(C, (.4, 29.0, 7.4), (.12, 1, .62), ((5, 5), (4, 4), (2, 4), 1), 45, 10); a.spike(C, (-1.0, 23.0, 8.6), (-.15, .7, 1), ((4, 4), (2, 5), 1), 40, 13)
    a.spike(L, (5.6, 25.6, 6.2), (.62, 1, .45), ((4, 6), (2, 6), 1), 50, 16); a.spike(L, (8.0, 22.0, 6.2), (1, .5, .6), ((3, 5), 2), 35, 19)
    for k, (x, z, w, n, b) in enumerate(((-3.6, 15, 4, 8, 0), (3.8, 17, 4, 7, 0), (0.1, 10, 4, 10, 1.2))): a.add(S, (x - w / 2, 12.2 - n, 3.4 + b), (w, n, 2), {"*": pane(90 + k), "top": glass(95)}, 0, (z, 0, (x < -1) * -9 + (x > 1) * 9), (x, 12.2, 3.9))
    return a.save(ID + "_parts")
def rows_all(txt): f = rows(txt); return lambda i, j, w, h: f(i % len(txt[0]), j % len(txt), w, h)

# ------------------------------------------------------------------ gold bands, chains, limbs
def armour():
    B = {"armorBody": (None, (0, 24, 0)), "armorRightArm": (None, (-5, 22, 0)), "armorLeftArm": (None, (5, 22, 0)), "armorRightLeg": (None, (-1.9, 12, 0)), "armorLeftLeg": (None, (1.9, 12, 0)),
         "chain_body": ("armorBody", (2.4, 9.8, -5.4)), "chain_arm_l": ("armorLeftArm", (9.6, 12.0, 0))}
    a = Pieces(B); T, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; clasp = rows(["LGGk", "GkKg", "gkKk", "kggK"])
    a.add(T, (-5.5, 10.0, -4.5), (11, 3, 11), {"*": gold, "top": lambda i, j, w, h: ("g", 3) if min(i, j, w - 1 - i, h - 1 - j) < 1 else ("g", 1), "bottom": lambda i, j, w, h: ("g", 0)}, 0, (0, 0, 8))        # the broad band, a little askew
    a.add(T, (.6, 9.2, -5.8), (4, 4, 2), {"*": gold, "front": clasp}, .1, (0, 0, 8)); a.chain("chain_body", (2.4, 10.0, -5.4), 2)
    # ---- the great shoulder and the second band
    a.add(RA, (-13.4, 18.6, -4.6), (9, 7, 9), every(110, 2, .1, front=crack(glass(110, 2), [".........", "..2......", "..33.....", "...443...", "..3..543.", ".22....33", "........2"]), right=crack(glass(111, 2), [".........", "......2..", ".....33..", "..3445...", ".33..43..", "22....3..", "......2.."])), 0, (0, 5, 10), (-5, 22, 0)); a.add(RA, (-12.0, 24.0, -5.0), (8, 3, 8), every(117, 2, 0), 0, (6, -8, 20), (-6, 24, 0))
    a.spike(RA, (-10.0, 25.6, 1.0), (-.5, 1, .15), ((3, 6), 2), 40, 22); a.spike(RA, (-12.6, 22.4, -.5), (-1, .5, -.1), ((3, 5), 2), 45, 25)
    a.add(RA, (-10.5, 15.8, -4.5), (9, 3, 9), {"*": gold, "top": gold, "bottom": gold}, 0, (0, 0, 3));
    # ---- the left arm: strong, but of a size with the body
    a.add(LA, (4.0, 19.4, -3.2), (6, 5, 7), every(130, 2, .1, front=crack(glass(130, 2), ["......", "...2..", "..33..", ".344..", "33.43."]), left=crack(glass(132, 2), [".......", "..2....", "..33...", "..454..", ".3..33."])), 0, (0, -5, -10), (5, 22, 0)); a.spike(LA, (9.0, 23.4, .5), (.7, 1, .2), ((3, 5), 2), 45, 28)
    a.add(LA, (3.5, 13.0, -2.5), (5, 6, 5), every(137, 2, .25), .1); a.add(LA, (3.0, 11.2, -3.0), (6, 2, 6), {"*": gold, "bottom": gold}, .1)
    a.add(LA, (3.5, 7.2, -3.4), (5, 4, 6), every(144, 3, 0, front=rows(["43332", "32221", "11111", "21210"]), left=rows(["443322", "3a2b2a", "2b1a1b", "110110"]), right=rows(["233344", "a2b2a3", "b1a1b2", "011011"])), .1, (0, 0, 0)); a.add(LA, (2.4, 8.0, -3.8), (2, 3, 3), every(149, 3), 0, (0, 0, -12)); a.chain("chain_arm_l", (9.6, 12.0, 0), 2, first=1, lean=17)
    # ---- legs like pillars: thigh, a pointed pane over the knee, shin, foot
    a.pair((RL, LL), (-5.0, 5.8, -3.2), (5, 5, 6), 150, 2, .2, .2, (0, 0, 3)); a.pair((RL, LL), (-6.0, 4.0, -4.6), (4, 6, 2), 160, 2, .15, 0, (-6, 14, 8), front=pane(163, 0))
    a.pair((RL, LL), (-5.4, .6, -3.0), (6, 5, 6), 170, 2, .2, .1); a.pair((RL, LL), (-5.6, 0, -5.4), (6, 3, 4), 180, 2, 0, 0, (0, 6, 0))
    return a.save(ID + "_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", n, f" glow {g:.1%} of the texels"); assert n <= 75 and g < .05
