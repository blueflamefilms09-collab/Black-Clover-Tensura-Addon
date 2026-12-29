"""Models the solid things of the Thornbow Scout's magic in Blender, unwraps them on magic_kit_thornbow.png, bakes the soft shade of joints and corners into the corners' colours, saves kit.blend beside this file and writes ThornbowModels.java (drawn by Props.thing).
  <python with bpy> kit.py <ThornbowModels.java to write> <magic_kit_thornbow.png>
Blocks, y up. arrow: y 0 = its point. rib: y 0 = the ground, x = towards the middle of the cage. petals: y 0 = the foot, z = the inside. A face begins with its two lower corners, so it can be cut at any height."""
import base64, gzip, math, os, re, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); AT = eval(re.search(r"^AT = (\{.*?\})\n", open(os.path.join(HERE, "paint.py"), encoding="utf8").read(), re.S | re.M)[1])
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); mix = lambda a, b, k: a + (b - a) * k; tau = 2 * math.pi
MATTE, METAL, GEM, GLOW, LEAF = range(5); FINE, FRONT = 8, 16
WHITE = V(1, 1, 1); Q = []; MODELS = {}; part = 0
def quad(p, uv, col=WHITE, kind=MATTE): c = [V(col)] * 4 if np.ndim(col[0]) == 0 else [V(x) for x in col]; Q.append(([V(x) for x in p], [tuple(map(float, x)) for x in uv], c, part, kind))
def cell(n, u0=0, v0=0, u1=1, v1=1):
    """low left, low right, high right, high left; v 0 = the top of the picture"""
    x, y, w, h = AT[n]; X = lambda u: x + .3 + (w - .6) * u; Y = lambda v: y + .3 + (h - .6) * v; return [(X(u0), Y(v1)), (X(u1), Y(v1)), (X(u1), Y(v0)), (X(u0), Y(v0))]
def stem(name, pts, rad, n, seed=0., cols=None, kind=MATTE, tip=True):
    """a branch: a tube of n sides through the points, the bark runs along it"""
    pts = [V(p) for p in pts]; x0, y0, w, h = AT[name]; T = [unit(pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]) for i in range(len(pts))]; a = unit(np.cross(T[0], V(.13, .1, 1))); rings = []; l = seed; L = []
    for i, p in enumerate(pts):
        a = unit(a - T[i] * (a @ T[i])); b = np.cross(T[i], a); l += np.linalg.norm(p - pts[i - 1]) / .0625 if i else 0; L.append(l); r = rad(i / (len(pts) - 1)); rings.append([p + (a * math.cos(tau * k / n) + b * math.sin(tau * k / n)) * r for k in range(n)])
    for i in range(len(pts) - 1):
        for k in range(n):
            j = (k + 1) % n; v0, v1 = y0 + .4 + (h - .8) * k / n, y0 + .4 + (h - .8) * (k + 1) / n; c = (cols(i / (len(pts) - 1)), cols((i + 1) / (len(pts) - 1))) if cols else (WHITE, WHITE)
            f = [rings[i][k], rings[i][j], rings[i + 1][j], rings[i + 1][k]]; n_ = np.cross(f[2] - f[0], f[3] - f[1]); m = (pts[i] + pts[i + 1]) / 2; uv = [(L[i], v0), (L[i], v1), (L[i + 1], v1), (L[i + 1], v0)]
            if n_ @ (sum(f) / 4 - m) < 0: f, uv = [f[q] for q in (1, 0, 3, 2)], [uv[q] for q in (1, 0, 3, 2)]
            quad(f, uv, [c[0], c[0], c[1], c[1]], kind)
