"""Before over after at one scale, drawn with the shared tool. Run: python3 -B render_look.py"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); import preview as P
from PIL import Image
ims = []
for n in ("before", "after"):
    f = P.Follower(os.path.join(HERE, n + ".json")); tiles = []
    for label, yaw, pitch, z in (("front", 0, 4, 0), ("three-quarter, her left", -38, 12, .15), ("right side", 90, 4, .45), ("back", 180, 4, 0)): v = P.View(460, 600, yaw, pitch, 3.0, (.14 * (yaw == 0) + .14 * (yaw == 180) + .05 * (yaw == -38), 1.42, z)); f.draw(v); tiles.append((label, v.image()))
    im = P.sheet(tiles, 4, f.name, f"{f.cubes} cubes on top of the skin, staff {f.weapon_quads} quads. Staff held at the grip point and angle of the item file."); im.save(os.path.join(HERE, "..", f"look_{n}.png")); ims.append(im)
o = Image.new("RGB", (ims[0].width, sum(i.height for i in ims))); [o.paste(im, (0, i * ims[0].height)) for i, im in enumerate(ims)]; o.save(os.path.join(HERE, "..", "look_before_after.png"))
