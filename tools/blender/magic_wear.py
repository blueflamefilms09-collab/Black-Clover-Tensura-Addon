"""Worn pieces of magic, modelled in Blender after stills of the anime: the forearm fin of Slash Magic, Thunder God's Gloves and Boots.
Run: bvenv/bin/python tools/blender/magic_wear.py <out folder> [fin glove boot]
Frame: end of the hand / sole at 0, shoulder / hip along +y, front +z, outwards +x (the game mirrors the other side). One line per face:
kind, then 4 corners of x y z rrggbb. Kinds: S solid, G light (added), O opal glass, F flame sleeve (moves), I inlay (pulses)."""
import bpy, bmesh, math, random, sys
from mathutils import Vector as V, noise

def lerp(a, b, k): return a + (b - a) * k
def srgb(c): c = max(0, min(1, c)); return 12.92 * c if c <= .0031308 else 1.055 * c ** (1 / 2.4) - .055
def lin(h): return [((int(h[i:i + 2], 16) / 255 + .055) / 1.055) ** 2.4 if int(h[i:i + 2], 16) > 10 else int(h[i:i + 2], 16) / 255 / 12.92 for i in (0, 2, 4)]

class Piece:
    def __init__(self, name): self.name = name; self.v = []; self.f = []; self.m = []; self.mats = []
    def mat(self, kind, color):
        if (kind, color) not in self.mats: self.mats.append((kind, color))
        return self.mats.index((kind, color))
    def face(self, pts, kind, color):
        i = len(self.v); self.v += [V(p) for p in pts]; self.f.append(list(range(i, i + len(pts)))); self.m.append(self.mat(kind, color))
    def loft(self, rings, kind, colors, close=True, cap0=False, cap1=False):
        """faces between rings of points; colors: one, or a function (ring, side)"""
        c = colors if callable(colors) else lambda r, s: colors
        for r in range(len(rings) - 1):
            a, b = rings[r], rings[r + 1]; n = len(a)
            for s in range(n if close else n - 1): self.face([a[s], a[(s + 1) % n], b[(s + 1) % n], b[s]], kind, c(r, s))
        for on, ring in ((cap0, rings[0]), (cap1, rings[-1])):
            if on:
                n = len(ring)
                for s in range(0, n - 2, 2): self.face([ring[0], ring[s + 1], ring[s + 2], ring[(s + 3) % n]], kind, c(0, 0))
    def horn(self, path, widths, thick, kind, color, sides=4, up=(1, 0, 0), dark=None):
        """a thorn, finger or claw along a path: a diamond section that thins out"""
        path = [V(p) for p in path]; rings = []
        for i, p in enumerate(path):
            d = (path[min(i + 1, len(path) - 1)] - path[max(i - 1, 0)]).normalized(); a = d.cross(V(up)).normalized(); b = a.cross(d).normalized(); w = widths[i]; h = w * thick
            rings.append([p + a * math.cos(t) * w + b * math.sin(t) * h for t in [math.tau * (k + (.5 if sides > 4 else 0)) / sides for k in range(sides)]])
        self.loft(rings, kind, (lambda r, s: CYAN if r == 0 and len(path) > 3 and dark else dark if dark and s % sides in (0, sides - 1) else color), cap0=True)
    def bake(self, out):
        """light it in Blender, bake light and shadow into the corners, write the faces"""
        me = bpy.data.meshes.new(self.name); me.from_pydata(self.v, [], self.f); ob = bpy.data.objects.new(self.name, me); bpy.context.collection.objects.link(ob)
        for kind, color in self.mats:
            m = bpy.data.materials.new(kind + color); m.use_nodes = True; n = m.node_tree.nodes['Principled BSDF']; n.inputs['Base Color'].default_value = (*lin(color), 1); n.inputs['Roughness'].default_value = .75; me.materials.append(m)
        for p, i in zip(me.polygons, self.m): p.material_index = i
        bm = bmesh.new(); bm.from_mesh(me); bmesh.ops.remove_doubles(bm, verts=bm.verts, dist=1e-5); bmesh.ops.recalc_face_normals(bm, faces=bm.faces); bm.to_mesh(me); bm.free()
        for p in me.polygons: p.use_smooth = False
        lit = me.color_attributes.new('lit', 'FLOAT_COLOR', 'CORNER'); me.color_attributes.active_color = lit
        bpy.ops.object.select_all(action='DESELECT'); ob.select_set(True); bpy.context.view_layer.objects.active = ob
        s = bpy.context.scene; s.render.engine = 'CYCLES'; s.cycles.samples = 96; s.cycles.device = 'CPU'; s.render.bake.target = 'VERTEX_COLORS'
        bpy.ops.object.bake(type='COMBINED', pass_filter={'DIRECT', 'INDIRECT', 'DIFFUSE'}, target='VERTEX_COLORS')
        n = 0
        with open(f'{out}/{self.name}.txt', 'w') as o:
            for p in me.polygons:
                kind, color = self.mats[p.material_index]; li = list(p.loop_indices); li += [li[-1]] * (4 - len(li)); row = [kind]
                own = ''.join('%02X' % round(srgb(c) * 255) for c in lin(color))
                avg = [sum(lit.data[i].color[k] for i in set(li)) / len(set(li)) for k in range(3)]                       # flat, clean faces: mostly the light of the whole face
                for i in li:
                    c = me.vertices[me.loops[i].vertex_index].co; a = lit.data[i].color
                    row += ['%.4f %.4f %.4f' % tuple(c), own if kind in 'GFI' else ''.join('%02X' % round(srgb(lerp(avg[k], a[k], .35)) * 255) for k in range(3))]
                o.write(' '.join(row) + '\n'); n += 1
        print(self.name, n, 'faces')

