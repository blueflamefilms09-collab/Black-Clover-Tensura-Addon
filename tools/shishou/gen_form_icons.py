#!/usr/bin/env python3
"""Inventory icons of the Shishou form items: each form's own mesh flattened to the sprite diagonal, coloured from the sword's skin. Run: python3 -I tools/shishou/gen_form_icons.py"""
import math, os
from PIL import Image, ImageDraw

R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "src", "main", "resources", "assets", "anime_multiverse")
for form in ("katana", "spear", "daggers", "greatsword", "shield"):
    skin = Image.open(os.path.join(R, "textures", "entity", "weapon", ("shishou_shield.png" if form == "shield" else "shishou_form_%s.png" % form))).convert("RGBA")
    quads = []
    for line in open(os.path.join(R, "weapon_meshes", ("shishou_shield.txt" if form == "shield" else "shishou_form_%s.txt" % form))):
        t = line.split()
        if not t or t[0] != "qn" or t[1] != "0": continue
        v = [[float(x) for x in t[2 + i * 8: 10 + i * 8]] for i in range(4)]
        quads.append(v)
    a = 0.0 if form == "shield" else -math.pi / 4          # weapons lie on the diagonal, the shield stands
    c, s = math.cos(a), math.sin(a)
    flat = [(sum(p[2] for p in q) / 4, [(p[0] * c - p[1] * s, p[0] * s + p[1] * c) for p in q], q) for q in quads]
    xs = [x for _, pts, _ in flat for x, _ in pts]; ys = [y for _, pts, _ in flat for _, y in pts]
    big = 256; sc = (big - 16) / max(max(xs) - min(xs), max(ys) - min(ys))
    cx, cy = (max(xs) + min(xs)) / 2, (max(ys) + min(ys)) / 2
    img = Image.new("RGBA", (big, big)); d = ImageDraw.Draw(img)
    for _, pts, q in sorted(flat, key=lambda f: f[0]):
        u = sum(p[3] for p in q) / 4 / 128 * skin.width; w = sum(p[4] for p in q) / 4 / 128 * skin.height
        col = skin.getpixel((min(skin.width - 1, int(u)), min(skin.height - 1, int(w))))
        d.polygon([(big / 2 + (x - cx) * sc, big / 2 - (y - cy) * sc) for x, y in pts], fill=col[:3] + (255,))
    img.resize((32, 32), Image.LANCZOS).point(lambda x: x).save(os.path.join(R, "textures", "item", "shishou_%s.png" % form))
