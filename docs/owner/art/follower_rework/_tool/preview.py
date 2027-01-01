"""Offline preview of one follower look and one 3D ability effect. Needs pillow + numpy. NOT the game: every sheet says so on its footer.

  python3 -B preview.py look   follower.json out.png          front, three-quarter, right side, back
  python3 -B preview.py effect effect.py out.png [follower.json]   3 moments, at dusk and in daylight, plus the peak quad count
  python3 -B preview.py test   out.png                        both, from examples/, and the self-check

World = Minecraft's: 1 unit = 1 block, y up, the follower stands at (0,0,0) and looks along +z; its RIGHT hand is at -x. An effect file is a python module:
  DURATION = 40; MOMENTS = (6, 18, 32); SIZE = 5 (blocks seen across); CENTER = (0, 1.4, 0); YAW = -30        (all but the first two optional)
  def pose(t): return {"arm_r": [100, 0, 0]}                 (optional: degrees [forward, outward, twist] per limb)
  def effect(m, t): m.box(...); m.ball(...); m.glow(...)      (t = age in ticks, fractions allowed; m = Fx below)
Fx draws as OrderMesh does in the game: unlit colours with a fixed sun shade, faces that look away dropped, painter's order (no depth of its own, only against the body), then the additive halos of VfxBloom.
That is the only bloom the mod has, so it is the only bloom drawn here."""
import importlib.util, json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 5))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import skin_render as sr

V = lambda *a: np.array(a[0] if len(a) == 1 else a, float)
unit = lambda v: V(v) / (np.linalg.norm(v) or 1)
MAX_QUADS = 400                                               # OrderMesh.MAX_QUADS: the game silently leaves out whatever comes after
SUN = unit((.35, .85, .40)); SKIN_SUNS = unit((.2, 1, -.7)), unit((-.2, 1, .7))
DUSK = dict(sky=((26, 28, 46), (62, 58, 84)), ground=(46, 56, 50), light=.72); DAY = dict(sky=((120, 167, 255), (184, 210, 255)), ground=(106, 148, 72), light=1.)
PIVOT = {"head": (0, 24, 0), "body": (0, 24, 0), "arm_r": (-5, 22, 0), "arm_l": (5, 22, 0), "leg_r": (-1.9, 12, 0), "leg_l": (1.9, 12, 0)}

