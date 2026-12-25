"""Every sheet of this folder, with the shared preview tool. python3 -B render.py [look] [details] [motion] [alternative] [effects]   OFFLINE RENDERS, not the game."""
import json, math, os, sys, tempfile
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path[:0] = [D, os.path.join(D, "..", "_tool")]
import numpy as np
src = open(os.path.join(D, "..", "_tool", "preview.py")).read(); assert src.count("s / 60") == 1 and src.count("(0, -.55, .02)") == 1
# the shared tool, untouched. Two numbers differ here: the ground haze starts farther away, or a 24-block lane has no ground; and the weapon sits in the middle of the fist (x -6, 9 below the shoulder), where the game's grip rule puts it.
# And the glow layer of a weapon is drawn one-sided, as the weapon lane's own sheets do: the Sunbrand's aura is a shell turned inside out, only its rim may show
CULL = "n = n if n @ (view.eye - pts[0]) > 0 else -n"; assert src.count(CULL) == 1
import types; P = types.ModuleType("preview_far"); P.__file__ = os.path.join(D, "..", "_tool", "preview.py"); exec(compile(src.replace("s / 60", "s / 260").replace("(0, -.55, .02)", "((1 if hand[-1] == 'l' else -1) / 16, -9 / 16, 0)").replace(CULL, "away = n @ (view.eye - pts[0]) <= 0; n = -n if away else n\n            if away and mode == 'add': continue"), P.__file__, "exec"), P.__dict__)
from PIL import Image
at = lambda n: os.path.join(D, n); FX = ("eternal_daybreak", "aegis_of_morning", "judgement_beam")

class Placed(P.Follower):
    """the tool's follower, plus "at": (offset, lean forward in degrees) in the pose, for a dash or a leap."""
    def draw(self, view, pose=None):
        pose = dict(pose or {}); off, lean = pose.pop("at", ((0, 0, 0), 0)); a = math.radians(lean); M = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]); off = np.array(off, float)
        class Moved: eye, light = (view.eye - off) @ M, view.light; quad = staticmethod(lambda pts, *r, **k: view.quad(pts @ M.T + off, *r, **k))
        super().draw(Moved, pose)
P.Follower = Placed

def row(f, title, foot, across=3.7, cy=1.5):
    tiles = []
    for label, yaw, pitch in (("front", 0, 5), ("three-quarter", 38, 12), ("right side", 90, 5), ("back", 180, 5)): v = P.View(480, 480, yaw, pitch, across, (0, cy, .12 if yaw == 90 else 0)); f.draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, 4, title, foot)
def stack(ims, path): o = Image.new("RGB", (max(i.width for i in ims), sum(i.height for i in ims)), (18, 20, 28)); y = 0; [(o.paste(i, (0, y)), y := y + i.height) for i in ims]; o.save(path); print("wrote", path, o.size)

def close(f, shots, title, foot, cols=4, size=480):
    tiles = []
    for label, who, yaw, pitch, across, at_ in shots: v = P.View(size, size, yaw, pitch, across, at_); (who or f).draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, cols, title, foot)

