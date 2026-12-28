"""Models the solid things of the World-Tree Guardian's second eleven attacks in Blender, unwraps them on magic_kit_treeb.png, bakes the soft shade of joints into the corners' colours, saves treeb_kit.blend beside this file and writes TreeBModels.java.
  <python with bpy> treeb_kit.py <TreeBModels.java to write> <magic_kit_treeb.png>
Blocks. What grows has its foot at y 0 and grows along y; faces and fronts look along +z. Kinds: MATTE, METAL, GLASS, GLOW, LEAF (a cut-out seen from both sides, it sways)."""
import base64, gzip, math, os, struct, sys
import bpy, bmesh, numpy as np
from mathutils import Vector, noise
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); from treeb_paint import AT
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); mix = lambda a, b, k: a + (b - a) * k; tau, pi = 2 * math.pi, math.pi; sin, cos = math.sin, math.cos
MATTE, METAL, GLASS, GLOW, LEAF = range(5); WHITE = V(1, 1, 1); Q = []; MODELS = {}; part = 0; UP = V(0, 1, 0)
def uv(n, u, v): x, y, w, h = AT[n]; return x + .6 + (w - 1.2) * min(1, max(0, u)), y + .6 + (h - 1.2) * min(1, max(0, v))
def quad(p, t, col=WHITE, kind=MATTE, pr=None):
    c = [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col]; Q.append(([V(x) for x in p], t, c, part if pr is None else pr, kind))
def out_(p, t, c, o):
    if np.cross(p[2] - p[0], p[3] - p[1]) @ o < 0: return [[x[j] for j in (1, 0, 3, 2)] for x in (p, t, c)]
    return p, t, c
def loft(g, cell, out, kind=MATTE, col=None, us=None, vs=None):
    """faces over a grid of points, row by row; out = a point inside, or a function that says where outside is; us(k), vs(i) = the place in the picture"""
    R, N = len(g) - 1, len(g[0]) - 1; col = col or (lambda i, k: WHITE); us = us or (lambda k: k / N); vs = vs or (lambda i: 1 - i / R)
    for i in range(R):
        for k in range(N):
            p = [g[i][k], g[i][k + 1], g[i + 1][k + 1], g[i + 1][k]]; n = np.cross(p[2] - p[0], p[3] - p[1])
            if np.linalg.norm(n) < 1e-7: continue
            t = [uv(cell, us(b), vs(a)) for a, b in ((i, k), (i, k + 1), (i + 1, k + 1), (i + 1, k))]; c = [V(col(a, b)) for a, b in ((i, k), (i, k + 1), (i + 1, k + 1), (i + 1, k))]; m = sum(p) / 4; quad(*out_(p, t, c, out(m) if callable(out) else m - out), kind)
def done(name):
    global part
    MODELS[name] = list(Q); Q.clear(); part = 0
def moved(at, f, flip=False):
    for i in range(at, len(Q)):
        p, t, c, pr, k = Q[i]; p = [V(f(x)) for x in p]; o = (1, 0, 3, 2) if flip else (0, 1, 2, 3); Q[i] = ([p[j] for j in o], [t[j] for j in o], [c[j] for j in o], pr, k)
def spun(a, at=(0, 0, 0)): s, c, d = sin(a), cos(a), V(at); return lambda p: V(p[0] * c + p[2] * s, p[1], p[2] * c - p[0] * s) + d
def tri(x): x = x % 2; return x if x <= 1 else 2 - x
def tube(cell, pts, rad, n, kind=MATTE, col=None, us=None, vs=None, shape=lambda a, k: 1., cut=None, start=None, jag=0.):
    """a grown body along the points; rad(0..1) = its radius, shape(angle, 0..1) = ridges, cut = picture on its last end, start = on its first, jag = splinters at the ends"""
    pts = [V(p) for p in pts]; R = len(pts) - 1; T = [unit(pts[min(i + 1, R)] - pts[max(i - 1, 0)]) for i in range(R + 1)]; a = unit(np.cross(T[0], V(.13, .1, 1))); g = []
    for i, p in enumerate(pts): a = unit(a - T[i] * (a @ T[i])); b = np.cross(T[i], a); r = rad(i / R); g.append([p + (a * cos(tau * k / n) + b * sin(tau * k / n)) * r * shape(tau * (k % n) / n, i / R) + T[i] * (jag * r * (.9 if k % 2 else -.5) * (1 if i == R else -1) if jag and i in (0, R) and (i == R and cut or i == 0 and start) else 0) for k in range(n + 1)])
    axis = lambda m: m - min((pts[i] + (pts[i + 1] - pts[i]) * q for i in range(R) for q in (0, .5, 1)), key=lambda c: np.linalg.norm(m - c))
    loft(g, cell, axis, kind, col, us, vs)
    for pic, ring, o in ((cut, g[-1], T[-1]), (start, g[0], -T[0])):
        if pic: cap(pic, ring[:-1], o, deep=jag * .6)
def cap(cell, ring, up, col=WHITE, kind=MATTE, deep=0.):
    n = len(ring); mid = sum(ring) / n; r = max(np.linalg.norm(p - mid) for p in ring); mid = mid - up * deep * r; a = unit(np.cross(up, V(.3, .2, .93))); b = np.cross(up, a); T = lambda p: uv(cell, .5 + .5 * ((p - mid) @ a) / r, .5 + .5 * ((p - mid) @ b) / r)
    for k in range(0, n, 2): p = [mid, ring[k], ring[(k + 1) % n], ring[(k + 2) % n]]; quad(*out_(p, [T(x) for x in p], [V(col)] * 4, up), kind)
def turned(cell, n, rows, kind=MATTE, col=None, us=None, vs=None, shape=lambda a, y: 1., at=(0, 0, 0)):
    """a body turned round y through (radius, height) rows"""
    d = V(at); loft([[d + V(cos(tau * k / n) * r * shape(tau * (k % n) / n, y), y, -sin(tau * k / n) * r * shape(tau * (k % n) / n, y)) for k in range(n + 1)] for r, y in rows], cell, lambda m: (m - d) * V(1, .0, 1) + V(0, .5 * (m[1] - d[1] - (rows[0][1] + rows[-1][1]) / 2), 0), kind, col, us, vs)
