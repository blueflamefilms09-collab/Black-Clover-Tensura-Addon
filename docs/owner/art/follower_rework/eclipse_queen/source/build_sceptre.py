"""PREVIEW builder of the sceptre "Last Light of Totality" (writes only next to this folder, nothing into src/).
    <venv with bpy>/bin/python -B build_sceptre.py [--render <temp dir>]
Modelled in Blender's Python module (bpy meshes through tools/blender/bl_lib.py), unwrapped here, saved as .blend and exported from those meshes to the mod's weapon mesh text.
Its pixels are painted by this script (not baked). Units: 1 = one pixel; 32 = 1 block in the hand; y up the haft, 0 = its foot, front = +z."""
import math, os, sys
import bpy, numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(D, "..", "weapon"); os.makedirs(OUT, exist_ok=True); sys.dont_write_bytecode = True
sys.path.insert(0, os.path.join(D, *[".."] * 6, "tools", "blender")); import bl_lib as B
ID, TS, GRIP = "last_light_of_totality", 128, 15.5
hx = lambda *a: [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in a]
RAMP = {"gold": hx("6a3c12", "a0661c", "cf942f", "efbe4e", "ffe08a"), "ebony": hx("0c090d", "17121a", "241c26", "352b36", "4c404c"), "moon": hx("08060a", "100c13", "1b151f", "2b222f", "443746"),
        "fire": hx("c2500f", "ee8420", "ffb53c", "ffd873", "fff3c4"), "clear": hx("7cc4d8", "abe6f0", "ffd0e6", "eafbff", "ffffff"), "pale": hx("cbbcb4", "e2d6cf", "f4ece8", "fdf8f5", "ffffff"), "wrap": hx("2b1a16", "43291f", "5e3b2a", "7c5038", "9b6a48")}
CORE, MOON = np.array((0, 39.)), np.array((1.6, 38.0))                     # the sun, and the moon that has almost covered it
objs = []
def h01(*k):
    h = 2166136261
    for v in k: h = ((h ^ (int(round(v * 13)) & 0xFFFF)) * 16777619) & 0xFFFFFFFF
    h ^= h >> 13; return ((h * 1274126177) & 0xFFFFFFFF) / 0xFFFFFFFF
BOX = [(0, 1, 5, 4), (3, 2, 6, 7), (0, 3, 7, 4), (1, 2, 6, 5), (4, 5, 6, 7), (0, 1, 2, 3)]
def box(name, mat, c, size, rot=0., taper=1., group=0):
    """a block; rot turns it in the xy plane, taper < 1 narrows its top"""
    x, y, z = (s / 2 for s in size); V = []
    for sz in (-1, 1):
        for sx, sy in ((-1, -1), (1, -1), (1, 1), (-1, 1)): k = taper if sy > 0 else 1.; V.append((sx * x * k, sy * y, sz * z * (k if taper < 1 else 1)))
    # order: 0..3 back, 4..7 front
    F = [(0, 3, 2, 1), (4, 5, 6, 7), (0, 1, 5, 4), (3, 7, 6, 2), (0, 4, 7, 3), (1, 2, 6, 5)]
    a = math.radians(rot); V = [(c[0] + p[0] * math.cos(a) - p[1] * math.sin(a), c[1] + p[0] * math.sin(a) + p[1] * math.cos(a), c[2] + p[2]) for p in V]
    o = B.obj(name, V, F, None); o["mat"], o["group"] = mat, group; objs.append(o); return o
def disc(name, mat, c, r, depth):
    """a stepped, blocky disc: rows of equal width are one block"""
    n = int(r * 2); w = [2 * int(math.sqrt(max(0, r * r - (j + .5 - n / 2) ** 2)) + .5) for j in range(n)]; j = 0
    while j < n:
        k = j
        while k < n and w[k] == w[j]: k += 1
        if w[j]: box(f"{name}_{j}", mat, (c[0], c[1] + (j + k) / 2 - n / 2, 0), (w[j], k - j, depth))
        j = k
def stone(name, c, half, length, up=.33, mat="clear", group=0):
    """a clear stone: a double pyramid, thick part a third of the way up"""
    y = c[1] - length * (.5 - up); P = [(c[0] + half * math.cos(k * math.pi / 2), y, c[2] + half * math.sin(k * math.pi / 2)) for k in range(4)] + [(c[0], c[1] + length / 2, c[2]), (c[0], c[1] - length / 2, c[2])]
    o = B.obj(name, P, [(k, (k + 1) % 4, t) for t in (4, 5) for k in range(4)], None); o["mat"], o["group"] = mat, group; objs.append(o)

