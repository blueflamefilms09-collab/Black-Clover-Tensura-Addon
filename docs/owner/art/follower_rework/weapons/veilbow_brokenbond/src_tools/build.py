"""Veilbow and Brokenbond, rebuilt (PREVIEW: nothing here writes into src/).

    <venv with bpy, numpy, pillow>/bin/python -B build.py [veilbow|brokenbond]

Modelling: Blender 5.x as a Python module (bmesh, lofts, sweeps, bevels through tools/blender/bl_lib.py, read only); driven by this script, no Blender window.
Pixel skin: painted by this script, one texel per mesh unit, one flat chart per face (no smoothing, no bake). Output, next to this folder:
  mesh/<id>.txt (+ _pull1..3 for the bow)  the mod's weapon mesh format     mesh/<id>.png, <id>_glow.png  the skins     model/<id>.blend, <id>.glb  the Blender files
Mesh space: y along the weapon, x its width, z its thickness.
"""
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Vector

OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
ROOT = os.path.abspath(os.path.join(OUT, *[".."] * 6))
sys.path.insert(0, os.path.join(ROOT, "tools", "blender"))
import bl_lib as bl  # noqa: E402

ATLAS = 256
BUDGET = 2800                      # quad lines per mesh, glow copies included (bl_lib.QUAD_BUDGET)
MATS, ORBITS = {}, []


def hexc(*hs):
    return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in hs], float)


def noise(P, s=1.0, seed=0):
    """A repeatable 0..1 value per block of s units of space, so two faces that meet agree."""
    q = np.floor(np.asarray(P) / s + 0.001).astype(np.int64)
    h = (q[..., 0] * 73856093) ^ (q[..., 1] * 19349663) ^ (q[..., 2] * 83492791) ^ (seed * 2654435761)
    h = (h ^ (h >> 13)) * 1274126177 & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 0xFFFF) / 65535.0


def material(name, ramp, fn=None, glow=0.0, edge=1.0, grain=0.7):
    """ramp: dark -> light. fn(P, n, d, s) -> a shift in ramp steps (or (shift, glow 0..1)); glow: strength of the additive copy (0 = none)."""
    m = bpy.data.materials.new(name)
    MATS[name] = dict(ramp=hexc(*ramp), fn=fn, glow=glow, edge=edge, grain=grain, mat=m, seed=len(MATS))
    return m


def paint(info, P, n, d, s):
    """The texels of one face (d: texels to its nearest edge, s: 0..1 along it): base tone from the facet's direction, a lighter outline, grain, the material's own pattern."""
    r = info["ramp"]
    tone = (len(r) - 1) * 0.5 + 0.9 * (0.55 * n[1] + 0.25 * n[0] + 0.45 * abs(n[2]) - 0.25)
    t = np.full(P.shape[:2], tone) + info["edge"] * (d < 0.95) + info["grain"] * (noise(P, 1.0, info["seed"]) - 0.5) + 0.8 * info["grain"] * (noise(P, 3.0, info["seed"] + 9) - 0.5)
    g = np.full(P.shape[:2], info["glow"])
    if info["fn"]:
        res = info["fn"](P, n, d, s)
        if isinstance(res, tuple):
            res, gg = res
            g = g * gg
        t = t + res
    col = r[np.clip(np.round(t), 0, len(r) - 1).astype(int)]
    return col, g


# ================================================================ helpers on top of bl_lib
def tag(ob, along=(0, 1, 0), role="static", orbit=0, pull_only=False):
    ob["along"], ob["role"], ob["orbit"], ob["pull_only"] = tuple(along), role, orbit, pull_only
    return ob


def box(name, c, s, m, rot=(0, 0, 0), **kw):
    x, y, z = (v / 2 for v in s)
    V = [(a, b, e) for a in (-x, x) for b in (-y, y) for e in (-z, z)]
    F = [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)]
    ob = bl.move(bl.obj(name, V, F, m), c, rot)
    from mathutils import Euler
    a = Euler([math.radians(v) for v in rot], "XYZ").to_matrix() @ Vector(kw.pop("along", (0, 1, 0)))
    return tag(ob, along=a, **kw)


def rect(w, t):
    return [(w / 2, -t / 2), (w / 2, t / 2), (-w / 2, t / 2), (-w / 2, -t / 2)]


def octa(w, t, c=0.3):
    a, b, k = w / 2, t / 2, c * min(w, t)
    return [(a, -b + k), (a, b - k), (a - k, b), (-a + k, b), (-a, b - k), (-a, -b + k), (-a + k, -b), (a - k, -b)]


AURA = {"rose": (255, 120, 190), "pearl": (255, 205, 235), "ice": (80, 190, 255), "gold": (255, 190, 80), "hot": (255, 226, 242), "frost": (190, 240, 255)}
AURA_TILE = {}


def aura_strip(name, inner, outer, col, strength=1.0, role="static", orbit=0):
    """A strip of light between two lines of points: bright at `inner`, gone at `outer` (both faces). Layer 2 only: it has no body quads."""
    n = len(inner)
    V = [tuple(p) for p in inner] + [tuple(p) for p in outer]
    F = [(i, i + 1, n + i + 1, n + i) for i in range(n - 1)]
    me = bpy.data.meshes.new(name)
    me.from_pydata(V, [], F)
    ob = bpy.data.objects.new(name, me)
    bpy.context.scene.collection.objects.link(ob)
    ob["part"], ob["aura"], ob["strength"] = name, col, strength
    ob["kind"] = "strip"
    return tag(ob, role=role, orbit=orbit)


def halo(name, c, r, col, strength=1.0, planes="xyz", role="static", orbit=0):
    """Crossed discs of light round a point, so the glow has volume from every side."""
    c = Vector(c)
    for ax in planes:
        u, v = {"z": ((1, 0, 0), (0, 1, 0)), "x": ((0, 0, 1), (0, 1, 0)), "y": ((1, 0, 0), (0, 0, 1))}[ax]
        u, v = Vector(u) * r, Vector(v) * r
        me = bpy.data.meshes.new(name)
        me.from_pydata([tuple(c - u - v), tuple(c + u - v), tuple(c + u + v), tuple(c - u + v)], [], [(0, 1, 2, 3)])
        ob = bpy.data.objects.new(name + "_" + ax, me)
        bpy.context.scene.collection.objects.link(ob)
        ob["part"], ob["aura"], ob["strength"], ob["kind"] = name, col, strength, "disc"
        tag(ob, role=role, orbit=orbit)