def card(cell, mid, right, up, col=WHITE): m, r, u = V(mid), V(right), V(up); quad([m - r - u, m + r - u, m + r + u, m - r + u], [uv(cell, *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], col, LEAF)
def clump(at, r, flat=.72, cell="dense", n=5, seed=0, cards=3, ragged="leaves", tone=1.):
    """a round heap of leaves, lighter on top, with loose leaves standing out of its outline"""
    at = V(at); w = lambda k, i: 1 + .30 * (noise.noise(Vector((seed * 7.7 + 1.3 * cos(tau * k / n), i * 1.9, 1.3 * sin(tau * k / n)))))
    rows = [(.10, 1.0, 1.16), (.72, .62, 1.12), (1., -.04, .92), (.66, -.62, .66), (.06, -.80, .56)]; turn = seed * 1.1; g = [[at + V(cos(tau * k / n + turn + i * .6) * q * w(k % n, i), y * flat * w(k % n, i + 5), -sin(tau * k / n + turn + i * .6) * q * w(k % n, i)) * r for k in range(n + 1)] for i, (q, y, _) in enumerate(rows)]
    loft(g, cell, at, MATTE, lambda i, k: WHITE * min(1.2, rows[i][2]) * tone, lambda k: tri(k * .8), lambda i: tri(i * .7 + .1))
    for j in range(cards): a = turn + tau * (j + .4) / cards; d, s = V(cos(a), 0, -sin(a)), V(-sin(a), 0, -cos(a)); card(ragged, at + d * r * .72 + V(0, (.18 if j % 2 else -.20) * r, 0), (s * .8 + d * .55) * r * .82, (UP * .62 + d * .35) * r * .95, WHITE * tone * (1.02 if j % 2 else .84))
def organic(cell, make, faces, scale=1., seed=1., rough=.10, flat=None, size=.09, col=None, dark=.75, top=None):
    """Blender's own shapes joined by a remesh, crumpled, cut down to a few faces"""
    bpy.ops.wm.read_factory_settings(use_empty=True); make(); bpy.ops.object.select_all(action="SELECT"); bpy.context.view_layer.objects.active = bpy.context.selected_objects[0]; len(bpy.context.selected_objects) > 1 and bpy.ops.object.join(); ob = bpy.context.object; bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
    md = ob.modifiers.new("r", "REMESH"); md.mode = "VOXEL"; md.voxel_size = size; bpy.ops.object.modifier_apply(modifier="r")
    for v in ob.data.vertices: q = v.co * 1.7 + Vector((seed, seed * 2, 3)); v.co += v.co.normalized() * rough * (noise.noise(q) + .5 * noise.noise(q * 2.3))
    md = ob.modifiers.new("d", "DECIMATE"); md.ratio = min(1, faces * 1.9 / len(ob.data.polygons) / 2); bpy.ops.object.modifier_apply(modifier="d"); bpy.ops.object.mode_set(mode="EDIT"); bpy.ops.mesh.select_all(action="SELECT"); bpy.ops.mesh.tris_convert_to_quads(face_threshold=1.1, shape_threshold=1.5); bpy.ops.object.mode_set(mode="OBJECT")
    P = [V(v.co.x, v.co.z, -v.co.y) * scale for v in ob.data.vertices]; lo, hi = min(p[1] for p in P), max(p[1] for p in P); wide = max(np.hypot(p[0], p[2]) for p in P)
    for f in ob.data.polygons:
        p = [P[i] for i in f.vertices]; p = p + [p[-1]] if len(p) == 3 else p; n = unit(np.cross(p[2] - p[0], p[3] - p[1])); a = np.argmax(np.abs(n)); X = lambda q: q[2 if a == 0 else 0]; Y = lambda q: q[2 if a == 1 else 1]; pic = top if top and n[1] > .62 else cell; quad(p, [uv(pic, .5 + .46 * X(q) / wide, .5 - .46 * (Y(q) if a == 1 else Y(q) - (lo + hi) / 2) / max(wide, .01)) for q in p], [(col(q) if col else WHITE) * mix(dark, 1.06, (q[1] - lo) / (hi - lo)) for q in p])
def ball(at, r, s=(1, 1, 1), sub=2): bpy.ops.mesh.primitive_ico_sphere_add(subdivisions=sub, radius=r, location=(at[0], -at[2], at[1])); bpy.context.object.scale = (s[0], s[2], s[1])
def cube(at, half, rot=0.): bpy.ops.mesh.primitive_cube_add(size=2, location=(at[0], -at[2], at[1]), rotation=(0, 0, rot)); bpy.context.object.scale = (half[0], half[2], half[1])
def curve(*p, n=6):
    """a smooth way through the points"""
    p = [V(x) for x in p]; p = [2 * p[0] - p[1], *p, 2 * p[-1] - p[-2]]; o = []; S = len(p) - 3
    for i in range(n + 1): x = i / n * S; j = min(S - 1, int(x)); f = x - j; a, b, c, d = p[j:j + 4]; o.append(.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f ** 3))
    return o
ridge = lambda m, d, s=0.: lambda a, k: 1 + d * cos(m * a + s + 2.2 * k)
V4 = lambda i: tri(i / 3.)
def fork(way, r0, r1=.05, n=4, rows=3, cell="bark"): tube(cell, curve(*way, n=rows), lambda k: mix(r0, r1, k), n, us=lambda k: .5 * tri(k / n * 2), vs=lambda i: tri(i / 2))

# ================================================================== Grove Without Axes: five old trees, an axe, the moss that takes it, a fern
def oak():
    tube("bark", curve((0, -.4, 0), (0, .5, 0), (.1, 1.5, 0), (0, 2.7, 0), n=4), lambda k: (1.75, 1.18, 1.0, .98, .95)[round(k * 4)], 9, shape=ridge(4, .13), vs=V4)
    for s, z in ((1, .3), (-1, -.3)): tube("bark", curve((s * .35, 2.2, 0), (s * .9, 3.6, z), (s * 1.3, 5.0, z * 2), (s * 2.3, 6.6, z), n=4), lambda k: .72 * (1 - .72 * k), 6, shape=ridge(3, .10), vs=V4); fork([(s * 1.0, 4.0, z), (s * 2.1, 4.8, z * 3), (s * 3.1, 5.6, z * 4)], .30); fork([(s * 1.2, 4.9, z), (s * .5, 6.2, -z * 2), (s * .4, 7.2, -z * 3)], .28)
    for i, (x, y, z, r) in enumerate(((2.5, 7.1, .3, 1.75), (-2.5, 7.3, -.3, 1.8), (3.6, 5.9, 1.1, 1.25), (-3.5, 6.0, -1.2, 1.3), (.1, 8.3, .1, 1.85))): clump((x, y, z), r, seed=i)
oak(); done("OAK")
tube("bark", curve((-.6, -.4, 0), (-.7, .6, 0), (-1.0, 2.2, .1), (-.2, 4.0, 0), (1.3, 5.4, -.1), n=6), lambda k: (1.35, .92, .80, .74, .62, .50, .36)[round(k * 6)], 7, shape=ridge(3, .12), vs=V4)
for a, l, h in ((.3, 1.9, 6.3), (1.7, 1.5, 6.6), (2.9, 2.4, 5.9), (4.2, 1.7, 6.5)): fork([(.7, 4.8, 0), (.9 + cos(a) * l * .5, 5.9, -sin(a) * l * .5), (.8 + cos(a) * l, h, -sin(a) * l)], .26)
for i, (x, y, z, r) in enumerate(((.8, 7.0, 0, 1.7), (-.9, 6.3, .7, 1.05), (2.5, 6.4, -.5, 1.15))): clump((x, y, z), r, .55, seed=i + 9, cards=0, tone=1.05)
for k in range(11):
    a = tau * k / 11 + .2 * sin(k * 5); r = 2.5 + .45 * sin(k * 3.1); y = 6.75 + .3 * cos(k * 2.3); d, q, o = V(cos(a), 0, -sin(a)), V(-sin(a), 0, -cos(a)), V(.8, 0, 0); loft([[o + d * r * f + q * u * w + V(0, y + h, 0) for u in (-1, 1)] for f, h, w in ((.45, .45, .5), (1.0, 0, .95), (1.16, -2.0, .98), (1.10, -4.1 - .7 * sin(k * 1.7), .85))], "willow", lambda m: d, LEAF, lambda i, k: WHITE * (1.12, 1.1, .98, .9)[i], vs=lambda i: (0, .1, .55, 1)[i])
