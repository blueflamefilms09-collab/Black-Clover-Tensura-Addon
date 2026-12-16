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
    R = Euler([math.radians(a) for a in euler_deg], 'XYZ'); root.rotation_euler = R; g = R.to_matrix() @ (Vector((grip[0], 0, grip[1])) * K); root.location = hand - g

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
    m.setk(.55); root = R_('staff'); bk, kn, gd, rd = M('bw', '#2e262c', 'wood'), M('kn', '#1c161a', 'wood', seed=4), M('gd', '#e2b04a', 'metal'), M('rd', '#8c2a2c', 'leather')
    cr, hot, orb, core = M('cr', '#ff7a2a', 'glow', glow=4), M('em', '#ffc040', 'glow', glow=6), M('orb', '#ffb060', 'glow', glow=7), M('core', '#fff4d0', 'glow', glow=16)
    for i, (x, z, h) in enumerate(((0, 8, 16), (1, 22, 12), (0, 34, 12))): B((x, 0, z), (3, 3, h), bk, name='shaft')
    for z in (15, 28): B((0.5, 0, z), (5, 5, 3), kn, name='knot'); B((0.5, -2.6, z), (2, 1, 1), cr, name='crack')
    B((0, 0, 6), (4, 4, 10), rd, name='grip'); [B((0, 0, 2 + i * 2.5), (5, 5, 1), M('gd', '#e2b04a', 'metal'), name='wrap') for i in range(4)]
    B((3.5, 0, 24), (4, 2, 2), bk, (0, 0, 25), name='twig'); B((6, 0, 26), (3, 2, 2), bk, (0, 0, 55), name='twig'); B((-3, 0, 20), (3, 2, 2), bk, (0, 0, -30), name='twig')
    B((0, 0, 41), (7, 7, 2), gd, name='collar'); B((0, 0, 43), (5, 5, 2), kn, name='neck'); B((0, 0, 45), (6, 6, 1), gd, name='seat')
    wh2 = M('wh2', '#ffe8b0', 'glow', glow=9); fl1, fl2, fl3 = M('fl1', '#ff7a1a', 'glow', glow=5), M('fl2', '#ffb030', 'glow', glow=7), M('fl3', '#fff0a0', 'glow', glow=10)
    # four slim gold claws curving round a big ember orb (instead of six dark prongs)
    prof = ((3.4, 46), (4.8, 48.5), (5.8, 51.5), (6.0, 54.5), (5.2, 57.5), (3.8, 60), (2.2, 62))
    for k in range(4):
        a_ = math.radians(k * 90 + 45)
        for i, (r, z) in enumerate(prof): B((math.cos(a_) * r, math.sin(a_) * r, z), (1.6, 1.6, 3), gd if i % 3 != 2 else kn, name='claw')
        B((math.cos(a_) * 1.2, math.sin(a_) * 1.2, 63.5), (1.6, 1.6, 2), gd, name='clawtip')
    B((0, 0, 53), (8, 8, 8), orb, name='orb'); B((0, 0, 53), (4, 4, 4), core, name='orbcore'); B((0, 0, 53), (2, 2, 2), wh2, name='orbspark')
    # flame crown above the claws
    B((0, 0, 65), (3, 3, 2), fl1, name='flame'); B((0, 0, 67), (2, 2, 3), fl2, name='flame'); B((0, 0, 69.5), (1.4, 1.4, 2), fl3, name='flame')
    for k in range(4): a_ = math.radians(k * 90); B((math.cos(a_) * 2.5, math.sin(a_) * 2.5, 65.5), (1.4, 1.4, 3), fl2, name='flame')
    # horizontal rune halo (magic aura) round the orb + rising embers
    ring((0, 0, 53), 9.5, 12, (1.6, 1.6, 1.6), cr, 'z')
    for i in range(10): a_ = i * 2.4; B((8 * math.cos(a_) * (.6 + i % 3 * .25), 8 * math.sin(a_) * (.6 + i % 3 * .25), 56 + i * 1.7), (1, 1, 1), hot, name='ember')
    B((0, 2.6, 42.5), (1.4, 1.4, 6), rd, (-10, 0, 0), name='tassel'); B((0, -2.6, 42.5), (1.4, 1.4, 6), rd, (10, 0, 0), name='tassel')
    return dict(r=(root, (0, 10), .55, (8, 0, 0)))

