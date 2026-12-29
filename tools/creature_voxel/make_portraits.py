#!/usr/bin/env python3
"""Card portraits (128 x 128, transparent) for the grimoire book from the front view of the turnaround sheets: textures/gui/summoner/portrait/<id>.png. Run from the repo root."""
# Superseded by build_parts.py (jointed models and rendered card pictures). Running this would overwrite them with the old voxel blobs.
if __name__ == "__main__": raise SystemExit("use build_parts.py")
import os
from PIL import Image
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
SH = os.path.join(ROOT, "docs/owner/card_art"); OUT = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/textures/gui/summoner/portrait")
BG = (218, 218, 218)
for f in sorted(os.listdir(SH)):
    if not f.endswith(".png"): continue
    cid = f[:-4]
    front = Image.open(os.path.join(SH, f)).convert("RGBA").crop((0, 0, 768, 768))
    px = front.load()
    for y in range(768):
        for x in range(768):
            c = px[x, y]
            if abs(c[0] - BG[0]) + abs(c[1] - BG[1]) + abs(c[2] - BG[2]) <= 24: px[x, y] = (0, 0, 0, 0)
    box = front.getbbox()
    cr = front.crop(box); s = max(cr.size); sq = Image.new("RGBA", (s, s), (0, 0, 0, 0)); sq.paste(cr, ((s - cr.width) // 2, s - cr.height))
    sq.resize((120, 120), Image.NEAREST).save(os.path.join(OUT, cid + ".png"))
    big = Image.new("RGBA", (128, 128), (0, 0, 0, 0)); big.paste(Image.open(os.path.join(OUT, cid + ".png")), (4, 4)); big.save(os.path.join(OUT, cid + ".png"))
print("portraits done")
