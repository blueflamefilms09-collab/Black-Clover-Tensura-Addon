"""Models the Tempest Dancer's solid things in Blender: the war fan in pieces so that it can fold (a gold rib with shoe and claw, a dark outer rib, the handle with rivet and tassel; same sizes as ../weapon/make_fan.py, fewer faces) and one frame of the
folding screen. Bakes the shade of joints and undersides into the corners, saves fandance_kit.blend beside this file and writes FandanceModels.java (drawn by Props.thing).
  <python with bpy> models.py <FandanceModels.java> <magic_kit_fandance.png>
Blocks. Fan pieces: 0 = the rivet, a rib lies along +y, the flat side looks along z. Frame: 0 = the foot of its left post, it reaches along +x."""
import base64, gzip, math, os, struct, sys
import bpy, numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
HERE = os.path.dirname(os.path.abspath(__file__)); V = lambda *a: np.array(a, float); unit = lambda v: v / max(1e-9, np.linalg.norm(v)); tau = 2 * math.pi; W = V(1, 1, 1); Q = []; MODELS = {}; K = 1.42 / 63.9      # blocks per unit of the weapon's own mesh
R = lambda x, y, w, h: lambda u, v: (x + .13 + (w - .26) * u, y + .13 + (h - .26) * v)
GOLD, HORN, WRAP, STEEL, HAIR, GEM = (R(*r) for r in ((96, 192, 32, 16), (128, 192, 32, 16), (160, 192, 32, 16), (192, 192, 32, 16), (96, 208, 32, 16), (128, 208, 16, 16)))
def quad(p, uv, col=W, kind=0, out=None):
    p, uv, col = [np.array(x, float) for x in p], list(uv), [np.array(c, float) for c in (col if np.ndim(col) == 2 else [col] * 4)]
    if out is not None and np.cross(p[2] - p[0], p[3] - p[1]) @ out < 0: p, uv, col = ([x[i] for i in (1, 0, 3, 2)] for x in (p, uv, col))
    if p[0][1] + p[1][1] > p[2][1] + p[3][1] + 1e-6: p, uv, col = ([x[i] for i in (2, 3, 0, 1)] for x in (p, uv, col))      # the lower edge first
    Q.append((p, uv, col, kind))
def loft(rings, uv, col=lambda i, k: W, kind=0, caps=()):
    """a skin over rings of corners; uv(i, k) for ring i and corner k"""
    rings = [[np.array(p, float) for p in r] for r in rings]; n = len(rings[0])
    for i in range(len(rings) - 1):
        m = sum(rings[i] + rings[i + 1]) / (2 * n)
        for k in range(n):
            j = (k + 1) % n; p = [rings[i][k], rings[i][j], rings[i + 1][j], rings[i + 1][k]]; quad(p, [uv(i, k), uv(i, k + 1), uv(i + 1, k + 1), uv(i + 1, k)], [col(i, k), col(i, j), col(i + 1, j), col(i + 1, k)], kind, sum(p) / 4 - m)
    for i in caps:
        r = rings[i]; out = sum(r) / n - sum(rings[1 if i == 0 else -2]) / n
        for k in range(1, n - 1, 2): quad([r[0], r[k], r[k + 1], r[(k + 2) % n]], [uv(i, 0), uv(i, 1), uv(i, 1), uv(i, 0)], W, kind, out)
box4 = lambda R_, w, h, x=0, z=0: [((x + a * w) * K, R_ * K, (z + b * h) * K) for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))]
dia = lambda R_, w, h, x=0: [((x + a * w) * K, R_ * K, b * h * K) for a, b in ((-1, 0), (0, 1), (1, 0), (0, -1))]
def done(name): MODELS[name] = list(Q); Q.clear()
def claw():
    loft([box4(19.6, .8, 1.), box4(22.4, 2.2, 1.35), box4(25.6, 1.9, 1.2)], lambda i, k: GOLD(k / 4, .9 - .4 * i), caps=(2,))
    rows = ((24.6, 0, 1.8, .8), (28.4, -.5, 2.2, .75), (32.0, .5, 1.6, .55), (35.0, 3.4, .10, .12)); e = lambda k: (1, .45, .0, .45)[k % 4]      # corner 0 = the inner edge: turquoise
    loft([dia(r, w, h, x) for r, x, w, h in rows], lambda i, k: STEEL(.1 + .27 * i, e(k)))
