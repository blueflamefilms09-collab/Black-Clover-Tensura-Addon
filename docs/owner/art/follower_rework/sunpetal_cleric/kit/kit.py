"""Models the solid things of the Sunpetal Cleric's magic in Blender, unwraps them on magic_kit_sunpetal.png, bakes the soft shade of joints and corners into the corners' colours, saves kit.blend beside this file and writes SunpetalModels.java (drawn by Props.thing).
  <python with bpy> kit.py <SunpetalModels.java to write> <magic_kit_sunpetal.png>
Blocks. What grows has its foot at y 0 and grows along y; a flower looks along y, a bee flies along y, a cell looks along z. A face begins with its two lower corners, so it can be cut at any height."""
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
def done(name):
    global part
    MODELS[name] = list(Q); Q.clear(); part = 0


def cup(name, n, rows, turn=0., per=1., kind=LEAF, col=WHITE, start=0.):
    """petals side by side round a cup; the strip on the sheet shows per of its width on every side"""
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        e = len(rows) - 1
        for k in range(n):
            a, b = tau * (k + turn) / n, tau * (k + 1 + turn) / n; q = lambda g, r, y: V(math.cos(g) * r, y, -math.sin(g) * r); u = (start + k * per) % 1; u = u if u + per <= 1.001 else 0; quad([q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)], cell(name, u, 1 - (i + 1) / e, u + per, 1 - i / e), col, kind)
def dome(name, n, rows, turn=0., col=WHITE, kind=MATTE, edge=1.):
    """a round top seen from above: the picture lies flat over it; the last row is its middle"""
    big = rows[0][0]; x, y, w, h = AT[name]; uv = lambda g, r: (x + w / 2 + math.cos(g) * r / big * (w / 2 - .6) * edge, y + h / 2 + math.sin(g) * r / big * (h / 2 - .6) * edge)
    q = lambda g, r, y: V(math.cos(g) * r, y, -math.sin(g) * r); A = lambda k: tau * (k + turn) / n
    for (r0, y0), (r1, y1) in zip(rows, rows[1:]):
        if r1 > .001:
            for k in range(n): a, b = A(k), A(k + 1); quad([q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)], [uv(a, r0), uv(b, r0), uv(b, r1), uv(a, r1)], col, kind)
        else:
            for k in range(0, n, 2): a, b, c = A(k), A(k + 1), A(k + 2); quad([q(a, r0, y0), q(b, r0, y0), q(c, r0, y0), V(0, y1, 0)], [uv(a, r0), uv(b, r0), uv(c, r0), uv(0, 0)], col, kind)
def petal(name, rows, l, w, fold, bend, col=lambda v: WHITE, cols=2, flip=False):
    """a petal or leaf of two halves with a fold along the middle: it grows along y, z = the side that looks up"""
    at = lambda u, v: V(u * w, l * v, fold * w * abs(u) * (1 - .6 * v) + bend * l * (v - v * v * 1.55))
    for i in range(rows):
        for k in range(cols): u0, u1, v0, v1 = -1 + 2 * k / cols, -1 + 2 * (k + 1) / cols, i / rows, (i + 1) / rows; quad([at(u0, v0), at(u1, v0), at(u1, v1), at(u0, v1)], cell(name, k / cols, 1 - v1, (k + 1) / cols, 1 - v0), [col(v0), col(v0), col(v1), col(v1)], LEAF)
def egg(name, n, rows, sx=1., sz=1., half=False, col=WHITE, kind=MATTE):
    """a turned body through (radius, height) rows; half = only the side with z above 0"""
    e = len(rows) - 1; m = n // 2 if half else n
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        for k in range(m): a, b = -tau * k / n, -tau * (k + 1) / n; q = lambda g, r, y: V(math.cos(g) * r * sx, y, -math.sin(g) * r * sz); quad([q(b, r0, y0), q(a, r0, y0), q(a, r1, y1), q(b, r1, y1)], cell(name, (k + 1) / n, 1 - (i + 1) / e, k / n, 1 - i / e), col, kind)

