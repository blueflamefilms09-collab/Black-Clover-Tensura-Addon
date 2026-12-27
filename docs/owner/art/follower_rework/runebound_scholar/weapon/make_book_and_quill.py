"""The Runebound Scholar's open book "Codex of Bound Light" and the quill dagger "Last Word" (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module: python -B make_book_and_quill.py (needs bpy, numpy, pillow)
Mesh helpers, flat pixel charts and the export are those of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed), as in heavenpiercer/weapon/make_bow.py; the shapes are new. Two units = one skin pixel.
Book: y along the spine (+y = away from the reader), x across, +z = the side of the pages; the hand lies under 0 -5 0. Quill: +y = feather, the nib points to -y, grip at 0 0 0."""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py"))
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/runebound_scholar/weapon/make_book_and_quill.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 1100
bl, np, material, tag, box, rect, octa, grade, halo, aura_strip = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "grade", "halo", "aura_strip"))
K["AURA"]["rune"] = (255, 214, 120); GOLD = ("6a3c17", "a36a23", "d39b36", "f0c65e", "ffeaa0"); PLUM = ("1d0d22", "341634", "4e2047", "6b2f5c", "8a4672")
HX, HY = 23, 15                                                                         # half width and half height of the open book

GLYPH = (("101", "111", "010"), ("110", "011", "110"), ("111", "010", "101"), ("011", "110", "010"), ("101", "010", "111"), ("010", "111", "101"))
def metal(): return material("gold", GOLD, lambda P, n, d, s: .7 * ((np.floor(P.sum(-1)) % 7) == 0), edge=.8, grain=.4)