loft([box4(1.5, .8, .85), box4(20.5, 1.3, .85)], lambda i, k: GOLD(k / 4, .85 - .5 * i)); claw(); done("rib")
loft([box4(1.0, 1.0, 1.2), box4(12, 1.4, 1.3), box4(20.5, 1.65, 1.3)], lambda i, k: HORN(k / 4, .9 - .4 * i)); claw(); done("guard")
oc = lambda z, s: [(math.cos((k + .5) * tau / 8) * 3 * s * K, math.sin((k + .5) * tau / 8) * 3 * s * K, z * K) for k in range(8)]
loft([oc(-2.4, .72), oc(-1.4, 1), oc(1.4, 1), oc(2.4, .72)], lambda i, k: GOLD(k / 8, (.8, .3, .7, .1)[i]), caps=(0, 3))
for z in (1, -1):
    r = [(1.9, 0), (0, 2.4), (-1.9, 0), (0, -2.4)]
    for k in range(4): a, b = r[k], r[(k + 1) % 4]; q = V(a[0] + b[0], a[1] + b[1], 4 * z); quad([V(a[0], a[1], 2.2 * z) * K, V(b[0], b[1], 2.2 * z) * K, V(0, 0, 3.6 * z) * K, V(0, 0, 3.6 * z) * K], [GEM(.1 + .2 * k, .9 - .2 * k)] * 4, W, 2, q)
loft([box4(-3.6, 1.9, 1.9), box4(-1.6, 2.7, 1.9)], lambda i, k: GOLD(k / 4, .8 - .5 * i))
loft([[(math.cos((k + .5) * tau / 6) * 1.75 * K, y * K, math.sin((k + .5) * tau / 6) * 1.75 * K) for k in range(6)] for y in (-14, -3.4)], lambda i, k: WRAP(k / 6, 1 - i))
loft([box4(-15.4, 2.1, 2.1), box4(-13.8, 2.1, 2.1)], lambda i, k: GOLD(k / 4, .8 - .5 * i), caps=(0, 1)); loft([box4(-17.8, .9, .9), box4(-15.4, 1.4, 1.4)], lambda i, k: HORN(k / 4, .8 - .5 * i))
loft([box4(-21.6, 1.1, 1.1, .5), box4(-19.8, 1.1, 1.1, .4)], lambda i, k: GOLD(k / 4, .8 - .5 * i), caps=(1,)); loft([box4(-28.4, 2.3, 1.5, .8), box4(-21.4, .9, .9, .5)], lambda i, k: HAIR(k / 4, .95 - .9 * i), caps=(0,)); done("handle")
# ------------------------------------------------------------------ the frame of the screen: two lacquer posts with gold shoes and buds, two rails, a crest like a cloud on top. 1 wide, 2.3 high
def post(x):
    b = lambda y, w: [(x + a * w, y, c * w) for a, c in ((-1, -1), (1, -1), (1, 1), (-1, 1))]
    loft([b(0, .060), b(.17, .050)], lambda i, k: GOLD(k / 4, .9 - .6 * i), caps=(1,)); loft([b(.17, .036), b(2.22, .036)], lambda i, k: HORN(k / 4, .9 - .8 * i)); loft([b(2.20, .052), b(2.31, .058), b(2.44, .006)], lambda i, k: GOLD(k / 4, .9 - .4 * i))
def rail(rows, d):
    for (x0, a0, b0), (x1, a1, b1) in zip(rows, rows[1:]):
        for s in (1, -1): quad([V(x0, a0, s * d), V(x1, a1, s * d), V(x1, b1, s * d), V(x0, b0, s * d)], [GOLD(x0, .95), GOLD(x1, .95), GOLD(x1, .05), GOLD(x0, .05)], W, 0, V(0, 0, s))
        quad([V(x0, b0, d), V(x1, b1, d), V(x1, b1, -d), V(x0, b0, -d)], [GOLD(x0, .1)] * 2 + [GOLD(x1, .2)] * 2, W, 0, V(0, 1, 0)); quad([V(x0, a0, d), V(x1, a1, d), V(x1, a1, -d), V(x0, a0, -d)], [GOLD(x0, .9)] * 2 + [GOLD(x1, .9)] * 2, W, 0, V(0, -1, 0))
