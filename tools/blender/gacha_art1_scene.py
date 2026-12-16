"""LANE ART-1: Blender scene that puts each BASE NPC (its real 64x64 skin + 3D hair, same boxes/UVs as the game, built from tools/npc_skins/skin_render.py quads) in a pose HOLDING its Minecraft-style weapon, like a player holding an item.
Reuses the cube/pixel-texture helpers of gacha_art1_mc.py. Run: python3 -B tools/blender/gacha_art1_scene.py <id|all>   -> docs/owner/art/npc_designs/<id>/weapon_inhand.png (+ weapon_mc.png alone)"""
import math, os, sys, json
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, HERE); sys.path.insert(0, os.path.join(ROOT, 'tools', 'npc_skins'))
import numpy as np, bpy
from PIL import Image
from mathutils import Vector, Euler, Matrix
import gacha_art1_mc as m
import skin_render as sr
SLIM = {'gale_lancer', 'aurora_maid', 'void_fletcher', 'war_doll'}
ND = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs')

def mk_mat(img_path, name):
    mt = bpy.data.materials.new(name); mt.use_nodes = True; nt = mt.node_tree; N, L = nt.nodes, nt.links; b = N['Principled BSDF']
    img = bpy.data.images.load(img_path); img.colorspace_settings.name = 'sRGB'; img.alpha_mode = 'STRAIGHT'
    t = N.new('ShaderNodeTexImage'); t.image = img; t.interpolation = 'Closest'
    L.new(t.outputs['Color'], b.inputs['Base Color']); L.new(t.outputs['Alpha'], b.inputs['Alpha']); b.inputs['Roughness'].default_value = .9; b.inputs['Specular IOR Level'].default_value = 0.0 if 'Specular IOR Level' in b.inputs else None
    return mt

def rx(a):   # pitch FORWARD by a degrees (skin space: front = -z, y up): hanging arm (0,-1,0) -> (0,-cos,-sin)
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])

def quads_to_mesh(name, quads, mat, rotate=None, pivot=None, tw=64, th=64):
    """quads = skin_render quads (P,U,V,N,tex,(tu,tv,tw,th)); skin space (x, y up, z back) -> Blender (x, z, y)."""
    verts, faces, uvs = [], [], []
    for P, U, V, N, tex, (tu, tv, w, h) in quads:
        if w == 0 or h == 0: continue
        P, U, V = np.array(P, float), np.array(U, float), np.array(V, float)
        if rotate is not None: Pc = rotate @ (P - pivot) + pivot; U, V = rotate @ U, rotate @ V; P = Pc
        T = tex.shape[1]; idx = len(verts)
        for s_, t_ in ((0, 0), (1, 0), (1, 1), (0, 1)):
            q = P + s_ * U + t_ * V; verts.append((q[0], q[2], q[1])); uvs.append(((tu + s_ * w) / T, 1 - (tv + t_ * h) / T))
        faces.append((idx, idx + 1, idx + 2, idx + 3))
    me = bpy.data.meshes.new(name); me.from_pydata(verts, [], faces); me.update(); uv = me.uv_layers.new(name='uv')
    k = 0
    for f in me.polygons:
        for li in f.loop_indices: uv.data[li].uv = uvs[me.loops[li].vertex_index]
    ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.data.materials.append(mat); return ob

def npc(cid, arm_r=(0, 0), arm_l=(0, 0), lift=0.0):
    """build the NPC; arm_x = (forward pitch deg, outward roll deg). Returns hand positions (Blender coords) and the arm rotations."""
    d = os.path.join(ND, cid); slim = cid in SLIM; skin = Image.open(os.path.join(d, 'base_skin.png')).convert('RGBA'); mat = mk_mat(os.path.join(d, 'base_skin.png'), 'skin')
    pivots = {'arm_r': np.array([-(5.5 if slim else 6), 22, 0.]), 'arm_l': np.array([(5.5 if slim else 6), 22, 0.])}
    rots = {'arm_r': rx(arm_r[0]) @ rz(-arm_r[1]), 'arm_l': rx(arm_l[0]) @ rz(arm_l[1])}
    k = skin.width / 64; tex = np.asarray(skin); out = {}
    for n, (o, s, uv, ouv, inf) in sr.PARTS.items():
        if slim and n.startswith('arm'): s = (3, 12, 4); o = (-7, 12, -2) if n == 'arm_r' else o
        qs = []
        for (u, v), i in ((uv, 0), (ouv, inf)): qs += [(*q, tex, tuple(np.array(sr.box_uv(u, v, s)[f]) * k)) for f, q in sr.faces(o, s, i).items()]
        quads_to_mesh(n, qs, mat, rots.get(n), pivots.get(n))
    hair_json = os.path.join(d, 'base_hair.geo.json')
    if os.path.exists(hair_json):
        hair_img = Image.open(os.path.join(d, 'base_hair.png')).convert('RGBA'); hm = mk_mat(os.path.join(d, 'base_hair.png'), 'hair')
        g = json.load(open(hair_json))['minecraft:geometry'][0]; names = [b['name'] for b in g['bones']]
        for bn in names:
            qs = sr.geo_quads(hair_json, hair_img, skip=[x for x in names if x != bn]); 
            if qs: quads_to_mesh('hair_' + bn, qs, hm)
    for n in ('arm_r', 'arm_l'):
        hand = pivots[n] + rots[n] @ np.array([0, -10.5, 0.]); out[n] = (Vector((hand[0], hand[2], hand[1])), rots[n])
    return out

