"""Models the solid things of the Frostweaver's attacks in Blender: one arm of the snowflake loom, its heart, the sewing needle, a frond of rime, a frost flower, and the snow globe's carved foot, house and fir. Unwraps them onto magic_kit_frostweaver.png,
bakes the soft shade of joints and corners into the corners' colours, saves kit.blend beside this file and writes FrostweaverModels.java (drawn by Props.thing). The helpers and the way into Blender are those of ../../hearthguard/kit/make_kit.py.
  <python with bpy> make_kit.py <FrostweaverModels.java to write> <magic_kit_frostweaver.png>
Blocks, y up, the front looks along +z. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props can cut it at any height."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
from paint_kit import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); R = np.random.RandomState(7); T = math.tau; mix = lambda a, b, k: a + (b - a) * k
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE, FRONT = 8, 16
Q, MODELS, part, W = [], {}, 0, V(1, 1, 1)
def quad(p, uv, col=W, kind=MATTE): Q.append(([V(x) for x in p], [tuple(map(float, x)) for x in uv], [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col], part, kind))
def tex(n, w, h, u=0., v=0., k=24., turn=False):
    """a piece of the sheet w x h blocks big, k pixels a block, u v pixels from its low left corner; it is squeezed when it would leave its cell"""
    x, y, a, b = AT[n]; s = .15
    if turn: w, h = h, w
    pw, ph = min(a, w * k), min(b, h * k); u, v = min(u % a, a - pw), min(v % b, b - ph); x0, x1, y0, y1 = x + u + s, x + u + pw - s, y + b - v - s, y + b - v - ph + s
    return [(x0, y0), (x0, y1), (x1, y1), (x1, y0)] if turn else [(x0, y0), (x1, y0), (x1, y1), (x0, y1)]
def full(n, u0=0., v0=0., u1=1., v1=1.): x, y, a, b = AT[n]; s = .15; X = lambda u: x + s + (a - 2 * s) * u; Y = lambda v: y + b - s - (b - 2 * s) * v; return [(X(u0), Y(v0)), (X(u1), Y(v0)), (X(u1), Y(v1)), (X(u0), Y(v1))]
def box(x0, x1, y0, y1, z0, z1, faces, n, col=W, kind=MATTE, k=24., u=None, top=None, turn=False):
    F = {"Z": ((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)), "z": ((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0)), "X": ((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1)), "x": ((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)), "Y": ((x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0)), "y": ((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1))}
    for f in faces: p = [V(*c) for c in F[f]]; w, h = np.linalg.norm(p[1] - p[0]), np.linalg.norm(p[3] - p[0]); quad(p, tex(top if top and f in "Yy" else n, w, h, R.randint(0, 64) if u is None else u, 0, k, turn), col, kind)
def hoop(n, rows, name, col=W, kind=MATTE, turn=.5, k=24., c=(0, 0, 0), sx=1., sz=1., out=1):
    """a turned piece of n sides through (radius, height) rows; out = -1: seen from inside"""
    c = V(*c)
    for j, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        for i in range(n):
            a, b = T * (i + turn) / n, T * (i + 1 + turn) / n; q = lambda g, r, y: c + V(math.cos(g) * r * sx, y, -math.sin(g) * r * sz); p = [q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)]; w = max(r0, r1) * T / n; h = math.hypot(r1 - r0, y1 - y0); quad(p if out > 0 else [p[z] for z in (1, 0, 3, 2)], tex(name, w, h, i * w * k, 5 * j, k), col[j] if isinstance(col, list) else col, kind)
def lid(n, r, y, name, col=W, kind=MATTE, turn=.5, c=(0, 0, 0), up=1, sx=1., sz=1.):
    """a round end, as quads from edge to edge"""
    p = [V(*c) + V(math.cos(T * (i + turn) / n) * r * sx, y, -math.sin(T * (i + turn) / n) * r * sz) for i in range(n)]
    for i in range(n // 2 - 1): f = [p[i], p[i + 1], p[n - 2 - i], p[n - 1 - i]]; u = [((q[0] - c[0]) / (2 * r * sx) + .5, (q[2] - c[2]) / (2 * r * sz) + .5) for q in f]; x, y_, a, b = AT[name]; uv = [(x + .15 + (a - .3) * g, y_ + .15 + (b - .3) * h) for g, h in u]; quad(f if up > 0 else [f[z] for z in (1, 0, 3, 2)], uv if up > 0 else [uv[z] for z in (1, 0, 3, 2)], col, kind)
def tube(pts, half, name, col=W, kind=METAL, n=4, k=24., ref=(0, 0, 1), ends=True, twist=0.):
    """a bar through the points, half = its half thickness (one number, or one for each point); all corners shared"""
    pts = [V(*p) for p in pts]; half = half if np.ndim(half) else [half] * len(pts); rings, along = [], 0; ref = V(*ref)
    for i, p in enumerate(pts):
        d = unit(pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]); x = unit(np.cross(d, ref)); y = np.cross(d, x); rings.append([p + (x * math.cos(T * (j + .5) / n + twist * i) + y * math.sin(T * (j + .5) / n + twist * i)) * half[i] * (1.414 if n == 4 else 1.05) for j in range(n)])
    for i in range(len(pts) - 1):
        l = np.linalg.norm(pts[i + 1] - pts[i]); c = col[i] if isinstance(col, list) else col
        for j in range(n):
            a, b = j, (j + 1) % n; f = [rings[i][a], rings[i][b], rings[i + 1][b], rings[i + 1][a]]; uv = tex(name, 2 * half[i], l, 7 * j, along * k, k, turn=False)
            mid = (pts[i] + pts[i + 1]) / 2; fm = sum(f) / 4
            if np.cross(f[2] - f[0], f[3] - f[1]) @ (fm - mid) < 0: f = [f[z] for z in (1, 0, 3, 2)]; uv = [uv[z] for z in (1, 0, 3, 2)]
            quad(f, uv, c, kind)
        along += l
    if ends:
        for e, d in ((0, pts[0] - pts[1]), (-1, pts[-1] - pts[-2])):
            r = rings[e]
            for a in range(n // 2 - 1):
                f = [r[a], r[a + 1], r[n - 2 - a], r[n - 1 - a]]; f = f if np.cross(f[2] - f[0], f[3] - f[1]) @ d > 0 else [f[z] for z in (1, 0, 3, 2)]; quad(f, tex(name, .1, .1), col[e] if isinstance(col, list) else col, kind)
def lower():
    """every face: its lower edge first (0, 1), then the upper one, for Props' cut"""
    for i, (p, uv, c, a, k) in enumerate(Q):
        s = max(range(4), key=lambda s: p[(s + 2) % 4][1] + p[(s + 3) % 4][1] - p[s][1] - p[(s + 1) % 4][1]); o = [(s + j) % 4 for j in range(4)]; Q[i] = ([p[j] for j in o], [uv[j] for j in o], [c[j] for j in o], a, k)
