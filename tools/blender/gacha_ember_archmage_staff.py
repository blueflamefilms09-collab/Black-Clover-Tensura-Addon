"""Emberwake, the Phoenix Scepter - weapon prop for the Archmage of Embers (design proposal, not wired). Modelled in Blender (bpy): dark iron-wood shaft with gold rings and a wrapped grip,
a cradle of two swept gold phoenix-wing blades with ember feathers, a hovering molten orb with a core and a ring of six flame petals, crimson tassel.
Writes docs/owner/art/npc_designs/ember_archmage/v2/staff_blender.png (+ staff_side.png) and emberwake.glb.  Run: python3 tools/blender/gacha_ember_archmage_staff.py"""
import math, os
import bpy
from mathutils import Vector
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'ember_archmage', 'v2'); os.makedirs(OUT, exist_ok=True)
bpy.ops.wm.read_factory_settings(use_empty=True)
def mat(n, col, em=None, st=0.0, metal=0.0, rough=0.4):
    m = bpy.data.materials.new(n); m.use_nodes = True; b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = col; b.inputs['Metallic'].default_value = metal; b.inputs['Roughness'].default_value = rough
    if em: b.inputs['Emission Color'].default_value = em; b.inputs['Emission Strength'].default_value = st
    return m
WOOD, GOLD = mat('wood', (.07, .03, .03, 1), rough=.55), mat('gold', (.9, .62, .12, 1), metal=1, rough=.28)
RED = mat('red', (.55, .04, .05, 1), rough=.6)
HOT, MID, CORE = mat('hot', (1, .8, .3, 1), (1, .75, .25, 1), 1.6), mat('mid', (1, .35, .04, 1), (1, .3, .03, 1), 2.2), mat('core', (1, 1, .8, 1), (1, .95, .7, 1), 4)
def cyl(n, r0, r1, z0, z1, m, v=20, loc=(0, 0, 0)):
    bpy.ops.mesh.primitive_cone_add(vertices=v, radius1=r0, radius2=r1, depth=z1 - z0, location=(loc[0], loc[1], (z0 + z1) / 2)); o = bpy.context.object; o.name = n; o.data.materials.append(m); bpy.ops.object.shade_smooth(); return o
def torus(n, R, r, z, m):
    bpy.ops.mesh.primitive_torus_add(major_radius=R, minor_radius=r, location=(0, 0, z), major_segments=28, minor_segments=10); o = bpy.context.object; o.name = n; o.data.materials.append(m); bpy.ops.object.shade_smooth(); return o
def blade(n, pts, w, m, thick=0.03):
    """leaf-shaped ribbon along 3D pts, solidified"""
    me = bpy.data.meshes.new(n); V = []; F = []; N = len(pts)
    for i, p in enumerate(pts):
        t = i / (N - 1); ww = w * math.sin(math.pi * min(1, .1 + .9 * t)) ** .8
        V += [p + Vector((0, ww, 0)), p - Vector((0, ww, 0))]
    for i in range(N - 1): F.append((2 * i, 2 * i + 1, 2 * i + 3, 2 * i + 2))
    me.from_pydata(V, [], F); me.update(); o = bpy.data.objects.new(n, me); bpy.context.collection.objects.link(o); o.data.materials.append(m)
    s = o.modifiers.new('s', 'SOLIDIFY'); s.thickness = thick
    for p in me.polygons: p.use_smooth = True
    return o
# shaft (z up, grip at z~1.0, head at z~2.0)
cyl('shaft', .032, .026, 0, 2.0, WOOD)
cyl('grip', .04, .04, .85, 1.3, RED)
for z in (.85, 1.075, 1.3, 1.75, 1.95): torus('ring%.2f' % z, .045, .012, z, GOLD)
cyl('butt_cap', .04, .02, -.08, 0, GOLD); cyl('butt_spike', .02, .001, -.28, -.08, GOLD)
for k, dz in enumerate((.2, .3, .4)):
    cyl('tassel%d' % k, .012, .004, .85 - dz - .1, .85 - dz + .02, RED, v=8, loc=(.05 + .01 * k, 0, 0))
# head: collar + two swept gold wing blades forming a cradle
cyl('collar', .06, .045, 1.95, 2.12, GOLD)
for sgn in (1, -1):
    for k, (L, a0, w) in enumerate(((.62, 35, .09), (.5, 60, .08), (.38, 85, .07))):
        pts = []
        for i in range(14):
            t = i / 13; a = math.radians(a0 + 50 * t); r = L * t
            pts.append(Vector((sgn * (.06 + math.sin(a) * r * .95), 0, 2.08 + math.cos(a) * r * 1.25 - .0 * t)))
        blade('wing%d_%d' % (sgn, k), pts, w, GOLD if k == 0 else (HOT if k == 1 else MID))
    for k in range(3):   # ember feather tips
        base = Vector((sgn * (.38 + .1 * k), 0, 2.38 + .12 * k)); bpy.ops.mesh.primitive_cone_add(vertices=6, radius1=.03, radius2=.002, depth=.22, location=base, rotation=(0, math.radians(sgn * (25 + 12 * k)), 0))
        o = bpy.context.object; o.data.materials.append(MID if k % 2 else HOT)
# orb
bpy.ops.mesh.primitive_ico_sphere_add(radius=.16, subdivisions=4, location=(0, 0, 2.5)); o = bpy.context.object; o.name = 'orb'; o.data.materials.append(MID); bpy.ops.object.shade_smooth()
bpy.ops.mesh.primitive_ico_sphere_add(radius=.085, subdivisions=3, location=(0, 0, 2.5)); o = bpy.context.object; o.name = 'core'; o.data.materials.append(CORE)
torus('orb_ring', .24, .01, 2.5, GOLD).rotation_euler = (math.radians(70), 0, math.radians(20))
for k in range(6):
    a = k * math.pi / 3; bpy.ops.mesh.primitive_cone_add(vertices=6, radius1=.05, radius2=.002, depth=.34, location=(math.cos(a) * .2, math.sin(a) * .2, 2.78), rotation=(math.sin(a) * .5, -math.cos(a) * .5, 0))
    o = bpy.context.object; o.name = 'petal%d' % k; o.data.materials.append(HOT if k % 2 else MID)
# scene
bpy.ops.object.light_add(type='AREA', location=(2, -3, 3)); L = bpy.context.object; L.data.energy = 600; L.data.size = 3
bpy.ops.object.light_add(type='AREA', location=(-3, 2, 2)); L2 = bpy.context.object; L2.data.energy = 250; L2.data.size = 3; L2.data.color = (1, .5, .2)
w = bpy.data.worlds.new('w'); bpy.context.scene.world = w; w.use_nodes = True; w.node_tree.nodes['Background'].inputs['Color'].default_value = (.02, .012, .015, 1)
sc = bpy.context.scene; sc.view_settings.view_transform = 'Standard'; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 48; sc.render.resolution_x = 700; sc.render.resolution_y = 1000
bpy.ops.object.camera_add(); cam = bpy.context.object; sc.camera = cam; cam.data.lens = 60
def shot(name, loc, tgt=(0, 0, 1.15)):
    cam.location = loc; d = Vector(tgt) - Vector(loc); cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler(); sc.render.filepath = os.path.join(OUT, name); bpy.ops.render.render(write_still=True)
shot('staff_blender.png', (4.2, -6.2, 1.9), (0, 0, 1.35)); shot('staff_side.png', (7.4, -.2, 1.6), (0, 0, 1.35))
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'emberwake.glb'), export_format='GLB')
print('done')
