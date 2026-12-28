"""All sheets (offline). python3 -B sheets.py [folder with make_staff.py's w_*.png]  -> ../look_before_after.png, look_details.png, weapon.png (only with the folder)"""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); os.chdir(HERE)
import preview as p
from PIL import Image
f = p.Follower("after.json"); foot = "Skin, hair, veil and robes script-made; the crook modelled in Blender's Python module."
def shot(who, label, yaw, pitch, across, c, pose=None, w=520, h=520): v = p.View(w, h, yaw, pitch, across, c); who.draw(v, pose); return label, v.image()
def row(j):
    q = p.Follower(j); return p.sheet([shot(q, n, y, pi, 2.75, (0, 1.36, 0), None, 520, 640) for n, y, pi in (("front", 0, 4), ("three-quarter, their left", -35, 10), ("right side", 90, 5), ("back", 180, 5))], 4, q.name, f"{q.cubes} cubes on top of the skin" + (f" (55 allowed), staff {q.weapon_quads} quads (1500 allowed). " + foot if hasattr(q, "weapon_quads") else ". Same camera and scale below."))
a, b = row("before.json"), row("after.json"); o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save("../look_before_after.png")
low = {"arm_r": [6, 14, 0], "arm_l": [4, 5, 0]}; sw = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; xs = {k: [-v[0], v[1], 0] for k, v in sw.items()}; g = p.Follower("after.json")
g.parts = f.parts[:len(f.parts) - f.weapon_quads]                                  # the same follower without the staff, for the face and the back
p.sheet([shot(g, "face", 0, 3, 1.15, (0, 1.86, 0), low), shot(g, "face, their left", -40, 8, 1.35, (0, 1.86, 0), low), shot(g, "chest: stole, pendant, clasp", 0, 3, 1.2, (0, 1.05, .1), low),
         shot(f, "fist on the staff, front", 0, 4, 1.25, (-.6, 1.05, .35)), shot(f, "fist on the staff, their right", 78, 4, 1.25, (-.6, 1.05, .35)), shot(f, "open hand and the moth of light", -14, 14, 1.2, (.45, 1.15, .4)),
         shot(g, "back: hood, veil in three falls", 160, 10, 2.5, (0, 1.2, 0), low), shot(f, "arms and legs at 45 degrees", -40, 8, 2.75, (0, 1.25, 0), sw), shot(f, "45 degrees, the other way", 40, 8, 2.75, (0, 1.25, 0), xs)], 3, "Dusk Acolyte, proposal: details", foot).save("../look_details.png")
if len(sys.argv) > 1:
    n = [Image.open(f"{sys.argv[1]}/w_{k}.png").convert("RGB") for k in ("front", "three", "side", "head")]; o = Image.new("RGB", (sum(i.width for i in n), 966), (18, 20, 28)); x = 0
    for im in n: o.paste(im, (x, 34)); x += im.width
    d = p.ImageDraw.Draw(o); d.text((12, 8), "Vesperlight, the Dusk Acolyte's crook (proposal): front, turned, side, head", (255, 205, 90), p.font(18)); d.text((12, 942), f"RENDERED IN BLENDER (Cycles), not a picture from the game.  {f.weapon_quads} quads, 128 x 128 texture and glow, 2.4 blocks long in the hand.", (190, 196, 214), p.font(14)); o.save("../weapon.png")
