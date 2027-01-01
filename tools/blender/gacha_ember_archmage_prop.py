"""Archmage of Embers props, modelled with bpy: the swooping flame phoenix (curved neck, head with beak and crest, body, two swept wings of curved leaf-shaped feather ribbons, long arcing tail) and the flame halo/crown (ring of curved flame blades on a gold band), emission materials, Cycles CPU preview.
Standalone: writes docs/owner/art/npc_designs/ember_archmage/{prop_blender.png, ember_archmage_props.glb}.  Run: python3 tools/blender/gacha_ember_archmage_prop.py"""
import math, os, random
import bpy
from mathutils import Vector
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'ember_archmage'); os.makedirs(OUT, exist_ok=True)
rnd = random.Random(7)
bpy.ops.wm.read_factory_settings(use_empty=True)
def mat(name, col, em, st):
    m = bpy.data.materials.new(name); m.use_nodes = True; b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = col; b.inputs['Roughness'].default_value = 0.4; b.inputs['Emission Color'].default_value = em; b.inputs['Emission Strength'].default_value = st
    return m
WHITE, HOT, MID, RED, DARK, GOLD, EYE = (mat('white', (1, .95, .6, 1), (1, .9, .55, 1), 1.5), mat('hot', (1, .8, .3, 1), (1, .75, .25, 1), 1.0), mat('mid', (1, .4, .05, 1), (1, .38, .04, 1), 0.8),
                                         mat('red', (.8, .08, .03, 1), (.9, .1, .03, 1), 0.7), mat('dark', (.45, .03, .02, 1), (.55, .04, .02, 1), 0.5), mat('gold', (.9, .6, .1, 1), (1, .6, .1, 1), 0.8), mat('eye', (0, 0, 0, 1), (0, 0, 0, 1), 0))
FEATHER_MATS = [HOT, MID, MID, RED, DARK]

def arc(p0, ang0, dang, length, n=14, plane='xz', drift=0.0):
    """points of a curved path: ang measured from +z (up) toward -x (back), turned by dang (degrees) over the length, so wings and tails sweep."""
    pts = [Vector(p0)]; a = math.radians(ang0); step = length / n
    for i in range(n):
        a += math.radians(dang) / n
        p = pts[-1] + Vector((-math.sin(a) * step, drift / n, math.cos(a) * step)); pts.append(p)
    return pts

def ribbon(name, pts, width, m, tip=0.0, thick=0.012):
    """leaf-shaped feather ribbon along pts (widest ~35% along, pointed tip), solidified a little."""
    me = bpy.data.meshes.new(name); n = len(pts); verts = []; faces = []
    for i, p in enumerate(pts):
        t = i / (n - 1); w = width * (math.sin(math.pi * min(1.0, 0.12 + 0.88 * t ** 0.8)) ** 0.8) * (1 - tip * t)
        d = (pts[min(i + 1, n - 1)] - pts[max(i - 1, 0)]).normalized(); side = d.cross(Vector((0, 1, 0))).normalized()
        verts += [p + side * w, p - side * w]
    for i in range(n - 1): faces.append((2 * i, 2 * i + 1, 2 * i + 3, 2 * i + 2))
    me.from_pydata(verts, [], faces); me.update(); o = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(o)
    o.data.materials.append(m); s = o.modifiers.new('s', 'SOLIDIFY'); s.thickness = thick
    for pl in me.polygons: pl.use_smooth = True
    return o
def tube(name, pts, r0, r1, m):
    cu = bpy.data.curves.new(name, 'CURVE'); cu.dimensions = '3D'; cu.bevel_depth = 1.0; cu.bevel_resolution = 4
    sp = cu.splines.new('POLY'); sp.points.add(len(pts) - 1)
    for i, p in enumerate(pts): sp.points[i].co = (p.x, p.y, p.z, 1); sp.points[i].radius = r0 + (r1 - r0) * i / (len(pts) - 1)
    o = bpy.data.objects.new(name, cu); bpy.context.collection.objects.link(o); o.data.materials.append(m); return o
def sphere(name, r, loc, m, sc=(1, 1, 1)):
    bpy.ops.mesh.primitive_ico_sphere_add(radius=r, subdivisions=3, location=loc); o = bpy.context.object; o.name = name; o.scale = sc; o.data.materials.append(m); return o
def cone(name, r, depth, loc, direction, m):
    bpy.ops.mesh.primitive_cone_add(vertices=8, radius1=r, radius2=0.002, depth=depth, location=loc); o = bpy.context.object; o.name = name
    o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = Vector(direction).to_track_quat('Z', 'Y'); o.data.materials.append(m); return o

