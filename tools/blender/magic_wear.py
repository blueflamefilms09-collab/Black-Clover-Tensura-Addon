"""Worn pieces of magic, modelled in Blender after stills of the anime: the forearm fin of Slash Magic, Thunder God's Gloves and Boots.
Run: bvenv/bin/python tools/blender/magic_wear.py <out folder> [blade glove boot fin]
Frame: end of the hand / sole at 0, shoulder / hip along +y, front +z, outwards +x (the game mirrors the other side). One line per face:
kind, then 4 corners of x y z rrggbb. Kinds: S solid, O opal glass, F flame sleeve, B blade (own colours), L lightning body (coloured by the game), V a line of lightning (4 points, width)."""
import bpy, bmesh, math, random, sys
from mathutils import Vector as V, noise

def lerp(a, b, k): return a + (b - a) * k
def srgb(c): c = max(0, min(1, c)); return 12.92 * c if c <= .0031308 else 1.055 * c ** (1 / 2.4) - .055
def lin(h): return [((int(h[i:i + 2], 16) / 255 + .055) / 1.055) ** 2.4 if int(h[i:i + 2], 16) > 10 else int(h[i:i + 2], 16) / 255 / 12.92 for i in (0, 2, 4)]

class Piece:
    def __init__(self, name): self.name = name; self.v = []; self.f = []; self.m = []; self.mats = []; self.tone = {}
    def mat(self, kind, color):
        if (kind, color) not in self.mats: self.mats.append((kind, color))
        return self.mats.index((kind, color))
    def face(self, pts, kind, color):
        i = len(self.v); self.v += [V(p) for p in pts]; self.f.append(list(range(i, i + len(pts)))); self.m.append(self.mat(kind, color))
    def paint(self, pts, kind, tones): self.face(pts, kind, 'D3D6B8'); self.tone[len(self.f) - 1] = [(V(a), b) for a, b in zip(pts, tones)]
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
                own = None
                if p.index in self.tone:                                                                               # the corner nearest to it gives the colour: Blender may have turned the face round
                    q = self.tone[p.index]; own = [''.join('%02X' % round(srgb(c) * 255) for c in min(q, key=lambda e: (e[0] - me.vertices[me.loops[i].vertex_index].co).length)[1]) for i in li]
                if own: o.write(' '.join([kind] + [w for i, q in zip(li, own) for w in ('%.4f %.4f %.4f' % tuple(me.vertices[me.loops[i].vertex_index].co), q)]) + '\n'); n += 1; continue
                own = ''.join('%02X' % round(srgb(c) * 255) for c in lin(color))
                avg = [sum(lit.data[i].color[k] for i in set(li)) / len(set(li)) for k in range(3)]                       # flat, clean faces: mostly the light of the whole face
                for i in li:
                    c = me.vertices[me.loops[i].vertex_index].co; a = lit.data[i].color
                    row += ['%.4f %.4f %.4f' % tuple(c), own if kind in 'GFIEL' else ''.join('%02X' % round(srgb(lerp(lerp(avg[k], a[k], .35), lin(color)[k], GLOWS)) * 255) for k in range(3))]
                o.write(' '.join(row) + '\n'); n += 1
            for pts, w in getattr(self, 'lines', ()): o.write(' '.join(['V'] + ['%.4f %.4f %.4f %06X' % (*q, round(w * 100)) for q in pts]) + '\n')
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
    p = Piece('slash_fin'); foot, tall = .47, 1.42
    def at(px, off=0):
        x, y = px[0] - 285, px[1] - 680; a = (.968 * x + .2506 * y) / 878; h = (.2506 * x - .968 * y) / 878
        a = lerp(a, .46 + (a - .46) * 1.14, min(1, h * 2))
        return V((.115 + h * foot * tall, .545 - a * foot, off))
    Q = (0, .14, .30, .46, .62, .77, .89, .955, 1); N, M = 16, len(Q) - 1; back, edge = spline([(*q, 0) for q in BACK], N), spline([(*q, 0) for q in EDGE], N)
    plain, green, rose, blue = (V(lin(c)) for c in ('D3D6B8', 'A6E08E', 'E6C7AE', 'BCCBE4'))
    def tone(q):                                                                                                       # soft, washed colours in the middle, as in mother of pearl
        i, j = q; f, g = i / N, Q[j]; mid = max(0, 1 - abs(g - .5) * 2) * max(0, min(1, 5 * f, 3.2 * (.95 - f))); n = [.5 + noise.noise(V((f * 7 + k * 9, g * 5, k * 4.0))) for k in range(3)]
        c = plain.lerp(green, .95 * mid * max(0, min(1, n[0] * 1.5 - .1))); c = c.lerp(rose, .8 * mid * max(0, n[1] - .5) * 2.2); c = c.lerp(blue, .8 * mid * max(0, n[2] - .5) * 2.2)
        return V((.97, 1, .92)) if j >= M - 1 else c * (.86 if j == 0 else 1)
    for way in (1, -1):
        for i in range(N):
            for j in range(M):
                q = [(i, j), (i, j + 1), (i + 1, j + 1), (i + 1, j)]
                pts = [at(back[a].lerp(edge[a], Q[b]), way * .017 * (1 - a / N) ** .6 * (4 * Q[b] * (1 - Q[b])) ** .5) for a, b in q]
                p.paint(pts, 'O', [tone(k) for k in q])
    for line, other, w in ((back, edge, .011), (edge, back, .007)):                                                   # the fine dark outline
        for i in range(N):
            f = []
            for k in (i, i + 1):
                o = at(line[k]) - at(line[k].lerp(other[k], .02)) if k < N else V((0, 0, 0)); o = o.normalized() if o.length > 1e-6 else o
                f.append((at(line[k]), at(line[k]) + o * w * (1 - k / N * .7)))
            p.face([f[0][0], f[1][0], f[1][1], f[0][1]], 'S', '46523C')
    h = .1285; ring = [(-h, -h), (0, -h), (h, -h), (h, 0), (h, h), (0, h), (-h, h), (-h, 0)]
    p.loft([[V((x, y, z)) for x, z in ring] for y in (.03, .11, .32, .53, .60)], 'F', '7CF968')                          # the glowing forearm, it fades out at both ends
    p.bake(OUT)

