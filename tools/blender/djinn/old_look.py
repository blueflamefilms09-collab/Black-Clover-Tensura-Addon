"""Today's Djinn armour on the stage: blender -b -P old_look.py -- <djinn> <out.png>"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy
import stage as s
did, out = sys.argv[sys.argv.index("--") + 1:][:2]
sc = s.reset(700, 800)
tx = os.path.join(s.ASSETS, "textures", "entity", "djinn")
body = s.material("b", bpy.data.images.load(os.path.join(tx, did + "_u_armor.png")))
glow = s.material("g", bpy.data.images.load(os.path.join(tx, did + "_u_armor_glow.png")), additive=True)
skin = s.material("skin", rgb=(.16, .12, .1))
for limb, (x0, y0, z0, x1, y1, z1) in s.LIMBS.items():
    q = [[(x0,y0,z0,0,0),(x1,y0,z0,0,0),(x1,y1,z0,0,0),(x0,y1,z0,0,0)],[(x1,y0,z1,0,0),(x0,y0,z1,0,0),(x0,y1,z1,0,0),(x1,y1,z1,0,0)],[(x0,y0,z1,0,0),(x0,y0,z0,0,0),(x0,y1,z0,0,0),(x0,y1,z1,0,0)],
         [(x1,y0,z0,0,0),(x1,y0,z1,0,0),(x1,y1,z1,0,0),(x1,y1,z0,0,0)],[(x0,y0,z1,0,0),(x1,y0,z1,0,0),(x1,y0,z0,0,0),(x0,y0,z0,0,0)],[(x0,y1,z0,0,0),(x1,y1,z0,0,0),(x1,y1,z1,0,0),(x0,y1,z1,0,0)]]
    s.put(s.quad_object(limb, q, skin), s.pose(limb, 0), 1)
def add(piece, m, k=1):
    for o in s.load_piece("u_" + did, piece, body, glow): s.put(o, m @ s.S(k), 1, k, additive=o.name.endswith("_2"))
for p, (limb, *_r) in s.PLACE.items(): add(p, s.pose(limb, 0))
for side in (1, -1):
    m = s.pose("body", 0) @ s.T(side * 1.8, 3, 2.6) @ s.R("Y", -side * 20) @ s.R("Z", -side * 36)
    add("wing_in_" + "lr"[side < 0], m)
    add("wing_out_" + "lr"[side < 0], m @ s.T(side * 11, 0, 0) @ s.R("Z", side * 62))
add("backdrop", s.T(0, -2, 5.5))
for i, yaw in enumerate((28, 180 - 25)):
    s.camera(yaw=yaw, dist=130)
    sc.render.filepath = out.replace(".png", f"_{i}.png")
    bpy.ops.render.render(write_still=True)
