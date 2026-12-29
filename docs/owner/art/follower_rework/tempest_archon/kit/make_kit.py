"""Models the solid things of the Tempest Archon's attacks in Blender: the banks of cloud of the great storm with the ruins and the torn sail in it, the serpent of weather (head, jaw, long body), the old north wind (face, cheeks, lids, lips, brows, moustache, beard lock, hair), and what the seven of the Unique need.
Unwraps them onto magic_kit_archon.png, bakes the soft shade of joints into the corners' colours, saves kit.blend beside this file and writes ArchonModels.java (drawn by ArchonMoves.soft and Props.thing).
  <python with bpy> make_kit.py <ArchonModels.java to write> <magic_kit_archon.png>
The plain modelling helpers (hull, loft, skin ...) and the export are shared with the Granite Warden's file (granite_warden/kit/make_kit.py, read, not changed). Blocks, y up, the front looks along +z."""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("# ================================================================== the lion"), src.index("# ------------------------------------------------------------------ into Blender"); TAIL = src[b:]
exec(src[:a].replace("HERE = os.path.dirname(os.path.abspath(__file__)); ", ""))
import mathutils
def face(f, uv, want, col=W, kind=MATTE):
    """one face whose outside looks along `want`"""
    f = [V(p) for p in f]; n = np.cross(f[2] - f[0], f[3] - f[1])
    if n @ V(want) < 0: o = (1, 0, 3, 2); f, uv, col = [f[i] for i in o], [uv[i] for i in o], (col if np.ndim(col[0]) == 0 else [col[i] for i in o])
    quad(f, uv, col, kind)
def turned(n, rows, cell, rep=1, col=W, kind=MATTE, out=1, v=None, a0=0., arc=1., c=(0, 0, 0), wob=None):
    """a turned piece through (radius, height) rows going up; the picture goes `rep` times round it"""
    x, y, w, h = AT[cell]; hs = [r[1] for r in rows]; lo, hi = min(hs), max(hs); wob = wob or (lambda a, yy: 1.)
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        v0, v1 = v[i] if v else ((y0 - lo) / max(1e-6, hi - lo), (y1 - lo) / max(1e-6, hi - lo))
        for k in range(n):
            p, q = a0 + T * arc * k / n, a0 + T * arc * (k + 1) / n; P = lambda g, r, yy: V(c) + V(math.sin(g) * r * wob(g, yy), yy, math.cos(g) * r * wob(g, yy)); m = (p + q) / 2; per = n / rep; u0 = (k % per) / per; u1 = min(1, u0 + 1 / per)
            face([P(p, r0, y0), P(q, r0, y0), P(q, r1, y1), P(p, r1, y1)], [(x + .15 + (w - .3) * u, y + h - .15 - (h - .3) * z) for u, z in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))], V(math.sin(m) * (y1 - y0), -(r1 - r0), math.cos(m) * (y1 - y0)) * out * (1 if y1 >= y0 else -1), col, kind)
