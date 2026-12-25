#!/usr/bin/env python3
"""Builds blocky GeckoLib models from the turnaround sheets (docs/owner/card_art/<id>.png: front | right profile | back on flat grey, 768 px each).
Method: a visual hull. A voxel exists where the front and the side silhouette both cover it; only surface voxels are kept; neighbours with the same six face colours are merged into boxes;
every face samples ONE texel of a small palette texture (so the texture is a 64 x 64 palette, the glow mask the same palette with only the glow colour). Output per creature id:
assets/anime_multiverse/geo/entity/summon_<id>_new.geo.json, animations/entity/summon_<id>_new.animation.json, textures/entity/summon_<id>_new.png and _new_glowmask.png.
Run from the repo root: python tools/creature_voxel/build_models.py [id ...]   (no ids = all sheets). Needs pillow."""
# Superseded by build_parts.py (jointed models and rendered card pictures). Running this would overwrite them with the old voxel blobs.
if __name__ == "__main__": raise SystemExit("use build_parts.py")
import json, math, os, re, sys
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
SHEETS = os.path.join(ROOT, "docs/owner/card_art")
RES = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse")
REF = open(os.path.join(ROOT, "docs/owner/creature_reference.md"), encoding="utf-8").read()
BG = (218, 218, 218)
NY = 14                                         # voxels over the height
HEIGHT_PX = {"H": 10, "G": 12, "F": 16, "E": 20, "D": 26, "C": 32, "B": 40, "A": 50, "S": 64}   # model height in 1/16 blocks by rank

def info(cid):
    m = re.search(r"### [^\n]*· %s · Rank (\w) · (\w+).*?glow: [^(]*\(#([0-9A-Fa-f]{6})\)" % re.escape(cid), REF, re.S)
    return (m.group(1), m.group(2), tuple(int(m.group(3)[i:i + 2], 16) for i in (0, 2, 4))) if m else ("D", "beast", None)

def panels(path):
    im = Image.open(path).convert("RGB")
    return [im.crop((i * 768, 0, i * 768 + 768, 768)) for i in range(3)]

def bbox(p):
    px = p.load(); xs, ys = [], []
    for y in range(768):
        for x in range(768):
            c = px[x, y]
            if abs(c[0] - BG[0]) + abs(c[1] - BG[1]) + abs(c[2] - BG[2]) > 24: xs.append(x); ys.append(y)
    return min(xs), min(ys), max(xs) + 1, max(ys) + 1

def sample(p, box, vox, u, v, ycount):
    """Colour (or None) of the cell (u from the left, v from the bottom) of a panel: the majority of its pixel block."""
    x0, y0, x1, y1 = box; px = p.load()
    cx0 = x0 + u * vox; cy1 = y1 - v * vox; cnt = {}; solid = 0; tot = 0
    for yy in range(int(cy1 - vox), int(cy1)):
        for xx in range(int(cx0), int(cx0 + vox)):
            if 0 <= xx < 768 and 0 <= yy < 768:
                c = px[xx, yy]; tot += 1
                if abs(c[0] - BG[0]) + abs(c[1] - BG[1]) + abs(c[2] - BG[2]) > 24: solid += 1; cnt[c] = cnt.get(c, 0) + 1
    if tot == 0 or solid * 2 < tot: return None
    return max(cnt, key=cnt.get)

