"""The repair of Quarry Blow and Purple Vein (GraniteModels2.java), modelled in Blender: one raw quarry block, really broken into five thick pieces; two boulders torn out of the ground with their turf still on; the collar of earth they stand in; three slim groups of
amethyst (sprout, cluster, spire). Paints two new cells into empty places of magic_kit_granite.png: a fresh light break, and a quarry face with its drill grooves.
  <python with bpy> granite_fix2.py <GraniteModels2.java to write> <magic_kit_granite.png> <file.blend to write>
Uses the building blocks and the bake of make_kit.py (same frame: blocks, y up, front along +z)."""
import os, sys
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = open(HERE + "/make_kit.py", encoding="utf8").read(); BAKE = "# ------------------------------------------------------------------ into Blender"
exec(SRC[:SRC.index("\ndef lower()")]); exec(SRC[SRC.index("\ndef lower()"):].split("\n# ====")[0])
AT.update(fresh=(96, 160, 64, 32), drill=(160, 160, 48, 32))
# ================================================================== the two new cells
def paint(png):
    P = np.array(Image.open(png).convert("RGBA")); g = np.random.RandomState(12); H = lambda h: (h >> 16 & 255, h >> 8 & 255, h & 255)
    def put(n, idx, ramp):
        x, y, w, h = AT[n]; assert not P[y:y + h, x:x + w, 3].any() or "again" in sys.argv; P[y:y + h, x:x + w, :3] = np.array([H(c) for c in ramp])[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = 255
    # fresh: splintered planes, each with a bright edge, grains of glitter
    yy, xx = np.mgrid[0:32, 0:64]; seeds = g.rand(26, 2) * (64, 32); d = np.sort(np.hypot(xx[..., None] - seeds[:, 0], (yy[..., None] - seeds[:, 1]) * 1.5), -1); near = np.argmin(np.hypot(xx[..., None] - seeds[:, 0], (yy[..., None] - seeds[:, 1]) * 1.5), -1)
    n = 2.2 + g.rand(26)[near] * 1.9 + (d[..., 1] - d[..., 0] < 1.1) * 1.3; s = g.rand(32, 64); n += (s > .95) * 1 - (s < .06) * 1.6; put("fresh", n, (0x7E7078, 0x9C8E90, 0xB8A8A2, 0xCFC0B4, 0xE4D8C8, 0xFFF4DE))
    # drill: a weathered face, half-round grooves of the drill every 8 pixels from the top edge down, light on one side of each
    n = 2.4 + (g.rand(16, 24).repeat(2, 0).repeat(2, 1) - .5) * 1.5; s = g.rand(32, 48); n += (s > .96) * 1. - (s < .05)
    for c in range(3, 48, 9): l = 20 + g.randint(0, 8); n[:l, c] = .2; n[:l, c + 1] = .9; n[:l, c + 2] = 4.2; n[l, c:c + 3] = 1
    n[0] = 5; n[1] = 4; put("drill", n, (0x3E3644, 0x5C5462, 0x787080, 0x948C96, 0xB2AAB0, 0xCEC6C8)); Image.fromarray(P).save(png)
# ================================================================== breaking
def body(pts):
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS"); bmesh.ops.dissolve_limit(bm, angle_limit=.03, verts=bm.verts[:], edges=bm.edges[:]); return bm
def split(bm, at, n, tag=1):
    """cuts away what lies on the side of n, and closes the wound with a face marked by tag"""
    bmesh.ops.bisect_plane(bm, geom=bm.verts[:] + bm.edges[:] + bm.faces[:], plane_co=tuple(at), plane_no=tuple(unit(V(n))), clear_outer=True, dist=1e-4); e = [x for x in bm.edges if x.is_boundary]
    if e:
        for f in bmesh.ops.holes_fill(bm, edges=e, sides=0)["faces"]: f.material_index = tag
def chips(bm, many, deep, seed):
    """knocks the sharpest corners off, unevenly"""
    g = np.random.RandomState(seed)
    for _ in range(many):
        c = sum((V(*v.co) for v in bm.verts), V(0, 0, 0)) / len(bm.verts); d = unit(g.normal(size=3) * V(1, .8, 1)); v = max(bm.verts, key=lambda v: (V(*v.co) - c) @ d); d = unit(unit(V(*v.co) - c) + .35 * g.normal(size=3)); split(bm, V(*v.co) - d * deep * (.6 + .8 * g.rand()), d)
def rough(bm, by, seed, least=.45):
    """a fresh break is not one plane: its middle is pushed in or out, so it falls into facets"""
    g = np.random.RandomState(seed); fs = [f for f in bm.faces if f.material_index == 1 and f.calc_area() > least]
    for f in fs:
        n = V(*f.normal); r = bmesh.ops.poke(bm, faces=[f]); [setattr(v, "co", Vector(V(*v.co) + n * by * (g.rand() * .9 + .35) * -1 + g.normal(size=3) * .07)) for v in r["verts"]]
        for x in r["faces"]: x.material_index = 1
def emit(bm, cells, grass=None):
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:])
    for f in list(bm.faces):
        p = [V(*v.co) for v in f.verts]; n = unit(V(*f.normal)); c = cells[f.material_index](n, sum(p) / len(p)) if callable(cells[f.material_index]) else cells[f.material_index]; tone = W * (1 + (R.rand() - .5) * .12) * (1.12 if n[1] > .6 else 1)
        if c == "drill": uv = fit(c, [((p_ @ unit(np.cross(V(0, 1, 0), n))) * 16, (p_[1]) * 12) for p_ in p], (R.rand(), 1))
        else: uv = skin(p, n, c, 20 if c == "fresh" else 16)
        for i in range(1, len(p) - 1, 2):
            j = [0, i, i + 1, min(i + 2, len(p) - 1)]; quad([p[k] for k in j], [uv[k] for k in j], tone)
    bm.free()
