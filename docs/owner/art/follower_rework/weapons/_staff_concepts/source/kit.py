"""Small offline renderer and box kit for the staff concepts (PREVIEW, not the game).
Boxes are Minecraft-like cubes with a pixel grain; magic is full-bright; runes come from ../../_runes (runes.py)."""
import json, math, os, sys
import numpy as np
from PIL import Image

sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__))
RUNES = os.path.join(HERE, "..", "..", "_runes")
sys.path.insert(0, RUNES)
import runes as R  # noqa: E402
ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 7))
AS = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
BG = np.array([26, 29, 43.])
L1, L2 = (np.array(v) / np.linalg.norm(v) for v in ((-.45, .8, .75), (.6, .5, .2)))
_tex = {}


def tex(path):
    if path not in _tex: _tex[path] = np.asarray(Image.open(path).convert("RGBA"), float) if os.path.exists(path) else None
    return _tex[path]


def rgb(c): return np.array([int(c[i:i + 2], 16) for i in (0, 2, 4)], float) if isinstance(c, str) else np.array(c, float)


def rot(rx=0, ry=0, rz=0):
    x, y, z = (math.radians(a) for a in (rx, ry, rz))
    X = np.array([[1, 0, 0], [0, math.cos(x), -math.sin(x)], [0, math.sin(x), math.cos(x)]])
    Y = np.array([[math.cos(y), 0, math.sin(y)], [0, 1, 0], [-math.sin(y), 0, math.cos(y)]])
    Z = np.array([[math.cos(z), -math.sin(z), 0], [math.sin(z), math.cos(z), 0], [0, 0, 1]])
    return Y @ X @ Z


