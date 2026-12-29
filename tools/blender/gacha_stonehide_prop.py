"""Stonehide Brute props (gacha NPC): the stone club and the slab tower shield, modelled in Blender (bpy) with bl_lib materials, exported as GLB and rendered (Cycles CPU).
    python3 -B tools/blender/gacha_stonehide_prop.py
Out: tools/blender/out/gacha_stonehide_prop.glb, docs/owner/art/npc_designs/stonehide/prop_blender.png. The in-game NPC itself is the Blockbench-format cube model (tools/blockbench/gacha_new/stonehide.py)."""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
sys.path.insert(0, HERE)
import bpy, bmesh  # noqa: E402
import bl_lib as bl  # noqa: E402
from mathutils import Vector  # noqa: E402

sc = bl.reset(samples=24)
M = {"stone": bl.mat("stone", bl.rgb(160, 140, 118), 0.0, 0.85, bump="hammer", bscale=2.2, bstr=0.6, bevel=0.05),
     "stone_d": bl.mat("stone_d", bl.rgb(96, 80, 68), 0.0, 0.9, bump="hammer", bscale=3.0, bstr=0.7, bevel=0.04),
     "leather": bl.mat("leather", bl.rgb(112, 68, 42), 0.0, 0.6, bump="leather", bscale=1.5, bstr=0.4),
     "wood": bl.mat("wood", bl.rgb(134, 92, 54), 0.0, 0.7, bump="leather", bscale=1.2, bstr=0.3),
     "brass": bl.mat("brass", bl.rgb(198, 160, 74), 0.9, 0.35)}

def lump(name, loc, r, mat, seed, sub=3, k=0.28, squash=(1, 1, 1)):
    """A rock: an icosphere pushed around by noise, flat-shaded chunky."""
    bpy.ops.mesh.primitive_ico_sphere_add(subdivisions=sub, radius=r, location=loc)
    ob = bpy.context.active_object; ob.name = name; ob.scale = squash
    tex = bpy.data.textures.new(name + "_n", "VORONOI"); tex.noise_scale = 0.9
    d = ob.modifiers.new("d", "DISPLACE"); d.texture = tex; d.strength = r * k; d.mid_level = 0.5
    ob.data.materials.append(mat); bpy.ops.object.shade_flat(); return ob

def box(name, c, size, mat, rot=(0, 0, 0)):
    bpy.ops.mesh.primitive_cube_add(location=c, rotation=[math.radians(a) for a in rot]); ob = bpy.context.active_object; ob.name = name; ob.scale = [s / 2 for s in size]
    bv = ob.modifiers.new("b", "BEVEL"); bv.width = 0.04; bv.segments = 2; ob.data.materials.append(mat); return ob

# ---- club (grip origin at the hand, along +z)
bl.lathe("club_handle", [(0.11, 0), (0.13, 0.4), (0.12, 1.4), (0.13, 2.2), (0.2, 2.35)], M["wood"], sides=10, axis="z", origin=(0, 0, 0))
bl.lathe("club_pommel", [(0.0, -0.2), (0.22, -0.15), (0.24, 0.0), (0.17, 0.1)], M["stone_d"], sides=10, axis="z")
lump("club_head", (0, 0, 3.15), 0.78, M["stone"], 1, squash=(1, 1, 1.25))
for i, (a, z, r) in enumerate([(0, 3.0, .26), (72, 3.5, .22), (144, 2.8, .24), (216, 3.4, .26), (288, 3.0, .22), (36, 3.85, .2)]):
    lump("club_rock%d" % i, (0.78 * math.cos(math.radians(a)), 0.78 * math.sin(math.radians(a)), z), r, M["stone_d"], i, sub=2)
for z in (2.45, 2.6): bl.lathe("club_band%d" % int(z * 100), [(0.2, z), (0.5, z + 0.05), (0.5, z + 0.15), (0.2, z + 0.2)], M["leather"], sides=12, axis="z")
# ---- tower shield beside it: slab of stacked rock blocks with leather/brass bands (standing, face toward -y)
box("shield_slab", (3.0, 0, 2.7), (2.0, 0.6, 4.4), M["stone"])      # one monolith slab, not stacked bricks
for i, z in enumerate((1.2, 2.7, 4.2)): box("shield_band%d" % i, (3.0, -0.03, z), (2.1, 0.7, 0.3), M["leather"])
lump("shield_boss", (3.0, -0.35, 2.7), 0.42, M["stone_d"], 5, squash=(1, 0.5, 1))
for i, (x, z) in enumerate([(2.35, 1.2), (3.65, 1.2), (2.35, 4.2), (3.65, 4.2)]):
    bpy.ops.mesh.primitive_uv_sphere_add(radius=0.07, location=(x, -0.33, z)); bpy.context.active_object.data.materials.append(M["brass"])
# ---- ground + camera + sun
bpy.ops.mesh.primitive_plane_add(size=14, location=(1.5, 0, 0)); g = bpy.context.active_object; g.data.materials.append(bl.mat("ground", bl.rgb(46, 40, 38), 0.0, 0.95))
club_tip = Vector((0, 0, 0))
bpy.ops.object.empty_add(location=(1.5, 0, 2.4)); tgt = bpy.context.active_object
bpy.ops.object.camera_add(location=(0.2, -9.5, 3.4)); cam = bpy.context.active_object; sc.camera = cam
tc = cam.constraints.new("TRACK_TO"); tc.target = tgt; tc.track_axis = "TRACK_NEGATIVE_Z"; tc.up_axis = "UP_Y"; cam.data.lens = 40
bpy.ops.object.light_add(type="SUN", location=(-4, -6, 8)); sun = bpy.context.active_object; sun.rotation_euler = (math.radians(50), 0, math.radians(-30)); sun.data.energy = 3.0
# the club leans: tilt the three club parts about the origin
for o in bpy.data.objects:
    if o.name.startswith("club_"):
        from mathutils import Euler
        e = Euler((0, math.radians(14), 0)); o.location = e.to_matrix() @ o.location; o.rotation_euler = e
sc.render.resolution_x = sc.render.resolution_y = 640; sc.cycles.samples = 24
out_dir = os.path.join(HERE, "out"); os.makedirs(out_dir, exist_ok=True)
png = os.path.join(ROOT, "docs", "owner", "art", "npc_designs", "stonehide", "prop_blender.png"); os.makedirs(os.path.dirname(png), exist_ok=True)
sc.render.filepath = png; bpy.ops.render.render(write_still=True)
for o in list(bpy.data.objects):
    if o.type not in ("MESH",) or o.name == "Plane": o.select_set(False)
bpy.ops.object.select_all(action="DESELECT")
for o in bpy.data.objects:
    if o.type == "MESH" and o.name != "Plane": o.select_set(True)
bpy.ops.export_scene.gltf(filepath=os.path.join(out_dir, "gacha_stonehide_prop.glb"), use_selection=True, export_apply=True)
print("OK", png)
