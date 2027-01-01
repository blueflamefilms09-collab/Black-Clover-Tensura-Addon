"""Sovereign of Hollow Stars (gacha SUR mage) signature prop, MADE IN BLENDER (bpy 5.x): the small black hole (sphere + tilted accretion disc + lensing ring),
three silver constellation rings with star-node beads and constellation lines, and the crown of eight orbiting dead stars (cratered, bumped).
Exports docs/owner/art/npc_designs/hollow_star/prop_blender.glb and renders a Cycles-CPU preview (prop_blender.png, 640x640, 40 samples).
The Blockbench model (tools/blockbench/gacha_new/hollow_star.py) carries a cube approximation of these; this mesh is the Blender master (not wired into the game).
Run: python3 tools/blender/gacha_hollow_star_prop.py"""
import math, os, random
import bpy

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'hollow_star')
os.makedirs(OUT, exist_ok=True)
rnd = random.Random(7)

bpy.ops.wm.read_factory_settings(use_empty=True)
sc = bpy.context.scene
sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 40; sc.cycles.use_denoising = False
sc.render.resolution_x = sc.render.resolution_y = 640

def mat(name, base, emit=None, strength=0.0, metal=0.0, rough=0.5):
    m = bpy.data.materials.new(name); m.use_nodes = True
    b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = (*base, 1); b.inputs['Metallic'].default_value = metal; b.inputs['Roughness'].default_value = rough
    if emit:
        b.inputs['Emission Color'].default_value = (*emit, 1); b.inputs['Emission Strength'].default_value = strength
    return m

def put(obj, m, smooth=True):
    obj.data.materials.append(m)
    if smooth:
        for p in obj.data.polygons: p.use_smooth = True
    return obj

SILVER = mat('silver', (0.85, 0.86, 0.95), (0.55, 0.5, 0.9), 0.6, 1.0, 0.25)
VOID = mat('void', (0, 0, 0), (0, 0, 0), 0.0, 0.0, 1.0)
DISC = mat('disc', (1, 0.5, 0.15), (1.0, 0.45, 0.9), 7.0)
LENS = mat('lens', (0.6, 0.4, 1.0), (0.55, 0.35, 1.0), 9.0)
STAR = mat('deadstar', (0.30, 0.28, 0.40), (0.35, 0.25, 0.85), 0.5, 0.2, 0.8)
BEAD = mat('bead', (1, 1, 1), (0.8, 0.85, 1.0), 12.0)

# black hole at origin
bpy.ops.mesh.primitive_uv_sphere_add(radius=1.15, segments=48, ring_count=24, location=(0, 0, 0)); put(bpy.context.object, VOID); bpy.context.object.name = 'black_hole_core'
bpy.ops.mesh.primitive_torus_add(major_radius=2.0, minor_radius=0.22, major_segments=96, minor_segments=16, location=(0, 0, 0), rotation=(math.radians(18), 0, math.radians(12))); put(bpy.context.object, DISC); bpy.context.object.name = 'accretion_disc'
bpy.ops.mesh.primitive_torus_add(major_radius=1.15, minor_radius=0.05, major_segments=96, minor_segments=12, location=(0, 0, 0), rotation=(math.radians(-18), math.radians(80), 0)); put(bpy.context.object, LENS); bpy.context.object.name = 'lensing_ring'
for k in range(1, 5):   # dust spirals: thin flattened tori inside the disc
    bpy.ops.mesh.primitive_torus_add(major_radius=2.0 + 0.3 * k, minor_radius=0.025, major_segments=96, minor_segments=8, rotation=(math.radians(18), 0, math.radians(12))); put(bpy.context.object, DISC)

