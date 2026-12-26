"""World-Tree Guardian: skin 64x64, body parts (boughs, bark hair, beard, shoulder forest) and clothes (root limbs, sash, clasp, skirt). PREVIEW ONLY; writes ../model/. Needs pillow, numpy.
Script-made (npc_skin_guide/tools/skin_kit.py), NOT made in Blockbench or Blender. One texel = one model unit. Bark has a grain that runs along every root and twists round it."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head
from PIL import Image

M = {"b": ["#2c1b16", "#4a2f20", "#6b4a2d", "#8a673f", "#ab8855"], "w": ["#6d4828", "#93693a", "#b98f53", "#d6b176", "#ecd29c"], "m": ["#33451c", "#4c6622", "#6e8b2a", "#95ad3c", "#bfcb5e"],
     "l": ["#2b5426", "#437a2d", "#6a9c36", "#9cbf47", "#cfde6c"], "c": ["#8b8191", "#b0a6ad", "#d0c8c4", "#e8e2d8", "#f8f4ea"], "g": ["#122c29", "#1b433a", "#285a49", "#39745b", "#549272"],
     "y": ["#7a4a14", "#aa7420", "#d6a236", "#f0c75c", "#fde697"], "a": ["#1c7a8a", "#33b0b8", "#6adfdc", "#a6f4ee", "#e6fffb"], "e": ["#0f4a30", "#1f9a52", "#4fdc6a", "#a4f77e", "#ecffc4"]}
h3 = lambda a, b, s: (a * 73856093 ^ b * 19349663 ^ s * 83492791) % 997 / 997
lim = lambda v: max(0, min(4, v))

def bark(seed, m="b", base=2, moss=0, up=False):
    """twisted root: strands run along the long side of the face and step sideways every few pixels; moss = rows of it that lie on top"""
    def f(i, j, w, h):
        u, v = (i, j) if up or h >= w else (j, i); n = w if up else min(w, h); k = u + (v + seed) // 5
        s = (3, 2, 0, 2, 1)[k % 5] if n > 3 else (3, 2, 1)[(k + seed) % 3] if n == 3 else (3, 1)[k % 2]
        s += (h3(k, v // 4, seed) > .80) - (h3(u, v // 3, seed + 5) > .90)
        if moss and j < moss - (h3(i, 1, seed) > .55): return "m", lim(3 - j + (h3(i, j, seed) > .6))
        return m, lim(s + base - 2)
    return f
def cut(m="w"):                                                                      # a sawn or broken end: year rings
    return lambda i, j, w, h: (m, (1, 3, 2, 4)[min(min(i, w - 1 - i, j, h - 1 - j), 3)])
def tuft(seed, m="l"):                                                               # leaves: small clumps, lit on top
    return lambda i, j, w, h: (m, lim(3 - (j > h * .45) - (j >= h - 1) + (h3(i // 2, (j + i % 2) // 2, seed) > .66) - (h3(i, j, seed + 3) > .74)))
SPRIG = {(1, 1): 1, (1, 2): 2, (2, 3): 4, (1, 3): 2, (1, 4): 2, (0, 5): 4, (1, 5): 2, (2, 6): 4, (1, 7): 3}       # a gold stalk with leaves left and right, counted from the hem
def cloth(seed, m, hem="y", leaf=None, point=False):
    """hanging cloth: long folds, a gold line at the hem and gold leaves on a stalk"""
    def f(i, j, w, h):
        if leaf and w > 2 and (i, h - 1 - j) in leaf: return "y", leaf[i, h - 1 - j]
        if point:                                                                    # the hem runs to a point; the gold follows it
            low = h - 1 - j - max(0, (w - 1) // 2 - min(i, w - 1 - i))
            if low < 0: return None
            if low == 0: return hem, 2 + (i % 3 == 1)
        if j == h - 1: return hem, 2 + (i % 3 == 1)
        return m, lim((3, 2, 1, 2)[(i + seed) % 4] + (m == "c") + (j < 1) - (h3(i, j // 4, seed) > .75))
    return f
def edge(seed, m, cutoff):                                                            # the narrow side of a cloth: its own colour in shadow, ends where the hem ends
    return lambda i, j, w, h: None if j >= h - cutoff else (m, 1 + (h3(0, j // 3, seed) > .5))
def strand(seed, base, tip=3, moss=False):
    """a lock of bark hair that hangs from its bough: runs out in a point (row 0 is the tip, the cube is turned over), moss near the root"""
    f = bark(seed, "w", base)
    def wide(i, j, w, h):
        if j < tip * (1 - min(i, w - 1 - i) / max(1, (w - 1) // 2)): return None
        return ("m", lim(1 + (h3(i, j, seed) > .5) + (h - j < 3))) if moss and h - j < 7 - 5 * h3(i, 2, seed) else f(i, j, w, h)
    return {"*": wide, "right": lambda i, j, w, h: None if j < tip else f(i, j, w, h), "left": lambda i, j, w, h: None if j < tip else f(i, j, w, h), "top": None, "bottom": cut()}
def hang(fn, seed):                                                                   # moss that hangs over an edge in rags
    return lambda i, j, w, h: None if j == h - 1 and h3(i, h, seed) > .5 else ("m", 1) if j >= h - 2 and h3(i, h, seed) <= .5 else fn(i, j, w, h)
def flat(m, v=2): return lambda i, j, w, h: (m, lim(v + (j == 0) - (j == h - 1 and h > 1)))
def fall(seed, side, lip=2):
    """a thin waterfall: it lies on the moss, bends over the edge and runs out in drops. Below the lip only the outer sheet is there"""
    def sheet(i, j, w, h):
        if j >= h - 3 and h3(i, j, seed) > (h - j) * .24: return None
        return "a", 4 if j == 0 or (j + i * 2 + seed) % 5 == 0 else 3 - (i + seed) % 2 - (h3(i, j // 2, seed) > .7)
    lipf = lambda i, j, w, h: ("a", 3) if j < lip else None
    return {**dict.fromkeys(("front", "back", "left", "right"), lipf), side: sheet, "top": lambda i, j, w, h: ("a", 3 + (i + j + seed) % 2), "bottom": None}
def art(rows, key): return lambda i, j, w, h: None if rows[j][i] == "." else key.get(rows[j][i], (rows[j][i], 2))

class Pieces(Armour):
    """skin_kit's Armour with a pixel painter; every 'a' (living water, crystal) pixel also goes on the glow mask"""
    def __init__(self): super().__init__(M, 128); self.glow = Image.new("RGBA", (128, 128)); self.n = 0; self.names = []
    def add(self, bone, o, size, art, inf=0, rot=None, pivot=None, name=""):
        w, h, d = size; W, H = 2 * (w + d), h + d; x, y, r = self.row
        if x + W > 128: x, y, r = 0, y + r, 0
        assert y + H <= 128, "sheet full"; self.row = [x + W, y, max(r, H)]; art = art if isinstance(art, dict) else {"*": art}
        for f, (a, b, fw, fh) in face_rects(x, y, size).items():
            fn = art.get(f, art.get("*"))
            for j in range(fh):
                for i in range(fw):
                    q = fn(i, j, fw, fh) if fn else None
                    if q is None: continue
                    v = q[1] if q[0] in "ae" or f in art else lim(q[1] + (f == "top") - (f == "bottom")); c = (*self.mats[q[0]][v], 255); self.img.putpixel((a + i, b + j), c)
                    if q[0] in "ae": self.glow.putpixel((a + i, b + j), c)
        c = {"origin": [round(v, 2) for v in o], "size": list(size), "uv": [x, y], "inflate": inf}
        if rot: c["rotation"], c["pivot"] = [round(v, 1) for v in rot], [round(v, 2) for v in (pivot or [o[k] + size[k] / 2 for k in range(3)])]
        self.cubes[bone].append(c); self.n += 1; self.names.append((bone, name))
    def bough(self, bone, a, b, t, art, end=None, spin=0, name=""):
        """a cube that lies from point a to point b, t thick (or (wide, deep))"""
        a, b = np.array(a, float), np.array(b, float); d = b - a; L = max(1, round(float(np.linalg.norm(d)))); d = d / np.linalg.norm(d); w, z = t if isinstance(t, tuple) else (t, t); m = (a + b) / 2
        art = art if isinstance(art, dict) else {"*": art, "top": end or cut(), "bottom": end or cut()}
        self.add(bone, (m[0] - w / 2, m[1] - L / 2, m[2] - z / 2), (w, L, z), art, 0, (-math.degrees(math.asin(max(-1, min(1, d[2])))), 0, math.degrees(math.atan2(d[0], d[1]))), list(m), name)
    def save(self, stem, kit=False): super().save(stem, kit); self.glow.save(stem + "_glow.png")

