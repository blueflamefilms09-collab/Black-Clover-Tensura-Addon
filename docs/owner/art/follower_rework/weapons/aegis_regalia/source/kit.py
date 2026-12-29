"""Pixel-weapon kit, run with Blender's Python module (bpy 5.3, headless). Geometry: Blender meshes edited with bmesh (bevel, extrude, clip).
Skins: a texel bake. Every face group gets a chart whose pixels are aligned to the model axes; each texel is shaded from its 3D position with ray-cast
occlusion and light spill (mathutils BVHTree) and snapped to a short colour ramp, so the result is pixel art and not a smooth render.
Mesh space is the mod's: x right, y up along the weapon, z toward the viewer of the front."""
import math, os, re
import bpy, bmesh
import numpy as np
from mathutils import Vector
from mathutils.bvhtree import BVHTree
from PIL import Image

D = 2.0                      # texels per mesh unit
TO = [0.0, 0.0]               # set for the painter: direction (right, up) from the pixel to the nearest convex edge
OBJ = []                     # (blender object, layer)


def reset():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    OBJ.clear()


def h(*k):
    """Deterministic 0..1 hash."""
    x = 2166136261
    for v in k:
        x = ((x ^ (int(math.floor(v * 16)) & 0xFFFF)) * 16777619) & 0xFFFFFFFF
        x ^= x >> 15
    x = (x * 2246822519) & 0xFFFFFFFF
    x ^= x >> 13
    return (x & 0xFFFF) / 65535


def obj(name, verts, faces, mat, layer=0, bevel=0.0, bevel_if=None):
    """A Blender mesh object; `faces` are index lists; bevel chamfers the convex edges that bevel_if(edge midpoint, edge) accepts."""
    me = bpy.data.meshes.new(name)
    bm = bmesh.new()
    vs = [bm.verts.new(v) for v in verts]
    for f in faces:
        bm.faces.new([vs[i] for i in f])
    bmesh.ops.remove_doubles(bm, verts=bm.verts[:], dist=1e-4)
    bmesh.ops.dissolve_degenerate(bm, edges=bm.edges[:], dist=1e-4)
    if bevel:
        ed = [e for e in bm.edges if len(e.link_faces) == 2 and e.calc_face_angle(0) > 0.4 and (bevel_if is None or bevel_if((e.verts[0].co + e.verts[1].co) / 2, e))]
        bmesh.ops.bevel(bm, geom=ed, offset=bevel, segments=1, affect="EDGES", profile=0.5)
    bm.to_mesh(me)
    bm.free()
    ob = bpy.data.objects.new(name, me)
    ob["mat"] = mat
    bpy.context.collection.objects.link(ob)
    OBJ.append((ob, layer))
    return ob


def turn(ob, deg, axis="z", at=(0, 0, 0)):
    from mathutils import Matrix
    c = Vector(at)
    ob.data.transform(Matrix.Translation(c) @ Matrix.Rotation(math.radians(deg), 4, axis.upper()) @ Matrix.Translation(-c))
    return ob


def warp(ob, fn):
    for v in ob.data.vertices:
        v.co = Vector(fn(v.co))
    return ob


