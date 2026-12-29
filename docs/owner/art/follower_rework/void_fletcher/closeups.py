"""All sheets of the look: before.png, after.png (same camera, same scale), before_after.png, after_details.png.  python3 -B closeups.py [draft]"""
import os, sys
from figure import HERE, P, Fletcher, drawn, vanilla
from PIL import Image
OUT = sys.argv[2] if len(sys.argv) > 2 else HERE; at = lambda n: os.path.join(OUT, n); rest = Fletcher(os.path.join(HERE, "after.json"))
def tile(f, w, h, yaw, pitch, across, center, pose=None, only=None):
    v = P.View(w, h, yaw, pitch, across, center); keep = f.parts
    if only: f.parts = [q for q in keep if q[0] in only]
    f.draw(v, pose); f.parts = keep; return v.image()
VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))
def look(f, name): P.sheet([(l, tile(f, 460, 560, y, p, 2.45, (.04, 1.16, 0))) for l, y, p in VIEWS], 4, f.name, f"{f.cubes} cubes on top of the skin" + (f", weapon {f.weapon_quads} quads" if hasattr(f, "weapon_quads") else "") + ".  Before and after: same camera, same scale.").save(at(name))
def details():
    aim, van = drawn(), vanilla(); W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}; S = lambda *a, **k: tile(a[0], 480, 480, *a[1:], **k); T = [
        ("head", S(rest, 0, 3, 1.15, (0, 1.65, 0), only=("head", "body"))), ("head, her left", S(rest, -40, 6, 1.3, (0, 1.6, 0), only=("head", "body"))), ("hand on the grip, front", S(rest, 8, 4, .95, (-.4, .92, .35))), ("hand on the grip, her right", S(rest, 78, 4, 1.3, (-.4, .95, .3))),
        ("bow drawn, designed pose", S(aim, 24, 6, 2.7, (-.3, 1.2, .2))), ("bow drawn, close", S(aim, 4, 8, 1.75, (-.4, 1.35, .2))), ("bow drawn, from behind", S(aim, 150, 10, 2.9, (-.3, 1.2, 0))), ("today's game pose (vanilla bow pose)", S(van, 40, 8, 2.6, (0, 1.2, .3))),
        ("walk, one way", S(rest, -40, 10, 2.7, (0, 1.15, 0), W)), ("walk, other way", S(rest, 40, 10, 2.7, (0, 1.15, 0), X)), ("back", S(rest, 165, 10, 2.3, (.1, 1.3, 0))), ("behind, her right", S(rest, -150 + 360, 12, 2.5, (0, 1.2, 0)))]
    P.sheet(T, 4, "Void Fletcher AFTER (proposal): close views, hand on the grip, bow drawn, 45 degree walk check", "Skin and pieces script-made; bow scripted in the Blender Python module.").save(at("after_details.png"))
if __name__ == "__main__":
    look(rest, "after.png")
    if "draft" not in sys.argv: look(Fletcher(os.path.join(HERE, "before.json")), "before.png")
    a, b = Image.open(os.path.join(HERE if "draft" in sys.argv else OUT, "before.png")), Image.open(at("after.png")); o = Image.new("RGB", (max(a.width, b.width), a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save(at("before_after.png")); details()
