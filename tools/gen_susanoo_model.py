#!/usr/bin/env python3
"""Builds the player's Susano'o model (5.78.0): a huge armoured ribcage giant after the anime (Itachi's / Sasuke's Susano'o: skeletal ribcage the user stands in, layered pauldrons, a horned
skull-helmet with glowing eyes, spined arms, the Totsuka sword in the right hand and the Yata mirror in the left). FALLBACK: a script writes the Bedrock geo JSON and paints the texture with Pillow;
it was NOT modelled in Blockbench or Blender (neither can run in the build session). Writes:
    assets/anime_multiverse/geo/entity/susano_body.geo.json, animations/entity/susano_body.animation.json, textures/entity/susano_body.png (+ _glow.png)
    tools/render_preview/scenes.d/susano_body.json   (python3 -B tools/render_preview/preview.py susano_body_front ...)
Units are 1/16 block, y up, front is -z; the player stands at the origin, his chest at y 19, so the ribcage (y 4..38) surrounds him.
"""
import json, os, random
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
A = os.path.join(HERE, "..", "src", "main", "resources", "assets", "anime_multiverse")
TW = TH = 256
SW = 64   # swatch size
MAT = {"A": (0, 0), "B": (64, 0), "G": (128, 0), "K": (192, 0), "S": (0, 64), "R": (64, 64)}   # armour, bone, glow, dark, steel, rim-lit armour

bones = {}
def bone(name, pivot, parent=None):
    bones[name] = {"name": name, "pivot": list(pivot), "cubes": []}
    if parent: bones[name]["parent"] = parent
def cube(b, ox, oy, oz, sx, sy, sz, m="A", rot=None, pivot=None):
    u, v = MAT[m]
    face = lambda: {"uv": [u + 2, v + 2], "uv_size": [SW - 4, SW - 4]}
    c = {"origin": [ox, oy, oz], "size": [sx, sy, sz], "uv": {k: face() for k in ("north", "south", "east", "west", "up", "down")}}
    if rot: c["rotation"] = rot; c["pivot"] = pivot or [ox + sx / 2, oy + sy / 2, oz + sz / 2]
    bones[b]["cubes"].append(c)
def mirror(fn):
    fn(1); fn(-1)

bone("root", (0, 0, 0))
bone("body", (0, 20, 0), "root")
# ---- pelvis and the spirit skirt (no legs: the Susano'o rises from the chakra, as the anime draws the ribcage form)
cube("body", -16, -8, -9, 32, 9, 18, "A"); cube("body", -12, -14, -7, 24, 6, 14, "K"); cube("body", -5, -20, -4, 10, 6, 8, "B")
mirror(lambda s: cube("body", 13 * s - 4, -7, -12, 8, 8, 4, "R"))
# ---- spine and ribcage
cube("body", -4, 1, 5, 8, 38, 7, "B")                                         # spine behind the player
for i in range(7): cube("body", -6, 3 + i * 5, 4, 12, 2.4, 3, "B")                     # vertebra knobs
for i in range(6):
    y = 5 + i * 5.2
    w = 20 - abs(i - 2.4) * 1.5
    mirror(lambda s, y=y, w=w: (cube("body", s * w - (1.5 if s > 0 else 1.5), y, -8, 3, 2.6, 17, "B"),                 # the side of the rib
                                cube("body", s * (w - 8) - (6 if s > 0 else 6), y, -11, 12, 2.6, 3, "B", rot=[0, 18 * s, 0]), # its front curl
                                cube("body", s * (w - 6) - 1.5, y, 7, 3, 2.6, 5, "B")))
cube("body", -3, 5, -13, 6, 30, 3, "B")                                        # sternum
cube("body", -8, 35, -11, 16, 3, 4, "A")                                       # the collar
cube("body", -22, 36, -7, 44, 4, 14, "A")
# ---- shoulders: stacked pauldrons with spikes
def pauldron(s):
    for k in range(3):
        cube("body", s * (24 + k * 3) - (11 if s > 0 else 11), 38 + k * 4, -11, 22, 5, 22, "R" if k == 1 else "A")
    for j in range(3): cube("body", s * (26 + j * 5) - 1.5, 52 - j * 0, -3 + j * 4, 3, 9 + j * 2, 3, "S")
