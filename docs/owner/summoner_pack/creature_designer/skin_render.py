"""Draw a Minecraft skin (and optional Bedrock/GeckoLib .geo.json armour) in 3D, the way the game does. Needs: pip install pillow numpy
  python skin_render.py skin.png out.png [--slim] [--geo armour.geo.json armour.png] [--base-only] [--scale 12]
Space: x- = the character's RIGHT, y up from the feet, z- = front. 1 unit = 1 skin pixel. Orthographic, nearest-neighbour, vanilla face shading."""
import sys, json, argparse
import numpy as np
from PIL import Image

PARTS = {  # name: (origin, size, base uv, overlay uv, overlay inflate); slim arms are 3 wide
    "head": ((-4, 24, -4), (8, 8, 8), (0, 0), (32, 0), 0.5), "body": ((-4, 12, -2), (8, 12, 4), (16, 16), (16, 32), 0.25),
    "arm_r": ((-8, 12, -2), (4, 12, 4), (40, 16), (40, 32), 0.25), "arm_l": ((4, 12, -2), (4, 12, 4), (32, 48), (48, 48), 0.25),
    "leg_r": ((-4, 0, -2), (4, 12, 4), (0, 16), (0, 32), 0.25), "leg_l": ((0, 0, -2), (4, 12, 4), (16, 48), (0, 48), 0.25)}

def faces(o, s, inf):
    """face -> (corner of texel 0,0 ; u vector ; v vector ; normal) for a box."""
    a, b = np.array(o, float) - inf, np.array(o, float) + np.array(s, float) + inf
    (x0, y0, z0), (x1, y1, z1) = a, b; w, h, d = b - a
    V = lambda *t: np.array(t, float)
    return {"right": (V(x0, y1, z1), V(0, 0, -d), V(0, -h, 0), V(-1, 0, 0)), "front": (V(x0, y1, z0), V(w, 0, 0), V(0, -h, 0), V(0, 0, -1)),
            "left": (V(x1, y1, z0), V(0, 0, d), V(0, -h, 0), V(1, 0, 0)), "back": (V(x1, y1, z1), V(-w, 0, 0), V(0, -h, 0), V(0, 0, 1)),
            "top": (V(x0, y1, z1), V(w, 0, 0), V(0, 0, -d), V(0, 1, 0)), "bottom": (V(x0, y0, z1), V(w, 0, 0), V(0, 0, -d), V(0, -1, 0))}