def done(name, far, low): global part; lower(); MODELS[name] = (list(Q), far, low); Q.clear(); part = 0


def spear(a, d, l, w, th, name, belly=.4, root=.3, col=W, kind=GEM, flat=V(0, 0, 1)):
    """a cut crystal from a along d: a lozenge that is widest at `belly` and ends in a point; w across, th along `flat`"""
    a, d = V(*a), unit(V(*d)); x = unit(np.cross(d, flat)); z = np.cross(x, d); ring = lambda f, k: [a + d * l * f + s for s in (x * w / 2 * k, z * th / 2 * k, -x * w / 2 * k, -z * th / 2 * k)]; A, B, C = ring(0, root), ring(belly, 1), ring(1, .03)
    for p, q, v0, v1 in ((A, B, 0, belly), (B, C, belly, 1)):
        for j in range(4):
            i = (j + 1) % 4; f = [p[j], p[i], q[i], q[j]]; uv = full(name, j / 4, v0, (j + 1) / 4, v1); mid = sum(f) / 4
            if np.cross(f[2] - f[0], f[3] - f[1]) @ (mid - (a + d * l * (v0 + v1) / 2)) < 0: f = [f[k] for k in (1, 0, 3, 2)]; uv = [uv[k] for k in (1, 0, 3, 2)]
            c = col if isinstance(col, tuple) else (col, col, col); lo, hi = (c[0], c[1]) if v0 == 0 else (c[1], c[2]); e = (1.06, .80, .70, .92)[j]; quad(f, uv, [lo * e, lo * e, hi * e, hi * e], kind)

