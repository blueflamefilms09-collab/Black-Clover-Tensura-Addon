"""Small modelling kit for the lower-rank follower weapons (PREVIEW ONLY, nothing here is wired into the mod).

Geometry is made in Blender's Python module (bpy 5.3, headless, bmesh + bevel / convex-hull operators) from the scripts in this folder; the pixel skins are painted
by script (numpy), one texel at a time in the part's own 3D space, so the pixels line up across facets. Not hand-modelled in the Blender or Blockbench window.
Output is the mod's own weapon mesh format (see tools/gen_weapon_models.py), so the preview renders exactly the files a port would copy.

Units: 1 unit = 1/40 block in the hand. y = length, x = width, z = thickness (+z is the front face).
Layers: 0 body, 2 glow (additive, full bright), 3+ orbit groups (client/WeaponUpgrade: body cutout + additive glow, turning about a pivot).
"""
import math
import os


import bpy
import bmesh
import numpy as np
from mathutils import Matrix, Vector

UNIT = 1 / 40
ATLAS = 256                      # texels; the mesh files' uv space is always 128
RND = np.random.default_rng(11).random(4096)


def hexc(h):
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)


def noise(P, f=1.0, salt=0):
    """0..1 per lattice cell of size 1/f"""
    q = np.floor(np.asarray(P) * f + 1e-4).astype(np.int64)
    return RND[(q[..., 0] * 73856093 ^ q[..., 1] * 19349663 ^ q[..., 2] * 83492791 ^ salt * 2654435) % 4096]


class Mat:
    """A colour ramp (dark to light) plus a value function; glow = (colour, strength) makes it emissive; decal(P, n) -> (mask, rgb, glow strength) paints details on top."""

    def __init__(self, ramp, grain="metal", amp=0.16, base=0.52, glow=None, decal=None, contrast=1.0):
        self.ramp = np.array([hexc(c) for c in ramp.split()])
        self.grain, self.amp, self.base, self.glow, self.decal, self.contrast = grain, amp, base, glow, decal, contrast

    def paint(self, P, n, convex, concave):
        v = np.full(len(P), self.base) + self.contrast * (0.17 * abs(n[2]) - 0.10 * abs(n[0]) + 0.13 * n[1])
        if self.grain == "wood":
            v += self.amp * 1.4 * (noise(P * [1, .22, 1], 1, 1) - .5) + self.amp * (noise(P, 1, 2) - .5)
        elif self.grain == "stone":
            v += self.amp * 1.5 * (noise(P * [.34, .42, .34], 1, 3) - .5) + self.amp * (noise(P, 1, 4) - .5) + self.amp * .8 * (noise(P, .5, 8) - .5)
        elif self.grain == "steel":                       # brushed along the blade, a broad diagonal sheen
            v += self.amp * (noise(P * [1, .16, 1], 1, 5) - .5) + self.amp * .9 * np.sin((P[:, 0] + P[:, 1] * .55) * .42)
        elif self.grain == "wrap":                        # diagonal cloth bands
            b = np.floor(P[:, 0] + P[:, 2] + P[:, 1] * 1.0) % 4
            v += np.where(b == 0, -.3, np.where(b == 1, .16, 0)) + self.amp * (noise(P, 1, 6) - .5)
        else:
            v += self.amp * (noise(P, 1, 7) - .5) + self.amp * .8 * np.sin((P[:, 1] + P[:, 0]) * .9)
        v = v + 0.26 * (convex < .75) - 0.20 * (concave < .8)
        k = np.clip((v * len(self.ramp)).astype(int), 0, len(self.ramp) - 1)
        rgb = self.ramp[k].copy()
        g = np.zeros((len(P), 4))
        if self.glow:
            g[:, :3], g[:, 3] = hexc(self.glow[0]), 255 * self.glow[1]
        if self.decal:
            for mask, c, s in self.decal(P, n):
                rgb[mask] = hexc(c)
                if s:
                    g[mask, :3], g[mask, 3] = hexc(c), 255 * s
        return rgb, g


