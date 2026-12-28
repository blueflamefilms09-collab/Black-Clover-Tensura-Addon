"""The parts of the players' own cloaks (cloak.py) for the game: python3 -B tools/armour/older/cloak_export.py
parts.png: every part once, uncoloured: red = what it is made of (0 cloth, 1 trim, 2 lining, 4 fur, 5 gold, 6 metal), green = its shade 0-4, blue = the patterns that lighten it (1 woven, 2 stripes, 4 diamonds).
palette.png: five shades a row; row = dye * 4 + (cloth, trim, lining, thread), then fur, gold, metal. parts.json: the boxes, where a part lies in parts.png (src) and on a finished cloak's own picture (dst), and where the badge goes.
Script-made like the robes (no modelling tool in the cloud session). Read by client/cloak/CloakLook.java."""
import json, os
from PIL import Image
from kit import R, ramp
from squads import GOLD
import cloak as K
OUT = os.path.join(R, "src/main/resources/assets/anime_multiverse/"); W = 128
DYE = ("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black")          # the game's own order
MATS = {c: [(n, i, 0) for i in range(5)] for c, n in dict(m=0, t=1, l=2, f=4, g=5, x=6).items()} | {"M": [(0, i, 1) for i in range(5)]}
key = lambda n: n.lower().replace(" ", "_")


def part(**d): return K.cloak(dict(shape=None) | d, MATS)


groups = {"shape": {key(s): (part(shape=s), [part(shape=s, pattern=p) for p in K.PATTERNS[1:]]) for s in K.SHAPES},
          "collar": {key(c) + u: (part(collar=c, up=bool(u)), []) for c in K.COLLARS[1:] for u in (("", "_up") if "Hood" in c else ("",))}, "clasp": {key(c): (part(clasp=c), []) for c in K.CLASPS[1:]}}
high = lambda a: a.row[1] + a.row[2]; sheets, parts, src, dst = [], {}, 0, 0
total = sum(max(high(a) for a, _ in g.values()) for g in groups.values()); H = 64 if total <= 64 else 128 if total <= 128 else 256
for g, d in groups.items():
    for n, (a, pats) in d.items():
        im, h = a.img.crop((0, 0, W, high(a))), high(a); px = im.load()
        for bit, p in enumerate(pats):
            q = p.img.load()
            for y in range(h):
                for x in range(W):
                    if q[x, y][3] and q[x, y][2]: px[x, y] = (*px[x, y][:2], px[x, y][2] | 1 << bit, 255)
        cubes = {b: [dict(c, uv=[c["uv"][0], c["uv"][1] + dst]) for c in cs] for b, cs in a.cubes.items() if cs}; geo = lambda cb: {"minecraft:geometry": [{"description": {"texture_width": W, "texture_height": H}, "bones": [{"name": b, "pivot": a.PIV[b][1], "cubes": cs} for b, cs in cb.items()]}]}
        e = parts[g + "/" + n] = {"src": src, "h": h, "dst": dst}
        if g == "shape":
            c = [q for q in cubes["armorBody"] if q["size"][0] in (10, 6) and q["size"][2] == 1 and q["size"][1] > 6][-1]; w, hh = c["size"][:2]; bw = min(8, w); e["badge"] = [c["uv"][0] + 2 + w + (w - bw) // 2, c["uv"][1] + 1 + (6 if hh > 14 else 3 if hh > 9 else 1), bw, min(8, hh - 3)]
            if n == "long": cubes["armorBody"].remove(c); e["tail"] = geo({"armorBody": [c]})          # hangs loose and swings with the walk
        e["geo"] = geo(cubes); sheets.append((im, src)); src += h
    dst += max(high(a) for a, _ in d.values())
sheet = Image.new("RGBA", (W, src)); [sheet.paste(im, (0, y)) for im, y in sheets]
rows = [ramp(K.DYES[d], k) for d in DYE for k in (1.05, 1, .95, .9)] + [ramp("#f1eff2", .55), GOLD, ramp("#c9c6d2", .7)]; pal = Image.new("RGBA", (5, len(rows))); [pal.putpixel((x, y), (*c, 255)) for y, r in enumerate(rows) for x, c in enumerate(r)]
os.makedirs(OUT + "cloak", exist_ok=True); os.makedirs(OUT + "textures/entity/cloak", exist_ok=True)
sheet.save(OUT + "textures/entity/cloak/parts.png", optimize=True); pal.save(OUT + "textures/entity/cloak/palette.png", optimize=True)
r = lambda v: round(v, 3) if isinstance(v, float) else [r(q) for q in v] if isinstance(v, list) else {k: r(q) for k, q in v.items()} if isinstance(v, dict) else v
json.dump(r({"w": W, "h": H, "parts": parts}), open(OUT + "cloak/parts.json", "w"), separators=(",", ":"))
n = {k: sum(len(b["cubes"]) for g in ("geo", "tail") if g in p for b in p[g]["minecraft:geometry"][0]["bones"]) for k, p in parts.items()}; print("sheet", sheet.size, "a cloak", (W, H), "used", dst, "boxes", n)
