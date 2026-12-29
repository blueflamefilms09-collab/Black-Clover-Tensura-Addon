"""Offline preview of weapon meshes (NOT the game, NOT Blender/Cycles): a z-buffer rasteriser with nearest-texel skins, vanilla's two item lights and an
additive full-bright glow layer, which is how client/WeaponRenderer.java draws the same files. Needs numpy, pillow, numba.

    python -B audit.py        python -B compare.py          (both draw through this file)
"""
import json, math, os, sys
import numpy as np
from numba import njit
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.dirname(HERE)
ROOT = os.path.abspath(os.path.join(OUT, *[".."] * 6))
A = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse")
sys.path.insert(0, os.path.join(ROOT, "tools/weapon_grip"))
sys.dont_write_bytecode = True
import grip_lib as gl  # noqa: E402

BG = np.array([0.33, 0.35, 0.42])
DARK = np.array([0.055, 0.06, 0.09])
L1, L2 = np.array([0.2, 1.0, -0.7]), np.array([-0.2, 1.0, 0.7])
L1, L2 = L1 / np.linalg.norm(L1), L2 / np.linalg.norm(L2)


def load(path):
    """{place, grip, glow, body, quads: (layer[], P[n,4,3], UV[n,4,2] in 0..1, N[n,4,3])}; only the static group of an upgraded mesh."""
    m = {"grip": None, "glow": None}
    ly, P, UV, N, g = [], [], [], [], "-"
    for line in open(path):
        v = line.split()
        if not v or v[0][0] == "#":
            continue
        if v[0] == "g":
            g = v[1]
        elif v[0] == "place":
            m["place"] = [float(x) for x in v[1:6]]
        elif v[0] == "grip":
            m["grip"] = float(v[1])
        elif v[0] == "gripxyz":
            m["gripxyz"] = tuple(float(x) for x in v[1:4])
        elif v[0] == "glow":
            m["glow"] = (int(v[1], 16), float(v[4]))
        elif v[0] in ("q", "qn") and g == "-" and int(v[1]) in (0, 2):
            ly.append(int(v[1]))
            if v[0] == "q":
                a = np.array(v[2:22], float).reshape(4, 5)
                n = np.tile(np.array(v[22:25], float), (4, 1))
            else:
                a = np.array(v[2:34], float).reshape(4, 8)
                n = a[:, 5:]
            P.append(a[:, :3]); UV.append(a[:, 3:5] / 128.0); N.append(n)
    m["quads"] = (np.array(ly), np.array(P), np.array(UV), np.array(N))
    return m


@njit(cache=True)
def raster(img, zb, S, UV, sh, tex, add, tint, cull):
    H, W = zb.shape
    th, tw = tex.shape[:2]
    for q in range(S.shape[0]):
        for t in range(2):
            i, j, k = 0, 1 + t, 2 + t
            ax, ay, az = S[q, i]; bx, by, bz = S[q, j]; cx, cy, cz = S[q, k]
            if az < 0.02 or bz < 0.02 or cz < 0.02:
                continue
            d = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
            if abs(d) < 1e-9 or (cull and d > 0):
                continue
            for y in range(max(0, int(min(ay, by, cy))), min(H - 1, int(max(ay, by, cy)) + 1) + 1):
                for x in range(max(0, int(min(ax, bx, cx))), min(W - 1, int(max(ax, bx, cx)) + 1) + 1):
                    px, py = x + 0.5, y + 0.5
                    w0 = ((by - cy) * (px - cx) + (cx - bx) * (py - cy)) / d
                    w1 = ((cy - ay) * (px - cx) + (ax - cx) * (py - cy)) / d
                    w2 = 1 - w0 - w1
                    if w0 < -1e-6 or w1 < -1e-6 or w2 < -1e-6:
                        continue
                    z = 1 / (w0 / az + w1 / bz + w2 / cz)
                    if add:
                        if z > zb[y, x] + 0.0006:
                            continue
                    elif z >= zb[y, x]:
                        continue
                    a, b, c = w0 / az * z, w1 / bz * z, w2 / cz * z
                    u = min(tw - 1, max(0, int((a * UV[q, i, 0] + b * UV[q, j, 0] + c * UV[q, k, 0]) * tw)))
                    v = min(th - 1, max(0, int((a * UV[q, i, 1] + b * UV[q, j, 1] + c * UV[q, k, 1]) * th)))
                    if add:
                        for e in range(3):
                            img[y, x, e] += tex[v, u, e] * tex[v, u, 3] * tint[e]
                    elif tex[v, u, 3] > 0.1:
                        s = a * sh[q, i] + b * sh[q, j] + c * sh[q, k]
                        for e in range(3):
                            img[y, x, e] = tex[v, u, e] * s
                        zb[y, x] = z