def box_uv(u, v, s):
    w, h, d = s
    return {"right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h),
            "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d)}

def rot(r):
    x, y, z = np.radians([-r[0], r[1], -r[2]]); c, s = np.cos, np.sin
    X = np.array([[1, 0, 0], [0, c(x), -s(x)], [0, s(x), c(x)]]); Y = np.array([[c(y), 0, s(y)], [0, 1, 0], [-s(y), 0, c(y)]]); Z = np.array([[c(z), -s(z), 0], [s(z), c(z), 0], [0, 0, 1]])
    return Z @ Y @ X

def skin_quads(img, slim=False, overlay=True, base=True):
    img = img.convert("RGBA"); k = img.width / 64; tex = np.asarray(img); out = []
    for n, (o, s, uv, ouv, inf) in PARTS.items():
        if slim and n.startswith("arm"): s = (3, 12, 4); o = (-7, 12, -2) if n == "arm_r" else o
        for use, (u, v), i in ((base, uv, 0), (overlay, ouv, inf)):
            if use: out += [(*q, tex, tuple(np.array(box_uv(u, v, s)[f]) * k)) for f, q in faces(o, s, i).items()]
    return out

NAMES = {"north": "front", "south": "back", "east": "right", "west": "left", "up": "top", "down": "bottom"}
def geo_quads(path, img, skip=()):
    g = json.load(open(path, encoding="utf8"))["minecraft:geometry"][0]; tex = np.asarray(img.convert("RGBA")); k = tex.shape[1] / g["description"]["texture_width"]
    bones = {b["name"]: b for b in g["bones"]}; out = []
    for b in g["bones"]:
        if b["name"] in skip: continue
        chain, n = [], b["name"]
        while n: chain.append(bones[n]); n = bones[n].get("parent")
        for c in b.get("cubes", []):
            s = [max(0, t) for t in c["size"]]; uv = c.get("uv", [0, 0]); inf = c.get("inflate", b.get("inflate", 0)); fs = faces(c["origin"], s, inf)
            if isinstance(uv, dict): m = {NAMES[f]: (*d["uv"], *d["uv_size"]) for f, d in uv.items()}
            else: m = box_uv(*uv, [int(t) for t in s])
            mir = c.get("mirror", b.get("mirror", False)) and not isinstance(uv, dict)
            for f, r in m.items():
                p, U, V, N = fs[f]
                if mir:
                    if f in ("left", "right"): p, U, V, N = fs["left" if f == "right" else "right"]
                    p, U = p + U, -U
                if c.get("rotation"): R, pv = rot(c["rotation"]), np.array(c.get("pivot", b.get("pivot", [0, 0, 0])), float); p = R @ (p - pv) + pv; U, V, N = R @ U, R @ V, R @ N
                for q in chain:
                    if q.get("rotation"): R, pv = rot(q["rotation"]), np.array(q.get("pivot", [0, 0, 0]), float); p = R @ (p - pv) + pv; U, V, N = R @ U, R @ V, R @ N
                out.append((p, U, V, N, tex, tuple(np.array(r) * k)))
    return out

def draw(quads, yaw=0, pitch=10, scale=12, size=(26, 36), center=(0, 16, 0), bg=(58, 62, 72)):
    """yaw 0 = front, 35 = three-quarter, 90 = side, 180 = back."""
    y, p = np.radians(yaw), np.radians(pitch); R = np.array([[np.cos(y), 0, -np.sin(y)], [0, 1, 0], [np.sin(y), 0, np.cos(y)]])
    R = np.array([[1, 0, 0], [0, np.cos(p), np.sin(p)], [0, -np.sin(p), np.cos(p)]]) @ R
    W, H = int(size[0] * scale), int(size[1] * scale); rgb = np.full((H, W, 3), bg, float); zb = np.full((H, W), 1e9)
    for P, U, V, N, tex, (tu, tv, tw, th) in quads:
        a, u, v = R @ (P - np.array(center)), R @ U, R @ V; det = u[0] * -v[1] - -u[1] * v[0]
        if abs(det) < 1e-9 or tw == 0 or th == 0: continue
        ax, ay = W / 2 + a[0] * scale, H / 2 - a[1] * scale; M = np.linalg.inv(np.array([[u[0], v[0]], [-u[1], -v[1]]]) * scale)
        cs = [(ax + i * u[0] * scale + j * v[0] * scale, ay - (i * u[1] + j * v[1]) * scale) for i in (0, 1) for j in (0, 1)]
        x0, x1 = max(0, int(min(c[0] for c in cs))), min(W, int(max(c[0] for c in cs)) + 2); y0, y1 = max(0, int(min(c[1] for c in cs))), min(H, int(max(c[1] for c in cs)) + 2)
        if x0 >= x1 or y0 >= y1: continue
        gx, gy = np.meshgrid(np.arange(x0, x1) + .5 - ax, np.arange(y0, y1) + .5 - ay); s = M[0, 0] * gx + M[0, 1] * gy; t = M[1, 0] * gx + M[1, 1] * gy
        z = a[2] + s * u[2] + t * v[2]; ok = (s >= 0) & (s < 1) & (t >= 0) & (t < 1)
        ix = np.clip(np.floor(tu + s * tw), 0, tex.shape[1] - 1).astype(int); iy = np.clip(np.floor(tv + t * th), 0, tex.shape[0] - 1).astype(int); px = tex[iy, ix]
        ok &= (px[..., 3] > 25) & (z < zb[y0:y1, x0:x1] - 1e-4); l = .62 + .38 * max(0, N @ np.array([-.25, .75, -.6])); al = (px[..., 3:4] / 255.0)
        r = rgb[y0:y1, x0:x1]; r[ok] = (px[..., :3] * l * al + r * (1 - al))[ok]; zb[y0:y1, x0:x1][ok] = z[ok]
    return Image.fromarray(rgb.clip(0, 255).astype("uint8"))

def turnaround(quads, scale=10, yaws=(0, 35, 90, 180), **k):
    ims = [draw(quads, y, 12 if y == 35 else 4, scale, **k) for y in yaws]; o = Image.new("RGB", (sum(i.width for i in ims), ims[0].height)); x = 0
    for i in ims: o.paste(i, (x, 0)); x += i.width
    return o

if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("skin"); a.add_argument("out"); a.add_argument("--slim", action="store_true"); a.add_argument("--base-only", action="store_true"); a.add_argument("--geo", nargs=2, action="append", default=[]); a.add_argument("--scale", type=int, default=12)
    a = a.parse_args(); q = skin_quads(Image.open(a.skin), a.slim, not a.base_only)
    for g, t in a.geo: q += geo_quads(g, Image.open(t))
    turnaround(q, a.scale).save(a.out)