def to_b(v): return Vector((v[0], v[2], v[1]))
def new_root(name='root'):
    bpy.ops.object.empty_add(location=(0, 0, 0)); r = bpy.context.active_object; r.name = name; m.ROOT_OBJ = r; return r
def hold(root, hand, grip, euler_deg, K=1.0):
    """place a weapon root so its design-space grip point sits in the hand, rotated by euler (deg, Blender XYZ)."""
    order = euler_deg[3] if len(euler_deg) > 3 else 'XYZ'; R = Euler([math.radians(a) for a in euler_deg[:3]], order); root.rotation_euler = R; g = R.to_matrix() @ (Vector((grip[0], 0, grip[1])) * K); root.location = hand - g

def camera_rig(yaw, dist=95, height=18, lens=70, target=(0, 0, 18), res=(700, 900)):
    sc = bpy.context.scene; sc.render.resolution_x, sc.render.resolution_y = res
    a = math.radians(yaw); loc = (target[0] + math.sin(a) * -dist, target[1] - math.cos(a) * dist, height + 6)
    bpy.ops.object.camera_add(location=loc); cm = bpy.context.active_object; cm.data.lens = lens; sc.camera = cm
    bpy.ops.object.empty_add(location=target); tg = bpy.context.active_object; tc = cm.constraints.new('TRACK_TO'); tc.target = tg; tc.track_axis = 'TRACK_NEGATIVE_Z'; tc.up_axis = 'UP_Y'; return cm

def render_views(cid, views=((30, 'a'), (100, 'b')), target=(0, 0, 18), dist=95, lens=70, res=(700, 900)):
    sc = bpy.context.scene; paths = []
    for yaw, tag in views:
        for o in bpy.data.objects:
            if o.type == 'CAMERA': bpy.data.objects.remove(o)
        camera_rig(yaw, dist=dist, target=target, lens=lens, res=res); p = os.path.join(HERE, 'out', 'inhand_%s_%s.png' % (cid, tag)); sc.render.filepath = p; bpy.ops.render.render(write_still=True); paths.append(p)
    ims = [Image.open(p) for p in paths]; W = sum(i.width for i in ims); c = Image.new('RGB', (W, ims[0].height)); x = 0
    for i in ims: c.paste(i, (x, 0)); x += i.width
    c.save(os.path.join(ND, cid, 'weapon_inhand.png')); print('inhand', cid)

B, M, ring = m.B, m.M, m.ring

import bmesh
def lathe(profile, mat, sides=8, c=(0, 0, 0), name='lathe', flat=True):
    """a solid of revolution (Blender-modelled low-poly): profile = [(radius, z)] bottom -> top, `sides` facets, flat shaded, pixel-texture material."""
    me = bpy.data.meshes.new(name); bm = bmesh.new(); rings = []
    for r, z in profile: rings.append([bm.verts.new((c[0] + r * math.cos(2 * math.pi * k / sides), c[1] + r * math.sin(2 * math.pi * k / sides), c[2] + z)) for k in range(sides)])
    for a, b in zip(rings, rings[1:]):
        for k in range(sides): bm.faces.new((a[k], a[(k + 1) % sides], b[(k + 1) % sides], b[k]))
    for ring_, up in ((rings[0], False), (rings[-1], True)):
        if profile[0 if not up else -1][0] > 0.01: bm.faces.new(ring_ if up else ring_[::-1])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces); bm.to_mesh(me); bm.free(); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.parent = m.ROOT_OBJ; ob.data.materials.append(mat)
    for f in me.polygons: f.use_smooth = not flat
    return ob

