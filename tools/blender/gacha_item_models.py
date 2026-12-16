"""LANE ART-1: item models for the 8 gacha NPCs' weapons (STAGED, not registered in the mod).

Takes each Blender-modelled weapon of gacha_art1_scene.py (design space: z up, face toward -y, 1 unit = 1 skin pixel, K already baked into the
geometry), turns it into the mod's weapon-mesh format with the repo's own pipeline (bl_lib.finish: unwrap, Cycles bake of skin + glow skin,
mesh_lib writes the `place` line and the quads), and writes everything to docs/owner/art/npc_designs/item_models/ :
    weapon_meshes/<id>.txt   textures/entity/weapon/<id>.png + <id>_glow.png   icons/<id>.png (16x16 inventory icon)   models/<id>.json
    previews/<id>.png        (mesh_lib software preview: the mesh as WeaponRenderer draws it)
Nothing under src/ is touched. To ship an item: copy the files in, register the item (main lane), then run the usual weapon steps
(grip table, texture scan, WeaponEngravings, Better Combat).

Run: python3 -B tools/blender/gacha_item_models.py <item_id|all>
"""
import math, os, sys, json, shutil
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, HERE); sys.path.insert(0, os.path.join(ROOT, 'tools', 'relics')); sys.path.insert(0, os.path.join(ROOT, 'tools', 'npc_skins'))
import numpy as np, bpy
from PIL import Image
from mathutils import Vector
import bl_lib as bl
import gacha_art1_mc as m
import gacha_art1_scene as S
import mesh_lib as ml

OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', 'item_models')
TPL = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'models', 'item', 'ackerman_twin_blades.json')
PX_M = 1.8 / 32.0                    # one skin pixel in metres (a 32 px player is 1.8 m)

# item id -> (npc, builder key in S.POSES / weapon dict side)
ITEMS = {
    'cairnbreaker_maul':   ('stonehide', 'r'), 'monolith_shield':    ('stonehide', 'l'),
    'cantors_cinderstaff': ('cinder_sage', 'r'),
    'zephyrs_sigh':        ('gale_lancer', 'r'),
    'aurora_tonic_tray':   ('aurora_maid', 'r'), 'aurora_lantern':    ('aurora_maid', 'l'),
    'nightfalls_reach':    ('void_fletcher', 'l'),
    'seraph_wing_halberd': ('war_doll', 'r'),
    'timekeepers_bulwark': ('clockwork', 'l'),
    'sunbrand':            ('dawnbreaker', 'r'),
}
m._real_finish = m.finish


def build(npc, side):
    """a fresh studio scene with only the one weapon root and its parts, at the origin, unrotated."""
    bl.reset(samples=24); m._cache.clear()
    sc = bpy.context.scene
    P = S.POSES[npc]; W = P['f']()
    root = W[side][0]
    keep = set([root]); stack = [root]
    while stack:
        p = stack.pop()
        for c in p.children: keep.add(c); stack.append(c)
    for o in list(bpy.data.objects):
        if o not in keep and o.type in ('MESH', 'CURVE', 'EMPTY'): bpy.data.objects.remove(o)
    return root


def icon(root, path):
    """16x16 inventory icon: the weapon on the diagonal, transparent background, nearest-neighbour."""
    sc = bpy.context.scene; sc.render.film_transparent = True
    sc.render.resolution_x = sc.render.resolution_y = 512
    old = tuple(root.rotation_euler); root.rotation_euler = (0, math.radians(45), 0)
    bpy.context.view_layer.update()
    pts = [root.matrix_world @ Vector(c) for o in bpy.data.objects if o.type == 'MESH' for c in o.bound_box]
    pts = [o.matrix_world @ Vector(c) for o in bpy.data.objects if o.type == 'MESH' for c in o.bound_box]
    lo = Vector((min(p.x for p in pts), min(p.y for p in pts), min(p.z for p in pts))); hi = Vector((max(p.x for p in pts), max(p.y for p in pts), max(p.z for p in pts)))
    c = (lo + hi) / 2; span = max(hi.x - lo.x, hi.z - lo.z) * 1.08
    bpy.ops.object.camera_add(location=(c.x, c.y - 200, c.z)); cm = bpy.context.active_object; cm.rotation_euler = (math.radians(90), 0, 0)
    cm.data.type = 'ORTHO'; cm.data.ortho_scale = span; sc.camera = cm
    sc.render.filepath = path + '.big.png'; bpy.ops.render.render(write_still=True)
    im = Image.open(path + '.big.png').convert('RGBA'); os.remove(path + '.big.png')
    im.resize((16, 16), Image.NEAREST).save(path); root.rotation_euler = old; bpy.data.objects.remove(cm)
    sc.render.film_transparent = False