# ------------------------------------------------------------------ the sunflower of the field: petals that stand out in two rows, a round face, a green back
cup("ring", 6, ((.24, .06), (.70, -.02)), .5, .5, col=WHITE * .80); cup("ring", 6, ((.26, .08), (.62, .17)), 0, .5)
dome("disc", 6, ((.35, .085), (.20, .175), (0, .19))); part = 1; cup("sepal", 6, ((.05, -.12), (.46, .045)), .25, .5, LEAF + FRONT, WHITE * .95)
done("HEAD")
# ------------------------------------------------------------------ the great flower: its face (a real dome with a rolled rim), its green back, one petal, one leaf
dome("disc", 14, ((1.0, -.02), (.96, .14), (.78, .24), (.52, .22), (.26, .27), (0, .31))); done("FACE")
cup("sepal", 12, ((.16, -.62), (.72, -.34), (1.30, .02)), 0, .5); cup("sepal", 12, ((.16, -.60), (.60, -.36), (1.02, -.04)), .5, 1 / 3, MATTE, WHITE * .72)
dome("sepal", 10, ((1.12, -.06), (.62, -.40), (.14, -.60)), col=WHITE * .62); Q[-20:] = [([p[j] for j in (1, 0, 3, 2)], [cell("stem", i % 8 / 8, .2, i % 8 / 8 + .1, .8)[j] for j in (0, 1, 2, 3)], c, pr, k) for i, (p, uv, c, pr, k) in enumerate(Q[-20:])]; done("BACK")
petal("petal", 3, 1.55, .37, .35, .16, lambda v: WHITE * (.80 + .20 * min(1, v * 2.5))); done("PETAL"); petal("low", 3, 1.75, .42, .28, .10, lambda v: WHITE * (.72 + .20 * min(1, v * 2))); done("PETAL_LOW")
petal("leaf", 3, 1., .42, .45, .30); done("LEAF"); petal("blade", 1, .5, .34, .3, .15); done("BLADE"); petal("leaf", 1, 1., .40, .45, .0); done("LEAF_SMALL")
# ------------------------------------------------------------------ the seed: plump and striped, and one of its halves with the pale kernel inside; the sprout that comes out of it
SEED = ((.001, 0), (.10, .06), (.205, .26), (.21, .46), (.13, .74), (.001, 1.)); egg("shell", 8, SEED, 1, .72); done("SEED")
egg("shell", 8, SEED, 1, .72, True); inner = len(Q); egg("cream", 8, [(r * .86, .04 + y * .92) for r, y in SEED], 1, .62, True, WHITE * .92)
for i in range(inner, len(Q)): p, uv, c, pr, k = Q[i]; Q[i] = ([p[j] for j in (1, 0, 3, 2)], [uv[j] for j in (1, 0, 3, 2)], c, pr, k)
done("HUSK")
for s in (1, -1): at = len(Q); petal("sprout", 2, .62, .26, .5, .35); Q[at:] = [([V(q[0] * .0 + s * (q[1] * .80) , .02 + q[1] * .42 + q[2] * .75, q[0] * s) for q in p], uv, c, pr, k) for p, uv, c, pr, k in Q[at:]]
at = len(Q); petal("sprout", 1, .26, .09, .3, .1); done("COTYL")
# ------------------------------------------------------------------ the bee: a round body with seven bands, a face with big eyes, feelers, six little feet; it flies along y, z = its back. The wings are light (SunpetalMoves.bee)
BODY = ((.001, -.50), (.16, -.42), (.33, -.20), (.385, .04), (.33, .24), (.20, .36)); egg("bee", 8, BODY, 1., .92); part = 1
HEADB = ((.20, .34), (.275, .42), (.24, .56), (.12, .63)); at = len(Q); egg("face", 8, HEADB, 1.05, .95, col=V(.95, .75, .55)); q = [V(-.16, .632, -.13), V(.16, .632, -.13), V(.16, .60, .16), V(-.16, .60, .16)]; quad([q[1], q[0], q[3], q[2]], cell("face")); Q[-1] = (*Q[-1][:4], LEAF)
for i in range(at, len(Q) - 1): p, uv, c, pr, k = Q[i]; Q[i] = (p, cell("bee", .1, .02, .4, .13), c, pr, k)
part = 2
for s in (1, -1): f = V(s * .07, .55, .15); quad([f, f + V(.030, 0, 0), f + V(s * .10 + .030, .22, .17), f + V(s * .10, .22, .17)], cell("bee", .1, .32, .3, .40), WHITE, LEAF + FINE)
for s in (1, -1):
    for y in (-.05, .12, .26): f = V(s * .19, y, -.27); quad([f, f + V(0, .05, 0), f + V(s * .06, .02, -.17), f + V(s * .06, -.03, -.17)], cell("bee", .1, .32, .3, .40), WHITE, LEAF + FINE)