# ------------------------------------------------------------------ one arm of the loom, a block long, from the heart (the origin) up along y, as on the loom in their hands: ray, spear, two pairs of side needles, half a violet petal on either side of the root
LO, MI, HI = V(.62, .56, .98), V(.86, .88, 1.05), V(1.1, 1.1, 1.12)
spear((0, .05, 0), (0, 1, 0), .74, .052, .060, "ice", .2, .9, (LO, MI, HI)); spear((0, .66, 0), (0, 1, 0), .34, .125, .080, "ice", .34, .2, (LO, HI, HI))
for r, l, w in ((.24, .13, .040), (.37, .25, .055), (.52, .20, .050), (.63, .13, .040)):
    for s in (1, -1): spear((0, r, 0), (s * math.sin(1.0), math.cos(1.0), 0), l, w, .042, "ice", .55, .5, (LO, HI, HI), (FINE if l < .15 else 0) | GEM)
part = 1; spear((0, .03, 0), (.5, .866, 0), .25, .085, .06, "deep", .5, .3)
done("arm", .10, .75)
# ------------------------------------------------------------------ its heart: a six-sided gem that lies flat between the arms (its axis is z)
r = [V(math.cos(T * (i + .5) / 6) * .12, math.sin(T * (i + .5) / 6) * .12, 0) for i in range(6)]
for s in (1, -1):
    for i in range(0, 6): a, b = r[i], r[(i + 1) % 6]; c = V(0, 0, .11 * s); f = [a, b, c, c]; quad(f if s > 0 else [b, a, c, c], full("core"), W * (1 - .06 * (i % 2)), GEM)
done("heart", .05, .9)
# ------------------------------------------------------------------ the needle: a block long, its point at the origin, its eye at the top; a gold collar under the eye
rows = [(0., .004), (.10, .020), (.34, .036), (.74, .040)]; tube([(0, y, 0) for y, h in rows], [h for y, h in rows], "ice", V(1, 1, 1.02), GEM, n=6)
tube([(0, .735, 0), (0, .775, 0)], [.052, .052], "gold", W, METAL, n=6)
for s in (1, -1): tube([(0, .77, 0), (s * .055, .82, 0), (s * .062, .89, 0), (s * .035, .96, 0), (0, 1., 0)], [.026, .028, .026, .024, .02], "ice", V(1.02, 1, 1.05), GEM, n=4, ref=(0, 0, 1), ends=False)
done("needle", .05, .85)
# ------------------------------------------------------------------ a frond of rime, a block high: two halves folded along the rib, bent over at the top, with a rib that has thickness
C = [V(0, 0, 0), V(0, .38, .03), V(0, .72, .15), V(0, .95, .40)]; half = (.13, .22, .18, .02)
for s in (1, -1):
    for i in range(3):
        a, b = C[i], C[i + 1]; o = lambda j: V(s * half[j], 0, .10 * half[j] / .22); f = [a, a + o(i), b + o(i + 1), b]; u = lambda j: .5 + s * .5 * half[j] / .22; x, y_, w_, h_ = AT["fern"]; uv = [(x + .5 * w_, y_ + h_ - .2 - (h_ - .4) * i / 3), (x + w_ * u(i), y_ + h_ - .2 - (h_ - .4) * i / 3), (x + w_ * u(i + 1), y_ + h_ - .2 - (h_ - .4) * (i + 1) / 3), (x + .5 * w_, y_ + h_ - .2 - (h_ - .4) * (i + 1) / 3)]
        quad(f if s > 0 else [f[k] for k in (1, 0, 3, 2)], uv if s > 0 else [uv[k] for k in (1, 0, 3, 2)], W, LEAF)
