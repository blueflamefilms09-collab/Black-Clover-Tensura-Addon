"""All sheets of the look and the harpoon (offline renders):  python3 -B sheets.py [before|details|weapon ...]"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); os.chdir(HERE)
import json, preview as P
import numpy as np
from PIL import Image
V = P.V; W = "../weapon/abyss_harpoon"; NOTE = "Skin, beard, hood, armour and cloth script-made; the harpoon modelled in the Blender Python module."
def tile(f, w, h, yaw, pitch, across, c, pose=None, bare=False):
    v = P.View(w, h, yaw, pitch, across, c); keep = f.parts
    if bare: f.parts = [p for p in keep if p[3].shape[1] != 256]
    f.draw(v, pose); f.parts = keep; return v.image()
def alone(stage, w, h, yaw, pitch, across, c=(0, 0, 0), lay=True):
    """the weapon alone, lying with its point to the right (or upright)"""
    v = P.View(w, h, yaw, pitch, across, c); rows = [l.split() for l in open(W + stage + ".txt")]; T, G = (np.asarray(Image.open(W + e + ".png").convert("RGBA"), float) for e in ("", "_glow")); qs = [(int(r[1]), V([float(x) for x in r[2:22]]).reshape(4, 5), V([float(x) for x in r[22:25]])) for r in rows if r and r[0] == "q"]
    M = V([[0, 1, 0], [1, 0, 0], [0, 0, -1]]) if lay else np.eye(3)
    for l, q, n in sorted(qs, key=lambda q: q[0] == 2):
        p = (q[:, :3] - (0, 60, 0)) @ M.T / 50; n = M @ n; im = G if l == 2 else T; uv = q[:, 3:5] * im.shape[1] / 128
        if l != 2: v.quad(p, uv, im, min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
        elif n @ (v.eye - p.mean(0)) > 0: v.quad(p + n * .002, uv, im * (1, 1, 1, .45), 1., "add")
    return v.image()
def stack(name, *rows): o = Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows)), (18, 20, 28)); [o.paste(r, (0, sum(q.height for q in rows[:i]))) for i, r in enumerate(rows)]; o.save("../" + name); print(name, o.size)
if __name__ == "__main__":
    want = sys.argv[1:] or ["before", "details", "weapon"]; new = P.Follower("after.json"); C = (0, 1.3, 0); VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)); w = new.weapon_quads
    pv = V(P.PIVOT["arm_r"]) * (1, 1, -1) / 16; s = json.load(open("after.json"))["weapons"][0]; a, c = np.radians((s["tilt"], s["twist"])); tip, edge = V(0, np.cos(a), np.sin(a)), V(0, -np.sin(a), np.cos(a)); e = edge * np.cos(c) + np.cross(edge, tip) * np.sin(c); M = P.turn(new.pose["arm_r"]) @ np.stack([-e, tip, np.cross(-e, tip)], 1); print("tip points", M[:, 1].round(2), " down in the mesh", (M.T @ V(0, -1, 0)).round(2))
    near = [q for q in new.parts if q[3].shape[1] == 256 and q[0] == "arm_r"]; fist = V(-5, 13.2, .32) / 16; ax = np.stack([-e, tip, np.cross(-e, tip)], 1)[:, 1]; rel = np.concatenate([q[1] for q in near]) - fist; al = rel @ ax; off = np.linalg.norm(rel - np.outer(al, ax), axis=1)[np.abs(al) < .12]; assert len(off) == 0 or off.max() < .06, "the grip is not in the middle of the fist"
    if "before" in want:
        row = lambda f, foot: P.sheet([(l, tile(f, 560, 620, y, p, 4.2, (0, 1.3, .62) if y == 90 else (-.45, 1.3, 0) if y == 0 else C)) for l, y, p in VIEWS] + [("weapon in hand", tile(f, 560, 620, 70, 6, 3.1, (-.6, 1.3, .95)))], 5, f.name, foot)
        stack("look_before_after.png", row(P.Follower("before.json"), "No cubes, no weapon of their own. Same camera and scale below."), row(new, f"{new.cubes} cubes on top of the skin (75 allowed), harpoon {w} quads (limit 1500), {s['length']} blocks long.  " + NOTE))
    if "details" in want:
        S = lambda *a, **k: tile(new, 520, 520, *a, **k); X = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; Y = {"arm_r": [-45, 6, 0], "arm_l": [45, 6, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]}; low = {"arm_r": [0, 6, 0]}
        T = [("face", S(0, 3, 1.3, (0, 1.78, 0), low, bare=True)), ("face, their left", S(-38, 8, 1.5, (0, 1.75, 0), low, bare=True)), ("belt heart, chain, net", S(14, 4, 1.2, (0, .72, .1), low, bare=True)),
             ("fist on the grip, front", S(-12, 4, 1.2, (-.45, 1.0, .35))), ("fist on the grip, their right", S(64, -8, 1.3, (-.5, 1.05, .4))), ("fist from behind", S(160, 14, 1.4, (-.5, 1.0, .2))),
             ("back", S(172, 10, 2.7, (0, 1.3, 0), low, bare=True)), ("bone shoulder, their left", S(-80, 12, 1.9, (0, 1.35, 0), low, bare=True)), ("from above", S(-30, 42, 2.8, (0, 1.4, 0), low, bare=True)),
             ("arms and legs at 45 degrees", S(-40, 8, 3.1, (0, 1.25, 0), X, bare=True)), ("45 degrees, the other way", S(40, 8, 3.1, (0, 1.25, 0), Y, bare=True)), ("whole figure, their left", S(-40, 8, 4.8, (-.35, 1.4, .5)))]
        P.sheet(T, 3, "Abyss Harpooner (proposal): close views", "Poses set by hand, not the game's clips. In some tiles the harpoon is left out to show what is behind it.").save("../look_details.png")
    if "weapon" in want:
        B = [("side", alone("", 1500, 430, 0, 0, 3.7)), ("three-quarter", alone("", 1500, 430, 28, 22, 3.7)), ("from above", alone("", 1500, 430, 0, 88, 3.7)), ("drawn back into the reel, ready to shoot (_pull3)", alone("_pull3", 1500, 430, 16, 14, 3.7))]
        n3 = sum(l.startswith("q ") for l in open(W + "_pull3.txt")); P.sheet(B, 1, "Fathomtooth, the Abyss Harpooner's harpoon (proposal)", f"Modelled in the Blender Python module, colours painted by script. {w} quads, {n3} drawn (limit 1500), {s['length']} blocks long in the hand.").save("../weapon.png")