def tube(pts, r, mat, sides=6, name='tube', closed=False):
    """a bevelled curve through points (Blender-modelled): low `sides` for the chunky look."""
    cu = bpy.data.curves.new(name, 'CURVE'); cu.dimensions = '3D'; sp = cu.splines.new('POLY'); sp.points.add(len(pts) - 1)
    for i, q in enumerate(pts): sp.points[i].co = (q[0], q[1], q[2], 1)
    sp.use_cyclic_u = closed; cu.bevel_depth = r; cu.bevel_resolution = max(0, sides // 2 - 2); cu.use_fill_caps = True; cu.resolution_u = 2
    ob = bpy.data.objects.new(name, cu); bpy.context.collection.objects.link(ob); ob.parent = m.ROOT_OBJ; ob.data.materials.append(mat); return ob

def blade(outline, thick, mat, c=(0, 0, 0), bevel=.25, name='blade', rot=(0, 0, 0)):
    """a flat polygon (x, z points) extruded along y with a bevel: a blade / leaf / wing."""
    me = bpy.data.meshes.new(name); bm = bmesh.new(); vs = [bm.verts.new((x, -thick / 2, z)) for x, z in outline]; f = bm.faces.new(vs); r = bmesh.ops.extrude_face_region(bm, geom=[f])
    vv = [e for e in r['geom'] if isinstance(e, bmesh.types.BMVert)]; bmesh.ops.translate(bm, vec=(0, thick, 0), verts=vv); bmesh.ops.recalc_face_normals(bm, faces=bm.faces); bm.to_mesh(me); bm.free()
    ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.parent = m.ROOT_OBJ; ob.location = c; ob.rotation_euler = [math.radians(a) for a in rot]; ob.data.materials.append(mat)
    if bevel: bv = ob.modifiers.new('b', 'BEVEL'); bv.width = bevel; bv.segments = 1; bv.limit_method = 'ANGLE'
    return ob

def gem(c, r, mat, sides=6, name='gem'):
    return lathe(((0, -r * 1.2), (r, -r * .3), (r, r * .3), (0, r * 1.2)), mat, sides, c, name)

def R_(name): return new_root(name)
def circle_rows(r, depth, mat, y=0.0, name='disc', plane='xz'):
    """a filled stepped circle in the XZ plane (Minecraft round shield / clock face): one box per row."""
    for dz in range(-r, r + 1):
        w = 2 * round(math.sqrt(max(0, r * r - dz * dz + .5))) + 1
        if plane == 'xz': B((0, y, dz), (w, depth, 1.2), mat, name=name)
        else: B((0, dz, y), (w, 1.2, depth), mat, name=name)      # horizontal disc (a tray)

# ---------------------------------------------------------------- weapons: built at real size (1 unit = 1 skin pixel), z up, blade/face toward -y
def w_stonehide():
    m.setk(.42); m.finish = lambda *a, **k: None; both = R_('both'); m.stonehide(); m.finish = m._real_finish
    maul, shield = R_('maul'), R_('shield')
    for o in list(bpy.data.objects):
        if o.type == 'MESH' and o.parent == both: o.parent = maul if m.cx(o) < 0 else shield
    return dict(r=(maul, (-30, 12), .42, (20, 0, -6)), l=(shield, (14, 24), .42, (0, 0, -12)), shield_off=Vector((0, -3.5, 0)))

def w_cinder():
    """Cantor's Cinderstaff, Blender-modelled low poly (~40 px): twisted dark shaft with a gold wire spiral and glowing cracks, red grip, gold collar, FOUR curved gold claws round a big ember orb, flame crown, floating rune diamonds, hanging tassels."""
    m.setk(1); root = R_('staff'); bk, kn, gd, rd = M('bw', '#2e262c', 'wood'), M('kn', '#1c161a', 'wood', seed=4), M('gd', '#e2b04a', 'metal'), M('rd', '#8c2a2c', 'leather')
    cr, hot, orb, core = M('cr', '#ff7a2a', 'glow', glow=4), M('em', '#ffc040', 'glow', glow=6), M('orb', '#ff8a30', 'glow', glow=2.4), M('core', '#ffe8a0', 'glow', glow=4.5)
    fl1, fl2, fl3 = M('fl1', '#ff7a1a', 'glow', glow=5), M('fl2', '#ffb030', 'glow', glow=7), M('fl3', '#fff0a0', 'glow', glow=10)
    pts = [(0, 0, 0), (0.9, 0.3, 6), (-0.8, -0.3, 13), (0.8, 0.3, 20), (-0.6, -0.2, 27), (0, 0, 31)]
    tube(pts, 1.5, bk, 8, 'shaft')
    for z, rr in ((10, 2.2), (22, 2.0)): lathe(((0, z - 1.6), (rr, z - .6), (rr, z + .6), (0, z + 1.6)), kn, 6, ((0.3 if z < 15 else -0.2), 0, 0), 'knot')
    hel = [(2.1 * math.cos(t * .9), 2.1 * math.sin(t * .9), 4 + t * 1.45) for t in range(0, 17)]; tube(hel, .38, gd, 4, 'wire')
    for z in (9, 17, 25): lathe(((0, z), (.9, z + .3), (.9, z + 1.0), (0, z + 1.3)), cr, 4, (1.5 if z < 20 else -1.2, -1.2, 0), 'crack')
    lathe(((0, -2), (2.0, -1.5), (2.2, 0), (2.2, 8), (2.0, 9), (0, 9.5)), rd, 8, (0, 0, 2), 'grip'); [lathe(((1.6, 0), (2.5, .3), (2.5, .9), (1.6, 1.2)), gd, 8, (0, 0, 3 + i * 2.2), 'wrap') for i in range(3)]
    lathe(((0, 29), (3.4, 29.3), (3.4, 31), (2.4, 32.5), (0, 32.8)), gd, 8, (0, 0, 0), 'collar')
    for k in range(4):
        a_ = math.radians(k * 90 + 45); path = [(math.cos(a_) * r_, math.sin(a_) * r_, 32 + z_) for r_, z_ in ((2.4, 0), (4.2, 2.2), (5.6, 5.2), (5.8, 8.6), (4.8, 11.6), (3.0, 13.8), (1.2, 15.0))]
        tube(path, .75, gd, 6, 'claw'); gem((math.cos(a_) * 1.2, math.sin(a_) * 1.2, 47.2), .9, hot, 4, 'clawtip')
    lathe(((0, 38), (2.2, 39.4), (4.3, 42), (4.6, 44), (4.3, 46), (2.2, 48.6), (0, 50)), orb, 8, (0, 0, 0), 'orb'); gem((0, 0, 44), 2.2, core, 6, 'orbcore')
    lathe(((0, 48), (1.8, 48.6), (1.2, 51), (0, 54)), fl1, 6, (0, 0, 0.5), 'flame'); lathe(((0, 50), (1.0, 50.6), (0.5, 53), (0, 56)), fl2, 6, (0, 0, 0.5), 'flame'); lathe(((0, 52), (.6, 52.5), (0, 57.5)), fl3, 4, (0, 0, 0.5), 'flame')
    for i in range(6): a_ = i * 1.05; gem((7.6 * math.cos(a_), 7.6 * math.sin(a_), 44 + math.sin(i * 2.1) * 1.5), 1.1, cr, 4, 'rune')
    for sg in (-1, 1): tube([(0, sg * 2.4, 30), (0, sg * 3.0, 27), (0.4, sg * 3.2, 24.5)], .5, rd, 4, 'tassel')
    for i in range(9): a_ = i * 2.4; lathe(((0, 0), (.45, .2), (0, .6)), hot, 4, (6.5 * math.cos(a_) * (.6 + i % 3 * .25), 6.5 * math.sin(a_) * (.6 + i % 3 * .25), 47 + i * 1.3), 'ember')
    return dict(r=(root, (0, 9), 1, (8, 0, 0)))

def w_gale():
    """Tempest spear, Blender-modelled (~44 px): shaft with a vine spiral and leaves, white grip, gold socket and swept fins, a 14 px beveled leaf blade (two crossed) with a glowing vein, feather tassel."""
    m.setk(1); root = R_('spear'); jd, jl, jm, gd, wh, ju = M('jd', '#3e8c6a', 'noise'), M('jl', '#a6e6bc', 'metal'), M('jm', '#d4f8e2', 'metal'), M('gd', '#e2b04a', 'metal'), M('wh', '#ece8e0', 'cloth'), M('jc', '#6ad49a', 'glow', glow=2.5)
    tube([(0, 0, -4), (0, 0, 30)], 1.0, jd, 8, 'shaft'); lathe(((0, 0), (1.9, .4), (1.9, 9), (0, 9.5)), wh, 8, (0, 0, 7), 'grip')
    for z in (7, 12, 17, 23): lathe(((1.5, 0), (2.4, .3), (2.4, .9), (1.5, 1.2)), gd, 8, (0, 0, z), 'ring')
    lathe(((0, 0), (1.2, .2), (1.0, 2), (0, 2.4)), gd, 6, (0, 0, -6.2), 'butt'); lathe(((0, 0), (1.9, 0.3), (1.9, 2.0), (1.0, 3.0), (0, 3.2)), gd, 8, (0, 0, 28.5), 'socket')
    for rot in (0, 90):
        blade([(0, 31), (2.4, 33), (3.4, 36), (3.2, 39), (2.2, 42), (0, 46), (-2.2, 42), (-3.2, 39), (-3.4, 36), (-2.4, 33)], 1.3, jl, (0, 0, 0), .35, 'blade', (0, 0, rot))
    blade([(0, 32.5), (.7, 35), (.7, 41), (0, 44), (-.7, 41), (-.7, 35)], 1.9, ju, (0, 0, 0), 0, 'vein')
    for sg in (-1, 1): blade([(sg * 2.2, 30), (sg * 5.4, 33.4), (sg * 5.8, 36), (sg * 3.2, 33.6), (sg * 2.0, 32)], 1.0, gd, (0, 0, 0), .15, 'fin')
    hel = [(2.0 * math.cos(t * 1.1), 2.0 * math.sin(t * 1.1), 14 + t * 1.2) for t in range(0, 11)]; tube(hel, .35, jd, 4, 'vine')
    for t in (2, 5, 8): blade([(0, 0), (1.6, .8), (3.0, 0), (1.6, -.8)], .5, jm, (2.4 * math.cos(t * 1.1), 2.4 * math.sin(t * 1.1), 14 + t * 1.2), 0, 'leaf', (0, 0, t * 63))
    tube([(2.2, 0, 9), (2.6, 0, 5), (2.2, 0, 2)], .5, jd, 4, 'tassel')
    for i in range(3): blade([(0, 0), (.9, -1.6), (0, -3.4), (-.9, -1.6)], .3, wh, (2.2 + i * .5, 0, 3.4 - i * 1.0), 0, 'feather', (0, 0, -12 + i * 12))
    return dict(r=(root, (0, 12), 1, (34, 0, 0)))

def w_aurora():
    """Tray + lantern, Blender-modelled: a lathe-turned silver tray with a gold rim, a round glass flask with aurora liquid, cork, label; a cake slice; a six-sided gold lantern with glass, candle, cap and ring handle."""
    m.setk(1); tray = R_('tray')
    gd, sv, gl, ck = M('gd', '#e2b04a', 'metal'), M('sv', '#c8d0dc', 'metal'), M('gl', '#cfeaf0', 'noise'), M('ck', '#96693f', 'wood')
    lq, pa, fl, rb1, rb2 = M('lq', '#58e6d8', 'glow', glow=4), M('pa', '#f0e8d6', 'cloth'), M('fl', '#ffd070', 'glow', glow=9), M('rb1', '#78ffe6', 'glow', glow=3), M('rb2', '#ff90e0', 'glow', glow=3)
    lathe(((0, 0), (7.6, 0), (8.4, .8), (8.4, 1.6), (7.6, 1.2), (0, 1.0)), sv, 16, (0, 0, 0), 'tray'); lathe(((8.0, 1.0), (8.9, 1.4), (8.9, 2.2), (8.0, 2.0)), gd, 16, (0, 0, 0), 'rim')
    px, py = -2.6, 0.6
    lathe(((0, 1.0), (2.2, 1.3), (4.0, 3.2), (4.6, 5.6), (4.0, 8.2), (2.4, 10.2), (1.3, 11.2), (0, 11.4)), lq, 10, (px, py, 1.0), 'liquid')
    lathe(((0, 0.8), (2.4, 1.0), (4.4, 3.2), (5.0, 5.6), (4.4, 8.4), (2.6, 10.6), (1.6, 11.8), (0, 12)), M('gl2', '#8fdcd8', 'noise', alpha=None), 10, (px, py, 1.0), 'glass').scale = (1.0, 1.0, 1.0)
    lathe(((1.0, 11.6), (1.3, 12), (1.3, 15), (1.0, 15.4)), gl, 8, (px, py, 1.0), 'neck'); lathe(((1.3, 15.2), (1.9, 15.5), (1.9, 16.3), (1.3, 16.6)), gd, 8, (px, py, 1.0), 'collar'); lathe(((0, 16.4), (1.2, 16.6), (1.5, 17.8), (0, 18.4)), ck, 8, (px, py, 1.0), 'cork')
    blade([(0, 0), (3, 0), (3, 3), (0, 3.4)], 3, M('cake', '#f4d8e0', 'cloth'), (3.2, -2.4, 1.0), .2, 'cake'); blade([(0, 3), (3, 3), (3, 3.8), (0, 4.2)], 3, M('cr2', '#fff4f8', 'cloth'), (3.2, -2.4, 1.0), .15, 'cream'); gem((4.6, -1, 5.6), .7, M('ch', '#e04070', 'glow', glow=1.5), 6, 'cherry')
    for q, col in (((3, 2, 5), rb1), ((5.2, -1, 8), rb2), ((1.5, 3, 12), rb1)): gem(q, .5, col, 4, 'sp')
    lamp = R_('lantern')
    for k in range(6):
        a_ = math.radians(k * 60); tube([(2.8 * math.cos(a_), 2.8 * math.sin(a_), 0.8), (2.8 * math.cos(a_), 2.8 * math.sin(a_), 10.2)], .5, gd, 4, 'post')
        a2 = math.radians(k * 60 + 30); blade([(-1.5, 1.2), (1.5, 1.2), (1.5, 9.8), (-1.5, 9.8)], .5, gl, (2.4 * math.cos(a2), 2.4 * math.sin(a2), 0), 0, 'pane', (0, 0, math.degrees(a2) + 90))
    lathe(((0, 0), (3.4, .3), (3.4, 1.1), (0, 1.4)), gd, 6, (0, 0, 0), 'base'); lathe(((0, 10), (3.6, 10.3), (3.4, 11.4), (0, 11.6)), gd, 6, (0, 0, 0), 'cap'); lathe(((0, 11.2), (3.0, 11.5), (1.4, 13.2), (0, 13.6)), gd, 6, (0, 0, 0), 'roof')
    lathe(((0, 1), (.9, 1.2), (.9, 6), (0, 6.2)), pa, 8, (0, 0, 0), 'candle'); lathe(((0, 6), (1.2, 6.8), (.7, 8.6), (0, 9.8)), fl, 6, (0, 0, 0), 'flame')
    tube([(2.2 * math.cos(t * .5236), 0, 14.2 + 2.2 * math.sin(t * .5236)) for t in range(0, 12)], .35, gd, 4, 'handle', True)
    for i, z in enumerate((3, 5.5, 8)): tube([(3.9 * math.cos(t * .5236), 3.9 * math.sin(t * .5236), z) for t in range(0, 12)], .25, rb1 if i % 2 == 0 else rb2, 4, 'aura', True)
    return dict(r=(tray, (0, 0), 1, (0, 0, 0)), l=(lamp, (0, 14), 1, (0, 0, 0)))

def w_void():
    """Eclipse recurve, Blender-modelled (~28 px): a smoothly curved black limb pair (bevelled tubes in a low-poly arc) with gold vine lines, hooked gold tips, gold grip, violet light string with a glowing nock."""
    m.setk(1); root = R_('bow'); bk, bk2, gd, vi, wh = M('bk', '#4a3a6a', 'metal'), M('bk2', '#2a1e42', 'noise'), M('gd', '#e2b04a', 'metal'), M('vi', '#c070ff', 'glow', glow=5), M('wh', '#ffffff', 'glow', glow=12)
    lathe(((0, -3.6), (1.9, -3.2), (1.9, 3.2), (0, 3.6)), gd, 8, (0, 0, 0), 'grip'); tube([(0, 0.3, -6), (0, 0.3, 6)], 1.1, bk2, 6, 'riser'); gem((0, -1.6, 0), 1.0, vi, 4, 'gem')
    for sg in (1, -1):
        arc = [(0, y_, sg * z_) for z_, y_ in ((5, 0.3), (8, 0.7), (11, 1.6), (14, 3.0), (17, 4.8), (20, 7.0), (22.5, 9.4), (24, 11.4))]
        tube(arc, 1.0, bk, 6, 'limb'); tube([(-0.9, y_ + .1, z_) for _, y_, z_ in arc[1:]], .3, gd, 4, 'vine')
        tube([(0, 11.4, sg * 24), (0, 12.8, sg * 25.6), (0, 13.6, sg * 26.4)], .7, gd, 6, 'hook'); gem((0, 13.8, sg * 26.8), .9, gd, 4, 'tip')
    tube([(0, 13.8, 26.8), (0, 13.8, -26.8)], .22, vi, 4, 'string'); gem((0, 13.8, 0), .9, wh, 6, 'nock')
    return dict(l=(root, (0, 0), 1, (0, 0, 0)))

def w_doll():
    """Seraph glaive, Blender-modelled (~40 px): pearl shaft, navy grip with gold wraps, gold collar and gem, a beveled CRESCENT blade (one smooth outline) with a gold edge and notch, winged guards, ribbon, floating halo ring with stars."""
    m.setk(1); root = R_('glaive'); pw, gd, nv, ge, sw, sw2 = M('pw', '#eeeef4', 'cloth'), M('gd', '#e8b84a', 'metal'), M('nv', '#34388c', 'cloth'), M('ge', '#78b4ff', 'glow', glow=5), M('sw', '#fafafe', 'metal'), M('sw2', '#d8dcec', 'metal')
    tube([(0, 0, -3), (0, 0, 27)], 1.0, pw, 8, 'shaft')
    for z in (3, 13, 21): lathe(((1.0, 0), (1.7, .3), (1.7, .9), (1.0, 1.2)), gd, 8, (0, 0, z), 'band')
    lathe(((0, 0), (1.6, .2), (1.6, 8), (0, 8.3)), nv, 8, (0, 0, 7), 'grip'); [lathe(((1.4, 0), (2.0, .2), (2.0, .7), (1.4, .9)), gd, 8, (0, 0, 8 + i * 2.2), 'wrap') for i in range(3)]
    lathe(((0, 0), (1.2, .2), (.8, 2.6), (0, 3.4)), gd, 6, (0, 0, -6.4), 'butt'); lathe(((0, 25), (2.2, 25.3), (2.2, 27), (1.3, 28.2), (0, 28.4)), gd, 8, (0, 0, 0), 'collar'); gem((0, -1.5, 27), .9, ge, 4, 'gem')
    outline = [(1, 28), (3.4, 28.6), (6.4, 30.4), (8.8, 33.2), (10.4, 36.6), (10.8, 40.4), (9.6, 43.6), (8.0, 41.0), (7.6, 37.8), (6.0, 34.6), (3.6, 32.6), (1, 31.6)]
    blade(outline, 1.4, sw, (0, 0, 0), .3, 'blade'); tube([(x_, 0, z_) for x_, z_ in outline[1:7]], .45, gd, 4, 'edge')
    blade([(-1, 28), (-.2, 33), (-.2, 38.4), (-.9, 41.4), (-1.5, 38.2), (-1.5, 33)], 1.2, sw2, (0, 0, 0), .25, 'spearpoint'); gem((-.9, 0, 41.8), .7, gd, 4, 'tipgem')
    for sg in (-1, 1): blade([(sg * 1.6, 26.4), (sg * 4.6, 28.2), (sg * 5.2, 30.4), (sg * 2.6, 29.4), (sg * 1.4, 28.4)], 1.0, pw if sg < 0 else sw, (0, 0, 0), .2, 'wing'); tube([(sg * 1.8, -.7, 26.6), (sg * 4.6, -.7, 28.3), (sg * 5.0, -.7, 30.0)], .3, gd, 4, 'wingtrim')
    tube([(1, 0, 21), (1.8, 0, 17), (1.2, 0, 13), (2.0, 0, 10)], .5, nv, 4, 'ribbon')
    tube([(5 + 7 * math.cos(t * .4488), 0, 35 + 7 * math.sin(t * .4488)) for t in range(0, 14)], .32, M('halo', '#fff0b0', 'glow', glow=2.2), 4, 'halo', True)
    for a_ in (0.7, 2.3, 3.9, 5.5): gem((5 + 7.2 * math.cos(a_), 0, 34 + 7.2 * math.sin(a_)), .8, M('star', '#ffffff', 'glow', glow=10), 4, 'star')
    return dict(r=(root, (0, 10), 1, (10, 0, 0)))

def w_clock(hour=10, minute=10):
    m.setk(.8); root = R_('clockshield'); gd, br, dk, cr, am, ink = M('gd', '#e0b04a', 'metal'), M('br', '#a8743a', 'metal'), M('dk', '#2c2420', 'noise'), M('cr', '#ece0bc', 'cloth'), M('am', '#ffb040', 'glow', glow=5), M('ink', '#1c1612', 'noise')
    circle_rows(11, 2, cr, y=0, name='dial'); circle_rows(11, 3, br, y=2, name='back')
    ring((0, 0, 0), 11.6, 56, (2, 4, 2), gd, 'y')                                                   # gold rim
    for k in range(12):                                                                              # hour blocks
        a = math.radians(k * 30); r = 8.4; big = k % 3 == 0
        B((r * math.sin(a), -1.4, r * math.cos(a)), ((3 if big else 2), 1, (3 if big else 2)), ink, name='hour')
    for k in range(60):
        if k % 5: a = math.radians(k * 6); B((9.9 * math.sin(a), -1.2, 9.9 * math.cos(a)), (1, 0.6, 1), dk, name='tick')
    ha = math.radians((hour % 12) * 30 + minute * .5); ma = math.radians(minute * 6)
    for t in range(1, 6): B((t * math.sin(ha), -2.2, t * math.cos(ha)), (2, 1, 2), dk, name='hourhand')
    for t in range(1, 9): B((t * math.sin(ma), -2.9, t * math.cos(ma)), (1.4, 1, 1.4), gd, name='minhand')
    B((0, -3.6, 0), (3, 1.2, 3), gd, name='hub'); B((0, -4.3, 0), (1, 1, 1), am, name='hubgem')
    for a in (45, 135, 225, 315): ar = math.radians(a); B((11 * math.sin(ar), -1.8, 11 * math.cos(ar)), (3, 2, 3), br, (0, 45, 0), name='cog')
    B((0, 5, 0), (3, 5, 14), dk, name='grip'); [B((0, 5, z), (12, 2, 2), dk, name='strap') for z in (-6, 6)]
    return dict(l=(root, (0, 0), .8, (0, 0, 0)), shield_off=Vector((0, -3, 0)))

def w_dawn():
    """Sunbrand, Blender-modelled (~28 px): a beveled broadsword (tapered blade with a glowing fuller and gold edges), swept sun-wing guard with a gem, wrapped grip, sun-disc pommel. Held like a Minecraft sword: flat of the blade to the SIDE, pointing forward-up."""
    m.setk(1); root = R_('sunbrand'); st, ed, gd, gd2, gm, gr = M('bl', '#fff4d8', 'metal'), M('ed', '#fff8d0', 'glow', glow=4), M('gd', '#f0c450', 'metal'), M('g2', '#b08838', 'metal'), M('gm', '#ffb040', 'glow', glow=7), M('gr', '#6a4430', 'leather')
    lathe(((0, 0), (1.3, .2), (1.3, 6), (0, 6.2)), gr, 8, (0, 0, 0), 'grip'); [lathe(((1.2, 0), (1.8, .2), (1.8, .7), (1.2, .9)), gd2, 8, (0, 0, .8 + i * 1.8), 'wrap') for i in range(3)]
    lathe(((0, -2.6), (1.9, -2.2), (2.3, -.8), (1.9, .4), (0, .8)), gd, 8, (0, 0, 0), 'pommel'); gem((0, -2.0, -1.0), .7, gm, 4, 'pgem')
    blade([(-7, 7.2), (-5.4, 8.2), (-2.4, 8.8), (2.4, 8.8), (5.4, 8.2), (7, 7.2), (5.8, 9.4), (3.0, 10.0), (-3.0, 10.0), (-5.8, 9.4)], 1.6, gd, (0, 0, 0), .3, 'guard')
    for sg in (-1, 1): blade([(sg * 6.6, 8.6), (sg * 9.4, 10.4), (sg * 11.0, 13.2), (sg * 8.6, 11.6), (sg * 6.0, 9.8)], 1.0, gd2, (0, 0, 0), .2, 'wing')
    gem((0, -1.4, 8.6), 1.2, gm, 6, 'gem'); lathe(((0, 6.4), (2.0, 6.6), (2.0, 7.6), (0, 7.8)), gd2, 8, (0, 0, 0), 'guardbase')
    blade([(-2.4, 10), (2.4, 10), (2.4, 24), (1.8, 27.2), (0.9, 28.6), (0, 29.6), (-0.9, 28.6), (-1.8, 27.2), (-2.4, 24)], 1.6, st, (0, 0, 0), .35, 'blade')
    blade([(-.5, 11), (.5, 11), (.5, 25), (0, 27.4), (-.5, 25)], 1.9, ed, (0, 0, 0), 0, 'fuller')
    for sg in (-1, 1): tube([(sg * 2.3, 0, 10.2), (sg * 2.3, 0, 24)], .35, gd, 4, 'edge')
    return dict(r=(root, (0, 3), 1, (28, 0, 90, 'ZXY')))

POSES = {  # arm = (forward pitch, outward roll)
 'stonehide': dict(f=w_stonehide, r=(25, 8), l=(55, 0)), 'cinder_sage': dict(f=w_cinder, r=(22, 6), l=(8, 0)), 'gale_lancer': dict(f=w_gale, r=(42, 4), l=(14, 0)),
 'aurora_maid': dict(f=w_aurora, r=(72, 0), l=(26, 6)), 'void_fletcher': dict(f=w_void, r=(30, 6), l=(80, 0)), 'war_doll': dict(f=w_doll, r=(24, 5), l=(10, 0)),
 'clockwork': dict(f=w_clock, r=(8, 0), l=(58, 0)), 'dawnbreaker': dict(f=w_dawn, r=(58, 4), l=(14, 8))}

def make(cid, with_npc=True, clock=None):
    P = POSES[cid]; m.scene((30, 30, 42), (700, 900)); m._real_finish = getattr(m, '_real_finish', m.finish)
    W = (P['f'](*clock) if clock else P['f']()) if cid == 'clockwork' else P['f']()
    if with_npc:
        hands = npc(cid, arm_r=P['r'], arm_l=P['l'])
        for side, key in (('r', 'arm_r'), ('l', 'arm_l')):
            if side in W:
                root, grip, K, eul = W[side]; hp = hands[key][0] + (W.get('shield_off', Vector((0, 0, 0))) if (side == 'l' and 'shield_off' in W) else Vector((0, 0, 0)))
                hold(root, hp, grip, eul, K)
        return W
    # weapon alone: line the parts up side by side
    x = 0
    for side in ('r', 'l'):
        if side in W: root, grip, K, eul = W[side]; hold(root, Vector((x, 0, 0)), grip, (0, 0, 0), K); x += 28
    return W

def clock_frames():
    """the clock shield 'animated' when a skill is active: three frames with the hands at different times."""
    ims = []
    for h, mi in ((10, 10), (3, 45), (7, 20)):
        m.scene((30, 30, 42), (500, 500)); W = w_clock(h, mi); root, grip, K, eul = W['l']; hold(root, Vector((0, 0, 0)), grip, (0, 0, 0), K)
        sc = bpy.context.scene; camera_rig(0, dist=80, height=0, lens=50, target=(0, 0, 0), res=(500, 500)); p = os.path.join(HERE, 'out', 'clock_%d_%d.png' % (h, mi)); sc.render.filepath = p; bpy.ops.render.render(write_still=True); ims.append(Image.open(p))
    c = Image.new('RGB', (1500, 500))
    for i, im in enumerate(ims): c.paste(im, (i * 500, 0))
    c.save(os.path.join(ND, 'clockwork', 'clock_frames.png')); print('clock frames')

def run(cid):
    make(cid, True); render_views(cid, target=(0, -4, 22), dist=125, lens=60, res=(700, 900))
    make(cid, False); camera_alone(cid)
    if cid == 'clockwork': clock_frames()

def camera_alone(cid):
    sc = bpy.context.scene; sc.render.resolution_x, sc.render.resolution_y = 900, 900
    for o in bpy.data.objects:
        if o.type == 'CAMERA': bpy.data.objects.remove(o)
    xs = [o.matrix_world.translation.x for o in bpy.data.objects if o.type == 'EMPTY']; cx_ = (min(xs) + max(xs)) / 2 if xs else 0
    for r in [o for o in bpy.data.objects if o.type == 'EMPTY' and o.name.startswith(('maul', 'shield', 'staff', 'spear', 'tray', 'lantern', 'bow', 'glaive', 'clockshield', 'sunbrand'))]: r.rotation_euler = (0, 0, math.radians(28))
    camera_rig(0, dist=170, height=22, lens=60, target=(cx_, 0, 18), res=(900, 900)); sc.render.filepath = os.path.join(ND, cid, 'weapon_mc.png'); bpy.ops.render.render(write_still=True)

ALL = {k: (lambda c=k: run(c)) for k in ('stonehide', 'cinder_sage', 'gale_lancer', 'aurora_maid', 'void_fletcher', 'war_doll', 'clockwork', 'dawnbreaker')}
if __name__ == '__main__':
    w = sys.argv[1] if len(sys.argv) > 1 else 'all'
    for k, f in ALL.items():
        if w in ('all', k): f()