def light(sky=(.70, .89, 1), power=.95):
    bpy.ops.wm.read_factory_settings(use_empty=True); w = bpy.data.worlds.new('w'); bpy.context.scene.world = w; w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (*sky, 1); w.node_tree.nodes['Background'].inputs[1].default_value = power
    for d, e in (((-.45, -.75, -.55), 1.35), ((.6, .1, .7), .30)):
        l = bpy.data.lights.new('sun', 'SUN'); l.energy = e; l.angle = .3; o = bpy.data.objects.new('sun', l); o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = V(d).to_track_quat('-Z', 'Y'); bpy.context.collection.objects.link(o)

def spline(p, n):
    """n + 1 even points of a smooth line through p"""
    p = [V(q) for q in p]; d = [0]
    for a, b in zip(p, p[1:]): d.append(d[-1] + (b - a).length)
    out = []
    for i in range(n + 1):
        t = d[-1] * i / n; k = max(0, min(len(p) - 2, next((j for j in range(len(d) - 1) if t <= d[j + 1] + 1e-9), len(p) - 2))); u = (t - d[k]) / (d[k + 1] - d[k])
        a, b = p[k], p[k + 1]; ma = (p[k + 1] - p[k - 1]) / 2 if k else b - a; mb = (p[k + 2] - p[k]) / 2 if k + 2 < len(p) else b - a
        out.append(a * (2 * u ** 3 - 3 * u * u + 1) + ma * (u ** 3 - 2 * u * u + u) + b * (3 * u * u - 2 * u ** 3) + mb * (u ** 3 - u * u))
    return out