def build(cid, NY=14, write=True):
    rank, typ, glow = info(cid)
    fr, sd, bk = panels(os.path.join(SHEETS, cid + ".png"))
    bf, bs, bb = bbox(fr), bbox(sd), bbox(bk)
    hpx = bf[3] - bf[1]; vox = hpx / NY
    wf = max(1, round((bf[2] - bf[0]) / vox)); ds = max(1, round((bs[2] - bs[0]) / vox))
    F = {}; S = {}; B = {}
    for x in range(wf):
        for y in range(NY):
            F[x, y] = sample(fr, bf, vox, x, y, NY)
            B[x, y] = sample(bk, bb, vox, wf - 1 - x, y, NY)            # the back view is mirrored
    for z in range(ds):
        for y in range(NY): S[z, y] = sample(sd, bs, vox, ds - 1 - z, y, NY)   # facing right in the picture: the front is z = 0
    solid = {}
    for x in range(wf):
        for y in range(NY):
            for z in range(ds):
                if F[x, y] and S[z, y]:
                    solid[x, y, z] = (F[x, y], S[z, y], B[x, y] or F[x, y])
    def has(p): return p in solid
    keys = {}
    for (x, y, z), (cf, cs, cb) in solid.items():        # solid voxels (not only the surface) so big flat regions merge into few boxes: the front half takes the front colour, the back half the back colour
        c = cf if z < ds * 0.25 else cb if z >= ds * 0.75 else cs
        keys[x, y, z] = {"n": c, "s": c, "e": c, "w": c, "u": c, "d": c}
    # greedy merge: x, then z, then y
    left = dict(keys); boxes = []
    for p in sorted(left, key=lambda q: (q[1], q[2], q[0])):
        if p not in left: continue
        k = left[p]; x, y, z = p; sx = 1
        while left.get((x + sx, y, z)) == k: sx += 1
        sz = 1
        while all(left.get((x + i, y, z + sz)) == k for i in range(sx)): sz += 1
        sy = 1
        while all(left.get((x + i, y + sy, z + j)) == k for i in range(sx) for j in range(sz)): sy += 1
        for i in range(sx):
            for j in range(sz):
                for l in range(sy): left.pop((x + i, y + l, z + j), None)
        boxes.append((x, y, z, sx, sy, sz, k))
    pal = {}
    for b in boxes:
        for c in b[6].values(): pal.setdefault(c, len(pal))
    for c in list(pal)[:0]: pass
    if glow is not None and glow not in pal:
        near = min(pal, key=lambda c: sum(abs(c[i] - glow[i]) for i in range(3)), default=None)
        glow = near if near and sum(abs(near[i] - glow[i]) for i in range(3)) < 160 else None
    H = HEIGHT_PX[rank]; u = H / NY                              # 1/16 block per voxel
    if not write: return len(boxes)
    cubes = []
    for x, y, z, sx, sy, sz, k in boxes:
        uv = {}
        for face, c in k.items():
            i = pal[c]; uv[{"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}[face]] = {"uv": [i % 64, i // 64], "uv_size": [1, 1]}
        cubes.append({"origin": [round((x - wf / 2) * u, 3), round(y * u, 3), round((z - ds / 2) * u, 3)], "size": [round(sx * u, 3), round(sy * u, 3), round(sz * u, 3)], "uv": uv})
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.summon_" + cid, "texture_width": 64, "texture_height": 64,
           "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1, 0]},
           "bones": [{"name": "root", "pivot": [0, 0, 0]}, {"name": "body", "pivot": [0, 0, 0], "parent": "root", "cubes": cubes}]}]}
    for sub, name in (("geo", "geo"),):
        pass
    open(os.path.join(RES, "geo/entity/summon_%s_new.geo.json" % cid), "w").write(json.dumps(geo, separators=(",", ":")))
    # texture: the palette, and the glow mask
    tex = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); gm = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for c, i in pal.items():
        tex.putpixel((i % 64, i // 64), c + (255,))
        if glow is not None and c == glow: gm.putpixel((i % 64, i // 64), c + (255,))
    if gm.getbbox() is None: gm.putpixel((63, 63), (0, 0, 0, 4))      # GeckoLib refuses a glow mask with no pixel at all
    tex.save(os.path.join(RES, "textures/entity/summon_%s_new.png" % cid)); gm.save(os.path.join(RES, "textures/entity/summon_%s_new_glowmask.png" % cid))
    # animations: a gentle bob, a walking sway, a lunge forward (the front is -Z) and a pulse
    def kf(d): return {str(t): v for t, v in d}
    n = "animation.summon_" + cid
    anim = {"format_version": "1.8.0", "animations": {
        n + ".idle": {"loop": True, "animation_length": 2.0, "bones": {"body": {"position": kf([(0.0, [0, 0, 0]), (1.0, [0, 0.4, 0]), (2.0, [0, 0, 0])]), "rotation": kf([(0.0, [0, 0, 0]), (1.0, [0, 0, 1.5]), (2.0, [0, 0, 0])])}}},
        n + ".walk": {"loop": True, "animation_length": 0.6, "bones": {"body": {"position": kf([(0.0, [0, 0, 0]), (0.15, [0, 0.8, 0]), (0.3, [0, 0, 0]), (0.45, [0, 0.8, 0]), (0.6, [0, 0, 0])]), "rotation": kf([(0.0, [0, 0, 3]), (0.3, [0, 0, -3]), (0.6, [0, 0, 3])])}}},
        n + ".attack": {"loop": False, "animation_length": 0.5, "bones": {"body": {"position": kf([(0.0, [0, 0, 0]), (0.15, [0, 0, -2.5]), (0.5, [0, 0, 0])]), "rotation": kf([(0.0, [0, 0, 0]), (0.15, [-12, 0, 0]), (0.5, [0, 0, 0])])}}},
        n + ".ability": {"loop": False, "animation_length": 0.8, "bones": {"body": {"scale": kf([(0.0, [1, 1, 1]), (0.3, [1.18, 1.18, 1.18]), (0.8, [1, 1, 1])]), "position": kf([(0.0, [0, 0, 0]), (0.3, [0, 1.5, 0]), (0.8, [0, 0, 0])])}}}}}
    open(os.path.join(RES, "animations/entity/summon_%s_new.animation.json" % cid), "w").write(json.dumps(anim, separators=(",", ":")))
    return len(boxes), len(pal), wf, NY, ds, rank, typ, H, glow

if __name__ == "__main__":
    ids = sys.argv[1:] or sorted(f[:-4] for f in os.listdir(SHEETS) if f.endswith(".png"))
    for cid in ids:
        ny = next((n for n in (14, 12, 10, 8) if build(cid, n, False) <= 150), 8)      # coarser grid for the complicated ones: at most about 150 boxes
        r = build(cid, ny); print(cid, "boxes %d colours %d grid %dx%dx%d rank %s %s height %d glow %s" % r)
