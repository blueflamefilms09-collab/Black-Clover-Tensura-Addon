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

ARMOUR = os.environ.get('NPC_ARMOUR') == '1'; OUTNAME = 'armoured_inhand.png' if ARMOUR else 'weapon_inhand.png'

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
    geo = os.path.join(d, 'armour.geo.json')
    if ARMOUR and os.path.exists(geo):                       # the base NPC's armour (tools/npc_skins/make_base_armours.py), arms follow the pose, everything else stands
        ai = Image.open(os.path.join(d, 'armour.png')).convert('RGBA'); am = mk_mat(os.path.join(d, 'armour.png'), 'armour')
        names = [b['name'] for b in json.load(open(geo))['minecraft:geometry'][0]['bones']]
        for bn in names:
            qs = sr.geo_quads(geo, ai, skip=[x for x in names if x != bn])
            if not qs: continue
            lim = 'arm_r' if 'RightArm' in bn else ('arm_l' if 'LeftArm' in bn else None)
            quads_to_mesh('armour_' + bn, qs, am, rots.get(lim) if lim else None, pivots.get(lim) if lim else None, tw=128, th=128)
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
    c.save(os.path.join(ND, cid, OUTNAME)); print('inhand', cid)

B, M, ring = m.B, m.M, m.ring

import bmesh
def lathe(profile, mat, sides=8, c=(0, 0, 0), name='lathe', flat=True):
    """a solid of revolution (Blender-modelled low-poly): profile = [(radius, z)] bottom -> top, `sides` facets, flat shaded, pixel-texture material."""
    K = m.K; me = bpy.data.meshes.new(name); bm = bmesh.new(); rings = []; c = [v * K for v in c]
    for r, z in profile: rings.append([bm.verts.new((c[0] + r * K * math.cos(2 * math.pi * k / sides), c[1] + r * K * math.sin(2 * math.pi * k / sides), c[2] + z * K)) for k in range(sides)])
    for a, b in zip(rings, rings[1:]):
        for k in range(sides): bm.faces.new((a[k], a[(k + 1) % sides], b[(k + 1) % sides], b[k]))
    for ring_, up in ((rings[0], False), (rings[-1], True)):
        if profile[0 if not up else -1][0] > 0.01: bm.faces.new(ring_ if up else ring_[::-1])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces); bm.to_mesh(me); bm.free(); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.parent = m.ROOT_OBJ; ob.data.materials.append(mat)
    for f in me.polygons: f.use_smooth = not flat
    return ob