def blade():
    """Forearm Blades: a green scythe on the outside of the forearm. It leaves the arm under the elbow, runs past the hand and bends FORWARD, sharp on the front."""
    p = Piece('slash_blade'); n, long = 24, 1.06; deep, glass, green, pale, white = (V(lin(c)) for c in ('06381A', '1FA84C', '48FF7A', 'C8FFD6', 'FFFFFF')); rows = []; y, z = .60, -.035
    def ang(f): return .06 + 1.02 * f * f + .34 * f
    for i in range(n + 1):
        f = i / n; w = .235 * (lerp(.45, 1, min(1, f / .16)) if f < .16 else max(0, 1 - (f - .16) / .84) ** .72); a = ang(f); d = V((0, math.sin(a), math.cos(a))); c = V((.158 + .035 * f, y, z)); h = V((.024 * (1 - .8 * f), 0, 0))
        barb = .042 * (1 - (i % 4) / 4) * (1 - .6 * f) if 2 < i < 20 else 0
        back, mid, low, edge = c - d * (.42 * w + barb), c - d * .05 * w, c + d * .36 * w, c + d * .58 * w; body = deep.lerp(glass, .75 + .25 * f)
        rows.append([(back, deep), (mid + h, body), (low + h * .55, green.lerp(pale, .45)), (edge, white), (low - h * .55, green.lerp(pale, .45)), (mid - h, body)])
        b = ang(f + .5 / n); y -= math.cos(b) * long / n; z += math.sin(b) * long / n
    for r, q in zip(rows, rows[1:]):
        for k in range(6): c = [r[k], r[(k + 1) % 6], q[(k + 1) % 6], q[k]]; p.paint([e[0] for e in c], 'B', [e[1] for e in c])
    for k in range(1, 5, 2): c = [rows[0][0], rows[0][k], rows[0][k + 1], rows[0][(k + 2) % 6]]; p.paint([e[0] for e in c], 'B', [e[1] for e in c])
    for y, h in ((.47, .020), (.23, .018)):                                                                            # two bands hold it
        r = .1285; ring = [(-r, -r), (r, -r), (r, r), (-r, r)]; rings = [[(V((x * k, y + g, z * k)), t) for x, z in ring] for g, k, t in ((h, 1, glass), (0, 1.09, green), (-h, 1, deep))]
        for a, b in zip(rings, rings[1:]):
            for k in range(4): c = [a[k], a[(k + 1) % 4], b[(k + 1) % 4], b[k]]; p.paint([e[0] for e in c], 'B', [e[1] for e in c])
    a = V((.150, .57, -.03)); path = [a, a + V((.015, .10, -.05)), a + V((.035, .22, -.13))]                             # the spur back over the elbow
    for i in range(2):
        def ring(k): w = (.036, .024, .0008)[k]; return [(path[k] + V(q) * w, t) for q, t in (((.6, 0, 0), green), ((0, 0, 1), pale), ((-.6, 0, 0), green), ((0, 0, -1), glass))]
        a, b = ring(i), ring(i + 1)
        for k in range(4): c = [a[k], a[(k + 1) % 4], b[(k + 1) % 4], b[k]]; p.paint([e[0] for e in c], 'B', [e[1] for e in c])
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