class Scene:
    def __init__(self, w, h, eye, target, fov=40, bg=BG, ss=3, up=(0, 1, 0)):
        self.w, self.h, self.ss = w * ss, h * ss, ss
        f = np.array(target, float) - eye; f /= np.linalg.norm(f)
        r = np.cross(f, up); r /= np.linalg.norm(r)
        self.eye, self.M = np.array(eye, float), np.stack([r, np.cross(r, f), f])
        self.k = self.h / 2 / math.tan(math.radians(fov / 2))
        self.img = np.tile(np.asarray(bg, float), (self.h, self.w, 1))
        self.zb = np.full((self.h, self.w), 1e9)

    def draw(self, P, UV, N, tex, add=False, tint=(1, 1, 1), cull=True, bright=1.0):
        if not len(P):
            return
        C = (P - self.eye) @ self.M.T
        z = np.maximum(C[..., 2], 1e-3)
        S = np.stack([self.w / 2 + C[..., 0] / z * self.k, self.h / 2 - C[..., 1] / z * self.k, C[..., 2]], -1)
        n = N / np.maximum(np.linalg.norm(N, axis=-1, keepdims=True), 1e-9)
        sh = np.minimum(1, 0.4 + 0.6 * np.maximum(0, n @ L1) + 0.6 * np.maximum(0, n @ L2)) * bright      # vanilla's minecraft_mix_light
        raster(self.img, self.zb, S, UV, sh, tex, add, np.asarray(tint, float), cull)

    def image(self):
        s = self.ss
        a = np.clip(self.img, 0, 1).reshape(self.h // s, s, self.w // s, s, 3).mean((1, 3))
        return Image.fromarray((a * 255).astype(np.uint8))


def tex(path):
    return np.asarray(Image.open(path).convert("RGBA"), float) / 255 if os.path.exists(path) else None


def put(sc, m, skin, X=None, bright=1.0, pulse=1.0):
    """Draws a loaded mesh; X maps mesh points and directions to the scene: X(points, isdir)."""
    ly, P, UV, N = m["quads"]
    X = X or (lambda p, d: p)
    P2, N2 = X(P, False), X(N, True)
    b, g = ly == 0, ly == 2
    sk, gt = tex(skin + ".png"), tex(skin + "_glow.png")
    sc.draw(P2[b], UV[b], N2[b], sk, bright=bright)
    if gt is not None and m["glow"] and g.any():
        rgb, mx = m["glow"]
        t = np.array([rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255]) / 255 * mx * pulse
        sc.draw(P2[g], UV[g], N2[g], gt, add=True, tint=t)


# ---------------------------------------------------------------- the player figure (vanilla's 1.8 blocks tall model, in blocks)
def box(x, y, z, w, h, d, u, v, grow=0.0):
    """A vanilla model cube (pixels, y up, front = -z): P, UV, N."""
    x0, x1, y0, y1, z0, z1 = x - grow, x + w + grow, y - grow, y + h + grow, z - grow, z + d + grow
    F = [((x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0), (u + d, v + d, w, h), (0, 0, -1)),
         ((x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1), (u + 2 * d + w, v + d, w, h), (0, 0, 1)),
         ((x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1), (u, v + d, d, h), (1, 0, 0)),
         ((x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0), (u + d + w, v + d, d, h), (-1, 0, 0)),
         ((x1, y1, z1), (x0, y1, z1), (x0, y1, z0), (x1, y1, z0), (u + d, v, w, d), (0, 1, 0)),
         ((x1, y0, z0), (x0, y0, z0), (x0, y0, z1), (x1, y0, z1), (u + d + w, v, w, d), (0, -1, 0))]
    P, UV, N = [], [], []
    e = 0.02
    for a, b, c, dd, (tu, tv, tw, th), n in F:
        P.append([a, b, c, dd])
        UV.append([[(tu + e) / 64, (tv + e) / 64], [(tu + tw - e) / 64, (tv + e) / 64], [(tu + tw - e) / 64, (tv + th - e) / 64], [(tu + e) / 64, (tv + th - e) / 64]])
        N.append([n] * 4)
    return np.array(P, float), np.array(UV), np.array(N, float)


def rx(deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def rz(deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


K = 0.9375 / 16      # vanilla draws players at 0.9375


def figure(sc, skin_path, arm=18.0, out=6.0, bright=1.0):
    """Player facing -z with its right side at +x; returns the right arm's (R, pivot in pixels). arm = degrees the right arm is raised forward."""
    t = tex(skin_path)
    RA = rz(out) @ rx(arm)
    parts = [((-4, 24, -4, 8, 8, 8, 0, 0), None, None, (32, 0)), ((-4, 12, -2, 8, 12, 4, 16, 16), None, None, (16, 32)),
             ((4, 12, -2, 4, 12, 4, 40, 16), RA, (5, 22, 0), (40, 32)), ((-8, 12, -2, 4, 12, 4, 32, 48), rx(-10), (-5, 22, 0), (48, 48)),
             ((0, 0, -2, 4, 12, 4, 0, 16), rx(8), (2, 12, 0), (0, 32)), ((-4, 0, -2, 4, 12, 4, 16, 48), rx(-8), (-2, 12, 0), (0, 48))]
    for b, R, piv, over in parts:
        for grow, (u, v) in ((0, b[6:8]), (0.5 if b[7] == 0 and b[6] == 0 else 0.25, over)):
            P, UV, N = box(*b[:6], u, v, grow)
            if R is not None:
                P = (P - piv) @ R.T + piv; N = N @ R.T
            sc.draw(P * K, UV, N, t, bright=bright, cull=False)
    return RA, np.array([5.0, 22.0, 0.0])


def grip_of(m, cls="katana"):
    ly, P, _, _ = m["quads"]
    body = [tuple(p) for p in P[ly == 0].reshape(-1, 3)]
    return gl.grip_point(body, cls, 0.2, directive=m["grip"], explicit=m.get("gripxyz"))[:3]


def in_hand(m, display, arm):
    """Mesh -> world in the figure's right hand: ItemInHandLayer's frame, the model json's third-person entry, the mesh's grip point on the hand."""
    RA, piv = arm
    rot, tr, sc = gl.read_display(display, "thirdperson_righthand")
    place, shift = m["place"], None
    shift = np.array(gl.shift_for(place, grip_of(m), gl.hand_point(rot, tr, sc)))
    a = math.radians(place[2] - 90)
    RP = np.array([[math.cos(a), -math.sin(a), 0], [math.sin(a), math.cos(a), 0], [0, 0, 1]])
    RD = np.array(gl.rot_matrix(*rot))
    # vanilla's model space is y down and turned: item x -> the arm's outside (+x here), item y -> forward (-z), item z -> up along the arm
    B = np.array([[1, 0, 0], [0, 0, 1], [0, -1, 0]], float)

    def X(p, isdir):
        q = p @ RP.T if isdir else ((p - [0, place[4], 0]) @ RP.T) * place[3] + [place[0], place[1], 0.5] + shift
        if isdir:
            return q @ RD.T @ B.T @ RA.T
        q = (q - 0.5) @ RD.T * sc + np.array(tr) / 16
        arm_px = np.array([1.0, -10.0, -2.0]) + (q @ B.T) * 16
        return (arm_px @ RA.T + piv) * K
    return X


def label(im, text, sub=None, size=13):
    d = ImageDraw.Draw(im)
    f = ImageFont.load_default(size)
    d.rectangle((0, 0, im.width, size + 6), fill=(18, 20, 28)); d.text((5, 2), text, font=f, fill=(255, 255, 255))
    if sub:
        d.rectangle((0, im.height - size - 5, im.width, im.height), fill=(18, 20, 28)); d.text((5, im.height - size - 4), sub, font=f, fill=(255, 214, 140))
    return im


def grid(rows, gap=4):
    w = max(sum(i.width + gap for i in r) for r in rows); h = sum(max(i.height for i in r) + gap for r in rows)
    o = Image.new("RGB", (w, h), (10, 11, 16)); y = 0
    for r in rows:
        x = 0
        for i in r:
            o.paste(i, (x, y)); x += i.width + gap
        y += max(i.height for i in r) + gap
    return o
