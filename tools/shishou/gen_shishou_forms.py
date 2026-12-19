#!/usr/bin/env python3
"""Shishou's weapon forms: katana, spear, twin blade. FALLBACK (rule 15): no Blender/Blockbench could run in the session, so these are the mod's existing
Blender-made meshes (hakurou katana, elders spear, Greed dual blade) copied under new ids and RECOLOURED to Shishou's steel + cyan look. They are not new
models. Re-run: python3 -I tools/shishou/gen_shishou_forms.py"""
import colorsys, os, re
from PIL import Image

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "src", "main", "resources", "assets", "anime_multiverse")
FORMS = {"katana": "hakurou_school_practice_katana", "spear": "elders_spear", "twin": "black_sword_greed_dual_blades"}
CYAN = (0x5A, 0xCE, 0xEA)

def steel(im):
    """Keep the shading (luminance), push the colour to cool steel; gold-ish pixels stay gold (the crescent guard colour)."""
    im = im.convert("RGBA"); px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a == 0: continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if 0.09 < h < 0.18 and s > 0.35: h, s = 0.12, min(1.0, s)            # gold stays gold
            else: h, s, v = 0.56, min(0.22, s * 0.4), min(1.0, v * 1.05 + 0.04)    # cool steel
            r, g, b = colorsys.hsv_to_rgb(h, s, v)
            px[x, y] = (int(r * 255), int(g * 255), int(b * 255), a)
    return im

def cyan(im):
    im = im.convert("RGBA"); px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            k = max(r, g, b) / 255
            px[x, y] = (int(CYAN[0] * k), int(CYAN[1] * k), int(CYAN[2] * k), a)
    return im

for form, src in FORMS.items():
    new = "shishou__" + form
    t = open(os.path.join(A, "weapon_meshes", src + ".txt")).read().split("\n")
    out = ["# FALLBACK recolour of %s by tools/shishou/gen_shishou_forms.py (not a new model)" % src]
    for ln in t[1:]:
        if ln.startswith("glow "): ln = "glow 7FEBFF 0.1 0.55 1.0"
        out.append(ln)
    open(os.path.join(A, "weapon_meshes", new + ".txt"), "w").write("\n".join(out))
    w = os.path.join(A, "textures", "entity", "weapon")
    steel(Image.open(os.path.join(w, src + ".png"))).save(os.path.join(w, new + ".png"), optimize=True)
    gp = os.path.join(w, src + "_glow.png")
    if os.path.exists(gp): cyan(Image.open(gp)).save(os.path.join(w, new + "_glow.png"), optimize=True)
    print(form, "->", new)
