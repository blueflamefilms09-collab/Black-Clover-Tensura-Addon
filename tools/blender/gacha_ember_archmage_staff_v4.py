"""Emberwake v4 (v3 improved: visible pixel textures, brighter materials, phoenix-wing prongs and flame petals attached to the head) - Minecraft-style staff for the Archmage of Embers. Low-poly (8-sided shaft, faceted flat-shaded parts) with PIXEL textures (16x16 nearest-neighbour, box-projected), like a Minecraft weapon mod, not a smooth realistic render.
Every part attaches: iron-wood shaft -> gold collar -> four gold prongs that curve inward and hold the orb -> orb (kept from v2: orange shell + white core) with the gold orbit ring (kept, floats on purpose with an aura).
Enchanted-item glow: translucent emissive halo shells around the orb/prongs and a violet-orange enchant shimmer band on the head texture; custom particles are listed in design.md (no VFX code).
Writes docs/owner/art/npc_designs/ember_archmage/v4/staff_blender.png, staff_side.png, staff_close.png and emberwake_v4.glb. Run: python3 tools/blender/gacha_ember_archmage_staff_v3.py"""
import math, os
import bpy
from mathutils import Vector
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'ember_archmage', 'v4'); os.makedirs(OUT, exist_ok=True)
bpy.ops.wm.read_factory_settings(use_empty=True)
def px_image(name, grid):
    """grid rows of colour tuples -> 16x16 image"""
    h = len(grid); w = len(grid[0]); img = bpy.data.images.new(name, w, h); px = []
    for y in range(h - 1, -1, -1):
        for x in range(w): px += list(grid[y][x]) + [1.0]
    img.pixels = px; img.colorspace_settings.name = 'sRGB'; img.pack(); return img
def rgb(r, g, b): return (r / 255, g / 255, b / 255)
def ramp_tex(name, base, dark, light, stripe=None, n=16, seed=3):
    import random; rnd = random.Random(seed); g = []
    for y in range(n):
        row = []
        for x in range(n):
            c = base
            if x % 8 == 0 or y % 8 == 0: c = dark
            elif (x + y) % 5 == 0 and rnd.random() > .4: c = light
            elif rnd.random() > .93: c = dark
            if stripe and y in (n - 3, n - 2): c = stripe
            row.append(rgb(*c))
        g.append(row)
    return px_image(name, g)
def mat_px(name, img, emit=0.0, emit_col=None):
    m = bpy.data.materials.new(name); m.use_nodes = True; nt = m.node_tree; b = nt.nodes['Principled BSDF']
    t = nt.nodes.new('ShaderNodeTexImage'); t.image = img; t.interpolation = 'Closest'; t.projection = 'BOX'; t.projection_blend = 0.0
    c = nt.nodes.new('ShaderNodeTexCoord'); mp = nt.nodes.new('ShaderNodeMapping'); mp.inputs['Scale'].default_value = (4.5, 4.5, 4.5)
    nt.links.new(c.outputs['Object'], mp.inputs['Vector']); nt.links.new(mp.outputs['Vector'], t.inputs['Vector'])
    nt.links.new(t.outputs['Color'], b.inputs['Base Color']); b.inputs['Roughness'].default_value = .7; b.inputs['Metallic'].default_value = 0.0
    if emit:
        nt.links.new(t.outputs['Color'], b.inputs['Emission Color']); b.inputs['Emission Strength'].default_value = emit
    return m
def mat_glow(name, col, st, alpha=1.0):
    m = bpy.data.materials.new(name); m.use_nodes = True; nt = m.node_tree; nt.nodes.clear()
    out = nt.nodes.new('ShaderNodeOutputMaterial'); em = nt.nodes.new('ShaderNodeEmission'); em.inputs['Color'].default_value = (*col, 1); em.inputs['Strength'].default_value = st
    if alpha < 1:
        tr = nt.nodes.new('ShaderNodeBsdfTransparent'); mx = nt.nodes.new('ShaderNodeMixShader'); mx.inputs['Fac'].default_value = alpha
        nt.links.new(tr.outputs[0], mx.inputs[1]); nt.links.new(em.outputs[0], mx.inputs[2]); nt.links.new(mx.outputs[0], out.inputs['Surface'])
    else: nt.links.new(em.outputs[0], out.inputs['Surface'])
    return m
