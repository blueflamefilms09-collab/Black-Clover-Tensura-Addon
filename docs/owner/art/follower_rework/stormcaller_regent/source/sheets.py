"""All pictures of this look (offline renders with the shared _tool/preview.py):  python3 -B sheets.py [look|details|weapon ...]   and: python3 -B sheets.py pose  = writes after.json (pose and grips below)"""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, ".."); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
import numpy as np
from PIL import Image, ImageDraw
V = P.V; AFTER = os.path.join(HERE, "after.json")
POSE = {"arm_r": [50, 0, -44], "arm_l": [46, 0, -40]}
def write_pose():
    """the rod stands upright in the fist: its tilt against the arm is the lift of the arm. The cloud hovers over the open palm: its middle is set in the world and turned back into the hanging arm's frame"""
    a = V(*POSE["arm_l"]); pv = V(P.PIVOT["arm_l"]) * (1, 1, -1); M = P.turn([a[0], -a[1], -a[2]]); hand = pv + M @ V(1, -9.6, 0); at = M.T @ (hand + V(2.6, 8.4, 1.2) - pv) + pv
    piece = lambda n: {"geo": f"../model/stormcaller_regent_{n}.geo.json", "tex": f"../model/stormcaller_regent_{n}.png", "glow": f"../model/stormcaller_regent_{n}_glow.png"}; gun = lambda n: {"mesh": f"../weapon/{n}.txt", "tex": f"../weapon/{n}.png", "glow": f"../weapon/{n}_glow.png"}
    json.dump({"name": "Stormcaller Regent AFTER (proposal)", "skin": "../model/stormcaller_regent.png", "slim": False, "pose": POSE, "pieces": [piece("parts"), piece("armour")],
               "weapons": [{"hand": "r", **gun("storm_rod"), "length": 2.3, "grip": .348, "tilt": POSE["arm_r"][0], "twist": 90, "at": [-6, 12.9, .2]}, {"hand": "l", **gun("storm_cloud"), "length": .96, "grip": .5, "tilt": POSE["arm_l"][0], "at": [round(float(x), 2) for x in at]}]}, open(AFTER, "w"), indent=1)
if "pose" in sys.argv or not os.path.exists(AFTER): write_pose()
new = P.Follower(AFTER); spec = json.load(open(AFTER)); TX = {w["mesh"].split("/")[-1][:-4]: sum(l.startswith("q ") for l in open(os.path.join(HERE, w["mesh"]))) for w in spec["weapons"]}; QUADS = sum(TX.values())
def tile(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
NOTE = f"{new.cubes} cubes on top of the skin (75 allowed), sceptre {TX['storm_rod']} + cloud {TX['storm_cloud']} = {QUADS} quads (1500 allowed). Skin, hair, clothes script-made; sceptre and cloud modelled in the Blender Python module."
def look():
    now = P.Follower(os.path.join(HERE, "before.json")); C = (0, 1.42, 0); views = (("front", 0, 5), ("three-quarter", 35, 12), ("right side", 90, 5), ("back", 180, 5)); row = lambda f, foot: P.sheet([(l, tile(f, 520, 640, y, p, 2.75, C)) for l, y, p in views], 4, f.name, foot)
    a, b = row(now, "No cubes, no weapon of their own. Same camera and scale below."), row(new, NOTE); o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save(os.path.join(OUT, "look_before_after.png"))
def details():
    W = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], v[1], 0] for k, v in W.items()}; S = lambda *a, **k: tile(new, 520, 520, *a, **k); pv = lambda n: V(P.PIVOT[n]) * (1, 1, -1) / 16
    fist = tuple(pv("arm_r") + P.turn(POSE["arm_r"]) @ V(-.06, -.58, 0)); low = {"arm_r": [10, 8, 0], "arm_l": [10, 8, 0]}
    bare = P.Follower(AFTER); bare.parts = [q for q in bare.parts if q[3].shape[0] != 256]; B = lambda *a, **k: tile(bare, 520, 520, *a, **k)
    P.sheet([("face", B(0, 2, .95, (0, 1.74, .2), low)), ("face, their right", B(36, 6, 1.25, (0, 1.78, 0), low)), ("diadem and storm hair, their left", B(-52, 16, 2.0, (0, 2.1, 0), low)),
             ("fist on the grip, front", S(4, 3, .95, fist)), ("fist on the grip, from outside", S(84, 4, .95, fist)), ("open palm under the cloud", S(-30, -4, 1.5, (.55, 1.4, .55))),
             ("chest, belt, ruby", B(0, 3, 1.0, (0, 1.0, .2), low)), ("back: storm hair, collar, mantle", B(172, 10, 2.8, (0, 1.4, 0), low)), ("from above, behind", B(-140, 34, 2.8, (0, 1.4, 0), low)),
             ("arms and legs at 45 degrees", B(-38, 8, 2.8, (0, 1.4, 0), W)), ("45 degrees, other way", B(38, 8, 2.8, (0, 1.4, 0), X)), ("from their left, with cloud", S(-70, 6, 2.8, (0, 1.4, 0)))], 3, "Stormcaller Regent (proposal): close views", NOTE).save(os.path.join(OUT, "look_details.png"))
