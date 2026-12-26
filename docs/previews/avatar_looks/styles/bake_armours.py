"""Puts the eighteen class armours into the mod: worn model and texture (read by client/gacha/GachaBodyParts), inventory icons and item models. Run from anywhere: python3 bake_armours.py"""
import json, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_armours2 import *
ROOT = os.path.abspath(os.path.join(D, *[".."] * 4)); A = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse"); sys.path.insert(0, os.path.join(ROOT, "tools", "npc_skin_kit"))
from make_gacha_armour_item_icons import icon, PIECES
sys.path.insert(0, os.path.join(ROOT, "tools", "npc_redo")); from to_game import convert
for name, f, head, hair, iris in SETS + SETS2:
    sid = name.lower().replace(" ", "_"); s = base(U, HUMAN, hair, head, (iris, iris)); a = f(s); geo = os.path.join(A, "gacha_armour", f"class_{sid}.geo.json"); png = os.path.join(A, "textures", "entity", "gacha", f"class_{sid}_armour.png")
    a.save(geo[:-9]); os.replace(geo[:-9] + ".png", png); d = json.load(open(geo)); g = d["minecraft:geometry"][0]; g["description"]["identifier"] = "geometry.class_" + sid; bones = []
    for b in g["bones"]:
        if not b.get("cubes"): continue
        boots = [c for c in b["cubes"] if "Leg" in b["name"] and c["origin"][1] + c["size"][1] <= 6]
        for n, cubes in ((b["name"], [c for c in b["cubes"] if c not in boots]), (b["name"].replace("Leg", "Boot"), boots)):
            if cubes: bones.append({"name": n, "pivot": b["pivot"], "cubes": cubes})
    g["bones"] = bones; json.dump(d, open(geo, "w"), separators=(",", ":"))
    for suffix, names in PIECES:
        icon(sid, names, geo, png).save(os.path.join(A, "textures", "item", sid + suffix + ".png"))
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "anime_multiverse:item/" + sid + suffix}}, open(os.path.join(A, "models", "item", sid + suffix + ".json"), "w"), indent=2)
    convert(geo, geo)                                      # last: the icons are drawn with the preview's signs, the game tilts the other way about x and z
    print(sid, {b["name"]: len(b["cubes"]) for b in bones})
