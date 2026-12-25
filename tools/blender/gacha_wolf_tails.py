"""Fluffy wolf tails for Winterfang and Fenrir (Blender, Minecraft style: faceted low-poly fur blobs + pixel-textured fur tufts, flat shading, 16x16 nearest-neighbour textures). Original design.
The tail is a chain of overlapping faceted blobs along a curling arc (thick in the middle, tapering, pale tip) covered with pyramid fur tufts in 3 tones; the root is an empty named `tail_root` (the attach point: the body's back at about 10 px above the feet) with a gentle keyframed sway.
Writes docs/owner/art/tails/<id>/{tail.png, tail_side.png, mock.png (tail on a grey placeholder body for scale, NOT the real skin), tail.glb}.  Run: python3 tools/blender/gacha_wolf_tails.py <winterfang|fenrir>"""
import math, os, random, sys
import bpy
from mathutils import Vector, Quaternion
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
WID = sys.argv[-1]
OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'tails', WID); os.makedirs(OUT, exist_ok=True)
bpy.ops.wm.read_factory_settings(use_empty=True)
rgb = lambda r, g, b: (r / 255, g / 255, b / 255)
PAL = {'winterfang': dict(base=(238, 244, 253), dark=(196, 214, 236), light=(255, 255, 255), tuft=(168, 206, 240), tip=(252, 254, 255)),
       'fenrir': dict(base=(196, 208, 228), dark=(132, 150, 186), light=(234, 242, 253), tuft=(96, 116, 160), tip=(226, 236, 248))}[WID]
def tex(name, base, dark, light, seed, n=16):
    rnd = random.Random(seed); img = bpy.data.images.new(name, n, n); px = []
    for y in range(n - 1, -1, -1):
        for x in range(n):
            r = rnd.random(); c = base
            if r > .9: c = light
            elif r < .08 or (x % 6 == 0 and r < .4): c = dark          # soft vertical fur streaks
            px += list(rgb(*c)) + [1.0]
    img.pixels = px; img.pack(); return img
def mat(name, img, scale=3.5):
    m = bpy.data.materials.new(name); m.use_nodes = True; nt = m.node_tree; b = nt.nodes['Principled BSDF']
    t = nt.nodes.new('ShaderNodeTexImage'); t.image = img; t.interpolation = 'Closest'; t.projection = 'BOX'; t.projection_blend = 0.0
    c = nt.nodes.new('ShaderNodeTexCoord'); mp = nt.nodes.new('ShaderNodeMapping'); mp.inputs['Scale'].default_value = (scale, scale, scale)
    nt.links.new(c.outputs['Object'], mp.inputs['Vector']); nt.links.new(mp.outputs['Vector'], t.inputs['Vector']); nt.links.new(t.outputs['Color'], b.inputs['Base Color']); b.inputs['Roughness'].default_value = .95
    return m
FUR = mat('fur', tex('fur', PAL['base'], PAL['dark'], PAL['light'], 1)); FURD = mat('furd', tex('furd', PAL['dark'], tuple(int(v * .7) for v in PAL['dark']), PAL['base'], 2)); TUFT = mat('tuft', tex('tuft', PAL['tuft'], tuple(int(v * .7) for v in PAL['tuft']), PAL['light'], 3)); TIP = mat('tip', tex('tip', PAL['tip'], PAL['light'], (255, 255, 255), 4))
rnd = random.Random(11)
bpy.ops.object.empty_add(location=(0, 0, 0)); root = bpy.context.object; root.name = 'tail_root'
N = 11; objs = []
def S(t): a = t * 1.15; return Vector((0, 1.05 * math.sin(a), .12 + .7 * (1 - math.cos(a))))
for i in range(N):
    t = i / (N - 1); p = S(t); T = (S(min(1, t + .03)) - S(max(0, t - .03))).normalized()
    w = (.11 + .19 * math.sin(math.pi * (t * .88 + .06))) * (1 - .3 * t ** 3); L = .24
    bpy.ops.mesh.primitive_ico_sphere_add(radius=1, subdivisions=2, location=p); o = bpy.context.object; o.name = 'blob%d' % i; o.scale = (w, L, w * .95); o.rotation_mode = 'QUATERNION'
    o.rotation_quaternion = T.to_track_quat('Y', 'Z') @ Quaternion((0, 1, 0), rnd.random() * 1.0); o.data.materials.append(TIP if i >= N - 2 else FUR); o.parent = root; objs.append(o)
    ring = 7 if i < N - 1 else 5
    for k in range(ring):                      # pyramid fur tufts around the blob, pointing out and back along the tail
        ang = k * 2 * math.pi / ring + rnd.random() * .6; ref = Vector((1, 0, 0)) if abs(T.x) < .9 else Vector((0, 0, 1)); U = T.cross(ref).normalized(); V = T.cross(U).normalized()
        d = (U * math.cos(ang) + V * math.sin(ang)); pos = p + d * w * .72 + T * rnd.uniform(-.06, .06); dirn = d
        bpy.ops.mesh.primitive_ico_sphere_add(radius=1, subdivisions=1, location=pos); c = bpy.context.object; c.name = 'puff%d_%d' % (i, k)                      # fluffy puff: a small faceted blob, slightly longer along the tail
        c.scale = (w * .5, w * .5, w * .5); c.rotation_mode = 'QUATERNION'; c.rotation_quaternion = T.to_track_quat('Y', 'Z') @ Quaternion((0, 1, 0), rnd.random() * 3); c.scale = (w * .48, w * .64, w * .48)
        c.data.materials.append(TIP if i >= N - 2 else (TUFT if (i + k) % 7 == 0 else (FURD if (i + k) % 3 == 0 else FUR))); c.parent = root; objs.append(c)
