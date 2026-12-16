"""Weapons for the base NPCs (Blender, Minecraft-style: low-poly, flat-shaded facets, 16x16 nearest-neighbour pixel textures box-projected, emissive glow parts). Original designs.
winterfang: Rimefang Pair (dual ice blades) | hollow_star: Starless Orrery (staff) | last_bulwark: Bastion Aegis (tower shield) | crimson_sovereign: Sanguine Regalia (greatsword) | veil_empress: Veilbow (bow + petal arrow).
Writes docs/owner/art/weapons/<id>/{weapon.png, weapon_side.png, weapon.glb}.  Run: python3 tools/blender/gacha_weapons_v4.py <id>   (ids as above)"""
import math, os, sys, random
import bpy
from mathutils import Vector
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
WID = sys.argv[sys.argv.index('--') + 1] if '--' in sys.argv else sys.argv[-1]
OUT = os.path.join(ROOT, 'docs', 'owner', 'art', 'weapons', WID); os.makedirs(OUT, exist_ok=True)
bpy.ops.wm.read_factory_settings(use_empty=True)
rgb = lambda r, g, b: (r / 255, g / 255, b / 255)
def tex(name, base, dark, light, seed=1, n=16, stripe=None):
    rnd = random.Random(seed); img = bpy.data.images.new(name, n, n); px = []
    for y in range(n - 1, -1, -1):
        for x in range(n):
            c = base
            if x % 8 == 0 or y % 8 == 0: c = dark
            elif (x + y) % 5 == 0 and rnd.random() > .35: c = light
            elif rnd.random() > .92: c = dark
            if stripe and y in (n - 3, n - 2): c = stripe
            px += list(rgb(*c)) + [1.0]
    img.pixels = px; img.pack(); return img
def mat(name, img, scale=10, emit=0.0, rough=.7, metal=0.0):
    m = bpy.data.materials.new(name); m.use_nodes = True; nt = m.node_tree; b = nt.nodes['Principled BSDF']
    t = nt.nodes.new('ShaderNodeTexImage'); t.image = img; t.interpolation = 'Closest'; t.projection = 'BOX'; t.projection_blend = 0.0
    c = nt.nodes.new('ShaderNodeTexCoord'); mp = nt.nodes.new('ShaderNodeMapping'); mp.inputs['Scale'].default_value = (scale * .35, scale * .35, scale * .35)
    nt.links.new(c.outputs['Object'], mp.inputs['Vector']); nt.links.new(mp.outputs['Vector'], t.inputs['Vector']); nt.links.new(t.outputs['Color'], b.inputs['Base Color'])
    b.inputs['Roughness'].default_value = rough; b.inputs['Metallic'].default_value = metal
    if emit: nt.links.new(t.outputs['Color'], b.inputs['Emission Color']); b.inputs['Emission Strength'].default_value = emit
    return m
def glow(name, col, st, alpha=1.0):
    m = bpy.data.materials.new(name); m.use_nodes = True; nt = m.node_tree; nt.nodes.clear()
    out = nt.nodes.new('ShaderNodeOutputMaterial'); em = nt.nodes.new('ShaderNodeEmission'); em.inputs['Color'].default_value = (*col, 1); em.inputs['Strength'].default_value = st
    if alpha < 1:
        tr = nt.nodes.new('ShaderNodeBsdfTransparent'); mx = nt.nodes.new('ShaderNodeMixShader'); mx.inputs['Fac'].default_value = alpha
        nt.links.new(tr.outputs[0], mx.inputs[1]); nt.links.new(em.outputs[0], mx.inputs[2]); nt.links.new(mx.outputs[0], out.inputs['Surface'])
    else: nt.links.new(em.outputs[0], out.inputs['Surface'])
    return m
def cyl(n, r0, r1, z0, z1, m, v=8, loc=(0, 0), rot=(0, 0, 0)):
    bpy.ops.mesh.primitive_cone_add(vertices=v, radius1=r0, radius2=r1, depth=z1 - z0, location=(loc[0], loc[1], (z0 + z1) / 2), rotation=rot); o = bpy.context.object; o.name = n; o.data.materials.append(m); return o