tube(C, [.020, .018, .013, .005], "ice", W, GEM, n=3, ends=False)
done("frond", .06, .85)
# ------------------------------------------------------------------ a frost flower, open, a block across: six bent petals with thick bright ribs, three small ones upright inside, a white heart
for k in range(9):
    small = k >= 6; g = T * (k + (.25 if small else 0)) / (3 if small else 6); e = V(math.cos(g), 0, -math.sin(g)); t = V(math.sin(g), 0, math.cos(g)); L = [(.02, .02, .05), (.22, .10, .17), (.42, .12, .10), (.52, .06, .01)] if not small else [(.01, .03, .03), (.08, .18, .08), (.13, .30, .01)]
    for i in range(len(L) - 1):
        (r0, y0, w0), (r1, y1, w1) = L[i], L[i + 1]; n = len(L) - 1; f = [e * r0 + V(0, y0, 0) - t * w0, e * r0 + V(0, y0, 0) + t * w0, e * r1 + V(0, y1, 0) + t * w1, e * r1 + V(0, y1, 0) - t * w1]; quad(f, full("petal", .5 - w0 / .36, i / n, .5 + w0 / .36, (i + 1) / n), W * (1.0 if k % 2 else .93), LEAF)
spear((0, 0, 0), (0, 1, 0), .20, .09, .09, "core", .55, .5)
done("flower", .05, .9)
# ------------------------------------------------------------------ the globe's foot, four blocks to its rim: a turned ring of dark wood on eight feet with a frieze of gilded snowflakes; open in the middle, so whoever stands inside stands on the ground
n = 24
def girdle(rows, name, col=W, kind=MATTE, reps=None):
    for (r0, y0), (r1, y1) in zip(rows, rows[1:]):
        for i in range(n):
            a, b = T * i / n, T * (i + 1) / n; q = lambda g, r, y: V(math.cos(g) * r, y, -math.sin(g) * r); f = [q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)]; quad(f, full(name) if reps else tex(name, T * r0 / n, max(.1, math.hypot(r1 - r0, y1 - y0)), i * 7, 3 * i, 24), col, kind)
girdle([(4.62, .04), (4.62, .20)], "wood", V(.9, .9, .9)); girdle([(4.62, .20), (4.44, .26)], "wood", V(1.25, 1.2, 1.15)); girdle([(4.40, .26), (4.30, .84)], "carve", W, reps=1); girdle([(4.30, .84), (4.46, .90), (4.46, 1.02)], "wood", V(1.1, 1.08, 1.05)); girdle([(4.46, 1.02), (4.12, 1.08)], "gold", W, METAL); girdle([(4.06, 1.08), (4.06, .16)][::-1], "dark")
F = [([q for q in f[0]], *f[1:]) for f in Q[-n:]]; del Q[-n:]
for p, uv, c, a_, k in F: quad([p[z] for z in (1, 0, 3, 2)], [uv[z] for z in (1, 0, 3, 2)], W * .8)
done("foot", .3, .6)
# ------------------------------------------------------------------ the house in the globe, 1.5 wide and 1.9 high: timber, a door, warm windows, a thick roof of snow, a chimney
A, B, HT = .72, .60, .95
box(-A, A, 0, HT, -B, B, "zZ", "wall"); box(-A, A, 0, HT, -B, B, "xX", "wall")
RD = 1.62
for s in (1, -1): f = [V(-A * s, HT, B * s), V(A * s, HT, B * s), V(0, RD, B * s), V(0, RD, B * s)]; x, y_, w_, h_ = AT["wall"]; quad(f, [(x + .5, y_ + 30), (x + 31, y_ + 30), (x + 16, y_ + 8), (x + 16, y_ + 8)], V(1.05, 1.02, 1))
for s in (1, -1):       # the snow on the roof: a thick slab with a rounded lip
    o, i_ = (.93, .80), (0., 1.80); up = V(0, .16, 0); a, b = V(s * o[0], o[1], B + .16), V(s * o[0], o[1], -B - .16); c, d = V(0, 1.70, -B - .16), V(0, 1.70, B + .16)
    f = [a + up, b + up, c + up, d + up]; quad(f if s > 0 else [f[z] for z in (1, 0, 3, 2)], full("roof") if s > 0 else [full("roof")[z] for z in (1, 0, 3, 2)]); f = [a, b, b + up, a + up]; quad(f if s > 0 else [f[z] for z in (1, 0, 3, 2)], tex("snow", 1.4, .16), V(.9, .92, 1))
    f = [a, a + up, d + up, d]; g = [f[z] for z in (0, 3, 2, 1)]; quad(g if s < 0 else [g[z] for z in (1, 0, 3, 2)], tex("snow", 1.2, .16), V(.93, .95, 1)); f = [b, b + up, c + up, c]; g = [f[z] for z in (0, 3, 2, 1)]; quad(g if s > 0 else [g[z] for z in (1, 0, 3, 2)], tex("snow", 1.2, .16), V(.93, .95, 1))