def normals_2d(path):
    P = [Vector(p) for p in path]
    out = []
    for i in range(len(P)):
        t = (P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]).normalized()
        out.append(Vector((-t.y, t.x, 0)))
    return out


def aura_path(name, path, half, reach, col, strength, sides=("+", "-", "z"), zhalf=None, fade=0.2, open_end=False, **kw):
    """Light round a curve lying in the xy plane: strips to both sides of it and strips to the front and back (seen edge-on)."""
    N = normals_2d(path)
    P = [Vector(p) for p in path]
    hf = half if callable(half) else (lambda t: half)
    rc = lambda t: (reach(t) if callable(reach) else reach) * min(1.0, 0.05 + t / fade, 1.0 if open_end else 0.05 + (1 - t) / fade)       # noqa: E731  the light thins out towards both ends
    T = [i / (len(P) - 1) for i in range(len(P))]
    for s, k in (("+", 1), ("-", -1)):
        if s in sides:
            aura_strip(name, [p + n * k * hf(t) * 0.6 for p, n, t in zip(P, N, T)], [p + n * k * (hf(t) + rc(t)) for p, n, t in zip(P, N, T)], col, strength, **kw)
    if "z" in sides:
        zh = zhalf if zhalf is not None else half
        zf = zh if callable(zh) else (lambda t: zh)
        for k in (1, -1):
            aura_strip(name, [p + Vector((0, 0, k * zf(t) * 0.6)) for p, t in zip(P, T)], [p + Vector((0, 0, k * (zf(t) + rc(t)))) for p, t in zip(P, T)], col, strength, **kw)


