"""Makes every sheet of this folder with the shared preview tool. python3 -B render.py [look] [motion] [effects]   OFFLINE RENDERS, not the game."""
import json, math, os, sys, tempfile
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path[:0] = [D, os.path.join(D, "..", "_tool")]
import numpy as np, preview as P
from PIL import Image
at = lambda n: os.path.join(D, n)

class Placed(P.Follower):
    """the tool's follower, plus "at": (offset, spin in degrees) in the pose, for a dash and a spin."""
    def draw(self, view, pose=None):
        pose = dict(pose or {}); off, spin = pose.pop("at", ((0, 0, 0), 0)); a = math.radians(spin); M = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]]); off = np.array(off, float)
        class Moved: eye, light = (view.eye - off) @ M, view.light; quad = staticmethod(lambda pts, *r, **k: view.quad(pts @ M.T + off, *r, **k))
        super().draw(Moved, pose)
P.Follower = Placed

def stack(ims, path): o = Image.new("RGB", (max(i.width for i in ims), sum(i.height for i in ims)), (18, 20, 28)); y = 0; [(o.paste(i, (0, y)), y := y + i.height) for i in ims]; o.save(path); print("wrote", path, o.size)

# idle motion: degrees [forward/back, turn, sideways], and ticks for one full swing. The same numbers go into the port
SWAY = {"sway_hair": ((5, 0, 4), 70, 0.), "sway_ribbon": ((9, 0, 8), 44, 1.1), "sway_coat": ((4, 0, 2.5), 60, 2.), "sway_charm": ((3, 0, 9), 36, .5)}
def moved(t, walk=0.):
    tmp = tempfile.mkdtemp(); s = json.load(open(at("after.json")))
    for p in s["pieces"]:
        g = json.load(open(at(p["geo"])))
        for b in g["minecraft:geometry"][0]["bones"]:
            if b["name"] in SWAY: d, T, ph = SWAY[b["name"]]; w = math.sin(math.tau * t / T + ph); b["rotation"] = [d[0] * w + walk * {"sway_hair": 14, "sway_ribbon": 26, "sway_coat": 16}.get(b["name"], 4), 0, d[2] * math.sin(math.tau * t / T + ph + 1.3)]
        q = os.path.join(tmp, os.path.basename(p["geo"])); json.dump(g, open(q, "w")); p["geo"] = q; p["tex"], p["glow"] = at(p["tex"]), at(p["glow"])
    s["skin"] = at(s["skin"])
    for w in s["weapons"]: w.update({k: at(w[k]) for k in ("mesh", "tex", "glow")})
    if walk: s["pose"] = {"arm_r": [45, 8, 0], "arm_l": [-45, 8, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}
    q = os.path.join(tmp, "f.json"); json.dump(s, open(q, "w")); return P.Follower(q)

want = sys.argv[1:] or ["look", "motion", "effects"]
if "look" in want: stack([P.look(at("before.json")), P.look(at("after.json"))], at("look_before_after.png"))
if "motion" in want:
    tiles = []
    for label, t, walk in (("idle, tick 0", 0, 0), ("idle, tick 20", 20, 0), ("idle, tick 45", 45, 0), ("limbs at 45 degrees", 10, 1.)): v = P.View(390, 520, 125 if not walk else 60, 10, 2.5, (0, 1.15, 0)); moved(t, walk).draw(v); tiles.append((label, v.image()))
    P.sheet(tiles, 4, "Moonblade Dancer: hair, headband ends, coat and moon charm move on their own", "Angles and speeds are in DESIGN.md.").save(at("motion.png")); print("wrote motion.png")
if "effects" in want:
    for n in ("lunar_eclipse", "eclipse_step", "moonlit_waltz"): P.effect(at(f"fx_{n}.py"), at("after.json")).save(at(f"fx_{n}.png")); print("wrote", n)
