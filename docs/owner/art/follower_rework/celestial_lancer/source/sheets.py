"""All sheets of the look and the lance (offline renders):  python3 -B sheets.py [all | look | details | weapon] [folder]"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
import numpy as np
from PIL import Image
what, OUT = (sys.argv[1:2] or ["all"])[0], (sys.argv[2:3] or [os.path.join(HERE, "..")])[0]; at = lambda n: os.path.join(HERE, n); NOTE = "Skin, hair, wings, armour and cloth script-made; the lance modelled in the Blender Python module."
def tile(f, w, h, yaw, pitch, across, c, pose=None, weapon=True):
    v = P.View(w, h, yaw, pitch, across, c); keep = f.parts
    if not weapon: f.parts = keep[:len(keep) - f.weapon_quads]
    f.draw(v, pose); f.parts = keep; return v.image()
def bare(w, h, yaw, pitch, across, c, roll=0):
    """the lance alone, upright (roll turns the picture), lit like the follower"""
    v = P.View(w, h, yaw, pitch, across, c); R = np.array([[np.cos(roll), -np.sin(roll), 0], [np.sin(roll), np.cos(roll), 0], [0, 0, 1]]); rows = [l.split() for l in open(at("../weapon/first_light.txt"))]; late = []
    tex, glow = (np.asarray(Image.open(at(f"../weapon/first_light{e}.png")).convert("RGBA"), float) for e in ("", "_glow"))
    for r in rows:
        if not r or r[0] != "q": continue
        q = P.V([float(x) for x in r[2:22]]).reshape(4, 5); n = R @ P.V([float(x) for x in r[22:25]]); p = q[:, :3] @ R.T
        if r[1] == "2": late.append((p + n * .02, q[:, 3:5] * 2, n))
        else: v.quad(p, q[:, 3:5] * 2, tex, min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
    for p, uv, n in late:
        if n @ (v.eye - p.mean(0)) > 0: v.quad(p, uv, glow * (1, 1, 1, .6), 1., "add")
    return v.image()
def stack(name, *rows): o = Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows)), (18, 20, 28)); [o.paste(r, (0, sum(q.height for q in rows[:i]))) for i, r in enumerate(rows)]; o.save(os.path.join(OUT, name)); print(name, o.size)
now, new = P.Follower(at("before.json")), P.Follower(at("after.json")); foot = f"{new.cubes} cubes on top of the skin (limit 85), lance {new.weapon_quads} quads (limit 1500).  " + NOTE
if what in ("all", "look"):
    row = lambda f, t: P.sheet([(l, tile(f, 520, 640, y, p, 3.7, (0, 1.6, 0))) for l, y, p in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))], 4, f.name, t); stack("look_before_after.png", row(now, "Same camera and scale below."), row(new, foot))
if what in ("all", "details"):
    W = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {"arm_r": [-45, 6, 0], "arm_l": [45, 6, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]}; low = {"arm_r": [0, 6, 0]}; S = lambda *a, **k: tile(new, 520, 520, *a, **k)
    fist = P.V(P.PIVOT["arm_r"]) * (1, 1, -1) / 16; fist = tuple(fist + P.turn(new.pose["arm_r"]) @ (P.V(-5.5, 13, 0) / 16 - fist))
    P.sheet([("face", S(0, 3, 1.5, (0, 1.85, 0), low, False)), ("face, their left", S(-38, 8, 1.6, (0, 1.8, 0), low, False)), ("back", S(172, 10, 2.9, (0, 1.3, 0), low, False)),
             ("fist on the grip, front", S(10, 5, .95, fist)), ("fist on the grip, their right", S(88, 5, .95, fist)), ("chest, brooch, belt, skirt", S(-14, 4, 1.35, (0, 1.0, .1), low, False)),
             ("arms and legs at 45 degrees", S(-40, 8, 2.9, (0, 1.2, 0), W, False)), ("45 degrees, other way", S(40, 8, 2.9, (0, 1.2, 0), X, False)), ("from above, their left", S(-125, 30, 2.9, (0, 1.25, 0), low, False))], 3, "Celestial Lancer (proposal): close views", foot).save(os.path.join(OUT, "look_details.png"))
if what in ("all", "weapon"):
    q = np.pi / 2; top = [("side", bare(1560, 330, 0, 0, 158, (-42, 0, 0), q)), ("three-quarter", bare(1560, 330, 28, 26, 158, (-42, 0, 0), q)), ("turned by 90 degrees", bare(1560, 330, 0, 90, 158, (-42, 0, 0), q))]
    low = [("shoulder and cone", bare(520, 480, 20, 14, 52, (0, 66, 0))), ("guard, grip and pommel", bare(520, 480, 20, 14, 56, (0, -4, 0))), ("in the hand", tile(new, 520, 480, 35, 10, 3.4, (-.2, 1.55, .3)))]
    o = Image.new("RGB", (1560, 34 + 990 + 480 + 32), (18, 20, 28)); d = P.ImageDraw.Draw(o); d.text((12, 8), "First Light, the Celestial Lancer's lance (proposal)", (255, 205, 90), P.font(18))
    for i, (l, im) in enumerate(top): o.paste(im, (0, 34 + 330 * i)); d.text((10, 42 + 330 * i), l, (255, 255, 255), P.font(15))
    for i, (l, im) in enumerate(low): o.paste(im, (520 * i, 1024)); d.text((520 * i + 10, 1032), l, (255, 255, 255), P.font(15))
    d.text((12, 1511), f"OFFLINE RENDER, not a picture from the game.  Modelled in the Blender Python module, colours painted by script. {new.weapon_quads} quads (limit 1500), {new_len} blocks long in the hand." if (new_len := P.json.load(open(at("after.json")))["weapons"][0]["length"]) else "", (190, 196, 214), P.font(14)); o.save(os.path.join(OUT, "weapon.png"))
