"""Draws the two skins of the book in the hand (vanilla BookModel layout 64x32, 4 times finer). make_book.py <textures/entity/summoner> [preview.png]"""
import math, os, sys, random
from PIL import Image, ImageDraw
K = 4; OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True)
SKINS = dict(unique=("#5a3420", "#3d2214", "#b9bec6", "#4a90c0"), ultimate=("#231a4a", "#150f30", "#e0b350", "#c23a5c")); PAPER, EDGE, INK = "#e8d7ae", "#c4ae7c", "#7d6440"
def skin(n, leather, dark, metal, gem):
    im = Image.new("RGBA", (64 * K, 32 * K)); d = ImageDraw.Draw(im); r = random.Random(5)
    def lid(x, y, w, h):
        d.rectangle((x, y, x + w - 1, y + h - 1), fill=leather)
        for _ in range(w * h // 5): d.point((x + r.randrange(w), y + r.randrange(h)), fill=dark)
        d.rectangle((x, y, x + w - 1, y + h - 1), outline=dark); d.rectangle((x + 1, y + 1, x + w - 2, y + h - 2), outline=metal)
        if w < 12: return
        for cx, cy in ((x + 1, y + 1), (x + w - 6, y + 1), (x + 1, y + h - 6), (x + w - 6, y + h - 6)): d.rectangle((cx, cy, cx + 4, cy + 4), fill=metal); d.point((cx + 2, cy + 2), fill=gem)
        cx, cy = x + w // 2, y + h // 2; d.ellipse((cx - 8, cy - 8, cx + 7, cy + 7), outline=metal)
        if n == "ultimate":
            for a in range(8): d.line((cx, cy, cx + 10 * math.cos(a * math.pi / 4), cy + 10 * math.sin(a * math.pi / 4)), fill=metal)
        d.polygon([(cx, cy - 6), (cx + 5, cy), (cx, cy + 6), (cx - 5, cy)], fill=gem, outline=metal)
    for x in (0, 6, 16, 22): lid(x * K, 0, 6 * K, 10 * K)
    for x in (12, 14): lid(x * K, 0, 2 * K, 10 * K)
    def page(x, y, art):
        x, y, w, h = x * K, y * K, 5 * K, 8 * K; d.rectangle((x, y, x + w - 1, y + h - 1), fill=PAPER, outline=EDGE)
        if art: d.ellipse((x + 4, y + 3, x + 15, y + 14), outline=gem); d.polygon([(x + 9, y + 4), (x + 14, y + 12), (x + 5, y + 12)], outline=INK)
        for i in range(17 if art else 4, h - 3, 3): d.line((x + 3, y + i, x + w - 4 - r.randrange(5), y + i), fill=INK)
    for u in (0, 12):
        d.rectangle((u * K, 10 * K, (u + 12) * K - 1, 19 * K - 1), fill=EDGE)
        for i in range(0, 12 * K, 2): d.line((u * K + i, 10 * K, u * K + i, 11 * K - 1), fill=PAPER)
        for i in range(8 * K): d.point((u * K + 1, 11 * K + i), fill=PAPER); d.point((u * K + 25, 11 * K + i), fill=PAPER)
        page(u + 1, 11, u == 0); page(u + 7, 11, u == 12)
    page(24, 10, False); page(29, 10, True); im.save(os.path.join(OUT, f"grimoire_{n}.png"), optimize=True); return im
made = {n: skin(n, *c) for n, c in SKINS.items()}
if len(sys.argv) > 2:
    import numpy as np; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../creature_designer")); from skin_render import draw
    def quads(im, f=1.3):
        a = np.asarray(im).astype(float); o = []
        def box(x, y, z, w, h, e, u, v, off, yr):          # like ModelPart: box, turned round y, then moved; y down -> y up at the end
            c, s = math.cos(yr), math.sin(yr); T = lambda q: np.array([q[0] * c + q[2] * s, q[1], -q[0] * s + q[2] * c]); M = np.array([1, -1, 1.])
            di = math.floor(e) if e >= 1 else 0
            def q(p, U, V, r): U, V = T(U), T(V); n = np.cross(U, V); n = n / (np.linalg.norm(n) or 1); o.append(((T(p) + off) * M, U * M, V * M, -n * M, np.asarray(im), tuple(np.array(r) * K)))
            q((x, y, z), (w, 0, 0), (0, h, 0), (u + di, v + di, w, h)); q((x + w, y, z + e), (-w, 0, 0), (0, h, 0), (u + 2 * di + w, v + di, w, h))
            if di: q((x, y, z + e), (0, 0, -e), (0, h, 0), (u, v + di, di, h)); q((x + w, y, z), (0, 0, e), (0, h, 0), (u + di + w, v + di, di, h)); q((x, y, z), (w, 0, 0), (0, 0, e), (u + di, v, w, di)); q((x, y + h, z), (w, 0, 0), (0, 0, e), (u + di + w, v, w, di))
        S = math.sin(f); box(-6, -5, -.005, 6, 10, .005, 0, 0, (0, 0, -1), math.pi + f); box(0, -5, -.005, 6, 10, .005, 16, 0, (0, 0, 1), -f); box(-1, -5, 0, 2, 10, .005, 12, 0, (0, 0, 0), math.pi / 2)
        box(0, -4, -.99, 5, 8, 1, 0, 10, (S, 0, 0), f); box(0, -4, -.01, 5, 8, 1, 12, 10, (S, 0, 0), -f); box(0, -4, 0, 5, 8, .005, 24, 10, (S, 0, 0), f * .45); return o
    P = [Image.fromarray(np.asarray(draw(quads(made[n]), yaw=y, pitch=p, scale=26, size=(15, 13), center=(1, 0, 0))).astype("uint8")) for n in made for y, p in ((90, 25), (-70, 12))]
    w, h = P[0].size; s = Image.new("RGB", (w * 2, h * 2)); [s.paste(p, (i % 2 * w, i // 2 * h)) for i, p in enumerate(P)]; s.save(sys.argv[2])
