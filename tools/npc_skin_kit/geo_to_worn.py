"""Turns an armour made with skin_kit (geo.json + png) into the mod's OWN worn mesh files (relic_worn/*.txt), the format the player really sees.
  python geo_to_worn.py armour.geo.json armour.png out_folder set_name [--items helmet_id chest_id leggings_id boots_id]
Copy out_folder/*.txt to assets/anime_multiverse/relic_worn/, the png to assets/anime_multiverse/textures/entity/<set_name>/<set_name>.png, and the printed lines to relic_worn/catalog.txt."""
import argparse, os, sys, tempfile
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from skin_render import geo_quads, turnaround
import json
# bone -> (file ending, anchor, joint of that body part, item it belongs to)
B = {"armorHead": ("head", "head", (0, 24, 0), 0), "armorBody": ("body", "body", (0, 24, 0), 1), "armorRightArm": ("rarm", "rarm", (-5, 22, 0), 1), "armorLeftArm": ("larm", "larm", (5, 22, 0), 1), "skirtRight": ("rskirt", "rleg", (-1.9, 12, 0), 1), "skirtLeft": ("lskirt", "lleg", (1.9, 12, 0), 1),
     "armorRightLeg": ("rleg", "rleg", (-1.9, 12, 0), 2), "armorLeftLeg": ("lleg", "lleg", (1.9, 12, 0), 2), "armorRightBoot": ("rboot", "rleg", (-1.9, 12, 0), 3), "armorLeftBoot": ("lboot", "lleg", (1.9, 12, 0), 3)}
def convert(geo, png, out, name, items=None, moving=None):
    """moving = {bone: [(group name, kind, pivot in body space, (a, b, c), [box numbers of that bone])]}: these boxes move as one piece"""
    os.makedirs(out, exist_ok=True); img = Image.open(png).convert("RGBA"); bones = [b["name"] for b in json.load(open(geo, encoding="utf8"))["minecraft:geometry"][0]["bones"] if b.get("cubes")]; lines, parts = [], {}
    for b in bones:
        if b not in B: raise SystemExit(f"bone {b} has no place in the mod's format: {sorted(B)}")
        end, anchor, j, item = B[b]; rows, head = [], []; mv = (moving or {}).get(b, []); part = {k: i + 1 for i, g in enumerate(mv) for k in g[4]}
        for i, (n, kind, pv, abc, _) in enumerate(mv): head.append(f"grp {i + 1} {n} {kind} " + " ".join(f"{k:g}" for k in (pv[0] - j[0], j[1] - pv[1], pv[2] - j[2], *abc)))
        for p, U, V, N, tex, (u, v, w, h), box in quads_with_box(geo, img, b):
            x0, y0, x1, y1 = map(int, (min(u, u + w), min(v, v + h), max(u, u + w), max(v, v + h)))
            if x1 <= x0 or y1 <= y0 or not tex[y0:y1, x0:x1, 3].any(): continue                                       # an empty face costs time and shows nothing
            c = []
            for q, s, t in ((p, u, v), (p + U, u + w, v), (p + U + V, u + w, v + h), (p + V, u, v + h)): c += [q[0] - j[0], j[1] - q[1], q[2] - j[2], s / img.width, t / img.height, N[0], -N[1], N[2]]      # the mod's y points down
            rows.append(f"q {part.get(box, 0)} 0 0 " + " ".join(f"{k:.4f}".rstrip("0").rstrip(".") for k in c))
        open(os.path.join(out, f"{name}_{end}.txt"), "w", newline="\n").write(f"# worn model {name}_{end}: {len(rows)} quads; made by geo_to_worn.py\nmodel {name}_{end}\nanchor {anchor}\nskin entity/{name}/{name}.png\nexact\n" + "".join(k + "\n" for k in head) + "\n".join(rows) + "\n"); parts.setdefault(item, []).append(f"{name}_{end}")
    for i, s in enumerate(("helmet", "chestplate", "leggings", "boots")):
        if i in parts: lines.append(f"item {(items or [f'{name}_{k}' for k in ('helmet', 'chestplate', 'leggings', 'boots')])[i]} " + " ".join(parts[i]))
    open(os.path.join(out, name + "_catalog_lines.txt"), "w", newline="\n").write("\n".join(lines) + "\n"); return lines
def quads_with_box(geo, img, bone):
    g = json.load(open(geo, encoding="utf8")); G = g["minecraft:geometry"][0]; me = next(b for b in G["bones"] if b["name"] == bone); cubes = me["cubes"]
    for i, c in enumerate(cubes):
        me["cubes"] = [c]
        for b in G["bones"]:
            if b is not me: b.pop("cubes", None)
        with tempfile.TemporaryDirectory() as t:
            f = os.path.join(t, "one.geo.json"); json.dump(g, open(f, "w"))
            for q in geo_quads(f, img): yield (*q, i)
def read(path, img):
    """the mod's file back to quads, in the space of skin_render (proof that nothing got lost)"""
    tex, out, j = np.asarray(img), [], None
    for l in open(path):
        v = l.split()
        if v and v[0] == "anchor": a = v[1]; j = next(q[2] for q in B.values() if q[1] == a)
        if v and v[0] == "q":
            d = np.array(list(map(float, v[4:])), float).reshape(4, 8); P = np.stack([d[:, 0] + j[0], j[1] - d[:, 1], d[:, 2] + j[2]], 1); uv = d[:, 3:5] * [img.width, img.height]
            out.append((P[0], P[1] - P[0], P[3] - P[0], np.array([d[0, 5], -d[0, 6], d[0, 7]]), tex, (*uv[0], uv[1, 0] - uv[0, 0], uv[3, 1] - uv[0, 1])))
    return a, out
def walk(skin, folder, name, img, deg=32):
    """standing is not enough: legs and arms in a stride, drawn from the mod's files"""
    def turn(q, j, d): r = np.radians(d); R = np.array([[1, 0, 0], [0, np.cos(r), -np.sin(r)], [0, np.sin(r), np.cos(r)]]); j = np.array(j, float); return [(R @ (p - j) + j, R @ U, R @ V, R @ N, t, uv) for p, U, V, N, t, uv in q]
    ang = {"rleg": deg, "lleg": -deg, "rarm": -deg * .8, "larm": deg * .8}; J = {q[1]: q[2] for q in B.values()}; out = list(skin[:12])
    for i, k in enumerate(("rarm", "larm", "rleg", "lleg")): out += turn(skin[12 + 6 * i:18 + 6 * i], J[k], ang[k])
    for f in sorted(os.listdir(folder)):
        if f.startswith(name + "_") and not f.endswith("catalog_lines.txt"): a, q = read(os.path.join(folder, f), img); out += turn(q, J[a], ang[a]) if a in ang else q
    return turnaround(out, 13, size=(30, 45), center=(0, 20, 0))
if __name__ == "__main__":
    ap = argparse.ArgumentParser(); ap.add_argument("geo"); ap.add_argument("png"); ap.add_argument("out"); ap.add_argument("name"); ap.add_argument("--items", nargs=4); a = ap.parse_args(); print("\n".join(convert(a.geo, a.png, a.out, a.name, a.items)))