# ---------------------------------------------------------------- camera and rasteriser
class View:
    SS = 2
    def __init__(self, w, h, yaw, pitch, across, center, scene=None):
        """yaw 0 = from the front, 90 = from the follower's right side, 180 = from behind. across = blocks that fit in the width at the centre."""
        self.w, self.h = w * self.SS, h * self.SS; y, p = math.radians(yaw), math.radians(pitch); f = -V(-math.sin(y) * math.cos(p), math.sin(p), math.cos(y) * math.cos(p))
        self.right = unit(np.cross(f, (0, 1, 0))); self.up = np.cross(self.right, f); self.f = f; dist = across * 2.2; self.eye = V(center) - f * dist; self.k = self.w / across * dist
        self.z = np.full((self.h, self.w), np.inf); self.light = 1.
        if scene is None: self.rgb = np.full((self.h, self.w, 3), (58., 62., 72.))
        else:
            self.light = scene["light"]; gy, gx = np.mgrid[0:self.h, 0:self.w] + .5
            ray = f + ((gx - self.w / 2) / self.k)[..., None] * self.right - ((gy - self.h / 2) / self.k)[..., None] * self.up
            t = np.clip(ray[..., 1:2] * 3 + .1, 0, 1); self.rgb = V(scene["sky"][1]) * (1 - t) + V(scene["sky"][0]) * t; down = ray[..., 1] < -1e-3; s = -self.eye[1] / np.where(down, ray[..., 1], -1)
            hit = self.eye + ray * s[..., None]; tile = (np.floor(hit[..., 0]) + np.floor(hit[..., 2])) % 2; fog = np.clip(s / 60, 0, 1)[..., None]
            self.rgb = np.where(down[..., None], (V(scene["ground"]) * (.94 + .08 * tile[..., None])) * (1 - fog) + V(scene["sky"][1]) * fog, self.rgb); self.z = np.where(down, s, np.inf)
    def project(self, pts):
        d = pts - self.eye; z = d @ self.f; return np.stack([self.w / 2 + d @ self.right / z * self.k, self.h / 2 - d @ self.up / z * self.k, z], -1)
    def quad(self, pts, uv, tex, shade=1., mode="solid", colors=None):
        """tex: float RGBA array 0..255 or None (then colors = 4 RGBA rows 0..255). mode: solid (cut-out, writes depth), blend, add."""
        P = self.project(pts)
        if (P[:, 2] < .05).any(): return
        for tri in ((0, 1, 2), (0, 2, 3)):
            a, b, c = P[list(tri)]; den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
            if abs(den) < 1e-9: continue
            q = P[list(tri)]; x0, x1 = max(0, int(q[:, 0].min())), min(self.w, int(q[:, 0].max()) + 2); y0, y1 = max(0, int(q[:, 1].min())), min(self.h, int(q[:, 1].max()) + 2)
            if x0 >= x1 or y0 >= y1: continue
            gy, gx = np.mgrid[y0:y1, x0:x1] + .5; w0 = ((b[1] - c[1]) * (gx - c[0]) + (c[0] - b[0]) * (gy - c[1])) / den; w1 = ((c[1] - a[1]) * (gx - c[0]) + (a[0] - c[0]) * (gy - c[1])) / den; w2 = 1 - w0 - w1
            # the shared diagonal belongs to the first triangle only: a see-through quad must not be painted twice there
            ok = (w0 >= 0) & (w1 >= 0) & (w2 >= 0) if tri[1] == 1 else (w0 >= 0) & (w1 >= 0) & (w2 > 0)
            iz = np.stack([w0 / a[2], w1 / b[2], w2 / c[2]], -1); s = iz.sum(-1); s = np.where(ok, s, 1); z = 1 / s; ok &= z < self.z[y0:y1, x0:x1] - 1e-5
            if not ok.any(): continue
            bary = iz[ok] * z[ok][:, None]
            if tex is None: px = bary @ colors[list(tri)]
            else:
                t = bary @ uv[list(tri)]; px = tex[np.clip(t[:, 1].astype(int), 0, tex.shape[0] - 1), np.clip(t[:, 0].astype(int), 0, tex.shape[1] - 1)]
                if colors is not None: px = px * (bary @ colors[list(tri)]) / 255
            r = self.rgb[y0:y1, x0:x1]; al = px[:, 3:4] / 255
            if mode == "solid":
                keep = px[:, 3] > 25; ij = tuple(i[keep] for i in np.nonzero(ok)); r[ij] = px[keep, :3] * shade; self.z[y0:y1, x0:x1][ij] = z[ok][keep]
            elif mode == "blend": r[ok] = r[ok] * (1 - al) + px[:, :3] * al
            else: r[ok] = np.minimum(255, r[ok] + px[:, :3] * al)
    def image(self): return Image.fromarray(self.rgb.clip(0, 255).astype("uint8")).resize((self.w // self.SS, self.h // self.SS), Image.LANCZOS)

# ---------------------------------------------------------------- the follower
def turn(deg):
    """[forward, outward, twist] in the world: forward lifts a hanging arm towards +z, outward (for the right arm) towards -x."""
    a, b, c = np.radians(deg); X = V([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]]); Z = V([[math.cos(b), math.sin(b), 0], [-math.sin(b), math.cos(b), 0], [0, 0, 1]])
    return V([[math.cos(c), 0, math.sin(c)], [0, 1, 0], [-math.sin(c), 0, math.cos(c)]]) @ X @ Z

def limb(bones, name):
    """Which limb a geo bone moves with: the first name up its parents that says so (x_arm_r, armorRightArm, arm_r_low, bipedLeftBoot ...)."""
    while name:
        n = name.lower()
        for key, words in (("arm_r", ("rightarm", "arm_r")), ("arm_l", ("leftarm", "arm_l")), ("leg_r", ("rightleg", "rightboot", "leg_r")), ("leg_l", ("leftleg", "leftboot", "leg_l")), ("head", ("head",)), ("body", ("body",))):
            if any(w in n for w in words): return key
        name = bones[name].get("parent") if name in bones else None
    return "body"

LOADED = {"x_head", "x_body", "armorHead", "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg", "armorRightBoot", "armorLeftBoot"}
def loader_gaps(path):
    """What client/gacha/GachaBodyParts.java cannot read: other bone names, turned bones, per-face UV."""
    B = [b for b in json.load(open(path, encoding="utf8"))["minecraft:geometry"][0]["bones"] if b.get("cubes")]; odd = [b["name"] for b in B if b["name"] not in LOADED]
    return ([f"bones {', '.join(odd)}"] if odd else []) + (["turned bones"] if any(any(b.get("rotation", ())) for b in B) else []) + (["per-face UV"] if any(isinstance(c.get("uv"), dict) for b in B for c in b["cubes"]) else [])

class Follower:
    """spec: {"name", "skin", "slim", "scale", "pose": {limb: [forward, outward, twist]}, "pieces": [{"geo", "tex", "glow"?}], "weapons": [{"hand": "r", "tilt": 70, "twist": 0, "at": [x, y, z]?, ... geo+tex(+glow), or mesh+tex(+glow)+length+grip}]}
    Paths are relative to the json file, or "assets:..." for the mod's own files (read only). A weapon geo: grip at 0,0,0, tip up +y, 16 units = 1 block. A weapon mesh: weapon_meshes/*.txt, length in blocks, grip = share of it below the hand. at = the middle of the fist in pixels, y up, front +z (default: the bare hand)."""
    def __init__(self, path):
        s = json.load(open(path, encoding="utf8")); base = os.path.dirname(os.path.abspath(path)); self.name, self.scale, self.pose = s["name"], s.get("scale", 1), s.get("pose", {}); self.parts, self.cubes = [], 0
        at = lambda p: os.path.join(ASSETS, p[7:]) if p.startswith("assets:") else os.path.join(base, p); img = lambda d, k: Image.open(at(d[k])).convert("RGBA") if d.get(k) else None
        quads = sr.skin_quads(Image.open(at(s["skin"])), s.get("slim", False))
        for i, q in enumerate(quads): self.add(list(sr.PARTS)[i // 12], q)
        for p in s.get("pieces", []):
            for w in loader_gaps(at(p["geo"])): print(f"warning: {p['geo']}: {w}: drawn here, but not by the game's GachaBodyParts loader (STANDARD.md, port)")
            for n, q in self.geo(at(p["geo"]), img(p, "tex"), img(p, "glow")): self.add(n, *q)
        for w in s.get("weapons", []):
            hand = "arm_" + w.get("hand", "r"); H = V(*w["at"]) / 16 if "at" in w else V(PIVOT[hand]) * (1, 1, -1) / 16 + (0, -.55, .02); a, c = math.radians(w.get("tilt", 70)), math.radians(w.get("twist", 0))
            tip, edge = V(0, math.cos(a), math.sin(a)), V(0, -math.sin(a), math.cos(a)); side = np.cross(edge, tip); e = edge * math.cos(c) + side * math.sin(c); M = np.stack([-e, tip, np.cross(-e, tip)], 1)       # mesh -x is the edge, +y the tip
            if "mesh" in w: self.mesh(at(w["mesh"]), img(w, "tex"), img(w, "glow"), w["length"], w.get("grip", .2), lambda p, M=M, H=H: p @ M.T + H, hand)
            else:
                for _, q in self.geo(at(w["geo"]), img(w, "tex"), img(w, "glow")): self.add(hand, *q, place=lambda p, M=M, H=H: p @ M.T + H)
    def geo(self, path, tex, glow):
        g = json.load(open(path, encoding="utf8"))["minecraft:geometry"][0]; bones = {b["name"]: b for b in g["bones"]}; self.cubes += sum(len(b.get("cubes", [])) for b in g["bones"])
        for n in bones:
            other = set(bones) - {n}; qs = sr.geo_quads(path, tex, other); gs = sr.geo_quads(path, glow, other) if glow else [None] * len(qs)
            for q, e in zip(qs, gs): yield limb(bones, n), (q, e)
    def add(self, name, q, glow=None, place=None):
        F = V(1, 1, -1) / 16                                     # the model's front is -z, the world's is +z
        def corners(q): p, U, W, _, tex, (u, v, w, h) = q; return np.stack([p, p + U, p + U + W, p + W]) * F, V([(u, v), (u + w, v), (u + w, v + h), (u, v + h)]), tex.astype(float)
        for one, mode in ((q, "solid"), (glow, "glow")):
            if one is None: continue
            pts, uv, tex = corners(one)
            if np.linalg.norm(one[1]) < 1e-6 or np.linalg.norm(one[2]) < 1e-6: continue
            self.parts.append((name, place(pts) if place else pts, uv, tex, mode))
    def mesh(self, path, tex, glow, length, grip, place, hand):
        rows = [l.split() for l in open(path)]; Q = []
        for v in rows:
            if v and v[0] == "q": Q.append((int(v[1]), V([float(x) for x in v[2:22]]).reshape(4, 5)))
            elif v and v[0] == "qn": Q.append((int(v[1]), V([float(x) for x in v[2:34]]).reshape(4, 8)[:, :5]))
        ys = np.concatenate([q[:, 1] for l, q in Q if l < 3]); lo, k = ys.min(), length / (ys.max() - ys.min()); mid = np.concatenate([q[:, [0, 2]] for l, q in Q if l < 3]); near = mid[np.abs(ys - (lo + grip / k * length)) < .06 * (ys.max() - lo)]
        cx, cz = (near.min(0) + near.max(0)) / 2 if len(near) else (0, 0); t, g = np.asarray(tex, float), None if glow is None else np.asarray(glow, float); self.weapon_quads = len(Q)
        for l, q in Q:
            if l == 2 and g is None: continue
            pts = (q[:, :3] - (cx, lo + grip * (ys.max() - lo), cz)) * k; im = g if l == 2 else t; self.parts.append((hand, place(pts), q[:, 3:5] * im.shape[1] / 128, im, "add" if l == 2 else "solid"))
    def draw(self, view, pose=None):
        pose = {**self.pose, **(pose or {})}; late = []
        for name, pts, uv, tex, mode in self.parts:
            r = list(pose.get(name, (0, 0, 0)))
            if any(r):
                if name.endswith("_l"): r[1], r[2] = -r[1], -r[2]
                pv = V(PIVOT[name]) * (1, 1, -1) / 16; pts = (pts - pv) @ turn(r).T + pv
            pts = pts * self.scale; n = unit(np.cross(pts[1] - pts[0], pts[3] - pts[0])); n = n if n @ (view.eye - pts[0]) > 0 else -n
            if mode != "solid": late.append((pts + n * .002, uv, tex, mode)); continue
            view.quad(pts, uv, tex, min(1, .4 + .6 * (max(0, n @ SKIN_SUNS[0]) + max(0, n @ SKIN_SUNS[1]))) * view.light)
        for pts, uv, tex, mode in late: view.quad(pts, uv, tex, 1., "add" if mode == "add" else "solid")     # a glow mask is full bright, a weapon's glow layer is added

# ---------------------------------------------------------------- the effect
def soft():
    p = os.path.join(ASSETS, "textures", "particle", "glow.png"); return np.asarray(Image.open(p).convert("RGBA"), float)
GLOW = soft()

class Fx:
    """The shapes of vfx/client/OrderMesh.java with the same names, arguments and shading, for one camera. Colours are 0xAARRGGBB. (*) = not in OrderMesh yet: append it there when an approved effect needs it."""
    def __init__(self, eye): self.eye, self.quads, self.halos = V(eye), [], []
    def count(self): return len(self.quads) + len(self.halos)
    @staticmethod
    def rgba(c, shade=1., alpha=1.): return V(min(255, (c >> 16 & 255) * shade), min(255, (c >> 8 & 255) * shade), min(255, (c & 255) * shade), min(255, (c >> 24 & 255) * alpha))
    def face(self, pts, colour, n=None, lit=True):
        """(*) one flat face; n = its outward normal (then it is dropped when it looks away). lit False = full bright, for hearts and hot edges."""
        pts = V(pts); mid = pts.mean(0)
        if n is not None:
            n = unit(n)
            if n @ (self.eye - mid) <= 0: return
        self.quads.append((((mid - self.eye) ** 2).sum(), pts, np.tile(self.rgba(colour, .46 + .54 * max(0, n @ SUN) if lit and n is not None else 1.), (4, 1))))
    def box(self, c, ax, ay, az, colour, lit=True):
        """centre and three half-size directions."""
        c, A = V(c), [V(ax), V(ay), V(az)]
        for i in range(3):
            n, u, v = A[i], A[(i + 1) % 3], A[(i + 2) % 3]
            for s in (1, -1): self.face([c + s * n - u - v, c + s * n + u - v, c + s * n + u + v, c + s * n - u + v], colour, s * n, lit)
    def cube(self, c, half, colour, lit=True): self.box(c, (half, 0, 0), (0, half, 0), (0, 0, half), colour, lit)
    def bar(self, a, b, half, colour, lit=True):
        a, b = V(a), V(b); d = (b - a) / 2
        if d @ d > 1e-6: x, y = self.across(d); self.box((a + b) / 2, d, x * half, y * half, colour, lit)
    def gem(self, c, up, half, length, colour, turn=0., lit=True):
        """(*) a double pyramid, 8 faces: shards, flames, spear heads. length = tip to tip, the thick part a third of the way up."""
        c, u = V(c), unit(up); x, y = self.across(u); ring = [c - u * length / 6 + (x * math.cos(turn + k * math.pi / 2) + y * math.sin(turn + k * math.pi / 2)) * half for k in range(4)]
        for tip in (c + u * length / 2, c - u * length / 2):
            for k in range(4):
                p, q = ring[k], ring[(k + 1) % 4]; n = np.cross(q - p, tip - p); n = n if n @ ((p + q) / 2 - c) > 0 else -n; self.face([p, q, tip, tip], colour, n, lit)
    def ring(self, c, axis, r, thick, colour, segs=20, lit=True):
        c, n = V(c), unit(axis); x, y = self.across(n); o = lambda a: x * math.cos(a) + y * math.sin(a); T = lambda d, q: c + d * (r + thick * math.cos(q)) + n * thick * math.sin(q)
        for i in range(segs):
            a, b = math.tau * i / segs, math.tau * (i + 1) / segs
            for s in range(4): q, p = math.pi / 2 * s, math.pi / 2 * (s + 1); m = (q + p) / 2; self.face([T(o(a), q), T(o(b), q), T(o(b), p), T(o(a), p)], colour, o((a + b) / 2) * math.cos(m) + n * math.sin(m), lit)
    def ball(self, c, r, colour, middle=1., rim=1., rings=4, segs=14):
        """a real ball: rings round the line of sight, so its outline is round from every side. middle / rim = how solid the centre and the edge are."""
        c = V(c); d = np.linalg.norm(self.eye - c)
        if d <= r * 1.02 or r <= .01: return
        n = (self.eye - c) / d; x, y = self.across(n); edge = math.sqrt(1 - r * r / d / d); ang = lambda t: math.asin(min(1, edge * math.sin(t * math.pi / 2)))
        N = lambda a, b: n * math.cos(a) + (x * math.cos(b) + y * math.sin(b)) * math.sin(a)
        def tint(a, b, t): l = max(0, N(a, b) @ SUN); shine = max(0, l - .9) * 5; w = self.rgba(colour); w[:3] += (255 - w[:3]) * min(.9, shine); w[:3] *= .5 + .5 * l; w[3] *= min(1, middle + (rim - middle) * t ** 3 + shine); return w
        for i in range(rings):
            t0, t1 = i / rings, (i + 1) / rings; a0, a1 = ang(t0), ang(t1)
            for s in range(segs):
                b0, b1 = math.tau * s / segs, math.tau * (s + 1) / segs; p = V([c + N(a, b) * r for a, b in ((a0, b0), (a0, b1), (a1, b1), (a1, b0))]); m = (b0 + b1) / 2
                self.quads.append((((p.mean(0) - self.eye) ** 2).sum(), p, V([tint(a0, m, t0)] * 2 + [tint(a1, m, t1)] * 2)))
    def glow(self, c, size, colour, strength=1.):
        """VfxBloom.glow: a tight and a wide additive halo (2 quads)."""
        white = colour & 0xFF000000 | sum(int((colour >> s & 255) * .65 + 255 * .35) << s for s in (0, 8, 16))
        self.halos += [("spot", V(c), size * 1.6, self.rgba(white, 1, .55 * strength)), ("spot", V(c), size * 3.2, self.rgba(colour, 1, .25 * strength))]
    def glow_line(self, a, b, width, colour, strength=1.):
        """VfxVertexBuffer.beam with the glow picture, ADD: light along a blade, a beam, a trail (1 quad)."""
        self.halos.append(("line", (V(a), V(b)), width, self.rgba(colour, 1, .6 * strength)))
    @staticmethod
    def across(n): n = unit(n); x = unit(np.cross((1, 0, 0) if abs(n[1]) > .95 else (0, 1, 0), n)); return x, np.cross(n, x)
    def draw(self, view):
        for _, p, c in sorted(self.quads, key=lambda q: -q[0]): view.quad(p, None, None, mode="blend", colors=c)
        s = GLOW.shape[0]
        for kind, at, size, c in self.halos:
            if kind == "spot": r, u = view.right * size / 2, view.up * size / 2; p = [at - r - u, at + r - u, at + r + u, at - r + u]
            else: a, b = at; w = unit(np.cross(b - a, view.eye - (a + b) / 2)) * size / 2; e = unit(b - a) * size / 2; p = [a - e - w, a - e + w, b + e + w, b + e - w]
            view.quad(V(p), V([(0, s), (s, s), (s, 0), (0, 0)]), GLOW, mode="add", colors=np.tile(c, (4, 1)))

def load(path): spec = importlib.util.spec_from_file_location("effect_" + os.path.basename(path)[:-3], path); m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m); return m

def build(e, t, eye):
    m = Fx(eye); e.effect(m, t); n = m.count()
    if n > MAX_QUADS: raise SystemExit(f"{e.__name__}: {n} quads at tick {t}, over the limit of {MAX_QUADS}: the game would leave shapes out")
    return m

# ---------------------------------------------------------------- sheets
def font(n):
    try: return ImageFont.load_default(n)
    except TypeError: return ImageFont.load_default()

def sheet(tiles, cols, title, foot):
    w, h = tiles[0][1].size; rows = -(-len(tiles) // cols); o = Image.new("RGB", (w * cols, rows * h + 66), (18, 20, 28)); d = ImageDraw.Draw(o); d.text((12, 8), title, (255, 205, 90), font(18))
    for i, (label, im) in enumerate(tiles): x, y = i % cols * w, 34 + i // cols * h; o.paste(im, (x, y)); d.text((x + 11, y + 9), label, (0, 0, 0), font(15)); d.text((x + 10, y + 8), label, (255, 255, 255), font(15))
    d.text((12, rows * h + 41), "OFFLINE RENDER, not a picture from the game.  " + foot, (190, 196, 214), font(14)); return o

def look(spec):
    f = Follower(spec); tiles = []; P = np.concatenate([p for _, p, _, _, mode in f.parts if mode != "add"]) * f.scale; top, wide = P[:, 1].max(), 2 * np.abs(P[:, [0, 2]]).max(); across = max(2., (top + .3) * .75, wide + .35)
    for label, yaw, pitch in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)):
        v = View(390, 520, yaw, pitch, across, (0, top / 2 + .06, 0)); f.draw(v); tiles.append((label, v.image()))
    return sheet(tiles, 4, f.name, f"{f.cubes} cubes on top of the skin" + (f", weapon {f.weapon_quads} quads" if hasattr(f, "weapon_quads") else ""))

def effect(path, spec):
    e, f, tiles = load(path), Follower(spec), []; peak = max(build(e, t, 6 * unit((math.sin(a), .4, math.cos(a)))).count() for t in range(e.DURATION + 1) for a in (0, 1.6, 3.1, 4.7))
    for name, scene in (("dusk", DUSK), ("daylight", DAY)):
        for t in e.MOMENTS:
            v = View(520, 440, getattr(e, "YAW", -30), 12, getattr(e, "SIZE", 5), getattr(e, "CENTER", (0, 1.4, 0)), scene); f.draw(v, e.pose(t) if hasattr(e, "pose") else None); build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {name}", v.image()))
    return sheet(tiles, len(e.MOMENTS), (e.__doc__ or e.__name__).strip().split("\n")[0], f"Peak {peak} quads of {MAX_QUADS}.")

def check():
    """The space is right-handed and the game's: the right hand is at -x and shows on the left of a front view; a lifted arm goes to +z; the raster respects depth; a ball stays round."""
    v = View(100, 100, 0, 0, 4, (0, 0, 0)); p = v.project(V([(-1, 0, 0), (0, 1, 0), (0, 0, 1)])); assert p[0, 0] < v.w / 2 and p[1, 1] < v.h / 2 and p[2, 2] < p[0, 2]
    assert View(100, 100, 90, 0, 4, (0, 0, 0)).eye[0] < -1; assert (turn([90, 0, 0]) @ V(0, -1, 0))[2] > .99 and (turn([0, 90, 0]) @ V(0, -1, 0))[0] < -.99
    sq = lambda z: V([(-1, -1, z), (1, -1, z), (1, 1, z), (-1, 1, z)]); red, blue = (np.tile(V(c), (4, 1)) for c in ((255, 0, 0, 255), (0, 0, 255, 255))); v.quad(sq(1), None, None, colors=red); v.quad(sq(0), None, None, colors=blue); assert v.rgb[100, 100, 0] == 255 and v.rgb[100, 100, 2] == 0
    m = Fx((0, 0, 6)); m.cube((0, 0, 0), .5, 0xFFFFFFFF); assert m.count() == 1; m.ball((0, 0, 0), 1, 0xFFFFFFFF); assert m.count() == 57; m.glow((0, 0, 0), 1, 0xFFFFFFFF); assert m.count() == 59
    assert limb({"armorRightBoot": {}}, "armorRightBoot") == "leg_r" and limb({"hair": {"parent": "x_head"}, "x_head": {}}, "hair") == "head"

if __name__ == "__main__":
    a = sys.argv[1:]; ex = os.path.join(HERE, "examples"); demo = os.path.join(ex, "follower.json")
    if len(a) == 3 and a[0] == "look": im = look(a[1])
    elif len(a) in (3, 4) and a[0] == "effect": im = effect(a[1], a[3] if len(a) == 4 else demo)
    elif len(a) == 2 and a[0] == "test": check(); p, q = look(demo), effect(os.path.join(ex, "effect.py"), demo); im = Image.new("RGB", (max(p.width, q.width), p.height + q.height), (18, 20, 28)); im.paste(p, (0, 0)); im.paste(q, (0, p.height))
    else: sys.exit(__doc__)
    im.save(a[-1] if a[0] == "test" else a[2]); print("wrote", a[-1] if a[0] == "test" else a[2], im.size)
