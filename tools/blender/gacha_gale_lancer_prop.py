"""Gale Lancer's wind spear: jade shaft, gold collars, leaf-shaped blade, swept wing-fins, wind ribbons. Plain bpy (not bl_lib's baking pipeline: no UV bake, vertex-free flat materials).
    python3 tools/blender/gacha_gale_lancer_prop.py   -> tools/blender/out/gale_lancer_spear.glb + docs/owner/art/npc_designs/gale_lancer/prop_blender.png"""
import bpy, bmesh, math, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUTG = os.path.join(ROOT, 'tools', 'blender', 'out', 'gale_lancer_spear.glb')
OUTP = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'gale_lancer', 'prop_blender.png')
bpy.ops.wm.read_factory_settings(use_empty=True)
def mat(n, c, metal=0.0, rough=0.4, emit=0.0):
    m = bpy.data.materials.new(n); m.use_nodes = True; b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = (*c, 1); b.inputs['Metallic'].default_value = metal; b.inputs['Roughness'].default_value = rough
    if emit:
        b.inputs['Emission Color'].default_value = (*c, 1); b.inputs['Emission Strength'].default_value = emit
    return m
JADE, GOLD, BLADE, WIND = mat('jade', (0.08, 0.3, 0.17), 0.2, 0.35), mat('gold', (0.9, 0.65, 0.18), 1, 0.25), mat('blade', (0.75, 0.95, 0.82), 0.8, 0.15), mat('wind', (0.5, 1, 0.6), 0, 0.5, 2.5)
def put(ob, m): ob.data.materials.append(m); bpy.context.collection.objects.link(ob) if ob.name not in bpy.context.collection.objects else None; return ob
def cyl(n, r, z0, z1, m, v=16, r2=None):
    bm = bmesh.new(); bmesh.ops.create_cone(bm, cap_ends=True, segments=v, radius1=r, radius2=r if r2 is None else r2, depth=z1 - z0)
    bmesh.ops.translate(bm, verts=bm.verts, vec=(0, 0, (z0 + z1) / 2)); me = bpy.data.meshes.new(n); bm.to_mesh(me); bm.free()
    for p in me.polygons: p.use_smooth = True
    return put(bpy.data.objects.new(n, me), m)
def mesh(n, verts, faces, m):
    me = bpy.data.meshes.new(n); me.from_pydata(verts, [], faces); me.update(); return put(bpy.data.objects.new(n, me), m)
cyl('shaft', 0.035, -1.2, 1.3, JADE)
cyl('grip', 0.045, -0.25, 0.3, GOLD)
for z in (1.3, 1.34): cyl('collar%s' % z, 0.06, z - 0.02, z + 0.03, GOLD)
cyl('butt', 0.05, -1.3, -1.2, GOLD, r2=0.02)
# leaf blade: extruded lozenge outline, thin in x
pts = [(0, 1.32), (0.11, 1.55), (0.12, 1.8), (0.0, 2.15), (-0.12, 1.8), (-0.11, 1.55)]
v = [(-0.012, y, z) for y, z in [(p[0], p[1]) for p in pts]]
v = [(-0.012, p[0], p[1]) for p in pts] + [(0.012, p[0], p[1]) for p in pts]; n = len(pts)
mesh('blade', v, [list(range(n))[::-1], list(range(n, 2 * n))] + [[i, (i + 1) % n, n + (i + 1) % n, n + i] for i in range(n)], BLADE)
# wing fins either side of the socket (swept feathers) and a gold ridge
for s in (1, -1):
    mesh('fin%d' % s, [(0.0, 0.0, 1.32), (s * 0.28, 0.0, 1.5), (s * 0.34, 0.0, 1.7), (s * 0.1, 0.0, 1.55)], [[0, 1, 2, 3]], GOLD)
    for k in range(3):
        z = 1.2 - 0.22 * k
        mesh('leaf%d_%d' % (s, k), [(0, 0, z), (s * 0.2, 0, z + 0.07), (s * 0.09, 0, z - 0.1)], [[0, 1, 2]], BLADE)
# wind ribbons: spiral tubes (curves) around the shaft
for i in range(3):
    cu = bpy.data.curves.new('wind%d' % i, 'CURVE'); cu.dimensions = '3D'; cu.bevel_depth = 0.012; sp = cu.splines.new('POLY'); sp.points.add(40)
    for j, p in enumerate(sp.points):
        t = j / 40; a = t * math.pi * 5 + i * 2.1; r = 0.1 + 0.16 * t
        p.co = (math.cos(a) * r, math.sin(a) * r, -0.9 + 2.2 * t, 1)
    put(bpy.data.objects.new('wind%d' % i, cu), WIND)
bpy.ops.export_scene.gltf(filepath=OUTG, export_format='GLB')
# preview
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); bpy.context.collection.objects.link(cam)
cam.location = (3.6, -3.6, 1.0); cam.data.lens = 50
em = bpy.data.objects.new('t', None); bpy.context.collection.objects.link(em); em.location = (0, 0, 0.45)
c = cam.constraints.new('TRACK_TO'); c.target = em; c.track_axis = 'TRACK_NEGATIVE_Z'; c.up_axis = 'UP_Y'
bpy.context.scene.camera = cam
for loc, e in (((3, -3, 4), 400), ((-3, -2, 2), 200)):
    l = bpy.data.objects.new('l', bpy.data.lights.new('l', 'POINT')); l.data.energy = e; l.location = loc; bpy.context.collection.objects.link(l)
w = bpy.data.worlds.new('w'); w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (0.55, 0.72, 0.9, 1); bpy.context.scene.world = w
sc = bpy.context.scene; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 24; sc.render.resolution_x = sc.render.resolution_y = 640
sc.render.filepath = OUTP; bpy.ops.render.render(write_still=True); print('ok')
