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
MATS, ORBITS, CURVE = {}, [], {}          # CURVE: object name -> the line its texel rows follow


def hexc(*hs):
    return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in hs], float)


def noise(P, s=1.0, seed=0):
    """A repeatable 0..1 value per block of s units of space, so two faces that meet agree."""
    q = np.floor(np.asarray(P) / s + 0.001).astype(np.int64)
    h = (q[..., 0] * 73856093) ^ (q[..., 1] * 19349663) ^ (q[..., 2] * 83492791) ^ (seed * 2654435761)
    h = (h ^ (h >> 13)) * 1274126177 & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 0xFFFF) / 65535.0


def material(name, ramp, fn=None, glow=0.0, edge=1.0, grain=0.7, chart=None):
    """ramp: dark -> light. fn(P, n, d, s) -> a shift in ramp steps (or (shift, glow 0..1)); glow: strength of the additive copy (0 = none).
    chart(c, ramp) -> (colours, glow 0..1): paints a whole face itself instead, for patterns that must sit cleanly on the texel grid (c["tt"]: the 0..1 value stored on the points)."""
    m = bpy.data.materials.new(name)
    MATS[name] = dict(ramp=hexc(*ramp), fn=fn, glow=glow, edge=edge, grain=grain, mat=m, seed=len(MATS), chart=chart)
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


def aura_strip(name, inner, outer, col, strength=1.0, role="static", orbit=0, fade=None):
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
    ob["fade"] = [float(x) for x in (fade or [1] * n)]                                  # 1: full light at the inner line, 0: none (the texture starts further out)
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


def grade(ob, f):
    """Stores a 0..1 value per point (where along a petal, how high on a blade); it survives every later move and is handed to the painter as c["tt"]."""
    a = ob.data.attributes.new("tt", "FLOAT", "POINT")
    for v in ob.data.vertices:
        a.data[v.index].value = f(v.co)
    return ob


def leaf(name, L, W, m, part, curl=0.0, notch=False, rows=((0, .30), (.42, 1.0), (.76, .72)), ridge=.17, thick=.10):
    """A folded petal (or fur tuft) that grows along +y: two flanks that meet in a raised rib, a hollow back, a point or a notched tip."""
    rows = [(y * L, w * W / 2) for y, w in rows] + [(L, .42 * W / 2 if notch else 0.0)]
    V, F = [], []
    for i, (y, w) in enumerate(rows):
        z, last = curl * L * (y / L) ** 2, i == len(rows) - 1
        if last and not notch:
            V.append((0, y, z))
        else:
            ym = y - (.12 * L if last else 0)
            r = ridge * W * (.5 if last else 1)
            V += [(-w, y, z), (0, ym, z + r), (w, y, z), (0, ym, z + r - thick * W - .25)]
    for i in range(len(rows) - 1):
        a, b = 4 * i, 4 * i + 4
        for k in range(4):
            q = (a + k, a + (k + 1) % 4)
            F.append(q + ((b,) if b == len(V) - 1 else (b + (k + 1) % 4, b + k)))
    F.append((3, 2, 1, 0))
    if notch:
        F.append(tuple(range(len(V) - 4, len(V))))
    return grade(bl.obj(name, V, F, m, part), lambda p: min(1, max(0, p.y / L)))


def ramp_chart(steps, glow=0.0, tip=None):
    """Clean bands from base to tip: steps = where each next colour of the ramp starts."""
    def fn(c, r):
        i = np.searchsorted(steps, c["tt"])
        return r[np.clip(i, 0, len(r) - 1)], glow * (np.ones_like(c["tt"]) if tip is None else (c["tt"] > tip))
    return fn


