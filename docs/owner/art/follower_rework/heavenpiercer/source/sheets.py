"""All sheets of the look and the bow (offline renders):  python3 -B sheets.py [folder]   -> look_before_after.png, look_details.png, weapon.png"""
from figure import *
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, ".."); VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)); NOTE = "Skin, hair, mantle and clothes script-made; the bow modelled in the Blender Python module."
def tile(f, w, h, yaw, pitch, across, c, pose=None, bow=True): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose, bow) if isinstance(f, Archer) else f.draw(v, pose); return v.image()
def bare(stage, w, h, yaw, pitch, across, c=(0, 0, 0)):
    """the bow alone, standing upright, lit like the follower"""
    v = P.View(w, h, yaw, pitch, across, c); qs, _ = mesh(stage)
    for p, uv, im, mode, n in sorted(qs, key=lambda q: q[3] == "add"):
        if mode == "solid": v.quad(p, uv, im, min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
        elif n @ (v.eye - p.mean(0)) > 0: v.quad(p + n * .002, uv, im, 1., "add")
    return v.image()
def stack(name, *rows): o = Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows)), (18, 20, 28)); y = 0; [(o.paste(r, (0, sum(q.height for q in rows[:i])))) for i, r in enumerate(rows)]; o.save(os.path.join(OUT, name)); print(name, o.size)
if __name__ == "__main__":
    now, new, aim = P.Follower(os.path.join(HERE, "before.json")), rest(), drawn(); C = (0, 1.24, -.08)
    row = lambda f, foot: P.sheet([(l, tile(f, 520, 600, y, p, 2.6, C)) for l, y, p in VIEWS], 4, f.name, foot)
    stack("look_before_after.png", row(now, "No cubes, no bow of their own. Same camera and scale below."), row(new, f"{new.cubes} cubes on top of the skin (95 allowed for this look), bow {new.weapon_quads} quads (limit 2000).  " + NOTE))
    W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}; S = lambda f, *a, **k: tile(f, 520, 520, *a, **k); low = {"arm_r": [0, 6, 0]}
    T = [("face", S(new, 0, 3, 1.15, (0, 1.72, 0), low, bow=False)), ("face, their left", S(new, -38, 8, 1.35, (0, 1.68, 0), low, bow=False)), ("chest: strap, crack of light, belt crystal", S(new, 0, 2, .95, (0, 1.08, .1), low, bow=False)),
         ("fist on the grip, front", S(new, 6, 4, 1.25, (-.4, .95, .35))), ("fist on the grip, their right", S(new, 84, 4, 1.45, (-.4, .95, .35))), ("back: ponytail, feather mantle, coat tails", S(new, 172, 10, 2.5, (0, 1.24, 0), low, bow=False)),
         ("drawn (designed pose)", S(aim, 18, 6, 2.75, (-.25, 1.3, 0))), ("drawn, close", S(aim, -14, 6, 1.7, (-.35, 1.45, .2))), ("drawn, from behind", S(aim, 152, 12, 2.75, (-.2, 1.28, 0))),
         ("arms and legs at 45 degrees", S(new, -40, 8, 2.75, (0, 1.2, 0), W)), ("45 degrees, other way", S(new, 40, 8, 2.75, (0, 1.2, 0), X)), ("from above, their left", S(new, -125, 32, 2.75, (0, 1.25, 0), low, bow=False))]
    P.sheet(T, 3, "Heavenpiercer (proposal): close views", "The drawn pose is designed here; the game's own bow pose holds both fists together.").save(os.path.join(OUT, "look_details.png"))
    B = [("side: the wing and the eagle", bare("", 640, 760, 0, 0, 1.75)), ("three-quarter", bare("", 640, 760, 42, 12, 1.75)), ("from the front (the foe's view)", bare("", 640, 760, -90, 0, 1.75)), ("half drawn", bare("_pull1", 640, 560, 0, 0, 1.95)), ("full draw, arrow of white light", bare("_pull3", 640, 560, 0, 0, 1.95)), ("in the hand", tile(new, 640, 560, 62, 8, 1.75, (-.35, .98, .3)))]
    r = Image.new("RGB", (1920, 760 + 560)); [r.paste(im, (i % 3 * 640, i // 3 * 760)) for i, (_, im) in enumerate(B)]; o = Image.new("RGB", (1920, r.height + 66), (18, 20, 28)); o.paste(r, (0, 34)); d = P.ImageDraw.Draw(o); d.text((12, 8), "First Feather, the Heavenpiercer's bow (proposal)", (255, 205, 90), P.font(18))
    for i, (l, _) in enumerate(B): d.text((i % 3 * 640 + 10, i // 3 * 760 + 42), l, (255, 255, 255), P.font(15))
    d.text((12, o.height - 25), f"OFFLINE RENDER, not a picture from the game.  Modelled in the Blender Python module, colours painted by script. {new.weapon_quads} quads at rest, {aim.weapon_quads} drawn (limit 2000), {LENGTH} blocks long in the hand.", (190, 196, 214), P.font(14)); o.save(os.path.join(OUT, "weapon.png"))