class Kit:
    def __init__(self, item_id):
        self.id, self.parts, self.cards, self.orbits = item_id, [], [], []

    # ------------------------------------------------------------ geometry
    def add(self, bm, mat, name, layer=0, density=1.0, hidden=False):
        bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:])
        self.parts.append(dict(bm=bm, mat=mat, name=name, layer=layer, d=density))
        return bm

    @staticmethod
    def xf(bm, at=(0, 0, 0), rot=(0, 0, 0), scale=(1, 1, 1)):
        m = Matrix.Translation(at) @ Matrix.Rotation(math.radians(rot[2]), 4, "Z") @ Matrix.Rotation(math.radians(rot[1]), 4, "Y") @ Matrix.Rotation(math.radians(rot[0]), 4, "X") @ Matrix.Diagonal((*scale, 1))
        bmesh.ops.transform(bm, matrix=m, verts=bm.verts[:])
        return bm

    def loft(self, rings, mat, name, caps=(True, True), **kw):
        bm = bmesh.new()
        R = [[bm.verts.new(p) for p in r] for r in rings]
        k = len(rings[0])
        for a, b in zip(R, R[1:]):
            for j in range(k):
                bm.faces.new((a[j], a[(j + 1) % k], b[(j + 1) % k], b[j]))
        for r, on in ((R[0], caps[0]), (R[-1], caps[1])):
            if on:
                bm.faces.new(r)
        bmesh.ops.remove_doubles(bm, verts=bm.verts[:], dist=1e-3)
        bmesh.ops.dissolve_degenerate(bm, edges=bm.edges[:], dist=1e-3)
        return self.add(bm, mat, name, **kw)

    def lathe(self, prof, mat, name, sides=8, at=(0, 0, 0), rot=(0, 0, 0), sq=(1, 1), phase=.5, caps=(True, True), **kw):
        """profile (y, radius) turned round +y"""
        rings = [[Vector((r * sq[0] * math.cos(2 * math.pi * (k + phase) / sides), y, r * sq[1] * math.sin(2 * math.pi * (k + phase) / sides))) for k in range(sides)] for y, r in prof]
        return self.xf(self.loft(rings, mat, name, caps, **kw), at, rot)

    def tube(self, pts, rad, mat, name, sides=6, caps=(True, True), flat=1.0, up=(0, 0, 1), **kw):
        """a swept tube along points; rad: number, list, or function of t; flat squashes it along 'up'"""
        pts = [Vector(p) for p in pts]
        n = len(pts)
        rings = []
        u = Vector(up)
        for i, p in enumerate(pts):
            t = (pts[min(n - 1, i + 1)] - pts[max(0, i - 1)]).normalized()
            a = u - t * u.dot(t)
            a = a.normalized() if a.length > .05 else t.orthogonal().normalized()
            b = t.cross(a)
            u = a if up == (0, 0, 1) and flat == 1.0 else u
            r = rad(i / (n - 1)) if callable(rad) else rad[i] if hasattr(rad, "__len__") else rad
            rings.append([p + a * (r * flat * math.sin(2 * math.pi * (k + .5) / sides)) + b * (r * math.cos(2 * math.pi * (k + .5) / sides)) for k in range(sides)])
        return self.loft(rings, mat, name, caps, **kw)

    def box(self, c, s, mat, name, rot=(0, 0, 0), bevel=0.0, jitter=0.0, seed=0, **kw):
        bm = bmesh.new()
        bmesh.ops.create_cube(bm, size=1)
        self.xf(bm, scale=s)
        if jitter:
            r = np.random.default_rng(seed)
            for v in bm.verts:
                v.co += Vector(r.uniform(-jitter, jitter, 3))
            bmesh.ops.convex_hull(bm, input=bm.verts[:])
            bmesh.ops.dissolve_limit(bm, angle_limit=.06, verts=bm.verts[:], edges=bm.edges[:])
        if bevel:
            bmesh.ops.bevel(bm, geom=bm.edges[:], offset=bevel, segments=1, affect="EDGES", clamp_overlap=True)
        return self.xf(self.add(bm, mat, name, **kw), c, rot)

    def gem(self, c, r, mat, name, sub=1, scale=(1, 1, 1), rot=(0, 0, 0), **kw):
        bm = bmesh.new()
        bmesh.ops.create_icosphere(bm, subdivisions=sub, radius=r)
        return self.xf(self.add(bm, mat, name, **kw), c, rot, scale)

    def shard(self, c, r, h, mat, name, rot=(0, 0, 0), sides=4, **kw):
        return self.lathe([(-h, 0.02), (-h * .15, r), (h, 0.02)], mat, name, sides, c, rot, phase=0, caps=(False, False), **kw)

    def prism(self, outline, z, t, mat, name, bevel=0.0, at=(0, 0, 0), rot=(0, 0, 0), **kw):
        """an outline (x, y) as a plate of half thickness t round z, with a chamfered rim"""
        bm = bmesh.new()
        V = [[bm.verts.new((x, y, z + s * t)) for x, y in outline] for s in (-1, 1)]
        n = len(outline)
        F = [bm.faces.new(V[1]), bm.faces.new(V[0][::-1])]
        rim = [e for f in F for e in f.edges]
        for i in range(n):
            bm.faces.new((V[0][i], V[0][(i + 1) % n], V[1][(i + 1) % n], V[1][i]))
        bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:])
        if bevel:
            bmesh.ops.bevel(bm, geom=rim, offset=bevel, segments=1, affect="EDGES", clamp_overlap=True)
        return self.xf(self.add(bm, mat, name, **kw), at, rot)

    def blade(self, st, te, tm, mat, name, bevel=.42, z=0.0, **kw):
        """stations (y, left x, right x): a flat-ground blade with a ridge plane in the middle and bevels falling to thin edges"""
        rings = []
        for y, a, b in st:
            w = b - a
            i = min(w * .5, w * bevel)
            f = min(1.0, w / 2.0)
            rings.append([Vector(p) for p in ((a, y, z - te), (a + i, y, z - tm * f), (b - i, y, z - tm * f), (b, y, z - te), (b, y, z + te), (b - i, y, z + tm * f), (a + i, y, z + tm * f), (a, y, z + te))])
        return self.loft(rings, mat, name, **kw)

    def ring(self, R, r, mat, name, seg=20, sides=4, at=(0, 0, 0), rot=(0, 0, 0), a0=0, a1=360, **kw):
        """a torus (or an arc of one) lying in the xy plane"""
        full = abs(a1 - a0) >= 360
        n = seg if full else seg + 1
        bm = bmesh.new()
        L = []
        for i in range(n):
            a = math.radians(a0 + (a1 - a0) * i / seg)
            rr = r(i / seg) if callable(r) else r
            L.append([bm.verts.new(((R + rr * math.cos(b)) * math.cos(a), (R + rr * math.cos(b)) * math.sin(a), rr * math.sin(b))) for b in [2 * math.pi * (k + .5) / sides for k in range(sides)]])
        for i in range(seg):
            A, B = L[i], L[(i + 1) % n]
            for k in range(sides):
                bm.faces.new((A[k], A[(k + 1) % sides], B[(k + 1) % sides], B[k]))
        if not full:
            bm.faces.new(L[0]); bm.faces.new(L[-1])
        return self.xf(self.add(bm, mat, name, **kw), at, rot)

    # ------------------------------------------------------------ light (additive cards: glow texture only, the body skin stays transparent there)
    def card(self, pts, kind, layer=2, res=1.0, **a):
        """one double-sided additive quad; kind: radial, sheath, ribbon, spark"""
        self.cards.append(dict(pts=[Vector(p) for p in pts], kind=kind, layer=layer, res=res, a=a))

    def halo(self, c, r, col, core=None, layer=2, planes=3, strength=.55, squash=1.0, flat=True):
        """a ball of light: upright cards crossing on the y axis, plus one lying flat"""
        c = Vector(c)
        for k in range(planes):
            a = math.pi * k / planes
            u, v = Vector((math.cos(a), 0, math.sin(a))) * r, Vector((0, r * squash, 0))
            self.card((c - u - v, c + u - v, c + u + v, c - u + v), "radial", layer, col=col, core=core or col, s=strength)
        if flat:
            u, v = Vector((r, 0, 0)), Vector((0, 0, r))
            self.card((c - u - v, c + u - v, c + u + v, c - u + v), "radial", layer, col=col, core=core or col, s=strength * .7)

    def sheath(self, y0, y1, w, col, layer=2, strength=.4, planes=2, x=0.0, z=0.0, fade=(1, 1), rot0=0.0, tip=None):
        """a thin flame of light round a shaft or a blade: long cards crossing on its axis"""
        for k in range(planes):
            a = math.pi * k / planes + math.radians(rot0)
            u = Vector((math.cos(a), 0, math.sin(a))) * w
            o = Vector((x, 0, z))
            self.card((o - u + Vector((0, y0, 0)), o + u + Vector((0, y0, 0)), o + u + Vector((0, y1, 0)), o - u + Vector((0, y1, 0))), "sheath", layer, col=col, tip=tip or col, s=strength, fade=fade, seed=k)

    def ribbon(self, pts, w, cols, layer=2, strength=.8, across=(0, 1, 0)):
        """a flat band of light through points; cols fade along it, both ends run out"""
        n = len(pts) - 1
        for i in range(n):
            a, b = Vector(pts[i]), Vector(pts[i + 1])
            wa, wb = [w * math.sin(math.pi * min(1, max(0, (j + .35) / (n + .7)))) ** .7 for j in (i, i + 1)]
            c = Vector(across)
            self.card((a - c * wa, b - c * wb, b + c * wb, a + c * wa), "ribbon", layer, cols=cols, t0=i / n, t1=(i + 1) / n, s=strength)

    def orbit(self, layer, pivot, axis, speed, phase=0):
        self.orbits.append((layer, *pivot, *axis, speed, phase, 1))

    # ------------------------------------------------------------ paint, pack, write
    def _card_img(self, c):
        p, a = c["pts"], c["a"]
        W = max(2, int(math.ceil(max((p[1] - p[0]).length, (p[2] - p[3]).length) * c["res"])))
        H = max(2, int(math.ceil(max((p[3] - p[0]).length, (p[2] - p[1]).length) * c["res"])))
        v, u = np.mgrid[0:H, 0:W]
        u, v = (u + .5) / W, 1 - (v + .5) / H                          # v runs up
        d = np.ones((H, W))
        if c["kind"] == "radial":
            r = np.hypot(u - .5, v - .5) * 2
            ang = np.arctan2(v - .5, u - .5)
            d = np.clip(1 - r * (1 + .10 * np.sin(ang * 5) + .06 * np.sin(ang * 9 + 1)), 0, 1) ** 1.7
            rgb = hexc(a["core"]) * (d[..., None] ** .8) + hexc(a["col"]) * (1 - d[..., None] ** .8)
        elif c["kind"] == "sheath":
            wob = .10 * np.sin(v * H * .23 + a["seed"]) + .07 * np.sin(v * H * .51 + 2 * a["seed"])
            x = np.abs(u - .5 + wob * .5) * 2
            lick = .72 + .28 * np.sin(v * H * .37 + u * 5 + a["seed"] * 2)
            d = np.clip(1 - x / lick, 0, 1) ** 1.3
            f0, f1 = a["fade"]
            d *= np.clip(v / .18, 0, 1) ** f0 * np.clip((1 - v) / .22, 0, 1) ** f1
            rgb = hexc(a["col"]) * (1 - v[..., None]) + hexc(a["tip"]) * v[..., None]
        else:
            t = a["t0"] + (a["t1"] - a["t0"]) * u
            C = np.array([hexc(x) for x in a["cols"]])
            k = np.clip(t * (len(C) - 1), 0, len(C) - 1.001)
            i = k.astype(int)
            rgb = C[i] + (C[i + 1] - C[i]) * (k - i)[..., None]
            d = np.clip(1.15 - np.abs(v - .5) * 1.7, 0, 1) * (.75 + .25 * np.sin(t * 40))
        steps = 7                                                        # stepped light: pixels, not a smooth blur
        al = np.round(np.clip(d * a["s"], 0, 1) * 255 / (255 / (steps * 3))) * (255 / (steps * 3))
        return np.concatenate([rgb, al[..., None]], 2)

    def build(self, out, place, grip, glow, deform=None):
        """paints, packs, writes <out>/<id>.txt, .png, _glow.png (and one mesh per deform stage)"""
        charts, faces = [], []
        for p in self.parts:
            bm, d = p["bm"], p["d"]
            bm.normal_update()
            ng = [f for f in bm.faces if len(f.verts) > 4]
            if ng:
                r = bmesh.ops.triangulate(bm, faces=ng)
                bmesh.ops.join_triangles(bm, faces=r["faces"], angle_face_threshold=.02, angle_shape_threshold=3.1)
                bm.normal_update()
            for f in bm.faces:
                n = np.array(f.normal)
                V = np.array([v.co for v in f.verts])
                if np.linalg.norm(n) < .5:
                    continue
                ax = int(np.argmax(np.abs(n) + [0, 0, 1e-3]))
                a, b = [(2, 1), (0, 2), (0, 1)][ax]
                q = V[:, [a, b]] * d
                lo = np.floor(q.min(0) + 1e-4)
                size = np.maximum(1, np.ceil(q.max(0) - 1e-4) - lo).astype(int)
                gu, gv = np.meshgrid(np.arange(size[0]), np.arange(size[1]))
                A, B = (lo[0] + gu.ravel() + .5) / d, (lo[1] + gv.ravel() + .5) / d
                A, B = np.clip(A, V[:, a].min(), V[:, a].max()), np.clip(B, V[:, b].min(), V[:, b].max())
                P = np.zeros((len(A), 3))
                P[:, a], P[:, b] = A, B
                P[:, ax] = V[0, ax] - ((A - V[0, a]) * n[a] + (B - V[0, b]) * n[b]) / n[ax]
                cv, cc = np.full(len(P), 99.0), np.full(len(P), 99.0)
                for e in f.edges:
                    if len(e.link_faces) == 2 and e.calc_face_angle() > .3:
                        s, t = np.array(e.verts[0].co), np.array(e.verts[1].co)
                        k = np.clip(((P - s) @ (t - s)) / max(1e-9, (t - s) @ (t - s)), 0, 1)
                        dist = np.linalg.norm(P - s - k[:, None] * (t - s), axis=1) * d
                        if e.is_convex:
                            cv = np.minimum(cv, dist)
                        else:
                            cc = np.minimum(cc, dist)
                if min(size) < 3:                                       # a facet one or two texels wide is no edge highlight, it is the facet
                    cv += .45
                rgb, g = p["mat"].paint(P, n, cv, cc)
                img = np.concatenate([rgb, np.full((len(P), 1), 255.0)], 1).reshape(size[1], size[0], 4)[::-1]
                charts.append((img, g.reshape(size[1], size[0], 4)[::-1]))
                uv = np.stack([q[:, 0] - lo[0], size[1] - (q[:, 1] - lo[1])], 1)
                faces.append((p["layer"], V, n, len(charts) - 1, uv, g[:, 3].max() > 0))
        for c in self.cards:
            g = self._card_img(c)
            h, w = g.shape[:2]
            charts.append((np.zeros((h, w, 4)), g))
            V = np.array(c["pts"])
            n = np.cross(V[1] - V[0], V[3] - V[0])
            n = n / (np.linalg.norm(n) or 1)
            uv = np.array([(0, h), (w, h), (w, 0), (0, 0)], float)
            faces.append((c["layer"], V, n, len(charts) - 1, uv, True))
            faces.append((c["layer"], V[::-1], -n, len(charts) - 1, uv[::-1], True))
        # identical charts share their texels, then shelf-pack by height
        seen, use = {}, []
        for i, (a, g) in enumerate(charts):
            use.append(seen.setdefault((a.shape, a.tobytes(), g.tobytes()), i))
        TS = ATLAS
        while True:
            pos, x, y, row = {}, 0, 0, 0
            for i in sorted(set(use), key=lambda i: (-charts[i][0].shape[0], -charts[i][0].shape[1])):
                h, w = charts[i][0].shape[:2]
                if x + w > TS:
                    x, y, row = 0, y + row, 0
                pos[i] = (x, y)
                x, row = x + w, max(row, h)
            if y + row <= TS:
                break
            TS *= 2
        skin, gl = np.zeros((TS, TS, 4)), np.zeros((TS, TS, 4))
        for i, (x, y) in pos.items():
            h, w = charts[i][0].shape[:2]
            skin[y:y + h, x:x + w], gl[y:y + h, x:x + w] = charts[i]
        k = 128 / TS

        def lines(fn=None):
            L, cnt = [], {}
            for layer, V, n, ch, uv, lit in faces:
                pts = [fn(np.array(v)) if fn else v for v in V]
                if fn:
                    nn = np.cross(pts[1] - pts[0], pts[-1] - pts[0])
                    n = nn / np.linalg.norm(nn) if np.linalg.norm(nn) > 1e-9 else n
                x, y = pos[use[ch]]
                h, w = charts[ch][0].shape[:2]
                u = np.clip(uv, .02, [w - .02, h - .02]) + [x, y]
                row = [(*p, *(t * k)) for p, t in zip(pts, u)]
                if len(row) == 3:
                    row.append(row[2])
                s = " ".join("%.3f %.3f %.3f %.3f %.3f" % r for r in row) + " %.3f %.3f %.3f" % tuple(n)
                body = charts[ch][0][..., 3].max() > 0
                out_layers = [layer] if layer > 2 else ([0] if body else []) + ([2] if lit else [])
                for o in out_layers:
                    L.append(f"q {o} {s}")
                    cnt[o] = cnt.get(o, 0) + 1
            return L, cnt

        os.makedirs(out, exist_ok=True)
        ys = [v[1] for f in faces if f[0] == 0 or not charts[f[3]][0][..., 3].max() == 0 for v in f[1]]
        L, cnt = lines()
        head = [f"# PREVIEW, not in the mod: geometry scripted in the Blender Python module, skin painted by script (docs/owner/art/follower_rework/weapons/gear_lower_ranks/source) ({self.id})",
                "place %.5f %.5f %.3f %.6f %.3f" % (*place, min(ys)), "grip %.3f" % ((grip - min(ys)) / (max(ys) - min(ys))), f"gripxyz 0 {grip:.2f} 0", "glow %s %s %s %s" % glow]
        head += ["orbit %d %.3f %.3f %.3f %g %g %g %.3f %.3f %d" % o for o in self.orbits]
        open(os.path.join(out, self.id + ".txt"), "w").write("\n".join(head + L) + "\n")
        for suf, fn in (deform or {}).items():
            open(os.path.join(out, self.id + suf + ".txt"), "w").write("\n".join(head + lines(fn)[0]) + "\n")
        from PIL import Image
        for im, s in ((skin, ""), (gl, "_glow")):
            Image.fromarray(np.clip(im, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(out, self.id + s + ".png"), optimize=True)
        tot = sum(cnt.values())
        assert tot <= 2800, (self.id, tot)                               # the mod's own mesh budget (tools/blender/bl_lib.py QUAD_BUDGET)
        st = dict(id=self.id, quads=tot, layers=cnt, atlas=TS, length_blocks=round(float(max(ys) - min(ys)) * UNIT, 2))
        print(st)
        return st