# ---------------------------------------------------------------- Slash Magic: outline traced from the still (elbow at the left, hand at the right)
BACK = [(285, 680), (400, 612), (560, 548), (700, 487), (800, 405), (848, 320), (840, 230), (800, 155), (745, 100)]
EDGE = [(1135, 900), (1215, 780), (1265, 660), (1282, 540), (1262, 430), (1205, 330), (1110, 250), (960, 165), (745, 100)]
def fin():
    p = Piece('slash_fin'); random.seed(7); foot, tall, lean = .62, 1.52, math.radians(28)
    def at(px, off=0):
        x, y = px[0] - 285, px[1] - 680; a = (.968 * x + .2506 * y) / 878; h = (.2506 * x - .968 * y) / 878
        a = lerp(a, .46 + (a - .46) * 1.22, min(1, h * 2)); e = .112 + h * foot * tall; o = V((math.cos(lean), 0, math.sin(lean)))
        return V((0, .625 - a * foot, 0)) + o * e + V((-math.sin(lean), 0, math.cos(lean))) * off
    N, M = 13, 7; back, edge = spline([(*q, 0) for q in BACK], N), spline([(*q, 0) for q in EDGE], N)
    tones = ['BDD19C', 'B4CF92', 'C6D3A6', 'AACF88', 'C9CFA4', 'B9DA9A', 'C2CBA8']
    for way in (1, -1):
        g = [[at(back[i].lerp(edge[i], j / M), way * .021 * (1 - i / N) ** .6 * min(1, 4 * (j / M) * (1 - j / M) + .12)) for j in range(M + 1)] for i in range(N + 1)]
        for i in range(N):
            for j in range(M):
                inner = 1 <= j < M - 1 and 1 <= i < N - 1; c = random.choice(tones); q = [g[i][j], g[i][j + 1], g[i + 1][j + 1], g[i + 1][j]]
                if i == N - 1: q = [g[i][j], g[i][j + 1], g[N][0]]
                if j == M - 1: c = 'F8FFEC'                                                              # the ground cutting edge
                if inner and random.random() < .8: k = (i + j) % 2; p.face([q[0], q[1], q[2 + k]], 'O', c); p.face([q[k], q[2], q[3]], 'O', random.choice(tones))   # flecks: small triangles
                else: p.face(q, 'O', c)
    for line, w in ((back, .024), (edge, .014)):                                                              # the fine dark outline
        for i in range(N):
            a, b = at(line[i]), at(line[i + 1]); o = (at(line[i].lerp((back if line is edge else edge)[i], .02)) - a); o = o.normalized() * -w * (1 - i / N * .8) if o.length > 1e-6 else V((0, 0, 0)); o2 = (at(line[i + 1].lerp((back if line is edge else edge)[i + 1], .02)) - b); o2 = o2.normalized() * -w * (1 - (i + 1) / N * .8) if o2.length > 1e-6 else V((0, 0, 0))
            p.face([a, b, b + o2, a + o], 'S', '2C3A26')
    # the glowing forearm with torn ends
    h = .1285; ring = [(-h, -h), (-h / 3, -h), (h / 3, -h), (h, -h), (h, -h / 3), (h, h / 3), (h, h), (h / 3, h), (-h / 3, h), (-h, h), (-h, h / 3), (-h, -h / 3)]
    ring = [V((a[0], 0, a[1])).lerp(V((b[0], 0, b[1])), k) for a, b in zip(ring, ring[1:] + ring[:1]) for k in (0, .5)]; n = len(ring)
    def row(y, wild, o): return [r * o + V((0, y + wild * (random.random() if s % 2 else -random.random() * .35), 0)) for s, r in enumerate(ring)]
    rows = [row(.075, -.15, 1.005), row(.13, 0, 1.0), row(.32, 0, 1.0), row(.52, 0, 1.0), row(.555, .16, 1.005)]
    p.loft(rows, 'F', lambda r, s: ('B4FF9E', '7CF968', '6BF25C', '9CFF86')[r])
    p.bake(OUT)

# ---------------------------------------------------------------- Lightning: plates
WHITE, PALE, SHADE, CYAN, DEEP = 'F4FBFF', 'DDF3FD', 'B4E8F7', '3FD0F2', '1497CC'
def ring(y, hx, hz, ridge=1.0, ys=(0, 0, 0, 0), cx=0, cz=0, ch=.88):
    """12 points round a limb: every side has two shoulders and a ridge in the middle; ys lifts the ridges of +x, +z, -x, -z into points"""
    o = []
    for k, (dx, dz) in enumerate(((1, 0), (0, 1), (-1, 0), (0, -1))):
        w, l = (hx, hz) if dx else (hz, hx); t = (-dz, dx)
        for s in (-1, 0, 1):
            r = w * (ridge if s == 0 else 1); o.append(V((cx + dx * r + t[0] * s * l * ch, y + (ys[k] if s == 0 else 0), cz + dz * r + t[1] * s * l * ch)))
    return o
