"""The Last Bulwark: skin 64x64 + body parts (hair, plume, torn cape, gate key) + armour (battlement helm, gate tower, plate). PREVIEW ONLY; writes ../model/. Needs pillow, numpy.
Script-made (npc_skin_guide/tools/skin_kit.py), NOT made in Blockbench or Blender. One texel = one model unit. No random noise: walls are drawn as courses of blocks, plates with a lit edge, dents by hand."""
import os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head
from PIL import Image

M = {"s": ramp("#7e8794", 1.0), "p": ramp("#99a0ab", 1.05), "k": ramp("#2f343c", 1.2), "g": ramp("#d9a93c", 1.1), "m": ramp("#5f7a45", 1.0), "r": ramp("#9c2032", 1.15), "h": ramp("#3d444f", 1.2),
     "w": ramp("#b79a7c", .9), "c": ["#1d6f8c", "#36a9c9", "#5fe4ff", "#a9f3ff", "#eafcff"]}

# ---- patterns: f(i, j, w, h) -> (material, level 0..4) or None
def h3(a, b, s): return (a * 73856093 ^ b * 19349663 ^ s * 83492791) % 997 / 997
lim = lambda v: max(0, min(4, v))
def wall(seed, bw=4, bh=3, m="p"):
    """courses of cut stone: a dark joint under and right of every block, its top edge lit"""
    def f(i, j, w, h):
        r = j // bh; x = i + (r % 2) * (bw // 2); b = x // bw; v = 2 + (h3(b, r, seed) > .6) - (h3(b, r, seed + 1) > .75)
        if j % bh == bh - 1 and j < h - 1 or x % bw == bw - 1 and 0 < i < w - 1: return m, 0
        return m, lim(v + (j % bh == 0))
    return f
