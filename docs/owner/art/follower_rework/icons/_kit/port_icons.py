"""Puts the approved follower icons into the mod: python3 port_icons.py. The picture each icon replaces is kept once in textures/skill/classic/follower (setting skillIcons.newFollowerIcons = false shows it).
Do not run tools/kit_icons/forge.py for these ids afterwards: it would paint the old pictures again."""
import json, os, shutil, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [HERE, os.path.dirname(HERE)]
import make_gallery as g
from PIL import Image

ASSETS = os.path.join(g.REPO, "src/main/resources/assets/anime_multiverse"); TEX = os.path.join(ASSETS, "textures/skill")
styled, animated = [], []
os.makedirs(os.path.join(TEX, "classic/follower"), exist_ok=True)
for card, rows in sorted(g.skills().items()):
    for sid, _, kind in rows:
        src = os.path.join(g.HERE, "_redraw", card, sid + ".png"); src = src if os.path.exists(src) else os.path.join(g.HERE, card, sid + ".png")      # the approved redraw wins
        live = os.path.join(TEX, sid + ".png"); old = os.path.join(TEX, "classic/follower", sid + ".png")
        if not os.path.exists(old): shutil.copy(live, old)
        im = Image.open(src); styled.append(sid)
        if kind in g.MOVING:
            animated.append(sid); y = 32 * g.STILL.get(sid, 6)
            for ext in ("", ".mcmeta"): shutil.copy(src + ext, os.path.join(TEX, "anim", sid + "_anim.png" + ext))
            im = im.crop((0, y, 32, y + 32))
        im.save(live, optimize=True)
        moving = os.path.join(g.HERE, "_moving_attacks", card, sid + ".png")                    # a wheel attack: its strip moves, the approved still stays the picture for "animations off"
        if os.path.exists(moving):
            animated.append(sid)
            for ext in ("", ".mcmeta"): shutil.copy(moving + ext, os.path.join(TEX, "anim", sid + "_anim.png" + ext))
json.dump({"version": 2, "frametime": 3, "styled": styled, "animated": animated}, open(os.path.join(ASSETS, "skill_icons_followers.json"), "w"), indent=1)
print(len(styled), "icons,", len(animated), "moving")
