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
    """A colour ramp (dark to light) painted as a material, not as noise: every grain has a direction (wrap bands, lengthwise wood, broad hewn planes, a sheen on metal).
    glow = (colour, strength) makes it emissive; decal(P, n) -> (mask, rgb, glow strength) paints details on top; local=True hands the decal the part's own, unturned coordinates.
    ax(y) -> (x, z) is the axis a wrap winds round; pitch its height per turn."""
    light = False

    def __init__(self, ramp, grain="metal", amp=0.16, base=0.52, glow=None, decal=None, contrast=1.0, local=False, pitch=3.0, ax=None):
        self.ramp = np.array([hexc(c) for c in ramp.split()])
        self.grain, self.amp, self.base, self.glow, self.decal, self.contrast, self.local, self.pitch, self.ax = grain, amp, base, glow, decal, contrast, local, pitch, ax

    def paint(self, P, n, convex, concave, Q, m):
        """P, n: weapon space; Q, m: the same in the part's own frame"""
        v = np.full(len(P), self.base) + self.contrast * (0.17 * abs(n[2]) - 0.10 * abs(n[0]) + 0.13 * n[1])
        facet = float(noise(np.array([[*(np.round(m, 2) * 9.7)]]), 1, 3)[0]) - .5
        if self.grain == "wood":                          # long streaks
            v += self.amp * 1.7 * (noise(Q * [1, .11, 1], 1, 1) - .5)
        elif self.grain == "stone":                       # one value a plane, a few big clusters, chipped light edges
            v += self.amp * 1.3 * facet + self.amp * (noise(Q * [.19, .24, .19] + .37, 1, 3) - .5) + .2 * ((convex < 1.7) & (noise(Q, .5, 8) > .72))
        elif self.grain == "steel":                       # still, with a narrow glint at 45 degrees
            v += .15 * (((Q[:, 0] + Q[:, 1]) * .058) % 1 < .11) + self.amp * .5 * facet
        elif self.grain == "wrap":                        # diagonal bands: dark seam below, light upper edge
            c = np.array([self.ax(y) for y in Q[:, 1]]) if self.ax else np.zeros((len(Q), 2))
            b = (Q[:, 1] / self.pitch + 2 * np.arctan2(Q[:, 2] - c[:, 1], Q[:, 0] - c[:, 0]) / 2 / math.pi) % 1       # two cords side by side
            v += np.where(b < .24, -.24, np.where(b > .70, .14, 0)) + .06 * abs(n[0]) - .10 * abs(n[2])
        elif self.grain == "cloth":                       # each fold its own value
            v += self.amp * 2.4 * facet
        elif self.grain == "feather":                     # local y runs along the quill: dark root, barbs slanting off it, light rim
            v += np.clip(Q[:, 1] * .035 - .28, -.28, .16) - .09 * (((np.abs(Q[:, 0]) - Q[:, 1]) % 3) < .5)
        else:
            v += self.amp * .5 * facet + .07 * (((Q[:, 0] + Q[:, 1]) * .16) % 1 < .25)
        v = v + 0.24 * (convex < .75) - 0.20 * (concave < .8)
        k = np.clip((v * len(self.ramp)).astype(int), 0, len(self.ramp) - 1)
        rgb = self.ramp[k].copy()
        g = np.zeros((len(P), 4))
        if self.glow:
            g[:, :3], g[:, 3] = hexc(self.glow[0]), 255 * self.glow[1]
        if self.decal:
            for mask, c, s in self.decal(*((Q, m) if self.local else (P, n))):
                rgb[mask] = hexc(c)
                g[mask, :3], g[mask, 3] = hexc(c) * (s > 0), 255 * s
        return rgb, g


class Light:
    """one step of an aura shell: additive light only, no body; fade(P) -> 0..1, stepped"""
    light = True

    def __init__(self, col, s, fade=None):
        self.col, self.s, self.fade = hexc(col), s, fade

    def paint(self, P, n, convex, concave, Q, m):
        g = np.zeros((len(P), 4))
        a = np.full(len(P), 1.0) if self.fade is None else np.round(np.clip(self.fade(P), 0, 1) * 6) / 6
        g[:, 3] = 255 * self.s * a
        g[:, :3] = self.col * (a[:, None] > 0)
        return np.zeros((len(P), 3)), g