class Scene:
    """quads: (corners bl br tr tl, uv, look). look: dict(kind = solid | light | glass | skin | rune, ...)"""
    def __init__(s): s.q, s.magic, s.M, s.O, s.mag = [], 0, np.eye(3), np.zeros(3), False

    # --- transforms: `with s.at(x, y, z, rx, ry, rz):`
    def at(s, x=0, y=0, z=0, rx=0, ry=0, rz=0, magic=None):
        class C:
            def __enter__(c): c.old = (s.M, s.O, s.mag); s.O = s.O + s.M @ np.array([x, y, z], float); s.M = s.M @ rot(rx, ry, rz); s.mag = s.mag if magic is None else magic
            def __exit__(c, *a): s.M, s.O, s.mag = c.old
        return C()

    def quad(s, pts, uv, look): s.q.append((np.array([s.O + s.M @ np.array(p, float) for p in pts]), uv, look))

    def box(s, x, y, z, w, h, d, col, light=0, alpha=1., rx=0, ry=0, rz=0, faces="nsewud"):
        """Centre and full size. light 0 = lit by the world, 1 = full bright. alpha < 1 = glass."""
        with s.at(x, y, z, rx, ry, rz):
            a, b, c = w / 2, h / 2, d / 2
            F = {"s": [(-a, -b, c), (a, -b, c), (a, b, c), (-a, b, c)], "n": [(a, -b, -c), (-a, -b, -c), (-a, b, -c), (a, b, -c)],
                 "e": [(a, -b, c), (a, -b, -c), (a, b, -c), (a, b, c)], "w": [(-a, -b, -c), (-a, -b, c), (-a, b, c), (-a, b, -c)],
                 "u": [(-a, b, c), (a, b, c), (a, b, -c), (-a, b, -c)], "d": [(-a, -b, -c), (a, -b, -c), (a, -b, c), (-a, -b, c)]}
            for f in faces:
                p = F[f]
                s.quad(p, None, dict(kind="glass" if alpha < 1 else "solid", col=rgb(col), light=light, a=alpha, seed=len(s.q) % 97,
                                     su=math.dist(p[0], p[1]), sv=math.dist(p[0], p[3])))
                if s.mag: s.magic += 1

    def halo(s, x, y, z, r, col, k=.5, cards=2):
        """Stepped pixel light: crossed additive cards (counted as magic)."""
        for i in range(cards):
            with s.at(x, y, z, ry=22 + i * 180 / cards):
                s.quad([(-r, -r, 0), (r, -r, 0), (r, r, 0), (-r, r, 0)], None, dict(kind="halo", col=rgb(col), k=k / cards * 1.4)); s.magic += 1

    def runes(s, parts):
        for p in parts:
            for t, pts, uv in p.quads:
                s.quad(pts, uv, dict(kind="rune", tex=t)); s.magic += 1

    # --- small helpers used by many staffs
    def pole(s, y0, y1, w, a, b, step=3, lean=0):
        y, i = y0, 0
        while y < y1 - 1e-6:
            h = min(step, y1 - y)
            s.box(0, y + h / 2, 0, w, h, w, a if i % 2 else b); y += h; i += 1

    def ring(s, r, n, w, h, d, col, plane="z", a0=0, a1=360, light=0, alpha=1.):
        """Blocky ring of n boxes: plane z = faces the viewer, y = lies flat. w along the ring, h across, d thick."""
        full = abs(a1 - a0) >= 360
        for i in range(n):
            t = a0 + (a1 - a0) * (i / n if full else i / max(1, n - 1))
            c, q = math.cos(math.radians(t)) * r, math.sin(math.radians(t)) * r
            L = col[i % len(col)] if isinstance(col, (list, tuple)) else col
            if plane == "z": s.box(c, q, 0, h, w, d, L, light, alpha, rz=t)
            else: s.box(c, 0, q, h, d, w, L, light, alpha, ry=-t)

    def seg(s, a, b, w, col, light=0, alpha=1., d=None):
        """A bar from a to b."""
        a, b = np.array(a, float), np.array(b, float); v = b - a; L = np.linalg.norm(v); y = v / L
        x = np.cross(y, (0, 0, 1)); x = x / np.linalg.norm(x) if np.linalg.norm(x) > 1e-3 else np.array([1., 0, 0])
        old = s.M, s.O; s.O = s.O + s.M @ ((a + b) / 2); s.M = s.M @ np.array([x, y, np.cross(x, y)]).T
        s.box(0, 0, 0, w, L + w * .3, d or w, col, light, alpha); s.M, s.O = old

    def path(s, pts, w0, w1, col, light=0, alpha=1.):
        n = len(pts) - 1
        for i in range(n): s.seg(pts[i], pts[i + 1], w0 + (w1 - w0) * i / max(1, n - 1), col[i % len(col)] if isinstance(col, (list, tuple)) else col, light, alpha)

    def gem(s, x, y, z, h, w, cols, light=1, shape=(.35, .7, 1, 1, .8, .55, .28), rz=0, rx=0, alpha=1.):
        """A crystal as stacked blocks, foot at y."""
        with s.at(x, y, z, rx=rx, rz=rz):
            n = len(shape)
            for i, k in enumerate(shape): s.box(0, h * (i + .5) / n, 0, w * k, h / n, w * k, cols[min(len(cols) - 1, i * len(cols) // n)], light, alpha)

    def pix(s, rows, k, pal, d=1., light=0, cx=None, y0=0., z=0., alpha=1.):
        """A pixel picture as cubes: rows top to bottom, '.' = empty, other letters look up pal (colour or (colour, light))."""
        W = max(map(len, rows)); cx = W / 2 if cx is None else cx
        cell = {(i, len(rows) - 1 - j): ch for j, r in enumerate(rows) for i, ch in enumerate(r) if ch not in ". "}
        for (i, j), ch in cell.items():
            c, l = pal[ch] if isinstance(pal[ch], tuple) else (pal[ch], light)
            f = "sn" + ("" if (i + 1, j) in cell else "e") + ("" if (i - 1, j) in cell else "w") + ("" if (i, j + 1) in cell else "u") + ("" if (i, j - 1) in cell else "d")
            s.box((i + .5 - cx) * k, y0 + (j + .5) * k, z, k, k, d, c, l, alpha, faces=f)


def noise(u, v, seed):
    h = np.sin(np.floor(u) * 12.9898 + np.floor(v) * 78.233 + seed * 3.7) * 43758.5453
    return h - np.floor(h)


def render(quads, W, H, ctr, tall, yaw=-28, pitch=14, ss=2, texel=.42, bg=BG):
    """Orthographic. ctr = world point in the middle, tall = world units over the picture height."""
    w, h = W * ss, H * ss
    img = np.zeros((h, w, 3)) + bg
    g = np.linspace(1.18, .82, h)[:, None, None]; img *= g
    zb = np.full((h, w), -1e9)
    V = rot(pitch, 0, 0) @ rot(0, yaw, 0)
    k = h / tall
    order = {"solid": 0, "skin": 0, "rune": 0, "glass": 1, "halo": 2, "runeglow": 2, "skinglow": 2}
    jobs = []
    for pts, uv, look in quads:
        jobs.append((order[look["kind"]], pts, uv, look))
        if look["kind"] == "rune": jobs.append((2, pts, uv, dict(look, kind="runeglow")))
    P = [((p - ctr) @ V.T) for _, p, _, _ in jobs]
    idx = sorted(range(len(jobs)), key=lambda i: (jobs[i][0], P[i][:, 2].mean() if jobs[i][0] == 1 else 0))
    for i in idx:
        _, pts, uv, look = jobs[i]
        p = P[i]; kind = look["kind"]
        sx, sy, sz = w / 2 + p[:, 0] * k, h / 2 - p[:, 1] * k, p[:, 2]
        n = np.cross(pts[1] - pts[0], pts[3] - pts[0]); ln = np.linalg.norm(n)
        if ln < 1e-9: n = np.cross(pts[2] - pts[1], pts[3] - pts[1]); ln = np.linalg.norm(n) or 1
        n = n / ln
        if (V @ n)[2] <= 0 and kind != "halo": continue
        sh = look.get("light", 0) + (1 - look.get("light", 0)) * min(1.12, .42 + .5 * max(0, n @ L1) + .3 * max(0, n @ L2))
        x0, x1, y0, y1 = max(0, int(sx.min())), min(w - 1, int(sx.max()) + 1), max(0, int(sy.min())), min(h - 1, int(sy.max()) + 1)
        if x0 > x1 or y0 > y1: continue
        Y, X = np.mgrid[y0:y1 + 1, x0:x1 + 1] + .5
        st = np.array([(0, 0), (1, 0), (1, 1), (0, 1)], float)
        for tri in ((0, 1, 2), (0, 2, 3)):
            a, b, c = tri
            ar = (sx[b] - sx[a]) * (sy[c] - sy[a]) - (sx[c] - sx[a]) * (sy[b] - sy[a])
            if abs(ar) < 1e-7: continue
            w1 = ((X - sx[a]) * (sy[c] - sy[a]) - (sx[c] - sx[a]) * (Y - sy[a])) / ar
            w2 = ((sx[b] - sx[a]) * (Y - sy[a]) - (X - sx[a]) * (sy[b] - sy[a])) / ar
            inn = (w1 >= 0) & (w2 >= 0) & (w1 + w2 <= 1)
            if tri[1] == 2: inn &= w1 > 0
            z = sz[a] + w1 * (sz[b] - sz[a]) + w2 * (sz[c] - sz[a])
            view, zz = img[y0:y1 + 1, x0:x1 + 1], zb[y0:y1 + 1, x0:x1 + 1]
            on = inn & (z >= zz - (.03 if jobs[i][0] == 2 else 0))
            if not on.any(): continue
            m = uv if uv is not None and len(uv) == 4 and hasattr(uv[0], "__len__") else st if uv is None else np.array([(uv[0], uv[3]), (uv[2], uv[3]), (uv[2], uv[1]), (uv[0], uv[1])])
            U = m[a][0] + w1 * (m[b][0] - m[a][0]) + w2 * (m[c][0] - m[a][0]); T = m[a][1] + w1 * (m[b][1] - m[a][1]) + w2 * (m[c][1] - m[a][1])
            if kind in ("solid", "glass"):
                f = .88 + .2 * noise(U * look["su"] / texel, T * look["sv"] / texel, look["seed"])
                col = look["col"] * (f if not look["light"] else .94 + .1 * (f - .88) / .2)[..., None] * sh
                if kind == "glass": view[on] = (view * (1 - look["a"]) + col * look["a"])[on]
                else: view[on] = col[on]; zz[on] = z[on]
            elif kind == "halo":
                d = np.hypot(np.floor((U - .5) * 18 + .5), np.floor((T - .5) * 18 + .5)) / 9
                view[on] += (look["col"] * (np.floor(np.clip(1 - d, 0, 1) ** 1.6 * 6) / 6 * look["k"])[..., None])[on]
            else:
                if kind.startswith("rune"): t = tex(os.path.join(RUNES, "textures", look["tex"] + ("_glow" if kind == "runeglow" else "") + ".png"))
                else: t = look["glow" if kind == "skinglow" else "tex"]
                hh, ww = t.shape[:2]
                c4 = t[np.clip((T * hh).astype(int), 0, hh - 1), np.clip((U * ww).astype(int), 0, ww - 1)]
                if kind in ("rune", "skin"):
                    on &= c4[..., 3] > 25
                    view[on] = (c4[..., :3] * (1 if kind == "rune" else sh))[on]; zz[on] = z[on]
                else: view[on] += (c4[..., :3] * c4[..., 3:] / 255 * look.get("k", .8))[on]
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)).resize((W, H), Image.LANCZOS)


def shipped(i):
    """Today's staff: the mesh and skin the mod ships (the restyled `up` / `vu` copy when there is one), upright. Returns quads, low, high, quad count."""
    if i == "wavecaller_staff": return blockmodel(i)
    mesh = next(f for f in (os.path.join(AS, d, i + ".txt") for d in ("weapon_meshes_vu", "weapon_meshes/up", "weapon_meshes")) if os.path.exists(f))
    base = os.path.join(AS, "textures", "entity")
    sub = {"weapon_meshes_vu": "weapon_vu", "up": "weapon/up"}.get(os.path.basename(os.path.dirname(mesh)), "weapon")
    skin = next(p for p in (os.path.join(base, sub, i), os.path.join(base, "weapon", i)) if os.path.exists(p + ".png"))
    return meshfile(mesh, skin, flip=i == "lich_wand")        # its claw is at the low end of the file


def meshfile(mesh, skin, flip=False):
    t, g = tex(skin + ".png"), tex(skin + "_glow.png")
    out, gl = [], .5
    for line in open(mesh):
        v = line.split()
        if not v: continue
        if v[0] == "glow": gl = float(v[4]) * .8
        if v[0] == "q": a = np.array([float(x) for x in v[2:22]]).reshape(4, 5)
        elif v[0] == "qn": a = np.array([float(x) for x in v[2:34]]).reshape(4, 8)[:, :5]
        else: continue
        lay, uv = int(v[1]), a[:, 3:5] / 128
        if lay > 3 and 'weapon_meshes_vu' in mesh: continue      # light cards (rays, pillar, comets): they use another texture sheet
        if flip: a[:, :2] *= -1
        if lay != 2: out.append((a[:, :3], uv, dict(kind="skin", tex=t)))
        if lay >= 2 and g is not None: out.append((a[:, :3], uv, dict(kind="skinglow", glow=g, k=gl)))
    p = np.concatenate([q[0] for q in out])
    return out, p.min(0), p.max(0)


def blockmodel(i):
    j = json.load(open(os.path.join(AS, "models", "item", i + ".json")))
    t = tex(os.path.join(AS, "textures", "item", j["textures"]["0"].split(":item/")[1] + ".png"))
    out = []
    for e in j["elements"]:
        (a, b, c), (d, f, g) = e["from"], e["to"]
        F = {"south": [(a, b, g), (d, b, g), (d, f, g), (a, f, g)], "north": [(d, b, c), (a, b, c), (a, f, c), (d, f, c)], "east": [(d, b, g), (d, b, c), (d, f, c), (d, f, g)],
             "west": [(a, b, c), (a, b, g), (a, f, g), (a, f, c)], "up": [(a, f, g), (d, f, g), (d, f, c), (a, f, c)], "down": [(a, b, c), (d, b, c), (d, b, g), (a, b, g)]}
        for k, fa in e["faces"].items():
            u = [x / 16 for x in fa["uv"]]
            out.append((np.array(F[k], float), u, dict(kind="skin", tex=t)))
    p = np.concatenate([q[0] for q in out])
    return out, p.min(0), p.max(0)
