"""Makes every sheet of this folder with the shared preview tool. python3 -B render.py [look] [motion] [effects]   OFFLINE RENDERS, not the game."""
import json, math, os, sys, tempfile
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path[:0] = [D, os.path.join(D, "..", "_tool")]
import numpy as np, preview as P
from PIL import Image
at = lambda n: os.path.join(D, n)

class Placed(P.Follower):
    """the tool's follower, plus "at": (offset, spin, lean forward, in degrees) in the pose, for a dash and a spin."""
    def draw(self, view, pose=None):
        pose = dict(pose or {}); off, spin, lean = (*pose.pop("at", ((0, 0, 0), 0)), 0)[:3]; a = math.radians(spin); M = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]]) @ P.turn([-lean, 0, 0]); off = np.array(off, float)
        class Moved: eye, light = (view.eye - off) @ M, view.light; quad = staticmethod(lambda pts, *r, **k: view.quad(pts @ M.T + off, *r, **k))
        super().draw(Moved, pose)
    def mesh(self, path, tex, glow, length, grip, place, hand):
        """the game's hand point (vanilla ItemInHandLayer: 1 out, 10 down, 2 forward from the shoulder, in pixels) in place of the tool's"""
        d = np.array([1 / 16 * (1 if hand == "arm_l" else -1), -10 / 16 + .55, 2 / 16 - .02]); super().mesh(path, tex, glow, length, grip, lambda p: place(p) + d, hand)
P.Follower = Placed

def stack(ims, path): o = Image.new("RGB", (max(i.width for i in ims), sum(i.height for i in ims)), (18, 20, 28)); y = 0; [(o.paste(i, (0, y)), y := y + i.height) for i in ims]; o.save(path); print("wrote", path, o.size)

# idle motion: degrees [forward/back, turn, sideways], and ticks for one full swing. The same numbers go into the port
SWAY = {"sway_hair": ((5, 0, 4), 70, 0.), "sway_ribbon": ((9, 0, 8), 44, 1.1), "sway_coat": ((4, 0, 2.5), 60, 2.), "sway_charm": ((3, 0, 9), 36, .5)}
def moved(t, walk=0.):
    tmp = tempfile.mkdtemp(); s = json.load(open(at("after.json")))
    for p in s["pieces"]:
        g = json.load(open(at(p["geo"])))
        for b in g["minecraft:geometry"][0]["bones"]:
            if b["name"] in SWAY: d, T, ph = SWAY[b["name"]]; w = math.sin(math.tau * t / T + ph); b["rotation"] = [d[0] * w + walk * {"sway_hair": 14, "sway_ribbon": 20, "sway_coat": 22}.get(b["name"], 4), 0, d[2] * math.sin(math.tau * t / T + ph + 1.3)]
        q = os.path.join(tmp, os.path.basename(p["geo"])); json.dump(g, open(q, "w")); p["geo"] = q; p["tex"], p["glow"] = at(p["tex"]), at(p["glow"])
    s["skin"] = at(s["skin"])
    for w in s["weapons"]: w.update({k: at(w[k]) for k in ("mesh", "tex", "glow")})
    if walk: s["pose"] = {"arm_r": [45, 8, 0], "arm_l": [-45, 8, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}
    q = os.path.join(tmp, "f.json"); json.dump(s, open(q, "w")); return P.Follower(q)

want = sys.argv[1:] or ["look", "motion", "effects"]
def look(spec):
    """like the tool's look, with room for the whole sword and a row of close-ups. Same cameras for before and after."""
    f = P.Follower(at(spec)); tiles = []
    for label, yaw, pitch, across, c in (("front", 0, 5, 2.4, (0, 1.2, 0)), ("three-quarter", 35, 14, 2.4, (0, 1.2, 0)), ("right side", 90, 5, 3.0, (0, 1.2, .08)), ("back", 180, 5, 2.4, (0, 1.2, 0)), ("left side", 270, 5, 3.0, (0, 1.2, .08)),
                                         ("face and plate", 14, 6, 1.1, (0, 1.5, 0)), ("right hand, Waxing", 62, 12, .95, (-.6, .95, .35)), ("left hand, Waning", -62, 12, .95, (.5, .9, .1)), ("belt and left hip", 0, 6, 1.2, (.1, .72, 0)), ("belt and back strap", 200, 10, 1.25, (0, 1.15, 0))):
        v = P.View(440, 500, yaw, pitch, across, c); f.draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, 5, f.name, f"{f.cubes} cubes on top of the skin, both swords together {1672 if 'AFTER' in f.name else 2376} quads")
if "look" in want: stack([look("before.json"), look("after.json")], at("look_before_after.png"))
if "motion" in want:
    tiles = []
    for label, t, walk, yaw in (("idle, tick 0, front", 0, 0, 0), ("idle, tick 24", 24, 0, 0), ("idle, tick 48", 48, 0, 0), ("idle, tick 24, back", 24, 0, 180),
                                ("largest walking swing, front", 10, 1., 0), ("same, 45 degrees", 10, 1., 45), ("same, left side", 10, 1., 270), ("same, back", 10, 1., 180)):
        v = P.View(440, 500, yaw, 8, 2.9 if yaw == 270 else 2.4, (0, 1.2, 0)); moved(t, walk).draw(v); tiles.append((label, v.image()))
    P.sheet(tiles, 4, "Moonblade Dancer: tail, headband ends, coat and moon charm move on their own", "Limbs at 45 degrees in the lower row. Angles and speeds are in DESIGN.md.").save(at("motion.png")); print("wrote motion.png")
if "effects" in want:
    for n in ("lunar_eclipse", "eclipse_step", "moonlit_waltz"): P.effect(at(f"fx_{n}.py"), at("after.json")).save(at(f"fx_{n}.png")); print("wrote", n)
