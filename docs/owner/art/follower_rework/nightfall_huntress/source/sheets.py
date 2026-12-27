"""All pictures of the look and the bow (offline renders):  python3 -B sheets.py   -> look_before_after.png, look_details.png, weapon.png;  sheets.py look|details|weapon makes one of them"""
from figure import *
OUT = os.path.join(HERE, ".."); VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)); C = (0, 1.30, 0)
now, new, aim = P.Follower(os.path.join(HERE, "before.json")), rest(), drawn(); quads = f"{new.weapon_quads} quads at rest, {aim.weapon_quads} with the arrow (limit 1500)"
want = sys.argv[1:] or ["look", "details", "weapon"]
if "look" in want:
    row = lambda f, foot: P.sheet([(l, tile(f, 520, 600, y, p, 2.6, C)) for l, y, p in VIEWS], 4, f.name, foot)
    a, b = row(now, "No cubes, no bow of their own. Same camera and scale below."), row(new, f"{new.cubes} cubes on top of the skin (85 allowed), bow {quads}.  Skin, hair, hood, ring and clothes script-made; the bow modelled in the Blender Python module.")
    o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save(os.path.join(OUT, "look_before_after.png"))
if "details" in want:
    W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}; S = lambda f, *q, **k: tile(f, 520, 520, *q, **k); low = {"arm_r": [0, 8, 0]}; y = aim.yaw
    T = [("face", S(new, 0, 3, 1.15, (0, 1.74, 0), low, bow=False)), ("face, their left", S(new, -38, 8, 1.35, (0, 1.72, 0), low, bow=False)), ("mail, belts, moon buckle", S(new, 0, 2, 1.05, (0, .98, .1), low, bow=False)),
         ("fist on the grip, front", S(new, 6, 4, 1.05, (-.45, .98, .4))), ("fist on the grip, their right", S(new, 96, 4, 1.05, (-.45, .98, .4))), ("back: hood, hair, eclipse ring, cape", S(new, 168, 12, 2.6, (0, 1.27, 0), low, bow=False)),
         ("full draw, from the front left", S(aim, -40 + y, 6, 2.9, (0, 1.25, 0))), ("full draw, side: bow upright, arrow through the ring", S(aim, y - 90, 3, 2.9, (0, 1.25, 0))), ("full draw, from behind", S(aim, 140 + y, 12, 2.9, (0, 1.25, 0))),
         ("arms and legs at 45 degrees", S(new, -40, 8, 2.8, (0, 1.2, 0), W)), ("45 degrees, other way", S(new, 40, 8, 2.8, (0, 1.2, 0), X)), ("from above, their left", S(new, -125, 32, 2.8, (0, 1.25, 0), low, bow=False))]
    P.sheet(T, 3, "Nightfall Huntress (proposal): close views", "The drawn pose comes from the archers' own aiming script (_archers/archer.py), the bow not tilted.").save(os.path.join(OUT, "look_details.png"))
if "weapon" in want:
    B = [("side", bare("", 640, 900, 0, 0, 1.45)), ("three-quarter", bare("", 640, 900, 42, 12, 1.45)), ("from the front (the foe's view)", bare("", 640, 900, -90, 0, 1.45)), ("half drawn (_pull1)", bare("_pull1", 640, 560, 0, 0, 2.15)), ("full draw (_pull3 = _full)", bare("_pull3", 640, 560, 0, 0, 2.15)), ("in the hand", tile(new, 640, 560, 62, 8, 1.9, (-.35, 1.0, .3)))]
    o = Image.new("RGB", (1920, 900 + 560 + 66), (18, 20, 28)); d = P.ImageDraw.Draw(o); d.text((12, 8), "Umbral Crescent, the Nightfall Huntress' bow (proposal)", (255, 205, 90), P.font(18))
    for i, (l, im) in enumerate(B): q = (i % 3 * 640, 34 + i // 3 * 900); o.paste(im, q); d.text((q[0] + 10, q[1] + 8), l, (255, 255, 255), P.font(15))
    d.text((12, o.height - 25), f"OFFLINE RENDER, not a picture from the game.  Modelled in the Blender Python module, colours painted by script. {quads}, {BOW['length']} blocks long in the hand.", (190, 196, 214), P.font(14)); o.save(os.path.join(OUT, "weapon.png"))
