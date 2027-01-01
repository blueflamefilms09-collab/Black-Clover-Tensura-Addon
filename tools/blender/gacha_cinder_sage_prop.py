"""Cinder Sage's gnarled black staff with a floating ember, modelled with bpy (curves + bevel, spheres, emission) and rendered with Cycles CPU.
Standalone (not the baked hero-weapon pipeline): writes docs/owner/art/npc_designs/cinder_sage/{prop_blender.png, cinder_sage_staff.glb}.
Run: python3 tools/blender/gacha_cinder_sage_prop.py"""
import math, os, random
import bpy
from mathutils import Vector
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'cinder_sage')
os.makedirs(OUT, exist_ok=True)
rnd = random.Random(4)
bpy.ops.wm.read_factory_settings(use_empty=True)

def mat(name, col, rough=0.6, emit=None, strength=0):
    m = bpy.data.materials.new(name); m.use_nodes = True; b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = col; b.inputs['Roughness'].default_value = rough
    if emit: b.inputs['Emission Color'].default_value = emit; b.inputs['Emission Strength'].default_value = strength
    return m
WOOD, EMBER, GOLD = mat('wood', (0.02, 0.016, 0.02, 1), 0.55), mat('ember', (1, 0.3, 0.05, 1), 0.3, (1, 0.3, 0.04, 1), 1.6), mat('rune', (1, 0.5, 0.1, 1), 0.4, (1, 0.4, 0.05, 1), 3)

def tube(name, pts, r0, r1, m):
    cu = bpy.data.curves.new(name, 'CURVE'); cu.dimensions = '3D'; cu.bevel_depth = 1; cu.bevel_resolution = 4; cu.resolution_u = 8
    sp = cu.splines.new('POLY'); sp.points.add(len(pts) - 1)
    for i, (p, ) in enumerate(zip(pts)):
        t = i / (len(pts) - 1); sp.points[i].co = (*p, 1); sp.points[i].radius = r0 + (r1 - r0) * t * (1 + 0.5 * math.sin(i * 2.1))
    o = bpy.data.objects.new(name, cu); bpy.context.scene.collection.objects.link(o); o.data.materials.append(m); return o

# shaft: gnarled, thick, knotted (units: metres, ~1.65 m so the staff is ~1.3x the figure)
shaft = [(0.035 * math.sin(i * 0.9), 0.03 * math.cos(i * 1.3), i * 0.11) for i in range(0, 15)]
tube('shaft', shaft, 0.04, 0.05, WOOD)
for i in (3, 6, 9, 12):   # big knots + stubby side branches
    bpy.ops.mesh.primitive_uv_sphere_add(radius=0.065, location=(shaft[i][0], shaft[i][1], shaft[i][2])); bpy.context.object.scale = (1.3, 1.1, 0.8); bpy.context.object.data.materials.append(WOOD)
    sgn = 1 if i % 2 else -1
    tube('twig%d' % i, [(shaft[i][0], shaft[i][1], shaft[i][2]), (shaft[i][0] + sgn * 0.06, shaft[i][1], shaft[i][2] + 0.05), (shaft[i][0] + sgn * 0.11, shaft[i][1], shaft[i][2] + 0.13)], 0.022, 0.008, WOOD)
top = shaft[-1]
# forked, claw-like crown: 5 branching prongs curling around a glowing ember, each with a side fork
for k in range(5):
    a = k * 2 * math.pi / 5; pts = []
    for j in range(8):
        t = j / 7; ang = a + t * 0.9; rad = 0.05 + 0.13 * math.sin(t * math.pi * 0.8)
        pts.append((top[0] + rad * math.cos(ang), top[1] + rad * math.sin(ang), top[2] + t * 0.36))
    tube('prong%d' % k, pts, 0.034, 0.01, WOOD)
    tip = pts[5]; tube('fork%d' % k, [tip, (tip[0] * 1.0 + 0.05 * math.cos(a), tip[1] + 0.05 * math.sin(a), tip[2] + 0.05), (tip[0] + 0.09 * math.cos(a), tip[1] + 0.09 * math.sin(a), tip[2] + 0.12)], 0.016, 0.005, WOOD)
EZ = top[2] + 0.2
bpy.ops.mesh.primitive_ico_sphere_add(radius=0.1, subdivisions=3, location=(top[0], top[1], EZ)); e = bpy.context.object; e.name = 'ember'; e.data.materials.append(EMBER)
bpy.ops.mesh.primitive_torus_add(major_radius=0.16, minor_radius=0.007, location=(top[0], top[1], EZ)); bpy.context.object.rotation_euler = (1.2, 0.3, 0); bpy.context.object.data.materials.append(GOLD)
for i in range(10):  # drifting sparks
    bpy.ops.mesh.primitive_ico_sphere_add(radius=0.014, subdivisions=1, location=(top[0] + rnd.uniform(-.22, .22), top[1] + rnd.uniform(-.22, .22), EZ + rnd.uniform(-.1, .35))); bpy.context.object.data.materials.append(EMBER)
for z in (0.45, 0.95):   # glowing rune bands
    bpy.ops.mesh.primitive_torus_add(major_radius=0.046, minor_radius=0.006, location=(shaft[int(z * 9)][0], shaft[int(z * 9)][1], z)); bpy.context.object.data.materials.append(GOLD)
bpy.ops.mesh.primitive_cone_add(radius1=0.034, radius2=0.004, depth=0.14, location=(0, 0, -0.06)); bpy.context.object.rotation_euler = (math.pi, 0, 0); bpy.context.object.data.materials.append(WOOD)

bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'cinder_sage_staff.glb'), export_format='GLB')
sc = bpy.context.scene
w = bpy.data.worlds.new('w'); w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (0.03, 0.025, 0.04, 1); sc.world = w
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); sc.collection.objects.link(cam); sc.camera = cam
cam.data.type = 'ORTHO'; cam.data.ortho_scale = 2.3; cam.location = (3, -4, 1.0); cam.rotation_euler = (math.radians(86), 0, math.radians(37))
# aim at the staff centre
d = Vector((0, 0, 1.05)) - cam.location; cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()
ld = bpy.data.lights.new('k', 'AREA'); ld.energy = 300; ld.size = 3; lo = bpy.data.objects.new('k', ld); lo.location = (-2, -3, 2.5); lo.rotation_euler = (1, 0, -0.5); sc.collection.objects.link(lo)
ld2 = bpy.data.lights.new('f', 'POINT'); ld2.energy = 25; ld2.color = (1, .4, .1); lo2 = bpy.data.objects.new('f', ld2); lo2.location = (top[0], top[1] - 0.3, EZ); sc.collection.objects.link(lo2)
sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 24; sc.cycles.use_denoising = False
sc.render.resolution_x = sc.render.resolution_y = 640; sc.render.filepath = os.path.join(OUT, 'prop_blender.png')
bpy.ops.render.render(write_still=True); print('ok')
