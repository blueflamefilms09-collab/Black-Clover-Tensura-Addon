"""Dawnbreaker Knight's props: dawnlight greatsword (gold crossguard with sun-disc pommel, glowing blade), sunburst halo, feathered wing. Plain bpy (no UV bake).
    python3 tools/blender/gacha_dawnbreaker_prop.py   -> tools/blender/out/dawnbreaker_prop.glb + docs/owner/art/npc_designs/dawnbreaker/prop_blender.png"""
import bpy, bmesh, math, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUTG = os.path.join(ROOT, 'tools', 'blender', 'out', 'dawnbreaker_prop.glb')
OUTP = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'dawnbreaker', 'prop_blender.png')
bpy.ops.wm.read_factory_settings(use_empty=True)
def mat(n, c, metal=0.0, rough=0.4, emit=0.0):
    m = bpy.data.materials.new(n); m.use_nodes = True; b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = (*c, 1); b.inputs['Metallic'].default_value = metal; b.inputs['Roughness'].default_value = rough
    b.inputs['Specular IOR Level'].default_value = 0.2
    b.inputs['Emission Color'].default_value = (*c, 1); b.inputs['Emission Strength'].default_value = emit or 0.25   # small self-light so no face can render pure black
    return m
GOLD, WHITE, LIGHT, ORANGE = mat('gold', (0.95, 0.68, 0.16), 0.55, 0.3), mat('white', (0.92, 0.92, 0.94), 0.1, 0.35), mat('dawn', (1, 0.85, 0.4), 0, 0.4, 6), mat('orange', (1, 0.45, 0.1), 0, 0.5, 3)
def put(ob, m): ob.data.materials.append(m); bpy.context.collection.objects.link(ob); return ob
def mesh(n, v, f, m):
    me = bpy.data.meshes.new(n); me.from_pydata(v, [], f); me.update()
    bm = bmesh.new(); bm.from_mesh(me); bmesh.ops.triangulate(bm, faces=bm.faces, quad_method='BEAUTY', ngon_method='EAR_CLIP'); bmesh.ops.recalc_face_normals(bm, faces=bm.faces); bm.to_mesh(me); bm.free()   # fixes the black undersides
    ob = put(bpy.data.objects.new(n, me), m)
    if len(set(round(q[1], 3) for q in v)) == 1:   # flat single-sheet meshes (feathers, rays): give them thickness so no side renders black
        sd = ob.modifiers.new('sd', 'SOLIDIFY'); sd.thickness = 0.01
    return ob
def cyl(n, r, z0, z1, m, r2=None, v=20):
    bm = bmesh.new(); bmesh.ops.create_cone(bm, cap_ends=True, segments=v, radius1=r, radius2=r if r2 is None else r2, depth=z1 - z0)
    bmesh.ops.translate(bm, verts=bm.verts, vec=(0, 0, (z0 + z1) / 2)); me = bpy.data.meshes.new(n); bm.to_mesh(me); bm.free()
    for p in me.polygons: p.use_smooth = True
    return put(bpy.data.objects.new(n, me), m)
def prism(n, pts, x0, x1, m):  # outline in (x,z), extruded along y
    k = len(pts); v = [(y, x0, z) for y, z in pts] + [(y, x1, z) for y, z in pts]
    return mesh(n, v, [list(range(k))[::-1], list(range(k, 2 * k))] + [[i, (i + 1) % k, k + (i + 1) % k, k + i] for i in range(k)], m)
# ---- greatsword, upright along z
cyl('grip', 0.07, -0.4, 0.2, WHITE); [cyl('wrap%d' % i, 0.082, -0.38 + i * 0.12, -0.33 + i * 0.12, GOLD) for i in range(5)]
cyl('pommel', 0.2, -0.58, -0.4, GOLD, v=24)  # sun disc
cyl('pommel_gem', 0.07, -0.52, -0.41, LIGHT)
for i in range(12):  # pommel rays
    a = i * math.pi / 6; prism('ray%d' % i, [(0.15 * math.cos(a), 0.15 * math.sin(a) - 0.46), (0.24 * math.cos(a + .07), 0.24 * math.sin(a + .07) - 0.46), (0.15 * math.cos(a + 0.15), 0.15 * math.sin(a + 0.15) - 0.46)], -0.01, 0.01, GOLD)
# crossguard: winged, sweeping up at the tips, with a central sun
prism('guard', [(-0.62, 0.22), (-0.52, 0.1), (-0.2, 0.1), (-0.12, 0.2), (0, 0.24), (0.12, 0.2), (0.2, 0.1), (0.52, 0.1), (0.62, 0.22), (0.5, 0.2), (0.2, 0.03), (-0.2, 0.03), (-0.5, 0.2)][::-1], -0.07, 0.07, GOLD)
for s in (1, -1):
    for k in range(4): prism('gf%d_%d' % (s, k), [(s * (0.14 + 0.1 * k), 0.06), (s * (0.26 + 0.1 * k), 0.17 + 0.03 * k), (s * (0.12 + 0.1 * k), 0.12)] if s > 0 else [(s * (0.12 + 0.1 * k), 0.12), (s * (0.26 + 0.1 * k), 0.17 + 0.03 * k), (s * (0.14 + 0.1 * k), 0.06)], -0.03, 0.03, WHITE)