# ================================================================ Veilbow
def veilbow():
    pearl = material("pearl", ("a487b8", "c9aed6", "e6d3ec", "f7ecfa", "ffffff"), lambda P, n, d, s: 0.5 - 1.2 * ((np.floor(P[..., 1]) % 9) == 0) - 0.5 * (d > 1.2))
    plum = material("plum", ("1e1024", "30173a", "472253", "66306f", "8d4690"), lambda P, n, d, s: 0.9 * (noise(P * [1, .35, 1], 2, 3) > .72))
    gold = material("gold", ("6b3d17", "a5661f", "d99a34", "f6ca5c", "fff0a8"), lambda P, n, d, s: 0.9 * ((np.floor(P[..., 0] + P[..., 1]) % 6) == 0))
    silk = material("silk", ("9c3d6b", "c95d8c", "ee86b2", "f9a3c6", "ffd3e4"), lambda P, n, d, s: 1.2 * (d < 1.0) + 0.05, edge=0, grain=0.2)
    petal = material("petal", ("a82f6c", "d6508c", "f07fae", "fbb0cc", "ffe3ee"), lambda P, n, d, s: 2.6 * s - 1.7, glow=0.10, edge=0.6, grain=0.2)
    light = material("light", ("ff8cc4", "ffaad4", "ffc8e4", "ffe2f2", "ffffff"), lambda P, n, d, s: 0.8 * (d > 0.9), glow=0.7, edge=0)
    weave = material("weave", ("c03a86", "e050a0", "ff74bc", "ffa4d6", "ffe6f6"), lambda P, n, d, s: ((np.floor(P[..., 1] + P[..., 0]) % 4) < 1) * 2.2 - 0.9, glow=0.5, edge=0)
    wrap = material("wrap", ("2a1230", "43204c", "633270", "f2dcea", "ffffff"),
                    lambda P, n, d, s: np.where((np.floor(P[..., 1] * 1.0 + np.abs(P[..., 2]) + np.abs(P[..., 0] - 14)) % 5) < 1, 1.6, -0.9), edge=0, grain=0.5)
    core = [(14.0, 5.5), (15.4, 11), (15.2, 18), (12.6, 25), (8.0, 32), (3.2, 38), (0.6, 42.5), (1.2, 46.5), (4.0, 49.0)]
    base = bl.smooth_path([(x, y, 0) for x, y in core], 2)
    nrm = normals_2d(base)
    n = len(base)
    for s in (1, -1):
        m = lambda p: Vector((p.x, p.y * s, p.z))                                       # noqa: E731
        path = [m(p) for p in base]
        out = [m(p - q * (1.3 + (3.4 * math.sin(math.pi * (i / (n - 1)) / 0.72) ** 0.8 if i / (n - 1) < 0.72 else 0.0))) for i, (p, q) in enumerate(zip(base, nrm))]
        al = (0, 1, 0)
        # belly strand (plum lacquer) and back strand (pearl): they part in the middle of the limb and meet again at the tip
        tag(bl.sweep("limb_belly", path, rect(1, 1), plum, scale=lambda t: (2.6 - 1.1 * t, 3.8 - 1.8 * t), part="limb"), al, "limb")
        tag(bl.sweep("limb_back", out, octa(1, 1, 0.22), pearl, scale=lambda t: (2.7 - 1.0 * t, 3.0 - 1.4 * t), part="limb"), al, "limb")
        # woven light between the strands, held by gold clasps
        k0, k1 = 2, 11
        mid = [(a + b) / 2 for a, b in zip(path, out)]
        gap = [max(0.3, (a - b).length - 2.0) for a, b in zip(path, out)]
        tag(bl.sweep("weave", mid[k0:k1], rect(1, 1), weave, scale=[(gap[i] + .6, 0.9) for i in range(k0, k1)], part="weave"), al, "limb")
        for i in (1, 6, 11):
            c = mid[i]
            tg = (path[i + 1] - path[i - 1]).normalized()
            w = (path[i] - out[i]).length + 2.9
            box("clasp", c, (w, 1.5, 4.7 - 0.16 * i), gold, rot=(0, 0, math.degrees(math.atan2(tg.y, tg.x)) - 90), role="limb")
        # petal vanes: layered plates fanning off the back of the limb
        for j, (i, L, a) in enumerate(((3, 11.0, 26), (5, 9.5, 31), (7, 8.0, 37), (9, 6.4, 43))):
            c = out[i]
            for zz in ((-0.9, 0.9) if j < 3 else (0,)):
                o2 = [(-1.2, 0), (0.6, 2.2), (1.7, L * .55), (1.0, L), (-0.4, L * .78), (-1.5, L * .4)]
                p = bl.plate("vane", o2, -0.55, 0.55, petal, part="vane")
                tgA = math.degrees(math.atan2((base[i + 1] - base[i - 1]).y, (base[i + 1] - base[i - 1]).x)) - 90
                bl.move(p, (0, 0, 0), (0, -14 if zz > 0 else (14 if zz < 0 else 0), 0))
                bl.move(p, (0, 0, 0), (0, 0, tgA - a))
                if s < 0:
                    bl.move(p, scale=(1, -1, 1))
                bl.move(p, (c.x + 0.5, c.y, zz * 1.2))
                tag(p, (math.sin(math.radians(a)), s, 0), "limb")
        # recurve finial: a gold collar, a half-open bud with a drop of light
        tip = path[-1]
        d = (path[-1] - path[-2]).normalized()
        ang = math.degrees(math.atan2(d.y, d.x)) - 90
        box("collar", path[-2], (3.4, 1.5, 3.4), gold, rot=(0, 0, ang), role="limb")
        for rot2, ln in ((-34, 6.5), (0, 8.0), (34, 6.5)):
            pp = bl.plate("bud", [(-1.1, 0), (1.1, 0), (1.9, ln * .5), (0, ln), (-1.9, ln * .5)], -0.6, 0.6, petal, part="bud")
            bl.move(pp, rot=(0, 0, ang + rot2))
            bl.move(pp, tuple(tip))
            tag(pp, d, "limb")
        for zz in (1, -1):
            pp = bl.plate("bud", [(-1.0, 0), (1.0, 0), (1.5, 2.8), (0, 5.6), (-1.5, 2.8)], -0.5, 0.5, petal, part="bud")
            bl.move(pp, rot=(zz * 32, 0, 0))
            bl.move(pp, rot=(0, 0, ang))
            bl.move(pp, tuple(tip + Vector((0, 0, zz * 0.8))))
            tag(pp, d, "limb")
        g = tip + d * 1.8
        tag(bl.gem("bud_light", 1.5, light, tuple(g), sides=4, part="bud_light"), role="limb")
        halo("bud_halo", g, 7.0, "rose", 0.4, role="limb")
        # the silk veil: a ribbon that falls from the nock, folded in steps
        pr = [(1.0, 43), (6.5, 42.2), (12.5, 45.0), (18.5, 43.2), (23.5, 46.0), (28.5, 45.0)] if s > 0 else [(1.0, 43), (6.0, 45.6), (12.5, 44.0), (17.5, 47.0), (22.5, 45.6), (26.0, 48.0)]
        rib = [Vector((x, y * s, z)) for (x, y), z in zip(pr, (0, 1.2, .4, -1.0, -.2, .8))]
        rb = bl.smooth_path(rib, 3)
        tag(bl.sweep("ribbon", rb, rect(1, 1), silk, scale=lambda t: (1.4 + 3.0 * math.sin(math.pi * min(1, .12 + t)) ** .7, .6), part="ribbon"), (1, 0, 0), "limb")
        aura_path("limb_aura", [(a + b) / 2 for a, b in zip(path, out)][1:14:1], lambda t: 3.0 - 1.2 * t, 7.0, "rose", 0.42, zhalf=1.2, role="limb")
        # string of light
        nock = path[12]
        cen = Vector((nock.x - 1.3, 0, 0))
        q = [Vector((nock.x - 1.3, nock.y, 0)), cen]
        tag(bl.sweep("string", q, rect(0.55, 0.55), light, part="string"), al, "string")
        aura_path("string_aura", [q[0].lerp(cen, x) for x in (0, .1, .5, 1.0)], 0.2, lambda t: 2.4, "rose", 0.6, fade=0.1, open_end=True, role="string")
        # floating petals circle each tip
        gid = 3 if s > 0 else 4
        pv = (4.0, 44.0 * s, 0.0)
        ORBITS.append((gid, pv, (0, 1, 0), 1.6 * s, 0.0))
        for k in range(4):
            a = k * math.pi / 2 + 0.4
            pp = bl.plate("drift", [(-1.1, 0), (0.7, 0.3), (1.2, 1.9), (0, 3.4), (-1.2, 1.7)], -0.3, 0.3, petal, part="drift")
            bl.move(pp, rot=(35 + 20 * k, 40 * k, 25 * k))
            bl.move(pp, (pv[0] + 9.5 * math.cos(a), pv[1] - 5 * s + 3.3 * (k - 1.5), 9.5 * math.sin(a)))
            tag(pp, orbit=gid, role="limb")
    # riser: wrapped grip, pearl horns, gold bands and the blossom with the heart of light on both faces
    tag(bl.sweep("grip", [Vector((14, y, 0)) for y in (-5.6, 0, 5.6)], octa(4.4, 4.6, 0.28), wrap, part="grip"))
    for s in (1, -1):
        box("band", (14.1, 5.4 * s, 0), (6.4, 1.6, 6.0), gold)
        box("band2", (14.4, 7.6 * s, 0), (5.2, 2.8, 4.8), pearl)
        box("band3", (14.8, 9.6 * s, 0), (6.0, 1.2, 5.4), gold)
    HC = (18.6, 0)
    box("mount", (17.2, 0, 0), (2.8, 5.0, 3.0), gold)
    for zz in (1, -1):
        for k in range(5):
            a = math.radians(90 + 72 * k - 90)
            pp = bl.plate("blossom", [(-0.9, 1.0), (0.9, 1.0), (2.1, 3.6), (0.9, 5.4), (0, 4.7), (-0.9, 5.4), (-2.1, 3.6)], -0.5, 0.5, petal, part="blossom")
            bl.move(pp, rot=(18 * zz, 0, math.degrees(a) - 90))
            bl.move(pp, (HC[0] + 0.4, HC[1], 1.5 * zz))
            tag(pp, (math.cos(a), math.sin(a), 0))
        hrt = bl.gem("heart", 1.9, light, (0, 0, 0), sides=6, part="heart")
        if zz < 0:
            bl.move(hrt, rot=(180, 0, 0))
        tag(bl.move(hrt, (HC[0] + 0.4, HC[1], 1.9 * zz)))
    halo("heart_halo", (HC[0] + .4, HC[1], 0), 13, "rose", 0.42, planes="zxy")
    # drawn only: the arrow of petal light, on the string (the pull stages show it; at rest there is none)
    ar = [Vector((-26, 0, 0)), Vector((17, 0, 0))]
    tag(bl.sweep("arrow", ar, rect(0.9, 0.9), light, part="arrow"), (1, 0, 0), "arrow", pull_only=True)
    hd = bl.plate("arrow_head", [(17, -1.8), (26, 0), (17, 1.8), (18.6, 0)], -0.6, 0.6, light, part="arrow")
    tag(hd, (1, 0, 0), "arrow", pull_only=True)
    for sgn in (1, -1):
        tag(bl.plate("arrow_fl", [(-25, 0.4 * sgn), (-18, 0.4 * sgn), (-21, 2.8 * sgn), (-27.5, 3.4 * sgn)], -0.3, 0.3, petal, part="arrow"), (1, 0, 0), "arrow", pull_only=True)
    before = set(bpy.data.objects)
    aura_path("arrow_aura", [ar[0].lerp(ar[1], x) for x in (0, .15, .5, .85, 1)], 0.4, 3.2, "pearl", 0.7, role="arrow")
    halo("nock_halo", (-25.5, 0, 0), 6, "rose", 0.8, role="arrow")
    halo("head_halo", (20, 0, 0), 6, "pearl", 0.6, role="arrow")
    for o in set(bpy.data.objects) - before:
        o["pull_only"] = True

    draw, flex, yn = 26.0, 6.0, 42.5

    def pull(f):
        def fn(p, role):
            t = min(1.15, abs(p[1]) / yn)
            bend = -f * flex * t ** 1.8
            if role == "limb":
                return (p[0] + bend, p[1] * (1 - 0.045 * f * t), p[2])
            if role == "string":
                return (p[0] + -f * flex * t - f * draw * (1 - t), p[1] * (1 - 0.045 * f * t), p[2])
            if role == "arrow":
                return (p[0] + 26.0 + 0.3 - f * draw, p[1], p[2])
            return p
        return fn
    return dict(height=1.2, place="0.92426 0.92426 225.000", gripxyz=(14.0, 0.0, 0.0), glow="FFFFFF 0.10 0.70 1.0",
                stages={"_pull1": pull(0.30), "_pull2": pull(0.75), "_pull3": pull(1.0)}, grip=0.5)