def model():
    B.reset(4) if hasattr(B, "reset") else None
    # haft: ebony, gold collars, a wrapped grip where the fist is, a clear stone at the foot
    box("haft_low", "ebony", (0, 6.5, 0), (2, 9, 2)); box("grip", "wrap", (0, 15.5, 0), (2.5, 9, 2.5)); box("haft_high", "ebony", (0, 25, 0), (2, 10, 2))
    for y, s, h in ((1.5, 3, 1), (10.5, 3.2, 1), (20.5, 3.2, 1), (29.5, 3, 1)): box(f"collar_{y}", "gold", (0, y, 0), (s, h, s))
    box("foot", "gold", (0, .5, 0), (2, 1, 2)); stone("foot_stone", (0, -2.6, 0), 1.5, 6, .72)
    box("neck", "gold", (0, 31, 0), (2, 2, 2.4))
    # the head: a burning sun, the black moon in front of it on both sides, pushed to one side so a crescent of fire stays free
    disc("sun", "fire", CORE, 7, 2); disc("moon", "moon", MOON, 6, 4.2)
    for a, l, w in ((170, 3.0, 2), (148, 5.0, 2.4), (128, 3.2, 2), (108, 6.6, 2.6), (88, 3.6, 2), (68, 2.6, 2), (194, 2.2, 2)):         # tongues of the corona: long where the light is free
        t = math.radians(a); d = np.array((math.cos(t), math.sin(t))); p = CORE + d * (6.4 + l / 2); box(f"ray_{a}", "fire", (p[0], p[1], 0), (w, l, 1.4), a - 90, .25)
    # the gold cradle: a crescent that carries both from below and rises in one long horn on the other side
    n = 13
    for i in range(n):
        u = i / (n - 1); a = math.radians(212 + 176 * u); r = 8.7 + .5 * math.sin(u * math.pi); w = .9 + 2.0 * math.sin(math.pi * min(1, u * .9 + .12)) ** .8; p = CORE + np.array((math.cos(a), math.sin(a))) * r; box(f"cradle_{i}", "gold", (p[0], p[1], 0), (w, 2.6, 2.6 - 1.0 * abs(2 * u - 1)), math.degrees(a), 1 if i < n - 1 else .3)
    # a drop of clear stone under the free side, and the small full moon that rests over the horn (group 3: it only turns about itself)
    box("link", "gold", (-6.6, 32.6, 0), (.8, 1.6, .8)); stone("drop", (-6.6, 29.4, 0), 1.1, 5, .66)
    m = (9.6, 44.6, 0)
    for k, s in enumerate(((3.6, 3.6, 1.8), (1.8, 3.6, 3.6), (3.6, 1.8, 3.6))): box(f"small_moon_{k}", "pale", m, s, group=3)
    return m

def paint(mat, p, n, w, h, i, j):
    """one pixel: p its place, n the outward side; hard steps of the ramp only"""
    L = 2.; edge = i in (0, w - 1) or j in (0, h - 1); lit = 0.
    if mat == "gold": L += (1 if n[1] > .4 or j == h - 1 else 0) - (1 if j == 0 or n[1] < -.4 else 0) + (1 if h01(*p, 1) > .86 else 0) + (.6 if n[0] < -.4 else 0)
    elif mat == "ebony":
        L += (1 if i == 0 else -1 if i == w - 1 else 0); side = 0 if n[2] > .5 else 1 if n[0] < -.5 else 2 if n[2] < -.5 else 3
        if 21 < p[1] < 29 and abs(n[1]) < .5 and (int(p[1]) + side * 2 + i) % 8 == 0: return RAMP["gold"][3], 0      # one thin gold line that winds up the haft
    elif mat == "wrap": q = (int(math.floor(p[1])) + (i if abs(n[2]) > .5 else i + 1)) % 3; L += 1 if q == 0 else -1 if q == 1 else 0
    elif mat == "moon":
        d = math.hypot(p[0] - MOON[0], p[1] - MOON[1])
        if abs(n[2]) > .5:
            q = (p[0] - MOON[0]) * -.8 + (p[1] - MOON[1]) * .6; L = 1 + (d > 4.4) + (1 if d > 4.4 and q > 2.6 else 0) + (1 if math.hypot(p[0] - MOON[0] - 1.5, p[1] - MOON[1] - 1.5) < 1.6 or math.hypot(p[0] - MOON[0] + 1.5, p[1] - MOON[1] + 2.4) < 1.1 else 0)
            if d > 5.2 and q > 3.2: return RAMP["fire"][3], .9              # the last bright edge
        else: L = 2 + (1 if n[0] < -.4 or n[1] > .4 else 0)
    elif mat == "fire":
        d = math.hypot(p[0] - CORE[0], p[1] - CORE[1]); L = 4 - max(0, (d - 5.6)) * .62 + (h01(*p, 3) - .5) * .9; lit = .85 if d < 9 else .6
    elif mat == "clear": L = 2.4 + 1.7 * (n[1] + n[0] * .6) + (h01(*p, 5) - .5); lit = .35
    elif mat == "pale": L = 3 + (h01(math.floor(p[0]), math.floor(p[1]), math.floor(p[2]), 9) > .3) - 2 * (h01(math.floor(p[0] * .7), math.floor(p[1] * .7), math.floor(p[2] * .7), 4) > .82); lit = .55
    return RAMP[mat][int(np.clip(round(L), 0, 4))], lit