def w_gale():
    m.setk(.5); root = R_('spear'); jd, jl, gd, wh, ju = M('jd', '#3e8c6a', 'noise'), M('jl', '#a6e6bc', 'metal'), M('gd', '#e2b04a', 'metal'), M('wh', '#ece8e0', 'cloth'), M('jc', '#6ad49a', 'glow', glow=2.2)
    B((0, 0, 22), (2, 2, 58), jd, name='shaft'); B((0, 0, 14), (3, 3, 14), wh, name='grip'); [B((0, 0, z), (4, 4, 1), gd, name='ring') for z in (7, 21, 36)]
    B((0, 0, -8.5), (3, 3, 2), gd, name='butt'); B((0, 0, -10.5), (1, 1, 2), jl, name='bg')
    B((0, 0, 52), (4, 4, 3), gd, name='socket')
    for i, (w, z, h) in enumerate(((4, 55, 3), (6, 58, 3), (7, 61, 3), (6, 64, 3), (5, 67, 3), (4, 70, 3), (3, 73, 3), (2, 76, 3), (1, 78, 2))):
        B((0, 0, z), (w, 1.5, h), jl, name='blade'); B((0, 0, z), (1.5, w, h), jl, name='bladeX')
    B((0, 0, 62), (1, 2, 12), ju, name='vein')
    for sgn in (-1, 1):
        for dx, dz in ((3, 54), (5, 56), (6, 59)): B((sgn * dx, 0, dz), (2, 1.5, 2), gd, name='fin')
    for i in range(5): a = i * 1.25; B((2.5 * math.cos(a), 2.5 * math.sin(a), 24 + i * 4.5), (1.5, 1.5, 2), jd, name='vine'); B((3.8 * math.cos(a), 3.8 * math.sin(a), 25 + i * 4.5), (2, 1, 1), jl, name='leaf')
    B((3, 0, 9), (1, 1, 8), jd, (0, 12, 0), name='tassel'); [B((4 + i * .5, 0, 5 - i * 1.5), (2, 1, 1), wh, name='feather') for i in range(3)]
    return dict(r=(root, (0, 14), .5, (34, 0, 0)))