def lame(p, y0, y1, a, b, up=(0, 0, 0, 0), down=(0, 0, 0, 0), c=WHITE, d=PALE, ridge=1.10, cz=0, deep=1.0):
    """one plate round the limb from y0 (a wide) up to y1 (b wide), with a lip so that it reads as thick metal"""
    f = lambda r, s: DEEP if r == 0 else CYAN if r == 1 else c if s % 3 == 0 else d if s % 3 == 1 else SHADE
    p.loft([ring(y0 + .012, a * .90, a * .90 * deep, 1, down, cz=cz), ring(y0, a, a * deep, ridge, down, cz=cz), ring(y0 + .016, a * 1.004, a * 1.004 * deep, ridge, down, cz=cz), ring(lerp(y0, y1, .5), lerp(a, b, .5) * 1.03, lerp(a, b, .5) * 1.03 * deep, ridge, [q * .5 + r * .4 for q, r in zip(down, up)], cz=cz), ring(y1, b, b * deep, ridge, up, cz=cz)], 'S', f)
def inlay(p, pts, color=CYAN):
    for q in pts: p.face(q, 'I', color)

def glove():
    p = Piece('thunder_glove')
    p.loft([ring(.10, .131, .131), ring(.50, .134, .134)], 'S', CYAN)                                                    # what shows between the plates
    lame(p, .36, .53, .150, .172, up=(.17, .09, .05, .13), ridge=1.16)                                                  # the cuff with its points
    lame(p, .245, .385, .143, .160, up=(.05, .03, .02, .03), down=(-.03, 0, 0, -.02))
    lame(p, .135, .27, .138, .152, up=(.05, .03, .02, .03), down=(-.03, 0, 0, -.02))
    p.loft([ring(.155, .128, .145), ring(.10, .146, .168, 1.06), ring(.02, .150, .174, 1.05), ring(-.065, .118, .160)], 'S', lambda r, s: WHITE if s % 3 == 0 else PALE if s % 3 == 1 else SHADE, cap1=True)   # the hand
    for y, h, w, x in ((.440, .090, .048, .203), (.310, .070, .044, .181), (.190, .060, .040, .171)):                       # the blue diamonds on the back of the arm
        inlay(p, [[(x + .004, y + h, 0), (x - .004, y, w), (x + .004, y - h, 0), (x - .004, y, -w)]], CYAN)
    for k, z in enumerate((-.132, -.045, .045, .132)):                                                                     # four fingers: knuckle, two joints, a long claw that curls to the palm
        l = (.86, 1.0, 1.04, .94)[k]; s = z * .55; a = V((.066, -.03, z)); b = a + V((.048, -.095 * l, s * .30)); c = b + V((.006, -.10 * l, s * .30)); d = c + V((-.052, -.14 * l, s * .25)); e = d + V((-.115, -.13 * l, s * .15))
        p.horn([a + V((.014, .055, 0)), a + V((.030, .005, 0)), a + V((.010, -.030, 0))], (.022, .052, .026), .9, 'S', WHITE, dark=SHADE)          # knuckle plate
        p.horn([a, a.lerp(b, .15), b], (.036, .046, .038), 1.0, 'S', WHITE, dark=SHADE); p.horn([b.lerp(a, .12), b, c], (.033, .045, .036), 1.0, 'S', PALE, dark=SHADE)
        p.horn([c.lerp(b, .15), c, c.lerp(d, .5) + V((.012, 0, 0)), d, e], (.030, .052, .046, .029, .001), .82, 'S', WHITE, dark=SHADE)
        q = b.lerp(c, .05); inlay(p, [[q + V((.043, .020, -.024)), q + V((.043, .020, .024)), q + V((.044, .000, .024)), q + V((.044, .000, -.024))]])
    a = V((.01, .065, .150)); b = a + V((.0, -.070, .110)); c = b + V((-.02, -.115, .045)); e = c + V((-.085, -.15, -.02))
    p.horn([a, a.lerp(b, .2), b], (.038, .052, .038), 1, 'S', WHITE, dark=SHADE); p.horn([b.lerp(a, .15), b, c.lerp(b, .3), c, e], (.032, .050, .048, .032, .001), .85, 'S', WHITE, dark=SHADE)   # the thumb
    p.bake(OUT)

