"""Models the Mistwalker's solid things in Blender: the grey heron in its parts (body with folded wings, legs, head, one open wing for each side) and two clumps of reeds with cattails. Bakes the soft shade of joints and undersides into the
corners, saves models.blend beside this file and writes MistwalkerModels.java (drawn by Props.thing; the neck of the heron bends, so MistwalkerMoves builds it itself).
  <python with bpy> models.py <MistwalkerModels.java> <magic_kit_mistwalker.png>
Blocks. The heron looks along +z, y 0 = the ground; head: 0 = where the neck goes in; wings: 0 = the shoulder, they reach along +x and -x. Corners of a face: the lower edge first, seen from outside against the clock."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); V = lambda *a: np.array(a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); tau = 2 * math.pi; mix = lambda a, b, k: a + (b - a) * k
MATTE, GEM, LEAF, FINE = 0, 2, 4, 8; W = V(1, 1, 1); Q = []; MODELS = {}
R = lambda x, y, w, h: lambda u, v: (x + .13 + (w - .26) * u, y + .13 + (h - .26) * v)                   # a piece of the sheet: u, v 0..1
FEATHER, NECK, WING, LEG, BEAK, HEAD, CREST, REED, STEM, VELVET, PLUME = (R(*r) for r in ((0, 0, 64, 32), (64, 0, 64, 32), (0, 32, 64, 48), (64, 32, 12, 32), (80, 32, 40, 10), (80, 44, 32, 20), (80, 66, 32, 8), (0, 84, 128, 12), (0, 98, 128, 6), (0, 108, 32, 16), (40, 106, 40, 20)))
def quad(p, uv, col=W, kind=MATTE, out=None):
    p, uv, col = [np.array(x, float) for x in p], list(uv), [np.array(c, float) for c in (col if np.ndim(col) == 2 else [col] * 4)]
    if out is not None and np.cross(p[2] - p[0], p[3] - p[1]) @ out < 0: p, uv, col = ([x[i] for i in (1, 0, 3, 2)] for x in (p, uv, col))
    if p[0][1] + p[1][1] > p[2][1] + p[3][1] + 1e-6: p, uv, col = ([x[i] for i in (2, 3, 0, 1)] for x in (p, uv, col))      # the lower edge first
    Q.append((p, uv, col, 0, kind))
def loft(rows, n, uv, col=lambda i, k: W, kind=MATTE, turn=.5):
    """a skin over rings (middle, half width, half height, the two directions). uv(i, k) for ring i and corner k"""
    at = lambda i, k: rows[i][0] + rows[i][3] * math.cos(tau * (k + turn) / n) * rows[i][1] + rows[i][4] * math.sin(tau * (k + turn) / n) * rows[i][2]
    for i in range(len(rows) - 1):
        m = (rows[i][0] + rows[i + 1][0]) / 2
        for k in range(n):
            p = [at(i, k), at(i, k + 1), at(i + 1, k + 1), at(i + 1, k)]; quad(p, [uv(i, k), uv(i, k + 1), uv(i + 1, k + 1), uv(i + 1, k)], [col(i, k), col(i, k + 1), col(i + 1, k + 1), col(i + 1, k)], kind, sum(p) / 4 - m)
def along(pts):
    """rings across a line of (point, half width, half height); the width stays level"""
    p = [np.array(q[0], float) for q in pts]; out = []
    for i, q in enumerate(pts): d = unit(p[min(i + 1, len(p) - 1)] - p[max(i - 1, 0)]); x = unit(np.cross(V(0, 1, 0), d)) if abs(d[1]) < .98 else V(1, 0, 0); out.append((p[i], q[1], q[2], x, np.cross(d, x)))
    return out
def done(name): MODELS[name] = list(Q); Q.clear()
# ------------------------------------------------------------------ the heron. The body: from the tail to the breast like a boat, wings folded over it, plumes at the breast and over the back
B = along([((0, 1.62, -1.02), .07, .02), ((0, 1.76, -.80), .17, .07), ((0, 1.93, -.50), .30, .23), ((0, 2.08, -.14), .37, .34), ((0, 2.22, .20), .35, .36), ((0, 2.38, .46), .25, .28), ((0, 2.52, .60), .15, .17)])
low = lambda i, k: mix(V(.62, .68, .78), W, clamp_(.5 + .62 * math.sin(tau * (k + .5) / 8)))
clamp_ = lambda x: max(0., min(1., x))
loft(B, 8, lambda i, k: FEATHER(k / 8, .98 - .16 * i), low)
for s in (1, -1):
    X = lambda x, y, z: V(x * s, y, z)
    rows = [((.20, 2.44, .34), (.33, 2.20, .40), (.29, 1.99, .30)), ((.27, 2.43, .02), (.44, 2.12, .06), (.38, 1.82, .0)), ((.24, 2.27, -.38), (.41, 1.97, -.36), (.35, 1.70, -.40)), ((.13, 2.02, -.84), (.27, 1.80, -.86), (.24, 1.60, -.84)), ((.05, 1.72, -1.34), (.11, 1.64, -1.36), (.12, 1.55, -1.30))]
    for i in range(4):                                         # the folded wing, a curved shield that ends in dark feathers over the tail
        for j in range(2): p = [X(*rows[i][j + 1]), X(*rows[i + 1][j + 1]), X(*rows[i + 1][j]), X(*rows[i][j])]; f = WING if i > 1 else FEATHER; uv = [f(*(((ii - 2) / 2 * .5 + .45, .34 + .5 * jj / 2) if i > 1 else (.1 + .4 * jj + .0, .1 + .32 * ii))) for ii, jj in ((i, j + 1), (i + 1, j + 1), (i + 1, j), (i, j))]; quad(p, uv, [W * c for c in ((.80, .80, 1, 1) if j else (1, 1, 1.0, 1.0))], MATTE, V(s, .3, 0))
    p = [X(*rows[0][2]), X(*rows[0][2]), X(*rows[0][1]), X(*rows[0][0])]; quad(p, [FEATHER(0, 0)] * 4, W * .9, MATTE, V(0, 0, 1))
for k, (x, z, h) in enumerate(((0, .60, .60), (-.12, .50, .50), (.12, .50, .50))): quad([V(x - .10, 2.36 - h, z + .10), V(x + .10, 2.36 - h, z + .10), V(x + .12, 2.42, z), V(x - .12, 2.42, z)], [PLUME(.02 + .3 * k, 1), PLUME(.32 + .3 * k, 1), PLUME(.32 + .3 * k, 0), PLUME(.02 + .3 * k, 0)], W, LEAF, V(0, 0, 1))
done("body")
# the legs: feathered thigh, the heel that bends back, a long shank, three toes in front and one behind
for s, dz in ((1, .06), (-1, -.10)):
    x = .17 * s; loft(along([((x, 1.98, -.06), .15, .17), ((x, 1.66, -.02 + dz * .3), .105, .12), ((x, 1.34, .02 + dz * .5), .045, .05)]), 5, lambda i, k: FEATHER(.1 + k / 12, .1 + .3 * i), lambda i, k: W * (.78 + .08 * i))
    loft(along([((x, 1.40, .02 + dz * .5), .042, .042), ((x, .98, -.13 + dz), .040, .040), ((x, .93, -.13 + dz), .060, .062), ((x, .86, -.11 + dz), .040, .040), ((x, .06, .02 + dz), .036, .036)]), 4, lambda i, k: LEG((k % 4) / 4, (0, .3, .34, .4, 1)[i]))
    for a, l in ((-.55, .34), (0, .42), (.55, .34), (math.pi, .20)):
        o, e = V(x, .055, .02 + dz), V(x + math.sin(a) * l, .012, .02 + dz + math.cos(a) * l); w = V(math.cos(a), 0, -math.sin(a)) * .036; t = V(0, .05, 0)
        for q in (w, -w): quad([o + q * 1.2 - V(0, .045, 0), e, e, o + t], [LEG(.1, 0), LEG(.1, .5), LEG(.6, .5), LEG(.6, 0)], W, MATTE, q + V(0, .03, 0))
done("legs")
# the head: narrow, flat on top, the black band from the eye into two long plumes, a beak like a dagger
H_ = along([((0, -.10, -.16), .075, .075), ((0, 0, -.04), .115, .125), ((0, .055, .13), .130, .135), ((0, .045, .30), .105, .105), ((0, .015, .43), .060, .062)]); zz = [-.16, -.04, .13, .30, .43]
def side(i, k): y = H_[i][0][1] + math.sin(tau * (k + .5) / 8) * H_[i][2]; return HEAD((zz[i] + .16) / .59, .5 - (y - .045) / .30)
loft(H_, 8, side, lambda i, k: W * (.86 if math.sin(tau * (k + .5) / 8) < -.5 else 1))
tip = V(0, -.06, 1.42)
for s in (1, -1):                                              # upper and lower bill, ridge, edge
    r, e, b = V(0, .080, .36), V(.062 * s, .012, .38), V(0, -.050, .36); quad([e, tip, tip, r], [BEAK(0, .45), BEAK(1, .4), BEAK(1, .1), BEAK(0, 0)], W, MATTE, V(s, .5, 0)); quad([b, tip, tip, e], [BEAK(0, 1), BEAK(1, .8), BEAK(1, .6), BEAK(0, .6)], W, MATTE, V(s, -.6, 0))
for x, l, d in ((.03, .78, -.24), (-.03, .62, -.10)):
    p0, p1, p2 = V(x, .13, .02), V(x * 1.6, .15, -.30), V(x * 2.4, .15 + d, -.30 - l * .7)
    for a, b, wa, wb, u in ((p0, p1, .035, .030, 0), (p1, p2, .030, .004, .5)): t = V(0, 1, .25); quad([a - t * wa, b - t * wb, b + t * wb, a + t * wa], [CREST(u, 1), CREST(u + .5, 1), CREST(u + .5, 0), CREST(u, 0)], W, LEAF, V(1, 0, 0))
done("head")
# an open wing: a shoulder, an elbow that rises, a hand that hangs a little; its feathers are cut out of the picture
for s in (1, -1):
    U = [0, .16, .34, .52, .70, .86, 1.]; X = [0, .36, .80, 1.26, 1.72, 2.12, 2.50]; Y = [0, .20, .36, .40, .32, .16, -.06]; Z = [.10, .20, .26, .22, .12, -.02, -.20]; L_ = [.62, .92, 1.10, 1.20, 1.26, 1.28, 1.10]
    pt = lambda i, j: V(X[i] * s, Y[i] + (.03, 0, -.10)[j] - .03 * (j == 2) * i / 6, Z[i] - L_[i] * (0, .36, 1)[j])
    for i in range(6):
        for j in range(2): quad([pt(i, j + 1), pt(i + 1, j + 1), pt(i + 1, j), pt(i, j)], [WING(U[i], (0, .36, 1)[j + 1]), WING(U[i + 1], (0, .36, 1)[j + 1]), WING(U[i + 1], (0, .36, 1)[j]), WING(U[i], (0, .36, 1)[j])], W, LEAF)
    loft([(V(X[i] * s, Y[i], Z[i]), .055 * (1 - .11 * i), .045 * (1 - .11 * i), V(0, 0, 1), V(0, 1, 0)) for i in range(7)], 4, lambda i, k: FEATHER(i / 7, .2 + .1 * k), lambda i, k: W * 1.0)
    done("wing_l" if s > 0 else "wing_r")
# ------------------------------------------------------------------ reeds: every leaf is a folded blade that leans over, cattails on straight stems
RNG = np.random.RandomState(4)
def blade(x, z, a, h, w, lean):
    o, side_ = V(math.cos(a), 0, math.sin(a)), V(-math.sin(a), 0, math.cos(a)); n = 4
    c = [V(x, 0, z) + V(0, 1, 0) * h * (math.sin(k * 1.25) / math.sin(1.25)) + o * lean * h * k ** 2.1 for k in np.linspace(0, 1, n + 1)]; ww = [w * .7, w, w * .88, w * .56, .003]
    for i in range(n):
        for g in (1, -1): f = lambda j, e: c[j] + side_ * ww[j] * e + o * (-.35 * ww[j] * abs(e)); quad([f(i, 0), f(i, g), f(i + 1, g), f(i + 1, 0)], [REED(i / n, .5), REED(i / n, .5 + .5 * g), REED((i + 1) / n, .5 + .5 * g), REED((i + 1) / n, .5)], [W * (.62 + .1 * i)] * 2 + [W * (.72 + .1 * i)] * 2, LEAF, o)
def cattail(x, z, h, dx, dz, thick=.075):
    p = lambda k: V(x + dx * k * k, h * k, z + dz * k * k); st = lambda a, b, r0, r1: loft([(p(k), r, r, V(1, 0, 0), V(0, 0, 1)) for k, r in ((a, r0), ((a + b) / 2, (r0 + r1) / 2), (b, r1))], 4, lambda i, k: STEM(.3 * i + .1, (k % 4) / 4), lambda i, k: W * (.7 + .15 * i + .1 * (a > .5)))
    st(0, .78, .028, .020); loft([(p(k), r, r, V(1, 0, 0), V(0, 0, 1)) for k, r in ((.735, .012), (.755, thick), (.93, thick), (.955, .012))], 6, lambda i, k: VELVET(k / 6, (0, .06, .94, 1)[i]), lambda i, k: W * (.8 + .1 * i)); loft([(p(k), r, r, V(1, 0, 0), V(0, 0, 1)) for k, r in ((.95, .014), (1.03, .003))], 4, lambda i, k: STEM(.7 + .2 * i, (k % 4) / 4))
for a, h, w, l, x, z in ((.2, 1.75, .062, .34, .08, .02), (1.5, 1.45, .055, .40, .02, .09), (2.5, 1.95, .064, .26, -.08, .05), (3.7, 1.30, .054, .46, -.09, -.04), (4.6, 1.65, .058, .32, 0, -.10), (5.6, 1.10, .050, .50, .09, -.07)): blade(x, z, a, h, w, l)
cattail(.03, .03, 2.45, .16, .05); cattail(-.10, -.02, 2.02, -.20, .08, .066); done("reeds")
for a, h, w, l, x, z in ((.9, 1.25, .054, .36, .06, .02), (2.4, 1.50, .056, .30, -.05, .05), (3.9, 1.00, .050, .52, -.04, -.05), (5.4, 1.38, .054, .38, .05, -.05)): blade(x, z, a, h, w, l)
cattail(0, 0, 1.82, .10, -.10, .066); done("reeds_low")
# ------------------------------------------------------------------ into Blender: objects with their unwrapping, the shade baked, the scene saved with the parts put together
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("mistwalker_kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; vc = nt.nodes.new("ShaderNodeVertexColor"); vc.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(im.outputs["Alpha"], bs.inputs["Alpha"]); nt.links.new(vc.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
PLACE = {"head": (0, 3.62, .62), "wing_l": (3.2, 2.35, .3), "wing_r": (2.6, 2.35, .3), "reeds": (-3, 0, 0), "reeds_low": (-4.6, 0, 0)}
for name, faces in MODELS.items():
    tree = BVHTree.FromPolygons([Vector(p) for f in faces for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(faces))]); out = []
    for p, uv, c, prt, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .014; hit = 0
            for g in golden: h = tree.ray_cast(Vector(at_), Vector(t * g[0] + b * g[1] + n * g[2]), .45); hit += (1 - h[3] / .45) if h[0] is not None else 0
            shade.append(np.clip(col * mix(1, .62 if kind & 7 != LEAF else .8, min(1, 1.5 * hit / len(golden))), 0, 1))
        out.append((p, uv, shade, prt, kind))
    MODELS[name] = out; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 128, 1 - f[1][k][1] / 128); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); x, y, z = PLACE.get(name, (0, 0, 0)); ob.location = (x, -z, y); print(name, len(out), "faces", flush=True)
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "models.blend"))
def text(faces): return base64.b64encode(gzip.compress(b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 32)) for x in f[1] for v in x)) + bytes(int(round(255 * v)) for x in f[2] for v in x) + bytes((f[3], f[4])) for f in faces), 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of {@link MistwalkerMoves}: the parts of the grey heron and two clumps of reeds. Modelled in Blender, written by docs/owner/art/follower_rework/mistwalker/kit/models.py. Do not edit by hand. */", "final class MistwalkerModels {", "    private MistwalkerModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name.upper()} = Props.read({len(faces)}, 1,\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
