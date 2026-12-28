"""Models the iron things of the Ironvine Duelist in Blender, bakes the soft shade of their corners, saves models.blend beside this file and writes IronvineModels.java.
  <python with bpy> models.py <IronvineModels.java> <magic_kit_ironvine.png>
Blocks. Every model stands on its root at 0 and grows along y; +z is its outer (front) side. Pattern: v3/magic/models/props.py; the kinds are those of Props.java."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); MATTE, METAL, GEM, GLOW, LEAF, FINE = 0, 1, 2, 3, 4, 8; tau = 2 * math.pi
V = lambda *a: np.array(a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); W1 = V(1, 1, 1); hx = lambda h: V((h >> 16 & 255) / 255, (h >> 8 & 255) / 255, (h & 255) / 255)
AT = {"in": (0, 0, 32, 32), "out": (32, 0, 32, 32), "leaf": (64, 0, 24, 32), "blade": (88, 0, 16, 64), "bark": (0, 32, 32, 32), "bloom": (32, 32, 16, 16), "soil": (48, 32, 16, 16), "glow": (64, 32, 16, 16), "bar": (32, 48, 24, 16)}
Q, MODELS, SOFT = [], {}, {}
def uv(n, u, v): x, y, w, h = AT[n]; return x + .1 + (w - .2) * u, y + .1 + (h - .2) * (1 - v)
def quad(p, t, c, kind=METAL): Q.append(([np.array(x, float) for x in p], t, [np.array(x, float) for x in (c if np.ndim(c[0]) else [c] * 4)], 0, kind))
def both(p, front, back, c, kind=METAL):
    """a thin plate: its front (towards +z when it stands upright) and its back with another picture"""
    quad(p, front, c, kind); i = (1, 0, 3, 2); c = c if np.ndim(c[0]) else [c] * 4; quad([p[k] for k in i], [back[k] for k in i], [c[k] for k in i], kind)
def done(name, soft=.35): MODELS[name] = list(Q); SOFT[name] = soft; Q.clear()
def tube(pts, r, sides=4, tex="bark", turn=.5, c=W1, reps=1.6, end=True):
    pts = [np.array(p, float) for p in pts]; ring = []; a = None
    for i, p in enumerate(pts):
        d = unit(pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]); a = unit(np.cross(d, V(.13, .21, 1)) if a is None else a - d * (a @ d)); b = np.cross(d, a); q = r[i] if np.ndim(r) else r
        tw = turn(i) if callable(turn) else turn; ring.append([p + (a * math.cos(tau * (k + tw) / sides) + b * math.sin(tau * (k + tw) / sides)) * q for k in range(sides)])
    for i in range(len(pts) - 1):
        for k in range(sides):
            m = (k + 1) % sides; u = lambda j: ((j % 2) * .5, (j % 2) * .5 + .5); v0, v1 = (i * reps / 4) % 1, (i * reps / 4) % 1 + .25 * min(1, reps); u0, u1 = u(k)
            quad([ring[i][k], ring[i][m], ring[i + 1][m], ring[i + 1][k]], [uv(tex, u0, v0), uv(tex, u1, v0), uv(tex, u1, min(1, v1)), uv(tex, u0, min(1, v1))], c)
    if end and sides == 4: quad(ring[-1], [uv(tex, *x) for x in ((0, 0), (.3, 0), (.3, .3), (0, .3))], c)

# ------------------------------------------------------------------ the petals of the great rose
def petal(name, wide, cup, bulge, lip, high=1.0, notch=.05, cols=4, rows=5):
    """wide: half its width; cup: how far it wraps round the heart (radians to each side); bulge: its belly; lip: how far the rim curls outward"""
    P = np.zeros((rows + 1, cols + 1, 3)); prof = lambda v: .26 + .74 * math.sin(min(1, v * 1.28) * math.pi / 2) ** .9 - .30 * max(0, (v - .74) / .26) ** 2
    for i in range(rows + 1):
        v = i / rows; w = wide * prof(v)
        for k in range(cols + 1):
            u = k / cols * 2 - 1; a = u * cup; rho = w / math.sin(max(.05, cup)); y = high * (v * (1 - .10 * u * u * v) - (notch if i == rows and k == cols // 2 else 0)); z = rho * (math.cos(a) - 1) + bulge * math.sin(math.pi * v * .86) + lip * max(0, (v - .55) / .45) ** 2 * (1 - .25 * u * u)
            if i == rows: y -= abs(lip) * .55
            P[i, k] = (rho * math.sin(a), y, z)
    shade = lambda v: W1 * (.50 + .50 * v)
    for i in range(rows):
        for k in range(cols):
            p = [P[i, k], P[i, k + 1], P[i + 1, k + 1], P[i + 1, k]]; T = lambda n: [uv(n, (k + a) / cols, (i + b) / rows) for a, b in ((0, 0), (1, 0), (1, 1), (0, 1))]; c = [shade((i + b) / rows) for b in (0, 0, 1, 1)]; both(p, T("out"), T("in"), c)
    HOT, DEEP = hx(0xFF9A3C), hx(0xFF3A0C)                                      # the red-hot rim, a skin of light over the edge on both sides
    for k in range(cols):
        for s in (1, -1):
            lift = lambda q, i, j: q + unit(np.cross(P[i, min(cols, j + 1)] - P[i, max(0, j - 1)], P[min(rows, i + 1), j] - P[max(0, i - 1), j])) * .012 * s
            p = [lift(P[rows - 1, k], rows - 1, k), lift(P[rows - 1, k + 1], rows - 1, k + 1), lift(P[rows, k + 1], rows, k + 1), lift(P[rows, k], rows, k)]; t = [uv("glow", *x) for x in ((0, 0), (1, 0), (1, .5), (0, .5))]; c = [DEEP * .35, DEEP * .35, HOT, HOT]
            if s < 0: p, t, c = ([x[j] for j in (1, 0, 3, 2)] for x in (p, t, c))
            quad(p, t, c, GLOW)
    done(name, .2)
petal("PETAL_HEART", .34, 1.35, .10, .03, .92, cols=4, rows=4); petal("PETAL_INNER", .46, .85, .16, .10); petal("PETAL_OUTER", .60, .62, .20, .34, 1.06)

# ------------------------------------------------------------------ a leaf of iron: folded along its rib, bent back at the point
def leaf(name, long, half, fold, bend, steps=4):
    pr = lambda v: math.sin(math.pi * min(1, v * .94 + .06) ** .78) * (1 - .15 * v) if v < 1 else 0.; mid = lambda v: V(0, long * v, bend * math.sin(math.pi * v * .9) - bend * .7 * v * v)
    for i in range(steps):
        a, b = i / steps, (i + 1) / steps
        for s in (1, -1):
            e = lambda v: mid(v) + V(s * half * pr(v), -.02 * long, -fold * pr(v)); p = [mid(a), e(a), e(b), mid(b)]; t = [uv("leaf", .5, a), uv("leaf", .5 + s * .5 * pr(a), a), uv("leaf", .5 + s * .5 * pr(b), b), uv("leaf", .5, b)]; c = [W1 * (.62 + .38 * x) for x in (a, a, b, b)]
            if s < 0: p, t, c = ([x[j] for j in (1, 0, 3, 2)] for x in (p, t, c))
            both(p, t, t, c)
    done(name, .15)
leaf("LEAF", 1.0, .23, .09, .16)

# ------------------------------------------------------------------ the shears: one leaf-shaped blade with its handle, and its mirror image. The rivet is at 0; the blade goes up, the edge that cuts is on the -x side
def shear(mirror):
    n = 7; L = 2.75; wide = lambda v: .07 + .47 * math.sin(math.pi * min(1, .10 + .90 * v) ** .72) if v < 1 else 0.; edge = lambda v: -.05 - .05 * math.sin(math.pi * v); ridge = lambda v: .06 + .34 * wide(v)
    for i in range(n):
        a, b = i / n, (i + 1) / n; cen = lambda v: .10 * math.sin(math.pi * v)
        for s in (1, -1):
            th = lambda v: .055 * s * (1 - .8 * v)
            E = lambda v: V(edge(v) + .05 * v, L * v, 0); M = lambda v: V(ridge(v) * (1 - v) + .05 * v - .02, L * v, th(v)); O = lambda v: V(max(wide(v), edge(v) + .05 * v) + cen(v) * .3 * (1 - v), L * v - .05 * math.sin(v * 9), 0)
            p = [E(a), M(a), M(b), E(b)]; t = [uv("blade", 1, a), uv("blade", .3, a), uv("blade", .3, b), uv("blade", 1, b)]; q = [M(a), O(a), O(b), M(b)]; r = [uv("leaf", .5, (a * 2) % 1), uv("leaf", 1, (a * 2) % 1), uv("leaf", 1, (a * 2) % 1 + .28), uv("leaf", .5, (a * 2) % 1 + .28)]
            r = [(x, max(.1, y)) for x, y in r]
            for P_, T_ in ((p, t), (q, r)):
                if s < 0: P_, T_ = ([x[j] for j in (1, 0, 3, 2)] for x in (P_, T_))
                quad(P_, T_, W1)
    # the handle: a vine that swings out, closes to a ring for the hand and ends in a curl
    H = [V(.0, .06, 0), V(-.10, -.22, 0), V(-.20, -.50, 0)] + [V(-.46 + .30 * math.cos(g), -.92 + .42 * math.sin(g), 0) for g in np.linspace(.75, -4.6, 10)]; tube(H, [.075, .075, .07] + [.06] * 8 + [.045, .02], 4)
    for (x, y, dx, dy) in ((-.17, -.40, .24, .10), (-.70, -.72, -.22, .20)): p = [V(x, y, .05), V(x + dx * .5 - dy * .35, y + dy * .5 + dx * .35, .10), V(x + dx, y + dy, .03), V(x + dx * .5 + dy * .35, y + dy * .5 - dx * .35, .10)]; p = p if np.cross(p[2] - p[0], p[3] - p[1])[2] > 0 else p[::-1]; t = [uv("leaf", *z) for z in ((.5, 0), (1, .5), (.5, 1), (0, .5))]; both(p, t, t, W1)
    if mirror:
        for i, (p, t, c, prt, k) in enumerate(Q): j = (1, 0, 3, 2); Q[i] = ([p[a] * (-1, 1, 1) for a in j], [t[a] for a in j], [c[a] for a in j], prt, k)
shear(False); done("SHEAR_R"); shear(True); done("SHEAR_L")
# the rivet: a small flower that lies on the joint (it looks along +z)
for s in (1, -1):
    for k in range(8):
        a, w = tau * k / 8, .20; o = lambda r, g, z: V(math.cos(g) * r, math.sin(g) * r, z * s); p = [o(.05, a, .10), o(.21, a - w, .09), o(.30, a, .13), o(.21, a + w, .09)]; t = [uv("in", *x) for x in ((.5, .1), (0, .6), (.5, 1), (1, .6))]; both(p, t, t, W1) if s > 0 else both(p[::-1], t[::-1], t[::-1], W1)
    q = [V(math.cos(tau * (k + .5) / 6) * .10, math.sin(tau * (k + .5) / 6) * .10, .11 * s) for k in range(6)]; top = V(0, 0, .19 * s)
    for k in range(6): p = [q[k], q[(k + 1) % 6], top, top]; t = [uv("bloom", *x) for x in ((.4, .4), (.6, .4), (.5, .55), (.5, .55))]; p, t = (p, t) if s > 0 else ([p[j] for j in (1, 0, 3, 2)], t); quad(p, t, W1 * 1.0, GEM)
done("RIVET", .1)

# ------------------------------------------------------------------ the trellis: one diamond of the lattice, and the frame with its arch
A, B = .335, .40
def bars(pts, half, deep, tex="bar", c=W1):
    """flat bars from corner to corner of a closed line, mitred"""
    n = len(pts); mid = sum(pts) / n; o = [p + unit(p - mid) * half * 1.35 for p in pts]; i_ = [p - unit(p - mid) * half * 1.35 for p in pts]; z = V(0, 0, deep)
    for k in range(n):
        m = (k + 1) % n; t = [uv(tex, 0, 0), uv(tex, 1, 0), uv(tex, 1, 1), uv(tex, 0, 1)]
        for p in ([o[m] + z, o[k] + z, i_[k] + z, i_[m] + z], [o[k] - z, o[m] - z, i_[m] - z, i_[k] - z], [o[k] + z, o[m] + z, o[m] - z, o[k] - z], [i_[m] + z, i_[k] + z, i_[k] - z, i_[m] - z]):
            nrm = np.cross(p[1] - p[0], p[3] - p[0]); ref = V(0, 0, p[0][2]) if abs(p[0][2] - p[2][2]) < 1e-6 else ((p[0] + p[1]) / 2 - mid) * (1 if np.allclose(p[0], o[k] + z) else -1); quad(p if nrm @ ref > 0 else [p[j] for j in (1, 0, 3, 2)], t, c)
bars([V(0, -B, 0), V(A, 0, 0), V(0, B, 0), V(-A, 0, 0)], .032, .030); done("CELL", .1)
for s in (1, -1):
    tube([V(1.06 * s, 0, 0), V(1.06 * s, 1.25, 0), V(1.06 * s, 2.45, 0)], .062, 4, "bark", .5, reps=4, end=False)
    Q_ = [V(1.06 * s, 2.40, 0), V(.92 * s, 2.72, 0), V(.55 * s, 2.93, 0), V(.12 * s, 2.96, 0), V(.10 * s, 2.80, 0), V(.24 * s, 2.72, 0)]; tube(Q_, [.062, .058, .052, .045, .04, .02], 4, end=False)          # the arch: two scrolls that meet
    tip = V(1.06 * s, 2.98, 0); base = [V(1.06 * s + math.cos(g) * .10, 2.52, math.sin(g) * .10) for g in (0, tau / 4, tau / 2, tau * 3 / 4)]          # the buds on the posts
    for k in range(4): quad([base[(k + 1) % 4], base[k], tip, tip], [uv("leaf", 0, 0), uv("leaf", 1, 0), uv("leaf", .5, 1), uv("leaf", .5, 1)], W1)
    for y, d in ((.62, 1), (1.45, -1), (2.12, 1)): c = V(1.06 * s, y, .06); e = V(d * .20 * s, .17, .06); w = V(-.08, .08 * d * s, .02); p = [c, c + e * .5 + w, c + e, c + e * .5 - w]; p = p if np.cross(p[2] - p[0], p[3] - p[1])[2] > 0 else p[::-1]; t = [uv("leaf", *z) for z in ((.5, 0), (1, .5), (.5, 1), (0, .5))]; both(p, t, t, W1, METAL + FINE)
for y in (.05, 2.42): bars([V(-1.06, y - .03, 0), V(1.06, y - .03, 0), V(1.06, y + .03, 0), V(-1.06, y + .03, 0)], .001, .035)
done("FRAME", .2)

# ------------------------------------------------------------------ the spike of the runners: two strands of iron twisted round each other to one needle, with leaves
N = 9
for s in (0, .5): tube([V(math.cos(tau * (s + i * .19)) * .085 * (1 - i / N) ** .8, 2.35 * (i / N) ** .92, math.sin(tau * (s + i * .19)) * .085 * (1 - i / N) ** .8) for i in range(N + 1)], [.085 * (1 - i / N) ** .7 + .004 for i in range(N + 1)], 4, "bark", end=False)
for i, (y, g) in enumerate(((.42, .3), (.78, 2.5), (1.12, 4.5), (1.45, .9), (1.74, 3.2))):
    o, w = V(math.cos(g), 0, math.sin(g)), V(-math.sin(g), 0, math.cos(g)); l = .46 - .05 * i; c = V(0, y, 0) + o * .05; e = c + o * l * .80 + V(0, l * .62, 0); m = c + o * l * .45 + V(0, l * .22, 0); k = l * .27
    for s in (1, -1): p = [c, m + w * k * s - V(0, .05, 0), e, m]; t = [uv("leaf", .5, 0), uv("leaf", .5 + .5 * s, .5), uv("leaf", .5, 1), uv("leaf", .5, .5)]; both(p, t, t, W1)
done("SPIKE", .2)
# a clod of earth
r = np.random.RandomState(3); lo = [V(x, 0, z) * (.8 + .4 * r.rand()) for x, z in ((-.16, .13), (.17, .15), (.15, -.14), (-.15, -.15))]; hi = [p * .55 + V(0, .13 + .07 * r.rand(), 0) for p in lo]
for k in range(4): m = (k + 1) % 4; quad([lo[k], lo[m], hi[m], hi[k]], [uv("soil", *x) for x in ((0, 0), (1, 0), (.8, .6), (.2, .6))], [W1 * .7, W1 * .7, W1, W1], MATTE)
quad(hi, [uv("soil", *x) for x in ((0, .4), (.7, .4), (.7, 1), (0, 1))], W1, MATTE); done("CLOD", .1)
# a thorn
q = [V(-.05, 0, 0), V(.03, 0, .05), V(.03, 0, -.05)]; tip = V(.05, .26, 0)
for k in range(3): p = [q[k], q[(k + 1) % 3], tip, tip]; quad(p, [uv("blade", *x) for x in ((.8, 0), (1, 0), (1, .5), (1, .5))], [W1 * .6, W1 * .6, W1, W1])
done("THORN", .1)

# ------------------------------------------------------------------ into Blender: one object each, unwrapped, the shade of joints baked
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("ironvine"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"]); bs.inputs["Metallic"].default_value = .7; bs.inputs["Roughness"].default_value = .4
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]; lines = []
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 32)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
for n_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] & 7 != GLOW]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]); out = []; far = SOFT[name]
    for p, t, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; sh = []
        for x, col in zip(p, c):
            if kind & 7 == GLOW: sh.append(col); continue
            a = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, a); o = x + (mid - x) * .2 + n * .02; hit = 0
            for g in golden: h = tree.ray_cast(Vector(o), Vector(a * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            sh.append(col * (1 - .45 * min(1, 1.6 * hit / len(golden))))
        out.append((p, t, sh, prt, kind))
    me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 128, 1 - f[1][k][1] / 128); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 3 * n_; print(name, len(out), "faces", flush=True)
    s = text(out); lines.append(f"    static final Props.Model {name} = Props.read({len(out)}, 1,\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "models.blend"))
open(sys.argv[1], "w", encoding="utf8").write("package com.newuniverse.nusmp.vfx.client.follower.magic;\n\n/** The iron things of the Ironvine Duelist, modelled in Blender: written by docs/owner/art/follower_rework/ironvine/kit/models.py, do not edit by hand. Drawn by {@link IronvineMoves} through {@link Props#thing}. */\nfinal class IronvineModels {\n    private IronvineModels() {}\n\n" + "\n".join(lines) + "\n}\n")
