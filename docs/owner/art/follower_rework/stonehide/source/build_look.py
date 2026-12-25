"""Stonehide Brute: skin 64x64 + body parts (hair, floating stones) + armour (rock arms, vest, kilt). PREVIEW ONLY; writes ../model/. Needs pillow, numpy.
Script-made (npc_skin_guide/tools/skin_kit.py), NOT made in Blockbench or Blender. One texel = one model unit. No random noise: rock is drawn as cells with a lit top-left edge and a dark seam."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head
from PIL import Image

M = {"s": ["#7d4b38", "#a5684a", "#c78a63", "#dfa97d", "#f3cba0"], "r": ["#4a3d39", "#6f6057", "#94836f", "#b5a287", "#d6c5a4"], "l": ramp("#74452a", 1.15), "f": ramp("#d2b588", 1.0),
     "c": ramp("#a8653c", 1.0), "p": ramp("#4d4540", 1.1), "h": ramp("#553626", 1.15), "g": ["#6b4218", "#c4923c", "#f0cc74"] * 1 + ["#f0cc74"] * 2, "e": ["#b04a18", "#e8742a", "#ff9c40", "#ffc470", "#fff0c8"]}

# ---- patterns: f(i, j, w, h) -> (material, level 0..4) or None
def h3(a, b, s): return (a * 73856093 ^ b * 19349663 ^ s * 83492791) % 997 / 997
def rock(seed, size=3.6, lift=0):
    """flat cells; the pixel under a joint is lit, the pixel above one is the dark joint"""
    def cell(i, j):
        gi, gj = math.floor(i / size), math.floor(j / size)
        return min(((gi + a + .15 + .7 * h3(gi + a, gj + b, seed) - i / size) ** 2 + (gj + b + .15 + .7 * h3(gj + b, gi + a, seed + 5) - j / size) ** 2, gi + a, gj + b) for a in (-1, 0, 1) for b in (-1, 0, 1))[1:]
    def f(i, j, w, h):
        c = cell(i, j); v = 2 + (h3(*c, seed + 1) > .62) - (h3(*c, seed + 2) > .72)
        if cell(i, j + 1) != c and j < h - 1: v = 0
        elif cell(i + 1, j) != c and i < w - 1: v = 1
        elif cell(i, j - 1) != c or j == 0: v += 1
        return "r", max(0, min(4, v + lift - (j == h - 1)))
    return f
def fur(seed):
    def f(i, j, w, h):
        if j == h - 1 and (i + seed) % 3 == 1: return None                    # ragged lower edge
        return "f", max(0, min(4, (3, 4, 2)[(i + seed) % 3] - (j > h // 2) - (j == h - 1)))
    return f
def flat(m, seed=0, stitch=False):
    def f(i, j, w, h):
        v = 2 + (i in (w // 2, w // 2 - 1)) * (w > 2) - (i in (0, w - 1)) * (w > 3) + (j == 0) - (j == h - 1) - (h3(i, j // 4, seed) > .8)
        if stitch and j == h - 2 and i % 2: return "f", 1
        return m, max(0, min(4, v))
    return f
def torn(m, seed, stripe=True):
    """a cloth strip: folds run down, a pale stained hem, teeth of different length"""
    def f(i, j, w, h):
        if j >= h - (0, 2, 1, 3)[(i // 1 + seed) % 4]: return None
        v = (2, 3, 2, 1)[(i + seed) % 4] - (j < 1)
        return ("f", max(0, v - 1)) if stripe and (j >= h - 4 and h3(i, j // 2, seed) > .35) else (m, v)
    return f
def lock(seed, tip=1):
    def f(i, j, w, h):
        if j >= h - tip and (i + seed) % 2: return None
        return "h", max(0, min(4, (3, 1, 2)[(i + seed) % 3] + (j < 1) - (j >= h - 1)))
    return f
def over(base, spots):
    """base pattern with hand-placed pixels {(i, j): (material, level)}"""
    return lambda i, j, w, h: spots.get((i, j)) or base(i, j, w, h)
def grid(rows, base, key):
    return lambda i, j, w, h: key[rows[j][i]] if rows[j][i] in key else (None if rows[j][i] == "." else base(i, j, w, h))

class Pieces(Armour):
    """skin_kit's Armour with a pixel painter; every 'e' pixel (level 1+) also goes on the glow mask"""
    def __init__(self): super().__init__(M, 128); self.glow = Image.new("RGBA", (128, 128)); self.n = 0
    def add(self, bone, o, size, art, inf=0, rot=None, pivot=None):
        w, h, d = size; W, H = 2 * (w + d), h + d; x, y, r = self.row
        if x + W > 128: x, y, r = 0, y + r, 0
        assert y + H <= 128, "sheet full"; self.row = [x + W, y, max(r, H)]; art = art if isinstance(art, dict) else {"*": art}
        for f, (a, b, fw, fh) in face_rects(x, y, size).items():
            fn = art.get(f, art.get("*"))
            for j in range(fh):
                for i in range(fw):
                    q = fn(i, j, fw, fh) if fn else None
                    if q is None: continue
                    v = min(4, q[1] + (f == "top")) if q[0] != "e" else q[1]; v = max(0, v - (f == "bottom")) if q[0] != "e" else v; c = (*self.mats[q[0]][v], 255); self.img.putpixel((a + i, b + j), c)
                    if q[0] == "e": self.glow.putpixel((a + i, b + j), c)
        c = {"origin": list(o), "size": list(size), "uv": [x, y], "inflate": inf}
        if rot: c["rotation"], c["pivot"] = list(rot), list(pivot or [o[k] + size[k] / 2 for k in range(3)])
        self.cubes[bone].append(c); self.n += 1
    def save(self, stem, kit=False): super().save(stem, kit); self.glow.save(stem + "_glow.png")