# ---- the phoenix (flying to the right, head at +x), centred near the origin
SH = Vector((0.15, 0, 1.15))            # wing root / shoulder
HEAD = Vector((1.35, 0, 1.62))
body = [Vector((-0.75, 0, 0.55)), Vector((-0.35, 0, 0.78)), Vector((0.1, 0, 1.02)), Vector((0.55, 0, 1.2)), Vector((0.95, 0, 1.38)), HEAD - Vector((0.1, 0, 0.02))]
tube('ph_body', body, 0.2, 0.11, MID)
sphere('ph_rump', 0.2, body[0], MID, (1.2, 1, 1))
sphere('ph_chest', 0.16, body[4], HOT, (1.3, 1, 1.1))
tube('ph_breast', body[1:5], 0.14, 0.08, HOT)
sphere('ph_head', 0.115, HEAD, WHITE, (1.25, 0.9, 1))
cone('ph_beak_u', 0.05, 0.3, HEAD + Vector((0.2, 0, -0.02)), (1, 0, -0.18), GOLD)
cone('ph_beak_l', 0.035, 0.2, HEAD + Vector((0.16, 0, -0.07)), (1, 0, -0.5), GOLD)
sphere('ph_eye', 0.025, HEAD + Vector((0.06, -0.09, 0.04)), EYE)
for k in range(4):                       # crest streaming back
    ribbon('ph_crest%d' % k, arc(HEAD + Vector((-0.04, 0, 0.1)), -75 + k * 14, -35, 0.55 - 0.05 * k, 8), 0.035, (WHITE, HOT, MID, RED)[k], 0.2)
for k in range(11):                      # near wing: sweeps up and back in long curved primaries
    t = k / 10
    pts = arc(SH + Vector((0, -0.03, 0.0)), 16 + t * 78, 38 + 18 * t, 1.55 + 0.55 * math.sin(t * 2.4) - 0.3 * t, 16, drift=-0.12)
    ribbon('ph_wa%d' % k, pts, 0.075 + 0.02 * math.sin(t * 3), FEATHER_MATS[min(4, int(t * 4.5))], 0.15)
for k in range(8):                       # far wing: out ahead and swooping down, behind the near one
    t = k / 7
    pts = arc(SH + Vector((0.2, 0.1, 0.0)), -30 - t * 60, -34 - 20 * t, 1.25 + 0.3 * math.sin(t * 2.6), 14, drift=0.15)
    ribbon('ph_wb%d' % k, pts, 0.07, FEATHER_MATS[min(4, 1 + int(t * 4))], 0.15)
for k in range(7):                       # tail: long streamers that arc up over and then trail back down
    t = k / 6
    pts = arc(body[0] + Vector((-0.05, 0.05 * (t - .5), -0.02)), 62 + t * 70, 70 + 30 * t, 2.2 + 0.5 * (k % 2) + 0.2 * t, 20, drift=0.1 * (t - .5))
    ribbon('ph_t%d' % k, pts, 0.06 + 0.015 * (k % 2), (HOT, MID, RED, DARK, RED, MID, HOT)[k], 0.12)
# ---- flame halo / crown: ring of curved flame blades on a gold band, bigger and brighter than before
CR = Vector((-1.9, 0, 2.2))
bpy.ops.mesh.primitive_torus_add(major_radius=0.42, minor_radius=0.025, location=CR, rotation=(math.radians(90), 0, 0)); bpy.context.object.name = 'crown_band'; bpy.context.object.data.materials.append(GOLD)
for i in range(18):
    a = i * math.tau / 18; base = CR + Vector((0.42 * math.sin(a), 0, 0.42 * math.cos(a)))
    L = 0.62 if i % 2 else 0.42
    d = Vector((math.sin(a), 0, math.cos(a))); pts = [base + d * (L * j / 8) + Vector((0, 0, 0)) + Vector((math.cos(a), 0, -math.sin(a))) * (0.07 * (j / 8) ** 2 * (1 if i % 2 else -1)) for j in range(9)]
    ribbon('crown_%d' % i, pts, 0.05, (WHITE, HOT, MID)[i % 3], 0.1)
sphere('crown_core', 0.17, CR, HOT, (1, 0.5, 1))
# ---- embers streaming along the wing and tail arcs (not random dots)
for i in range(30):
    t = i / 29; p = SH + Vector((-0.4 - 1.6 * t + rnd.uniform(-.1, .1), rnd.uniform(-.2, .1), 0.5 + 1.4 * math.sin(t * 2.6) + rnd.uniform(-.15, .15)))
    sphere('spark%d' % i, 0.012 + 0.012 * rnd.random(), p, (WHITE, HOT, MID)[i % 3])

bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'ember_archmage_props.glb'), export_format='GLB')
sc = bpy.context.scene
w = bpy.data.worlds.new('w'); w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (0.02, 0.012, 0.015, 1); sc.world = w
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); sc.collection.objects.link(cam); sc.camera = cam
cam.data.type = 'ORTHO'; cam.data.ortho_scale = 7.6; cam.location = (-0.3, -6, 1.3)
cam.rotation_euler = (Vector((-0.5, 0, 1.0)) - cam.location).to_track_quat('-Z', 'Y').to_euler()
ld = bpy.data.lights.new('k', 'AREA'); ld.energy = 200; ld.size = 4; lo = bpy.data.objects.new('k', ld); lo.location = (-2, -4, 4); lo.rotation_euler = (1, 0, -0.5); sc.collection.objects.link(lo)
sc.view_settings.view_transform = 'Standard'; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 24; sc.cycles.use_denoising = False
sc.render.resolution_x = 1000; sc.render.resolution_y = 640; sc.render.filepath = os.path.join(OUT, 'prop_blender.png')
bpy.ops.render.render(write_still=True); print('ok')
