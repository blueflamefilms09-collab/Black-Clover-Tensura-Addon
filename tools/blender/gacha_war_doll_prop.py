"""War-Doll Seraph props made in Blender (bl_lib pipeline): the long glaive (gold-filigree crescent blade), a halo-ring blade, and a mechanical wing feather.
Exports docs/owner/art/npc_designs/war_doll/prop_blender.glb and renders a Cycles-CPU preview prop_blender.png.  python3 tools/blender/gacha_war_doll_prop.py
The in-game cube model (Blockbench side) only uses these as the design reference; the mesh is NOT baked into the entity texture."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bl_lib as B
import bpy
from mathutils import Vector
OUT = os.path.join(B.ROOT, 'docs', 'owner', 'art', 'npc_designs', 'war_doll')
os.makedirs(OUT, exist_ok=True)
sc = B.reset(samples=24)
GOLD = B.mat('gold', B.rgb(232, 186, 80), 1.0, 0.28)
PORC = B.mat('porcelain', B.rgb(240, 240, 244), 0.0, 0.25)
NAVY = B.mat('navy', B.rgb(40, 40, 120), 0.0, 0.5)
SILV = B.mat('silver', B.rgb(215, 222, 235), 1.0, 0.22)

# ---- glaive along +y (cm-ish units / 10): shaft, collars, ball joint, crescent blade
B.lathe('shaft', [(0.05, -10), (0.07, -9.6), (0.07, 9), (0.05, 9.2)], PORC, sides=10)
for y in (-8.6, -2, 4, 8.8):
    B.lathe('collar%.0f' % y, [(0.07, y - .18), (0.13, y - .1), (0.13, y + .1), (0.07, y + .18)], GOLD, sides=12)
B.lathe('ball', [(0.01, 9.2), (0.14, 9.3), (0.2, 9.5), (0.14, 9.75), (0.01, 9.85)], PORC, sides=12)
# head: broad central leaf + two big curved crescent blades (gold outer rim, silver face, gold filigree), like the card's gold/silver glaive head
leaf = [(0.0, 9.8), (0.9, 10.6), (1.2, 12.0), (0.9, 13.8), (0.0, 16.4), (-0.9, 13.8), (-1.2, 12.0), (-0.9, 10.6)]
B.plate('leaf', leaf, -0.03, 0.03, SILV)
B.plate('leaf_gold', [(0.0, 10.4), (0.12, 10.4), (0.12, 15.2), (0.0, 15.8), (-0.12, 15.2), (-0.12, 10.4)], 0.03, 0.05, GOLD)
for sg in (1, -1):
    outer = [(sg * 0.7, 9.8), (sg * 2.4, 10.4), (sg * 3.6, 11.8), (sg * 3.9, 13.6), (sg * 3.2, 15.4), (sg * 1.6, 16.6), (sg * 0.2, 17.0), (sg * 1.4, 15.6), (sg * 2.1, 14.0), (sg * 2.0, 12.4), (sg * 1.4, 11.0)]
    B.plate('cres%d' % sg, outer, -0.03, 0.03, SILV)
    rim = [(sg * 0.9, 9.7), (sg * 2.6, 10.3), (sg * 3.8, 11.8), (sg * 4.1, 13.6), (sg * 3.4, 15.5), (sg * 1.7, 16.8), (sg * 0.2, 17.2), (sg * 1.5, 15.6), (sg * 2.3, 14.0), (sg * 2.2, 12.4), (sg * 1.5, 11.0)]
    B.plate('cres_gold%d' % sg, rim, 0.03, 0.05, GOLD)
    B.plate('cres_fil%d' % sg, [(sg * 1.4, 11.2), (sg * 2.4, 12.2), (sg * 2.7, 13.6), (sg * 2.2, 15.0), (sg * 2.6, 13.8), (sg * 2.0, 12.0)], 0.05, 0.06, GOLD)
B.lathe('leaf_gem', [(0.01, -.2), (.22, -.1), (.22, .1), (.01, .2)], PORC, sides=10, axis='z', origin=(0, 12.0, 0.06))

# ---- halo-ring blade: gold ring with six outward blade spikes, standing at x=3
def circ(r, n=48): return [(r * math.cos(2 * math.pi * k / n), r * math.sin(2 * math.pi * k / n)) for k in range(n)]
ring_pts = [Vector((3.8 + 1.1 * math.cos(a), 6.0 + 1.1 * math.sin(a), 0)) for a in [2 * math.pi * k / 24 for k in range(24)]]
B.tube('halo_ring', ring_pts + [ring_pts[0]], 0.07, GOLD, sides=8, sub=1)
for k in range(6):
    a = 2 * math.pi * k / 6; c, s = math.cos(a), math.sin(a)
    cx, cy = 3.8 + 1.1 * c, 6.0 + 1.1 * s
    B.plate('spike%d' % k, [(cx - s * .12, cy + c * .12), (cx + c * .9, cy + s * .9), (cx + s * .12, cy - c * .12)], -0.025, 0.025, SILV)
B.lathe('halo_gem', [(0.01, -.15), (.18, -.05), (.18, .05), (.01, .15)], PORC, sides=10, axis='z', origin=(3.8, 6.0, 0))

# ---- mechanical feather wing: spar + 7 feathers fanned
B.tube('spar', [(-4.5, 6.0, 0), (-3.4, 7.6, 0), (-2.2, 8.6, 0), (-0.8, 9.0, 0)], 0.06, GOLD, sides=8, sub=3)
for k in range(7):
    ang = math.radians(-70 + k * 16); L = 3.2 - 0.12 * abs(3 - k)
    bx, by = -4.3 + k * 0.52, 6.1 + 0.52 * k - 0.04 * k * k
    d = (math.cos(ang) * 1, math.sin(ang) * 1)
    px, py = -d[1], d[0]
    pts = [(bx, by), (bx + d[0] * L * .5 + px * .22, by + d[1] * L * .5 + py * .22), (bx + d[0] * L, by + d[1] * L), (bx + d[0] * L * .5 - px * .22, by + d[1] * L * .5 - py * .22)]
    B.plate('feather%d' % k, pts, -0.02, 0.02, PORC if k % 2 == 0 else SILV)
    B.plate('feather_trim%d' % k, [(bx, by), (bx + d[0] * L * .95, by + d[1] * L * .95), (bx + d[0] * L * .5 + px * .03, by + d[1] * L * .5 + py * .03)], 0.02, 0.03, GOLD)

# ---- export + render
bpy.ops.object.select_all(action='SELECT')
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'prop_blender.glb'), export_format='GLB', use_selection=True)
cam = bpy.data.objects.new('cam', bpy.data.cameras.new('cam')); sc.collection.objects.link(cam)
cam.data.type = 'ORTHO'; cam.data.ortho_scale = 30
cam.location = (-0.5, 6.0, 30); cam.rotation_euler = (0, 0, 0); sc.camera = cam
sc.render.resolution_x = sc.render.resolution_y = 640; sc.render.filepath = os.path.join(OUT, 'prop_blender.png')
sc.render.film_transparent = False
for ob in bpy.data.objects:
    if ob.type == 'MESH':
        for p in ob.data.polygons: p.use_smooth = True
bpy.ops.render.render(write_still=True)
print('ok')
