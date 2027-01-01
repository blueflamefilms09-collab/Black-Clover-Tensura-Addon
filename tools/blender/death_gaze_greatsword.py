"""The Legendary Skeleton's greatsword DEATH GAZE (floor 9 of the Floating Island), made in Blender (owner: "Blender greatsword"). Minecraft-looking low poly with a pixel bake: a long dark
tapered blade with a fuller, a violet fire edge and three glowing rune marks, a wide black-and-gold crossguard with down-curved horns and a skull plate, a strap-bound grip and a pommel set with a red eye gem.
Run: <bvenv>/bin/python -B tools/blender/death_gaze_greatsword.py --trial DIR [--fast]   Worst case in game: one weapon mesh, far under bl_lib.QUAD_BUDGET; drawing cost only."""
import math, os, sys, tempfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bl_lib as bl
from bl_lib import rgb

def box(name, x0, y0, z0, x1, y1, z1, material, part=None):
    v = [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
    f = [(0, 3, 2, 1), (4, 5, 6, 7), (0, 1, 5, 4), (2, 3, 7, 6), (1, 2, 6, 5), (0, 4, 7, 3)]
    return bl.obj(name, v, f, material, part or name)

def build(out):
    bl.reset(12 if "--fast" in sys.argv else 24)
    steel = bl.mat("steel", rgb(40, 38, 52), metallic=0.7, rough=0.45, bump="brushed", bstr=0.3, bevel=0.5)
    steel_l = bl.mat("steel_l", rgb(74, 70, 92), metallic=0.7, rough=0.4, bevel=0.5)
    gold = bl.mat("gold", rgb(210, 168, 66), metallic=0.8, rough=0.35, bevel=0.5)
    black = bl.mat("black", rgb(20, 18, 28), metallic=0.3, rough=0.6, bevel=0.4)
    leather = bl.mat("leather", rgb(58, 40, 34), rough=0.9, bump="grain", bstr=0.35, bevel=0.4)
    bone = bl.mat("bone", rgb(226, 220, 196), rough=0.8, bevel=0.5)
    void = bl.mat("void", rgb(8, 6, 14), rough=0.9, bevel=0.0)
    fire = bl.mat("fire", rgb(104, 34, 224), emit=rgb(118, 48, 250), strength=1.3, bevel=0.0)
    eye = bl.mat("eye", rgb(255, 60, 50), emit=rgb(255, 70, 60), strength=2.4, bevel=0.1)
    # the blade: a tapered hexagonal section (room for the fuller), y from 34 to 168, a pointed tip
    sec = bl.lozenge(5.2, 1.5, flat=3.4)
    rings = [bl.ring(34, sec, 1.0, 1.0), bl.ring(60, sec, 1.0, 1.0), bl.ring(120, sec, 0.92, 0.95), bl.ring(158, sec, 0.55, 0.7), bl.ring(170, sec, 0.06, 0.2)]
    bl.loft("blade", rings, steel, caps=(True, True), part="blade")
    box("fuller", -1.1, 40, -1.7, 1.1, 150, 1.7, black, "fuller")                       # the dark groove down the middle
    box("edge_l", 4.9, 62, -0.9, 5.5, 150, 0.9, fire, "edge")                           # the violet fire along both edges
    box("edge_r", -5.5, 62, -0.9, -4.9, 150, 0.9, fire, "edge")
    for i, y in enumerate((74, 100, 126)):                                              # three rune marks
        box("rune%d" % i, -2.6, y, 1.55, 2.6, y + 2.2, 1.95, fire, "runes")
        box("rune%db" % i, -2.6, y, -1.95, 2.6, y + 2.2, -1.55, fire, "runes")
    box("ricasso", -5.4, 30, -1.9, 5.4, 36, 1.9, steel_l, "ricasso")
    # the crossguard: wide black bar with gold ends and two horns curving down, a skull plate in the middle
    box("guard", -17, 24, -2.6, 17, 31, 2.6, black, "guard")
    box("guard_trim_t", -17, 30.2, -2.8, 17, 31, 2.8, gold, "guard_trim")
    box("guard_trim_b", -17, 24, -2.8, 17, 24.8, 2.8, gold, "guard_trim")
    for sx in (-1, 1):
        bl.tube("horn%s" % ("l" if sx < 0 else "r"), [(sx * 16, 27.5, 0), (sx * 21, 25, 0), (sx * 23, 19, 0), (sx * 21, 14, 0)], 1.0, black, sides=4, sub=3, part="horns", taper=(2.4, 0.5))
        box("cap%s" % ("l" if sx < 0 else "r"), sx * 15.5 - 1.6, 23.4, -3.2, sx * 15.5 + 1.6, 31.6, 3.2, gold, "caps")
    box("skull", -4, 23, 2.4, 4, 33, 4.6, bone, "skull")
    box("skull_eye_a", -3, 28, 4.5, -1, 30.4, 4.9, void, "skull")
    box("skull_eye_b", 1, 28, 4.5, 3, 30.4, 4.9, void, "skull")
    box("skull_jaw", -2.6, 23, 4.5, 2.6, 25.4, 4.9, void, "skull")
    # the grip: square, strapped, with gold bands; a pommel with the red eye gem
    box("grip", -2.2, -2, -2.2, 2.2, 24, 2.2, leather, "grip")
    for i, y in enumerate((2, 10, 18)):
        box("band%d" % i, -2.6, y, -2.6, 2.6, y + 1.6, 2.6, gold, "bands")
    bl.lathe("pommel", [(2.0, -2), (4.4, -4), (5.4, -9), (4.6, -13), (2.0, -15)], black, sides=6, part="pommel")
    bl.gem("pommel_gem", 2.6, eye, center=(0, -8.5, 4.6), depth=0.9, crown=0.4, sides=6, axis="z", part="pommel_gem")
    hdr = os.path.join(tempfile.gettempdir(), "death_gaze_header.txt")
    with open(hdr, "w") as fh:
        fh.write("place 0.00000 0.00000 45.000 0.008000 0.000\ngrip 0.115\nglow FFFFFF 0.14 0.45 1.0\n")
    return bl.finish("death_gaze_greatsword", glow=("FFFFFF", 0.14, 0.45, 1.0), header_from=hdr, **out)

if __name__ == "__main__":
    a = sys.argv; trial = a[a.index("--trial") + 1] if "--trial" in a else None
    assert trial, "pass --trial DIR (nothing is written into the mod)"
    os.makedirs(trial, exist_ok=True)
    mesh, atlas, stats = build(dict(out_mesh=trial, out_skin=trial, preview=os.path.join(trial, "death_gaze_greatsword_preview.png")))
    print(stats)
