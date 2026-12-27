"""All sheets (offline renders):  python3 -B sheets.py [folder] [look|details|weapon]   -> look_before_after.png, look_details.png, weapon.png"""
from figure import *
a_ = sys.argv[1:] + [None, None]; OUT = a_[0] or os.path.join(HERE, ".."); WHAT = a_[1]; VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)); NOTE = "Skin, hair, clothes script-made; the bow modelled in the Blender Python module."
def stack(name, *rows): o = Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows)), (18, 20, 28)); [o.paste(r, (0, sum(q.height for q in rows[:i]))) for i, r in enumerate(rows)]; o.save(os.path.join(OUT, name)); print(name, o.size)
if __name__ == "__main__":
    new = Archer(); C = (0, 1.2, -.05)
    if WHAT in (None, "look"):
        now = P.Follower(os.path.join(HERE, "before.json")); row = lambda f, foot: P.sheet([(l, tile(f, 520, 600, y, p, 2.5, C)) for l, y, p in VIEWS], 4, f.name, foot)
        stack("look_before_after.png", row(now, "No cubes, no bow of their own. Same camera and scale below."), row(new, f"{new.cubes} cubes on top of the skin (limit 55), bow {new.weapon_quads} quads (limit 1500).  " + NOTE))
    if WHAT in (None, "details"):
        aim = drawn(); W = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], v[1], 0] for k, v in W.items()}; S = lambda f, *a, **k: tile(f, 520, 520, *a, **k); low = {"arm_r": [0, 6, 0]}
        T = [("face", S(new, 0, 3, 1.05, (0, 1.72, 0), low, bow=False)), ("face, their right: ear, berries, tie", S(new, 48, 8, 1.35, (0, 1.72, -.2), low, bow=False)), ("chest: scarf, brooch, straps, belt", S(new, -12, 4, 1.05, (0, 1.12, .1), low, bow=False)),
             ("hand on the grip, front", S(new, 0, 4, .95, (-.42, 1.05, .45))), ("hand on the grip, their right", S(new, 80, 4, .95, (-.42, 1.05, .45))), ("back: ponytail, cloak, scarf, quiver", S(new, 172, 10, 2.2, (0, 1.16, 0), low, bow=False)),
             ("drawn, a little from the front", S(aim, 40, 8, 2.6, (-.2, 1.15, .1))), ("drawn, square to the shot", S(aim, 0, 4, 2.6, (-.2, 1.15, .1))), ("hand, string and arrow, close", S(aim, 12, 6, 1.5, (-.35, 1.35, .3))),
             ("arms and legs at 45 degrees", S(new, -40, 8, 2.5, (0, 1.12, 0), W)), ("45 degrees, the other way", S(new, 40, 8, 2.5, (0, 1.12, 0), X)), ("from above, their left", S(new, -125, 32, 2.4, (0, 1.16, 0), low, bow=False))]
        P.sheet(T, 3, "Thornbow Scout (proposal): close views", "The drawn pose is the one the finished archers use (_archers/archer.py).").save(os.path.join(OUT, "look_details.png"))
    if WHAT in (None, "weapon"):
        B = [("side", bare("", 640, 900, 0, 3, 1.3)), ("three-quarter", bare("", 640, 900, 42, 10, 1.3)), ("the foe's side", bare("", 640, 900, -90, 3, 1.3)), ("half drawn (_pull1)", bare("_pull1", 640, 640, 0, 0, 1.85, (.1, 0, 0))), ("full draw (_pull3)", bare("_pull3", 640, 640, 0, 0, 1.85, (.1, 0, 0))), ("in the hand", tile(new, 640, 640, 40, 8, 1.9, (-.4, 1.05, .35)))]
        o = Image.new("RGB", (1920, 900 + 640 + 66), (18, 20, 28)); d = P.ImageDraw.Draw(o); d.text((12, 8), "Briarheart, the Thornbow Scout's bow (proposal)", (255, 205, 90), P.font(18))
        for i, (l, im) in enumerate(B): x, y = i % 3 * 640, 34 + i // 3 * 900; o.paste(im, (x, y)); d.text((x + 10, y + 8), l, (255, 255, 255), P.font(15))
        d.text((12, o.height - 25), f"OFFLINE RENDER, not a picture from the game.  Modelled in the Blender Python module, colours painted by script. {new.weapon_quads} quads strung, {len(mesh('_full'))} drawn (limit 1500), {spec['bow']['length']} blocks long in the hand.", (190, 196, 214), P.font(14)); o.save(os.path.join(OUT, "weapon.png"))