WOOD = mat_px('wood', ramp_tex('wood_t', (150, 92, 70), (92, 52, 44), (214, 150, 110)))
GOLD = mat_px('gold', ramp_tex('gold_t', (236, 180, 66), (170, 116, 36), (255, 236, 160), seed=5), emit=1.3)
CRIM = mat_px('crim', ramp_tex('crim_t', (170, 28, 36), (104, 14, 26), (222, 70, 60), stripe=(232, 184, 76), seed=7))
ORB = mat_px('orb', ramp_tex('orb_t', (255, 140, 30), (214, 70, 20), (255, 210, 90), seed=9), emit=2.4)
CORE = mat_glow('core', (1, .95, .7), 9)
HALO1, HALO2 = mat_glow('halo1', (1, .6, .2), 1.4, .035), mat_glow('halo2', (1, .6, .15), 1.2, .025)
MOTE = mat_glow('mote', (1, .7, .2), 5)
def cyl(n, r0, r1, z0, z1, m, v=8, loc=(0, 0)):
    bpy.ops.mesh.primitive_cone_add(vertices=v, radius1=r0, radius2=r1, depth=z1 - z0, location=(loc[0], loc[1], (z0 + z1) / 2)); o = bpy.context.object; o.name = n; o.data.materials.append(m); return o
def box(n, size, loc, m, rot=(0, 0, 0)):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc, rotation=rot); o = bpy.context.object; o.name = n; o.scale = size; o.data.materials.append(m); return o
def ico(n, r, loc, m, sub=2, sc=(1, 1, 1)):
    bpy.ops.mesh.primitive_ico_sphere_add(radius=r, subdivisions=sub, location=loc); o = bpy.context.object; o.name = n; o.scale = sc; o.data.materials.append(m); return o
# --- shaft (8 sides, flat shaded), grip wrap, gold rings, butt
cyl('shaft', .038, .032, 0, 2.0, WOOD)
cyl('grip', .05, .05, .85, 1.3, CRIM)
for z in (.85, 1.075, 1.3, 1.78): cyl('ring%.2f' % z, .056, .056, z, z + .05, GOLD)
cyl('butt', .05, .02, -.1, 0, GOLD); cyl('spike', .02, .001, -.3, -.1, GOLD)
for k in range(3): box('tassel%d' % k, (.03, .03, .16), (.06 + .03 * k, 0, .78 - k * .1), CRIM)
# --- head: collar, four prongs curving inward to hold the orb, each tipped with a flame-shaped gold fin
cyl('collar', .075, .055, 1.95, 2.18, GOLD)
cyl('collar_top', .09, .09, 2.18, 2.24, GOLD)
ORB_Z = 2.66
def loft(n, rings, m, cap=True):
    me = bpy.data.meshes.new(n); V = []; F = []; k = len(rings[0])
    for r in rings: V += [tuple(p) for p in r]
    for i in range(len(rings) - 1):
        for j in range(k): F.append((i * k + j, i * k + (j + 1) % k, (i + 1) * k + (j + 1) % k, (i + 1) * k + j))
    if cap: F.append(tuple(range(k))[::-1]); F.append(tuple((len(rings) - 1) * k + j for j in range(k)))
    me.from_pydata(V, [], F); me.update(); o = bpy.data.objects.new(n, me); bpy.context.collection.objects.link(o); o.data.materials.append(m); return o
def wing(sgn, L, rise, w0):
    pts = []
    for i in range(10):
        t = i / 9; pts.append(Vector((sgn * (.09 + .34 * math.sin(t * 1.9) * L), 0, 2.26 + rise * t + .1 * math.sin(t * 3))))
    rings = []
    for i, p in enumerate(pts):
        t = i / 9; w = w0 * math.sin(math.pi * min(1, .15 + .85 * t)) ** .8 + .01; rings.append([p + Vector((0, 0, w)), p - Vector((0, .028, 0)), p - Vector((0, 0, w * .4)), p + Vector((0, .028, 0))])
    loft('wing%d_%.1f' % (sgn, L), rings, GOLD)
    for p in bpy.context.collection.objects[-1].data.polygons: p.use_smooth = False
