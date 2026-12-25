"""Every sheet of this folder, with the shared preview tool. python3 -B render.py [look] [motion] [effects]   OFFLINE RENDERS, not the game."""
import json, math, os, sys, tempfile
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path[:0] = [D, os.path.join(D, "..", "_tool")]
import numpy as np
src = open(os.path.join(D, "..", "_tool", "preview.py")).read(); assert src.count("s / 60") == 1      # the shared tool, untouched: only its ground haze starts farther away here, or a 24-block lane has no ground
import types; P = types.ModuleType("preview_far"); P.__file__ = os.path.join(D, "..", "_tool", "preview.py"); exec(compile(src.replace("s / 60", "s / 260"), P.__file__, "exec"), P.__dict__)
from PIL import Image
at = lambda n: os.path.join(D, n); FX = ("eternal_daybreak", "aegis_of_morning", "judgement_beam")

class Placed(P.Follower):
    """the tool's follower, plus "at": (offset, lean forward in degrees) in the pose, for a dash or a leap."""
    def draw(self, view, pose=None):
        pose = dict(pose or {}); off, lean = pose.pop("at", ((0, 0, 0), 0)); a = math.radians(lean); M = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]); off = np.array(off, float)
        class Moved: eye, light = (view.eye - off) @ M, view.light; quad = staticmethod(lambda pts, *r, **k: view.quad(pts @ M.T + off, *r, **k))
        super().draw(Moved, pose)
P.Follower = Placed

def row(f, title, foot, across=3.3, cy=1.3):
    tiles = []
    for label, yaw, pitch in (("front", 0, 5), ("three-quarter", 38, 12), ("right side", 90, 5), ("back", 180, 5)): v = P.View(480, 480, yaw, pitch, across, (0, cy, .12 if yaw == 90 else 0)); f.draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, 4, title, foot)
def stack(ims, path): o = Image.new("RGB", (max(i.width for i in ims), sum(i.height for i in ims)), (18, 20, 28)); y = 0; [(o.paste(i, (0, y)), y := y + i.height) for i in ims]; o.save(path); print("wrote", path, o.size)

# idle motion: (piece bone, cubes from..to, pivot, degrees [x, y, z], ticks per swing, phase). The same numbers go into the port
SWAY = {"halo": ("armorBody", 0, 15, (0, 30.5, 7.7), (0, 0, 0), 160, 0), "wing_r": ("armorBody", 16, 23, (-2.4, 20, 4), (0, 9, 3), 60, 0), "wing_l": ("armorBody", 24, 31, (2.4, 20, 4), (0, -9, -3), 60, 0), "cape": ("armorBody", 32, 35, (0, 23.8, 2.9), (4, 0, 1.5), 72, 1), "sash": ("armorBody", 36, 36, (4.4, 12.6, .6), (6, 0, 5), 48, 2)}
def moved(t, walk=0.):
    """after.json with the groups turned as they stand at tick t; the halo turns steadily (one ray step = 45 degrees in 160 ticks)"""
    tmp = tempfile.mkdtemp(); src = json.load(open(at("dawnbreaker_parts.geo.json"))); bones = src["minecraft:geometry"][0]["bones"]; body = next(b for b in bones if b["name"] in ("armorBody", "x_body")); cubes = body["cubes"]; body["cubes"] = []
    body["cubes"] = [c for i, c in enumerate(cubes) if not any(a <= i <= b for _, a, b, *_ in SWAY.values())]
    for n, (_, a, b, pv, d, T, ph) in SWAY.items():
        w = math.sin(math.tau * t / T + ph); r = [d[0] * w + walk * {"cape": 16, "sash": 14}.get(n, 0), d[1] * w, d[2] * w]
        if n == "halo": r = [0, 0, 45 * t / T]
        bones.append({"name": "body_" + n, "parent": body["name"], "pivot": list(pv), "rotation": r, "cubes": cubes[a:b + 1]})
    q = os.path.join(tmp, "p.geo.json"); json.dump(src, open(q, "w")); s = json.load(open(at("after.json"))); s["skin"] = at(s["skin"])
    for p in s["pieces"]: p.update({k: at(p[k]) for k in ("geo", "tex", "glow")})
    s["pieces"][0]["geo"] = q
    for w in s["weapons"]: w.update({k: at(w[k]) for k in ("mesh", "tex", "glow")})
    if walk: s["pose"] = {"arm_r": [45, 8, 0], "arm_l": [-45, 8, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}
    j = os.path.join(tmp, "f.json"); json.dump(s, open(j, "w")); return P.Follower(j)

if __name__ == "__main__":
    want = sys.argv[1:] or ["look", "motion", "effects"]
    if "look" in want:
        ims = []
        for n in ("before", "after"): f = P.Follower(at(n + ".json")); ims.append(row(f, f.name, f"{f.cubes} cubes on top of the skin, weapon {f.weapon_quads} quads. Both rows at the same scale; sword angle = the game's own display angle."))
        stack(ims, at("look_before_after.png"))
    if "motion" in want:
        tiles = []
        for label, t, walk, yaw in (("idle, tick 0", 0, 0, 205), ("idle, tick 15", 15, 0, 205), ("idle, tick 45", 45, 0, 205), ("limbs at 45 degrees", 10, 1., 55)): v = P.View(480, 480, yaw, 8, 3.3, (0, 1.3, 0)); moved(t, walk).draw(v); tiles.append((label, v.image()))
        P.sheet(tiles, 4, "Dawnbreaker Knight: wings, halo, cape and sash move on their own", "Angles and speeds are in DESIGN.md.").save(at("motion.png")); print("wrote motion.png")
    for n in FX:
        if "effects" in want or n in want: P.effect(at(f"fx_{n}.py"), at("after.json")).save(at(f"fx_{n}.png")); print("wrote", n, flush=True)