def thorn(p, d, r, l, n=3, kind=MATTE, lean=V(0, 0, 0)):
    d = unit(V(d)); a = unit(np.cross(d, V(.3, .2, .9))); b = np.cross(d, a); tip = V(p) + d * l + lean; q = [V(p) + (a * math.cos(tau * k / n) + b * math.sin(tau * k / n)) * r for k in range(n)]
    for k in range(n): quad([q[k], q[(k + 1) % n], tip, tip], cell("thorn", .1 + .3 * (k % 2), 0, .5 + .3 * (k % 2), 1), WHITE * (.92 + .08 * (k % 2)), kind)
def blade(name, foot, d, side, l, w, bend=0., rows=1, kind=LEAF, col=WHITE):
    """a leaf that arches: from its foot along d, w = half its width"""
    d, side = unit(V(d)), unit(V(side)); up = np.cross(side, d); at = lambda v: V(foot) + d * l * v + up * bend * math.sin(math.pi * .75 * v)
    for i in range(rows): v0, v1 = i / rows, (i + 1) / rows; quad([at(v0) - side * w, at(v0) + side * w, at(v1) + side * w, at(v1) - side * w], cell(name, 0, 1 - v1, 1, 1 - v0), col, kind)
def hoop(name, n, rows, turn=0., wrap=1, kind=MATTE, col=WHITE):
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        for k in range(n):
            a, b = tau * (k + turn) / n, tau * (k + 1 + turn) / n; q = lambda g, r, y: V(math.cos(g) * r, y, -math.sin(g) * r); e = len(rows) - 1; u = (k % (n // wrap)) / (n // wrap); quad([q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)], cell(name, u, 1 - (i + 1) / e, u + wrap / n, 1 - i / e), col, kind)
def done(name):
    global part
    MODELS[name] = list(Q); Q.clear(); part = 0

# ------------------------------------------------------------------ the thorn arrow, 2 long: a crooked twig that ends in one great thorn, small thorns along it, three leaves for feathers
way = lambda y: V(.030 * math.sin(y * 5.1), y, .026 * math.cos(y * 4.3))
thorn(way(.52), (0, -1, 0), .085, .52, 4); thorn(way(.50), (.9, .75, .2), .040, .20); thorn(way(.50), (-.85, .8, -.3), .040, .20)
stem("bark", [way(y) for y in (.46, .85, 1.25, 1.65, 2.)], lambda k: .040 + .012 * math.sin(k * 9), 4, 9)
thorn(way(.95), (.6, -.5, .7), .026, .13, kind=FINE); thorn(way(1.3), (-.7, -.5, .3), .026, .13, kind=FINE)
for k in range(3): a = tau * k / 3; o = V(math.cos(a), 0, math.sin(a)); f = way(1.55) + o * .03; quad([f, f + o * .20 + V(0, .16, 0), f + o * .19 + V(0, .56, 0), f + V(0, .44, 0)], [(cell("leaf")[0][0] + 23, 95), (127, 80), (118, 52), (104, 49)], (WHITE, WHITE * .9, WHITE)[k])
Q[-3:] = [(*q[:4], LEAF) for q in Q[-3:]]; done("ARROW")
# ------------------------------------------------------------------ a rib of the cage: two stems of bramble wound round each other, 4.4 high; the foot is upright, the end lies across the top
REACH, HIGH = 5.2, 4.4
def rib(s): g = s * math.pi / 2; return V(REACH * (1 - math.cos(g)) + .10 * math.sin(s * 17), HIGH * math.sin(g) * (1 - .0 * s), .42 * math.sin(s * 4.4) + .08 * math.sin(s * 21))
def tangent(s): return unit(rib(s + .01) - rib(s - .01))
thick = lambda s: .185 * (1 - s) ** .8 + .035
def beside(s, a, r): t = tangent(s); x = unit(np.cross(t, V(0, 0, 1))); y = np.cross(t, x); return rib(s) + (x * math.cos(a) + y * math.sin(a)) * r
part = 1; stem("bark", [rib(s) for s in np.linspace(0, 1, 13)], thick, 5, 0)
part = 2; stem("bark", [beside(s, 1 + s * 15, thick(s) * 1.05 + .07 * (1 - s)) if s > .02 else V(.30, 0, .20) for s in np.linspace(0, .86, 15)], lambda k: .10 * (1 - k) + .025, 4, 120, lambda k: V(.86, .98, .80))
part = 3
for i, s in enumerate(np.linspace(.09, .95, 13)): a = i * 2.4; o = beside(s, a, 1) - rib(s); thorn(rib(s) + o * thick(s) * .8, o + tangent(s) * -.35, .075 * (1 - .4 * s), .46 * (1 - .35 * s))
for i, s in enumerate((.16, .27, .40, .52, .63, .74, .84, .93)): a = i * 2.1 + .7; o = beside(s, a, 1) - rib(s); blade("rust" if i % 4 == 2 else "leaf", rib(s) + o * thick(s) * .7, o + tangent(s) * .5, np.cross(o, tangent(s)), .52, .24, .05, 1)
done("RIB")
# ------------------------------------------------------------------ the wild rose: one petal (cupped, its rim turned out), a small one, the golden heart
def petal(rows, cols, w=.52):
    at = lambda u, v: V(u * w * (1 + .06 * v), v - .06 * v * u * u, .16 * u * u * (1 - .5 * v) + .20 * math.sin(v * 2.0) * .55 - .34 * max(0, v - .62) ** 1.5)      # z = the inside
    for i in range(rows):
        for k in range(cols):
            u0, u1, v0, v1 = -1 + 2 * k / cols, -1 + 2 * (k + 1) / cols, i / rows, (i + 1) / rows; sh = lambda v: V(1, 1, 1) * (.86 + .14 * v); quad([at(u0, v0), at(u1, v0), at(u1, v1), at(u0, v1)], cell("petal", k / cols, 1 - v1, (k + 1) / cols, 1 - v0), [sh(v0), sh(v0), sh(v1), sh(v1)], LEAF)
petal(3, 2); done("PETAL"); petal(2, 1); done("PETAL_SMALL")
for s, y, g in ((1., .05, 0), (.60, .13, .8)): c, d = math.cos(g) * s * .5, math.sin(g) * s * .5; quad([V(-c + d, y, c + d), V(c + d, y, c - d), V(c - d, y, -c - d), V(-c - d, y, -c + d)], cell("heart"), WHITE, LEAF)
done("HEART")
thorn((0, 0, 0), (0, 1, 0), .16, 1, 4); done("THORN")
blade("leaf", (0, 0, 0), (0, 1, 0), (1, 0, 0), 1, .5, .10, 2); done("LEAF")
# ------------------------------------------------------------------ a piece of hedge, 1.5 wide and 2.4 high: a round, uneven body of leaves, sprays of leaves that stand out of its outline, two stems
rnd = lambda *a: (math.sin(sum(x * y for x, y in zip(a, (12.9898, 78.233, 37.719)))) * 43758.5453) % 1
W, H, D = .80, 2.4, .46
def bush(u, v, w):
    """u, w -1..1, v 0..1 -> a place on the rounded box, pushed in and out"""
    q = V(u, 0, w); m = max(abs(u), abs(w)); q = q * mix(1, m / max(1e-6, math.hypot(u, w)), .72); top = 1 - .42 * (max(0, v - .5) / .5) ** 2; lump = 1 + .20 * (rnd(round(u * 3), round(v * 8), round(w * 3)) - .5) + .10 * math.sin(v * 9 + u * 3 + w); return V(q[0] * W * top * lump, .06 + (H - .06) * v + (.10 * rnd(u, w) - .13 * (u * u + w * w)) * (v > .98), q[2] * D * top * lump)
def skin(f, nu, nv, wide, high):
    for i in range(nu):
        for j in range(nv):
            u0, u1, v0, v1 = i / nu, (i + 1) / nu, j / nv, (j + 1) / nv; c = lambda v: WHITE * (.74 + .34 * v) if high > 1.5 else WHITE * 1.; quad([f(u0, v0), f(u1, v0), f(u1, v1), f(u0, v1)], cell("hedge", u0 * wide / 2.4, 1 - v1 * high / 2.4, u1 * wide / 2.4, 1 - v0 * high / 2.4), [c(v0), c(v0), c(v1), c(v1)])
skin(lambda a, b: bush(2 * a - 1, b, 1), 3, 4, 1.6, 2.4); skin(lambda a, b: bush(1 - 2 * a, b, -1), 3, 4, 1.6, 2.4); skin(lambda a, b: bush(1, b, 1 - 2 * a), 2, 4, .95, 2.4); skin(lambda a, b: bush(-1, b, 2 * a - 1), 2, 4, .95, 2.4); skin(lambda a, b: bush(2 * a - 1, 1, 1 - 2 * b), 3, 2, 1.6, .95)
part = 1
for x0, x1, z, k in ((-.72, .02, .20, 0), (-.05, .72, -.16, .5), (-.40, .46, .02, .25)): quad([V(x0, 2.10, z), V(x1, 2.10, z), V(x1, 2.62 + k * .2, z * 1.3), V(x0, 2.62, z * 1.3)], cell("fringe"), WHITE, LEAF)
for s in (1, -1):
    for y0, z in ((.35, .1), (1.15, -.12)): p = [V(s * W * .92, y0, z), V(s * W * .92, y0 + .95, z), V(s * (W + .30), y0 + .95, z * 1.6), V(s * (W + .30), y0, z * 1.6)]; c = cell("fringe"); quad([p[0], p[3], p[2], p[1]], [c[1], c[2], c[3], c[0]], WHITE * .92, LEAF)
for i in range(14):                                                               # sprigs that stand out of it on all sides, so its outline is never a wall
    a = i * 2.4; v = .30 + .66 * rnd(i, 3); f = bush(math.cos(a), v, math.sin(a)); o = unit(V(math.cos(a) / W, .25 + .9 * (v > .8), math.sin(a) / D)); blade("leaf", f - o * .06, unit(o + V(.5 * (rnd(i, 1) - .5), .35, .5 * (rnd(i, 2) - .5))), unit(np.cross(o, V(0, 1, .3 * (rnd(i, 4) - .5)))), .40 + .12 * rnd(i, 5), .19, -.05)
part = 2; stem("bark", [V(-.3, -.1, 0), V(-.26, .3, 0)], lambda k: .07, 4); stem("bark", [V(.3, -.1, .05), V(.34, .3, .05)], lambda k: .06, 4, 30)
done("HEDGE")
# ------------------------------------------------------------------ the thistle: a stalk with spiny leaves, the closed head with its purple tuft, and the head that has burst and is full of silver down
stem("green", [V(.10 * math.sin(y * 2.2), y, .06 * math.sin(y * 3)) for y in (0, .4, .8, 1.2, 1.62)], lambda k: .085 - .015 * k, 5, 0, lambda k: V(.92, 1, .90))
for i, (y, l) in enumerate(((.12, 1.05), (.16, .95), (.20, 1.0), (.62, .72), (.86, .62), (1.12, .46))): a = i * 2.35; o = V(math.cos(a), 0, math.sin(a)); blade("spine", V(.10 * math.sin(y * 2.2), y, .06 * math.sin(y * 3)) + o * .05, o + V(0, .62, 0), np.cross(V(0, 1, 0), o), l, .24, -.16, 2)
for i, y in enumerate((.45, .75, 1.0, 1.35)): a = i * 2.4 + 1; o = V(math.cos(a), .1, math.sin(a)); thorn(V(.10 * math.sin(y * 2.2), y, .06 * math.sin(y * 3)) + o * .07, o, .03, .16, kind=FINE)
done("STALK")
BULB = ((.10, 0), (.44, .13), (.60, .42), (.50, .74), (.36, .92))
def spines(k0=0):
    for j, (r, y) in enumerate(((.53, .24), (.62, .46), (.52, .70))):
        for k in range(6): a = tau * (k + .5 * (j % 2)) / 6; o = V(math.cos(a), .25 + .2 * j, -math.sin(a)); thorn(V(math.cos(a) * r * .95, y, -math.sin(a) * r * .95), o, .035, .17, kind=FINE if j != 1 else MATTE)
hoop("bract", 8, BULB, 0, 1); spines(); part = 1
hoop("tuft", 8, ((.34, .84), (.47, 1.20), (.70, 1.62)), .5, 1, LEAF); hoop("tuft", 6, ((.20, .90), (.24, 1.35), (.36, 1.80)), 0, 1, LEAF, V(1, .92, 1.) * 1.); hoop("tuft", 8, ((.36, .82), (.66, 1.08), (.98, 1.28)), 0, 1, LEAF, V(.86, .80, .92)); done("HEAD")
hoop("bract", 8, ((.10, 0), (.46, .12), (.68, .36), (.80, .62), (.98, .80)), 0, 1, LEAF); spines(); part = 1; hoop("down", 8, ((.44, .30), (.60, .62), (.80, .92)), .5, 1, LEAF); hoop("down", 6, ((.16, .30), (.24, .66), (.34, 1.02)), 0, 1, LEAF); done("HUSK")
# ------------------------------------------------------------------ berries: a bunch for the open hand (the small ones on the wreaths are cut-outs of the sheet, "round")
def berry(c, r, n=8, m=4, kind=MATTE):
    for i in range(m):
        for k in range(n):
            q = lambda a, b: V(c) + V(math.cos(tau * a / n) * math.sin(math.pi * b / m), -math.cos(math.pi * b / m), -math.sin(tau * a / n) * math.sin(math.pi * b / m)) * r; quad([q(k, i), q(k + 1, i), q(k + 1, i + 1), q(k, i + 1)], cell("berry", .10 + .8 * (k % 3) / 3, 1 - (i + 1) / m, .10 + .8 * (k % 3 + 1) / 3, 1 - i / m), WHITE, kind)
for c, r in (((0, .10, 0), .115), ((.17, .09, .05), .10), ((-.15, .09, .08), .105), ((.03, .09, -.17), .10), ((-.06, .24, -.03), .10), ((.10, .23, -.02), .09)): berry(c, r)
part = 1; blade("leaf", (.05, .04, .05), (.8, .25, .7), (.7, 0, -.8), .42, .17, -.03); blade("leaf", (-.05, .04, -.05), (-.9, .2, -.3), (-.3, 0, .9), .42, .17, -.03); blade("rust", (0, .04, -.05), (.35, .25, -.9), (-.9, 0, -.35), .36, .15, -.03); done("BERRIES")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("thornbow kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
for m_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] & 7 != LEAF]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; far = {"RIB": .30, "HEDGE": .7, "HEAD": .35, "HUSK": .35}.get(name, .16); out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            if tree is None or kind & 7 == LEAF: shade.append(col); continue
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .012; hit = 0
            for g in golden: h = tree.ray_cast(Vector(at_), Vector(t * g[0] + b * g[1] + n * g[2]), far); hit += (1 - h[3] / far) if h[0] is not None else 0
            shade.append(col * mix(1, .50, min(1, 1.6 * hit / len(golden))))
        out.append((p, uv, shade, prt, kind))
    MODELS[name] = out; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location.x = 3 * m_; print(name, len(out), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "kit.blend"))
def text(faces):
    a = b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * min(1, max(0, v)))) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces); return base64.b64encode(gzip.compress(a, 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the Thornbow Scout, modelled in Blender: docs/owner/art/follower_rework/thornbow/kit/kit.py writes this file. Drawn by {@link Props#thing}. */", "final class ThornbowModels {", "    private ThornbowModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