def weapon():
    def bare(which, w, h, yaw, pitch, across, c):
        f = P.Follower.__new__(P.Follower); f.name, f.scale, f.pose, f.parts, f.cubes = "", 1, {}, [], 0; d = spec["weapons"][which]; at = lambda p: os.path.join(HERE, p); f.mesh(at(d["mesh"]), Image.open(at(d["tex"])).convert("RGBA"), Image.open(at(d["glow"])).convert("RGBA"), d["length"], d["grip"], lambda p: p, "arm_r"); return tile(f, w, h, yaw, pitch, across, c)
    m = 2.3 * (.5 - .348); T = [("front", bare(0, 400, 1000, 0, 0, 1.0, (0, m, 0))), ("side", bare(0, 400, 1000, 90, 0, 1.0, (0, m, 0))), ("three-quarter", bare(0, 400, 1000, -40, 8, 1.0, (0, m, 0)))]
    U = [("head: forked lightning round a storm glass", bare(0, 600, 500, 20, 4, 1.05, (0, 1.06, 0))), ("thundercloud, front", bare(1, 600, 500, 0, 4, 1.2, (0, 0, 0))), ("grip", bare(0, 600, 500, 28, 6, .75, (0, .0, 0))), ("thundercloud, side", bare(1, 600, 500, 100, 12, 1.2, (0, 0, 0)))]
    o = Image.new("RGB", (2400, 1066), (18, 20, 28)); d = ImageDraw.Draw(o); d.text((12, 8), "First Strike, the Regent's lightning-rod sceptre, and the thundercloud over the other hand (proposal)", (255, 205, 90), P.font(18))
    for i, (l, im) in enumerate(T): o.paste(im, (i * 400, 34)); d.text((i * 400 + 10, 42), l, (255, 255, 255), P.font(15))
    for i, (l, im) in enumerate(U): x, y = 1200 + i % 2 * 600, 34 + i // 2 * 500; o.paste(im, (x, y)); d.text((x + 10, y + 8), l, (255, 255, 255), P.font(15))
    d.text((12, 1041), f"OFFLINE RENDER, not a picture from the game. Modelled in the Blender Python module, colours painted by script. Sceptre {TX['storm_rod']} quads, 2.3 blocks long; cloud {TX['storm_cloud']} quads.", (190, 196, 214), P.font(14)); o.save(os.path.join(OUT, "weapon.png"))
for n, f in (("look", look), ("details", details), ("weapon", weapon)):
    if n in sys.argv or len(sys.argv) < 2: f(); print(n, NOTE)