class Kit:
    def __init__(self, item_id):
        self.id, self.parts, self.cards, self.orbits, self.T = item_id, [], [], [], np.eye(3)

    # ------------------------------------------------------------ geometry
    def add(self, bm, mat, name, layer=0, density=1.0, hidden=False):
        bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:])
        self.parts.append(dict(bm=bm, mat=mat, name=name, layer=layer, d=density, F=np.eye(3), at=np.zeros(3)))
        return bm

    @staticmethod
    def xf(bm, at=(0, 0, 0), rot=(0, 0, 0), scale=(1, 1, 1)):
        m = Matrix.Translation(at) @ Matrix.Rotation(math.radians(rot[2]), 4, "Z") @ Matrix.Rotation(math.radians(rot[1]), 4, "Y") @ Matrix.Rotation(math.radians(rot[0]), 4, "X") @ Matrix.Diagonal((*scale, 1))
        bmesh.ops.transform(bm, matrix=m, verts=bm.verts[:])
        return bm

    def put(self, bm, at=(0, 0, 0), rot=(0, 0, 0), scale=(1, 1, 1)):
        """places the part just added and remembers its own frame, so its pixels are laid along the part and not along the world"""
        self.xf(bm, at, rot, scale)
        p = self.parts[-1]
        p["F"] = np.array(Matrix.Rotation(math.radians(rot[2]), 3, "Z") @ Matrix.Rotation(math.radians(rot[1]), 3, "Y") @ Matrix.Rotation(math.radians(rot[0]), 3, "X"))
        p["at"] = np.array(at, float)
        return bm

    def ghost(self):
        """takes the last part out again: a stand-in body, only there to carry an aura"""
        return self.parts.pop()

    def aura(self, parts, steps, fade=None, layer=None):
        """light that hugs the outline from every side: copies of a part pushed out along its normals and turned inside out, so (back faces culled) only the rim round the weapon shows.
        steps: (distance, colour, strength), nearest first; they add up, so the light is strongest at the edge."""
        for p in parts:
            for o, col, s in steps:
                bm = p["bm"].copy()
                bm.normal_update()
                for v, d in [(v, v.normal * min(v.calc_shell_factor(), 1.7) * o) for v in bm.verts]:
                    v.co += d
                self.add(bm, Light(col, s, fade), p["name"] + "_aura", layer=p["layer"] if layer is None and p["layer"] > 2 else layer or 2, density=.5 if fade is None else 1)
                bmesh.ops.reverse_faces(bm, faces=bm.faces[:])

    def cloth(self, pts, across, mat, name, w=1.0, t=.1, **kw):
        """a thin folded band through points; across: the width direction at each point"""
        rings = []
        for i, (p, a) in enumerate(zip(pts, across)):
            p, a = Vector(p), Vector(a).normalized() * (w[i] if hasattr(w, "__len__") else w)
            n = (Vector(pts[min(i + 1, len(pts) - 1)]) - Vector(pts[max(0, i - 1)])).cross(a).normalized() * t
            rings.append([p + a + n, p - a + n, p - a - n, p + a - n])
        return self.loft(rings, mat, name, **kw)

    def move(self, i0, j0, M):
        """turns every part and card made since (i0, j0) by a matrix"""
        r = np.array(M.to_3x3())
        for p in self.parts[i0:]:
            bmesh.ops.transform(p["bm"], matrix=M, verts=p["bm"].verts[:])
            p["F"], p["at"] = r @ p["F"], np.array(M @ Vector(p["at"]))
        for c in self.cards[j0:]:
            c["pts"] = [M @ q for q in c["pts"]]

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
        return self.put(self.loft(rings, mat, name, caps, **kw), at, rot)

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
        return self.put(self.add(bm, mat, name, **kw), c, rot)

    def gem(self, c, r, mat, name, sub=1, scale=(1, 1, 1), rot=(0, 0, 0), **kw):
        bm = bmesh.new()
        bmesh.ops.create_icosphere(bm, subdivisions=sub, radius=r)
        return self.put(self.add(bm, mat, name, **kw), c, rot, scale)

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
        return self.put(self.add(bm, mat, name, **kw), at, rot)

    def blade(self, st, te, tm, mat, name, bevel=.42, z=0.0, **kw):
        """stations (y, left x, right x): a flat-ground blade with a ridge plane in the middle and bevels falling to thin edges"""
        rings = []
        for y, a, b in st:
            w = b - a
            i = min(w * .5, w * bevel)
            f = min(1.0, w / 2.0)
            rings.append([Vector(p) for p in ((a, y, z - te), (a + i, y, z - tm * f), (b - i, y, z - tm * f), (b, y, z - te), (b, y, z + te), (b - i, y, z + tm * f), (a + i, y, z + tm * f), (a, y, z + te))])
        return self.loft(rings, mat, name, **kw)

    def ring(self, R, r, mat, name, seg=20, sides=4, at=(0, 0, 0), rot=(0, 0, 0), a0=0, a1=360, angles=None, **kw):
        """a torus (or an arc of one) lying in the xy plane"""
        full = abs(a1 - a0) >= 360
        seg = len(angles) if angles else seg
        n = seg if full else seg + 1
        bm = bmesh.new()
        L = []
        for i in range(n):
            a = math.radians(angles[i] if angles else a0 + (a1 - a0) * i / seg)
            rr = r(i / seg) if callable(r) else r
            L.append([bm.verts.new(((R + rr * math.cos(b)) * math.cos(a), (R + rr * math.cos(b)) * math.sin(a), rr * math.sin(b))) for b in [2 * math.pi * (k + .5) / sides for k in range(sides)]])
        for i in range(seg):
            A, B = L[i], L[(i + 1) % n]
            for k in range(sides):
                bm.faces.new((A[k], A[(k + 1) % sides], B[(k + 1) % sides], B[k]))
        if not full:
            bm.faces.new(L[0]); bm.faces.new(L[-1])
        return self.put(self.add(bm, mat, name, **kw), at, rot)

    # ------------------------------------------------------------ light (additive cards: glow texture only, the body skin stays transparent there)
    def card(self, pts, kind, layer=2, res=1.0, **a):
        """one double-sided additive quad; kind: radial, ribbon"""
        self.cards.append(dict(pts=[Vector(p) for p in pts], kind=kind, layer=layer, res=res, a=a))

    def ribbon(self, pts, w, cols, layer=2, strength=.8, across=(0, 1, 0), solid=0.0):
        """a flat band of light through points; cols fade along it, both ends run out; solid: the part of the width that is painted, so the band also shows on a pale background"""
        n = len(pts) - 1
        for i in range(n):
            a, b = Vector(pts[i]), Vector(pts[i + 1])
            wa, wb = [w * math.sin(math.pi * min(1, max(0, (j + .35) / (n + .7)))) ** .7 for j in (i, i + 1)]
            c = Vector(across)
            self.card((a - c * wa, b - c * wb, b + c * wb, a + c * wa), "ribbon", layer, cols=cols, t0=i / n, t1=(i + 1) / n, s=strength, solid=solid)

    def turn(self, deg):
        """the whole weapon round +y (which side faces forward in the hand)"""
        m = Matrix.Rotation(math.radians(deg), 4, "Y")
        self.move(0, 0, m)
        self.T = np.array(m.to_3x3())
        self.orbits = [(o[0], *(m @ Vector(o[1:4])), *(m @ Vector(o[4:7])), *o[7:]) for o in self.orbits]
        return m.to_3x3()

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
            d = np.clip(1 - np.hypot(u - .5, v - .5) * 2, 0, 1) ** 1.4
            rgb = hexc(a["core"]) * (d[..., None] ** .8) + hexc(a["col"]) * (1 - d[..., None] ** .8)
        else:
            t = a["t0"] + (a["t1"] - a["t0"]) * u
            C = np.array([hexc(x) for x in a["cols"]])
            k = np.clip(t * (len(C) - 1), 0, len(C) - 1.001)
            i = k.astype(int)
            rgb = C[i] + (C[i + 1] - C[i]) * (k - i)[..., None]
            d = np.clip(1.15 - np.abs(v - .5) * 1.7, 0, 1) 
        steps = 7                                                        # stepped light: pixels, not a smooth blur
        al = np.round(np.clip(d * a["s"], 0, 1) * 255 / (255 / (steps * 3))) * (255 / (steps * 3))
        return np.concatenate([rgb, al[..., None]], 2)

    def build(self, out, place, grip, glow, deform=None):
        """paints, packs, writes <out>/<id>.txt, .png, _glow.png (and one mesh per deform stage)"""
        charts, faces = [], []
        for p in self.parts:
            bm, d, F, at = p["bm"], p["d"], p["F"], p["at"]
            bm.normal_update()
            ng = [f for f in bm.faces if len(f.verts) > 4]
            if ng:
                r = bmesh.ops.triangulate(bm, faces=ng)
                bmesh.ops.join_triangles(bm, faces=r["faces"], angle_face_threshold=.02, angle_shape_threshold=3.1)
                bm.normal_update()
            for f in bm.faces:
                n = np.array(f.normal)
                W = np.array([v.co for v in f.verts])
                if np.linalg.norm(n) < .5:
                    continue
                wn, n, V = n, n @ F, (W - at) @ F                         # laid out in the part's own frame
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
                Q, P = P, P @ F.T + at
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
                rgb, g = p["mat"].paint(P @ self.T, wn @ self.T, cv, cc, Q, n)
                img = np.concatenate([rgb, np.full((len(P), 1), 0.0 if p["mat"].light else 255.0)], 1).reshape(size[1], size[0], 4)[::-1]
                charts.append((img, g.reshape(size[1], size[0], 4)[::-1]))
                uv = np.stack([q[:, 0] - lo[0], size[1] - (q[:, 1] - lo[1])], 1)
                faces.append((p["layer"], W, wn, len(charts) - 1, uv, g[:, 3].max() > 0))
        for c in self.cards:
            g = self._card_img(c)
            h, w = g.shape[:2]
            b = np.zeros((h, w, 4))
            if c["a"].get("solid"):
                m = np.abs((np.arange(h) + .5) / h - .5) * 2 < c["a"]["solid"]
                b[m, :, :3], b[m, :, 3] = g[m, :, :3], 255
            charts.append((b, g))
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
                "place %.5f %.5f %.3f %.6f %.3f" % (*place, min(ys)), "grip %.3f" % ((grip - min(ys)) / (max(ys) - min(ys))), f"gripxyz 0 {grip:.2f} 0", "orient manual", "glow %s %s %s %s" % glow]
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
