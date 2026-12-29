"""Veil-Dancer Empress's props: bow of woven light (curved limbs, rose blossoms, silver tips, glowing string), petal arrow, pink tassel. Plain bpy (no UV bake); drawn pose: string pulled back to the nock, petal arrow laid on the string through the grip, gold-pink glowing limbs.
    python3 tools/blender/gacha_veil_empress_prop.py   -> tools/blender/out/veil_empress_props.glb + docs/owner/art/npc_designs/veil_empress/prop_blender.png"""
import bpy, bmesh, math, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUTG = os.path.join(ROOT, 'tools', 'blender', 'out', 'veil_empress_props.glb')
OUTP = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'veil_empress', 'prop_blender.png')
os.makedirs(os.path.dirname(OUTG), exist_ok=True); os.makedirs(os.path.dirname(OUTP), exist_ok=True)
bpy.ops.wm.read_factory_settings(use_empty=True)
def mat(n, c, metal=0.0, rough=0.4, emit=0.0):
    m = bpy.data.materials.new(n); m.use_nodes = True; b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = (*c, 1); b.inputs['Metallic'].default_value = metal; b.inputs['Roughness'].default_value = rough
    if emit: b.inputs['Emission Color'].default_value = (*c, 1); b.inputs['Emission Strength'].default_value = emit
    return m
PINK, SILVER, ROSE = mat('pink', (1, 0.45, 0.68), 0, 0.3, 0.7), mat('silver', (0.8, 0.84, 0.9), 1, 0.2), mat('rose', (0.75, 0.1, 0.32), 0, 0.5, 0.4)
GOLDP = mat('goldpink', (1, 0.72, 0.55), 0.6, 0.25, 1.5)
GLOW, LEAF = mat('glow', (1, 0.85, 0.95), 0, 0.3, 6), mat('leaf', (0.25, 0.6, 0.4), 0, 0.5)
def put(ob, m):
    ob.data.materials.append(m); bpy.context.collection.objects.link(ob); return ob
def tube(n, pts, r, m, taper=False):
    cu = bpy.data.curves.new(n, 'CURVE'); cu.dimensions = '3D'; cu.bevel_depth = r; cu.bevel_resolution = 4
    sp = cu.splines.new('BEZIER' if False else 'POLY'); sp.points.add(len(pts) - 1)
    for p, c in zip(sp.points, pts): p.co = (*c, 1)
    return put(bpy.data.objects.new(n, cu), m)
def sphere(n, r, loc, m, sc=(1, 1, 1)):
    bpy.ops.mesh.primitive_uv_sphere_add(radius=r, location=loc, segments=20, ring_count=12); o = bpy.context.object; o.scale = sc; o.name = n
    o.data.materials.append(m); return o
# bow: C-curve in the XZ plane, height 2, limbs bow toward +x; limbs thinner toward tips (two tube layers)
H = 1.0
pts = lambda w: [(0.55 * math.cos(math.pi / 2 * t) * w + (0 if w == 1 else 0.05), 0, H * t) for t in [i / 30 for i in range(-30, 31)]]
def limb(t): return 0.5 * (1 - (abs(t) ** 1.8)) + 0.12
bow = [(0.5 * (1 - abs(t) ** 2.2), 0, H * t) for t in [i / 30 for i in range(-30, 31)]]
tube('bow', bow, 0.035, PINK); tube('bow_weave', [(x + 0.03, 0.02 * math.sin(z * 30), z) for x, _, z in bow], 0.018, GOLDP); tube('bow_glow', bow, 0.075, GLOW)
bpy.data.objects['bow_glow'].hide_render = True  # kept as a reference shell; the emission on the limbs carries the glow
for k in range(8): sphere('limb_gem', 0.022, (0.5 * (1 - abs(-0.9 + k * 0.26) ** 2.2) + 0.04, 0.02, -0.9 + k * 0.26), SILVER)
NOCK = (-0.38, 0, 0)
tube('string', [(0, 0, -H), NOCK, (0, 0, H)], 0.007, GLOW)
for z in (-H, H):
    sphere('tip', 0.04, (0, 0, z), SILVER, (1, 1, 2))
# rose blossoms on the limbs: layered petals
for k, z in enumerate((0.55, -0.6)):
    x = 0.5 * (1 - abs(z) ** 2.2)
    for r, s in ((0.07, 1.0), (0.05, 0.9), (0.03, 0.8)): sphere('rose%d' % k, r, (x, 0.02, z), ROSE if r > 0.04 else PINK, (1, 1, 0.7))
    for a in (0.8, 3.0): sphere('leaf%d' % k, 0.035, (x + 0.05 * math.cos(a), 0, z + 0.07 * math.sin(a)), LEAF, (1.6, 0.4, 0.6))
# grip + tassel
tube('grip', [(0.5, 0, -0.14), (0.5, 0, 0.14)], 0.032, ROSE); tube('tassel', [(0.46, 0, -0.14), (0.46, 0, -0.38)], 0.014, ROSE)
sphere('tassel_end', 0.035, (0.46, 0, -0.4), PINK, (1, 1, 1.8))
# petal arrow
tube('arrow', [NOCK, (1.05, 0, 0)], 0.009, GLOW)      # laid on the string, through the grip
for a in range(6): sphere('head_petal', 0.03, (1.08, 0, 0), PINK, (1.7, 0.5, 0.2)).rotation_euler = (a * 1.05, 0, 0)
for x in (-0.36, -0.28): sphere('fletch', 0.04, (x, 0, 0.03), PINK, (1.8, 0.25, 1)); sphere('fletch', 0.04, (x, 0.03, 0), PINK, (1.8, 1, 0.25))
# floating petals
for i, (x, y, z) in enumerate([(-0.5, -0.3, 0.6), (-0.7, 0.2, -0.2), (1.1, -0.2, 0.3), (0.9, 0.3, -0.7), (-0.3, 0.4, -0.9)]):
    o = sphere('petal%d' % i, 0.05, (x, y, z), PINK, (1.4, 0.8, 0.2)); o.rotation_euler = (i, i * 2, i)
bpy.ops.export_scene.gltf(filepath=OUTG, export_format='GLB')
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); bpy.context.collection.objects.link(cam)
cam.location = (0.35, -4.2, 0.1); cam.data.lens = 50
em = bpy.data.objects.new('t', None); bpy.context.collection.objects.link(em); em.location = (0.3, 0, 0)
c = cam.constraints.new('TRACK_TO'); c.target = em; c.track_axis = 'TRACK_NEGATIVE_Z'; c.up_axis = 'UP_Y'
bpy.context.scene.camera = cam
for loc, e in (((2, -3, 4), 500), ((-3, -2, 2), 250)):
    l = bpy.data.objects.new('l', bpy.data.lights.new('l', 'POINT')); l.data.energy = e; l.location = loc; bpy.context.collection.objects.link(l)
w = bpy.data.worlds.new('w'); w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.06, 0.2, 1); bpy.context.scene.world = w
sc = bpy.context.scene; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 24; sc.render.resolution_x = sc.render.resolution_y = 640
sc.render.filepath = OUTP; bpy.ops.render.render(write_still=True); print('ok')
