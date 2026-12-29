"""Pictures of the real Black Thunder layer round a block player (the effect is tested against the player's depth, as in the game). usage: python tools/fran_race/thunder_preview.py OUT.png [ages per row]"""
import json, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "vfx_preview"))
import preview as pv
pv.W, pv.H = 480, 400
FUR = (40, 36, 52)
def man(x, z, yaw, col, zombie=False):          # boxes of a player: (centre, half) in pixels, faced along yaw (0 = +z)
    s, h, c, l = ((112, 170, 92), (70, 110, 60), (40, 130, 140), (60, 54, 120)) if zombie else ((236, 192, 160), FUR, col, (60, 62, 78))
    P = [((0, 28, 0), (4, 4, 4), s), ((0, 31, -.4), (4.3, 1.4, 4.3), h), ((0, 28.5, -3.2), (4.2, 3.6, 1.2), h), ((0, 18, 0), (4, 6, 2), c), ((-2, 6, 0), (1.95, 6, 2), l), ((2, 6, 0), (1.95, 6, 2), l), ((-1.8, 28, 4), (.9, .7, .1), (250, 200, 50)), ((1.8, 28, 4), (.9, .7, .1), (250, 200, 50))]
    P += [((-6, 18, 0), (2, 6, 2), s), ((6, 18, 0), (2, 6, 2), s)] if not zombie else [((-6, 22, 5), (2, 2, 6), s), ((6, 22, 5), (2, 2, 6), s)]
    a = np.radians(yaw); R = np.array([[np.cos(a), 0, np.sin(a)], [0, 1, 0], [-np.sin(a), 0, np.cos(a)]]); out = []
    for c0, hf, k in P:
        for ax in range(3):
            for sg in (-1, 1):
                n = np.zeros(3); n[ax] = sg; u = np.zeros(3); u[(ax + 1) % 3] = hf[(ax + 1) % 3]; v = np.zeros(3); v[(ax + 2) % 3] = hf[(ax + 2) % 3]
                m = np.array(c0, float) + n * hf[ax]; q = [(R @ (p / 17.8)) + [x, 0, z] for p in (m - u - v, m + u - v, m + u + v, m - u + v)]
                out.append((np.array(q), R @ n, k))
    return out
def shot(scene, quads):
    W, H = pv.W, pv.H; cam = np.array(scene["cam"], float); f, r, u = pv.basis(cam, scene["target"]); k = (H / 2) / np.tan(np.radians(pv.FOV / 2)); img = pv.background(scene, scene["cam"], scene["target"]); Z = np.full((H, W), 1e9); yy, xx = np.mgrid[0:H, 0:W] + .5
    def tris(q):
        z = q @ f
        if (z < .05).any(): return
        X = W / 2 + (q @ r) / z * k; Y = H / 2 - (q @ u) / z * k
        for t in ((0, 1, 2), (0, 2, 3)):
            t = list(t); x0, x1, x2 = X[t]; y0, y1, y2 = Y[t]; a0, a1, b0, b1 = int(max(0, min(X[t]))), int(min(W, max(X[t]) + 1)), int(max(0, min(Y[t]))), int(min(H, max(Y[t]) + 1)); den = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
            if a0 >= a1 or b0 >= b1 or abs(den) < 1e-9: continue
            PX, PY = xx[b0:b1, a0:a1], yy[b0:b1, a0:a1]; a = ((y1 - y2) * (PX - x2) + (x2 - x1) * (PY - y2)) / den; b = ((y2 - y0) * (PX - x2) + (x0 - x2) * (PY - y2)) / den; c = 1 - a - b
            iz = a / z[t[0]] + b / z[t[1]] + c / z[t[2]]; m = (a >= -1e-6) & (b >= -1e-6) & (c >= -1e-6); yield (slice(b0, b1), slice(a0, a1)), m, 1 / np.where(iz == 0, 1, iz), (a / z[t[0]], b / z[t[1]], c / z[t[2]]), t
    for who in scene["men"]:
        for q, n, col in man(*who):
            lit = .55 + .45 * max(0, n @ np.array([.35, .85, .4]))
            for w, m, d, _, _ in tris(q - cam): m = m & (d < Z[w]); Z[w] = np.where(m, d, Z[w]); img[w] = np.where(m[..., None], np.array(col) / 255 * lit * scene.get("dim", .8), img[w])
    for q in sorted(quads, key=lambda q: q["o"]):
        v = np.array(q["v"], float); col = [np.array([(int(c) >> s & 255) / 255 for s in (16, 8, 0, 24)]) for c in v[:, 5]]
        for w, m, d, bc, t in tris(v[:, :3]):
            m = m & (d <= Z[w]); c = sum(bc[i][..., None] * col[t[i]] for i in range(3)) * d[..., None]; a = np.clip(c[..., 3:], 0, 1) * m[..., None]; img[w] = img[w] + c[..., :3] * a if q["b"] == "ADD" else img[w] * (1 - a) + c[..., :3] * a
    return Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8))
if __name__ == "__main__":
    sc = {k: v for k, v in json.load(open(os.path.join(HERE, "..", "vfx_preview", "scenes.d", "black_thunder.json"))).items()}
    want = sys.argv[2:] or list(sc); classes = pv.build(["BlackThunderLayer"]); rows = []
    for n in want:
        s = dict(sc[n]); s.update({"sky": [.10, .11, .20], "horizon": [.24, .24, .36], "floor": [.20, .28, .20], "budget": 2000}); d = pv.run_java(s, classes, os.path.join(pv.BUILD, n + ".json")); ims = []
        for fr in d["frames"]: im = shot(s, fr["quads"]); ImageDraw.Draw(im).text((6, 4), "%s  tick %d  %d faces" % (n[14:], fr["age"], fr["vertices"] // 4), fill=(255, 255, 255)); ims.append(im)
        rows.append(ims)
    o = Image.new("RGB", (pv.W * max(map(len, rows)), pv.H * len(rows)))
    for y, ims in enumerate(rows):
        for x, im in enumerate(ims): o.paste(im, (x * pv.W, y * pv.H))
    o.save(sys.argv[1])
