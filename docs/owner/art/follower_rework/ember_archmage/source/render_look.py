"""Before over after at one scale, drawn with the shared tool; the last tile is without the staff, so that her right hand and robe can be seen. Run: python3 -B render_look.py"""
from posed import *
from PIL import Image
ims = []
for n in ("before", "after"):
    f = Posed(os.path.join(HERE, n + ".json")); tiles = []
    for label, yaw, pitch, z, hide in (("front", 0, 4, 0, ()), ("three-quarter, her left", -38, 12, .15, ()), ("right side", 90, 4, .45, ()), ("back", 180, 4, 0, ()), ("front, without the staff", 0, 4, 0, ("staff",))):
        v = P.View(460, 600, yaw, pitch, 3.0, (.22 * (yaw == 0) + .22 * (yaw == 180) + .13 * (yaw == -38), 1.42, z))
        if n == "before": keep = f.parts, f.tags; k = [i for i, t in enumerate(f.tags) if not (hide and t == "staff")]; f.parts, f.tags = [f.parts[i] for i in k], [f.tags[i] for i in k]; P.Follower.draw(f, v); f.parts, f.tags = keep
        else: f.draw(v, hide=hide)
        tiles.append((label, v.image()))
    im = P.sheet(tiles, 5, f.name, f"{f.cubes} cubes on top of the skin, staff {f.weapon_quads} quads. Staff held at the grip point and angle of the item file."); im.save(os.path.join(HERE, "..", f"look_{n}.png")); ims.append(im)
o = Image.new("RGB", (ims[0].width, sum(i.height for i in ims))); [o.paste(im, (0, i * ims[0].height)) for i, im in enumerate(ims)]; o.save(os.path.join(HERE, "..", "look_before_after.png"))
