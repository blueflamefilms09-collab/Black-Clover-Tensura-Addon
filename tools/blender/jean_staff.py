"""Jean du Vix: the Staff of the Dark Master, made in Blender (owner: "make his staff with Blender, way better"). Minecraft-looking (square-ish low-poly, pixel bake): a gnarled dark
wooden pole with a slight S bend and bone-and-gold rings, a leather-wrapped grip, an iron ferrule, side thorns swept like the manga art, a head of six curved black claws that cage a tall
faceted purple soul crystal with a bright core and two orbiting shards, and a small skull charm hanging under the claws.
Run: <bvenv>/bin/python -B tools/blender/jean_staff.py --trial DIR [--fast]    Worst case in game: one weapon mesh, far under bl_lib.QUAD_BUDGET; drawing cost only."""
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
    wood = bl.mat("wood", rgb(70, 52, 82), rough=0.85, bump="grain", bstr=0.45, bevel=0.4)
    wood_d = bl.mat("wood_d", rgb(40, 30, 52), rough=0.9, bump="grain", bstr=0.4, bevel=0.4)
    claw = bl.mat("claw", rgb(26, 22, 36), metallic=0.3, rough=0.5, bevel=0.3)
    iron = bl.mat("iron", rgb(54, 50, 64), metallic=0.6, rough=0.5, bump="brushed", bstr=0.25, bevel=0.5)
    gold = bl.mat("gold", rgb(214, 170, 70), metallic=0.8, rough=0.35, bevel=0.5)
    bone = bl.mat("bone", rgb(226, 220, 196), rough=0.8, bump="grain", bstr=0.3, bevel=0.5)
    leather = bl.mat("leather", rgb(78, 52, 40), rough=0.9, bump="grain", bstr=0.35, bevel=0.4)
    void = bl.mat("void", rgb(10, 8, 18), rough=0.9, bevel=0.0)
    gem = bl.mat("soul_gem", rgb(84, 28, 200), metallic=0.1, rough=0.05, emit=rgb(112, 44, 245), strength=1.0, bevel=0.1)
    core = bl.mat("soul_core", rgb(214, 180, 255), rough=0.1, emit=rgb(230, 200, 255), strength=2.6, bevel=0.0)
    # the pole: y from 0 to 138, a gentle S bend, thicker in the middle
    S = [(0, 0, 0), (0.8, 30, 0.3), (-0.8, 62, -0.3), (0.6, 96, 0.2), (0, 138, 0)]
    bl.tube("pole", S, 1.0, wood, sides=6, sub=4, part="pole", taper=None)
    pole = bl.tube  # (kept for readability)
    bl.tube("pole_r", S, lambda t: 3.0 + 0.7 * math.sin(math.pi * t), wood, sides=6, sub=5, part="pole")
    bl.lathe("ferrule", [(0.0, -10), (2.6, -2), (3.4, 4), (3.4, 12), (2.8, 14)], iron, sides=6, part="ferrule")
    bl.lathe("grip", [(3.6, 52), (4.0, 54), (4.0, 86), (3.6, 88)], leather, sides=6, part="grip")
    for i, y in enumerate((52, 70, 87)):
        bl.lathe("grip_band%d" % i, [(4.1, y - 1.2), (4.5, y - 0.6), (4.5, y + 0.6), (4.1, y + 1.2)], gold, sides=6, part="bands")
    for i, y in enumerate((24, 104)):
        bl.lathe("bone_ring%d" % i, [(3.6, y - 2.5), (4.6, y - 1.5), (4.6, y + 1.5), (3.6, y + 2.5)], bone, sides=6, part="rings")
    # thorns swept sideways like the manga art (three on the upper pole, alternating sides)
    for i, (y, sx, sz) in enumerate(((110, 1, 0), (120, -1, 0.5), (129, 0.6, -1))):
        bl.tube("thorn%d" % i, [(sx * 2, y, sz * 2), (sx * 8, y + 3, sz * 8), (sx * 14, y + 1.5, sz * 14), (sx * 19, y - 2, sz * 19)], 1.0, claw, sides=4, sub=3, part="thorns", taper=(2.0, 0.3))
    # the head: a collar and six curved claws that cage the crystal, tips flaring outward
    bl.lathe("collar", [(3.0, 134), (5.8, 137), (6.2, 141), (5.4, 144), (3.4, 146)], iron, sides=6, part="collar")
    bl.lathe("collar_gold", [(6.3, 140.6), (6.6, 141.6), (6.3, 142.6)], gold, sides=6, part="bands")
    for i in range(6):
        a = i * math.pi / 3 + 0.2
        c, s = math.cos(a), math.sin(a)
        pts = [(c * 5, 144, s * 5), (c * 9.5, 150, s * 9.5), (c * 10.5, 160, s * 10.5), (c * 8, 171, s * 8), (c * 12.5, 180, s * 12.5)]
        bl.tube("claw%d" % i, pts, 1.0, claw, sides=4, sub=3, part="claws", taper=(2.4, 0.4))
    bl.gem("gem", 7.5, gem, center=(0, 160, 0), depth=2.4, crown=0.9, sides=6, axis="y", part="gem")
    bl.gem("gem_core", 3.2, core, center=(0, 161, 0), depth=2.0, crown=0.8, sides=6, axis="y", part="gem_core")
    for i, (x, y, z) in enumerate(((17, 172, 6), (-15, 150, -9))):
        bl.gem("shard%d" % i, 3.0, gem, center=(x, y, z), depth=1.8, crown=0.6, sides=4, axis="y", part="shards")
    # a small skull charm hanging from the collar on a chain, like the pendant on his robe
    bl.tube("charm_chain", [(5.5, 140, 0), (7.5, 134, 0.5), (8.0, 128, 0)], 0.6, iron, sides=4, sub=2, part="charm")
    box("charm_skull", 5.6, 118, -3.0, 10.6, 127, 2.0, bone, "charm")
    box("charm_jaw", 6.4, 114.5, -2.2, 9.8, 118, 1.2, bone, "charm")
    box("charm_eye_a", 6.2, 122, -3.3, 7.6, 124.4, -3.0, void, "charm")
    box("charm_eye_b", 8.6, 122, -3.3, 10.0, 124.4, -3.0, void, "charm")
    hdr = os.path.join(tempfile.gettempdir(), "dark_master_staff_header.txt")
    with open(hdr, "w") as fh:
        fh.write("place 0.00000 0.00000 45.000 0.008000 0.000\ngrip 0.400\nglow FFFFFF 0.14 0.45 1.0\n")
    return bl.finish("dark_master_staff", glow=("FFFFFF", 0.14, 0.45, 1.0), header_from=hdr, **out)

if __name__ == "__main__":
    a = sys.argv; trial = a[a.index("--trial") + 1] if "--trial" in a else None
    assert trial, "pass --trial DIR (nothing is written into the mod)"
    os.makedirs(trial, exist_ok=True)
    mesh, atlas, stats = build(dict(out_mesh=trial, out_skin=trial, preview=os.path.join(trial, "dark_master_staff_preview.png")))
    print(stats)