# ================================================================ Brokenbond
def link(name, c, tangent, roll, m, L=7.8, W=5.0, r=1.55, open_from=None, **kw):
    """A chain link: an eight-sided oval ring of square bar; open_from (0..1): only that share of the ring is there (snapped)."""
    a, b, k = L / 2 - r / 2, W / 2 - r / 2, 1.2
    ring = [(b, -a + k), (b, a - k), (b - k, a), (-b + k, a), (-b, a - k), (-b, -a + k), (-b + k, -a), (b - k, -a)]
    pts = [Vector((x, y, 0)) for x, y in ring]
    if open_from is None:
        rings = []
        for i in range(8):
            p, q0, q1 = pts[i], pts[i - 1], pts[(i + 1) % 8]
            o = ((p - q0).normalized().cross(Vector((0, 0, 1))) + (q1 - p).normalized().cross(Vector((0, 0, 1)))).normalized()
            rings.append([p + o * r * .6, p + Vector((0, 0, r * .55)), p - o * r * .6, p - Vector((0, 0, r * .55))])
        V = [v for g in rings for v in g]
        F = [(i * 4 + j, i * 4 + (j + 1) % 4, ((i + 1) % 8) * 4 + (j + 1) % 4, ((i + 1) % 8) * 4 + j) for i in range(8) for j in range(4)]
        ob = bl.obj(name, V, F, m)
    else:
        ob = bl.sweep(name, pts[:open_from], rect(r * 1.1, r * 1.1), m)
    q = Vector(tangent).to_track_quat("Y", "Z")
    from mathutils import Matrix, Quaternion
    q = q @ Quaternion((0, 1, 0), roll)
    ob.data.transform(Matrix.Translation(Vector(c)) @ q.to_matrix().to_4x4())
    ob.data.update()
    ob["part"] = kw.pop("part", name)
    return tag(ob, along=tuple(tangent), **kw)


