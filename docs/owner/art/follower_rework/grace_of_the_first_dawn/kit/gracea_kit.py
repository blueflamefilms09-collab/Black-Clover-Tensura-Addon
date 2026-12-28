"""Models the solid things of the first eleven attacks of Grace of the First Dawn in Blender, unwraps them on magic_kit_gracea.png, bakes the soft shade of joints into the corners' colours, saves gracea_kit.blend beside this file and writes GraceAModels.java.
  <python with bpy> gracea_kit.py <GraceAModels.java to write> <magic_kit_gracea.png>
Blocks. What grows has its foot at y 0 and grows along y; +z is the inner / upper side of a petal, feather or pad. Kinds: MATTE, METAL, GLASS (drawn see-through), GLOW, LEAF (seen from both sides)."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); from gracea_paint import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); mix = lambda a, b, k: a + (b - a) * k; tau, pi = 2 * math.pi, math.pi; sin, cos = math.sin, math.cos
MATTE, METAL, GLASS, GLOW, LEAF = range(5); WHITE = V(1, 1, 1); Q = []; MODELS = {}; part = 0
def uv(n, u, v): x, y, w, h = AT[n]; return x + .35 + (w - .7) * u, y + .35 + (h - .7) * v
def quad(p, t, col=WHITE, kind=MATTE):
    c = [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col]; Q.append(([V(x) for x in p], t, c, part, kind))
def loft(g, cell, out, kind=MATTE, col=None, u=(0, 1), v=(1, 0), us=None):
    """faces over a grid of points, row by row; out = a point inside the body, or a function that says where outside is"""
    R, N = len(g) - 1, len(g[0]) - 1; col = col or (lambda i, k: WHITE)
    for i in range(R):
        for k in range(N):
            p = [g[i][k], g[i][k + 1], g[i + 1][k + 1], g[i + 1][k]]; U = us or (lambda q: mix(u[0], u[1], q / N)); T = [uv(cell, U(a), mix(v[0], v[1], b / R)) for a, b in ((k, i), (k + 1, i), (k + 1, i + 1), (k, i + 1))]; c = [V(col(a, b)) for a, b in ((i, k), (i, k + 1), (i + 1, k + 1), (i + 1, k))]
            n = np.cross(p[2] - p[0], p[3] - p[1]); m = sum(p) / 4
            if np.linalg.norm(n) < 1e-7: continue
            o = out(m) if callable(out) else m - out
            if n @ o < 0: p, T, c = [[x[j] for j in (1, 0, 3, 2)] for x in (p, T, c)]
            quad(p, T, c, kind)
def done(name):
    global part
    MODELS[name] = list(Q); Q.clear(); part = 0
def moved(at, f):
    for i in range(at, len(Q)): p, t, c, pr, k = Q[i]; Q[i] = ([V(f(x)) for x in p], t, c, pr, k)
def turned(cell, n, rows, kind=MATTE, col=None, twist=0., r_=lambda a, y, r: r, us=None, u=(0, 1), v=(1, 0), centre=None):
    """a body turned round y through (radius, height) rows"""
    g = [[V(cos(tau * k / n + twist) * r_(tau * k / n, y, r), y, -sin(tau * k / n + twist) * r_(tau * k / n, y, r)) for k in range(n + 1)] for r, y in rows]; ys = [y for _, y in rows]
    loft(g, cell, lambda m: V(m[0], 0, m[2]) + V(0, .6 * (m[1] - (centre if centre is not None else (min(ys) + max(ys)) / 2)), 0), kind, col, u, v, us)
def cap(cell, ring, up, col=WHITE, kind=MATTE):
    """closes a ring of points with quads; the picture lies flat over it"""
    n = len(ring); mid = sum(ring) / n; r = max(np.linalg.norm(p - mid) for p in ring); a = unit(np.cross(up, V(.3, .2, .93))); b = np.cross(up, a); T = lambda p: uv(cell, .5 + .5 * ((p - mid) @ a) / r, .5 + .5 * ((p - mid) @ b) / r)
    for k in range(0, n, 2): p = [mid, ring[k], ring[(k + 1) % n], ring[(k + 2) % n]]; nn = np.cross(p[2] - p[0], p[3] - p[1]); p = p if nn @ up > 0 else p[::-1]; quad(p, [T(x) for x in p], col, kind)
def tube(cell, pts, rad, n, kind=MATTE, col=WHITE, us=(0, 1)):
    pts = [V(p) for p in pts]; T = [unit(pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]) for i in range(len(pts))]; a = unit(np.cross(T[0], V(.13, .1, 1))); g = []
    for i, p in enumerate(pts): a = unit(a - T[i] * (a @ T[i])); b = np.cross(T[i], a); r = rad(i / (len(pts) - 1)); g.append([p + (a * cos(tau * k / n) + b * sin(tau * k / n)) * r for k in range(n + 1)])
    L = pts; loft(g, cell, lambda m: m - min((L[i] + (L[i + 1] - L[i]) * q for i in range(len(L) - 1) for q in (0, .5, 1)), key=lambda c: np.linalg.norm(m - c)), kind, lambda i, k: col, us)
def petal(front, back, L, wide, cup, thick, rows, cols=4, rib=0., kind=MATTE, tip=0., inner=1., cf=lambda v: WHITE, cb=lambda v: WHITE):
    """a thick petal that grows along y: wide(v) = half its width, cup = how far its edges come forward (+z), thick = its body, rib = a raised spine on the back, tip = the point leans back"""
    th = lambda v: thick * (1 - .75 * v) * (0 if v > .999 else 1); P = lambda u, v, s: V(u * wide(v), L * v, cup * wide(v) * u * u - tip * v ** 3 - (s * (th(v) * (1 - u * u) + rib * max(0, 1 - abs(u) * 3) * (1 - v)) if s else 0))
    G = lambda n, s: [[P(-1 + 2 * k / n, i / rows, s) for k in range(n + 1)] for i in range(rows + 1)]
    loft(G(2, 0), front, lambda m: V(0, 0, 1), kind, lambda i, k: cf(i / rows) * inner); loft(G(cols, 1), back, lambda m: V(m[0] * .5, 0, -1), kind, lambda i, k: cb(i / rows))
def leaf(cell, L, W, fold, droop, rows=2, kind=LEAF, col=WHITE):
    g = [[V(u * W * w, L * i / rows, fold * W * w * abs(u) - droop * (i / rows) ** 2) for u in (-1, 0, 1)] for i, w in enumerate((.25, 1., 0.) if rows == 2 else (.2, .85, .9, 0.))]; loft(g, cell, lambda m: V(0, 0, 1), kind, lambda i, k: col)

# ------------------------------------------------------------------ Dewdrop Mending: the heavy bud at the end of the stalk, a drop of dew, a round leaf with a rim that holds water
turned("bud", 8, ((.10, 0), (.40, .22), (.50, .52), (.40, .90), (.20, 1.22), (.001, 1.48)), us=lambda k: abs(k % 4 - 2) / 2, r_=lambda a, y, r: r * (1 + .07 * cos(4 * a)), col=lambda i, k: WHITE * (.86 if k % 2 else 1.))
for k in range(4):
    at = len(Q); petal("petal", "bud", 1.30, lambda v: .30 * math.sqrt(max(0, sin(pi * min(1, v * .86 + .14)))), .35, .05, 3, 2, inner=.92, tip=.12); a = tau * (k + .5) / 4; moved(at, lambda p: V(cos(a) * (.34 + .42 * sin(pi * p[1] / 1.9) * .55 - p[2]) - sin(a) * p[0], p[1] + .02, -sin(a) * (.34 + .42 * sin(pi * p[1] / 1.9) * .55 - p[2]) - cos(a) * p[0]))
for k in range(4): at = len(Q); leaf("leaf", .62, .22, .2, -.02, 2); a = tau * k / 4; moved(at, lambda p: V(cos(a) * (.10 + .50 * math.sqrt(max(0, p[1])) * .85) - sin(a) * p[0], p[1] * .62 - .04, -sin(a) * (.10 + .50 * math.sqrt(max(0, p[1])) * .85) - cos(a) * p[0]))
done("BUD")
turned("gold", 8, ((.001, -.42), (.20, -.36), (.34, -.16), (.34, .06), (.20, .34), (.07, .58), (.001, .78)), GLASS); done("DROP")
# ------------------------------------------------------------------ Sepal Shelter: one heavy sepal, 3.5 along its back (the drawing bends it); a carved spine and two side ribs, a rolled edge
petal("vein", "sepal", 3.5, lambda v: 1.02 * (.62 + .38 * sin(pi * min(1, v * 1.25))) * (1 - max(0, (v - .55) / .45) ** 1.7), .34, .17, 7, 6, .11, inner=.80, cf=lambda v: V(1.0, .90, .72), kind=METAL)
done("SEPAL")
# ------------------------------------------------------------------ Ribbon Glide: the roll of silk on its gold rod, and the gold lotus that weighs down the end of a ribbon
turned("silk", 10, ((.34, -.62), (.36, 0), (.34, .62)), u=(0, .5), v=(1, 0)); r = [V(cos(tau * k / 10) * .34, .62, -sin(tau * k / 10) * .34) for k in range(10)]; cap("roll", r, V(0, 1, 0)); cap("roll", [p * V(1, -1, 1) for p in r], V(0, -1, 0))
part = 1
for s in (1, -1): at = len(Q); turned("gold", 6, ((.06, .60), (.06, .72), (.13, .80), (.09, .92), (.001, 1.02)), METAL); s < 0 and moved(at, lambda p: p * V(1, -1, 1)); s < 0 and Q.__setitem__(slice(at, None), [([p[j] for j in (1, 0, 3, 2)], [t[j] for j in (1, 0, 3, 2)], c, pr, k) for p, t, c, pr, k in Q[at:]])
done("ROLL")
# ------------------------------------------------------------------ Glass Petal Fan: one petal of cut glass with a ridge and slanted edges, a gold foot; the gold lotus rivet with its handle
W = ((.055, 0), (.10, .22), (.235, .70), (.275, 1.15), (.20, 1.52), (.001, 1.86))
for s in (1, -1): loft([[V(u * w, y, s * d * (.055 + .03 * (y / 1.86 < .9)) * (w > .01)) for u, d in ((-1, 0), (-.5, .8), (0, 1), (.5, .8), (1, 0))] for w, y in W], "gold", lambda m, s=s: V(m[0] * .3, 0, s), GLASS)
part = 1
for s in (1, -1): loft([[V(u * w, y, s * d) for u, d in ((-1, .0), (0, .10), (1, .0))] for w, y in ((.07, -.02), (.125, .20), (.001, .42))], "gold", lambda m, s=s: V(0, 0, s), METAL)
done("FAN_PETAL")
for s in (1, -1):
    for k in range(6): a = tau * k / 6; o, q = V(cos(a), sin(a), 0), V(-sin(a), cos(a), 0); p = [V(0, 0, s * .16), o * .12 - q * .09 + V(0, 0, s * .14), o * .27 + V(0, 0, s * .09), o * .12 + q * .09 + V(0, 0, s * .14)]; p = p if (np.cross(p[2] - p[0], p[3] - p[1])[2] * s) > 0 else p[::-1]; quad(p, [uv("heart", .5 + x[0] * 1.6, .5 + x[1] * 1.6) for x in p], WHITE, METAL)
tube("gold", [(0, -.05, 0), (0, -.32, 0), (0, -.62, 0)], lambda k: .055 - .015 * k, 5, METAL); turned("silk", 5, ((.03, -1.05), (.085, -.92), (.045, -.60)), u=(0, .12)); done("RIVET")
# ------------------------------------------------------------------ Six Slow Feathers: a long wing feather with a real quill, a bent vane of two halves and down at its root
tube("gold", [(0, -.28, .0), (0, .3, .01), (0, 1.0, .0), (0, 1.62, -.01)], lambda k: .030 * (1 - .8 * k), 4, MATTE, V(1., .93, .8))
g = lambda s: [[V(u * s * w, y, .10 * w - .55 * (u * w) ** 2 / .27 + .012 * s) for u in (-1, -.5, 0, .5, 1)] for y, w in ((.14, .20), (.42, .25), (.80, .27), (1.18, .26), (1.48, .23), (1.72, .20))]
loft(g(1), "feather", lambda m: V(0, 0, 1), LEAF); loft([[p + V(0, .0, -.05) for p in r] for r in g(1)], "feather", lambda m: V(0, 0, -1), MATTE, lambda i, k: V(.95, .86, .88))
for s in (1, -1): loft([[V(u * .17, y, .05 + s * .05 * abs(u) + .02 * s) for u in (-1, 0, 1)] for y in (-.04, .22, .46)], "down", lambda m: V(0, 0, s), LEAF)
done("FEATHER")
# ------------------------------------------------------------------ Lily Pad Path: a pad with a raised rim and a notch, z up; a water lily, y up
N = 11; ang = [tau * (.045 + .91 * k / N) for k in range(N + 1)]; ring = lambda r, z: [V(cos(a) * r, sin(a) * r, z) for a in ang]; rows = [ring(.02, .0), ring(.58, .015), ring(.88, .03), ring(1.0, .17), ring(1.04, .15), ring(.98, -.06)]; at = len(Q)
for i in range(5):
    for k in range(N):
        p = [rows[i][k], rows[i][k + 1], rows[i + 1][k + 1], rows[i + 1][k]]; n = np.cross(p[2] - p[0], p[3] - p[1]); o = V(0, 0, 1) if i < 4 else V(p[0][0], p[0][1], -.1); p = p if n @ o > 0 else [p[j] for j in (1, 0, 3, 2)]; quad(p, [uv("pad", .5 + .49 * min(1, np.hypot(*(x[:2])) / 1.02) * unit(x[:2])[0], .5 + .49 * min(1, np.hypot(*(x[:2])) / 1.02) * unit(x[:2])[1]) for x in p], V(1.06, 1.0, .98) if i == 3 else WHITE * (.8 if i == 4 else 1))
done("PAD")
for n, r0, L, w, lean, turn, c in ((8, .10, .52, .15, .95, 0, .90), (7, .08, .46, .13, .62, .4, 1.), (5, .05, .36, .11, .30, .2, 1.)):
    for k in range(n): at = len(Q); leaf("lily", L, w, .55, -.10, 2, col=WHITE * c); a = tau * (k + turn) / n; moved(at, lambda p: V(cos(a) * (r0 + p[1] * sin(lean) - p[2] * cos(lean)) - sin(a) * p[0], .03 + p[1] * cos(lean) + p[2] * sin(lean), -sin(a) * (r0 + p[1] * sin(lean) - p[2] * cos(lean)) - cos(a) * p[0]))
turned("heart", 6, ((.09, .04), (.08, .17), (.001, .20)), GLOW + 0 if False else MATTE); done("LILY")
# ------------------------------------------------------------------ Rosy Horizon: the long lens of dawn sky (lies along y), its golden lid edge, the sun, a small lit cloud. The drawing opens it along x
H = 15.; E = [i / 12 for i in range(13)]; half = lambda e: math.sin(pi * e) ** .75; at = len(Q)
prof = [(cos(a) * (.38 if abs(cos(a)) > .01 else 0), sin(a)) for a in [-pi / 2 + pi * k / 4 for k in range(5)]]
for s in (1, -1): loft([[V(y * half(e), H * e, s * x * half(e)) for x, y in prof] for e in E], "sky", lambda m, s=s: V(m[0] * .3, 0, s), MATTE); 
Q[at:] = [(p, [uv("sky", (x[1] / H * 1.9) % 1.0001 if False else x[1] / H, min(1, max(0, .5 - .5 * x[0] / max(.05, half(min(1, max(0, x[1] / H))))))) for x in p], c, pr, k) for p, t, c, pr, k in Q[at:]]; done("SKY")
g = [[V(half(e) + d * (.35 + .65 * half(e)) * b, H * (e * 1.04 - .02), z * (.30 + .70 * half(e))) for b, z in ((-.02, .10), (.16, .16), (.34, 0), (.16, -.16), (-.02, -.10))] for e in E for d in (1,)]; loft(g, "gold", lambda m: V(m[0] - half(min(1, max(0, m[1] / H))) - .03, 0, m[2] * 3), METAL); done("LID")
turned("sun", 14, ((.001, -1), (.60, -.80), (.95, -.31), (.95, .31), (.60, .80), (.001, 1)), v=(1, 0)); done("SUN")
# the cloud: balls joined by a remesh, cut down to a few dozen faces, flat underneath
bpy.ops.wm.read_factory_settings(use_empty=True)
for x, z, r, y in ((0, .20, .34, 0), (.36, .13, .25, .03), (-.38, .12, .26, -.02), (.68, .05, .16, 0), (-.70, .04, .15, .02), (.12, .10, .24, .10)): bpy.ops.mesh.primitive_ico_sphere_add(subdivisions=2, radius=r, location=(x, y, z)); bpy.context.object.scale = (1, .75, .85)
bpy.ops.object.select_all(action="SELECT"); bpy.context.view_layer.objects.active = bpy.context.object; bpy.ops.object.join(); ob = bpy.context.object; bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
for kind, kw in (("REMESH", dict(mode="VOXEL", voxel_size=.05)), ("DECIMATE", dict(ratio=.045))): md = ob.modifiers.new(kind, kind); [setattr(md, k, v) for k, v in kw.items()]; bpy.ops.object.modifier_apply(modifier=md.name)
bpy.ops.object.mode_set(mode="EDIT"); bpy.ops.mesh.select_all(action="SELECT"); bpy.ops.mesh.tris_convert_to_quads(face_threshold=1.2, shape_threshold=1.6); bpy.ops.object.mode_set(mode="OBJECT"); hi = max(v.co.z for v in ob.data.vertices)
for f in ob.data.polygons:
    p = [ob.data.vertices[i].co for i in f.vertices]; p = [V(q.x, max(-.06, q.z), -q.y) for q in p]; p = p + [p[-1]] if len(p) == 3 else p; quad(p, [uv("cloud", (x[0] + .9) / 1.8, 1 - (x[1] + .06) / (hi + .06)) for x in p])
done("CLOUD")
# ------------------------------------------------------------------ Undertow of Roots: three links of lotus root with rings, hair roots at every joint and a cut end with nine holes; a big rose petal
R = []
for link in range(4): R += [(.17, link * 1.2 + .0), (.29, link * 1.2 + .22), (.34, link * 1.2 + .60), (.29, link * 1.2 + .98)]
R = [(r * (1.0 - .10 * y / 4.8), y) for r, y in R[1:]]; n = 7
loft([[V(cos(tau * k / n) * r, y, -sin(tau * k / n) * r) for k in range(n + 1)] for r, y in R], "root", lambda m: V(m[0], .3 * ((m[1] % 1.2) - .6), m[2]), us=lambda k: k / n, v=(1, 0)); Q[:] = [(p, [uv("root", (t[0] - AT["root"][0]) / 32, 1 - ((sum(x[1] for x in p) / 4 + 0 * p[j][1]) % 0 if False else min(1, max(0, p[j][1] / 4.8)))) for j, t in enumerate(ts)], c, pr, k) for p, ts, c, pr, k in Q]
top = [V(cos(tau * k / n) * R[-1][0], R[-1][1], -sin(tau * k / n) * R[-1][0]) for k in range(n)]; quad_ = len(Q)
for k in (0, 2, 4): p = [V(0, R[-1][1] + .02, 0), top[k], top[k + 1], top[(k + 2) % n]]; p = p if np.cross(p[2] - p[0], p[3] - p[1])[1] > 0 else p[::-1]; quad(p, [uv("cut", .5 + .48 * x[0] / R[-1][0], .5 + .48 * x[2] / R[-1][0]) for x in p], WHITE)
p = [V(0, R[-1][1] + .02, 0), top[6], top[0], top[0]]; p = p if np.cross(p[2] - p[0], p[3] - p[1])[1] > 0 else p[::-1]; quad(p, [uv("cut", .5 + .48 * x[0] / R[-1][0], .5 + .48 * x[2] / R[-1][0]) for x in p])
for link in (1, 2, 3):
    for k in range(4): a = tau * (k + .3 * link) / 4; o, y = V(cos(a), 0, -sin(a)), link * 1.2; quad([o * .10 + V(0, y - .03, 0), o * .10 + V(0, y + .03, 0), o * .44 + V(0, y - .10, 0), o * .44 + V(0, y - .11, 0)], [uv("root", .8, .3)] * 4, V(.72, .56, .48), LEAF)
done("ROOT")
petal("petal", "bud", 2.6, lambda v: .82 * math.sqrt(max(0, sin(pi * min(1, v * .84 + .16)))), .38, .13, 6, 4, .05, inner=.94); done("PETAL")
# ------------------------------------------------------------------ Morning Bell: mouth at y 0, eight petals of rose glass between gold ribs, a scalloped gold lip, a crown of gold sepals, the hook; part 1 = gold, part 2 = the clapper
rows = ((1.62, .0), (1.22, .34), (1.02, .92), (.90, 1.50), (.66, 2.0), (.24, 2.32)); n = 16; dip = lambda a, y: -.34 * (abs(cos(4 * a)) ** 1.5) * max(0, 1 - y / .5); wave = lambda a, y, r: r * (1 + .05 * cos(8 * a) * (1 if y > .3 else 1.6))
pt = lambda k, r, y, more=0: V(cos(tau * k / n) * (wave(tau * k / n, y, r) + more), y + (-.36 * (1 - k % 2) if y < .01 else 0), -sin(tau * k / n) * (wave(tau * k / n, y, r) + more))
loft([[pt(k, r, y) for k in range(n + 1)] for r, y in rows], "petal", lambda m: V(m[0], .3, m[2]), GLASS)
part = 1
for k in range(1, n, 2):
    for (r0, y0), (r1, y1) in zip(rows, rows[1:]):
        a = tau * k / n; q = V(-sin(a), 0, -cos(a)); A, B = pt(k, r0, y0, .035), pt(k, r1, y1, .035); w0, w1 = .045 + .03 * r0, .045 + .03 * r1; p = [A - q * w0, A + q * w0, B + q * w1, B - q * w1]; p = p if np.cross(p[2] - p[0], p[3] - p[1]) @ V(cos(a), .2, -sin(a)) > 0 else [p[j] for j in (1, 0, 3, 2)]; quad(p, [uv("gold", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], WHITE, METAL)
for k in range(n):
    A, B = pt(k, *rows[0], .03), pt(k + 1, *rows[0], .03)
    for d0, d1, o0, o1 in ((-.10, .07, 0, 0), ):
        for s in (1, -1): p = [A + V(0, d0, 0), B + V(0, d0, 0), B + V(0, d1, 0), A + V(0, d1, 0)]; nn = np.cross(p[2] - p[0], p[3] - p[1]); p = p if (nn @ V(A[0], 0, A[2])) * s > 0 else [p[j] for j in (1, 0, 3, 2)]; quad(p, [uv("gold", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], WHITE * (1 if s > 0 else .8), METAL)
turned("gold", 12, ((.95, 1.42), (1.00, 1.50), (.93, 1.60)), METAL, us=lambda k: k % 2)
for k in range(6): at = len(Q); leaf("sepal", 1.05, .30, -.25, .0, 2, METAL); a = tau * k / 6; moved(at, lambda p: V(cos(a) * (.10 + p[1] * .80 + p[2]) - sin(a) * p[0], 2.52 - p[1] ** 1.6 * .62, -sin(a) * (.10 + p[1] * .80 + p[2]) - cos(a) * p[0])); Q[at:] = [([p[j] for j in (0, 1, 2, 3)] if np.cross(p[2] - p[0], p[3] - p[1])[1] > 0 else [p[j] for j in (1, 0, 3, 2)], t, c, pr, MATTE) for p, t, c, pr, _ in Q[at:]]
turned("gold", 6, ((.20, 2.38), (.15, 2.60), (.10, 2.74)), METAL); tube("gold", [(.0, 2.70, 0), (.17, 2.84, 0), (.20, 3.02, 0), (.0, 3.18, 0), (-.18, 3.04, 0), (-.13, 2.88, 0)], lambda k: .055 - .02 * k, 4, METAL)
part = 2; tube("gold", [(0, 2.2, 0), (0, .55, 0)], lambda k: .04, 4, METAL); turned("gold", 8, ((.001, -.12), (.22, .02), (.27, .26), (.14, .52), (.001, .62)), METAL); done("BELL")
for a, l, d in ((0, .95, .22), (2.2, .75, .30), (4.1, .85, .26)):
    at = len(Q); g = [[V(u * w, l * v, d * v * v) for u in (-1, 1)] for v, w in ((0, .055), (.5, .045), (1, .004))]; loft(g, "blade", lambda m: V(0, 0, 1), LEAF); moved(at, lambda p: V(cos(a) * (p[2] + .05) - sin(a) * p[0], p[1], -sin(a) * (p[2] + .05) - cos(a) * p[0]))
done("GRASS")
leaf("leaf", 1., .40, .35, .30, 3); done("LEAFLET")
# ------------------------------------------------------------------ Quiet Pond: a round stone, a clump of reeds with two cattails, a koi (nose at the end of y, back = z) that the drawing bends as it swims
rng = np.random.default_rng(5); rr = [[(1 + .20 * (rng.random() - .5)) for _ in range(7)] for _ in range(4)]; g = [[V(cos(tau * k / 7) * r * rr[i][k % 7], y, -sin(tau * k / 7) * r * .78 * rr[i][k % 7]) for k in range(8)] for i, (r, y) in enumerate(((.50, -.10), (.54, .14), (.42, .34), (.17, .42)))]; loft(g, "stone", V(0, .1, 0)); cap("stone", g[-1][:7], V(0, 1, 0)); done("STONE")
for x, z, h, l in ((.05, .02, 2.1, .16), (-.16, .10, 1.65, -.14)): tube("reed", [(x, 0, z), (x + l * .4, h * .6, z), (x + l, h, z)], lambda k: .028, 3); at = len(Q); turned("cattail", 6, ((.03, 0), (.085, .06), (.085, .38), (.02, .46))); moved(at, lambda p: p + V(x + l, h - .10, z)); tube("reed", [(x + l, h + .34, z), (x + l * 1.1, h + .62, z)], lambda k: .014, 3)
for a, h, d in ((.4, 1.7, .5), (1.9, 1.35, .6), (3.2, 1.8, .42), (4.6, 1.45, .62), (5.6, 1.1, .5)): at = len(Q); g = [[V(u * w, h * v, d * v * v) for u in (-1, 1)] for v, w in ((0, .05), (.45, .06), (.8, .04), (1, .004))]; loft(g, "blade", lambda m: V(0, 0, 1), LEAF); moved(at, lambda p: V(cos(a) * (p[2] + .06) - sin(a) * p[0], p[1], -sin(a) * (p[2] + .06) - cos(a) * p[0]))
done("REEDS")
body = ((.035, 0), (.075, .16), (.145, .42), (.205, .78), (.215, 1.05), (.17, 1.30), (.10, 1.46), (.001, 1.54)); g = [[V(cos(tau * k / 8 + pi / 8) * r * .86, y, sin(tau * k / 8 + pi / 8) * r * 1.05) for k in range(9)] for r, y in body]; loft(g, "koi", lambda m: V(m[0], 0, m[2]), us=lambda k: ((k + .5) / 8 + .25) % 1.0001 if False else abs(((k + .5) / 8 + .25) % 1), v=(1, 0))
Q[:] = [(p, [uv("koi", (math.atan2(x[2], x[0]) / tau + .25) % 1 if np.hypot(x[0], x[2]) > .02 else .5, 1 - x[1] / 1.54) for x in p], c, pr, k) for p, t, c, pr, k in Q]
for i, (p, t, c, pr, k) in enumerate(Q):      # the seam under the belly
    us = [q[0] for q in t]
    if max(us) - min(us) > 20: Q[i] = (p, [(q[0] if q[0] > AT["koi"][0] + 20 else AT["koi"][0] + 39.6, q[1]) for q in t], c, pr, k)
for s in (1, -1): quad([V(0, .05, .0), V(0, -.14, s * .03), V(s * .10, -.50, s * .30), V(s * .02, -.16, s * .02)], [uv("fin", .5, 1), uv("fin", .2, .8), uv("fin", 0, .05), uv("fin", .9, .3)], WHITE, LEAF); quad([V(0, .05, 0), V(s * .04, -.10, 0), V(s * .30, -.46, 0), V(s * .05, -.22, 0)], [uv("fin", .5, 1), uv("fin", .2, .8), uv("fin", 0, .05), uv("fin", .9, .3)], WHITE, LEAF)
quad([V(0, .55, .19), V(0, 1.05, .22), V(0, .92, .40), V(0, .48, .33)], [uv("fin", 0, 1), uv("fin", 1, 1), uv("fin", .9, .15), uv("fin", 0, .15)], WHITE, LEAF)
for s in (1, -1): quad([V(s * .16, 1.02, -.06), V(s * .17, 1.16, -.05), V(s * .44, .98, -.12), V(s * .36, .76, -.13)], [uv("fin", 0, 1), uv("fin", 1, 1), uv("fin", 1, .15), uv("fin", 0, .15)], WHITE, LEAF)
done("KOI")
# ------------------------------------------------------------------ The Hour Before Sunrise: black shapes with a little moonlight on their edges: a willow, a pavilion, a stone lantern (part 1 = its light)
tube("dark", [(0, -.2, 0), (.10, 1.0, .05), (-.15, 2.2, 0), (.10, 3.4, .1), (.5, 4.5, 0)], lambda k: .42 * (1 - .62 * k), 6)
for a, l, h in ((.4, 1.9, 5.3), (1.8, 1.7, 5.7), (3.0, 2.0, 5.2), (4.3, 1.8, 5.6), (5.4, 1.6, 5.0)): d = V(cos(a), 0, -sin(a)); tube("dark", [V(.1, 3.2, .1), V(.1, 4.4, .1) + d * .7, V(0, h, 0) + d * l], lambda k: .17 * (1 - .8 * k), 3)
for k in range(13):
    a = tau * k / 13 + .2 * sin(k * 5); r = 2.2 + .55 * sin(k * 3.1); top = 5.35 + .35 * cos(k * 2.3); d, q = V(cos(a), 0, -sin(a)), V(-sin(a), 0, -cos(a)); w = .82; g = [[d * (r * f) + q * (u * w * g_) + V(0, y, 0) for u in (-1, 1)] for f, y, g_ in ((.30, top + .25, .5), (.85, top - .05, 1.), (1.12, top - 1.7, 1.), (1.08, top - 3.6 - .5 * sin(k * 1.7), .8))]; loft(g, "willow", lambda m: d, LEAF, v=(0, .98))
done("WILLOW")
hexa = lambda r, y, n=6, t=0.: [V(cos(tau * (k + t) / n) * r, y, -sin(tau * (k + t) / n) * r) for k in range(n + 1)]
loft([hexa(2.0, -.3), hexa(2.0, .35), hexa(1.75, .36)], "roof", V(0, -.5, 0)); quad([V(-1.5, .37, -1.3), V(-1.5, .37, 1.3), V(1.5, .37, 1.3), V(1.5, .37, -1.3)], [uv("dark", *x) for x in ((0, 0), (1, 0), (1, 1), (0, 1))])
for k in range(6): p = hexa(1.55, 0)[k]; tube("dark", [p + V(0, .3, 0), p + V(0, 3.0, 0)], lambda k: .11, 4); a, b = hexa(1.55, .95)[k], hexa(1.55, .95)[k + 1]; k != 4 and quad([a, b, b + V(0, .14, 0), a + V(0, .14, 0)], [uv("roof", *x) for x in ((0, 1), (1, 1), (1, .9), (0, .9))], WHITE, LEAF)
for y, r, h in ((2.9, 2.65, 1.0), (4.15, 1.65, 1.0)): up = lambda R_, Y, lift: [p + V(0, lift, 0) for p in hexa(R_, Y)]; loft([up(r * .93, y - .10, .22), up(r, y, .22), up(r * .62, y + h * .28, 0), up(r * .34, y + h * .85, 0)], "roof", lambda m: V(m[0], 1.2, m[2]), v=(1, 0), us=lambda k: k / 6)
loft([hexa(.62, 3.7), hexa(.62, 4.2)], "lamp", V(0, 4, 0), MATTE, lambda i, k: V(.55, .50, .55)); turned("dark", 6, ((.30, 4.95), (.12, 5.15), (.20, 5.35), (.001, 5.9))); done("PAVILION")
sq = lambda r, y, n=4, t=.5: hexa(r, y, n, t)
loft([sq(.42, -.1), sq(.42, .12), sq(.26, .22), sq(.13, .32), sq(.13, .82), sq(.36, .95), sq(.36, 1.06)], "roof", lambda m: V(m[0], .15, m[2]), us=lambda k: k / 4); loft([sq(.60, 1.62), sq(.66, 1.60), sq(.34, 1.84), sq(.12, 2.0)], "roof", lambda m: V(m[0], .8, m[2]), us=lambda k: k / 4); turned("dark", 4, ((.12, 1.98), (.15, 2.10), (.001, 2.30)))
for k in range(4): p = sq(.30, 1.05)[k]; tube("dark", [p, p + V(0, .60, 0)], lambda k: .05, 3)
part = 1; loft([sq(.25, 1.06), sq(.25, 1.62)], "lamp", V(0, 1.3, 0), GLOW, us=lambda k: k % 2); done("LANTERN")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("gracea kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[6]); nt.links.new(at.outputs["Color"], mx.inputs[7]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"])
golden = [unit(V(cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
for m_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] not in (LEAF, GLASS)]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; out = []
    for p, t_, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []; far = .5
        for x, col in zip(p, c):
            if tree is None or kind in (LEAF, GLASS, GLOW) or name in ("SKY", "SUN", "PAVILION", "WILLOW"): shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .012; hit = 0
            for g_ in golden: h = tree.ray_cast(Vector(at_), Vector(t * g_[0] + b * g_[1] + n * g_[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, .55, min(1, 1.5 * hit / len(golden))))
        out.append((p, t_, shade, prt, kind))
    MODELS[name] = out; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 6 * m_; print(name, len(out), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "gracea_kit.blend"))
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the first eleven attacks of Grace of the First Dawn, modelled in Blender: docs/owner/art/follower_rework/grace_of_the_first_dawn/kit/gracea_kit.py writes this file. Drawn by GraceAMoves. */", "final class GraceAModels {", "    private GraceAModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
