"""Fenrir: refined skin 64x64 (the shipped one, retouched) + body parts (wolf head, mane, paws; the tail alone on x_body, because the game sways that whole group) + armour (Gleipnir: collar, chain, shackles, irons).
PREVIEW ONLY; reads the shipped skin, writes ../model/. Needs pillow, numpy. Script-made (npc_skin_guide/tools/skin_kit.py), NOT made in Blockbench or Blender. One texel = one model unit, no noise."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); ROOT = os.path.join(HERE, *[".."] * 6)
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from skin_kit import *
from PIL import Image
OLD = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse", "textures", "entity", "gacha", "fenrir.png")

M = {"h": ["#6a78b0", "#9dabd2", "#c8d3ea", "#e6eefa", "#ffffff"], "v": ["#3a4684", "#5a68a6", "#8492c6", "#aab8de", "#ccd8f0"], "n": ["#141f3c", "#1d2b48", "#2a3a58", "#3d5280", "#5a7aa8"], "i": ["#0c1018", "#161c28", "#242c3c", "#3a4458", "#5c6a84"],
     "g": ["#8a5216", "#bd7c22", "#e0ab42", "#ffd061", "#fff0ac"], "p": ["#7c3448", "#b45468", "#e48c9c", "#ffb4ba", "#ffd6d6"], "f": ["#a8b0c0", "#ccd2dc", "#e8ecf2", "#f8fafd", "#ffffff"], "e": ["#1c78c8", "#3ab4f0", "#58e8ff", "#b4f4ff", "#f2feff"]}

# ---- patterns: f(i, j, w, h, face) -> (material, level 0..4) or None
def fur(seed=0, m="h", along="y", lift=0):
    """strands of 1 px; each has its own tone, darker towards the root"""
    def f(i, j, w, h, face):
        a, b, n = (i, j, h) if along == "y" or face in ("top", "bottom", "back", "front") else (j, i, w)
        k = (a * 3 + seed) % 5; v = (4, 3, 4, 2, 3)[k] - (n > 3 and b >= n - 1 - k % 2) + lift
        return m, max(0, min(4, v))
    return f
def spike(seed=0, m="h", lift=0, tip=3):
    """a lock whose last rows narrow to a point, violet in the shade of the tip"""
    base = fur(seed, m, lift=lift)
    def f(i, j, w, h, face):
        if face == "bottom": return ("h", 3) if i in (w // 2, (w - 1) // 2) and j in (d // 2 for d in (h, h - 1)) else None
        if face != "top" and h - j <= tip and w > 1:
            c = (w - 1) / 2 + ((seed % 3) - 1) * .5 * (w > 2)
            if abs(i - c) > (h - j) * (w / 2) / (tip + 1) + .1: return None
        q = base(i, j, w, h, face)
        return ("v", 3 - (h - j < 2)) if face != "top" and h - j <= 2 else q
    return f
def marked(f, col): return lambda i, j, w, h, face: ("v", 0) if face == "front" and i == col and j in (1, 2) else f(i, j, w, h, face)      # the shipped dark mark on the forehead
def flat(m, seed=0, trim=None, lift=0):
    def f(i, j, w, h, face):
        if trim and j in trim[1] and face not in ("top", "bottom"): return trim[0], 3 - (i % 4 == 3)
        v = 2 + (w > 3 and i in (w // 2, (w - 1) // 2)) - (w > 3 and i in (0, w - 1)) + (j == 0) - (j == h - 1)
        return m, max(0, min(4, v + lift))
    return f
KEY = {".": None, "g": ("g", 2), "G": ("g", 3), "W": ("g", 4), "d": ("g", 1), "D": ("g", 0), "i": ("i", 2), "I": ("i", 3), "k": ("i", 1), "K": ("i", 0), "e": ("e", 2), "E": ("e", 4), "f": ("f", 4), "F": ("f", 2), "s": ("f", 0),
       "p": ("p", 2), "q": ("p", 1), "r": ("p", 0), "h": ("h", 3), "H": ("h", 4), "m": ("h", 2), "v": ("v", 2), "V": ("v", 1), "x": ("v", 0), "n": ("n", 2), "N": ("n", 1), "b": ("n", 4)}
grid = lambda *rows: lambda i, j, w, h, face: KEY[rows[j % len(rows)][i % len(rows[0])]]
LINK = {"front": grid("WGg", "G.d", "G.d", "g.D", "gdD"), "back": grid("gGW", "d.G", "d.G", "D.g", "Ddg"), "*": flat("g", 1)}          # a real hollow link, seen from both sides
OPEN = {"front": grid("WGg", "G.e", "G..", "g..", "gGe"), "back": grid("gGW", "e.G", "..G", "..g", "eGg"), "right": flat("g", 1), "top": flat("g"), "bottom": flat("g")}       # the link that broke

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
                    q = fn(i, j, fw, fh, f) if fn else None
                    if q is None: continue
                    v = q[1] if q[0] == "e" else max(0, min(4, q[1] + (f == "top") - (f == "bottom"))); c = (*self.mats[q[0]][v], 255); self.img.putpixel((a + i, b + j), c)
                    if q[0] == "e": self.glow.putpixel((a + i, b + j), c)
        c = {"origin": [round(v, 3) for v in o], "size": list(size), "uv": [x, y], "inflate": inf}
        if rot: c["rotation"], c["pivot"] = [round(v, 2) for v in rot], [round(v, 3) for v in pivot or [o[k] + size[k] / 2 for k in range(3)]]
        self.cubes[bone].append(c); self.n += 1
    def hang(self, bone, top, size, art, rot, inf=0):
        """a lock: the middle of its top face sits at `top`; +x rot = its tip goes back, +z = its tip goes to his right"""
        self.add(bone, (top[0] - size[0] / 2, top[1] - size[1], top[2] - size[2] / 2), size, art, inf, rot, top)
    def both(self, bone, o, size, art, inf=0, rot=None, pivot=None):
        """right side and its mirror; art = function of side (-1 right, 1 left) or one art for both"""
        for s in (-1, 1):
            b = bone.replace("Right", "Left") if s > 0 else bone; a = art(s) if getattr(art, "__name__", "") == "sided" else art
            self.add(b, (o[0] if s < 0 else -o[0] - size[0], *o[1:]), size, a, inf, rot and (rot[0], rot[1] * -s, rot[2] * -s), pivot and (pivot[0] * -s, *pivot[1:]))
    def link(self, bone, c, along, roll, art=LINK, size=(3, 5, 1)):
        """one chain link centred at c, its long side turned to `along`, rolled about it"""
        y = np.array(along, float); y /= np.linalg.norm(y); x = np.cross(y, (0, 0, 1.)); x = x / np.linalg.norm(x) if np.linalg.norm(x) > .1 else np.array((1., 0, 0)); z = np.cross(x, y); a = math.radians(roll)
        x, z = x * math.cos(a) + z * math.sin(a), z * math.cos(a) - x * math.sin(a); R = np.stack([x, y, z], 1)
        r = [-math.degrees(math.atan2(R[2, 1], R[2, 2])), -math.degrees(math.asin(max(-1, min(1, R[2, 0])))), -math.degrees(math.atan2(R[1, 0], R[0, 0]))]
        self.add(bone, [c[k] - size[k] / 2 for k in range(3)], size, art, 0, r, c)
    def save(self, stem, kit=False): super().save(stem, kit); self.glow.save(stem + "_glow.png")

def skin():
    """the shipped skin stays; only the face, the chest fur, the claws' roots and the light change"""
    s = Skin(M); s.img = Image.open(OLD).convert("RGBA"); lit = []
    for y in range(3, 7):                                                             # the face: pale fur, a dark mask that runs from the eye to the ear, burning eyes
        for x in range(8): s.px("head", "front", x, y, ("h", (2, 3, 3, 4, 4, 3, 3, 2)[x] - (y > 5)))
    s.eyes("#1c78c8", "#58e8ff", "#1d2b48", white="#f2feff", shadow="#b4f4ff")
    for x in (0, 7): s.px("head", "front", x, 3, "#1d2b48"); s.px("head", "front", x, 4, ("v", 0)); s.px("head", "front", x, 5, ("v", 1))
    for f, xs in (("right", (7, 6, 5)), ("left", (0, 1, 2))):
        for k, x in enumerate(xs): s.px("head", f, x, 3 - k // 2, ("v", k)); s.px("head", f, x, 4 - k // 2, ("v", 1 + k))
    for x in range(8):
        s.px("head", "front", x, 3, None, True); s.px("head", "front", x, 4, None, True)
    lit += [("head", "front", x, y) for x in (1, 2, 5, 6) for y in (4, 5)]
    chest = ["33422433", "34344343", "24433442", "13311331", "32133123", "33322333", "13311331", "33322333", "23211232", "13311331"]         # collarbone, two pecs of layered fur, belly, each strand by hand
    for y, r in enumerate(chest):
        for x, v in enumerate(r):
            if s.img.getpixel((20 + x, 20 + y))[:3] not in ((74, 216, 255), (88, 232, 255)): s.px("body", "front", x, y, ("h", int(v)))
    for y, r in enumerate(["32233223", "23344332", "34433443", "23322332", "34211243", "23322332", "34211243", "23322332", "33211233"]):
        for x, v in enumerate(r): s.px("body", "back", x, y, ("h", int(v)))
    for p in ("arm_r", "arm_l"):                                                      # the fur breaks over the navy fur of the forearm in teeth
        for f in ("right", "front", "left", "back"):
            for x in range(4): s.px(p, f, x, 7, ("n", 4 if (x + len(f)) % 2 else 3))
    px = s.img.load()
    for p in ("body", "arm_r", "arm_l", "leg_r", "leg_l"):
        for f in ("right", "front", "left", "back"):
            for o in (0, 1):
                a, b, w, h = s.rect(p, f, bool(o)); lit += [(p, f, x, y, bool(o)) for x in range(w) for y in range(h) if px[a + x, b + y][3] and px[a + x, b + y][:3] in ((74, 216, 255), (88, 232, 255))]
    g = Image.new("RGBA", (64, 64))
    for q in lit: a, b, *_ = s.rect(q[0], q[1], len(q) > 4 and q[4]); at = (a + q[2], b + q[3]); g.putpixel(at, px[at])
    s.save(os.path.join(OUT, "fenrir.png")); g.save(os.path.join(OUT, "fenrir_glow.png")); return len(lit)

def parts():
    a = Pieces(); H = "armorHead"
    # muzzle, open jaw
    teeth = {"front": grid("F..F", "f..f"), "right": grid("F", "f"), "left": grid("F", "f"), "back": grid("s..s", "F..F")}
    a.add(H, (-2, 25, -8), (4, 2, 4), {"*": fur(2, along="z"), "front": grid("mHHm", "vVVv"), "right": grid("hhHm", "xVmh"), "left": grid("mHhh", "hmVx"), "bottom": lambda *q: ("p", 0)})
    a.add(H, (-1, 26.6, -7.4), (2, 1, 4), fur(1, along="z", lift=1), 0, (-9, 0, 0), (0, 26.6, -7.4)); a.add(H, (-1, 26.1, -8.7), (2, 1, 1), {"*": flat("i"), "top": lambda i, *q: ("i", 3)}, .1)
    a.add(H, (-2, 23.4, -8), (4, 2, 1), teeth, -.05)
    a.add(H, (-1.5, 23.3, -7.4), (3, 1, 4), {"*": fur(3, "v", along="z", lift=1), "top": lambda i, j, w, h, f: ("p", 1 if i == 1 else 0) if j < 3 else ("p", 2 if i == 1 else 1), "front": grid("mhm")}, 0, (26, 0, 0), (0, 24.4, -3.6)); a.add(H, (-1.5, 24.3, -7.4), (3, 1, 3), {"front": grid("f.f"), "right": grid("s.f"), "left": grid("f.s")}, -.05, (26, 0, 0), (0, 24.4, -3.6))
    a.both(H, (-4.3, 28.2, -4.9), (4, 1, 1), {"*": fur(1, "v", lift=-1), "front": lambda i, j, w, h, f: ("v", (1, 0, 1, 2)[i])}, .05, (0, 0, 15))        # heavy brows, drawn down to the nose
    def ear(s): r = ("VHhh", "Vqph", "Vqpm", "Vrqm"); r = r if s < 0 else tuple(q[::-1] for q in r); return {"*": fur(2), "front": grid(*r)}
    ear.__name__ = "sided"; tip = lambda s: {"*": fur(4), "front": grid(*(("Hh", "Vp", "Vq") if s < 0 else ("hH", "pV", "qV")))}; tip.__name__ = "sided"
    a.both(H, (-5, 31.4, -1), (4, 4, 2), ear, 0, (14, -18, -24), (-3, 31.4, 0)); a.both(H, (-4.6, 35.2, -.7), (2, 3, 1), tip, 0, (14, -18, -24), (-3, 31.4, 0))
    # mane: hackles over the skull, then a wheel of locks round the face, all pointing back and out
    for x, y, z, sz, r in ((-2.2, 32.6, -4.5, (4, 4, 1), (-7, 0, 13)), (2.0, 32.9, -4.6, (4, 4, 1), (-9, 0, -11)), (0, 32.7, -4.2, (6, 8, 2), (97, 0, 0)), (0, 33.2, -.6, (5, 9, 3), (100, 0, 0)), (0, 31.8, 3.0, (6, 10, 3), (74, 0, 3)), (0, 28.8, 4.0, (7, 10, 3), (46, 0, -2)), (0, 25.8, 4.0, (6, 9, 3), (24, 0, 2))): a.hang(H, (x, y, z), sz, marked(spike(int(x * 3) + 9), 3 if x < 0 else 0) if z < -4.3 else spike(int(x * 3) + 9), r)
    for y, z, sz, rx, rz in ((31.8, 1.4, (3, 8, 4), 40, 84), (29.8, -.6, (3, 7, 3), 26, 58), (27.0, -1.8, (3, 6, 3), 12, 36), (30.2, 3.4, (4, 10, 3), 58, 40)):
        for s in (-1, 1): a.hang(H, (s * 3.5, y, z), sz, spike(int(y) + s), (rx, 0, -s * rz))
    for x, z, sz, r in ((-3.0, -2.6, (4, 5, 2), (-12, 0, 16)), (3.0, -2.6, (4, 5, 2), (-12, 0, -18)), (0, -2.9, (5, 7, 2), (-8, 0, 0))): a.hang(H, (x, 24.4, z), sz, spike(int(x) + 6), r)      # throat and chest ruff (rides on the head, as the shipped ruff does)
    head = a.n
    # tail: a plume that rises behind him in one smooth curve and tips over at the end
    pts = [(12.2, 2.4), (10.4, 4.8), (9.6, 7.9), (10.2, 11.3), (12.4, 14.2), (15.6, 16.2), (19.2, 16.8), (22.2, 15.9), (24.4, 14.2)]; wide = (3, 5, 6, 7, 7, 6, 5, 3)
    for k, w in enumerate(wide):
        (y0, z0), (y1, z1) = pts[k], pts[k + 1]; n = round(math.hypot(y1 - y0, z1 - z0) + 1.6); cy, cz = (y0 + y1) / 2, (z0 + z1) / 2; ang = math.degrees(math.atan2(y1 - y0, z1 - z0))
        a.add("armorBody", (-w / 2, cy - w / 2, cz - n / 2), (w, w, n), fur(k * 3 + 1, "v" if k == 7 else "h", "z", (-1, 0, 0, 0, 0, 0, 0, 1)[k]), 0, (-ang, 0, (0, 4, -4, 4, -4, 4, -4, 4)[k]), (0, cy, cz))
    for x, y, z, r in ((-2.6, 12.0, 15.6, (130, 0, 24)), (2.6, 16.6, 18.0, (160, 0, -24))): a.hang("armorBody", (x, y, z), (3, 6, 2), spike(int(y)), r)
    # paws and claws
    claw = {"front": grid("K.K.K", "I.I.I", "s.s.s"), "back": grid("K.K.K", "k.k.k", "I.I.I"), "right": grid("K", "I", "s"), "left": grid("K", "I", "s")}
    a.both("armorRightArm", (-8, 11.7, -2), (4, 3, 4), fur(2, "n"), .5); a.both("armorRightArm", (-8.5, 9.2, -2.8), (5, 3, 1), claw, 0, (-10, 0, 0))
    toe = {"*": fur(3, "n"), "top": fur(3, "n", lift=1), "front": grid("nbnbn", "KfKfK")}
    for s, n in (("Right", -4.6), ("Left", -.4)): a.add(f"armor{s}Leg", (n, 0, -4), (5, 2, 6), toe, .06 if s == "Right" else .12); a.hang(f"armor{s}Leg", (n + 2.5, 9.0, 2.0), (4, 5, 2), spike(4 if s == "Right" else 6), (24, 0, 0))
    a.save(os.path.join(OUT, "fenrir_parts"), kit=False)
    # the mod's loader reads x_head / x_body or armor*; the parts file may use either, the shipped names are kept for head and body
    p = os.path.join(OUT, "fenrir_parts.geo.json"); t = open(p).read().replace('"armorHead"', '"x_head"').replace('"armorBody"', '"x_body"'); open(p, "w").write(t)
    print("parts", a.n, "(head", head, ")"); return a

def armour():
    a = Pieces(); R, L, B = "armorRightArm", "armorLeftArm", "armorBody"
    # the broken crescent collar: two halves, a splinter in the gap, the back piece
    a.add(B, (-5.4, 20.6, -4.9), (5, 3, 1), {"*": flat("g", 1), "front": grid("GWGg.", "gGGge", ".dgge"), "back": flat("g", lift=-1)}, .05, (0, 10, -16)); a.add(B, (.8, 20.2, -4.9), (5, 3, 1), {"*": flat("g", 2), "front": grid(".gGWG", "egGGg", "egdg."), "back": flat("g", lift=-1)}, .05, (0, -10, 16))
    a.add(B, (-.6, 18.0, -4.7), (1, 2, 1), {"*": flat("g", lift=1), "front": grid("W", "e")}, 0, (0, 0, 24)); a.add(B, (-4.5, 21.6, 2.4), (9, 2, 1), {"*": flat("g"), "back": grid("gGGGWGGGg", "dggggGggd")}, .2)
    # Gleipnir: snapped at the left shoulder, it hangs in the air behind him and never lands
    c = [(6.4, 24.4, 3.0), (9.0, 27.2, 5.4), (12.8, 28.4, 7.4), (16.6, 26.6, 8.8), (18.8, 22.8, 9.2)]
    for k, q in enumerate(c): d = np.subtract(c[min(k + 1, 4)], c[max(k - 1, 0)]); a.link(B, q, d, 90 * (k % 2) + 10)
    a.link(B, (20.0, 17.4, 8.2), (.4, -1, -.3), 25, OPEN)
    # belt with the cyan buckle, a short end of chain on the left hip
    a.add(B, (-4, 11.4, -2), (8, 2, 4), {"*": lambda i, j, w, h, f: ("g", 3 - i % 2) if j == 0 else ("i", 2 + (i % 3 == 0)), "top": None, "bottom": None}, .5); a.add(B, (-1.5, 11, -3.4), (3, 3, 1), {"*": flat("g"), "front": grid("Wee", "eEe", "eeg")}, .1, (0, 0, 45))
    a.link(B, (2.9, 9.4, -3.1), (0, 1, 0), 8); a.link(B, (3.1, 6.0, -3.3), (.1, 1, -.1), 80)
    # shoulders: gold over black iron
    rows = ("GGWWGG", "gGggGg", "Dddddd"); a.both(R, (-9.3, 20.6, -3), (5, 3, 6), {"*": flat("g", 2), "right": grid(*rows), "left": grid(*[q[::-1] for q in rows]), "front": grid("GWWGG", "ggGgg", "dddDD"), "back": grid("GGWGG", "ggGgg", "DDddd")}, .08, (0, 0, 13), (-6, 22, 0))
    a.both(R, (-8.9, 18.7, -2.5), (4, 3, 5), {"*": flat("i", 1), "bottom": None}, .05, (0, 0, 7), (-6, 22, 0))
    # wrists: black irons, gold rims, one lamp of cold light, two links of the torn chain
    a.both(R, (-8, 14.6, -2), (4, 4, 4), {"*": lambda i, j, w, h, f: ("g", (4, 3, 3, 2)[i % 4]) if j == 0 else (("i", 3) if (i, j) in ((1, 1), (1, 3)) else ("i", 1 + (i in (1, 2)))), "top": None, "bottom": None}, .75)
    for b, s in ((R, -1), (L, 1)): a.link(b, (s * 9.2, 13.6, .6), (0, 1, 0), 78); a.link(b, (s * 9.5, 10.2, .9), (s * .15, -1, .1), 10, OPEN if s < 0 else LINK)
    # shins: black irons with the cyan stone, gold cuffs, chain ends on the right ankle
    a.both("armorRightLeg", (-4, 5.4, -2), (4, 3, 4), {"*": flat("i", 2, ("g", (0,))), "front": grid("gGGg", "IeEI", "kiik")}, .45); a.both("armorRightLeg", (-4, 2.2, -2), (4, 2, 4), {"*": grid("GWGG", "ggGg")}, .5)
    a.link("armorRightLeg", (-5.2, 2.6, .2), (0, 1, 0), 80, {"front": grid("GG", "G.", "gd"), "back": grid("GG", ".G", "dg"), "*": flat("g")}, (2, 3, 1))
    a.save(os.path.join(OUT, "fenrir_armour")); print("armour", a.n); return a

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); n = skin(); p, q = parts(), armour(); print("skin: lit pixels", n, "| cubes", p.n + q.n); assert p.n + q.n <= 80, "over the SUR limit"
    solid, lit = (sum(sum(v > 25 for v in im.getchannel("A").tobytes()) for im in ims) for ims in ((p.img, q.img), (p.glow, q.glow))); print(f"glow: {lit} of {solid} texels = {lit / solid:.1%}"); assert lit / solid < .05
