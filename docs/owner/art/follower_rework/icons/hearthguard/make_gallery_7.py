"""gallery_7: the eight icons of each of the six SR followers, checked against the skill rows in the mod. usage: python make_gallery_7.py"""
import os, sys, re; sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import make_gallery as g
from make_gallery import *
CARDS = ("hearthguard", "thornbow", "dusk_acolyte", "ironvine", "sparkwright", "mistwalker")
java = dict(re.findall(r'\b(?:extra|unique|a)\("(\w+)",\s*"([^"]*)"', open(os.path.join(JAVA, "skill/kit/KitRowsSr2.java"), encoding="utf-8").read()))
sk = {c: re.findall(r'\("(\w+)", "([^"]*)", "(Extra|Unique)"', open(os.path.join(HERE, c, "make_icons.py"), encoding="utf-8").read()) for c in CARDS}
bad, frames = check(sk, False)
bad += [f"{sid}: {name} is not the name in the mod ({java.get(sid)})" for v in sk.values() for sid, name, _ in v if java.get(sid) != name] + [f"{c}: not 1 Extra and 7 Unique" for c in CARDS if [r[2] for r in sk[c]] != ["Extra"] + ["Unique"] * 7]
print("\n".join(bad) or f"all checks passed, {len(frames)} icons"); assert not bad
def page7(f):                                            # the shared page, with this page's own title
    im = page(CARDS, 7, f, sk, names(), frames, False); d = ImageDraw.Draw(im); d.rectangle((0, 0, im.width, TOP - 4), fill=(20, 22, 32)); d.text((16, 10), "Follower skill icons, 7: the six SR followers", font=font(20), fill=GOLD)
    d.text((16, 38), "Each: the Extra row (still), the Unique row, its six wheel attacks (moving). Not in the mod yet. Preview only, scripted pixel art.", font=font(12, False), fill=(170, 176, 198)); return im
out = os.path.join(HERE, "gallery_7"); page7(None).save(out + ".png", optimize=True); gif([page7(f) for f in range(F)], out + ".gif"); mb = os.path.getsize(out + ".gif") / 1e6; print(out + ".gif", f"{mb:.2f} MB"); assert mb < 8
