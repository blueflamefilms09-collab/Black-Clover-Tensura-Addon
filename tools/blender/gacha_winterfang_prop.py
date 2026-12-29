"""Winterfang's twin ice-fang blade (prop for the follower card design). Made in Blender (bpy) with tools/blender/bl_lib.py helpers (reset, mat, loft, ring, lozenge):
a curved, tapering fang blade with a back-edge of ice crystals, a frost-blue wrapped grip, a white-fur wrapped guard and a pommel crystal.
Writes docs/owner/art/npc_designs/winterfang/prop.glb and prop_blender.png (Cycles CPU, 640x640).   python3 tools/blender/gacha_winterfang_prop.py"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy
from mathutils import Vector
import bl_lib as B
OUT = os.path.join(B.ROOT, 'docs', 'owner', 'art', 'npc_designs', 'winterfang')
os.makedirs(OUT, exist_ok=True)
B.reset(samples=24)
ICE = B.mat('ice', B.rgb(150, 215, 245), 0.0, 0.08, emit=B.rgb(70, 200, 255), strength=1.3, bump='hammer', bscale=1.6, bstr=0.7, bevel=0.1, groove=B.rgb(60, 130, 215), gamount=0.55)   # faceted frost: voronoi bump, deep-blue in the cracks, strong cyan glow
ICE_D = B.mat('ice_deep', B.rgb(60, 130, 210), 0.0, 0.2, emit=B.rgb(40, 140, 255), strength=2.4, bump='hammer', bscale=2.0, bstr=0.5, bevel=0.1)
SNOW = B.mat('snow', B.rgb(235, 244, 255), 0.0, 0.95, bump='leather', bscale=3.0, bstr=0.4, bevel=0.0)
STEEL = B.mat('steel', B.rgb(120, 140, 170), 0.9, 0.35, bump='brushed', bevel=0.08)
LEATH = B.mat('wrap', B.rgb(40, 70, 130), 0.0, 0.6, bump='wrap', bscale=3.0, bstr=0.6, bevel=0.05)
FUR = B.mat('fur', B.rgb(236, 242, 250), 0.0, 0.9, bump='leather', bscale=2.0, bstr=0.5, bevel=0.0)
# grip + pommel + guard (y is length, cm)
B.lathe('grip', [(0.0, -4), (1.6, -3.5), (1.5, -2), (1.5, 8), (1.7, 8.5), (0.0, 8.6)], LEATH, sides=12)
B.gem('pommel', 2.0, ICE_D, center=(0, -5.0, 0), depth=1.0, crown=0.5, sides=6, axis='y')
B.lathe('guard', [(0.0, 8.6), (3.6, 9.0), (3.9, 10.2), (3.2, 11.4), (0.0, 11.6)], FUR, sides=10, squash=1.0)
bpy.ops.mesh.primitive_cube_add(size=1, location=(0, 10.2, 0)); q = bpy.context.object; q.name = 'quillon'; q.scale = (14, 1.6, 1.4); q.data.materials.append(STEEL)
bpy.ops.object.transform_apply(scale=True)
# fang blade: rings along y, curving toward +z, tapering to a point; wide at the base, narrow tip
rings = []
N = 14
for i in range(N + 1):
    t = i / N
    y = 11.6 + t * 52
    w = 3.4 * (1 - t) ** 0.7 + 0.15
    th = 0.55 * (1 - t) + 0.08
    oz = 9.0 * t ** 2
    rings.append(B.ring(y, B.lozenge(w, th, flat=w * 0.35), 1.0, 1.0, oz=oz, tilt=0.0))
B.loft('blade', rings, ICE, caps=(True, True))
# ice crystals along the back edge (jagged fang spikes)
for k, (t, h) in enumerate([(0.12, 4.5), (0.28, 5.2), (0.44, 4.2), (0.6, 3.4), (0.75, 2.4)]):
    y = 11.6 + t * 52; oz = 9.0 * t ** 2; w = 3.4 * (1 - t) ** 0.7 + 0.15
    sp = [B.ring(y - 1.6, B.lozenge(0.9, 0.5), oz=oz, ox=-w + 0.2), B.ring(y + 0.6, B.lozenge(0.5, 0.35), oz=oz, ox=-w - h * 0.6), B.ring(y + 3.0, B.lozenge(0.08, 0.08), oz=oz, ox=-w - h)]
    B.loft('spike%d' % k, sp, ICE_D)
# shard crystals around the guard
for k, a in enumerate((0, 1.2, 2.4, 3.6, 4.8)):
    c = [Vector((3.6 * math.cos(a), 10.2, 3.6 * math.sin(a))), Vector((4.6 * math.cos(a), 12.6, 4.6 * math.sin(a))), Vector((3.2 * math.cos(a + .3), 10.8, 3.2 * math.sin(a + .3)))]
    B.obj('shard%d' % k, [tuple(c[0]), tuple(c[1]), tuple(c[2]), (0, 10.6, 0)], [(0, 1, 2), (0, 3, 1), (1, 3, 2), (2, 3, 0)], ICE)
# frost: a few loose shards and a thin hoar crust along the spine edge, then the export (before the snow plate, which is render-only)
for k, (x, y, z, h) in enumerate(((6, 24, 5, 3.0), (-5, 38, 6, 2.4), (8, 50, -4, 2.0), (-7, 18, -5, 2.6))):
    B.obj('flake%d' % k, [(x, y, z), (x + 0.5, y + h, z), (x - 0.5, y + h * .4, z + 0.5), (x, y + h * .4, z - 0.6)], [(0, 1, 2), (0, 3, 1), (1, 3, 2), (2, 3, 0)], ICE)
bpy.ops.object.select_all(action='SELECT')
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'prop.glb'), export_format='GLB', use_selection=True)
# preview: Cycles CPU
sc = bpy.context.scene
sc.render.resolution_x = sc.render.resolution_y = 640
sc.render.filepath = os.path.join(OUT, 'prop_blender.png')
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); sc.collection.objects.link(cam); sc.camera = cam
cam.location = (-25, 34, 80); cam.data.lens = 40
tgt = bpy.data.objects.new('t', None); tgt.location = (1, 33, 3); sc.collection.objects.link(tgt)
con = cam.constraints.new('TRACK_TO'); con.target = tgt; con.track_axis = 'TRACK_NEGATIVE_Z'; con.up_axis = 'UP_Y'
sc.world.node_tree.nodes['Background'].inputs['Strength'].default_value = 1.0
sc.view_settings.view_transform = 'Standard'
# render-only set: snow plate under the blade, dim cold world, cyan rim lights so the emission and the faceted frost read
bpy.ops.mesh.primitive_cylinder_add(radius=90, depth=1.2, location=(0, 28, -12)); pl = bpy.context.object; pl.data.materials.append(SNOW)
sc.world.node_tree.nodes['Background'].inputs['Strength'].default_value = 0.55
for loc, col, en in (((-40, 60, 30), (0.4, 0.8, 1.0), 9000), ((30, 10, 40), (0.5, 0.7, 1.0), 6000)):
    ld = bpy.data.lights.new('l', 'POINT'); ld.energy = en; ld.color = col; lo = bpy.data.objects.new('l', ld); lo.location = loc; sc.collection.objects.link(lo)
bpy.ops.render.render(write_still=True)
print('ok', sc.render.filepath, len([o for o in bpy.data.objects if o.type == 'MESH']), 'meshes')
