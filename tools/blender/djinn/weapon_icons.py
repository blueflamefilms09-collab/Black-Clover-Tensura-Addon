"""Inventory icons of the Djinn weapons, drawn from the models themselves: python weapon_icons.py <weapon dir> <out dir> <id> [id ...]
The weapon from its flat side, tip to the upper right as vanilla's are, 32 x 32 hard pixels. Thin weapons are drawn wider than they are (an icon has to read at a glance), each pixel takes the
colour that covers most of it, a dark outline closes the shape. Numpy and Pillow only."""
import os, sys
import numpy as np
from PIL import Image

N, K = 32, 12                                                                    # the icon; how many samples a pixel is wide
STOUT = .36                                                                      # width to length at least


def quads(path):
    out = []; orbit = {}
    for ln in open(path):
        t = ln.split()
        if t and t[0] in ("q", "qn"):
            n = 8 if t[0] == "qn" else 5; f = [float(c) for c in t[2:]]; out.append((t[1], [f[k * n:k * n + 5] for k in range(4)]))
    return out


def icon(path, skin, glow, flip=False):
    Q = quads(path); P = np.array([[v[:3] for v in q] for _, q in Q]); body = P[[l != "2" for l, _ in Q]].reshape(-1, 3); lo, hi = body.min(0), body.max(0); L, W = hi[1] - lo[1], hi[0] - lo[0]
    wide = min(2.4, max(1, STOUT * L / W)); c = (lo + hi) / 2; f = -1 if flip else 1; S = N * K
    x, y, z = f * (P[..., 0] - c[0]) * wide, P[..., 1] - c[1], f * P[..., 2]         # seen from +z, turned by 45 degrees so that +y goes to the upper right
    X, Y = (x + y) * .7071, (x - y) * .7071; b = np.array([l != "2" for l, _ in Q]); bx, by = X[b], Y[b]
    s = (S - 2.4 * K) / max(np.ptp(bx), np.ptp(by)); X = (X - (bx.max() + bx.min()) / 2) * s + S / 2; Y = (Y - (by.max() + by.min()) / 2) * s + S / 2
    T, G = np.asarray(skin.convert("RGBA"), float) / 255, np.asarray(glow.convert("RGBA").resize(skin.size, 0), float) / 255; h, w = T.shape[:2]
    img, zb = np.zeros((S, S, 4)), np.full((S, S), -1e9)
    for k, (l, q) in enumerate(Q):
        if l != "0": continue
        uv = np.array([v[3:5] for v in q]) / 128
        for tri in ((0, 1, 2), (0, 2, 3)):
            px, py, pz, t = X[k][list(tri)], Y[k][list(tri)], z[k][list(tri)], uv[list(tri)]
            x0, x1, y0, y1 = max(0, int(px.min())), min(S - 1, int(px.max()) + 1), max(0, int(py.min())), min(S - 1, int(py.max()) + 1); d = (py[1] - py[2]) * (px[0] - px[2]) + (px[2] - px[1]) * (py[0] - py[2])
            if abs(d) < 1e-6 or x1 < x0 or y1 < y0: continue
            gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + .5, np.arange(y0, y1 + 1) + .5)
            a = ((py[1] - py[2]) * (gx - px[2]) + (px[2] - px[1]) * (gy - py[2])) / d; e = ((py[2] - py[0]) * (gx - px[2]) + (px[0] - px[2]) * (gy - py[2])) / d; g = 1 - a - e
            zz = a * pz[0] + e * pz[1] + g * pz[2]; view = zb[y0:y1 + 1, x0:x1 + 1]; m = (a >= -1e-4) & (e >= -1e-4) & (g >= -1e-4) & (zz > view)
            if not m.any(): continue
            u = np.clip(((a * t[0, 0] + e * t[1, 0] + g * t[2, 0]) * w).astype(int), 0, w - 1); v = np.clip(((a * t[0, 1] + e * t[1, 1] + g * t[2, 1]) * h).astype(int), 0, h - 1)
            c4 = T[v, u].copy(); gl = G[v, u]; m &= c4[..., 3] > .1
            nv = np.cross([px[1] - px[0], py[1] - py[0], (pz[1] - pz[0]) * s], [px[2] - px[0], py[2] - py[0], (pz[2] - pz[0]) * s]); nv = nv / (np.linalg.norm(nv) + 1e-9); nv = nv * np.sign(nv[2] or 1)
            shade = .72 + .38 * max(0, float(nv @ np.array([-.45, -.55, .7]))); lit = gl[..., :3].max(-1) * gl[..., 3]
            c4[..., :3] = np.clip(c4[..., :3] * np.where(lit > .3, 1.1, shade)[..., None] + gl[..., :3] * (gl[..., 3:] * .35), 0, 1)
            img[y0:y1 + 1, x0:x1 + 1][m] = c4[m]; view[m] = zz[m]
    cell = img.reshape(N, K, N, K, 4).transpose(0, 2, 1, 3, 4).reshape(N, N, K * K, 4); out = np.zeros((N, N, 4))
    for j in range(N):
        for i in range(N):
            p = cell[j, i]; p = p[p[:, 3] > 0]
            if len(p) < .42 * K * K: continue
            key = (p[:, :3] * 5.99).astype(int) @ np.array([36, 6, 1]); n = np.bincount(key); out[j, i] = [*p[key == n.argmax(), :3].mean(0), 1]       # the commonest colour, not the average: no mud
    # contrast, then the outline
    a = out[..., 3] > 0; lum = out[..., :3] @ np.array([.3, .59, .11]); top = np.percentile(lum[a], 97); out[a, :3] = np.clip(out[a, :3] * min(1.7, .92 / max(top, .1)), 0, 1)
    pad = np.pad(a, 1); near = pad[:-2, 1:-1] | pad[2:, 1:-1] | pad[1:-1, :-2] | pad[1:-1, 2:]; rim = near & ~a
    mean = out[a, :3].mean(0); out[rim] = [*(mean * .16 + np.array([.03, .02, .05])), 1]
    return Image.fromarray((out * 255 + .5).astype(np.uint8), "RGBA")


if __name__ == "__main__":
    src, dst = sys.argv[1:3]; os.makedirs(dst, exist_ok=True)
    for i in sys.argv[3:]:
        n = os.path.join(src, "djinn_weapon_" + i); skins = n if os.path.exists(n + ".png") else os.path.join(os.path.dirname(src.rstrip("/")), "textures", "entity", "weapon", "djinn_weapon_" + i)
        icon(n + ".txt", Image.open(skins + ".png"), Image.open(skins + "_glow.png"), i.startswith("marchosias")).save(os.path.join(dst, f"djinn_weapon_{i}.png"), optimize=True)
