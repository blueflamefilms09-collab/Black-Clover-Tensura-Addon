"""Rimefang Dagger and Starless Orrery, remade. PREVIEW ONLY: nothing under src/ is touched.
Every part is a mesh object built with Blender's Python API (bpy) by this script (nobody modelled by hand in the Blender window); the 256x256 pixel skins and glow maps are
painted by this script with numpy. Then the Blender objects are read back and written in the mod's own weapon mesh format.
Writes source/<id>.blend + .glb and export/weapon_meshes/<id>.txt, export/textures/<id>.png + _glow.png.     python build.py
Units: 1 unit = 1 texel, y runs along the weapon. -x is forward (the cutting edge), as docs/weapon_scale_orientation.md asks.
Layers: 0 body, 2 additive glow, 3+ orbit groups. A `halo` is an inside-out hull: with back faces culled it is hidden by the weapon and only shows as a rim of light round it.
"""
import json, math, os, random
import bpy
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
TS = 256          # pixel size of the skins; the mesh files keep the renderer's 128 x 128 UV space
V = lambda *a: np.array(a, float)
hexc = lambda h: np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)


class W:
    """One weapon: atlas + Blender objects."""
    def __init__(self, wid):
        self.id = wid; self.skin = np.zeros((TS, TS, 4), np.uint8); self.glow = np.zeros((TS, TS, 3), float)
        self.x = self.y = self.row = 0; self.rnd = random.Random(wid); self.parts = []
        bpy.ops.wm.read_factory_settings(use_empty=True)

    def region(self, w, h, fn):
        """Packs a w x h region; fn(i, j) -> (body colour or None, glow colour or None), j = 0 at the TOP."""
        w, h = int(w), int(h)
        if self.x + w > TS: self.x, self.y, self.row = 0, self.y + self.row, 0
        assert self.y + h <= TS and w <= TS, "atlas full " + self.id
        u, v = self.x, self.y; self.x += w; self.row = max(self.row, h)
        for j in range(h):
            for i in range(w):
                c, g = fn(i, j)
                if c is not None: self.skin[v + j, u + i] = (*np.clip(c, 0, 255), 255)
                if g is not None: self.glow[v + j, u + i] = np.clip(g, 0, 255)
        return u, v, w, h

    def part(self, name, layer, faces):
        """faces: [(4 or 3 points, uvs in texels, outward hint)] -> one Blender mesh object."""
        vs, fs, uv = [], [], []
        for pts, uvs, out in faces:
            pts = [np.asarray(p, float) for p in pts]; uvs = list(uvs)
            keep = [i for i in range(len(pts)) if np.linalg.norm(pts[i] - pts[i - 1]) > 1e-6]
            pts, uvs = [pts[i] for i in keep], [uvs[i] for i in keep]
            if len(pts) < 3: continue
            n = np.cross(pts[1] - pts[0], pts[2] - pts[0]) if len(pts) == 3 else np.cross(pts[2] - pts[0], pts[3] - pts[1])
            if n @ np.asarray(out, float) < 0: pts.reverse(); uvs.reverse()
            b = len(vs); vs += [(p[0], -p[2], p[1]) for p in pts]; fs.append(range(b, len(vs))); uv += uvs
        me = bpy.data.meshes.new(name); me.from_pydata(vs, [], fs); l = me.uv_layers.new(name="uv")
        l.data.foreach_set("uv", np.array([(a / TS, 1 - b / TS) for a, b in uv], np.float32).ravel())
        o = bpy.data.objects.new(name, me); o["layer"] = layer; bpy.context.scene.collection.objects.link(o); self.parts.append(o)

    # ---- primitives
    def loft(self, name, rings, reg, layer=0, caps=(True, True), inside_out=False, wrapu=1, keep=None):
        """rings: list of N-point loops bottom to top; the region's v runs from its bottom row up along the ring index, u once (x wrapu) round."""
        u, v, w, h = reg; N = len(rings[0]); K = len(rings) - 1; s = -1 if inside_out else 1; F = []
        y = np.cumsum([0] + [max(1e-6, np.linalg.norm(np.mean(b, 0) - np.mean(a, 0))) for a, b in zip(rings, rings[1:])]); y = y / y[-1]
        for k in range(K):
            c = (np.mean(rings[k], 0) + np.mean(rings[k + 1], 0)) / 2
            for i in range(N):
                j = (i + 1) % N; p = [rings[k][i], rings[k][j], rings[k + 1][j], rings[k + 1][i]]
                if keep and not keep(np.mean(p, 0), np.mean(p, 0) - c): continue
                cu = w / N * wrapu; u0 = u + (i * cu) % w; u1 = u0 + cu; v0, v1 = v + h - h * y[k], v + h - h * y[k + 1]
                e = min(.05, cu / 4); F.append((p, [(u0 + e, v0 - .03), (u1 - e, v0 - .03), (u1 - e, v1 + .03), (u0 + e, v1 + .03)], s * (np.mean(p, 0) - c)))
        for on, r, o, vv in ((caps[0], rings[0], rings[0], v + h - .5), (caps[1], rings[-1], rings[-1], v + .5)):
            if not on: continue
            c = np.mean(r, 0); d = c - np.mean(rings[1] if r is rings[0] else rings[-2], 0)
            if max(np.linalg.norm(p - c) for p in r) < 1e-4: continue
            for i in range(0, N - 1, 2):
                q = [r[0], r[i + 1], r[(i + 2) % N], r[(i + 3) % N]] if i + 3 < N else [r[0], r[i + 1], r[(i + 2) % N]]
                if i + 2 >= N: continue
                F.append((q, [(u + .5 + (t & 1) * .5, vv) for t in range(len(q))], s * d))
        self.part(name, layer, F)

    def turned(self, name, prof, reg, n=8, layer=0, at=(0, 0, 0), axis=(0, 1, 0), squash=1.0, **k):
        """A surface of revolution with few sides: prof [(radius, height)] about the axis through `at`."""
        a = V(*axis); a /= np.linalg.norm(a); x = np.cross(a, V(0, 0, 1) if abs(a[2]) < .9 else V(1, 0, 0)); x /= np.linalg.norm(x); z = np.cross(x, a); at = V(*at); off = math.pi / n
        self.loft(name, [[at + a * h + (x * math.cos(off + math.tau * i / n) + z * math.sin(off + math.tau * i / n) * squash) * max(r, 1e-7) for i in range(n)] for r, h in prof], reg, layer,
                  caps=(prof[0][0] > .01, prof[-1][0] > .01), **k)

    def tube(self, name, path, radii, reg, n=4, layer=0, closed=False, up=(0, 0, 1), inside_out=False, wide=1.0, keep=None):
        """A slim bar along a path (square by default); up x `wide` thick."""
        path = [V(*p) for p in path]; rings = []; m = len(path)
        for i, p in enumerate(path):
            t = path[(i + 1) % m if closed else min(m - 1, i + 1)] - path[(i - 1) % m if closed else max(0, i - 1)]; t /= np.linalg.norm(t)
            b = V(*up); b = b - t * (b @ t); b /= np.linalg.norm(b); s = np.cross(t, b); r = radii[i] if hasattr(radii, "__len__") else radii
            rings.append([p + (s * math.cos(math.tau * (q + .5) / n) + b * math.sin(math.tau * (q + .5) / n) * wide) * max(r, 1e-7) * 1.4142 for q in range(n)])
        self.loft(name, rings + ([rings[0]] if closed else []), reg, layer, caps=(not closed and not keep, not closed and not keep), inside_out=inside_out, keep=keep)

    def plate(self, name, art, pal, x0, ytop, z0, z1, layer=0):
        """An extruded pixel sprite: art rows (top first), '.' = empty; both faces and a wall round every opaque pixel run."""
        h, w = len(art), len(art[0]); get = lambda i, j: 0 <= i < w and 0 <= j < h and art[j][i] != "."
        u, v, _, _ = self.region(w, h, lambda i, j: pal[art[j][i]] if art[j][i] != "." else (None, None))
        F = [([V(x0, ytop - h, z), V(x0 + w, ytop - h, z), V(x0 + w, ytop, z), V(x0, ytop, z)], [(u, v + h), (u + w, v + h), (u + w, v), (u, v)], (0, 0, d)) for z, d in ((z1, 1), (z0, -1))]
        def wall(a, b, ua, ub, out): F.append(([V(*a, z0), V(*b, z0), V(*b, z1), V(*a, z1)], [ua, ub, ub, ua], (*out, 0)))
        for j in range(h):
            for dj, yy, o in ((-1, ytop - j, 1), (1, ytop - j - 1, -1)):
                i = 0
                while i < w:
                    if get(i, j) and not get(i, j + dj):
                        k = i
                        while k < w and get(k, j) and not get(k, j + dj): k += 1
                        wall((x0 + i, yy), (x0 + k, yy), (u + i, v + j + .5), (u + k, v + j + .5), (0, o)); i = k
                    else: i += 1
        for i in range(w):
            for di, xx, o in ((-1, x0 + i, -1), (1, x0 + i + 1, 1)):
                j = 0
                while j < h:
                    if get(i, j) and not get(i + di, j):
                        k = j
                        while k < h and get(i, k) and not get(i + di, k): k += 1
                        wall((xx, ytop - j), (xx, ytop - k), (u + i + .5, v + j), (u + i + .5, v + k), (o, 0)); j = k
                    else: j += 1
        self.part(name, layer, F)

    def cards(self, name, reg, quads, layer=2):
        """Flat glow cards seen from both sides (the additive type culls back faces, so each is stored twice)."""
        u, v, w, h = reg; uv = [(u, v + h), (u + w, v + h), (u + w, v), (u, v)]; F = []
        for q in quads:
            n = np.cross(q[1] - q[0], q[3] - q[0]); F += [(q, uv, n), (q, uv, -n)]
        self.part(name, layer, F)

    # ---- output
    def save(self, length, header, glow=(0.1, .72, 1.0)):
        for d in ("source", "export/weapon_meshes", "export/textures"): os.makedirs(os.path.join(HERE, d), exist_ok=True)
        g = np.zeros((TS, TS, 4), np.uint8); g[..., :3] = self.glow; g[..., 3] = np.where(self.glow.max(-1) >= 1, 255, 0)      # premultiplied: black where clear, so the additive pass can never show a square
        t = os.path.join(HERE, "export", "textures", self.id); Image.fromarray(self.skin).save(t + ".png", optimize=True); Image.fromarray(g).save(t + "_glow.png", optimize=True)
        rows, ys, count = [], [], {}
        for o in sorted(self.parts, key=lambda o: o["layer"]):
            me = o.data; uv = me.uv_layers[0].data; rows.append("# part " + o.name)
            for f in me.polygons:
                q = [(*me.vertices[me.loops[l].vertex_index].co, *uv[l].uv) for l in f.loop_indices]
                if len(q) == 3: q.append(q[2])
                n = f.normal; rows.append("q %d " % o["layer"] + " ".join("%.3f %.3f %.3f %.3f %.3f" % (x, z, -y, a * 128, (1 - b) * 128) for x, y, z, a, b in q) + " %.4f %.4f %.4f" % (n[0], n[2], -n[1]))
                count[o["layer"]] = count.get(o["layer"], 0) + 1
                if o["layer"] == 0: ys += [p[2] for p in q]
        sc = length / (max(ys) - min(ys))
        head = ["# built with Blender's Python API by docs/owner/art/follower_rework/weapons/rimefang_orrery/build.py", "place 0.15 0.13 45 %.6f %.3f" % (sc, min(ys)), "orient manual", "glow FFFFFF %.2f %.2f %.2f" % glow] + header
        open(os.path.join(HERE, "export", "weapon_meshes", self.id + ".txt"), "w", newline="\n").write("\n".join(head + rows) + "\n")
        im = bpy.data.images.load(t + ".png"); im.pack(); gi = bpy.data.images.load(t + "_glow.png"); gi.pack()
        for nm, img, add in (("body", im, False), ("glow", gi, True)):
            m = bpy.data.materials.new(nm); m.use_nodes = True; nt = m.node_tree; b = nt.nodes["Principled BSDF"]; x = nt.nodes.new("ShaderNodeTexImage"); x.image = img; x.interpolation = "Closest"
            nt.links.new(x.outputs["Color"], b.inputs["Emission Color" if add else "Base Color"]); b.inputs["Emission Strength"].default_value = 1 if add else 0
            if not add: nt.links.new(x.outputs["Alpha"], b.inputs["Alpha"])
            for o in self.parts:
                if (o["layer"] == 2) == add: o.data.materials.append(m)
        bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "source", self.id + ".blend"), compress=True)
        bpy.ops.export_scene.gltf(filepath=os.path.join(HERE, "source", self.id + ".glb"), export_format="GLB")
        drawn = sum(c * (1 if L in (0, 2) else 2) for L, c in count.items())
        print("COUNT", self.id, "quads by layer", count, "stored", sum(count.values()), "drawn per frame (orbit groups twice)", drawn, "unit", round(sc, 5))
        assert drawn <= 1500, "over the quad budget"


