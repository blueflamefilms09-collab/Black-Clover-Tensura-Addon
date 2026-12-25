#!/usr/bin/env python3
"""Jointed GeckoLib creature models built part by part from the turnaround sheets, with the card picture rendered from the finished model.
A part is (bone, fx0, fx1, y0, y1, sx0, sx1[, opts]): x/y in pixels of the front panel, sx along the side panel (facing right = front). Textures are cut from the three panels.
  python tools/creature_voxel/build_parts.py --out DIR [id ...]      preview only (nothing in the mod changes)
  python tools/creature_voxel/build_parts.py --install [id ...]      write into the mod
"""
import argparse, json, math, os, sys
from collections import Counter
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
from build_models import ROOT, SHEETS, RES, BG, info, HEIGHT_PX
sys.path.insert(0, os.path.join(ROOT, "docs/owner/summoner_pack/creature_designer"))
from skin_render import geo_quads, draw
from specs import SPECS
import glob, importlib
for _f in sorted(glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)), "specs_*.py"))): SPECS.update(importlib.import_module(os.path.basename(_f)[:-3]).SPECS)

PX = 8          # sheet pixels per texel
AW = 256

def isbg(c): return abs(c[0] - BG[0]) + abs(c[1] - BG[1]) + abs(c[2] - BG[2]) <= 9

def common(im):
    c = Counter(p for p in list(im.getdata()) if not isbg(p) and sum(p) > 90)
    return c.most_common(1)[0][0] if c else (60, 40, 30)

