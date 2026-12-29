"""Stonehide Brute: skin 64x64 + body parts (hair, headband, eyepatch, fur collar, floating stones) + armour (stone shoulders, bracers, fists, vest, aprons, kilt). PREVIEW ONLY; writes ../model/. Needs pillow, numpy.
Script-made (npc_skin_guide/tools/skin_kit.py), NOT made in Blockbench or Blender. One texel = one model unit. Rock is big calm cells: one flat value, one lit top edge, one dark joint. No see-through pixels on thin plates: a torn hem is two strips of different length."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head
from PIL import Image

M = {"s": ["#7d4b38", "#a5684a", "#c78a63", "#dfa97d", "#f3cba0"], "r": ["#403937", "#5f5854", "#817971", "#a49b8f", "#c9bfae"], "l": ramp("#7a4d30", 1.1), "f": ramp("#d2b588", 1.0),
     "c": ramp("#a8653c", 1.0), "p": ramp("#4d4540", 1.1), "h": ramp("#553626", 1.15), "g": ["#6b4218", "#93661f", "#c4923c", "#e0b358", "#f0cc74"], "e": ["#b04a18", "#e8742a", "#ff9c40", "#ffc470", "#fff0c8"],
     "k": ["#120d0d", "#211918", "#362a27", "#544540", "#786660"], "b": ["#6e1f1c", "#97302a", "#bd4636", "#d8644a", "#ec8a68"], "a": ["#8a4a12", "#b9681a", "#e2962e", "#f4bd58", "#ffe09a"], "m": ["#33491f", "#48662a", "#628739", "#80a84c", "#a3c768"]}

# ---- patterns: f(i, j, w, h) -> (material, level 0..4) or None
def h3(a, b, s): return (a * 73856093 ^ b * 19349663 ^ s * 83492791) % 997 / 997
def rock(seed, base=2, clay=()):
    """a hewn face: at most 2 x 2 big cells, each one flat value with a lit top edge and a dark joint; clay = rows that carry the red canyon layer"""
    def f(i, j, w, h):
        lo = h >= 5 and j >= (h + 1) // 2; top, end = (((h + 1) // 2, h - 1) if lo else (0, (h + 1) // 2 - 1)) if h >= 5 else (0, h - 1)
        c = 99 if w < 5 else w // 2 + (h3(w, 3, seed) > .5) - 2 * lo + (lo and h3(h, 4, seed) > .5)
        if j in clay: return "c", 1 + (h3(i // 3, j, seed) > .45)
        v = base - (h3(int(i >= c), int(lo), seed) > .55)
        if i == c - 1 and j > top: v = base - 2
        elif j == top: v = base + 1
        elif j == end and h > 2: v = base - 1 - lo
        return "r", max(0, min(4, v))
    return f
def fur(seed):
    return lambda i, j, w, h: ("f", max(0, min(4, (2, 3, 1)[(i + seed) % 3] + (j == 0) - (j == h - 1) - (h3(i, j // 2, seed) > .75))))
def flat(m, seed=0, stitch=False):
    def f(i, j, w, h):
        v = 2 + (i in (w // 2, w // 2 - 1)) * (w > 2) - (i in (0, w - 1)) * (w > 3) + (j == 0) - (j == h - 1) - (h3(i, j // 4, seed) > .8)
        return ("f", 1) if stitch and j == h - 2 and i % 2 else (m, max(0, min(4, v)))
    return f
def cloth(seed, m="c", hem=2):
    """one torn strip, solid to its last pixel: folds run down, a pale worn hem with a step in it"""
    def f(i, j, w, h):
        v = (3, 2, 1)[(i + seed) % 3] - (j < 1)
        return ("f", max(0, v - (j == h - 1))) if j >= h - hem - (i + seed) % 2 else (m, max(0, v))
    return f
def lock(seed): return lambda i, j, w, h: ("h", max(0, min(4, (3, 1, 2)[(i + seed) % 3] + (j < 1) - (j >= h - 1))))
def over(base, spots): return lambda i, j, w, h: spots.get((i, j)) or base(i, j, w, h)
def art(rows, key):
    """hand-drawn rows; '.' stays empty, a letter not in key = its material at level 2"""
    return lambda i, j, w, h: None if rows[j][i] == "." else key.get(rows[j][i], (rows[j][i], 2))
FRAME = {"x": ("k", 1), "#": ("r", 1), "=": ("r", 3), "_": ("r", 0), "L": ("l", 1), "l": ("l", 2), "i": ("l", 3), "g": ("g", 4), "G": ("g", 2), "a": ("a", 3), "A": ("a", 1), "o": ("r", 4), "O": ("r", 2), "k": ("r", 0), "n": ("k", 2)}

class Pieces(Armour):
    """skin_kit's Armour with a pixel painter; every 'e' pixel also goes on the glow mask"""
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
                    v = q[1] if q[0] == "e" or f in art else max(0, min(4, q[1] + (f == "top") - (f == "bottom"))); c = (*self.mats[q[0]][v], 255); self.img.putpixel((a + i, b + j), c)
                    if q[0] == "e": self.glow.putpixel((a + i, b + j), c)
        c = {"origin": [round(v, 2) for v in o], "size": list(size), "uv": [x, y], "inflate": inf}
        if rot: c["rotation"], c["pivot"] = list(rot), list(pivot or [o[k] + size[k] / 2 for k in range(3)])
        self.cubes[bone].append(c); self.n += 1
    def save(self, stem, kit=False): super().save(stem, kit); self.glow.save(stem + "_glow.png")