def crown(p, rows, teeth, kind='L'):
    """a sleeve of light round a limb; its upper rim is torn into uneven bolts. rows: (y, half width x, half width z)"""
    n = 16
    def r(y, hx, hz):
        o = []
        for k in range(n):
            side = k // 4; u = ((k % 4) / 3 * 2 - 1) * .965; dx, dz = ((1, 0), (0, 1), (-1, 0), (0, -1))[side]; w, l = (hx, hz) if dx else (hz, hx)
            o.append(V((dx * w - dz * u * l, y, dz * w + dx * u * l)))
        return o
    rows = [q for a, b in zip(rows, rows[1:]) for q in (a, tuple((c + d) / 2 for c, d in zip(a, b)))] + [rows[-1]]; rings = [r(*q) for q in rows]; top = rings[-1]; tip = [q + V((q.x * .10, teeth[k % len(teeth)], q.z * .10)) for k, q in enumerate(top)]
    p.loft(rings + [tip], kind, WHITE)
def bolt(p, path, widths, thick=.6, up=(1, 0, 0)): p.horn(path, widths, thick, 'L', WHITE, up=up)
def vein(p, pts, w):
    """a line of lightning that is drawn anew all the time: four points, the width in the colour"""
    p.lines.append((pts, w))

def glove():
    """back of the hand to +x, thumb to +z; the game turns the piece so that the back of the hand looks forward"""
    p = Piece('thunder_glove'); p.lines = []
    crown(p, [(.10, .134, .138), (.22, .136, .138), (.36, .146, .148), (.47, .150, .152)], (.05, .17, .02, .09, .03, .12, .01, .07))
    crown(p, [(-.060, .100, .128), (-.030, .132, .150), (.04, .143, .156), (.13, .140, .146)], (.02, .08, .01, .05, .02, .06, .01, .04))
    p.loft([[V((x, -.056, z)) for x, z in ((.112, -.139), (.112, .139), (-.112, .139), (-.112, -.139))], [V((x, -.085, z)) for x, z in ((.05, -.08), (.05, .08), (-.05, .08), (-.05, -.08))]], 'L', WHITE, cap1=True)
    for k, z in enumerate((-.112, -.038, .038, .112)):
        l = (.85, 1.0, 1.04, .92)[k]; s = z * .5; a = V((.060, -.035, z)); b = a + V((.042, -.075 * l, s * .3)); c = b + V((.006, -.060 * l, s * .3)); d = c + V((-.022, -.085 * l, s * .2)); e = d + V((-.060, -.085 * l, s * .1))
        bolt(p, [a, b], (.030, .034), .95); bolt(p, [b, c, d, e], (.024, .039, .026, .001), .85); vein(p, [a + V((.02, .20, 0)), a + V((.045, .02, 0)), c + V((.03, 0, 0)), e], .9)
    a = V((.01, .055, .135)); b = a + V((.004, -.055, .070)); c = b + V((-.008, -.060, .030)); e = c + V((-.055, -.105, -.010))
    bolt(p, [a, b], (.034, .036), .95); bolt(p, [b, c, e], (.026, .038, .001), .85); vein(p, [a + V((0, .14, 0)), a, b + V((.02, 0, .02)), e], .8)
    vein(p, [(.165, .62, .02), (.160, .44, -.05), (.155, .27, .05), (.152, .10, -.02)], 1.5); vein(p, [(0, .50, .165), (.04, .38, .165), (-.05, .24, .160), (.02, .10, .165)], 1); vein(p, [(0, .50, -.165), (-.04, .36, -.165), (.05, .22, -.160), (0, .06, -.165)], 1)
    p.bake(OUT)