# three constellation rings with beads (star nodes) and constellation lines between random nodes
rings = [(4.6, (math.radians(70), 0, 0)), (5.8, (math.radians(20), math.radians(40), 0)), (7.0, (math.radians(-35), math.radians(-25), math.radians(20)))]
for ri, (R, rot) in enumerate(rings):
    bpy.ops.mesh.primitive_torus_add(major_radius=R, minor_radius=0.07, major_segments=128, minor_segments=8, rotation=rot); put(bpy.context.object, SILVER); bpy.context.object.name = 'ring%d' % ri
    nodes = []
    for k in range(9):
        a = math.tau * k / 9 + ri
        p = (R * math.cos(a), R * math.sin(a), 0)
        bpy.ops.mesh.primitive_ico_sphere_add(radius=0.16 if k % 3 else 0.26, subdivisions=2, location=p, rotation=(0, 0, 0)); o = bpy.context.object; put(o, BEAD)
        o.parent = bpy.data.objects['ring%d' % ri]; nodes.append(p)
    ring = bpy.data.objects['ring%d' % ri]
    for k in (0, 3, 6):   # chord lines (thin cylinders in ring-local space)
        a, b = nodes[k], nodes[(k + 2) % 9]
        d = [b[i] - a[i] for i in range(3)]; L = math.sqrt(sum(x * x for x in d)); mid = [(a[i] + b[i]) / 2 for i in range(3)]
        bpy.ops.mesh.primitive_cylinder_add(radius=0.018, depth=L, vertices=6, location=mid, rotation=(0, math.pi / 2, math.atan2(d[1], d[0]))); c = bpy.context.object; put(c, SILVER, False); c.parent = ring

# crown: eight dead stars orbiting on a horizontal ring above (z up here)
for k in range(8):
    a = math.tau * k / 8
    bpy.ops.mesh.primitive_ico_sphere_add(radius=0.38 + 0.12 * (k % 3), subdivisions=3, location=(3.2 * math.cos(a), 3.2 * math.sin(a), 2.4 + 0.25 * math.sin(a * 3)))
    o = bpy.context.object; put(o, STAR)
    t = bpy.data.textures.new('crater%d' % k, 'VORONOI'); t.noise_scale = 0.9
    d = o.modifiers.new('crater', 'DISPLACE'); d.texture = t; d.strength = 0.12
bpy.ops.mesh.primitive_torus_add(major_radius=3.2, minor_radius=0.04, major_segments=96, minor_segments=8, location=(0, 0, 2.4)); put(bpy.context.object, SILVER)

# world: deep violet gradient with a few emissive star specks, lights, camera
w = bpy.data.worlds.new('void'); sc.world = w; w.use_nodes = True
w.node_tree.nodes['Background'].inputs['Color'].default_value = (0.012, 0.008, 0.035, 1); w.node_tree.nodes['Background'].inputs['Strength'].default_value = 1.0
for _ in range(90):
    a, b = rnd.uniform(0, math.tau), math.acos(rnd.uniform(-1, 1)); r = 30
    bpy.ops.mesh.primitive_ico_sphere_add(radius=rnd.uniform(0.04, 0.12), subdivisions=1, location=(r * math.sin(b) * math.cos(a), r * math.sin(b) * math.sin(a), r * math.cos(b))); put(bpy.context.object, BEAD, False)
for loc, e, col in (((6, -8, 7), 900, (0.75, 0.7, 1.0)), ((-8, 4, -3), 500, (0.6, 0.4, 1.0))):
    bpy.ops.object.light_add(type='AREA', location=loc); L = bpy.context.object; L.data.energy = e; L.data.size = 6; L.data.color = col
    L.rotation_euler = (math.radians(70), 0, math.radians(40 if loc[0] > 0 else -140))
bpy.ops.object.camera_add(location=(0.5, -23, 6.5), rotation=(math.radians(75), 0, 0)); sc.camera = bpy.context.object; sc.camera.data.lens = 50

sc.render.filepath = os.path.join(OUT, 'prop_blender.png'); sc.render.image_settings.file_format = 'PNG'
bpy.ops.render.render(write_still=True)
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'prop_blender.glb'), export_format='GLB')
print('objects', len(bpy.data.objects), '->', OUT)
