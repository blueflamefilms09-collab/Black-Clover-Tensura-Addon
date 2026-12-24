#!/usr/bin/env python3
"""The HUD bar frame, scaled down once with a good filter: drawing the 738 px art at 128 px made the game skip pixels (chips in the bar). Run: python3 -I tools/shishou/gen_hud_bar.py"""
import os
from PIL import Image
D = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "src", "main", "resources", "assets", "anime_multiverse", "textures", "gui", "system", "hud")
im = Image.open(os.path.join(D, "bar_frame.png")).convert("RGBa").resize((384, 33), Image.LANCZOS).convert("RGBA")      # premultiplied, so no dark fringe
im.save(os.path.join(D, "bar_frame_s.png"))
open(os.path.join(D, "bar_frame_s.png.mcmeta"), "w").write('{ "texture": { "blur": true } }\n')
a = im.getchannel("A")
mid = [x for x in range(384) if a.getpixel((x, 16)) < 40 and 20 < x < 364]
col = [y for y in range(33) if a.getpixel((192, y)) < 40]
print("opening x", min(mid) / 3, max(mid) / 3, "y", [y / 3 for y in col if 4 < y < 29][:1], [y / 3 for y in col if 4 < y < 29][-1:])
