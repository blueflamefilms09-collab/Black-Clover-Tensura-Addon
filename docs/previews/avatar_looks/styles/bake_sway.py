"""Gives the hanging parts of the seven long hairstyles joints the game can turn (AvatarHair), and writes the harpy wings (AvatarWings). Works on the mod's own files; a style that has its joints is left alone.
A joint is a bone sway_<root>_<how it hangs>_<strand>_<place in the strand>_<length of the strand>, hinged where the piece above ends. Long boxes become two halves, so that they bend."""
import json, math, os, sys
import numpy as np
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_styles import *; from skin_render import rot
A = os.path.join(D, "..", "..", "..", "..", "src", "main", "resources", "assets", "anime_multiverse"); GEO = os.path.join(A, "geo", "entity")

def corners(c):
    """A cube's corners as the game draws them (its files turn x and z the other way from the preview's)."""
    g = c.get("inflate", 0); a = np.array(c["origin"], float) - g; b = np.array(c["origin"], float) + np.array(c["size"], float) + g
    P = np.array([[(a, b)[i >> k & 1][k] for k in range(3)] for i in range(8)])
    if c.get("rotation"): r = c["rotation"]; pv = np.array(c["pivot"], float); P = (rot([-r[0], r[1], -r[2]]) @ (P - pv).T).T + pv
    return P

def halves(c):
    (u, v), (w, h, d), g = c["uv"], c["size"], c.get("inflate", 0); up = math.ceil(h / 2); H = h + 2 * g; ox, oy, oz = (t - g for t in c["origin"]); out = []
    for y0, y1, v0, rows in ((oy + H * (1 - up / h), oy + H, 0, up), (oy, oy + H * (1 - up / h), up, h - up)):
        at = v + d + v0; f = {"east": (u, at, d, rows), "north": (u + d, at, w, rows), "west": (u + d + w, at, d, rows), "south": (u + 2 * d + w, at, w, rows)}
        f |= {"up": (u + d, v, w, d)} if v0 == 0 else {"down": (u + d + w, v, w, d)}
        out.append({k: c[k] for k in ("rotation", "pivot") if k in c} | {"origin": [round(t, 4) for t in (ox, y0, oz)], "size": [round(t, 4) for t in (w + 2 * g, y1 - y0, d + 2 * g)], "uv": {k: {"uv": [a, b], "uv_size": [x, y]} for k, (a, b, x, y) in f.items()}})
    return out

def joints(style, strands, rides):
    path = os.path.join(GEO, f"pmx_avatar_cut_{style}.geo.json"); d = json.load(open(path)); bones = d["minecraft:geometry"][0]["bones"]
    if any(b["name"].startswith("sway_") for b in bones): return print(style, "has its joints")
    first = {b["name"]: b for b in bones}["x_head"]["cubes"]; spot = [(c["uv"], c["size"][1]) for c in first]; new = []
    for root in list(bones):
        mine = lambda i: next((c for c in root["cubes"] if c["uv"][0] == spot[i][0][0] and spot[i][0][1] <= c["uv"][1] < spot[i][0][1] + spot[i][1]), None)      # under a hat a box may be shorter, or gone
        gone = []; old = list(root["cubes"])
        for k, (boxes, how) in enumerate(strands):
            chain = []
            for i in boxes:
                c = mine(i)
                if c is None: continue
                gone.append(c); part = [[q] for q in halves(c)] if np.ptp(corners(c)[:, 1]) > 7 else [[c]]
                for j in rides.get(i, ()): b = mine(j); part[0].append(b); gone.append(b)
                chain += part
            parent = root["name"]
            for n, cubes in enumerate(chain):
                q = corners(cubes[0]); top = q[q[:, 1] > q[:, 1].max() - 1.2]; pv = top.mean(0)
                if how == "back": pv[2] = top[:, 2].min() + .3                # hinged on the inner side, so it lifts away from the back
                name = f"sway_{root['name'].replace('_', '')}_{how}_{k}_{n}_{len(chain)}"; new.append({"name": name, "parent": parent, "pivot": [round(float(t), 4) for t in pv], "cubes": cubes}); parent = name
        root["cubes"] = [c for c in old if not any(c is g for g in gone)]
    d["minecraft:geometry"][0]["bones"] = bones + new; json.dump(d, open(path, "w"), separators=(",", ":")); print(style, len(new), "joints")

def harpy():
    import make_harpy_wings as W
    img, at = W.sheet(W.PINK); img.save(os.path.join(A, "textures", "entity", "avatar_harpy_feathers.png"))
    s0 = np.array([1.2, 20.5, 2.8]); e = s0 + [W.HUM, 0, 0]; w = e + [W.FORE, 0, 0]; R = lambda v: [round(float(t), 4) for t in v]
    def down(o, lo, sz):
        x, y, _, _ = at["down"]; f = lambda a, b: {"uv": [x, y], "uv_size": [max(1, round(a)), max(1, round(b))]}
        return {"origin": R(o + lo), "size": R(sz), "uv": {"north": f(sz[0], sz[1]), "south": f(sz[0], sz[1]), "east": f(sz[2], sz[1]), "west": f(sz[2], sz[1]), "up": f(sz[0], sz[2]), "down": f(sz[0], sz[2])}}
    def quill(o, lo, sz, n):
        x, y, wide, h = at[n]; L = min(wide, sz[0]); a = x + wide - L; f = lambda *t: {"uv": list(t[:2]), "uv_size": list(t[2:])}
        return {"origin": R(o + lo), "size": R(sz), "uv": {"north": f(a, y, L, h), "south": f(x + wide, y, -L, h), "up": f(a, y, L, 1), "down": f(a, y + 2, L, 1), "west": f(x + wide - 1, y, 1, h)}}
    B = lambda n, parent, pv, cubes: {"name": n, "pivot": R(pv), "cubes": cubes} | ({"parent": parent} if parent else {})
    bones = [B("sweep", None, s0, []), B("arm", "sweep", s0, [down(s0, (-.5, -1.2, -1), (W.HUM + 1, 2.4, 2))]), B("fore", "arm", e, [down(e, (-.5, -1, -.9), (W.FORE + 1, 2, 1.8))]), B("hand", "fore", w, [down(w, (-.4, -.8, -.8), (W.HAND, 1.6, 1.6))])]
    for part, o, row, n in (("hand", w, W.PRIM, "long"), ("fore", e, W.SECO, "mid"), ("arm", s0, W.TERT, "mid")):
        for k, (L, a, shut, open_) in enumerate(row):
            p = o + [a, 0, .11 * k - .3]; c = [quill(p, (0, -1.5, -.2), (L, 3, .4), n)]
            if k % 2 == 0 or n == "mid": c.append(quill(p, (-.4, -1.5, -.62), (6.5 if n == "long" else 5, 3, 1.24), "cover"))
            bones.append(B(f"feather_{part}{k}_{shut}_{open_}", part, p, c))          # its angle on a folded and on an open wing
    json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.avatar_harpy_feathers", "texture_width": img.width, "texture_height": img.height}, "bones": bones}]},
              open(os.path.join(GEO, "avatar_harpy_feathers.geo.json"), "w"), separators=(",", ":"))
    print("harpy", 2 * sum(len(c["uv"]) for b in bones for c in b["cubes"]), "quads")

if __name__ == "__main__":
    import make_hair_sway as H
    for n, (_, strands) in H.STYLES.items(): joints(H.fname(n), strands, H.RIDES.get(n, {}))
    harpy()