def convert(root):
    """curves -> meshes, modifiers applied, parents cleared, transforms baked, rotated into the pipeline frame (y along the weapon, +z toward the viewer)."""
    objs = [o for o in bpy.data.objects if o.type in ('MESH', 'CURVE')]
    bpy.ops.object.select_all(action='DESELECT')
    for o in objs: o.select_set(True)
    bpy.context.view_layer.objects.active = objs[0]
    bpy.ops.object.convert(target='MESH')
    meshes = [o for o in bpy.data.objects if o.type == 'MESH']
    for o in meshes:
        mw = o.matrix_world.copy(); o.parent = None; o.matrix_world = mw
    bpy.data.objects.remove(root)
    rot = Vector((math.radians(-90), 0, 0))
    for o in meshes:
        o.rotation_euler = (math.radians(-90), 0, 0) if False else o.rotation_euler
    bpy.ops.object.select_all(action='DESELECT')
    for o in meshes: o.select_set(True)
    bpy.context.view_layer.objects.active = meshes[0]
    bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
    # z-up/face -y  ->  y-up/face +z : rotation of -90 degrees about X on the vertices
    import mathutils
    R = mathutils.Matrix.Rotation(math.radians(-90), 4, 'X')
    for o in meshes:
        o.data.transform(R)
        base = o.name.split('.')[0]
        o['part'] = (base or 'part')[:24]
        o.data.update()
        o.hide_render = False
    return meshes


def make_item(item_id):
    npc, side = ITEMS[item_id]
    root = build(npc, side)
    os.makedirs(os.path.join(OUT, 'icons'), exist_ok=True)
    icon(root, os.path.join(OUT, 'icons', item_id + '.png'))
    convert(root)
    mesh, atlas, stats = bl.finish(item_id, glow=("FFFFFF", 0.12, 0.5, 1.0), skin=512, bake=1024, write=False,
                                   preview=os.path.join(OUT, 'previews', item_id + '.png'))
    if os.environ.get('GI_DEBUG'):
        for pt in mesh.parts: b = pt.bbox(); print('  PART', pt.name, [round(float(x), 1) for x in b[0]], [round(float(x), 1) for x in b[1]])
    lo, hi = mesh.bbox(); length_px = float(hi[1] - lo[1])
    mesh.place_on_sprite(os.path.join(OUT, 'icons', item_id + '.png'), real_m=length_px * PX_M * 0.9 if False else None)
    md, sd = os.path.join(OUT, 'weapon_meshes'), os.path.join(OUT, 'textures', 'entity', 'weapon')
    os.makedirs(md, exist_ok=True); os.makedirs(sd, exist_ok=True)
    mesh.write_txt(os.path.join(md, item_id + '.txt'), atlas, normals='vertex', comment='gacha item model, made in Blender (tools/blender/gacha_item_models.py)')
    Image.fromarray(np.clip(atlas.img, 0, 255).astype(np.uint8), 'RGBA').save(os.path.join(sd, item_id + '.png'), optimize=True)
    Image.fromarray(np.clip(atlas.glow, 0, 255).astype(np.uint8), 'RGBA').save(os.path.join(sd, item_id + '_glow.png'), optimize=True)
    # item model json: the same display transforms as every mesh weapon (particle = the icon)
    mj = json.load(open(TPL)); mj['textures']['particle'] = 'anime_multiverse:item/' + item_id
    os.makedirs(os.path.join(OUT, 'models', 'item'), exist_ok=True)
    json.dump(mj, open(os.path.join(OUT, 'models', 'item', item_id + '.json'), 'w'), indent=2)
    print('ITEM', item_id, 'quads', stats['lines'], 'length_px', round(length_px, 1))


if __name__ == '__main__':
    w = sys.argv[1] if len(sys.argv) > 1 else 'all'
    for k in ITEMS:
        if w in ('all', k): make_item(k)
