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
def blade_c(n, P, width, thick, m, steps=14):
    """single-edge blade whose cross-section is CENTRED on the path (edge at +N, spine at -N), so a straight blade sits exactly on the hilt axis; closed at both ends."""
    rings = []
    for i in range(steps + 1):
        t = i / steps; p = P(t); q = P(min(1, t + .02)) - P(max(0, t - .02)); T = q.normalized(); N = Vector((-T.z, 0, T.x)); B = Vector((0, 1, 0)); w, th = width(t), thick(t)
        rings.append([p + N * w, p + N * w * .25 + B * th, p - N * w + B * th * .7, p - N * w - B * th * .7, p + N * w * .25 - B * th])
    return loft(n, rings, m)
ANIM = []
def spin_group(objs, center, axis=2, turns=1):
    bpy.ops.object.empty_add(location=center); e = bpy.context.object
    for o in objs: o.parent = e; o.matrix_parent_inverse = e.matrix_world.inverted()
    ANIM.append((e, axis, turns)); return e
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
CLOSE = None
EXTRA_LIGHT = None
def build(wid):
    global CLOSE, EXTRA_LIGHT
    if wid == 'ember_archmage':      # Emberwake v5: lit gold phoenix-wing prongs, flame petals, kept orb + orbit ring, a real light in the orb
        WOODE = mat('woode', tex('woode', (120, 62, 52), (70, 34, 34), (180, 110, 84), 21), 9); CRIMG = mat('crimg', tex('crimg', (176, 30, 40), (104, 14, 28), (232, 80, 70), 22, stripe=(232, 184, 76)), 12)
        GOLDW = mat('goldw', tex('goldw', (222, 160, 56), (150, 100, 30), (244, 200, 100), 23), 7, emit=.12, metal=.3, rough=.45)
        FEATH = mat('feath', tex('feath', (255, 150, 40), (214, 70, 20), (255, 224, 110), 24), 8, emit=1.0)
        ORBM = mat('orbm', tex('orbm', (240, 90, 24), (190, 50, 16), (255, 170, 70), 25), 6, emit=1.4); CORE = glow('core', (1, .9, .6), 6); PET1 = glow('pet1', (1, .4, .06), 3.0); PET2 = glow('pet2', (1, .65, .15), 3.4); HALO = glow('halo', (1, .55, .15), 1.6, .015)
        cyl('shaft', .04, .034, 0, 2.0, WOODE, 8); cyl('grip', .052, .052, .8, 1.3, CRIMG, 8)
        for z in (.8, 1.05, 1.3, 1.78): cyl('ring%.2f' % z, .06, .06, z, z + .05, GOLDW, 8)
        cyl('butt', .05, .02, -.1, 0, GOLDW, 8); cyl('spike', .022, .001, -.32, -.1, GOLDW, 8)
        for k in range(3): box('tassel%d' % k, (.035, .035, .2), (.07 + .035 * k, 0, .72 - k * .1), CRIMG)
        cyl('collar', .09, .06, 1.95, 2.2, GOLDW, 8); cyl('collar_top', .1, .1, 2.2, 2.27, GOLDW, 8)
        OZ = 2.78
        for sgn in (1, -1):                              # three swept phoenix-wing blades per side, rooted in the collar, curling in to cradle the orb
            for L, rise, w0, mt in ((1.0, .62, .11, GOLDW), (.82, .5, .085, GOLDW), (.62, .36, .065, FEATH)):
                def P(t, s=sgn, L=L, rise=rise): return Vector((s * (.1 + .46 * math.sin(t * 1.9) * L), 0, 2.27 + rise * t + .16 * math.sin(t * 2.4)))
                blade_path('wing%d_%.2f' % (sgn, L), P, lambda t, w0=w0: w0 * math.sin(math.pi * min(1, .12 + .88 * t)) ** .7 + .012, lambda t: .03, mt, 12)
                tp = P(1); tp2 = P(.96); d = (tp - tp2).normalized(); bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=.05, radius2=0, depth=.2, location=tp + d * .08); o = bpy.context.object; o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = d.to_track_quat('Z', 'Y'); o.data.materials.append(FEATH)
        ico('orb', .2, (0, 0, OZ), ORBM, 2); ico('core', .11, (0, 0, OZ), CORE, 1)
        bpy.ops.mesh.primitive_torus_add(major_radius=.32, minor_radius=.02, location=(0, 0, OZ), major_segments=16, minor_segments=4, rotation=(math.radians(72), 0, math.radians(18))); r = bpy.context.object; r.name = 'orbit_ring'; r.data.materials.append(GOLDW)
        ring_objs = [r]
        for k in range(4):
            a = k * math.pi / 2; ring_objs.append(box('rune%d' % k, (.04, .04, .04), (math.cos(a) * .32 * .95, math.sin(a) * .1, OZ + math.sin(a) * .3), GOLDW))
        pet_objs = []
        for k in range(8):                               # flame petals ringing the orb (pointing up and out)
            a = k * math.pi / 4; rr = .26; bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=.06, radius2=0, depth=.3 + .06 * (k % 2), location=(math.cos(a) * rr, math.sin(a) * rr * .6, OZ + .08 + .1 * (k % 2)), rotation=(math.sin(a) * .7, -math.cos(a) * .7, 0)); o = bpy.context.object; o.name = 'petal%d' % k; o.data.materials.append(PET1 if k % 2 else PET2); pet_objs.append(o)
        spin_group(ring_objs, (0, 0, OZ), 2, 1); spin_group(pet_objs, (0, 0, OZ), 2, -1)       # SPIN: orbit ring turns one way, flame petals the other
        EXTRA_LIGHT = (0, -.5, OZ)
        CLOSE = ((1.8, -2.6, OZ + .2), (0, 0, OZ - .05))
        cam = ((3.8, -5.6, 2.1), (0, 0, 1.5))
    elif wid == 'winterfang':      # Rimefang Pair (remade): two curved fang-knives, both curving the same way, thick icy fang blades with frost crystals on the spine, fur-wrapped guards
        ICE = mat('ice', tex('ice', (150, 214, 245), (70, 150, 220), (235, 250, 255), 11), 5, emit=.7, rough=.3); SPINE = glow('spine', (.75, .95, 1), 3.5); FUR = mat('fur', tex('fur', (238, 244, 252), (170, 190, 214), (255, 255, 255), 4), 10); BLUE = mat('blue', tex('blue', (50, 100, 190), (30, 66, 140), (110, 170, 240), 30), 8)
        for sgn, x0 in ((1, -.55), (2, .55)):
            def P(t, x0=x0): a = 1.0 * t; return Vector((x0 + .7 * (1 - math.cos(a)), 0, .3 + .95 * math.sin(a)))
            blade_c('fang%d' % sgn, P, lambda t: .16 * math.sin(math.pi * min(1, .12 + .88 * t)) ** .65 + .005, lambda t: .05 * (1 - t * .6), ICE, 16)
            blade_c('edge%d' % sgn, P, lambda t: .018, lambda t: .062 * (1 - t * .6), SPINE, 16)
            for k in range(5):                           # frost crystals along the spine (inner curve)
                t = .2 + .15 * k; p = P(t); q = P(t + .02) - P(t - .02); T = q.normalized(); N = Vector((-T.z, 0, T.x)); bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=.04, radius2=0, depth=.16 + .02 * k, location=p - N * (.17 * math.sin(math.pi * min(1, .12 + .88 * t)) ** .65 + .05)); o = bpy.context.object; o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = (-N).to_track_quat('Z', 'Y'); o.data.materials.append(ICE)
            cyl('grip%d' % sgn, .036, .036, -.3, .28, BLUE, 8, (x0, 0)); box('guard%d' % sgn, (.36, .1, .07), (x0, 0, .3), STEEL)
            for k in range(6): box('tuft%d_%d' % (sgn, k), (.07, .08, .14), (x0 - .16 + k * .064, 0, .24), FUR, (0, 0, .25 * (k - 2.5)))
            for z in (-.15, .05): cyl('wrap%d_%.2f' % (sgn, z), .042, .042, z, z + .035, STEEL, 8, (x0, 0))
            box('pom%d' % sgn, (.1, .1, .1), (x0, 0, -.34), GOLD); box('pgem%d' % sgn, (.05, .05, .05), (x0, -.06, -.34), SPINE)
        cam = ((0.2, -5.2, 1.5), (.35, 0, .85))
    elif wid == 'hollow_star':   # Starless Orrery: same construction as Emberwake (lit gold wing prongs rooted in the collar cradling the head) with its OWN head: thick faceted violet ring, dark void sphere, five 3D gold stars that spin
        VIO = mat('vio', tex('vio', (96, 66, 176), (56, 38, 120), (160, 130, 240), 8), 10); VOID = glow('void', (.04, 0, .1), .9); STARM = glow('starm', (1, .82, .3), 3.0); RING = mat('ringm', tex('ringm', (130, 110, 230), (80, 60, 170), (200, 180, 255), 17), 9, emit=.9)
        GOLDW = mat('goldw', tex('goldw', (222, 160, 56), (150, 100, 30), (244, 200, 100), 23), 7, emit=.12, metal=.3, rough=.45); VIOF = mat('viof', tex('viof', (150, 110, 255), (90, 60, 200), (220, 200, 255), 26), 8, emit=.9); HALO = glow('halo', (.6, .45, 1), 1.4, .015)
        cyl('shaft', .04, .034, 0, 2.0, DARK, 8); cyl('grip', .052, .052, .8, 1.3, VIO, 8)
        for z in (.8, 1.05, 1.3, 1.78): cyl('ring%.2f' % z, .06, .06, z, z + .05, GOLDW, 8)
        cyl('butt', .05, .02, -.1, 0, GOLDW, 8); cyl('spike', .022, .001, -.32, -.1, GOLDW, 8)
        cyl('collar', .09, .06, 1.95, 2.2, GOLDW, 8); cyl('collar_top', .1, .1, 2.2, 2.27, GOLDW, 8)
        OZ = 2.78
        for sgn in (1, -1):                              # three swept wing prongs per side (same construction as Emberwake), cradling the ring
            for L, rise, w0, mt in ((1.0, .62, .11, GOLDW), (.82, .5, .085, GOLDW), (.62, .36, .065, VIOF)):
                def P(t, s=sgn, L=L, rise=rise): return Vector((s * (.1 + .46 * math.sin(t * 1.9) * L), 0, 2.27 + rise * t + .16 * math.sin(t * 2.4)))
                blade_path('wing%d_%.2f' % (sgn, L), P, lambda t, w0=w0: w0 * math.sin(math.pi * min(1, .12 + .88 * t)) ** .7 + .012, lambda t: .03, mt, 12)
                tp = P(1); tp2 = P(.96); d = (tp - tp2).normalized(); bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=.05, radius2=0, depth=.2, location=tp + d * .08); o = bpy.context.object; o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = d.to_track_quat('Z', 'Y'); o.data.materials.append(VIOF)
        bpy.ops.mesh.primitive_torus_add(major_radius=.3, minor_radius=.07, location=(0, 0, OZ), major_segments=20, minor_segments=8, rotation=(math.radians(90), 0, 0)); r = bpy.context.object; r.data.materials.append(RING); r.name = 'hollow_ring'
        bpy.ops.mesh.primitive_torus_add(major_radius=.38, minor_radius=.016, location=(0, 0, OZ), major_segments=20, minor_segments=4, rotation=(math.radians(90), 0, 0)); r2 = bpy.context.object; r2.data.materials.append(GOLDW); r2.name = 'gold_rim'
        ico('void', .24, (0, 0, OZ), VOID, 2, (1, .3, 1))
        star_objs = []
        for k in range(5):                               # five 3D gold stars orbiting around the ring (they spin)
            a = k * 2 * math.pi / 5; star3d('star%d' % k, .15, (math.cos(a) * .62, math.sin(a) * .62, OZ + .0), STARM)
        star_objs = [o for o in bpy.data.objects if o.name.startswith('star')]
        spin_group(star_objs, (0, 0, OZ), 2, 1)
        star3d('core', .17, (0, 0, OZ), STARM)
        EXTRA_LIGHT = (0, -.5, OZ)
        CLOSE = ((1.8, -2.6, OZ + .25), (0, 0, OZ - .05))
        cam = ((3.8, -5.6, 2.1), (0, 0, 1.5))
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
        def prof(t): return .075 if t < .9 else .075 * max(0.0, 1 - (t - .9) / .1)
        blade_c('blade', lambda t: Vector((0, 0, .36 + L * t)), prof, lambda t: .03 * (1 - t * .4), EDGE, 16)
        blade_c('fuller', lambda t: Vector((0, -.03, .5 + 1.85 * t)), lambda t: .016 * (1 - t * .5), lambda t: .014, CRIM, 10)
        blade_c('vein', lambda t: Vector((0, -.044, .55 + 1.7 * t)), lambda t: .006, lambda t: .008, VEIN, 10)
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
if EXTRA_LIGHT:
    bpy.ops.object.light_add(type='POINT', location=EXTRA_LIGHT); LE = bpy.context.object; LE.data.energy = 35; LE.data.color = (1, .6, .25)
