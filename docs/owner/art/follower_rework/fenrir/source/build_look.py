"""Fenrir: refined skin 64x64 (the shipped one, retouched) + body parts (wolf head, mane, paws; the tail alone on x_body, because the game sways that whole group) + armour (Gleipnir: collar, chain, shackles, irons).
PREVIEW ONLY; reads the shipped skin, writes ../model/. Needs pillow, numpy. Script-made (npc_skin_guide/tools/skin_kit.py), NOT made in Blockbench or Blender. One texel = one model unit, no noise."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); ROOT = os.path.join(HERE, *[".."] * 6)
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from skin_kit import *
from mane_kit import tuft, pair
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
def spike(seed=0, m="h", lift=0, tip=3, width=4):
    """only for locks 1 px thick: the last rows narrow to a point. The narrow sides and the bottom are cut in the same rows, so no pixel is left hanging in the air"""
    base = fur(seed, m, lift=lift); mid = (width - 1) / 2 + ((seed % 3) - 1) * .5; gone = lambda x, left: left <= tip and abs(x - mid) > left * (width / 2) / (tip + 1) + .1        # left = rows to the end
    def f(i, j, w, h, face):
        x, left = {"front": (i, h - j), "back": (w - 1 - i, h - j), "right": (0, h - j), "left": (width - 1, h - j), "bottom": (i, 1), "top": (i, 99)}[face]
        if gone(x, left): return None
        return ("v", 3 - (h - j < 2)) if face in ("front", "back") and h - j <= 2 else base(i, j, w, h, face)
    return f
def lock(seed=0, under="front", tone=0, root=("v", 0)):
    """a thick lock with a full, blunt end: violet at the root, near-white only at the outer end. `under` = the face that looks down: it stays in the violet shade"""
    band = [("v", 0), ("v", 1), ("v", 2), ("v", 3), ("h", 2), ("h", 3), ("h", 3), ("h", 4)]
    def f(i, j, w, h, face):
        if face == "top": return root
        if face == "bottom": return ("h", 3 - (j == 0))
        k = (i * 3 + seed) % 5; r = (j + .5) / h * 7.6 + (0, -.9, .5, -.4, .8)[k] + tone; c = band[max(0, min(7, int(r)))]
        if face == under: return "v", max(0, min(2, int(r) // 2 - 1))
        return c if face in ("front", "back") else (c[0], max(0, c[1] - 1))
    return f
def plume(first=False, tip=False):
    """one piece of the tail: strands that run on from piece to piece, violet only underneath and in the hidden root, so no step shows as a bright or black slit"""
    def f(i, j, w, h, face):
        if face == "front": return "v", 3
        if face == "back": return "h", 3
        t, c = {"right": (w - 1 - i, j), "left": (i, j), "top": (h - 1 - j, i), "bottom": (h - 1 - j, i)}[face]; n = h if face in ("right", "left") else w; e = min(c, n - 1 - c)
        if face == "bottom": return ("v", 3 + (c + t // 3) % 2)
        if tip: return "h", 3 + (c % 2 == 0)
        if face == "top": return ("h", 2) if e == 0 else ("h", (2, 4, 3)[(c + t // 3) % 3])
        return ("v", 4) if c == n - 1 or first and t < 1 else ("h", (4, 3, 4, 2, 3, 4)[(c + (t > 4)) % 6])
    return f
def marked(f, col): return lambda i, j, w, h, face: ("v", 4 - j) if face == "front" and i == col and j in (1, 2) else f(i, j, w, h, face)      # the shipped dark mark on the forehead
def flat(m, seed=0, trim=None, lift=0):
    def f(i, j, w, h, face):
        if trim and j in trim[1] and face not in ("top", "bottom"): return trim[0], 3 - (i % 4 == 3)
        v = 2 + (w > 3 and i in (w // 2, (w - 1) // 2)) - (w > 3 and i in (0, w - 1)) + (j == 0) - (j == h - 1)
        return m, max(0, min(4, v + lift))
    return f
KEY = {".": None, "g": ("g", 2), "G": ("g", 3), "W": ("g", 4), "d": ("g", 1), "D": ("g", 0), "i": ("i", 2), "I": ("i", 3), "k": ("i", 1), "K": ("i", 0), "e": ("e", 2), "E": ("e", 4), "f": ("f", 4), "F": ("f", 2), "s": ("f", 0),
       "p": ("p", 2), "q": ("p", 1), "r": ("p", 0), "h": ("h", 3), "H": ("h", 4), "m": ("h", 2), "v": ("v", 2), "V": ("v", 1), "x": ("v", 0), "n": ("n", 2), "N": ("n", 1), "b": ("n", 4)}
grid = lambda *rows: lambda i, j, w, h, face: KEY[rows[j % len(rows)][i % len(rows[0])]]
LINK = {"front": grid("dgd", "d.D", "d.D", "D.D", "DdD"), "back": grid("dgd", "D.d", "D.d", "D.D", "DdD"), "*": flat("g", lift=-1)}          # a real hollow link, seen from both sides; the two darkest steps of the gold
OPEN = {"front": grid("dgd", "d.D", "d..", "D..", "ge."), "back": grid("dgd", "D.d", "..d", "..D", ".eg"), "right": flat("g", lift=-1), "top": flat("g", lift=-1), "left": grid("d", "D", ".", ".", "."), "bottom": grid("ge.")}       # the link that broke: one side torn away, one hot end on the metal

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
    def link(self, bone, c, along, roll, art=LINK, size=(3, 5, 1), inf=0):
        """one chain link centred at c, its long side turned to `along`, rolled about it"""
        y = np.array(along, float); y /= np.linalg.norm(y); x = np.cross(y, (0, 0, 1.)); x = x / np.linalg.norm(x) if np.linalg.norm(x) > .1 else np.array((1., 0, 0)); z = np.cross(x, y); a = math.radians(roll)
        x, z = x * math.cos(a) + z * math.sin(a), z * math.cos(a) - x * math.sin(a); R = np.stack([x, y, z], 1)
        r = [-math.degrees(math.atan2(R[2, 1], R[2, 2])), -math.degrees(math.asin(max(-1, min(1, R[2, 0])))), -math.degrees(math.atan2(R[1, 0], R[0, 0]))]
        self.add(bone, [c[k] - size[k] / 2 for k in range(3)], size, art, inf, r, c)
    def save(self, stem, kit=False): super().save(stem, kit); self.glow.save(stem + "_glow.png")

def skin():
    """the shipped skin stays; only the face, the chest fur, the claws' roots and the light change"""
    s = Skin(M); s.img = Image.open(OLD).convert("RGBA"); lit = []
    s.cap("head", "top", ["nnnnnnnn"] * 8)
    for y in range(8):
        for x in range(8): s.px("head", "top", x, y, None, True)
    for f in ("right", "left", "back"):
        for y in range(8):
            for x in range(8): s.px("head", f, x, y, ("v", (1, 0, 1, 2)[(x * 3 + y // 3) % 4]) if y < 5 else ("h", (2, 1, 3, 2)[(x + y) % 4])); s.px("head", f, x, y, None, True)
    # the wolf's mask: a dark peak runs down the forehead to the ridge of the nose, the lids are black, brow spots and cheeks white
    for y, r in enumerate(("nvNNNNvn", "vmvNNvmv", "mHmnnmHm", "KnKnnKnK", "K..vv..K", "K..mm..K", "mhHhhHhm", "hHHhhHHh")):
        for x, c in enumerate(r):
            if c != ".": s.px("head", "front", x, y, KEY[c])
            s.px("head", "front", x, y, None, True)
    for x0, x1, x2 in ((1, 2, 1), (6, 5, -1)): s.px("head", "front", x0, 4, "#f2feff"); s.px("head", "front", x1, 4, "#58e8ff"); s.px("head", "front", x0, 5, "#0c1018"); s.px("head", "front", x1, 5, "#3ab4f0")
    for f in ("right", "left", "back"):
        for x in range(0, 8, 2): s.px("head", f, x, 7, ("v", 3), True); s.px("head", f, x, 6, ("v", 2), True); s.px("head", f, x + 1, 7, ("h", 3), True)
    lit += [("head", "front", x, y) for x, y in ((1, 4), (2, 4), (2, 5), (5, 4), (6, 4), (5, 5))]
    for x, y in ((2, 1), (5, 1), (2, 2), (5, 2)): s.px("body", "front", x, y, ("h", 4))                                  # the cold marks: moved 1 px out, so jaw and collar leave them free
    for x, y in ((1, 1), (6, 1), (1, 2), (6, 2)): s.px("body", "front", x, y, "#58e8ff")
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
    MANE = [("n", 2), ("v", 0), ("v", 0), ("v", 1), ("v", 2), ("h", 1), ("h", 2), ("h", 3), ("h", 4)]; WHITE = [("v", 3), ("h", 3), ("h", 4), ("h", 4), ("h", 4)]; dark = fur(2, "v", lift=-2)
    # 0-6 the long muzzle under the eyes: dark ridge, white lips, black nose, bared fangs; 5-6 the jaw, wide open
    a.add(H, (-2, 24.4, -8.4), (4, 2, 5), {"*": fur(2, along="z"), "front": grid("hhhh", "HmmH"), "right": grid("mhhhH", "mhhHH"), "left": grid("Hhhhm", "HHhhm"), "bottom": lambda *q: ("p", 0)})
    a.add(H, (-1, 25.8, -8.2), (2, 1, 6), {"*": fur(1, "v", along="z", lift=-1), "top": lambda i, j, w, h, f: ("n", 2) if j < 3 else ("v", 1)}, .06, (-13, 0, 0), (0, 25.8, -8.2)); a.add(H, (-1, 25.4, -9.2), (2, 1, 1), {"*": flat("i", lift=-1), "top": lambda i, *q: ("i", 3)}, .14)
    a.add(H, (-2, 22.4, -8.4), (4, 2, 1), {"front": grid("fxxf", "f..f"), "right": grid("f", "f"), "left": grid("f", "f"), "back": grid("sFFs", "f..f")}, -.04)
    a.add(H, (-1.5, 21.4, -4.9), (3, 3, 1), {"front": grid("rrr", "xxx", "xxx"), "right": grid("x"), "left": grid("x"), "bottom": grid("xxx")}, .02)
    jaw = dict(rot=(32, 0, 0), pivot=(0, 23.8, -4.2)); a.add(H, (-1.5, 22.6, -8.2), (3, 1, 4), {"*": fur(3, "h", along="z", lift=-1), "top": lambda i, j, w, h, f: ("p", 2 if i == 1 and j else 0), "front": grid("hHh")}, 0, **jaw); a.add(H, (-1.5, 23.6, -8.2), (3, 1, 3), {"front": grid("f.f"), "right": grid("s.f"), "left": grid("f.s")}, -.04, **jaw)
    a.both(H, (-4.4, 28.6, -5.1), (4, 1, 2), {"*": dark, "front": lambda i, j, w, h, f: ("n", (2, 1, 1, 2)[i])}, .1, (0, 0, 20))      # 7-8 heavy brows, drawn down to the ridge
    for w, y, d, rows in ((4, 31.2, 2, ("Nqqn", "nqqn")), (3, 33.1, 2, ("nqn", "npn")), (2, 35.0, 1, ("nn",)), (1, 35.8, 1, ("n",))):       # 9-16 ears: broad foot, sharp tip, dark back
        a.both(H, (-2.9 - w / 2, y, -1.6 - d / 2), (w, len(rows), d), {"*": fur(3, "n", lift=-1), "front": grid(*rows)}, .1 if w > 2 else 0, (6, -18, -17), (-2.9, 31.4, 0))
    # 17-28 cheek fur: white, grows on the side of the head behind the eye line and sweeps back; from the front it only shows beside the face. All fur is solid blocks that narrow step by step to a tip of one pixel, nothing is a thin blade
    L4, L3, S3 = ((5, 4, 3), (4, 3, 3), (3, 3, 2), (2, 2, 2), (1, 2, 1)), ((4, 4, 3), (3, 3, 2), (2, 3, 2), (1, 2, 1)), ((3, 4, 2), (2, 3, 2), (1, 2, 1)); C = dict(bend=(0, -.1, .12), solid=True)
    pair(a, H, (4.0, 27.3, -1.9), (.5, .02, 1), (1, .1, -.5), ((4, 3, 2), (3, 3, 2), (2, 3, 2), (1, 2, 1)), WHITE, 1, **C); pair(a, H, (3.9, 25.9, -2.2), (.55, .02, 1), (1, .1, -.5), ((4, 3, 2), (3, 3, 2), (2, 3, 2), (1, 2, 1)), WHITE, 3, **C)
    # the collar of the mane: it stands behind the ears and the cheeks like a wheel; then crown, back and nape, each row lies like shingles on the roots of the next and falls back and down
    ring = a.n; C = dict(bend=(0, -.1, .14), solid=True)
    pair(a, H, (2.4, 30.4, 1.6), (.75, 1, .3), (.2, .3, -1), L3, MANE, 1, **C); pair(a, H, (3.0, 29.6, 1.4), (1, .5, .25), (.2, .2, -1), L4, MANE, 2, **C); pair(a, H, (3.0, 27.6, 1.5), (1, .02, .28), (.2, .1, -1), L4, MANE, 3, **C); pair(a, H, (3.0, 26.9, 1.4), (1, -.04, .3), (.2, 0, -1), L3, MANE, 4, **C)
    C = dict(bend=(0, -.42, 0), solid=True)
    crown = a.n; tuft(a, H, (0, 31.6, .2), (0, .55, 1), (0, 1, -.4), L4, MANE, 0, **C); pair(a, H, (2.2, 30.8, 1.4), (.4, .45, 1), (.25, 1, -.2), L4, MANE, 2, **C)
    side = a.n; pair(a, H, (1.5, 29.4, 2.8), (.18, -.05, 1), (.1, 1, .3), L4, MANE, 1, **C); pair(a, H, (3.2, 28.2, 2.4), (.62, -.12, 1), (.5, 1, .2), L4, MANE, 3, **C)
    nape = a.n; tuft(a, H, (0, 27.6, 3.2), (0, -.45, 1), (0, 1, .6), L4, MANE, 1, **C); pair(a, H, (2.4, 26.6, 3.0), (.34, -.6, .9), (.2, .8, .8), L3, MANE, 4, **C)
    low = a.n; pair(a, H, (1.1, 25.4, 3.4), (.12, -1, .55), (0, .5, 1), S3, MANE, 2, **C)
    print("groups: ring", ring, "crown", crown, "side", side, "nape", nape, "low", low, "end", a.n)
    head = a.n
    # tail: one plume of nine pieces, back and up in one curve. At most 1 px between the widths of neighbours, they reach 2 px into each other and their shells differ by 0.1, so no end face shows as a step
    y, z = 12.8, 1.4; wide = (3, 4, 5, 6, 6, 5, 4, 3, 2)
    for k, w in enumerate(wide):
        g = math.radians((-24, -17, -8, 2, 12, 22, 31, 39, 46)[k]); u = np.array((math.sin(g), math.cos(g))); p = np.array((y, z)); y, z = p + u * 2.4
        n = 5 if k else 4; cy, cz = p + u * (1.2 + (.1 if k else .5)); a.add("armorBody", (-w / 2, cy - w / 2, cz - n / 2), (w, w, n), plume(not k, k == 8), .1 * (1 - k % 2), (-math.degrees(g), 0, 0), (0, cy, cz))
    # paws (the gold claws are in the armour file, as shipped)
    a.both("armorRightArm", (-8, 11.7, -2), (4, 3, 4), fur(2, "n"), .5)
    toe = {"*": fur(3, "n"), "top": fur(3, "n", lift=1), "front": grid("nbnbn", "KfKfK")}
    for s, n in (("Right", -4.6), ("Left", -.4)): a.add(f"armor{s}Leg", (n, 0, -4), (5, 2, 6), toe, .06 if s == "Right" else .12)
    a.save(os.path.join(OUT, "fenrir_parts"), kit=False)
    # the mod's loader reads x_head / x_body or armor*; the parts file may use either, the shipped names are kept for head and body
    p = os.path.join(OUT, "fenrir_parts.geo.json"); t = open(p).read().replace('"armorHead"', '"x_head"').replace('"armorBody"', '"x_body"'); open(p, "w").write(t)
    print("parts", a.n, "(head", head, ")"); return a

def armour():
    """bright gold only on the broken collar and the claws; plates in the middle steps, cuffs, rims and chains in the two darkest"""
    a = Pieces(); R, L, B = "armorRightArm", "armorLeftArm", "armorBody"
    # the broken crescent collar: two halves that slope down to the gap (the cold marks of the chest show between them), a splinter in the gap, the back piece
    a.add(B, (-6.7, 17.8, -4.3), (5, 3, 1), {"*": flat("g"), "front": grid("GWGg.", "gGGge", "Ddgd."), "back": flat("g", lift=-1)}, .05, (0, 10, 30)); a.add(B, (1.8, 17.6, -4.3), (5, 3, 1), {"*": flat("g"), "front": grid(".gGWG", "egGGg", ".dgdD"), "back": flat("g", lift=-1)}, .05, (0, -10, -30))
    a.add(B, (-.5, 15.4, -3.6), (1, 2, 1), {"*": flat("g", lift=1), "front": grid("W", "e")}, 0, (0, 0, 24)); a.add(B, (-4.5, 20.6, 2.4), (9, 2, 1), {"*": flat("g"), "back": grid("gGGGWGGGg", "dggggGggd")}, .2)
    def chain(bone, x, y, z, n, last=LINK, first=1, dark=0):
        """n links straight down, 3 px apart and turned 90 degrees in turn: each end bar lies in the hole of its neighbour. y = top of the first link"""
        for k in range(n): a.link(bone, (x, y - 2.5 - 3 * k, z), (0, 1, 0), 90 * ((k + first) % 2), last if k == n - 1 else LINK, inf=-.06)
    ring = {"*": grid("dd", "Dd")}
    # Gleipnir: a ring on the back corner of the left shoulder plate, the torn chain hangs straight down behind and outside the arm and moves with it
    a.add(L, (8.2, 19.9, 3.0), (3, 1, 2), {"*": flat("g", lift=-1), "top": grid("ggg", "g.g"), "bottom": grid("ddd", "d.d")}, .05); chain(L, 9.7, 20.9, 4.4, 5, OPEN)
    # belt with the cyan buckle, a short end of chain on the left hip
    a.add(B, (-4, 11.4, -2), (8, 2, 4), {"*": lambda i, j, w, h, f: ("g", 1) if j and i % 3 == 1 else ("i", 2 - j), "top": None, "bottom": None}, .5); a.add(B, (-1, 11.4, -3.2), (2, 2, 1), {"*": flat("g", lift=-1), "front": lambda i, j, *q: ("e", (2, 1, 1, 0)[i + 2 * j])}, 0, (0, 0, 45))
    a.add(B, (1.9, 11.0, -3.4), (2, 1, 1), flat("g", lift=-1), .1); chain(B, 2.9, 11.6, -3.4, 2)
    # shoulders: one gold plate each; the white fur of the arm shows above and below it, with the gold ring and the cold marks of the shipped skin
    rows = ("dgGGgd", "dgggdd", "DdDDdD"); a.both(R, (-9.3, 19.9, -3), (5, 3, 6), {"*": flat("g"), "right": grid(*rows), "left": grid(*[q[::-1] for q in rows]), "front": grid("gGggd", "dggdd", "DddDD"), "back": grid("dggGg", "ddggd", "DDddD"), "bottom": lambda *q: ("g", 0)}, .08, (0, 0, 13), (-6, 22, 0))
    # wrists: black irons, dark gold rims, one lamp of cold light, a staple and two links of the torn chain
    a.both(R, (-8, 13.2, -2), (4, 3, 4), {"*": lambda i, j, w, h, f: ("g", (1, 1, 2, 0)[i % 4]) if j == 0 else (("i", 3) if (i, j) in ((1, 1), (1, 3)) else ("i", 1 + (i in (1, 2)))), "top": None, "bottom": None}, .65)
    for b, s in ((R, -1), (L, 1)): a.add(b, (9.0 * s - (1 if s < 0 else 0), 13.4, -.4), (1, 1, 1), flat("g", lift=-1), .15); chain(b, s * 9.4, 14.5, .1, 2, OPEN if s < 0 else LINK, 1)
    # claws: bright gold, as shipped. On the right hand the middle one starts under the haft of the Brokenbond (haft: x -6, y 11.5 to 12.5), so it does not cut through it
    side = {"right": grid("d", "g", "G"), "left": grid("d", "g", "G")}
    for b, s in ((R, -1), (L, 1)): m = "." if s < 0 else "g"; a.add(b, (-8.5 if s < 0 else 3.5, 9.2, -2.8), (5, 3, 1), {"front": grid(f"g.{m}.g", "G.G.G", "W.W.W"), "back": grid(f"D.{m}.D", "d.d.d", "g.g.g"), **side}, 0, (-10, 0, 0))
    # shins: black irons with the cyan stone, gold cuffs, chain ends on the right ankle
    a.both("armorRightLeg", (-4, 5.7, -2), (4, 3, 4), {"*": flat("i", 2, ("g", (0,))), "front": grid("dggd", "IeEI", "kiik")}, .45); a.both("armorRightLeg", (-4, 1.7, -2), (4, 2, 4), {"*": grid("dgdd", "DdDd")}, .5)
    a.link("armorRightLeg", (-5.0, 2.2, .2), (0, 1, 0), 90, {"front": grid("gg", "g.", "dd"), "back": grid("gg", ".g", "dd"), "*": flat("g", lift=-1)}, (2, 3, 1))
    a.save(os.path.join(OUT, "fenrir_armour")); print("armour", a.n); return a

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); n = skin(); p, q = parts(), armour(); print("skin: lit pixels", n, "| cubes", p.n + q.n); assert p.n + q.n <= 185, "more than the biggest look in the mod"
    solid, lit = (sum(sum(v > 25 for v in im.getchannel("A").tobytes()) for im in ims) for ims in ((p.img, q.img), (p.glow, q.glow))); print(f"glow: {lit} of {solid} texels = {lit / solid:.1%}"); assert lit / solid < .05