def w_aurora():
    m.setk(.6); tray, lamp = R_('tray'), None
    gd, sv, gl, ck = M('gd', '#e2b04a', 'metal'), M('sv', '#c8d0dc', 'metal'), M('gl', '#cfeaf0', 'noise'), M('ck', '#96693f', 'wood')
    lq, pa, fl, rb1, rb2 = M('lq', '#58e6d8', 'glow', glow=4), M('pa', '#f0e8d6', 'cloth'), M('fl', '#ffd070', 'glow', glow=9), M('rb1', '#78ffe6', 'glow', glow=3), M('rb2', '#ff90e0', 'glow', glow=3)
    circle_rows(8, 1, sv, y=0, name='tray', plane='xy'); ring((0, 0, 0.6), 8.6, 30, (2, 2, 1.6), gd, 'z')
    # round potion flask: liquid body with a pale glass rim, neck, collar, cork, highlight
    px = -2.5
    for (w, z, h) in ((3, 2, 1.2), (5, 3.2, 1.4), (6, 4.8, 2), (6, 6.8, 2), (5, 8.8, 1.6), (4, 10.2, 1.4)): B((px, 0, z + 1.5), (w, w, h), lq, name='liquid')
    for (w, z, h) in ((4, 2, 1), (6, 3.2, 1.2), (7, 5, 2), (7, 7, 2), (6, 9, 1.6), (4, 10.4, 1.2)): B((px, 0, z + 1.5), (w, w - 1.5, h), M('gl2', '#dff4f8', 'noise'), name='glassshell')
    B((px, 0, 14.5), (2.4, 2.4, 3), gl, name='neck'); B((px, 0, 16.6), (3.4, 3.4, 1), gd, name='collar'); B((px, 0, 18.4), (2, 2, 2.4), ck, name='cork'); B((px - 2.6, -2.7, 8.5), (1, 1, 3), M('hl', '#ffffff', 'glow', glow=2), name='highlight')
    B((px, -3.4, 6.5), (3, 0.6, 2.6), pa, name='label'); B((px, -3.8, 6.5), (2, 0.5, 0.6), rb2, name='labelline')
    B((3.8, 1, 5), (1, 1, 1), rb1, name='sp'); B((4.8, -2, 9), (1, 1, 1), rb2, name='sp'); B((1.5, 3, 13), (1, 1, 1), rb1, name='sp')
    B((4, -1, 2.2), (4, 4, 2.4), M('cake', '#f4d8e0', 'cloth'), name='cake'); B((4, -1, 3.8), (4, 4, 0.8), M('cr2', '#fff4f8', 'cloth'), name='cream'); B((4, -1, 4.6), (1.2, 1.2, 1.2), M('ch', '#e04070', 'glow', glow=1.5), name='cherry')
    lamp = R_('lantern'); 
    for dx, dy in ((-2.5, -2.5), (2.5, -2.5), (-2.5, 2.5), (2.5, 2.5)): B((dx, dy, 5), (1, 1, 10), gd, name='post')
    for z in (0.5, 10): B((0, 0, z), (7, 7, 1), gd, name='frame')
    for dx, dy, sx, sy in ((0, -2.5, 4, 1), (0, 2.5, 4, 1), (-2.5, 0, 1, 4), (2.5, 0, 1, 4)): B((dx, dy, 5), (sx, sy, 8), gl, name='pane')
    B((0, 0, 4), (2, 2, 5), pa, name='candle'); B((0, 0, 7.5), (2, 2, 2), fl, name='flame'); B((0, 0, 11.5), (5, 5, 2), gd, name='cap'); B((0, 0, 13.5), (3, 3, 1), gd, name='cap'); ring((0, 0, 15.5), 2.5, 8, (1, 1, 1), gd, 'y')
    for i, z in enumerate((3, 6, 9)): ring((0, 0, z), 4.5, 10, (1, 1, 1), rb1 if i % 2 == 0 else rb2, 'z')
    return dict(r=(tray, (0, 0), .6, (0, 0, 0)), l=(lamp, (0, 15), .6, (0, 0, 0)))

def w_void():
    m.setk(.47); root = R_('bow'); bk, bk2, gd, vi, wh = M('bk', '#4a3a6a', 'metal'), M('bk2', '#2a1e42', 'noise'), M('gd', '#e2b04a', 'metal'), M('vi', '#c070ff', 'glow', glow=5), M('wh', '#ffffff', 'glow', glow=12)
    B((0, 0, 0), (3, 3, 8), gd, name='grip'); B((0, 0, 0), (2, 2, 12), bk2, name='riser'); B((0, -1.8, 0), (1, 1, 3), vi, name='gem')
    for sg in (1, -1):
        pts = ((6, 0), (9, 0.5), (12, 1.5), (15, 3), (18, 5), (21, 7.5), (24, 10.5), (26, 13.5))
        for i, (z, y) in enumerate(pts): B((0, y, sg * z), (2, 2.4, 4), bk if i % 2 == 0 else bk2, (-sg * 8, 0, 0), name='limb')
        B((0, 15, sg * 28), (2, 2, 3), gd, (-sg * 25, 0, 0), name='tip'); B((0, 16.5, sg * 30), (1.4, 1.4, 2), gd, name='hook')
        for i in range(3): B((-1.3, 0.8 + i * 1.5, sg * (9 + i * 5)), (1, 1, 3), gd, name='vine')
    B((0, 16.5, 0), (0.7, 0.7, 60), vi, name='string'); B((0, 16.5, 0), (2, 2, 2), wh, name='nock')
    return dict(l=(root, (0, 0), .47, (0, 0, 0)))

