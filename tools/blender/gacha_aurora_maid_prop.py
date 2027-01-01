"""Aurora Maid props, built FROM the in-game model: reads tools/blockbench/gacha/aurora_maid.bbmodel + aurora_maid_sheet.png and rebuilds the lantern (grip, fingers, cage, glass, halo),
the raised silver tray with the potion and its halo, and the aurora ribbon chains + sparkles as real meshes with the model's own box-UV layout and the baked sheet texture, so the Blender
prop is the same shape as the cubes (flat 1px tray, thin ribbon segments, hex-ish cage as cubes). Glow cubes (halo, potion, lantern glass, ribbons, sparkles) are emissive.
    python3 tools/blender/gacha_aurora_maid_prop.py   -> tools/blender/out/aurora_maid_props.glb + docs/owner/art/npc_designs/aurora_maid/prop_blender.png"""
import bpy, json, math, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
BB = os.path.join(ROOT, 'tools', 'blockbench', 'gacha')
OUTG = os.path.join(ROOT, 'tools', 'blender', 'out', 'aurora_maid_props.glb')
OUTP = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'aurora_maid', 'prop_blender.png')
os.makedirs(os.path.dirname(OUTG), exist_ok=True); os.makedirs(os.path.dirname(OUTP), exist_ok=True)
model = json.load(open(os.path.join(BB, 'aurora_maid.bbmodel')))
SZ = model['resolution']['width']
bpy.ops.wm.read_factory_settings(use_empty=True)
img = bpy.data.images.load(os.path.join(BB, 'aurora_maid_sheet.png')); img.alpha_mode = 'STRAIGHT'; img.colorspace_settings.name = 'sRGB'
PROPS = ('lantern_', 'finger_', 'thumb', 'tray', 'potion_', 'aur_', 'sp')
GLOW = ('lantern_halo', 'lantern_glass', 'potion_', 'aur_', 'sp')
def material(glow):
    m = bpy.data.materials.new('aurora_glow' if glow else 'aurora_solid'); m.use_nodes = True
    nt = m.node_tree; b = nt.nodes['Principled BSDF']; t = nt.nodes.new('ShaderNodeTexImage'); t.image = img; t.interpolation = 'Closest'
    nt.links.new(t.outputs['Color'], b.inputs['Base Color']); nt.links.new(t.outputs['Alpha'], b.inputs['Alpha'])
    b.inputs['Roughness'].default_value = 0.35
    if glow:
        nt.links.new(t.outputs['Color'], b.inputs['Emission Color']); b.inputs['Emission Strength'].default_value = 2.5
    return m
MAT = {False: material(False), True: material(True)}
def rotm(r):
    x, y, z = (math.radians(v) for v in r)
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    Rx = [[1, 0, 0], [0, cx, -sx], [0, sx, cx]]; Ry = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]; Rz = [[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]
    mm = lambda A, B: [[sum(A[i][k] * B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    return mm(Rz, mm(Ry, Rx))
def build(e):
    (x0, y0, z0), (x1, y1, z1) = e['from'], e['to']; inf = e.get('inflate', 0)
    x0, y0, z0, x1, y1, z1 = x0 - inf, y0 - inf, z0 - inf, x1 + inf, y1 + inf, z1 + inf
    w, h, d = (int(round(b - a)) for a, b in ((x0, x1), (y0, y1), (z0, z1))); u, v = e['uv_offset']
    # face -> (corners LT, RT, RB, LB as seen from outside) + the sheet rect (x, y, w, h) of that face, Blockbench box-UV layout
    F = {'north': (((x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0)), (u + d, v + d, w, h)),
         'south': (((x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)), (u + 2 * d + w, v + d, w, h)),
         'east': (((x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1)), (u + d + w, v + d, d, h)),
         'west': (((x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0)), (u, v + d, d, h)),
         'up': (((x1, y1, z0), (x0, y1, z0), (x0, y1, z1), (x1, y1, z1)), (u + d, v, w, d)),
         'down': (((x1, y0, z1), (x0, y0, z1), (x0, y0, z0), (x1, y0, z0)), (u + d + w, v, w, d))}
    m = rotm(e['rotation']) if e.get('rotation') else None; o = e.get('origin', [0, 0, 0])
    def tx(p):
        if m: dv = [p[i] - o[i] for i in range(3)]; p = tuple(o[i] + sum(m[i][k] * dv[k] for k in range(3)) for i in range(3))
        return (p[0] * 0.1, -p[2] * 0.1, p[1] * 0.1)          # model (x, y up, z) -> blender (x, -z, up), 1 px = 1 cm
    verts, faces, uvs = [], [], []
    for corners, (fx, fy, fw, fh) in F.values():
        i0 = len(verts); verts += [tx(c) for c in corners]; faces.append((i0, i0 + 1, i0 + 2, i0 + 3))
        for (cu, cv) in ((fx, fy), (fx + fw, fy), (fx + fw, fy + fh), (fx, fy + fh)): uvs.append((cu / SZ, 1 - cv / SZ))
    me = bpy.data.meshes.new(e['name']); me.from_pydata(verts, [], faces); me.update()
    layer = me.uv_layers.new(name='UVMap')
    for k, uv in enumerate(uvs): layer.data[k].uv = uv
    ob = bpy.data.objects.new(e['name'], me); bpy.context.collection.objects.link(ob)
    ob.data.materials.append(MAT[any(e['name'].startswith(g) for g in GLOW)])
    return ob
els = [e for e in model['elements'] if e['name'].startswith(PROPS)]
for e in els: build(e)
bpy.ops.export_scene.gltf(filepath=OUTG, export_format='GLB')
# front orthographic camera on the whole prop set (lantern low-right, raised tray upper-left in the model's own placement)
xs = [c * 0.1 for e in els for c in (e['from'][0], e['to'][0])]; zs = [c * 0.1 for e in els for c in (e['from'][1], e['to'][1])]
cx, cz = (min(xs) + max(xs)) / 2, (min(zs) + max(zs)) / 2; span = max(max(xs) - min(xs), max(zs) - min(zs)) * 1.1
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); bpy.context.collection.objects.link(cam)
cam.data.type = 'ORTHO'; cam.data.ortho_scale = span; cam.location = (cx, 6, cz); cam.rotation_euler = (math.radians(90), 0, math.radians(180))
bpy.context.scene.camera = cam
w = bpy.data.worlds.new('w'); w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.08, 0.18, 1); bpy.context.scene.world = w
l = bpy.data.objects.new('sun', bpy.data.lights.new('sun', 'SUN')); l.data.energy = 3; l.rotation_euler = (math.radians(50), 0, math.radians(140)); bpy.context.collection.objects.link(l)
sc = bpy.context.scene; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 24
sc.render.resolution_x, sc.render.resolution_y = 900, 900
sc.render.filepath = OUTP; bpy.ops.render.render(write_still=True); print('ok', len(els), 'cubes')