def boot():
    p = Piece('thunder_boot'); p.lines = []
    crown(p, [(.10, .128, .134), (.20, .129, .134), (.34, .135, .138), (.43, .138, .142)], (.03, .10, .01, .06, .02, .08, .01, .05))
    for x, z, h in ((.100, .110, .25), (-.080, .118, .22), (.110, -.080, .20), (-.080, -.105, .17)):                        # bolts that flare round the knee: they bend like lightning
        n = V((x, 0, z)).normalized(); q = V((x * 1.12, .36, z * 1.12)); s = V((-n.z, 0, n.x))
        bolt(p, [q, q + V((0, .09, 0)) + n * .020, q + V((0, .09 + h * .42, 0)) + n * .050 + s * .022, q + V((0, .09 + h * .52, 0)) + n * .036 - s * .008, q + V((0, .09 + h, 0)) + n * .070 + s * .010], (.030, .042, .025, .023, .001), .5, up=(x, 0, z))
    crown(p, [(.012, .134, .150), (.07, .136, .152), (.12, .132, .146)], (.02, .09, .01, .05, .02, .07, .01, .05))
    def sole(z, w, h, y=0): return [V((w, y, z)), V((w * .70, y + h * .60, z)), V((0, y + h, z)), V((-w * .70, y + h * .60, z)), V((-w, y, z))]
    p.loft([sole(.09, .134, .145), sole(.20, .126, .122), sole(.31, .092, .092), sole(.40, .054, .060, .010), sole(.52, .001, .002, .042)], 'L', WHITE)
    p.face([(.134, 0, -.150), (.134, 0, .09), (-.1262, 0, .09), (-.1262, 0, -.150)], 'L', WHITE)                          # the sole, seen when the leg swings back
    bolt(p, [(0, .05, -.13), (0, .07, -.18), (0, .13, -.24)], (.036, .028, .001), .8)
    vein(p, [(.02, .47, .165), (-.045, .36, .160), (.045, .25, .160), (0, .14, .175)], 1.6); vein(p, [(0, .14, .175), (.03, .15, .22), (-.02, .115, .32), (0, .045, .52)], 1.2)
    vein(p, [(.165, .50, .02), (.150, .34, -.05), (.155, .20, .05), (.150, .04, -.04)], 1); vein(p, [(0, .46, -.165), (.05, .32, -.160), (-.04, .18, -.160), (0, .10, -.22)], 1)
    for q in p.v: q.x = max(q.x, -.1262)
    p.bake(OUT)

OUT = sys.argv[1]; GLOWS = .42                                                                          # made of light: this much of the colour needs no lamp
for name in sys.argv[2:] or ['blade', 'glove', 'boot']: light(*(((.95, .97, .90), 1.0) if name == 'fin' else ())); globals()[name]()