# ================================================================== the raw block, 2.7 wide, 2.5 high, 1.7 deep; broken into five from the place where the hammer finds it
HX, HY, HZ = 1.36, 2.5, .86; HIT = V(-.14, 1.28, 0); RAYS = [math.radians(a) for a in (100, 27, -38, -118, 172)]          # the lines the stone breaks along, seen from its front
RAW = [(s * (HX - a) + (.10 if y > 1 else 0) * s * (s < 0), y0, t * (HZ - b)) for s in (1, -1) for t in (1, -1) for y, y0, a, b in ((0, 0, .10, .06), (0, .14, 0, 0), (2, HY - .30, .02, .02), (2, HY, .26, .20), (2, HY - .06, .12, .30))]
def side(n, c): return "stone" if abs(n[1]) > .5 else "drill" if c[1] > .9 and max(abs(n[0]), abs(n[2])) > .8 else "hewn"
for i in range(5):
    a, b = RAYS[i], RAYS[(i + 1) % 5]; bm = body(RAW); chips(bm, 3, .16, 5); z = .16 * (-1) ** i; w = .16 * (-1) ** i
    split(bm, HIT, (-math.sin(a), math.cos(a), z)); split(bm, HIT, (math.sin(b), -math.cos(b), w if i < 4 else -z)); chips(bm, 3, .13, 20 + i); rough(bm, .17, 30 + i, .6); emit(bm, {0: side, 1: "fresh"}); done(f"piece{i}", .3, .72)
# ================================================================== two more blocks that break out of the hillside: squared by nature and by the drill, the turf still on one, the other snapped off at its top. They stand on y 0 (their foot is under the ground)
def grown(n, c): return "sod" if n[1] > .8 else "earth" if c[1] < .40 else side(n, c)
for i, (w, h, d) in enumerate(((.80, 2.15, .78), (.92, 2.25, .74))):
    bm = body([(s * (w - a) * k, y, t * (d - b) * k) for s in (1, -1) for t in (1, -1) for y, a, b, k in ((0, 0, 0, .90), (.5, 0, 0, 1), (h - .10, 0, 0, 1), (h, .10, .08, 1))]); g = (-1) ** i
    split(bm, (w * .55 * g, h, d * .35), (g, .85, .75))                                                                      # the great shoulder that has broken away
    if i: split(bm, (0, h - .42, 0), (.38, 1, -.30))                                                                         # snapped off, slantwise
    split(bm, (-w * g, h * .55, d * .85), (-g, .15, 1.1)); chips(bm, 4, .17, 41 + i); rough(bm, .17, 50 + i, .5); emit(bm, {0: grown, 1: "fresh"}); done(f"boulder{i}", .4, .68)
# ================================================================== the collar of earth round a thing that broke through: eight clods that lean outwards, a hole in the middle; radius 1 at its rim
for j in range(8):
    a, g = T * j / 8, R.uniform(.8, 1.15); q = lambda r, y, o: V(math.cos(a + o) * r, y, math.sin(a + o) * r); hull([q(.62, -.05, -.33), q(.62, -.05, .33), q(1.06 * g, -.05, -.26), q(1.06 * g, -.05, .26), q(.78, .26 * g, -.20), q(.80, .22 * g, .18), q(.66, .14, .3), q(1.0 * g, .10, 0)], "earth", top=("sod", .72, .5), out=(0, -1, 0))
done("collar", .3, .75)
# ================================================================== amethyst, slim enough to look past: a sprout (near), a cluster (half way), a spire (at the end of a vein, leaning outwards)
shard((0, -.05, 0), (.10, 1, .30), .95, .13); shard((.13, -.05, .02), (.75, .8, .25), .55, .09); done("sprout", .25, .65)
shard((0, -.05, 0), (.03, 1, .32), 1.25, .15); shard((-.15, -.05, .05), (-.60, .9, .35), .85, .11); shard((.15, -.05, .02), (.62, .75, .20), .70, .10); done("cluster", .3, .62)
shard((0, -.05, 0), (.04, 1, .34), 2.15, .20); shard((-.18, -.05, .03), (-.36, 1, .42), 1.45, .14); shard((.19, -.05, .05), (.50, .9, .30), 1.10, .13); shard((.02, -.05, .18), (.10, .55, .9), .70, .11); done("spire", .4, .58)
paint(sys.argv[2]); BLEND = os.path.abspath(sys.argv[3])
exec(SRC[SRC.index(BAKE):].replace('os.path.join(HERE, "kit.blend")', "BLEND").replace("GraniteModels", "GraniteModels2").replace("make_kit.py writes", "granite_fix2.py writes"))
