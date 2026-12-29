"""Clockwork Golem signature prop: the giant clock-face tower shield, modelled in Blender (bpy) with bmesh-free primitives + bl_lib materials.
Exports docs/owner/art/npc_designs/clockwork/clock_shield.glb and a Cycles-CPU preview prop_blender.png (640x640).
    python3 tools/blender/gacha_clockwork_prop.py
This is a reference/preview model of the shield (the in-game cube model is the Blockbench-format one in gacha_new/clockwork.py)."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy
import bl_lib as B
from mathutils import Vector

OUT = os.path.join(B.ROOT, 'docs', 'owner', 'art', 'npc_designs', 'clockwork')
os.makedirs(OUT, exist_ok=True)
sc = B.reset(samples=40)
BRONZE = B.mat('bronze', B.rgb(150, 98, 44), 0.9, 0.38, bump='hammer', bscale=3.0, bstr=0.25, bevel=0.12)
BRASS = B.mat('brass', B.rgb(226, 176, 72), 1.0, 0.25, bevel=0.1)
DARK = B.mat('dark', B.rgb(52, 34, 22), 0.7, 0.5, bevel=0.05)
FACE = B.mat('face', B.rgb(232, 214, 168), 0.0, 0.6, bump='grain', bscale=2.0, bstr=0.1, bevel=0.0)
RED = B.mat('red', B.rgb(150, 24, 36), 0.0, 0.8, bevel=0.0)
GLOW = B.mat('glow', B.rgb(255, 170, 40), 0.0, 0.4, emit=B.rgb(255, 150, 30), strength=6.0, bevel=0.0)

def link(ob, m):
    ob.data.materials.clear(); ob.data.materials.append(m); return ob
def prim(kind, m, loc, name, **kw):
    getattr(bpy.ops.mesh, 'primitive_%s_add' % kind)(location=loc, **kw)
    ob = bpy.context.active_object; ob.name = name
    bpy.ops.object.shade_smooth(); return link(ob, m)
def box(m, loc, size, name, rz=0.0):
    ob = prim('cube', m, loc, name); ob.scale = (size[0] / 2, size[1] / 2, size[2] / 2); ob.rotation_euler[2] = rz; return ob
def cyl(m, loc, r, d, name, v=48):
    return prim('cylinder', m, loc, name, radius=r, depth=d, vertices=v)

cyl(BRONZE, (0, 0, 0), 17.5, 3.0, 'body')                       # shield body, z is the front
cyl(FACE, (0, 0, 1.6), 14.5, 0.6, 'face')                       # cream dial
prim('torus', BRASS, (0, 0, 1.4), 'rim_ring', major_radius=15.6, minor_radius=1.3, major_segments=64, minor_segments=12)
prim('torus', BRASS, (0, 0, 2.0), 'inner_ring', major_radius=12.3, minor_radius=0.35, major_segments=64, minor_segments=8)
prim('torus', BRONZE, (0, 0, 1.0), 'edge_ring', major_radius=17.4, minor_radius=1.0, major_segments=64, minor_segments=10)
for k in range(24):                                              # gear teeth round the outer edge
    a = 2 * math.pi * k / 24
    box(BRONZE, (math.cos(a) * 18.4, math.sin(a) * 18.4, 0), (2.4, 2.2, 2.6), 'tooth%d' % k, a + math.pi / 2)
for k in range(12):                                              # hour ticks and pips
    a = 2 * math.pi * k / 12
    big = k % 3 == 0
    box(DARK, (math.cos(a) * 10.6, math.sin(a) * 10.6, 2.1), (2.8 if big else 1.4, 0.7 if big else 0.5, 0.3), 'tick%d' % k, a)
    prim('uv_sphere', BRASS, (math.cos(a) * 13.3, math.sin(a) * 13.3, 2.2), 'pip%d' % k, radius=0.55, segments=10, ring_count=6)
def hand(length, width, ang, z, name):
    a = math.radians(ang)
    ob = box(BRASS, (math.cos(a) * length / 2.2, math.sin(a) * length / 2.2, z), (length, width, 0.35), name, a)
    tip = prim('cone', BRASS, (math.cos(a) * length * 0.95 / 2 + math.cos(a) * length * 0.5, math.sin(a) * length * 0.95 / 2 + math.sin(a) * length * 0.5, z), name + '_tip', radius1=width * 0.9, depth=2.0, vertices=4)
    tip.rotation_euler[1] = math.pi / 2; tip.rotation_euler[2] = a; return ob
hand(9.5, 1.0, 118, 2.7, 'hour'); hand(13.0, 0.7, 35, 3.1, 'minute')
prim('uv_sphere', BRASS, (0, 0, 3.0), 'hub', radius=1.5, segments=24, ring_count=12)
prim('uv_sphere', GLOW, (0, 0, 4.1), 'hub_gem', radius=0.7, segments=16, ring_count=8)
for k in range(8):                                               # rivet studs on the rim
    a = 2 * math.pi * (k + 0.5) / 8
    prim('uv_sphere', BRASS, (math.cos(a) * 15.6, math.sin(a) * 15.6, 2.7), 'rivet%d' % k, radius=0.7, segments=10, ring_count=6)
box(DARK, (0, 0, -2.4), (6, 30, 1.2), 'strap_v', 0); box(DARK, (0, 0, -2.4), (30, 4, 1.2), 'strap_h', 0)   # back straps
for sx in (-1, 1): box(BRASS, (sx * 9, 0, -3.1), (2.6, 7, 1.0), 'buckle%d' % sx)
prim('torus', BRONZE, (0, 0, -1.5), 'back_ring', major_radius=9, minor_radius=0.8, major_segments=48, minor_segments=8)
# red banner tied at the bottom, like the card's sash
box(RED, (4, -18.5, 0.5), (5, 10, 0.5), 'sash')
for ob in list(bpy.data.objects):
    if ob.type == 'MESH': ob.select_set(True)
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'clock_shield.glb'), export_format='GLB', use_selection=False)
# render
for n, loc, e, rot in (('sun', (30, -40, 60), 3.0, None),):
    ld = bpy.data.lights.new(n, 'SUN'); ld.energy = e; lo = bpy.data.objects.new(n, ld); sc.collection.objects.link(lo); lo.rotation_euler = (math.radians(40), math.radians(10), math.radians(25))
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); sc.collection.objects.link(cam); sc.camera = cam
cam.data.type = 'ORTHO'; cam.data.ortho_scale = 52
cam.location = (-22, -30, 40); cam.rotation_euler = (math.radians(38), 0, math.radians(-35))
sc.render.resolution_x = sc.render.resolution_y = 640; sc.render.filepath = os.path.join(OUT, 'prop_blender.png'); sc.cycles.samples = 40
sc.render.film_transparent = False
sc.world.node_tree.nodes['Background'].inputs['Color'].default_value = (1, 1, 1, 1)
bpy.ops.render.render(write_still=True)
print('ok')