def brokenbond():
    iron = material("iron", ("1b2130", "2d3547", "465166", "6a778e", "9fafc4"), lambda P, n, d, s: -0.7 * (noise(P, 2, 5) > .8))
    gold = material("gold", ("5f3512", "9c5f1c", "d2912f", "f3c455", "fff0a8"), lambda P, n, d, s: 0.9 * ((np.floor(P[..., 0] + P[..., 1] + P[..., 2]) % 7) == 0))
    fur = material("fur", ("44546f", "64789a", "8ea3c0", "b9cade", "dfe9f3"), lambda P, n, d, s: -0.9 * (noise(P * [1, .4, 1], 1, 12) > .86), grain=0.1, edge=0.0)
    white = material("white", ("8295b4", "b4c4d8", "e2ebf4", "f8fbff", "ffffff"), lambda P, n, d, s: 0.35 - 1.0 * (s < .22), grain=0.1, edge=0.0)
    mask = material("mask", ("1d2a45", "2f4267", "466090", "6787b5", "93b2d6"), grain=0.3)
    navy = material("navy", ("0b1226", "141f3d", "20305a", "31477c", "4a66a4"),
                    lambda P, n, d, s: -1.0 * ((np.floor(P[..., 1] + 0.6 * P[..., 0]) % 4) == 0), edge=0.3)
    ribbon = material("ribbon", ("b0721c", "e2a63a", "ffd873", "fff0b0", "ffffff"), glow=0.35, edge=0.4)
    eye = material("eye", ("20c8ff", "70e4ff", "ffffff"), glow=1.0, edge=0)
    hot = material("hot", ("2aa8ff", "7fdcff", "c8f5ff", "ffffff"), glow=0.95, edge=0)

    C, RX, RY = Vector((-23.0, 74.0, 0)), 23.0, 21.0

    def arc(t):
        a = math.radians(-22 + 218 * t)
        return C + Vector((RX * math.cos(a), RY * math.sin(a), 0))

    def width(t):
        return 5.2 + 8.6 * math.sin(math.pi * min(1, t * 0.93 + 0.10)) ** 0.8 if t < 0.55 else (5.2 + 8.6 * math.sin(math.pi * 0.6115) ** 0.8) * max(0.0, 1 - ((t - .55) / .45) ** 1.7)

    N = 18
    pts = [arc(i / N) for i in range(N + 1)]
    nr = [-v for v in normals_2d(pts)]                                                   # outward: the back of the crescent

    def edge_dist(P):
        """0 on the cutting (inner) edge .. 1 on the back, and t along the crescent."""
        v = P - np.array(C)
        a = (np.degrees(np.arctan2(v[..., 1] / RY, v[..., 0] / RX)) + 22 + 90) % 360 - 90
        t = np.clip(a / 218, 0, 1)
        rad = np.hypot(v[..., 0] / RX, v[..., 1] / RY)
        w = np.vectorize(width)(t)
        return np.clip(((rad - 1) * 22 + w * .62) / np.maximum(w, .5), 0, 1), t

    def ice(P, n, d, s):
        e, t = edge_dist(P)
        band = np.where(e < .16, 2.6, np.where(e < .30, 1.3, np.where(e < .62, 0.2, -1.1)))
        q = t * 84
        c, col = np.floor(q / 9), np.floor(q % 9)
        rune = ((col == 2) & (e > .36) & (e < .62)) | ((col == 4) & (np.where(c % 2, e, .98 - e) > .47) & (e > .36) & (e < .62)) | ((col == 3) & (np.abs(e - .49) < .05))
        rune = rune & (t > .14) & (t < .82)
        crack = (e > .3) & ((np.floor(P[..., 0] * .5 + P[..., 1]) % 11) == 0) & (noise(P * [1, 1, 0], 4, 77) > .45)
        g = np.where(e < .16, 1.0, np.where(rune, 1.0, np.where(e < .30, .55, .12)))
        return band + 2.6 * rune + 0.9 * crack, g
    icem = material("ice", ("123a78", "1f62ae", "3b97dc", "82d0f6", "c9f1ff", "ffffff"), ice, glow=0.8, edge=0.0, grain=0.25)
    shard = material("shard", ("1f62ae", "3b97dc", "82d0f6", "c9f1ff", "ffffff"), glow=0.3)

    # the frost fang: a crescent with a thick back, a hollow-ground face and a bright cutting edge
    rings = []
    for i, (p, o) in enumerate(zip(pts, nr)):
        w = width(i / N)
        z = 0.5 + 1.7 * min(1, w / 10)
        inn, back = p - o * w * .62, p + o * w * .38
        rings.append([inn, p - o * w * .30 + Vector((0, 0, z * .55)), p + o * w * .16 + Vector((0, 0, z)), back + Vector((0, 0, z * .7)), back - Vector((0, 0, z * .7)), p + o * w * .16 - Vector((0, 0, z)), p - o * w * .30 - Vector((0, 0, z * .55))])
    tag(bl.loft("fang", rings, icem, part="fang"))["radial"] = tuple(C)
    # ice growing off the back
    for t, L, lean in ((.30, 9, 34), (.40, 13, 28), (.50, 8, 34), (.60, 11, 28), (.71, 7, 32), (.81, 4.5, 34)):
        i = t * N
        p = arc(t)
        o = (nr[int(i)] * (1 - i % 1) + nr[int(i) + 1] * (i % 1)).normalized()
        c = p + o * width(t) * .30
        cr = bl.loft("spike", [bl.ring(0, [(1.9, 0), (0, 1.5), (-1.9, 0), (0, -1.5)]), bl.ring(L * .6, [(1.2, 0), (0, 1.0), (-1.2, 0), (0, -1.0)]), bl.ring(L, [(.12, 0), (0, .12), (-.12, 0), (0, -.12)])], shard, part="spike")
        bl.move(cr, rot=(0, 0, math.degrees(math.atan2(o.y, o.x)) - 90 - lean))
        tag(bl.move(cr, tuple(c)), tuple(o))
    # light round the blade: a wide wash off the cutting edge, a thin one off the back, and front / back strips for the edge-on view
    inn = [p - o * width(i / N) * .50 for i, (p, o) in enumerate(zip(pts, nr))]
    aura_strip("fang_aura", inn, [q - o * (7.0 * min(1, width(i / N) / 6) * min(1, i / 5)) for i, (q, o) in enumerate(zip(inn, nr))], "frost", 0.75)
    bk = [p + o * width(i / N) * .34 for i, (p, o) in enumerate(zip(pts, nr))]
    aura_strip("fang_aura", bk, [q + o * 7.0 * min(1, width(i / N) / 5) * min(1, i / 4) for i, (q, o) in enumerate(zip(bk, nr))], "ice", 0.55)
    for k in (1, -1):
        aura_strip("fang_aura", [p + Vector((0, 0, k * .8)) for p in inn], [p + Vector((0, 0, k * 6)) for p in inn], "ice", 0.5)

    # the wolf's head that bites the blade: muzzle up, seen in profile from both faces
    hy = 58.0
    box("skull", (0.4, hy, 0), (9.4, 8.6, 8.6), fur)
    box("crown", (4.4, hy - 0.4, 0), (2.4, 7.4, 5.0), mask)                                # the dark stripe over the brow and down the muzzle
    box("muzzle", (2.9, hy + 8.4, 0), (4.0, 9.4, 5.2), white, rot=(0, 0, 4))
    box("bridge", (4.9, hy + 7.6, 0), (1.5, 8.4, 2.8), mask, rot=(0, 0, 4))
    box("nose", (3.0, hy + 13.4, 0), (3.6, 1.7, 3.4), iron, rot=(0, 0, 4))
    box("jaw", (-4.2, hy + 6.4, 0), (2.4, 8.8, 4.6), white, rot=(0, 0, 20))
    box("mouth", (-0.6, hy + 4.8, 0), (4.4, 2.0, 5.0), iron)
    for zz in (1, -1):
        box("eye", (2.3, hy + 2.0, 4.25 * zz), (1.9, 3.4, 0.9), eye, rot=(0, 0, -26))
        box("brow", (4.0, hy + 2.0, 4.0 * zz), (1.3, 4.2, 1.6), mask, rot=(0, 0, -22))
        box("cheek", (-1.8, hy - 1.6, 4.3 * zz), (5.0, 5.6, 1.3), white, rot=(0, 0, 24))
        box("cheek2", (-3.4, hy - 3.4, 3.4 * zz), (3.6, 5.0, 1.8), white, rot=(0, 0, 34))
        for x, y, L, r in ((1.2, hy + 11.6, 3.6, 90), (1.0, hy + 8.6, 2.2, 90), (-3.6, hy + 9.6, 3.0, -76)):
            tag(bl.move(bl.loft("tooth", [bl.ring(0, bl.lozenge(.9, .7)), bl.ring(L, bl.lozenge(.12, .1))], hot, part="tooth"), (x, y, 2.4 * zz), (0, 0, r)), (1, 0, 0))
        e = bl.plate("ear", [(-2.1, 0), (2.1, 0), (0.9, 7.4), (-0.6, 5.4)], -0.8, 0.8, fur, part="ear")
        tag(bl.move(e, (4.6, hy - 1.4, 3.0 * zz), (14 * zz, 0, -142)), (1, -.6, 0))
        e = bl.plate("ear_in", [(-1.0, .8), (1.0, .8), (0.6, 5.2), (-0.2, 4.2)], -1.0, 1.0, mask, part="ear")
        tag(bl.move(e, (4.6, hy - 1.4, 3.0 * zz), (14 * zz, 0, -142)), (1, -.6, 0))
        halo("eye_halo", (2.6, hy + 2.4, 4.9 * zz), 4.2, "ice", 0.32, planes="z")
    # neck fur in steps, a gold collar with a rune plate
    for k, (y, w) in enumerate(((52.4, 9.4), (49.8, 7.8))):
        box("ruff", (0.6, y, 0), (w, 3.0, w - 1.0), fur, rot=(0, 0, 4))
    box("collar", (0, 47.2, 0), (7.4, 2.4, 7.4), gold)
    box("collar2", (0, 45.4, 0), (5.8, 1.6, 5.8), iron)
    # haft: wrapped, with the ribbon Gleipnir wound round it
    tag(bl.sweep("haft", [Vector((0, y, 0)) for y in (0, 11, 22, 33, 45)], octa(4.6, 4.6, 0.29), navy, part="haft"))
    turns = [Vector((2.75 * math.cos(a), 5 + 36 * a / (2 * math.pi * 4), 2.75 * math.sin(a))) for a in np.linspace(0, 2 * math.pi * 4, 33)]
    rr = []
    for p in turns:
        o = Vector((p.x, 0, p.z)).normalized()
        rr.append([p + o * .25 + Vector((0, 1.0, 0)), p + o * .25 - Vector((0, 1.0, 0)), p - o * .35 - Vector((0, 1.0, 0)), p - o * .35 + Vector((0, 1.0, 0))])
    tag(bl.loft("gleipnir", rr, ribbon, part="gleipnir"))
    for y, w in ((1.2, 6.6), (24.5, 5.8), (42.6, 6.2)):
        box("band", (0, y, 0), (w, 1.8, w), gold)
    # pommel: an iron claw round a frost stone, and the staple that carries the chain
    box("pommel", (0, -1.6, 0), (5.4, 4.0, 5.4), iron)
    tag(bl.gem("stone", 1.7, hot, (0, -1.6, 2.5), sides=6, part="stone"))
    tag(bl.move(bl.gem("stone", 1.7, hot, (0, 0, 0), sides=6, part="stone"), (0, -1.6, -2.5), (180, 0, 0)))
    halo("stone_halo", (0, -1.6, 0), 6.5, "ice", 0.6, planes="zx")
    link("staple", (-0.6, -5.4, 0), (-.25, -1, 0), 0, iron, L=6.0, W=5.0, r=1.4)
    # the broken chain: in the hand the weapon points forward and mesh -x is down, so the chain falls that way
    ctrl = bl.smooth_path([(-1.4, -8.6, 0), (-5.5, -14.0, 0), (-13, -17.5, .6), (-22, -18.5, 0), (-31, -17.5, -.8), (-40, -17.0, 0)], 12)
    d = [0.0]
    for a, b in zip(ctrl, ctrl[1:]):
        d.append(d[-1] + (b - a).length)
    step, k, s = 5.2, 0, 2.2
    while s < d[-1] - 2.0:
        i = next(j for j in range(1, len(d)) if d[j] >= s)
        c = ctrl[i - 1].lerp(ctrl[i], (s - d[i - 1]) / (d[i] - d[i - 1]))
        tg = (ctrl[i] - ctrl[i - 1]).normalized()
        link("link%d" % k, c, tg, math.radians(18) + (math.pi / 2 if k % 2 else 0), gold if k % 3 else iron, part="chain")
        s, k = s + step, k + 1
    # the shackle at its end, snapped open: frost light in the break
    e = Vector((-47.0, -17.0, 0))
    cuff = [e + Vector((7.0 * math.cos(a), 7.0 * math.sin(a), 0)) for a in np.radians(np.linspace(0, 262, 10) - 58)]
    tag(bl.sweep("cuff", cuff, rect(2.2, 5.0), iron, part="cuff"), (0, 0, 1))
    tag(bl.sweep("cuff_rim", [e + (p - e) * 1.13 for p in cuff], rect(1.0, 2.0), gold, part="cuff"), (0, 0, 1))
    for j, p in ((0, cuff[0]), (1, cuff[-1])):
        dirv = (p - (cuff[1] if j == 0 else cuff[-2])).normalized()
        for q, l in ((-1.4, 3.0), (0.2, 4.4), (1.6, 2.4)):
            sp = bl.loft("break", [bl.ring(0, bl.lozenge(1.1, .8)), bl.ring(l, bl.lozenge(.1, .1))], hot, part="cuff")
            tag(bl.move(sp, (p.x, p.y, p.z + q), (0, 0, math.degrees(math.atan2(dirv.y, dirv.x)) - 90)), tuple(dirv))
    halo("break_halo", (cuff[0] + cuff[-1]) / 2, 8, "ice", 0.65, planes="zxy")
    aura_path("chain_aura", ctrl[2::6], 1.6, 3.6, "gold", 0.32)
    # splinters of frost circle the blade's root
    pv = (-23.0, 74.0, 0.0)
    ORBITS.append((3, pv, (0, 1, 0), 1.4, 0.0))
    for k in range(5):
        a = k * 2 * math.pi / 5 + .3
        sp = bl.loft("splinter", [bl.ring(-2.6, bl.lozenge(.1, .1)), bl.ring(0, bl.lozenge(1.1, .8)), bl.ring(2.6, bl.lozenge(.1, .1))], shard, part="splinter")
        bl.move(sp, rot=(20 * k - 30, 0, 25 * k))
        tag(bl.move(sp, (pv[0] + 9 * math.cos(a), pv[1] - 5 + 3.4 * (k - 2), 9 * math.sin(a))), orbit=3)
    return dict(height=1.4, place="0.15000 0.13000 45.000", gripxyz=(0.0, 14.0, 0.0), glow="FFFFFF 0.12 0.65 1.0", stages={}, grip=0.12)