mirror(pauldron)
# ---- neck and the head: a horned skull-helmet with a crest and burning eyes
cube("body", -4, 38, -3, 8, 8, 8, "B")
bone("head", (0, 46, 0), "body")
cube("head", -10, 2, -10, 20, 14, 21, "A")                                      # cranium
cube("head", -8, -8, -11, 16, 10, 5, "B")                                       # the skull jaw
for i in range(4): cube("head", -6 + i * 3.4, -10, -12, 2, 4, 2, "B")             # teeth
cube("head", -11, 10, -11, 22, 3, 4, "R")                                       # the heavy brow
mirror(lambda s: (cube("head", s * 5 - 2, 5, -11.6, 4, 2.4, 1, "G"),             # burning eyes
                  cube("head", s * 10, 8, -2, 4, 16, 4, "S", rot=[0, 0, -26 * s]),     # horns sweep out and up
                  cube("head", s * 14, 20, -2, 3, 12, 3, "S", rot=[0, 0, -40 * s])))
cube("head", -2, 14, -9, 4, 18, 18, "R")                                         # the tall crest
cube("head", -3, 6, -12, 6, 6, 1.5, "S")                                        # forehead plate
# ---- arms: upper arm, forearm vambrace, hand with claws
def arm(s):
    n = "arm_l" if s > 0 else "arm_r"
    bone(n, (s * 28, 40, 0), "body")
    cube(n, s * 28 - 5, 20, -5, 10, 22, 10, "A"); cube(n, s * 28 - 6, 18, -6, 12, 4, 12, "S")
    f = "fore_l" if s > 0 else "fore_r"
    bone(f, (s * 28, 20, 0), n)
    cube(f, s * 28 - 6, -2, -6, 12, 22, 12, "R"); cube(f, s * 28 - 3, 2, -8, 6, 16, 3, "S")                 # vambrace and its front blade
    cube(f, s * 28 - 5, -12, -5, 10, 10, 10, "B")                                                                  # the hand
    for j in range(4): cube(f, s * 28 - 4.5 + j * 2.6, -22, -4, 2, 10, 2, "S")                                     # claws
    return f
arm(1); arm(-1)
# the Totsuka sword in the right hand (point up), the Yata mirror on the left forearm
cube("fore_r", -30, -14, -7, 4, 4, 14, "K"); cube("fore_r", -36, -12, -2, 16, 3, 4, "S"); cube("fore_r", -29, -10, -1, 2, 62, 3, "S"); cube("fore_r", -30, 50, -1.5, 4, 6, 4, "G")
cube("fore_l", 33, -2, -14, 3, 22, 22, "S"); cube("fore_l", 34, 3, -17, 2, 12, 12, "G"); cube("fore_l", 33, -6, -12, 3, 30, 18, "R")
# ---- the file
geo = {"format_version": "1.12.0", "minecraft:geometry": [{
    "description": {"identifier": "geometry.susano_body", "texture_width": TW, "texture_height": TH, "visible_bounds_width": 10, "visible_bounds_height": 10, "visible_bounds_offset": [0, 2, 0]},
    "bones": list(bones.values())}]}
os.makedirs(os.path.join(A, "geo", "entity"), exist_ok=True)
json.dump(geo, open(os.path.join(A, "geo", "entity", "susano_body.geo.json"), "w"), separators=(",", ":"))

def keyed(vals, t):
    return {("%.2f" % (t * i / (len(vals) - 1))): v for i, v in enumerate(vals)}
L = 4.0
anim = {"format_version": "1.8.0", "animations": {
    "idle": {"loop": True, "animation_length": L, "bones": {
        "body": {"position": keyed([[0, 0, 0], [0, 1.2, 0], [0, 0, 0], [0, -1.0, 0], [0, 0, 0]], L)},
        "head": {"rotation": keyed([[0, 0, 0], [2, 3, 0], [0, 0, 0], [2, -3, 0], [0, 0, 0]], L)},
        "arm_l": {"rotation": keyed([[4, 0, -8], [8, 0, -12], [4, 0, -8], [0, 0, -4], [4, 0, -8]], L)},
        "arm_r": {"rotation": keyed([[4, 0, 8], [0, 0, 12], [4, 0, 8], [8, 0, 4], [4, 0, 8]], L)},
        "fore_r": {"rotation": keyed([[-30, 0, 0], [-34, 0, 0], [-30, 0, 0], [-26, 0, 0], [-30, 0, 0]], L)}}}}}