def book():
    gold = metal(); W = 20
    def leather_chart(c, r):                                                            # outside of the cover: plum leather, gold frame, a gold compass star in the middle
        h, w = c["tt"].shape if c["tt"] is not None else c["d"].shape; i = np.full((h, w), 2)
        y, x = np.mgrid[0:h, 0:w]; e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); i[(x * 3 + y * 5) % 11 == 0] = 1
        if min(h, w) > 8:
            i[e == 0] = 6; i[e == 1] = 1; i[e == 3] = 5; a, b = np.abs(x - w // 2), np.abs(y - h // 2); i[(a + b <= 6) & (a + b >= 5)] = 6; i[((a == 0) | (b == 0)) & (a + b < 5)] = 7; i[(a == b) & (a < 3)] = 7; i[(e < 7) & (np.abs(np.minimum(x, w - 1 - x) - np.minimum(y, h - 1 - y)) == 0) & (e > 3)] = 6
        else: i[:] = 5
        return r[i], np.zeros((h, w))
    leather = material("leather", PLUM + GOLD[1:4], chart=leather_chart)
    def page_chart(c, r):                                                               # a written page: cream, lit from the gutter, lines of small runes in gold brown, a gold initial
        P = c["P"]; t = c["tt"]; ax = np.abs(P[..., 0]); y = np.floor(HY - P[..., 1]).astype(int); x = np.floor(ax).astype(int); i = np.where(t < .16, 5, np.where(t < .45, 4, np.where(t < .9, 3, 2)))
        ink = np.zeros(t.shape, bool); inside = (x >= 4) & (x < 19) & (y >= 3) & (y < 27); g = np.array([[[int(v) for v in row] for row in m] for m in GLYPH]); cx, cy = (x - 4) % 4, (y - 3) % 5
        k = ((x - 4) // 4 * 5 + (y - 3) // 5 * 7 + (P[..., 0] > 0) * 3) % 6; ok = inside & (cx < 3) & (cy < 3); ink[ok] = g[k[ok], cy[ok], cx[ok]] > 0
        i = np.where(ink, np.where(t < .5, 1, 0), i); return r[i], np.where(ink, 0, .2 * np.clip(.62 - t, 0, 1))
    page = material("page", ("a8742c", "d79a38", "ecd9a8", "f8ecc6", "fff6da", "fffdf2"), chart=page_chart)
    def edge_chart(c, r):
        h, w = c["d"].shape; y, x = np.mgrid[0:h, 0:w]; return r[np.where((y if w >= h else x) % 2 == 0, 1, 2)], np.zeros((h, w))
    edge = material("edge", ("b98f4e", "d9bd84", "f3e2b4"), chart=edge_chart)
    def leaf_chart(c, r):                                                               # a single leaf that stands up: warm at the root, light at the tip, two short lines of writing
        t = c["tt"]; h, w = t.shape; y, x = np.mgrid[0:h, 0:w]; i = np.where(t < .2, 1, np.where(t < .6, 2, 3)); ink = (np.minimum(x, w - 1 - x) > 2) & (np.minimum(y, h - 1 - y) > 2) & ((x + 2 * y) % 5 < 2) & (y % 4 == 1); return r[np.where(ink, 0, i)], np.where(ink, 0, .04 + .10 * t)
    leafm = material("leaf", ("d79a38", "f3d892", "fff0c4", "fffbea"), chart=leaf_chart)
    light = material("light", ("ffe08a", "fff0b8", "fffbe6", "ffffff"), glow=.45, edge=0); silk = material("silk", ("3c2278", "5a36a6", "7d55cf", "a582ea", "d0b8fb"), lambda P, n, d, s: .8 * (d > .9), edge=0, grain=.3)
    strapm = material("strap", ("2a1510", "4a281a", "6d3f25", "8d5a34"), edge=.7, grain=.4); violet = material("violet", ("5a36a6", "7d55cf", "a582ea", "d0b8fb", "f2e8ff"), glow=.2)
    up = math.radians(15)                                                               # how far the covers lift from the spine
    lift = lambda x: 1.6 + max(0, abs(x) - 2.4) * math.tan(up)
    for s in (1, -1):
        c = bl.obj("cover", [(s * x, y, z + lift(x)) for x in (2.2, HX + 1) for y in (-HY - 1.2, HY + 1.2) for z in (-1.6, 0)], [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)], leather, "cover"); bl.outward(c); tag(c)
        for y in (-1, 1):                                                               # gold corners that grip the board
            for (cx, cy, sx, sy) in ((HX - 1.4, HY - .6, 5.6, 4.4), (HX + .4, HY - 3.6, 2.0, 5.0)): o = box("corner", (0, 0, 0), (sx, sy, 2.6), gold); bl.move(o, rot=(0, -s * 15, 0)); bl.move(o, (s * cx, y * cy, lift(cx) - .8))
        # the block of pages: rises out of the gutter, rolls over and runs down to the outer edge
        prof = [(.5, 1.2), (1.2, 3.6), (3.2, 5.6), (6.5, 6.3), (10.5, 6.5), (15., 6.8), (19.2, 7.4), (HX - 1.2, 8.0)]; top = [Vector((s * x, 0, z)) for x, z in prof]; n = len(prof)
        V = [(p.x, y, p.z) for y in (-HY, HY) for p in top] + [(p.x, y, min(p.z - .4, lift(p.x) + .05)) for y in (-HY, HY) for p in top]; F = [(i, i + 1, n + i + 1, n + i) for i in range(n - 1)]
        o = bl.obj("page", V[:2 * n], F, page, "page"); o.data.update()
        if o.data.polygons[3].normal.z < 0: o.data.flip_normals()
        grade(o, lambda p: min(1, abs(p.x) / HX)); tag(o)
        S = [(i, i + 1, 2 * n + i + 1, 2 * n + i) for i in range(n - 1)] + [(n + i, n + i + 1, 3 * n + i + 1, 3 * n + i) for i in range(n - 1)] + [(n - 1, 2 * n - 1, 4 * n - 1, 3 * n - 1)]
        e = bl.obj("pages_edge", V, S, edge, "page"); e.data.update()
        for f in e.data.polygons:
            if f.normal.dot(Vector((0 if abs(f.normal.y) > .5 else s, f.center.y if abs(f.normal.y) > .5 else 0, 0))) < 0: f.flip()
        tag(e, (0, 0, 1))
        # loose leaves that stand up in the light, each one bent, with a slanted top
        for a0, bend, L, w0, w1, y0 in ((48, -30, 17, 27, 21, 0), (80, -34, 15, 24, 15, 1.5)) if s > 0 else ((60, -44, 16, 26, 19, -.5),):
            p, a, line = Vector((s * .8, 0, 5.2)), math.radians(a0), []
            for i in range(6): line.append((p.copy(), a)); p = p + Vector((s * math.cos(a), 0, math.sin(a))) * L / 5; a += math.radians(bend) / 5
            rings = []
            for i, (p, a) in enumerate(line): t = i / 5; nx = Vector((-s * math.sin(a), 0, math.cos(a))) * .22; hw = (w0 + (w1 - w0) * t) / 2; sl = 2.6 * t * t; rings.append([p + nx + Vector((0, y0 - hw, 0)), p + nx + Vector((0, y0 + hw - sl, 0)), p - nx + Vector((0, y0 + hw - sl, 0)), p - nx + Vector((0, y0 - hw, 0))])
            o = bl.loft("leaf", rings, leafm, part="leaf"); bl.outward(o); at = o.data.attributes.new("tt", "FLOAT", "POINT")
            for v in o.data.vertices: at.data[v.index].value = (v.index // 4) / 5
            tag(o, (s * .5, 0, .8))
    # ---- spine with five raised gold bands, a gold point at the far end, the seam of light in the gutter
    tag(bl.loft("spine", [[Vector((x, y, z)) for x, z in ((-2.8, 1.4), (-2.0, -.6), (2.0, -.6), (2.8, 1.4))] for y in (-HY - 1.2, HY + 1.2)], leather, part="spine"))
    for y in (-15, -8.5, 8.5, 15): box("band", (0, y, .2), (6.2, 1.5, 3.0), gold)
    tag(bl.loft("point", [[Vector((x * k, y, .4 + z * k)) for x, z in ((-1, 0), (0, -.6), (1, 0), (0, .6))] for y, k in ((15.6, 2.6), (18.2, 2.0), (22.0, .15))], gold, part="point")); tag(bl.gem("point_gem", 1.3, violet, (0, 16.2, 2.0), sides=4, depth=.8, part="point"))
    box("gutter", (0, 0, 3.1), (1.5, 2 * HY - .6, 3.4), light)
    for s in (1, -1): aura_strip("gutter_aura", [(0, -HY, 5), (0, 0, 5), (0, HY, 5)], [(s * 5, -HY + 2, 14), (s * 5.5, 0, 17), (s * 5, HY - 2, 14)], "rune", .35)
    # ---- a violet ribbon mark over the far edge
    rib = [Vector(p) for p in ((3.4, 10, 7.9), (3.6, 15.6, 8.1), (3.9, 17.0, 5.0), (4.2, 17.8, -1.5), (3.8, 18.6, -7.5))]; o = tag(bl.sweep("ribbon", rib, rect(2.6, .5), silk, up=(1, 0, 0), part="ribbon"))
    # ---- the hand strap under the spine: the hand is pushed through it (4 x 4 pixels = 8 x 8 units, with the sleeve's air round it)
    for x in (-5.0, 5.0): box("strap", (x, -5, -5.2), (1.2, 5, 10.8), strapm, along=(0, 0, 1))
    box("strap", (0, -5, -10.6), (11.2, 5, 1.2), strapm, along=(1, 0, 0)); box("buckle", (5.2, -5, -4.6), (1.8, 6.2, 3.6), gold)
    # ---- one leaf has folded itself into a bird and lifts off (the card's birds; a single one)
    bird = material("bird", ("e8b64c", "ffe08a", "fff3c8", "fffdf2"), lambda P, n, d, s: -1.1 * (d < .8), glow=.16, edge=0, grain=0); O = Vector((-9, 2, 26)); tri = lambda *p: tuple(Vector(q) for q in p)
    B = {"body": [(0, 7.5, .5), (2.2, 0, 0), (0, -8.5, 3.4), (-2.2, 0, 0), (0, 0, 2.2), (0, 0, -2.4)], "wing_r": [(1.2, 2.6, 1.4), (13.5, -2.5, 8.2), (1.2, -3.2, 1.4), (4.5, 0, 2.2)], "wing_l": [(-1.2, 2.6, 1.4), (-11.5, -3.5, 10.6), (-1.2, -3.2, 1.4), (-4.2, 0, 2.6)], "neck": [(0, 6.6, .9), (0, 11.4, 5.8), (1.1, 5.2, 1.2), (-1.1, 5.2, 1.2)], "beak": [(0, 11.4, 5.8), (0, 14.2, 4.6), (.8, 10.8, 4.6), (-.8, 10.8, 4.6)]}
    FA = {"body": [(0, 1, 4), (1, 2, 4), (2, 3, 4), (3, 0, 4), (1, 0, 5), (2, 1, 5), (3, 2, 5), (0, 3, 5)], "w": [(0, 1, 3), (1, 2, 3), (0, 2, 1), (0, 3, 2)]}
    for k, v in B.items(): o = bl.obj("bird", [tuple(Vector(p) + O) for p in v], FA["body" if k == "body" else "w"], bird, "bird"); bl.outward(o); tag(o, (1, 0, .4) if "wing" in k else (0, 1, 0))
    halo("bird_halo", tuple(O + Vector((0, 0, 2))), 9, "rune", .22, planes="y")
    return dict(height=1., place="0.9 0.9 0", gripxyz=(0., 0., 0.), glow="FFF2CC 0.06 0.55 0.90", stages={}, grip=.5)

def quill():
    gold = metal()
    def vane(c, r):                                                                     # one barb of the feather: gold at the shaft, cream at the edge, fine lines along it
        t = c["tt"]; h, w = t.shape; i = np.where(t < .16, 1, np.where(t < .34, 2, np.where(t < .55, 3, np.where(t < .8, 4, 5))))
        if w > 3: i[:, ::3] = np.maximum(i[:, ::3] - 1, 0)
        return r[i], .12 * (t > .55)
    barb = material("barb", ("9a6220", "c98f34", "efc460", "ffe39a", "fff4d0", "fffdf2"), chart=vane)
    ivory = material("ivory", ("a36a23", "d9b96c", "f6e3ae", "fff6da"), edge=.8, grain=.3); plum = material("plum", PLUM, lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 0]) % 4) < 1, 1.6, -.2), edge=0, grain=.3)
    def nib_chart(c, r):                                                                # the blade: bright edges, a dark slit with a round hole
        h, w = c["d"].shape; y, x = np.mgrid[0:h, 0:w]; i = np.where(c["d"] < 1, 4, 2); return r[i], .5 * (c["P"][..., 1] < -17)
    nib = material("nib", GOLD, chart=nib_chart); ink = material("ink", ("150c1e", "20142c", "3c2278")); violet = material("violet", ("5a36a6", "7d55cf", "a582ea", "d0b8fb", "f2e8ff"), glow=.2)
    line = bl.smooth_path([(0, 5, 0), (.2, 14, 0), (1.6, 26, 0), (5.2, 38, 0), (10.5, 46.5, 0)], 3); n = len(line) - 1
    tag(bl.sweep("shaft", line, rect(1, 1), ivory, scale=lambda t: (1.9 - 1.4 * t, 1.9 - 1.3 * t), part="shaft"))
    def at(t): i = min(n - 1, int(t * n)); return line[i].lerp(line[i + 1], t * n - i), math.degrees(math.atan2(line[i + 1].x - line[i].x, line[i + 1].y - line[i].y))
    # ---- the feather: one flat vane on each side of the shaft, cut into slanted barbs whose ends step along the edge, the far side broader, split in two places
    for s, n0, wide, gap in ((1, 10, 9.5, (3, 7)), (-1, 10, 6.5, (5,))):
        for j in range(n0):
            t0, t1 = .12 + .88 * j / n0, .12 + .88 * (j + (.72 if j in gap else 1.0)) / n0; w = wide * min(1, .42 + 2.0 * (j + .5) / n0) * min(1, .34 + 2.4 * (1 - (j + .5) / n0)); q = []
            for t, k in ((t0, 1.0), (t1, .93)):
                p, a = at(t); a = math.radians(a); d, o = Vector((math.sin(a), math.cos(a), 0)), Vector((math.cos(a), -math.sin(a), 0)) * s; q.append((p, p + o * w * k + d * w * .95))
            z = .35 + .06 * (j % 2); V = [Vector((v.x, v.y, e)) for e in (-z, z) for v in (q[0][0], q[0][1], q[1][1], q[1][0])]; b = bl.obj("barb", [tuple(v) for v in V], [(0, 3, 2, 1), (4, 5, 6, 7), (0, 1, 5, 4), (1, 2, 6, 5), (2, 3, 7, 6), (3, 0, 4, 7)], barb, "feather"); bl.outward(b)
            m = b.data.attributes.new("tt", "FLOAT", "POINT"); [setattr(m.data[i], "value", (0, 1, 1, 0)[i % 4]) for i in range(8)]; tag(b, q[0][1] - q[0][0])
    p, a = at(1.); o = grade(bl.loft("tip", [bl.ring(y, rect(w, .7)) for y, w in ((-1, 1.6), (3, 4.2), (6.5, 3.0), (10.5, .3))], barb, part="feather"), lambda v: min(1, max(0, .3 + v.y / 11))); bl.move(o, rot=(0, 0, -a)); bl.move(o, tuple(p)); tag(o, (math.sin(math.radians(a)), math.cos(math.radians(a)), 0))
    # ---- grip wound with plum cord, gold rings, a violet gem, a small guard of two curls
    tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-5.5, 5.5)], octa(3.2, 3.2, .3), plum, part="grip"))
    for y, w, h in ((5.8, 4.4, 1.4), (-5.8, 4.8, 1.6)): box("ring", (0, y, 0), (w, h, w), gold)
    for s in (1, -1): tag(bl.sweep("guard", [Vector((s * x, y, 0)) for x, y in ((1.6, -6.6), (4.6, -7.2), (6.8, -9.2), (6.2, -11.4))], rect(1, 1), gold, scale=lambda t: (1.7 - .8 * t, 2.0 - .8 * t), part="guard"), (1, 0, 0))
    for z in (1, -1): tag(bl.gem("gem", 1.5, violet, (0, -6.6, z * 2.3), sides=4, depth=.8, part="guard"))
    # ---- the nib as a dagger blade: leaf shaped, a ridge on both faces, the slit and the hole of a real pen
    sec = [(-7.2, 1.7, 1.5), (-10.0, 2.9, 1.5), (-13.5, 3.1, 1.2), (-19.0, 1.7, .8), (-24.5, .12, .1)]
    tag(bl.loft("nib", [[Vector((w, y, 0)), Vector((0, y, t)), Vector((-w, y, 0)), Vector((0, y, -t))] for y, w, t in sec], nib, part="nib"))
    for z in (1, -1): box("slit", (0, -17.6, z * .95), (.7, 7.6, .7), ink, rot=(z * -4, 0, 0)); box("hole", (0, -12.6, z * 1.25), (1.7, 1.7, .5), ink)
    return dict(height=1., place="0.9 0.9 0", gripxyz=(0., 0., 0.), glow="FFF2CC 0.05 0.40 0.75", stages={}, grip=.35)

if __name__ == "__main__":
    for w, f in (("runebound_book", book), ("runebound_quill", quill)): K["DESIGNS"][w] = f; K["build"](w)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(TMP, d)): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)