# ================================================================ charts, skin, export
def charts(obs):
    """One flat chart per face: [(ob, poly, w, h, P(texels), n, d, uv in texels)]."""
    out = []
    for ob in obs:
        if ob.get("aura"):
            continue
        al = Vector(ob["along"])
        for poly in ob.data.polygons:
            n = poly.normal.copy()
            if n.length < .5 or poly.area < 1e-4:
                continue
            V = [ob.data.vertices[i].co.copy() for i in poly.vertices]
            if ob.get("radial"):                                                 # texel rows that follow a curved blade
                al = poly.center - Vector(ob["radial"])
            v = al - n * al.dot(n)
            if v.length < 0.2:
                v = max((b - a for a, b in zip(V, V[1:] + V[:1])), key=lambda e: e.length)
            v.normalize()
            u = v.cross(n).normalized()
            q = np.array([(p.dot(u), p.dot(v)) for p in V])
            lo, hi = q.min(0), q.max(0)
            w, h = (max(1, int(round(x))) for x in hi - lo)
            sx, sy = (hi - lo) / (w, h)
            gx, gy = np.meshgrid((np.arange(w) + .5) * sx + lo[0], hi[1] - (np.arange(h) + .5) * sy)
            o = V[0] - u * V[0].dot(u) - v * V[0].dot(v)
            P = np.array(o) + gx[..., None] * np.array(u) + gy[..., None] * np.array(v)
            d = np.full(gx.shape, 1e9)
            for a, b in zip(q, np.roll(q, -1, 0)):
                e = b - a
                L = np.hypot(*e)
                if L > 1e-6:
                    d = np.minimum(d, np.abs((gx - a[0]) * e[1] - (gy - a[1]) * e[0]) / L)
            uv = np.stack([(q[:, 0] - lo[0]) / sx, (hi[1] - q[:, 1]) / sy], 1)
            out.append(dict(ob=ob, poly=poly.index, w=w, h=h, P=P, n=n, d=d, uv=uv, mat=ob.data.materials[0].name))
    return out