def disc(n, r, yy, cell, up=1, col=W, kind=MATTE, c=(0, 0, 0)):
    x, y, w, h = AT[cell]; s = min(w, h); p = [V(c) + V(math.sin(T * k / n) * r, yy, math.cos(T * k / n) * r) for k in range(n)]; uv = [(x + w / 2 + math.sin(T * k / n) * (s / 2 - .3), y + h / 2 + math.cos(T * k / n) * (s / 2 - .3)) for k in range(n)]
    for i in range(n // 2 - 1): j = (i, i + 1, n - 2 - i, n - 1 - i); face([p[q] for q in j], [uv[q] for q in j], (0, up, 0), col, kind)
def tub(rows, cell, sides=5, **q): loft(path([(c, r, r) for c, r in rows], sides), cell, **q)
def bend(p, n=14):
    """a smooth way through a few places"""
    p = [V(x) for x in p]; o = []; N = len(p) - 1
    for i in range(n + 1):
        t = i / n * N; k = min(N - 1, int(t)); f = t - k; a, b, c, d = p[max(0, k - 1)], p[k], p[k + 1], p[min(N, k + 2)]; o.append(.5 * ((2 * b) + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f ** 3))
    return o
def lock(p, r, cell, n=7, sides=5, flat=.6, tone=(.78, 1.), up=(0, 0, 1)):
    """a tuft of hair, wool, wisp: it swells after the root and ends in a point; the picture runs along it, lighter to the tip"""
    P_ = bend(p, n); x, y, w, h = AT[cell]; ring = []
    for i, c in enumerate(P_):
        f = i / n; d = unit(P_[min(i + 1, n)] - P_[max(i - 1, 0)]); s = unit(np.cross(d, V(up)) + V(1e-4, 0, 0)); u = np.cross(s, d); q = r * (.55 + 1.5 * f) * (1 - f) ** .8 * 1.25 if f < 1 else 0.; q = max(q, .004); ring.append([c + (s * math.cos(T * j / sides) + u * math.sin(T * j / sides) * flat) * q for j in range(sides)])
    for i in range(n):
        for j in range(sides):
            k = (j + 1) % sides; f = [ring[i][j], ring[i][k], ring[i + 1][k], ring[i + 1][j]]; t0, t1 = mix(tone[0], tone[1], i / n), mix(tone[0], tone[1], (i + 1) / n)
            face(f, [(x + .3 + (w - .6) * a, y + .3 + (h - .6) * b) for a, b in ((i / n, j / sides), (i / n, (j + 1) / sides), ((i + 1) / n, (j + 1) / sides), ((i + 1) / n, j / sides))], sum(f) / 4 - (P_[i] + P_[i + 1]) / 2, [dusk(t0), dusk(t0), dusk(t1), dusk(t1)])
dusk = lambda t: mix(V(.40, .48, .80), W, min(1, max(0, (t - .55) / .45)))      # its shadows are blue, never grey
# ================================================================== clouds and living bodies: balls laid into each other, melted into one skin in Blender (voxel remesh, smoothing, decimation). The light is baked: white and warm on top and to the sun, blue-grey below
DARK, MID, TOP, SUNNY = V(.22, .29, .56), V(.58, .67, .93), V(1, 1, 1), V(1., .985, .93)
def sky(n, p, sun=(.62, .55, .45), low=0.):
    g = .46 + .50 * n[1] + .16 * (n @ unit(V(sun))) - low; c = mix(DARK, MID, min(1, max(0, g) / .42)) if g < .42 else mix(MID, TOP, min(1, (g - .42) / .34)); return mix(c, c * SUNNY, min(1, max(0, n @ unit(V(sun)) - .35) * 1.3))
def fold(p, cell, k=11.):
    """one unbroken picture over the whole body, folded back and forth inside its cell"""
    x, y, w, h = AT[cell]; f = lambda v, n: .4 + (n - .8) * abs((v * k / n) % 2 - 1); return x + f(p[0] * .8 + p[2] * .8 + 40, w), y + f(p[1] + p[2] * .3 - p[0] * .2 + 40, h)
def melt(blobs, faces, voxel=.1, soft=3, foot=None, paint=sky, cell="cloud", k=11., cut=None):
    """blobs: (place, radius or three radii). paint(normal, place) -> colour. cell: a name or a function of (normal, place)"""
    bm = bmesh.new()
    for c, r in blobs: r = V(r, r, r) if np.ndim(r) == 0 else V(r); bmesh.ops.create_icosphere(bm, subdivisions=3, radius=1, matrix=mathutils.Matrix.Translation(tuple(V(c))) @ mathutils.Matrix.Diagonal((*map(float, r), 1)))
    me = bpy.data.meshes.new("v"); bm.to_mesh(me); bm.free(); ob = bpy.data.objects.new("v", me); bpy.context.scene.collection.objects.link(ob)
    a_ = ob.modifiers.new("melt", "REMESH"); a_.mode = "VOXEL"; a_.voxel_size = voxel; s_ = ob.modifiers.new("soft", "SMOOTH"); s_.iterations = soft; s_.factor = .5; dg = bpy.context.evaluated_depsgraph_get(); n = len(ob.evaluated_get(dg).data.polygons)
    d_ = ob.modifiers.new("thin", "DECIMATE"); d_.ratio = min(1, faces / n * .92); dg = bpy.context.evaluated_depsgraph_get(); me2 = ob.evaluated_get(dg).to_mesh(); bm = bmesh.new(); bm.from_mesh(me2); bpy.data.objects.remove(ob)
    for v in bm.verts:
        if foot is not None and v.co.y < foot: v.co.y = foot + (v.co.y - foot) * .10
    if cut: bmesh.ops.delete(bm, geom=[f for f in bm.faces if cut(V(*f.calc_center_median()))], context="FACES")
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); bm.normal_update(); N = {v: unit(V(*v.normal)) for v in bm.verts}
    bmesh.ops.triangulate(bm, faces=bm.faces[:]); bmesh.ops.join_triangles(bm, faces=bm.faces[:], angle_face_threshold=1.0, angle_shape_threshold=1.6, cmp_seam=False, cmp_sharp=False, cmp_uvs=False, cmp_vcols=False, cmp_materials=False)
    for f in bm.faces:
        p = [V(*v.co) for v in f.verts]; m = sum(p) / len(p); c = cell(unit(V(*f.normal)), m) if callable(cell) else cell; uv = [fold(x, c, k) for x in p]; col = [paint(N[v], V(*v.co)) for v in f.verts]
        if len(p) == 3: p, uv, col = [*p, p[2]], [*uv, uv[2]], [*col, col[2]]
        quad(p, uv, col)
    bm.free()
def balls(way, r, step=.45):
    """a row of balls along a way; r: a function of 0..1"""
    p = bend(way, 40); o = []; l = 0.
    for i in range(41):
        q = r(i / 40); s = min(V(q, q, q) if np.ndim(q) == 0 else V(q)) * step
        if i == 0 or np.linalg.norm(p[i] - o[-1][0]) > s: o.append((p[i], q))
    return o
exec(open(os.path.join(HERE, "models_ultimate.py"), encoding="utf8").read())
if os.path.exists(os.path.join(HERE, "models_unique.py")): exec(open(os.path.join(HERE, "models_unique.py"), encoding="utf8").read())
exec(TAIL.replace("GraniteModels {", "ArchonModels {").replace("GraniteModels()", "ArchonModels()").replace("Granite Warden", "Tempest Archon").replace("granite_warden", "tempest_archon"))