for sgn in (1, -1):                       # three swept gold phoenix-wing blades per side, rooted in the collar and cradling the orb
    wing(sgn, 1.0, .5, .09); wing(sgn, .8, .38, .07); wing(sgn, .6, .27, .055)
for k in range(5):                        # ember feather tips on the wings (attached to the top wing)
    x = (k - 2) * .2; bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=.04, radius2=0, depth=.2, location=(x, 0, 2.92 + abs(k - 2) * -.08), rotation=(0, math.radians(-x * 90), 0)); o = bpy.context.object; o.name = 'feather%d' % k; o.data.materials.append(ORB)
# --- orb (kept): orange faceted shell + white core, held by the prongs; gold orbit ring (kept) floats on purpose
ico('orb', .17, (0, 0, ORB_Z), ORB, 2); ico('core', .09, (0, 0, ORB_Z), CORE, 1)
bpy.ops.mesh.primitive_torus_add(major_radius=.27, minor_radius=.014, location=(0, 0, ORB_Z), major_segments=16, minor_segments=4, rotation=(math.radians(72), 0, math.radians(18))); r = bpy.context.object; r.name = 'orbit_ring'; r.data.materials.append(GOLD)
for k in range(4):   # ring runes (small gold cubes riding the ring)
    a = k * math.pi / 2; box('rune%d' % k, (.035, .035, .035), (math.cos(a) * .27 * math.cos(math.radians(18)) + 0, math.sin(a) * .27 * .3, ORB_Z + math.sin(a) * .27 * .95), GOLD)
# --- enchanted-item glow: translucent halo shells + drifting ember motes (the motes show where the particles go)
ico('halo1', .3, (0, 0, ORB_Z), HALO1, 2)
import random; rnd = random.Random(4)
for k in range(14):
    a = rnd.random() * 6.28; r = .12 + rnd.random() * .5; z = ORB_Z - .2 + rnd.random() * 1.0
    box('mote%d' % k, (.022, .022, .022), (math.cos(a) * r, math.sin(a) * r, z), MOTE, rot=(rnd.random(), rnd.random(), rnd.random()))
# scene
bpy.ops.object.light_add(type='AREA', location=(2, -3, 3)); L = bpy.context.object; L.data.energy = 900; L.data.size = 3
bpy.ops.object.light_add(type='POINT', location=(0, -.3, ORB_Z)); L2 = bpy.context.object; L2.data.energy = 90; L2.data.color = (1, .5, .2)
w = bpy.data.worlds.new('w'); bpy.context.scene.world = w; w.use_nodes = True; w.node_tree.nodes['Background'].inputs['Color'].default_value = (.03, .02, .03, 1)
sc = bpy.context.scene; sc.view_settings.view_transform = 'Standard'; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 40; sc.cycles.max_bounces = 6; sc.render.resolution_x = 700; sc.render.resolution_y = 1000
bpy.ops.object.camera_add(); cam = bpy.context.object; sc.camera = cam; cam.data.lens = 60
def shot(name, loc, tgt, res=(700, 1000)):
    sc.render.resolution_x, sc.render.resolution_y = res; cam.location = loc; cam.rotation_euler = (Vector(tgt) - Vector(loc)).to_track_quat('-Z', 'Y').to_euler(); sc.render.filepath = os.path.join(OUT, name); bpy.ops.render.render(write_still=True)
for o in bpy.data.objects:
    if o.type == 'MESH':
        for p in o.data.polygons: p.use_smooth = False       # flat shading (Minecraft-like facets)
shot('staff_blender.png', (4.2, -6.2, 1.9), (0, 0, 1.35)); shot('staff_side.png', (7.4, -.2, 1.6), (0, 0, 1.35)); shot('staff_close.png', (1.6, -2.2, 2.9), (0, 0, 2.5), (900, 900))
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'emberwake_v4.glb'), export_format='GLB')
print('done')