def unwrap():
    """every face gets its own patch, one pixel per unit; triangles become quads with a doubled point"""
    skin, glo = np.zeros((TS, TS, 4), np.uint8), np.zeros((TS, TS, 4), np.uint8); x = y = row = 0; Q = []
    faces = []
    for o in objs:
        me = o.data; me.uv_layers.new(name="uv")
        for f in me.polygons:
            P = [np.array(me.vertices[v].co) for v in f.vertices]; n = np.array(f.normal)
            if len(P) == 3: P = P + [P[2]]
            # start so that the patch's v axis runs up the piece
            faces.append((o, f, P, n))
    def dims(P): return max(1, math.ceil(max(np.linalg.norm(P[1] - P[0]), np.linalg.norm(P[2] - P[3])) - .2)), max(1, math.ceil(max(np.linalg.norm(P[3] - P[0]), np.linalg.norm(P[2] - P[1])) - .2))
    def order(P):
        if np.allclose(P[2], P[3]): return P
        best = max(range(4), key=lambda k: ((P[(k + 3) % 4] - P[k]) + (P[(k + 2) % 4] - P[(k + 1) % 4]))[1] * 10 + ((P[(k + 3) % 4] - P[k]))[2]); return [P[(best + i) % 4] for i in range(4)]
    F = [(o, f, order(P), n) for o, f, P, n in faces]; F.sort(key=lambda q: -dims(q[2])[1])
    for o, f, P, n in F:
        w, h = dims(P)
        if x + w > TS: x, y, row = 0, y + row, 0
        assert y + h <= TS, "skin is full"
        for j in range(h):
            for i in range(w):
                u, v = (i + .5) / w, (j + .5) / h; p = (P[0] * (1 - u) + P[1] * u) * (1 - v) + (P[3] * (1 - u) + P[2] * u) * v; c, l = paint(o["mat"], p, n, w, h, i, j); r = y + h - 1 - j; skin[r, x + i] = (*c, 255)
                if l: glo[r, x + i] = (*c, int(255 * l))
        e = .02; uv = [(x + e, y + h - e), (x + w - e, y + h - e), (x + w - e, y + e), (x + e, y + e)]; lit = glo[y:y + h, x:x + w, 3].any(); Q.append((o["group"], P, uv, n, lit))
        for li in f.loop_indices:
            c = np.array(o.data.vertices[o.data.loops[li].vertex_index].co); k = min(range(4), key=lambda q: np.linalg.norm(P[q] - c)); o.data.uv_layers["uv"].data[li].uv = (uv[k][0] / TS, 1 - uv[k][1] / TS)
        x += w; row = max(row, h)
    Image.fromarray(skin).save(f"{OUT}/{ID}.png"); Image.fromarray(glo).save(f"{OUT}/{ID}_glow.png"); return Q

