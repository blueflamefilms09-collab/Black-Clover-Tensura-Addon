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
                    row += ['%.4f %.4f %.4f' % tuple(c), own if kind in 'GFIE' else ''.join('%02X' % round(srgb(lerp(lerp(avg[k], a[k], .35), lin(color)[k], GLOWS)) * 255) for k in range(3))]
                o.write(' '.join(row) + '\n'); n += 1
        print(self.name, n, 'faces')

def light(sky=(.80, .94, 1), power=1.0):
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
    p = Piece('slash_fin'); random.seed(7); foot, tall = .74, 1.22
    def at(px, off=0):
        x, y = px[0] - 285, px[1] - 680; a = (.968 * x + .2506 * y) / 878; h = (.2506 * x - .968 * y) / 878
        a = lerp(a, .46 + (a - .46) * 1.12, min(1, h * 2))
        return V((.112 + h * foot * tall, .665 - a * foot, off))
    N, M = 17, 10; back, edge = spline([(*q, 0) for q in BACK], N), spline([(*q, 0) for q in EDGE], N)
    base = ['CFCFB2', 'CBCDAC', 'D2D1B8', 'C8CDAA']; flecks = ['B4DB9E', 'BEDDA8', 'DCC6AC', 'BFC8D4', 'AFD89A', 'D6D8AC', 'C4DDB0', 'B9DCA4']
    for way in (1, -1):
        g = [[at(back[i].lerp(edge[i], (j / M) if j < M else 1), way * .023 * (1 - i / N) ** .6 * min(1, 4 * (j / M) * (1 - j / M) + .10)) for j in range(M + 1)] for i in range(N + 1)]
        for i in range(N):
            for j in range(M):
                mid = 1 - max(abs((j + .5) / M - .52) * 1.9, abs((i + .5) / N - .40) * 1.9)                                      # the flecks sit in the middle, the rim stays plain
                c = lambda: random.choice(flecks) if random.random() < mid * 1.25 else random.choice(base)
                q = [g[i][j], g[i][j + 1], g[i + 1][j + 1], g[i + 1][j]]
                if i == N - 1: p.face([g[i][j], g[i][j + 1], g[N][0]], 'O', c())
                elif mid > .12: k = random.random() < .5; p.face([q[0], q[1], q[2 + k]], 'O', c()); p.face([q[k], q[2], q[3]], 'O', c())
                else: p.face(q, 'O', c())
    def rim(line, other, w0, w1, kind, color, sgn, near=0):
        for i in range(N):
            f = []
            for k in (i, i + 1):
                o = at(line[k].lerp(other[k], .02)) - at(line[k]) if k < N else V((0, 0, 0)); o = o.normalized() * sgn if o.length > 1e-6 else o; t = 1 - k / N * .8
                f.append((at(line[k], near) + o * w0 * t, at(line[k], near) + o * w1 * t))
            p.face([f[0][0], f[1][0], f[1][1], f[0][1]], kind, color)
    rim(back, edge, 0, .015, 'S', '3A4433', -1); rim(edge, back, 0, .009, 'S', '3A4433', -1)                      # the fine dark outline
    for z in (.014, -.014): rim(edge, back, 0, .024, 'E', 'FBFFF2', 1, z)                                             # the ground edge: a thin bright line on the hand side
    h = .1285; ring = [(-h, -h), (-h / 3, -h), (h / 3, -h), (h, -h), (h, -h / 3), (h, h / 3), (h, h), (h / 3, h), (-h / 3, h), (-h, h), (-h, h / 3), (-h, -h / 3)]
    ring = [V((a[0], 0, a[1])).lerp(V((b[0], 0, b[1])), k) for a, b in zip(ring, ring[1:] + ring[:1]) for k in (0, .5)]
    def row(y, wild, o): return [r * o + V((0, y + wild * (random.random() * .8 + .2 if s % 2 else -random.random() * .3), 0)) for s, r in enumerate(ring)]
    p.loft([row(.075, -.15, 1.005), row(.13, 0, 1.0), row(.32, 0, 1.0), row(.54, 0, 1.0), row(.575, .17, 1.005)], 'F', '7CF968')   # the glowing forearm with torn ends
    p.bake(OUT)