# idle motion: (piece bone, cubes from..to, pivot, degrees [x, y, z], ticks per swing, phase). The same numbers go into the port
SWAY = {"halo": ("armorBody", 0, 15, (0, 37.5, 7), (0, 0, 0), 160, 0), "wing_r": ("armorBody", 16, 25, (-3.2, 22.4, 4.4), (0, 9, 3), 60, 0), "wing_l": ("armorBody", 26, 35, (3.2, 22.4, 4.4), (0, -9, -3), 60, 0), "cape": ("armorBody", 36, 41, (0, 23.8, 4), (4, 0, 1.5), 72, 1), "sash": ("armorBody", 42, 42, (4.6, 12.6, .2), (6, 0, 5), 48, 2)}
def moved(t, walk=0.):
    """after.json with the groups turned as they stand at tick t; the halo turns steadily (one ray step = 45 degrees in 160 ticks)"""
    tmp = tempfile.mkdtemp(); src = json.load(open(at("dawnbreaker_parts.geo.json"))); bones = src["minecraft:geometry"][0]["bones"]; body = next(b for b in bones if b["name"] in ("armorBody", "x_body")); cubes = body["cubes"]; body["cubes"] = []
    body["cubes"] = [c for i, c in enumerate(cubes) if not any(a <= i <= b for _, a, b, *_ in SWAY.values())]
    for n, (_, a, b, pv, d, T, ph) in SWAY.items():
        w = math.sin(math.tau * t / T + ph); r = [d[0] * w + walk * {"cape": 8, "sash": 14}.get(n, 0), d[1] * w, d[2] * w]
        if n == "halo": r = [0, 0, 45 * t / T]
        bones.append({"name": "body_" + n, "parent": body["name"], "pivot": list(pv), "rotation": r, "cubes": cubes[a:b + 1]})
    q = os.path.join(tmp, "p.geo.json"); json.dump(src, open(q, "w")); s = json.load(open(at("after.json"))); s["skin"] = at(s["skin"])
    for p in s["pieces"]: p.update({k: at(p[k]) for k in ("geo", "tex", "glow")})
    s["pieces"][0]["geo"] = q
    for w in s["weapons"]: w.update({k: at(w[k]) for k in ("mesh", "tex", "glow")})
    if walk: s["pose"] = {"arm_r": [45, 8, 0], "arm_l": [-45, 8, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}
    j = os.path.join(tmp, "f.json"); json.dump(s, open(j, "w")); return P.Follower(j)

if __name__ == "__main__":
    want = sys.argv[1:] or ["look", "details", "motion", "alternative", "effects"]
    if "look" in want:
        ims = []
        for n in ("before", "after"): f = P.Follower(at(n + ".json")); ims.append(row(f, f.name, f"{f.cubes} cubes on top of the skin, weapon {f.weapon_quads} quads. Both rows at the same scale; sword angle = the game's own display angle."))
        stack(ims, at("look_before_after.png"))
    if "details" in want:
        b, f = P.Follower(at("before.json")), P.Follower(at("after.json")); fist = lambda f: (lambda r, pv: tuple((P.V(-6, 22 - 9, 0) / 16 - pv) @ P.turn(r).T + pv))(f.pose["arm_r"], P.V(-5, 22, 0) / 16)
        g = close(None, [(n + ", " + l, w, y, p, .85, fist(w)) for w, n in ((b, "BEFORE"), (f, "AFTER")) for l, y, p in (("fist from his right", 90, 5), ("fist from the front", 0, 5))], "The hold: today's Sunbrand and the remade one in the same fist, same scale", "Angle 100 degrees to the arm in both; the middle of the fist is 0.17 blocks below the guard in both.")
        s = json.load(open(at("after.json"))); s["weapons"] = []; s["skin"] = at(s["skin"]); [p.update({k: at(p[k]) for k in ("geo", "tex", "glow")}) for p in s["pieces"]]; j = os.path.join(tempfile.mkdtemp(), "bare.json"); json.dump(s, open(j, "w")); bare = P.Follower(j); s["pose"] = {}; json.dump(s, open(j, "w")); down = P.Follower(j)
        a = close(bare, [("head, visor, hinge", None, 30, 8, 1.25, (0, 1.95, 0)), ("head from the front", None, 0, 2, 1.1, (0, 1.9, 0)), ("strap square, arm down, from above", down, 20, 62, 1.0, (-.4, 1.45, 0)), ("hip, belt, sash", None, -25, 5, 1.3, (0, .75, 0))], "Close-ups, sword hidden here so that it covers nothing", "")
        c = close(None, [(f"wing root, {n}", moved(t), 180, 8, 1.9, (0, 1.4, 0)) for n, t in (("at rest", 0), ("swing, forward end", 15), ("swing, back end", 45))] + [("shins and boots, back", f, 160, 8, 1.1, (0, .4, 0))], "Wing roots and cape from behind", "The three wing pictures are the rest pose and both ends of the 9 degree swing.")
        stack([g, a, c], at("look_details.png"))
    if "alternative" in want:
        s = json.load(open(at("after.json"))); s["skin"] = at(s["skin"]); [p.update({k: at(p[k]) for k in ("geo", "tex", "glow")}) for p in s["pieces"]]; s["weapons"] = [{"hand": "r", "mesh": at("dawnlight_plain.txt"), "tex": at("dawnlight_plain.png"), "glow": at("dawnlight_plain_glow.png"), "length": 1.8, "grip": .163, "tilt": 100}]
        j = os.path.join(tempfile.mkdtemp(), "alt.json"); json.dump(s, open(j, "w")); f = P.Follower(j); fist = tuple((P.V(-6, 13, 0) / 16 - P.V(-5, 22, 0) / 16) @ P.turn(f.pose["arm_r"]).T + P.V(-5, 22, 0) / 16)
        close(f, [("front", None, 0, 5, 3.7, (0, 1.5, 0)), ("right side", None, 90, 5, 3.7, (0, 1.5, .12)), ("fist from his right", None, 90, 5, .85, fist), ("fist from the front", None, 0, 5, .85, fist)], "ALTERNATIVE sword, not the main proposal: Dawnlight without the guard feathers, cool silver blade", f"{f.weapon_quads} quads. Same angle and same distance from fist to guard as today's Sunbrand.").save(at("alternative_dawnlight.png")); print("wrote alternative_dawnlight.png")
    if "swing" in want or "look" in want:
        f = P.Follower(at("swing.json")); row(f, f.name, "Arms and legs at 45 degrees, to look for parts that cut through each other.").save(at("swing_check.png")); f = P.Follower(at("after.json")); row(f, f.name, f"{f.cubes} cubes on top of the skin, weapon {f.weapon_quads} quads.").save(at("after.png")); f = P.Follower(at("before.json")); row(f, f.name, f"{f.cubes} cubes on top of the skin, weapon {f.weapon_quads} quads.").save(at("before.png"))
    if "motion" in want:
        tiles = []
        for label, t, walk, yaw in (("idle, tick 0", 0, 0, 205), ("idle, tick 15", 15, 0, 205), ("idle, tick 45", 45, 0, 205), ("limbs at 45 degrees", 10, 1., 55)): v = P.View(480, 480, yaw, 8, 3.7, (0, 1.5, 0)); moved(t, walk).draw(v); tiles.append((label, v.image()))
        P.sheet(tiles, 4, "Dawnbreaker Knight: wings, halo, cape and sash move on their own", "Angles and speeds are in DESIGN.md.").save(at("motion.png")); print("wrote motion.png")
    for n in FX:
        if "effects" in want or n in want: P.effect(at(f"fx_{n}.py"), at("after.json")).save(at(f"fx_{n}.png")); print("wrote", n, flush=True)
