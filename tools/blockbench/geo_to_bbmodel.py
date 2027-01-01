#!/usr/bin/env python3
"""Writes a Blockbench project (.bbmodel) from a Bedrock geo json + its texture, so the model can be opened and refined in Blockbench (rule 15). FALLBACK: the file is written by this script, it was not made in the app.
python3 -I tools/blockbench/geo_to_bbmodel.py <geo.json> <texture.png> <out.bbmodel>"""
import base64, json, sys, uuid
geo, tex, out = sys.argv[1:4]
g = json.load(open(geo))["minecraft:geometry"][0]; W, H = g["description"]["texture_width"], g["description"]["texture_height"]
els, outliner = [], []
for b in g["bones"]:
    kids = []
    for i, c in enumerate(b.get("cubes", [])):
        o, s = c["origin"], c["size"]; u = str(uuid.uuid4())
        e = {"name": "%s_%d" % (b["name"], i), "type": "cube", "uuid": u, "box_uv": True, "uv_offset": c["uv"], "mirror_uv": bool(c.get("mirror")), "inflate": c.get("inflate", 0),
             "from": o, "to": [o[0] + s[0], o[1] + s[1], o[2] + s[2]], "origin": c.get("pivot", b.get("pivot", [0, 0, 0])), "rotation": c.get("rotation", [0, 0, 0]), "color": 0, "export": True}
        els.append(e); kids.append(u)
    outliner.append({"name": b["name"], "origin": b.get("pivot", [0, 0, 0]), "uuid": str(uuid.uuid4()), "export": True, "isOpen": False, "children": kids})
png = base64.b64encode(open(tex, "rb").read()).decode()
json.dump({"meta": {"format_version": "4.10", "model_format": "free", "box_uv": True}, "name": g["description"]["identifier"], "resolution": {"width": W, "height": H}, "elements": els, "outliner": outliner,
           "textures": [{"name": tex.split("/")[-1], "source": "data:image/png;base64," + png, "uuid": str(uuid.uuid4()), "width": W, "height": H, "uv_width": W, "uv_height": H}]}, open(out, "w"))
print(out, len(els), "cubes")