# ---------------------------------------------------------------- Lightning: plates
WHITE, PALE, SHADE, CYAN, DEEP = 'F4FBFF', 'DDF3FD', 'BFEAF7', '45CFF2', '1497CC'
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

def patch(p, x, pts, color=CYAN):
    """an angular blue patch between the plates: points (y, z) on a ridge that falls off to both sides"""
    c = V((x + .004, sum(q[0] for q in pts) / len(pts), sum(q[1] for q in pts) / len(pts)))
    for a, b in zip(pts, pts[1:] + pts[:1]): p.face([c, V((x - abs(a[1]) * .16, *a)), V((x - abs(b[1]) * .16, *b))], 'I', color)

def glove():
    """back of the hand and tall cuff point to +x, thumb to +z; the game turns the whole piece so that the back of the hand looks forward"""
    p = Piece('thunder_glove')
    p.loft([ring(.10, .131, .131), ring(.56, .134, .134)], 'S', CYAN)
    lame(p, .40, .60, .176, .196, up=(.22, .13, .08, .13), down=(-.05, -.02, 0, -.02), ridge=1.17)
    lame(p, .27, .43, .166, .190, up=(.06, .04, .02, .04), down=(-.05, -.02, 0, -.02), ridge=1.15)
    lame(p, .145, .30, .150, .176, up=(.06, .04, .02, .04), down=(-.04, 0, 0, 0), ridge=1.13)
    H = [ring(.170, .134, .150), ring(.115, .152, .182, 1.08), ring(.03, .156, .198, 1.07), ring(-.06, .140, .200, 1.05), ring(-.115, .090, .175)]
    p.loft(H, 'S', lambda r, s: WHITE if s % 3 == 0 else PALE if s % 3 == 1 else SHADE, cap1=True)
    patch(p, .230, [(.60, .0), (.52, .050), (.47, .022), (.44, .045), (.40, .0), (.45, -.030), (.49, -.052), (.53, -.030)])
    patch(p, .212, [(.385, -.01), (.34, .048), (.29, .018), (.265, .0), (.31, -.046), (.345, -.022)])
    patch(p, .172, [(.115, .0), (.06, .055), (.01, .020), (-.035, .0), (.02, -.052), (.07, -.030)])
    for k, z in enumerate((-.150, -.052, .052, .150)):
        l = (.88, 1.0, 1.05, .95)[k]; s = z * .62; a = V((.070, -.075, z * .95)); b = a + V((.062, -.105 * l, s * .32)); c = b + V((.012, -.115 * l, s * .30)); d = c + V((-.034, -.165 * l, s * .22)); e = d + V((-.105, -.165 * l, s * .10))
        p.horn([a + V((.030, .115, 0)), a + V((.064, .035, 0)), a + V((.048, -.030, 0)), a + V((.020, -.050, 0))], (.012, .056, .054, .030), .9, 'S', WHITE)
        p.horn([a, a.lerp(b, .18), b], (.044, .056, .046), 1.0, 'S', WHITE, dark=SHADE); p.horn([b.lerp(a, .14), b, c], (.040, .056, .045), 1.0, 'S', WHITE, dark=SHADE)
        p.horn([c.lerp(b, .15), c, c.lerp(d, .45) + V((.014, 0, 0)), d, e], (.036, .064, .058, .038, .001), .80, 'S', WHITE, dark=PALE)
    a = V((.02, .055, .170)); b = a + V((.010, -.085, .125)); c = b + V((-.012, -.130, .050)); e = c + V((-.090, -.185, -.020))
    p.horn([a, a.lerp(b, .2), b], (.046, .062, .048), 1, 'S', WHITE, dark=SHADE); p.horn([b.lerp(a, .15), b, c.lerp(b, .3), c, e], (.040, .062, .060, .040, .001), .85, 'S', WHITE, dark=PALE)
    p.bake(OUT)