# idle motion: name -> (degrees, turns of the shared clock per loop, delay, axis 0 = forward/back, 2 = sideways)
SWAY = {"crown leaves": (3, 1, 0, 2), "tree 1": (2, 2, 1, 2), "tree 2": (3, 2, 2, 2), "beard": (2, 1, .6, 0), "moustache": (1.5, 1, 1.2, 2), "hair": (1.5, 1, .3, 0), "skirt": (3, 1, 1.8, 0), "leaf chain": (5, 2, .4, 2)}
def skin():
    s = Skin({**{k: M[k] for k in M if k != "a"}, "h": ["#4a2f20", "#6d4828", "#93693a", "#b98f53", "#d6b176"], "s": ["#6d4828", "#93693a", "#b98f53", "#d6b176", "#ecd29c"]})
    paint_head(s, "folgen", "#3fbf6c", "#d0ffa8", "#4a2f20", "#d6b176")
    for x, y in ((1, 5), (6, 5)): s.px("head", "front", x, y, M["e"][4])                 # sap light, not a human white; the lit eyes themselves are a thin piece in parts()
    for x, y, v in ((0, 5, 1), (0, 6, 0), (7, 6, 0), (7, 4, 1), (3, 3, 0), (4, 3, 0), (3, 5, 4), (4, 5, 4), (3, 4, 3), (4, 4, 3), (3, 6, 3), (4, 6, 3), (2, 6, 1), (5, 6, 1), (1, 7, 1), (6, 7, 1)): s.px("head", "front", x, y, ("s", v))      # wood grain: frown knot, long nose ridge, cracks under the cheeks
    s.px("head", "front", 0, 3, ("m", 2)); s.px("head", "front", 7, 7, ("m", 1))
    def limb(p, seed, mossy):
        for k, f in enumerate(("right", "front", "left", "back", "top", "bottom")):
            w, h = s.rect(p, f)[2:]; fn = bark(seed + k * 3)
            for j in range(h):
                for i in range(w):
                    q = fn(i, j, w, h) if f not in ("top", "bottom") else cut("b")(i, j, w, h)
                    if mossy and f not in ("top", "bottom") and h3((i + k * w) // 2, j // 2, seed) > .86: q = "m", 1 + (h3(i, j, seed) > .5)
                    s.px(p, f, i, j, q)
    for n, p in enumerate(("body", "arm_r", "arm_l", "leg_r", "leg_l")): limb(p, 3 + 7 * n, n in (0, 1, 3, 4))
    for p, f, pts in (("arm_r", "right", ((1, 2), (1, 3), (2, 4), (2, 5), (1, 6))), ("arm_l", "left", ((2, 1), (2, 2), (1, 3), (1, 4), (2, 5))), ("leg_r", "front", ((1, 5), (1, 6), (2, 7), (2, 8))), ("leg_l", "front", ((2, 6), (1, 7), (1, 8)))):
        for x, y in pts: s.px(p, f, x, y, ("m", 1 + y % 2), True); s.px(p, f, x + 1 if x < 3 else x, y, ("m", 2), True) if y % 2 else None      # vines, on the overlay
    for x in range(8): s.px("body", "back", x, 3 + x // 3, ("m", 1 + x % 2), True)
    # from far away the game draws no cubes: sash, clasp and skirt must be on the skin as well
    for y in range(12):
        for f in ("front", "back"):
            for i in range(3):
                x = 7 - y * 2 // 3 - i + 1
                if 0 <= x < 8 and y < 10: s.px("body", f, x if f == "front" else 7 - x, y, ("c", (4, 3, 2)[i]))
    for x in range(8): s.px("body", "front", x, 10, ("y", 2 + (x % 3 == 0))); s.px("body", "back", x, 10, ("y", 1 + (x % 3 == 0)))
    for p, m in (("leg_r", "g"), ("leg_l", "c")):
        for f in ("front", "back", "right", "left"):
            for y in range(8):
                for x in range(4): s.px(p, f, x, y, ("y", 2 + (x % 2)) if y == 7 else ("y", 4) if (x, y) in ((1, 5), (2, 4), (1, 2)) else (m, (3, 2, 1, 2)[x] + (m == "c")))
    s.save(os.path.join(OUT, "world_tree_guardian.png"))

def parts():
    a = Pieces(); H, B = "armorHead", "armorBody"
    # ---- crown of boughs: thick at the temple, out and up, every bough forks. Their right side reaches higher, the left one wider
    R = [((-2.6, 31.4, -1.5), (-8.2, 35.2, -.5), 3), ((-7.6, 34.4, -.6), (-13.4, 38.6, .8), (3, 2)), ((-12.8, 37.8, .7), (-14.2, 44.2, 1.4), 2), ((-12.6, 38.2, .8), (-18.2, 39.8, -.4), 2), ((-7.4, 34.6, -.6), (-7.9, 41.0, .6), 2), ((-4.4, 32.4, -1.4), (-3.4, 36.8, -2.6), 1)]
    L = [((2.6, 31.4, -1.5), (8.6, 34.2, -.5), 3), ((8.0, 33.6, -.6), (14.6, 36.4, .4), (3, 2)), ((14.0, 35.8, .4), (17.4, 41.4, 1.2), 2), ((9.2, 34.2, -.4), (9.6, 40.6, .8), 2), ((13.4, 35.8, .2), (19.0, 35.2, -1.2), 2), ((4.6, 32.4, -1.4), (4.2, 36.4, -2.8), 1)]
    for k, (p, q, t) in enumerate(R + L): a.bough(H, p, q, t, bark(11 + k * 5, "w" if t != 1 else "w", 2 - (k % 6 == 0)), name="crown")
    for k, (o, z, r) in enumerate((((-12.0, 40.4, -2.0), (5, 4, 5), (8, 20, -10)), ((-9.6, 40.0, -1.6), (5, 4, 5), (-6, 38, 8)), ((7.4, 38.6, -1.6), (4, 4, 5), (6, -24, 6)), ((11.0, 38.0, -1.4), (5, 3, 4), (-4, 30, 12)))): a.add(H, o, z, tuft(k + 2), 0, r, name="crown leaves")
    # ---- brow: a crest of wood points with the crystal seed; bark hair in slabs at different angles; moustache, beard, ring
    for k, (p, q, t) in enumerate((((0, 29.6, -4.6), (0, 35.2, -4.0), 2), ((-1.8, 30.4, -4.5), (-3.4, 34.2, -4.4), (2, 1)), ((1.8, 30.4, -4.5), (3.4, 34.2, -4.4), (2, 1)))): a.bough(H, p, q, t, bark(40 + k, "w", 3), name="brow")
    a.add(H, (-.5, 31.0, -6.1), (1, 2, 1), flat("a", 3), .15, name="brow seed")
    for k, (p, q, t) in enumerate((((-4.6, 31.6, -1.4), (-5.4, 21.8, -.4), (2, 4)), ((4.6, 31.6, -1.4), (5.4, 22.8, -.4), (2, 4)), ((-2.8, 32.0, 3.9), (-5.2, 17.6, 6.2), (4, 2)), ((2.8, 32.0, 3.9), (4.4, 19.4, 5.8), (4, 2)), ((-.2, 32.2, 4.9), (.4, 13.6, 7.6), (5, 2)))): a.bough(H, p, q, t, bark(50 + 3 * k, "w", 1 + k % 2) if k < 2 else strand(50 + 3 * k, 1 + k % 2, 4 if k == 4 else 3, k != 3), name="hair")
    for x in (-1, 1): a.bough(H, (x * .3, 24.5, -4.9), (x * 4.6, 22.4, -5.2), 2, bark(70 + x, "w", 4), name="moustache")
    a.add(H, (-1, 25, -4.8), (2, 2, 1), bark(83, "w", 4, up=True), 0, (-10, 0, 0), name="nose")
    a.add(H, (-2.5, 19.6, -5.6), (5, 6, 2), bark(74, "w", 3, up=True), 0, (3, 0, 0), name="beard"); a.bough(H, (-3.4, 24.4, -4.4), (-3.6, 17.4, -5.2), 2, bark(78, "w", 2), name="beard"); a.bough(H, (3.4, 24.6, -4.4), (3.9, 18.4, -5.4), 2, bark(81, "w", 2), name="beard")
    a.add(H, (-2, 18.0, -5.9), (4, 2, 2), flat("y", 3), .3, (2, 0, 0), name="beard ring"); a.add(H, (-1.5, 14.2, -5.9), (3, 4, 2), bark(77, "w", 3, up=True), 0, (-4, 0, 3), name="beard")
    a.add(H, (-4, 25, -4.1), (8, 3, 1), {"front": art(["dgs..sgd", "dlg..gld", "dd....dd"], {"d": ("b", 0), "s": ("e", 1), "g": ("e", 3), "l": ("e", 4)})}, 0, name="eyes")
    # ---- the little forest on their right shoulder. It hangs on the body, so the trees stay upright when the arm lifts
    a.add(B, (-13.6, 24.6, -4.6), (10, 2, 9), {"*": bark(80, "b", 2), "bottom": bark(81, "b", 1)}, 0, (0, 0, 4), name="forest"); a.add(B, (-14.4, 24.9, -5.1), (10, 3, 10), {"*": hang(tuft(20, "m"), 20), "top": tuft(20, "m"), "bottom": None}, .1, (0, 0, 4), name="forest"); a.add(B, (-13.2, 27.2, -2.4), (7, 2, 6), tuft(21, "m"), .1, (0, 12, 5), name="forest")
    a.bough(B, (-11.6, 27.6, .8), (-12.2, 33.0, 1.0), 2, bark(85), name="tree 1"); a.add(B, (-15.2, 31.6, -1.8), (6, 4, 6), tuft(30), 0, (0, 14, -4), name="tree 1"); a.add(B, (-13.8, 35.0, -.8), (4, 2, 4), tuft(31), 0, (6, -20, 4), name="tree 1")
    a.bough(B, (-7.0, 27.4, -2.8), (-6.8, 30.4, -3.0), 1, bark(86), name="tree 2"); a.add(B, (-9.0, 29.6, -5.0), (4, 3, 4), tuft(32), 0, (0, 28, 3), name="tree 2")
    a.add(B, (-11.6, 19.8, -6.0), (3, 8, 2), fall(2, "front"), 0, name="water"); a.add(B, (-14.9, 20.2, -3.6), (2, 7, 3), fall(5, "right"), 0, name="water"); a.add(B, (-7.4, 27.4, -4.4), (1, 2, 1), flat("a", 2), 0, (0, 30, 14), name="crystal")
    a.save(os.path.join(OUT, "world_tree_guardian_parts"), kit=True); return a

def armour():
    a = Pieces(); R, L, B, GR, GL = "armorRightArm", "armorLeftArm", "armorBody", "armorRightLeg", "armorLeftLeg"
    # ---- right arm: a coil of roots and the great open root hand (kept inside the reach of the bone)
    a.add(R, (-9.4, 18.6, -3.2), (6, 6, 6), bark(1, "b", 2, 2), 0, (0, 0, 8), name="arm"); a.bough(R, (-10.4, 21.8, -3.2), (-5.0, 15.4, -3.4), 2, bark(3, "w", 2), name="arm")
    a.add(R, (-9.8, 11.6, -3.4), (6, 6, 7), bark(5, "b", 3, 1), 0, (0, 8, 3), name="arm"); a.bough(R, (-10.6, 16.6, 2.0), (-9.8, 11.0, -3.6), 2, bark(6, "w", 2), name="arm")
    for k, (p, q) in enumerate((((-9.4, 12.2, -2.4), (-10.8, 6.4, -5.2)), ((-9.6, 12.0, .2), (-11.6, 5.4, -.2)), ((-9.4, 12.2, 2.8), (-10.8, 6.4, 5.0)), ((-5.2, 12.6, -2.6), (-4.6, 8.0, -6.0)))): a.bough(R, p, q, 2, bark(8 + k, "w", 2), name="hand")
    # ---- left arm: leaner, white cloth round it, the fist holds the shield
    a.add(L, (3.6, 20.4, -3), (6, 4, 6), bark(15, "b", 2, 2), 0, (0, 0, -8), name="arm"); a.add(L, (3.7, 16.6, -2.5), (5, 4, 5), {**dict.fromkeys(("front", "back", "left", "right"), cloth(2, "c")), "*": flat("c", 1)}, .2, (0, 0, -3), name="arm cloth"); a.add(L, (3.7, 11.4, -2.6), (5, 5, 5), bark(17, "b", 3), 0, None, name="arm")
    # ---- body: three roots cross it, one white sash, a rope of roots at the hip, the leaf clasp
    a.bough(B, (-4.4, 22.6, -2.6), (4.6, 14.4, -2.4), (3, 2), bark(20, "b", 3), name="roots"); a.bough(B, (-4.8, 16.6, -2.2), (4.4, 21.4, -2.2), (2, 2), bark(22, "w", 1), name="roots")
    a.bough(B, (4.6, 24.2, -2.4), (-4.4, 12.2, -3.0), (3, 1), {"*": cloth(3, "c", "c"), "right": flat("y", 2), "left": flat("y", 2)}, name="sash"); a.bough(B, (4.6, 24.2, 2.6), (-1.4, 16.0, 2.6), (3, 1), {"*": cloth(4, "c", "c"), "right": flat("y", 2), "left": flat("y", 2)}, name="sash")
    a.bough(B, (-4.4, 23.0, 2.4), (4.0, 14.8, 2.6), (3, 2), bark(23, "b", 3), name="roots")
    a.add(B, (-5, 11.4, -3), (10, 2, 6), bark(24, "w", 2), 0, (0, 0, 3), name="belt")
    a.add(B, (-1.5, 10.2, -4.6), (3, 4, 1), {"*": flat("y", 2), "front": art(["yay", "aAa", "yay", ".y."], {"a": ("a", 2), "A": ("a", 4), "y": ("y", 4)})}, .2, name="clasp")
    for p, q in (((-.8, 12.4, -4.1), (-4.6, 15.4, -4.2)), ((.8, 12.4, -4.1), (3.6, 15.0, -4.0))): a.bough(B, p, q, (2, 1), flat("y", 3), flat("y", 2), name="clasp")
    # ---- skirt: two hanging cloths a leg (one white, one green), a green tail behind; every cloth hangs on its own leg, so a step never cuts it
    stalk, leaf2 = SPRIG, {(3 - i, j): v for (i, j), v in SPRIG.items()}
    cl = lambda sd, m, lf: {"*": cloth(sd, m, leaf=lf, point=True), "right": edge(sd, m, 1), "left": edge(sd, m, 1), "bottom": None}; side = lambda sd, m, lf: {"*": cloth(sd, m, leaf=lf, point=True), "front": edge(sd, m, 2), "back": edge(sd, m, 2), "bottom": None}
    a.add(GR, (-4.3, 3.0, -4.0), (4, 9, 1), cl(1, "g", stalk), 0, (-7, 0, 4), (-2, 12, -3), name="skirt"); a.add(GL, (.3, 1.6, -4.0), (4, 10, 1), cl(2, "c", leaf2), 0, (-7, 0, -4), (2, 12, -3), name="skirt")
    a.add(GR, (-6.0, 1.8, -2.5), (1, 10, 5), side(3, "c", stalk), 0, (0, 0, 10), (-4.5, 12, 0), name="skirt"); a.add(GL, (4.9, 3.2, -2.5), (1, 9, 5), side(4, "g", leaf2), 0, (0, 0, -10), (4.5, 12, 0), name="skirt")
    a.add(GR, (-4.4, 1.4, 3.0), (4, 10, 1), cl(5, "g", leaf2), 0, (9, 0, 4), (-2, 12, 3), name="skirt"); a.add(GL, (.4, .4, 3.0), (4, 11, 1), cl(6, "c", stalk), 0, (9, 0, -4), (2, 12, 3), name="skirt")
    a.add(B, (-.5, 3.6, -4.9), (2, 7, 1), art([".y", "yy", "y.", ".y", "yy", "y.", "yy"], {"y": ("y", 3)}), 0, (-6, 0, 0), (0, 11, -4), name="leaf chain")
    # ---- root legs: no boots; a thick stump and roots that grip the ground
    for G, x, n in ((GR, -1, 1), (GL, 1, 2)):
        a.add(G, (x * 2 - 2.5, 0, -2.5), (5, 5, 5), bark(30 + n, "b", 2, 1), .15, name="stump")
        for k, (p, q) in enumerate((((1.6, 2.4, -1.8), (1.0, .7, -6.0)), ((3.6, 2.6, -.6), (6.6, .7, -2.4)), ((3.0, 2.4, 1.6), (4.6, .7, 5.2)))): a.bough(G, (x * p[0], p[1], p[2]), (x * q[0], q[1], q[2]), 2, bark(34 + k + n, "w" if k == 1 else "b", 2 + (k != 1)), name="root")
    a.save(os.path.join(OUT, "world_tree_guardian_armour")); return a

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); print("cubes:", p.n, "+", q.n, "=", p.n + q.n)
    solid = lit = 0
    for n in ("parts", "armour"):
        solid += sum(v > 25 for v in Image.open(os.path.join(OUT, f"world_tree_guardian_{n}.png")).getchannel("A").tobytes()); lit += sum(v > 25 for v in Image.open(os.path.join(OUT, f"world_tree_guardian_{n}_glow.png")).getchannel("A").tobytes())
    print(f"glow: {lit} of {solid} texels = {lit / solid:.1%}"); assert p.n + q.n <= 80 and lit / solid < .05
