"""Writes the character icons of character_v3.py over grimoire/<key>.png (old picture kept once under textures/skill_old/). Deterministic.
    python3 tools/icon_forge_v3/write_characters.py [--only key] [--sheet out.png]"""
import argparse, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import forge                      # noqa: E402  (loads grim first, so the import order of the magic tables is right)
import pxr                        # noqa: E402
import character_v3 as CH         # noqa: E402
import character_v3b              # noqa: E402,F401  (5.96.0: registers the second batch into CH.CHARS)
from PIL import Image             # noqa: E402

ap = argparse.ArgumentParser(); ap.add_argument("--only"); ap.add_argument("--sheet"); a = ap.parse_args()
imgs = []
for ic in CH.CHARS:
    if a.only and a.only != ic["id"]:
        continue
    im = pxr.to_image(pxr.compose(forge.scene(ic), ic["cls"]))
    rel = "grimoire/%s.png" % ic["id"]
    forge.keep_old(rel)
    forge.save_png(im, os.path.join(forge.TEX, rel))
    imgs.append(im)
    print("wrote", rel)
if a.sheet and imgs:
    W = Image.new("RGBA", (len(imgs) * 260, 260), (60, 60, 60, 255))
    for i, im in enumerate(imgs):
        W.alpha_composite(im.convert("RGBA").resize((256, 256), Image.NEAREST), (i * 260, 2))
    W.save(a.sheet)
