"""LANE ART-1: Minecraft-style weapons for the 8 base NPCs, modelled in Blender (bpy): axis-aligned/rotated BOXES (1 unit = 1 texel = 1/16 block), box-projected 16x16 pixel textures with Closest filtering (so every face has the same pixel size, like a Minecraft item model),
emissive pixel materials for real glow, an enchant-glint overlay, Cycles render with a glare bloom. Each weapon is a function; run: python3 -B tools/blender/gacha_art1_mc.py <id|all>
Outputs docs/owner/art/npc_designs/<id>/weapon_mc.png and tools/blender/out/gacha_<id>_mc.glb. Not baked to a mod texture yet (preview + GLB only)."""
import math, os, sys, random
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
import bpy
from mathutils import Vector
from PIL import Image
TEX = os.path.join(HERE, 'out', 'mc_tex'); os.makedirs(TEX, exist_ok=True)
hx = lambda h: tuple(int(h.lstrip('#')[i:i + 2], 16) for i in (0, 2, 4))
def hsh(a, b, c=0):
    n = (a * 374761393 + b * 668265263 + c * 2147483647) & 0xFFFFFFFF; n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF; return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0
def ramp5(c, k=.28):
    r, g, b = hx(c); out = []
    for t in (-1, -.5, 0, .5, 1): f = 1 + k * t; out.append((min(255, int(r * f + (8 if t > 0 else 0))), min(255, int(g * f)), min(255, int(b * f + (12 if t < 0 else 0)))))
    return out
