#!/usr/bin/env python3
"""Owner (7.x, rule 26): rebuilds the System screens on the Forge GUI art. Reads the 8 originals in textures/gui/system/forge/ and writes, for the game, 768 x 512 RGBA panels (textures/gui/system/panel/<name>.png) and
the sprites cut from the HUD sheet (textures/gui/system/hud/<name>.png). Cleaning: the faint grey halo around the frame (alpha under 24) is removed; the two pictures that came with a baked checkerboard (library, record) get
the outer silhouette of the status picture (the frame is the same in every picture; checked: the bounding boxes agree within 2 px); resizing is done on premultiplied pixels so no dark fringe appears. The originals (1.8 MB
each) are moved out of the jar to docs/owner/art/forge_originals/ (rule 2: kept). Run from the repo root: python3 tools/shishou/build_forge_panels.py"""
import os, shutil
import numpy as np
from PIL import Image
from PIL import ImageFilter

R = "src/main/resources/assets/anime_multiverse/textures/gui/system/"
SRC = R + "forge/"
KEEP = "docs/owner/art/forge_originals/"
PANELS = {"screen_1_status": "status", "screen_2_skills": "skills", "screen_3_evolution": "evolution", "screen_4_library": "library", "screen_5_orders": "orders", "screen_6_consolidation": "consolidation", "screen_7_record": "record"}
W, H = 768, 512

def src_path(n):
    p = SRC + n + ".png"
    return p if os.path.exists(p) else KEEP + n + ".png"

def clean_alpha(a):
    a = a.astype(np.int32)
    a[a < 24] = 0
    return a.astype(np.uint8)

def small(im):
    return im.convert("RGBa").resize((W, H), Image.LANCZOS).convert("RGBA")

def main():
    os.makedirs(R + "panel", exist_ok=True); os.makedirs(R + "hud", exist_ok=True); os.makedirs(KEEP, exist_ok=True)
    status = Image.open(src_path("screen_1_status")).convert("RGBA")
    mask = clean_alpha(np.array(status)[:, :, 3])
    for n, name in PANELS.items():
        im = Image.open(src_path(n)).convert("RGBA")
        arr = np.array(im)
        if n in ("screen_4_library", "screen_7_record"):                       # RGB pictures with a baked checkerboard: the frame silhouette of the status picture
            m = Image.fromarray(mask).resize(im.size, Image.NEAREST)
            arr[:, :, 3] = np.array(m)
            arr[arr[:, :, 3] == 0, :3] = 0
        else:
            arr[:, :, 3] = clean_alpha(arr[:, :, 3])
        out = small(Image.fromarray(arr))
        out.save(R + "panel/" + name + ".png", optimize=True)
        print(name, os.path.getsize(R + "panel/" + name + ".png") // 1024, "KB")
    # HUD sheet: cut the pieces out by their connected blobs
    hud = Image.open(src_path("hud_sheet")).convert("RGBA")
    a = clean_alpha(np.array(hud)[:, :, 3]) > 40
    q = 4                                                                            # work at quarter size: one blob per piece (the gaps between pieces are wide)
    m = Image.fromarray((a * 255).astype(np.uint8)).resize((a.shape[1] // q, a.shape[0] // q), Image.BOX).point(lambda v: 255 if v > 0 else 0).filter(ImageFilter.MaxFilter(3))
    g = np.array(m) > 0
    seen = np.zeros(g.shape, bool)
    pieces = []
    for y in range(g.shape[0]):
        for x in range(g.shape[1]):
            if not g[y, x] or seen[y, x]: continue
            stack = [(y, x)]; seen[y, x] = True; y0 = y1 = y; x0 = x1 = x
            while stack:
                cy, cx = stack.pop()
                y0, y1, x0, x1 = min(y0, cy), max(y1, cy), min(x0, cx), max(x1, cx)
                for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    ny, nx = cy + dy, cx + dx
                    if 0 <= ny < g.shape[0] and 0 <= nx < g.shape[1] and g[ny, nx] and not seen[ny, nx]:
                        seen[ny, nx] = True; stack.append((ny, nx))
            if (y1 - y0) * (x1 - x0) * q * q >= 4000:
                pieces.append((max(0, y0 * q + 12), max(0, x0 * q + 12), (y1 + 1) * q - 12, (x1 + 1) * q - 12))
    pieces.sort(key=lambda b: (b[0] // 120, b[1]))
    print("hud pieces", pieces)
    arr = np.array(hud); arr[:, :, 3] = clean_alpha(arr[:, :, 3]); full = Image.fromarray(arr)
    def pick(cond):
        c = [b for b in pieces if cond(b[0], b[1], b[2], b[3])]
        return c[0] if c else None
    spec = {
        "notice": pick(lambda y0, x0, y1, x1: x1 - x0 > 1400 and y0 < 100),
        "bar_frame": pick(lambda y0, x0, y1, x1: x1 - x0 > 1400 and 250 < y0 < 400),
        "bar_fill": pick(lambda y0, x0, y1, x1: x1 - x0 > 1300 and y0 > 420 and y1 - y0 < 100),
        "emblem": pick(lambda y0, x0, y1, x1: 600 < x0 < 900 and y1 - y0 > 380),
        "ring": pick(lambda y0, x0, y1, x1: x0 < 100 and y1 - y0 > 300),
        "toggle_off": pick(lambda y0, x0, y1, x1: 400 < x0 < 520 and 600 < y0 < 700),
        "toggle_on": pick(lambda y0, x0, y1, x1: 400 < x0 < 520 and y0 > 760),
        "slot": pick(lambda y0, x0, y1, x1: x0 > 1100 and y0 > 580),
    }
    for nm, b in spec.items():
        if b is None: print("MISSING", nm); continue
        y0, x0, y1, x1 = b
        crop = full.crop((max(0, x0 - 6), max(0, y0 - 6), min(full.width, x1 + 6), min(full.height, y1 + 6)))
        s2 = 0.5
        crop.convert("RGBa").resize((max(1, int(crop.width * s2)), max(1, int(crop.height * s2))), Image.LANCZOS).convert("RGBA").save(R + "hud/" + nm + ".png", optimize=True)
        print(nm, crop.size)
    # keep the originals outside the jar
    for n in list(PANELS) + ["hud_sheet"]:
        p = SRC + n + ".png"
        if os.path.exists(p): shutil.move(p, KEEP + n + ".png")

if __name__ == "__main__":
    main()