def box(n, size, loc, m, rot=(0, 0, 0)):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc, rotation=rot); o = bpy.context.object; o.name = n; o.scale = size; o.data.materials.append(m); return o
def ico(n, r, loc, m, sub=1, sc=(1, 1, 1)):
    bpy.ops.mesh.primitive_ico_sphere_add(radius=r, subdivisions=sub, location=loc); o = bpy.context.object; o.name = n; o.scale = sc; o.data.materials.append(m); return o
def loft(n, rings, m, cap=True):
    me = bpy.data.meshes.new(n); V = []; F = []; k = len(rings[0])
    for r in rings: V += [tuple(p) for p in r]
    for i in range(len(rings) - 1):
        for j in range(k): F.append((i * k + j, i * k + (j + 1) % k, (i + 1) * k + (j + 1) % k, (i + 1) * k + j))
    if cap: F.append(tuple(range(k))[::-1]); F.append(tuple((len(rings) - 1) * k + j for j in range(k)))
    me.from_pydata(V, [], F); me.update(); o = bpy.data.objects.new(n, me); bpy.context.collection.objects.link(o); o.data.materials.append(m); return o
def blade_path(n, P, width, thick, m, steps=14, curve=None):
    """low-poly faceted blade along a path function P(t)->Vector in the xz plane; width(t), thick(t); diamond cross-section"""
    rings = []
    for i in range(steps + 1):
        t = i / steps; p = P(t); q = P(min(1, t + .02)) - P(max(0, t - .02)); T = q.normalized(); N = Vector((-T.z, 0, T.x)); B = Vector((0, 1, 0)); w, th = width(t), thick(t)
        rings.append([p + N * w, p + B * th, p - N * w * .35, p - B * th])
    return loft(n, rings, m)
def blade3d(n, P, width, thick, m, steps=14, back=.35):
    """faceted blade along a 3D path P(t): width along x, thickness along the path normal (so it can curve in the y-z plane)."""
    rings = []
    for i in range(steps + 1):
        t = i / steps; p = P(t); T = (P(min(1, t + .02)) - P(max(0, t - .02))).normalized(); W = Vector((1, 0, 0)); Nn = T.cross(W).normalized(); w, th = width(t), thick(t)
        rings.append([p + W * w, p + Nn * th, p - W * w * back, p - Nn * th])
    return loft(n, rings, m)
def star3d(n, r, loc, m):
    for k, (d, rot) in enumerate(((Vector((1, 0, 0)), (0, math.pi / 2, 0)), (Vector((-1, 0, 0)), (0, -math.pi / 2, 0)), (Vector((0, 1, 0)), (-math.pi / 2, 0, 0)), (Vector((0, -1, 0)), (math.pi / 2, 0, 0)), (Vector((0, 0, 1)), (0, 0, 0)), (Vector((0, 0, -1)), (math.pi, 0, 0)))):
        bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=r * .32, radius2=0, depth=r, location=Vector(loc) + d * r * .5, rotation=rot); o = bpy.context.object; o.name = '%s%d' % (n, k); o.data.materials.append(m)
    ico(n + 'core', r * .3, loc, m, 1)
def star4(n, r, loc, m, rot=(0, 0, 0)):
    a = box(n + 'a', (r * 2, r * .3, r * .3), loc, m, rot); b = box(n + 'b', (r * .3, r * .3, r * 2), loc, m, rot); c = box(n + 'c', (r * .9, r * .3, r * .9), loc, m, (rot[0], rot[1] + math.radians(45), rot[2])); return a