done("BEE")
# ------------------------------------------------------------------ what springs up where the golden water goes: a daisy and a marigold, each on its stem with two leaves
for name, strip, r, heart, high in (("DAISY", "daisy", .20, .075, .46), ("MARIGOLD", "gold", .165, .07, .36)):
    way = [V(0, 0, 0), V(.03, high * .55, .02), V(0, high, 0)]; stem("stem", way, lambda k: .020 - .004 * k, 3, 20)
    for s in (1, -1): at = len(Q); petal("blade" if name == "MARIGOLD" else "leaf", 1, .24, .075, .3, .2); Q[at:] = [([V(s * (.01 + q[1] * .72), .05 + q[1] * .55 + q[2], q[0] * s) for q in p], uv, c, pr, k) for p, uv, c, pr, k in Q[at:]]
    part = 1; top = V(0, high, 0); at = len(Q); cup(strip, 6, ((heart * .8, .0), (r, .05)), 0, 1 / 3)
    if name == "MARIGOLD": cup(strip, 6, ((heart * .8, .02), (r * .78, .10)), .5, 1 / 3, col=V(1, .92, .8)); cup(strip, 4, ((heart * .5, .04), (r * .45, .13)), .2, 1 / 4, col=V(1, 1, .9))
    else: dome("heart", 6, ((heart, .01), (heart * .7, .055), (0, .07)))
    Q[at:] = [([q + top for q in p], uv, c, pr, k) for p, uv, c, pr, k in Q[at:]]; done(name)
# ------------------------------------------------------------------ one cell of wax: six walls with a rounded lip on both sides
hx = lambda k, r, z: V(math.sin(tau * k / 6) * r, math.cos(tau * k / 6) * r, z); IN, OUT, D = .76, 1.0, .46
def side(p, uv, look, col=WHITE):
    n = np.cross(p[2] - p[0], p[3] - p[1]); 
    if n @ look < 0: p, uv = [p[j] for j in (1, 0, 3, 2)], [uv[j] for j in (1, 0, 3, 2)]
    if (p[0][1] + p[1][1]) > (p[2][1] + p[3][1]) + 1e-6: p, uv = [p[j] for j in (2, 3, 0, 1)], [uv[j] for j in (2, 3, 0, 1)]
    quad(p, uv, col)
for k in range(6):
    u = cell("wax", (k % 3) / 3, 0, (k % 3 + 1) / 3, 1); lip = cell("wax", (k % 3) / 3, 0, (k % 3 + 1) / 3, .25); mid = (hx(k, 1, 0) + hx(k + 1, 1, 0)) / 2
    side([hx(k, IN, D), hx(k + 1, IN, D), hx(k + 1, IN, -D), hx(k, IN, -D)], u, -mid, WHITE * .86); side([hx(k, OUT, D * .82), hx(k + 1, OUT, D * .82), hx(k + 1, OUT, -D * .82), hx(k, OUT, -D * .82)], u, mid)
    for s in (1, -1): side([hx(k, IN, s * D), hx(k + 1, IN, s * D), hx(k + 1, OUT, s * D * .82), hx(k, OUT, s * D * .82)], lip, V(0, 0, s), V(1.08, 1.05, 1.))
done("CELL")
# ------------------------------------------------------------------ a clod of earth
n = 6; rows = ((.55, 0), (.95, .22), (.80, .55), (.30, .78)); pts = [[V(math.cos(tau * k / n) * r * (1 + .22 * math.sin(k * 5 + i * 3)), y * (1 + .2 * math.sin(k * 3 + i)), -math.sin(tau * k / n) * r * (1 + .22 * math.cos(k * 4 + i * 2))) for k in range(n)] for i, (r, y) in enumerate(rows)]
for i in range(3):
    for k in range(n): quad([pts[i][k], pts[i][(k + 1) % n], pts[i + 1][(k + 1) % n], pts[i + 1][k]], cell("soil", (k % 3) / 3, i / 3, (k % 3 + 1) / 3, (i + 1) / 3))
t = pts[3]; quad([t[0], t[1], t[2], t[3]], cell("soil")); quad([t[0], t[3], t[4], t[5]], cell("soil")); done("CLOD")

# ------------------------------------------------------------------ into Blender: one object each with its unwrapping, the shade of joints and corners baked, the scene saved
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("sunpetal kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; at = nt.nodes.new("ShaderNodeVertexColor"); at.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"]); nt.links.new(at.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
for m_, (name, faces) in enumerate(MODELS.items()):
    body = [f for f in faces if f[4] & 7 != LEAF]; tree = BVHTree.FromPolygons([Vector(p) for f in body for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(body))]) if body else None; far = {"FACE": .4, "BACK": .4, "CELL": .7, "CLOD": .5}.get(name, .12); out = []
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
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of the Sunpetal Cleric, modelled in Blender: docs/owner/art/follower_rework/sunpetal_cleric/kit/kit.py writes this file. Drawn by {@link Props#thing}. */", "final class SunpetalModels {", "    private SunpetalModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name} = Props.read({len(faces)}, {max(f[3] for f in faces) + 1},\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
