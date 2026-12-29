"""Fenrir's signature prop, modelled in Blender (bpy): the golden collar with a crescent pendant and the broken chains (torus-link chain, last links snapped/twisted).
Exports docs/owner/art/npc_designs/fenrir/prop_chain_collar.glb and a Cycles-CPU preview render prop_blender.png.   Run: python3 tools/blender/gacha_fenrir_prop.py"""
import math, os
import bpy
from mathutils import Vector
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..')); OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'fenrir'); os.makedirs(OUT, exist_ok=True)
bpy.ops.wm.read_factory_settings(use_empty=True)
def mat(name, col, metal=0.0, rough=0.5, emit=None):
    m = bpy.data.materials.new(name); m.use_nodes = True; b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = (*col, 1); b.inputs['Metallic'].default_value = metal; b.inputs['Roughness'].default_value = rough
    if emit: b.inputs['Emission Color'].default_value = (*emit, 1); b.inputs['Emission Strength'].default_value = 1.5
    return m
GOLD, DGOLD = mat('gold', (1, .66, .14), 1, .25), mat('goldworn', (.55, .36, .07), 1, .45)
BLUE = mat('icegem', (.3, .6, 1), 0, .2, (.3, .6, 1))
def link(loc, rot, m, big=0.17, small=0.07):
    bpy.ops.mesh.primitive_torus_add(location=loc, rotation=rot, major_radius=big, minor_radius=small, major_segments=24, minor_segments=8)
    o = bpy.context.object; o.scale = (1, 1.6, 1); o.data.materials.append(m); return o
# collar: thick ring, plates, crescent pendant
bpy.ops.mesh.primitive_torus_add(location=(0, 0, 1.2), major_radius=1.0, minor_radius=0.16, major_segments=48, minor_segments=12); bpy.context.object.data.materials.append(GOLD)
for k in range(8):
    a = k * math.tau / 8; bpy.ops.mesh.primitive_cube_add(location=(math.cos(a) * 1.0, math.sin(a) * 1.0, 1.2), rotation=(0, 0, a)); o = bpy.context.object; o.scale = (0.08, 0.2, 0.26); o.data.materials.append(DGOLD)
# crescent pendant: a thick disc with an offset disc cut out of it (boolean), like the card's golden crescent
bpy.ops.mesh.primitive_cylinder_add(location=(0, -1.05, 0.75), rotation=(math.pi / 2, 0, 0), radius=0.34, depth=0.14); cres = bpy.context.object; cres.data.materials.append(GOLD)
bpy.ops.mesh.primitive_cylinder_add(location=(0.14, -1.05, 0.8), rotation=(math.pi / 2, 0, 0), radius=0.28, depth=0.4); cut = bpy.context.object
md = cres.modifiers.new('cut', 'BOOLEAN'); md.operation = 'DIFFERENCE'; md.object = cut; bpy.context.view_layer.objects.active = cres; bpy.ops.object.modifier_apply(modifier='cut'); bpy.data.objects.remove(cut)
bpy.ops.mesh.primitive_uv_sphere_add(location=(0, -1.12, 0.78), radius=0.1); bpy.context.object.data.materials.append(BLUE)
# chain hanging from the collar, links alternate 90 degrees; the last two are snapped / askew
z = 1.2; x = 0.95
for i in range(9):
    broken = i >= 7
    rot = (0, (math.pi / 2 if i % 2 else 0) + (0.7 if broken else 0), 0.3 * broken)
    link((x + 0.18 * (i > 6) * (i - 6), 0, z - 0.27 * i), rot, GOLD if i < 7 else DGOLD)
# a loose broken chain fragment lying on the ground
for i in range(4): link((-1.6 + 0.28 * i, -0.6 + 0.1 * i, -2.7), (math.pi / 2, (i % 2) * math.pi / 2, 0.4 * i), DGOLD)
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'prop_chain_collar.glb'), export_format='GLB')
sc = bpy.context.scene; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 24; sc.render.resolution_x = sc.render.resolution_y = 640
sc.render.filepath = os.path.join(OUT, 'prop_blender.png')
w = bpy.data.worlds.new('w'); w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (.12, .16, .26, 1); w.node_tree.nodes['Background'].inputs[1].default_value = 1.0; sc.world = w
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); sc.collection.objects.link(cam); sc.camera = cam
cam.location = (-3.5, -6.5, 2.2); d = Vector((0, 0, -0.4)) - cam.location; cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler(); cam.data.lens = 40
for loc, e in (((-4, -5, 6), 800), ((5, -3, 2), 400)):
    l = bpy.data.objects.new('l', bpy.data.lights.new('l', 'AREA')); l.data.energy = e; l.data.size = 4; l.location = loc
    l.rotation_euler = (Vector((0, 0, 0)) - Vector(loc)).to_track_quat('-Z', 'Y').to_euler(); sc.collection.objects.link(l)
bpy.ops.render.render(write_still=True); print('ok')