def boot():
    p = Piece('thunder_boot')
    p.loft([ring(.05, .131, .131), ring(.47, .134, .134)], 'S', CYAN)
    lame(p, .175, .43, .139, .158, up=(.05, .02, .03, .04), ridge=1.08)                                                  # the greave
    for x, z, dx, dz, h, w in ((.115, .125, .055, .035, .27, .062), (-.080, .130, .000, .040, .24, .046), (.135, -.075, .060, -.045, .22, .055), (-.080, -.120, .000, -.050, .18, .046)):    # tall points that flare round the knee
        p.horn([(x * .98, .33, z * .98), (x * 1.09, .43, z * 1.09), (x + dx * .7, .43 + h * .5, z + dz * .7), (x + dx * .9, .43 + h, z + dz * .5)], (.034, w, w * .62, .001), .42, 'S', WHITE, dark=SHADE, up=(x, 0, z))
    z = [(0, .455, .026), (.028, .385, .024), (-.020, .345, .021), (.022, .285, .019), (-.014, .240, .015), (.004, .185, .006)]                                 # the zigzag seam down the shin
    inlay(p, [[(a[0] - a[2], a[1], .186), (a[0] + a[2], a[1], .186), (b[0] + b[2], b[1], .186), (b[0] - b[2], b[1], .186)] for a, b in zip(z, z[1:])], DEEP)
    lame(p, .105, .185, .134, .162, up=(.075, .085, .06, .085), ridge=1.18, c=WHITE)                                       # the ring of points at the ankle
    foot = [(.128, .134, .140, -.012), (.085, .142, .185, .035), (.012, .146, .210, .065), (.0, .134, .200, .065)]        # the foot
    p.loft([ring(y, hx, hz, 1.0, cz=cz) for y, hx, hz, cz in foot], 'S', lambda r, s: WHITE if s % 3 == 0 else PALE if s % 3 == 1 else SHADE, cap1=True)
    def sole(z, w, h, y=0): return [V((w, y + .0, z)), V((w * .72, y + h * .62, z)), V((0, y + h, z)), V((-w * .72, y + h * .62, z)), V((-w, y, z))]
    p.loft([sole(.10, .146, .150), sole(.24, .140, .125), sole(.36, .100, .092), sole(.47, .052, .060, .012), sole(.58, .001, .002, .045)], 'S', lambda r, s: SHADE if s == 4 else WHITE if s in (1, 2) else PALE)   # the long pointed toe
    p.loft([sole(.20, .154, .152), sole(.27, .146, .134)], 'S', PALE); p.loft([sole(.33, .124, .116), sole(.385, .100, .098)], 'S', PALE)
    p.horn([(0, .06, -.13), (0, .07, -.19), (0, .12, -.27)], (.040, .034, .001), .8, 'S', WHITE, dark=SHADE)              # the heel thorn
    for q in p.v: q.x = max(q.x, -.1262)
    inlay(p, [[(0, .160, .235), (.022, .137, .29), (0, .112, .36), (-.022, .137, .29)]])
    p.bake(OUT)

OUT = sys.argv[1]
for name in sys.argv[2:] or ['fin', 'glove', 'boot']: light(*(((.86, .92, .80), .92) if name == 'fin' else ())); globals()[name]()
