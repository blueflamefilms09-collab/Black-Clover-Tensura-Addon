"""Orthographic preview of the Millennium Ring necklace (front and side) on a plain player body. python3 tools/relics/new_wave101/preview_ring_neck.py out.png"""
import sys
from PIL import Image, ImageDraw

A = "src/main/resources/assets/anime_multiverse/"
S = 14


def load(name):
    skin = Image.open(A + "textures/visual_upgrade/%s.png" % name).convert("RGB")
    quads = []
    for ln in open(A + "visual_upgrade/models/%s.txt" % name):
        if not ln.startswith("q "):
            continue
        v = list(map(float, ln.split()[4:]))
        pts = [v[i * 8:i * 8 + 8] for i in range(4)]
        quads.append(pts)
    return skin, quads


def col(skin, pts):
    u = sum(p[3] for p in pts) / 4
    w = sum(p[4] for p in pts) / 4
    return skin.getpixel((min(skin.width - 1, int(u * skin.width)), min(skin.height - 1, int(w * skin.height))))


def draw(side, skin, quads, W=190, H=300):
    im = Image.new("RGB", (W, H), (28, 30, 40))
    d = ImageDraw.Draw(im)
    cx, top = W // 2, 60
    # body: neck line at y=0, torso 8 wide 12 tall, 4 deep; head above; arms
    def box(x0, x1, y0, y1, c):
        if side:
            d.rectangle([cx + x0 * 0 - 2 * S, top + y0 * S, cx + 2 * S, top + y1 * S], fill=c)
        else:
            d.rectangle([cx + x0 * S, top + y0 * S, cx + x1 * S, top + y1 * S], fill=c)
    box(-4, 4, 0, 12, (70, 90, 150))
    box(-8, -4, 0, 12, (200, 160, 130)); box(4, 8, 0, 12, (200, 160, 130))
    box(-4, 4, 12, 24, (60, 60, 90))
    if not side:
        d.rectangle([cx - 4 * S, top - 8 * S, cx + 4 * S, top], fill=(200, 160, 130))
    else:
        d.rectangle([cx - 4 * S, top - 8 * S, cx + 4 * S, top], fill=(200, 160, 130))
    order = sorted(quads, key=lambda q: -sum(p[2] for p in q) / 4)
    for q in order:
        if side:
            xy = [(cx - p[2] * S, top + p[1] * S) for p in q]   # front (-z) to the left
        else:
            xy = [(cx + p[0] * S, top + p[1] * S) for p in q]
        d.polygon(xy, fill=col(skin, q))
    return im


skin, quads = load("millennium_ring")
a, b = draw(False, skin, quads), draw(True, skin, quads)
out = Image.new("RGB", (400, 300), (28, 30, 40))
out.paste(a, (0, 0)); out.paste(b, (205, 0))
out = out.resize((800, 600), Image.NEAREST)
out.save(sys.argv[1] if len(sys.argv) > 1 else "ring_neck.png")
