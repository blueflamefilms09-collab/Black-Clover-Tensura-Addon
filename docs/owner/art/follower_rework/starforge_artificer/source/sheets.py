"""All pictures of the Starforge Artificer (offline renders):  python3 -B sheets.py [before details weapon]   -> ../look_before_after.png, ../look_details.png, ../weapon.png"""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
from PIL import Image
OUT = os.environ.get("SHEET_OUT") or os.path.join(HERE, ".."); W = os.path.join(HERE, "..", "weapon", "starforge_hammer"); C = (0, 1.24, 0)
NOTE = "Hammer modelled in the Blender Python module; skin, hair, armour and cloth script-made."
def tile(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
def bare(w, h, yaw, pitch, across, c=(0, 0, 0), turn=0):
    """the hammer alone, upright, lit like the follower; what glows is drawn full bright, as the mod's additive layer does"""
    import numpy as np, math
    v = P.View(w, h, yaw, pitch, across, c); T, G = (np.asarray(Image.open(W + e).convert("RGBA"), float) for e in (".png", "_glow.png")); late = []
    for r in (l.split() for l in open(W + ".txt")):
        if r[0] != "q": continue
        q = np.array([float(x) for x in r[2:22]]).reshape(4, 5); p = (q[:, :3] - (0, 28, 0)) / 40; n = P.unit([float(x) for x in r[22:25]]); uv = q[:, 3:5] * T.shape[1] / 128; l = int(r[1])
        if l != 2: v.quad(p, uv, T, 1 if l > 2 else min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
        elif n @ (v.eye - p.mean(0)) > 0: late.append((p + n * .002, uv))
    for p, uv in late: v.quad(p, uv, G, 1., "add")
    return v.image()
if __name__ == "__main__":
    want = sys.argv[1:] or ["before", "details", "weapon"]; os.chdir(HERE); new = P.Follower("after.json")
    layer = [int(l.split()[1]) for l in open(W + ".txt") if l.startswith("q ")]; n = len(new.parts) - len(layer); new.parts[n:] = [(*p[:4], "glow") if l > 2 else p for l, p in zip(layer, new.parts[n:])]      # the star is full bright in the mod (turning layer + its light)
    S = lambda *a, **k: tile(new, 520, 520, *a, **k)
    if "before" in want or "after" in want:
        row = lambda f, foot: P.sheet([(l, tile(f, 520, 600, y, p, 3.0, (-.3, 1.26, 0))) for l, y, p in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))], 4, f.name, foot)
        a = row(new, f"{new.cubes} cubes on top of the skin (75 allowed), hammer {new.weapon_quads} quads (1500 allowed).  " + NOTE)
        if "after" in want: a.save(os.path.join(OUT, "after.png"))
        else: b = row(P.Follower("before.json"), "No cubes of their own. Same camera and scale below."); o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(b, (0, 0)); o.paste(a, (0, b.height)); o.save(os.path.join(OUT, "look_before_after.png"))
    if "details" in want:
        low = {"arm_r": [10, 14, 0], "arm_l": [8, 10, 0]}; X = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; Y = {k: [-v[0], v[1], 0] for k, v in X.items()}; fist = (-.55, 1.05, .35)
        T = [("face", S(0, 2, 1.3, (0, 1.8, 0), low)), ("face, their left", S(-38, 8, 1.6, (0, 1.72, 0), low)), ("chest, harness and belt", S(-8, 4, 1.15, (0, 1.0, .1), low)),
             ("hand on the grip, front", S(0, 4, .95, fist)), ("hand on the grip, from behind", S(150, 8, .95, fist)), ("back: star-anvil in the harness", S(172, 12, 1.5, (0, 1.2, -.3))),
             ("mechanical forge arm", S(-62, 6, 1.3, (.5, 1.05, .2))), ("arms and legs at 45 degrees", S(-40, 8, 2.75, C, X)), ("45 degrees, other way", S(40, 8, 2.75, C, Y)), ("hammer lifted", S(-24, 4, 3.1, (0, 1.6, 0), {"arm_r": [128, 24, 0], "arm_l": [30, 16, 0]})), ("from above, their left", S(-125, 32, 2.6, C)), ("tools and star pendant", S(52, 4, 1.2, (-.2, .62, .1), {"arm_r": [128, 24, 0], "arm_l": [8, 10, 0]}))]
        P.sheet(T, 3, "Starforge Artificer (proposal): close views", NOTE).save(os.path.join(OUT, "look_details.png"))
    if "weapon" in want:
        n = new.weapon_quads; r = P.sheet([("side", bare(640, 760, 0, 0, 1.56, (0, .02, 0))), ("three-quarter", bare(640, 760, 38, 16, 1.56, (0, .02, 0))), ("the striking face", bare(640, 760, 90, 0, 1.56, (0, .02, 0))), ("the caged star", bare(640, 760, 24, 10, .8, (0, .55, 0))), ("from above", bare(640, 760, -35, 48, 1.3, (0, .1, 0))), ("in the hand", tile(new, 640, 760, 24, 8, 1.7, (-.45, 1.35, .2)))], 3, "Caged Morning, the star hammer (proposal)", f"Modelled in the Blender Python module, pixels painted by script. {n} quads, {json.load(open('after.json'))['weapons'][0]['length']} blocks long."); r.save(os.path.join(OUT, "weapon.png"))
