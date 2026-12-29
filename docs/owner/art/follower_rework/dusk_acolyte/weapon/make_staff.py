"""Vesperlight, the Dusk Acolyte's crook (PREVIEW ONLY). Modelled in real Blender through its Python module (bpy, no window); the pixels are painted by this script.
Run with a Python that has bpy, numpy, pillow:  python -B make_staff.py [picture folder]     writes vesperlight.{blend,txt,png} + _glow.png; with a folder also the Cycles pictures w_*.png
Units: 32 = 1 block, one texel per unit. y up the staff in the mesh file (z in Blender). The crook lies in the x-y plane, its lantern hangs on the -x side."""
import math, os, sys
import bpy, numpy as np
from mathutils import Matrix, Vector
from PIL import Image
OUT = os.path.dirname(os.path.abspath(__file__)); ID = "vesperlight"; TS = 128
SHAFT = ["#15132a", "#201d3c", "#2e2a50", "#403b66", "#5a5482"]; METAL = ["#4c3f50", "#74626c", "#a08a8c", "#cbb4ac", "#f0dfd2"]
BLUE = ["#1f2a72", "#2d3f9c", "#4259c6", "#6a80e2", "#9aabf4"]; PALE = ["#7376ad", "#9698ca", "#b7b9e2", "#d3d5f2", "#ecedfc"]
WARM = ["#e58a4a", "#f7ab62", "#ffcb86", "#ffe4b2", "#fff6de"]; ICE = ["#5f86d8", "#86aef0", "#b4d4fb", "#dcefff", "#ffffff"]
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)
def rnd(*k):
    h = 2166136261
    for v in k: h = ((h ^ (int(v) & 0xFFFF)) * 16777619) & 0xFFFFFFFF
    h ^= h >> 13; return ((h * 1274126177) & 0xFFFFFFFF) / 0xFFFFFFFF
img, glo = np.zeros((TS, TS, 4), np.uint8), np.zeros((TS, TS, 4), np.uint8); shelf = [0, 0, 0]; cache = {}
def region(w, h, paint, side, seed):
    key = (w, h, paint.__name__, side, seed)
    if key in cache: return cache[key]
    if shelf[0] + w > TS: shelf[0], shelf[1], shelf[2] = 0, shelf[1] + shelf[2], 0
    x, y = shelf[0], shelf[1]; assert y + h <= TS, "sheet full"
    for j in range(h):
        for i in range(w):
            c, hot = paint(side, i, j, w, h, seed); img[y + j, x + i] = rgb(c)
            if hot: glo[y + j, x + i] = tuple(int(v * .38) for v in rgb(c)[:3]) + (255,)                      # added on top of the picture, so it stays warm and does not burn out to white
    shelf[0] += w; shelf[2] = max(shelf[2], h); cache[key] = (x, y); return x, y