post(.05); rail([(.09, .14, .21), (.96, .14, .21)], .022); rail([(.09, 2.06, 2.13), (.28, 2.08, 2.20), (.50, 2.09, 2.36), (.74, 2.08, 2.20), (.96, 2.06, 2.13)], .024); done("frame")
post(.05); done("post")
# ------------------------------------------------------------------ into Blender: objects with their unwrapping, the shade baked, the scene saved with one fan put together
bpy.ops.wm.read_factory_settings(use_empty=True)
mat = bpy.data.materials.new("fandance_kit"); mat.use_nodes = True; nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]; vc = nt.nodes.new("ShaderNodeVertexColor"); vc.layer_name = "Col"; mx = nt.nodes.new("ShaderNodeMix"); mx.data_type = "RGBA"; mx.blend_type = "MULTIPLY"; mx.inputs[0].default_value = 1
im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(os.path.abspath(sys.argv[2])); im.interpolation = "Closest"; im.image.pack(); nt.links.new(im.outputs["Color"], mx.inputs[7]); nt.links.new(vc.outputs["Color"], mx.inputs[6]); nt.links.new(mx.outputs[2], bs.inputs["Base Color"])
golden = [unit(V(math.cos(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), math.sin(i * 2.39996) * math.sqrt(1 - ((i + .5) / 40) ** 2), (i + .5) / 40)) for i in range(40)]
def link(name, me, at=(0, 0, 0), turn=0.): ob = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(ob); ob.location = (at[0], -at[2], at[1]); ob.rotation_euler = (0, turn, 0)
for name, faces in MODELS.items():
    tree = BVHTree.FromPolygons([Vector(p) for f in faces for p in f[0]], [[4 * i + k for k in range(4)] for i in range(len(faces))]); out = []
    for p, uv, c, kind in faces:
        n = unit(np.cross(p[2] - p[0], p[3] - p[1])); mid = sum(p) / 4; shade = []
        for x, col in zip(p, c):
            t = unit(np.cross(n, V(.31, .87, .39))); b = np.cross(n, t); at_ = x + (mid - x) * .15 + n * .004; hit = 0
            for g in golden: h = tree.ray_cast(Vector(at_), Vector(t * g[0] + b * g[1] + n * g[2]), .15); hit += (1 - h[3] / .15) if h[0] is not None else 0
            shade.append(np.clip(col * (1 - .42 * min(1, 1.5 * hit / len(golden))), 0, 1))
        out.append((p, uv, shade, kind))
    MODELS[name] = out; me = bpy.data.meshes.new(name); me.from_pydata([(x[0], -x[2], x[1]) for f in out for x in f[0]], [], [[4 * i + k for k in range(4)] for i in range(len(out))]); uvl = me.uv_layers.new(name="UVMap"); cl = me.color_attributes.new("Col", "FLOAT_COLOR", "CORNER")
    for i, f in enumerate(out):
        for k in range(4): uvl.data[4 * i + k].uv = (f[1][k][0] / 256, 1 - f[1][k][1] / 256); cl.data[4 * i + k].color = (*f[2][k], 1)
    me.materials.append(mat); print(name, len(out), "faces", flush=True)
    if name in ("rib", "guard"): [link(f"{name}_{i}", me, (0, 1, 0), math.radians(-66 + 132 * i / 7)) for i in range(8) if (i in (0, 7)) == (name == "guard")]
    else: link(name, me, {"handle": (0, 1, 0), "frame": (1.4, 0, 0), "post": (2.36, 0, 0)}[name])
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "fandance_kit.blend"))
def text(faces): return base64.b64encode(gzip.compress(b"".join(struct.pack(">12h8h", *(int(round(v * 2000)) for x in f[0] for v in x), *(int(round(v * 16)) for x in f[1] for v in x)) + bytes(int(round(255 * v)) for x in f[2] for v in x) + bytes((0, f[3])) for f in faces), 9, mtime=0)).decode()
L = ["package com.newuniverse.nusmp.vfx.client.follower.magic;", "", "/** The solid things of {@link FandanceMoves}: a war fan in pieces, so that it folds, and the frame of the folding screen. Modelled in Blender, written by docs/owner/art/follower_rework/tempest_dancer/kit/models.py. Do not edit by hand. */", "final class FandanceModels {", "    private FandanceModels() {}", ""]
for name, faces in MODELS.items(): s = text(faces); L.append(f"    static final Props.Model {name.upper()} = Props.read({len(faces)}, 1,\n            " + "\n            + ".join(f'"{s[i:i + 230]}"' for i in range(0, len(s), 230)) + ");")
open(sys.argv[1], "w", encoding="utf8").write("\n".join(L) + "\n}\n")
