#!/usr/bin/env python3
"""Owner decision (6.24.0): textures of entity/weapon, weapon_vu (and djinn with --djinn) larger than 512 px are shrunk to 512 px when that makes the PNG at least 20 % smaller
(palette files stay palette files; noisy files that would not shrink stay as they are). UVs are normalised so the models are unchanged. Re-runnable.
    python3 -B tools/downscale_512.py weapon weapon_vu [--check]"""
import io, os, sys
from PIL import Image
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "anime_multiverse", "textures", "entity")
def main():
    dirs = [a for a in sys.argv[1:] if not a.startswith("--")]
    n = skip = 0; b = a = 0
    for d in dirs:
        R = os.path.join(BASE, d)
        for f in sorted(os.listdir(R)):
            p = os.path.join(R, f)
            if not f.endswith(".png") or not os.path.isfile(p): continue
            if f.startswith("djinn_weapon_"): continue
            im = Image.open(p); w, h = im.size
            if max(w, h) <= 512: continue
            im.load(); old = os.path.getsize(p); k = 512 / max(w, h)
            rgba = im.convert("RGBA").convert("RGBa").resize((max(1, round(w * k)), max(1, round(h * k))), Image.LANCZOS).convert("RGBA")
            cands = []
            buf = io.BytesIO(); rgba.save(buf, "PNG", optimize=True); cands.append(buf.getvalue())
            if im.mode == "P" or len(set(rgba.getdata())) <= 4096:
                q = rgba.quantize(colors=256, method=Image.FASTOCTREE, dither=Image.NONE)
                buf = io.BytesIO(); q.save(buf, "PNG", optimize=True); cands.append(buf.getvalue())
            best = min(cands, key=len)
            if len(best) < old * 0.8:
                if "--check" not in sys.argv: open(p, "wb").write(best)
                n += 1; b += old; a += len(best)
            else: skip += 1
    print("%d cut, %d kept, %d KB -> %d KB" % (n, skip, b // 1024, a // 1024))
main()
