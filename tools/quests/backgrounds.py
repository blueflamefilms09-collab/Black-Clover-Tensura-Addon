#!/usr/bin/env python3
"""The painted pictures behind the chapters of the quest book: sizes from the chapters' own quests, drawing by backgrounds/render.js, saved with 256 colours.

Usage: python3 tools/quests/backgrounds.py [chapter ...]      (writes textures/gui/quests/<chapter>.png)
"""
import glob
import json
import os
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "..", "src", "main", "resources", "assets", "anime_multiverse", "textures", "gui", "quests")
MARGIN = 1.3                             # cells around the outermost quests


def cells(chapter):
    """The place of a chapter's picture in quest cells: middle x, middle y, width, height."""
    xs, ys = [q.at[0] for q in chapter.quests], [q.at[1] for q in chapter.quests]
    return (min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2, max(xs) - min(xs) + 2 * MARGIN, max(ys) - min(ys) + 2 * MARGIN


def size(chapter):
    _, _, w, h = cells(chapter)
    k = 1080 / max(w, h)
    return round(w * k), round(h * k)


def main(only):
    from PIL import Image
    sys.path.insert(0, HERE)
    import spec_quests
    with tempfile.TemporaryDirectory() as tmp:
        json.dump({c.key: size(c) for c in spec_quests.build_registry().chapters}, open(tmp + "/sizes.json", "w"))
        subprocess.run(["node", os.path.join(HERE, "backgrounds", "render.js"), tmp, tmp + "/sizes.json", *only], check=True)
        for f in sorted(glob.glob(tmp + "/*.png")):
            to = os.path.join(OUT, os.path.basename(f))
            im = Image.open(f).convert("RGBA")
            flat = im.convert("RGB").quantize(255, Image.Quantize.MEDIANCUT, dither=Image.Dither.FLOYDSTEINBERG)      # smooth skies: dithered, not banded
            flat.paste(255, mask=im.getchannel("A").point(lambda a: 255 if a < 128 else 0))
            flat.save(to, optimize=True, transparency=255)
            print(os.path.basename(f), os.path.getsize(to) // 1024, "KB")


if __name__ == "__main__":
    main(sys.argv[1:])