# ================================================================ Veilbow
def veilbow():
    def pearl_chart(c, r):                                                              # silver-pearl: cool shade below, warm light on top, a step of rose and aqua between
        y = c["P"][..., 1]
        i = np.full(y.shape, 2)
        n = c["n"]
        i[:] = 4 if abs(n.z) > .9 else (5 if n.x > .55 else (0 if n.x < -.6 else (3 if n.x > 0 else 1)))
        if abs(n.z) > .9:
            sh = np.floor(np.abs(y) / 2.0) % 6
            i[:, 0], i[:, -1] = 2, 2
            i = np.where((sh == 0), 6, np.where(sh == 3, 7, i))
        return r[i], np.zeros(y.shape)
    pearl = material("pearl", ("7f86b4", "a3a9cf", "c6c6e0", "f3e6ee", "e9e7f3", "fff4e2", "f6d3e4", "cfe6f0"), chart=pearl_chart)
    plum = material("plum", ("1e1024", "30173a", "472253", "66306f", "8d4690"), lambda P, n, d, s: 0.9 * (noise(P * [1, .35, 1], 2, 3) > .72))
    gold = material("gold", ("6b3d17", "a5661f", "d99a34", "f6ca5c", "fff0a8"), lambda P, n, d, s: 0.9 * ((np.floor(P[..., 0] + P[..., 1]) % 6) == 0))
    def silk_chart(c, r):
        i = np.clip(np.floor(c["tt"] * 4.99).astype(int), 0, 4)
        i[:, 0] = i[:, -1] = 5                                                            # the lighter hem
        return r[i], np.zeros(i.shape)
    silk = material("silk", ("e0407f", "f56aa4", "ff93c2", "ffbfdb", "ffe4ef", "fff6fa"), chart=silk_chart)
    PINK = ("a02468", "e0508f", "ff8abf", "ffbcdc", "fff2f8")
    petal = material("petal", PINK, chart=ramp_chart((.12, .28, .55, .80)))
    petal_lit = material("petal_lit", PINK, chart=ramp_chart((.14, .30, .55, .80), glow=0.16, tip=.38))
    light = material("light", ("ff8cc4", "ffaad4", "ffc8e4", "ffe2f2", "ffffff"), lambda P, n, d, s: 0.8 * (d > 0.9), glow=0.7, edge=0)
    def weave_chart(c, r):
        i = np.full(c["tt"].shape, 3)
        i[:, 0] = i[:, -1] = 1                                                            # rose edge, bright core
        i = np.where(c["tt"] < .28, i - 1, i)                                             # the strand that passes underneath is a step darker
        return r[i], np.where(i >= 2, .28, .10)
    weave = material("weave", ("7d2060", "d63c92", "ff7cc2", "ffd2ec"), chart=weave_chart)
    dark = material("dark", ("150a1c", "1c0e26", "27143a"), edge=0, grain=0.0)
    wrap = material("wrap", ("3a1f16", "53301f", "70452b", "f0dfe6", "ffffff"),          # the shipped bow's brown leather, with pearl cord
                    lambda P, n, d, s: np.where((np.floor(P[..., 1] * 1.0 + np.abs(P[..., 2]) + np.abs(P[..., 0] - 14)) % 5) < 1, 1.6, -0.9), edge=0, grain=0.5)
    core = [(14.0, 5.5), (15.4, 11), (15.2, 18), (12.6, 25), (8.0, 32), (3.2, 38), (0.6, 42.5), (1.2, 46.5), (4.0, 49.0)]
    base = bl.smooth_path([(x, y, 0) for x, y in core], 2)
    nrm = normals_2d(base)
    n = len(base)
    for s in (1, -1):
        m = lambda p: Vector((p.x, p.y * s, p.z))                                       # noqa: E731
        path = [m(p) for p in base]
        out = [m(p - q * (1.2 + (4.3 * math.sin(math.pi * (i / (n - 1)) / 0.72) ** 0.8 if i / (n - 1) < 0.72 else 0.0))) for i, (p, q) in enumerate(zip(base, nrm))]
        al = (0, 1, 0)
        # belly strand (plum lacquer) and back strand (pearl): they part in the middle of the limb and meet again at the tip
        tag(bl.sweep("limb_belly", path, rect(1, 1), plum, scale=lambda t: (2.3 - .8 * t, 3.8 - 1.8 * t), part="limb"), al, "limb")
        tag(bl.sweep("limb_back", out, octa(1, 1, 0.22), pearl, scale=lambda t: (2.4 - .7 * t, 3.0 - 1.4 * t), part="limb"), al, "limb")
        # woven light between the strands, held by gold clasps
        k0, k1 = 2, 11
        mid = [(a + b) / 2 for a, b in zip(path, out)]
        gap = [max(0.3, (a - b).length - 2.0) for a, b in zip(path, out)]
        tag(bl.sweep("weave_bed", mid[k0:k1], rect(1, 1), dark, scale=[(gap[i] + .8, 0.5) for i in range(k0, k1)], part="weave"), al, "limb")
        # two thin strands that cross in a regular braid, over and under, on both faces
        nseg, turns = 25, 5
        cl = lambda L_, x: L_[int(x)].lerp(L_[min(int(x) + 1, len(L_) - 1)], x % 1) if hasattr(L_[0], "lerp") else L_[int(x)] * (1 - x % 1) + L_[min(int(x) + 1, len(L_) - 1)] * (x % 1)      # noqa: E731
        for st in (0, 1):
            line, dep = [], []
            for j in range(nseg + 1):
                x = k0 + (k1 - 1 - k0) * j / nseg
                ph = math.pi * turns * j / nseg + st * math.pi
                q = (cl(path, x) - cl(out, x)).normalized()
                line.append(cl(mid, x) + q * (cl(gap, x) * .5 - .25) * math.sin(ph))
                dep.append(.5 + .5 * math.cos(ph))
            for zz in (1, -1):
                V, F, tv = [], [], []
                for j, p in enumerate(line):
                    tg = (line[min(j + 1, nseg)] - line[max(j - 1, 0)]).normalized()
                    o = Vector((-tg.y, tg.x, 0)) * .45
                    dd = dep[j] if zz > 0 else 1 - dep[j]
                    z = Vector((0, 0, zz * (.42 + .45 * dd)))
                    V += [p + o + z, p - o + z]
                    tv += [dd, dd]
                F = [(2 * j, 2 * j + 1, 2 * j + 3, 2 * j + 2) for j in range(nseg)]
                me = bpy.data.meshes.new("strand")
                me.from_pydata([tuple(v) for v in V], [], F)
                me.update()
                if me.polygons[0].normal.z * zz < 0:
                    me.flip_normals()
                me.materials.append(weave)
                ob = bpy.data.objects.new("strand", me)
                bpy.context.scene.collection.objects.link(ob)
                ob["part"], ob["dens"] = "weave", 3.3
                CURVE[ob.name] = line
                a = me.attributes.new("tt", "FLOAT", "POINT")
                for i, v in enumerate(tv):
                    a.data[i].value = v
                tag(ob, al, "limb")
        for i in (1, 6, 11):
            c = mid[i]
            tg = (path[i + 1] - path[i - 1]).normalized()
            w = (path[i] - out[i]).length + 2.9
            box("clasp", c, (w, 1.5, 4.7 - 0.16 * i), gold, rot=(0, 0, math.degrees(math.atan2(tg.y, tg.x)) - 90), role="limb")
        # petal vanes: layered plates fanning off the back of the limb
        for j, (i, L, a) in enumerate(((3, 12.0, 24), (5, 10.0, 28), (7, 7.8, 33), (9, 5.8, 38))):
            c = out[i]
            p = leaf("vane", L, L * .40, petal, "vane", rows=((0, .45), (.45, 1.0)), ridge=.15, thick=.30)
            tgA = math.degrees(math.atan2((base[i + 1] - base[i - 1]).y, (base[i + 1] - base[i - 1]).x)) - 90
            bl.move(p, rot=(0, 0, tgA - a))
            if s < 0:
                bl.move(p, scale=(1, -1, 1))
            bl.move(p, (c.x + 0.5, c.y, 0))
            tag(p, (math.sin(math.radians(a)), s, 0), "limb")
        # recurve finial: a gold collar, a half-open bud with a drop of light
        tip = path[-1]
        d = (path[-1] - path[-2]).normalized()
        ang = math.degrees(math.atan2(d.y, d.x)) - 90
        box("collar", path[-2], (3.4, 1.5, 3.4), gold, rot=(0, 0, ang), role="limb")
        for az, ln, w, tilt in ((90, 8.6, 5.0, 30), (270, 8.6, 5.0, 30), (0, 6.4, 5.0, 24), (180, 6.4, 5.0, 24)):       # four petals round a core of light
            pp = leaf("bud", ln, w, petal_lit, "bud", curl=-.22)
            bl.move(pp, (0, 0, .7), (tilt, 0, 0))
            bl.move(pp, rot=(0, az, 0))
            bl.move(pp, tuple(tip), (0, 0, ang))
            tag(pp, d, "limb")
        g = tip + d * 5.6
        tag(bl.gem("bud_light", 1.7, light, tuple(g), sides=6, part="bud_light", depth=1.0), role="limb")
        halo("bud_halo", g, 6.5, "rose", 0.4, role="limb")
        # the silk veil: one long and one short ribbon, hanging down and back from the nocks beside the string, turning once, forked at the end (in the hand mesh +y is DOWN)
        pr = [(1.2, -43.5, 1.6), (-3.4, -42.0, 3.0), (-6.4, -36.5, 3.8), (-5.6, -29.5, 3.4), (-7.6, -22.5, 2.6), (-11.0, -16.0, 2.8)] if s < 0 else [(1.2, 43.5, -1.6), (-3.2, 45.0, -3.0), (-6.4, 49.0, -3.4), (-8.4, 53.2, -3.0), (-12.6, 57.0, -2.6)]
        rb = bl.smooth_path(pr, 3)
        m_ = len(rb) - 1
        cut_ = round(m_ * .68)

        def silk_run(i0, i1, wf, off):
            rings, tv = [], {}
            for i in range(i0, i1 + 1):
                t = i / m_
                tg = (rb[min(i + 1, m_)] - rb[max(i - 1, 0)]).normalized()
                tw = math.radians(10 + 55 * math.sin(math.pi * t * 1.2))
                side = Vector((-tg.y, tg.x, 0)).normalized()
                lat = side * math.cos(tw) + Vector((0, 0, 1)) * math.sin(tw)
                up = lat.cross(tg).normalized() * .17
                c = rb[i] + lat * off(t)
                w = lat * wf(t) / 2
                rings.append([c - w - up, c + w - up, c + w + up, c - w + up])
            ob = bl.loft("ribbon", rings, silk, part="ribbon")
            a = ob.data.attributes.new("tt", "FLOAT", "POINT")
            for v in ob.data.vertices:
                a.data[v.index].value = (i0 + v.index // 4) / m_
            ob["dens"] = 2.0
            CURVE[ob.name] = rb
            tag(ob, (0, 1, 0), "limb")
        wd = lambda t: 1.6 + 1.9 * min(1, t / .25)                                        # noqa: E731
        silk_run(0, cut_, wd, lambda t: 0)
        u = lambda t: (t - cut_ / m_) / (1 - cut_ / m_)                                   # noqa: E731
        for k, end in ((1, m_), (-1, m_ - 1)):
            silk_run(cut_, end, lambda t: max(.12, 1.75 * (1 - u(t) * m_ / end)), lambda t, k=k: k * (.875 + .9 * u(t)))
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
            pp = leaf("drift", 3.6, 2.4, petal, "drift", rows=((0, .3), (.5, 1.0)))
            bl.move(pp, rot=(35 + 20 * k, 40 * k, 25 * k))
            bl.move(pp, (pv[0] + 9.5 * math.cos(a), pv[1] - 5 * s + 3.3 * (k - 1.5), 9.5 * math.sin(a)))
            tag(pp, orbit=gid, role="limb")
    tag(bl.gem("nock_bead", 1.15, light, (path[12].x - 1.3, 0, 0), sides=6, depth=1.0, part="string"), role="string")          # the shipped bow's pearl of light on the string
    halo("bead_halo", (path[12].x - 1.3, 0, 0), 3.6, "rose", 0.6, role="string")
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
            pp = leaf("blossom", 5.9, 4.7, petal_lit, "blossom", notch=True, curl=.05, rows=((0, .35), (.55, 1.0)))
            if zz < 0:
                bl.move(pp, rot=(0, 180, 0))
            bl.move(pp, rot=(12 * zz, 0, math.degrees(a) - 90))
            bl.move(pp, (HC[0] + 0.4, HC[1], 1.5 * zz))
            tag(pp, (math.cos(a), math.sin(a), 0))
        hrt = bl.gem("heart", 1.9, light, (0, 0, 0), sides=6, part="heart")
        if zz < 0:
            bl.move(hrt, rot=(180, 0, 0))
        tag(bl.move(hrt, (HC[0] + 0.4, HC[1], 1.9 * zz)))
    # the same flower turned to the enemy: four petals and a cut heart stone on the front of the riser
    for k in range(4):
        pp = leaf("front", 3.8 if k % 2 else 5.0, 3.4, petal_lit, "blossom", curl=.10, rows=((0, .35), (.5, 1.0)))
        bl.move(pp, rot=(0, 0, 90 * k))
        tag(bl.move(pp, (22.6, 0, 0), (0, 90, 0)), (0, math.cos(math.pi / 2 * k), math.sin(math.pi / 2 * k) + .01))
    tag(bl.gem("heart_front", 1.7, light, (23.2, 0, 0), sides=6, axis="x", part="heart", depth=1.0))
    halo("heart_halo", (HC[0] + .4, HC[1], 0), 13, "rose", 0.42, planes="zxy")
    fletch = material("fletch", PINK, edge=0.8, grain=0.0)
    # drawn only: the arrow of petal light, on the string (the pull stages show it; at rest there is none)
    ar = [Vector((-26, 0, 0)), Vector((29, 0, 0))]
    tag(bl.sweep("arrow", ar, rect(1.0, 1.0), light, part="arrow"), (1, 0, 0), "arrow", pull_only=True)
    for turn in (0, 90):                                                                  # a broad head, crossed, so it reads from every side
        hd = bl.plate("arrow_head", [(27.5, -3.4), (31, -2.5), (41, 0), (31, 2.5), (27.5, 3.4), (30, 0)], -0.45, 0.45, light, part="arrow")
        tag(bl.move(hd, rot=(turn, 0, 0)), (1, 0, 0), "arrow", pull_only=True)
    for sgn in (1, -1):
        tag(bl.plate("arrow_fl", [(-25, 0.4 * sgn), (-18, 0.4 * sgn), (-21, 2.2 * sgn), (-27.0, 2.6 * sgn)], -0.3, 0.3, fletch, part="arrow"), (1, 0, 0), "arrow", pull_only=True)
    before = set(bpy.data.objects)
    aura_path("arrow_aura", [ar[0].lerp(ar[1], x) for x in (0, .15, .5, .85, 1)], 0.4, 3.2, "pearl", 0.7, role="arrow")
    halo("nock_halo", (-25.5, 0, 0), 6, "rose", 0.8, role="arrow")
    halo("head_halo", (33, 0, 0), 7, "pearl", 0.6, role="arrow")
    for o in set(bpy.data.objects) - before:
        o["pull_only"] = True

    draw, flex, yn = 26.0, 11.0, 42.5
    ny = abs(nock.y)

    def pull(f):
        def fn(p, role):
            t = min(1.35, abs(p[1]) / yn)
            bend = -f * flex * t ** 1.8
            if role == "limb":
                return (p[0] + bend, p[1] * (1 - 0.08 * f * t), p[2])
            if role == "string":                                                     # straight from the bent tip to the fingers
                k, tn = min(1.0, abs(p[1]) / ny), ny / yn
                return (p[0] - f * (flex * tn ** 1.8 * k + draw * (1 - k)), p[1] * (1 - 0.08 * f * tn), p[2])
            if role == "arrow":
                return (p[0] + 26.0 + 0.3 - f * draw, p[1], p[2])
            return p
        return fn
    return dict(height=1.2, place="0.92426 0.92426 225.000", gripxyz=(14.0, 0.0, 0.0), glow="FFFFFF 0.10 0.70 1.0",
                stages={"_pull1": pull(0.40), "_pull2": pull(0.75), "_pull3": pull(1.0)}, grip=0.5)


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


def leafless(x, y, z, L, r, turn, m):
    """A tooth: a four-sided spike of length L; turn 0 points up, 180 down."""
    ob = grade(bl.loft("tooth", [bl.ring(0, bl.lozenge(r, r * .8)), bl.ring(L, bl.lozenge(.1, .1))], m, part="tooth"), lambda p: p.y / L)
    return bl.move(ob, (x, y, z), (0, 0, turn))


def brokenbond():
    iron = material("iron", ("1b2130", "2d3547", "465166", "6a778e", "9fafc4"), lambda P, n, d, s: -0.7 * (noise(P, 2, 5) > .8))
    gold = material("gold", ("5f3512", "9c5f1c", "d2912f", "f3c455", "fff0a8"), lambda P, n, d, s: 0.9 * ((np.floor(P[..., 0] + P[..., 1] + P[..., 2]) % 7) == 0))
    # the wolf is modelled lying level, facing -x (brow up), then tipped by TIP degrees and set on the haft; the coat is painted in that frame: dark saddle, slate flank, pale frost below
    TIP, HEAD = 58.0, Vector((-1.6, 57.0, 0))
    ct, st = math.cos(math.radians(TIP)), math.sin(math.radians(TIP))

    def coat(c, r):
        X, Y = c["P"][..., 0] - HEAD.x, c["P"][..., 1] - HEAD.y
        x, y = X * ct - Y * st, X * st + Y * ct
        jag = 1.2 * (np.floor(x / 3.0) % 2)                                               # a stepped border between the coat's tones
        top = np.interp(x, [-17, -8, -4, 6], [2.4, 3.0, 5.6, 3.4])
        i = np.where(y > top + jag, 0, np.where(y > top - 1.6 - np.clip(x + 7, 0, 3) + jag, 1, np.where(y > top - 2.6 - np.clip(x + 7, 0, 4) * 1.3 + jag, 2, 3)))
        if c["n"].z == 0 or abs(c["n"].z) < .4:                                           # faces that look up are a step lighter, so the ridge of the back shows
            up = c["n"].x * st + c["n"].y * ct
            i = np.clip(i + (up > .6), 0, 3)
        return r[i], np.zeros(i.shape)
    WOLF = ("1c2c50", "4a628f", "9fb5d6", "f6faff")
    fur = material("fur", WOLF, chart=coat)
    tuft = material("tuft", WOLF, chart=ramp_chart((.14, .48, .78)))
    mask = material("mask", ("0e172c", "16233f", "223356", "35486c"), edge=0.8, grain=0)
    maw = material("maw", ("2a0f1e", "4a1830", "6d2644"), edge=0, grain=0)
    nose_m = material("nose", ("05080f", "0c1220", "1a2438", "3b4a66"), edge=0.9, grain=0)
    fang_m = material("tooth", ("9fc8e4", "d3ecfa", "f6fcff", "ffffff"), chart=ramp_chart((.12, .35, .7), glow=.25))
    navy = material("navy", ("0b1226", "141f3d", "20305a", "31477c", "4a66a4"),
                    lambda P, n, d, s: -1.0 * ((np.floor(P[..., 1] + 0.6 * P[..., 0]) % 4) == 0), edge=0.3)
    ribbon = material("ribbon", ("b0721c", "e2a63a", "ffd873", "fff0b0", "ffffff"), glow=0.35, edge=0.4)
    eye = material("eye", ("20c8ff", "70e4ff", "ffffff"), glow=1.0, edge=0)
    hot = material("hot", ("2aa8ff", "7fdcff", "c8f5ff", "ffffff"), glow=0.95, edge=0)

    # ---- the frost fang: a sickle that leaves the jaws, tapers all the way to a needle and opens forwards (heading in degrees, 180 = straight ahead of the edge)
    N, LEN, H0, H1 = 15, 63.0, 120.0, 208.0
    seg = LEN / N
    pts = [Vector((-6.4, 58.6, 0))]
    for i in range(N):
        h = math.radians(H0 + (H1 - H0) * ((i + .5) / N) ** .9)
        pts.append(pts[-1] + Vector((math.cos(h), math.sin(h), 0)) * seg)
    nr = [-v for v in normals_2d(pts)]                                                   # outward: the back of the blade

    def width(t):
        return 10.6 * max(0.0, 1 - t) ** .55 + .12
    # one half of the section, edge -> back: (share of the width, thickness): narrow edge bevel, hollow ground face, a step up, the raised spine, the back
    HALF = [(.15, .42), (.62, .95), (.67, 1.75), (.82, 2.35), (1.0, 1.05)]
    RUNES = {3: ("..#..", ".###.", "#.#.#", "..#..", "..#..", "..#..", "..#.."), 5: ("#...#", "#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#"),
             7: ("#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#"), 9: ("#.#.#", "#.#.#", ".###.", "..#..", "..#..", "..#..", "..#..")}

    def ice(c, r):
        """Every facet of the section has its own flat tone; a rune fills one ground face each, laid on the face's own texel grid."""
        e = float(c["tt"].mean())
        cen = c["ob"].data.polygons[c["poly"]].center
        i = min(range(N), key=lambda i: ((pts[i] + pts[i + 1]) / 2 - Vector((cen.x, cen.y, 0))).length)
        h, w = c["h"], c["w"]
        sh = np.zeros((h, w), int)
        g = np.zeros((h, w))
        if e < .15:                                                                       # the cutting edge
            return r[np.full((h, w), 6)], np.full((h, w), .9)
        if e < .60:                                                                       # ground face
            sh[:] = np.where(c["tt"] < .30, 4, 3)
            if i in RUNES:
                assert h >= 9 and w >= 6, ("no room for a clean rune", i, h, w)
                sh[:] = 1
                sh[0], sh[-1] = 3, 3
                m = np.array([[ch == "#" for ch in row] for row in RUNES[i]])
                y0, x0 = (h - 7) // 2, (w - 5) // 2
                sh[y0:y0 + 7, x0:x0 + 5][m] = 6
                g[y0:y0 + 7, x0:x0 + 5][m] = .8
            return r[sh], g
        if e < .66:
            return r[np.full((h, w), 0)], g                                               # the step
        if e < .80:
            return r[np.full((h, w), 5)], g + .10                                         # rise of the spine, catches the light
        if e < .97:
            return r[np.full((h, w), 1)], g                                               # dark back
        return r[np.full((h, w), 2)], g
    icem = material("ice", ("0d2a5c", "17458a", "2467b4", "3f93d6", "7cc6f4", "a8e2ff", "ffffff"), chart=ice)
    shard = material("shard", ("1f62ae", "3b97dc", "82d0f6", "c9f1ff", "ffffff"), chart=ramp_chart((.10, .30, .55, .8), glow=.3, tip=.3))
    rings, ee = [], []
    for i, (p, o) in enumerate(zip(pts, nr)):
        w = width(i / N) * (1 if i else .4)                                              # the root is hidden in the jaws
        th = min(1.0, .12 + w / 9)
        at = lambda f, z: p + o * w * (f - .62) + Vector((0, 0, z * th))                 # noqa: E731
        rings.append([at(0, 0)] + [at(f, z) for f, z in HALF] + [at(f, -z) for f, z in reversed(HALF)])
        ee += [0] + [f for f, _ in HALF] + [f for f, _ in reversed(HALF)]
    fang = bl.loft("fang", rings, icem, part="fang")
    a = fang.data.attributes.new("tt", "FLOAT", "POINT")
    for k, v in enumerate(ee):
        a.data[k].value = v
    fang["dens"] = 2.25
    CURVE[fang.name] = pts
    tag(fang)

    def on_blade(t):
        i = min(int(t * N), N - 1)
        x = t * N - i
        return pts[i].lerp(pts[i + 1], x), nr[i].lerp(nr[i + 1], x).normalized()

    def shard_at(name, c, d, L, r, **kw):
        cr = bl.loft(name, [bl.ring(0, [(r, 0), (0, r * .8), (-r, 0), (0, -r * .8)]), bl.ring(L * .55, [(r * .62, 0), (0, r * .5), (-r * .62, 0), (0, -r * .5)]), bl.ring(L, [(.1, 0), (0, .1), (-.1, 0), (0, -.1)])], shard, part=name)
        grade(cr, lambda p: p.y / L)
        bl.move(cr, tuple(c), (0, 0, math.degrees(math.atan2(d.y, d.x)) - 90))
        return tag(cr, tuple(d), **kw)
    # ice growing off the back, leaning towards the point, smaller and smaller
    for t, L in ((.30, 11.0), (.40, 8.0), (.50, 9.0), (.60, 6.0), (.70, 5.0), (.80, 3.4)):
        p, o = on_blade(t)
        d = (o + Vector((o.y, -o.x, 0)) * -.62).normalized()
        c = p + o * width(t) * .28
        shard_at("spike", c, d, L, .9 + L * .08)
        for q in (Vector((-d.y, d.x, 0)), Vector((d.y, -d.x, 0)), Vector((0, 0, 1)), Vector((0, 0, -1))):        # a little light round every spike, from all sides
            aura_strip("spike_aura", [c + d * 1.5, c + d * L * .95], [c + d * 1.5 + q * 3.4, c + d * (L + 1.0) + q * .8], "ice", 0.55, fade=[.8, .1])
    # light over the whole blade, jaw to needle: off the edge, off the back, straight to the front and back, and slanting back; width and strength both run out to nothing at the two ends
    ramp_ = [min(1.0, i / 4.5) * min(1.0, (N - i) / 6.0) for i in range(N + 1)]
    fd = [x ** .8 for x in ramp_]
    inn = [p - o * width(i / N) * .55 for i, (p, o) in enumerate(zip(pts, nr))]
    bk = [p + o * width(i / N) * .30 for i, (p, o) in enumerate(zip(pts, nr))]
    aura_strip("fang_aura", inn, [q - o * (.2 + 5.5 * r) for q, o, r in zip(inn, nr, ramp_)], "frost", 0.6, fade=fd)
    aura_strip("fang_aura", bk, [q + o * (.2 + 7.5 * r) for q, o, r in zip(bk, nr, ramp_)], "ice", 0.55, fade=fd)
    zv = Vector((0, 0, 1))
    for k in (1, -1):
        aura_strip("fang_aura", [p + zv * k * .5 for p in pts], [p + zv * k * (.6 + 6.0 * r) for p, r in zip(pts, ramp_)], "ice", 0.5, fade=fd)
        aura_strip("fang_aura", [p + zv * k * .5 for p in bk], [p + o * (.1 + 6.0 * r) + zv * k * (.6 + 4.4 * r) for p, o, r in zip(bk, nr, ramp_)], "ice", 0.4, fade=fd)

    # ---- the wolf: a profile you can read. Snout with a stepped brow, dark nose, open jaws round the blade's root, ears swept back, a jagged ruff over the collar
    def seat(ob, along=(1, 0, 0), **kw):
        bl.move(ob, tuple(HEAD), (0, 0, -TIP))
        v = Vector(along)
        return tag(ob, (v.x * ct + v.y * st, -v.x * st + v.y * ct, v.z), **kw)

    def hull(name, secs, m, part, sub=1.0):
        """Blocky loft along x: (x, y low, y high, half depth low, half depth high, chamfer)."""
        R = []
        for x, y0, y1, d0, d1, k in secs:
            R.append([Vector(v) for v in ((x, y0, d0 - k), (x, y0 + k, d0), (x, y1 - k, d1), (x, y1, d1 - k), (x, y1, -d1 + k), (x, y1 - k, -d1), (x, y0 + k, -d0), (x, y0, -d0 + k))])
        return seat(bl.loft(name, R, m, part=part))
    hull("muzzle", [(-14.2, -.4, 3.2, 2.0, 1.7, .4), (-11.0, -1.2, 3.7, 2.6, 2.0, .5), (-6.6, -2.0, 4.4, 3.4, 2.4, .6)], fur, "wolf")
    hull("skull", [(-6.8, -1.8, 6.6, 3.5, 2.6, .8), (-4.0, -3.4, 8.0, 4.5, 3.6, 1.0), (2.0, -5.0, 8.2, 4.7, 3.8, 1.1), (7.0, -6.4, 5.2, 4.0, 3.2, 1.0), (11.0, -5.8, 2.6, 3.0, 2.6, .8)], fur, "wolf")
    hull("nose", [(-15.6, 1.2, 3.2, 1.3, 1.3, .3), (-14.8, .8, 4.0, 2.0, 1.8, .4), (-12.8, 2.2, 4.1, 1.8, 1.7, .4)], nose_m, "wolf")
    JAW = 27.0                                                                            # how far the lower jaw is dropped, degrees, hinged under the ear

    def jaw(ob, **kw):
        bl.move(ob, (-1.0, -3.6, 0), (0, 0, JAW))
        return seat(ob, **kw)
    R = []
    for x, y0, y1, d in ((-11.4, -1.2, -.1, 1.2), (-10.2, -2.0, 0, 1.8), (-5.5, -2.7, 0, 2.4), (.8, -4.2, 0, 3.3)):
        R.append([Vector(v) for v in ((x, y0, d * .6), (x, (y0 + y1) / 2, d), (x, y1, d * .9), (x, y1, -d * .9), (x, (y0 + y1) / 2, -d), (x, y0, -d * .6))])
    jaw(bl.loft("jaw", R, fur, part="wolf"))
    seat(box("maw", (-3.4, -4.0, 0), (4.6, 4.6, 5.2), maw))
    seat(box("lip", (-9.6, -1.2, 0), (9.0, .7, 4.7), maw, rot=(0, 0, 5)))
    for zz in (1, -1):
        for x, y, L, r in ((-12.4, -.5, 4.8, .95), (-9.8, -1.2, 2.2, .7), (-7.7, -1.6, 1.8, .7)):                    # upper row, closing on the blade's back
            seat(leafless(x, y, 1.75 * zz, L, r, 180, fang_m), (0, -1, 0))
        for x, L, r in ((-10.2, 4.0, .85), (-7.9, 2.0, .65), (-5.9, 1.8, .65)):                                   # lower row
            jaw(leafless(x, -.3, 1.6 * zz, L, r, 0, fang_m), along=(0, 1, 0))
        # a slanted burning eye under a heavy brow
        z0, z1 = (3.2, 4.75) if zz > 0 else (-4.75, -3.2)
        seat(bl.plate("eye", [(-6.3, 2.5), (-3.0, 3.6), (-2.4, 5.0), (-5.2, 4.4)], z0, z1, eye, part="eye"))
        seat(bl.plate("socket", [(-7.0, 1.9), (-2.4, 2.9), (-1.4, 5.4), (-5.6, 5.0)], z0 * .98, z1 * .98, nose_m, part="wolf"))
        seat(bl.plate("brow", [(-7.4, 4.3), (-1.4, 5.4), (-.6, 7.6), (-6.4, 6.5)], min(2.4 * zz, 5.3 * zz), max(2.4 * zz, 5.3 * zz), mask, part="wolf"))
        # ears: upright, pointed, swept back; a dark hollow towards the front
        e = bl.loft("ear", [[Vector(v) for v in ((-2.9, 0, -.9), (2.9, 0, -1.2), (2.9, 0, 1.2), (-2.9, 0, .9))], [Vector(v) for v in ((-1.5, 4.8, -.7), (2.5, 4.8, -.9), (2.5, 4.8, .9), (-1.5, 4.8, .7))], [Vector(v) for v in ((1.0, 9.4, -.1), (1.3, 9.4, -.1), (1.3, 9.4, .1), (1.0, 9.4, .1))]], tuft, part="wolf")
        grade(e, lambda p: min(1, max(0, p.y / 9.4)) * .6)
        seat(bl.move(e, (1.0, 6.6, 2.7 * zz), (12 * zz, 0, -12)), (.5, 1, 0))
        e = bl.plate("ear_in", [(-1.8, 1.0), (1.6, 1.0), (1.5, 4.6), (1.0, 7.0), (-.8, 4.4)], min(0, 1.25 * zz), max(0, 1.25 * zz), maw, part="wolf")
        seat(bl.move(e, (1.0, 6.6, 2.7 * zz), (12 * zz, 0, -12)), (.5, 1, 0))
        # cheek and neck ruff: tufts laid like shingles, pale at the tips, the last row over the collar
        for x, y, z, L, W, a in ((-1.6, 1.2, 4.3, 7.0, 4.0, -96), (-2.0, -2.0, 4.2, 7.0, 4.0, -116), (3.4, 3.4, 3.6, 7.6, 4.2, -84), (3.6, .2, 3.8, 8.6, 4.4, -100), (3.0, -3.2, 3.6, 8.0, 4.2, -122)):
            f = leaf("tuft", L, W, tuft, "wolf", rows=((0, .8), (.45, 1.0)), ridge=.20, curl=.06)
            if zz < 0:
                bl.move(f, rot=(0, 180, 0))
            seat(bl.move(f, (x, y, z * zz), (0, 0, a)), (math.sin(math.radians(-a)), math.cos(math.radians(a)), 0))
        c = Vector((-4.3, 3.8, 5.0 * zz))
        halo("eye_halo", HEAD + Vector((c.x * ct + c.y * st, -c.x * st + c.y * ct, c.z)), 4.2, "ice", 0.32, planes="z")
    for x, y, L, a in ((5.0, 5.6, 8.0, -62), (8.0, 3.2, 7.4, -80), (7.0, -4.6, 7.0, -128)):                         # mane down the back of the neck, and the throat
        f = leaf("tuft", L, 5.0, tuft, "wolf", rows=((0, .8), (.45, 1.0)), ridge=.3, thick=.6)
        seat(bl.move(f, (x, y, 0), (0, 0, a)), (math.sin(math.radians(-a)), math.cos(math.radians(a)), 0))
    box("neck", (.6, 49.4, 0), (6.4, 4.4, 6.2), mask)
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
    link("staple", (0, -5.8, 0), (0, -1, 0), 0, gold, L=7.4, W=6.4, r=1.6)                 # the shipped weapon's gold ring at the end of the grip
    # the broken chain. The third-person hold has mesh -x down, the first-person one roughly mesh -y: it falls along a line between the two, so it hangs slack in both
    ctrl = bl.smooth_path([(0, -8.6, 0), (-1.8, -13.3, .3), (-4.2, -18.0, .5), (-6.2, -22.9, 0), (-7.8, -27.8, -.3)], 12)
    d = [0.0]
    for a, b in zip(ctrl, ctrl[1:]):
        d.append(d[-1] + (b - a).length)
    step, k, s = 5.2, 0, 2.2
    while s < d[-1] - 1.4:
        i = next(j for j in range(1, len(d)) if d[j] >= s)
        c = ctrl[i - 1].lerp(ctrl[i], (s - d[i - 1]) / (d[i] - d[i - 1]))
        tg = (ctrl[i] - ctrl[i - 1]).normalized()
        link("link%d" % k, c, tg, math.radians(18) + (math.pi / 2 if k % 2 else 0), gold if k % 3 else iron, part="chain")
        s, k = s + step, k + 1
    # the shackle at its end, snapped open: frost light in the break
    e = Vector((-10.0, -33.8, 0))
    cuff = [e + Vector((6.2 * math.cos(a), 6.2 * math.sin(a), 0)) for a in np.radians(np.linspace(0, 262, 10) - 61)]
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
    pv = (-28.0, 68.0, 0.0)
    ORBITS.append((3, pv, (0, 1, 0), 1.4, 0.0))
    for k in range(5):
        a = k * 2 * math.pi / 5 + .3
        sp = bl.loft("splinter", [bl.ring(-2.6, bl.lozenge(.1, .1)), bl.ring(0, bl.lozenge(1.1, .8)), bl.ring(2.6, bl.lozenge(.1, .1))], shard, part="splinter")
        grade(sp, lambda p: abs(p.y) / 2.6)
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
            if ob.name in CURVE:                                                 # texel rows that follow a curved blade
                cv = CURVE[ob.name]
                i = min(range(len(cv) - 1), key=lambda i: ((cv[i] + cv[i + 1]) / 2 - poly.center).length)
                al = cv[i + 1] - cv[i]
            v = al - n * al.dot(n)
            if v.length < 0.2:
                v = max((b - a for a, b in zip(V, V[1:] + V[:1])), key=lambda e: e.length)
            v.normalize()
            u = v.cross(n).normalized()
            q = np.array([(p.dot(u), p.dot(v)) for p in V])
            lo, hi = q.min(0), q.max(0)
            dn = ob.get("dens", 1.0)
            w, h = (max(1, int(round(x * dn))) for x in hi - lo)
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
            tt = None
            if "tt" in ob.data.attributes:                                       # the stored value is linear over a face: fit it, read it per texel
                a = ob.data.attributes["tt"].data
                k = np.linalg.lstsq(np.c_[q, np.ones(len(q))], np.array([a[i].value for i in poly.vertices]), rcond=None)[0]
                tt = np.clip(k[0] * gx + k[1] * gy + k[2], 0, 1)
            uv = np.stack([(q[:, 0] - lo[0]) / sx, (hi[1] - q[:, 1]) / sy], 1)
            out.append(dict(ob=ob, poly=poly.index, w=w, h=h, P=P, n=n, d=d, uv=uv, tt=tt, mat=ob.data.materials[0].name))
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
    MATS.clear(), ORBITS.clear(), CURVE.clear(), AURA_TILE.clear()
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
        if MATS[c["mat"]]["chart"]:
            col, g = MATS[c["mat"]]["chart"](c, MATS[c["mat"]]["ramp"])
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
            nn = c["n"]
            if fn and o["role"] == "limb":                                                # a bent limb is lit by its bent faces
                nn = (Vector(V[1]) - Vector(V[0])).cross(Vector(V[2]) - Vector(V[0])).normalized()
            if len(V) == 3:
                V, uv = V + V[-1:], uv + uv[-1:]
            layers = [o["orbit"]] if o["orbit"] else ([0, 2] if c["glow"] else [0])
            for ly in layers:
                rows.append((ly, V, uv, nn, o["part"]))
        for o in obs:
            if not o.get("aura") or (o["pull_only"] and not fn):
                continue
            x0 = AURA_TILE[(o["aura"], round(o["strength"], 2), o["kind"])]
            for poly in o.data.polygons:
                V = [f(tuple(o.data.vertices[i].co), o["role"]) for i in poly.vertices]
                e = .06
                if o["kind"] == "strip":
                    fd, vi = list(o["fade"]), poly.vertices
                    uv = [(x0 + e + (8 - 2 * e) * (1 - fd[vi[0]]), 8), (x0 + e + (8 - 2 * e) * (1 - fd[vi[1]]), 9), (x0 + 8 - e, 9), (x0 + 8 - e, 8)]
                else:
                    uv = [(x0, 16), (x0 + 16, 16), (x0 + 16, 0), (x0, 0)]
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