box(-.17, .17, 0, .62, B, B + .04, "ZxX", "door", u=0); Q[-3] = (Q[-3][0], full("door"), *Q[-3][2:])
for x0 in (-.55, .28): quad([V(x0, .36, B + .03), V(x0 + .28, .36, B + .03), V(x0 + .28, .66, B + .03), V(x0, .66, B + .03)], full("window"), V(1.2, 1.12, 1), GEM)
for s in (1, -1): f = [V(s * (A + .02), .34, .2 * s), V(s * (A + .02), .34, -.2 * s), V(s * (A + .02), .72, -.2 * s), V(s * (A + .02), .72, .2 * s)]; quad(f, full("window"), V(1.2, 1.12, 1), GEM)
box(.28, .54, 1.2, 1.98, -.34, -.08, "zZxX", "wall", V(.8, .8, .9)); box(.25, .57, 1.98, 2.10, -.37, -.05, "zZxXYy", "snow")
done("house", .35, .6)
# ------------------------------------------------------------------ a fir, 2.6 high: trunk, four skirts of branches with snow on them, each skirt a jagged cone with its shaded underside
hoop(5, ((.11, 0), (.09, .5)), "trunk")
for j, (y0, y1, r0, r1) in enumerate(((.34, 1.10, .80, .22), (.86, 1.60, .64, .17), (1.36, 2.08, .47, .11), (1.82, 2.62, .30, .005))):
    m_ = 8; q = lambda i, r, y: V(math.cos(T * i / m_ + j * .4) * r, y, -math.sin(T * i / m_ + j * .4) * r); jag = lambda i: (r0 * (1.0 if i % 2 == 0 else .80), y0 + (0 if i % 2 == 0 else .10))
    for i in range(m_):
        a, b = q(i, *jag(i)), q(i + 1, *jag(i + 1)); c, d = q(i + 1, r1, y1), q(i, r1, y1); quad([a, b, c, d], full("fir", 0, 0, 1, 1), W * (1.06 - .05 * j % 2)); k0 = V(0, y0 + .26, 0)
        if i % 2 == 0: e = q(i + 2, *jag(i + 2)); quad([b, a, k0, e], [(AT["fir"][0] + u_, AT["fir"][1] + 30) for u_ in (2, 12, 8, 20)], V(.45, .5, .6))
done("fir", .3, .6)


# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True); PNG = os.path.abspath(sys.argv[2])
mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(PNG); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]; SW, SH = 256, 256; lines = []; X = 0
for name, (faces, far, low) in MODELS.items():
    body = [f for f in faces if f[4] & 7 != GLOW]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]); out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if kind & 7 == GLOW: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); a_ = x + (mid - x) * .12 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, low, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / SW, 1 - f[1][k][1] / SH); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = X; X += 4; print(name, len(out), "faces", flush=True)
    raw = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v)) for x in f[1] for v in (x[0] * 4096 / SW, x[1] * 4096 / SH))) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in out); s = base64.b64encode(gzip.compress(raw, 9, mtime=0)).decode()
    lines.append(f"    static final Props.Model {name.upper()} = Props.read({len(out)}, {max(f[3] for f in out) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The Frostweaver's solid things, modelled in Blender: docs/owner/art/follower_rework/frostweaver/kit/make_kit.py writes this file. Drawn by {@link Props#thing}. */\nfinal class FrostweaverModels {\n    private FrostweaverModels() {}\n\n" + "\n".join(lines) + "\n}\n")
