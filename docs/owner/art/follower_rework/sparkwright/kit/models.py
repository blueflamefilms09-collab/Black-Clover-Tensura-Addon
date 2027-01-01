"""Models the solid things of the Sparkwright's attacks in Blender: coil tower, horseshoe magnet, screw, nut, nail, gauge ring, needle, fuse and the spring (let go, and pressed flat: one mesh in two states). Bakes the soft shade of
corners into the corners' colours, saves sparkwright_kit.blend beside this file and writes the meshes as SparkwrightModels.java.
  <python with bpy> models.py <SparkwrightModels.java to write> <magic_kit_sparkwright.png>       (the way of v3/magic/models/props.py)
Blocks, y up. The corners of a face: the lower edge first (0, 1), then the upper one (2, 3), so Props.java can cut it at any height."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); tau = 2 * math.pi
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v))
MATTE, METAL, GEM, GLOW = range(4); FINE = 8
AT = dict(red=(0, 0, 64, 16), steel=(64, 0, 32, 16), brass=(96, 0, 32, 16), iron=(0, 16, 32, 16), copper=(32, 16, 32, 16), wind=(64, 16, 32, 16), cream=(96, 16, 16, 16), glass=(112, 16, 16, 16), dial=(0, 32, 32, 32), north=(32, 32, 16, 16), south=(48, 32, 16, 16), slot=(64, 32, 32, 32), lamp=(96, 32, 8, 8), white=(104, 32, 8, 8), needle=(112, 32, 8, 16))
Q, MODELS = [], {}
def cell(n, u0=0, v0=0, u1=1, v1=1):
    x, y, w, h = AT[n]; s = .3; X = lambda u: x + s + (w - 2 * s) * u; Y = lambda v: y + s + (h - 2 * s) * v; return [(X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0)), (X(u0), Y(v0))]
def face(p, uv, out, kind=METAL, col=1.):
    """the corners in any winding: turned so that the outside is outside, the lower edge stays the first"""
    p = [V(x) for x in p]; uv = cell(uv) if isinstance(uv, str) else list(uv); c = [V(1, 1, 1) * col] * 4 if np.ndim(col) == 0 else [V(x) for x in col]
    if np.cross(p[2] - p[0], p[3] - p[1]) @ V(out) < 0: p, uv, c = ([x[i] for i in (1, 0, 3, 2)] for x in (p, uv, c))
    Q.append((p, uv, c, 0, kind))
def hoop(n, rows, tex, kind=METAL, turn=.5, inner=False, c=(0, 0), reach=None, fine=0):
    """turned piece of n sides through (radius, height) rows"""
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        for k in range(n):
            a, b = tau * (k + turn) / n, tau * (k + 1 + turn) / n; q = lambda g, r, y: V(c[0] + math.cos(g) * r, y, c[1] + math.sin(g) * r); m = (a + b) / 2; o = V(math.cos(m) * (y1 - y0), r0 - r1, math.sin(m) * (y1 - y0)) if y1 != y0 else V(0, 1 if r1 < r0 else -1, 0)
            t = tex[i] if isinstance(tex, (list, tuple)) else tex; u = (k % 2) * .5; h = reach or 1; face([q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)], cell(t, u, 0, u + .5, h), -o if inner else o, kind + fine)
def lid(n, r, y, tex, up=1, turn=.5, whole=False, kind=METAL):
    """an even plate of n (even) corners, in strips"""
    p = [V(math.cos(tau * (k + turn) / n) * r, y, math.sin(tau * (k + turn) / n) * r) for k in range(n)]; x, z, w, h = AT[tex]; uv = lambda v: (x + w * (.5 + .49 * v[0] / r), z + h * (.5 + .49 * v[2] / r))
    for i in range(n // 2 - 1): f = [p[i], p[i + 1], p[n - 2 - i], p[n - 1 - i]]; face(f, [uv(v) for v in f], (0, up, 0), kind)
def helix(turns, steps, r, y0, y1, out, half, tex, taper=lambda f: 1., fine=0):
    """a thread: a ridge that winds round the shaft"""
    n = int(turns * steps); P = lambda i, d, h: (lambda f, a: V(math.cos(a) * (r + d) * taper(f), y0 + (y1 - y0) * f + h, math.sin(a) * (r + d) * taper(f)))(i / n, tau * i / steps)
    for i in range(n):
        a = tau * (i + .5) / steps; o = V(math.cos(a), 0, math.sin(a)); u = (i % 4) / 4
        face([P(i, 0, -half), P(i + 1, 0, -half), P(i + 1, out, 0), P(i, out, 0)], cell(tex, u, .5, u + .25, 1), o - V(0, .9, 0), METAL + fine, .72); face([P(i, out, 0), P(i + 1, out, 0), P(i + 1, 0, half), P(i, 0, half)], cell(tex, u, 0, u + .25, .5), o + V(0, .9, 0), METAL + fine)
def done(name): MODELS[name] = list(Q); Q.clear()

# ---- the coil tower, 3.5 high: a screw as thick as a post. Iron foot, copper winding, porcelain, a brass ring with a steel ball on it
hoop(8, ((.56, 0), (.56, .14), (.40, .30)), ("iron", "brass")); hoop(8, ((.27, .28), (.27, 2.42)), "wind"); [Q.__setitem__(i, (Q[i][0], [(u, (18 if v < 24 else 30)) for u, v in Q[i][1]], *Q[i][2:])) for i in range(len(Q) - 8, len(Q))]
helix(5, 8, .27, .38, 2.34, .15, .12, "copper")
hoop(8, ((.40, 2.40), (.42, 2.54), (.20, 2.60)), "brass"); hoop(8, ((.20, 2.60), (.27, 2.70), (.19, 2.80), (.25, 2.90), (.16, 2.99)), "cream", MATTE, fine=0)
for k in range(10):                                            # the ring round its neck
    a, b = tau * k / 10, tau * (k + 1) / 10; R = lambda g, q: V(math.cos(g) * (.47 + .095 * math.cos(q)), 2.98 + .095 * math.sin(q), math.sin(g) * (.47 + .095 * math.cos(q)))
    for j in range(4): q0, q1 = tau * j / 4 - .785, tau * (j + 1) / 4 - .785; q = (q0 + q1) / 2; m = (a + b) / 2; low, up = (q0, q1) if math.sin(q1) >= math.sin(q0) else (q1, q0); face([R(a, low), R(b, low), R(b, up), R(a, up)], cell("brass", (k % 4) / 4, 0, (k % 4) / 4 + .25, .8), (math.cos(m) * math.cos(q), math.sin(q), math.sin(m) * math.cos(q)))
for k in range(2): x = V(.38, 0, 0) if k == 0 else V(0, 0, .38); s = V(0, 0, .035) if k == 0 else V(.035, 0, 0); face([-x - s + V(0, 2.98, 0), x - s + V(0, 2.98, 0), x + s + V(0, 2.98, 0), -x + s + V(0, 2.98, 0)], "brass", (0, 1, 0), METAL, .8)
hoop(8, ((.13, 2.98), (.27, 3.10), (.31, 3.26), (.26, 3.42), (.12, 3.52), (.001, 3.55)), "steel"); done("coil")

# ---- the horseshoe magnet: its poles look down (y = 0), the bow is at 2.55. Cut edges all round, brass bands where the steel begins
T, D = .30, .26; prof = [(-T, -D * .62), (-T * .72, -D), (T * .72, -D), (T, -D * .62), (T, D * .62), (T * .72, D), (-T * .72, D), (-T, D * .62)]
path = [(V(-.88, 0, 0), V(-1, 0, 0))] + [(V(-.88, y, 0), V(-1, 0, 0)) for y in (.55, 1.32)] + [(V(-.88 * math.cos(g), 1.32 + .92 * math.sin(g), 0), V(-math.cos(g), math.sin(g), 0)) for g in np.linspace(0, math.pi, 9)[1:-1]] + [(V(.88, y, 0), V(1, 0, 0)) for y in (1.32, .55, 0)]
def sweep(i, j, tex, grow=0., u0=0., u1=1.):
    (c0, o0), (c1, o1) = path[i], path[j]; at = lambda c, o, q: c + o * (q[0] + math.copysign(grow, q[0])) + V(0, 0, q[1] + math.copysign(grow, q[1]))
    for k in range(8):
        a, b = prof[k], prof[(k + 1) % 8]; m = ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2); o = unit(o0 + o1) * m[0] / T + V(0, 0, m[1] / D); wide = abs(a[1] - b[1]) > .1 or abs(a[0] - b[0]) > .1; v = (.12, .88) if wide else (.02, .14)
        lowfirst = (c0 + c1)[0] < 0; (p, po), (q, qo) = ((c0, o0), (c1, o1)) if lowfirst else ((c1, o1), (c0, o0)); x, y, w, h = AT[tex]; U = lambda u: x + .3 + (w - .6) * u; W = lambda v: y + .3 + (h - .6) * v; ua, ub = (u0, u1) if lowfirst else (u1, u0)
        face([at(p, po, a), at(p, po, b), at(q, qo, b), at(q, qo, a)], [(U(ua), W(v[0])), (U(ua), W(v[1])), (U(ub), W(v[1])), (U(ub), W(v[0]))], o, METAL if tex != "red" else MATTE)
n = len(path) - 1; sweep(0, 1, "steel"); sweep(n - 1, n, "steel")
for i in range(1, n - 1): sweep(i, i + 1, "red", 0, (i % 3) / 3, (i % 3 + 1) / 3)
for s in (-1, 1):                                              # the bands, the pole faces and their letters
    x = .88 * s
    for y0, y1, g in ((.50, .64, .035),):
        P = [(x + (q[0] + math.copysign(g, q[0])), q[1] + math.copysign(g, q[1])) for q in prof]
        for k in range(8): a, b = P[k], P[(k + 1) % 8]; o = V((a[0] + b[0]) / 2 - x, 0, (a[1] + b[1]) / 2); face([V(a[0], y0, a[1]), V(b[0], y0, b[1]), V(b[0], y1, b[1]), V(a[0], y1, a[1])], cell("brass", .2, 0, .6, 1), o)
    face([V(x - T, 0, -D * .8), V(x + T, 0, -D * .8), V(x + T, 0, D * .8), V(x - T, 0, D * .8)], "steel", (0, -1, 0), METAL, .8)
    for z in (-1, 1): face([V(x - .19, .06, z * (D + .008)), V(x + .19, .06, z * (D + .008)), V(x + .19, .46, z * (D + .008)), V(x - .19, .46, z * (D + .008))], cell("north" if s < 0 else "south") if z > 0 else [cell("north" if s < 0 else "south")[i] for i in (1, 0, 3, 2)], (0, 0, z), MATTE)
done("magnet")

# ---- the brass screw, 1.0 long, its point at y = 0
hoop(6, ((.001, 0), (.085, .22), (.10, .84)), "brass"); helix(4, 6, .098, .16, .80, .075, .055, "brass", lambda f: .62 + .38 * min(1, f * 3)); hoop(8, ((.10, .82), (.27, .92), (.27, .985), (.20, 1.03)), "brass"); lid(8, .20, 1.03, "slot"); done("screw")
# ---- nut and nail
hoop(6, ((.27, 0), (.30, .04), (.30, .20), (.27, .24)), "steel"); hoop(6, ((.15, 0), (.15, .24)), "iron", inner=True)
for y, o in ((0, -1), (.24, 1)):
    for k in range(6): a, b = tau * (k + .5) / 6, tau * (k + 1.5) / 6; q = lambda g, r: V(math.cos(g) * r, y, math.sin(g) * r); face([q(a, .15), q(b, .15), q(b, .27), q(a, .27)], cell("steel", 0, .3, .4, .9), (0, o, 0))
done("nut")
hoop(4, ((.001, 0), (.045, .16), (.045, .70)), "steel"); hoop(6, ((.045, .68), (.12, .70), (.12, .75)), "steel"); lid(6, .12, .75, "steel"); done("nail")

# ---- the gauge: a brass hoop of radius 1 round the ball; in front (+z) a dial that looks outward, a lamp on it
for k in range(18):
    a, b = tau * k / 18, tau * (k + 1) / 18; P = lambda g, r, y: V(math.sin(g) * r, y, math.cos(g) * r); m = (a + b) / 2; o = V(math.sin(m), 0, math.cos(m)); u = (k % 4) / 4
    for r0, y0, r1, y1, n in ((1.05, -.065, 1.05, .065, o), (.95, -.065, .95, .065, -o), (.95, .065, 1.05, .065, V(0, 1, 0)), (.95, -.065, 1.05, -.065, V(0, -1, 0))): face([P(a, r0, y0), P(b, r0, y0), P(b, r1, y1), P(a, r1, y1)], cell("brass", u, 0, u + .25, 1), n)
def can(rows, tex):
    for (r0, z0), (r1, z1) in zip(rows, rows[1:]):
        for k in range(10): a, b = tau * (k + .5) / 10, tau * (k + 1.5) / 10; q = lambda g, r, z: V(math.sin(g) * r, math.cos(g) * r, z); m = (a + b) / 2; o = V(math.sin(m) * (z1 - z0), math.cos(m) * (z1 - z0), r0 - r1); f = [q(a, r0, z0), q(b, r0, z0), q(b, r1, z1), q(a, r1, z1)]; face(f, cell(tex, .2, .1, .5, .9), o)
can(((.24, 1.0), (.36, 1.04), (.36, 1.18), (.31, 1.21), (.30, 1.17)), "brass"); X, Z, w, h = AT["dial"]; p = [V(math.sin(tau * (k + .5) / 10) * .30, math.cos(tau * (k + .5) / 10) * .30, 1.17) for k in range(10)]
for i in range(4): f = [p[i], p[i + 1], p[8 - i], p[9 - i]]; face(f, [(X + 16 + 14.6 * v[0] / .30, Z + 16 - 14.6 * v[1] / .30) for v in f], (0, 0, 1), MATTE)
b = .075
for o, u, w_ in (((1, 0, 0), (0, 1, 0), (0, 0, 1)), ((-1, 0, 0), (0, 1, 0), (0, 0, 1)), ((0, 0, 1), (0, 1, 0), (1, 0, 0)), ((0, 0, -1), (0, 1, 0), (1, 0, 0)), ((0, 1, 0), (0, 0, 1), (1, 0, 0))): c = V(0, .42, 1.11); o, u, w_ = V(o) * b, V(u) * b, V(w_) * b; face([c + o - u - w_, c + o - u + w_, c + o + u + w_, c + o + u - w_], "lamp", o, MATTE)
done("gauge")
# the needle: from its axle at 0 up to .25, it looks along +z
for x0, x1, x2, o in ((-.035, 0, 0, (-1, 0, .6)), (.035, 0, 0, (1, 0, .6))): face([V(x0, -.06, 0), V(0, -.06, .03), V(0, .25, .012), V(0, .25, .012)], "needle", o, MATTE)
done("needle")
# ---- the fuse, .62 high: glass between two brass caps
hoop(6, ((.17, 0), (.17, .13), (.12, .16)), "brass"); hoop(6, ((.125, .15), (.125, .47)), "glass", GEM); hoop(6, ((.12, .46), (.17, .49), (.17, .60), (.10, .64)), "brass"); lid(6, .10, .64, "steel"); done("fuse")
# ---- the spring in two states, the same faces: let go (1.7 high) and pressed flat (.52); plates below and above
def spring(high, r, wire):
    n = 44; low, top = .06 + wire, high - .06 - wire; C = lambda i: V(math.cos(tau * i / 9) * r, low + (top - low) * i / n, math.sin(tau * i / 9) * r)
    for i in range(n):
        for j in range(4):
            def P(i, q): c = C(i); t = unit(C(i + .01) - C(i - .01)); a = unit(np.cross(V(0, 1, 0), t)); b = np.cross(t, a); return c + (a * math.cos(q) + b * math.sin(q)) * wire
            q0, q1 = tau * j / 4 + .785, tau * (j + 1) / 4 + .785
            if j == 1: q0, q1 = q1, q0                                                       # the lower edge first
            m = (P(i, q0) + P(i + 1, q0) + P(i, q1) + P(i + 1, q1)) / 4 - C(i + .5); u = (i % 4) / 4; face([P(i, q0), P(i + 1, q0), P(i + 1, q1), P(i, q1)], cell("steel", u, 0, u + .25, .9), m)
    for y0, y1 in ((0, .06), (high - .06, high)): hoop(8, ((r + .13, y0), (r + .13, y1)), "copper"); lid(8, r + .13, y1, "iron"); lid(8, r + .13, y0, "iron", -1)
spring(1.7, .36, .055); done("spring_long"); spring(.52, .42, .05); done("spring_flat")

# ---- one half of the hatch on the back of a gauntlet: it hinges at x = 0 and covers the glove towards -x, outside is -z, the fingers lie along +y
def slab(x0, x1, y0, y1, z0, z1, tex, cut=0., inside=None):
    """a plate between z0 (below) and z1 (outside, smaller by cut): its outside in cells, four edges, its inside"""
    lo_, hi_ = [V(x0, y0, z0), V(x1, y0, z0), V(x1, y1, z0), V(x0, y1, z0)], [V(x0 - cut, y0 + cut, z1), V(x1 + cut, y0 + cut, z1), V(x1 + cut, y1 - cut, z1), V(x0 - cut, y1 - cut, z1)]
    face(hi_, tex, (0, 0, -1)); face(lo_, inside or tex, (0, 0, 1), METAL, .8)
    for i in range(4): j = (i + 1) % 4; o = (lo_[i] + lo_[j]) / 2 - (lo_[0] + lo_[2]) / 2; f = [lo_[i], lo_[j], hi_[j], hi_[i]]; f = f if f[0][1] <= f[3][1] + 1e-6 else [f[3], f[2], f[1], f[0]]; face(f, cell(tex, .1, .6, .9, .95), o, METAL, .85)
slab(-.004, -.196, -.125, .125, 0, -.030, "brass", .012, "wind"); slab(-.036, -.170, -.092, .092, -.028, -.046, "copper", .010); slab(-.085, -.120, -.018, .018, -.045, -.058, "steel", .006)
for y in (-.085, .085): slab(.018, -.026, y - .026, y + .026, .010, -.040, "iron", .008)
done("hatch")

# ------------------------------------------------------------------ into Blender: an object each with its unwrapping and picture, the shade of joints baked by casting rays, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True); mat = bpy.data.materials.new("kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 48) ** 2), (i + .5) / 48)) for i in range(48)]
for m_, (name, faces) in enumerate(MODELS.items()):
    tree = BVHTree.FromPolygons([Vector(p) for f in faces for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(faces))]); size = max(p[1] for f in faces for p in f[0]); far = min(.45, .22 * size); done_ = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); hit = 0; a_ = x + (mid - x) * .15 + n * .008
            for g in golden: h = tree.ray_cast(Vector(a_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * (1 - .5 * min(1, 1.5 * hit / 48)))
        done_.append((p, uv, shade, prt, kind))
    MODELS[name] = done_; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in done_ for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(done_))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(done_):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 128, 1 - f[1][k][1] / 128); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 2.6 * m_; print(name, len(done_), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "sparkwright_kit.blend"))
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 32)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the Sparkwright's attacks. Written by docs/owner/art/follower_rework/sparkwright/kit/models.py (Blender), do not change by hand. {@link Props#thing} draws them. */", "final class SparkwrightModels {", "    private SparkwrightModels() {}", ""]
MODELS["spring"] = MODELS["spring_flat"]                            # a third one to mix the two states in: SparkwrightMoves.spring overwrites its corners
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name.upper()} = Props.read({len(faces)}, 1,\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