def make_tex(name, col, pat, size=16, seed=1):
    R = ramp5(col); im = Image.new('RGB', (size, size)); P = im.load()
    for y in range(size):
        for x in range(size):
            h = hsh(x, y, seed); lv = 2
            if pat == 'noise': lv = 1 + int(h * 3)
            elif pat == 'stone': b = y // 4; off = int(hsh(b, seed) * 4); lv = 2 + (1 if hsh((x + off) // 4, b, seed + 1) > .6 else 0) - (1 if hsh((x + off) // 4, b, seed + 2) < .25 else 0); lv = 0 if ((x + off) % 4 == 0 or y % 4 == 0) and h > .35 else lv
            elif pat == 'wood': lv = 1 + int(hsh(x, 0, seed) * 3) - (1 if y % 7 == 0 and h > .5 else 0)
            elif pat == 'metal': lv = 3 if y % 8 == 0 else (1 if y % 8 == 7 else 2 + (h > .85) - (h < .1))
            elif pat == 'cloth': lv = 2 + (1 if (x + y) % 4 == 0 else 0) - (1 if (x - y) % 8 == 0 else 0)
            elif pat == 'glow': lv = 2 + (1 if h > .6 else 0) + (1 if h > .92 else 0) - (1 if h < .25 else 0)
            elif pat == 'glint': lv = 4 if (x + y) % 8 < 2 else (2 if (x + y) % 8 < 4 else 0)
            elif pat == 'leather': lv = 1 + (1 if (x // 2 + y // 2) % 2 else 0) + (1 if h > .8 else 0)
            P[x, y] = R[max(0, min(4, lv))]
    path = os.path.join(TEX, name + '.png'); im.save(path); return path
_cache = {}
def M(name, col, pat='noise', glow=0.0, alpha=None, seed=1):
    key = (name, col, pat, glow, alpha)
    if key in _cache: return _cache[key]
    m = bpy.data.materials.new(name); m.use_nodes = True; nt = m.node_tree; N, L = nt.nodes, nt.links; b = N['Principled BSDF']
    img = bpy.data.images.load(make_tex('%s_%s' % (name, pat), col, pat, 16, seed)); img.colorspace_settings.name = 'sRGB'
    t = N.new('ShaderNodeTexImage'); t.image = img; t.interpolation = 'Closest'; t.projection = 'BOX'; t.projection_blend = 0.0
    tc = N.new('ShaderNodeTexCoord'); mp = N.new('ShaderNodeMapping'); mp.inputs['Scale'].default_value = (1 / 16, 1 / 16, 1 / 16)
    L.new(tc.outputs['Object'], mp.inputs['Vector']); L.new(mp.outputs['Vector'], t.inputs['Vector']); L.new(t.outputs['Color'], b.inputs['Base Color'])
    b.inputs['Roughness'].default_value = .85; b.inputs['Metallic'].default_value = .0
    if pat == 'metal': b.inputs['Metallic'].default_value = .35; b.inputs['Roughness'].default_value = .45
    if glow:
        L.new(t.outputs['Color'], b.inputs['Emission Color']); b.inputs['Emission Strength'].default_value = glow
    if alpha is not None: b.inputs['Alpha'].default_value = alpha; m.blend_method = 'BLEND' if hasattr(m, 'blend_method') else None
    _cache[key] = m; return m

def scene(bg=(26, 24, 34), size=(1000, 1100)):
    _cache.clear()
    bpy.ops.wm.read_factory_settings(use_empty=True); sc = bpy.context.scene; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 40
    try: sc.cycles.use_denoising = True
    except Exception: pass
    sc.render.resolution_x, sc.render.resolution_y = size; sc.view_settings.view_transform = 'Standard'
    w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True; w.node_tree.nodes['Background'].inputs['Color'].default_value = (bg[0] / 255, bg[1] / 255, bg[2] / 255, 1); w.node_tree.nodes['Background'].inputs['Strength'].default_value = 1.8
    def light(k, loc, rot, e, c=(1, 1, 1)):
        bpy.ops.object.light_add(type=k, location=loc); o = bpy.context.active_object; o.rotation_euler = [math.radians(a) for a in rot]; o.data.energy = e; o.data.color = c
        if k == 'SUN': o.data.angle = .1
    light('SUN', (0, 0, 10), (50, 20, -35), 3.2, (1, .95, .88)); light('SUN', (0, 0, 10), (70, 0, 140), 1.3, (.7, .8, 1.0))
    bpy.ops.object.empty_add(location=(0, 0, 0)); global ROOT_OBJ; ROOT_OBJ = bpy.context.active_object; ROOT_OBJ.name = 'root'; return sc

K = 1.0
HOLD = []
def cx(o):
    from mathutils import Vector as V
    return (o.matrix_world @ (sum((V(b) for b in o.bound_box), V()) / 8)).x

def setk(k):
    global K; K = k

def B(c, s, mat, rot=(0, 0, 0), name='b'):
    c = [v * K for v in c]; s = [max(1.0, v * K) if v >= 1 else v * K for v in s]
    bpy.ops.mesh.primitive_cube_add(location=c, rotation=[math.radians(a) for a in rot]); o = bpy.context.active_object; o.name = name; o.scale = [v / 2 for v in s]; bpy.ops.object.transform_apply(scale=True)
    o.data.materials.append(mat); o.parent = ROOT_OBJ; return o

def ring(c, r, n, s, mat, axis='z', phase=0):
    """boxes round a circle (a pixel 'torus'/halo): axis z = flat in XY, y = flat in XZ, x = flat in YZ."""
    for k in range(n):
        a = 2 * math.pi * k / n + phase; u, v = r * math.cos(a), r * math.sin(a)
        p = {'z': (c[0] + u, c[1] + v, c[2]), 'y': (c[0] + u, c[1], c[2] + v), 'x': (c[0], c[1] + u, c[2] + v)}[axis]
        B(p, s, mat, (0, 0, math.degrees(a)) if axis == 'z' else ((0, math.degrees(-a), 0) if axis == 'y' else (math.degrees(a), 0, 0)))

def glint(mat_name='glint'):
    """enchant glint: a slightly larger translucent striped shell on every box (like an enchanted item)."""
    gm = bpy.data.materials.new('glintmat'); gm.use_nodes = True; nt = gm.node_tree; N, L = nt.nodes, nt.links; N.clear()
    img = bpy.data.images.load(make_tex('glintstripe', '#9a5cff', 'glint', 16, 1)); img.colorspace_settings.name = 'sRGB'
    t = N.new('ShaderNodeTexImage'); t.image = img; t.interpolation = 'Closest'; t.projection = 'BOX'; t.projection_blend = 0.0
    tc = N.new('ShaderNodeTexCoord'); mp = N.new('ShaderNodeMapping'); mp.inputs['Scale'].default_value = (1 / 16, 1 / 16, 1 / 16)
    L.new(tc.outputs['Object'], mp.inputs['Vector']); L.new(mp.outputs['Vector'], t.inputs['Vector'])
    bw = N.new('ShaderNodeRGBToBW'); L.new(t.outputs['Color'], bw.inputs['Color']); mu = N.new('ShaderNodeMath'); mu.operation = 'MULTIPLY'; mu.inputs[1].default_value = .09; L.new(bw.outputs['Val'], mu.inputs[0])
    tr = N.new('ShaderNodeBsdfTransparent'); em = N.new('ShaderNodeEmission'); em.inputs['Color'].default_value = (.62, .36, 1, 1); em.inputs['Strength'].default_value = 3.0
    mx = N.new('ShaderNodeMixShader'); L.new(mu.outputs['Value'], mx.inputs['Fac']); L.new(tr.outputs[0], mx.inputs[1]); L.new(em.outputs[0], mx.inputs[2]); out = N.new('ShaderNodeOutputMaterial'); L.new(mx.outputs[0], out.inputs['Surface'])
    for o in [o for o in bpy.data.objects if o.type == 'MESH' and o.parent == ROOT_OBJ and 'nogl' not in o.name]:
        c = o.copy(); c.data = o.data.copy(); bpy.context.collection.objects.link(c); c.parent = ROOT_OBJ; c.scale = [1.03, 1.03, 1.03]; c.data.materials.clear(); c.data.materials.append(gm); c.name = 'glint_' + o.name

def finish(cid, cam=(0, -80, 24), target=(0, 0, 22), lens=60, yaw=28, glintit=False, hold=None, size=None):
    cam = tuple(v * K for v in cam); target = tuple(v * K for v in target)
    sc = bpy.context.scene; ROOT_OBJ.rotation_euler = (0, 0, math.radians(yaw))
    if glintit: glint()
    bpy.ops.object.camera_add(location=cam); cm = bpy.context.active_object; sc.camera = cm; cm.data.lens = lens
    bpy.ops.object.empty_add(location=target); tg = bpy.context.active_object; tc = cm.constraints.new('TRACK_TO'); tc.target = tg; tc.track_axis = 'TRACK_NEGATIVE_Z'; tc.up_axis = 'UP_Y'
    try:   # glare bloom for real glow
        sc.use_nodes = True; nt = sc.node_tree; nt.nodes.clear(); rl = nt.nodes.new('CompositorNodeRLayers'); gl = nt.nodes.new('CompositorNodeGlare'); gl.glare_type = 'FOG_GLOW'; gl.threshold = 1.0; gl.size = 7; cp = nt.nodes.new('CompositorNodeComposite')
        nt.links.new(rl.outputs['Image'], gl.inputs['Image']); nt.links.new(gl.outputs['Image'], cp.inputs['Image'])
    except Exception as e: print('no glare:', e)
    d = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', cid); os.makedirs(d, exist_ok=True)
    sc.render.filepath = os.path.join(d, 'weapon_mc.png'); bpy.ops.render.render(write_still=True)
    out = os.path.join(HERE, 'out'); bpy.ops.object.select_all(action='DESELECT')
    for o in bpy.data.objects:
        if o.type == 'MESH': o.select_set(True)
    try: bpy.ops.export_scene.gltf(filepath=os.path.join(out, 'gacha_%s_mc.glb' % cid), use_selection=True, export_apply=True)
    except Exception as e: print('glb:', e)
    if hold: hold_render(cid, hold, cm, tg)
    print('OK', cid)

def hold_render(cid, hold, cm, tg):
    """orthographic FRONT renders at 12 px per unit (same scale as the NPC turnaround), transparent, one per held part; hold = [(label, pred, grip(x,z design units), side 'l'/'r', flip_deg)]; metadata to tools/blender/out/hold_<id>.json."""
    import json
    sc = bpy.context.scene; sc.use_nodes = False; sc.render.film_transparent = True; sc.render.resolution_x, sc.render.resolution_y = 720, 900
    try: sc.cycles.use_denoising = False
    except Exception: pass
    sc.cycles.samples = 24
    for c in list(cm.constraints): cm.constraints.remove(c)
    cm.data.type = 'ORTHO'; cm.data.ortho_scale = 75; cm.rotation_euler = (math.radians(90), 0, 0)
    bpy.ops.object.light_add(type='SUN', location=(0, -10, 0)); fl = bpy.context.active_object; fl.rotation_euler = (math.radians(90), 0, math.radians(10)); fl.data.energy = 1.1
    meta = []
    for label, pred, grip, side, flip in hold:
        ROOT_OBJ.rotation_euler = (0, math.radians(flip), 0); bpy.context.view_layer.update()
        for o in bpy.data.objects:
            if o.type == 'MESH': o.hide_render = bool(pred) and not pred(o)
        gx, gz = grip[0] * K, grip[1] * K
        if flip: gx, gz = -gx, -gz
        cm.location = (gx, -300, gz)
        path = os.path.join(HERE, 'out', 'hold_%s_%s.png' % (cid, label)); sc.render.filepath = path; bpy.ops.render.render(write_still=True); meta.append(dict(label=label, path=path, side=side))
    json.dump(meta, open(os.path.join(HERE, 'out', 'hold_%s.json' % cid), 'w'))

# ======================================================================= weapons
def stonehide():
    setk(.48)
    st, sd, sl = M('stone', '#a08c76', 'stone'), M('stoneD', '#5c4c42', 'stone', seed=3), M('stoneL', '#d0b898', 'stone', seed=5)
    wd, lt, br = M('wood', '#86582f', 'wood'), M('leather', '#6a3e26', 'leather'), M('brass', '#d6a84a', 'metal'); rn = M('rune', '#ff9a40', 'glow', glow=4)
    # CAIRNBREAKER maul (left): haft + leather wrap + brass collars + five-stone head with glowing runes
    B((-30, 0, 22), (4, 4, 44), wd, name='haft'); [B((-30, 0, 6 + i * 3), (5, 5, 2), lt, name='wrap%d' % i) for i in range(5)]
    B((-30, 0, 1), (6, 6, 3), br, name='pommel'); B((-30, 0, 43), (7, 7, 3), br, name='collar1'); B((-30, 0, 47), (7, 7, 3), br, name='collar2')
    B((-30, 0, 58), (16, 16, 16), st, name='core'); B((-30, 0, 58), (18, 18, 6), sd, name='band')
    for dx, dy, dz, s in ((-11, 0, 0, 7), (11, 0, 0, 7), (0, -11, 0, 7), (0, 11, 0, 7), (0, 0, 11, 7), (0, 0, -11, 6)): B((-30 + dx, dy, 58 + dz), (s, s, s), sl, name='knob')
    for dx, dy in ((8.2, 0), (-8.2, 0)): B((-30 + dx, dy, 58), (1, 6, 8), rn, name='rune')
    B((-30, -8.2, 58), (8, 1, 6), rn, name='rune'); B((-30, 8.2, 58), (8, 1, 6), rn, name='rune')
    # MONOLITH shield (right): slab + chiselled border + glowing cross rune + brass caps + straps
    B((14, 0, 24), (24, 5, 48), st, name='slab'); B((14, -2.8, 24), (22, 1, 46), sd, name='border'); B((14, -3.4, 24), (18, 1, 42), sl, name='panel')
    [B((14, -4.2, 18 + i), (w, 1, 1), rn, name='rune') for i, w in enumerate((1, 3, 5, 7, 9, 11, 13, 11, 9, 7, 5, 3, 1))]; B((14, -4.2, 24), (3, 1, 5), M('gem', '#ffd060', 'glow', glow=6), name='rune'); B((14, -4.2, 24), (1, 1, 1), M('core', '#fff0c0', 'glow', glow=12), name='rune')
    for z in (8, 40): B((14, -3.6, z), (26, 2, 4), lt, name='strap'); [B((14 + x, -4.8, z), (2, 1, 2), br, name='rivet') for x in (-10, 10)]
    B((14, -3, 49), (26, 6, 3), br, name='cap'); B((14, -3, -1), (26, 6, 3), br, name='cap'); B((3, -3, 41), (5, 4, 5), sl, name='chip'); B((26, -3, 40), (4, 4, 4), sl, name='chip')
    finish('stonehide', cam=(0, -175, 44), target=(-8, 0, 33), lens=55, hold=[('maul', lambda o: cx(o) < 0, (-30, 12), 'l', 0), ('shield', lambda o: cx(o) > 0, (14, 24), 'r', 0)])

def cinder_sage():
    setk(0.62)
    bk, kn, gd, rd = M('blackwood', '#2e262c', 'wood'), M('knot', '#1c161a', 'wood', seed=4), M('gold', '#e2b04a', 'metal'), M('red', '#8c2a2c', 'leather')
    cr, hot, orb, pg = M('crack', '#ff7a2a', 'glow', glow=4), M('ember', '#ffc040', 'glow', glow=6), M('orb', '#ffe090', 'glow', glow=14), M('page', '#e6d2a0', 'cloth')
    # gnarled shaft: three offset segments + knots + red grip + twig
    for i, (x, h, z) in enumerate(((0, 18, 9), (1, 18, 27), (-1, 18, 45))): B((x, 0, z), (3, 3, h), bk, name='shaft%d' % i)
    for z in (17, 36): B((0, 0, z), (5, 5, 4), kn, name='knot'); 
    for z in (6, 22, 40): B((0, -1.6, z), (1, 1, 5), cr, name='crack')
    B((0, 0, 8), (4, 4, 10), rd, name='grip'); B((0, 0, 14), (5, 5, 1), gd, name='gripring'); B((3, 0, 30), (4, 2, 2), bk, (0, 0, 30), name='twig'); B((5, 0, 32), (3, 2, 2), bk, (0, 0, 50), name='twig')
    # crown: gold collar ring + six hooked prongs round a glowing ember orb
    ring((0, 0, 56), 5, 8, (2, 2, 2), gd, 'z'); B((0, 0, 58), (8, 8, 8), orb, name='orb'); B((0, 0, 58), (11, 11, 11), M('shell', '#ff7020', 'glow', glow=2), name='orbshell')
    for k in range(6):
        a = math.radians(k * 60 + 10); x, y = math.cos(a), math.sin(a)
        for h, r in ((0, 5.5), (4, 6.5), (9, 6.8), (13, 5.6), (16, 3.8)): B((x * r, y * r, 56 + h), (2, 2, 4), bk, name='prong')
        B((x * 3.8, y * 3.8, 74), (2, 2, 3), hot, name='flame'); B((x * 3.8, y * 3.8, 77), (1, 1, 3), hot, name='flame')
    for i in range(5):
        a = math.radians(i * 72); r = 14 + (i % 2) * 2; z = 52 + i * 4
        B((r * math.cos(a), r * math.sin(a), z), (5, 1, 7), pg, (0, 0, math.degrees(a) + 90), name='page'); B((r * math.cos(a), r * math.sin(a), z + 3.6), (5, 1, 2), hot, (0, 0, math.degrees(a) + 90), name='pageburn')
    for i in range(20): a = i * 2.4; B((9 * math.cos(a) * (1 + i % 3 * .3), 9 * math.sin(a) * (1 + i % 3 * .3), 48 + i * 1.6), (1, 1, 1), hot, name='ember')
    finish('cinder_sage', cam=(0, -125, 42), target=(0, 0, 40), lens=55, yaw=20, hold=[('staff', None, (0, 10), 'l', 0)])

def gale_lancer():
    setk(0.6)
    jd, jl, gd, wh = M('jade', '#3e8c6a', 'noise'), M('jadeL', '#9adcb0', 'metal'), M('gold', '#e2b04a', 'metal'), M('white', '#ece8e0', 'cloth')
    wind = M('wind', '#58d890', 'glow', glow=1.6)
    B((0, 0, 30), (3, 3, 60), jd, name='shaft'); B((0, 0, 14), (4, 4, 12), wh, name='grip'); [B((0, 0, z), (5, 5, 2), gd, name='ring') for z in (9, 20, 44, 56)]
    B((0, 0, -2), (4, 4, 3), gd, name='butt'); B((0, 0, -5), (2, 2, 3), jl, name='buttgem')
    B((0, 0, 62), (5, 5, 4), gd, name='socket')
    for i, (w, h, z) in enumerate(((8, 6, 67), (10, 6, 73), (8, 6, 79), (5, 5, 84), (3, 4, 88))): B((0, 0, z), (w, 2, h), jl, name='blade%d' % i); B((0, 0, z), (2, w, h), jl, name='bladeX%d' % i)
    B((0, 0, 91), (2, 2, 3), wh, name='tip')
    for s in (-1, 1):
        for i, (dx, dz) in enumerate(((5, 62), (8, 66), (10, 71))): B((s * dx, 0, dz), (4, 2, 4), gd, name='fin')
    for i in range(6): a = i * 1.1; B((3.5 * math.cos(a), 3.5 * math.sin(a), 24 + i * 5), (2, 2, 3), jd, name='vine'); B((6 * math.cos(a), 6 * math.sin(a), 25 + i * 5), (3, 1, 2), jl, (0, 0, math.degrees(a)), name='leaf')
    B((4, 0, 17), (1, 1, 12), jd, (0, 20, 0), name='tassel'); [B((6 + i, 0, 10 - i * 1.5), (3, 1, 2), wh, (0, 20, 0), name='feather') for i in range(4)]
    for ph in (0, 3.1):
        for t in range(14): a = t * .9 + ph; r = 8 + t * .2; B((r * math.cos(a), r * math.sin(a), 34 + t * 3.0), (2, 2, 2), wind, name='ribbon')
    finish('gale_lancer', cam=(0, -150, 46), target=(0, 0, 46), lens=55, hold=[('spear', None, (0, 14), 'l', 0)])

def aurora_maid():
    setk(.45)
    gd, sv, gl, cork = M('gold', '#e2b04a', 'metal'), M('silver', '#c8d0dc', 'metal'), M('glass', '#cfeaf0', 'noise', alpha=None), M('cork', '#96693f', 'wood')
    liq, fl, pa = M('liquid', '#58e6d8', 'glow', glow=4), M('flame', '#ffd070', 'glow', glow=9), M('paper', '#f0e8d6', 'cloth'); rb1, rb2 = M('rb1', '#78ffe6', 'glow', glow=4), M('rb2', '#ff90e0', 'glow', glow=4)
    ring((0, 0, 2), 17, 24, (4, 4, 3), sv, 'z'); B((0, 0, 0.5), (32, 32, 2), sv, name='tray'); ring((0, 0, 3.5), 17, 24, (3, 3, 2), gd, 'z')
    # potion: stepped round flask (left)
    px = -8
    for (w, z, h) in ((6, 4, 2), (10, 6, 2), (12, 8, 3), (14, 11, 4), (14, 15, 4), (12, 19, 3), (10, 22, 2), (6, 24, 2)): B((px, 0, z + 4), (w, w, h), gl, name='flask')
    for (w, z, h) in ((8, 8, 2), (10, 10, 3), (12, 13, 4), (12, 17, 4), (10, 21, 3)): B((px, 0, z + 3.5), (w, w, h), liq, name='liquid')
    B((px, 0, 33), (4, 4, 6), gl, name='neck'); B((px, 0, 33), (3, 3, 5), liq, name='neckliq'); B((px, 0, 37), (6, 6, 2), gd, name='collar'); B((px, 0, 40), (4, 4, 4), cork, name='cork'); B((px, -7.2, 16), (7, 1, 5), pa, name='label'); B((px, -7.8, 16), (5, 1, 1), rb2, name='labelline')
    # lantern (right): gold frame, glass panes, candle + flame, cap, ring
    lx = 12
    for dx, dy in ((-5, -5), (5, -5), (-5, 5), (5, 5)): B((lx + dx, dy, 14), (2, 2, 22), gd, name='post')
    for z in (4, 24): B((lx, 0, z), (13, 13, 2), gd, name='frame')
    for dx, dy, sx, sy in ((0, -5, 8, 1), (0, 5, 8, 1), (-5, 0, 1, 8), (5, 0, 1, 8)): B((lx + dx, dy, 14), (sx, sy, 18), gl, name='pane')
    B((lx, 0, 12), (3, 3, 10), pa, name='candle'); B((lx, 0, 19), (3, 3, 4), fl, name='flame'); B((lx, 0, 21.5), (1.6, 1.6, 2), fl, name='flame')
    B((lx, 0, 27), (11, 11, 3), gd, name='cap'); B((lx, 0, 30), (7, 7, 3), gd, name='cap'); ring((lx, 0, 35), 3.5, 8, (1.4, 1.4, 1.4), gd, 'y')
    for k, z in enumerate((9, 14, 19)): ring((lx, 0, z), 8, 12, (1, 1, 1), rb1 if k % 2 == 0 else rb2, 'z')
    for t in range(26): B((-8 + t * .9, 0.5 * math.sin(t * .6) * 4, 44 + 6 * math.sin(t * .35)), (1.4, 1.4, 1.4), rb1 if t % 2 else rb2, name='ribbon')
    finish('aurora_maid', cam=(0, -110, 40), target=(2, 0, 22), lens=55, yaw=22, hold=[('tray', None, (0, 0), 'l', 0)])

def void_fletcher():
    setk(.4)
    bk, bk2, gd, vi = M('black', '#3a2c52', 'metal'), M('black2', '#241a36', 'noise'), M('gold', '#e2b04a', 'metal'), M('violet', '#c070ff', 'glow', glow=6)
    wh = M('white', '#ffffff', 'glow', glow=14)
    # recurve bow (stepped curved limbs), grip + riser, hooked tips, light string, MAGIC ARROW = void star + rune rings + beam
    B((0, 0, 0), (4, 5, 14), gd, name='grip'); B((0, 0, 0), (3, 3, 18), bk2, name='riser')
    for s in (1, -1):
        pts = ((0, 9), (-1, 15), (-2, 21), (-1, 27), (2, 32), (6, 36), (11, 39))
        for i, (x, z) in enumerate(pts): B((x, 0, s * z), (4 - i * .25, 3, 7), bk if i % 2 == 0 else bk2, (0, -s * (6 + i * 2) * s * .0 + 0, 0), name='limb')
        B((12, 0, s * 41), (3, 2, 5), gd, name='tip'); B((14, 0, s * 44), (2, 2, 3), gd, name='hook')
        for i in range(3): B((-2 + i * 1.5, -2.2, s * (14 + i * 7)), (1, 1, 5), gd, name='vine')
    for z in range(-42, 43, 3):
        x = 14 - 14 * (1 - abs(z) / 42.0) if False else 13 + (10 - abs(z) * 0.0)
    B((16, 0, 0), (1, 1, 84), vi, (0, 0, 0), name='string'); B((20, 0, 0), (3, 3, 3), wh, name='nock')
    # effect: star (4 points + diagonals), rings, beam
    sx = -34
    B((sx, 0, 0), (3, 3, 3), wh, name='core'); B((sx, 0, 0), (26, 1, 2), vi, name='starH'); B((sx, 0, 0), (2, 1, 26), vi, name='starV'); B((sx, 0, 0), (16, 1, 2), wh, (0, 45, 0), name='starD'); B((sx, 0, 0), (16, 1, 2), wh, (0, -45, 0), name='starD2')
    B((sx + 14, 0, 0), (28, 2, 2), vi, name='beam'); B((sx + 30, 0, 0), (36, 1, 1), wh, name='beam2')
    for k, (dx, r) in enumerate(((6, 11), (13, 8), (20, 5))): ring((sx + dx, 0, 0), r, 14, (1, 3, 3), vi if k % 2 == 0 else gd, 'x')
    for i in range(24): a = i * 2.7; B((sx + 8 + (i * 5) % 40, 9 * math.sin(a), 9 * math.cos(a)), (1, 1, 1), wh if i % 3 == 0 else vi, name='mote')
    finish('void_fletcher', cam=(0, -150, 0), target=(-5, 0, 0), lens=50, yaw=18, hold=[('bow', None, (0, 0), 'l', 0)])

def war_doll():
    setk(0.55)
    pw, gd, nv, ge = M('porc', '#eeeef4', 'cloth'), M('gold', '#e8b84a', 'metal'), M('navy', '#34388c', 'cloth'), M('gem', '#78b4ff', 'glow', glow=6); gl = M('halo', '#fff0b0', 'glow', glow=7)
    sw = M('steel', '#fafafe', 'metal')
    B((0, 0, 28), (3, 3, 62), pw, name='shaft'); [B((0, 0, z), (4, 4, 2), gd, name='band') for z in (6, 22, 38, 52)]; B((0, 0, 14), (4, 4, 14), nv, name='grip'); [B((0, 0, 8 + i * 3), (5, 5, 1), gd, name='wrap') for i in range(5)]
    B((0, 0, -2), (4, 4, 3), gd, name='butt'); B((0, 0, -6), (2, 2, 5), gd, name='spike'); B((0, 0, 60), (6, 6, 4), gd, name='collar'); B((0, 0, 64), (3, 3, 3), ge, name='gem')
    # crescent glaive blade: stepped boxes sweeping out and up
    for i, (x, z, w, h) in enumerate(((2, 66, 5, 6), (5, 70, 6, 6), (9, 74, 6, 6), (12, 78, 5, 5), (14, 82, 4, 5), (14, 86, 3, 4), (12, 89, 2, 3))): B((x, 0, z), (w, 2, h), sw, name='blade%d' % i); B((x + w / 2 - .5, 0, z), (1, 2.6, h), gd, name='edge')
    for i, (x, z) in enumerate(((-3, 64), (-6, 67), (-8, 71))): B((x, 0, z), (4, 2, 4), pw, name='wingL'); B((x, -1.2, z), (4, 1, 1), gd, name='wingtrim')
    for i, (x, z) in enumerate(((5, 62), (8, 63), (11, 65))): B((x, 0, z), (4, 2, 3), pw, name='wingR')
    B((3, 0, 28), (1, 1, 22), nv, (0, 14, 0), name='ribbon')
    ring((6, 0, 82), 13, 20, (2, 2, 2), gl, 'y'); [B((6 + 11 * math.cos(a), 0, 82 + 11 * math.sin(a)), (2, 2, 2), M('star', '#ffffff', 'glow', glow=12), name='star') for a in (0.5, 2.1, 3.7, 5.3)]
    finish('war_doll', cam=(0, -150, 50), target=(5, 0, 44), lens=55, hold=[('glaive', None, (0, 14), 'l', 0)])

def clockwork():
    setk(.32)
    gd, br, dk, cr, am = M('gold', '#e0b04a', 'metal'), M('brass', '#a8743a', 'metal'), M('dark', '#2c2420', 'noise'), M('cream', '#e4d8b4', 'cloth'), M('amber', '#ffb040', 'glow', glow=6)
    # octagonal clock-face tower shield (face toward -y), 46 wide; B(centre,size): stepped octagon from three overlapping boxes
    for (w, h, d) in ((46, 30, 3), (30, 46, 3.4), (40, 40, 3.8)): B((0, 0, 0), (w, d, h), cr, name='dial')
    for (w, h, y) in ((50, 34, -2), (34, 50, -2), (44, 44, -2)): B((0, 1, 0), (w, 2, h), gd, name='rim')
    for k in range(12):
        a = math.radians(k * 30); r = 16; B((r * math.sin(a), -2, r * math.cos(a)), (3 if k % 3 == 0 else 2, 1, 3 if k % 3 == 0 else 2), dk, (0, -math.degrees(a), 0), name='hour')
    B((0, -2.5, 0), (3, 1, 15), gd, (0, 25, 0), name='hourhand'); B((0, -3.2, 0), (2, 1, 21), br, (0, -62, 0), name='minhand'); B((0, -4, 0), (6, 2, 6), gd, name='hub'); B((0, -5, 0), (3, 1, 3), am, name='hubgem')
    for a in (45, 135, 225, 315):
        r = 25; ar = math.radians(a); cx, cz = r * math.sin(ar), r * math.cos(ar); B((cx, -2.5, cz), (8, 3, 8), br, (0, 45, 0), name='cog'); B((cx, -4, cz), (3, 2, 3), dk, name='coghub'); [B((cx + 5 * math.cos(math.radians(t)), -2.5, cz + 5 * math.sin(math.radians(t))), (2, 3, 2), br, name='tooth') for t in range(0, 360, 60)]
    B((0, 6, 0), (6, 8, 30), dk, name='grip'); [B((0, 6, z), (30, 3, 4), dk, name='strap') for z in (-12, 12)]
    finish('clockwork', cam=(0, -150, 6), target=(0, 0, 0), lens=40, yaw=22, hold=[('shield', None, (0, 0), 'r', 0)])

def dawnbreaker():
    setk(0.7)
    st, ed, gd, gd2 = M('blade', '#fff4d8', 'metal'), M('edge', '#fff8d0', 'glow', glow=5), M('gold', '#f0c450', 'metal'), M('gold2', '#b08838', 'metal'); gm = M('gem', '#ffb040', 'glow', glow=8); gr = M('grip', '#6a4430', 'leather'); ry = M('ray', '#fff0b0', 'glow', glow=8)
    # SUNBRAND: planted point-down. blade z 0..34, guard, grip, pommel, rays
    B((0, 0, 17), (5, 2, 32), st, name='blade'); B((0, -1.2, 17), (1, 1, 30), ed, name='fuller'); B((0, 0, 34), (3, 2, 3), st, name='tipTop')
    for i, w in enumerate((4, 3, 2, 1)): B((0, 0, 1 - i * 0), (w, 2, 1), st, name='tip') if False else None
    B((0, 0, 0.5), (3, 2, 2), st, name='tip'); B((0, 0, -1), (1, 2, 1), st, name='tip')
    for s in (-1, 1): B((s * 2.6, 0, 17), (1, 2.4, 32), gd, name='edgegold')
    B((0, 0, 35), (14, 3, 3), gd, name='guard'); B((0, -0.5, 35), (8, 3, 5), gd2, name='guardc')
    for s in (-1, 1):
        for i, (dx, dz, w, h) in enumerate(((9, 36, 6, 3), (14, 38, 6, 3), (19, 41, 5, 3), (23, 44, 4, 3))): B((s * dx, 0, dz), (w, 2, h), gd if i % 2 == 0 else gd2, name='wing'); B((s * dx, -1.2, dz), (w - 1, 1, 1), M('wl', '#fff0b0', 'glow', glow=3), name='wingline')
    B((0, -2, 36), (4, 2, 4), gm, name='gem'); B((0, 0, 40), (4, 3, 8), gr, name='grip'); [B((0, 0, 37.5 + i * 2), (5, 4, 1), gd2, name='wrap') for i in range(3)]
    B((0, 0, 45), (7, 7, 5), gd, name='pommel'); B((0, 0, 45), (9, 3, 9), gd, (0, 45, 0), name='pommelsun'); B((0, -2.2, 45), (3, 1, 3), gm, name='pommelgem')
    ring((0, -3, 36), 7, 16, (1, 1, 2), ry, 'y')
    for i in range(18): a = i * 2.3; B((8 * math.cos(a) * (.4 + i % 4 * .3), 3 * math.sin(a), 6 + i * 2.3), (1, 1, 1), ry, name='mote')
    finish('dawnbreaker', cam=(0, -120, 30), target=(0, 0, 26), lens=55, yaw=18, hold=[('sword', None, (0, 40), 'l', 180)])

ALL = dict(stonehide=stonehide, cinder_sage=cinder_sage, gale_lancer=gale_lancer, aurora_maid=aurora_maid, void_fletcher=void_fletcher, war_doll=war_doll, clockwork=clockwork, dawnbreaker=dawnbreaker)
if __name__ == '__main__':
    which = sys.argv[1] if len(sys.argv) > 1 else 'all'
    for k, f in ALL.items():
        if which in ('all', k): scene(); f()