STEEL = mat('steel', tex('steel', (150, 160, 176), (88, 98, 116), (216, 226, 240), 2), 9, metal=.4, rough=.45)
GOLD = mat('gold', tex('gold', (226, 170, 60), (150, 100, 30), (255, 232, 150), 5), 14, metal=.5, rough=.4)
DARK = mat('dark', tex('dark', (46, 38, 56), (26, 20, 34), (84, 70, 100), 3), 12)
LEATH = mat('leath', tex('leath', (120, 74, 52), (74, 42, 30), (170, 112, 80), 7, stripe=(232, 184, 76)), 14)
def build(wid):
    if wid == 'winterfang':      # Rimefang Pair: two curved ice-fang blades, crossed
        ICE = mat('ice', tex('ice', (150, 214, 245), (70, 150, 220), (235, 250, 255), 11), 9, emit=.8, rough=.3); SPINE = glow('spine', (.75, .95, 1), 4); FUR = mat('fur', tex('fur', (238, 244, 252), (170, 190, 214), (255, 255, 255), 4), 14)
        for sgn in (1, -1):                          # two blades side by side, both curving FORWARD (-y) the same way, spikes on the spine
            x0 = sgn * .62
            def P(t, x0=x0): a = 1.05 * t; return Vector((x0, -.5 * (1 - math.cos(a)) * 1.4, .27 + 1.05 * math.sin(a) + t * .15))
            blade3d('blade%d' % sgn, P, lambda t: .115 * (1 - t ** 3) * (1 + .35 * math.sin(t * 6)), lambda t: .03 * (1 - t * .8), ICE, 16, .5)
            blade3d('spine%d' % sgn, P, lambda t: .014, lambda t: .036 * (1 - t * .8), SPINE, 16, .5)
            for k in range(5):                       # crystal spikes along the spine (back edge, +y)
                t = .22 + .14 * k; p = P(t); bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=.04, radius2=0, depth=.15 + .02 * k, location=p + Vector((0, .1, .02)), rotation=(math.radians(-75), 0, 0)); o = bpy.context.object; o.data.materials.append(ICE)
            cyl('grip%d' % sgn, .034, .034, -.25, .27, LEATH, 8, (x0, 0)); box('guard%d' % sgn, (.34, .08, .06), (x0, 0, .27), STEEL); box('gem%d' % sgn, (.07, .09, .07), (x0, -.02, .27), ICE); box('pom%d' % sgn, (.08, .08, .08), (x0, 0, -.29), GOLD)
            for k in range(5): box('tuft%d_%d' % (sgn, k), (.07, .06, .13), (x0 - .14 + k * .07, .04, .22), FUR, (0, 0, .3 * (k - 2)))
        cam = ((3.9, -4.3, 1.7), (0, -.2, .95))
    elif wid == 'hollow_star':   # Starless Orrery (same design, now properly 3D): shaft, gold collar and stem, two braces, thick faceted ring, dark void sphere, five 3D gold stars orbiting on a tilted circle
        VIO = mat('vio', tex('vio', (86, 60, 160), (50, 34, 110), (150, 120, 230), 8), 12); VOID = glow('void', (.03, 0, .08), .8); STARM = glow('starm', (1, .8, .3), 2.6); RING = mat('ringm', tex('ringm', (130, 110, 230), (80, 60, 170), (200, 180, 255), 17), 12, emit=.9)
        cyl('shaft', .035, .03, 0, 2.0, DARK, 8); cyl('grip', .05, .05, .8, 1.25, VIO, 8)
        for z in (.8, 1.0, 1.25, 1.8): cyl('ring%.2f' % z, .056, .056, z, z + .05, GOLD, 8)
        cyl('collar', .08, .05, 1.95, 2.2, GOLD, 8); cyl('stem', .05, .04, 2.2, 2.56, GOLD, 8)
        for sgn in (1, -1):
            for i in range(7):
                t = i / 6; ang = t * 1.15; bpy.ops.mesh.primitive_cube_add(size=1, location=(sgn * (.1 + .4 * math.sin(ang)), 0, 2.25 + .62 * (1 - math.cos(ang)) + .1)); o = bpy.context.object; o.scale = (.08, .08, .13); o.rotation_euler = (0, math.radians(sgn * -ang * 57), 0); o.data.materials.append(GOLD)
        bpy.ops.mesh.primitive_torus_add(major_radius=.44, minor_radius=.07, location=(0, 0, 2.98), major_segments=20, minor_segments=8, rotation=(math.radians(90), 0, math.radians(25))); r = bpy.context.object; r.data.materials.append(RING); r.name = 'hollow_ring'
        bpy.ops.mesh.primitive_torus_add(major_radius=.52, minor_radius=.018, location=(0, 0, 2.98), major_segments=20, minor_segments=4, rotation=(math.radians(90), 0, math.radians(25))); r2 = bpy.context.object; r2.data.materials.append(GOLD); r2.name = 'gold_rim'
        ico('void', .34, (0, 0, 2.98), VOID, 2, (1, .35, 1))
        for k in range(5):                      # orbiting stars on a circle tilted toward the viewer so they read in 3D
            a = k * 2 * math.pi / 5 + .3; star3d('star%d' % k, .15, (math.cos(a) * .72, math.sin(a) * .34, 2.98 + math.sin(a) * .5 * 0 + math.cos(a) * .0 + math.sin(a + .8) * .55), STARM)
        star3d('core', .2, (0, 0, 2.98), STARM)
        cam = ((4.4, -5.6, 2.3), (0, 0, 1.55))
    elif wid == 'last_bulwark':  # Bastion Aegis: stone tower shield with glowing seams (Better Combat/vanilla shield path)
        STONE = mat('stone', tex('stone', (118, 126, 138), (70, 78, 90), (170, 178, 190), 13), 6, rough=.9); MOSS = mat('moss', tex('moss', (90, 122, 66), (56, 84, 44), (130, 170, 96), 14), 8); SEAM = glow('seam', (.3, .9, 1), 4); CORE = glow('core', (.7, 1, 1), 9)
        box('plate', (1.1, .16, 1.9), (0, 0, 1), STONE)
        for k, (w, h, y) in enumerate(((1.2, .16, 0), (1.0, .12, 0))): box('rim%d' % k, (1.2 + .1 * k, .22, .12), (0, 0, 1.95 - k * 1.9), GOLD)
        for x in (-.57, .57): box('side%d' % x, (.12, .22, 1.9), (x, 0, 1), GOLD)
        box('boss', (.42, .22, .42), (0, -.12, 1.0), STONE); box('core', (.22, .1, .22), (0, -.22, 1.0), CORE, (0, math.radians(45), 0))
        for pts in (((0, 1.5), (0, 1.3), (-.2, 1.3), (-.2, 1.1)), ((0, .5), (0, .7), (.2, .7), (.2, .9)), ((-.4, 1.0), (-.25, 1.0)), ((.4, 1.2), (.25, 1.2), (.25, 1.4))):
            for i in range(len(pts) - 1):
                (x0, z0), (x1, z1) = pts[i], pts[i + 1]; box('seam', (abs(x1 - x0) + .06, .05, abs(z1 - z0) + .06), (-(x0 + x1) / 2 * -1, -.09, (z0 + z1) / 2), SEAM)
        for x, z in ((-.3, 1.75), (-.15, 1.82), (.45, 1.8)): box('moss', (.2, .24, .1), (x, 0, z), MOSS)
        box('strap', (.5, .08, .1), (0, .14, 1.2), LEATH); box('strap2', (.5, .08, .1), (0, .14, .75), LEATH); box('handle', (.08, .14, .5), (0, .2, 1.0), DARK)
        cam = ((3.2, -4.4, 1.6), (0, 0, 1.0))
    elif wid == 'crimson_sovereign':   # Sanguine Regalia: original long, slender, straight single-edged blade (clean pointed tip), crimson vein, small round guard
        CRIM = mat('crim', tex('crim', (170, 26, 40), (100, 12, 28), (230, 70, 70), 9), 9, emit=.25, metal=.3, rough=.4); EDGE = mat('edge', tex('edge', (206, 212, 224), (130, 138, 156), (250, 252, 255), 6), 7, metal=.6, rough=.3); VEIN = glow('vein', (1, .15, .2), 6); GEM = glow('gem', (1, .3, .35), 8)
        L = 2.35
        def prof(t): return .072 if t < .9 else .072 * (1 - (t - .9) / .1)
        blade_path('blade', lambda t: Vector((0, 0, .38 + L * t)), prof, lambda t: .026 * (1 - t * .5), EDGE, 14)
        blade_path('fuller', lambda t: Vector((0, -.018, .5 + 1.9 * t)), lambda t: .018 * (1 - t * .6), lambda t: .014, CRIM, 10)
        blade_path('vein', lambda t: Vector((0, -.032, .55 + 1.75 * t)), lambda t: .006, lambda t: .01, VEIN, 10)
        cyl('guard', .16, .16, .34, .39, GOLD, 12); cyl('guard_c', .07, .07, .3, .43, CRIM, 8)
        for sgn in (1, -1): box('prong%d' % sgn, (.18, .06, .05), (sgn * .22, 0, .39), GOLD, (0, math.radians(-sgn * 24), 0))
        ico('gem', .05, (0, -.06, .4), GEM, 1); cyl('grip', .034, .034, -.38, .32, LEATH, 8)
        for z in (-.3, -.1, .1, .28): cyl('gband%.2f' % z, .04, .04, z, z + .03, GOLD, 8)
        cyl('pom', .06, .06, -.46, -.38, GOLD, 8); ico('pgem', .045, (0, 0, -.5), GEM, 1)
        cam = ((3.2, -4.8, 1.35), (0, 0, 1.0))
    elif wid == 'veil_empress':        # Veilbow: C-shaped bow of woven light, petal-tipped limbs, nocked petal arrow
        PET = mat('pet', tex('pet', (232, 150, 176), (190, 100, 136), (255, 210, 224), 15), 9, emit=.6); LIGHT = glow('light', (1, .85, .95), 4); SIL = mat('sil', tex('sil', (210, 214, 232), (140, 148, 176), (250, 250, 255), 16), 9, metal=.4, rough=.4)
        R = 1.05; TX = .5
        for sgn in (1, -1):
            pts = [Vector((TX * (i / 12) ** 1.8, 0, sgn * (.18 + R * (i / 12)))) for i in range(13)]
            rings = []
            for i, p in enumerate(pts):
                t = i / 12; w = .06 * (1 - .5 * t); th = .035 * (1 - .3 * t); rings.append([p + Vector((w, 0, 0)), p + Vector((0, th, 0)), p - Vector((w, 0, 0)), p - Vector((0, th, 0))])
            loft('limb%d' % sgn, rings, SIL)
            tip = pts[-1]; box('tipcap%d' % sgn, (.09, .08, .08), tip + Vector((0, 0, sgn * .03)), GOLD)
            for k, ang in enumerate((-28, 0, 28)):          # three petals fanning out from each tip (attached to the cap)
                bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=.05, radius2=0, depth=.22, location=tip + Vector((.05 * math.sin(math.radians(ang)), 0, sgn * .14)), rotation=(0, math.radians(ang), 0 if sgn > 0 else math.pi)); o = bpy.context.object; o.data.materials.append(PET)
        box('grip', (.1, .08, .38), (0, 0, 0), LEATH); box('gripband', (.13, .1, .06), (0, 0, .2), GOLD); box('gripband2', (.13, .1, .06), (0, 0, -.2), GOLD)
        ico('riser_gem', .055, (.075, -.04, 0), LIGHT, 1)
        box('string', (.014, .014, 2 * (.18 + R)), (TX, 0, 0), LIGHT)
        ico('nock_glow', .045, (TX, 0, 0), LIGHT, 1)            # the arrows are MAGIC shot from the string (VFX), so there is no physical arrow
        cam = ((0.0, -4.8, 0), (0, 0, 0))
    return cam
