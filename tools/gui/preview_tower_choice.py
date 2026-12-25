#!/usr/bin/env python3
"""
Pictures of the Tower Wizard's choice (client/wizard/TowerPage) without the game.

    python tools/gui/preview_tower_choice.py CLASSPATH_FILE [OUT_DIR] [BACKGROUND]     # OUT_DIR: docs/previews/tower_choice

CLASSPATH_FILE holds the test runtime classpath, one entry a line (the page needs MagicType, so the compiled mod and the game's libraries). The books are drawn once from the mod's real grimoire model
(tools/grimoire_preview) into build/tower_choice_books.
"""
import json
import os
import re
import subprocess
import sys

sys.path.insert(0, "tools/grimoire_preview")
import numpy as np
import preview as P
from PIL import Image

BOOKS, CLASSES = "build/tower_choice_books", "build/tower_choice_classes"
ARGS = os.path.abspath("build/tower_choice_cp.txt")


def java(*args): subprocess.run(["java", "@" + ARGS, "-Djava.awt.headless=true", *args], check=True)


def books():
    text = open("src/main/resources/data/anime_multiverse/tower/magic_tabs.json", encoding="utf-8").read()
    want = [("", "THREE_LEAF", m) for m in re.findall(r'"([A-Z_]{2,})"', text)] + [("four_leaf_", "FOUR_LEAF", "WIND"), ("god_tier_", "GOD_TIER", "LIGHT")]
    want = [w for w in want if not os.path.exists("%s/%s%s.png" % (BOOKS, w[0], w[2].lower()))]
    if not want: return
    os.makedirs(BOOKS, exist_ok=True)
    os.makedirs(P.OUT, exist_ok=True)
    data = os.path.join(P.OUT, "tower.json")
    java("GrimoirePreview", data, *["b|%s|%s||0|true" % w[1:] for w in want])
    P.W = P.H = 600
    for w, book in zip(want, json.load(open(data))):
        black, white = (np.clip(P.render(book, P.rot(14, -28), [v] * 3), 0, 1) for v in (0., 1.))
        alpha = np.clip(1 - (white - black).mean(2), 0, 1)
        rgb = np.where(alpha[..., None] > .01, black / np.maximum(alpha[..., None], .01), 0)
        im = Image.fromarray((np.dstack([np.clip(rgb, 0, 1), alpha]) * 255).astype(np.uint8), "RGBA")
        im.crop(im.getbbox()).save("%s/%s%s.png" % (BOOKS, w[0], w[2].lower()))


if __name__ == "__main__":
    cp = os.pathsep.join([os.path.abspath(CLASSES)] + open(sys.argv[1], encoding="utf-8").read().split("\n"))
    out = sys.argv[2] if len(sys.argv) > 2 else "docs/previews/tower_choice"
    os.makedirs(CLASSES, exist_ok=True)
    os.makedirs(out, exist_ok=True)
    open(ARGS, "w", encoding="utf-8").write('-cp "%s"' % cp.replace("\\", "/"))
    subprocess.run(["javac", "@" + ARGS, "-encoding", "UTF-8", "-nowarn", "-d", CLASSES, "tools/gui/TowerChoicePreview.java", "tools/grimoire_preview/GrimoirePreview.java"], check=True)
    books()
    java("com.newuniverse.nusmp.client.wizard.TowerChoicePreview", out, BOOKS, sys.argv[3] if len(sys.argv) > 3 else "none")
