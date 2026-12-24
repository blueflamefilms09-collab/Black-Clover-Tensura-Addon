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
    Y0, LEN = 19.6, 25.4
    # the fang: (t, edge x, ridge x, back x, half thickness); the edge bellies forward, the tip sweeps back
    st = [(0, -1.7, .1, 1.7, 1.1), (.13, -3.15, .1, 2.85, 1.25), (.32, -3.45, .0, 2.9, 1.15), (.50, -3.3, .0, 2.7, 1.0), (.66, -2.7, .05, 2.35, .85), (.80, -1.85, .3, 2.0, .65), (.91, -.7, .7, 1.65, .4), (1, 1.3, 1.3, 1.3, 0)]
    def at(t):
        for a, b in zip(st, st[1:]):
            if a[0] <= t <= b[0]: q = (t - a[0]) / (b[0] - a[0]); return [a[i] + (b[i] - a[i]) * q for i in range(1, 5)]
    X0, RW, RH = -3.5, 13, 51                                                          # the blade is painted at two texels a unit
    def blade(i, j):
        yi = RH - 1 - j; y = (yi + .5) / 2; t = min(.999, y / LEN); e, r, b, _ = at(t); px = X0 + (i + .5) / 2; d, back, q = px - e, b - px, y / LEN
        if d < .55: c, g = ICE[5], CY * .4                                            # the honed edge
        elif d < 1.05: c, g = ICE[4], CY * .12
        elif back < .6: c, g = ICE[1], None                                           # the dark spine
        elif px < r: c, g = mix(ICE[2], ICE[3], .15 + .85 * q), None                   # the lit bevel, paler toward the point
        else: c, g = mix(ICE[1], ICE[2], .35 + .65 * q), None                          # the shaded face behind the ridge
        if d >= 1.05 and back >= .6 and (2 * i + yi) % 22 < 2 : c = mix(c, ICE[4], .45)  # a few long cracks of light deep in the ice
        if i == 7 and 1.5 < y < 19.5: c, g = ICE[3], CY * .42 * min(1, (19.5 - y) / 5)      # one thin, unbroken, mid-cyan frost vein; pure white stays on the edge
        return c, g
    fr = w.region(RW, RH, blade)
    def faces(grow=0.0, layer=0, flip=1, uvf=None, tip=0.0):
        F = []
        k = lambda t: min(1, (1 - t) * 2.2)                                          # a shell thins out toward the point and ends in a point of its own, just past the real one
        rows = [(Y0 + t * LEN + (tip if t == 1 else -grow if t == 0 else 0), e - grow * k(t), r, b + grow * k(t), h + grow * k(t)) for t, e, r, b, h in st]
        for a, b in zip(rows, rows[1:]):
            for s in (1, -1):
                for l in (1, 2):
                    p = [V(a[l], a[0], s * a[4] * (l == 2)), V(a[l + 1], a[0], s * a[4] * (l + 1 == 2)), V(b[l + 1], b[0], s * b[4] * (l + 1 == 2)), V(b[l], b[0], s * b[4] * (l == 2))]
                    F.append((p, [uvf(q, a, b) for q in p], V(0, 0, s * flip)))
        return F
    w.part("fang_blade", 0, faces(uvf=lambda q, a, b: (fr[0] + min(RW - .02, max(.02, (q[0] - X0) * 2)), fr[1] + min(RH - .02, max(.02, RH - (q[1] - Y0) * 2)))))
    w.part("fang_glow", 2, faces(uvf=lambda q, a, b: (fr[0] + min(RW - .02, max(.02, (q[0] - X0) * 2)), fr[1] + min(RH - .02, max(.02, RH - (q[1] - Y0) * 2)))))
    # frost aura: two inside-out shells, a tight bright rim and a fainter one
    for nm, grow, c in (("aura_rim", .24, hexc("2a86b0")), ("aura_mid", .62, hexc("0d3850"))):
        a = w.region(1, 12, lambda i, j, c=c: (None, c * (.55 + .45 * (1 - j / 12)) * (1.0 if j % 3 else .8)))
        w.part(nm, 2, faces(grow, 2, -1, lambda q, s0, s1, a=a: (a[0] + .5, a[1] + 12 - min(11.9, max(.1, (q[1] - Y0) / LEN * 12))), tip=grow * 1.5))
    # rime crystals growing out of the spine, biggest at the root
    cr = w.region(8, 8, lambda i, j: (ramp([ICE[5], ICE[4], ICE[3], ICE[2]], j / 8 + (.18 if i % 2 else 0)), CY * (.8 - .09 * j) * (1 if i % 2 else .6)))
    for k, (y, h, r, lean) in enumerate(((28.6, 3.6, .80, .55), (31.2, 2.9, .68, .52), (33.5, 2.3, .57, .49), (35.5, 1.8, .47, .46), (37.2, 1.3, .38, .43))):      # one clean row, each smaller than the last
        x0 = at((y - Y0) / LEN)[2] - .5
        for ly in (0, 2): w.turned("rime_%d%s" % (k, "_glow" if ly else ""), [(r * .8, 0), (r, h * .35), (0, h)], cr, n=4, layer=ly, at=(x0, y, 0), axis=(lean, 1, 0))
    for s in (1, -1):                                                                # the two flared ice barbs of the shipped dagger, one each side of the blade root
        for ly in (0, 2): w.turned("ice_barb_%d%s" % (s, "_glow" if ly else ""), [(.95, 0), (.8, .9), (0, 3.2)], cr, n=4, layer=ly, at=(s * 2.1, 25.3, 0), axis=(s, -.42, 0), squash=.7)
    # the wolf mask guard: a modelled head (brow, cheeks, muzzle on both faces), two slim ears as the quillons, and the shipped steel crossguard as a slim bar under it
    WH, GR, DK = hexc("eef5fb"), hexc("b4c6d9"), hexc("7489a4"); NK = hexc("14203a")
    pal = {"W": (WH, None), "G": (GR, None), "D": (DK, None), "k": (NK, None), "E": (ICE[3], CY * .85)}
    face = ["WWGGGGWW", "WWWGGWWW", "WWWGGWWW", "WWWWWWWW", "GkkWWkkG", "kEEWWEEk", "WkEGGEkW", "WWWGGWWW", "GWWWWWWG", "GWWWWWWG", "GGWWWWGG", "DGGWWGGD", "DDGGGGDD"]
    side = ["GDDDDDDG", "GDDDDDDG", "GDDDDDDG", "GGDDDDGG", "kGGDDGGk", "kWGDDGWk", "WWGGGGWW", "WWWGGWWW", "WWWGGWWW", "GWWWWWWG", "DGWWWWGD", "DDGWWGDD", "DDDGGDDD"]
    hd = w.region(32, 13, lambda i, j: pal[(face, side)[i // 8 % 2][j][i % 8]])
    sq = lambda y, hx, hz: [V(-hx, y, hz), V(hx, y, hz), V(hx, y, -hz), V(-hx, y, -hz)]
    skull = [sq(14.3, 1.0, 1.15), sq(15.6, 1.75, 1.5), sq(17.0, 2.4, 1.75), sq(18.6, 2.3, 1.75), sq(20.0, 1.85, 1.5), sq(21.0, 1.1, 1.25)]
    w.loft("wolf_head", skull, hd); w.loft("wolf_eyes", skull, hd, layer=2, caps=(False, False), keep=lambda p, o: abs(o[2]) > abs(o[0]) and 17 < p[1] < 20)
    mz = w.region(8, 6, lambda i, j: (NK if j == 0 else (WH, WH, GR, GR, DK, DK, GR, GR)[i] if j < 5 else WH, None))
    for s in (1, -1):
        bx = lambda z, hx, y0, y1: [V(-hx, y1, s * z), V(hx, y1, s * z), V(hx, y0, s * z), V(-hx, y0, s * z)]
        w.loft("muzzle_%d" % s, [bx(1.4, .95, 14.7, 17.7), bx(2.3, .8, 14.7, 16.9), bx(3.0, .6, 14.8, 16.3), bx(3.2, .38, 15.5, 16.2)], mz)
        er = w.region(8, 6, lambda i, j: (ST[1] if j < 1 else ICE[2] if i in (0, 5) and j > 1 else WH if i in (0, 1, 4, 5) else GR if i % 2 else DK, None))
        w.turned("ear_%d" % s, [(1.15, 0), (.95, 1.2), (.5, 2.6), (0, 3.9)], er, n=4, at=(s * 1.45, 18.6, 0), axis=(s, .85, 0))
        w.turned("cheek_%d" % s, [(.75, 0), (.6, .6), (0, 1.3)], er, n=4, at=(s * 1.7, 16.7, 0), axis=(s, -.75, 0))
    cb = w.region(8, 10, lambda i, j: (ST[(3, 4, 2, 1, 2, 3, 2, 1)[i] - (j in (0, 9)) * (i in (0, 1))], None))
    w.loft("crossguard", [[V(x, 13.8 + y, z) for y, z in ((h, -d), (h, d), (-h, d), (-h, -d))] for x, h, d in ((-4.5, .3, .5), (-3.5, .45, .85), (3.5, .45, .85), (4.5, .3, .5))], cb)
    # grip, bands, claw pommel
    gr = w.region(8, 9, lambda i, j: (WR[(3, 2, 1, 1)[(i + j) % 4]], None))
    w.turned("grip", [(1.25, 4.2), (1.45, 8.8), (1.25, 13.6)], gr, n=8)
    bd = w.region(8, 2, lambda i, j: (ST[4 - j * 2 - (i % 3 == 0)], None))
    for k, (y, r) in enumerate(((4.2, 1.7), (7.0, 1.72), (10.6, 1.72))): w.turned("band_%d" % k, [(r * .85, y - .2), (r, y + .15), (r * .88, y + .7)], bd, n=8)
    cl = w.region(4, 5, lambda i, j: (ST[min(4, 1 + j // 1)] if i % 2 else ST[min(4, j + 0)], None))
    for k in range(4):
        a = math.tau * (k + .5) / 4; c, s = math.cos(a), math.sin(a)
        w.tube("claw_%d" % k, [(c * 1.2, 4.3, s * 1.2), (c * 1.9, 2.9, s * 1.9), (c * 1.65, 1.3, s * 1.65), (c * .85, .3, s * .85)], [.42, .4, .3, .05], cl, up=(0, 0, 1) if abs(c) > .5 else (1, 0, 0))
    gem = w.region(6, 6, lambda i, j: (ICE[5 - (i + j) % 3], CY * (.75 if (i + j) % 3 == 0 else .4)))
    for ly in (0, 2): w.turned("heart_ice" + ("_glow" if ly else ""), [(0, 0), (1.3, 2.0), (0, 4.4)], gem, n=6, layer=ly)
    # cold breath: soft pixel cards crossed through the blade (wisps), and shards that circle the blade root
    def mist(i, j):
        u, v = (i + .5) / 16 * 2 - 1, (j + .5) / 30; wob = .22 * math.sin(v * 9) * v
        f = max(0, 1 - abs(u - wob) * 1.25) ** 1.6 * math.sin(math.pi * min(1, v * 1.05)) ** .8; f *= .8 + .2 * math.sin(i * 1.1 + j * .7)
        return None, hexc("123f5a") * f
    ms = w.region(16, 30, mist); w.cards("cold_breath", ms, [[V(c * -8, 18, s * -8), V(c * 8, 18, s * 8), V(c * 8 + 1, 47, s * 8), V(c * -8 + 1, 47, s * -8)] for c, s in ((1, 0), (0, 1))])
    for k in range(5):
        a = math.tau * k / 5 + math.radians(54); rr = 7.6 - k * .3; y = 37.5 + k * 1.9               # wide and high, round the narrow point: clear of the root, and a passing shard hides little of the blade
        w.turned("shard_%d" % k, [(0, -1.5), (.62, 0), (0, 1.9 + .5 * (k % 2))], cr, n=4, layer=3, at=(math.cos(a) * rr, y, math.sin(a) * rr), axis=(.25 * math.cos(a), 1, .25 * math.sin(a)))
    w.save(.80, ["gripxyz 0 %.3f 0" % (.0960 * 45 / .80), "orbit 3 0 0 0 0 1 0 1.6 0 1"])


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
    for k, (y, r, h) in enumerate(((6, 1.5, 1.0), (26, 1.45, .9), (34.5, 1.5, .8), (43, 1.45, .9), (58, 1.4, .8))): w.turned("band_%d" % k, [(r * .8, y - .3), (r, y), (r, y + h), (r * .75, y + h + .5)], gd, n=8)
    wr = w.region(8, 16, lambda i, j: (GO[2] if (i + j) % 8 == 0 else VI[(0, 1, 1, 0)[(i + j) % 4]], None)); w.turned("grip_wrap", [(1.2, 27.2), (1.32, 35), (1.2, 42.8)], wr, n=8)
    sp = w.region(4, 7, lambda i, j: (GO[min(4, 1 + (i % 2) + (j > 3) + (j > 5))], None)); w.turned("foot_spike", [(0, 0), (.75, 3.4), (1.3, 5.2), (1.05, 6)], sp, n=4)
    # neck: a gold calyx, then the crescent that cradles the dark star
    ck = w.region(8, 6, lambda i, j: (GO[max(0, min(4, (3 if i % 2 else 2) + (j < 1) - (j > 3)))], None))
    w.turned("calyx", [(1.0, 60), (1.9, 61.2), (1.15, 62.6), (1.5, 64.6), (2.3, 66.0), (1.3, 66.6)], ck, n=8)
    nv = w.region(6, 3, lambda i, j: (VI[3 - j], GV * (.6 - .15 * j)))
    for ly in (0, 2): w.turned("neck_gem" + ("_glow" if ly else ""), [(0, 64.9), (1.2, 67.0), (0, 69.2)], nv, n=6, layer=ly)
    hn = w.region(8, 24, lambda i, j: (GO[max(0, (3, 2, 1, 1, 2, 3, 3, 3)[i] - (j % 8 == 5))], None))      # 8 texels round: two to a face, so every face has a lit and a shaded half
    inl = w.region(4, 24, lambda i, j: (None, GV * (.3 if j % 4 < 2 else .14)))                              # moonlight on the face that looks at the dark star
    inner = lambda p, out: out @ (ctr - p) > .5 * np.linalg.norm(out) * np.linalg.norm(ctr - p)
    RC, D = 11.8, math.sqrt(.5); A, B = V(D, 0, -D), V(D, 0, D)                        # the cradle stands at 45 degrees, as the shipped claws did: nothing crosses the star from the front or the side
    arc = lambda d, a: ctr + d * (math.cos(a) * RC) + V(0, math.sin(a) * RC + .6, 0)
    for s in (1, -1):
        th = [math.radians(d) for d in range(-90, 63, 14)]; m = len(th) - 1           # the two long horns: a crescent moon
        P = [arc(A * s, a) for a in th]; r = [.45 + .75 * math.sin(math.pi * min(1, .12 + .88 * (i / m)) ** .8) if i < m else .02 for i in range(m + 1)]
        w.tube("crescent_%d" % s, P, r, hn, wide=.75, up=B); w.tube("moonlight_%d" % s, P, r, inl, layer=2, wide=.75, keep=inner, up=B)
        th = [math.radians(d) for d in range(-90, -49, 8)]                            # the two short horns
        w.tube("claw_%d" % s, [arc(B * s, a) for a in th], [.75, .75, .7, .6, .4, .02], hn, up=A, wide=.75)
    # the shipped staff's main feature, slim: a violet crystal ring with a gold outer rim, round the dark star
    ring = lambda q: [ctr + (A * math.cos(math.tau * k / 20) + V(0, 1, 0) * math.sin(math.tau * k / 20)) * q for k in range(20)]
    radial = lambda p, o: o @ (p - ctr) / np.linalg.norm(o) / np.linalg.norm(p - ctr)      # the two faces hidden between ring and rim are left out
    fac = [[R.random() for _ in range(48)] for _ in range(8)]
    rg = w.region(8, 48, lambda i, j: (VI[4] if fac[i][j] > .95 else ramp(VI[1:4], .15 + .5 * fac[i // 2 * 2][j // 3 * 3] + (.25 if i % 2 else 0)), GV * (.42 if fac[i][j] > .8 else .16)))
    for ly in (0, 2): w.tube("crystal_ring" + ("_glow" if ly else ""), ring(6.95), .75, rg, closed=True, up=B, wide=.75, layer=ly, keep=lambda p, o: radial(p, o) < .5)
    gr = w.region(4, 24, lambda i, j: (GO[3 if j % 6 == 0 else (2, 3, 2, 1)[i]], None)); w.tube("gold_rim", ring(7.95), .3, gr, closed=True, up=B, wide=2.3, keep=lambda p, o: radial(p, o) > -.5)
    th = w.region(8, 8, lambda i, j: (ramp([VI[4], VI[3], VI[2], VI[1]], j / 8 + (.15 if i % 2 else 0)), GV * (.5 - .05 * j)))
    for k, d in enumerate((V(1, 0, 0), V(-1, 0, 0), V(0, 0, 1), V(0, 0, -1))):          # the violet thorns beside the void
        for ly in (0, 2): w.turned("thorn_%d%s" % (k, "_glow" if ly else ""), [(.5, 0), (.85, 1.8), (0, 6.6)], th, n=4, layer=ly, at=ctr + d * 2.3 + V(0, -10.4, 0), axis=d * .66 + V(0, 1, 0))
    # the dark star is a real hole: only the far inside of the ball is drawn (its near side is culled), so the four-point star hangs in the middle of the void and shows from every side
    def ball(i, j):
        k = R.random(); s = math.sin(i / 32 * math.tau * 2 + j * .5)
        c = mix(hexc("06030f"), hexc("1d0b45"), max(0, s) * .8)
        return (VI[2], GV * .6) if k > .975 else (c, GV * .1 if s > .5 else None)
    bl = w.region(36, 21, ball); sph = lambda r, n=6: [(r * math.sin(math.pi * k / n), -r * math.cos(math.pi * k / n)) for k in range(n + 1)]
    w.turned("dark_star", sph(4.7, 7), bl, n=12, at=ctr, inside_out=True); w.turned("dark_star_lights", sph(4.68, 7), bl, n=12, layer=2, at=ctr, inside_out=True)
    cs = w.region(4, 4, lambda i, j: (hexc("fff6e0"), hexc("fff6e0") * (1 if j else .8)))
    for k, (a, L, q) in enumerate(((V(0, 1, 0), 2.9, .5), (V(1, 0, 0), 1.9, .42), (V(0, 0, 1), 1.9, .42))):
        for ly in (0, 2): w.turned("void_star_%d%s" % (k, "_glow" if ly else ""), [(0, -L), (q, 0), (0, L)], cs, n=4, layer=ly, at=ctr, axis=a)
    for nm, r, c in (("corona_inner", 5.15, hexc("7038d8")), ("corona_mid", 5.8, hexc("3c1784")), ("corona_wide", 7.4, hexc("180a38"))):
        a = w.region(2, 2, lambda i, j, c=c: (None, c * (1 if (i + j) % 2 else .86))); w.turned(nm, sph(r, 6), a, n=10, layer=2, at=ctr, inside_out=True)
    def frame(tx, tz): a = V(math.sin(tz), math.cos(tz) * math.cos(tx), math.sin(tx)); a /= np.linalg.norm(a); u = np.cross(a, V(0, 0, 1)); u /= np.linalg.norm(u); return a, u, np.cross(u, a)
    on = lambda u, v, r, t: ctr + (u * math.cos(t) + v * math.sin(t)) * r
    # group 3: five gold stars on a wide orbit (as wide as the shipped one), clear of the crescent, each with a short, dim comet tail
    a4, u4, v4 = frame(math.radians(-9), math.radians(8)); RO = 15.2
    sr = w.region(4, 4, lambda i, j: (GO[4 if j < 2 else 3], GG * (.6 if j < 2 else .35)))
    tail = w.region(12, 1, lambda i, j: (None, GG * (1 - i / 12) ** 1.6 * .4))
    for k in range(5):
        t = math.tau * k / 5 + math.radians(54); c = on(u4, v4, RO, t); out = (c - ctr) / RO; F = []; side = np.cross(a4, out)
        for q, (ax_, L, th_) in enumerate(((a4, 4.6, .95), (side, 3.3, .9), (out, 3.3, .9))): w.turned("star_%d_%d" % (k, q), [(0, -L), (th_, 0), (0, L)], sr, n=4, layer=3, at=c, axis=ax_)      # points every way, so it is a star from any side
        for m in range(2):
            t0, t1 = t - .1 - m * .17, t - .1 - (m + 1) * .17; h0, h1 = .4 * (1 - m / 2) + .05, .4 * (1 - (m + 1) / 2) + .05
            q = [on(u4, v4, RO, t0) - a4 * h0, on(u4, v4, RO, t1) - a4 * h1, on(u4, v4, RO, t1) + a4 * h1, on(u4, v4, RO, t0) + a4 * h0]; uv = [(tail[0] + 6 * m, tail[1] + .5), (tail[0] + 6 * m + 6, tail[1] + .5)]; uv += uv[::-1]
            F += [(q, uv, out), (q, uv, -out)]
        w.part("tail_%d" % k, 3, F)
    # the aura: soft violet pixel light round the head, and a faint sheath of light down the upper shaft
    def aura(i, j):
        # clear in the middle: the cards run through the hollow star, which must stay black
        x, y = (i + .5) / 15 - 1, (j + .5) / 15 - 1; r = math.hypot(x, y); f = 0 if r < .3 else max(0, 1 - r) ** 1.5 * (1 + .25 * math.cos(8 * math.atan2(y, x)))
        return None, mix(hexc("5a28c0"), hexc("8a4af0"), 1 - r) * round(min(1, f) * 7) / 7 * .33
    au = w.region(30, 30, aura); d = 17.0
    w.cards("star_aura", au, [[ctr + (-e - f) * d, ctr + (e - f) * d, ctr + (e + f) * d, ctr + (-e + f) * d] for e, f in ((V(1, 0, 0), V(0, 1, 0)), (V(0, 0, 1), V(0, 1, 0)), (V(1, 0, 0), V(0, 0, 1)))])
    for nm, r, c in (("sheath_rim", .4, hexc("4a22a0")), ("sheath_wide", 1.1, hexc("1c0c44"))):
        a = w.region(1, 14, lambda i, j, c=c: (None, c * (1 - j / 14))); w.turned(nm, [(.95 + r, 40), (.9 + r, 60), (1.3 + r, 64)], a, n=8, layer=2, inside_out=True)
    TOP = max((o.data.vertices[i].co.z for o in w.parts if o["layer"] == 0 for i in range(len(o.data.vertices)))); LS = 1.681 * TOP / C                # the dark star sits exactly as far from the foot as the shipped void (1.681)
    ax = lambda a, sp: "%.3f %.3f %.3f %.4f %.4f %.4f %.2f 0 1" % (*ctr, *a, sp)
    w.save(LS, ["gripxyz 0 %.3f 0" % (.2280 * TOP / LS), "orbit 3 " + ax(a4, 2.2)], glow=(.08, .75, 1.0))


def display(item, **ctx):
    """A copy of the shipped item model json with the given display entries changed (preview only, for the port)."""
    root = os.path.abspath(os.path.join(HERE, *[".."] * 6)); d = os.path.join(HERE, "export", "models", "item"); os.makedirs(d, exist_ok=True)
    j = json.load(open(os.path.join(root, "src/main/resources/assets/anime_multiverse/models/item", item + ".json")))
    for k, (r, t, s) in ctx.items(): j["display"][k] = {"rotation": r, "translation": t, "scale": [s] * 3}
    json.dump(j, open(os.path.join(d, item + ".json"), "w"), indent=2)


if __name__ == "__main__":
    rimefang(); orrery()
    # first person: only the tilt changes (25 to 60 degrees), the least that brings the whole head into view; translation, scale and grip stay. The game hangs the hand on the tilt, so it still lands about 0.15 block nearer (question for the owner in DESIGN.md)
    display("starless_orrery", firstperson_righthand=([0, -90, 60], [1.13, 3.2, 1.13], .68), firstperson_lefthand=([0, 90, -60], [1.13, 3.2, 1.13], .68))
