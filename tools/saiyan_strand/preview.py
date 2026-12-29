"""MOCK-UP preview of the 5.9.0 strand hair (not an in-game screenshot).
Reads cubes.json written by a small Java dump of StrandHair.cubes (see docs/saiyan_hair.md) and paints them with a painter's algorithm.
Usage: python tools/saiyan_strand/preview.py cubes.json out.png"""
import json, math, sys
from PIL import Image, ImageDraw, ImageFont

TINT = {"base": (40, 32, 36), "ss": (255, 208, 32), "ss2": (255, 234, 80), "ss3": (255, 184, 24), "ss4": (60, 28, 34), "god": (224, 40, 40), "ui": (200, 214, 240)}
NAMES = {"base": "Base", "ss": "Super Saiyan", "ss2": "Super Saiyan 2", "ss3": "Super Saiyan 3", "ss4": "Super Saiyan 4", "god": "God", "ui": "Ultra Instinct"}
FACES = [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)]   # corner index = ix*4+iy*2+iz ... see below

def corners_of(c):
    pts = [(c[i], c[i + 1], c[i + 2]) for i in range(0, 24, 3)]          # order iy, ix, iz (as dumped)
    return pts

def quads(pts):
    # dumped order: for iy, for ix, for iz -> index = iy*4 + ix*2 + iz
    def p(iy, ix, iz): return pts[iy * 4 + ix * 2 + iz]
    return [[p(0, 0, 0), p(0, 1, 0), p(0, 1, 1), p(0, 0, 1)], [p(1, 0, 0), p(1, 1, 0), p(1, 1, 1), p(1, 0, 1)],
            [p(0, 0, 0), p(0, 1, 0), p(1, 1, 0), p(1, 0, 0)], [p(0, 0, 1), p(0, 1, 1), p(1, 1, 1), p(1, 0, 1)],
            [p(0, 0, 0), p(0, 0, 1), p(1, 0, 1), p(1, 0, 0)], [p(0, 1, 0), p(0, 1, 1), p(1, 1, 1), p(1, 1, 0)]]

def box(x0, y0, z0, x1, y1, z1):
    pts = [(x, y, z) for y in (y0, y1) for x in (x0, x1) for z in (z0, z1)]
    return quads(pts)

def rot(p, yaw, pitch):
    x, y, z = p
    c, s = math.cos(yaw), math.sin(yaw)
    x, z = x * c + z * s, -x * s + z * c
    c, s = math.cos(pitch), math.sin(pitch)
    y, z = y * c - z * s, y * s + z * c
    return x, y, z

def render(cubes, tint, yaw, pitch, size, scale, label):
    im = Image.new("RGB", (size, size), (28, 30, 40)); d = ImageDraw.Draw(im)
    polys = []
    def add(qs, col, shade_k=1.0):
        for q in qs:
            r = [rot(p, yaw, pitch) for p in q]
            n = ((r[1][0] - r[0][0], r[1][1] - r[0][1], r[1][2] - r[0][2]), (r[3][0] - r[0][0], r[3][1] - r[0][1], r[3][2] - r[0][2]))
            nx = n[0][1] * n[1][2] - n[0][2] * n[1][1]; ny = n[0][2] * n[1][0] - n[0][0] * n[1][2]; nz = n[0][0] * n[1][1] - n[0][1] * n[1][0]
            l = math.sqrt(nx * nx + ny * ny + nz * nz) or 1
            lit = 0.55 + 0.45 * abs((nx * -0.3 + ny * -0.6 + nz * -0.7) / l)
            depth = sum(p[2] for p in r) / 4
            polys.append((depth, [(size / 2 + p[0] * scale, size * 0.58 + (p[1] + 4) * scale) for p in r], tuple(int(max(0, min(255, c * lit * shade_k))) for c in col)))
    add(box(-4, -8, -4, 4, 0, 4), (206, 160, 120))                         # the head
    add(box(-4, 0, -2, 4, 12, 2), (70, 90, 160), 0.8)                       # a sliver of body
    for c in cubes:
        add(quads(corners_of(c)), tint)
    polys.sort(key=lambda t: -t[0])
    for _, pts, col in polys:
        d.polygon(pts, fill=col, outline=tuple(int(v * 0.55) for v in col))
    d.text((8, 6), label, fill=(235, 235, 245))
    return im

def main(src, out):
    data = json.load(open(src))
    shapes = [s for s in ["base", "ss", "ss2", "ss3", "ss4", "god", "ui"] if s in data]
    cell = 260
    sheet = Image.new("RGB", (cell * len(shapes), cell * 2 + 22), (20, 22, 30))
    for i, s in enumerate(shapes):
        tint = TINT[s]
        sheet.paste(render(data[s], tint, math.radians(-30), math.radians(14), cell, 8.2 if s != "ss3" else 5.4, NAMES[s] + " (3/4)"), (i * cell, 0))
        sheet.paste(render(data[s], tint, math.radians(90), math.radians(0), cell, 8.2 if s != "ss3" else 5.4, NAMES[s] + " (side)"), (i * cell, cell))
    d = ImageDraw.Draw(sheet)
    d.text((8, cell * 2 + 6), "MOCK-UP drawn from StrandHair.cubes (5.9.0), flat shading: not an in-game screenshot", fill=(200, 200, 215))
    sheet.save(out)

if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
