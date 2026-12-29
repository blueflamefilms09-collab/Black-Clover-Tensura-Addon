"""Granite Warden: writes after.json (both weapons really in the fists) and draws the sheets with the shared tool.  python3 -B sheets.py json | look out.png | pair | details | weapon | swing out.png"""
import json, math, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
from preview import np, V, Image
POSE = {"arm_r": [62, 8, 0], "arm_l": [30, 14, 0], "leg_r": [-4, 3, 0], "leg_l": [5, 3, 0]}
HOLD = [("r", "granite_hammer", (0, 0, 0), 66, 0), ("l", "lion_shield", (0, 0, -12.5), 30, 60)]            # hand, mesh, its point in the middle of the fist, tilt, twist (0 = the shield looks straight out, 90 = to the front)
S = os.path.join(HERE, "after.json")
def write():
    W = []
    for hand, name, grip, tilt, twist in HOLD:
        Q = np.array([[float(x) for x in l.split()[2:22]] for l in open(os.path.join(HERE, "..", "weapon", name + ".txt")) if l.startswith("q ") and l.split()[1] in "02"]).reshape(-1, 5)[:, :3]; y = Q[:, 1]; lo, span = y.min(), np.ptp(y); g = (grip[1] - lo) / span
        near = Q[np.abs(y - grip[1]) < .06 * span][:, [0, 2]]; mid = (near.min(0) + near.max(0)) / 2 if len(near) else (0, 0); a, c = math.radians(tilt), math.radians(twist)                                        # the tool centres the mesh by itself: "at" takes that back
        tip, e0 = V(0, math.cos(a), math.sin(a)), V(0, -math.sin(a), math.cos(a)); e = e0 * math.cos(c) + np.cross(e0, tip) * math.sin(c); M = np.stack([-e, tip, np.cross(-e, tip)], 1); fist = V(-6 if hand == "r" else 6, 13.4, 0)
        W.append({"hand": hand, **{k: f"../weapon/{name}{s}" for k, s in (("mesh", ".txt"), ("tex", ".png"), ("glow", "_glow.png"))}, "length": round(span / 40, 4), "grip": round(g, 5), "tilt": tilt, "twist": twist, "at": [round(float(v), 3) for v in fist + M @ (V(mid[0], grip[1], mid[1]) - V(grip)) * .4]})
    M = lambda n: {k: f"../model/granite_warden_{n}{s}" for k, s in (("geo", ".geo.json"), ("tex", ".png"), ("glow", "_glow.png"))}
    json.dump({"name": "Granite Warden AFTER (proposal)", "skin": "../model/granite_warden.png", "slim": False, "pose": POSE, "pieces": [M("parts"), M("armour")], "weapons": W}, open(S, "w"), indent=1)
    json.dump({"name": "Granite Warden BEFORE: the shared SSR tank skin used today (in the game they hold a plain vanilla item, which this tool cannot draw)", "skin": "assets:textures/entity/gacha/ssr_3.png", "slim": False, "pose": {"arm_r": [18, 6, 0], "arm_l": [14, 6, 0]}}, open(os.path.join(HERE, "before.json"), "w"), indent=1)
def shot(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
def quads(): return sum(l.startswith("q ") for n in ("granite_hammer", "lion_shield") for l in open(os.path.join(HERE, "..", "weapon", n + ".txt")))
FOOT = lambda f: f"{f.cubes} cubes on top of the skin, hammer and shield {quads()} quads.  Skin, hood, beard and armour script-made; hammer and shield scripted in Blender's Python module."
def look(f, foot): return P.sheet([(n, shot(f, 420, 520, y, 6 if y % 90 == 0 else 13, 3.0, (0, 1.2, 0))) for n, y in (("front", 0), ("three-quarter", 35), ("three-quarter, shield side", -42), ("right side", 90), ("back", 180))], 5, f.name, foot)
def stack(*im): o = Image.new("RGB", (max(i.width for i in im), sum(i.height for i in im)), (18, 20, 28)); [o.paste(i, (0, sum(q.height for q in im[:k]))) for k, i in enumerate(im)]; return o
def only(f, *keep):
    """the same follower with some limbs left out, to see a hand"""
    g = P.Follower.__new__(P.Follower); g.__dict__.update(f.__dict__); g.parts = [p for p in f.parts if p[0] in keep]; return g
STEP = lambda k: {"arm_r": [45 * k, 6, 0], "arm_l": [-45 * k, 14, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}
def swing(f): return [(f"arms and legs at 45 degrees{t}", shot(f, 420, 420, y, 10, 2.9, (0, 1.05, 0), STEP(k))) for t, k, y in ((", front", 1, 30), (", the other way", -1, -40), (", behind", 1, 150), (", behind, the other way", -1, 215))]
def details(f):
    T = [("face", 0, 2, .92, (0, 1.72, .2)), ("face, half left", -35, 4, 1.0, (0, 1.7, .2)), ("beard", 0, 0, 1.15, (0, 1.12, .3)), ("hood and fur, from behind", 150, 20, 1.5, (0, 1.6, 0))]
    H = [("right hand on the haft", 65, 5, 1.1, (-.46, 1.15, .4), "arm_r"), ("right hand, from the front", 0, 5, 1.1, (-.5, 1.15, .4), "arm_r"), ("shield hand, from behind (arm and shield alone)", 175, 12, 1.2, (.55, .95, .3), "arm_l"), ("shield hand, from above (arm and shield alone)", 215, 50, 1.2, (.55, .95, .3), "arm_l")]
    return P.sheet([(n, shot(f, 420, 420, *a)) for n, *a in T] + [(n, shot(only(f, k), 420, 420, *a)) for n, *a, k in H] + swing(f), 4, "Granite Warden: close-ups, hands, and the clipping test at 45 degrees", FOOT(f))
def weapon():
    """both weapons alone, upright, three sides each"""
    s = json.load(open(S)); tiles = []
    for w, c, a in zip(s["weapons"], ("the stone hammer", "the lion shield"), (1.95, 1.45)):
        for n, y, p in (("front", 90, 0), ("three-quarter", 48, 14), ("back" if "lion" in w["mesh"] else "from the end", 270 if "lion" in w["mesh"] else 180, 0)):
            q = {**s, "pieces": [], "pose": {}, "weapons": [{**w, "tilt": 0, "twist": 0 if w["hand"] == "r" else 180, "at": [0, 0, 0]}]}; t = os.path.join(HERE, "_tmp.json"); json.dump(q, open(t, "w")); f = P.Follower(t); os.remove(t); f.parts = f.parts[72:]; pts = np.concatenate([p_[1] for p_ in f.parts if p_[4] == "solid"]); m = (pts.min(0) + pts.max(0)) / 2
            tiles.append((f"{c}, {n}", shot(f, 620, 620, y, p, a, m)))
    return P.sheet(tiles, 3, "Granite Warden: hammer (1.9 blocks along the haft) and lion shield (1.1 blocks), Blender's Python module", f"Together {quads()} quads.")
if __name__ == "__main__":
    m, out = sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else None; write()
    if m == "json": sys.exit()
    f = P.Follower(S) if m != "weapon" else None
    if m == "pair": b = P.Follower(os.path.join(HERE, "before.json")); im = stack(look(b, "No cubes, no weapon of their own. Same camera and scale below."), look(f, FOOT(f)))
    else: im = look(f, FOOT(f)) if m == "look" else details(f) if m == "details" else weapon() if m == "weapon" else P.sheet(swing(f), 4, "45 degree swings", "")
    im.save(out); print("wrote", out, im.size)
