"""Nameless (the Lich): the Hollow Sovereign's Sceptre, made in Blender (owner: staff in Blender). Minecraft-looking: square shaft, blocky skull, stepped horns,
cut gem; baked skin 512. NOT wired (no weapon registered); mesh + skin + preview go to --trial DIR only.
Run: <bvenv>/bin/python -B tools/blender/nameless_sceptre.py --trial DIR [--fast]
Worst case in game: one weapon mesh, far under bl_lib.QUAD_BUDGET; drawing cost only."""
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
    iron = bl.mat("iron", rgb(48, 44, 56), metallic=0.6, rough=0.55, bump="brushed", bstr=0.25, bevel=0.5)
    bone = bl.mat("bone", rgb(214, 206, 178), rough=0.8, bump="grain", bstr=0.3, bevel=0.5)
    bone_d = bl.mat("bone_d", rgb(150, 142, 120), rough=0.85, bevel=0.5)
    gold = bl.mat("gold", rgb(176, 148, 80), metallic=0.8, rough=0.4, bevel=0.5)
    void = bl.mat("void", rgb(10, 8, 18), rough=0.9, bevel=0.0)
    red = bl.mat("red", rgb(240, 58, 74), emit=rgb(255, 60, 80), strength=2.2, bevel=0.0)
    vio = bl.mat("violet", rgb(170, 90, 255), metallic=0.2, rough=0.1, emit=rgb(170, 90, 255), strength=1.6, bevel=0.2)
    # square shaft (y up), bone-wrapped grip, gold rings
    box("shaft", -3.5, 0, -3.5, 3.5, 170, 3.5, iron)
    box("grip", -4.3, 60, -4.3, 4.3, 100, 4.3, bone_d, "grip")
    for i, y in enumerate((20, 56, 104, 140)):
        box("ring%d" % i, -5.2, y, -5.2, 5.2, y + 5, 5.2, gold, "rings")
    box("foot", -4.6, -10, -4.6, 4.6, 0, 4.6, gold, "foot")
    box("collar", -7, 168, -7, 7, 178, 7, gold, "collar")
    # blocky skull head: cranium, brow, eye sockets with red eyes, nose, teeth, jaw
    box("cranium", -13, 188, -12, 13, 214, 12, bone, "skull")
    box("jaw", -10, 178, -10, 10, 188, 9, bone_d, "skull")
    box("brow", -13.6, 203, -13.4, 13.6, 207, -10.4, bone_d, "skull")
    box("socket_l", 3.5, 194, -12.6, 10.5, 203, -11.2, void, "face"); box("socket_r", -10.5, 194, -12.6, -3.5, 203, -11.2, void, "face")
    box("eye_l", 5, 196, -13, 9, 201, -12.4, red, "eyes"); box("eye_r", -9, 196, -13, -5, 201, -12.4, red, "eyes")
    box("nose", -1.8, 191, -12.6, 1.8, 195.5, -11.4, void, "face")
    box("teeth", -8, 180, -10.6, 8, 186, -9.6, bone, "teeth")
    # stepped horns curving out and up (4 steps each side) and a crown spike
    for s, nm in ((1, "l"), (-1, "r")):
        pts = [(13, 204), (17, 207), (20.5, 212), (23, 219), (24, 227)]
        for i, (x, y) in enumerate(pts):
            x0, x1 = (x - 3.2, x + 3.2) if s > 0 else (-x - 3.2, -x + 3.2)
            box("horn_%s%d" % (nm, i), x0, y, -4 + i * 0.3, x1, y + 7.5, 3 - i * 0.2, bone, "horns")
    box("crown_band", -14, 211, -13, 14, 215, 13, gold, "crown")
    for i, (x, z, h) in enumerate(((0, -12, 12), (-8, -12, 8), (8, -12, 8), (0, 12, 9), (-13, 0, 8), (13, 0, 8))):
        box("crown_sp%d" % i, x - 2, 217, z - 2, x + 2, 217 + h, z + 2, gold, "crown")
    # hovering cut gem above the head (not touching) held by four thin bone prongs
    bl.gem("gem", 9, vio, center=(0, 245, 0), depth=1.2, crown=0.5, sides=4, axis="y", part="gem")
    for i, (x, z) in enumerate(((7, 7), (-7, 7), (7, -7), (-7, -7))):
        box("prong%d" % i, x - 1.2, 217, z - 1.2, x + 1.2, 236, z + 1.2, bone_d, "prongs")
    hdr = os.path.join(tempfile.gettempdir(), "nameless_sceptre_header.txt")
    with open(hdr, "w") as fh:                                              # place on the sprite, grip share (hand at the bone-wrapped grip), glow pulse
        fh.write("place 0.00000 0.00000 45.000 0.008000 0.000\ngrip 0.310\nglow FFFFFF 0.14 0.45 1.0\n")
    return bl.finish("nameless_sceptre", glow=("FFFFFF", 0.14, 0.45, 1.0), header_from=hdr, **out)

if __name__ == "__main__":
    a = sys.argv; trial = a[a.index("--trial") + 1] if "--trial" in a else None
    assert trial, "pass --trial DIR (nothing is written into the mod)"
    os.makedirs(trial, exist_ok=True)
    mesh, atlas, stats = build(dict(out_mesh=trial, out_skin=trial, preview=os.path.join(trial, "nameless_sceptre_preview.png")))
    print(stats)