done("WILLOW")
# the hollow trunk with its face
n = 12; prof = ((2.35, -.4), (1.85, .5), (1.62, 1.7), (1.58, 2.9), (1.62, 4.1), (1.72, 5.0)); ring = lambda r, y, j=0: [V(sin(tau * k / n + pi / n) * r * (1 + .07 * cos(5 * tau * k / n)), y + j * (.75 * sin(k * 2.4) + .3 * cos(k * 4.1)), cos(tau * k / n + pi / n) * r * (1 + .07 * cos(5 * tau * k / n))) for k in range(n + 1)]; g = [ring(r, y) for r, y in prof] + [ring(1.62, 5.9, 1)]
front = lambda k: k % n in (10, 11, 0)
for i in range(6):
    for k in range(n):
        if front(k) and i in (2, 3): continue
        p = [g[i][k], g[i][k + 1], g[i + 1][k + 1], g[i + 1][k]]; quad(*out_(p, [uv("bark", tri(a / 6 * 2 if False else a / 6), tri(b / 2.)) for b, a in ((i, k), (i, k + 1), (i + 1, k + 1), (i + 1, k))], [WHITE] * 4, sum(p) / 4 * V(1, 0, 1)))
F = [[mix(g[2 + (j > 2)][k % n], g[3 + (j > 2)][k % n], (j % 3) / 3 if j < 6 else 1) for k in (10, 11, 12, 13)] for j in range(7)]; F[6] = [g[4][k % n] for k in (10, 11, 12, 13)]
D = [[0, 0, 0, 0], [0, -.10, -.10, 0], [0, -.42, -.42, 0], [0, .05, .05, 0], [0, .34, .34, 0], [0, .30, .30, 0], [0, .05, .05, 0]]; F = [[p + V(0, 0, D[j][k]) for k, p in enumerate(r)] for j, r in enumerate(F)]; loft(F, "face", lambda m: V(0, 0, 1))
inside = [[p * V(.82, 1, .82) for p in ring(1.62, 5.9, 1)], [p * V(.7, 1, .7) for p in ring(1.6, 4.2)]]; loft(inside, "dark", lambda m: -m * V(1, 0, 1)); cap("dark", inside[1][:-1], UP)
for s in (1, -1): tube("bark", curve((s * .05, 4.02, 1.84), (s * .70, 4.22, 1.80), (s * 1.18, 4.55, 1.38), n=3), lambda k: .24 * (1 - .35 * k), 5, col=lambda i, k: V(1.15, 1.1, 1.0), us=lambda k: .4 * tri(k / 2.5))      # the brows
tube("bark", curve((1.3, 4.6, 0), (2.4, 5.6, .2), (2.8, 6.9, .1), n=3), lambda k: .42 * (1 - .7 * k), 5, vs=V4); tube("bark", curve((-1.3, 4.9, -.2), (-2.0, 6.2, -.3), (-3.1, 7.0, -.2), n=3), lambda k: .40 * (1 - .7 * k), 5, vs=V4)
for i, (x, y, z, r) in enumerate(((2.9, 7.4, .1, 1.45), (-3.2, 7.4, -.2, 1.35), (-.3, 7.2, -.9, 1.25))): clump((x, y, z), r, seed=i + 3)
for a, y, r in ((1.9, 2.1, .55), (2.2, 2.8, .42), (4.4, 1.5, .5)): at = V(sin(a) * 1.62, y, cos(a) * 1.62); d = V(sin(a), 0, cos(a)); s = V(cos(a), 0, -sin(a)); R_ = [at + d * r * sin(b) * 1.1 + s * r * cos(b) for b in (0, pi / 3, 2 * pi / 3, pi)]; quad([R_[0], R_[1], R_[2], R_[3]], [uv("cap", *x) for x in ((0, 1), (.2, 0), (.8, 0), (1, 1))], WHITE, LEAF); loft([[x - V(0, .16, 0) for x in R_], R_], "stalk", at - d)
done("HOLLOW")
for x, l, s in ((-.45, -.9, 0), (.5, 1.0, 5)):
    z = .25 * (1 if x < 0 else -1); tube("birch", curve((x, -.3, z), (x + l * .1, 2.8, z), (x + l * .55, 6.0, z), (x + l, 9.0, z), n=5), lambda k: (.50, .34, .30, .25, .18, .07)[round(k * 5)], 6, vs=lambda i: tri(i / 1.6))
    for y, w in ((4.6, 1.), (5.8, -1.)): tube("birch", curve((x + l * .4, y, z), (x + l * .4 + w * .8, y + .9, z + .3), n=1), lambda k: .13 * (1 - .7 * k), 3, us=lambda k: .3 * k)
    for i, (dx, y, r, f) in enumerate(((.0, 9.2, 1.05, 1.3), (l * .5, 7.6, 1.3, 1.0), (-l * .9, 6.7, 1.15, .95))): clump((x + l + dx * .6, y, z + .35 * (i - 1)), r, f, "light", seed=i + s, cards=2, ragged="ivy", tone=1.08)