os.makedirs(os.path.join(A, "animations", "entity"), exist_ok=True)
json.dump(anim, open(os.path.join(A, "animations", "entity", "susano_body.animation.json"), "w"), separators=(",", ":"))

# ---- texture: six 64x64 swatches (violet armour, bone, glow, dark, steel, lit armour) and the glow layer
rng = random.Random(7)
def swatch(base, edge, grain, lines=0):
    im = Image.new("RGBA", (SW, SW), base + (255,)); d = ImageDraw.Draw(im)
    for _ in range(260):
        x, y = rng.randrange(SW), rng.randrange(SW); k = rng.randint(-grain, grain)
        d.point((x, y), fill=tuple(max(0, min(255, c + k)) for c in base) + (255,))
    for i in range(lines): d.line([(0, 12 + i * 13), (SW, 10 + i * 13 + rng.randint(-3, 3))], fill=edge + (255,), width=1)
    d.rectangle([0, 0, SW - 1, SW - 1], outline=edge + (255,))
    d.rectangle([3, 3, SW - 4, SW - 4], outline=tuple(int(c * 0.8) for c in edge) + (255,))
    for (x, y) in ((6, 6), (SW - 7, 6), (6, SW - 7), (SW - 7, SW - 7)): d.ellipse([x - 1.5, y - 1.5, x + 1.5, y + 1.5], fill=edge + (255,))
    return im
tex = Image.new("RGBA", (TW, TH), (0, 0, 0, 0)); glow = Image.new("RGBA", (TW, TH), (0, 0, 0, 255))
sw = {"A": swatch((92, 72, 170), (150, 130, 235), 14, 3), "B": swatch((214, 206, 232), (150, 140, 190), 12, 0), "G": swatch((190, 235, 255), (255, 255, 255), 10, 0),
      "K": swatch((30, 22, 58), (90, 70, 150), 6, 0), "S": swatch((150, 170, 230), (225, 235, 255), 18, 1), "R": swatch((130, 102, 215), (200, 180, 255), 16, 2)}
for k, (u, v) in MAT.items():
    tex.paste(sw[k], (u, v))
glow.paste(Image.new("RGBA", (SW, SW), (170, 235, 255, 255)), MAT["G"])
for k, a in (("A", 0.18), ("R", 0.30), ("S", 0.35), ("B", 0.12)):
    u, v = MAT[k]
    p = sw[k].copy(); px = p.load()
    for y in range(SW):
        for x in range(SW):
            edge = x < 4 or y < 4 or x > SW - 5 or y > SW - 5
            c = px[x, y]
            glow.putpixel((u + x, v + y), (int(c[0] * (0.9 if edge else a)), int(c[1] * (0.9 if edge else a)), int(c[2] * (1.0 if edge else a)), 255))
os.makedirs(os.path.join(A, "textures", "entity"), exist_ok=True)
tex.save(os.path.join(A, "textures", "entity", "susano_body.png")); glow.save(os.path.join(A, "textures", "entity", "susano_body_glow.png"))

scenes = {}
for name, yaw, pitch, tx in (("front", 0, 6, 0), ("side", 70, 6, 0), ("back", 180, 6, 0), ("three", 35, 10, 0)):
    scenes["susano_body_" + name] = {"kind": "geo", "model": "susano_body", "space": "PROP", "layer": "TRANSLUCENT", "argb": "A8FFFFFF", "glow": "B0FFFFFF", "ages": [0], "tile": [520, 640], "floor": True, "figure": False,
        "expect": [], "anim": "idle", "views": [{"name": name, "yaw": yaw, "pitch": pitch, "target": [0, 2.0, 0], "dist": 14.0}]}
sd = os.path.join(HERE, "render_preview", "scenes.d"); os.makedirs(sd, exist_ok=True)
json.dump(scenes, open(os.path.join(sd, "susano_body.json"), "w"), indent=1)
print("susano_body written:", sum(len(b["cubes"]) for b in bones.values()), "cubes")