def export(Q, m):
    L = [f"# PREVIEW, not in the mod: docs/owner/art/follower_rework/eclipse_queen/source/build_sceptre.py (Blender {bpy.app.version_string})", "place 0.15000 0.13000 45.000 0.031250 0.000", f"gripxyz 0 {GRIP} 0", "orient manual", "glow FFFFFF 0.10 0.60 1.0", "orbit 3 %.3f %.3f %.3f 0.26 0.97 0 1.500 0.000 1" % m]; n = 0
    def line(l, P, uv, N): return f"q {l} " + " ".join("%.3f %.3f %.3f %.3f %.3f" % (*p, *t) for p, t in zip(P, uv)) + " %.4f %.4f %.4f" % tuple(N)
    for g, P, uv, N, lit in Q:
        L.append(line(g, P, uv, N)); n += 1
        if lit and g == 0: L.append(line(2, [p + N * .03 for p in P], uv, N)); n += 1
    L[0] += f"; {n} quads"; open(f"{OUT}/{ID}.txt", "w", newline="\n").write("\n".join(L) + "\n"); print("quads", n, "faces", len(Q)); assert n <= 2000

def blend():
    m = bpy.data.materials.new("sceptre"); m.use_nodes = True; nt = m.node_tree; b = nt.nodes["Principled BSDF"]; b.inputs["Roughness"].default_value = .55
    for f, sock, k in (("", "Base Color", 0), ("_glow", "Emission Color", 1)):
        t = nt.nodes.new("ShaderNodeTexImage"); t.image = bpy.data.images.load(f"{OUT}/{ID}{f}.png"); t.image.pack(); t.interpolation = "Closest"; nt.links.new(t.outputs[0], b.inputs[sock])
        if k: g = nt.nodes.new("ShaderNodeMath"); g.operation = "MULTIPLY"; g.inputs[1].default_value = .32; nt.links.new(t.outputs[1], g.inputs[0]); nt.links.new(g.outputs[0], b.inputs["Emission Strength"])
    for o in objs: o.data.materials.clear(); o.data.materials.append(m)
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=f"{OUT}/{ID}.blend", compress=True)

def render(tmp):
    from mathutils import Vector
    sc = bpy.context.scene; sc.render.engine = "CYCLES"; sc.cycles.device = "CPU"; sc.cycles.samples = 20; sc.cycles.use_denoising = False; sc.render.threads_mode = "FIXED"; sc.render.threads = 1; sc.view_settings.view_transform = "Standard"; sc.render.image_settings.file_format = "PNG"
    w = bpy.data.worlds.new("w"); sc.world = w; w.use_nodes = True; w.node_tree.nodes["Background"].inputs[0].default_value = (.045, .05, .068, 1); w.node_tree.nodes["Background"].inputs[1].default_value = 1
    for o in list(bpy.data.objects):
        if o.type in ("LIGHT", "CAMERA"): bpy.data.objects.remove(o)
    for d, e in (((-.5, -1, -1), 3.2), ((.8, -.5, -.6), 1.4), ((.2, -.6, 1), 2.4)): l = bpy.data.objects.new("l", bpy.data.lights.new("l", "SUN")); l.data.energy = e; l.rotation_euler = Vector(d).to_track_quat("-Z", "Y").to_euler(); sc.collection.objects.link(l)
    cam = bpy.data.objects.new("c", bpy.data.cameras.new("c")); sc.collection.objects.link(cam); sc.camera = cam; cam.data.type = "ORTHO"
    from mathutils import Matrix
    for name, yaw, scale, c, W, H in (("front", 0, 60, (0, 22.5, 0), 420, 900), ("three", 42, 60, (0, 22.5, 0), 420, 900), ("side", 90, 60, (0, 22.5, 0), 300, 900), ("back", 180, 60, (0, 22.5, 0), 420, 900), ("head", 24, 38, (1, 34.5, 0), 640, 900)):
        a = math.radians(yaw); f = Vector((math.sin(a), .12, math.cos(a))).normalized(); z = f; x = Vector((0, 1, 0)).cross(z).normalized(); y = z.cross(x); M = Matrix((x, y, z)).transposed().to_4x4(); M.translation = Vector(c) + f * 100; cam.matrix_world = M; cam.data.ortho_scale = scale if W < H else scale * W / H; sc.render.resolution_x, sc.render.resolution_y = W, H; sc.render.filepath = f"{tmp}/w_{name}.png"; bpy.ops.render.render(write_still=True)

if __name__ == "__main__":
    m = model(); Q = unwrap(); export(Q, m); blend()
    if "--render" in sys.argv: render(sys.argv[sys.argv.index("--render") + 1])
