"""Guide-kit models -> the game. The guide's preview turns cubes with (-rx, ry, -rz), the game (GeoDraw.rotate) with (rx, ry, rz): x and z change sign (6.48.2, GuideGeoRotationTest).
Run from the repo root ONCE per freshly made source file:  python tools/npc_redo/to_game.py SRC.geo.json DST.geo.json"""
import json, os, sys

def convert(src, dst):
    j = json.load(open(src, encoding="utf8")); g = j["minecraft:geometry"][0]
    g["description"]["identifier"] = "geometry." + os.path.basename(dst)[:-len(".geo.json")]
    for b in g["bones"]:
        for c in b.get("cubes", []):
            if "rotation" in c: r = c["rotation"]; c["rotation"] = [-r[0] or 0, r[1], -r[2] or 0]
    json.dump(j, open(dst, "w", encoding="utf8"), separators=(",", ":"))

if __name__ == "__main__": convert(sys.argv[1], sys.argv[2])