done("BIRCH")
for k in range(3): tube("yew", [V(cos(b) * r, y, -sin(b) * r) for y, r, b in ((y_, r_, tau * k / 3 + y_ * .55) for y_, r_ in ((-.4, .95), (.7, .52), (1.9, .40), (3.2, .34), (4.6, .26)))], lambda q: .62 * (1 - .45 * q), 5, vs=V4)
for i, (y, r, h) in enumerate(((2.9, 3.3, 1.5), (4.6, 2.7, 1.5), (6.2, 2.0, 1.6), (7.7, 1.2, 1.9))): turned("dense", 8, ((r, y), (r * .5, y + h * .55), (.05, y + h)), col=lambda a, k: V(.66, .92, .78) * (.8, 1.0, 1.12)[a], us=lambda k: tri(k * .7), vs=lambda a: 1 - a / 2, shape=lambda a, q, i=i: 1 + .16 * cos(4 * a + i)); [card("needle", (cos(a) * r * .96, y - .10, -sin(a) * r * .96), V(-sin(a), 0, -cos(a)) * r * .46, V(cos(a) * .7, -.62, -sin(a) * .7) * -.62) for a in (tau * (q + .5 * (i % 2)) / 5 for q in range(5))]
done("YEW")
tube("wood", curve((0, 0, 0), (.05, .8, 0), (-.02, 1.65, 0), n=3), lambda k: .075 + .02 * abs(k - .5), 5, col=lambda i, k: V(.72, .62, .55)); g = [[V(x, y * h + 1.42, z * t) for y, z in ((-1, 0), (0, 1), (1, 0), (0, -1), (-1, 0))] for x, h, t in ((-.34, .17, .08), (-.05, .15, .10), (.12, .14, .10), (.50, .30, .04), (.72, .42, .004))]; loft(g, "rust", V(.2, 1.42, 0), METAL, us=lambda k: tri(k / 2), vs=lambda i: 1 - i / 4); done("AXE")
organic("moss", lambda: (ball((0, .05, 0), .55, (1.2, .7, 1)), ball((.45, .0, .2), .36, (1, .7, 1)), ball((-.4, 0, -.15), .34, (1, .6, 1)), ball((.05, .45, 0), .26)), 26, rough=.08); done("MOUND")
for a, l in ((.2, 1.15), (1.5, .95), (2.7, 1.2), (3.9, 1.0), (5.1, 1.1)): d, s = V(cos(a), 0, -sin(a)), V(-sin(a), 0, -cos(a)); loft([[d * r * l + UP * h * l + s * u * .42 * l for u in (-1, 1)] for r, h in ((.02, 0), (.42, .62), (1.02, .60))], "fern", lambda m: UP, LEAF)
done("FERN")
# ================================================================== Antler Charge: the head (0), the jaw (1), the antlers (2 left, 3 right), their leaves (4)
S_ = ((-1.55, -1.12, .30, .46), (-.95, -.62, .36, .50), (-.38, -.10, .40, .47), (.05, .16, .43, .42), (.42, .13, .42, .35), (.82, -.04, .27, .26), (1.22, -.17, .215, .20), (1.55, -.22, .22, .19), (1.74, -.25, .12, .11)); n = 8
loft([[V(cos(tau * k / n + pi / 8) * w * (1.0 if i < 5 else 1.06), y + sin(tau * k / n + pi / 8) * h, z) for k in range(n + 1)] for i, (z, y, w, h) in enumerate(S_)], "hide", lambda m: m - V(0, min(S_, key=lambda q: abs(q[0] - m[2]))[1], m[2]), us=lambda k: tri(k / 4), vs=lambda i: tri(i / 3))
z, y, w, h = S_[-1]; cap("dark", [V(cos(tau * k / 8 + pi / 8) * w, y + sin(tau * k / 8 + pi / 8) * h, z) for k in range(8)], V(0, 0, 1))
for s in (1, -1):
    quad(*out_([V(s * .447, .02, .10), V(s * .425, .05, .56), V(s * .36, .34, .54), V(s * .40, .34, .12)], [uv("dark", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [WHITE] * 4, V(s, .1, .2))); quad(*out_([V(s * .47, .07, .18), V(s * .445, .10, .50), V(s * .39, .28, .48), V(s * .425, .25, .20)], [uv("eye", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [WHITE] * 4, V(s, .1, .2)), MATTE)
    tube("velvet", curve((s * .44, .40, -.05), (s * .47, .36, .30), (s * .30, .20, .74), n=3), lambda k: .085 * (1 - .5 * k), 4)      # the brow, low to the front
    quad(*out_([V(s * .13, -.12, 1.69), V(s * .20, -.18, 1.60), V(s * .19, -.10, 1.55), V(s * .12, -.07, 1.66)], [uv("dark", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [WHITE] * 4, V(s, .6, 1)))      # nostril
    g = [[V(s * (.36 + .80 * v), .34 + .26 * v - .18 * v * v + e * .22 * f, -.16 - .22 * v + (.10 if not e else 0)) for e in (-1, 0, 1)] for v, f in ((0, .5), (.4, 1), (.75, .75), (1, 0))]; loft(g, "velvet", lambda m: V(0, 0, 1)); loft([[p - V(0, 0, .09) for p in r] for r in g], "hide", lambda m: V(0, 0, -1))
part = 1; J = ((.45, -.30, .22, .10), (.95, -.42, .17, .09), (1.45, -.46, .15, .08), (1.58, -.45, .07, .05)); loft([[V(cos(tau * k / 6) * w, y + sin(tau * k / 6) * h, z) for k in range(7)] for z, y, w, h in J], "hide", lambda m: m - V(0, min(J, key=lambda q: abs(q[0] - m[2]))[1], m[2]), us=lambda k: tri(k / 3)); card("ivy", (0, -.70, 1.15), (0, 0, .42), (0, .30, 0)); card("ivy", (0, -.62, 1.2), (.30, 0, 0), (0, .30, 0))
for s in (1, -1):
    part = 2 if s > 0 else 3; f = lambda *p: [V(s * x, y, z) for x, y, z in p]; beam = f((.24, .46, .02), (.62, .95, -.25), (1.25, 1.45, -.45), (1.95, 2.05, -.30), (2.30, 3.0, .10)); tube("velvet", curve(*beam, n=6), lambda k: .165 * (1 - .72 * k), 5, vs=V4, col=lambda i, k: V(.92, .86, .78) * (.8 + .04 * i))
    for w in (f((.34, .62, -.05), (.50, .80, .45), (.62, 1.35, .85)), f((.85, 1.18, -.38), (.95, 1.75, .05), (.85, 2.35, .35)), f((1.45, 1.62, -.45), (1.35, 2.3, -.40), (1.15, 3.0, -.20)), f((1.80, 1.92, -.38), (2.35, 2.1, -.35), (2.85, 2.55, -.15)), f((2.08, 2.35, -.20), (1.85, 2.9, .05), (1.75, 3.45, .25))): tube("velvet", curve(*w, n=3), lambda k: .105 * (1 - .85 * k), 4, vs=lambda i: 1 - i / 3)
    part = 4
    for i, (x, y, z, r) in enumerate(((.62, 1.45, .85, .30), (.85, 2.45, .35, .34), (1.15, 3.05, -.2, .38), (2.85, 2.65, -.15, .42), (1.75, 3.5, .25, .36), (2.33, 3.1, .10, .40), (1.35, 1.35, -.45, .30))): a = i * 1.3; card("leaves", (s * x, y, z), V(cos(a), 0, sin(a)) * r, (0, r, 0)); i in (2, 3, 5) and card("leaves", (s * x, y, z), V(-sin(a), 0, cos(a)) * r, (0, r, 0))
part = 4
for k in range(9): a = tau * k / 9; z = -1.0 - .32 * (k % 3); d = V(cos(a), sin(a), 0); c = V(0, -.62 - .5 * (-.95 - z), z); card("leaves" if k % 2 else "ivy", c + d * .56, V(-sin(a), cos(a), 0) * .42, (d * .55 - V(0, 0, .8)) * .52, WHITE * .95)
done("STAG")
for s in (1, -1): turned("moss", 6, ((.22, 0), (.17, .10), (.01, .13)), shape=lambda a, y, s=s: 1 + .45 * max(0, sin(a)), at=(s * .17, 0, 0)); 
card("daisy", (.34, .16, -.26), (.17, 0, .05), (0, .17, 0)); done("HOOF")
# ================================================================== Falling Bough: the butt (0), the crown end with the leaves (1), the nest with three eggs (2). It lies along y, butt at 0
W = curve((0, 0, 0), (.25, 1.3, .1), (-.25, 2.7, 0), (.35, 4.2, .15), (-.1, 5.7, 0), (.5, 7.0, -.1), n=10)
tube("bark", W[:5], lambda k: .56 - .12 * k, 8, shape=ridge(3, .10), vs=V4, start="wood", cut="wood", jag=.55); tube("bark", curve((.35, 1.7, .1), (1.0, 2.1, .4), (1.5, 2.0, .7), n=2), lambda k: .20 - .06 * k, 5, cut="rings")
part = 1; tube("bark", W[4:], lambda k: .44 * (1 - .80 * k), 7, shape=ridge(3, .08), vs=V4, start="wood", jag=.55)
fork([(.0, 3.4, 0), (1.2, 4.5, .5), (2.3, 4.9, .9)], .25); fork([(.3, 4.4, .1), (-.9, 5.3, -.5), (-1.9, 6.4, -.7)], .22); fork([(-.1, 5.5, 0), (.6, 6.2, .9), (1.0, 7.0, 1.4)], .16)
for i, (x, y, z, r) in enumerate(((2.4, 5.3, .9, 1.05), (-2.0, 6.7, -.7, 1.1), (.6, 7.4, -.1, 1.25), (1.1, 7.1, 1.5, .8), (1.3, 4.3, .4, .55))): clump((x, y, z), r, seed=i + 20)
part = 2; turned("nest", 8, ((.18, 3.92), (.50, 4.02), (.66, 4.32), (.52, 4.40), (.34, 4.16), (.01, 4.10)), at=(-.75, .45, .15), us=lambda k: tri(k / 4))
for a in (0, 2.1, 4.2): turned("egg", 5, ((.03, 0), (.13, .10), (.12, .22), (.01, .33)), at=(-.75 + cos(a) * .17, 4.58, .15 + sin(a) * .17))
for k in range(5): a = k * 1.3; tube("nest", [V(-.75, 4.72, .15) + V(cos(a), 0, sin(a)) * .5, V(-.75, 4.80 + .10 * (k % 2), .15) + V(cos(a + .8), 0, sin(a + .8)) * 1.0], lambda k: .035, 3)
done("BOUGH")
for k, (l, w) in enumerate(((.55, .13), (.4, .10))): loft([[V(u * w * f, y * l, .05 * (1 - u * u)) for u in (-1, 0, 1)] for y, f in ((-1, .3), (-.2, 1), (1, .5))], "bark", lambda m: V(0, 0, 1), LEAF) if k == 0 else None
done("CHIP")
# ================================================================== Thornwood Volley: the thorn (point at the end of y), the slit in the bark with its two lips (1 left, 2 right), the twig that grows from the wound
tube("thorn", curve((0, .30, 0), (.03, .9, .02), (.02, 1.4, .01), (-.06, 1.95, 0), n=5), lambda k: .165 * (1 - .97 * k ** 1.2), 6, METAL, shape=ridge(3, .10), vs=lambda i: 1 - i / 5); tube("bark", curve((0, 0, 0), (0, .3, 0), (0, .78, 0), n=3), lambda k: (.12, .23, .235, .20)[round(k * 3)], 7, us=lambda k: tri(k / 3.5), start="rings", cut="dark", jag=.0)
for a in (.5, 2.6, 4.7): d = V(cos(a), 0, -sin(a)); s = V(-sin(a), 0, -cos(a)); loft([[d * r + s * u * w + UP * y for u in (-1, 1)] for r, y, w in ((.21, .55, .10), (.24, .90, .06), (.20, 1.12, .005))], "bark", lambda m, d=d: d, LEAF, us=lambda k: .2 * k)
done("THORN")
E_ = [(-pi / 2 + pi * k / 6) for k in range(7)]; loft([[V(u * .22 * cos(a), .95 * sin(a), .0) for u in (-1, 1)] for a in E_], "dark", lambda m: V(0, 0, 1)); loft([[V(u * .07 * cos(a), .80 * sin(a), .02) for u in (-1, 1)] for a in E_], "sap", lambda m: V(0, 0, 1), GLOW)
for s in (1, -1): part = 1 if s > 0 else 2; loft([[V(s * (q * cos(a) ** .7 if cos(a) > 1e-6 else 0) + s * o, 1.02 * sin(a), z) for q, o, z in ((.17, 0, .02), (.24, .0, .16), (.38, .01, .13), (.46, .02, -.02))] for a in E_], "bark", lambda m: V(m[0] * .3, 0, 1), us=lambda k: k / 4, vs=lambda i: 1 - i / 6)
done("SLIT")
fork([(0, -.2, 0), (.10, .35, .05), (-.08, .8, .0), (.12, 1.35, .1)], .085, .015, 5, 4)
for y, a in ((.25, .3), (.5, 2.4), (.75, 4.3), (.95, 1.2), (.4, 5.2)): d = V(cos(a), .55, -sin(a)); p = V(.02, y, .02); tube("thorn", [p, p + d * .18, p + d * .40], lambda k: .055 * (1 - .95 * k), 4, METAL, vs=lambda i: 1 - i / 2)
for y, a in ((.62, .9), (1.05, 3.6), (1.3, 5.4)): d = V(cos(a), .4, -sin(a)); card("ivy", V(.03, y, 0) + d * .24, V(-sin(a), 0, -cos(a)) * .24, d * .24)
done("TWIG")
# ================================================================== Shoulder Falls: the cliff with three steps, its tree, crystals and the stone bowl at its foot. The water runs down its front (+z)
def slab(c, r, y0, y1, seed, n=9, wide=1.25): w = [1 + .16 * sin(seed * 3 + k * 2.3) for k in range(n)]; P = lambda q, y: [V(c[0] + sin(tau * k / n + .35) * r * wide * q * w[k % n], y + .05 * sin(k * 3.7 + seed), c[1] + cos(tau * k / n + .35) * r * q * w[k % n]) for k in range(n + 1)]; loft([P(1.10, y0), P(1.02, mix(y0, y1, .5)), P(1.0, y1 - .20)], "stone", V(c[0], (y0 + y1) / 2, c[1]), us=lambda k: tri(k / 3), vs=lambda i: 1 - i / 2, col=lambda i, k: WHITE * (.80, .95, 1.05)[i]); loft([P(1.0, y1 - .22), P(1.09, y1 - .10), P(.92, y1 + .06)], "moss", V(c[0], y0, c[1]), us=lambda k: tri(k / 3)); cap("moss", P(.92, y1 + .06)[:-1] + [P(.92, y1 + .06)[0]] * (n % 2), UP, WHITE * 1.05)
slab((0, 0), 1.75, -.3, 1.05, 1); slab((.1, -.42), 1.20, .9, 2.25, 4); slab((-.1, -.70), .78, 2.1, 3.45, 2)
tube("bark", curve((-.45, 3.3, -.8), (-.62, 4.1, -.85), (-.40, 4.8, -.8), n=3), lambda k: .17 * (1 - .5 * k), 5); clump((-.35, 5.25, -.8), .85, seed=31); clump((-.95, 4.75, -.75), .52, seed=32); tube("bark", curve((1.25, 2.1, -.7), (1.32, 2.9, -.7), n=1), lambda k: .10, 4); clump((1.35, 3.2, -.7), .55, seed=33)
for x, y, z, l, a in ((1.75, .95, .45, .75, .4), (1.55, .95, .85, .5, .8), (-1.35, 2.1, .1, .65, -.5), (.55, 3.35, -.45, .55, .35)): tube("crystal", [V(x, y - .1, z), V(x + a * .25 * l, y + l * .7, z), V(x + a * .4 * l, y + l, z)], lambda k: (.13, .15, .005)[round(k * 2)] * (.7 + .5 * l), 5, METAL, vs=lambda i: 1 - i / 2)
for k in range(6): a = -1.05 + 2.1 * k / 5; at = len(Q); tube("stone", [V(0, -.15, 0), V(0, .16, 0), V(0, .30, 0)], lambda k: (.34, .30, .12)[round(k * 2)], 5, us=lambda k: tri(k / 2.5)); moved(at, spun(k * 1.1, (sin(a) * 2.35, 0, .55 + cos(a) * 1.85)))
done("CLIFF")
# ================================================================== Grudge Seed: the lower jaw (0) and the upper half with the angry eyes (1); the rim between them is a row of splinters
n = 12; rs = ((.02, -1.0), (.42, -.86), (.74, -.50), (.88, -.10)); wr = lambda a, y: 1 + .07 * sin(5 * a + 2.4 * y) + .04 * sin(9 * a - 3 * y); T_ = lambda k: .15 * (1 if k % 2 else -1) * (1 if k % 12 not in (0, 6) else .3); P = lambda r, y, k, j=0: V(sin(tau * k / n) * r * wr(tau * (k % n) / n, y) * .95, y + j * T_(k), cos(tau * k / n) * r * wr(tau * (k % n) / n, y))
for pr in (0, 1):
    part = pr; rows = [(*q, 0) for q in rs] + [(.93, .06, 1)] if pr == 0 else [(.93, .06, 1), (.88, .34, 0), (.66, .74, 0), (.34, 1.04, 0), (.10, 1.32, 0), (.015, 1.55, 0)]
    loft([[P(r, y, k, j) for k in range(n + 1)] for r, y, j in rows], "seed", V(0, .1, 0), us=lambda k: tri(k / 4), vs=lambda i: 1 - i / 5, col=lambda i, k: WHITE * 1.08); loft([[P(.93, .06, k, 1) for k in range(n + 1)], [P(.74, .06, k, .3) for k in range(n + 1)]], "wood", lambda m, pr=pr: V(0, 1 if pr == 0 else -1, 0) - m * .2, col=lambda i, k: V(.62, .55, .35)); cap("sap", [P(.74, .06, k, .3) for k in range(n)], V(0, 1 if pr == 0 else -1, 0), WHITE, GLOW, deep=.5)
for s in (1, -1):
    c = V(s * .36, .42, .80); tube("seed", curve((s * .05, .44, .98), (s * .38, .66, .90), (s * .72, .92, .55), n=3), lambda k: .13 * (1 - .4 * k), 5, col=lambda i, k: WHITE * 1.25)
    p = [V(s * .12, .30, .915), V(s * .58, .32, .73), V(s * .60, .62, .63), V(s * .14, .42, .88)]; quad(*out_([x + V(0, 0, .02) for x in p], [uv("dark", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [WHITE] * 4, V(0, 0, 1))); p = [V(s * .20, .335, .925), V(s * .50, .35, .80), V(s * .52, .54, .73), V(s * .22, .42, .90)]; quad(*out_([x + V(0, 0, .04) for x in p], [uv("sap", *x) for x in ((0, 1), (1, 1), (1, 0), (0, 0))], [WHITE] * 4, V(0, 0, 1)), GLOW)
done("SEED")
# a creeper that the drawing bends along its way: 4 long, hooks to all sides
tube("creep", [V(0, y, 0) for y in np.linspace(0, 4, 11)], lambda k: .12 * (1 - .9 * k ** 1.5), 4, us=lambda k: .46 + .08 * tri(k), vs=lambda i: .5, col=lambda i, k: V(1.0, 1.0, .9) if k % 2 else V(.75, .8, .7))
for k in range(9): a = k * 2.4; y = .35 + k * .40; l = .62 - .035 * k; d, s = V(cos(a), 0, -sin(a)), V(-sin(a), 0, -cos(a)); loft([[d * r * l + s * u * w * l + UP * (y + h * l) for u in (-1, 0, 1)] for r, h, w in ((.05, 0, .07), (.55, .42, .26), (.98, .40, .15), (1.10, .10, .0))], "moss", lambda m: UP, LEAF, lambda i, k: (V(.62, .74, .72), V(.80, .92, .85), V(.95, .98, .78), V(1.2, .95, .55))[i] * (.8 if k == 1 else 1))
done("CREEPER")
# ================================================================== Taproot Eruption: the great root, point up, twisted, with side roots; two smaller ones; a sod and a boulder
def root(cell, L, r0, n, rows, sides, seed, lobe=.20, wind=3.4, lean=.0):
    way = [V(.16 * L * lean * sin(k * 3.1) + .05 * r0 * sin(k * 9 + seed), L * k - .6, .10 * L * lean * sin(k * 4.4 + 1)) for k in np.linspace(0, 1, rows + 1)]; rad = lambda k: r0 * (1.28 - .3 * min(1, k * 4)) * max(.012, (1 - k) ** .72)
    tube(cell, way, rad, n, shape=lambda a, k: 1 + lobe * cos(3 * a + wind * k * 2.4 + seed), vs=lambda i: tri(i / 3), us=lambda k: tri(k / n * 2))
    for j in range(sides):
        f = .10 + .66 * j / max(1, sides - 1); a = j * 2.4 + seed; b = way[int(f * rows)]; d = V(cos(a), 0, -sin(a)); l = r0 * (2.1 - 1.2 * f) * (.8 + .4 * ((j * 7) % 3) / 2); r = rad(f); s = V(-sin(a), 0, -cos(a))
        tube(cell, curve(b + d * r * .5, b + d * (r + l * .35) + UP * l * .10 + s * l * .1, b + d * (r + l * .72) + UP * l * .52 - s * l * .06, b + d * (r + l * .80) + UP * l * 1.15, n=4), lambda k: r * .42 * (1 - .93 * k), 5, vs=lambda i: tri(i / 2), us=lambda k: tri(k / 2.5) * .5)
root("tap", 10.5, 1.45, 12, 13, 8, .4); done("TAPROOT"); root("tap", 6.4, .78, 8, 8, 4, 2.0, .16, 2.6, .5); done("ROOT_A"); root("tap", 5.0, .70, 8, 7, 3, 4.1, .16, -2.6, .7); done("ROOT_B")
n = 7; w = [1 + .22 * sin(k * 2.7) for k in range(n)]; P = lambda r, y: [V(cos(tau * k / n) * r * w[k % n], y, -sin(tau * k / n) * r * w[k % n]) for k in range(n + 1)]; loft([P(.06, -.55), P(.40, -.38), P(.62, 0)], "sod", V(0, -.1, 0), us=lambda k: tri(k / 3), vs=lambda i: (1, .7, 0)[i]); cap("moss", P(.62, 0)[:-1] + [P(.62, 0)[0]], UP, V(.95, 1.05, .8)); card("grass", (0, .24, 0), (.5, 0, .1), (0, .27, 0)); card("grass", (0, .22, 0), (-.1, 0, .5), (0, .25, 0)); done("SOD")
organic("stone", lambda: (cube((0, 0, 0), (.5, .42, .45), .4), cube((.2, .15, .1), (.35, .4, .35), 1.0), ball((-.2, -.1, .1), .48)), 30, rough=.10, top="moss"); done("BOULDER")
# ================================================================== Crownfall: the stump with its buttress roots (0), the trunk (1), the three parts of the crown (2, 3, 4)
tube("bark", [V(0, y, 0) for y in (-.4, .5, 1.5)], lambda k: (1.9, 1.5, 1.22)[round(k * 2)], 10, shape=ridge(5, .10), vs=lambda i: tri(i / 2), cut="wood", jag=.7)
for k in range(6): a = tau * k / 6 + .25; d, s = V(cos(a), 0, -sin(a)), V(-sin(a), 0, -cos(a)); L = 2.6 + .7 * sin(k * 2.2); loft([[d * r + s * u * t + UP * y for u, y in ((-1.6, -.3), (-.8, h * .55), (0, h), (.8, h * .55), (1.6, -.3))] for r, h, t in ((.9, 1.55, .26), (1.6, .95, .24), (L * .8, .42, .20), (L + .5, .05, .10))], "bark", lambda m, s=s, d=d: s * (m @ s) * 4 + UP * .4 + d * .1, us=lambda k: k / 4, vs=lambda i: tri(i / 2))
part = 1; T = curve((0, 1.35, 0), (.1, 3.5, .1), (-.2, 6.0, 0), (.25, 8.6, .1), (.1, 11.0, 0), n=8); tube("bark", T, lambda k: 1.20 * (1 - .62 * k), 9, shape=ridge(4, .11), vs=V4, start="wood", jag=.7)
for w, r in (([(0, 6.2, 0), (1.9, 7.6, .8), (3.5, 8.6, 1.2)], .46), ([(-.1, 6.8, 0), (-1.8, 8.3, -.9), (-3.5, 9.3, -1.2)], .44), ([(.2, 8.2, 0), (-.5, 9.6, 1.6), (-1.0, 10.8, 2.6)], .36), ([(.2, 8.4, 0), (.9, 9.8, -1.5), (1.4, 10.9, -2.5)], .36), ([(.0, 4.6, 0), (-1.2, 5.3, .8), (-2.0, 5.4, 1.4)], .26)): fork(w, r, .10, 5, 3)
clump((-2.1, 5.7, 1.5), .8, seed=40, cards=2)
for pr, G in ((2, ((3.6, 9.3, 1.3, 2.0), (4.4, 8.0, .2, 1.35), (2.6, 8.2, 2.8, 1.35), (2.3, 11.0, -.4, 1.7))), (3, ((-3.7, 10.0, -1.3, 2.05), (-4.6, 8.8, -.2, 1.3), (-2.8, 8.9, -2.8, 1.4), (-2.3, 11.6, .5, 1.7))), (4, ((0, 13.4, 0, 2.15), (-1.2, 11.7, 2.7, 1.75), (1.5, 11.8, -2.6, 1.8), (1.3, 13.0, 1.5, 1.35)))):
    part = pr
    for i, (x, y, z, r) in enumerate(G): clump((x, y, z), r, .78, seed=i + pr * 5, n=6, cards=3, tone=(1.0, .92, 1.08)[pr - 2])
done("TREE")
# ================================================================== Flood of Ages: a longboat (bow +z), a stone idol, a drifting trunk, a broken column
H = ((-3.1, .02, 1.55, 1.50), (-2.6, .36, .75, .10), (-1.5, .78, .52, -.12), (0, .92, .48, -.18), (1.5, .78, .52, -.12), (2.6, .36, .75, .10), (3.1, .02, 1.55, 1.50)); g = [[V(x * w, mix(k, y, h), z) for x, h in ((-1, 1), (-.86, .45), (0, 0), (.86, .45), (1, 1))] for z, w, y, k in H]
loft(g, "plank", lambda m: V(m[0], -.35, m[2] * .1), us=lambda k: k / 4, vs=lambda i: tri(i / 2)); loft([[p * V(.9, 1, .97) + V(0, .02, 0) for p in r] for r in g], "plank", lambda m: V(-m[0], .6, 0), us=lambda k: k / 4, vs=lambda i: tri(i / 2), col=lambda i, k: WHITE * .62)
for s in (1, -1): tube("velvet", curve((0, 1.35, s * 3.02), (0, 2.1, s * 3.30), (0, 2.75, s * 3.05), (0, 2.72, s * 2.60), (0, 2.40, s * 2.62), n=6), lambda k: .16 * (1 - .45 * k), 4, vs=lambda i: tri(i / 2))
for s in (1, -1):
    for z in (-1.5, -.5, .5, 1.5): x = s * (.99 - .10 * abs(z)); quad(*out_([V(x, .22, z - .38), V(x, .22, z + .38), V(x, .92, z + .38), V(x, .92, z - .38)], [uv("shield", *q) for q in ((0, 1), (1, 1), (1, 0), (0, 0))], [WHITE] * 4, V(s, 0, 0)), LEAF)
tube("wood", [(0, -.1, 0), (0, 3.7, 0)], lambda k: .09, 5); tube("wood", [(-1.45, 3.35, 0), (1.45, 3.35, 0)], lambda k: .06, 4); loft([[V(x * 1.4, y, .10 + b * (1 - .5 * x * x)) for x in (-1, -.33, .33, 1)] for y, b in ((3.35, 0), (2.3, .40), (1.2, .25))], "sail", lambda m: V(0, 0, 1), LEAF, vs=lambda i: i / 2); done("BOAT")
sq = lambda w, d, y, z=0, r=.22: [V(x * w, y, zz * d + z) for x, zz in ((-1, r - 1), (-1, 1 - r), (r - 1, 1), (1 - r, 1), (1, 1 - r), (1, r - 1), (1 - r, -1), (r - 1, -1), (-1, r - 1))]
I_ = (((.62, .52, -.2), .8), ((.66, .55, .5), .95), ((.60, .50, 1.05), .9), ((.70, .56, 1.1), 1), ((.76, .60, 1.9), 1.02), ((.70, .56, 2.6), 1.05), ((.80, .64, 2.66), 1.05), ((.74, .58, 3.0), 1.1)); R_ = [sq(*a) for a, _ in I_]
loft(R_, "stone", lambda m: V(m[0], 0, m[2]), us=lambda k: tri(k / 3), vs=lambda i: tri(i / 3), col=lambda i, k: WHITE * I_[i][1]); cap("moss", R_[-1][:-1], UP)
for sg, z in ((1, .60), (-1, -.60)): quad(*out_([V(-.68, 1.14, z * 1.0), V(.68, 1.14, z), V(.62, 2.56, z), V(-.62, 2.56, z)], [uv("idol", *q) for q in ((0, 1), (1, 1), (1, 0), (0, 0))], [WHITE] * 4, V(0, 0, sg)))
for s in (1, -1): tube("stone", curve((s * .72, .95, .1), (s * .88, .55, .3), (s * .25, .35, .64), n=2), lambda k: .16, 4, col=lambda i, k: WHITE * .95)
done("IDOL")
tube("bark", curve((0, -2.4, 0), (.12, -.8, .05), (-.06, .9, 0), (.05, 2.4, .05), n=5), lambda k: .60 - .10 * k, 8, shape=ridge(3, .09), vs=V4, start="rings", cut="rings"); tube("bark", curve((.35, .6, .1), (1.0, 1.1, .3), n=1), lambda k: .19 - .05 * k, 5, cut="rings"); tube("bark", curve((-.4, -.9, .1), (-1.0, -.6, -.2), n=1), lambda k: .16 - .05 * k, 5, cut="rings"); clump((.25, -1.5, .5), .42, .5, "moss", cards=0); done("LOG")
tube("marble", [(0, y, 0) for y in (-1.9, -.6, .7, 1.6)], lambda k: .52 - .06 * k, 10, shape=lambda a, k: 1 + .06 * cos(5 * a), us=lambda k: k / 10, vs=lambda i: tri(i / 1.5), cut="marble", start="marble", jag=.35); turned("marble", 4, ((.60, -2.35), (.98, -2.30), (.98, -2.0), (.62, -1.84)), us=lambda k: k / 4); cap("marble", [V(cos(tau * k / 4) * .60, -2.35, -sin(tau * k / 4) * .60) for k in range(4)], -UP); done("COLUMN")
# ================================================================== First Rain: the great curled leaf (stem at -z, tip at +z), a blossom, a mushroom, a tuft with flowers, one drop
g = []; half = lambda v: 1.85 * math.sin(pi * min(1, v * .93 + .07)) ** .75 if v < .999 else 0.
for i in range(10): v = i / 9; w = half(v); g.append([V(u * w * (1 - .10 * abs(u)), 1.28 * (abs(u) ** 2.1) * (w / 1.85) + 1.15 * (abs(v * 2 - 1) ** 2.6) + .08 * sin(9 * v) * abs(u) - .10 * (abs(u) < .01), -2.6 + 5.2 * v) for u in (-1, -.66, -.33, 0, .33, .66, 1)])
loft(g, "bowl", lambda m: UP, MATTE, lambda i, k: WHITE * (.92 + .16 * abs(k - 3) / 3)); loft([[p * V(1.02, 1, 1.01) - V(0, .09, 0) for p in r] for r in g], "bowl", lambda m: -UP, MATTE, lambda i, k: V(.86, .95, .72)); loft([[r[e], r[e] * V(1.02, 1, 1.01) - V(0, .09, 0)] for r in g for e in (0,)], "sap", lambda m: V(-1, 0, 0)); loft([[r[6], r[6] * V(1.02, 1, 1.01) - V(0, .09, 0)] for r in g], "sap", lambda m: V(1, 0, 0))
tube("bowl", curve((0, -.12, 1.9), (0, -.16, 0), (0, -.12, -1.6), (0, 1.05, -2.55), (0, 1.9, -3.3), (.1, 1.75, -3.95), n=9), lambda k: .05 + .10 * k, 5, us=lambda k: .5 + .02 * k, vs=lambda i: .5, col=lambda i, k: V(.85, .95, .75)); done("GREAT_LEAF")
fork([(0, -.05, 0), (.05, .5, 0), (0, .98, .05)], .045, .035, 4, 2, "moss")
for a in (.4, 3.5): d, s = V(cos(a), 0, -sin(a)), V(-sin(a), 0, -cos(a)); loft([[d * r + s * u * w + UP * y for u in (-1, 0, 1)] for r, y, w in ((.02, .15, .03), (.28, .42, .12), (.55, .38, .0))], "bowl", lambda m: UP, LEAF)
for k in range(6): a = tau * k / 6; d, s = V(cos(a), 0, -sin(a)), V(-sin(a), 0, -cos(a)); loft([[V(0, 0, .05) + d * r + s * u * w + UP * (y + .05 * abs(u)) for u in (-1, 0, 1)] for r, y, w in ((.04, .98, .06), (.26, 1.13, .16), (.46, 1.10, .02))], "thorn", lambda m: UP, LEAF, lambda i, k: (V(1.15, .9, .9), V(1.1, 1.0, 1.25), V(1.1, 1.2, 1.6))[i], us=lambda k: k / 2, vs=lambda i: .30 - .3 * i / 2)
turned("gold", 5, ((.10, 1.0), (.09, 1.12), (.01, 1.15)), at=(0, 0, .05)); done("BLOSSOM")
turned("stalk", 6, ((.13, -.05), (.10, .2), (.09, .42)), us=lambda k: tri(k / 3)); turned("cap", 8, ((.02, .40), (.34, .36), (.36, .44), (.24, .64), (.02, .72)), us=lambda k: tri(k / 2), vs=lambda i: 1 - i / 4); at = len(Q); turned("stalk", 5, ((.08, -.05), (.06, .24))); turned("cap", 6, ((.02, .22), (.20, .20), (.20, .26), (.01, .40)), us=lambda k: tri(k / 2)); moved(at, lambda p: p + V(.34, 0, .16)); done("MUSHROOM")
for a, c, r, x, z in ((0, "grass", .55, 0, 0), (1.57, "grass", .55, 0, 0), (.6, "bluebell", .38, .45, .3), (2.2, "bluebell", .38, .45, .3), (.9, "daisy", .36, -.42, .22), (2.5, "daisy", .36, -.42, .22), (.2, "flower", .34, -.05, -.5), (1.8, "flower", .34, -.05, -.5)): card(c, (x, r * .92, z), V(cos(a), 0, -sin(a)) * r, (0, r, 0))
done("TUSSOCK")
turned("crystal", 7, ((.01, -.34), (.20, -.26), (.27, -.05), (.18, .20), (.06, .46), (.004, .66)), METAL, us=lambda k: tri(k / 3.5)); done("DROP")
for a in (.0, 1.57, 2.6): card("reed", (cos(a * 3) * .18, .72, sin(a * 3) * .18), V(cos(a), 0, -sin(a)) * .62, (0, .78, 0))
done("REEDS")
# ================================================================== Ring of Winter: one twelfth of the year ring (radius 9.4 in the middle), an icicle (point at the end of y), a bare white sapling
M = 3; A = lambda k: tau / 12 * (k / M); pt = lambda r, y, k: V(sin(A(k)) * r, y, cos(A(k)) * r); f = lambda r, y: [pt(r, y, k) for k in range(M + 1)]
loft([f(8.75, .62), f(9.35, .74), f(10.05, .60)], "frost", lambda m: UP, us=lambda k: k / M, vs=lambda i: i / 2); loft([f(8.70, -.5), f(8.75, .62)], "frost", lambda m: -m * V(1, 0, 1), us=lambda k: k / M, col=lambda i, k: V(.72, .84, .98) if i == 0 else WHITE); loft([f(11.10, -.4), f(10.52, .26), f(10.05, .60)], "bark", lambda m: m * V(1, 0, 1), us=lambda k: k / M, col=lambda i, k: (V(.85, .95, 1.1), V(1.15, 1.25, 1.4), V(1.7, 1.9, 2.1))[i])
loft([[pt(10.44, .36 + .05 * sin(k * 2.), k * 1.), pt(10.40 + .06 * sin(k * 4.), .47, k * 1.), pt(10.0, .68, k * 1.)] for k in range(M + 1)], "ice", lambda m: m * V(1, 0, 1) + UP * 5, us=lambda k: k / 2, col=lambda i, k: V(1.05, 1.05, 1.05)); done("RING")
tube("ice", [(0, -.2, 0), (.02, .5, 0), (-.02, 1.1, 0), (0, 1.7, 0)], lambda k: .20 * (1 - .97 * k), 5, METAL, us=lambda k: tri(k / 2.5)); done("ICICLE")
tube("pale", curve((0, -.3, 0), (.08, .9, 0), (-.10, 2.0, .05), (.12, 3.3, 0), n=5), lambda k: .16 * (1 - .82 * k), 5, vs=lambda i: tri(i / 2))
for y, a, l in ((1.1, .3, 1.0), (1.5, 2.5, 1.15), (1.95, 4.4, .95), (2.35, 1.3, .8), (2.7, 3.4, .65)): d = V(cos(a), 0, -sin(a)); b = V(0, y, 0); tube("pale", curve(b, b + d * l * .45 + UP * l * .35, b + d * l * .75 + UP * l * 1.0, n=2), lambda k: .075 * (1 - .8 * k), 3, vs=lambda i: 1 - i / 2); tube("pale", [b + d * l * .45 + UP * l * .35, b + d * l * 1.05 + UP * l * .60], lambda k: .04 * (1 - .8 * k), 3); [turned("ice", 4, ((.05, 0), (.004, -.34)), METAL, at=b + d * l * q + UP * l * h) for q, h in ((.50, .36), (.9, .52))]
done("SAPLING")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("treeb kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[6]); nt.links.new(at.outputs["Color"], mx.inputs[7]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"])
golden = [unit(V(cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
for m_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] not in (LEAF, GLASS)]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; out = []; far = .5 if name not in ("TREE", "OAK", "TAPROOT") else .9
    for p, t_, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if tree is None or kind in (LEAF, GLASS, GLOW): shade.append(col / 1.25); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .012; hit = 0
            for g_ in golden: h = tree.ray_cast(Vector(at_), Vector(t * g_[0] + b * g_[1] + n * g_[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, .50, min(1, 1.5 * hit / len(golden))) / 1.25)      # 1.25 = the brightest a corner may be; the drawing multiplies it back
        out.append((p, t_, shade, prt, kind))
    MODELS[name] = out; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*(f[2][k] * 1.25), 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 10 * (m_ % 8); ob.location.y = 14 * (m_ // 8); print(name, len(out), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "treeb_kit.blend"))
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the World-Tree Guardian's second eleven attacks, modelled in Blender: docs/owner/art/follower_rework/world_tree_guardian/kit/treeb_kit.py writes this file. Drawn by TreeBMoves. */", "final class TreeBModels {", "    private TreeBModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
