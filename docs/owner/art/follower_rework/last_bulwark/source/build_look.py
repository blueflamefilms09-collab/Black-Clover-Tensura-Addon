"""The Last Bulwark: skin 64x64 + body parts (hair, crest, upper cape) + armour (battlement helm, gate tower, plate, lower cape, gate key). PREVIEW ONLY; writes ../model/. Needs pillow, numpy.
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
def cloth(seed=0, hem=0, off=0):
    """war cloth, every cube of it solid: broad folds, a scorched pale hem. off = where this cube sits in a wider cloth, so the folds run on over the joint"""
    def f(i, j, w, h):
        if j >= h - hem: return "w", 1 + (i + off) % 2
        return "r", lim((3, 3, 2, 1, 1, 2)[(i + off + seed) % 6] - (h3(i + off, j // 4, seed) > .85))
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

RUNE = lambda x, y, *rest: {(x, y): ("c", 2), **{q: ("c", 0) for q in rest}}                       # one bright pixel, the strokes two steps darker: only the chest core is fully lit
def parts():
    a = Pieces(); H, B = "armorHead", "armorBody"
    # slate hair. Front: five strands that start under the gold sill, root behind the rim, eyes free
    for x, w, h, r, k in ((-4.05, 1, 4, 3, 3), (-2.9, 2, 1, 0, 0), (-1.0, 1, 3, -9, 1), (.5, 2, 1, -5, 2), (3.0, 1, 3, -4, 5)): a.add(H, (x, 29.2 - h, -4.72), (w, h, 1), lock(k, 0), 0, (0, 0, r), (x + w / 2, 29.2, -4.2))
    a.add(H, (-5.0, 24.6, .2), (1, 5, 3), lock(3, 0), 0, (8, 0, -3), (-4.5, 29.6, 1.7)); a.add(H, (4.0, 24.6, .2), (1, 5, 3), lock(5, 0), 0, (12, 0, 4), (4.5, 29.4, 1.7))
    a.add(H, (-3.7, 24.3, 3.3), (4, 6, 2), lock(6, 0), 0, (10, 0, -3), (-2, 30, 4)); a.add(H, (-.4, 24.3, 3.3), (4, 6, 2), lock(8, 0), 0, (13, 0, 4), (2, 30, 4))
    # the crimson crest: one thick brush on the whole ridge, then it falls in three overlapping, tapering steps
    a.add(H, (-1.5, 34.2, -4.9), (3, 3, 8), cloth(1), 0, (-4, 0, 0), (0, 34, 0)); a.add(H, (-1.5, 31.4, 1.6), (3, 5, 4), cloth(2), .04, (16, 0, 0), (0, 36, 3))
    a.add(H, (-1.5, 27.6, 4.4), (3, 6, 2), cloth(3), -.12, (17, 0, 0), (0, 33, 5)); a.add(H, (-1, 23.4, 5.4), (2, 6, 1), cloth(4, 1), 0, (15, 0, 0), (0, 29, 6))
    # the banner he wears as a cape, upper half: a gold bar with two bosses across the shoulders, a swag under each boss, then the cloth is gathered at the edge of the rune slab, where no arm can reach
    a.add(B, (-4, 22, 3.4), (8, 1, 2), plate(3, "g"), .1)
    for s in (0, 1):
        x = lambda v, w: v if s else -v - w
        a.add(B, (x(2.0, 2), 22, 3.7), (2, 2, 2), over(plate(4, "g"), {(0, 0): ("g", 4)}), .15); a.add(B, (x(2.2, 3), 20.8, 5.0), (3, 2, 1), cloth(1 + s), 0)
        a.add(B, (x(2.95, 1), 10.6, 4.0), (1, 11, 3), over(cloth(3 * s), {(i, j): ("g", 3 - i % 2) for i in range(3) for j in (9, 10)}), 0, (5, -s * 28 + 14, 0), (x(2.95, 1) + s, 22, 4))
    a.save(os.path.join(OUT, "last_bulwark_parts"), kit=True); return a.n

FLEUR = [".......", "...g...", ".g.g.g.", ".g.g.g.", ".bbbbb.", "...g...", "..g.g..", "......."]                 # three petals, a band, a split foot, crimson all round
def armour():
    a = Pieces(); H, B, R, L, G, T, G2 = "armorHead", "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorRightBoot", "armorLeftLeg"
    # helm = the top of a wall: one course of stone round the head, gold sill, merlons, the shipped crest ridge with its cyan back
    a.add(H, (-4.5, 29.4, -4.5), (9, 3, 9), {"*": trim(wall(3), bottom=1), "front": over(trim(wall(3), bottom=1), RUNE(4, 0, (4, 1), (3, 1), (5, 1))), "top": plate(4, "k"), "bottom": None}, .25)
    for k, (x, z) in enumerate(((-4.9, -4.9), (2.9, -4.9), (-5, -1), (3, -1), (-4.9, 2.9), (2.9, 2.9))): a.add(H, (x, 32.2, z), (2, 2, 2), wall(5 + k, 3, 3))
    a.add(H, (-1, 32.4, -5.4), (2, 2, 8), {"*": trim(plate(16), top=1), "back": lambda i, j, w, h: ("c", j), "front": over(plate(1, "g"), {(0, 1): ("c", 1), (1, 1): ("c", 0)})}, .1)
    for x, r, k in ((-5.1, -3, 8), (4.1, 3, 9)): a.add(H, (x, 25.9, -4.7), (1, 4, 4), {"*": trim(plate(k), bottom=1)}, .05, (0, 0, r))
    # right shoulder: the gate tower, 6 wide, clear of the head at every turn. Flared foot, gold corners, a recessed arrow slit, a gold string course, four free merlons, moss
    slit = lambda x: {(x, 1): ("k", 0), (x, 2): ("c", 1), (x, 3): ("c", 0), (x, 4): ("k", 0)}; t = trim(wall(21, 3), sides=1); piv = (-6, 22, 0); q = (0, 0, -3)
    a.add(R, (-12.3, 17.9, -3.5), (6, 5, 7), {"*": t, "front": over(t, slit(2)), "right": over(t, {**slit(3), (3, 2): ("c", 2)}), "back": over(t, slit(3))}, .1, q, piv); a.add(R, (-12.3, 22.9, -3.5), (6, 1, 7), {"*": plate(3, "g"), "top": wall(22, 3, 7)}, .4, q, piv)
    for k, (x, z) in enumerate(((-12.8, -4), (-8.4, -4), (-12.8, 2), (-8.4, 2))): a.add(R, (x, 24.2, z), (2, 2, 2), wall(24 + k, 3, 3), 0, q, piv)
    a.add(R, (-10.3, 24.2, -1.6), (3, 1, 3), plate(9, "m"), 0, q, piv); a.add(R, (-6.7, 20, -2.5), (3, 3, 5), trim(plate(13), top=1), .1)
    # left shoulder: what is left of the other tower, two shipped slabs, moss, no crown
    for x, y, w, d, k in ((4.3, 19.6, 7, 8, 31), (4.6, 21.8, 6, 7, 32)):
        b = trim(wall(k, 4, 2), bottom=1); a.add(L, (x, y, -d / 2), (w, 2, d), {"*": b, "front": over(b, {(3, 0): ("c", 1), (2, 0): ("c", 0)}), "top": wall(k + 2, 4, 4)}, .2, (0, 0, -7), (6, 22, 0))
    a.add(L, (6.4, 23.9, -1.4), (3, 1, 3), plate(9, "m"), 0, (0, 0, -7), (6, 22, 0))
    # gauntlets: the thick gold frame of today on all sides
    f = trim(plate(10), 1, 1, 1); a.add(R, (-8.9, 12.6, -2.5), (5, 6, 5), {"*": f, "front": over(f, RUNE(2, 2, (2, 3), (1, 3)))}, .25, both=True); a.add(R, (-8.7, 10.9, -2.5), (5, 2, 5), plate(12, "k"), .1, both=True)
    # chest: the wall slab in its gold frame, the core in its own, a real stone that stands out
    a.add(B, (-4, 16, -2), (8, 8, 4), {"*": trim(wall(41), 1, 1, 1), "bottom": plate(1, "k")}, .8); frame = art(["..gg..", ".gkkg.", "gkcckg", "gkcckg", ".gkkg.", "..gg.."], None, {"g": ("g", 3), "k": ("k", 0), "c": ("c", 1)})
    a.add(B, (-3, 16.8, -4), (6, 6, 1), {"front": frame, "back": frame}, 0); a.add(B, (-1, 18.8, -4.6), (2, 2, 2), lambda i, j, w, h: ("c", 4 if (i + j) % 2 else 3), .2, (0, 0, 45)); a.add(B, (-3.5, 23.2, -3), (7, 1, 6), trim(plate(5), top=1), .15)
    a.add(B, (-4, 12.2, -2), (8, 4, 4), {"*": trim(plate(6, "k"), bottom=1), "front": over(trim(plate(6, "k"), bottom=1), {(3, 1): ("g", 3), (4, 1): ("g", 4), (3, 2): ("g", 2), (4, 2): ("g", 3)})}, .6)
    # the rune slab on his back: 8 wide as today, its gold frame one pixel further in, because the gathered cloth lies on its outer edge
    back = lambda i, j, w, h: trim(wall(51, 3), 1, 1, 1)(i - 1, j, w - 2, h) if 0 < i < w - 1 else ("p", 0)
    a.add(B, (-4, 8, 2.8), (8, 14, 2), {"*": trim(wall(51), top=1, bottom=1), "back": over(back, {**RUNE(3, 3, (4, 2), (3, 4), (4, 4)), **RUNE(4, 9, (3, 8), (4, 8), (3, 10))})})
    # front: the long stone slab of today, 6 x 10 with its gold frame and three rune lights, now two leaves like a gate, one on each leg, so a step opens it instead of going through it. Crimson on both sides and below
    SIGNS = {2: (0, 1), 3: (0, 2), 5: (1, 0), 6: (0, 1), 8: (1, 0)}                                                  # row: brightness on the right and on the left leaf
    def leaf(k): return lambda i, j, w, h: ("c", SIGNS[j][k]) if i == (0 if k else w - 1) and j in SIGNS else ("g", 2 + (j in (0, 4)) - (j > 6)) if j in (0, h - 1) or i == (w - 1 if k else 0) else plate(7)(i + 3 * k, j, 6, h)
    for g, k in ((G, 0), (G2, 1)):
        a.add(g, (0 if k else -5, 2.3, -4.6), (5, 8, 1), cloth(2, 0, off=5 * k), .02, (-3, 0, 0), (0, 12, -3)); a.add(g, (1 if k else -4, 1.3, -4.6), (3 if k else 2, 1, 1), cloth(2, 1, off=6 if k else 1), 0, (-3, 0, 0), (0, 12, -3))
        a.add(g, (0 if k else -3, 4, -5.6), (3, 10, 1), {"*": plate(7, "g"), "front": leaf(k)}, .05, (-3, 0, 0), (0, 12, -3))
        # the banner, lower half: broad again under the reach of the hands, one gold fleur on each side, two real teeth of cloth with a big tear between. It hangs on the leg, so no step goes through it
        fl = lambda i, j, w, h: ("g", 4 if FLEUR[j][i] == "b" else 3) if FLEUR[j][i] != "." else cloth(1, off=7 * k)(i, j, w, h)
        a.add(g, (0 if k else -7, 2.4, 5), (7, 8, 1), {"*": cloth(1, off=7 * k), "back": fl}, 0, (8, 0, 0), (0, 10, 5))
        for x, w, h in (((0, 2, 1), (4, 3, 2)) if k else ((-3, 3, 2), (-7, 2, 2))): a.add(g, (x, 2.4 - h, 5), (w, h, 1), cloth(1, 1, off=x + 7), 0, (8, 0, 0), (0, 10, 5))
    # the key of the gate he could not save, on a dark chain in front of his left hip, clear of the tassets, turned so front and side both show it. It hangs on the leg
    kr, kp = (0, 32, 5), (7.4, 11.5, -4.6); g3 = lambda i, j, w, h: ("g", 4 - (j == h - 1) - (i == w - 1))
    a.add(G2, (6.9, 9.2, -5.1), (1, 3, 1), lambda i, j, w, h: ("k", 1 + j % 2 * 2), 0, kr, kp); ring = art([".gg.", "g..g", "g..g", ".gg."], None, {"g": ("g", 3)})
    a.add(G2, (5.4, 5.8, -5.1), (4, 4, 1), {"front": ring, "back": ring}, 0, kr, kp); a.add(G2, (6.9, .6, -5.1), (1, 6, 1), g3, .1, kr, kp)
    for y in (.6, 2.6): a.add(G2, (8, y, -5.1), (2, 1, 1), g3, .1, kr, kp)
    # three tasset slabs a side, knee block, greave
    for k, y in enumerate((6.9, 4.6, 2.3)): a.add(G, (-6.4 - .1 * k, y, -2.6), (2, 3, 5), {"*": trim(plate(11 + k), bottom=1), "top": plate(12, "k")}, .1, (0, 0, -(8 + 3 * k)), (-4.2, 13, 0), both=True)
    a.add(G, (-4.4, 4.4, -2.5), (5, 3, 5), {"*": trim(plate(14), 1, 1, 1)}, .25, both=True)
    a.add(T, (-4.2, 0, -2.2), (4, 4, 4), {"*": trim(plate(15), bottom=1)}, .45, both=True); a.add(T, (-4.3, 0, -4), (4, 2, 2), trim(plate(17), bottom=1), .2, both=True)
    a.save(os.path.join(OUT, "last_bulwark_armour")); return a.n

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); print("cubes:", p, "+", q, "=", p + q); assert p + q <= 80, "over the SUR limit"
    solid = lit = 0
    for n in ("parts", "armour"):
        c = lambda f: sum(v > 25 for v in Image.open(os.path.join(OUT, f)).getchannel("A").tobytes()); solid += c(f"last_bulwark_{n}.png"); lit += c(f"last_bulwark_{n}_glow.png")
    print(f"glow: {lit} of {solid} texels = {lit / solid:.1%}"); assert lit / solid < .05