def skin():
    s = Skin(M); body = lambda f, b, side: "|".join((side * 4, f, side * 4, b)); no = "....|........|....|........"
    paint_head(s, "folgen", "#8a4412", "#f2a43a", "#2c1a14", "#c9b7a4")
    for f in ("right", "left"):                                                                    # shaved short: skin and an ear below the crop, nothing on the hat layer there
        for y in range(4, 8):
            for x in range(8):
                k = x if f == "right" else 7 - x; s.px("head", f, x, y, None, True); s.px("head", f, x, y, ("h", 1) if k < (4, 3, 2, 0)[y - 4] else ("s", 0 if (k, y) in ((4, 5), (4, 4)) else 1 if y == 7 or k == 5 else 2))
    for x in range(8):
        for y in range(4, 8): s.px("head", "back", x, y, None, True); s.px("head", "back", x, y, ("h", 1 + (x % 3 == 1)) if y < 6 and not (y == 5 and x in (0, 7)) else ("s", 1))
        for y in range(2, 8): s.px("head", "front", x, y, None, True)
        s.px("head", "front", x, 2, ("s", 2 if 0 < x < 7 else 1))
    for x in (0, 3, 4, 7): s.px("head", "front", x, 3, ("s", 1))                                   # heavy brow
    for x in range(1, 7): s.px("head", "front", x, 7, ("s", 1 if x in (1, 3, 4, 6) else 2))        # stubble
    for x, y in ((5, 2), (6, 6), (6, 7)): s.px("head", "front", x, y, "#f0b5a0")                   # the scar over his left eye
    for f, q in (("front", ((0, 5, 3), (0, 6, 1), (0, 7, 2), (1, 7, 0))), ("right", ((7, 5, 2), (6, 5, 3), (7, 6, 3), (6, 6, 1), (5, 6, 3), (7, 7, 1), (6, 7, 2), (5, 7, 1), (4, 7, 2)))):
        for x, y, v in q: s.px("head", f, x, y, ("r", v))                                          # the hide climbs up his right jaw
    s.strip("body", [body("llssssll", "llllllll", "l")] * 2 + [body("lllsslll", "llllllll", "l")] * 3 + [body("llllllll", "llllllll", "l")] * 3 + [body("pppppppp", "pppppppp", "p")] * 4, seed=3)
    s.cap("body", "top", ["llllllll"] * 4); s.cap("body", "bottom", ["pppppppp"] * 4)
    s.strip("body", [no, "....|...ff...|....|........", no, "....|..f..f..|....|........", "....|...ff...|....|........", no, "....|cc......|....|......cc", "cccc|cccc....|....|....cccc", "....|...ccccc|cccc|ccccc...", no, no, no], over=True, seed=5)   # chest lacing, sash tied to one side
    for p, sd in (("arm_r", 3), ("arm_l", 11)):                                                    # both arms are the hide itself
        for k, f in enumerate(("right", "front", "left", "back", "top", "bottom")):
            w, h = s.rect(p, f)[2:]
            for j in range(h):
                for i in range(w): s.px(p, f, i, j, rock(sd + k)(i, j, w, h))
        for i, j in ((1, 5), (2, 6), (1, 7)): s.px(p, "front", i, j, ("e", 1))
    s.strip("leg_r", ["pppp|pppp|pppp|pppp"] * 6 + ["llll|llll|llll|llll"] * 5 + ["rrrr|rrrr|rrrr|rrrr"], seed=6); s.cap("leg_r", "top", ["pppp"] * 4); s.cap("leg_r", "bottom", ["rrrr"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 2 + ["llll|llll|llll|llll"] + ["....|....|....|...."] * 9, over=True, seed=2)
    s.save(os.path.join(OUT, "stonehide.png"))

def parts():
    a = Pieces(); H = "armorHead"
    # cropped hair: a low ragged crest that leans back and to his left, every tuft at its own angle
    for o, z, r in (((-4.3, 30.4, -5.0), (3, 3, 4), (-24, 8, 14)), ((-1.5, 30.9, -5.2), (3, 3, 4), (-30, 0, 2)), ((1.4, 30.4, -5.0), (3, 3, 4), (-22, -10, -14)), ((-4.4, 30.8, -1.2), (4, 2, 4), (-20, 10, 12)), ((.2, 30.9, -1.4), (4, 2, 4), (-24, -8, -10)), ((-2.6, 31.2, -1.6), (5, 2, 3), (-34, 4, 3)), ((-4.2, 29.6, 2.0), (4, 3, 3), (-52, 12, 8)), ((.2, 29.7, 2.0), (4, 3, 3), (-48, -14, -10))): a.add(H, o, z, lock(z[0] + int(o[0] * 5)), 0, r)
    a.add(H, (-4.9, 27.6, -2.2), (1, 3, 3), lock(2), .02, (0, 0, 4)); a.add(H, (3.9, 27.6, -2.2), (1, 3, 3), lock(4), .02, (0, 0, -4))          # sideburns
    # three stones that never touch the ground: they circle him (Pebble Plating); x_body, so the game needs a turning group for them
    for k, (o, z, r) in enumerate((((-13.5, 26, 3), (3, 3, 3), (24, 30, 15)), ((10.5, 28.5, 2), (2, 2, 2), (40, 12, 30)), ((9.5, 8, 6), (3, 2, 3), (15, 50, 20)))): a.add("armorBody", o, z, rock(60 + k, 2.6), 0, r)
    a.save(os.path.join(OUT, "stonehide_parts"), kit=True); return a.n

def armour():
    a = Pieces(); R, L, B = "armorRightArm", "armorLeftArm", "armorBody"; E, HOT = ("e", 2), ("e", 3)
    rune = {(3, 1): E, (2, 2): E, (4, 2): E, (1, 3): E, (3, 3): HOT, (5, 3): E, (2, 4): E, (4, 4): E, (3, 5): E}                        # the shield's rune again, small, on the big shoulder
    a.add(R, (-10.4, 18.4, -3.7), (7, 7, 7), {"*": rock(21, 4.4), "right": over(rock(22, 4.4), rune), "front": over(rock(23, 4.4), {(1, 3): E, (2, 4): E, (2, 5): ("e", 1)})}, 0, (0, 0, 7), (-6, 22, 0))
    a.add(R, (-9.9, 23.0, -2.9), (5, 3, 5), rock(24, 3.8, 1), 0, (6, 20, 14)); a.add(R, (-11.4, 17.0, -1.4), (4, 4, 4), rock(25, 3.4), 0, (14, 22, -10))
    a.add(L, (3.4, 19.4, -3.4), (6, 6, 7), rock(31, 4.2), 0, (0, 0, -9), (6, 22, 0)); a.add(L, (5.2, 23.0, -2.6), (4, 3, 4), rock(32, 3.4, 1), 0, (-8, 20, -14))
    buckle = {(2, 1): ("g", 2), (2, 2): ("g", 1), (1, 1): ("g", 1), (3, 1): ("g", 1)}
    for b, x, sd in ((R, -8.5, 41), (L, 3.5, 45)):
        a.add(b, (x, 15.4, -2.5), (5, 3, 5), {"*": flat("l", sd, True), "right" if b == R else "left": over(flat("l", sd, True), buckle), "top": flat("f", 1)}, .12)
        a.add(b, (x, 11.2, -2.5), (5, 4, 5), {"*": rock(sd, 2.6), "front": over(rock(sd, 2.6), {(1, 1): E, (2, 2): ("e", 1)})}, .06)   # stone fists
    vest = ["LL.....LL", "LL.....LL", "LLL...LLL", "LLL...LLL", "LLLL.LLLL", "LLLLLLLLL", "gLLLgLLLg"]; key = {"g": ("g", 1)}
    a.add(B, (-4.5, 17, -2.5), (9, 7, 5), {"*": flat("l", 7), "front": grid(vest, flat("l", 7), key), "top": None, "bottom": None}, .3)
    a.add(B, (-5.5, 21.6, 1.7), (11, 4, 3), fur(0), 0, (-10, 0, 0))                                                                   # the fur collar: a thick roll behind, two lapels in front
    a.add(B, (-5.2, 18.6, -3.8), (3, 6, 1), fur(1), .05, (0, 0, 14)); a.add(B, (2.2, 18.6, -3.8), (3, 6, 1), fur(2), .05, (0, 0, -14))
    a.add(B, (-4.5, 11.4, -2.5), (9, 3, 5), {"*": flat("l", 9, True), "top": None}, .3)
    a.add(B, (-5.2, 11.0, -4.4), (4, 3, 2), rock(51, 2.6, 1), 0, (0, 0, 8)); a.add(B, (1.6, 11.2, -4.4), (4, 4, 2), rock(52, 2.8, 1), 0, (0, 0, -10))
    a.add(B, (-1.5, 11.3, -4.2), (3, 3, 1), grid(["ggg", "gEg", "ggg"], flat("g"), {"g": ("g", 2), "E": ("e", 4)}), .1)
    a.add(B, (-3.6, 15.0, 2.3), (6, 6, 2), rock(53, 3.6), 0, (0, 0, 12))                                                              # one plate of the hide on his back
    a.add(B, (4.6, .8, -.6), (1, 12, 4), torn("c", 2), 0, (0, 0, 13), (4.6, 12.5, 1))                                                # the long torn end of the sash, his left side only
    for side, x, n in (("Right", -4.2, 7), ("Left", .2, 9)):
        G, T = f"armor{side}Leg", f"armor{side}Boot"
        a.add(G, (x, 12.2 - n, -3.5), (4, n, 1), torn("c", n), .05, (-5, 0, 0), (x + 2, 12, -3)); a.add(G, (x, 11.6 - n, 2.4), (4, n, 1), torn("c", n + 1), .05, (5, 0, 0), (x + 2, 12, 3))
        a.add(T, (x - .3, 4.8, -2.5), (5, 2, 5), fur(3), .15); a.add(T, (x + .2, 0, -2), (4, 5, 4), {"*": over(flat("l", 12), {(k, 2): ("l", 0) for k in range(4)} | {(1, 2): ("g", 2)}), "bottom": rock(3)}, .4)
        a.add(T, (x - .3 + (side == "Left") * .1, 0, -3.7), (5, 2, 2), rock(71 + n, 2.6), 0)                                           # stone toe caps
    a.save(os.path.join(OUT, "stonehide_armour")); return a.n

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); print("cubes:", p, "+", q, "=", p + q); assert p + q <= 45, "over the SR limit"
    solid = lit = 0
    for n in ("parts", "armour"):
        solid += sum(v > 25 for v in Image.open(os.path.join(OUT, f"stonehide_{n}.png")).getchannel("A").tobytes()); lit += sum(v > 25 for v in Image.open(os.path.join(OUT, f"stonehide_{n}_glow.png")).getchannel("A").tobytes())
    print(f"glow: {lit} of {solid} texels = {lit / solid:.1%}"); assert lit / solid < .05
