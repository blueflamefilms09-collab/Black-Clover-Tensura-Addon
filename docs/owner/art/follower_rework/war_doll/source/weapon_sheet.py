"""The shipped halberd beside the remade one, drawn with the shared tool.   python3 -B weapon_sheet.py ../renders/weapon_before_after.png"""
import os, sys
sys.dont_write_bytecode = True; from doll import p, H
from PIL import Image
M = os.path.join(H, "..", "weapon"); A = p.ASSETS; tiles = []
for what, mesh, skin in (("SHIPPED", A + "/weapon_meshes/", A + "/textures/entity/weapon/"), ("REMADE", M + "/", M + "/")):
    f = p.Follower.__new__(p.Follower); f.parts, f.pose, f.scale = [], {}, 1; n = "seraph_wing_halberd"
    f.mesh(mesh + n + ".txt", Image.open(skin + n + ".png").convert("RGBA"), Image.open(skin + n + "_glow.png").convert("RGBA"), 2.5, 0, lambda q: q, "arm_r")
    for label, yaw, size, mid in (("front", 0, 3.05, 1.38), ("side", 90, 3.05, 1.38), ("head", 25, .95, 2.05)):
        v = p.View(330, 640, yaw, 4, size * 330 / 640 if label != "head" else size, (0, mid, 0)); f.draw(v); tiles.append((f"{what}, {label}", v.image()))
p.sheet(tiles, 6, "Seraph Wing Halberd: shipped model and remake, drawn at the same length", f"Remake {f.weapon_quads} quads, made with Blender's Python module.").save(sys.argv[1])
