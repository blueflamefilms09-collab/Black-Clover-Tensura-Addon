"""Ember Archmage's right hand (PREVIEW): the fist that comes out of the wide sleeve and closes round the staff; the sleeve itself is not touched. Script cubes.   python3 -B build_hand.py   -> ../model/ember_archmage_hand.{geo.json,png}
The middle of the fist (-5.7, 8.2, .45 forward) is "at" of the staff in after.json."""
import json, os
from PIL import Image
M = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "model", "ember_archmage_hand"); LIGHT, SKIN, SHADE, DARK = "e1a878", "c98f63", "aa6b48", "8b4d35"      # her own hand's colours
# origin, size, inflate, colours of (top, bottom, sides)
CUBES = [((-7.2, 7.7, -1.95), (3, 2, 3), .12, (DARK, SHADE, SKIN))] + [((-7.2, 6.75, z), (3, 1, 1), -.02, (DARK, c, c)) for z, c in ((-2.05, LIGHT), (-.95, SKIN), (.15, LIGHT))] + [((-4.2, 7.1, -1.85), (1, 2, 1), .05, (SKIN, LIGHT, LIGHT))]
im = Image.new("RGBA", (32, 16)); cubes = []
for (at, (w, h, d), grow, (top, low, side)), (x, y) in zip(CUBES, ((0, 0), (12, 0), (20, 0), (12, 2), (20, 2))):
    for c, a, b, i, j in ((top, x + d, y, w, d), (low, x + d + w, y, w, d), (side, x, y + d, 2 * (w + d), h)): im.paste(tuple(bytes.fromhex(c)) + (255,), (a, b, a + i, b + j))
    cubes.append({"origin": at, "size": (w, h, d), "inflate": grow, "uv": (x, y)})
im.save(M + ".png"); json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.ember_archmage_hand", "texture_width": 32, "texture_height": 16}, "bones": [{"name": "armorRightArm", "pivot": [-5, 22, 0], "cubes": cubes}]}]}, open(M + ".geo.json", "w"), indent=1)
