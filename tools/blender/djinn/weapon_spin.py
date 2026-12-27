"""Film of the weapons' turning parts, the Djinn's name on top: python weapon_spin.py <weapon dir> <out.mp4> <columns> <id> [id ...]   (needs numpy, numba, pillow, ffmpeg)
A small painter of its own (triangles, depth, the game's two lights, the glow skin added on top): Blender's software renderer needs ten seconds a picture here."""
import math, os, subprocess, sys
import numpy as np
from numba import njit
from PIL import Image, ImageDraw, ImageFont

src, out, cols, ids = sys.argv[1], sys.argv[2], int(sys.argv[3]), sys.argv[4:]
W, H, T, SS, N, FPS = 420, 600, 44, 2, 120, 20                                      # a cell, its title, samples a pixel, pictures (one a game tick)


@njit(cache=False)
def paint(tri, uv, light, skin, glow, amount, img, z):
    h, w = z.shape; t = skin.shape[0]
    for i in range(len(tri)):
        a, b, c = tri[i]; d = (b[0] - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (b[1] - a[1])
        if abs(d) < 1e-9: continue
        for y in range(max(0, int(min(a[1], b[1], c[1]))), min(h, int(max(a[1], b[1], c[1])) + 2)):
            for x in range(max(0, int(min(a[0], b[0], c[0]))), min(w, int(max(a[0], b[0], c[0])) + 2)):
                q = ((x - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (y - a[1])) / d; r = ((b[0] - a[0]) * (y - a[1]) - (x - a[0]) * (b[1] - a[1])) / d
                if q < 0 or r < 0 or q + r > 1: continue
                k = a[2] * (1 - q - r) + b[2] * q + c[2] * r
                if k <= z[y, x]: continue
                e = uv[i]; u = min(t - 1, max(0, int((e[0, 0] * (1 - q - r) + e[1, 0] * q + e[2, 0] * r) * t))); v = min(t - 1, max(0, int((e[0, 1] * (1 - q - r) + e[1, 1] * q + e[2, 1] * r) * t)))
                if skin[v, u, 3] < .1: continue
                z[y, x] = k; s = light[i, 0] * (1 - q - r) + light[i, 1] * q + light[i, 2] * r
                for m in range(3): img[y, x, m] = min(1.0, skin[v, u, m] * s + glow[v, u, m] * glow[v, u, 3] * amount)


def load(i):
    P, U, M, L, orb, g = [], [], [], [], {}, [0, .1, .4, 1]
    for t in (l.split() for l in open(os.path.join(src, "djinn_weapon_%s.txt" % i))):
        if not t: continue
        if t[0] == "orbit": orb[t[1]] = [float(c) for c in t[2:]]
        if t[0] == "glow": g = [0] + [float(c) for c in t[2:5]]
        if t[0] == "qn" and t[1] != "2":
            f = np.array(t[2:], float).reshape(4, 8)
            for k in ((0, 1, 2), (0, 2, 3)): P.append(f[k, :3]); U.append(f[k, 3:5] / 128); M.append(f[k, 5:]); L.append(int(t[1]))
    tex = [np.asarray(Image.open(os.path.join(src, "djinn_weapon_%s%s.png" % (i, n))).convert("RGBA")).astype(float) / 255 for n in ("", "_glow")]
    return np.array(P), np.array(U), np.array(M), np.array(L), orb, g, tex


def turn(axis, deg):
    x, y, z = np.array(axis) / np.linalg.norm(axis); c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); K = np.array([[0, -z, y], [z, 0, -x], [-y, x, 0]]); return np.eye(3) + s * K + (1 - c) * K @ K


A = [load(i) for i in ids]; rows = -(-len(ids) // cols); SW, SH = cols * W, rows * (H + T); font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 26)
ff = subprocess.Popen(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", "%dx%d" % (SW, SH), "-r", str(FPS), "-i", "-", "-c:v", "libx264", "-crf", "20", "-pix_fmt", "yuv420p", "-movflags", "+faststart", out], stdin=subprocess.PIPE)
for n in range(N):
    sheet = Image.new("RGB", (SW, SH), (14, 15, 23))
    for k, (i, (P, U, M, L, orb, g, tex)) in enumerate(zip(ids, A)):
        P, M = P.copy(), M.copy(); top = P[L == 0][..., 1].max()
        for l, o in orb.items(): R, at = turn(o[3:6], o[7] + o[6] * n), np.array(o[:3]); w = L == int(l); P[w] = (P[w] - at) @ R.T + at; M[w] = M[w] @ R.T
        V = turn((1, 0, 0), 14) @ turn((0, 1, 0), 25 * math.sin(2 * math.pi * n / N)); P, M = (P - (0, top - 21, 0)) @ V.T, M @ V.T; s = SS * 12.5
        lit = np.clip(.4 + .6 * np.clip(M @ (np.array([.3, .8, .55])), 0, 1) + .6 * np.clip(M @ (np.array([-.5, .5, .7])), 0, 1), 0, 1.05)
        img = np.full((H * SS, W * SS, 3), (.062, .068, .09)) * 1.6; z = np.full(img.shape[:2], -1e9)
        paint(np.stack([P[..., 0] * s + W * SS / 2, H * SS * .5 - P[..., 1] * s, P[..., 2]], -1), U, lit, tex[0], tex[1], .1 + .08 * math.sin(n * .15), img, z)
        x, y = k % cols * W, k // cols * (H + T); sheet.paste(Image.fromarray((img * 255).astype(np.uint8)).resize((W, H), Image.LANCZOS), (x, y + T)); ImageDraw.Draw(sheet).text((x + 14, y + 7), i.upper().replace("_", "-"), font=font, fill=(255, 214, 110))
    ff.stdin.write(sheet.tobytes())
ff.stdin.close(); ff.wait(); print(out)