GEM = glow('gem0', (1, .3, .35), 8)
cam_loc, cam_tgt = build(WID)
for o in bpy.data.objects:
    if o.type == 'MESH':
        for p in o.data.polygons: p.use_smooth = False
bpy.ops.object.light_add(type='AREA', location=(3, -4, 4)); L = bpy.context.object; L.data.energy = 700; L.data.size = 4
bpy.ops.object.light_add(type='AREA', location=(-4, 2, 2)); L2 = bpy.context.object; L2.data.energy = 250; L2.data.size = 4
w = bpy.data.worlds.new('w'); bpy.context.scene.world = w; w.use_nodes = True; w.node_tree.nodes['Background'].inputs['Color'].default_value = (.045, .04, .06, 1)
sc = bpy.context.scene; sc.view_settings.view_transform = 'Standard'; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 28; sc.cycles.max_bounces = 4; sc.render.resolution_x = 900; sc.render.resolution_y = 1000
bpy.ops.object.camera_add(); cam = bpy.context.object; sc.camera = cam; cam.data.lens = 60
def shot(name, loc, tgt):
    cam.location = loc; cam.rotation_euler = (Vector(tgt) - Vector(loc)).to_track_quat('-Z', 'Y').to_euler(); sc.render.filepath = os.path.join(OUT, name); bpy.ops.render.render(write_still=True)
shot('weapon.png', cam_loc, cam_tgt); shot('weapon_side.png', (cam_loc[1] * -1 if False else 6.2, -.4, cam_loc[2]), cam_tgt)
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'weapon.glb'), export_format='GLB'); print('done', WID)