w = bpy.data.worlds.new('w'); bpy.context.scene.world = w; w.use_nodes = True; w.node_tree.nodes['Background'].inputs['Color'].default_value = (.045, .04, .06, 1)
sc = bpy.context.scene; sc.view_settings.view_transform = 'Standard'; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = 28; sc.cycles.max_bounces = 4; sc.render.resolution_x = 900; sc.render.resolution_y = 1000
bpy.ops.object.camera_add(); cam = bpy.context.object; sc.camera = cam; cam.data.lens = 60
def shot(name, loc, tgt):
    cam.location = loc; cam.rotation_euler = (Vector(tgt) - Vector(loc)).to_track_quat('-Z', 'Y').to_euler(); sc.render.filepath = os.path.join(OUT, name); bpy.ops.render.render(write_still=True)
shot('weapon.png', cam_loc, cam_tgt); shot('weapon_side.png', (cam_loc[1] * -1 if False else 6.2, -.4, cam_loc[2]), cam_tgt)
if CLOSE: shot('weapon_close.png', CLOSE[0], CLOSE[1])
if ANIM:                                          # spinning animation: keyframe the spin groups (loop, linear) and render a small gif of the staff head
    sc.frame_start, sc.frame_end = 1, 48
    for e, ax, turns in ANIM:
        e.rotation_euler[ax] = 0; e.keyframe_insert('rotation_euler', index=ax, frame=1); e.rotation_euler[ax] = turns * 2 * math.pi; e.keyframe_insert('rotation_euler', index=ax, frame=49)
        for fc in e.animation_data.action.fcurves if hasattr(e.animation_data.action, 'fcurves') else []:
            for kp in fc.keyframe_points: kp.interpolation = 'LINEAR'
    from PIL import Image as _I
    sc.cycles.samples = 12; frames = []; sc.render.resolution_x, sc.render.resolution_y = 520, 580
    for f in range(1, 49, 3):
        sc.frame_set(f); cam.location = CLOSE[0]; cam.rotation_euler = (Vector(CLOSE[1]) - Vector(CLOSE[0])).to_track_quat('-Z', 'Y').to_euler(); tmp = os.path.join(OUT, '_f.png'); sc.render.filepath = tmp; bpy.ops.render.render(write_still=True); frames.append(_I.open(tmp).convert('P', palette=_I.ADAPTIVE).copy())
    frames[0].save(os.path.join(OUT, 'spin.gif'), save_all=True, append_images=frames[1:], duration=80, loop=0); os.remove(tmp)
    sc.frame_set(1)
bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, 'weapon.glb'), export_format='GLB'); print('done', WID)