def w_doll():
    m.setk(.5); root = R_('glaive'); pw, gd, nv, ge, sw = M('pw', '#eeeef4', 'cloth'), M('gd', '#e8b84a', 'metal'), M('nv', '#34388c', 'cloth'), M('ge', '#78b4ff', 'glow', glow=5), M('sw', '#fafafe', 'metal')
    B((0, 0, 22), (2, 2, 52), pw, name='shaft'); [B((0, 0, z), (3, 3, 1), gd, name='band') for z in (4, 18, 32)]; B((0, 0, 12), (3, 3, 12), nv, name='grip'); [B((0, 0, 7 + i * 2.5), (4, 4, 1), gd, name='wrap') for i in range(4)]
    B((0, 0, -4), (3, 3, 2), gd, name='butt'); B((0, 0, -6.5), (1, 1, 3), gd, name='spike'); B((0, 0, 46), (4, 4, 3), gd, name='collar'); B((0, 0, 49), (2, 2, 2), ge, name='gem')
    for i, (x, z, w, h) in enumerate(((1.5, 50, 4, 4), (3.5, 53, 5, 3), (6, 56, 5, 3), (8.5, 59, 4, 3), (10.5, 62, 3, 3), (11.5, 65, 2, 3), (11, 68, 2, 3))): B((x, 0, z), (w, 1.4, h), sw, name='blade'); B((x + w / 2 - .3, 0, z), (1, 1.8, h), gd, name='edge')
    for sgn in (-1, 1):
        for dx, dz in ((3, 47), (5, 49)): B((-sgn * dx if sgn > 0 else -dx, 0, dz), (3, 1.4, 2), pw, name='wing')
    B((2, 0, 50), (1, 1, 6), gd, name='bridge'); B((1, 0, 28), (1, 1, 14), nv, (0, 10, 0), name='ribbon')
    ring((7, 0, 60), 6.5, 18, (1.5, 1.5, 1.5), M('halo', '#fff0b0', 'glow', glow=6), 'y')
    return dict(r=(root, (0, 12), .5, (10, 0, 0)))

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
    m.setk(.6); root = R_('sunbrand'); st, ed, gd, gd2, gm, gr, ry = M('bl', '#fff4d8', 'metal'), M('ed', '#fff8d0', 'glow', glow=4), M('gd', '#f0c450', 'metal'), M('g2', '#b08838', 'metal'), M('gm', '#ffb040', 'glow', glow=7), M('gr', '#6a4430', 'leather'), M('ry', '#fff0b0', 'glow', glow=6)
    B((0, 0, 3.5), (3, 3, 7), gr, name='grip'); [B((0, 0, 1 + i * 2), (4, 4, 1), gd2, name='wrap') for i in range(3)]
    B((0, 0, -2), (5, 5, 3), gd, name='pommel'); B((0, -2.6, -2), (2, 1, 2), gm, name='pgem')
    B((0, 0, 8), (14, 3, 2), gd, name='guard'); B((0, -0.5, 8), (6, 3, 4), gd2, name='guardc'); B((0, -2.2, 8), (3, 1, 3), gm, name='gem')
    for sgn in (-1, 1):
        for i, (dx, dz) in enumerate(((8, 9), (10, 10), (12, 11.5), (13.5, 13))): B((sgn * dx, 0, dz), (3, 2, 1.6), gd if i % 2 == 0 else gd2, name='wing')
    for i, (z0, z1, w) in enumerate(((10, 30, 5), (30, 33, 4), (33, 35, 3), (35, 37, 2), (37, 38.5, 1))): B((0, 0, (z0 + z1) / 2), (w, 2, z1 - z0), st, name='blade')
    B((0, -1.2, 20), (1, 1, 20), ed, name='fuller')
    for sgn in (-1, 1): B((sgn * 2.7, 0, 20), (0.8, 2.2, 20), gd, name='edge')
    return dict(r=(root, (0, 3), .6, (28, 0, 0)))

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
