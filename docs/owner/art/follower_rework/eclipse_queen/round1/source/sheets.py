"""All look sheets (offline). python3 -B sheets.py <folder with the Blender pictures w_*.png>  -> ../look_before_after.png, look_details.png, motion.png, weapon.png"""
import json, math, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); os.chdir(HERE)
import preview as p
from PIL import Image
G = json.load(open("../model/moving_groups.json")); spec = json.load(open("after.json")); f = p.Follower("after.json"); foot = "Script-made pieces, sceptre made in Blender."
def moved(**k):
    """the same follower with whole groups turned about their pivot: {group: (pivot, degrees x, y, z)}, by baking a parent turn into copies of the geo files, deleted at once"""
    import numpy as np; sys.path.insert(0, os.path.join(p.ROOT, "npc_skin_guide", "tools")); from skin_render import rot
    s = json.loads(json.dumps(spec)); tmp = []; NAME = {"armorHead": "x_head", "armorBody": "x_body"}
    for n, piece in enumerate(s["pieces"]):
        g = json.load(open(piece["geo"]))
        for name, (pv, deg) in k.items():
            for bone, (a, b) in G[name.replace("_", " ")]["cubes"].items():
                for bn in g["minecraft:geometry"][0]["bones"]:
                    if (n == 0) != (name.replace("_", " ") in ("ear crystals", "front locks", "mane", "burning rim")) or bn["name"] != (NAME[bone] if n == 0 else bone): continue
                    M = rot(deg)
                    for c in bn["cubes"][a:b + 1]:
                        if name == "burning_rim" and c["size"][0] == 20: continue
                        q = np.array(c.get("pivot", [c["origin"][i] + c["size"][i] / 2 for i in range(3)]), float); T = M @ rot(c.get("rotation", [0, 0, 0])); w = M @ (q - pv) + pv; c["origin"] = [float(o + v) for o, v in zip(c["origin"], w - q)]; c["pivot"] = [float(v) for v in w]
                        c["rotation"] = [math.degrees(v) for v in (-math.atan2(T[2, 1], T[2, 2]), math.asin(max(-1, min(1, -T[2, 0]))), -math.atan2(T[1, 0], T[0, 0]))]; assert np.allclose(rot(c["rotation"]), T, atol=1e-3)
        t = f"_moved_{n}.geo.json"; json.dump(g, open(t, "w")); tmp.append(t); piece["geo"] = t
    json.dump(s, open("_moved.json", "w")); tmp.append("_moved.json")
    try: return p.Follower("_moved.json")
    finally: [os.remove(t) for t in tmp]
def shot(who, label, yaw, pitch, across, c, pose=None, w=480, h=480): v = p.View(w, h, yaw, pitch, across, c, None); who.draw(v, pose); return label, v.image()
def main(blender):
    row = lambda j: (lambda q: p.sheet([shot(q, n, y, pi, 2.55, (0, 1.4, 0), None, 390, 520) for n, y, pi in (("front", 0, 5), ("three-quarter", -35, 12), ("right side", 90, 5), ("back", 180, 5))], 4, q.name, f"{q.cubes} cubes on top of the skin" + (f", sceptre {q.weapon_quads} quads" if hasattr(q, "weapon_quads") else "")))(p.Follower(j))      # as the tool's own sheet, but three-quarter from their left, so the sceptre does not hide the face
    a, b = row("before.json"), row("after.json"); o = Image.new("RGB", (max(a.width, b.width), a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save("../look_before_after.png")
    low = {"arm_r": [30, 6, 0], "arm_l": [12, 8, 0]}; sw = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; run = moved(train=((0, 12.6, 3), (18, 0, 0)), mane=((0, 31.2, 4.4), (12, 0, 0)))
    p.sheet([shot(f, "face and crown", -14, 4, 1.55, (0, 2.0, 0), low), shot(f, "from their right", 48, 8, 1.7, (0, 1.85, 0), low), shot(f, "back: hair, black sun, train", 196, 8, 3.0, (0, 1.4, 0), low),
             shot(f, "gown, phases of the moon", 0, 4, 1.7, (0, .8, 0), low), shot(f, "right hand on the sceptre", 8, 4, 1.45, (-.5, 1.15, .35)), shot(f, "left hand and the small moon", 20, 12, 1.3, (.6, 1.1, .4)),
             shot(run, "arms and legs at 45 degrees (hair and train follow)", -35, 6, 2.9, (0, 1.3, 0), sw), shot(run, "the same from behind", 140, 8, 2.9, (0, 1.3, 0), sw), shot(f, "crown from above", 25, 50, 1.9, (0, 2.0, 0), low)], 3, "Eclipse Queen, proposal: details", f"{f.cubes} cubes on top of the skin. " + foot).save("../look_details.png")
    A = lambda k: moved(mane=((0, 31.2, 4.4), (4 * k, 0, 3 * k)), front_locks=((0, 30.4, -3), (0, 0, 2.5 * k)), ear_crystals=((0, 26.4, -1.6), (5 * k, 0, 0)), burning_rim=((0, 33.0, 7.9), (0, 0, 15 + 15 * k)), hip_shards=((0, 12.8, 0), (-3 * k, 0, 0)), train=((0, 12.6, 3), (3 + 4 * k, 0, 0)), hand_moon=((5.6, 10.6, -5.6), (0, 0, 30 + 30 * k)))
    p.sheet([shot(A(k), f"idle, moment {i + 1}, {n}", y, 6, 3.1, (0, 1.42, 0)) for i, k in enumerate((-1, 0, 1)) for n, y in (("front", -22),)] + [shot(A(k), f"idle, moment {i + 1}, back", 205, 8, 3.1, (0, 1.42, 0)) for i, k in enumerate((-1, 0, 1))], 3, "Eclipse Queen: what moves while they stand", "Poses set by script; no animation clip exists yet.").save("../motion.png")
    n = [Image.open(f"{blender}/w_{k}.png").convert("RGB") for k in ("front", "three", "side", "back", "head")]; o = Image.new("RGB", (2200, 966), (18, 20, 28)); x = 0
    for im in n: o.paste(im, (x, 34)); x += im.width
    d = p.ImageDraw.Draw(o); d.text((12, 8), "Last Light of Totality: the sceptre of the Eclipse Queen", (255, 205, 90), p.font(18)); d.text((12, 942), f"RENDERED IN BLENDER (Cycles), not a picture from the game.  {f.weapon_quads} quads, 128 x 128 skin and glow. Front, turned, side, back, head.", (190, 196, 214), p.font(14)); o.save("../weapon.png")
if __name__ == "__main__": main(sys.argv[1])