def cut(panel, x0, x1, y0, y1, inset=9, holes=False):
    """The panel region as a small texture; background and outline pixels take the region's main colour."""
    ix = min(inset, (x1 - x0) // 4); iy = min(inset, (y1 - y0) // 4)
    c = panel.crop((x0 + ix, y0 + iy, x1 - ix, y1 - iy))
    w, h = max(1, round((x1 - x0) / PX)), max(1, round((y1 - y0) / PX))
    c = c.resize((w, h), Image.NEAREST); main = common(c)
    if holes: return Image.merge("RGBA", (*c.split(), Image.frombytes("L", c.size, bytes(0 if isbg(p) else 255 for p in list(c.getdata())))))
    c.putdata([main if isbg(p) or sum(p) < 40 else p for p in c.getdata()])
    return c

def shade(c, f): return tuple(min(255, int(v * f)) for v in c)
def flat(col, w, h):
    return Image.new("RGB", (max(1, w), max(1, h)), col)

def build(cid, out):
    spec = SPECS[cid]; rank, typ, glow = info(cid)
    full = Image.open(os.path.join(SHEETS, cid + ".png")).convert("RGB")   # side and back panels can overflow their 768 px: crop from the whole sheet
    top = min(p[3] for p in spec["parts"]); bot = max(p[4] for p in spec["parts"])
    s = HEIGHT_PX[rank] * spec.get("scale", 1.0) / (bot - top); sc = spec["sc"]
    faces, cubes = [], []                                    # textures to pack, cubes by bone
    for part in spec["parts"]:
        bone, fx0, fx1, y0, y1, sx0, sx1 = part[:7]; o = part[7] if len(part) > 7 else {}
        front = cut(full, fx0, fx1, y0, y1); main = o.get("color") or common(front)
        side = flat(main, round((sx1 - sx0) / PX), front.height) if o.get("flatside") else cut(full, *(v + 768 if i < 2 else v for i, v in enumerate(o.get("srect", (sx0, sx1, y0, y1)))))
        back = flat(main, front.width, front.height) if o.get("flatback") else cut(full, 2304 - fx1, 2304 - fx0, y0, y1)
        if o.get("color"): front = flat(o["color"], front.width, front.height)
        tw, td = front.width, side.width
        topc = o.get("top") or common(front.crop((0, 0, front.width, max(1, front.height // 4))))
        up = flat(shade(topc, 1.06), tw, td); down = flat(shade(main, 0.7), tw, td)
        f = {"north": front, "south": back, "east": side, "west": side.transpose(Image.FLIP_LEFT_RIGHT), "up": up, "down": down}
        cube = {"origin": [round((fx0 - spec.get("cx", 384)) * s, 3), round((bot - y1) * s, 3), round(-(sx1 - sc) * s, 3)], "size": [round((fx1 - fx0) * s, 3), round((y1 - y0) * s, 3), round((sx1 - sx0) * s, 3)], "uv": {}}
        cubes.append((bone, cube))
        if o.get("cut", bone.startswith("wing") and not bone.startswith("wing_arm")):           # a flat cut-out: the sheet's own outline is the shape
            f = {"north": cut(full, fx0, fx1, y0, y1, 0, True), "south": cut(full, 2304 - fx1, 2304 - fx0, y0, y1, 0, True)}
            cube["origin"][2] = round(cube["origin"][2] + cube["size"][2] / 2, 3); cube["size"][2] = 0
        for k, im in f.items(): faces.append((cube, k, im.convert("RGBA")))
    # shelf pack
    x = y = row = 0; place = {}
    for i in sorted(range(len(faces)), key=lambda i: -faces[i][2].height):
        im = faces[i][2]
        if x + im.width > AW: x, y, row = 0, y + row + 1, 0
        place[i] = (x, y); x += im.width + 1; row = max(row, im.height)
    AH = 64
    while AH < y + row: AH *= 2
    tex = Image.new("RGBA", (AW, AH), (0, 0, 0, 0)); gm = Image.new("RGBA", (AW, AH), (0, 0, 0, 0))
    for i, (cube, k, im) in enumerate(faces):
        px, py = place[i]; tex.paste(im, (px, py)); cube["uv"][k] = {"uv": [px, py], "uv_size": [im.width, im.height]}
    if glow:
        for yy in range(AH):
            for xx in range(AW):
                c = tex.getpixel((xx, yy))
                if c[3] and sum(abs(c[i] - glow[i]) for i in range(3)) < 90: gm.putpixel((xx, yy), c)
    if gm.getbbox() is None: gm.putpixel((AW - 1, AH - 1), (0, 0, 0, 4))
    # bones: pivot from the cubes (limbs hang from their top, the head turns on its bottom, a tail joins at its end nearest the body)
    names = list(dict.fromkeys(b for b, _ in cubes)); bones = [{"name": "root", "pivot": [0, 0, 0]}]
    for n in names:
        cs = [c for b, c in cubes if b == n]
        lo = [min(c["origin"][a] for c in cs) for a in range(3)]; hi = [max(c["origin"][a] + c["size"][a] for c in cs) for a in range(3)]
        mid = [(lo[a] + hi[a]) / 2 for a in range(3)]
        if n.startswith(("leg", "arm", "claw", "wing")): pv = [mid[0], hi[1], mid[2]]
        elif n.startswith("tail"): pv = [mid[0], lo[1], lo[2]]
        elif n.startswith(("head", "ear", "crest")): pv = [mid[0], lo[1], mid[2]]
        else: pv = mid
        parent = spec.get("parent", {}).get(n, "root" if n == "body" or n.startswith("leg") else "body")
        bones.append({"name": n, "pivot": [round(v, 3) for v in pv], "parent": parent, "cubes": cs})
    order = ["root"]
    while len(order) < len(bones): order += [b["name"] for b in bones if b.get("parent") in order and b["name"] not in order]
    bones.sort(key=lambda b: order.index(b["name"]))
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.summon_" + cid, "texture_width": AW, "texture_height": AH,
           "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1, 0]}, "bones": bones}]}
    base = os.path.join(out, "%s/entity") if out != RES else os.path.join(RES, "%s/entity")
    for d in ("geo", "animations", "textures"): os.makedirs(base % d, exist_ok=True)
    gp = os.path.join(base % "geo", "summon_%s_new.geo.json" % cid)
    open(gp, "w").write(json.dumps(geo, separators=(",", ":")))
    tex.save(os.path.join(base % "textures", "summon_%s_new.png" % cid)); gm.save(os.path.join(base % "textures", "summon_%s_new_glowmask.png" % cid))
    open(os.path.join(base % "animations", "summon_%s_new.animation.json" % cid), "w").write(json.dumps(anims(cid, names), separators=(",", ":")))
    return geo_quads(gp, tex), len(cubes), len(names)

def anims(cid, names):
    def seq(L, vals): return {str(round(L * i / (len(vals) - 1), 3)): v for i, v in enumerate(vals)}
    def rot(L, a, vals): return {"rotation": seq(L, [[v if i == a else 0 for i in range(3)] for v in vals])}
    idle, walk, attack, ability = {}, {}, {}, {}
    for n in names:
        left = n.endswith("_l") or "_l_" in n; k = -1 if left else 1
        if n == "body":
            idle[n] = {"position": seq(2.0, [[0, 0, 0], [0, 0.35, 0], [0, 0, 0]])}
            walk[n] = {"position": seq(0.6, [[0, 0, 0], [0, 0.6, 0], [0, 0, 0], [0, 0.6, 0], [0, 0, 0]])}
            attack[n] = dict(rot(0.5, 0, [0, 14, -8, 0]), position=seq(0.5, [[0, 0, 0], [0, 0, 1], [0, 0, -2.5], [0, 0, 0]]))
            ability[n] = {"scale": seq(0.9, [[1, 1, 1], [1.12, 1.12, 1.12], [1.12, 1.12, 1.12], [1, 1, 1]]), "position": seq(0.9, [[0, 0, 0], [0, 2, 0], [0, 2, 0], [0, 0, 0]])}
        elif n.startswith("head"):
            idle[n] = rot(2.0, 0, [0, 4, 0]); walk[n] = rot(0.6, 0, [0, 3, 0, 3, 0]); attack[n] = rot(0.5, 0, [0, -15, 20, 0]); ability[n] = rot(0.9, 0, [0, -22, -22, 0])
        elif n.startswith("leg"):
            p = k * (-1 if n[-1] in "24" else 1)
            walk[n] = rot(0.6, 0, [0, 28 * p, 0, -28 * p, 0])
        elif n.startswith(("arm", "claw", "wing_arm")):
            idle[n] = rot(2.0, 2, [0, 3 * k, 0]); walk[n] = rot(0.6, 0, [0, -22 * k, 0, 22 * k, 0])
            attack[n] = rot(0.5, 0, [0, 25, -75, 0]); ability[n] = rot(0.9, 0, [0, -110, -110, 0])
        elif n.startswith("tail"):
            idle[n] = rot(2.0, 1, [0, 8, 0, -8, 0]); walk[n] = rot(0.6, 1, [0, 14, 0, -14, 0])
            attack[n] = rot(0.5, 0, [0, -12, 22, 0]); ability[n] = rot(0.9, 0, [0, -16, -16, 0])
        elif n.startswith("ear"):
            idle[n] = rot(2.0, 2, [0, 0, 7 * k, 0, 0]); walk[n] = rot(0.6, 0, [0, 9, 0, 9, 0])
        elif n.startswith("wing"):
            idle[n] = rot(2.0, 2, [0, 18 * k, 0]); walk[n] = rot(0.6, 2, [0, 45 * k, 0, 45 * k, 0]); ability[n] = rot(0.9, 2, [0, 60 * k, 60 * k, 0])
    q = "animation.summon_" + cid
    a = lambda loop, L, b: {"loop": loop, "animation_length": L, "bones": b}
    return {"format_version": "1.8.0", "animations": {q + ".idle": a(True, 2.0, idle), q + ".walk": a(True, 0.6, walk), q + ".attack": a(False, 0.5, attack), q + ".ability": a(False, 0.9, ability)}}

def shot(quads, yaw, pitch, px, fill=0.92):
    import numpy as np
    V = np.array([p + i * u + j * v for p, u, v, *_ in quads for i in (0, 1) for j in (0, 1)]); lo, hi = V.min(0), V.max(0)
    r = float(np.linalg.norm(hi - lo)) / fill
    im = draw(quads, yaw, pitch, px / r, (r, r), (lo + hi) / 2, bg=(255, 0, 255)).convert("RGBA")
    im.putdata([(0, 0, 0, 0) if p[:3] == (255, 0, 255) else p for p in list(im.getdata())])
    return im

def portrait(quads):
    im = shot(quads, 35, 14, 480); im = im.crop(im.getbbox()); im.thumbnail((124, 124), Image.LANCZOS)
    a = im.split()[3].point(lambda v: 255 if v > 110 else 0)
    im.putalpha(a); big = Image.new("RGBA", (128, 128), (0, 0, 0, 0)); big.paste(im, ((128 - im.width) // 2, 126 - im.height), im)
    edge = Image.new("RGBA", (128, 128), (0, 0, 0, 0)); m = big.split()[3]
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): edge.paste((24, 14, 10, 255), (dx, dy), m)
    edge.alpha_composite(big); return edge

if __name__ == "__main__":
    if "--install" in sys.argv: raise SystemExit("superseded: use tools/creature_designs/make_designs.py --install")
    a = argparse.ArgumentParser(); a.add_argument("ids", nargs="*"); a.add_argument("--out"); a.add_argument("--install", action="store_true"); a = a.parse_args()
    assert a.install or a.out, "--out DIR for a preview, or --install"
    out = RES if a.install else a.out
    rows = []
    for cid in a.ids or list(SPECS):
        q, nc, nb = build(cid, out); p = portrait(q)
        pd = os.path.join(out, "textures/gui/summoner/portrait"); os.makedirs(pd, exist_ok=True); p.save(os.path.join(pd, cid + ".png"))
        sheet = Image.open(os.path.join(SHEETS, cid + ".png")).convert("RGB").crop((0, 0, 768, 768)).resize((360, 360))
        row = Image.new("RGB", (360 * 5, 360), (58, 62, 72)); row.paste(sheet, (0, 0))
        for i, (yw, pt) in enumerate(((0, 5), (35, 16), (90, 5), (180, 5))):
            im = shot(q, yw, pt, 360); row.paste(im, (360 * (i + 1), 0), im)
        rows.append(row); print(cid, nc, "boxes", nb, "bones")
    if not a.install:
        W = Image.new("RGB", (1800, 360 * len(rows))); [W.paste(r, (0, 360 * i)) for i, r in enumerate(rows)]; W.save(os.path.join(a.out, "preview.png"))
