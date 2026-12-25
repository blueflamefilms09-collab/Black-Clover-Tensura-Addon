"""Void Fletcher's longbow: black-gold recurve limbs, gold fins + star studs, light-thread string, dark-star arrow. Plain bpy (flat materials, no bake).
    python3 tools/blender/gacha_void_fletcher_prop.py -> tools/blender/out/void_fletcher_bow.glb + docs/owner/art/npc_designs/void_fletcher/prop_blender.png"""
import bpy, bmesh, math, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUTG = os.path.join(ROOT, 'tools', 'blender', 'out', 'void_fletcher_bow.glb')
OUTP = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'void_fletcher', 'prop_blender.png')
bpy.ops.wm.read_factory_settings(use_empty=True)
def mat(n, c, metal=0.0, rough=0.4, emit=0.0):
    m = bpy.data.materials.new(n); m.use_nodes = True; b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = (*c, 1); b.inputs['Metallic'].default_value = metal; b.inputs['Roughness'].default_value = rough
    if emit:
        b.inputs['Emission Color'].default_value = (*c, 1); b.inputs['Emission Strength'].default_value = emit
    return m
BLK, GOLD, GLOW, VIO = mat('black', (0.03, 0.02, 0.06), 0.6, 0.3), mat('gold', (0.95, 0.7, 0.2), 0.8, 0.3, 0.6), mat('glow', (0.9, 0.5, 1.0), 0, 0.5, 12), mat('vio', (0.35, 0.12, 0.7), 0.3, 0.3, 0.6)
def put(ob, m): ob.data.materials.append(m); bpy.context.collection.objects.link(ob); return ob
def curve(n, pts, r, m):
    cu = bpy.data.curves.new(n, 'CURVE'); cu.dimensions = '3D'; cu.bevel_depth = r; cu.bevel_resolution = 3
    sp = cu.splines.new('NURBS'); sp.points.add(len(pts) - 1)
    for p, c in zip(sp.points, pts): p.co = (*c, 1)
    sp.use_endpoint_u = True; sp.order_u = 4
    return put(bpy.data.objects.new(n, cu), m)
def cyl(n, r, z0, z1, m, r2=None, loc=(0, 0)):
    bm = bmesh.new(); bmesh.ops.create_cone(bm, cap_ends=True, segments=16, radius1=r, radius2=r if r2 is None else r2, depth=z1 - z0)
    bmesh.ops.translate(bm, verts=bm.verts, vec=(loc[0], loc[1], (z0 + z1) / 2)); me = bpy.data.meshes.new(n); bm.to_mesh(me); bm.free()
    return put(bpy.data.objects.new(n, me), m)
def star(n, c, s, m):   # four-point dark star, flat in the XZ plane
    x, y, z = c; v = [(x, y, z + s), (x + s * .25, y, z + s * .25), (x + s, y, z), (x + s * .25, y, z - s * .25), (x, y, z - s), (x - s * .25, y, z - s * .25), (x - s, y, z), (x - s * .25, y, z + s * .25)]
    me = bpy.data.meshes.new(n); me.from_pydata(v, [], [list(range(8))]); me.update(); return put(bpy.data.objects.new(n, me), m)
# limbs: (y=0 grip) -> tips sweep toward the archer (-y)
up = [(0, 0, 0.15), (0, -0.02, 0.6), (0, -0.1, 1.0), (0, -0.26, 1.35), (0, -0.5, 1.62)]
dn = [(x, y, -z) for x, y, z in up]
curve('limb_up', up, 0.11, GOLD); curve('limb_dn', dn, 0.11, GOLD)
curve('trim_up', [(0.07, y, z) for _, y, z in up], 0.03, BLK); curve('trim_dn', [(0.07, y, z) for _, y, z in dn], 0.03, BLK)
curve('inlay_up', [(0.1, y, z) for _, y, z in up], 0.014, VIO); curve('inlay_dn', [(0.1, y, z) for _, y, z in dn], 0.014, VIO)
cyl('grip', 0.075, -0.2, 0.2, BLK); cyl('wrap', 0.085, -0.06, 0.08, GOLD)
for s in (1, -1):
    cyl('tip%d' % s, 0.06, s * 1.6, s * 1.74, GOLD, r2=0.008, loc=(0, -0.5)); star('fin%d' % s, (0.05, -0.02, s * 0.85), 0.26, GOLD)