def tube(pts, r, mat, sides=6, name='tube', closed=False):
    """a bevelled curve through points (Blender-modelled): low `sides` for the chunky look."""
    K = m.K; cu = bpy.data.curves.new(name, 'CURVE'); cu.dimensions = '3D'; sp = cu.splines.new('POLY'); sp.points.add(len(pts) - 1)
    for i, q in enumerate(pts): sp.points[i].co = (q[0] * K, q[1] * K, q[2] * K, 1)
    sp.use_cyclic_u = closed; cu.bevel_depth = r * K; cu.bevel_resolution = max(0, sides // 2 - 2); cu.use_fill_caps = True; cu.resolution_u = 2
    ob = bpy.data.objects.new(name, cu); bpy.context.collection.objects.link(ob); ob.parent = m.ROOT_OBJ; ob.data.materials.append(mat); return ob

def blade(outline, thick, mat, c=(0, 0, 0), bevel=.25, name='blade', rot=(0, 0, 0)):
    """a flat polygon (x, z points) extruded along y with a bevel: a blade / leaf / wing."""
    K = m.K; thick *= K; bevel *= K; c = [v * K for v in c]; me = bpy.data.meshes.new(name); bm = bmesh.new(); vs = [bm.verts.new((x * K, -thick / 2, z * K)) for x, z in outline]; f = bm.faces.new(vs); r = bmesh.ops.extrude_face_region(bm, geom=[f])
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
    """Cantor's Cinderstaff (unique to the Cinder Sage, ~38 px): a gnarled black ROOT staff whose top forks into a ring of burnt wood with glowing ember cracks; inside the ring a living flame and three BURNING PAGES (he burns libraries); a red book hangs from the ring on a chain; embers rise."""
    m.setk(.72); root = R_('staff'); bk, kn, rd, gd = M('bw', '#2e262c', 'wood'), M('kn', '#1c161a', 'wood', seed=4), M('rd', '#8c2a2c', 'leather'), M('gd', '#e2b04a', 'metal')
    cr, hot, pg = M('cr', '#ff7a2a', 'glow', glow=3.2), M('em', '#ffc040', 'glow', glow=4), M('page', '#e8d6a8', 'cloth')
    f1, f2, f3 = M('f1', '#ff6a14', 'glow', glow=3.5), M('f2', '#ffa830', 'glow', glow=4.5), M('f3', '#fff0a0', 'glow', glow=6)
    pts = [(0, 0, 0), (1.0, 0.4, 5), (-0.9, -0.4, 11), (1.1, 0.3, 17), (-0.5, -0.2, 22), (0, 0, 25)]
    tube(pts, 1.5, bk, 8, 'shaft')
    for z, rr, ox in ((6, 2.4, .6), (14, 2.3, -.2), (20, 2.0, .4)): lathe(((0, z - 1.8), (rr, z - .7), (rr, z + .7), (0, z + 1.8)), kn, 6, (ox, 0, 0), 'knot')
    for z, ox in ((4, .8), (10, -.6), (16, .9), (21, -.3)): lathe(((0, z), (.7, z + .2), (.7, z + 1.2), (0, z + 1.4)), cr, 4, (ox + (1.4 if ox > 0 else -1.4), -.9, 0), 'crack')
    lathe(((0, -2), (2.1, -1.5), (2.2, 0), (2.2, 6), (2.0, 7), (0, 7.4)), rd, 8, (0, 0, 1), 'grip'); [lathe(((1.7, 0), (2.5, .3), (2.5, .8), (1.7, 1.1)), M('gd', '#e2b04a', 'metal'), 8, (0, 0, 2 + i * 2.2), 'wrap') for i in range(2)]
    for sg in (-1, 1): tube([(0, 0, 21.5), (sg * 2.6, 0, 24), (sg * 5.2, 0, 27.4), (sg * 6.4, 0, 31.2)], 1.05, bk, 6, 'fork')
    rp = [(6.4 * math.cos(t * .5236 + 1.5708) * (1 + .09 * math.sin(t * 2.3)), 0.0, 31.6 + 6.9 * math.sin(t * .5236 + 1.5708) * (1 + .07 * math.cos(t * 1.7))) for t in range(0, 12)]
    for i, rr_ in enumerate((1.5, 1.0, 1.3)):               # the loop is three grown branches of different thickness, not one even hoop
        seg = rp[i * 4: i * 4 + 5] if i < 2 else rp[8:] + [rp[0]]
        tube(seg, rr_, bk, 6, 'ringbranch')
    for t in (1, 4, 7, 10):                                  # ember cracks as short glowing slashes along the wood
        x, _, z = rp[t]; tube([(x * .98, -1.2, z - .8), (x * 1.0, -1.2, z + .8)], .34, cr, 4, 'ringcrack')
    for i, t in enumerate((0, 3, 6, 9)):                     # thorns and twigs sticking out of the loop
        x, _, z = rp[t]; d = math.hypot(x, z - 31.6) or 1; o = lathe(((0, 0), (.9, .3), (.4, 1.8), (0, 3.0)), bk, 4, (0, 0, 0), 'thorn'); o.location = (x * m.K, 0, z * m.K)
        o.rotation_euler = (0, math.atan2(x, z - 31.6), 0)
    lathe(((0, 0), (1.6, .3), (2.3, 2), (1.3, 4.4), (0, 6.4)), f1, 6, (0, 0, 28.8), 'flame'); lathe(((0, 0), (1.0, .3), (1.5, 1.8), (.7, 3.6), (0, 5.2)), f2, 6, (0, 0, 29.6), 'flame'); lathe(((0, 0), (.6, .3), (.9, 1.4), (0, 3.2)), f3, 5, (0, 0, 30.2), 'flame')
    # burning pages v2: cream paper with a torn, charred top edge, a glowing ember rim, faint ink lines and little flames; each page floats tilted in its own pivot
    char, ink = M('char', '#241812', 'noise'), M('ink', '#7a5a38', 'noise')
    torn = [(-1.8, -2.0), (1.8, -2.0), (1.9, 1.0), (1.2, 1.6), (.6, 1.1), (0, 2.0), (-.7, 1.2), (-1.3, 1.8), (-1.9, 1.0)]
    top = [(-1.9, .6), (1.9, .6)] + torn[2:][::-1][:0] + torn[2:]
    top = [(-1.8, .5), (1.8, .5), (1.9, 1.0), (1.2, 1.6), (.6, 1.1), (0, 2.0), (-.7, 1.2), (-1.3, 1.8), (-1.9, 1.0)]
    keep_root = m.ROOT_OBJ
    for (x, z, ry, rx, rzz) in ((-4.2, 33.2, 18, 22, 8), (4.3, 32.4, -24, -18, -10), (0.3, 36.0, 4, 28, 0)):
        pr = bpy.data.objects.new('pagepivot', None); bpy.context.collection.objects.link(pr); pr.parent = keep_root
        pr.location = (x * m.K, 0, z * m.K); pr.scale = (1.35, 1.35, 1.35); pr.rotation_euler = (math.radians(rx), math.radians(ry), math.radians(rzz)); m.ROOT_OBJ = pr
        blade(torn, .3, pg, (0, 0, 0), 0, 'page'); blade(top, .42, char, (0, -.02, 0), 0, 'pagechar')
        tube([(a, -.28, b) for a, b in top[1:]], .15, cr, 4, 'pageember')
        for zz, ln in ((-1.3, 2.6), (-.6, 2.2), (.1, 2.4)): tube([(-ln / 2, -.2, zz), (ln / 2, -.2, zz)], .1, ink, 4, 'pageink')
        lathe(((0, 0), (.6, .2), (.35, 1.1), (0, 1.8)), f2, 5, (-.7, -.2, 1.3), 'pageflame'); lathe(((0, 0), (.5, .2), (.3, 1.0), (0, 1.6)), f1, 5, (.9, -.2, 1.0), 'pageflame')
    m.ROOT_OBJ = keep_root
    tube([(0, 0, 25), (0, 0, 24.2)], .25, gd, 4, 'chain'); tube([(0, 0, 25.0), (0, 0, 23.6)], .3, gd, 4, 'chain')
    blade([(-1.8, 0), (1.8, 0), (1.8, 3.2), (-1.8, 3.2)], 1.4, rd, (0, 0, 20.4), .2, 'book'); blade([(-1.8, 0), (-1.5, 0), (-1.5, 3.2), (-1.8, 3.2)], 1.5, gd, (0, 0, 20.4), 0, 'bookspine'); lathe(((0, 0), (.5, .2), (0, .6)), hot, 4, (0, -.9, 22.2), 'bookgem')
    for i in range(9): a_ = i * 2.4; lathe(((0, 0), (.4, .2), (0, .6)), hot, 4, (5.5 * math.cos(a_) * (.5 + i % 3 * .3), 0.8 * math.sin(a_), 33 + i * 1.5), 'ember')
    return dict(r=(root, (0, 8), .72, (8, 0, 0)))

def w_gale():
    """Tempest spear, Blender-modelled (~44 px): shaft with a vine spiral and leaves, white grip, gold socket and swept fins, a 14 px beveled leaf blade (two crossed) with a glowing vein, feather tassel."""
    m.setk(.72); root = R_('spear'); jd, jl, jm, gd, wh, ju = M('jd', '#3e8c6a', 'noise'), M('jl', '#a6e6bc', 'metal'), M('jm', '#d4f8e2', 'metal'), M('gd', '#e2b04a', 'metal'), M('wh', '#ece8e0', 'cloth'), M('jc', '#6ad49a', 'glow', glow=2.5)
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
    return dict(r=(root, (0, 12), .72, (34, 0, 0)))

def w_aurora():
    """Tray + lantern, Blender-modelled: a lathe-turned silver tray with a gold rim, a round glass flask with aurora liquid, cork, label; a cake slice; a six-sided gold lantern with glass, candle, cap and ring handle."""
    m.setk(.6); tray = R_('tray')
    gd, sv, gl, ck = M('gd', '#e2b04a', 'metal'), M('sv', '#c8d0dc', 'metal'), M('gl', '#cfeaf0', 'noise'), M('ck', '#96693f', 'wood')
    lq, pa, fl, rb1, rb2 = M('lq', '#58e6d8', 'glow', glow=4), M('pa', '#f0e8d6', 'cloth'), M('fl', '#ffd070', 'glow', glow=9), M('rb1', '#78ffe6', 'glow', glow=3), M('rb2', '#ff90e0', 'glow', glow=3)
    lathe(((0, 0), (7.6, 0), (8.4, .8), (8.4, 1.6), (7.6, 1.2), (0, 1.0)), sv, 16, (0, 0, 0), 'tray'); lathe(((8.0, 1.0), (8.9, 1.4), (8.9, 2.2), (8.0, 2.0)), gd, 16, (0, 0, 0), 'rim')
    px, py = -2.6, 0.6
    # flask v2: a smooth round glass flask (Chaikin-rounded profile, 16 sides, smooth shading): glowing aurora liquid up to the shoulder, pale glass above, gold stopper band, paper label
    def chaikin(pts, it=2):
        for _ in range(it):
            q = [pts[0]]
            for (r0, z0), (r1, z1) in zip(pts, pts[1:]): q += [(r0 * .75 + r1 * .25, z0 * .75 + z1 * .25), (r0 * .25 + r1 * .75, z0 * .25 + z1 * .75)]
            pts = q + [pts[-1]]
        return pts
    liq2, glass2, label = M('lq2', '#4fe0d4', 'glow', glow=1.6), M('gl3', '#a8dce2', 'cloth', glow=.08), M('lab', '#f4ecd8', 'cloth')
    lathe(chaikin([(0, 0.8), (2.6, 1.0), (4.6, 3.0), (5.2, 5.4), (4.7, 7.8), (3.3, 9.4)]) + [(0, 9.4)], liq2, 16, (px, py, 1.0), 'liquid', flat=False)
    lathe(chaikin([(3.3, 9.3), (2.4, 10.6), (1.6, 11.8), (1.25, 13.0), (1.25, 15.2)], 2), glass2, 16, (px, py, 1.0), 'glass', flat=False)
    lathe(((5.22, 4.5), (5.3, 4.7), (5.3, 6.1), (5.22, 6.3)), label, 16, (px, py, 1.0), 'label', flat=False); lathe(((5.28, 5.2), (5.34, 5.3), (5.34, 5.5), (5.28, 5.6)), gd, 16, (px, py, 1.0), 'labelband', flat=False)
    lathe(((1.3, 15.2), (1.9, 15.5), (1.9, 16.3), (1.3, 16.6)), gd, 12, (px, py, 1.0), 'collar', flat=False); lathe(((0, 16.4), (1.2, 16.6), (1.5, 17.8), (0, 18.4)), ck, 10, (px, py, 1.0), 'cork', flat=False)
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
    return dict(r=(tray, (0, 0), .6, (0, 0, 0)), l=(lamp, (0, 14), .6, (0, 0, 0)))

def w_void():
    """Eclipse recurve, Blender-modelled (~28 px): a smoothly curved black limb pair (bevelled tubes in a low-poly arc) with gold vine lines, hooked gold tips, gold grip, violet light string with a glowing nock."""
    m.setk(.45); root = R_('bow'); bk, bk2, gd, vi, wh = M('bk', '#4a3a6a', 'metal'), M('bk2', '#2a1e42', 'noise'), M('gd', '#e2b04a', 'metal'), M('vi', '#c070ff', 'glow', glow=5), M('wh', '#ffffff', 'glow', glow=12)
    lathe(((0, -3.6), (1.9, -3.2), (1.9, 3.2), (0, 3.6)), gd, 8, (0, 0, 0), 'grip'); tube([(0, 0.3, -6), (0, 0.3, 6)], 1.1, bk2, 6, 'riser'); gem((0, -1.6, 0), 1.0, vi, 4, 'gem')
    for sg in (1, -1):
        arc = [(0, y_, sg * z_) for z_, y_ in ((5, 0.3), (8, 0.7), (11, 1.6), (14, 3.0), (17, 4.8), (20, 7.0), (22.5, 9.4), (24, 11.4))]
        tube(arc, 1.0, bk, 6, 'limb'); tube([(-0.9, y_ + .1, z_) for _, y_, z_ in arc[1:]], .3, gd, 4, 'vine')
        tube([(0, 11.4, sg * 24), (0, 12.8, sg * 25.6), (0, 13.6, sg * 26.4)], .7, gd, 6, 'hook'); gem((0, 13.8, sg * 26.8), .9, gd, 4, 'tip')
    tube([(0, 13.8, 26.8), (0, 13.8, -26.8)], .22, vi, 4, 'string'); gem((0, 13.8, 0), .9, wh, 6, 'nock')
    return dict(l=(root, (0, 0), .45, (0, 0, 0)))

def w_doll():
    """Seraph Wing-Halberd (unique to the War-Doll Seraph, ~38 px): a pearl shaft with gold BALL JOINTS (she is a doll), navy grip, and a head made of a pearl spear point flanked by two fans of FEATHER blades (her six wings), gold quills, a gem at the collar, a floating halo ring above."""
    m.setk(.7); root = R_('glaive'); pw, gd, nv, ge, sw, sw2 = M('pw', '#eeeef4', 'cloth'), M('gd', '#e8b84a', 'metal'), M('nv', '#34388c', 'cloth'), M('ge', '#78b4ff', 'glow', glow=4), M('sw', '#fafafe', 'metal'), M('sw2', '#d4d8ea', 'metal')
    tube([(0, 0, -3), (0, 0, 24)], 1.0, pw, 8, 'shaft')
    for z in (9, 17): lathe(((0, z - 1.8), (1.7, z - .9), (1.9, z), (1.7, z + .9), (0, z + 1.8)), gd, 8, (0, 0, 0), 'joint')
    lathe(((0, 0), (1.6, .2), (1.6, 6.4), (0, 6.6)), nv, 8, (0, 0, 2), 'grip'); [lathe(((1.4, 0), (2.0, .2), (2.0, .7), (1.4, .9)), gd, 8, (0, 0, 3 + i * 2.0), 'wrap') for i in range(3)]
    lathe(((0, 0), (1.2, .2), (.8, 2.6), (0, 3.4)), gd, 6, (0, 0, -6.4), 'butt'); lathe(((0, 23), (2.4, 23.3), (2.4, 24.6), (1.4, 25.8), (0, 26.0)), gd, 8, (0, 0, 0), 'collar'); gem((0, -1.5, 24.6), .9, ge, 4, 'gem')
    blade([(0, 25), (1.3, 27), (1.5, 32), (0, 38), (-1.5, 32), (-1.3, 27)], 1.2, sw, (0, 0, 0), .3, 'point'); tube([(0, -.7, 26), (0, -.7, 36)], .3, gd, 4, 'pointridge')
    # feather fan v2: two layers (a lilac back tier, an ivory front tier) staggered in depth, pointed feathers with a lighter spine and a gold quill; no solid base plate
    ivory, lilac, spine = M('fv', '#e9e3d2', 'cloth', glow=.1), M('fl', '#98a4dc', 'cloth', glow=.1), M('fs', '#ffffff', 'glow', glow=1.2)
    for sg in (-1, 1):
        for tier, (angs, ln0, w0, yy, mt) in enumerate(((((8, 28, 48, 68, 88), 11.5, 2.6, 0.9, lilac)), (((18, 38, 58, 78), 9.8, 2.5, -0.2, ivory)))):
            for n_, ang in enumerate(angs):
                ln = ln0 * (1.0 - .06 * n_); w = w0
                ft = [(0, 0), (w * .75, ln * .22), (w, ln * .55), (w * .5, ln * .88), (0, ln), (-w * .5, ln * .88), (-w, ln * .55), (-w * .75, ln * .22)]
                blade(ft, .7, mt, (sg * 1.5, yy, 25), .12, 'feather', (0, sg * ang, 0)); a_ = math.radians(ang)
                tube([(sg * (1.5 + math.sin(a_) * .8), yy - .45, 25 + math.cos(a_) * .8), (sg * (1.5 + math.sin(a_) * ln * .85), yy - .45, 25 + math.cos(a_) * ln * .85)], .2, spine if tier else gd, 4, 'quill')
    tube([(0.8, 0, 13), (1.8, 0, 9), (1.2, 0, 5), (2.0, 0, 2)], .5, nv, 4, 'ribbon')
    tube([(5.5 * math.cos(t * .4488), 0, 40 + 5.5 * math.sin(t * .4488)) for t in range(0, 14)], .24, M('halo', '#f0d890', 'glow', glow=1.0), 4, 'halo', True)
    for a_ in (0.7, 2.3, 3.9, 5.5): gem((5.5 * math.cos(a_), 0, 40 + 5.5 * math.sin(a_)), .6, M('star', '#ffffff', 'glow', glow=6), 4, 'star')
    return dict(r=(root, (0, 8), .7, (10, 0, 0)))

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
    """Sunbrand: its OWN design, built with the Shishou sword as the quality reference (layered parts, real proportions, glow inlays, ornate guard, wrapped grip, jewelled pommel) but NOT a copy: a swelling leaf blade with ONE wide glowing sun-groove and gold etched rays at the ricasso, a flat SUN-DISC crossguard ringed by 12 rays with short flame-leaf quillons, a leather grip with gold rings, a sun-gem pommel. ~34 px designed, scaled to ~24 px. Held like a Minecraft sword: flat side to the side."""
    m.setk(.7); root = R_('sunbrand'); st, st2, gd, gd2, gm, lt, gv = M('bl', '#d2dae4', 'metal'), M('bl2', '#f0f4fa', 'metal'), M('gd', '#f0c450', 'metal'), M('g2', '#b08838', 'metal'), M('gm', '#ffd050', 'glow', glow=5), M('lt', '#6a4430', 'leather'), M('gv', '#ffb040', 'glow', glow=4.5)
    lathe(((0, 0), (1.5, .2), (1.5, 7.4), (0, 7.6)), lt, 8, (0, 0, 0), 'grip')
    for z in (.2, 3.6, 7.0): lathe(((1.4, 0), (2.1, .2), (2.1, .8), (1.4, 1.0)), gd2, 8, (0, 0, z), 'ring')
    lathe(((0, -3.0), (1.4, -2.8), (2.2, -1.6), (2.0, -.2), (0, .4)), gd, 8, (0, 0, 0), 'pommel'); gem((0, -1.9, -1.4), .9, gm, 6, 'pgem')
    for sg in (-1, 1): tube([(sg * 1.6, 0, 7.6), (sg * 2.4, 0, 8.4)], .4, gd2, 4, 'collar')
    center = 10.4
    disc = lathe(((0, -.5), (3.4, -.5), (3.4, .5), (0, .5)), gd, 12, (0, 0, 0), 'sundisc'); disc.rotation_euler = (math.radians(90), 0, 0); disc.location = (0, 0, center * .7)
    disc2 = lathe(((0, -.7), (2.2, -.7), (2.2, .7), (0, .7)), gd2, 12, (0, 0, 0), 'sundisc2'); disc2.rotation_euler = (math.radians(90), 0, 0); disc2.location = (0, -.2 * .7, center * .7)
    for k in range(12):
        ang = math.radians(k * 30); rr = blade([(-1.0, 0), (1.0, 0), (0, 3.6)], 1.0, gd if k % 2 == 0 else gd2, (0, 0, 0), .12, 'ray')
        rr.rotation_euler = (0, ang, 0); rr.location = (3.0 * math.sin(ang) * .7, 0, (center + 3.0 * math.cos(ang)) * .7)
    gem((0, -1.1, center), 1.5, gm, 6, 'gem')
    for sg in (-1, 1):
        blade([(sg * 3.2, center - .8), (sg * 6.4, center - 1.2), (sg * 9.0, center + .6), (sg * 10.4, center + 2.8), (sg * 8.2, center + 1.8), (sg * 5.8, center + 1.0), (sg * 3.2, center + .8)], 1.6, gd, (0, 0, 0), .25, 'quillon')
        gem((sg * 9.4, -.8, center + 2.0), .7, gv, 4, 'quillgem')
    blade([(-2.2, 13.6), (2.2, 13.6), (2.2, 14.8), (-2.2, 14.8)], 1.8, gd2, (0, 0, 0), .15, 'ricasso')
    blade([(-2.6, 14.8), (2.6, 14.8), (3.3, 19), (3.1, 26), (2.2, 30), (0, 34), (-2.2, 30), (-3.1, 26), (-3.3, 19)], 1.6, st, (0, 0, 0), .3, 'blade')
    blade([(-1.9, 15.2), (1.9, 15.2), (2.4, 19), (2.2, 26), (1.4, 29.6), (0, 32.4), (-1.4, 29.6), (-2.2, 26), (-2.4, 19)], 1.9, st2, (0, 0, 0), .15, 'bevel')
    blade([(-.75, 16.4), (.75, 16.4), (1.1, 21), (.8, 27), (0, 30), (-.8, 27), (-1.1, 21)], 2.1, gv, (0, 0, 0), 0, 'groove')
    for sg in (-1, 1): blade([(sg * 1.0, 14.9), (sg * 2.4, 14.9), (sg * 1.7, 16.9)], 1.8, gd, (0, 0, 0), 0, 'etch'); blade([(sg * 2.7, 15.4), (sg * 3.2, 17.4), (sg * 2.5, 17.2)], 1.8, gd, (0, 0, 0), 0, 'etch2')
    return dict(r=(root, (0, 3.5), .7, (28, 0, 90, 'ZXY')))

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
    if ARMOUR: return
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