def skin():
    s = Skin(M); body = lambda f, b, side: "|".join((side * 4, f, side * 4, b)); no = "....|........|....|........"
    paint_head(s, "folgen", "#2f6b3a", "#6fb85c", "#2c1a14", "#c9b7a4")                            # the shipped green iris
    for f in ("right", "left"):                                                                    # shaved short: skin and an ear below the crop
        for y in range(4, 8):
            for x in range(8):
                k = x if f == "right" else 7 - x; s.px("head", f, x, y, None, True); s.px("head", f, x, y, ("h", 1) if k < (4, 3, 2, 0)[y - 4] else ("s", 0 if (k, y) in ((4, 5), (4, 4)) else 1 if y == 7 or k == 5 else 2))
    for x in range(8):
        for y in range(4, 8): s.px("head", "back", x, y, None, True); s.px("head", "back", x, y, ("h", 1 + (x % 3 == 1)) if y < 6 and not (y == 5 and x in (0, 7)) else ("s", 1))
        for y in range(2, 8): s.px("head", "front", x, y, None, True)
        s.px("head", "front", x, 2, ("s", 2 if 0 < x < 7 else 1))
    for x in (0, 3, 4, 7): s.px("head", "front", x, 3, ("s", 1))                                   # heavy brow
    for x in range(1, 7): s.px("head", "front", x, 7, ("s", 1 if x in (1, 3, 4, 6) else 2))        # stubble
    for x, y in ((6, 6), (6, 7), (7, 5)): s.px("head", "front", x, y, "#f0b5a0")                   # the scar runs down from his open (left) eye, two pixels away from the patch
    for y in range(3, 6):
        for x in (1, 2): s.px("head", "front", x, y, ("k", 1))                                     # nothing may peek out beside the patch
    for f, y in (("right", 4), ("back", 4), ("left", 4)):                                          # the strap of the patch: round the back of the head, then up under the band
        for x in range(8): s.px("head", f, x, y if not (f == "left" and x < 4) else 3, ("k", 2 if f != "back" else 1), True)
    s.px("head", "front", 0, 4, ("k", 2), True)
    for f, q in (("front", ((0, 6, 1), (0, 7, 2), (1, 7, 0))), ("right", ((7, 6, 3), (6, 6, 1), (5, 6, 3), (7, 7, 1), (6, 7, 2), (5, 7, 1), (4, 7, 2)))):
        for x, y, v in q: s.px("head", f, x, y, ("r", v))                                          # the hide climbs up his right jaw
    s.strip("body", [body("llssssll", "llllllll", "l")] * 2 + [body("lllsslll", "llllllll", "l")] * 3 + [body("llllllll", "llllllll", "l")] * 3 + [body("pppppppp", "pppppppp", "p")] * 4, seed=3)
    s.cap("body", "top", ["llllllll"] * 4); s.cap("body", "bottom", ["pppppppp"] * 4)
    s.strip("body", [no, "....|...ff...|....|........", no, "....|..f..f..|....|........", "....|...ff...|....|........", no, no, no, no, no, no, no], over=True, seed=5)                  # chest lacing
    for p, sd in (("arm_r", 3), ("arm_l", 11)):                                                    # both arms are the hide itself, darker than shoulder and fist
        for k, f in enumerate(("right", "front", "left", "back", "top", "bottom")):
            w, h = s.rect(p, f)[2:]
            for j in range(h):
                for i in range(w): s.px(p, f, i, j, rock(sd + k, 1)(i, j % 6, w, 6))
    s.strip("leg_r", ["pppp|pppp|pppp|pppp"] * 6 + ["llll|llll|llll|llll"] * 5 + ["rrrr|rrrr|rrrr|rrrr"], seed=6); s.cap("leg_r", "top", ["pppp"] * 4); s.cap("leg_r", "bottom", ["rrrr"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 9 + ["llll|lggl|llll|llll", "llll|llll|llll|llll", "rrrr|rrrr|rrrr|rrrr"], over=True, seed=2)                                               # the boot, with the shipped gold studs
    s.save(os.path.join(OUT, "stonehide.png"))

STONES = ((60, 30.6, 14.5, 4, (12, -20, 8)), (28, 34.8, 13.5, 3, (24, 40, 14)), (-2, 38.4, 12.5, 2, (30, 15, 25)))      # angle from straight behind him, height, distance from his axis, edge, own tilt: one slanted arc, big and low over the shield shoulder to small and high behind his head; the club side stays free
def parts(swing=0, stem=None):
    """swing: how far the three stones have travelled along their arc (degrees); the game would turn them, the sheets rebuild them"""
    a = Pieces(); H, B = "armorHead", "armorBody"
    for o, z, r in (((-4.3, 31.0, -4.3), (3, 2, 4), (-20, 8, 12)), ((-1.5, 31.3, -4.5), (3, 3, 4), (-26, 0, 2)), ((1.4, 31.0, -4.3), (3, 2, 4), (-18, -10, -12)), ((-4.3, 31.0, -.9), (4, 2, 4), (-14, 10, 10)), ((.3, 31.2, -1.1), (4, 2, 4), (-20, -8, -8)), ((-2.6, 30.6, 1.7), (5, 2, 3), (-38, 4, 3))): a.add(H, o, z, lock(z[0] + int(o[0] * 5)), 0, r)
    band = lambda i, j, w, h: ("b", (3, 1)[j] - (h3(i // 2, j, 7) > .7))                                                                # the red headband: a real band, all the way round
    a.add(H, (-4.5, 29.35, -4.5), (9, 2, 9), {"*": band, "top": None, "bottom": None}, .16)
    a.add(H, (-1.0, 29.2, 4.5), (2, 2, 1), art(["bb", "nb"], {"b": ("b", 3), "n": ("b", 1)}), .2)
    a.add(H, (-1.7, 23.0, 5.0), (2, 6, 1), cloth(1, "b", 0), 0, (16, 0, -12), (0, 29, 5.2)); a.add(H, (.2, 24.8, 5.3), (1, 4, 1), cloth(2, "b", 0), 0, (24, 0, 16), (0, 29, 5.2))
    a.add(H, (-3.6, 26.2, -4.75), (3, 3, 1), {"*": art(["nnn", "xxx", "xxx"], FRAME), "right": art(["n", "x", "x"], FRAME), "left": art(["n", "x", "x"], FRAME), "top": art(["nnn"], FRAME), "bottom": art(["xxx"], FRAME)}, 0)      # the eyepatch, over the same eye as in the mod
    a.add(B, (-5, 22.7, 1.3), (10, 3, 3), fur(0), 0, (-8, 0, 0))                                                                        # fur collar: a roll, three tufts of different length behind, two lapels in front
    for o, z, r in (((-5.0, 19.8, 2.0), (3, 4, 2), (-7, 0, -8)), ((-1.9, 18.6, 2.3), (4, 5, 2), (-7, 0, 2)), ((2.0, 20.4, 2.0), (3, 3, 2), (-7, 0, 10))): a.add(B, o, z, fur(int(z[1])), 0, r)
    a.add(B, (-5.0, 18.8, -3.8), (3, 6, 1), fur(1), .05, (0, 0, 14)); a.add(B, (2.0, 19.8, -3.8), (3, 5, 1), fur(2), .05, (0, 0, -14))
    for k, (deg, y, r, n, tilt) in enumerate(STONES):
        t = math.radians(deg + swing); o = (r * math.sin(t) - n / 2, y - n / 2, r * math.cos(t) - n / 2)
        a.add(B, o, (n,) * 3, {"*": rock(60 + k, 3 - (k == 1), (n - 2,) if n > 2 else ()), **({q: over(rock(60, 3, (2,)), {(1, 0): ("e", 1), (1, 1): ("e", 2), (2, 1): ("e", 1)}) for q in ("front", "back")} if n == 4 else {})}, 0, tilt)
    a.save(stem or os.path.join(OUT, "stonehide_parts"), kit=True); return a.n

def armour():
    a = Pieces(); R, L, B = "armorRightArm", "armorLeftArm", "armorBody"; D, HOT = ("r", 0), ("e", 4)
    line = ["DDDEDDD", "DDEFEDD", "DEFHFED", "DDEFEDD", "DDDEDDD"]; rune = {(i, j): {"D": D, "E": ("e", 0), "F": ("e", 2), "H": HOT}[q] for j, t in enumerate(line) for i, q in enumerate(t)}                      # the shield's diamond: one connected ember rim, brighter inside, a small white heart, sunk in dark stone
    # three broad stepped slabs per shoulder, as shipped; every slab turned a little its own way, so it is broken rock and not masonry. His right side is clearly the bigger one
    a.add(R, (-11.9, 22.8, -4.0), (8, 3, 8), rock(21, 3), 0, (0, 3, 7), (-5, 24, 0)); a.add(R, (-11.7, 18.4, -3.5), (8, 5, 7), {"*": rock(22, 2), "right": over(rock(22, 2), rune)}, 0, (0, -3, 9), (-5, 24, 0)); a.add(R, (-10.2, 16.9, -3.3), (6, 2, 7), rock(23, 1, (0,)), 0, (0, 4, 11), (-5, 24, 0))
    moss = {(i, j): ("m", 1 + (h3(i, j, 5) > .4) + (h3(i, j, 9) > .6)) for i in range(7) for j in range(6) if (i, j) not in ((0, 0), (1, 0), (0, 1), (6, 5), (3, 0), (0, 4))}
    a.add(L, (3.9, 23.0, -3.2), (7, 3, 6), {"*": over(rock(31, 3), {(1, 0): ("m", 2), (2, 0): ("m", 3), (2, 1): ("m", 1), (4, 0): ("m", 2)}), "top": over(rock(31, 3), moss)}, 0, (0, -3, -7), (5, 24, 0)); a.add(L, (4.1, 20.4, -3.0), (6, 3, 6), rock(32, 2), 0, (0, 4, -9), (5, 24, 0)); a.add(L, (4.3, 18.4, -2.9), (5, 2, 6), rock(33, 1, (0,)), 0, (0, -2, -11), (5, 24, 0))
    brace = ["oOoOoO", "_LaAL_", "_LAaL_", "######"]                                                                                    # the framed bracer with its 2 x 2 amber stones
    for b, x, sd in ((R, -10, 41), (L, 4, 45)):
        a.add(b, (x, 15.0, -3), (6, 4, 6), {"*": art(brace, {**FRAME, "_": ("l", 0), "#": ("l", 1), "o": ("l", 3), "O": ("l", 2)}), "top": flat("f", 1), "bottom": flat("l")}, .15)
        side = lambda i, j, w, h, sd=sd: ("r", 1) if i % 2 == 1 and i < 5 and j > 0 else ("r", 4 if j == 0 else 3 - (j == 3))                                        # three fingers lie round the grip
        crack = {(3, 0): ("e", 0), (3, 1): ("e", 2), (2, 1): ("e", 1), (2, 2): ("e", 0)}
        a.add(b, (x + (.3 if x < 0 else -.3), 11.3, -3), (6, 4, 6), {"*": over(rock(sd, 3), crack if sd == 41 else {}), "right": side, "left": side, "back": rock(sd + 1, 3), "bottom": rock(sd, 2), "top": rock(sd, 2)}, .05 if sd == 41 else -.1)
    vest = ["LL.....LL", "LL.....LL", "LLL...LLL", "LLL...LLL", "LLLL.LLLL", "LLLLLLLLL", "GLLLGLLLG"]
    cross = ["kLLLLLLLk", "nkLLLLLkn", "LnkLLLknL", "LLnkLknLL", "LLLngnLLL", "LLknLnkLL", "LknLLLnkL"]                               # the shipped crossed straps: over his back, gold buckle in the middle, they carry the back stones
    a.add(B, (-4.5, 17, -2.5), (9, 7, 5), {"*": flat("l", 7), "front": art(vest, FRAME), "back": art(cross, {**FRAME, "k": ("l", 0), "n": ("l", 0), "L": ("l", 2)}), "top": None, "bottom": None}, .3)
    belt = lambda i, j, w, h: ("l", 3) if j == 0 else ("l", 0) if j == 3 else ("l", 0) if i % 3 == 2 else ("r", 3 - j)                  # laid stones between two leather edges
    a.add(B, (-4.5, 11.3, -2.5), (9, 4, 5), {"*": belt, "top": None}, .32)
    a.add(B, (-5.3, 11.0, -4.5), (4, 3, 2), rock(51, 3), 0, (0, 0, 7)); a.add(B, (1.5, 11.1, -4.5), (4, 3, 2), rock(52, 2), 0, (0, 0, -9))
    a.add(B, (-1.5, 11.4, -4.9), (3, 3, 1), art(["ggg", "GEG", "GGG"], {**FRAME, "E": ("e", 3)}), .1)
    a.add(B, (-2.9, 15.4, 2.6), (5, 4, 2), rock(53, 2, (2,)), 0, (0, 0, 4)); a.add(B, (-1.6, 13.4, 2.7), (4, 3, 2), rock(54, 3), 0, (0, 0, -5))                                              # hide grown out of the spine in two steps
    half, back = ["===", "#lL", "#Lg", "#lG", "#lL", "#lL", "#iL", "___"], ["====", "#lLL", "#liL", "#llL", "#lLL", "#llL", "#LlL", "____"]
    for side, m in (("Right", 1), ("Left", -1)):
        G, T = f"armor{side}Leg", f"armor{side}Boot"; fl = (lambda q: q) if m > 0 else (lambda q: [v[::-1] for v in q])
        def g(x, y, z, size, tex, inf=0, rot=None, pv=None, bone=G): a.add(bone, (x if m > 0 else -x - size[0], y, z), size, tex, inf, rot and (rot[0], rot[1] * m, rot[2] * m), pv and (pv[0] * m, pv[1], pv[2]))
        rim = lambda i, j, w, h: ("r", 3 if j == 0 else 0 if j == h - 1 else 1)
        g(-3.02, 3.7, -4.6, (3, 8, 1), {"*": rim, "front": art(fl(half), FRAME)}, 0, (-4, 0, 0), (-1.5, 11.5, -3.6)); g(-4.02, 3.4, 2.9, (4, 8, 1), {"*": rim, "back": art([v[::-1] for v in fl(back)], FRAME)}, 0, (4, 0, 0), (-2, 11.4, 3))     # front and back apron, framed in stone; one half on each leg, so a step never cuts them
        plate = art(["======", "OOOkOO", "OOO_OO", "______"], FRAME)
        g(-5.7, 8.2, -3, (1, 4, 6), {"*": rim, "right": plate, "left": plate}, .1, (0, 0, 9), (-5, 12, 0)); g(-5.6, 5.4, -3, (1, 4, 6), {"*": rim, "right": plate, "left": plate}, .02, (0, 0, 5), (-5, 12, 0))                                       # two layered tassets a side
        n = 8 if m > 0 else 7; g(-5.0, 11.4 - n, -3.5, (2, n, 1), cloth(n), 0, (-7, 0, 6), (-4, 11.4, -3)); g(-5.1, 11.2 - 9 + (m < 0), .9, (1, 9 - (m < 0), 2), cloth(n + 1), 0, (6, 0, 7), (-4.6, 11.2, 1))                                          # torn canyon cloth, two strips a side
        g(-4.2, 4.6, -2.8, (4, 3, 5), {"*": art(["=====", "#aAa#", "_____"], FRAME), "front": art(["====", "#aA#", "____"], FRAME), "back": art(["====", "#aA#", "____"], FRAME), "top": rock(5), "bottom": rock(6, 1)}, .3)                             # stone knee with amber
        cuff = lambda i, j, w, h: ("g", 4 - (i % 3 == 0)) if j == 0 else fur(3)(i, j - 1, w, h - 1)
        g(-4.5, 2.4, -2.5, (5, 3, 5), {"*": cuff, "top": flat("g", 1), "bottom": fur(1)}, .1, bone=T); g(-4.5 + (m < 0) * .1, 0, -3.7, (5, 2, 2), rock(71 + n, 1), 0, bone=T)                                                                          # gold trim over the fur of the boot, stone toe cap
    a.add("armorLeftLeg", (4.0, 1.4, 3.0), (2, 10, 1), cloth(4, "c", 3), 0, (9, 0, 9), (4.5, 11.8, 3)); a.add("armorLeftLeg", (5.2, 3.6, 2.2), (2, 8, 1), cloth(5, "c", 2), 0, (14, -30, 15), (5, 11.8, 2.6))                                         # the two long torn ends of the sash, his left side only
    a.save(os.path.join(OUT, "stonehide_armour")); return a.n

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); print("cubes:", p, "+", q, "=", p + q); assert p <= 24 and q <= 40, "over what GachaBodyPartsFilesTest allows"
    solid = lit = 0
    for n in ("parts", "armour"):
        solid += sum(v > 25 for v in Image.open(os.path.join(OUT, f"stonehide_{n}.png")).getchannel("A").tobytes()); lit += sum(v > 25 for v in Image.open(os.path.join(OUT, f"stonehide_{n}_glow.png")).getchannel("A").tobytes())
    print(f"glow: {lit} of {solid} texels = {lit / solid:.1%}"); assert lit / solid < .05
