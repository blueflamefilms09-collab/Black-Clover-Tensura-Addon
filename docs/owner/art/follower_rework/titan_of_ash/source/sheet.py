"""The Titan's sheets on the shared tool (../../_tool/preview.py, not changed).   python3 -B sheet.py quick | pair | details | weapon [out.png]"""
import json, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); TOP = os.path.join(HERE, ".."); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
from preview import np, Image
A, B = (os.path.join(HERE, n + ".json") for n in ("after", "before")); WIDE = 3.0; STEP = {"arm_r": [45, 8, 0], "arm_l": [-45, 8, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; BACK = {k: [-v[0], *v[1:]] for k, v in STEP.items()}
def shot(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
def look(f, foot): return P.sheet([(n, shot(f, 400, 560, y, p, WIDE, (0, 1.68, 0))) for n, y, p in (("front", 0, 5), ("three-quarter, their right", 35, 10), ("three-quarter, the shield side", -38, 10), ("side", 90, 5), ("back", 180, 5))], 5, f.name, foot)
def alone(f, keep): g = P.Follower.__new__(P.Follower); g.__dict__.update(f.__dict__); g.parts = [q for i, q in enumerate(f.parts) if keep(i, q)]; return g
def pair(): f = P.Follower(A); a, b = look(P.Follower(B), "Same camera and scale as below."), look(f, f"{f.cubes} cubes on top of the skin (85 allowed), shield {f.weapon_quads} quads (1500 allowed). Skin, stone and robe script-made (skin_kit.py); the shield modelled by script in Blender (bpy)."); o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); return o
def details():
    f = P.Follower(A); body = len(f.parts) - f.weapon_quads; bare = alone(f, lambda i, q: i < body); arm = alone(f, lambda i, q: q[0] == "arm_l"); t = lambda n, g, *k: (n, shot(g, 460, 440, *k))
    return P.sheet([t("face", bare, 0, 3, 1.15, (0, 1.75, 0)), t("face, three-quarter", bare, -32, 6, 1.15, (0, 1.75, 0)), t("crown and smoke", bare, 30, 14, 2.1, (.1, 2.5, .0)), t("open hand", f, 8, 0, 1.3, (-.55, 1.55, .5)),
                    t("back", f, 180, 6, 2.6, (0, 1.2, 0)), t("the fist on the grip (left arm and shield alone)", arm, 165, 14, 1.25, (.5, .95, .3)), t("the grip from above, armour of the arm hidden", alone(f, lambda i, q: i >= body or (q[0] == "arm_l" and i < 72)), 150, 48, 1.4, (.5, .95, .3)), t("skirt, sash and feet", bare, 12, 6, 1.6, (0, .55, 0)),
                    t("45 degrees: right arm, left leg", f, 40, 8, 3.4, (0, 1.6, 0), STEP), t("the same from behind", f, 205, 8, 3.4, (0, 1.6, 0), STEP), t("45 degrees, the other way", f, -40, 8, 3.4, (0, 1.6, 0), BACK), t("the same from behind", f, 160, 8, 3.4, (0, 1.6, 0), BACK)], 4, "Titan of Ash: details, and arms and legs at 45 degrees", "Proposal.")
def weapon():
    f = P.Follower(A); body = len(f.parts) - f.weapon_quads; g = alone(f, lambda i, q: i >= body); c = np.concatenate([q[1] for q in g.parts]); c = (c.min(0) + c.max(0)) / 2; g.pose = {}; lean = json.load(open(A))["weapons"][0]["tilt"]; t = lambda n, y, p: (n, shot(g, 520, 620, y, p, 1.75, c, {"arm_l": [lean, 0, 0]}))
    c = c + (0, .02, .1); return P.sheet([t("front: gate, sun wheel, arrow slits, the crack", -30, 4), t("side", 45, 10), t("behind: bar for the fist, hide strap for the forearm", 158, 16), ("on the arm", shot(f, 520, 620, -24, 6, 3.1, (0, 1.68, 0)))], 4, "The Ashen Keep: the front of a bronze tower, worn as a shield", f"{f.weapon_quads} quads of 1500. Modelled by script in Blender (bpy), pixels painted by script.")
if __name__ == "__main__":
    m = sys.argv[1]; out = sys.argv[2] if len(sys.argv) > 2 else os.path.join(TOP, {"pair": "look_before_after.png", "details": "look_details.png", "weapon": os.path.join("weapon", "weapon.png")}[m])
    im = {"pair": pair, "details": details, "weapon": weapon, "quick": lambda: look(P.Follower(A), "")}[m](); im.save(out); print("wrote", out, im.size)
