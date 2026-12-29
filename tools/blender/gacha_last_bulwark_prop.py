"""The Last Bulwark's tower shield, modelled in Blender through the rule-14 pipeline (tools/blender/bl_lib.py: reset, mat, plate, bevel): a tapering arched slab (steel frame plate + crimson gate panel + arched cap + 5 crenellations),
a gold sigil (radiant ring, cross, 8 rays: emissive), crimson fleur banners, gauntlet-grip bar on the back. Proportions match the cube shield in tools/blockbench/gacha_new/last_bulwark.py (20 wide, ~50 tall, y = height, +z/-z = faces).
Exports docs/owner/art/npc_designs/last_bulwark/prop_gate_shield.glb + prop_blender.png (Cycles CPU). Not baked into the game model: the in-game shield is the Blockbench cube version (same silhouette and glow layer).
Run: python3 tools/blender/gacha_last_bulwark_prop.py"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bl_lib as B
import bpy
from mathutils import Vector
OUT = os.path.join(B.ROOT, 'docs', 'owner', 'art', 'npc_designs', 'last_bulwark'); os.makedirs(OUT, exist_ok=True)
sc = B.reset(samples=32)
rgb = B.rgb
STEEL = B.mat('steel', rgb(150, 146, 154), 1.0, 0.42, bump='hammer', bscale=2.0, bstr=0.25, groove=rgb(70, 66, 76))
STEEL_D = B.mat('steel_dark', rgb(88, 84, 96), 1.0, 0.5)
CRIM = B.mat('crimson', rgb(128, 22, 34), 0.0, 0.6, bump='grain', bscale=2.0, bstr=0.15)
GOLD = B.mat('gold', rgb(226, 176, 62), 1.0, 0.28)
GLOW = B.mat('sigil_glow', rgb(255, 226, 130), 0.0, 0.4, emit=rgb(255, 214, 100), strength=6.0)
HW, T = 10.0, 3.6                                       # half width, thickness (1 unit = 1 cm like the cube model's pixels)
def arch(w, y0, y1, taper):                              # outline of a slab that narrows toward the top
    return [(-w, y0), (w, y0), (w - taper, y1), (-(w - taper), y1)]
B.plate('frame', arch(HW, 0, 35, 0), -T / 2, T / 2, STEEL)
B.plate('frame_up1', arch(HW - 1.5, 35, 41, 1.5), -T / 2 + .1, T / 2 - .1, STEEL)
B.plate('frame_up2', arch(HW - 3.0, 41, 46, 2.0), -T / 2 + .2, T / 2 - .2, STEEL)
B.plate('cap', [(-7.5, 46), (7.5, 46), (7.5, 48.2), (-7.5, 48.2)], -T / 2 - .3, T / 2 + .3, STEEL_D)
B.plate('cap_gold', [(-7.7, 48.2), (7.7, 48.2), (7.7, 48.9), (-7.7, 48.9)], -T / 2 - .4, T / 2 + .4, GOLD)
for k in range(5): B.plate('merlon%d' % k, [(-7.0 + k * 3.5 - 1.0, 48.9), (-7.0 + k * 3.5 + 1.0, 48.9), (-7.0 + k * 3.5 + 1.0, 52.6), (-7.0 + k * 3.5 - 1.0, 52.6)], -T / 2, T / 2, STEEL)
zf = -T / 2                                              # front plane (-z faces the viewer)
B.plate('panel', [(-HW + 2.4, 2.4), (HW - 2.4, 2.4), (HW - 2.4, 33.6), (-HW + 2.4, 33.6)], zf - 0.25, zf, CRIM)
B.plate('panel_up', arch(HW - 3.6, 33.6, 41, 1.5), zf - 0.2, zf, CRIM)
for y in (9.0, 18.0, 27.0): B.plate('plank%d' % y, [(-HW + 2.4, y), (HW - 2.4, y), (HW - 2.4, y + 0.7), (-HW + 2.4, y + 0.7)], zf - 0.45, zf - 0.2, STEEL_D)
for s in (-1, 1): B.plate('rim%d' % s, [(s * (HW - 0.8), 0), (s * (HW - 0.1), 0), (s * (HW - 0.1), 35), (s * (HW - 0.8), 35)], zf - 0.55, zf, GOLD)
B.plate('foot', [(-HW - 1, 0), (HW + 1, 0), (HW + 1, 1.8), (-HW - 1, 1.8)], -T / 2 - .5, T / 2 + .5, STEEL_D)
cy = 27.7                                                # glowing sigil: ring, 8 rays, long cross
ring = bpy.ops.mesh.primitive_torus_add(location=(0, cy, zf - 0.7), major_radius=5.8, minor_radius=0.55, major_segments=48, minor_segments=8)
bpy.context.object.name = 'sigil_ring'; bpy.context.object.data.materials.append(GLOW)
def bar(name, x0, y0, x1, y1, w=0.7, m=GLOW): B.plate(name, [(x0 - w, y0), (x1 + w, y0), (x1 + w, y1), (x0 - w, y1)] if x0 != x1 else [(x0 - w, y0), (x0 + w, y0), (x0 + w, y1), (x0 - w, y1)], zf - 0.95, zf - 0.55, m)
bar('cross_v', 0, 8, 0, 34.5); bar('cross_h', -6.2, cy - 0.7, 6.2, cy + 0.7, 0.0); bar('guard', -2.0, 18.3, 2.0, 19.7, 0.0)
for k in range(8):
    a = math.radians(k * 45 + 22.5); x0, y0, x1, y1 = 6.8 * math.cos(a), cy + 6.8 * math.sin(a), 8.8 * math.cos(a), cy + 8.8 * math.sin(a)
    B.plate('ray%d' % k, [(x0 - 0.35, y0 - 0.35), (x1 - 0.35, y1 - 0.35), (x1 + 0.35, y1 + 0.35), (x0 + 0.35, y0 + 0.35)], zf - 0.85, zf - 0.55, GLOW)
boss = B.plate('boss', [(-2.1 + 4.2 * math.cos(t) * .5 + 0, 10.5 + 2.1 * math.sin(t)) for t in [k * math.pi / 4 for k in range(8)]], zf - 1.2, zf - 0.55, GOLD)
for s in (-1, 1):                                        # banners with a gold stripe
    B.plate('banner%d' % s, [(s * 9.6 - 1.8, 35), (s * 9.6 + 1.8, 35), (s * 9.6 + 1.8, 25), (s * 9.6, 23.5), (s * 9.6 - 1.8, 25)], zf - 0.8, zf - 0.55, CRIM)
    B.plate('banner_t%d' % s, [(s * 9.6 - 0.4, 33), (s * 9.6 + 0.4, 33), (s * 9.6 + 0.4, 27), (s * 9.6 - 0.4, 27)], zf - 0.95, zf - 0.8, GOLD)
B.plate('grip', [(-6, 14), (6, 14), (6, 15.6), (-6, 15.6)], T / 2, T / 2 + 1.2, STEEL_D)
for o in bpy.data.objects:
    if o.type == 'MESH' and o.name not in ('sigil_ring',): B.bevel(o, 0.12, 1)
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'prop_gate_shield.glb'), export_format='GLB')
sc.render.resolution_x, sc.render.resolution_y = 640, 640; sc.render.filepath = os.path.join(OUT, 'prop_blender.png')
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); sc.collection.objects.link(cam); sc.camera = cam
cam.location = Vector((-38, 46, -92)); zc = (cam.location - Vector((0, 25, 0))).normalized(); xc = Vector((0, 1, 0)).cross(zc).normalized(); yc = zc.cross(xc)   # y is the shield's up, not Blender's z
from mathutils import Matrix
cam.matrix_world = Matrix(((xc.x, yc.x, zc.x, cam.location.x), (xc.y, yc.y, zc.y, cam.location.y), (xc.z, yc.z, zc.z, cam.location.z), (0, 0, 0, 1))); cam.data.lens = 55
bpy.ops.render.render(write_still=True); print('ok')
