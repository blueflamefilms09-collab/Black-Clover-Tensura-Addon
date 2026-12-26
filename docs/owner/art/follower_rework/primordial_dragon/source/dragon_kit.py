"""Colours, painters and the piece builder that both versions of the Primordial Dragon share. Script-made (on top of npc_skin_guide/tools/skin_kit.py), not made in Blockbench or Blender.
Space as in the guide: x- = the dragon's right, y up from the feet, z- = front, 1 unit = 1 skin pixel = 1 texel."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); MODEL = os.path.join(HERE, "..", "model"); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6))
sys.path[:0] = [os.path.join(ROOT, "npc_skin_guide", "tools")]
import numpy as np
from PIL import Image
from skin_kit import face_rects, hexrgb
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float)
unit = lambda v: V(v) / np.linalg.norm(v)

M = {"k": ["#0f0b18", "#1a1526", "#282038", "#3b3052", "#574a72"],        # black scales, violet in the light
     "g": ["#74400f", "#ad6c1a", "#dc9a30", "#fcc850", "#fff0ae"],        # gold of horns, claws and edges
     "c": ["#8c5a28", "#bd8940", "#dfb35e", "#f3d489", "#fff2c8"],        # belly plates, paler than the horns
     "o": ["#43306e", "#8d6fd0", "#e08fd2", "#7fe0ea", "#f7ecff"],        # mother-of-pearl: deep violet, lilac, pink, cyan, white
     "f": ["#f06a12", "#ff9a22", "#ffc84a", "#ffeb96", "#fffbe2"],        # the first fire: always on the glow mask
     "r": ["#2c0a14", "#5a1622", "#8e2c36", "#c4525a", "#e88a86"]}        # mouth

THIN = -.3                                                                  # blades: 1 unit thick on paper, 0.4 in the model, so their cut-out points read as one solid

def scales(seed=0, lift=0, gold=7):
    """staggered scales 4 wide and 3 high, a dark seam under each; now and then the tip of one is molten gold"""
    T = ((2, 3, 3, 2), (1, 2, 3, 1), (0, 1, 2, 0))
    def f(i, j, w, h, face):
        b = (j + seed) // 3; x = (i + 2 * (b % 2) + seed) % 4; y = (j + seed) % 3
        if gold and y == 1 and x == 2 and ((i + 2 * (b % 2)) // 4 * 5 + b * 3 + seed) % gold == 0: return "g", 2
        if y == 0 and x == 1 and (i // 4 * 3 + b * 5 + seed) % 6 == 0: return "o", b % 2                       # the pearl shimmer on black
        return "k", max(0, min(4, T[y][x] + lift))
    return f
def rim(base, rows=(-1,), m="g", lv=3):
    """a gold edge on the named rows of the four sides (negative = from below), a dark line above it"""
    def f(i, j, w, h, face):
        if face in ("top", "bottom"): return base(i, j, w, h, face)
        R = [r % h for r in rows]
        if j in R: return m, lv - ((i * 3 + j) % 5 == 0) - (i in (0, w - 1) and w > 3)
        return ("k", 0) if j + 1 in R else base(i, j, w, h, face)
    return f
def horn(a=0., b=1., pearl=False):
    """gold from the dark root (a = 0) to the hot tip (b = 1), a groove every third row; row 0 is the end that points away"""
    def f(i, j, w, h, face):
        t = a + (b - a) * (1 - (j + .5) / h) if face not in ("top", "bottom") else (b if face == "top" else a); lv = .7 + 3.1 * t + (.6 if i == 0 else -.5 if i == w - 1 else 0) - (.9 if face not in ("top", "bottom") and (j + int(a * 9)) % 3 == 2 and t < .85 else 0)
        if pearl and w > 1 and face in ("left", "right", "front", "back") and i == (j // 2) % max(1, w) and j % 4 < 2 and t > .3: return "o", 2 + (j // 4) % 2
        return "g", int(max(0, min(4, round(lv))))
    return f
def flat(m, lv): return lambda i, j, w, h, face: (m, max(0, min(4, lv + (face == "top") - (face == "bottom"))))
def blade(root=0, bend=0., seed=0, side="wide", hot=True):
    """a scale blade 1 unit thick, cut to a point: black root, gold edge, pearl in the middle. The narrow sides are cut in the same rows, so nothing hangs in the air. bend moves the tip to one side"""
    faces = ("front", "back") if side == "wide" else ("left", "right")
    def f(i, j, w, h, face, W=None):
        if face not in faces:
            if face == "bottom": return "k", 1
            if face == "top": return None
            return ("g", 3) if f(0 if face in ("right", "front") else f.w - 1, j, f.w, h, faces[0]) else None
        f.w = w; t = 1 - (j + .5) / h; x = i if face in ("front", "right") else w - 1 - i
        c = (w - 1) // 2 * (1 + bend * t ** 1.5) if t > .55 else (w - 1) / 2; half = w / 2 * (1 - t ** 1.3) + .5; d = abs(x - c)
        if d > half: return None
        if t < .3: return "k", 2 - (x + j) % 2
        if d > half - 1 or t > .8: return "g", 4 if hot and t > .7 else 3 if t > .4 else 2
        return "o", (1, 2, 3, 4)[int(x * .7 + j * .7 + seed) % 4] if t > .5 else (0, 1)[(x + j) % 2 == 0]
    f.w = 3
    return f
def claw(knuckle=2):
    """a curved claw 1 wide that hangs down, point forward: a black knuckle, dark gold root, hot tip. Seen from the side it is cut to a hook"""
    def f(i, j, w, h, face):
        t = (j + .5) / h; hook = lambda z: z == 0 or z == 1 and t < .72 or z >= 2 and t < .45
        c = lambda z: ("k", 3 - j - (z > 1)) if j < knuckle else ("g", max(0, min(4, int(.2 + 4.6 * t) - (z > 0) + (z == 0 and j == knuckle + 1))))
        if face == "front": return c(0)
        if face == "back": return c(2) if hook(w + 1) else None
        if face == "top": return "k", 3
        if face == "bottom": return ("g", 3) if j == h - 1 else None
        z = i if face == "left" else w - 1 - i
        return c(z) if hook(z) else None
    return f
def belly(i, j, w, h, face):
    """gold plates that lie over each other, 3 rows each, a light upper edge, a dark seam"""
    m = (w - 1) / 2; y = j % 3; return "c", (3, 2, 0)[y] + (y == 0 and abs(i - m) < w / 4) - (i in (0, w - 1) and y < 2)
def web(a, b, w, h, seed, dip=.30, holes=()):
    """wing skin between two fingers that start in the corner (0, 0): a, b = their tips in this piece's pixels (x right, y away from the wrist). Black at the wrist, pearl light towards the torn edge"""
    I = np.linalg.inv(np.array([a, b], float).T)
    def f(i, j, W, H, face):
        if face not in ("front", "back"): return None
        x, y = (i if face == "front" else w - 1 - i) + .5, h - j - .5; s, t = I @ (x, y)
        if s < -.02 or t < -.04 or s + t <= 0: return None
        q = min(1., max(0., t / (s + t))); tear = (0, .10, 0, .05, .16, .02, 0, .08, .20, .03)[int(q * 13 + seed) % 10]; k = (s + t) / (1.02 - dip * 4 * q * (1 - q) - tear * (4 * q * (1 - q)) ** .5)
        if k > 1: return None
        for hx, hy, r in holes:
            if (x - hx) ** 2 + (y - hy) ** 2 < r * r: return None
        step = 1 / max(6., math.hypot(*(np.array(a) * (1 - q) + np.array(b) * q)))
        if k > 1 - step * 1.1: return "g", 4 if (i + j) % 3 else 3
        if abs(q - .5) < .032 / max(.25, k) and k < .9: return "g", 1 if k < .5 else 2
        if k < .34: return "k", 1 + ((i + j) // 3) % 2
        if k < .52: return "k", 3 if (i + 2 * j) % 7 < 5 else 2
        if k < .66: return "o", 0
        n = ((i * 2 + j * 3) // 6 + seed) % 5                                                # slanting bands, 3 or 4 texels broad: the shimmer
        return "o", ((1, 1, 0, 1, 2), (2, 1, 3, 1, 2), (3, 2, 4, 2, 3))[min(2, int((k - .66) / .12))][n]
    return f

class Pieces:
    """bones with box-UV cubes and one texture + glow mask. add() sets one cube, seg() lays one from point to point, both=True also sets its mirror on the left (…_r becomes …_l) with the same texels"""
    def __init__(self, size=128): self.size, self.img, self.glow, self.row, self.bones, self.n, self.off = size, Image.new("RGBA", (size, size)), Image.new("RGBA", (size, size)), [0, 0, 0], {}, 0, V(0, 0, 0); self.mats = {k: [hexrgb(c) for c in v] for k, v in M.items()}
    def bone(self, name, pivot, parent=None, both=False):
        self.bones[name] = {"name": name, "pivot": [float(v) for v in pivot], **({"parent": parent} if parent else {}), "cubes": []}
        if both: self.bone(self.left(name), (-pivot[0], *pivot[1:]), self.left(parent) if parent else None)
    @staticmethod
    def left(n): return n[:-2] + "_l" if n.endswith("_r") else n.replace("Right", "Left") if "Right" in n else n
    def add(self, bone, o, size, art, inf=0, rot=None, pivot=None, both=False):
        w, h, d = size = [int(v) for v in size]; W, H = 2 * (w + d), h + d; x, y, r = self.row
        if x + W > self.size: x, y, r = 0, y + r, 0
        assert y + H <= self.size, f"sheet full at {bone}"; pivot = None if rot is None else V(pivot if pivot is not None else V(o) + V(size) / 2) + self.off; o = V(o) + self.off; self.row = [x + W, y, max(r, H)]; art = art if isinstance(art, dict) else {"*": art}
        for f, (a, b, fw, fh) in face_rects(x, y, size).items():
            fn = art.get(f, art.get("*"))
            for j in range(fh):
                for i in range(fw):
                    q = fn(i, j, fw, fh, f) if fn else None
                    if q is None: continue
                    c = (*self.mats[q[0]][max(0, min(4, int(q[1])))], 255); self.img.putpixel((a + i, b + j), c)
                    if q[0] == "f": self.glow.putpixel((a + i, b + j), c)
        R3 = lambda v: [round(float(e), 3) for e in v]; c = {"origin": R3(o), "size": size, "uv": [x, y], "inflate": inf}
        if rot is not None: c["rotation"], c["pivot"] = R3(rot), R3(pivot)
        self.bones[bone]["cubes"].append(c); self.n += 1
        if both:
            m = dict(c, origin=[round(-c["origin"][0] - w, 3), *c["origin"][1:]], mirror=True)
            if rot is not None: r = c["rotation"]; m["rotation"], m["pivot"] = [r[0], -r[1], -r[2]], [-c["pivot"][0], *c["pivot"][1:]]
            self.bones[self.left(bone)]["cubes"].append(m); self.n += 1
    def seg(self, bone, a, b, w, d, art, front=(0, 0, -1), inf=0, both=False, back=0., length=None):
        """a box from a to b (its row 0 is at b), `front` = where its front face looks, back = how far it starts before a"""
        a, b = V(a), V(b); y = unit(b - a); a = a - y * back; h = length or max(1, round(float(np.linalg.norm(b - a)))); z = V(front) - y * (V(front) @ y); z = -unit(z); x = np.cross(y, z)
        rot = [-math.degrees(math.atan2(y[2], z[2])), -math.degrees(math.asin(max(-1, min(1, x[2])))), -math.degrees(math.atan2(x[1], x[0]))]
        self.add(bone, a - (w / 2, 0, d / 2), (w, h, d), art, inf, rot, a, both); return x, y, z
    def web(self, bone, o, ta, tb, seed, both=True, dip=.3, holes=()):
        """the skin between the fingers o->ta and o->tb: one flat piece that lies exactly in their plane"""
        o, A, B = V(o), V(ta) - V(o), V(tb) - V(o); y = unit(A); s = B - y * (B @ y); w = int(math.ceil(np.linalg.norm(s))); s = unit(s); z = np.cross(s, y); z = z; h = int(math.ceil(max(A @ y, B @ y)))
        x = s; z = np.cross(x, y); rot = [-math.degrees(math.atan2(y[2], z[2])), -math.degrees(math.asin(max(-1, min(1, x[2])))), -math.degrees(math.atan2(x[1], x[0]))]
        self.add(bone, o, (w, h, 0), web((.0, A @ y), (B @ x, B @ y), w, h, seed, dip, holes), 0, rot, o, both)
    def save(self, name):
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": self.size, "texture_height": self.size, "visible_bounds_width": 5, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.5, 0]}, "bones": list(self.bones.values())}]},
                  open(os.path.join(MODEL, name + ".geo.json"), "w"), indent=1)
        self.img.save(os.path.join(MODEL, name + ".png")); self.glow.save(os.path.join(MODEL, name + "_glow.png")); a = np.asarray(self.img)[..., 3] > 0; print(f"{name}: {self.n} cubes, sheet {self.row[1] + self.row[2]}/{self.size}, glow {(np.asarray(self.glow)[..., 3] > 0).sum() / a.sum():.1%}")