# paints: s = which side round the piece, j counts from its far end
lvl = lambda k: max(0, min(4, int(k)))
def shaft(s, i, j, w, h, sd): return SHAFT[lvl(1 + (s % 3) + (rnd(i, j // 4, s, sd) > .7) - (rnd(i, j // 3, s, sd, 5) > .8))], False
def metal(s, i, j, w, h, sd): return METAL[lvl((2, 3, 2, 1, 1, 2)[s % 6] + (j == 0) - (j == h - 1 and h > 2) + (rnd(i, j // 3, s, sd) > .82))], False
def limb(s, i, j, w, h, sd): return METAL[lvl((1, 2, 1, 0, 0, 1)[s % 6] + (rnd(s, sd // 2, 3) > .62) + (i == 0 and s % 6 == 1))], False      # the crook: long quiet streaks, no bands across
def bright(s, i, j, w, h, sd): return METAL[lvl((3, 4, 3, 2, 2, 3)[s % 6] - (j == h - 1 and h > 1))], False
def cloth(s, i, j, w, h, sd): return BLUE[lvl(1 + s % 3 + (i == w // 2 and w > 2))], False
def silk(s, i, j, w, h, sd): return (METAL[3] if j == 0 else PALE[lvl(2 + (i % 2) - (j > h - 3) + (s % 2))]), False
def glass(s, i, j, w, h, sd): return WARM[lvl(sd)], True
def ice(s, i, j, w, h, sd): return ICE[lvl(1 + s % 4)], False

bpy.ops.wm.read_factory_settings(use_empty=True); mat = bpy.data.materials.new("skin"); mat.use_nodes = True; bpy.context.scene.render.engine = "CYCLES"
TOZ = Matrix.Rotation(math.pi / 2, 4, "X")
def solid(name, faces, centre=None):
    """faces: (four corners, w, h, paint, side, seed, outward hint); corner 0-1 runs along w at the near end, 2-3 at the far end. One Blender object each."""
    vs, fs, uvs = [], [], []
    for c, w, h, paint, side, seed, out in faces:
        c = [np.array(q, float) for q in c]; w, h = max(1, round(w)), max(1, round(h)); x, y = region(w, h, paint, side, seed); n = np.cross(c[2] - c[0], c[3] - c[1]); t = [(x + .02, y + h - .02), (x + w - .02, y + h - .02), (x + w - .02, y + .02), (x + .02, y + .02)]
        if n @ np.array(out, float) < 0: c, t = c[::-1], t[::-1]
        k = len(vs); vs += [Vector(q) for q in c]; fs.append((k, k + 1, k + 2, k + 3)); uvs += t
    me = bpy.data.meshes.new(name); me.from_pydata(vs, [], fs); L = me.uv_layers.new(name="UVMap")
    for i, (a, b) in enumerate(uvs): L.data[i].uv = (a / TS, 1 - b / TS)
    me.materials.append(mat); o = bpy.data.objects.new(name, me); bpy.context.scene.collection.objects.link(o); o.matrix_world = TOZ; return o
def sweep(name, pts, rad, paint, sides=6, seed=0, flat=1., ref=(0, 0, 1), caps=(True, True), spin=0., cache_seed=False):
    """one closed bar along a bent line: a ring of corners at every point, so no joint gapes. rad per point (0 = a sharp point), flat = its thickness along ref"""
    P = [np.array(p, float) for p in pts]; n = len(P); R = []; rad = [rad] * n if np.isscalar(rad) else rad
    for i, p in enumerate(P):
        d = P[min(n - 1, i + 1)] - P[max(0, i - 1)]; d /= np.linalg.norm(d); v = np.array(ref, float) - d * (np.array(ref, float) @ d); v /= np.linalg.norm(v); u = np.cross(d, v)
        R.append([p + (u * math.cos(a) + v * math.sin(a) * flat) * rad[i] for a in (math.tau * (k + .5) / sides + spin for k in range(sides))])
    F = []
    for i in range(n - 1):
        for k in range(sides):
            q = (k + 1) % sides; c = [R[i][k], R[i][q], R[i + 1][q], R[i + 1][k]]; m = sum(c) / 4 - (P[i] + P[i + 1]) / 2; w = max(np.linalg.norm(c[1] - c[0]), np.linalg.norm(c[2] - c[3])); F.append((c, w, np.linalg.norm(P[i + 1] - P[i]), paint, k, seed + (i if cache_seed else 0), m))
    for on, r, p, out in ((caps[0], R[0], P[0], P[0] - P[1]), (caps[1], R[-1], P[-1], P[-1] - P[-2])):
        if on and np.linalg.norm(r[0] - p) > .05:
            for k in range(0, sides - 2, 2): F.append(([r[0], r[k + 1], r[k + 2], r[(k + 3) % sides]], 2, 2, paint, 1, seed, out))
    return solid(name, F)
def ring(name, y, r, h, paint, seed=0, sides=6, x=0., z=0.): return sweep(name, [(x, y - h / 2, z), (x, y + h / 2, z)], r, paint, sides, seed)
def bez(*p, n=8):
    p = [np.array(q, float) for q in p]; return [sum(math.comb(len(p) - 1, i) * (1 - t) ** (len(p) - 1 - i) * t ** i * q for i, q in enumerate(p)) for t in np.linspace(0, 1, n + 1)]
def gem(name, c, r, up, down, paint, sides=4): return sweep(name, [(c[0], c[1] - down, c[2]), c, (c[0], c[1] + up, c[2])], [.05, r, .05], paint, sides, caps=(False, False))

# ---- shaft: dark, almost black dusk-wood, a hair thinner at the foot, silver-bronze rings and a pointed shoe
sweep("shaft", [(0, y, 0) for y in (3, 13, 23, 33, 43, 48)], [1.15, 1.3, 1.4, 1.4, 1.4, 1.35], shaft, 6, cache_seed=True)
sweep("shoe", [(0, 0, 0), (0, 1.6, 0), (0, 4.6, 0), (0, 5.4, 0)], [.3, 1.3, 1.9, 1.5], metal, 6)
for i, (y, r, h) in enumerate(((13.4, 1.95, 1.2), (15.6, 1.75, .8), (28.0, 1.95, 1.2), (38.2, 1.95, 1.2))): ring(f"ring{i}", y, r, h, bright if i % 2 == 0 else metal, i)
for s in range(4): a = math.tau * s / 4; u = np.array((math.cos(a), 0, math.sin(a))); sweep(f"leaf_low{s}", [u * 1.5 + (0, 13.8, 0), u * 2.3 + (0, 11.6, 0), u * 1.5 + (0, 8.8, 0)], [.9, .7, .05], metal, 4, 5, .6, ref=u)     # four small leaves down the shaft, as on the card
# ---- the collar over the fist: ring, crystal, four pointed leaves
ring("collar0", 42.6, 2.1, 1.2, bright, 1); ring("collar1", 47.0, 2.1, 1.1, metal, 2)
for s in range(4): a = math.tau * (s + .5) / 4; u = np.array((math.cos(a), 0, math.sin(a))); gem(f"stone{s}", tuple(u * 1.75 + (0, 44.8, 0)), .95, 1.3, 1.3, ice); v = np.array((math.cos(a + .785), 0, math.sin(a + .785))); sweep(f"leaf{s}", [v * 1.3 + (0, 47, 0), v * 2.8 + (0, 49.4, 0), v * 3.3 + (0, 53.0, 0)], [1.1, 1.0, .05], bright if s % 2 else metal, 4, 6, .55, ref=v)
# ---- the crook: one long S that leans to the head side, then rolls over to the far side; three curled thorn leaves on its back
C = bez((0, 47, 0), (.2, 53, 0), (5.0, 55, 0), (4.6, 63, 0), (4.0, 73.5, 0), (-5.0, 77.5, 0), (-10.2, 70.4, 0), n=13); n = len(C)
sweep("crook", C, [1.7 - .95 * (i / (n - 1)) ** 1.6 for i in range(n)], limb, 6, 3, cache_seed=True)
def thorn(name, i, side, L, lift, r): p, d = C[i], C[i + 1] - C[i]; d = d / np.linalg.norm(d); o = np.array((d[1], -d[0], 0)) * side; sweep(name, [p - d * 4.6, p + o * .7 - d * 1.2, p + o * (1.0 + L * .45) + d * 1.6, p + o * (1.0 + L * .95) + d * 2.2, p + o * (1.2 + L * 1.25) + d * lift], [.5, r, r * .95, r * .55, .05], bright, 4, 7, .75)
thorn("thorn0", 3, 1, 3.4, .2, 1.8); thorn("thorn1", 6, 1, 3.8, .2, 1.75); thorn("thorn2", 9, 1, 3.4, .4, 1.4)
E = C[-1]; sweep("curl", [E, E + (-1.5, -1.4, 0), E + (-3.0, -.9, 0), E + (-3.3, .7, 0)], [.8, .75, .55, .05], bright, 4, 8)
# a crystal on a fine chain inside the bow of the crook
K = C[9]; sweep("drop_chain", [K, K - (0, 5.4, 0)], .28, bright, 4, 1); gem("drop_bead", (K[0], K[1] - 2.6, 0), .7, .7, .7, metal); gem("drop", (K[0], K[1] - 6.6, 0), .95, 1.4, 2.6, ice)
# ---- the lantern: a crescent moon of warm glass in a cage, hung from the tip. It is the centrepiece: 15 units tall, the head of the follower is 16
R0, Z0 = 7.4, 3.0; T = np.array((E[0] - .6, E[1] - 12.6, 0)); m = 12
def moon(t, k, r=R0):
    """t 0..1 from the upper horn round the far side to the lower horn, k 0 = outer edge, 1 = inner edge"""
    a = math.radians(38 + 284 * t); b = math.radians(62 + 236 * t); return T + ((1 - k) * r * np.array((math.cos(a), math.sin(a), 0)) + k * (np.array((r * .43, 0, 0)) + r * .70 * np.array((math.cos(b), math.sin(b), 0))))
F = []; depth = lambda t: Z0 * math.sin(math.pi * (.06 + .88 * t)) ** .7 * .92
for i in range(m):
    a, b = i / m, (i + 1) / m; heat = lambda k: lvl(1.4 + 3 * math.sin(math.pi * (a + b) / 2) ** 2 * (1 - abs(k - .62)))
    for s in (1, -1):
        ks = (.06, .5, .94); zs = (.45, 1., .55)
        for j in range(2): P = lambda t, q: moon(t, ks[q], R0 - .3) + np.array((0, 0, s * depth(t) * zs[q])); F.append(([P(a, j), P(a, j + 1), P(b, j + 1), P(b, j)], 3, 3, glass, 0, lvl(heat(.3 + .4 * j)), (0, 0, s)))
    for q, o in ((0, 1), (2, -1)):
        c = [moon(t, ks[q], R0 - .3) + np.array((0, 0, s * depth(t) * zs[q])) for t, s in ((a, 1), (a, -1), (b, -1), (b, 1))]; mid = sum(c) / 4; F.append((c, 3, 3, glass, 1, lvl(heat(.4)), (mid - T) * o if o > 0 else (T + (R0 * .43, 0, 0)) - mid))
solid("moon_glass", F)
edge = lambda k, s, z, r: [moon(t, k, r) + np.array((0, 0, s * (depth(t) * z + .12))) for t in np.linspace(0, 1, m + 1)]
taper = lambda r: [r * (.35 + .65 * min(1, 5 * min(t, 1 - t))) for t in np.linspace(0, 1, m + 1)]
sweep("rim_out", edge(0, 0, 0, R0 + .1), taper(1.25), limb, 4, 9, 1.35, spin=math.pi / 4); sweep("rim_in", edge(1, 0, 0, R0), taper(1.0), limb, 4, 10, 1.45, spin=math.pi / 4)
for s in (1, -1):
    for i, (a, b) in enumerate(((.16, .30), (.36, .50), (.56, .70), (.76, .88), (.30, .16), (.50, .36), (.70, .56), (.88, .76))): sweep(f"lattice{s}{i}", [moon(t, k, R0) + np.array((0, 0, s * (depth(t) * z + .1))) for t, k, z in ((a, .04, .45), ((a + b) / 2, .5, 1.), (b, .96, .55))], .34, metal, 4, 2, caps=(False, False))
top, bot = T + (-.4, R0, 0), T + (-.4, -R0, 0); S = lambda n, y, r, p, k=6: sweep(n, [(top[0], a, 0) for a in y], r, p, k, 4)
S("cap", (top[1] - .3, top[1] + .7, top[1] + 1.5, top[1] + 2.4, top[1] + 3.2), [2.5, 2.3, 1.0, 1.4, .5], bright); S("hook", (top[1] + 3.0, E[1] - 1.2), .42, metal, 4)
S("foot", (bot[1] + .3, bot[1] - .7, bot[1] - 1.5, bot[1] - 2.3, bot[1] - 3.0), [2.3, 2.1, .9, 1.2, .4], bright); gem("moon_drop", (bot[0], bot[1] - 4.3, 0), .9, 1.3, 2.7, ice)
# ---- a dusk-blue cloth knotted under the hand, two ends and a pale tassel
ring("knot", 24.4, 2.2, 2.6, cloth, 1); sweep("knot_over", [(-2.0, 25.8, 1.6), (0, 24.6, 2.5), (1.9, 23.2, 1.6)], [.9, 1.2, .9], cloth, 4, 2, .8)
def ribbon(name, pts, w, ref): sweep(name, pts, w, cloth, 4, 3, .28, ref=ref, spin=math.pi / 4)
ribbon("tail0", [(-1.5, 24.4, 1.8), (-3.4, 20.8, 2.6), (-4.0, 16.4, 2.4), (-6.0, 12.2, 2.9)], [1.2, 1.9, 2.0, 1.7], (.3, 0, 1)); ribbon("tail1", [(1.2, 23.6, 2.0), (2.2, 20.4, 2.9), (2.0, 16.8, 3.1)], [1.1, 1.7, 1.5], (-.2, 0, 1))
sweep("tassel_cord", [(-2.0, 24, -1.6), (-2.4, 20.8, -2.0)], .3, bright, 4, 1); sweep("tassel", [(-2.4, 21.2, -2.0), (-2.4, 20.0, -2.0), (-2.4, 15.4, -2.0)], [.7, 1.1, 1.5], silk, 6, 2)

I = {}
for n, a in (("", img), ("_glow", glo)):
    p = os.path.join(OUT, ID + n + ".png"); Image.fromarray(a).save(p); I[n] = bpy.data.images.load(p); I[n].pack()
nt = mat.node_tree; bs = nt.nodes["Principled BSDF"]
for n, sock in (("", "Base Color"), ("_glow", "Emission Color")): t = nt.nodes.new("ShaderNodeTexImage"); t.image = I[n]; t.interpolation = "Closest"; nt.links.new(t.outputs["Color"], bs.inputs[sock])
bs.inputs["Emission Strength"].default_value = 1.2; bs.inputs["Roughness"].default_value = .75; bpy.context.view_layer.update()
base, hot = [], []
for o in bpy.context.scene.objects:                          # exported from the Blender objects, not from the lists above
    me, M = o.data, TOZ.inverted() @ o.matrix_world
    for f in me.polygons:
        nr = (M.to_3x3() @ f.normal).normalized(); P = [M @ me.vertices[v].co for v in f.vertices]; U = [me.uv_layers[0].data[l].uv for l in f.loop_indices]
        row = " ".join(f"{p.x:.3f} {p.y:.3f} {p.z:.3f} {t[0] * 128:.3f} {(1 - t[1]) * 128:.3f}" for p, t in zip(P, U)) + f" {nr.x:.4f} {nr.y:.4f} {nr.z:.4f}"; base.append("q 0 " + row); cx, cy = (int(sum(v) / 4 * TS) for v in zip(*[(t[0], 1 - t[1]) for t in U]))
        if glo[cy, cx, 3]: hot.append("q 2 " + row)
ys = [float(l.split()[k]) for l in base for k in (3, 8, 13, 18)]; LEN = max(ys) - min(ys); SC = 1.28 / 64 / LEN * 70; k = math.cos(math.pi / 4)
open(os.path.join(OUT, ID + ".txt"), "w", newline="\n").write("\n".join([f"# PREVIEW, not in the mod: docs/owner/art/follower_rework/dusk_acolyte/weapon/make_staff.py; {len(base + hot)} quads", f"place {.5 - LEN * SC / 2 * k:.5f} {.5 - LEN * SC / 2 * k:.5f} 45.000 {SC:.6f} 0.000", "gripxyz 0 33 0", "orient manual", "glow FFD9A0 0.10 0.45 0.8"] + base + hot) + "\n")
bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(OUT, ID + ".blend")); print("quads", len(base) + len(hot), "length", round(LEN, 2), "low", min(ys), "sheet", shelf); assert len(base) + len(hot) <= 1500
if len(sys.argv) > 1:                                        # pictures, orthographic, Cycles on the processor
    sc = bpy.context.scene; sc.cycles.samples = 24; sc.cycles.use_denoising = False; sc.view_settings.view_transform = "Standard"; w = bpy.data.worlds.new("w"); sc.world = w; w.use_nodes = True; w.node_tree.nodes["Background"].inputs[0].default_value = (.13, .14, .20, 1); w.node_tree.nodes["Background"].inputs[1].default_value = 1.6; sc.render.threads_mode = "FIXED"; sc.render.threads = 1
    for d, e in (((.5, .8, -1), 3.2), ((-.8, .2, -.5), 1.3)): l = bpy.data.objects.new("sun", bpy.data.lights.new("sun", "SUN")); l.data.energy = e; l.rotation_euler = Vector(d).to_track_quat("-Z", "Y").to_euler(); sc.collection.objects.link(l)
    cam = bpy.data.objects.new("cam", bpy.data.cameras.new("cam")); cam.data.type = "ORTHO"; sc.collection.objects.link(cam); sc.camera = cam
    for n, yaw, pitch, cz, size, W, H in (("front", 0, 0, 37, 84, 420, 900), ("three", 40, 10, 37, 84, 420, 900), ("side", 90, 0, 37, 84, 300, 900), ("head", 18, 6, 61, 37, 760, 900)):
        a, b = math.radians(yaw), math.radians(pitch); v = Vector((math.sin(a) * math.cos(b), -math.cos(a) * math.cos(b), math.sin(b))); cam.location = Vector((-3 if n != "side" else 0, 0, cz)) + v * 100; cam.rotation_euler = (-v).to_track_quat("-Z", "Y").to_euler(); cam.data.ortho_scale = size; sc.render.resolution_x, sc.render.resolution_y = W, H; sc.render.filepath = os.path.join(sys.argv[1], f"w_{n}.png"); bpy.ops.render.render(write_still=True)