def boot():
    p = Piece('thunder_boot')
    p.loft([ring(.05, .1275, .1275), ring(.52, .129, .129)], 'S', CYAN)
    lame(p, .335, .52, .140, .150, up=(.06, .0, .03, .03), down=(-.02, -.06, -.02, 0), ridge=1.08)                       # the shin in two plates
    lame(p, .180, .365, .132, .144, up=(.03, .03, .02, .03), down=(0, -.03, 0, 0), ridge=1.08)
    for x, z, dx, dz, h, w in ((.112, .128, .085, .050, .37, .066), (-.080, .134, .012, .055, .33, .050), (.130, -.070, .085, -.055, .30, .058), (-.080, -.122, .010, -.070, .25, .048)):    # tall points that flare round the knee
        p.horn([(x * .98, .36, z * .98), (x * 1.09, .48, z * 1.09), (x + dx * .7, .48 + h * .5, z + dz * .75), (x + dx * .95, .48 + h, z + dz * .6)], (.034, w, w * .62, .001), .40, 'S', WHITE, dark=PALE, up=(x, 0, z))
    z = [(.0, .515, .040), (.036, .445, .034), (-.026, .395, .030), (.030, .330, .027), (-.020, .275, .022), (.014, .225, .017), (.0, .175, .004)]
    inlay(p, [[(a[0] - a[2], a[1], .186 if a[1] > .3 else .178), (a[0] + a[2], a[1], .186 if a[1] > .3 else .178), (b[0] + b[2], b[1], .186 if b[1] > .3 else .178), (b[0] - b[2], b[1], .186 if b[1] > .3 else .178)] for a, b in zip(z, z[1:])], CYAN)
    lame(p, .110, .190, .130, .166, up=(.110, .120, .06, .120), ridge=1.20)                                                # the ring of points at the ankle
    for sx in (1, -1): p.horn([(sx * .10, .13, .10), (sx * .125, .17, .155), (sx * (.165 if sx > 0 else .124), .27, .215)], (.020, .044, .001), .5, 'S', WHITE, dark=PALE, up=(sx, 0, 1))
    foot = [(.128, .130, .138, -.012), (.085, .136, .178, .035), (.012, .138, .205, .065), (.0, .128, .195, .065)]
    p.loft([ring(y, hx, hz, 1.0, cz=cz) for y, hx, hz, cz in foot], 'S', lambda r, s: WHITE if s % 3 == 0 else PALE if s % 3 == 1 else SHADE, cap1=True)
    def sole(z, w, h, y=0): return [V((w, y, z)), V((w * .70, y + h * .60, z)), V((0, y + h, z)), V((-w * .70, y + h * .60, z)), V((-w, y, z))]
    p.loft([sole(.10, .140, .160), sole(.21, .134, .143), sole(.295, .124, .127), sole(.36, .109, .113), sole(.435, .090, .096, .004), sole(.55, .056, .068, .012), sole(.72, .001, .002, .060)], 'S', lambda r, s: SHADE if s == 4 else WHITE if s in (1, 2) else PALE)   # the long pointed toe
    p.loft([sole(.21, .142, .152), sole(.30, .131, .134)], 'S', WHITE); p.loft([sole(.36, .116, .120), sole(.44, .095, .104, .004)], 'S', WHITE)
    p.horn([(0, .06, -.13), (0, .08, -.20), (0, .16, -.31)], (.044, .036, .001), .8, 'S', WHITE, dark=PALE)
    inlay(p, [[(0, .172, .235), (.026, .150, .30), (0, .128, .40), (-.026, .150, .30)]])
    for q in p.v: q.x = max(q.x, -.1262)
    p.bake(OUT)

OUT = sys.argv[1]; GLOWS = .42                                                                          # made of light: this much of the colour needs no lamp
for name in sys.argv[2:] or ['fin', 'glove', 'boot']: light(*(((.95, .97, .90), 1.0) if name == 'fin' else ())); globals()[name]()
