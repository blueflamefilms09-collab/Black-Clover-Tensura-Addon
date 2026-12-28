"""gallery_9: the fourteen icons of each of the six SSSR followers, checked against the skill rows in the mod. usage: python make_gallery_9.py"""
import os, sys, re; sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import make_gallery as g
from make_gallery import *
CARDS = ("abyss_harpooner", "stormcaller_regent", "phoenix_vestal", "obsidian_juggernaut", "shadow_ronin", "starforge_artificer")
g.COLS = 5                                               # fourteen icons: five, five and four
src = {c: open(os.path.join(HERE, c, "make_icons.py"), encoding="utf-8").read() for c in CARDS}
java = dict(re.findall(r'\b(?:extra|unique|ultimate|a)\("(\w+)",\s*"([^"]*)"', open(os.path.join(JAVA, "skill/kit/KitRowsSssr2.java"), encoding="utf-8").read()))
sk = {c: re.findall(r'\("(\w+)", "([^"]*)", "(Extra|Unique|Ultimate)"', src[c]) for c in CARDS}
for c in CARDS: STILL.update(eval(re.search(r'^STILL = (\{.*?\})', src[c], re.M | re.S).group(1)))
bad, frames = check(sk, False)
bad += [f"{sid}: {name} is not the name in the mod ({java.get(sid)})" for v in sk.values() for sid, name, _ in v if java.get(sid) != name] + [f"{c}: not 2 Extra, 8 Unique, 4 Ultimate" for c in CARDS if [r[2] for r in sk[c]] != ["Extra"] * 2 + ["Unique"] * 8 + ["Ultimate"] * 4]
px_ = {sid: fr[0].tobytes() for sid, fr in frames.items()}; bad += [f"{a} and {b} are the same picture" for a in px_ for b in px_ if a < b and px_[a] == px_[b]]
print("\n".join(bad) or f"all checks passed, {len(frames)} icons"); assert not bad
def page9(f):                                            # the shared page, with this page's own title
    im = page(CARDS, 9, f, sk, names(), frames, False); d = ImageDraw.Draw(im); d.rectangle((0, 0, im.width, TOP - 4), fill=(20, 22, 32)); d.text((16, 10), "Follower skill icons, 9: the six SSSR followers", font=font(20), fill=GOLD)
    d.text((16, 38), "Each: two Extra rows (still), the Unique row and its seven wheel attacks, the Ultimate row and its three (moving). Preview only, scripted pixel art.", font=font(12, False), fill=(170, 176, 198)); return im
out = os.path.join(HERE, "gallery_9"); page9(None).save(out + ".png", optimize=True); gif([page9(f) for f in range(F)], out + ".gif"); mb = os.path.getsize(out + ".gif") / 1e6; print(out + ".gif", f"{mb:.2f} MB"); assert mb < 8