def plate(seed=0, m="p"):
    """a beaten plate: light in the middle, dark ends, a few dents"""
    def f(i, j, w, h):
        e = min(i, w - 1 - i); v = 2 + (e >= w // 2 - 1) - (e == 0 and w > 2) + (j == 0) - (j == h - 1 and h > 1)
        if h3(i // 2, j // 2, seed) > .86: v -= 1
        return m, lim(v)
    return f
def trim(base, top=0, bottom=0, sides=0, m="g"):
    def f(i, j, w, h):
        if j < top or j >= h - bottom or i < sides or i >= w - sides: return m, lim(2 + (j == 0 or i == 0) - (j == h - 1 or i == w - 1) + ((i + j) % 5 == 0) - ((i * 3 + j) % 7 == 0))
        return base(i, j, w, h)
    return f
def over(base, spots): return lambda i, j, w, h: spots.get((i, j)) or base(i, j, w, h)
def art(rows, base, key): return lambda i, j, w, h: key[rows[j][i]] if rows[j][i] in key else None if rows[j][i] == "." else base(i, j, w, h)
def torn(seed, teeth=(0, 3, 1, 4, 2), hole=()):
    """war cloth: folds run down, a scorched pale hem, teeth of different length"""
    def f(i, j, w, h):
        cut = teeth[(i + seed) % len(teeth)]
        if j >= h - cut or (i, j) in hole: return None
        if j == h - cut - 1: return "w", 1 + (i + seed) % 2
        return "r", lim((2, 3, 2, 1)[(i + seed) % 4] - (j < 1) - (h3(i, j // 5, seed) > .8))
    return f
def lock(seed, tip=1, m="h"):
    def f(i, j, w, h):
        if j >= h - tip and (i + seed) % 2: return None
        return m, lim((3, 1, 2)[(i + seed) % 3] + (j < 1) - (j >= h - 1))
    return f
C = lambda *p, v=2: {q: ("c", v) for q in p}

class Pieces(Armour):
    """skin_kit's Armour with a pixel painter; every 'c' pixel (level 1+) also goes on the glow mask. both=True: the left side reuses the right side's pixels, mirrored."""
    def __init__(self): super().__init__(M, 128); self.glow = Image.new("RGBA", (128, 128)); self.n = 0
    def add(self, bone, o, size, paint, inf=0, rot=None, pivot=None, both=False):
        w, h, d = size; W, H = 2 * (w + d), h + d; x, y, r = self.row
        if x + W > 128: x, y, r = 0, y + r, 0
        assert y + H <= 128, "sheet full"; self.row = [x + W, y, max(r, H)]; paint = paint if isinstance(paint, dict) else {"*": paint}
        for f, (a, b, fw, fh) in face_rects(x, y, size).items():
            fn = paint.get(f, paint.get("*"))
            for j in range(fh):
                for i in range(fw):
                    q = fn(i, j, fw, fh) if fn else None
                    if q is None: continue
                    v = q[1] if q[0] == "c" else lim(q[1] + (f == "top") - (f == "bottom")); c = (*self.mats[q[0]][v], 255); self.img.putpixel((a + i, b + j), c)
                    if q[0] == "c" and v: self.glow.putpixel((a + i, b + j), c)
        c = {"origin": list(o), "size": list(size), "uv": [x, y], "inflate": inf}
        if rot: c["rotation"], c["pivot"] = list(rot), list(pivot or [o[k] + size[k] / 2 for k in range(3)])
        self.cubes[bone].append(c); self.n += 1
        if both:
            c = dict(c, origin=[-o[0] - w, o[1], o[2]], mirror=True)
            if rot: c["rotation"], c["pivot"] = [rot[0], -rot[1], -rot[2]], [-c["pivot"][0], *c["pivot"][1:]]
            self.cubes[bone.replace("Right", "Left")].append(c); self.n += 1
    def save(self, stem, kit=False): super().save(stem, kit); self.glow.save(stem + "_glow.png")

def skin():
    s = Skin(M); no = "....|........|....|........"
    paint_head(s, "folgen", "#1d6f8c", "#5fe4ff", "#1c2028", "#a9b4c4")
    for x, y in ((3, 0), (4, 1)): s.px("head", "front", x, y, ("c", 2), True)                                     # the shipped cyan fleck in his hair
    for x, y in ((6, 6), (5, 7), (6, 7)): s.px("head", "front", x, y, ("s", 0))                                   # a crack from the eye to the jaw: he is stone
    s.px("head", "front", 5, 6, ("s", 4)); s.px("head", "front", 1, 7, ("s", 1)); s.px("head", "front", 2, 7, ("s", 1))
    b = lambda f, k: "|".join(("kkkk", f, "kkkk", k)); s.strip("body", [b("kkssskkk", "kkkkkkkk")] + [b("ksssssskk"[:8], "kkkkkkkk")] * 2 + [b("kkkkkkkk", "kkkkkkkk")] * 6 + [b("rrrrrrrr", "rrrrrrrr").replace("kkkk", "rrrr")] * 2 + [b("kkkkkkkk", "kkkkkkkk")], seed=3)
    s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    for x, y in ((2, 2), (3, 3), (4, 3), (5, 4), (3, 6), (4, 7)): s.px("body", "back", x, y, ("c", 2))             # the shipped rune vein down his back (under the slab)
    s.strip("body", [no] * 3 + ["pppp|pppppppp|pppp|pppppppp", "....|p......p|....|p......p", no, "pppp|pppppppp|pppp|pppppppp", no, no, "....|.....rr.|....|........", no, no], over=True, seed=5)
    s.strip("arm_r", ["ssss|ssss|ssss|ssss"] * 4 + ["kkkk|kkkk|kkkk|kkkk"] * 5 + ["ssss|ssss|ssss|ssss"] * 3, seed=4); s.cap("arm_r", "top", ["ssss"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", ["....|....|....|...."] * 5 + ["pppp|pppp|pppp|pppp"] + ["....|....|....|...."] * 6, over=True, seed=6)
    s.strip("leg_r", ["kkkk|kkkk|kkkk|kkkk"] * 7 + ["pppp|pppp|pppp|pppp"] * 5, seed=6); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 3 + ["rrrr|....|....|rrrr"] + ["....|....|....|...."] * 8, over=True, seed=2)
    for x, y in ((1, 1), (2, 2), (1, 3)): s.px("arm_l", "front", x, y, ("c", 2))                                   # one rune vein, left arm only
    s.save(os.path.join(OUT, "last_bulwark.png"))

def parts():
    a = Pieces(); H, B = "armorHead", "armorBody"
    # slate hair under the helm: fringe, side locks, a rough tail at the neck
    a.add(H, (-2.4, 28.2, -5.1), (2, 2, 1), lock(0), 0, (-6, 0, 9)); a.add(H, (-4.6, 25.8, -5.0), (1, 5, 2), lock(1, 2), 0, (-4, 0, -5)); a.add(H, (3.8, 26.2, -5.0), (1, 4, 2), lock(2, 1), 0, (-4, 0, 5))
    a.add(H, (-5.0, 22.8, .2), (1, 7, 3), lock(3, 2), 0, (10, 0, -5)); a.add(H, (4.0, 22.2, .2), (1, 8, 3), lock(5, 2), 0, (14, 0, 6))
    a.add(H, (-4.4, 21.2, 3.3), (4, 9, 2), lock(6, 2), 0, (12, 0, -4), (-2, 30, 4)); a.add(H, (.4, 20.0, 3.5), (4, 10, 2), lock(8, 3), 0, (18, 0, 5), (2, 30, 4))
    # the crimson plume: root on the crest ridge, breaks over the back of the helm and streams away in tails
    a.add(H, (-1, 33.2, -1.2), (2, 4, 3), lock(1, 0, "r"), 0, (-14, 0, 0), (0, 33, 0)); a.add(H, (-1.5, 33.6, 1.4), (3, 3, 6), lock(2, 0, "r"), .05, (-8, 4, 0), (0, 35, 2))
    a.add(H, (-1.6, 26.6, 6.2), (3, 9, 2), lock(4, 3, "r"), 0, (32, 0, -5), (0, 35, 7)); a.add(H, (-.2, 28.4, 6.0), (2, 8, 1), lock(3, 2, "r"), 0, (48, 0, 12), (0, 35, 7)); a.add(H, (-2.6, 30.4, 3.2), (1, 5, 2), lock(7, 2, "r"), 0, (30, 0, -14), (-2, 35, 4))
    # the torn banner he wears as a cape: it leaves the rune slab on his back free
    a.add(B, (-8.6, 4, 3.2), (5, 18, 1), torn(1, hole=((1, 11), (2, 11), (2, 12), (3, 6))), 0, (9, 4, 5), (-5, 22, 3)); a.add(B, (3.6, 2, 3.2), (5, 20, 1), torn(3, hole=((3, 9), (2, 14), (3, 14), (3, 15))), 0, (9, -4, -5), (5, 22, 3))
    a.add(B, (-9.8, 8, 3.4), (4, 14, 1), torn(4), 0, (16, 10, 15), (-7, 22, 3)); a.add(B, (6.4, 10, 3.4), (3, 12, 1), torn(2), 0, (16, -10, -16), (7, 22, 3))
    # the key of the gate he could not save, on a short chain at his left hip
    a.add(B, (4.9, 9.6, -2.4), (1, 3, 1), lambda i, j, w, h: ("k", 3 - j % 2 * 2), 0, (0, 0, 6)); ring = art(["ggg", "g.g", "ggg"], None, {"g": ("g", 3)})
    a.add(B, (4.9, 6.8, -3.4), (1, 3, 3), {"right": ring, "left": ring, "*": plate(1, "g")}, 0, (0, 0, 6)); a.add(B, (5.2, 2.0, -2.4), (1, 5, 1), plate(2, "g"), 0, (0, 0, 6)); a.add(B, (5.3, 2.4, -4.0), (1, 2, 2), art(["gg", "g."], None, {"g": ("g", 2)}), 0, (0, 0, 6))
    a.save(os.path.join(OUT, "last_bulwark_parts"), kit=True); return a.n

FLEUR = ["rrrrrr", "rrggrr", "grggrg", "gggggg", "rrggrr", "rggggr", "rrrrrr", "rrrrrr"]
def armour():
    a = Pieces(); H, B, R, L, G, T = "armorHead", "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorRightBoot"
    # helm = the top of a wall: one course of stone round the head, gold sill, merlons, the shipped crest ridge with its cyan back
    a.add(H, (-4.5, 29.4, -4.5), (9, 3, 9), {"*": trim(wall(3), bottom=1), "front": over(trim(wall(3), bottom=1), {(4, 0): ("c", 3), (4, 1): ("c", 2), (3, 1): ("c", 1), (5, 1): ("c", 1)}), "top": plate(4, "k"), "bottom": None}, .25)
    for k, (x, z) in enumerate(((-4.9, -4.9), (2.9, -4.9), (-5, -1), (3, -1), (-4.9, 2.9), (2.9, 2.9))): a.add(H, (x, 32.2, z), (2, 2, 2), wall(5 + k, 3, 3))
    a.add(H, (-1, 32.4, -5.4), (2, 2, 8), {"*": trim(plate(16), top=1), "back": lambda i, j, w, h: ("c", 2), "front": over(plate(1, "g"), C((0, 1), (1, 1)))}, .1)
    a.add(H, (-5.1, 24.6, -4.7), (1, 5, 4), {"*": trim(plate(8), bottom=1)}, .05, (0, 0, -3)); a.add(H, (4.1, 24.6, -4.7), (1, 5, 4), {"*": trim(plate(9), bottom=1)}, .05, (0, 0, 3))
    # right shoulder: the gate tower. A real one: battered base, a lit arrow slit, a gold string course, four merlons, moss
    slit = {(3, 1): ("k", 0), (3, 2): ("c", 3), (3, 3): ("c", 2), (3, 4): ("k", 0)}; t = wall(21); piv = (-6, 22, 0); q = (0, 0, 5)
    a.add(R, (-11.4, 19.4, -3.5), (7, 5, 7), {"*": t, "front": over(t, slit), "right": over(t, slit), "back": over(t, slit)}, .1, q, piv); a.add(R, (-11.9, 24.5, -4), (8, 1, 8), {"*": plate(3, "g"), "top": wall(22)}, .1, q, piv)
    for x, z in ((-11.9, -4), (-5.9, -4), (-11.9, 2), (-5.9, 2)): a.add(R, (x, 25.6, z), (2, 2, 2), wall(24 + int(z), 3, 3), 0, q, piv)
    a.add(R, (-9.4, 25.6, -1.6), (3, 1, 3), plate(9, "m"), 0, q, piv)
    # left shoulder: what is left of the other tower, two shipped slabs, moss, no crown
    a.add(L, (4, 20.2, -4), (7, 2, 8), {"*": trim(wall(31, 4, 2), bottom=1), "front": over(trim(wall(31, 4, 2), bottom=1), C((3, 0)))}, .2, (0, 0, -7), (6, 22, 0)); a.add(L, (4, 22.4, -3.5), (6, 2, 7), {"*": trim(wall(32, 4, 2), bottom=1), "front": over(trim(wall(32, 4, 2), bottom=1), C((3, 0)))}, .2, (0, 0, -7), (6, 22, 0))
    a.add(L, (5.6, 24.5, -1.4), (3, 1, 3), plate(9, "m"), 0, (0, 0, -7), (6, 22, 0))
    # gauntlets
    a.add(R, (-8.5, 13, -2.5), (5, 5, 5), {"*": trim(plate(10), top=1), "front": over(trim(plate(10), top=1), C((2, 2), (2, 3)))}, .25, both=True); a.add(R, (-8.5, 11.2, -2.5), (5, 2, 5), trim(plate(12, "k"), top=0), .1, both=True)
    # chest: the wall slab, the core in its gold frame, now a real stone that stands out
    a.add(B, (-4, 16, -2), (8, 8, 4), {"*": trim(wall(41), top=1), "bottom": plate(1, "k")}, .8); frame = art(["..gg..", ".gkkg.", "gkcckg", "gkcckg", ".gkkg.", "..gg.."], None, {"g": ("g", 3), "k": ("k", 0), "c": ("c", 1)})
    a.add(B, (-3, 16.8, -4), (6, 6, 1), {"front": frame, "back": frame}, 0); a.add(B, (-1, 18.8, -4.6), (2, 2, 2), lambda i, j, w, h: ("c", 3 if (i + j) % 2 else 2), .2, (0, 0, 45)); a.add(B, (-3.5, 23.2, -3), (7, 1, 6), trim(plate(5), bottom=0), .15)
    a.add(B, (-4, 12.2, -2), (8, 4, 4), {"*": trim(plate(6, "k"), bottom=1), "front": over(trim(plate(6, "k"), bottom=1), {(3, 1): ("g", 3), (4, 1): ("g", 4), (3, 2): ("g", 2), (4, 2): ("g", 3)})}, .6)
    a.add(B, (-4, 8, 2.8), (8, 14, 2), {"*": trim(wall(51), top=1, bottom=1), "back": over(trim(wall(51), top=1, bottom=1, sides=1), C(*[(x, y) for x in (3, 4) for y in (2, 3, 4, 8, 9)]))})
    # tabard: the crimson war cloth of the card, and over its top the shipped rune slab
    teeth = (0, 2, 1, 1, 2, 0)                                                                                     # hung on the legs in two halves, so a step never cuts through it
    def flag(x0): return lambda i, j, w, h: ("g", 4 - (i + x0 in (2, 5)) - (j > 6)) if 3 <= j < 11 and FLEUR[j - 3][i + x0] == "g" else torn(2, teeth)(i + x0, j, w, h)
    for g, x, k in ((G, -3, 0), ("armorLeftLeg", 0, 3)):
        a.add(g, (x, 1.2, -3.2), (3, 11, 1), {"front": flag(k), "*": torn(2, teeth)}, .02, (-3, 0, 0), (0, 12, -3))
        a.add(g, (-4 if k == 0 else 0, -.2, 3.2), (4, 10, 1), torn(k, hole=((2, 5),)), .02, (8, 0, 0), (0, 9.8, 3.4))
    a.add(B, (-2, 9.2, -4.1), (4, 3, 1), {"*": trim(plate(7), bottom=1), "front": over(trim(plate(7), bottom=1), C((1, 0), (2, 1)))}, .1, (-3, 0, 0), (0, 12, -3))
    # three tasset slabs a side, knee block, greave
    for k, y in enumerate((10, 7, 4)): a.add(G, (-6.4 - .1 * k, y, -2.6), (2, 3, 5), {"*": trim(plate(11 + k), bottom=1)}, .1, (0, 0, -(8 + 3 * k)), (-4.2, 13, 0), both=True)
    a.add(G, (-4.4, 4.4, -2.5), (5, 3, 5), {"*": trim(plate(14), top=1), "front": over(trim(plate(14), top=1), {(2, 1): ("g", 4), (1, 1): ("g", 2), (3, 1): ("g", 2), (2, 2): ("g", 2)})}, .25, both=True)
    a.add(T, (-4.2, 0, -2.2), (4, 4, 4), {"*": trim(plate(15), bottom=1)}, .45, both=True); a.add(T, (-4.3, 0, -4), (4, 2, 2), trim(plate(17), bottom=1), .2, both=True)
    a.save(os.path.join(OUT, "last_bulwark_armour")); return a.n

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); print("cubes:", p, "+", q, "=", p + q); assert p + q <= 80, "over the SUR limit"
    solid = lit = 0
    for n in ("parts", "armour"):
        c = lambda f: sum(v > 25 for v in Image.open(os.path.join(OUT, f)).getchannel("A").tobytes()); solid += c(f"last_bulwark_{n}.png"); lit += c(f"last_bulwark_{n}_glow.png")
    print(f"glow: {lit} of {solid} texels = {lit / solid:.1%}"); assert lit / solid < .05
