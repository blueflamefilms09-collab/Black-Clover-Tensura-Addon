"""All pictures of this folder (offline renders):  python3 -B sheets.py [look] [details] [weapon]     nothing named = all"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
from PIL import Image
OUT = os.path.join(HERE, ".."); at = lambda n: os.path.join(HERE, n)
VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)); REST = {"arm_r": [4, 5, 0], "arm_l": [4, 5, 0]}
def tile(f, w, h, yaw, pitch, across, c, pose=None, held=True, only=False):
    """held = with the phoenix; only = nothing but the phoenix"""
    v = P.View(w, h, yaw, pitch, across, c); keep = f.parts; q = len(keep) - getattr(f, "weapon_quads", 0); f.parts = keep[q:] if only else keep if held else keep[:q]
    f.draw(v, pose); f.parts = keep; return v.image()
def stack(name, *rows):
    o = Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows)), (18, 20, 28)); y = 0
    for r in rows: o.paste(r, (0, y)); y += r.height
    o.save(os.path.join(OUT, name)); print(name, o.size)
if __name__ == "__main__":
    want = sys.argv[1:] or ["look", "details", "weapon"]; now, new = P.Follower(at("before.json")), P.Follower(at("after.json")); C = (.12, 1.32, 0)
    foot = f"{new.cubes} cubes on top of the skin, phoenix and bowl {new.weapon_quads} quads (limit 1500). Skin, hair and robe script-made; phoenix and bowl modelled in the Blender Python module."
    if "look" in want:
        row = lambda f, t: P.sheet([(l, tile(f, 520, 620, y, p, 2.8, C)) for l, y, p in VIEWS], 4, f.name, t); stack("look_before_after.png", row(now, "Same camera and scale below."), row(new, foot))
    if "details" in want:
        W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}; S = lambda *a, **k: tile(new, 520, 520, *a, **k)
        T = [("face", S(0, 2, 1.1, (0, 1.76, 0), held=False)), ("face, their right: flower pins and tassels", S(50, 8, 1.35, (0, 1.78, 0), held=False)), ("face, their left: hairpins and red cord", S(-42, 8, 1.6, (0, 1.85, 0), held=False)),
             ("hands on the bowl, front", S(0, 0, 1.0, (0, .93, .5))), ("hands on the bowl, their right", S(80, 4, 1.2, (-.2, .95, .4))), ("hands on the bowl, from below", S(24, -26, 1.1, (0, .9, .45))),
             ("robe without the phoenix", S(0, 4, 2.3, (0, 1.05, 0), held=False)), ("back", S(180, 6, 2.4, (0, 1.15, 0), held=False)), ("from above, their left", S(-130, 30, 2.4, (0, 1.15, 0))),
             ("arms and legs at 45 degrees", S(40, 8, 2.6, (0, 1.1, 0), W, held=False)), ("45 degrees, other way", S(-40, 8, 2.6, (0, 1.1, 0), X, held=False)), ("the same from behind", S(215, 8, 2.6, (0, 1.1, 0), W, held=False))]
        P.sheet(T, 3, "Phoenix Vestal (proposal): close views", "The arms do not swing in the mod while both hands carry the bowl; the 45 degree poses are a test for cloth that cuts through.").save(os.path.join(OUT, "look_details.png")); print("look_details.png")
    if "weapon" in want:
        c = (0, 1.28, .6); S = lambda *a, **k: tile(new, 640, 600, *a, **k)
        T = [("front", S(0, 4, 2.2, c, only=True)), ("three-quarter", S(38, 16, 2.2, c, only=True)), ("their right side", S(90, 4, 2.2, c, only=True)), ("from behind, as the Vestal sees it", S(180, 24, 2.2, c, only=True)), ("close: head, breast, bowl", S(-18, 6, .95, (0, 1.17, .6), only=True)), ("in the hands", S(20, 8, 1.7, (0, 1.15, .45)))]
        P.sheet(T, 3, "The living phoenix in its bowl of fire (proposal)", f"Modelled in the Blender Python module, colours painted by script. {new.weapon_quads} quads. The fire tongues in the bowl walk round the bird.").save(os.path.join(OUT, "weapon.png")); print("weapon.png")