for o in objs:
    for p in o.data.polygons: p.use_smooth = False
# gentle sway animation (keyframed on the root, loop)
sc = bpy.context.scene; sc.frame_start, sc.frame_end = 1, 48
for f, z in ((1, 0), (13, .16), (25, 0), (37, -.16), (49, 0)):
    root.rotation_euler = (0, 0, z); root.keyframe_insert('rotation_euler', index=2, frame=f)
root.rotation_euler = (0, 0, 0); sc.frame_set(1)
# placeholder body for scale only (grey boxes, NOT the real skin): feet at z=0, back at y=+0.125; the tail attaches at z ~ 0.62
def box(n, size, loc):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc); o = bpy.context.object; o.name = n; o.scale = size
    m = bpy.data.materials.new(n); m.diffuse_color = (.5, .52, .58, 1); o.data.materials.append(m); return o
mock = [box('m_torso', (.5, .25, .75), (0, 0, 1.125)), box('m_head', (.5, .5, .5), (0, 0, 1.75)), box('m_legl', (.25, .25, .75), (.125, 0, .375)), box('m_legr', (.25, .25, .75), (-.125, 0, .375)), box('m_arml', (.25, .25, .75), (.375, 0, 1.125)), box('m_armr', (.25, .25, .75), (-.375, 0, 1.125))]
for o in mock: o.hide_render = True
bpy.ops.object.light_add(type='AREA', location=(3, -3, 4)); L = bpy.context.object; L.data.energy = 600; L.data.size = 4
bpy.ops.object.light_add(type='AREA', location=(-3, 3, 2)); L2 = bpy.context.object; L2.data.energy = 250; L2.data.size = 4
w = bpy.data.worlds.new('w'); bpy.context.scene.world = w; w.use_nodes = True; w.node_tree.nodes['Background'].inputs['Color'].default_value = (.12, .13, .17, 1)
sc.view_settings.view_transform = 'Standard'; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 32; sc.render.resolution_x, sc.render.resolution_y = 900, 900
bpy.ops.object.camera_add(); cam = bpy.context.object; sc.camera = cam; cam.data.lens = 55
def shot(name, loc, tgt):
    cam.location = loc; cam.rotation_euler = (Vector(tgt) - Vector(loc)).to_track_quat('-Z', 'Y').to_euler(); sc.render.filepath = os.path.join(OUT, name); bpy.ops.render.render(write_still=True)
shot('tail.png', (2.4, 2.6, 1.2), (0, .5, .55)); shot('tail_side.png', (3.4, .5, .6), (0, .5, .55))
for o in mock: o.hide_render = False
root.location = (0, .125, .62)
shot('mock.png', (3.2, 2.4, 1.3), (0, .35, .9))
root.location = (0, 0, 0)
for o in bpy.data.objects: o.select_set(False)
for o in objs + [root]: o.select_set(True)
bpy.context.view_layer.objects.active = root
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'tail.glb'), export_format='GLB', use_selection=True); print('done', WID)
