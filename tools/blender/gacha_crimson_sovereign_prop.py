"""Crimson Sovereign's greatsword, modelled in Blender (bpy) with tools/blender/bl_lib.py helpers: a long, wide blood-red blade with near-black edges and a glowing fuller, a gold winged crossguard
with long spikes, a long wrapped two-handed grip and a gold pommel with a blood-red gem. Preview only (Cycles CPU, 640x640); the in-game sword on the character card model is the cube version in
tools/blockbench/gacha_new/crimson_sovereign.py. Exports the mesh as .glb.
    python3 -B tools/blender/gacha_crimson_sovereign_prop.py"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bl_lib as B
import bpy
from mathutils import Vector

ROOT = B.ROOT
OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'crimson_sovereign')
os.makedirs(OUT, exist_ok=True)
sc = B.reset(samples=40)
rgbc = B.rgb
STEEL = B.mat('steel', rgbc(150, 16, 32), metallic=0.6, rough=0.3, bump='brushed', bstr=0.2)   # blood-red blade
DARK = B.mat('darkedge', rgbc(20, 14, 20), metallic=0.9, rough=0.3)
GOLD = B.mat('gold', rgbc(226, 176, 76), metallic=1.0, rough=0.28, bump='hammer', bstr=0.15)
EDGE = B.mat('edge', rgbc(200, 20, 36), metallic=0.2, rough=0.4, emit=rgbc(255, 30, 50), strength=2.5)
GRIP = B.mat('grip', rgbc(40, 12, 18), rough=0.7, bump='wrap', bstr=0.5, bscale=2.0, groove=rgbc(10, 4, 6))
GEM = B.mat('gem', rgbc(220, 20, 40), metallic=0.0, rough=0.1, emit=rgbc(255, 20, 40), strength=3.0)

# sword along +y: pommel at y=0, grip to 22, guard at 22..25, blade 25..125 (cm-ish units / 10)
S = 0.1
def y(v): return v * S
# blade: wide lozenge, tapering to a point, slight leaf swell
prof = [(46, 5.0), (70, 6.0), (110, 5.8), (150, 4.6), (172, 2.8), (184, 1.0), (188, 0.0)]
rings = [B.ring(y(h), B.lozenge(y(w), y(0.9), flat=y(w * 0.35)), 1, 1) for h, w in prof[:-1]]
tip = [Vector((0, y(prof[-1][0]), 0))] * 6
rings.append([Vector((0, y(188), 0))] * len(rings[0]))
blade = B.loft('blade', rings, STEEL, caps=(True, False)); 
# glowing crimson edge strips along both sides and a fuller line
for sx in (1, -1):
    e = B.loft('edge%d' % sx, [B.ring(y(h), [(sx * y(w), 0), (sx * y(w - 0.9), y(0.55)), (sx * y(w - 0.9), -y(0.55))], 1, 1) for h, w in prof[:-1]] , DARK, caps=(True, True))
fuller = B.loft('fuller', [B.ring(y(h), [(-y(0.35), y(0.95)), (y(0.35), y(0.95)), (y(0.35), -y(0.95)), (-y(0.35), -y(0.95))], 1, 1) for h in (56, 110, 170)], EDGE)
# crossguard: winged plate with spikes
outline = [(-17, 0), (-14, 2.2), (-9, 2.6), (-3, 3.2), (3, 3.2), (9, 2.6), (14, 2.2), (17, 0), (13, -1.6), (6, -2), (-6, -2), (-13, -1.6)]
spikes = [(-14, 0), (-17, 5), (-13, 2), (-12, 7)]
guard = B.plate('guard', [(x * S, (yy + 44) * S) for x, yy in outline], -y(1.4), y(1.4), GOLD)
for sx in (1, -1):
    B.plate('wing%d' % sx, [(sx * 14 * S, 46 * S), (sx * 24 * S, 64 * S), (sx * 19 * S, 50 * S), (sx * 16 * S, 45 * S)], -y(0.9), y(0.9), GOLD)     # long up-swept spike
    B.plate('wingb%d' % sx, [(sx * 14 * S, 42 * S), (sx * 23 * S, 30 * S), (sx * 16 * S, 44.5 * S)], -y(0.9), y(0.9), GOLD)
B.lathe('gem_guard', [(0.0, 44.2 * S), (1.6 * S, 45.4 * S), (0.0, 47.2 * S)], GEM, sides=6, origin=(0, 0, 1.5 * S), axis='y')
# grip and pommel
B.lathe('grip', [(1.4 * S, 6 * S), (1.7 * S, 10 * S), (1.7 * S, 38 * S), (1.4 * S, 43 * S)], GRIP, sides=10)
for k in range(6): B.lathe('ring%d' % k, [(1.9 * S, (8 + k * 6.5) * S), (1.9 * S, (9 + k * 6.5) * S)], GOLD, sides=10)
B.lathe('pommel', [(0.2 * S, 0), (2.6 * S, 1.5 * S), (3.2 * S, 3.5 * S), (2.4 * S, 5.6 * S), (1.2 * S, 6.2 * S)], GOLD, sides=10)
B.lathe('pommel_gem', [(0.0, -0.4 * S), (1.4 * S, 0.8 * S), (0.0, 2.2 * S)], GEM, sides=8, origin=(0, 0, 0), axis='y')

# every object keeps its own transform = identity (bl_lib builds in world space): export and render
meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
for o in meshes: o.data.polygons.foreach_set('use_smooth', [True] * len(o.data.polygons))
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'sword.glb'), export_format='GLB')

# lights + camera, tilted sword on a dark floor
bpy.ops.object.light_add(type='AREA', location=(3, -6, 6)); k = bpy.context.object; k.data.energy = 900; k.data.size = 6
bpy.ops.object.light_add(type='AREA', location=(-6, 3, 2)); r = bpy.context.object; r.data.energy = 500; r.data.size = 5; r.data.color = (1, 0.3, 0.3)
pivot = bpy.data.objects.new('pivot', None); sc.collection.objects.link(pivot)
for o in meshes: o.parent = pivot
pivot.rotation_euler = (math.radians(90), math.radians(58), 0)
pivot.location = -(pivot.rotation_euler.to_matrix() @ Vector((0, 9.4, 0)))   # sword centre at the origin
cam_d = bpy.data.cameras.new('cam'); cam = bpy.data.objects.new('cam', cam_d); sc.collection.objects.link(cam); sc.camera = cam
cam.location = (0, -30, 0); cam.rotation_euler = (math.radians(90), 0, 0); cam_d.lens = 50; cam_d.sensor_width = 36
sc.render.resolution_x = sc.render.resolution_y = 640
sc.render.filepath = os.path.join(OUT, 'prop_blender.png'); sc.render.image_settings.file_format = 'PNG'
sc.cycles.samples = 48
bpy.context.view_layer.update()
bpy.ops.render.render(write_still=True)
print('wrote', sc.render.filepath, len(meshes), 'meshes')
