"""All sheets (offline renders):  python3 -B sheets.py [folder]   -> look_before_after.png, look_details.png, weapon.png"""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import numpy as np
from PIL import Image
import preview as P
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, ".."); spec = json.load(open(os.path.join(HERE, "after.json")))
def shot(f, w, h, yaw, pitch, across, c, pose=None, only=None):
    v = P.View(w, h, yaw, pitch, across, c); keep = f.parts
    if only: f.parts = [p for p in f.parts if only(p)]
    f.draw(v, pose); f.parts = keep; return v.image()
def fan(w, h, yaw, pitch, across, c=(0, .1, 0)):
    """the fan alone, upright, lit like the follower: a follower with an empty skin whose arm hangs straight"""
    f.parts, keep = [], f.parts; s = spec["weapons"][0]; at = lambda k: os.path.join(HERE, s[k]); f.mesh(at("mesh"), Image.open(at("tex")).convert("RGBA"), Image.open(at("glow")).convert("RGBA"), s["length"], s["grip"], lambda p: p * (-1, 1, -1) - (0, .22, 0), "none"); im = shot(f, w, h, yaw, pitch, across, c); f.parts = keep; return im
if __name__ == "__main__":
    old, f = P.Follower(os.path.join(HERE, "before.json")), P.Follower(os.path.join(HERE, "after.json")); C = (0, 1.22, 0); bare = lambda p: p[3].shape[0] != 256      # the fan's picture is the only one of 256 pixels
    row = lambda who, foot: P.sheet([(l, shot(who, 620, 620, y, p, 3.5, C)) for l, y, p in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))], 4, who.name, foot)
    a, b = row(old, "No cubes, no weapon of their own. Same camera and scale below."), row(f, f"{f.cubes} cubes on top of the skin (limit 65), two fans of {f.weapon_quads} quads (limit 1500 together). Skin, hair and clothes script-made; the fan modelled in Blender by script.")
    o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save(os.path.join(OUT, "look_before_after.png"))
    W = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], v[1], 0] for k, v in W.items()}; low = {"arm_r": [0, 6, 0], "arm_l": [0, 6, 0]}; S = lambda *a, **k: shot(f, 560, 560, *a, **k)
    fist = lambda h: np.concatenate([p[1] for p in f.parts if p[0] == "arm_" + h and p[4] == "solid" and p[3].shape[0] == 64])
    def hand(h): r = list(spec["pose"]["arm_" + h]); s = 1 if h == "r" else -1; r[1] *= s; r[2] *= s; pv = P.V(P.PIVOT["arm_" + h]) * (1, 1, -1) / 16; return tuple(P.turn(r) @ (P.V(*spec["weapons"][h == "l"]["at"]) / 16 - pv) + pv)
    P.sheet([("face", S(0, 2, 1.1, (0, 1.72, 0), low, only=bare)), ("face, their left", S(-38, 8, 1.3, (0, 1.7, 0), low, only=bare)), ("head, their right: clasp, tassels, first ring", S(55, 14, 2.0, (-.3, 1.95, -.2), low, only=bare)),
             ("dress, front (fans hidden)", S(0, 4, 1.7, (0, .85, 0), low, only=bare)), ("back: twisted tail, wind rings, sashes", S(172, 10, 2.9, (0, 1.25, 0))), ("from above, their left", S(-125, 30, 3.1, (0, 1.2, 0))),
             ("right fist on the handle", S(-6, 6, .95, hand("r"))), ("right fist, from outside", S(80, 14, .95, hand("r"))), ("left fist on the handle, raised", S(10, 6, .95, hand("l"))),
             ("arms and legs at 45 degrees", S(-40, 8, 3.2, (0, 1.2, 0), W)), ("45 degrees, other way", S(40, 8, 3.2, (0, 1.2, 0), X)), ("legs: trousers, cuffs, slippers", S(-30, 8, 1.5, (0, .55, 0), low, only=bare))], 3, "Tempest Dancer (proposal): close views", "Still poses; only the idle motion moves hair, rings and sashes.").save(os.path.join(OUT, "look_details.png"))
    P.sheet([("front", fan(680, 640, 0, 0, 1.75)), ("three-quarter", fan(680, 640, 40, 14, 1.75)), ("edge on", fan(680, 640, 90, 0, 1.75)), ("back", fan(680, 640, 180, 0, 1.75)), ("close: ribs, silk, claws", fan(680, 640, 12, 6, .8, (-.25, .42, 0))), ("in the hand", shot(f, 680, 640, 0, 5, 1.7, tuple(np.array(hand("l")) + (0, .15, 0))))], 3, "The two war fans of the Tempest Dancer (proposal): one mesh, one for each hand",
            f"Modelled in Blender (Python module) by script, colours painted by script. {f.weapon_quads} quads each, {spec['weapons'][0]['length']} blocks from tassel to claw.").save(os.path.join(OUT, "weapon.png"))