def pack(ch):
    """Shelf packing, one texel of margin; the top 16 rows hold the light tiles."""
    x, y, row = 0, 17, 0
    for c in sorted(ch, key=lambda c: (-c["h"], -c["w"])):
        if x + c["w"] + 1 > ATLAS:
            x, y, row = 0, y + row + 1, 0
        c["x"], c["y"] = x, y
        x, row = x + c["w"] + 1, max(row, c["h"])
        assert y + c["h"] <= ATLAS, "the skin is full"
    return y + row


def build(wid):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    MATS.clear(), ORBITS.clear(), AURA_TILE.clear()
    cfg = {"veilbow": veilbow, "brokenbond": brokenbond}[wid]()
    obs = [o for o in bpy.context.scene.collection.objects if o.type == "MESH"]
    for o in obs:
        if not o.get("aura"):
            bl._clean(o)
    ch = charts(obs)
    used = pack(ch)
    skin, glow = np.zeros((ATLAS, ATLAS, 4)), np.zeros((ATLAS, ATLAS, 4))
    for c in ch:
        col, g = paint(MATS[c["mat"]], c["P"], c["n"], c["d"], np.repeat(1 - (np.arange(c["h"]) + .5)[:, None] / c["h"], c["w"], 1))
        X, Y, w, h = c["x"], c["y"], c["w"], c["h"]
        pad = lambda a: np.pad(a, ((0, 1), (0, 1), (0, 0)), mode="edge")[:ATLAS - Y, :ATLAS - X]                      # noqa: E731
        S = pad(np.concatenate([col, np.full((h, w, 1), 255.0)], 2))
        skin[Y:Y + S.shape[0], X:X + S.shape[1]] = S
        c["glow"] = bool((g > 0.02).any())
        if c["glow"]:
            G = pad(np.concatenate([col, g[..., None] * 255], 2))
            glow[Y:Y + G.shape[0], X:X + G.shape[1]] = G
    # light tiles: a strip (8 steps of falling alpha) and a stepped disc per colour and strength
    tx = 0
    for o in obs:
        if o.get("aura"):
            key = (o["aura"], round(o["strength"], 2), o["kind"])
            if key in AURA_TILE:
                continue
            n = 8 if o["kind"] == "strip" else 16
            assert tx + n <= ATLAS
            if n == 8:
                a = np.tile(((1 - (np.arange(8) + .5) / 8) ** 1.9)[None], (16, 1))
            else:
                yy, xx = np.mgrid[0:16, 0:16] - 7.5
                a = np.clip(1 - np.hypot(xx, yy) / 8.0, 0, 1) ** 1.9
            a = np.where(a < 0.02, 0, a)
            glow[0:16, tx:tx + n, :3] = np.array(AURA[o["aura"]]) * (a[..., None] > 0)
            glow[0:16, tx:tx + n, 3] = a * 255 * o["strength"]
            AURA_TILE[key] = tx
            tx += n
    # the game picks the blend by looking at the glow map (vfx/TextureAlpha): it must read as straight alpha, else vanilla's "eyes" type ignores the alpha and the soft strips turn into solid cards
    al8, rgb8 = glow[..., 3].astype(np.uint8), glow[..., :3].max(-1)
    glow[al8 == 0] = 0
    semi = (al8 > 8) & (al8 < 255)
    assert ((rgb8 > al8.astype(int) + 48) & semi).sum() > 0.25 * semi.sum(), "the glow map would be drawn without its alpha"
    lo = min(v.co.y for o in obs if not o.get("aura") and not o["pull_only"] and not o["orbit"] for v in o.data.vertices)
    hi = max(v.co.y for o in obs if not o.get("aura") and not o["pull_only"] and not o["orbit"] for v in o.data.vertices)
    scale = cfg["height"] / (hi - lo)
    k = 128.0 / ATLAS

    def lines(fn):
        rows = []
        same = lambda p, role: p                                                          # noqa: E731
        f = fn or same
        for c in ch:
            o = c["ob"]
            if o["pull_only"] and not fn:
                continue
            poly = o.data.polygons[c["poly"]]
            V = [f(tuple(o.data.vertices[i].co), o["role"]) for i in poly.vertices]
            uv = [((c["x"] + a) * k, (c["y"] + b) * k) for a, b in c["uv"]]
            if len(V) == 3:
                V, uv = V + V[-1:], uv + uv[-1:]
            layers = [o["orbit"]] if o["orbit"] else ([0, 2] if c["glow"] else [0])
            for ly in layers:
                rows.append((ly, V, uv, c["n"], o["part"]))
        for o in obs:
            if not o.get("aura") or (o["pull_only"] and not fn):
                continue
            x0 = AURA_TILE[(o["aura"], round(o["strength"], 2), o["kind"])]
            for poly in o.data.polygons:
                V = [f(tuple(o.data.vertices[i].co), o["role"]) for i in poly.vertices]
                e = .06
                uv = [(x0 + e, 8), (x0 + e, 9), (x0 + 8 - e, 9), (x0 + 8 - e, 8)] if o["kind"] == "strip" else [(x0, 16), (x0 + 16, 16), (x0 + 16, 0), (x0, 0)]
                if o["kind"] == "disc":
                    uv = [(min(max(a, x0 + e), x0 + 16 - e), min(b, 16 - e)) for a, b in uv]
                uv = [(a * k, b * k) for a, b in uv]
                n = poly.normal
                rows.append((2, V, uv, n, o["part"]))
                rows.append((2, V[::-1], uv[::-1], -n, o["part"]))
        return rows

    def write(suffix, fn):
        rows = lines(fn)
        assert len(rows) <= BUDGET, (wid + suffix, len(rows))
        assert all(math.isfinite(x) for r in rows for p in r[1] for x in p)
        head = ["# PREVIEW, modelled in Blender (headless, scripted: docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py)",
                "place %s %.6f %.3f" % (cfg["place"], scale, lo), "grip %.3f" % cfg["grip"], "gripxyz %.3f %.3f %.3f" % cfg["gripxyz"], "orient manual", "glow " + cfg["glow"]]
        for gid, pv, ax, sp, ph in ORBITS:
            p = fn(pv, "limb") if fn else pv
            head.append("orbit %d %.3f %.3f %.3f %g %g %g %.3f %.3f 1" % (gid, *p, *ax, sp, ph))
        i = 0
        while i < len(rows):                                                            # the part comments tools/weaponmotion/meshio.py reads
            j = i
            while j < len(rows) and rows[j][4] == rows[i][4]:
                j += 1
            head.append("# part %s %d %d" % (rows[i][4], i, j - i))
            i = j
        for ly, V, uv, n, part in rows:
            head.append("q %d " % ly + " ".join("%.3f %.3f %.3f %.3f %.3f" % (*p, *q) for p, q in zip(V, uv)) + " %.4f %.4f %.4f" % tuple(n))
        with open(os.path.join(OUT, "mesh", wid + suffix + ".txt"), "w", newline="\n") as fh:
            fh.write("\n".join(head) + "\n")
        cnt = {}
        for r in rows:
            cnt[r[0]] = cnt.get(r[0], 0) + 1
        print(wid + suffix, "quad lines", len(rows), "by layer", dict(sorted(cnt.items())), "scale %.5f" % scale, "y %.1f .. %.1f" % (lo, hi))

    for d in ("mesh", "model"):
        os.makedirs(os.path.join(OUT, d), exist_ok=True)
    from PIL import Image
    for a, nm in ((skin, wid), (glow, wid + "_glow")):
        Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, "mesh", nm + ".png"), optimize=True)
    write("", None)
    for sfx, fn in cfg["stages"].items():
        write(sfx, fn)
    print("   skin rows used %d of %d, light tiles %d" % (used, ATLAS, tx))
    # ---- the Blender files: real UVs and pixel materials on every object
    img = bpy.data.images.load(os.path.join(OUT, "mesh", wid + ".png"))
    gimg = bpy.data.images.load(os.path.join(OUT, "mesh", wid + "_glow.png"))
    img.pack(), gimg.pack()
    m = bpy.data.materials.new(wid + "_skin")
    m.use_nodes = True
    nt = m.node_tree
    a, g, b = nt.nodes.new("ShaderNodeTexImage"), nt.nodes.new("ShaderNodeTexImage"), nt.nodes["Principled BSDF"]
    a.image, g.image, a.interpolation, g.interpolation = img, gimg, "Closest", "Closest"
    b.inputs["Roughness"].default_value = .8
    b.inputs["Emission Strength"].default_value = 1.0
    nt.links.new(a.outputs[0], b.inputs["Base Color"])
    mix = nt.nodes.new("ShaderNodeMixRGB")
    mix.inputs[1].default_value = (0, 0, 0, 1)
    nt.links.new(g.outputs[1], mix.inputs[0])
    nt.links.new(g.outputs[0], mix.inputs[2])
    nt.links.new(mix.outputs[0], b.inputs["Emission Color"])
    for o in obs:
        if o.get("aura"):
            bpy.data.objects.remove(o)
            continue
        uvl = o.data.uv_layers.new(name="UV")
        o.data.materials.clear()
        o.data.materials.append(m)
        for c in ch:
            if c["ob"] == o:
                for li, q in zip(o.data.polygons[c["poly"]].loop_indices, c["uv"]):
                    uvl.data[li].uv = ((c["x"] + q[0]) / ATLAS, 1 - (c["y"] + q[1]) / ATLAS)
        o.hide_render = bool(o["pull_only"])
    bpy.context.preferences.filepaths.save_version = 0
    bpy.ops.wm.save_as_mainfile(filepath=os.path.join(OUT, "model", wid + ".blend"), compress=True)
    bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, "model", wid + ".glb"), export_format="GLB", use_renderable=True)


if __name__ == "__main__":
    for w in sys.argv[1:] or ("veilbow", "brokenbond"):
        build(w)