cyl('sun', 0.1, 0.12, 0.2, GOLD, v=24); cyl('sun_core', 0.06, 0.115, 0.205, LIGHT)
cyl('ricasso', 0.05, 0.2, 0.34, GOLD, r2=0.045)
# blade: wide dawnlight blade with flat tip + inner glow
prism('blade', [(-0.085, 0.34), (0.085, 0.34), (0.1, 1.45), (0, 1.75), (-0.1, 1.45)], -0.022, 0.022, WHITE)
prism('blade_glow', [(-0.035, 0.4), (0.035, 0.4), (0.04, 1.45), (0, 1.66), (-0.04, 1.45)], -0.03, 0.03, LIGHT)
# ---- halo: ring + sunburst rays, floating beside the sword
hy = 1.0
bm = bmesh.new(); bmesh.ops.create_circle(bm, cap_ends=False, segments=48, radius=0.55); me = bpy.data.meshes.new('halo'); bm.to_mesh(me); bm.free()
ob = put(bpy.data.objects.new('halo', me), GOLD); ob.location = (1.1, 0, hy); ob.rotation_euler = (math.pi / 2, 0, 0)
sk = ob.modifiers.new('s', 'SCREW'); sk.angle = 0; sk.screw_offset = 0.04; sk.steps = 1; sk.render_steps = 1
d = cyl('halo_disc', 0.5, -0.01, 0.01, LIGHT, v=48); d.location = (1.1, 0, hy); d.rotation_euler = (math.pi / 2, 0, 0)
ob2 = put(bpy.data.objects.new('halo_l', bpy.data.curves.new('halo_c', 'CURVE')), LIGHT)
cu = ob2.data; cu.dimensions = '3D'; cu.bevel_depth = 0.02; sp = cu.splines.new('POLY'); sp.points.add(48)
for j, p in enumerate(sp.points): a = j / 48 * 2 * math.pi; p.co = (1.1 + 0.55 * math.cos(a), 0, hy + 0.55 * math.sin(a), 1)
for i in range(16):
    a = i * math.pi / 8; r0, r1 = 0.6, 0.95 if i % 2 == 0 else 0.78
    cx, cz = 1.1, hy
    mesh('hr%d' % i, [(cx + r0 * math.cos(a - .07), 0, hy + r0 * math.sin(a - .07)), (cx + r1 * math.cos(a), 0, hy + r1 * math.sin(a)), (cx + r0 * math.cos(a + .07), 0, hy + r0 * math.sin(a + .07))], [[0, 1, 2]], LIGHT)
# ---- wing: fanned, layered feathers
for t, (n, a0, a1, L0) in enumerate(((7, 75, -5, 1.1), (6, 65, 5, .8), (5, 55, 12, .5))):
    for k in range(n):
        a = math.radians(a0 + (a1 - a0) * k / (n - 1)); L = L0 - abs(k / (n - 1) - .35) * .25; z0 = 0.4; w = 0.13
        ux, uz = -math.cos(a), math.sin(a); px, pz = -uz * w, ux * w
        y = t * 0.012; ox, oz = -1.0, z0
        mesh('f%d_%d' % (t, k), [(ox + px, y, oz + pz), (ox + ux * L + px * .8, y, oz + uz * L + pz * .8), (ox + ux * L * 1.08, y, oz + uz * L * 1.08), (ox + ux * L - px * .8, y, oz + uz * L - pz * .8), (ox - px, y, oz - pz)], [[0, 1, 2, 3, 4]], WHITE if (k + t) % 2 == 0 else GOLD)
bpy.ops.export_scene.gltf(filepath=OUTG, export_format='GLB')
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); bpy.context.collection.objects.link(cam)
cam.location = (0.2, -6.2, 1.1); cam.data.lens = 40
em = bpy.data.objects.new('t', None); bpy.context.collection.objects.link(em); em.location = (0.05, 0, 0.7)
c = cam.constraints.new('TRACK_TO'); c.target = em; c.track_axis = 'TRACK_NEGATIVE_Z'; c.up_axis = 'UP_Y'; bpy.context.scene.camera = cam
for loc, e in (((3, -4, 4), 500), ((-3, -3, 2), 300), ((0, -3, -2.5), 350)):
    l = bpy.data.objects.new('l', bpy.data.lights.new('l', 'POINT')); l.data.energy = e; l.location = loc; bpy.context.collection.objects.link(l)
w = bpy.data.worlds.new('w'); w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (0.95, 0.55, 0.35, 1); bpy.context.scene.world = w
sc = bpy.context.scene; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 24; sc.render.resolution_x = sc.render.resolution_y = 640
sc.render.filepath = OUTP; bpy.ops.render.render(write_still=True); print('ok')