mix = lambda a, b, t: a + (b - a) * min(1, max(0, t))


def ramp(cols, t):
    t = min(.9999, max(0, t)) * (len(cols) - 1); i = int(t); return mix(cols[i], cols[i + 1], t - i)


# ================================================================ Rimefang Dagger
def rimefang():
    w = W("rimefang_dagger"); R = w.rnd
    ICE = [hexc(c) for c in ("12305f", "1d5796", "2f8dcc", "67c4ec", "b8ecfb", "f2feff")]; ST = [hexc(c) for c in ("1c2433", "3b4a60", "71859c", "b3c4d3", "eaf4fa")]
    WR = [hexc(c) for c in ("101c40", "1b3168", "2a4c96", "4673c4")]; CY = hexc("5fe0ff"); O = 0 * CY
    Y0, LEN = 18.0, 27.0
    # the fang: (t, edge x, ridge x, back x, half thickness); the edge bellies forward, the tip sweeps back
    st = [(0, -2.6, .1, 2.6, 1.2), (.14, -2.95, .1, 2.6, 1.25), (.32, -3.15, .0, 2.5, 1.15), (.50, -3.0, .0, 2.4, 1.0), (.66, -2.55, .05, 2.2, .85), (.80, -1.75, .3, 1.9, .65), (.91, -.65, .7, 1.65, .4), (1, 1.3, 1.3, 1.3, 0)]
    def at(t):
        for a, b in zip(st, st[1:]):
            if a[0] <= t <= b[0]: q = (t - a[0]) / (b[0] - a[0]); return [a[i] + (b[i] - a[i]) * q for i in range(1, 5)]
    X0, RW, RH = -3.5, 13, 54                                                          # the blade is painted at two texels a unit
    def blade(i, j):
        yi = RH - 1 - j; y = (yi + .5) / 2; t = min(.999, y / LEN); e, r, b, _ = at(t); px = X0 + (i + .5) / 2; d, back, q = px - e, b - px, y / LEN
        if d < .55: c, g = ICE[5], CY * .4                                            # the honed edge
        elif d < 1.05: c, g = ICE[4], CY * .12
        elif back < .6: c, g = ICE[1], None                                           # the dark spine
        elif px < r: c, g = mix(ICE[2], ICE[3], .15 + .85 * q), None                   # the lit bevel, paler toward the point
        else: c, g = mix(ICE[1], ICE[2], .35 + .65 * q), None                          # the shaded face behind the ridge
        if d >= 1.05 and back >= .6 and (2 * i + yi) % 22 < 2 : c = mix(c, ICE[4], .45)  # a few long cracks of light deep in the ice
        v = r + .55 + .35 * math.sin(y * .55)                                         # the frost vein wanders just behind the ridge
        if 2 < y < 21 and abs(px - v) < .26: c, g = ICE[5], CY * .9
        elif 2 < y < 21 and abs(px - v) < .76: g = CY * .16
        return c, g
    fr = w.region(RW, RH, blade)
    def faces(grow=0.0, layer=0, flip=1, uvf=None, tip=0.0):
        F = []
        rows = [(Y0 + t * LEN + (tip if t == 1 else -grow if t == 0 else 0), e - grow, r, b + grow, h + grow) for t, e, r, b, h in st]
        for a, b in zip(rows, rows[1:]):
            for s in (1, -1):
                for l in (1, 2):
                    p = [V(a[l], a[0], s * a[4] * (l == 2)), V(a[l + 1], a[0], s * a[4] * (l + 1 == 2)), V(b[l + 1], b[0], s * b[4] * (l + 1 == 2)), V(b[l], b[0], s * b[4] * (l == 2))]
                    F.append((p, [uvf(q, a, b) for q in p], V(0, 0, s * flip)))
        return F
    w.part("fang_blade", 0, faces(uvf=lambda q, a, b: (fr[0] + min(RW - .02, max(.02, (q[0] - X0) * 2)), fr[1] + min(RH - .02, max(.02, RH - (q[1] - Y0) * 2)))))
    w.part("fang_glow", 2, faces(uvf=lambda q, a, b: (fr[0] + min(RW - .02, max(.02, (q[0] - X0) * 2)), fr[1] + min(RH - .02, max(.02, RH - (q[1] - Y0) * 2)))))
    # frost aura: two inside-out shells, a tight bright rim and a fainter one
    for nm, grow, c in (("aura_rim", .4, hexc("2a86b0")), ("aura_mid", 1.0, hexc("12465f"))):
        a = w.region(1, 12, lambda i, j, c=c: (None, c * (.55 + .45 * (1 - j / 12)) * (1.0 if j % 3 else .8)))
        w.part(nm, 2, faces(grow, 2, -1, lambda q, s0, s1, a=a: (a[0] + .5, a[1] + 12 - min(11.9, max(.1, (q[1] - Y0) / LEN * 12))), tip=grow * 1.6))
    # rime crystals growing out of the spine, biggest at the root
    cr = w.region(8, 8, lambda i, j: (ramp([ICE[5], ICE[4], ICE[3], ICE[2]], j / 8 + (.18 if i % 2 else 0)), CY * (.8 - .09 * j) * (1 if i % 2 else .6)))
    for k, (y, h, r, lean, z) in enumerate(((22.6, 5.6, 1.0, .55, 0), (26.4, 4.0, .8, .5, 0), (29.6, 2.7, .6, .45, 0), (23.4, 2.9, .5, 1.0, .8), (23.4, 2.9, .5, 1.0, -.8))):
        x0 = at(min(.99, (y - Y0) / LEN))[2] - .7
        for ly in (0, 2): w.turned("rime_%d%s" % (k, "_glow" if ly else ""), [(r * .8, 0), (r, h * .35), (0, h)], cr, n=4, layer=ly, at=(x0, y, z), axis=(lean, 1, z * .35))
    # the wolf mask guard: ears swept up as the quillons, the blade rises between them
    F_, G_ = hexc("e9f1f8"), hexc("c3d2e2"); D = hexc("8ea2ba")
    pal = {"S": (ST[2], None), "s": (ST[1], None), "H": (ST[4], None), "I": (ICE[2], CY * .25), "i": (ICE[3], CY * .4), "W": (F_, None), "w": (G_, None), "D": (D, None), "k": (hexc("1a2a44"), None), "E": (hexc("d8fbff"), hexc("7ff0ff")), "N": (hexc("14203a"), None)}
    art = ["S.........S",
           "SH.......HS",
           "SiH.....HiS",
           "sIiS.w.SiIs",
           ".sISwWwSIs.",
           "..DWWwWWD..",
           "..kkWwWkk..",
           "..DEwWwED..",
           "...DWWWD...",
           "....WWW....",
           "....DND....",
           ".....D....."]
    w.plate("wolf_guard", art, pal, -5.5, 24.5, -1.3, 1.3)
    eye = w.region(1, 1, lambda i, j: (None, hexc("9ff4ff")))
    w.part("eyes_glow", 2, [([V(x, 16.5, s * 1.3), V(x + 1, 16.5, s * 1.3), V(x + 1, 17.5, s * 1.3), V(x, 17.5, s * 1.3)], [(eye[0] + .5, eye[1] + .5)] * 4, V(0, 0, s)) for x in (-2.5, 1.5) for s in (1, -1)])
    mz = w.region(12, 5, lambda i, j: ((hexc("14203a") if j == 4 and i % 6 in (2, 3) else F_ if j < 3 else G_), None))
    for s in (1, -1): w.turned("muzzle_%d" % s, [(1.2, 13.4), (1.4, 14.6), (.9, 18.2)], mz, n=4, at=(0, 0, s * 1.25), squash=.75)
    # grip, bands, claw pommel
    gr = w.region(8, 9, lambda i, j: (WR[(3, 2, 1, 1)[(i + j) % 4]], None))
    w.turned("grip", [(1.25, 5), (1.45, 9), (1.25, 14)], gr, n=8)
    bd = w.region(8, 2, lambda i, j: (ST[4 - j * 2 - (i % 3 == 0)], None))
    for k, (y, r) in enumerate(((4.6, 1.75), (13.0, 1.8))): w.turned("band_%d" % k, [(r * .85, y - .2), (r, y + .3), (r * .9, y + 1.0)], bd, n=8)
    cl = w.region(4, 5, lambda i, j: (ST[min(4, 1 + j // 1)] if i % 2 else ST[min(4, j + 0)], None))
    for k in range(4):
        a = math.tau * (k + .5) / 4; c, s = math.cos(a), math.sin(a)
        w.tube("claw_%d" % k, [(c * 1.2, 4.8, s * 1.2), (c * 2.0, 3.2, s * 2.0), (c * 1.75, 1.4, s * 1.75), (c * .9, .3, s * .9)], [.42, .4, .3, .05], cl, up=(0, 0, 1) if abs(c) > .5 else (1, 0, 0))
    gem = w.region(6, 6, lambda i, j: (ICE[5 - (i + j) % 3], CY * (.75 if (i + j) % 3 == 0 else .4)))
    for ly in (0, 2): w.turned("heart_ice" + ("_glow" if ly else ""), [(0, 0), (1.35, 2.2), (0, 5.0)], gem, n=6, layer=ly)
    # cold breath: soft pixel cards crossed through the blade (wisps), and shards that circle the blade root
    def mist(i, j):
        u, v = (i + .5) / 16 * 2 - 1, (j + .5) / 30; wob = .22 * math.sin(v * 9) * v
        f = max(0, 1 - abs(u - wob) * 1.25) ** 1.6 * math.sin(math.pi * min(1, v * 1.05)) ** .8; f *= .8 + .2 * math.sin(i * 1.1 + j * .7)
        return None, hexc("17587c") * f
    ms = w.region(16, 30, mist); w.cards("cold_breath", ms, [[V(c * -8, 15, s * -8), V(c * 8, 15, s * 8), V(c * 8 + 1, 47, s * 8), V(c * -8 + 1, 47, s * -8)] for c, s in ((1, 0), (0, 1))])
    for k in range(5):
        a = math.tau * k / 5 + .3; rr = 5.0 + (k % 2) * .9; y = 26 + k * 2.8
        w.turned("shard_%d" % k, [(0, -1.5), (.62, 0), (0, 1.9 + .5 * (k % 2))], cr, n=4, layer=3, at=(math.cos(a) * rr, y, math.sin(a) * rr), axis=(.25 * math.cos(a), 1, .25 * math.sin(a)))
    w.save(.85, ["gripxyz 0 9 0", "orbit 3 0 0 0 0 1 0 1.6 0 1"])


# ================================================================ Starless Orrery
def orrery():
    w = W("starless_orrery"); R = w.rnd
    NV = [hexc(c) for c in ("0b0a1f", "15143a", "242259", "3c3a86")]; GO = [hexc(c) for c in ("5a3412", "9c6420", "d9a23a", "f6d572", "fff6c8")]; VI = [hexc(c) for c in ("2a1064", "5426b4", "8a52ec", "c09bff", "efe2ff")]
    C = 77.0; ctr = V(0, C, 0); GV = hexc("9a5cff"); GG = hexc("ffc94a")
    # shaft: a slim lacquered rod with a gold helix and lit constellation specks
    H = 60; stars = {(0, 3): 1, (2, 7): .6, (1, 12): .8, (5, 4): .7, (4, 9): 1, (6, 14): .7, (3, 17): 1, (7, 18): .6, (2, 38): .8, (6, 41): 1, (0, 44): .6, (4, 47): 1, (1, 50): .8, (5, 53): .7}      # (column, height)
    def shaft(i, j):
        y = H - 1 - j
        if y > 36 and (i - y) % 8 == 0: return GO[2 + (y % 3 == 0)], None               # a gold thread winds up the upper half
        k = stars.get((i, y))
        if k: return VI[3], mix(GV, V(235, 220, 255), .35) * k
        return NV[2 if i % 4 == 0 else 1 if i % 2 else 0], None
    sh = w.region(8, H, shaft); w.turned("shaft", [(.92, 6), (1.0, 36), (.86, 62)], sh, n=8)
    w.turned("shaft_stars", [(.93, 6), (1.01, 36), (.87, 62)], sh, n=8, layer=2)
    gd = w.region(8, 3, lambda i, j: (GO[(4, 3, 1)[j] - (i % 4 == 0)], None))
    for k, (y, r, h) in enumerate(((6, 1.5, 1.0), (26, 1.45, .9), (43, 1.45, .9), (58, 1.4, .8))): w.turned("band_%d" % k, [(r * .8, y - .3), (r, y), (r, y + h), (r * .75, y + h + .5)], gd, n=8)
    wr = w.region(8, 16, lambda i, j: (GO[2] if (i + j) % 8 == 0 else VI[(0, 1, 1, 0)[(i + j) % 4]], None)); w.turned("grip_wrap", [(1.2, 27.2), (1.32, 35), (1.2, 42.8)], wr, n=8)
    sp = w.region(4, 7, lambda i, j: (GO[min(4, 1 + (i % 2) + (j > 3) + (j > 5))], None)); w.turned("foot_spike", [(0, 0), (.75, 3.4), (1.3, 5.2), (1.05, 6)], sp, n=4)
    # neck: a gold calyx, then the crescent that cradles the dark star
    ck = w.region(8, 6, lambda i, j: (GO[max(0, min(4, (3 if i % 2 else 2) + (j < 1) - (j > 3)))], None))
    w.turned("calyx", [(1.0, 60), (1.9, 61.2), (1.15, 62.6), (1.5, 64.6), (2.3, 66.0), (1.3, 66.6)], ck, n=8)
    nv = w.region(6, 3, lambda i, j: (VI[4 - j], GV * (1 - .25 * j)))
    for ly in (0, 2): w.turned("neck_gem" + ("_glow" if ly else ""), [(0, 64.9), (1.15, 67.4), (0, 70.4)], nv, n=6, layer=ly)
    hn = w.region(8, 24, lambda i, j: (GO[max(0, (3, 2, 1, 1, 2, 3, 4, 3)[i] - (j % 8 == 5))], None))      # 8 texels round: two to a face, so every face has a lit and a shaded half
    inl = w.region(4, 24, lambda i, j: (None, GV * (1.0 if j % 4 < 2 else .55)))                              # moonlight on the face that looks at the dark star
    inner = lambda p, out: out @ (ctr - p) > .5 * np.linalg.norm(out) * np.linalg.norm(ctr - p)
    for s in (1, -1):                                                                # the two long horns (x) : a crescent moon seen from the front
        th = [math.radians(d) for d in range(-90, 63, 14)]; m = len(th) - 1
        P = [(s * math.cos(a) * 11.2, C + math.sin(a) * 11.2 + .6, 0) for a in th]; r = [.45 + .75 * math.sin(math.pi * min(1, .12 + .88 * (i / m)) ** .8) if i < m else .02 for i in range(m + 1)]
        w.tube("crescent_%d" % s, P, r, hn, wide=.75); w.tube("moonlight_%d" % s, P, r, inl, layer=2, wide=.75, keep=inner)
        th = [math.radians(d) for d in range(-90, -9, 16)]; m = len(th) - 1          # the two short horns (z)
        w.tube("claw_%d" % s, [(0, C + math.sin(a) * 11.2 + .6, s * math.cos(a) * 11.2) for a in th], [.75, .75, .7, .6, .4, .02], hn, up=(1, 0, 0), wide=.75)
        w.turned("barb_%d" % s, [(.55, 0), (.45, 1.2), (0, 4.2)], gd, n=4, at=(s * 11.7, C - 1.0, 0), axis=(s, .8, 0))
    # the dark star: near-black, a few lit specks, a swirl; round it three inside-out shells = an eclipse corona
    def ball(i, j):
        k = R.random(); s = math.sin(i / 32 * math.tau * 2 + j * .5)
        c = mix(hexc("06030f"), hexc("1d0b45"), max(0, s) * .8)
        return (VI[4], V(235, 215, 255)) if k > .955 else (c, GV * .14 if s > .5 else None)
    bl = w.region(36, 21, ball); sph = lambda r, n=6: [(r * math.sin(math.pi * k / n), -r * math.cos(math.pi * k / n)) for k in range(n + 1)]
    w.turned("dark_star", sph(4.7, 7), bl, n=12, at=ctr); w.turned("dark_star_lights", sph(4.72, 7), bl, n=12, layer=2, at=ctr)
    for nm, r, c in (("corona_inner", 5.25, hexc("c79bff")), ("corona_mid", 6.0, hexc("5a22b8")), ("corona_wide", 7.6, hexc("24104e"))):
        a = w.region(2, 2, lambda i, j, c=c: (None, c * (1 if (i + j) % 2 else .86))); w.turned(nm, sph(r, 6), a, n=10, layer=2, at=ctr, inside_out=True)
    # group 3: the violet armillary ring with gold beads and a light disc, tipped, turning about its own axle
    def frame(tx, tz): a = V(math.sin(tz), math.cos(tz) * math.cos(tx), math.sin(tx)); a /= np.linalg.norm(a); u = np.cross(a, V(0, 0, 1)); u /= np.linalg.norm(u); return a, u, np.cross(u, a)
    a3, u3, v3 = frame(math.radians(24), math.radians(-22)); on = lambda u, v, r, t: ctr + (u * math.cos(t) + v * math.sin(t)) * r
    rg = w.region(4, 24, lambda i, j: (VI[4] if j % 6 == 0 else VI[3 if i % 2 else 2], GV * (.9 if j % 6 == 0 else .5)))
    w.tube("armillary", [on(u3, v3, 7.7, math.tau * k / 24) for k in range(24)], .3, rg, layer=3, closed=True, up=a3)
    for k in range(4): w.turned("bead_%d" % k, [(0, -.95), (.75, 0), (0, .95)], gd, n=4, layer=3, at=on(u3, v3, 7.7, math.tau * k / 4), axis=a3)
    def disc(i, j): f = (j + .5) / 4; return None, ramp([hexc("ffd9a0"), hexc("b45cff"), hexc("4a1ea0"), hexc("10062a")], f) * (.42 + .18 * math.sin(i * 1.7 + j))
    dr = w.region(16, 4, disc); F = []
    for k in range(16):
        t0, t1 = math.tau * k / 16, math.tau * (k + 1) / 16; q = [on(u3, v3, 5.0, t0), on(u3, v3, 5.0, t1), on(u3, v3, 7.6, t1), on(u3, v3, 7.6, t0)]; uv = [(dr[0] + k + .02, dr[1]), (dr[0] + k + .98, dr[1]), (dr[0] + k + .98, dr[1] + 4), (dr[0] + k + .02, dr[1] + 4)]
        F += [(q, uv, a3), (q, uv, -a3)]
    w.part("light_disc", 3, F)
    # group 4: five gold stars on a second, counter-tipped orbit, each with a fading comet tail
    a4, u4, v4 = frame(math.radians(-16), math.radians(14)); RO = 9.4
    sr = w.region(4, 4, lambda i, j: (GO[4 if j < 2 else 3], GG * (.75 if j < 2 else .4)))
    tail = w.region(12, 1, lambda i, j: (None, GG * (1 - i / 12) ** 1.6 * .8))
    for k in range(5):
        t = math.tau * k / 5; c = on(u4, v4, RO, t); out = (c - ctr) / RO; F = []; side = np.cross(a4, out)
        for q in range(4):                                                           # a four-pointed star: long points up/down and along the path, thin through
            p0 = [a4 * 3.3, side * 2.5, a4 * -3.3, side * -2.5][q]; ds = [a4, side, -a4, -side]
            for e in (1, -1):
                n = (ds[(q + e) % 4]) * .72
                for z in (1, -1): F.append(([c + p0, c + n + ds[q] * .72, c + out * .9 * z], [(sr[0] + .5, sr[1] + .3), (sr[0] + 3.5, sr[1] + 2), (sr[0] + 1.5 + (e > 0), sr[1] + 3.5)], out * z + ds[q] * .3 + ds[(q + e) % 4] * .3))
        w.part("star_%d" % k, 4, F); F = []
        for m in range(3):
            t0, t1 = t - .12 - m * .28, t - .12 - (m + 1) * .28; h0, h1 = .55 * (1 - m / 3) + .05, .55 * (1 - (m + 1) / 3) + .05
            q = [on(u4, v4, RO, t0) - a4 * h0, on(u4, v4, RO, t1) - a4 * h1, on(u4, v4, RO, t1) + a4 * h1, on(u4, v4, RO, t0) + a4 * h0]; uv = [(tail[0] + 4 * m, tail[1] + .5), (tail[0] + 4 * m + 4, tail[1] + .5)]; uv += uv[::-1]
            F += [(q, uv, out), (q, uv, -out)]
        w.part("tail_%d" % k, 4, F)
    # the aura: soft violet pixel light round the head, and a faint sheath of light down the upper shaft
    def aura(i, j):
        x, y = (i + .5) / 15 - 1, (j + .5) / 15 - 1; r = math.hypot(x, y); f = max(0, 1 - r) ** 1.5 * (1 + .25 * math.cos(8 * math.atan2(y, x)))
        return None, mix(hexc("5a28c0"), hexc("8a4af0"), 1 - r) * round(min(1, f) * 7) / 7 * .62
    au = w.region(30, 30, aura); d = 17.0
    w.cards("star_aura", au, [[ctr + (-e - f) * d, ctr + (e - f) * d, ctr + (e + f) * d, ctr + (-e + f) * d] for e, f in ((V(1, 0, 0), V(0, 1, 0)), (V(0, 0, 1), V(0, 1, 0)), (V(1, 0, 0), V(0, 0, 1)))])
    for nm, r, c in (("sheath_rim", .4, hexc("4a22a0")), ("sheath_wide", 1.1, hexc("1c0c44"))):
        a = w.region(1, 14, lambda i, j, c=c: (None, c * (1 - j / 14))); w.turned(nm, [(.95 + r, 40), (.9 + r, 60), (1.3 + r, 64)], a, n=8, layer=2, inside_out=True)
    ax = lambda a, sp: "%.3f %.3f %.3f %.4f %.4f %.4f %.2f 0 1" % (*ctr, *a, sp)
    w.save(2.2, ["gripxyz 0 35 0", "orbit 3 " + ax(a3, -1.2), "orbit 4 " + ax(a4, 2.2)], glow=(.08, .75, 1.0))


def display(item, **ctx):
    """A copy of the shipped item model json with the given display entries changed (preview only, for the port)."""
    root = os.path.abspath(os.path.join(HERE, *[".."] * 6)); d = os.path.join(HERE, "export", "models", "item"); os.makedirs(d, exist_ok=True)
    j = json.load(open(os.path.join(root, "src/main/resources/assets/anime_multiverse/models/item", item + ".json")))
    for k, (r, t, s) in ctx.items(): j["display"][k] = {"rotation": r, "translation": t, "scale": [s] * 3}
    json.dump(j, open(os.path.join(d, item + ".json"), "w"), indent=2)


if __name__ == "__main__":
    rimefang(); orrery()
    # first person: the staff is held more upright, so the dark star is inside the view (with the shipped entry the head is off the screen)
    display("starless_orrery", firstperson_righthand=([0, -90, 60], [1.13, 3.2, 1.13], .6), firstperson_lefthand=([0, 90, -60], [1.13, 3.2, 1.13], .6))