curve('string', [(0, -0.5, 1.66), (0, -0.52, 0.8), (0, -0.55, 0), (0, -0.52, -0.8), (0, -0.5, -1.66)], 0.016, GLOW)
# nocked arrow (z-up bow, arrow points along +y)
a = cyl('shaft', 0.022, -0.5, 1.4, BLK); a.rotation_euler = (math.radians(-90), 0, 0); a.location = (0, 0.4, 0)
h = cyl('head', 0.035, 1.4, 1.55, VIO, r2=0.0); h.rotation_euler = (math.radians(-90), 0, 0); h.location = (0, 0.4, 0)
star('arrow_star', (0, 1.95, 0), 0.34, GLOW); star('arrow_star2', (0, 1.95, 0), 0.2, GLOW).rotation_euler = (0, math.radians(90), 0)
for i in range(3):
    a = i * 2.094; f = cyl('fletch%d' % i, 0.002, -0.5, -0.2, VIO); f.scale = (14, 1, 1) if False else (1, 1, 1)
bpy.ops.export_scene.gltf(filepath=OUTG, export_format='GLB')
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); bpy.context.collection.objects.link(cam)
cam.location = (3.6, -4.2, 1.2); cam.data.lens = 40
em = bpy.data.objects.new('t', None); bpy.context.collection.objects.link(em); em.location = (0, 0.2, 0)
c = cam.constraints.new('TRACK_TO'); c.target = em; c.track_axis = 'TRACK_NEGATIVE_Z'; c.up_axis = 'UP_Y'
bpy.context.scene.camera = cam
for loc, e in (((3, -3, 4), 500), ((-3, -2, 2), 250)):
    l = bpy.data.objects.new('l', bpy.data.lights.new('l', 'POINT')); l.data.energy = e; l.location = loc; bpy.context.collection.objects.link(l)
w = bpy.data.worlds.new('w'); w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (0.2, 0.08, 0.36, 1); bpy.context.scene.world = w
bd = bpy.data.objects.new('bd', bpy.data.meshes.new('bd')); bd.data.from_pydata([(-14, 2.4, -9), (14, 2.4, -9), (14, 2.4, 9), (-14, 2.4, 9)], [], [(0, 1, 2, 3)]); bpy.context.collection.objects.link(bd)
bm_ = bpy.data.materials.new('bdm'); bm_.use_nodes = True; nt = bm_.node_tree; nt.nodes.clear(); tc = nt.nodes.new('ShaderNodeTexCoord'); sp = nt.nodes.new('ShaderNodeSeparateXYZ'); cr = nt.nodes.new('ShaderNodeValToRGB'); em_ = nt.nodes.new('ShaderNodeEmission'); ou = nt.nodes.new('ShaderNodeOutputMaterial')
cr.color_ramp.elements[0].color = (0.05, 0.01, 0.12, 1); cr.color_ramp.elements[1].color = (0.7, 0.15, 0.8, 1); em_.inputs[1].default_value = 1.2
nt.links.new(tc.outputs['Object'], sp.inputs[0]); mr = nt.nodes.new('ShaderNodeMapRange'); mr.inputs[1].default_value = -4; mr.inputs[2].default_value = 6; nt.links.new(sp.outputs['Z'], mr.inputs[0]); nt.links.new(mr.outputs[0], cr.inputs[0]); nt.links.new(cr.outputs[0], em_.inputs[0]); nt.links.new(em_.outputs[0], ou.inputs[0]); bd.data.materials.append(bm_)
sc = bpy.context.scene; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 24; sc.render.resolution_x = sc.render.resolution_y = 640
sc.render.filepath = OUTP; bpy.ops.render.render(write_still=True); print('ok')