def box(name, a, b, mat, bevel=0.0, layer=0, open_faces=(), bevel_if=None):
    (x0, y0, z0), (x1, y1, z1) = a, b
    V = [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
    F = {"-z": (0, 3, 2, 1), "+z": (4, 5, 6, 7), "-y": (0, 1, 5, 4), "+y": (3, 7, 6, 2), "-x": (0, 4, 7, 3), "+x": (1, 2, 6, 5)}
    return obj(name, V, [f for k, f in F.items() if k not in open_faces], mat, layer, bevel, bevel_if)


def prism(name, poly, z0, z1, mat, bevel=0.0, layer=0, back=True, front_only=True):
    """poly: counter-clockwise (x, y) outline, extruded z0..z1; bevel chamfers the front rim (or both)."""
    n = len(poly)
    V = [(x, y, z0) for x, y in poly] + [(x, y, z1) for x, y in poly]
    F = [tuple(range(n, 2 * n))] + [(i, (i + 1) % n, n + (i + 1) % n, n + i) for i in range(n)]
    if back:
        F.append(tuple(reversed(range(n))))
    ok = lambda m, e: abs(e.verts[0].co.z - e.verts[1].co.z) < 1e-5 and (m.z > z1 - 1e-4 or (not front_only and m.z < z0 + 1e-4))
    return obj(name, V, F, mat, layer, bevel, ok)


def loft(name, rings, mat, layer=0, cap0=True, cap1=True, mats=None):
    """rings of equal length, counter-clockwise seen from the end the loft goes to."""
    k = len(rings[0])
    V = [p for r in rings for p in r]
    F = [(i * k + j, i * k + (j + 1) % k, (i + 1) * k + (j + 1) % k, (i + 1) * k + j) for i in range(len(rings) - 1) for j in range(k)]
    if cap0: F.append(tuple(reversed(range(k))))
    if cap1: F.append(tuple((len(rings) - 1) * k + j for j in range(k)))
    return obj(name, V, F, mat, layer)


def lathe(name, prof, mat, sides=8, sx=1.0, sz=1.0, at=(0, 0, 0), layer=0, axis="y", start=0.5):
    """prof: [(radius, along)], about y (or z)."""
    rings = []
    for r, a in prof:
        ring = []
        for j in range(sides):
            t = 2 * math.pi * (j + start) / sides
            c, s = math.cos(t) * r * sx, math.sin(t) * r * sz
            ring.append((at[0] + s, at[1] + a, at[2] + c) if axis == "y" else (at[0] + c, at[1] + s, at[2] + a))
        rings.append(ring)
    return loft(name, rings, mat, layer)


def clip(poly, a, b):
    """Sutherland-Hodgman: keeps the part of poly left of the line a->b."""
    out = []
    side = lambda p: (b[0] - a[0]) * (p[1] - a[1]) - (b[1] - a[1]) * (p[0] - a[0])
    for i, p in enumerate(poly):
        q = poly[(i + 1) % len(poly)]
        sp, sq = side(p), side(q)
        if sp >= 0: out.append(p)
        if sp * sq < 0:
            t = sp / (sp - sq)
            out.append((p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t))
    return out


def inset(poly, d):
    """Convex outline (ccw) moved in by d."""
    out = list(poly)
    n = len(poly)
    for i in range(n):
        a, b = poly[i], poly[(i + 1) % n]
        L = math.hypot(b[0] - a[0], b[1] - a[1])
        if L < 1e-6: continue
        nx, ny = -(b[1] - a[1]) / L * d, (b[0] - a[0]) / L * d
        out = clip(out, (a[0] + nx, a[1] + ny), (b[0] + nx, b[1] + ny))
    return out


# ================================================================ texel bake
def _basis(n):
    """Pixel axes of a face: v follows the model's y where it can, so pixels line up over neighbouring faces."""
    up = Vector((0, 1, 0)) if abs(n.y) < 0.9 else Vector((0, 0, -1 if n.y > 0 else 1))
    v = (up - n * up.dot(n)).normalized()
    return v.cross(n), v


def bake(painter, spill_mats, cards=(), size=256, rays=28, reach=7.0):
    """painter(mat, p, n, edge, inner, occ) -> (rgb, glow_rgb or None). cards: [(layer, quads, glow rgba[, body rgba])]. Returns quads [(layer, pts5, normal, glows)], skin, glow."""
    groups, tris, trimat = [], [], []
    for ob, layer in OBJ:
        bm = bmesh.new()
        bm.from_mesh(ob.data)
        bm.normal_update()
        mats = ob["mat"]                                          # one material name an object
        long = [f for f in bm.faces if len(f.verts) > 4]
        if long:
            bmesh.ops.triangulate(bm, faces=long)
            bmesh.ops.join_triangles(bm, faces=[f for f in bm.faces if len(f.verts) == 3], angle_face_threshold=0.01, angle_shape_threshold=3.0)
        bm.normal_update()
        seen = set()
        for f in bm.faces:
            if f.calc_area() < 1e-5 or f in seen: continue
            stack, grp = [f], []
            seen.add(f)
            while stack:
                g = stack.pop()
                grp.append(g)
                for e in g.edges:
                    for o in e.link_faces:
                        if o not in seen and o.normal.dot(f.normal) > 0.9995:
                            seen.add(o)
                            stack.append(o)
            gs = set(grp)
            edges = []
            for g in grp:
                for e in g.edges:
                    others = [o for o in e.link_faces if o not in gs]
                    if any(o in gs and o is not g for o in e.link_faces): continue
                    kind = 0
                    if others:
                        kind = 1 if (others[0].calc_center_median() - e.verts[0].co).dot(f.normal) < -1e-4 else -1
                    edges.append((e.verts[0].co.copy(), e.verts[1].co.copy(), kind))
            groups.append(dict(layer=layer, mat=mats, n=f.normal.copy(), faces=[[v.co.copy() for v in g.verts] for g in grp], edges=edges, name=re.sub(r"\.\d{3}$", "", ob.name)))
            if layer == 0:
                for g in grp:
                    vs = [v.co.copy() for v in g.verts]
                    for k in range(1, len(vs) - 1):
                        tris.append((vs[0], vs[k], vs[k + 1]))
                        trimat.append(mats)
        bm.free()
    tree = BVHTree.FromPolygons([p for t in tris for p in t], [(3 * i, 3 * i + 1, 3 * i + 2) for i in range(len(tris))])
    # charts
    for g in groups:
        u, v = _basis(g["n"])
        P = [p for f in g["faces"] for p in f]
        us, vs = [p.dot(u) * D for p in P], [p.dot(v) * D for p in P]
        g["u"], g["v"] = u, v
        g["u0"], g["v1"] = math.floor(min(us) + 1e-4), math.ceil(max(vs) - 1e-4)
        g["w"], g["h"] = max(1, math.ceil(max(us) - 1e-4) - g["u0"]), max(1, g["v1"] - math.floor(min(vs) + 1e-4))
    cardcharts = [dict(card=c, w=c[2].shape[1], h=c[2].shape[0]) for c in cards]
    allc = sorted(groups + cardcharts, key=lambda g: (-g["h"], -g["w"]))
    while True:
        x = y = row = 0
        ok = True
        shelves = []
        for g in allc:
            for s in shelves:                                   # first shelf with room
                if s[2] >= g["h"] and s[1] + g["w"] <= size:
                    g["x"], g["y"] = s[1], s[0]
                    s[1] += g["w"] + 1
                    break
            else:
                if y + g["h"] > size or g["w"] > size:
                    ok = False
                    break
                shelves.append([y, g["w"] + 1, g["h"]])
                g["x"], g["y"] = 0, y
                y += g["h"] + 1
        if ok: break
        size *= 2
    skin, glow = np.zeros((size, size, 4), np.float32), np.zeros((size, size, 4), np.float32)
    dirs = []
    for i in range(rays):                                       # cosine-weighted Hammersley set
        a, b = (i + 0.5) / rays, (i * 0.618034) % 1
        r = math.sqrt(a)
        dirs.append((r * math.cos(2 * math.pi * b), r * math.sin(2 * math.pi * b), math.sqrt(1 - a)))
    quads = []
    used = 0
    for g in groups:
        u, v, n, w, hh = g["u"], g["v"], g["n"], g["w"], g["h"]
        d0 = g["faces"][0][0].dot(n)
        used += w * hh
        E = [((a.dot(u) * D, a.dot(v) * D), (b.dot(u) * D, b.dot(v) * D), k) for a, b, k in g["edges"]]
        hot = False
        for j in range(hh):
            for i in range(w):
                tu, tv = g["u0"] + i + 0.5, g["v1"] - j - 0.5
                de = di = 99.0
                for (ax, ay), (bx, by), k in E:
                    if k == 0: continue
                    L = (bx - ax) ** 2 + (by - ay) ** 2
                    t = max(0, min(1, ((tu - ax) * (bx - ax) + (tv - ay) * (by - ay)) / L)) if L > 0 else 0
                    q = math.hypot(tu - ax - t * (bx - ax), tv - ay - t * (by - ay))
                    if k > 0:
                        if q < de: TO[:] = [(ax + t * (bx - ax) - tu) / max(q, 1e-6), (ay + t * (by - ay) - tv) / max(q, 1e-6)]
                        de = min(de, q)
                    else: di = min(di, q)
                p = u * (tu / D) + v * (tv / D) + n * d0
                occ, spill = 0.0, np.zeros(3)
                if g["layer"] == 0:
                    o = p + n * 0.05
                    for dx, dy, dz in dirs:
                        dr = u * dx + v * dy + n * dz
                        hit = tree.ray_cast(o, dr, reach)
                        if hit[0] is not None:
                            m = trimat[hit[2]]
                            f = 1 - hit[3] / reach
                            if m in spill_mats: spill += np.array(spill_mats[m]) * f
                            else: occ += f
                    occ /= rays
                    spill /= rays
                c, gl = painter(g["mat"], p, n, de, di, occ, g["name"])
                c = np.array(c[:3], float)
                if gl is False: gl, spill = None, spill * 0      # plain paint that takes no light from its neighbours
                if gl is not None:                               # the glow pass is added on top: body and light share the colour, so it stays a colour and never burns to white
                    c, gl = c * 0.52, np.array(gl, float) * 0.62
                s = np.floor(spill * 3.2 * 6 + 0.35) / 6         # the light a crystal or a seam throws on its surroundings, in steps
                if gl is None and s.max() > 0:
                    c = c * (1 + 0.5 * s) + s * 70
                    gl = s * 95
                skin[g["y"] + j, g["x"] + i] = [*np.clip(c, 0, 255), 255]
                if gl is not None:
                    gl = np.array(gl, float)
                    al = gl.max()
                    if al > 8:
                        glow[g["y"] + j, g["x"] + i] = [*(gl / al * 255), min(255, al)]
                        hot = True
        for f in g["faces"]:
            pts = [(*p, (g["x"] + p.dot(u) * D - g["u0"]) / size * 128, (g["y"] + g["v1"] - p.dot(v) * D) / size * 128) for p in f]
            if len(pts) == 3: pts.append(pts[2])
            assert len(pts) == 4
            quads.append((g["layer"], pts, tuple(n), hot))
    for g in cardcharts:
        layer, qs, img = g["card"][:3]
        x, y, w, hh = g["x"], g["y"], g["w"], g["h"]
        glow[y:y + hh, x:x + w] = img
        if len(g["card"]) > 3: skin[y:y + hh, x:x + w] = g["card"][3]      # a card with a body of its own (the runes); the others are light only
        uv = [(x, y + hh), (x + w, y + hh), (x + w, y), (x, y)]
        for q in qs:                                            # q: bottom left, bottom right, top right, top left; both sides, the game culls back faces
            q = [Vector(p) for p in q]
            nn = (q[1] - q[0]).cross(q[3] - q[0]).normalized()
            A = [(*p, a / size * 128, b / size * 128) for p, (a, b) in zip(q, uv)]
            quads.append((layer, A, tuple(nn), True))
            quads.append((layer, [A[0], A[3], A[2], A[1]], tuple(-nn), True))
    print("atlas", size, "texels used", used, "charts", len(groups))
    return quads, np.clip(skin, 0, 255).astype(np.uint8), np.clip(glow, 0, 255).astype(np.uint8)


def silhouette(axis="z"):
    """mask(a, b): does the model cover this point, seen along z (a = x) or along x (a = z)?"""
    P, F = [], []
    for ob, layer in OBJ:
        if layer: continue
        n = len(P)
        P += [v.co.copy() for v in ob.data.vertices]
        F += [tuple(n + i for i in p.vertices) for p in ob.data.polygons]
    tree = BVHTree.FromPolygons(P, F)
    if axis == "z": return lambda a, b: tree.ray_cast(Vector((a, b, 99)), Vector((0, 0, -1)))[0] is not None
    return lambda a, b: tree.ray_cast(Vector((99, b, a)), Vector((-1, 0, 0)))[0] is not None


def halo(mask_fn, x0, y0, x1, y1, reach, ramp, d=1.0, flame=0.0, peak=150):
    """A soft glow card as an rgba pixel array: distance to the silhouette mask_fn(x, y), in stepped levels, with licking upward tongues (flame)."""
    from scipy.ndimage import distance_transform_edt
    w, hh = int(round((x1 - x0) * d)), int(round((y1 - y0) * d))
    M = np.array([[mask_fn(x0 + (i + .5) / d, y1 - (j + .5) / d) for i in range(w)] for j in range(hh)], bool)
    dist = distance_transform_edt(~M) / d
    out = np.zeros((hh, w, 4), np.float32)
    for j in range(hh):
        for i in range(w):
            x, y = x0 + (i + .5) / d, y1 - (j + .5) / d
            k = 1 - dist[j, i] / reach
            if flame:
                k += flame * (math.sin(y * 0.55 + 2.1 * math.sin(x * 0.7)) * math.sin(y * 0.23 + x * 0.9 + 1.7)) * (0.35 + 0.65 * min(1, dist[j, i] / reach))
            edge = min(i, w - 1 - i, j, hh - 1 - j) / d           # never a hard card border
            k = min(k, edge / 1.5)
            if k <= 0: continue
            k = math.ceil(min(1, k) ** 1.6 * 9) / 9
            out[j, i] = [*ramp(k), peak * k]
    return out


def wisps(mask_fn, x0, y0, x1, y1, ramp, fade, d=1.0, peak=130, seed=0):
    """The blade's aura: a thin tight glow, and single wisps that climb the outline, lean away from it and taper to a point. fade: heights between which it grows from half to full strength."""
    from scipy.ndimage import distance_transform_edt
    w, hh = int(round((x1 - x0) * d)), int(round((y1 - y0) * d))
    M = np.array([[mask_fn(x0 + (i + .5) / d, y1 - (j + .5) / d) for i in range(w)] for j in range(hh)], bool)
    dist, idx = distance_transform_edt(~M, return_indices=True)
    out = np.zeros((hh, w, 4), np.float32)
    for j in range(hh):
        for i in range(w):
            o, y = dist[j, i] / d, y1 - (j + .5) / d
            s = 1 if i > idx[1][j, i] else 0                      # each side has its own wisps
            t = (y - 2.6 * o) / 12.5 + 0.47 * s + seed * .31
            u, amp = t % 1, h(math.floor(t), s, seed)
            reach = 1.5 + (0.6 + 3.2 * amp) * max(0.0, 1 - u) ** 1.3 * min(1, u * 7)
            k = min(1 - o / reach, min(i, w - 1 - i, j, hh - 1 - j) / d / 1.5)
            if k <= 0: continue
            k = math.ceil(min(1, k) ** 1.3 * 7) / 7
            k *= 0.5 + 0.5 * max(0, min(1, (y - fade[0]) / (fade[1] - fade[0])))
            out[j, i] = [*ramp(k), peak * k]
    return out


def write(folder, item, quads, skin, glow, place, header):
    """The mod's weapon_meshes text format plus the two skins."""
    os.makedirs(folder, exist_ok=True)
    L = ["# %s: PREVIEW, not in the mod. Modelled by script in Blender's Python module (docs/owner/art/follower_rework/weapons/aegis_regalia/source)" % item, "place " + place] + header
    n = {}
    for layer, pts, nn, hot in quads:
        a, b, c, d = (Vector(p[:3]) for p in pts)
        assert (c - a).cross(d - b).dot(Vector(nn)) > 0, "a face wound inside out would be culled in the game"
        assert all(-1e-3 <= t <= 128.001 for p in pts for t in p[3:]), "texture coordinate off the skin"
        row = " ".join("%.3f %.3f %.3f %.3f %.3f" % p for p in pts) + " %.3f %.3f %.3f" % nn
        L.append("q %d %s" % (layer, row))
        n[layer] = n.get(layer, 0) + 1
        if layer == 0 and hot:
            L.append("q 2 " + row)
            n[2] = n.get(2, 0) + 1
    open(os.path.join(folder, item + ".txt"), "w", newline="\n").write("\n".join(L) + "\n")
    Image.fromarray(skin).save(os.path.join(folder, item + ".png"), optimize=True)
    Image.fromarray(glow).save(os.path.join(folder, item + "_glow.png"), optimize=True)
    print(item, "quads per layer", dict(sorted(n.items())), "total", sum(n.values()), "skin", skin.shape)
    return n


def pick(ramp, v):
    """Value 0..1 to one of the ramp's colours."""
    return ramp[max(0, min(len(ramp) - 1, int(v * len(ramp))))]
